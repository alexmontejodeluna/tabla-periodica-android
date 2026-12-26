/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain

import es.tablaperiodica.app.domain.calculation.ElementFilterEngine
import es.tablaperiodica.app.domain.model.AbundancePercentValues
import es.tablaperiodica.app.domain.model.AtomicRadiiPm
import es.tablaperiodica.app.domain.model.ConductivityValues
import es.tablaperiodica.app.domain.model.ElasticModuliGpa
import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementBlock
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.HardnessValues
import es.tablaperiodica.app.domain.model.PhysicalState
import es.tablaperiodica.app.domain.model.ThermalHeatValues
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ElementSearchAndFilterTest {

    private val sample = listOf(
        testElement(1, "H", "Hidrógeno", "Hydrogen", 1, 1, ElementBlock.S, ElementSeries.REACTIVE_NONMETAL, 1766),
        testElement(26, "Fe", "Hierro", "Iron", 4, 8, ElementBlock.D, ElementSeries.TRANSITION_METAL, -5000),
        testElement(74, "W", "Wolframio", "Tungsten", 6, 6, ElementBlock.D, ElementSeries.TRANSITION_METAL, 1783),
        testElement(80, "Hg", "Mercurio", "Mercury", 6, 12, ElementBlock.D, ElementSeries.TRANSITION_METAL, -1500),
    )

    @Test
    fun search_ignoresAccentsAndCaseAndSupportsSpanishAliases() {
        assertEquals(1, ElementFilterEngine.findBestMatch(sample, "hidrogeno")?.atomicNumber)
        assertEquals(26, ElementFilterEngine.findBestMatch(sample, "fe")?.atomicNumber)
        assertEquals(26, ElementFilterEngine.findBestMatch(sample, "26")?.atomicNumber)
        assertEquals(74, ElementFilterEngine.findBestMatch(sample, "tungsteno")?.atomicNumber)
        assertEquals(80, ElementFilterEngine.findBestMatch(sample, "azogue")?.atomicNumber)
    }

    @Test
    fun highlightFilters_combineSeriesBlockStateAndTimeline() {
        val iron = sample[1]
        assertTrue(
            ElementFilterEngine.isHighlighted(
                element = iron,
                state = PhysicalState.SOLID,
                filterSeries = ElementSeries.TRANSITION_METAL,
                filterBlock = ElementBlock.D,
                filterState = PhysicalState.SOLID,
                maxDiscoveryYear = 1800,
                searchQuery = "",
            ),
        )
        assertFalse(
            ElementFilterEngine.isHighlighted(
                element = sample[2], // Wolframio 1783
                state = PhysicalState.SOLID,
                filterSeries = null,
                filterBlock = null,
                filterState = null,
                maxDiscoveryYear = 1750,
                searchQuery = "",
            ),
        )
        assertFalse(
            ElementFilterEngine.isHighlighted(
                element = iron,
                state = PhysicalState.LIQUID,
                filterSeries = null,
                filterBlock = null,
                filterState = PhysicalState.SOLID,
                maxDiscoveryYear = null,
                searchQuery = "",
            ),
        )
    }

    private fun testElement(
        z: Int,
        symbol: String,
        nameEs: String,
        nameEn: String,
        period: Int,
        group: Int?,
        block: ElementBlock,
        series: ElementSeries,
        year: Int?,
    ) = Element(
        atomicNumber = z,
        symbol = symbol,
        nameEs = nameEs,
        nameEn = nameEn,
        atomicMass = null,
        period = period,
        group = group,
        block = block,
        series = series,
        isRadioactive = false,
        electronConfiguration = null,
        shells = emptyList(),
        oxidationStates = emptyList(),
        electronegativityPauling = null,
        electronAffinityKjMol = null,
        ionizationEnergiesKjMol = emptyList(),
        meltingPointK = null,
        boilingPointK = null,
        densityGCm3 = null,
        radiiPm = AtomicRadiiPm(null, null, null, null),
        hardness = HardnessValues(null, null, null),
        elasticModuliGpa = ElasticModuliGpa(null, null, null),
        conductivity = ConductivityValues(null, null),
        thermalHeat = ThermalHeatValues(null, null, null),
        abundancesPercent = AbundancePercentValues(null, null, null, null, null, null),
        discoveryYear = year,
        discoveryEra = null,
        wikipediaEsUrl = "https://es.wikipedia.org/wiki/$nameEs",
    )
}
