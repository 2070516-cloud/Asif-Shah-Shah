package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShahDarkColorScheme = darkColorScheme(
    primary = PitchEmerald,
    onPrimary = OnEmerald,
    primaryContainer = DeepEmeraldContainer,
    onPrimaryContainer = PitchEmerald,
    secondary = BroadcastGold,
    onSecondary = ObsidianBg,
    secondaryContainer = DeepGoldContainer,
    onSecondaryContainer = BroadcastGold,
    tertiary = BoundarySky,
    onTertiary = ObsidianBg,
    error = WicketCrimson,
    onError = CrispWhite,
    errorContainer = DeepCrimsonContainer,
    onErrorContainer = WicketCrimson,
    background = ObsidianBg,
    onBackground = CrispWhite,
    surface = SlateSurface,
    onSurface = CrispWhite,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = CoolMuted,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = HighestSlate,
    outline = SubtleSlate,
    outlineVariant = HairlineBorder,
)

private val ShahShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShahSportsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShahDarkColorScheme,
        typography = ShahTypography,
        shapes = ShahShapes,
        content = content
    )
}
