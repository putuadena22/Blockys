package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BlokysLightColorScheme = lightColorScheme(
    primary = BlokysBlue,
    onPrimary = Color.White,
    primaryContainer = SkyBottom,
    onPrimaryContainer = BlokysNavyOutline,
    secondary = AcilYellow,
    onSecondary = BlokysNavyOutline,
    secondaryContainer = RewardGoldBg,
    onSecondaryContainer = BlokysNavyOutline,
    tertiary = QuestGreen,
    onTertiary = Color.White,
    background = SkyBottom,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BlokysBlue,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedBg,
    onErrorContainer = ErrorRed
)

val BlokysShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun BlokysTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BlokysLightColorScheme,
        typography = BlokysTypography,
        shapes = BlokysShapes,
        content = content
    )
}
