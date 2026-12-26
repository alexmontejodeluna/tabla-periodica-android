/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.tablaperiodica.app.R
import es.tablaperiodica.app.domain.calculation.TableLayoutCalculator
import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.ui.state.ElementCellModel
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Lienzo interactivo GPU-acelerado (120 Hz) de la tabla periódica (18 o 32 columnas)
 * con pellizco para zoom (*pinch-to-zoom*), paneo bidimensional suave, doble toque
 * y botón de ajuste a pantalla.
 */
@Composable
fun PeriodicTableCanvas(
    cellModels: List<ElementCellModel>,
    activeProperty: ElementProperty,
    wideLayout: Boolean,
    onElementClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cellWidthDp = 56.dp
    val cellHeightDp = 64.dp
    val gapDp = 3.dp
    val rowHeaderWidthDp = 20.dp
    val colHeaderHeightDp = 18.dp
    val paddingDp = 12.dp

    val colCount = TableLayoutCalculator.columnCount(wideLayout)
    val rowCount = TableLayoutCalculator.rowCount(wideLayout)
    val markers = remember(wideLayout) {
        if (wideLayout) emptyList() else TableLayoutCalculator.standardMarkers()
    }

    val totalGridWidthDp = paddingDp * 2 + rowHeaderWidthDp + (cellWidthDp + gapDp) * colCount
    val totalGridHeightDp = paddingDp * 2 + colHeaderHeightDp + (cellHeightDp + gapDp) * rowCount

    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clipToBounds(),
    ) {
        val viewportWidthPx = with(density) { maxWidth.toPx() }
        val viewportHeightPx = with(density) { maxHeight.toPx() }
        val contentWidthPx = with(density) { totalGridWidthDp.toPx() }
        val contentHeightPx = with(density) { totalGridHeightDp.toPx() }

        val fitScale = remember(viewportWidthPx, viewportHeightPx, contentWidthPx, contentHeightPx) {
            if (contentWidthPx <= 0f || contentHeightPx <= 0f) {
                1f
            } else {
                min(viewportWidthPx / contentWidthPx, viewportHeightPx / contentHeightPx)
                    .coerceIn(0.28f, 1.4f)
            }
        }

        val initialOffset = remember(viewportWidthPx, viewportHeightPx, contentWidthPx, contentHeightPx, fitScale) {
            Offset(
                x = ((viewportWidthPx - contentWidthPx * fitScale) / 2f).coerceAtLeast(0f),
                y = ((viewportHeightPx - contentHeightPx * fitScale) / 2f).coerceAtLeast(0f),
            )
        }

        var scale by remember { mutableFloatStateOf(fitScale) }
        var offset by remember { mutableStateOf(initialOffset) }

        fun clampOffset(candidate: Offset, currentScale: Float): Offset {
            val scaledW = contentWidthPx * currentScale
            val scaledH = contentHeightPx * currentScale
            val margin = 96f
            val minX = if (scaledW <= viewportWidthPx) (viewportWidthPx - scaledW) / 2f else viewportWidthPx - scaledW - margin
            val maxX = if (scaledW <= viewportWidthPx) (viewportWidthPx - scaledW) / 2f else margin
            val minY = if (scaledH <= viewportHeightPx) (viewportHeightPx - scaledH) / 2f else viewportHeightPx - scaledH - margin
            val maxY = if (scaledH <= viewportHeightPx) (viewportHeightPx - scaledH) / 2f else margin
            return Offset(
                x = candidate.x.coerceIn(minX, maxX),
                y = candidate.y.coerceIn(minY, maxY),
            )
        }

        fun resetFit() {
            scale = fitScale
            offset = initialOffset
        }

        // Reajustar suavemente cuando cambia el modo 18/32 columnas o el tamaño de ventana
        LaunchedEffect(wideLayout, fitScale) {
            scale = fitScale
            offset = initialOffset
        }

        val animatedScale by animateFloatAsState(
            targetValue = scale,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "table_zoom",
        )
        val showNames = animatedScale >= 0.72f

        val cellWidthPx = with(density) { cellWidthDp.toPx() }
        val cellHeightPx = with(density) { cellHeightDp.toPx() }
        val gapPx = with(density) { gapDp.toPx() }
        val rowHeaderPx = with(density) { rowHeaderWidthDp.toPx() }
        val colHeaderPx = with(density) { colHeaderHeightDp.toPx() }
        val padPx = with(density) { paddingDp.toPx() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(fitScale, contentWidthPx, contentHeightPx) {
                    detectTapGestures(
                        onDoubleTap = { tap ->
                            if (scale > fitScale * 1.15f) {
                                resetFit()
                            } else {
                                val nextScale = (fitScale * 2.0f).coerceIn(fitScale, 3.0f)
                                val ratio = nextScale / scale
                                val newOffset = Offset(
                                    x = tap.x - (tap.x - offset.x) * ratio,
                                    y = tap.y - (tap.y - offset.y) * ratio,
                                )
                                scale = nextScale
                                offset = clampOffset(newOffset, nextScale)
                            }
                        },
                    )
                }
                .pointerInput(fitScale, contentWidthPx, contentHeightPx) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val minScale = (fitScale * 0.85f).coerceAtLeast(0.25f)
                        val maxScale = 3.2f
                        val newScale = (scale * zoom).coerceIn(minScale, maxScale)
                        val scaleFactor = newScale / scale
                        val newOffset = Offset(
                            x = centroid.x - (centroid.x - offset.x) * scaleFactor + pan.x,
                            y = centroid.y - (centroid.y - offset.y) * scaleFactor + pan.y,
                        )
                        scale = newScale
                        offset = clampOffset(newOffset, newScale)
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                    .size(width = totalGridWidthDp, height = totalGridHeightDp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0f)
                        translationX = offset.x
                        translationY = offset.y
                        scaleX = scale
                        scaleY = scale
                    },
            ) {
                // Cabeceras de grupos (1–18 en vista estándar, omitidas o compactas en 32 col)
                for (col in 0 until colCount) {
                    val groupLabel = when {
                        !wideLayout -> (col + 1).toString()
                        col <= 1 -> (col + 1).toString()
                        col in 2..16 -> ""
                        else -> (col - 13).toString()
                    }
                    if (groupLabel.isNotEmpty()) {
                        val x = padPx + rowHeaderPx + col * (cellWidthPx + gapPx)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset { IntOffset(x.roundToInt(), padPx.roundToInt()) }
                                .size(width = cellWidthDp, height = colHeaderHeightDp),
                        ) {
                            Text(
                                text = groupLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Cabeceras de periodos (1–7)
                for (row in 0 until 7) {
                    val y = padPx + colHeaderPx + row * (cellHeightPx + gapPx)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset { IntOffset(padPx.roundToInt(), y.roundToInt()) }
                            .size(width = rowHeaderWidthDp, height = cellHeightDp),
                    ) {
                        Text(
                            text = (row + 1).toString(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Etiquetas puente 57–71 y 89–103 en vista 18 columnas
                markers.forEach { marker ->
                    val x = padPx + rowHeaderPx + marker.col * (cellWidthPx + gapPx)
                    val y = padPx + colHeaderPx + marker.row * (cellHeightPx + gapPx)
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                            .size(width = cellWidthDp, height = cellHeightDp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = marker.label,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = marker.subLabel,
                                fontSize = 7.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Los 118 elementos posicionados con precisión geométrica
                cellModels.forEach { model ->
                    val x = padPx + rowHeaderPx + model.coordinate.col * (cellWidthPx + gapPx)
                    val y = padPx + colHeaderPx + model.coordinate.row * (cellHeightPx + gapPx)
                    ElementCell(
                        model = model,
                        activeProperty = activeProperty,
                        showName = showNames,
                        onClick = { onElementClick(model.element.atomicNumber) },
                        modifier = Modifier
                            .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                            .size(width = cellWidthDp, height = cellHeightDp),
                    )
                }
            }

            // Firma discreta del autor en la esquina inferior izquierda (sin interferir con los controles de zoom)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 14.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_copyright),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // Botones flotantes accesibles de zoom y ajuste a pantalla
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 4.dp,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(4.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val next = (scale / 1.25f).coerceAtLeast((fitScale * 0.85f).coerceAtLeast(0.25f))
                            scale = next
                            offset = clampOffset(offset, next)
                        },
                        modifier = Modifier.semantics { contentDescription = "Alejar tabla periódica" },
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = null)
                    }
                    FilledTonalIconButton(
                        onClick = { resetFit() },
                        modifier = Modifier.semantics { contentDescription = "Ajustar tabla periódica a la pantalla" },
                    ) {
                        Icon(Icons.Rounded.FitScreen, contentDescription = null)
                    }
                    FilledTonalIconButton(
                        onClick = {
                            val next = (scale * 1.25f).coerceAtMost(3.2f)
                            scale = next
                            offset = clampOffset(offset, next)
                        },
                        modifier = Modifier.semantics { contentDescription = "Acercar tabla periódica" },
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                    }
                }
            }
        }
    }
}
