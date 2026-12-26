/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.data.repository

import android.content.Context
import es.tablaperiodica.app.data.dto.ElementDatasetDto
import es.tablaperiodica.app.data.mapper.ElementMapper
import es.tablaperiodica.app.domain.calculation.ElementFilterEngine
import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementDataset
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Repositorio 100 % offline que decodifica `assets/elements_es.json` una sola vez
 * en un hilo de I/O y lo conserva en memoria para consultas instantáneas (120 Hz).
 */
class AssetElementRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val assetFileName: String = DEFAULT_ASSET_FILE,
) : ElementRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val mutex = Mutex()

    @Volatile
    private var cachedDataset: ElementDataset? = null

    override suspend fun getDataset(): ElementDataset {
        cachedDataset?.let { return it }
        return mutex.withLock {
            cachedDataset?.let { return it }
            val loaded = withContext(ioDispatcher) {
                val raw = context.assets.open(assetFileName).bufferedReader(Charsets.UTF_8).use {
                    it.readText()
                }
                val dto = json.decodeFromString<ElementDatasetDto>(raw)
                ElementMapper.toDomain(dto)
            }
            cachedDataset = loaded
            loaded
        }
    }

    override suspend fun getAllElements(): List<Element> = getDataset().elements

    override suspend fun getByAtomicNumber(atomicNumber: Int): Element? =
        getAllElements().firstOrNull { it.atomicNumber == atomicNumber }

    override suspend fun findByQuery(query: String): Element? =
        ElementFilterEngine.findBestMatch(getAllElements(), query)

    companion object {
        const val DEFAULT_ASSET_FILE = "elements_es.json"
    }
}
