package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PinkPrimary,
    onPrimary = Color.White,
    primaryContainer = PinkContainer,
    onPrimaryContainer = PinkOnContainer,

    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = SageOnContainer,

    tertiary = PeachTertiary,
    onTertiary = Color.White,
    tertiaryContainer = PeachContainer,
    onTertiaryContainer = PeachOnContainer,

    background = BlushBackground,
    onBackground = InkText,
    surface = BlushBackground,
    onSurface = InkText,
    surfaceVariant = BlushCard,
    onSurfaceVariant = InkVariant,
    surfaceContainerHighest = BlushCard,
    outline = OutlineRose
)

@Composable
fun TernakkuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}