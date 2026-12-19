package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WarRoomColorScheme = darkColorScheme(
    primary = MwrPrimary,
    onPrimary = MwrBackground,
    primaryContainer = MwrPrimaryContainer,
    onPrimaryContainer = MwrAccent,
    secondary = MwrAccent,
    onSecondary = MwrBackground,
    secondaryContainer = MwrCardElevated,
    onSecondaryContainer = MwrTextPrimary,
    tertiary = MwrInfo,
    onTertiary = MwrBackground,
    tertiaryContainer = MwrInfoContainer,
    onTertiaryContainer = MwrInfo,
    background = MwrBackground,
    onBackground = MwrTextPrimary,
    surface = MwrSurface,
    onSurface = MwrTextPrimary,
    surfaceVariant = MwrCard,
    onSurfaceVariant = MwrTextSecondary,
    surfaceContainerLowest = MwrBackground,
    surfaceContainerLow = MwrSurface,
    surfaceContainer = MwrCard,
    surfaceContainerHigh = MwrCardElevated,
    surfaceContainerHighest = MwrBorder,
    outline = MwrBorder,
    outlineVariant = MwrBorderSubtle,
    error = MwrError,
    onError = MwrBackground,
    errorContainer = MwrErrorContainer,
    onErrorContainer = MwrError
)

val WarRoomShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MathsWarRoomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarRoomColorScheme,
        typography = AppTypography,
        shapes = WarRoomShapes,
        content = content
    )
}
