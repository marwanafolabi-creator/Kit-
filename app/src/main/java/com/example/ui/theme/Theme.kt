package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ApexDarkColorScheme = darkColorScheme(
    primary = SolarGold,
    onPrimary = ObsidianAbyss,
    primaryContainer = SolarGoldDark,
    onPrimaryContainer = FrostWhite,
    secondary = ArcaneCyan,
    onSecondary = ObsidianAbyss,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = ArcaneCyan,
    tertiary = ArcaneViolet,
    onTertiary = ObsidianAbyss,
    tertiaryContainer = ObsidianCard,
    onTertiaryContainer = FrostWhite,
    background = ObsidianAbyss,
    onBackground = FrostWhite,
    surface = ObsidianSurface,
    onSurface = FrostWhite,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MistSlate,
    outline = ObsidianBorder,
    error = CrimsonPyro,
    onError = FrostWhite
)

val ApexShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ApexMonstresTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ApexDarkColorScheme,
        typography = Typography,
        shapes = ApexShapes,
        content = content
    )
}
