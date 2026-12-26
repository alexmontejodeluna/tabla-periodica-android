/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.data.repository

import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementDataset

/**
 * Contrato desacoplado de acceso al dataset científico de los 118 elementos IUPAC.
 */
interface ElementRepository {
    suspend fun getDataset(): ElementDataset
    suspend fun getAllElements(): List<Element>
    suspend fun getByAtomicNumber(atomicNumber: Int): Element?
    suspend fun findByQuery(query: String): Element?
}
