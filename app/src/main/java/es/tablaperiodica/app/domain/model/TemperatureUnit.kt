/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.model

import java.util.Locale
import kotlin.math.abs

/**
 * Unidades de temperatura soportadas por la tabla y el panel de detalle.
 */
enum class TemperatureUnit(
    val symbol: String,
    val displayNameEs: String,
) {
    KELVIN("K", "Kelvin"),
    CELSIUS("°C", "Celsius"),
    FAHRENHEIT("°F", "Fahrenheit");

    val minValue: Double
        get() = fromKelvin(MIN_KELVIN)

    val maxValue: Double
        get() = fromKelvin(MAX_KELVIN)

    fun fromKelvin(kelvin: Double): Double = when (this) {
        KELVIN -> kelvin
        CELSIUS -> kelvin - 273.15
        FAHRENHEIT -> (kelvin - 273.15) * 9.0 / 5.0 + 32.0
    }

    fun toKelvin(value: Double): Double = when (this) {
        KELVIN -> value
        CELSIUS -> value + 273.15
        FAHRENHEIT -> (value - 32.0) * 5.0 / 9.0 + 273.15
    }

    fun formatValue(kelvin: Double, decimals: Int = 1): String {
        val converted = fromKelvin(kelvin)
        val rounded = if (decimals == 0) {
            String.format(Locale.ROOT, "%.0f", converted)
        } else {
            String.format(Locale.ROOT, "%.${decimals}f", converted).trimEnd('0').trimEnd('.')
        }
        return if (rounded == "-0") "0" else rounded
    }

    fun formatWithUnit(kelvin: Double, decimals: Int = 1): String =
        "${formatValue(kelvin, decimals)} $symbol"

    fun formatCompact(kelvin: Double): String {
        val converted = fromKelvin(kelvin)
        return when {
            abs(converted) >= 1000.0 -> String.format(Locale.ROOT, "%.0f", converted)
            abs(converted) >= 100.0 -> String.format(Locale.ROOT, "%.0f", converted)
            abs(converted) >= 10.0 -> String.format(Locale.ROOT, "%.1f", converted).trimEnd('0').trimEnd('.')
            else -> String.format(Locale.ROOT, "%.2f", converted).trimEnd('0').trimEnd('.')
        }
    }

    companion object {
        const val MIN_KELVIN = 0.0
        const val MAX_KELVIN = 6000.0
        const val STP_KELVIN = 298.15

        fun fromCode(code: String): TemperatureUnit = when (code.trim().uppercase(Locale.ROOT)) {
            "C", "°C", "CELSIUS" -> CELSIUS
            "F", "°F", "FAHRENHEIT" -> FAHRENHEIT
            else -> KELVIN
        }
    }
}
