/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.calculation

import androidx.compose.runtime.Immutable
import es.tablaperiodica.app.domain.model.Element

@Immutable
data class GridCoordinate(
    val row: Int,
    val col: Int,
)

@Immutable
data class SeriesMarker(
    val label: String,
    val subLabel: String,
    val row: Int,
    val col: Int,
)

/**
 * Calcula las coordenadas `(row, col)` exactas para la tabla estándar de 18 columnas
 * y la tabla ancha de 32 columnas (sin solapamientos ni huecos).
 */
object TableLayoutCalculator {

    const val STANDARD_COLUMNS = 18
    const val STANDARD_ROWS = 10 // 0..6 periodos, 7 separador, 8 lantánidos, 9 actínidos
    const val WIDE_COLUMNS = 32
    const val WIDE_ROWS = 7

    fun columnCount(wideLayout: Boolean): Int =
        if (wideLayout) WIDE_COLUMNS else STANDARD_COLUMNS

    fun rowCount(wideLayout: Boolean): Int =
        if (wideLayout) WIDE_ROWS else STANDARD_ROWS

    fun coordinateFor(element: Element, wideLayout: Boolean): GridCoordinate {
        val z = element.atomicNumber
        return if (wideLayout) coordinateWide32(element, z) else coordinateStandard18(element, z)
    }

    private fun coordinateStandard18(element: Element, z: Int): GridCoordinate {
        return when {
            z in 57..71 -> GridCoordinate(row = 8, col = 3 + (z - 57))
            z in 89..103 -> GridCoordinate(row = 9, col = 3 + (z - 89))
            else -> {
                val col = (element.group ?: error("Elemento Z=$z sin grupo")) - 1
                val row = element.period - 1
                GridCoordinate(row = row, col = col)
            }
        }
    }

    private fun coordinateWide32(element: Element, z: Int): GridCoordinate {
        return when {
            z in 57..71 -> GridCoordinate(row = 5, col = 2 + (z - 57))
            z in 89..103 -> GridCoordinate(row = 6, col = 2 + (z - 89))
            else -> {
                val group = element.group ?: error("Elemento Z=$z sin grupo")
                val row = element.period - 1
                val col = if (group <= 2) group - 1 else group + 13
                GridCoordinate(row = row, col = col)
            }
        }
    }

    fun standardMarkers(): List<SeriesMarker> = listOf(
        SeriesMarker(label = "57–71", subLabel = "La–Lu", row = 5, col = 2),
        SeriesMarker(label = "89–103", subLabel = "Ac–Lr", row = 6, col = 2),
    )
}
