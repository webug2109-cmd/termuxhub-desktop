package app.slab.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

@Composable
fun MatrixRain(modifier: Modifier = Modifier, reducedMotion: Boolean = false) {
    var tick by remember { mutableFloatStateOf(0f) }
    val columns = remember { mutableListOf<RainCol>() }
    val sparks = remember { mutableListOf<Spark>() }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        while (true) {
            withFrameNanos { tick = it / 1_000_000f }
        }
    }

    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (columns.isEmpty() && w > 0f) {
            val count = (w / 18f).toInt().coerceAtLeast(8)
            repeat(count) {
                columns += RainCol(
                    y = Random.nextFloat() * h,
                    speed = 1.4f + Random.nextFloat() * 2.6f,
                    glyph = Random.nextInt(0, 8),
                )
            }
        }
        drawRect(Color(0xFF050506))
        columns.forEachIndexed { i, col ->
            if (!reducedMotion) {
                col.y += col.speed
                if (Random.nextFloat() > 0.96f) col.glyph = Random.nextInt(0, 8)
                if (col.y > h + 20f) {
                    col.y = -20f
                    col.speed = 1.4f + Random.nextFloat() * 2.6f
                }
            }
            val color = if (Random.nextFloat() > 0.94f) Color(0x59B4C8B4) else Color(0x73285A37)
            val x = i * 18f + 4f
            // 14px mono-like glyph marks, dim, behind content.
            drawRect(color, Offset(x, col.y), Size(8f, 2f))
            drawRect(color, Offset(x + 2f, col.y + 4f), Size(4f + col.glyph, 2f))
            drawRect(color.copy(alpha = 0.35f), Offset(x, col.y - 16f), Size(7f, 2f))
        }
        if (!reducedMotion && Random.nextFloat() > 0.82f) {
            sparks += Spark(
                x = Random.nextFloat() * w,
                y = Random.nextFloat() * h * 0.7f,
                vx = (Random.nextFloat() - 0.5f) * 1.6f,
                vy = -0.4f - Random.nextFloat() * 1.2f,
                life = 1f,
            )
        }
        sparks.removeAll { it.life <= 0f }
        sparks.forEach { spark ->
            if (!reducedMotion) {
                spark.x += spark.vx
                spark.y += spark.vy
                spark.life -= 0.018f
            }
            drawCircle(
                Color(0x66B4C8B4).copy(alpha = (spark.life * 0.35f).coerceAtLeast(0f)),
                1.6f,
                Offset(spark.x, spark.y),
            )
        }
        tick
    }
}

private class RainCol(var y: Float, var speed: Float, var glyph: Int)
private class Spark(var x: Float, var y: Float, val vx: Float, val vy: Float, var life: Float)
