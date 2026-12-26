/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import es.tablaperiodica.app.domain.model.TemperatureUnit
import es.tablaperiodica.app.ui.state.PeriodicTableUiState
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Control deslizante de temperatura (0 K – 6000 K) con entrada numérica exacta,
 * selector K / °C / °F y feedback háptico sutil al cambiar de tramo, además del
 * slider histórico opcional de año de descubrimiento.
 *
 * Usa `FlowRow` para adaptarse sin desbordamientos a móviles estrechos (`360 dp`)
 * y *App Bubbles*, y preserva el texto en edición mientras el campo tiene foco.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TemperatureAndYearControls(
    temperatureKelvin: Double,
    temperatureUnit: TemperatureUnit,
    discoveryTimelineEnabled: Boolean,
    maxDiscoveryYear: Int,
    discoveredCount: Int,
    isCompact: Boolean,
    onTemperatureKelvinChange: (Double) -> Unit,
    onTemperatureValueChange: (Double) -> Unit,
    onSelectTemperatureUnit: (TemperatureUnit) -> Unit,
    onResetStp: () -> Unit,
    onToggleTimeline: (Boolean) -> Unit,
    onMaxDiscoveryYearChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    var textValue by remember { mutableStateOf(temperatureUnit.formatValue(temperatureKelvin, 1)) }
    var isInputFocused by remember { mutableStateOf(false) }
    var lastHapticBucket by remember { mutableIntStateOf((temperatureKelvin / 100.0).toInt()) }

    val tempSliderState = rememberSliderState(
        value = temperatureKelvin.toFloat(),
        trackRange = TemperatureUnit.MIN_KELVIN.toFloat()..TemperatureUnit.MAX_KELVIN.toFloat(),
    )
    val yearSliderState = rememberSliderState(
        value = yearToSlider(maxDiscoveryYear),
        trackRange = 0f..1f,
    )

    // Sincroniza el campo de texto solo cuando no está en edición o al cambiar de unidad
    LaunchedEffect(temperatureUnit) {
        textValue = temperatureUnit.formatValue(temperatureKelvin, 1)
    }
    LaunchedEffect(temperatureKelvin, isInputFocused) {
        if (!isInputFocused) {
            textValue = temperatureUnit.formatValue(temperatureKelvin, 1)
        }
        val targetF = temperatureKelvin.toFloat()
        if (abs(tempSliderState.value - targetF) > 0.5f) {
            tempSliderState.value = targetF
        }
    }
    LaunchedEffect(maxDiscoveryYear) {
        val targetProgress = yearToSlider(maxDiscoveryYear)
        if (abs(yearSliderState.value - targetProgress) > 0.002f) {
            yearSliderState.value = targetProgress
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Temp.",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { input ->
                        textValue = input
                        val normalized = input.replace(',', '.').trim()
                        val parsed = normalized.toDoubleOrNull()
                        if (parsed != null) {
                            onTemperatureValueChange(parsed)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .width(if (isCompact) 88.dp else 104.dp)
                        .onFocusChanged { focusState ->
                            val wasFocused = isInputFocused
                            isInputFocused = focusState.isFocused
                            if (wasFocused && !focusState.isFocused) {
                                val parsed = textValue.replace(',', '.').trim().toDoubleOrNull()
                                if (parsed != null) {
                                    onTemperatureValueChange(parsed)
                                }
                                textValue = temperatureUnit.formatValue(temperatureKelvin, 1)
                            }
                        }
                        .semantics {
                            contentDescription = "Temperatura exacta en ${temperatureUnit.displayNameEs}"
                        },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val parsed = textValue.replace(',', '.').trim().toDoubleOrNull()
                            if (parsed != null) {
                                onTemperatureValueChange(parsed)
                            }
                            textValue = temperatureUnit.formatValue(temperatureKelvin, 1)
                            focusManager.clearFocus()
                        },
                    ),
                    shape = RoundedCornerShape(10.dp),
                )
            }

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.semantics { contentDescription = "Unidad de temperatura" },
            ) {
                TemperatureUnit.entries.forEachIndexed { index, unit ->
                    SegmentedButton(
                        selected = unit == temperatureUnit,
                        onClick = { onSelectTemperatureUnit(unit) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = TemperatureUnit.entries.size,
                        ),
                        label = {
                            Text(
                                text = unit.symbol,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                    )
                }
            }

            FilterChip(
                selected = abs(temperatureKelvin - TemperatureUnit.STP_KELVIN) < 0.6,
                onClick = {
                    focusManager.clearFocus()
                    onResetStp()
                    textValue = temperatureUnit.formatValue(TemperatureUnit.STP_KELVIN, 1)
                },
                label = {
                    Text(
                        text = if (isCompact) "STP" else "298 K",
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                modifier = Modifier.semantics {
                    contentDescription = "Restablecer temperatura estándar de 298,15 Kelvin"
                },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Slider(
                state = tempSliderState,
                onValueChange = { raw ->
                    tempSliderState.value = raw
                    val newK = raw.toDouble()
                    val bucket = (newK / 100.0).toInt()
                    if (bucket != lastHapticBucket) {
                        lastHapticBucket = bucket
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onTemperatureKelvinChange(newK)
                },
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = "Control deslizante de temperatura. Actual: ${temperatureUnit.formatWithUnit(temperatureKelvin)}"
                    },
            )
            FilterChip(
                selected = discoveryTimelineEnabled,
                onClick = { onToggleTimeline(!discoveryTimelineEnabled) },
                label = {
                    Text(
                        text = if (isCompact) "Año" else "Historia",
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                modifier = Modifier.semantics {
                    contentDescription = if (discoveryTimelineEnabled) {
                        "Ocultar línea temporal de descubrimiento"
                    } else {
                        "Mostrar línea temporal de descubrimiento"
                    }
                },
            )
        }

        AnimatedVisibility(visible = discoveryTimelineEnabled) {
            val yearLabel = if (maxDiscoveryYear < 0) "${-maxDiscoveryYear} a. C." else maxDiscoveryYear.toString()
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Descubiertos hasta $yearLabel",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "$discoveredCount / 118",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Slider(
                    state = yearSliderState,
                    onValueChange = { p ->
                        yearSliderState.value = p
                        onMaxDiscoveryYearChange(sliderToYear(p))
                    },
                    modifier = Modifier.semantics {
                        contentDescription = "Año máximo de descubrimiento: $yearLabel. $discoveredCount de 118 elementos visibles."
                    },
                )
            }
        }
    }
}

private fun yearToSlider(year: Int): Float = when {
    year <= 1650 -> {
        val ratio = (year - PeriodicTableUiState.MIN_DISCOVERY_YEAR).toFloat() /
            (1650 - PeriodicTableUiState.MIN_DISCOVERY_YEAR).toFloat()
        (ratio * 0.15f).coerceIn(0f, 0.15f)
    }
    else -> {
        val ratio = (year - 1650).toFloat() / (PeriodicTableUiState.MAX_DISCOVERY_YEAR - 1650).toFloat()
        (0.15f + ratio * 0.85f).coerceIn(0.15f, 1f)
    }
}

private fun sliderToYear(progress: Float): Int = when {
    progress <= 0.15f -> {
        val r = (progress / 0.15f).coerceIn(0f, 1f)
        (PeriodicTableUiState.MIN_DISCOVERY_YEAR +
            r * (1650 - PeriodicTableUiState.MIN_DISCOVERY_YEAR)).roundToInt()
    }
    else -> {
        val r = ((progress - 0.15f) / 0.85f).coerceIn(0f, 1f)
        (1650 + r * (PeriodicTableUiState.MAX_DISCOVERY_YEAR - 1650)).roundToInt()
    }
}
