package app.slab.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ToolIllustration(
    toolId: String,
    toolName: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val seed = (toolId + toolName).hashCode()
    Canvas(modifier.fillMaxSize()) {
        drawRect(Color(0xFF07070A))
        val cx = size.width / 2f
        val cy = size.height / 2f
        val kind = kotlin.math.abs(seed) % 6
        val glow = accent.copy(alpha = 0.85f)
        when (kind) {
            0 -> {
                drawCircle(Brush.radialGradient(listOf(glow, Color.Transparent), Offset(cx, cy), size.minDimension * 0.42f), size.minDimension * 0.28f, Offset(cx, cy))
                drawCircle(Color(0xFF121218), size.minDimension * 0.22f, Offset(cx, cy))
                drawCircle(glow, size.minDimension * 0.22f, Offset(cx, cy), style = Stroke(4f))
            }
            1 -> {
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF2A2A32), Color(0xFF101014))),
                    topLeft = Offset(cx - 54f, cy - 38f),
                    size = Size(108f, 76f),
                    cornerRadius = CornerRadius(16f, 16f),
                )
                drawRoundRect(glow, Offset(cx - 54f, cy - 38f), Size(108f, 76f), CornerRadius(16f, 16f), style = Stroke(3f))
            }
            2 -> {
                val path = Path().apply {
                    moveTo(cx, cy - 48f)
                    lineTo(cx + 42f, cy + 28f)
                    lineTo(cx - 42f, cy + 28f)
                    close()
                }
                drawPath(path, Color(0xFF16161C))
                drawPath(path, glow, style = Stroke(3.5f))
            }
            3 -> {
                drawCircle(Color(0xFF14141A), 46f, Offset(cx, cy))
                drawArc(glow, -40f, 240f, false, Offset(cx - 46f, cy - 46f), Size(92f, 92f), style = Stroke(5f))
                drawCircle(glow, 8f, Offset(cx + 18f, cy - 10f))
            }
            4 -> {
                for (i in 0 until 6) {
                    val a = Math.toRadians((i * 60 + seed % 30).toDouble())
                    val x = cx + cos(a).toFloat() * 36f
                    val y = cy + sin(a).toFloat() * 36f
                    drawCircle(Color(0xFF1A1A22), 12f, Offset(x, y))
                    drawCircle(glow, 12f, Offset(x, y), style = Stroke(2f))
                }
                drawCircle(glow, 10f, Offset(cx, cy))
            }
            else -> {
                drawRoundRect(Color(0xFF15151B), Offset(cx - 28f, cy - 50f), Size(56f, 100f), CornerRadius(10f, 10f))
                drawRoundRect(glow, Offset(cx - 28f, cy - 50f), Size(56f, 100f), CornerRadius(10f, 10f), style = Stroke(3f))
                drawCircle(glow, 7f, Offset(cx, cy + 32f))
            }
        }
    }
}
