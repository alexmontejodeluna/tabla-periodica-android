/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val LocalIsDarkTheme = staticCompositionLocalOf { false }
val LocalColorBlindPalette = staticCompositionLocalOf { false }

/**
 * Tema Material 3 Expressive uniforme desde Android 15 (API 35) hasta Android 17 (API 37),
 * preservando la claridad cromática científica (sin alterar las series con dynamic color del fondo).
 */
@Composable
fun TablaPeriodicaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    colorBlindPalette: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (isDark) AppDarkColorScheme else AppLightColorScheme

    CompositionLocalProvider(
        LocalIsDarkTheme provides isDark,
        LocalColorBlindPalette provides colorBlindPalette,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = AppShapes,
            typography = AppTypography,
            content = content,
        )
    }
}
