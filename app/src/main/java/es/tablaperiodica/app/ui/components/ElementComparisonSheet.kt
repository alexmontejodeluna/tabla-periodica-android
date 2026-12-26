/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.tablaperiodica.app.domain.calculation.ElementFilterEngine
import es.tablaperiodica.app.domain.calculation.PhysicalStateCalculator
import es.tablaperiodica.app.domain.model.DensityUnit
import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.EnergyUnit
import es.tablaperiodica.app.domain.model.TemperatureUnit
import es.tablaperiodica.app.ui.theme.LocalColorBlindPalette
import es.tablaperiodica.app.ui.theme.LocalIsDarkTheme
import es.tablaperiodica.app.ui.theme.ScientificPalette
import es.tablaperiodica.app.ui.theme.accessibleOnColor
import kotlin.math.max

/**
 * Comparativa rápida lado a lado de dos elementos químicos con barras proporcionales
 * que toleran valores `N/A` y negativos sin errores.
 */
@Composable
fun ElementComparisonSheet(
    first: Element,
    second: Element,
    allElements: List<Element>,
    temperatureKelvin: Double,
    temperatureUnit: TemperatureUnit,
    densityUnit: DensityUnit,
    energyUnit: EnergyUnit,
    onSelectSecondElement: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val colorBlind = LocalColorBlindPalette.current
    var pickerQuery by remember { mutableStateOf("") }
    val matches = remember(pickerQuery, allElements) {
        if (pickerQuery.isBlank()) emptyList()
        else ElementFilterEngine.searchSuggestions(allElements, pickerQuery, limit = 5)
    }

    val state1 = PhysicalStateCalculator.calculateState(first, temperatureKelvin)
    val state2 = PhysicalStateCalculator.calculateState(second, temperatureKelvin)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Comparativa rápida",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier.semantics { contentDescription = "Cerrar comparativa" },
            ) {
                Icon(Icons.Rounded.Close, contentDescription = null)
            }
        }

        // Selector rápido para cambiar el segundo elemento
        OutlinedTextField(
            value = pickerQuery,
            onValueChange = { pickerQuery = it },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            placeholder = { Text("Cambiar 2.º elemento (ej. Oro, Cu, 79)") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (matches.isNotEmpty()) {
            Surface(
                shape = MaterialTheme.shapes.small,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                LazyColumn(modifier = Modifier.heightIn(max = 180.dp)) {
                    items(matches, key = { it.atomicNumber }) { el ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectSecondElement(el.atomicNumber)
                                    pickerQuery = ""
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("${el.symbol} · ${el.nameEs}", fontWeight = FontWeight.Medium)
                            Text("Z=${el.atomicNumber}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Cabecera de símbolos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ComparisonHeaderBadge(first, state1.displayNameEs, isDark, colorBlind, Modifier.weight(1f))
            ComparisonHeaderBadge(second, state2.displayNameEs, isDark, colorBlind, Modifier.weight(1f))
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        ComparisonMetricRow(
            label = "Masa atómica (u)",
            value1 = first.atomicMass,
            value2 = second.atomicMass,
        )
        ComparisonMetricRow(
            label = "Punto de fusión (${temperatureUnit.symbol})",
            value1 = first.meltingPointK?.let { temperatureUnit.fromKelvin(it) },
            value2 = second.meltingPointK?.let { temperatureUnit.fromKelvin(it) },
        )
        ComparisonMetricRow(
            label = "Punto de ebullición (${temperatureUnit.symbol})",
            value1 = first.boilingPointK?.let { temperatureUnit.fromKelvin(it) },
            value2 = second.boilingPointK?.let { temperatureUnit.fromKelvin(it) },
        )
        ComparisonMetricRow(
            label = "Electronegatividad (Pauling)",
            value1 = first.electronegativityPauling,
            value2 = second.electronegativityPauling,
        )
        ComparisonMetricRow(
            label = "Afinidad e⁻ (${energyUnit.symbol})",
            value1 = first.electronAffinityKjMol?.let { energyUnit.convertFromKjMol(it) },
            value2 = second.electronAffinityKjMol?.let { energyUnit.convertFromKjMol(it) },
        )
        ComparisonMetricRow(
            label = "1.ª ionización (${energyUnit.symbol})",
            value1 = first.ionizationEnergiesKjMol.firstOrNull()?.let { energyUnit.convertFromKjMol(it) },
            value2 = second.ionizationEnergiesKjMol.firstOrNull()?.let { energyUnit.convertFromKjMol(it) },
        )
        ComparisonMetricRow(
            label = "Densidad (${densityUnit.symbol})",
            value1 = first.densityGCm3?.let { densityUnit.convertFromGCm3(it) },
            value2 = second.densityGCm3?.let { densityUnit.convertFromGCm3(it) },
        )
        ComparisonMetricRow(
            label = "Radio covalente (pm)",
            value1 = first.radiiPm.covalent,
            value2 = second.radiiPm.covalent,
        )
        ComparisonMetricRow(
            label = "Dureza Mohs",
            value1 = first.hardness.mohs,
            value2 = second.hardness.mohs,
        )
        ComparisonMetricRow(
            label = "Módulo de Young (GPa)",
            value1 = first.elasticModuliGpa.young,
            value2 = second.elasticModuliGpa.young,
        )
        ComparisonMetricRow(
            label = "Conductividad térmica (W/m·K)",
            value1 = first.conductivity.thermalWMK,
            value2 = second.conductivity.thermalWMK,
        )
    }
}

@Composable
private fun ComparisonHeaderBadge(
    element: Element,
    stateLabel: String,
    isDark: Boolean,
    colorBlind: Boolean,
    modifier: Modifier = Modifier,
) {
    val bg = ScientificPalette.seriesColor(element.series, isDark, colorBlind)
    val fg = accessibleOnColor(bg)
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bg,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Z=${element.atomicNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = fg,
            )
            Text(
                text = element.symbol,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = fg,
            )
            Text(
                text = element.nameEs,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1,
            )
            Text(
                text = stateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun ComparisonMetricRow(
    label: String,
    value1: Double?,
    value2: Double?,
) {
    val v1Pos = value1?.let { kotlin.math.abs(it) } ?: 0.0
    val v2Pos = value2?.let { kotlin.math.abs(it) } ?: 0.0
    val maxMag = max(v1Pos, v2Pos).takeIf { it > 0.0 } ?: 1.0
    val frac1 = if (value1 != null) (v1Pos / maxMag).toFloat().coerceIn(0.03f, 1f) else 0f
    val frac2 = if (value2 != null) (v2Pos / maxMag).toFloat().coerceIn(0.03f, 1f) else 0f

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = value1?.let { ElementProperty.formatNumericCompact(it) } ?: "N/A",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (value1 == null) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Text(
                text = value2?.let { ElementProperty.formatNumericCompact(it) } ?: "N/A",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (value2 == null) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.tertiary,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (frac1 > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(frac1)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (frac2 > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(frac2)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.tertiary),
                    )
                }
            }
        }
    }
}
