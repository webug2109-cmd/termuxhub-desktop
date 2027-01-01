package app.slab.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.slab.ui.catalog.Categories
import app.slab.ui.catalog.SlabCategory
import app.slab.ui.theme.SlabTokens

/**
 * Self-contained category carousel. Restyle by changing sizes, colors, or motion here.
 */
@Composable
fun CategoryCarousel(
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(Categories.all) + Categories.items
    val selectedIndex = items.indexOfFirst { it.id == selectedId }.let { if (it < 0) 0 else it }
    var drag by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .pointerInput(selectedId) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (drag > 48f) {
                            val next = if (selectedIndex <= 0) items.last().id else items[selectedIndex - 1].id
                            onSelect(next)
                        } else if (drag < -48f) {
                            val next = if (selectedIndex < 0) items.first().id else items[(selectedIndex + 1) % items.size].id
                            onSelect(next)
                        }
                        drag = 0f
                    },
                    onHorizontalDrag = { _, amount -> drag += amount },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        items.forEachIndexed { index, category ->
            val raw = if (selectedIndex < 0) index - items.size / 2 else index - selectedIndex
            val wrapped = ((raw + items.size / 2f) % items.size) - items.size / 2f
            if (kotlin.math.abs(wrapped) <= 4.5f) {
                CategorySlot(
                    category = category,
                    selected = category.id == selectedId,
                    offset = wrapped,
                    onClick = { onSelect(if (category.id == selectedId) "all" else category.id) },
                )
            }
        }
    }
}

@Composable
private fun CategorySlot(
    category: SlabCategory,
    selected: Boolean,
    offset: Float,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(if (selected) 1f else 0.75f, tween(520), label = "cat-scale")
    val size = if (selected) 90.dp else 67.dp
    Column(
        modifier = Modifier
            .offset(x = (offset * 112).dp)
            .graphicsLayer {
                rotationY = offset * -18f
                cameraDistance = 18f * density
            }
            .clickable(onClick = onClick)
            .width(120.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(category.avatar),
            contentDescription = category.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .scale(scale)
                .clip(CircleShape),
        )
        Text(
            text = category.name,
            color = if (selected) category.color else SlabTokens.Muted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}
