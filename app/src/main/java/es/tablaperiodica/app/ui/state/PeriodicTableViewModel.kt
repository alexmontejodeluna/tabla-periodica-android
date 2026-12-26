/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import es.tablaperiodica.app.TablaPeriodicaApp
import es.tablaperiodica.app.data.repository.ElementRepository
import es.tablaperiodica.app.domain.calculation.ElementFilterEngine
import es.tablaperiodica.app.domain.calculation.HeatmapNormalizer
import es.tablaperiodica.app.domain.calculation.PhysicalStateCalculator
import es.tablaperiodica.app.domain.calculation.TableLayoutCalculator
import es.tablaperiodica.app.domain.model.ConductivityElectricUnit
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
import es.tablaperiodica.app.platform.handoff.HandoffSessionPayload
import es.tablaperiodica.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel unidireccional (MVI) con `StateFlow` y persistencia automática en `SavedStateHandle`
 * para cambios de configuración, multiventana, muerte de proceso y Handoff (API 37+).
 */
class PeriodicTableViewModel(
    private val repository: ElementRepository,
    private val savedStateHandle: SavedStateHandle,
    private val capabilities: PlatformCapabilities = PlatformCapabilities.current(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(restoreInitialState())
    val uiState: StateFlow<PeriodicTableUiState> = _uiState.asStateFlow()

    init {
        loadElements()
    }

    private fun restoreInitialState(): PeriodicTableUiState {
        val tab = savedStateHandle.get<String>(KEY_TAB)?.let { name ->
            PtableTab.entries.firstOrNull { it.name == name }
        } ?: PtableTab.PROPERTIES
        val prop = savedStateHandle.get<String>(KEY_PROPERTY)?.let { name ->
            ElementProperty.entries.firstOrNull { it.name == name }
        } ?: ElementProperty.SERIES
        val tempUnit = savedStateHandle.get<String>(KEY_TEMP_UNIT)?.let { name ->
            TemperatureUnit.entries.firstOrNull { it.name == name }
        } ?: TemperatureUnit.KELVIN
        val tempK = (savedStateHandle.get<Double>(KEY_TEMP_K) ?: TemperatureUnit.STP_KELVIN)
            .coerceIn(TemperatureUnit.MIN_KELVIN, TemperatureUnit.MAX_KELVIN)
        val ionLevel = (savedStateHandle.get<Int>(KEY_ION_LEVEL) ?: 1).coerceAtLeast(1)
        val selectedZ = savedStateHandle.get<Int>(KEY_SELECTED_Z)?.takeIf { it in 1..118 }
        val comparedZ = savedStateHandle.get<Int>(KEY_COMPARED_Z)?.takeIf { it in 1..118 }
        val wide = savedStateHandle.get<Boolean>(KEY_WIDE_LAYOUT) ?: false
        val colorBlind = savedStateHandle.get<Boolean>(KEY_COLOR_BLIND) ?: false
        val themeMode = savedStateHandle.get<String>(KEY_THEME_MODE)?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.SYSTEM
        val timelineEnabled = savedStateHandle.get<Boolean>(KEY_TIMELINE_ENABLED) ?: false
        val maxYear = (savedStateHandle.get<Int>(KEY_MAX_YEAR) ?: PeriodicTableUiState.MAX_DISCOVERY_YEAR)
            .coerceIn(PeriodicTableUiState.MIN_DISCOVERY_YEAR, PeriodicTableUiState.MAX_DISCOVERY_YEAR)

        return PeriodicTableUiState(
            activeTab = tab,
            activeProperty = prop,
            ionizationLevel = ionLevel,
            temperatureKelvin = tempK,
            temperatureUnit = tempUnit,
            selectedAtomicNumber = selectedZ,
            comparedAtomicNumber = comparedZ,
            wideLayout = wide,
            colorBlindPalette = colorBlind,
            themeMode = themeMode,
            discoveryTimelineEnabled = timelineEnabled,
            maxDiscoveryYear = maxYear,
            capabilities = capabilities,
        )
    }

    private fun loadElements() {
        viewModelScope.launch {
            runCatching { repository.getDataset() }
                .onSuccess { dataset ->
                    val maxIon = dataset.elements.maxOfOrNull { it.ionizationEnergiesKjMol.size } ?: 1
                    _uiState.update { current ->
                        recomputeDerived(
                            current.copy(
                                isLoading = false,
                                errorMessage = null,
                                metadata = dataset.metadata,
                                elements = dataset.elements,
                                maxAvailableIonizationLevel = maxIon.coerceAtLeast(1),
                            ),
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Error cargando el dataset local de elementos.",
                        )
                    }
                }
        }
    }

    fun onIntent(intent: PeriodicTableIntent) {
        _uiState.update { current ->
            val updated = when (intent) {
                is PeriodicTableIntent.SelectTab -> {
                    savedStateHandle[KEY_TAB] = intent.tab.name
                    current.copy(activeTab = intent.tab, isSearchActive = false)
                }

                is PeriodicTableIntent.SelectProperty -> {
                    savedStateHandle[KEY_PROPERTY] = intent.property.name
                    val enableTimeline = if (intent.property == ElementProperty.DISCOVERY_YEAR) {
                        savedStateHandle[KEY_TIMELINE_ENABLED] = true
                        true
                    } else {
                        current.discoveryTimelineEnabled
                    }
                    current.copy(
                        activeProperty = intent.property,
                        discoveryTimelineEnabled = enableTimeline,
                    )
                }

                is PeriodicTableIntent.SetIonizationLevel -> {
                    val level = intent.level.coerceIn(1, current.maxAvailableIonizationLevel)
                    savedStateHandle[KEY_ION_LEVEL] = level
                    current.copy(ionizationLevel = level)
                }

                is PeriodicTableIntent.SetTemperatureKelvin -> {
                    val k = intent.kelvin.coerceIn(TemperatureUnit.MIN_KELVIN, TemperatureUnit.MAX_KELVIN)
                    savedStateHandle[KEY_TEMP_K] = k
                    current.copy(temperatureKelvin = k)
                }

                is PeriodicTableIntent.SetTemperatureInCurrentUnit -> {
                    val k = current.temperatureUnit.toKelvin(intent.value)
                        .coerceIn(TemperatureUnit.MIN_KELVIN, TemperatureUnit.MAX_KELVIN)
                    savedStateHandle[KEY_TEMP_K] = k
                    current.copy(temperatureKelvin = k)
                }

                is PeriodicTableIntent.SelectTemperatureUnit -> {
                    savedStateHandle[KEY_TEMP_UNIT] = intent.unit.name
                    current.copy(temperatureUnit = intent.unit)
                }

                PeriodicTableIntent.ResetTemperatureToStp -> {
                    savedStateHandle[KEY_TEMP_K] = TemperatureUnit.STP_KELVIN
                    current.copy(temperatureKelvin = TemperatureUnit.STP_KELVIN)
                }

                is PeriodicTableIntent.SetDensityUnit -> current.copy(densityUnit = intent.unit)
                is PeriodicTableIntent.SetEnergyUnit -> current.copy(energyUnit = intent.unit)
                is PeriodicTableIntent.SetElectricUnit -> current.copy(electricUnit = intent.unit)

                is PeriodicTableIntent.ToggleSeriesFilter -> {
                    val next = if (current.filterSeries == intent.series) null else intent.series
                    current.copy(filterSeries = next)
                }

                is PeriodicTableIntent.ToggleBlockFilter -> {
                    val next = if (current.filterBlock == intent.block) null else intent.block
                    current.copy(filterBlock = next)
                }

                is PeriodicTableIntent.ToggleStateFilter -> {
                    val next = if (current.filterState == intent.state) null else intent.state
                    current.copy(filterState = next)
                }

                is PeriodicTableIntent.SetDiscoveryTimelineEnabled -> {
                    savedStateHandle[KEY_TIMELINE_ENABLED] = intent.enabled
                    val nextYear = if (!intent.enabled) {
                        savedStateHandle[KEY_MAX_YEAR] = PeriodicTableUiState.MAX_DISCOVERY_YEAR
                        PeriodicTableUiState.MAX_DISCOVERY_YEAR
                    } else {
                        current.maxDiscoveryYear
                    }
                    current.copy(discoveryTimelineEnabled = intent.enabled, maxDiscoveryYear = nextYear)
                }

                is PeriodicTableIntent.SetMaxDiscoveryYear -> {
                    val year = intent.year.coerceIn(
                        PeriodicTableUiState.MIN_DISCOVERY_YEAR,
                        PeriodicTableUiState.MAX_DISCOVERY_YEAR,
                    )
                    savedStateHandle[KEY_MAX_YEAR] = year
                    current.copy(maxDiscoveryYear = year, discoveryTimelineEnabled = true)
                }

                PeriodicTableIntent.ClearAllFilters -> {
                    savedStateHandle[KEY_MAX_YEAR] = PeriodicTableUiState.MAX_DISCOVERY_YEAR
                    savedStateHandle[KEY_TIMELINE_ENABLED] = false
                    current.copy(
                        filterSeries = null,
                        filterBlock = null,
                        filterState = null,
                        searchQuery = "",
                        discoveryTimelineEnabled = false,
                        maxDiscoveryYear = PeriodicTableUiState.MAX_DISCOVERY_YEAR,
                    )
                }

                is PeriodicTableIntent.SetSearchActive -> current.copy(
                    isSearchActive = intent.active,
                    searchQuery = if (!intent.active) "" else current.searchQuery,
                )

                is PeriodicTableIntent.UpdateSearchQuery -> current.copy(searchQuery = intent.query)

                is PeriodicTableIntent.SelectElement -> {
                    val z = intent.atomicNumber?.takeIf { it in 1..118 }
                    savedStateHandle[KEY_SELECTED_Z] = z
                    current.copy(
                        selectedAtomicNumber = z,
                        isComparisonOpen = if (z == null) false else current.isComparisonOpen,
                    )
                }

                is PeriodicTableIntent.OpenComparison -> {
                    val second = intent.secondAtomicNumber?.takeIf { it in 1..118 }
                        ?: defaultComparisonPartner(current.selectedAtomicNumber)
                    savedStateHandle[KEY_COMPARED_Z] = second
                    current.copy(comparedAtomicNumber = second, isComparisonOpen = true)
                }

                PeriodicTableIntent.CloseComparison -> current.copy(isComparisonOpen = false)

                is PeriodicTableIntent.ToggleWideLayout -> {
                    savedStateHandle[KEY_WIDE_LAYOUT] = intent.wide
                    current.copy(wideLayout = intent.wide)
                }

                is PeriodicTableIntent.SetControlsExpanded -> current.copy(controlsExpanded = intent.expanded)

                PeriodicTableIntent.CycleThemeMode -> {
                    val next = when (current.themeMode) {
                        ThemeMode.SYSTEM -> ThemeMode.LIGHT
                        ThemeMode.LIGHT -> ThemeMode.DARK
                        ThemeMode.DARK -> ThemeMode.SYSTEM
                    }
                    savedStateHandle[KEY_THEME_MODE] = next.name
                    current.copy(themeMode = next)
                }

                is PeriodicTableIntent.SetColorBlindPalette -> {
                    savedStateHandle[KEY_COLOR_BLIND] = intent.enabled
                    current.copy(colorBlindPalette = intent.enabled)
                }

                is PeriodicTableIntent.SetSourcesDialogVisible -> current.copy(showSourcesDialog = intent.visible)
            }
            recomputeDerived(updated)
        }
    }

    /** Exporta el estado mínimo actual para Handoff (API 37+). */
    fun exportHandoffPayload(): HandoffSessionPayload {
        val state = _uiState.value
        return HandoffSessionPayload(
            activeTab = state.activeTab,
            activeProperty = state.activeProperty,
            ionizationLevel = state.ionizationLevel,
            temperatureKelvin = state.temperatureKelvin,
            temperatureUnit = state.temperatureUnit,
            selectedAtomicNumber = state.selectedAtomicNumber,
            comparedAtomicNumber = state.comparedAtomicNumber,
            wideLayout = state.wideLayout,
            colorBlindPalette = state.colorBlindPalette,
            discoveryYearLimit = if (state.discoveryTimelineEnabled) state.maxDiscoveryYear else null,
        )
    }

    /** Restaura una sesión recibida desde otro dispositivo mediante Handoff (API 37+). */
    fun restoreFromHandoff(payload: HandoffSessionPayload) {
        savedStateHandle[KEY_TAB] = payload.activeTab.name
        savedStateHandle[KEY_PROPERTY] = payload.activeProperty.name
        savedStateHandle[KEY_ION_LEVEL] = payload.ionizationLevel
        savedStateHandle[KEY_TEMP_K] = payload.temperatureKelvin
        savedStateHandle[KEY_TEMP_UNIT] = payload.temperatureUnit.name
        savedStateHandle[KEY_SELECTED_Z] = payload.selectedAtomicNumber
        savedStateHandle[KEY_COMPARED_Z] = payload.comparedAtomicNumber
        savedStateHandle[KEY_WIDE_LAYOUT] = payload.wideLayout
        savedStateHandle[KEY_COLOR_BLIND] = payload.colorBlindPalette
        savedStateHandle[KEY_TIMELINE_ENABLED] = payload.discoveryYearLimit != null
        savedStateHandle[KEY_MAX_YEAR] = payload.discoveryYearLimit ?: PeriodicTableUiState.MAX_DISCOVERY_YEAR

        _uiState.update { current ->
            recomputeDerived(
                current.copy(
                    activeTab = payload.activeTab,
                    activeProperty = payload.activeProperty,
                    ionizationLevel = payload.ionizationLevel,
                    temperatureKelvin = payload.temperatureKelvin,
                    temperatureUnit = payload.temperatureUnit,
                    selectedAtomicNumber = payload.selectedAtomicNumber,
                    comparedAtomicNumber = payload.comparedAtomicNumber,
                    wideLayout = payload.wideLayout,
                    colorBlindPalette = payload.colorBlindPalette,
                    discoveryTimelineEnabled = payload.discoveryYearLimit != null,
                    maxDiscoveryYear = payload.discoveryYearLimit ?: PeriodicTableUiState.MAX_DISCOVERY_YEAR,
                ),
            )
        }
    }

    private fun recomputeDerived(state: PeriodicTableUiState): PeriodicTableUiState {
        if (state.elements.isEmpty()) return state

        val prop = state.activeProperty
        val range = if (prop.isNumericHeatmap) {
            HeatmapNormalizer.computeRange(
                values = state.elements.map { it.let { el -> prop.extractRawValue(el, state.ionizationLevel) } },
                preferLogScale = prop.isLogScale,
            )
        } else {
            null
        }

        val stateCounts = mutableMapOf(
            PhysicalState.SOLID to 0,
            PhysicalState.LIQUID to 0,
            PhysicalState.GAS to 0,
            PhysicalState.UNKNOWN to 0,
        )
        var discoveredCount = 0
        val yearLimit = if (state.discoveryTimelineEnabled) state.maxDiscoveryYear else null

        val cells = state.elements.map { element ->
            val physicalState = PhysicalStateCalculator.calculateState(element, state.temperatureKelvin)
            stateCounts[physicalState] = (stateCounts[physicalState] ?: 0) + 1
            if (yearLimit == null || (element.discoveryYear != null && element.discoveryYear <= yearLimit)) {
                discoveredCount++
            }
            val rawValue = if (prop.isNumericHeatmap) prop.extractRawValue(element, state.ionizationLevel) else null
            val normalizedHeat = if (prop.isNumericHeatmap) HeatmapNormalizer.normalize(rawValue, range) else null
            val displayValue = prop.formatCellValue(
                element = element,
                state = physicalState,
                temperatureUnit = state.temperatureUnit,
                densityUnit = state.densityUnit,
                energyUnit = state.energyUnit,
                electricUnit = state.electricUnit,
                ionizationLevel = state.ionizationLevel,
            )
            val isMissing = prop.isNumericHeatmap && rawValue == null
            val highlighted = ElementFilterEngine.isHighlighted(
                element = element,
                state = physicalState,
                filterSeries = state.filterSeries,
                filterBlock = state.filterBlock,
                filterState = state.filterState,
                maxDiscoveryYear = yearLimit,
                searchQuery = state.searchQuery,
            )
            val unitText = if (prop.isNumericHeatmap && !isMissing) {
                " ${prop.unitLabel(state.temperatureUnit, state.densityUnit, state.energyUnit, state.electricUnit)}"
            } else {
                ""
            }
            val description = "${element.nameEs}, símbolo ${element.symbol}, número atómico ${element.atomicNumber}, " +
                "${element.series.displayNameEs}, estado ${physicalState.displayNameEs}, " +
                "${prop.displayNameEs}: $displayValue$unitText"

            ElementCellModel(
                element = element,
                coordinate = TableLayoutCalculator.coordinateFor(element, state.wideLayout),
                state = physicalState,
                displayValue = displayValue,
                normalizedHeat = normalizedHeat,
                isMissingValue = isMissing,
                isHighlighted = highlighted,
                isSelected = element.atomicNumber == state.selectedAtomicNumber,
                isCompared = state.isComparisonOpen && element.atomicNumber == state.comparedAtomicNumber,
                contentDescriptionEs = description,
            )
        }

        val suggestions = if (state.searchQuery.isNotBlank()) {
            ElementFilterEngine.searchSuggestions(state.elements, state.searchQuery)
        } else {
            emptyList()
        }

        return state.copy(
            cellModels = cells,
            propertyRange = range,
            stateCounts = stateCounts,
            discoveredCount = discoveredCount,
            searchSuggestions = suggestions,
        )
    }

    private fun defaultComparisonPartner(selectedZ: Int?): Int =
        if (selectedZ == 26) 29 else 26 // Hierro <-> Cobre como comparativa inicial rápida

    companion object {
        private const val KEY_TAB = "tab"
        private const val KEY_PROPERTY = "property"
        private const val KEY_ION_LEVEL = "ion_level"
        private const val KEY_TEMP_K = "temp_k"
        private const val KEY_TEMP_UNIT = "temp_unit"
        private const val KEY_SELECTED_Z = "selected_z"
        private const val KEY_COMPARED_Z = "compared_z"
        private const val KEY_WIDE_LAYOUT = "wide_layout"
        private const val KEY_COLOR_BLIND = "color_blind"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_TIMELINE_ENABLED = "timeline_enabled"
        private const val KEY_MAX_YEAR = "max_year"

        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(
                    extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as TablaPeriodicaApp
                val savedStateHandle = extras.createSavedStateHandle()
                return PeriodicTableViewModel(
                    repository = application.container.elementRepository,
                    savedStateHandle = savedStateHandle,
                    capabilities = application.container.platformCapabilities,
                ) as T
            }
        }
    }
}
