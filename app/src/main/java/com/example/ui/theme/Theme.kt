package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val OrbitalColorScheme = darkColorScheme(
    primary = CyanPulse,
    onPrimary = SpaceAbyss,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = IceTextPrimary,
    secondary = EmeraldSafe,
    onSecondary = EmeraldInk,
    secondaryContainer = DeepEmeraldContainer,
    onSecondaryContainer = IceTextPrimary,
    tertiary = AmberDoor,
    onTertiary = AmberInk,
    error = CoralAlert,
    onError = CoralDeep,
    background = SpaceAbyss,
    onBackground = IceTextPrimary,
    surface = CardSlateSurface,
    onSurface = IceTextPrimary,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = IceTextSecondary,
    outline = IceBorder
)

private val OrbitalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ExtraccionOrbitalTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OrbitalColorScheme,
        typography = Typography,
        shapes = OrbitalShapes,
        content = content
    )
}
