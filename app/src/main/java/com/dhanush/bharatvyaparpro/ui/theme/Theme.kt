package com.dhanush.bharatvyaparpro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF080C12)
val BgPanel = Color(0xFF101722)
val BgCard = Color(0xFF161F2E)
val BgCardElevated = Color(0xFF1D283A)
val BorderSlate = Color(0xFF243247)
val BorderGold = Color(0xFF785A28)
val EmeraldPrimary = Color(0xFF10B981)
val EmeraldBright = Color(0xFF34D399)
val GoldAccent = Color(0xFFF59E0B)
val GoldChampagne = Color(0xFFFDE68A)
val SkyInfo = Color(0xFF38BDF8)
val PurpleRoyal = Color(0xFFA78BFA)
val RedLoss = Color(0xFFF43F5E)
val TextPrimary = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)

private val DarkFintechColors = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF022114),
    secondary = GoldAccent,
    onSecondary = Color(0xFF291800),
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
