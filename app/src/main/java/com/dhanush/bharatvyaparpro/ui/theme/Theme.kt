package com.dhanush.bharatvyaparpro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0B1116)
val BgPanel = Color(0xFF121B22)
val BgCard = Color(0xFF17232C)
val BorderSlate = Color(0xFF263845)
val EmeraldPrimary = Color(0xFF10B981)
val GoldAccent = Color(0xFFF59E0B)
val SkyInfo = Color(0xFF38BDF8)
val RedLoss = Color(0xFFEF4444)
val TextPrimary = Color(0xFFEDF2F7)
val TextMuted = Color(0xFF94A3B8)

private val DarkFintechColors = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF032212),
    secondary = GoldAccent,
    onSecondary = Color(0xFF271700),
    tertiary = SkyInfo,
    background = BgDark,
    surface = BgPanel,
    surfaceVariant = BgCard,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextMuted,
    outline = BorderSlate,
    error = RedLoss
)

@Composable
fun BharatVyaparTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkFintechColors,
        content = content
    )
}
