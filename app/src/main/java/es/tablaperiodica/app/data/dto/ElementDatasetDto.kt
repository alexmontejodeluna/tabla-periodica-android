/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ElementDatasetDto(
    val metadata: DatasetMetadataDto,
    val elements: List<ElementDto>,
)

@Serializable
data class DatasetMetadataDto(
    val schemaVersion: Int,
    val author: String = "Alejandro Montejo de Luna",
    val generatedBy: String,
    val elementCount: Int,
    val nullPolicy: String,
    val sources: List<ScientificSourceDto>,
)

@Serializable
data class ScientificSourceDto(
    val name: String,
    val license: String,
    val url: String,
    val fields: String,
)

@Serializable
data class ElementDto(
    val atomicNumber: Int,
    val symbol: String,
    val nameEs: String,
    val nameEn: String,
    val atomicMass: Double? = null,
    val period: Int,
    val group: Int? = null,
    val block: String,
    val series: String,
    val isRadioactive: Boolean = false,
    val electronConfiguration: String? = null,
    val shells: List<Int> = emptyList(),
    val oxidationStates: List<Int> = emptyList(),
    val electronegativityPauling: Double? = null,
    val electronAffinityKjMol: Double? = null,
    val ionizationEnergiesKjMol: List<Double> = emptyList(),
    val meltingPointK: Double? = null,
    val boilingPointK: Double? = null,
    val densityGCm3: Double? = null,
    val radiiPm: AtomicRadiiDto = AtomicRadiiDto(),
    val hardness: HardnessDto = HardnessDto(),
    val elasticModuliGpa: ElasticModuliDto = ElasticModuliDto(),
    val conductivity: ConductivityDto = ConductivityDto(),
    val thermalHeat: ThermalHeatDto = ThermalHeatDto(),
    val abundancesPercent: AbundancePercentDto = AbundancePercentDto(),
    val discoveryYear: Int? = null,
    val discoveryEra: String? = null,
    val wikipediaEsUrl: String,
)

@Serializable
data class AtomicRadiiDto(
    val calculated: Double? = null,
    val empirical: Double? = null,
    val covalent: Double? = null,
    val vanDerWaals: Double? = null,
)

@Serializable
data class HardnessDto(
    val brinellMpa: Double? = null,
    val mohs: Double? = null,
    val vickersMpa: Double? = null,
)

@Serializable
data class ElasticModuliDto(
    val bulk: Double? = null,
    val shear: Double? = null,
    val young: Double? = null,
)

@Serializable
data class ConductivityDto(
    val thermalWMK: Double? = null,
    val electricalSM: Double? = null,
)

@Serializable
data class ThermalHeatDto(
    val specificJKgK: Double? = null,
    val vaporizationKjMol: Double? = null,
    val fusionKjMol: Double? = null,
)

@Serializable
data class AbundancePercentDto(
    val universe: Double? = null,
    val solar: Double? = null,
    val meteor: Double? = null,
    val crust: Double? = null,
    val ocean: Double? = null,
    val human: Double? = null,
)
