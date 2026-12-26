/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain

import es.tablaperiodica.app.domain.calculation.HeatmapNormalizer
import es.tablaperiodica.app.domain.calculation.PropertyRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HeatmapNormalizerTest {

    @Test
    fun linearNormalization_handlesNegativeAndNullValues() {
        val values = listOf(-200.0, 0.0, null, 200.0, Double.NaN)
        val range = HeatmapNormalizer.computeRange(values, preferLogScale = true)!!
        assertFalse(range.isLogScale)
        assertEquals(-200.0, range.min, 1e-6)
        assertEquals(200.0, range.max, 1e-6)
        assertEquals(0.0f, HeatmapNormalizer.normalize(-200.0, range)!!, 1e-5f)
        assertEquals(0.5f, HeatmapNormalizer.normalize(0.0, range)!!, 1e-5f)
        assertEquals(1.0f, HeatmapNormalizer.normalize(200.0, range)!!, 1e-5f)
        assertNull(HeatmapNormalizer.normalize(null, range))
        assertNull(HeatmapNormalizer.normalize(Double.POSITIVE_INFINITY, range))
    }

    @Test
    fun logNormalization_mapsOrdersOfMagnitudeEvenly() {
        val values = listOf(1.0, 10.0, 100.0, 1000.0)
        val range = HeatmapNormalizer.computeRange(values, preferLogScale = true)!!
        assertTrue(range.isLogScale)
        assertEquals(0.0f, HeatmapNormalizer.normalize(1.0, range)!!, 1e-5f)
        assertEquals(1.0f / 3.0f, HeatmapNormalizer.normalize(10.0, range)!!, 1e-4f)
        assertEquals(2.0f / 3.0f, HeatmapNormalizer.normalize(100.0, range)!!, 1e-4f)
        assertEquals(1.0f, HeatmapNormalizer.normalize(1000.0, range)!!, 1e-5f)
    }

    @Test
    fun degenerateRange_returnsMidpointAndClampsOutOfRange() {
        val single = PropertyRange(min = 5.0, max = 5.0, isLogScale = false)
        assertEquals(0.5f, HeatmapNormalizer.normalize(5.0, single)!!, 1e-5f)

        val normal = PropertyRange(min = 10.0, max = 20.0, isLogScale = false)
        assertEquals(0.0f, HeatmapNormalizer.normalize(0.0, normal)!!, 1e-5f)
        assertEquals(1.0f, HeatmapNormalizer.normalize(50.0, normal)!!, 1e-5f)
    }

    @Test
    fun wcagContrastRatio_blackOnWhiteIs21() {
        val black = HeatmapNormalizer.relativeLuminance(0f, 0f, 0f)
        val white = HeatmapNormalizer.relativeLuminance(1f, 1f, 1f)
        assertEquals(21.0f, HeatmapNormalizer.contrastRatio(black, white), 0.05f)
    }
}
