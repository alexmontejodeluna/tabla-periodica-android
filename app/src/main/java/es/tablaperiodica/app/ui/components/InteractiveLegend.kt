/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.tablaperiodica.app.domain.model.ElementBlock
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.PhysicalState
import es.tablaperiodica.app.ui.theme.LocalColorBlindPalette
import es.tablaperiodica.app.ui.theme.LocalIsDarkTheme
import es.tablaperiodica.app.ui.theme.ScientificPalette

/**
 * Leyenda interactiva para resaltar series químicas, bloques (s/p/d/f) y
 * estados físicos en tiempo real con shape morphing expresivo.
 */
@Composable
fun InteractiveLegend(
    selectedSeries: ElementSeries?,
    selectedBlock: ElementBlock?,
    selectedState: PhysicalState?,
    stateCounts: Map<PhysicalState, Int>,
    hasActiveFilters: Boolean,
    onToggleSeries: (ElementSeries) -> Unit,
    onToggleBlock: (ElementBlock) -> Unit,
    onToggleState: (PhysicalState) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val colorBlind = LocalColorBlindPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Fila 1: Estado de la materia (con conteo en vivo) + Bloques s/p/d/f + Limpiar filtros
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Estado:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PhysicalState.entries.forEach { state ->
                val count = stateCounts[state] ?: 0
                val isSelected = selectedState == state
                val swatch = ScientificPalette.stateBackground(state, isDark, colorBlind)
                LegendChip(
                    label = "${state.shortCode} ${state.displayNameEs} ($count)",
                    swatchColor = swatch,
                    isSelected = isSelected,
                    contentDesc = "Filtrar por estado ${state.displayNameEs}, $count elementos",
                    onClick = { onToggleState(state) },
                )
            }

            Text(
                text = "Bloque:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp),
            )
            ElementBlock.entries.forEach { block ->
                val isSelected = selectedBlock == block
                LegendChip(
                    label = block.label,
                    swatchColor = null,
                    isSelected = isSelected,
                    contentDesc = "Filtrar por bloque ${block.label}",
                    onClick = { onToggleBlock(block) },
                )
            }

            if (hasActiveFilters) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .semantics {
                            contentDescription = "Limpiar todos los filtros activos"
                        }
                        .clickable(role = Role.Button, onClick = onClearFilters),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Limpiar",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }

        // Fila 2: Las 10 series químicas de Ptable
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Series:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ElementSeries.entries.forEach { series ->
                val color = ScientificPalette.seriesColor(series, isDark, colorBlind)
                LegendChip(
                    label = series.shortLabelEs,
                    swatchColor = color,
                    isSelected = selectedSeries == series,
                    contentDesc = "Filtrar por serie ${series.displayNameEs}",
                    onClick = { onToggleSeries(series) },
                )
            }
        }
    }
}

@Composable
private fun LegendChip(
    label: String,
    swatchColor: Color?,
    isSelected: Boolean,
    contentDesc: String,
    onClick: () -> Unit,
) {
    // Shape morphing Material 3 Expressive: pasa de redondeado suave a cápsula completa al activarse
    val cornerRadius by animateDpAsState(
        targetValue = if (isSelected) 20.dp else 8.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "legend_corner",
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        },
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "legend_bg",
    )
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 0.75.dp, borderColor),
        modifier = Modifier
            .semantics {
                contentDescription = contentDesc
                selected = isSelected
            }
            .clickable(role = Role.Checkbox, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (swatchColor != null) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(swatchColor),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
            )
        }
    }
}
