package app.slab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.unit.sp

val OutfitFamily = FontFamily(
    Font("fonts/Outfit-Regular.ttf", FontWeight.Normal),
    Font("fonts/Outfit-Medium.ttf", FontWeight.Medium),
    Font("fonts/Outfit-SemiBold.ttf", FontWeight.SemiBold),
    Font("fonts/Outfit-Bold.ttf", FontWeight.Bold),
)

val PlexMonoFamily = FontFamily(
    Font("fonts/IBMPlexMono-Regular.otf", FontWeight.Normal),
    Font("fonts/IBMPlexMono-Medium.otf", FontWeight.Medium),
)

private val DarkScheme = darkColorScheme(
    primary = SlabTokens.Accent,
    onPrimary = SlabTokens.OnAccent,
    background = SlabTokens.Bg,
    onBackground = SlabTokens.Ink,
    surface = SlabTokens.CardMid,
    onSurface = SlabTokens.Ink,
    onSurfaceVariant = SlabTokens.Muted,
    outline = SlabTokens.Line,
    error = SlabTokens.Danger,
)

private val SlabTypography = Typography(
    headlineSmall = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.SemiBold, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    bodyLarge = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = OutfitFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp),
)

@Composable
fun SlabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = SlabTypography,
        content = content,
    )
}
