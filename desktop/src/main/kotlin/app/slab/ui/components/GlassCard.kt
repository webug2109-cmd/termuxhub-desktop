package app.slab.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.slab.ui.theme.SlabTokens

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(SlabTokens.CardRadius)
    Box(
        modifier = modifier
            .shadow(18.dp, shape, ambientColor = Color.White.copy(alpha = 0.08f), spotColor = Color.White.copy(alpha = 0.12f))
            .clip(shape)
            .background(SlabTokens.GlassFill)
            .border(SlabTokens.CardRimWidth, SlabTokens.GlassRim, shape)
            .background(
                Brush.verticalGradient(
                    0f to SlabTokens.Specular.copy(alpha = 0.22f),
                    0.18f to Color.Transparent,
                    1f to Color.Transparent,
                ),
            )
            .padding(SlabTokens.CardThickness),
        content = content,
    )
}

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassCard(modifier = modifier.fillMaxWidth(), content = content)
}
