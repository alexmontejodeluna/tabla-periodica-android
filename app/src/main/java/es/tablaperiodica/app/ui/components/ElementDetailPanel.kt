/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.tablaperiodica.app.R
import es.tablaperiodica.app.domain.calculation.PhysicalStateCalculator
import es.tablaperiodica.app.domain.model.ConductivityElectricUnit
import es.tablaperiodica.app.domain.model.DensityUnit
import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.EnergyUnit
import es.tablaperiodica.app.domain.model.TemperatureUnit
import es.tablaperiodica.app.ui.theme.LocalColorBlindPalette
import es.tablaperiodica.app.ui.theme.LocalIsDarkTheme
import es.tablaperiodica.app.ui.theme.ScientificPalette
import es.tablaperiodica.app.ui.theme.accessibleOnColor

/**
 * Panel completo de detalle del elemento con todas sus propiedades agrupadas,
 * conmutadores de unidades, comparativa rápida y enlace externo opcional a Wikipedia ES.
 */
@Composable
fun ElementDetailPanel(
    element: Element,
    temperatureKelvin: Double,
    temperatureUnit: TemperatureUnit,
    densityUnit: DensityUnit,
    energyUnit: EnergyUnit,
    electricUnit: ConductivityElectricUnit,
    onSelectTemperatureUnit: (TemperatureUnit) -> Unit,
    onSelectDensityUnit: (DensityUnit) -> Unit,
    onSelectEnergyUnit: (EnergyUnit) -> Unit,
    onSelectElectricUnit: (ConductivityElectricUnit) -> Unit,
    onCompareClick: () -> Unit,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isDark = LocalIsDarkTheme.current
    val colorBlind = LocalColorBlindPalette.current
    val state = PhysicalStateCalculator.calculateState(element, temperatureKelvin)
    val badgeBg = ScientificPalette.seriesColor(element.series, isDark, colorBlind)
    val badgeFg = accessibleOnColor(badgeBg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Cabecera con ficha grande estilo Ptable
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(badgeBg),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = element.atomicNumber.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                    )
                    Text(
                        text = element.symbol,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeFg,
                    )
                    Text(
                        text = element.atomicMass?.let { ElementProperty.formatNumericCompact(it) } ?: "N/A",
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg.copy(alpha = 0.9f),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = element.nameEs,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = element.series.displayNameEs,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ScientificPalette.stateBackground(state, isDark, colorBlind),
                    ) {
                        val stColor = accessibleOnColor(ScientificPalette.stateBackground(state, isDark, colorBlind))
                        Text(
                            text = "${state.displayNameEs} a ${temperatureUnit.formatWithUnit(temperatureKelvin)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = stColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                    if (element.isRadioactive) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                        ) {
                            Text(
                                text = "Radiactivo",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
            if (onClose != null) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.semantics { contentDescription = "Cerrar panel de detalle" },
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null)
                }
            }
        }

        // Acciones rápidas: Comparar y Wikipedia ES
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onCompareClick,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Comparar")
            }
            FilledTonalButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, element.wikipediaEsUrl.toUri())
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, R.string.open_wikipedia_error, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Wikipedia")
            }
        }

        // Selectores de unidades del detalle
        DetailSectionCard(title = "Unidades de visualización") {
            UnitRow(
                label = "Temperatura",
                options = TemperatureUnit.entries.map { it.symbol },
                selectedIndex = temperatureUnit.ordinal,
                onSelect = { onSelectTemperatureUnit(TemperatureUnit.entries[it]) },
            )
            UnitRow(
                label = "Energía",
                options = EnergyUnit.entries.map { it.labelEs },
                selectedIndex = energyUnit.ordinal,
                onSelect = { onSelectEnergyUnit(EnergyUnit.entries[it]) },
            )
            UnitRow(
                label = "Densidad",
                options = DensityUnit.entries.map { it.labelEs },
                selectedIndex = densityUnit.ordinal,
                onSelect = { onSelectDensityUnit(DensityUnit.entries[it]) },
            )
            UnitRow(
                label = "Conductividad e⁻",
                options = ConductivityElectricUnit.entries.map { it.labelEs },
                selectedIndex = electricUnit.ordinal,
                onSelect = { onSelectElectricUnit(ConductivityElectricUnit.entries[it]) },
            )
        }

        // Resumen IUPAC
        DetailSectionCard(title = "Resumen IUPAC") {
            DetailRow("Nombre en inglés", element.nameEn)
            DetailRow("Periodo / Grupo", "P${element.period} · ${element.group?.let { "G$it" } ?: "f-block"}")
            DetailRow("Bloque orbital", element.block.label)
            DetailRow("Masa atómica", element.atomicMass?.let { "$it u" } ?: "N/A")
            DetailRow("Configuración e⁻", element.electronConfiguration ?: "N/A")
            DetailRow("Capas", if (element.shells.isNotEmpty()) element.shells.joinToString(", ") else "N/A")
            DetailRow("Oxidación", if (element.oxidationStates.isNotEmpty()) element.oxidationStates.joinToString(", ") { if (it > 0) "+$it" else "$it" } else "N/A")
            DetailRow("Descubrimiento", element.formatDiscoveryYear())
        }

        // Propiedades térmicas y calores
        DetailSectionCard(title = "Térmicas y calores") {
            DetailRow(
                "Punto de fusión",
                element.meltingPointK?.let { temperatureUnit.formatWithUnit(it, 2) } ?: "N/A",
            )
            DetailRow(
                "Punto de ebullición",
                element.boilingPointK?.let { temperatureUnit.formatWithUnit(it, 2) } ?: "N/A",
            )
            DetailRow(
                "Calor específico",
                element.thermalHeat.specificJKgK?.let { "${ElementProperty.formatNumericCompact(it)} J/(kg·K)" } ?: "N/A",
            )
            DetailRow(
                "Calor de vaporización",
                element.thermalHeat.vaporizationKjMol?.let { "${ElementProperty.formatNumericCompact(it)} kJ/mol" } ?: "N/A",
            )
            DetailRow(
                "Calor de fusión",
                element.thermalHeat.fusionKjMol?.let { "${ElementProperty.formatNumericCompact(it)} kJ/mol" } ?: "N/A",
            )
        }

        // Propiedades electrónicas y energías de ionización
        DetailSectionCard(title = "Electrónicas e ionización") {
            DetailRow("Pauling", element.electronegativityPauling?.toString() ?: "N/A")
            DetailRow(
                "Afinidad electrónica",
                element.electronAffinityKjMol?.let {
                    "${ElementProperty.formatNumericCompact(energyUnit.convertFromKjMol(it))} ${energyUnit.symbol}"
                } ?: "N/A",
            )
            if (element.ionizationEnergiesKjMol.isEmpty()) {
                DetailRow("Energías de ionización", "N/A")
            } else {
                val preview = element.ionizationEnergiesKjMol.take(8)
                preview.forEachIndexed { idx, value ->
                    DetailRow(
                        "${idx + 1}.ª ionización",
                        "${ElementProperty.formatNumericCompact(energyUnit.convertFromKjMol(value))} ${energyUnit.symbol}",
                    )
                }
                if (element.ionizationEnergiesKjMol.size > 8) {
                    Text(
                        text = "+${element.ionizationEnergiesKjMol.size - 8} niveles adicionales disponibles en el selector de la tabla.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Radios atómicos
        DetailSectionCard(title = "Radios atómicos (pm)") {
            DetailRow("Calculado", element.radiiPm.calculated?.let { "$it pm" } ?: "N/A")
            DetailRow("Empírico", element.radiiPm.empirical?.let { "$it pm" } ?: "N/A")
            DetailRow("Covalente", element.radiiPm.covalent?.let { "$it pm" } ?: "N/A")
            DetailRow("van der Waals", element.radiiPm.vanDerWaals?.let { "$it pm" } ?: "N/A")
        }

        // Dureza y módulos elásticos
        DetailSectionCard(title = "Dureza y módulos elásticos") {
            DetailRow("Brinell", element.hardness.brinellMpa?.let { "${ElementProperty.formatNumericCompact(it)} MPa" } ?: "N/A")
            DetailRow("Mohs", element.hardness.mohs?.toString() ?: "N/A")
            DetailRow("Vickers", element.hardness.vickersMpa?.let { "${ElementProperty.formatNumericCompact(it)} MPa" } ?: "N/A")
            DetailRow("Módulo volumétrico", element.elasticModuliGpa.bulk?.let { "$it GPa" } ?: "N/A")
            DetailRow("Módulo de cizalladura", element.elasticModuliGpa.shear?.let { "$it GPa" } ?: "N/A")
            DetailRow("Módulo de Young", element.elasticModuliGpa.young?.let { "$it GPa" } ?: "N/A")
        }

        // Densidad y conductividad
        DetailSectionCard(title = "Densidad y conductividad") {
            DetailRow(
                "Densidad",
                element.densityGCm3?.let {
                    "${ElementProperty.formatNumericCompact(densityUnit.convertFromGCm3(it))} ${densityUnit.symbol}"
                } ?: "N/A",
            )
            DetailRow(
                "Conductividad térmica",
                element.conductivity.thermalWMK?.let { "${ElementProperty.formatNumericCompact(it)} W/(m·K)" } ?: "N/A",
            )
            DetailRow(
                "Conductividad eléctrica",
                element.conductivity.electricalSM?.let {
                    "${ElementProperty.formatNumericCompact(electricUnit.convertFromSM(it))} ${electricUnit.symbol}"
                } ?: "N/A",
            )
        }

        // Abundancias (% en masa)
        DetailSectionCard(title = "Abundancia (% en masa)") {
            DetailRow("Universo", element.abundancesPercent.universe?.let { "${ElementProperty.formatNumericCompact(it)} %" } ?: "N/A")
            DetailRow("Sistema solar", element.abundancesPercent.solar?.let { "${ElementProperty.formatNumericCompact(it)} %" } ?: "N/A")
            DetailRow("Meteoritos (CI)", element.abundancesPercent.meteor?.let { "${ElementProperty.formatNumericCompact(it)} %" } ?: "N/A")
            DetailRow("Corteza terrestre", element.abundancesPercent.crust?.let { "${ElementProperty.formatNumericCompact(it)} %" } ?: "N/A")
            DetailRow("Océanos", element.abundancesPercent.ocean?.let { "${ElementProperty.formatNumericCompact(it)} %" } ?: "N/A")
            DetailRow("Cuerpo humano", element.abundancesPercent.human?.let { "${ElementProperty.formatNumericCompact(it)} %" } ?: "N/A")
        }

        Text(
            text = stringResource(R.string.app_copyright),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp),
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (value == "N/A") {
                MaterialTheme.colorScheme.outline
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnitRow(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp),
        )
        SingleChoiceSegmentedButtonRow {
            options.forEachIndexed { idx, opt ->
                SegmentedButton(
                    selected = idx == selectedIndex,
                    onClick = { onSelect(idx) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
                    label = { Text(opt, style = MaterialTheme.typography.labelSmall) },
                )
            }
        }
    }
}
