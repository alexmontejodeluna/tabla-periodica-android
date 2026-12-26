/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.model

import androidx.compose.runtime.Immutable

/**
 * Clasificación de las 10 series químicas alineada con Ptable (#Propiedades).
 */
enum class ElementSeries(
    val displayNameEs: String,
    val shortLabelEs: String,
) {
    ALKALI_METAL("Metales alcalinos", "Alcalinos"),
    ALKALINE_EARTH_METAL("Alcalinotérreos", "Alcalinotérreos"),
    LANTHANIDE("Lantánidos", "Lantánidos"),
    ACTINIDE("Actínidos", "Actínidos"),
    TRANSITION_METAL("Metales de transición", "Transición"),
    POST_TRANSITION_METAL("Metales del bloque p", "Bloque p"),
    METALLOID("Metaloides", "Metaloides"),
    REACTIVE_NONMETAL("No metales reactivos", "No metales"),
    NOBLE_GAS("Gases nobles", "Gases nobles"),
    UNKNOWN("Propiedades desconocidas", "Desconocidos"),
}

/**
 * Bloque orbital del electrón diferenciador según la tabla periódica estándar.
 */
enum class ElementBlock(val label: String) {
    S("s"),
    P("p"),
    D("d"),
    F("f"),
}

/**
 * Estado físico de la materia calculado dinámicamente a una temperatura dada (1 atm).
 */
enum class PhysicalState(
    val displayNameEs: String,
    val shortCode: String,
) {
    SOLID("Sólido", "S"),
    LIQUID("Líquido", "L"),
    GAS("Gas", "G"),
    UNKNOWN("Desconocido", "?"),
}

@Immutable
data class AtomicRadiiPm(
    val calculated: Double?,
    val empirical: Double?,
    val covalent: Double?,
    val vanDerWaals: Double?,
)

@Immutable
data class HardnessValues(
    val brinellMpa: Double?,
    val mohs: Double?,
    val vickersMpa: Double?,
)

@Immutable
data class ElasticModuliGpa(
    val bulk: Double?,
    val shear: Double?,
    val young: Double?,
)

@Immutable
data class ConductivityValues(
    val thermalWMK: Double?,
    val electricalSM: Double?,
)

@Immutable
data class ThermalHeatValues(
    val specificJKgK: Double?,
    val vaporizationKjMol: Double?,
    val fusionKjMol: Double?,
)

@Immutable
data class AbundancePercentValues(
    val universe: Double?,
    val solar: Double?,
    val meteor: Double?,
    val crust: Double?,
    val ocean: Double?,
    val human: Double?,
)

/**
 * Modelo de dominio inmutable para un elemento químico IUPAC.
 * Todos los campos numéricos no medidos o desconocidos son `null` y se presentan como `N/A`.
 */
@Immutable
data class Element(
    val atomicNumber: Int,
    val symbol: String,
    val nameEs: String,
    val nameEn: String,
    val atomicMass: Double?,
    val period: Int,
    val group: Int?,
    val block: ElementBlock,
    val series: ElementSeries,
    val isRadioactive: Boolean,
    val electronConfiguration: String?,
    val shells: List<Int>,
    val oxidationStates: List<Int>,
    val electronegativityPauling: Double?,
    val electronAffinityKjMol: Double?,
    val ionizationEnergiesKjMol: List<Double>,
    val meltingPointK: Double?,
    val boilingPointK: Double?,
    val densityGCm3: Double?,
    val radiiPm: AtomicRadiiPm,
    val hardness: HardnessValues,
    val elasticModuliGpa: ElasticModuliGpa,
    val conductivity: ConductivityValues,
    val thermalHeat: ThermalHeatValues,
    val abundancesPercent: AbundancePercentValues,
    val discoveryYear: Int?,
    val discoveryEra: String?,
    val wikipediaEsUrl: String,
) {
    /** Etiqueta legible del año de descubrimiento en español (soporta años a. C.). */
    fun formatDiscoveryYear(): String {
        val year = discoveryYear ?: return "N/A"
        return when {
            year < 0 -> "${-year} a. C."
            discoveryEra != null -> "$year ($discoveryEra)"
            else -> year.toString()
        }
    }
}
