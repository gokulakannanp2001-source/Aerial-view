package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SkydriftDarkColorScheme = darkColorScheme(
    primary = GlacierIce,
    onPrimary = ObsidianVoid,
    primaryContainer = GlacierDeep,
    onPrimaryContainer = SoftMist,
    secondary = ChampagneGold,
    onSecondary = ObsidianVoid,
    secondaryContainer = SlateGlass,
    onSecondaryContainer = ChampagneGold,
    tertiary = SuccessMint,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = SoftMist,
    surface = DeepNight,
    onSurface = SoftMist,
    surfaceVariant = CharcoalMist,
    onSurfaceVariant = MutedCloud,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = DeepNight,
    surfaceContainer = CharcoalMist,
    surfaceContainerHigh = SlateGlass,
    surfaceContainerHighest = BorderHairline,
    outline = BorderHairline,
    outlineVariant = SlateGlass,
    error = SoftRose,
    onError = ObsidianVoid
)

private val SkydriftShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SkydriftTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SkydriftDarkColorScheme,
        typography = SkydriftTypography,
        shapes = SkydriftShapes,
        content = content
    )
}
