/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.theme

import androidx.compose.ui.graphics.Color
import es.tablaperiodica.app.domain.calculation.HeatmapNormalizer

private val DarkTextInk = Color(0xFF10151C)
private val LightTextInk = Color(0xFFFFFFFF)

/**
 * Selecciona automáticamente texto oscuro o claro garantizando el mayor contraste WCAG 2.1
 * sobre cualquier fondo coloreado de la tabla periódica o del mapa de calor.
 */
fun accessibleOnColor(background: Color): Color {
    val bgLum = HeatmapNormalizer.relativeLuminance(background.red, background.green, background.blue)
    val darkLum = HeatmapNormalizer.relativeLuminance(DarkTextInk.red, DarkTextInk.green, DarkTextInk.blue)
    val lightLum = HeatmapNormalizer.relativeLuminance(LightTextInk.red, LightTextInk.green, LightTextInk.blue)
    val contrastDark = HeatmapNormalizer.contrastRatio(bgLum, darkLum)
    val contrastLight = HeatmapNormalizer.contrastRatio(bgLum, lightLum)
    return if (contrastDark >= contrastLight) DarkTextInk else LightTextInk
}
