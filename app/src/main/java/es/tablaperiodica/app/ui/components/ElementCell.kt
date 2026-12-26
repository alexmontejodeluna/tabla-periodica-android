/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.PhysicalState
import es.tablaperiodica.app.ui.state.ElementCellModel
import es.tablaperiodica.app.ui.theme.LocalColorBlindPalette
import es.tablaperiodica.app.ui.theme.LocalIsDarkTheme
import es.tablaperiodica.app.ui.theme.ScientificPalette
import es.tablaperiodica.app.ui.theme.accessibleOnColor

/**
 * Celda interactiva individual inspirada en Ptable (#Propiedades).
 * Aplica shape morphing con resorte al seleccionarse, contraste WCAG automático
 * y semántica TalkBack completa.
 */
@Composable
fun ElementCell(
    model: ElementCellModel,
    activeProperty: ElementProperty,
    showName: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val colorBlind = LocalColorBlindPalette.current

    val targetBg = when {
        activeProperty == ElementProperty.STATE ->
            ScientificPalette.stateBackground(model.state, isDark, colorBlind)
        activeProperty.isNumericHeatmap -> {
            val heat = model.normalizedHeat
            if (heat == null || model.isMissingValue) {
                ScientificPalette.missingValueColor(isDark)
            } else {
                ScientificPalette.heatmapColor(heat, colorBlind)
            }
        }
        else -> ScientificPalette.seriesColor(model.element.series, isDark, colorBlind)
    }

    val background by animateColorAsState(
        targetValue = targetBg,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "cell_bg",
    )
    val contentColor = accessibleOnColor(targetBg)
    val alpha by animateFloatAsState(
        targetValue = if (model.isHighlighted || model.isSelected || model.isCompared) 1f else 0.22f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "cell_alpha",
    )
    val corner by animateDpAsState(
        targetValue = when {
            model.isSelected -> 12.dp
            model.isCompared -> 10.dp
            else -> 4.dp
        },
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "cell_corner",
    )

    val borderStroke = when {
        model.isSelected -> BorderStroke(2.2.dp, MaterialTheme.colorScheme.onSurface)
        model.isCompared -> BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary)
        else -> BorderStroke(0.6.dp, contentColor.copy(alpha = 0.22f))
    }

    val symbolBadgeColor = when {
        activeProperty == ElementProperty.SERIES && model.state != PhysicalState.SOLID ->
            ScientificPalette.stateIndicatorColor(model.state, isDark, colorBlind)
        else -> contentColor
    }

    Surface(
        shape = RoundedCornerShape(corner),
        color = background,
        border = borderStroke,
        shadowElevation = if (model.isSelected) 4.dp else 0.dp,
        modifier = modifier
            .graphicsLayer { this.alpha = alpha }
            .semantics(mergeDescendants = true) {
                contentDescription = model.contentDescriptionEs
                selected = model.isSelected
            }
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = model.element.atomicNumber.toString(),
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor.copy(alpha = 0.9f),
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .background(
                            color = if (model.state == PhysicalState.SOLID) {
                                Color.Transparent
                            } else {
                                contentColor.copy(alpha = 0.14f)
                            },
                            shape = RoundedCornerShape(2.dp),
                        )
                        .padding(horizontal = 1.dp),
                ) {
                    Text(
                        text = model.state.shortCode,
                        fontSize = 6.5.sp,
                        lineHeight = 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (model.state == PhysicalState.SOLID) {
                            contentColor.copy(alpha = 0.55f)
                        } else {
                            contentColor
                        },
                        maxLines = 1,
                    )
                }
            }

            Text(
                text = model.element.symbol,
                fontSize = 15.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (activeProperty == ElementProperty.SERIES && model.state != PhysicalState.SOLID) {
                    accessibleHighContrastStateTint(symbolBadgeColor, targetBg, contentColor)
                } else {
                    contentColor
                },
                maxLines = 1,
                textAlign = TextAlign.Center,
            )

            if (showName) {
                Text(
                    text = model.element.nameEs,
                    fontSize = 6.8.sp,
                    lineHeight = 7.5.sp,
                    color = contentColor.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }

            Text(
                text = model.displayValue,
                fontSize = 7.sp,
                lineHeight = 8.sp,
                fontWeight = if (model.isMissingValue) FontWeight.Normal else FontWeight.Medium,
                color = contentColor.copy(alpha = if (model.isMissingValue) 0.65f else 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun accessibleHighContrastStateTint(
    preferred: Color,
    background: Color,
    fallback: Color,
): Color {
    val bgLum = es.tablaperiodica.app.domain.calculation.HeatmapNormalizer.relativeLuminance(
        background.red,
        background.green,
        background.blue,
    )
    val prefLum = es.tablaperiodica.app.domain.calculation.HeatmapNormalizer.relativeLuminance(
        preferred.red,
        preferred.green,
        preferred.blue,
    )
    return if (es.tablaperiodica.app.domain.calculation.HeatmapNormalizer.contrastRatio(bgLum, prefLum) >= 3.5f) {
        preferred
    } else {
        fallback
    }
}
