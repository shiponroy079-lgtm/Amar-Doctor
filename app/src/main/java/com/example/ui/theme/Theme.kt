package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = MintContainer,
    onPrimaryContainer = EmeraldDeep,
    secondary = AccentTeal,
    onSecondary = Color.White,
    secondaryContainer = MintSoft,
    onSecondaryContainer = InkDark,
    tertiary = EmeraldBright,
    onTertiary = Color.White,
    background = CanvasWhite,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = MintSoft,
    onSurfaceVariant = InkMuted,
    outline = MintBorder,
    outlineVariant = Color(0xFFE1EFE7),
    error = StatusCancelledFg,
    onError = Color.White,
    errorContainer = StatusCancelledBg,
    onErrorContainer = StatusCancelledFg,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NoakhaliHealthTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
