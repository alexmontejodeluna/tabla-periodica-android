/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.screen

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import es.tablaperiodica.app.domain.model.PtableTab
import es.tablaperiodica.app.ui.components.ElementComparisonSheet
import es.tablaperiodica.app.ui.components.ElementDetailPanel
import es.tablaperiodica.app.ui.components.InteractiveLegend
import es.tablaperiodica.app.ui.components.PeriodicTableCanvas
import es.tablaperiodica.app.ui.components.PropertiesControlStrip
import es.tablaperiodica.app.ui.components.SearchOverlayBar
import es.tablaperiodica.app.ui.components.SourcesDialog
import es.tablaperiodica.app.ui.components.TemperatureAndYearControls
import es.tablaperiodica.app.ui.components.TopNavigationBar
import es.tablaperiodica.app.ui.components.UpcomingTabPlaceholder
import es.tablaperiodica.app.ui.state.PeriodicTableIntent
import es.tablaperiodica.app.ui.state.PeriodicTableUiState
import kotlinx.coroutines.CancellationException

/**
 * Pantalla adaptativa principal basada en `WindowSizeClass` (API 35–37):
 * - Compactos / App Bubbles (< 600 dp): tabla con zoom/pan + BottomSheet de detalle.
 * - Medianos (600–839 dp): controles desplegables + vista 18/32 col + BottomSheet.
 * - Expandidos (>= 840 dp): tabla + panel lateral persistente de detalle/comparativa simultáneo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeriodicTableScreen(
    state: PeriodicTableUiState,
    onIntent: (PeriodicTableIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val isExpanded = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)
    val isMediumOrLarger = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)
    val isCompact = !isMediumOrLarger
    val isCompactHeight = !windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)

    // En móvil horizontal o App Bubbles de baja altura, contraer controles para priorizar la tabla
    LaunchedEffect(isCompactHeight) {
        if (isCompactHeight && state.controlsExpanded) {
            onIntent(PeriodicTableIntent.SetControlsExpanded(false))
        }
    }

    val hasDismissibleState = state.isSearchActive ||
        state.isComparisonOpen ||
        state.selectedAtomicNumber != null ||
        state.hasActiveFilters ||
        state.activeTab != PtableTab.PROPERTIES

    // Predictive Back compatible con Android 16+ (API 36+) y degradación limpia en API 35
    PredictiveBackHandler(enabled = hasDismissibleState) { progress ->
        try {
            progress.collect { /* Permite animación predictiva del sistema */ }
            when {
                state.isSearchActive -> onIntent(PeriodicTableIntent.SetSearchActive(false))
                state.isComparisonOpen -> onIntent(PeriodicTableIntent.CloseComparison)
                state.selectedAtomicNumber != null -> onIntent(PeriodicTableIntent.SelectElement(null))
                state.hasActiveFilters -> onIntent(PeriodicTableIntent.ClearAllFilters)
                state.activeTab != PtableTab.PROPERTIES -> onIntent(PeriodicTableIntent.SelectTab(PtableTab.PROPERTIES))
            }
        } catch (_: CancellationException) {
            // El usuario canceló el gesto de retroceso
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopNavigationBar(
                activeTab = state.activeTab,
                wideLayout = state.wideLayout,
                showWideToggle = isMediumOrLarger,
                colorBlindPalette = state.colorBlindPalette,
                themeMode = state.themeMode,
                isCompact = isCompact,
                onSelectTab = { onIntent(PeriodicTableIntent.SelectTab(it)) },
                onOpenSearch = { onIntent(PeriodicTableIntent.SetSearchActive(true)) },
                onToggleWideLayout = { onIntent(PeriodicTableIntent.ToggleWideLayout(!state.wideLayout)) },
                onToggleColorBlind = { onIntent(PeriodicTableIntent.SetColorBlindPalette(!state.colorBlindPalette)) },
                onCycleTheme = { onIntent(PeriodicTableIntent.CycleThemeMode) },
                onShowSources = { onIntent(PeriodicTableIntent.SetSourcesDialogVisible(true)) },
            )

            SearchOverlayBar(
                isActive = state.isSearchActive,
                query = state.searchQuery,
                suggestions = state.searchSuggestions,
                onQueryChange = { onIntent(PeriodicTableIntent.UpdateSearchQuery(it)) },
                onSelectElement = { el ->
                    onIntent(PeriodicTableIntent.SelectElement(el.atomicNumber))
                    onIntent(PeriodicTableIntent.SetSearchActive(false))
                },
                onClose = { onIntent(PeriodicTableIntent.SetSearchActive(false)) },
            )

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator()
                            Text("Cargando los 118 elementos IUPAC…")
                        }
                    }
                }

                state.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                else -> {
                    val tabFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                    AnimatedContent(
                        targetState = state.activeTab,
                        transitionSpec = {
                            fadeIn(tabFadeSpec) togetherWith fadeOut(tabFadeSpec)
                        },
                        label = "tab_content",
                        modifier = Modifier.weight(1f),
                    ) { tab ->
                        if (!tab.isImplemented) {
                            UpcomingTabPlaceholder(
                                tab = tab,
                                onReturnToProperties = {
                                    onIntent(PeriodicTableIntent.SelectTab(PtableTab.PROPERTIES))
                                },
                            )
                        } else {
                            Row(modifier = Modifier.fillMaxSize()) {
                                // Zona principal: controles + leyenda + lienzo de la tabla periódica
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                ) {
                                    // Cabecera compacta para plegar/desplegar controles y ganar espacio en móviles/burbujas
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${state.activeProperty.displayNameEs} · ${state.temperatureUnit.formatWithUnit(state.temperatureKelvin)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(
                                            onClick = {
                                                onIntent(PeriodicTableIntent.SetControlsExpanded(!state.controlsExpanded))
                                            },
                                            modifier = Modifier.semantics {
                                                contentDescription = if (state.controlsExpanded) {
                                                    "Contraer controles de propiedades y temperatura"
                                                } else {
                                                    "Expandir controles de propiedades y temperatura"
                                                }
                                            },
                                        ) {
                                            Icon(
                                                imageVector = if (state.controlsExpanded) {
                                                    Icons.Rounded.ExpandLess
                                                } else {
                                                    Icons.Rounded.ExpandMore
                                                },
                                                contentDescription = null,
                                            )
                                        }
                                    }

                                    AnimatedVisibility(visible = state.controlsExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = if (isCompactHeight) 148.dp else 300.dp)
                                                .verticalScroll(rememberScrollState()),
                                        ) {
                                            PropertiesControlStrip(
                                                activeProperty = state.activeProperty,
                                                propertyRange = state.propertyRange,
                                                ionizationLevel = state.ionizationLevel,
                                                maxIonizationLevel = state.maxAvailableIonizationLevel,
                                                temperatureUnit = state.temperatureUnit,
                                                densityUnit = state.densityUnit,
                                                energyUnit = state.energyUnit,
                                                electricUnit = state.electricUnit,
                                                onSelectProperty = { onIntent(PeriodicTableIntent.SelectProperty(it)) },
                                                onSelectIonizationLevel = { onIntent(PeriodicTableIntent.SetIonizationLevel(it)) },
                                            )
                                            TemperatureAndYearControls(
                                                temperatureKelvin = state.temperatureKelvin,
                                                temperatureUnit = state.temperatureUnit,
                                                discoveryTimelineEnabled = state.discoveryTimelineEnabled,
                                                maxDiscoveryYear = state.maxDiscoveryYear,
                                                discoveredCount = state.discoveredCount,
                                                isCompact = isCompact,
                                                onTemperatureKelvinChange = {
                                                    onIntent(PeriodicTableIntent.SetTemperatureKelvin(it))
                                                },
                                                onTemperatureValueChange = {
                                                    onIntent(PeriodicTableIntent.SetTemperatureInCurrentUnit(it))
                                                },
                                                onSelectTemperatureUnit = {
                                                    onIntent(PeriodicTableIntent.SelectTemperatureUnit(it))
                                                },
                                                onResetStp = {
                                                    onIntent(PeriodicTableIntent.ResetTemperatureToStp)
                                                },
                                                onToggleTimeline = {
                                                    onIntent(PeriodicTableIntent.SetDiscoveryTimelineEnabled(it))
                                                },
                                                onMaxDiscoveryYearChange = {
                                                    onIntent(PeriodicTableIntent.SetMaxDiscoveryYear(it))
                                                },
                                            )
                                            InteractiveLegend(
                                                selectedSeries = state.filterSeries,
                                                selectedBlock = state.filterBlock,
                                                selectedState = state.filterState,
                                                stateCounts = state.stateCounts,
                                                hasActiveFilters = state.hasActiveFilters,
                                                onToggleSeries = { onIntent(PeriodicTableIntent.ToggleSeriesFilter(it)) },
                                                onToggleBlock = { onIntent(PeriodicTableIntent.ToggleBlockFilter(it)) },
                                                onToggleState = { onIntent(PeriodicTableIntent.ToggleStateFilter(it)) },
                                                onClearFilters = { onIntent(PeriodicTableIntent.ClearAllFilters) },
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                    PeriodicTableCanvas(
                                        cellModels = state.cellModels,
                                        activeProperty = state.activeProperty,
                                        wideLayout = state.wideLayout && isMediumOrLarger,
                                        onElementClick = { z -> onIntent(PeriodicTableIntent.SelectElement(z)) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }

                                // Panel lateral persistente en pantallas expandidas (tablets / plegables / escritorio)
                                if (isExpanded) {
                                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        tonalElevation = 1.dp,
                                        modifier = Modifier
                                            .width(380.dp)
                                            .fillMaxHeight(),
                                    ) {
                                        val selected = state.selectedElement ?: state.elements.firstOrNull()
                                        val compared = state.comparedElement
                                        if (state.isComparisonOpen && selected != null && compared != null) {
                                            ElementComparisonSheet(
                                                first = selected,
                                                second = compared,
                                                allElements = state.elements,
                                                temperatureKelvin = state.temperatureKelvin,
                                                temperatureUnit = state.temperatureUnit,
                                                densityUnit = state.densityUnit,
                                                energyUnit = state.energyUnit,
                                                onSelectSecondElement = {
                                                    onIntent(PeriodicTableIntent.OpenComparison(it))
                                                },
                                                onClose = { onIntent(PeriodicTableIntent.CloseComparison) },
                                            )
                                        } else if (selected != null) {
                                            ElementDetailPanel(
                                                element = selected,
                                                temperatureKelvin = state.temperatureKelvin,
                                                temperatureUnit = state.temperatureUnit,
                                                densityUnit = state.densityUnit,
                                                energyUnit = state.energyUnit,
                                                electricUnit = state.electricUnit,
                                                onSelectTemperatureUnit = {
                                                    onIntent(PeriodicTableIntent.SelectTemperatureUnit(it))
                                                },
                                                onSelectDensityUnit = {
                                                    onIntent(PeriodicTableIntent.SetDensityUnit(it))
                                                },
                                                onSelectEnergyUnit = {
                                                    onIntent(PeriodicTableIntent.SetEnergyUnit(it))
                                                },
                                                onSelectElectricUnit = {
                                                    onIntent(PeriodicTableIntent.SetElectricUnit(it))
                                                },
                                                onCompareClick = {
                                                    onIntent(PeriodicTableIntent.OpenComparison(null))
                                                },
                                                onClose = null,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Bottom sheet modal en pantallas compactas y medianas
    if (!isExpanded && state.selectedElement != null) {
        val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
        ModalBottomSheet(
            onDismissRequest = {
                if (state.isComparisonOpen) {
                    onIntent(PeriodicTableIntent.CloseComparison)
                } else {
                    onIntent(PeriodicTableIntent.SelectElement(null))
                }
            },
            sheetState = sheetState,
        ) {
            val selected = state.selectedElement!!
            val compared = state.comparedElement
            if (state.isComparisonOpen && compared != null) {
                ElementComparisonSheet(
                    first = selected,
                    second = compared,
                    allElements = state.elements,
                    temperatureKelvin = state.temperatureKelvin,
                    temperatureUnit = state.temperatureUnit,
                    densityUnit = state.densityUnit,
                    energyUnit = state.energyUnit,
                    onSelectSecondElement = { onIntent(PeriodicTableIntent.OpenComparison(it)) },
                    onClose = { onIntent(PeriodicTableIntent.CloseComparison) },
                )
            } else {
                ElementDetailPanel(
                    element = selected,
                    temperatureKelvin = state.temperatureKelvin,
                    temperatureUnit = state.temperatureUnit,
                    densityUnit = state.densityUnit,
                    energyUnit = state.energyUnit,
                    electricUnit = state.electricUnit,
                    onSelectTemperatureUnit = { onIntent(PeriodicTableIntent.SelectTemperatureUnit(it)) },
                    onSelectDensityUnit = { onIntent(PeriodicTableIntent.SetDensityUnit(it)) },
                    onSelectEnergyUnit = { onIntent(PeriodicTableIntent.SetEnergyUnit(it)) },
                    onSelectElectricUnit = { onIntent(PeriodicTableIntent.SetElectricUnit(it)) },
                    onCompareClick = { onIntent(PeriodicTableIntent.OpenComparison(null)) },
                    onClose = { onIntent(PeriodicTableIntent.SelectElement(null)) },
                )
            }
        }
    }

    if (state.showSourcesDialog) {
        SourcesDialog(
            metadata = state.metadata,
            capabilities = state.capabilities,
            onDismiss = { onIntent(PeriodicTableIntent.SetSourcesDialogVisible(false)) },
        )
    }
}
