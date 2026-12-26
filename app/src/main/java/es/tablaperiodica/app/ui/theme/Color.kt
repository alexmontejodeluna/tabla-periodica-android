/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.PhysicalState

enum class ThemeMode(val labelEs: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro"),
}

val AppLightColorScheme = lightColorScheme(
    primary = Color(0xFF0F4C81),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD5E6FA),
    onPrimaryContainer = Color(0xFF072642),
    secondary = Color(0xFF2B6B6B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE8E6),
    onSecondaryContainer = Color(0xFF0D3030),
    tertiary = Color(0xFF8C4A03),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCC0),
    onTertiaryContainer = Color(0xFF331800),
    background = Color(0xFFF6F8FB),
    onBackground = Color(0xFF141B24),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141B24),
    surfaceVariant = Color(0xFFE7ECF3),
    onSurfaceVariant = Color(0xFF424E5E),
    outline = Color(0xFF5D6A7B),
    outlineVariant = Color(0xFFD1D9E4),
)

val AppDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8CC5FF),
    onPrimary = Color(0xFF042D52),
    primaryContainer = Color(0xFF17456E),
    onPrimaryContainer = Color(0xFFD7E9FF),
    secondary = Color(0xFF88D1CC),
    onSecondary = Color(0xFF043735),
    secondaryContainer = Color(0xFF184F4D),
    onSecondaryContainer = Color(0xFFC8EFEA),
    tertiary = Color(0xFFFFB779),
    onTertiary = Color(0xFF4A2500),
    tertiaryContainer = Color(0xFF6B3700),
    onTertiaryContainer = Color(0xFFFFDCC0),
    background = Color(0xFF0E1319),
    onBackground = Color(0xFFE6ECF4),
    surface = Color(0xFF141B23),
    onSurface = Color(0xFFE6ECF4),
    surfaceVariant = Color(0xFF222C38),
    onSurfaceVariant = Color(0xFFB3C0CF),
    outline = Color(0xFF7E8C9E),
    outlineVariant = Color(0xFF323E4E),
)

/**
 * Paleta científica inspirada en Ptable (#Propiedades) con variante accesible
 * para daltonismo basada en tonos Okabe-Ito / Tol de alta separabilidad.
 */
object ScientificPalette {

    fun seriesColor(
        series: ElementSeries,
        darkTheme: Boolean,
        colorBlind: Boolean,
    ): Color = if (colorBlind) {
        if (darkTheme) colorBlindDarkSeries(series) else colorBlindLightSeries(series)
    } else {
        if (darkTheme) standardDarkSeries(series) else standardLightSeries(series)
    }

    private fun standardLightSeries(series: ElementSeries): Color = when (series) {
        ElementSeries.ALKALI_METAL -> Color(0xFFFF9B9B)
        ElementSeries.ALKALINE_EARTH_METAL -> Color(0xFFFFD089)
        ElementSeries.LANTHANIDE -> Color(0xFFFFB6E6)
        ElementSeries.ACTINIDE -> Color(0xFFF39AC2)
        ElementSeries.TRANSITION_METAL -> Color(0xFFF9E57B)
        ElementSeries.POST_TRANSITION_METAL -> Color(0xFF9EE4CE)
        ElementSeries.METALLOID -> Color(0xFFAAD99E)
        ElementSeries.REACTIVE_NONMETAL -> Color(0xFF8EC5FF)
        ElementSeries.NOBLE_GAS -> Color(0xFFCBB6FF)
        ElementSeries.UNKNOWN -> Color(0xFFD7DCE2)
    }

    private fun standardDarkSeries(series: ElementSeries): Color = when (series) {
        ElementSeries.ALKALI_METAL -> Color(0xFF7D2E33)
        ElementSeries.ALKALINE_EARTH_METAL -> Color(0xFF7C5114)
        ElementSeries.LANTHANIDE -> Color(0xFF733063)
        ElementSeries.ACTINIDE -> Color(0xFF6B2848)
        ElementSeries.TRANSITION_METAL -> Color(0xFF5D5318)
        ElementSeries.POST_TRANSITION_METAL -> Color(0xFF1F5D4E)
        ElementSeries.METALLOID -> Color(0xFF335E2B)
        ElementSeries.REACTIVE_NONMETAL -> Color(0xFF1F4B7A)
        ElementSeries.NOBLE_GAS -> Color(0xFF473678)
        ElementSeries.UNKNOWN -> Color(0xFF3B424C)
    }

    private fun colorBlindLightSeries(series: ElementSeries): Color = when (series) {
        ElementSeries.ALKALI_METAL -> Color(0xFFE69F00)
        ElementSeries.ALKALINE_EARTH_METAL -> Color(0xFFF0E442)
        ElementSeries.LANTHANIDE -> Color(0xFFCC79A7)
        ElementSeries.ACTINIDE -> Color(0xFFAA4499)
        ElementSeries.TRANSITION_METAL -> Color(0xFF56B4E9)
        ElementSeries.POST_TRANSITION_METAL -> Color(0xFF009E73)
        ElementSeries.METALLOID -> Color(0xFF88CCEE)
        ElementSeries.REACTIVE_NONMETAL -> Color(0xFF0072B2)
        ElementSeries.NOBLE_GAS -> Color(0xFFD55E00)
        ElementSeries.UNKNOWN -> Color(0xFFCBD2D9)
    }

    private fun colorBlindDarkSeries(series: ElementSeries): Color = when (series) {
        ElementSeries.ALKALI_METAL -> Color(0xFF9E6B00)
        ElementSeries.ALKALINE_EARTH_METAL -> Color(0xFF8F8614)
        ElementSeries.LANTHANIDE -> Color(0xFF87466B)
        ElementSeries.ACTINIDE -> Color(0xFF6C2661)
        ElementSeries.TRANSITION_METAL -> Color(0xFF1E6A94)
        ElementSeries.POST_TRANSITION_METAL -> Color(0xFF006B4E)
        ElementSeries.METALLOID -> Color(0xFF2B6F87)
        ElementSeries.REACTIVE_NONMETAL -> Color(0xFF004E7A)
        ElementSeries.NOBLE_GAS -> Color(0xFF944100)
        ElementSeries.UNKNOWN -> Color(0xFF3D4652)
    }

    fun stateBackground(
        state: PhysicalState,
        darkTheme: Boolean,
        colorBlind: Boolean,
    ): Color = if (colorBlind) {
        when (state) {
            PhysicalState.SOLID -> if (darkTheme) Color(0xFF243447) else Color(0xFFDCE7F3)
            PhysicalState.LIQUID -> if (darkTheme) Color(0xFF004E7A) else Color(0xFF6FB7E8)
            PhysicalState.GAS -> if (darkTheme) Color(0xFF944100) else Color(0xFFF6A560)
            PhysicalState.UNKNOWN -> if (darkTheme) Color(0xFF3C424D) else Color(0xFFD8DEE6)
        }
    } else {
        when (state) {
            PhysicalState.SOLID -> if (darkTheme) Color(0xFF2B3542) else Color(0xFFDCE3EC)
            PhysicalState.LIQUID -> if (darkTheme) Color(0xFF1B4F7A) else Color(0xFF8AC8FF)
            PhysicalState.GAS -> if (darkTheme) Color(0xFF7D2E33) else Color(0xFFFFA8A0)
            PhysicalState.UNKNOWN -> if (darkTheme) Color(0xFF3D3D42) else Color(0xFFE0E0E5)
        }
    }

    /** Color del texto/badge de estado físico en la celda (inspirado en los códigos de Ptable). */
    fun stateIndicatorColor(
        state: PhysicalState,
        darkTheme: Boolean,
        colorBlind: Boolean,
    ): Color = if (colorBlind) {
        when (state) {
            PhysicalState.SOLID -> if (darkTheme) Color(0xFFD9E3EF) else Color(0xFF1B2B3C)
            PhysicalState.LIQUID -> if (darkTheme) Color(0xFF6CC4FF) else Color(0xFF005587)
            PhysicalState.GAS -> if (darkTheme) Color(0xFFFFA04D) else Color(0xFF9E4400)
            PhysicalState.UNKNOWN -> if (darkTheme) Color(0xFFA8B3C2) else Color(0xFF566170)
        }
    } else {
        when (state) {
            PhysicalState.SOLID -> if (darkTheme) Color(0xFFE6ECF4) else Color(0xFF141B24)
            PhysicalState.LIQUID -> if (darkTheme) Color(0xFF64B5F6) else Color(0xFF0B5394)
            PhysicalState.GAS -> if (darkTheme) Color(0xFFFF8A80) else Color(0xFFB71C1C)
            PhysicalState.UNKNOWN -> if (darkTheme) Color(0xFFA9B2BE) else Color(0xFF5A6472)
        }
    }

    fun missingValueColor(darkTheme: Boolean): Color =
        if (darkTheme) Color(0xFF282E36) else Color(0xFFE6E9EE)

    /** Paradas del gradiente continuo para mapas de calor numéricos. */
    fun heatmapStops(colorBlind: Boolean): List<Color> = if (colorBlind) {
        // Escala perceptualmente uniforme inspirada en Viridis/Cividis
        listOf(
            Color(0xFF26406E),
            Color(0xFF28728E),
            Color(0xFF39A275),
            Color(0xFFA2C944),
            Color(0xFFFDE725),
        )
    } else {
        // Escala científica térmico-espectral clara y legible
        listOf(
            Color(0xFF2B6CB0),
            Color(0xFF38B2AC),
            Color(0xFFF6E05E),
            Color(0xFFED8936),
            Color(0xFFC53030),
        )
    }

    /** Interpola un color sobre el gradiente continuo para `t` en `[0f, 1f]`. */
    fun heatmapColor(t: Float, colorBlind: Boolean): Color {
        val stops = heatmapStops(colorBlind)
        val clamped = t.coerceIn(0f, 1f)
        val scaled = clamped * (stops.size - 1)
        val lower = scaled.toInt().coerceIn(0, stops.lastIndex)
        val upper = (lower + 1).coerceIn(0, stops.lastIndex)
        val fraction = scaled - lower
        return lerp(stops[lower], stops[upper], fraction)
    }
}
