/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui

import androidx.lifecycle.SavedStateHandle
import es.tablaperiodica.app.data.repository.ElementRepository
import es.tablaperiodica.app.domain.model.AbundancePercentValues
import es.tablaperiodica.app.domain.model.AtomicRadiiPm
import es.tablaperiodica.app.domain.model.ConductivityValues
import es.tablaperiodica.app.domain.model.DatasetMetadata
import es.tablaperiodica.app.domain.model.ElasticModuliGpa
import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementBlock
import es.tablaperiodica.app.domain.model.ElementDataset
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.HardnessValues
import es.tablaperiodica.app.domain.model.PhysicalState
import es.tablaperiodica.app.domain.model.TemperatureUnit
import es.tablaperiodica.app.domain.model.ThermalHeatValues
import es.tablaperiodica.app.platform.PlatformCapabilities
import es.tablaperiodica.app.ui.state.PeriodicTableIntent
import es.tablaperiodica.app.ui.state.PeriodicTableViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PeriodicTableViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val elements = listOf(
        Element(
            atomicNumber = 26, symbol = "Fe", nameEs = "Hierro", nameEn = "Iron",
            atomicMass = 55.845, period = 4, group = 8, block = ElementBlock.D,
            series = ElementSeries.TRANSITION_METAL, isRadioactive = false,
            electronConfiguration = "[Ar] 3d6 4s2", shells = listOf(2, 8, 14, 2),
            oxidationStates = listOf(2, 3), electronegativityPauling = 1.83,
            electronAffinityKjMol = 14.57, ionizationEnergiesKjMol = listOf(762.47, 1561.9),
            meltingPointK = 1811.15, boilingPointK = 3134.15, densityGCm3 = 7.87,
            radiiPm = AtomicRadiiPm(156.0, 140.0, 116.0, 204.0),
            hardness = HardnessValues(490.0, 4.0, 608.0),
            elasticModuliGpa = ElasticModuliGpa(170.0, 82.0, 211.0),
            conductivity = ConductivityValues(80.4, 1.04e7),
            thermalHeat = ThermalHeatValues(449.0, 340.0, 13.8),
            abundancesPercent = AbundancePercentValues(0.109, 0.126, 19.0, 5.63, 2e-7, 0.006),
            discoveryYear = -5000, discoveryEra = "Antigüedad",
            wikipediaEsUrl = "https://es.wikipedia.org/wiki/Hierro",
        ),
        Element(
            atomicNumber = 29, symbol = "Cu", nameEs = "Cobre", nameEn = "Copper",
            atomicMass = 63.546, period = 4, group = 11, block = ElementBlock.D,
            series = ElementSeries.TRANSITION_METAL, isRadioactive = false,
            electronConfiguration = "[Ar] 3d10 4s1", shells = listOf(2, 8, 18, 1),
            oxidationStates = listOf(1, 2), electronegativityPauling = 1.9,
            electronAffinityKjMol = 118.4, ionizationEnergiesKjMol = listOf(745.48, 1957.9),
            meltingPointK = 1357.77, boilingPointK = 2833.15, densityGCm3 = 8.96,
            radiiPm = AtomicRadiiPm(145.0, 135.0, 112.0, 196.0),
            hardness = HardnessValues(874.0, 3.0, 369.0),
            elasticModuliGpa = ElasticModuliGpa(140.0, 48.0, 130.0),
            conductivity = ConductivityValues(401.0, 5.96e7),
            thermalHeat = ThermalHeatValues(385.0, 300.0, 13.1),
            abundancesPercent = AbundancePercentValues(null, 0.0001, 0.013, 0.006, 2.5e-8, 0.0001),
            discoveryYear = -9000, discoveryEra = "Antigüedad",
            wikipediaEsUrl = "https://es.wikipedia.org/wiki/Cobre",
        ),
    )

    private val repo = object : ElementRepository {
        private val dataset = ElementDataset(
            DatasetMetadata(1, "test", 2, "null->N/A", emptyList()),
            elements,
        )
        override suspend fun getDataset() = dataset
        override suspend fun getAllElements() = elements
        override suspend fun getByAtomicNumber(atomicNumber: Int) = elements.firstOrNull { it.atomicNumber == atomicNumber }
        override suspend fun findByQuery(query: String) = elements.firstOrNull { it.symbol.equals(query, true) }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun intents_updateDerivedStateAndPersistInSavedStateHandle() = runTest {
        val handle = SavedStateHandle()
        val vm = PeriodicTableViewModel(repo, handle, PlatformCapabilities(37))
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isLoading)
        assertEquals(2, vm.uiState.value.cellModels.size)

        vm.onIntent(PeriodicTableIntent.SelectTemperatureUnit(TemperatureUnit.CELSIUS))
        vm.onIntent(PeriodicTableIntent.SetTemperatureInCurrentUnit(1200.0)) // 1473.15 K -> Cu liquid, Fe solid
        val stateAfterTemp = vm.uiState.value
        assertEquals(PhysicalState.SOLID, stateAfterTemp.cellModels.first { it.element.atomicNumber == 26 }.state)
        assertEquals(PhysicalState.LIQUID, stateAfterTemp.cellModels.first { it.element.atomicNumber == 29 }.state)

        vm.onIntent(PeriodicTableIntent.SelectProperty(ElementProperty.IONIZATION_ENERGY))
        vm.onIntent(PeriodicTableIntent.SetIonizationLevel(2))
        vm.onIntent(PeriodicTableIntent.SelectElement(26))
        vm.onIntent(PeriodicTableIntent.OpenComparison(29))

        val exported = vm.exportHandoffPayload()
        assertEquals(ElementProperty.IONIZATION_ENERGY, exported.activeProperty)
        assertEquals(2, exported.ionizationLevel)
        assertEquals(26, exported.selectedAtomicNumber)
        assertEquals(29, exported.comparedAtomicNumber)
        assertTrue(vm.uiState.value.isComparisonOpen)
    }
}
