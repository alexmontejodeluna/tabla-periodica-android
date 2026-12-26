/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.state

import es.tablaperiodica.app.domain.model.ConductivityElectricUnit
import es.tablaperiodica.app.domain.model.DensityUnit
import es.tablaperiodica.app.domain.model.ElementBlock
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.EnergyUnit
import es.tablaperiodica.app.domain.model.PhysicalState
import es.tablaperiodica.app.domain.model.PtableTab
import es.tablaperiodica.app.domain.model.TemperatureUnit
import es.tablaperiodica.app.ui.theme.ThemeMode

sealed interface PeriodicTableIntent {
    data class SelectTab(val tab: PtableTab) : PeriodicTableIntent
    data class SelectProperty(val property: ElementProperty) : PeriodicTableIntent
    data class SetIonizationLevel(val level: Int) : PeriodicTableIntent
    data class SetTemperatureKelvin(val kelvin: Double) : PeriodicTableIntent
    data class SetTemperatureInCurrentUnit(val value: Double) : PeriodicTableIntent
    data class SelectTemperatureUnit(val unit: TemperatureUnit) : PeriodicTableIntent
    data object ResetTemperatureToStp : PeriodicTableIntent
    data class SetDensityUnit(val unit: DensityUnit) : PeriodicTableIntent
    data class SetEnergyUnit(val unit: EnergyUnit) : PeriodicTableIntent
    data class SetElectricUnit(val unit: ConductivityElectricUnit) : PeriodicTableIntent
    data class ToggleSeriesFilter(val series: ElementSeries) : PeriodicTableIntent
    data class ToggleBlockFilter(val block: ElementBlock) : PeriodicTableIntent
    data class ToggleStateFilter(val state: PhysicalState) : PeriodicTableIntent
    data class SetDiscoveryTimelineEnabled(val enabled: Boolean) : PeriodicTableIntent
    data class SetMaxDiscoveryYear(val year: Int) : PeriodicTableIntent
    data object ClearAllFilters : PeriodicTableIntent
    data class SetSearchActive(val active: Boolean) : PeriodicTableIntent
    data class UpdateSearchQuery(val query: String) : PeriodicTableIntent
    data class SelectElement(val atomicNumber: Int?) : PeriodicTableIntent
    data class OpenComparison(val secondAtomicNumber: Int?) : PeriodicTableIntent
    data object CloseComparison : PeriodicTableIntent
    data class ToggleWideLayout(val wide: Boolean) : PeriodicTableIntent
    data class SetControlsExpanded(val expanded: Boolean) : PeriodicTableIntent
    data object CycleThemeMode : PeriodicTableIntent
    data class SetColorBlindPalette(val enabled: Boolean) : PeriodicTableIntent
    data class SetSourcesDialogVisible(val visible: Boolean) : PeriodicTableIntent
}
