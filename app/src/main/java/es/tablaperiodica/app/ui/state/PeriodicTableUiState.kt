/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.state

import androidx.compose.runtime.Immutable
import es.tablaperiodica.app.domain.calculation.GridCoordinate
import es.tablaperiodica.app.domain.calculation.PropertyRange
import es.tablaperiodica.app.domain.model.ConductivityElectricUnit
import es.tablaperiodica.app.domain.model.DatasetMetadata
import es.tablaperiodica.app.domain.model.DensityUnit
import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementBlock
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.EnergyUnit
import es.tablaperiodica.app.domain.model.PhysicalState
import es.tablaperiodica.app.domain.model.PtableTab
import es.tablaperiodica.app.domain.model.TemperatureUnit
import es.tablaperiodica.app.platform.PlatformCapabilities
import es.tablaperiodica.app.ui.theme.ThemeMode

/**
 * Modelo precalculado e inmutable por celda para renderizado fluido a 120 Hz.
 * Evita cálculos de estado físico, normalización logarítmica y formato durante el draw pass.
 */
@Immutable
data class ElementCellModel(
    val element: Element,
    val coordinate: GridCoordinate,
    val state: PhysicalState,
    val displayValue: String,
    val normalizedHeat: Float?,
    val isMissingValue: Boolean,
    val isHighlighted: Boolean,
    val isSelected: Boolean,
    val isCompared: Boolean,
    val contentDescriptionEs: String,
)

@Immutable
data class PeriodicTableUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val metadata: DatasetMetadata? = null,
    val elements: List<Element> = emptyList(),
    val cellModels: List<ElementCellModel> = emptyList(),
    val searchSuggestions: List<Element> = emptyList(),
    val activeTab: PtableTab = PtableTab.PROPERTIES,
    val activeProperty: ElementProperty = ElementProperty.SERIES,
    val ionizationLevel: Int = 1,
    val maxAvailableIonizationLevel: Int = 30,
    val propertyRange: PropertyRange? = null,
    val temperatureKelvin: Double = TemperatureUnit.STP_KELVIN,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.KELVIN,
    val densityUnit: DensityUnit = DensityUnit.G_CM3,
    val energyUnit: EnergyUnit = EnergyUnit.KJ_MOL,
    val electricUnit: ConductivityElectricUnit = ConductivityElectricUnit.S_M,
    val filterSeries: ElementSeries? = null,
    val filterBlock: ElementBlock? = null,
    val filterState: PhysicalState? = null,
    val discoveryTimelineEnabled: Boolean = false,
    val maxDiscoveryYear: Int = MAX_DISCOVERY_YEAR,
    val discoveredCount: Int = 118,
    val stateCounts: Map<PhysicalState, Int> = emptyMap(),
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val selectedAtomicNumber: Int? = null,
    val comparedAtomicNumber: Int? = null,
    val isComparisonOpen: Boolean = false,
    val wideLayout: Boolean = false,
    val controlsExpanded: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorBlindPalette: Boolean = false,
    val showSourcesDialog: Boolean = false,
    val capabilities: PlatformCapabilities = PlatformCapabilities(35),
) {
    val selectedElement: Element?
        get() = selectedAtomicNumber?.let { z -> elements.firstOrNull { it.atomicNumber == z } }

    val comparedElement: Element?
        get() = comparedAtomicNumber?.let { z -> elements.firstOrNull { it.atomicNumber == z } }

    val hasActiveFilters: Boolean
        get() = filterSeries != null ||
            filterBlock != null ||
            filterState != null ||
            searchQuery.isNotBlank() ||
            (discoveryTimelineEnabled && maxDiscoveryYear < MAX_DISCOVERY_YEAR)

    companion object {
        const val MIN_DISCOVERY_YEAR = -9000
        const val MAX_DISCOVERY_YEAR = 2016
    }
}
