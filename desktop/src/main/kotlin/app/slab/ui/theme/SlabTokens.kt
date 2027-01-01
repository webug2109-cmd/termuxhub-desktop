package app.slab.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * SLAB design tokens from the Dec 2026 brief.
 * Pure/near-black base, opaque dark card faces, white rims, category neon accents.
 */
object SlabTokens {
    val Bg = Color(0xFF050506)
    val Ink = Color(0xFFF4F4F6)
    val Muted = Color(0xFF9A9AA3)
    val Faint = Color(0xFF6C6C74)
    val White = Color(0xFFFFFFFF)
    val Line = Color(0x29FFFFFF)
    val CardTop = Color(0xFF1A1A20)
    val CardMid = Color(0xFF121216)
    val CardBot = Color(0xFF0C0C10)
    val Accent = White
    val OnAccent = Bg
    val Black = Bg
    val TextPrimary = Ink
    val TextSecondary = Muted
    val TextMuted = Faint
    val GlassFill = CardMid
    val GlassFillStrong = CardBot
    val GlassRim = Line
    val Specular = White
    val Danger = Color(0xFFFF2A3A)
    val Ember = Color(0xFFFF7A18)
    val Flare = Color(0xFFFFE14A)

    val CardWidth: Dp = 320.dp
    val CardHeight: Dp = 512.dp
    val CardRadius: Dp = 24.dp
    val CardPadding: Dp = 16.dp
    val CardRimWidth: Dp = 1.5.dp
    val CardThickness: Dp = 10.dp
}
