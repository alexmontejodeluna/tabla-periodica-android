/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.data

import es.tablaperiodica.app.data.dto.ElementDatasetDto
import es.tablaperiodica.app.data.mapper.ElementMapper
import es.tablaperiodica.app.domain.calculation.PhysicalStateCalculator
import es.tablaperiodica.app.domain.calculation.TableLayoutCalculator
import es.tablaperiodica.app.domain.model.PhysicalState
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DatasetIntegrityTest {

    private fun loadBundledDataset() = run {
        val candidates = listOf(
            File("src/main/assets/elements_es.json"),
            File("app/src/main/assets/elements_es.json"),
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("No se encontró elements_es.json en ${candidates.map { it.absolutePath }}")
        val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
        ElementMapper.toDomain(json.decodeFromString<ElementDatasetDto>(file.readText(Charsets.UTF_8)))
    }

    @Test
    fun dataset_containsAll118ElementsAndSources() {
        val dataset = loadBundledDataset()
        assertEquals(118, dataset.elements.size)
        assertEquals("Alejandro Montejo de Luna", dataset.metadata.author)
        assertEquals((1..118).toList(), dataset.elements.map { it.atomicNumber })
        assertTrue(dataset.metadata.sources.size >= 4)
        assertTrue(dataset.elements.all { it.nameEs.isNotBlank() })
        assertTrue(dataset.elements.all { it.wikipediaEsUrl.startsWith("https://es.wikipedia.org/wiki/") })
    }

    @Test
    fun dataset_hasZeroCollisionsIn18And32ColumnLayouts() {
        val elements = loadBundledDataset().elements
        val coords18 = elements.map { TableLayoutCalculator.coordinateFor(it, wideLayout = false) }
        val coords32 = elements.map { TableLayoutCalculator.coordinateFor(it, wideLayout = true) }
        assertEquals(118, coords18.toSet().size)
        assertEquals(118, coords32.toSet().size)
    }

    @Test
    fun dataset_respectsScientificRealityAndNullPolicy() {
        val byZ = loadBundledDataset().elements.associateBy { it.atomicNumber }
        assertEquals(PhysicalState.GAS, PhysicalStateCalculator.calculateState(byZ.getValue(1), 298.15))
        assertEquals(PhysicalState.LIQUID, PhysicalStateCalculator.calculateState(byZ.getValue(35), 298.15))
        assertEquals(PhysicalState.LIQUID, PhysicalStateCalculator.calculateState(byZ.getValue(80), 298.15))
        assertEquals(PhysicalState.SOLID, PhysicalStateCalculator.calculateState(byZ.getValue(50), 298.15))
        assertEquals(PhysicalState.SOLID, PhysicalStateCalculator.calculateState(byZ.getValue(26), 298.15))
        assertNull(byZ.getValue(2).meltingPointK)
        assertNull(byZ.getValue(118).hardness.mohs)
        assertNull(byZ.getValue(118).elasticModuliGpa.young)
        assertEquals("Wolframio", byZ.getValue(74).nameEs)
    }
}
