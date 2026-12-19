package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = BlushContainer,
    onPrimaryContainer = TerracottaDark,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = DeepSage,
    tertiary = AntiqueGoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = DeepGold,
    background = LinenBackground,
    onBackground = EspressoInk,
    surface = WarmIvorySurface,
    onSurface = EspressoInk,
    surfaceVariant = SandstoneSurfaceVariant,
    onSurfaceVariant = WarmTaupe,
    surfaceContainerLowest = WarmSurfaceContainerLowest,
    surfaceContainerLow = WarmSurfaceContainerLow,
    surfaceContainer = WarmSurfaceContainer,
    surfaceContainerHigh = WarmSurfaceContainerHigh,
    surfaceContainerHighest = WarmSurfaceContainerHighest,
    outline = SoftOutline,
    outlineVariant = SubtleOutlineVariant,
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF5C1515)
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftRosePrimary,
    onPrimary = Color(0xFF421A16),
    primaryContainer = DarkRoseContainer,
    onPrimaryContainer = BlushContainer,
    secondary = SoftSageDark,
    onSecondary = Color(0xFF1D2E1A),
    secondaryContainer = DarkSageContainer,
    onSecondaryContainer = SageContainer,
    tertiary = SoftGoldDark,
    onTertiary = Color(0xFF332106),
    tertiaryContainer = DarkGoldContainer,
    onTertiaryContainer = GoldContainer,
    background = CocoaBackground,
    onBackground = CreamText,
    surface = CocoaSurface,
    onSurface = CreamText,
    surfaceVariant = CocoaSurfaceVariant,
    onSurfaceVariant = MutedCream,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = CocoaOutline,
    outlineVariant = CocoaSurfaceVariant,
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NousDeuxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
