/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain

import es.tablaperiodica.app.domain.calculation.PhysicalStateCalculator
import es.tablaperiodica.app.domain.model.PhysicalState
import es.tablaperiodica.app.domain.model.TemperatureUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class PhysicalStateCalculatorTest {

    @Test
    fun iron_transitionsFromSolidToLiquidToGas() {
        val melt = 1811.15
        val boil = 3134.15
        assertEquals(PhysicalState.SOLID, PhysicalStateCalculator.calculateState(melt, boil, 298.15))
        assertEquals(PhysicalState.LIQUID, PhysicalStateCalculator.calculateState(melt, boil, 1811.15))
        assertEquals(PhysicalState.LIQUID, PhysicalStateCalculator.calculateState(melt, boil, 2500.0))
        assertEquals(PhysicalState.GAS, PhysicalStateCalculator.calculateState(melt, boil, 3134.15))
        assertEquals(PhysicalState.GAS, PhysicalStateCalculator.calculateState(melt, boil, 6000.0))
    }

    @Test
    fun bromineAndMercury_areLiquidAtStp() {
        assertEquals(PhysicalState.LIQUID, PhysicalStateCalculator.calculateState(265.95, 331.95, 298.15))
        assertEquals(PhysicalState.LIQUID, PhysicalStateCalculator.calculateState(234.32, 629.77, 298.15))
    }

    @Test
    fun arsenic_sublimatesWhenBoilingBelowMelting() {
        val melt = 1090.15
        val boil = 889.15
        assertEquals(PhysicalState.SOLID, PhysicalStateCalculator.calculateState(melt, boil, 800.0))
        assertEquals(PhysicalState.GAS, PhysicalStateCalculator.calculateState(melt, boil, 900.0))
    }

    @Test
    fun heliumWithoutMeltingAt1Atm_isUnknownBelowBoilAndGasAbove() {
        assertEquals(PhysicalState.UNKNOWN, PhysicalStateCalculator.calculateState(null, 4.22, 0.0))
        assertEquals(PhysicalState.GAS, PhysicalStateCalculator.calculateState(null, 4.22, 298.15))
    }

    @Test
    fun unknownPhaseData_returnsUnknown() {
        assertEquals(PhysicalState.UNKNOWN, PhysicalStateCalculator.calculateState(null, null, 298.15))
        assertEquals(PhysicalState.SOLID, PhysicalStateCalculator.calculateState(700.0, null, 300.0))
        assertEquals(PhysicalState.UNKNOWN, PhysicalStateCalculator.calculateState(700.0, null, 800.0))
    }

    @Test
    fun negativeKelvin_isClampedToAbsoluteZero() {
        assertEquals(PhysicalState.SOLID, PhysicalStateCalculator.calculateState(13.99, 20.27, -50.0))
    }

    @Test
    fun temperatureUnitConversions_areAccurateRoundTrip() {
        val stp = 298.15
        assertEquals(25.0, TemperatureUnit.CELSIUS.fromKelvin(stp), 1e-6)
        assertEquals(77.0, TemperatureUnit.FAHRENHEIT.fromKelvin(stp), 1e-6)
        assertEquals(stp, TemperatureUnit.CELSIUS.toKelvin(25.0), 1e-6)
        assertEquals(stp, TemperatureUnit.FAHRENHEIT.toKelvin(77.0), 1e-6)
        assertEquals(0.0, TemperatureUnit.KELVIN.fromKelvin(0.0), 1e-6)
        assertEquals(-273.15, TemperatureUnit.CELSIUS.fromKelvin(0.0), 1e-6)
        assertEquals(-459.67, TemperatureUnit.FAHRENHEIT.fromKelvin(0.0), 1e-4)
    }
}
