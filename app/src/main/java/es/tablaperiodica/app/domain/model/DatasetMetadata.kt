/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class ScientificSource(
    val name: String,
    val license: String,
    val url: String,
    val fields: String,
)

@Immutable
data class DatasetMetadata(
    val schemaVersion: Int,
    val generatedBy: String,
    val elementCount: Int,
    val nullPolicy: String,
    val sources: List<ScientificSource>,
    val author: String = "Alejandro Montejo de Luna",
)

@Immutable
data class ElementDataset(
    val metadata: DatasetMetadata,
    val elements: List<Element>,
)
