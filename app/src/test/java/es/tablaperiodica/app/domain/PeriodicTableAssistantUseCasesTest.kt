/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain

import es.tablaperiodica.app.data.repository.ElementRepository
import es.tablaperiodica.app.domain.model.AbundancePercentValues
import es.tablaperiodica.app.domain.model.AtomicRadiiPm
import es.tablaperiodica.app.domain.model.ConductivityValues
import es.tablaperiodica.app.domain.model.DatasetMetadata
import es.tablaperiodica.app.domain.model.ElasticModuliGpa
import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementBlock
import es.tablaperiodica.app.domain.model.ElementDataset
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.HardnessValues
import es.tablaperiodica.app.domain.model.ThermalHeatValues
import es.tablaperiodica.app.domain.usecase.PeriodicTableAssistantUseCases
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PeriodicTableAssistantUseCasesTest {

    private val fe = Element(
        atomicNumber = 26, symbol = "Fe", nameEs = "Hierro", nameEn = "Iron",
        atomicMass = 55.845, period = 4, group = 8, block = ElementBlock.D,
        series = ElementSeries.TRANSITION_METAL, isRadioactive = false,
        electronConfiguration = "[Ar] 3d6 4s2", shells = listOf(2, 8, 14, 2),
        oxidationStates = listOf(2, 3), electronegativityPauling = 1.83,
        electronAffinityKjMol = 14.57, ionizationEnergiesKjMol = listOf(762.47),
        meltingPointK = 1811.15, boilingPointK = 3134.15, densityGCm3 = 7.87,
        radiiPm = AtomicRadiiPm(156.0, 140.0, 116.0, 204.0),
        hardness = HardnessValues(490.0, 4.0, 608.0),
        elasticModuliGpa = ElasticModuliGpa(170.0, 82.0, 211.0),
        conductivity = ConductivityValues(80.4, 1.04e7),
        thermalHeat = ThermalHeatValues(449.0, 340.0, 13.8),
        abundancesPercent = AbundancePercentValues(0.109, 0.126, 19.0, 5.63, 2e-7, 0.006),
        discoveryYear = -5000, discoveryEra = "Antigüedad",
        wikipediaEsUrl = "https://es.wikipedia.org/wiki/Hierro",
    )

    private val hg = fe.copy(
        atomicNumber = 80, symbol = "Hg", nameEs = "Mercurio", nameEn = "Mercury",
        atomicMass = 200.59, period = 6, group = 12,
        electronegativityPauling = 2.0, meltingPointK = 234.32, boilingPointK = 629.77,
        densityGCm3 = 13.53,
    )

    private val fakeRepo = object : ElementRepository {
        private val dataset = ElementDataset(
            metadata = DatasetMetadata(1, "test", 2, "null -> N/A", emptyList()),
            elements = listOf(fe, hg),
        )
        override suspend fun getDataset() = dataset
        override suspend fun getAllElements() = dataset.elements
        override suspend fun getByAtomicNumber(atomicNumber: Int) = dataset.elements.firstOrNull { it.atomicNumber == atomicNumber }
        override suspend fun findByQuery(query: String) = dataset.elements.firstOrNull {
            it.symbol.equals(query, true) || it.nameEs.equals(query, true) || it.atomicNumber.toString() == query
        }
    }

    private val useCases = PeriodicTableAssistantUseCases(fakeRepo)

    @Test
    fun queryElementProperties_convertsUnitsAndHandlesMissing() = runTest {
        val found = useCases.queryElementProperties("Fe", "C")
        assertTrue(found.found)
        assertEquals("Hierro", found.nameEs)
        assertEquals("Sólido", found.physicalStateAtStpEs)
        assertTrue(found.meltingPointFormatted!!.contains("°C"))

        val missing = useCases.queryElementProperties("Vibranio", "K")
        assertFalse(missing.found)
    }

    @Test
    fun listElementsByState_filtersCorrectlyAtCelsius() = runTest {
        val liquids = useCases.listElementsByState(25.0, "C", "liquido")
        assertEquals(1, liquids.totalCount)
        assertEquals("Hg", liquids.items.first().symbol)
    }

    @Test
    fun compareElements_computesDeltas() = runTest {
        val cmp = useCases.compareElements("Fe", "Hg", 298.15)
        assertTrue(cmp.foundBoth)
        assertEquals("Fe", cmp.firstSymbol)
        assertEquals("Hg", cmp.secondSymbol)
        assertEquals(0.17, cmp.electronegativityDelta!!, 1e-4)
        assertTrue(cmp.summaryTextEs.contains("Hierro"))
        assertTrue(cmp.summaryTextEs.contains("Mercurio"))
    }
}
