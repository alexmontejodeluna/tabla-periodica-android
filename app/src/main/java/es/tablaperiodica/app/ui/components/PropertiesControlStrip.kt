/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.tablaperiodica.app.domain.calculation.PropertyRange
import es.tablaperiodica.app.domain.model.ConductivityElectricUnit
import es.tablaperiodica.app.domain.model.DensityUnit
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.EnergyUnit
import es.tablaperiodica.app.domain.model.PropertyCategory
import es.tablaperiodica.app.domain.model.TemperatureUnit
import es.tablaperiodica.app.ui.theme.LocalColorBlindPalette
import es.tablaperiodica.app.ui.theme.LocalIsDarkTheme
import es.tablaperiodica.app.ui.theme.ScientificPalette

/**
 * Selector jerárquico por categoría y propiedad (29 propiedades reales),
 * selector de nivel de energía de ionización (1.ª, 2.ª, 3.ª, …) y barra de gradiente continuo.
 */
@Composable
fun PropertiesControlStrip(
    activeProperty: ElementProperty,
    propertyRange: PropertyRange?,
    ionizationLevel: Int,
    maxIonizationLevel: Int,
    temperatureUnit: TemperatureUnit,
    densityUnit: DensityUnit,
    energyUnit: EnergyUnit,
    electricUnit: ConductivityElectricUnit,
    onSelectProperty: (ElementProperty) -> Unit,
    onSelectIonizationLevel: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeCategory = activeProperty.category
    val propertiesInCategory = ElementProperty.propertiesIn(activeCategory)
    val isDark = LocalIsDarkTheme.current
    val colorBlind = LocalColorBlindPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Selector de categorías
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PropertyCategory.entries.forEach { category ->
                val isSelected = category == activeCategory
                val corner by animateDpAsState(
                    targetValue = if (isSelected) 18.dp else 8.dp,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "cat_corner",
                )
                val bg by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "cat_bg",
                )
                Surface(
                    shape = RoundedCornerShape(corner),
                    color = bg,
                    modifier = Modifier
                        .semantics {
                            contentDescription = "Categoría ${category.displayNameEs}"
                            selected = isSelected
                        }
                        .clickable(role = Role.Tab) {
                            ElementProperty.propertiesIn(category).firstOrNull()?.let(onSelectProperty)
                        },
                ) {
                    Text(
                        text = category.displayNameEs,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Selector de propiedades dentro de la categoría
        if (propertiesInCategory.size > 1 || activeProperty == ElementProperty.IONIZATION_ENERGY) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                propertiesInCategory.forEach { prop ->
                    val isSelected = prop == activeProperty
                    Surface(
                        shape = RoundedCornerShape(if (isSelected) 14.dp else 8.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .semantics {
                                contentDescription = "Propiedad ${prop.displayNameEs}"
                                selected = isSelected
                            }
                            .clickable(role = Role.RadioButton) { onSelectProperty(prop) },
                    ) {
                        Text(
                            text = prop.shortLabelEs,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        // Selector de nivel para Energía de Ionización (1.ª, 2.ª, 3.ª, …)
        AnimatedVisibility(visible = activeProperty == ElementProperty.IONIZATION_ENERGY) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Nivel:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val levels = (1..minOf(maxIonizationLevel, 30)).toList()
                levels.forEach { level ->
                    val isSelected = level == ionizationLevel
                    Surface(
                        shape = RoundedCornerShape(if (isSelected) 12.dp else 6.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        modifier = Modifier
                            .semantics {
                                contentDescription = "${level}ª energía de ionización"
                                selected = isSelected
                            }
                            .clickable(role = Role.RadioButton) { onSelectIonizationLevel(level) },
                    ) {
                        Text(
                            text = "$level.ª",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        // Barra visual de gradiente dinámico (solo para propiedades numéricas)
        AnimatedVisibility(visible = activeProperty.isNumericHeatmap && propertyRange != null) {
            if (propertyRange != null) {
                val unit = activeProperty.unitLabel(temperatureUnit, densityUnit, energyUnit, electricUnit)
                val minText = activeProperty.formatLegendValue(
                    propertyRange.min,
                    temperatureUnit,
                    densityUnit,
                    energyUnit,
                    electricUnit,
                )
                val maxText = activeProperty.formatLegendValue(
                    propertyRange.max,
                    temperatureUnit,
                    densityUnit,
                    energyUnit,
                    electricUnit,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = minText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                Brush.horizontalGradient(
                                    ScientificPalette.heatmapStops(colorBlind),
                                ),
                            ),
                    )
                    Text(
                        text = "$maxText $unit".trim(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (propertyRange.isLogScale) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = "Log",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(ScientificPalette.missingValueColor(isDark)),
                        )
                        Text(
                            text = "N/A",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
