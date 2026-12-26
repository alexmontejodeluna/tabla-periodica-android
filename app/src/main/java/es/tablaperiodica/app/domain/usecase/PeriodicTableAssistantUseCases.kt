/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.usecase

import es.tablaperiodica.app.data.repository.ElementRepository
import es.tablaperiodica.app.domain.calculation.ElementFilterEngine
import es.tablaperiodica.app.domain.calculation.PhysicalStateCalculator
import es.tablaperiodica.app.domain.model.PhysicalState
import es.tablaperiodica.app.domain.model.TemperatureUnit
import java.util.Locale

data class ElementSummaryResult(
    val found: Boolean,
    val atomicNumber: Int?,
    val symbol: String?,
    val nameEs: String?,
    val seriesEs: String?,
    val atomicMass: Double?,
    val physicalStateAtStpEs: String?,
    val meltingPointFormatted: String?,
    val boilingPointFormatted: String?,
    val electronegativityPauling: Double?,
    val densityGCm3: Double?,
    val discoveryYearFormatted: String?,
    val errorMessage: String? = null,
)

data class ElementsByStateItem(
    val atomicNumber: Int,
    val symbol: String,
    val nameEs: String,
)

data class ElementsByStateResult(
    val stateEs: String,
    val temperatureFormatted: String,
    val totalCount: Int,
    val items: List<ElementsByStateItem>,
)

data class ElementComparisonResult(
    val foundBoth: Boolean,
    val summaryTextEs: String,
    val firstSymbol: String?,
    val secondSymbol: String?,
    val atomicMassDelta: Double?,
    val meltingPointDeltaK: Double?,
    val electronegativityDelta: Double?,
    val densityDeltaGCm3: Double?,
    val errorMessage: String? = null,
)

/**
 * Casos de uso puros reutilizados por los AppFunctions de Android 16+ (API 36)
 * y verificables directamente con pruebas unitarias JVM.
 */
class PeriodicTableAssistantUseCases(
    private val repository: ElementRepository,
) {
    suspend fun queryElementProperties(
        query: String,
        temperatureUnitCode: String = "K",
    ): ElementSummaryResult {
        val unit = TemperatureUnit.fromCode(temperatureUnitCode)
        val element = repository.findByQuery(query)
            ?: return ElementSummaryResult(
                found = false,
                atomicNumber = null,
                symbol = null,
                nameEs = null,
                seriesEs = null,
                atomicMass = null,
                physicalStateAtStpEs = null,
                meltingPointFormatted = null,
                boilingPointFormatted = null,
                electronegativityPauling = null,
                densityGCm3 = null,
                discoveryYearFormatted = null,
                errorMessage = "No se encontró ningún elemento para '$query'.",
            )
        val stpState = PhysicalStateCalculator.calculateState(element, TemperatureUnit.STP_KELVIN)
        return ElementSummaryResult(
            found = true,
            atomicNumber = element.atomicNumber,
            symbol = element.symbol,
            nameEs = element.nameEs,
            seriesEs = element.series.displayNameEs,
            atomicMass = element.atomicMass,
            physicalStateAtStpEs = stpState.displayNameEs,
            meltingPointFormatted = element.meltingPointK?.let { unit.formatWithUnit(it) } ?: "N/A",
            boilingPointFormatted = element.boilingPointK?.let { unit.formatWithUnit(it) } ?: "N/A",
            electronegativityPauling = element.electronegativityPauling,
            densityGCm3 = element.densityGCm3,
            discoveryYearFormatted = element.formatDiscoveryYear(),
        )
    }

    suspend fun listElementsByState(
        temperatureValue: Double,
        unitCode: String = "K",
        requestedState: String,
    ): ElementsByStateResult {
        val unit = TemperatureUnit.fromCode(unitCode)
        val kelvin = unit.toKelvin(temperatureValue).coerceIn(
            TemperatureUnit.MIN_KELVIN,
            TemperatureUnit.MAX_KELVIN,
        )
        val targetState = parseState(requestedState)
        val matching = repository.getAllElements()
            .filter { PhysicalStateCalculator.calculateState(it, kelvin) == targetState }
            .map { ElementsByStateItem(it.atomicNumber, it.symbol, it.nameEs) }

        return ElementsByStateResult(
            stateEs = targetState.displayNameEs,
            temperatureFormatted = unit.formatWithUnit(kelvin),
            totalCount = matching.size,
            items = matching,
        )
    }

    suspend fun compareElements(
        firstQuery: String,
        secondQuery: String,
        temperatureKelvin: Double = TemperatureUnit.STP_KELVIN,
    ): ElementComparisonResult {
        val elements = repository.getAllElements()
        val first = ElementFilterEngine.findBestMatch(elements, firstQuery)
        val second = ElementFilterEngine.findBestMatch(elements, secondQuery)
        if (first == null || second == null) {
            return ElementComparisonResult(
                foundBoth = false,
                summaryTextEs = "No se pudieron encontrar ambos elementos.",
                firstSymbol = first?.symbol,
                secondSymbol = second?.symbol,
                atomicMassDelta = null,
                meltingPointDeltaK = null,
                electronegativityDelta = null,
                densityDeltaGCm3 = null,
                errorMessage = "Verifica '$firstQuery' y '$secondQuery'.",
            )
        }
        val state1 = PhysicalStateCalculator.calculateState(first, temperatureKelvin)
        val state2 = PhysicalStateCalculator.calculateState(second, temperatureKelvin)
        val massDelta = diff(second.atomicMass, first.atomicMass)
        val meltDelta = diff(second.meltingPointK, first.meltingPointK)
        val enDelta = diff(second.electronegativityPauling, first.electronegativityPauling)
        val densityDelta = diff(second.densityGCm3, first.densityGCm3)

        val summary = buildString {
            append("${first.nameEs} (${first.symbol}, Z=${first.atomicNumber}, ${state1.displayNameEs.lowercase(Locale.ROOT)})")
            append(" vs. ")
            append("${second.nameEs} (${second.symbol}, Z=${second.atomicNumber}, ${state2.displayNameEs.lowercase(Locale.ROOT)})")
            append(" a ${TemperatureUnit.KELVIN.formatWithUnit(temperatureKelvin)}. ")
            append("Fusión: ${first.meltingPointK?.let { "${it} K" } ?: "N/A"} vs. ${second.meltingPointK?.let { "${it} K" } ?: "N/A"}. ")
            append("Pauling: ${first.electronegativityPauling ?: "N/A"} vs. ${second.electronegativityPauling ?: "N/A"}.")
        }

        return ElementComparisonResult(
            foundBoth = true,
            summaryTextEs = summary,
            firstSymbol = first.symbol,
            secondSymbol = second.symbol,
            atomicMassDelta = massDelta,
            meltingPointDeltaK = meltDelta,
            electronegativityDelta = enDelta,
            densityDeltaGCm3 = densityDelta,
        )
    }

    private fun parseState(raw: String): PhysicalState {
        return when (ElementFilterEngine.normalizeQuery(raw)) {
            "solido", "solid", "s" -> PhysicalState.SOLID
            "liquido", "liquid", "l" -> PhysicalState.LIQUID
            "gas", "gaseoso", "g" -> PhysicalState.GAS
            else -> PhysicalState.UNKNOWN
        }
    }

    private fun diff(b: Double?, a: Double?): Double? =
        if (a != null && b != null) b - a else null
}
