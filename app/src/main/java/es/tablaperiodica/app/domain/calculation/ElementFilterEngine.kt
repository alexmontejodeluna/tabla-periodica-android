/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.calculation

import es.tablaperiodica.app.domain.model.Element
import es.tablaperiodica.app.domain.model.ElementBlock
import es.tablaperiodica.app.domain.model.ElementSeries
import es.tablaperiodica.app.domain.model.PhysicalState
import java.text.Normalizer
import java.util.Locale

/**
 * Motor de búsqueda y filtrado sin distinción de tildes ni mayúsculas,
 * incluyendo sinónimos habituales en español (p. ej. "tungsteno" -> Wolframio).
 */
object ElementFilterEngine {

    private val DIACRITICS_REGEX = Regex("\\p{Mn}+")

    private val SPANISH_ALIASES: Map<String, Int> = mapOf(
        "tungsteno" to 74,
        "wolfram" to 74,
        "volframio" to 74,
        "azogue" to 80,
        "cinc" to 30,
        "zirconio" to 40,
        "astato" to 85,
        "roentgen" to 111,
        "rutherford" to 104,
        "telurio" to 52,
        "niobio" to 41,
        "columbio" to 41,
        "yodo" to 53,
        "iodo" to 53,
    )

    fun normalizeQuery(text: String): String {
        val decomposed = Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
        return DIACRITICS_REGEX.replace(decomposed, "").lowercase(Locale.ROOT)
    }

    fun matchesSearch(element: Element, rawQuery: String): Boolean {
        val query = normalizeQuery(rawQuery)
        if (query.isEmpty()) return true

        val zString = element.atomicNumber.toString()
        if (zString == query || zString.startsWith(query)) return true

        val symbolNorm = normalizeQuery(element.symbol)
        if (symbolNorm == query || symbolNorm.startsWith(query)) return true

        val nameEsNorm = normalizeQuery(element.nameEs)
        if (nameEsNorm.contains(query)) return true

        val nameEnNorm = normalizeQuery(element.nameEn)
        if (nameEnNorm.contains(query)) return true

        val aliasZ = SPANISH_ALIASES.entries.firstOrNull { (alias, z) ->
            z == element.atomicNumber && alias.contains(query)
        }
        return aliasZ != null
    }

    fun findBestMatch(elements: List<Element>, rawQuery: String): Element? {
        val query = normalizeQuery(rawQuery)
        if (query.isEmpty()) return null

        // 1. Coincidencia exacta por número atómico
        query.toIntOrNull()?.let { z ->
            elements.firstOrNull { it.atomicNumber == z }?.let { return it }
        }
        // 2. Alias exacto en español
        SPANISH_ALIASES[query]?.let { aliasZ ->
            elements.firstOrNull { it.atomicNumber == aliasZ }?.let { return it }
        }
        // 3. Símbolo exacto
        elements.firstOrNull { normalizeQuery(it.symbol) == query }?.let { return it }
        // 4. Nombre exacto ES / EN
        elements.firstOrNull {
            normalizeQuery(it.nameEs) == query || normalizeQuery(it.nameEn) == query
        }?.let { return it }
        // 5. Prefijo de nombre ES / EN
        elements.firstOrNull {
            normalizeQuery(it.nameEs).startsWith(query) || normalizeQuery(it.nameEn).startsWith(query)
        }?.let { return it }
        // 6. Subcadena
        return elements.firstOrNull { matchesSearch(it, query) }
    }

    fun isHighlighted(
        element: Element,
        state: PhysicalState,
        filterSeries: ElementSeries?,
        filterBlock: ElementBlock?,
        filterState: PhysicalState?,
        maxDiscoveryYear: Int?,
        searchQuery: String,
    ): Boolean {
        if (filterSeries != null && element.series != filterSeries) return false
        if (filterBlock != null && element.block != filterBlock) return false
        if (filterState != null && state != filterState) return false
        if (maxDiscoveryYear != null) {
            val year = element.discoveryYear
            if (year == null || year > maxDiscoveryYear) return false
        }
        if (searchQuery.isNotBlank() && !matchesSearch(element, searchQuery)) return false
        return true
    }

    fun searchSuggestions(
        elements: List<Element>,
        rawQuery: String,
        limit: Int = 8,
    ): List<Element> {
        val query = normalizeQuery(rawQuery)
        if (query.isEmpty()) return emptyList()
        return elements
            .filter { matchesSearch(it, query) }
            .sortedWith(
                compareByDescending<Element> { it.atomicNumber.toString() == query }
                    .thenByDescending { normalizeQuery(it.symbol) == query }
                    .thenByDescending { normalizeQuery(it.nameEs).startsWith(query) }
                    .thenBy { it.atomicNumber }
            )
            .take(limit)
    }
}
