/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.platform.handoff

import android.os.Bundle
import android.os.PersistableBundle
import androidx.compose.runtime.Immutable
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.PtableTab
import es.tablaperiodica.app.domain.model.TemperatureUnit
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Carga útil mínima y libre de datos sensibles para continuar la sesión actual
 * entre dispositivos cercanos mediante la API Handoff de Android 17 (API 37+).
 */
@Immutable
data class HandoffSessionPayload(
    val activeTab: PtableTab = PtableTab.PROPERTIES,
    val activeProperty: ElementProperty = ElementProperty.SERIES,
    val ionizationLevel: Int = 1,
    val temperatureKelvin: Double = TemperatureUnit.STP_KELVIN,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.KELVIN,
    val selectedAtomicNumber: Int? = null,
    val comparedAtomicNumber: Int? = null,
    val wideLayout: Boolean = false,
    val colorBlindPalette: Boolean = false,
    val discoveryYearLimit: Int? = null,
) {
    /** Serialización pura a mapa clave-valor (testeable en JVM sin framework Android). */
    fun toKeyValues(): Map<String, String> = buildMap {
        put(KEY_ACTIVE_TAB, activeTab.name)
        put(KEY_ACTIVE_PROPERTY, activeProperty.name)
        put(KEY_IONIZATION_LEVEL, ionizationLevel.coerceAtLeast(1).toString())
        put(KEY_TEMPERATURE_K, temperatureKelvin.coerceIn(TemperatureUnit.MIN_KELVIN, TemperatureUnit.MAX_KELVIN).toString())
        put(KEY_TEMPERATURE_UNIT, temperatureUnit.name)
        selectedAtomicNumber?.let { put(KEY_SELECTED_Z, it.toString()) }
        comparedAtomicNumber?.let { put(KEY_COMPARED_Z, it.toString()) }
        put(KEY_WIDE_LAYOUT, wideLayout.toString())
        put(KEY_COLOR_BLIND, colorBlindPalette.toString())
        discoveryYearLimit?.let { put(KEY_DISCOVERY_LIMIT, it.toString()) }
    }

    /** Convierte el estado a `PersistableBundle` para `HandoffActivityData.Builder.setExtras`. */
    fun toPersistableBundle(): PersistableBundle = PersistableBundle().apply {
        toKeyValues().forEach { (key, value) -> putString(key, value) }
    }

    /** URI web de respaldo si el dispositivo receptor aún no tiene la app instalada. */
    fun buildFallbackWebUrl(selectedElementNameEs: String? = null): String {
        val base = "https://ptable.com/?lang=es#Propiedades"
        if (selectedElementNameEs.isNullOrBlank()) return base
        val encoded = URLEncoder.encode(selectedElementNameEs, StandardCharsets.UTF_8.name())
        return "https://ptable.com/?lang=es#Propiedades/$encoded"
    }

    companion object {
        const val KEY_ACTIVE_TAB = "tp_active_tab"
        const val KEY_ACTIVE_PROPERTY = "tp_active_property"
        const val KEY_IONIZATION_LEVEL = "tp_ionization_level"
        const val KEY_TEMPERATURE_K = "tp_temperature_k"
        const val KEY_TEMPERATURE_UNIT = "tp_temperature_unit"
        const val KEY_SELECTED_Z = "tp_selected_z"
        const val KEY_COMPARED_Z = "tp_compared_z"
        const val KEY_WIDE_LAYOUT = "tp_wide_layout"
        const val KEY_COLOR_BLIND = "tp_color_blind"
        const val KEY_DISCOVERY_LIMIT = "tp_discovery_limit"

        fun fromKeyValues(map: Map<String, String>): HandoffSessionPayload? {
            if (!map.containsKey(KEY_ACTIVE_PROPERTY) && !map.containsKey(KEY_TEMPERATURE_K)) {
                return null
            }
            val tab = map[KEY_ACTIVE_TAB]?.let { name ->
                PtableTab.entries.firstOrNull { it.name == name }
            } ?: PtableTab.PROPERTIES
            val property = map[KEY_ACTIVE_PROPERTY]?.let { name ->
                ElementProperty.entries.firstOrNull { it.name == name }
            } ?: ElementProperty.SERIES
            val tempUnit = map[KEY_TEMPERATURE_UNIT]?.let { name ->
                TemperatureUnit.entries.firstOrNull { it.name == name }
            } ?: TemperatureUnit.KELVIN
            val tempK = map[KEY_TEMPERATURE_K]?.toDoubleOrNull()?.coerceIn(
                TemperatureUnit.MIN_KELVIN,
                TemperatureUnit.MAX_KELVIN,
            ) ?: TemperatureUnit.STP_KELVIN
            val ionization = (map[KEY_IONIZATION_LEVEL]?.toIntOrNull() ?: 1).coerceAtLeast(1)
            val selectedZ = map[KEY_SELECTED_Z]?.toIntOrNull()?.takeIf { it in 1..118 }
            val comparedZ = map[KEY_COMPARED_Z]?.toIntOrNull()?.takeIf { it in 1..118 }
            val wide = map[KEY_WIDE_LAYOUT]?.toBooleanStrictOrNull() ?: false
            val colorBlind = map[KEY_COLOR_BLIND]?.toBooleanStrictOrNull() ?: false
            val yearLimit = map[KEY_DISCOVERY_LIMIT]?.toIntOrNull()

            return HandoffSessionPayload(
                activeTab = tab,
                activeProperty = property,
                ionizationLevel = ionization,
                temperatureKelvin = tempK,
                temperatureUnit = tempUnit,
                selectedAtomicNumber = selectedZ,
                comparedAtomicNumber = comparedZ,
                wideLayout = wide,
                colorBlindPalette = colorBlind,
                discoveryYearLimit = yearLimit,
            )
        }

        fun fromBundle(bundle: Bundle?): HandoffSessionPayload? {
            if (bundle == null || bundle.isEmpty) return null
            val map = buildMap {
                for (key in bundle.keySet()) {
                    val value = bundle.getString(key)
                    if (value != null) put(key, value)
                }
            }
            return fromKeyValues(map)
        }
    }
}
