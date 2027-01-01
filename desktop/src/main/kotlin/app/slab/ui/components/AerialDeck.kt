package app.slab.ui.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import app.slab.domain.model.Tool
import kotlin.math.abs

/**
 * Self-contained aerial 3D looping deck. Offsets -3…3.
 * x = offset * 11rem, z center 2.4rem else -|offset|*3.4rem,
 * rotateY = offset * -26°, scale 1.04 center / 0.84 sides.
 */
@Composable
fun AerialDeck(
    tools: List<Tool>,
    index: Int,
    onIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    cardHeight: androidx.compose.ui.unit.Dp = 512.dp,
    card: @Composable (tool: Tool, selected: Boolean) -> Unit,
) {
    if (tools.isEmpty()) return
    var drag by remember { mutableFloatStateOf(0f) }
    val safeIndex = index.coerceIn(0, tools.lastIndex)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight * 1.08f)
            .pointerInput(tools.size, safeIndex) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (drag > 48f) onIndexChange((safeIndex - 1 + tools.size) % tools.size)
                        if (drag < -48f) onIndexChange((safeIndex + 1) % tools.size)
                        drag = 0f
                    },
                    onHorizontalDrag = { _, amount -> drag += amount },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        val used = mutableSetOf<Int>()
        for (offset in -3..3) {
            val at = (safeIndex + offset + tools.size) % tools.size
            if (!used.add(at)) continue
            val selected = offset == 0
            val scale = if (selected) 1.04f else 0.84f
            Box(
                modifier = Modifier
                    .zIndex(10f - abs(offset))
                    .graphicsLayer {
                        translationX = offset * 176f
                        translationY = if (selected) -8f else abs(offset) * 10f
                        rotationY = offset * -26f
                        scaleX = scale
                        scaleY = scale
                        cameraDistance = 68f * density
                        // Keep text facing the viewer: do not mirror.
                    },
            ) {
                card(tools[at], selected)
            }
        }
    }
}
