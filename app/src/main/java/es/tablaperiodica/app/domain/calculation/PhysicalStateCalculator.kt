/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.calculation

import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.PhysicalState

/**
 * Calcula el estado físico (sólido, líquido, gas o desconocido) de un elemento
 * a una temperatura dada en Kelvin (presión estándar 1 atm).
 */
object PhysicalStateCalculator {

    fun calculateState(element: Element, temperatureKelvin: Double): PhysicalState {
        return calculateState(
            meltingPointK = element.meltingPointK,
            boilingPointK = element.boilingPointK,
            temperatureKelvin = temperatureKelvin,
        )
    }

    fun calculateState(
        meltingPointK: Double?,
        boilingPointK: Double?,
        temperatureKelvin: Double,
    ): PhysicalState {
        val temp = temperatureKelvin.coerceAtLeast(0.0)
        return when {
            meltingPointK != null && boilingPointK != null -> {
                if (boilingPointK <= meltingPointK) {
                    // Sublimación a 1 atm (p. ej. As: boil 889.15 K < triple point 1090.15 K)
                    if (temp < boilingPointK) PhysicalState.SOLID else PhysicalState.GAS
                } else {
                    when {
                        temp < meltingPointK -> PhysicalState.SOLID
                        temp < boilingPointK -> PhysicalState.LIQUID
                        else -> PhysicalState.GAS
                    }
                }
            }
            meltingPointK != null -> {
                if (temp < meltingPointK) PhysicalState.SOLID else PhysicalState.UNKNOWN
            }
            boilingPointK != null -> {
                if (temp >= boilingPointK) PhysicalState.GAS else PhysicalState.UNKNOWN
            }
            else -> PhysicalState.UNKNOWN
        }
    }

    /** Cuenta cuántos elementos están en cada estado físico a una temperatura dada. */
    fun countByState(
        elements: List<Element>,
        temperatureKelvin: Double,
    ): Map<PhysicalState, Int> {
        val counts = mutableMapOf(
            PhysicalState.SOLID to 0,
            PhysicalState.LIQUID to 0,
            PhysicalState.GAS to 0,
            PhysicalState.UNKNOWN to 0,
        )
        for (element in elements) {
            val state = calculateState(element, temperatureKelvin)
            counts[state] = (counts[state] ?: 0) + 1
        }
        return counts
    }
}
