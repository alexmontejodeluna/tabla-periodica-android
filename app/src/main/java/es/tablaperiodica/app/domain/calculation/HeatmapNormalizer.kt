/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.calculation

import androidx.compose.runtime.Immutable
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@Immutable
data class PropertyRange(
    val min: Double,
    val max: Double,
    val isLogScale: Boolean,
)

/**
 * Normalización numérica pura (lineal y logarítmica) para mapas de calor y
 * cálculo de contraste WCAG 2.1 sin depender de `android.graphics`.
 */
object HeatmapNormalizer {

    fun computeRange(
        values: List<Double?>,
        preferLogScale: Boolean,
    ): PropertyRange? {
        val finite = values.filterNotNull().filter { it.isFinite() }
        if (finite.isEmpty()) return null

        // Solo usar escala logarítmica cuando todos los valores válidos son estrictamente positivos
        // y abarcan al menos ~1.5 órdenes de magnitud (o lo solicita la propiedad).
        val allPositive = finite.all { it > 0.0 }
        val useLog = preferLogScale && allPositive
        val minVal = finite.min()
        val maxVal = finite.max()
        return PropertyRange(
            min = minVal,
            max = maxVal,
            isLogScale = useLog && (maxVal / minVal) > 5.0,
        )
    }

    /**
     * Devuelve un valor normalizado en `[0f, 1f]`, o `null` si el dato es `N/A` / no finito.
     * Soporta valores negativos (p. ej. afinidad electrónica o años a. C.) en escala lineal
     * y hace fallback seguro en escala logarítmica si recibe valores <= 0.
     */
    fun normalize(value: Double?, range: PropertyRange?): Float? {
        if (value == null || !value.isFinite() || range == null) return null
        if (!range.min.isFinite() || !range.max.isFinite()) return null
        if (range.max <= range.min) return 0.5f

        val normalized = if (range.isLogScale && value > 0.0 && range.min > 0.0 && range.max > 0.0) {
            val lv = log10(value)
            val lMin = log10(range.min)
            val lMax = log10(range.max)
            val span = lMax - lMin
            if (span <= 0.0) 0.5 else (lv - lMin) / span
        } else {
            val span = range.max - range.min
            if (span <= 0.0) 0.5 else (value - range.min) / span
        }
        return normalized.toFloat().coerceIn(0f, 1f)
    }

    /**
     * Luminancia relativa WCAG 2.1 para componentes RGB sRGB en `[0f, 1f]`.
     */
    fun relativeLuminance(r: Float, g: Float, b: Float): Float {
        fun linearize(channel: Float): Double {
            val c = channel.coerceIn(0f, 1f).toDouble()
            return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return (0.2126 * linearize(r) + 0.7152 * linearize(g) + 0.0722 * linearize(b)).toFloat()
    }

    /**
     * Relación de contraste WCAG 2.1 entre dos luminancias relativas (`1.0` a `21.0`).
     */
    fun contrastRatio(l1: Float, l2: Float): Float {
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
