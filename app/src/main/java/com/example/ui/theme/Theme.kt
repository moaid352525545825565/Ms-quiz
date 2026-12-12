package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MsQuizDarkScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = Color.Black,
    primaryContainer = ObsidianElevated,
    onPrimaryContainer = GoldSoft,
    secondary = GoldAmber,
    onSecondary = Color.Black,
    secondaryContainer = ObsidianCard,
    onSecondaryContainer = TextPrimary,
    tertiary = Level1Cyan,
    onTertiary = Color.Black,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    error = WrongRed,
    onError = Color.White,
    outline = GoldPrimary.copy(alpha = 0.45f),
    outlineVariant = Color.White.copy(alpha = 0.14f)
)

private val MsQuizShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MsQuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MsQuizDarkScheme,
        typography = AppTypography,
        shapes = MsQuizShapes,
        content = content
    )
}
