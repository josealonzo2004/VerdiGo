package com.example.verdigo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores principales de VerdiGo (basados en el logo)
private val VerdiGoGreenDark = Color(0xFF1B5E20)
private val VerdiGoGreen = Color(0xFF2E7D32)
private val VerdiGoGreenLight = Color(0xFF558B2F)
private val VerdiGoYellow = Color(0xFFCDDC39)
private val TextDark = Color(0xFF212121)
private val TextLight = Color(0xFF757575)
private val BackgroundLight = Color(0xFFFAFAFA)

private val ColorScheme = lightColorScheme(
    primary = VerdiGoGreen,
    onPrimary = Color.White,
    primaryContainer = VerdiGoGreenLight,
    onPrimaryContainer = Color.White,
    secondary = VerdiGoYellow,
    onSecondary = Color.Black,
    secondaryContainer = VerdiGoGreenLight,
    onSecondaryContainer = Color.White,
    tertiary = VerdiGoGreenDark,
    onTertiary = Color.White,
    tertiaryContainer = VerdiGoGreenLight,
    onTertiaryContainer = Color.White,
    error = Color(0xFFB71C1C),
    onError = Color.White,
    background = BackgroundLight,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = TextLight,
    outline = Color(0xFFBDBDBD)
)

@Composable
fun VerdiGoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = VerdiGoTypography,
        content = content
    )
}