/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.model

import java.util.Locale
import kotlin.math.abs

/**
 * Categorías de propiedades mostradas en el selector de la pestaña Propiedades.
 */
enum class PropertyCategory(val displayNameEs: String) {
    GENERAL("General"),
    THERMAL("Térmicas"),
    ELECTRONIC("Electrónicas"),
    RADII("Radios"),
    HARDNESS("Dureza"),
    MODULI("Módulos"),
    PHYSICAL("Físicas"),
    HEAT("Calor"),
    ABUNDANCE("Abundancia"),
    HISTORY("Historia"),
}

/**
 * Todas las propiedades científicas seleccionables en el mapa de calor de Ptable (#Propiedades).
 */
enum class ElementProperty(
    val displayNameEs: String,
    val shortLabelEs: String,
    val category: PropertyCategory,
    val isNumericHeatmap: Boolean,
    val isLogScale: Boolean = false,
) {
    SERIES("Serie química", "Serie", PropertyCategory.GENERAL, false),
    STATE("Estado físico", "Estado", PropertyCategory.GENERAL, false),

    MELTING_POINT("Punto de fusión", "Fusión", PropertyCategory.THERMAL, true),
    BOILING_POINT("Punto de ebullición", "Ebullición", PropertyCategory.THERMAL, true),

    ELECTRONEGATIVITY("Electronegatividad (Pauling)", "Pauling", PropertyCategory.ELECTRONIC, true),
    ELECTRON_AFFINITY("Afinidad electrónica", "Afinidad e⁻", PropertyCategory.ELECTRONIC, true),
    IONIZATION_ENERGY("Energía de ionización", "Ionización", PropertyCategory.ELECTRONIC, true),

    RADIUS_CALCULATED("Radio calculado", "Calculado", PropertyCategory.RADII, true),
    RADIUS_EMPIRICAL("Radio empírico", "Empírico", PropertyCategory.RADII, true),
    RADIUS_COVALENT("Radio covalente", "Covalente", PropertyCategory.RADII, true),
    RADIUS_VAN_DER_WAALS("Radio de van der Waals", "van der Waals", PropertyCategory.RADII, true),

    HARDNESS_BRINELL("Dureza Brinell", "Brinell", PropertyCategory.HARDNESS, true, isLogScale = true),
    HARDNESS_MOHS("Dureza Mohs", "Mohs", PropertyCategory.HARDNESS, true),
    HARDNESS_VICKERS("Dureza Vickers", "Vickers", PropertyCategory.HARDNESS, true, isLogScale = true),

    MODULUS_BULK("Módulo volumétrico", "Volumétrico", PropertyCategory.MODULI, true),
    MODULUS_SHEAR("Módulo de cizalladura", "Cizalladura", PropertyCategory.MODULI, true),
    MODULUS_YOUNG("Módulo de Young", "Young", PropertyCategory.MODULI, true),

    DENSITY("Densidad", "Densidad", PropertyCategory.PHYSICAL, true, isLogScale = true),
    CONDUCTIVITY_THERMAL("Conductividad térmica", "Cond. térmica", PropertyCategory.PHYSICAL, true, isLogScale = true),
    CONDUCTIVITY_ELECTRIC("Conductividad eléctrica", "Cond. eléctrica", PropertyCategory.PHYSICAL, true, isLogScale = true),

    HEAT_SPECIFIC("Calor específico", "Específico", PropertyCategory.HEAT, true, isLogScale = true),
    HEAT_VAPORIZATION("Calor de vaporización", "Vaporización", PropertyCategory.HEAT, true),
    HEAT_FUSION("Calor de fusión", "Fusión", PropertyCategory.HEAT, true),

    ABUNDANCE_UNIVERSE("Abundancia en el universo", "Universo", PropertyCategory.ABUNDANCE, true, isLogScale = true),
    ABUNDANCE_SOLAR("Abundancia en el sistema solar", "Sistema solar", PropertyCategory.ABUNDANCE, true, isLogScale = true),
    ABUNDANCE_METEOR("Abundancia en meteoritos (CI)", "Meteoritos", PropertyCategory.ABUNDANCE, true, isLogScale = true),
    ABUNDANCE_CRUST("Abundancia en la corteza", "Corteza", PropertyCategory.ABUNDANCE, true, isLogScale = true),
    ABUNDANCE_OCEAN("Abundancia en océanos", "Océanos", PropertyCategory.ABUNDANCE, true, isLogScale = true),
    ABUNDANCE_HUMAN("Abundancia en el cuerpo humano", "Humano", PropertyCategory.ABUNDANCE, true, isLogScale = true),

    DISCOVERY_YEAR("Año de descubrimiento", "Descubrimiento", PropertyCategory.HISTORY, true);

    /** Extrae el valor numérico en la unidad base del dataset (o `null` si es N/A). */
    fun extractRawValue(element: Element, ionizationLevel: Int = 1): Double? = when (this) {
        SERIES, STATE -> null
        MELTING_POINT -> element.meltingPointK
        BOILING_POINT -> element.boilingPointK
        ELECTRONEGATIVITY -> element.electronegativityPauling
        ELECTRON_AFFINITY -> element.electronAffinityKjMol
        IONIZATION_ENERGY -> {
            val idx = ionizationLevel - 1
            if (idx in element.ionizationEnergiesKjMol.indices) element.ionizationEnergiesKjMol[idx] else null
        }
        RADIUS_CALCULATED -> element.radiiPm.calculated
        RADIUS_EMPIRICAL -> element.radiiPm.empirical
        RADIUS_COVALENT -> element.radiiPm.covalent
        RADIUS_VAN_DER_WAALS -> element.radiiPm.vanDerWaals
        HARDNESS_BRINELL -> element.hardness.brinellMpa
        HARDNESS_MOHS -> element.hardness.mohs
        HARDNESS_VICKERS -> element.hardness.vickersMpa
        MODULUS_BULK -> element.elasticModuliGpa.bulk
        MODULUS_SHEAR -> element.elasticModuliGpa.shear
        MODULUS_YOUNG -> element.elasticModuliGpa.young
        DENSITY -> element.densityGCm3
        CONDUCTIVITY_THERMAL -> element.conductivity.thermalWMK
        CONDUCTIVITY_ELECTRIC -> element.conductivity.electricalSM
        HEAT_SPECIFIC -> element.thermalHeat.specificJKgK
        HEAT_VAPORIZATION -> element.thermalHeat.vaporizationKjMol
        HEAT_FUSION -> element.thermalHeat.fusionKjMol
        ABUNDANCE_UNIVERSE -> element.abundancesPercent.universe
        ABUNDANCE_SOLAR -> element.abundancesPercent.solar
        ABUNDANCE_METEOR -> element.abundancesPercent.meteor
        ABUNDANCE_CRUST -> element.abundancesPercent.crust
        ABUNDANCE_OCEAN -> element.abundancesPercent.ocean
        ABUNDANCE_HUMAN -> element.abundancesPercent.human
        DISCOVERY_YEAR -> element.discoveryYear?.toDouble()
    }

    /** Unidad mostrada al usuario respetando las unidades activas. */
    fun unitLabel(
        temperatureUnit: TemperatureUnit = TemperatureUnit.KELVIN,
        densityUnit: DensityUnit = DensityUnit.G_CM3,
        energyUnit: EnergyUnit = EnergyUnit.KJ_MOL,
        electricUnit: ConductivityElectricUnit = ConductivityElectricUnit.S_M,
    ): String = when (this) {
        SERIES, STATE -> ""
        MELTING_POINT, BOILING_POINT -> temperatureUnit.symbol
        ELECTRONEGATIVITY -> "Pauling"
        ELECTRON_AFFINITY, IONIZATION_ENERGY -> energyUnit.symbol
        RADIUS_CALCULATED, RADIUS_EMPIRICAL, RADIUS_COVALENT, RADIUS_VAN_DER_WAALS -> "pm"
        HARDNESS_BRINELL, HARDNESS_VICKERS -> "MPa"
        HARDNESS_MOHS -> "Mohs"
        MODULUS_BULK, MODULUS_SHEAR, MODULUS_YOUNG -> "GPa"
        DENSITY -> densityUnit.symbol
        CONDUCTIVITY_THERMAL -> "W/(m·K)"
        CONDUCTIVITY_ELECTRIC -> electricUnit.symbol
        HEAT_SPECIFIC -> "J/(kg·K)"
        HEAT_VAPORIZATION, HEAT_FUSION -> "kJ/mol"
        ABUNDANCE_UNIVERSE, ABUNDANCE_SOLAR, ABUNDANCE_METEOR,
        ABUNDANCE_CRUST, ABUNDANCE_OCEAN, ABUNDANCE_HUMAN -> "% masa"
        DISCOVERY_YEAR -> "año"
    }

    /** Formatea el valor de una propiedad para una celda compacta de la tabla periódica. */
    fun formatCellValue(
        element: Element,
        state: PhysicalState,
        temperatureUnit: TemperatureUnit = TemperatureUnit.KELVIN,
        densityUnit: DensityUnit = DensityUnit.G_CM3,
        energyUnit: EnergyUnit = EnergyUnit.KJ_MOL,
        electricUnit: ConductivityElectricUnit = ConductivityElectricUnit.S_M,
        ionizationLevel: Int = 1,
    ): String {
        if (this == SERIES) {
            return element.atomicMass?.let { formatAtomicMassCompact(it) } ?: "N/A"
        }
        if (this == STATE) {
            return state.displayNameEs
        }
        if (this == DISCOVERY_YEAR) {
            val yr = element.discoveryYear ?: return "N/A"
            return if (yr < 0) "${-yr}aC" else yr.toString()
        }
        val raw = extractRawValue(element, ionizationLevel) ?: return "N/A"
        val converted = when (this) {
            MELTING_POINT, BOILING_POINT -> temperatureUnit.fromKelvin(raw)
            DENSITY -> densityUnit.convertFromGCm3(raw)
            ELECTRON_AFFINITY, IONIZATION_ENERGY -> energyUnit.convertFromKjMol(raw)
            CONDUCTIVITY_ELECTRIC -> electricUnit.convertFromSM(raw)
            else -> raw
        }
        return formatNumericCompact(converted)
    }

    /** Formatea un valor bruto para etiquetas de escala (`min` / `max`). */
    fun formatLegendValue(
        rawValue: Double,
        temperatureUnit: TemperatureUnit = TemperatureUnit.KELVIN,
        densityUnit: DensityUnit = DensityUnit.G_CM3,
        energyUnit: EnergyUnit = EnergyUnit.KJ_MOL,
        electricUnit: ConductivityElectricUnit = ConductivityElectricUnit.S_M,
    ): String {
        if (this == DISCOVERY_YEAR) {
            val yr = rawValue.toInt()
            return if (yr < 0) "${-yr} a. C." else yr.toString()
        }
        val converted = when (this) {
            MELTING_POINT, BOILING_POINT -> temperatureUnit.fromKelvin(rawValue)
            DENSITY -> densityUnit.convertFromGCm3(rawValue)
            ELECTRON_AFFINITY, IONIZATION_ENERGY -> energyUnit.convertFromKjMol(rawValue)
            CONDUCTIVITY_ELECTRIC -> electricUnit.convertFromSM(rawValue)
            else -> rawValue
        }
        return formatNumericCompact(converted)
    }

    companion object {
        fun propertiesIn(category: PropertyCategory): List<ElementProperty> =
            entries.filter { it.category == category }

        private fun formatAtomicMassCompact(mass: Double): String {
            return if (mass == mass.toLong().toDouble()) {
                "(${mass.toLong()})"
            } else {
                String.format(Locale.ROOT, "%.3f", mass).trimEnd('0').trimEnd('.')
            }
        }

        fun formatNumericCompact(value: Double): String {
            val a = abs(value)
            if (a == 0.0) return "0"
            return when {
                a >= 1_000_000_000.0 -> String.format(Locale.ROOT, "%.1e", value)
                a >= 1_000_000.0 -> String.format(Locale.ROOT, "%.1fM", value / 1_000_000.0).replace(".0M", "M")
                a >= 10_000.0 -> String.format(Locale.ROOT, "%.0fk", value / 1_000.0)
                a >= 1_000.0 -> String.format(Locale.ROOT, "%.0f", value)
                a >= 100.0 -> String.format(Locale.ROOT, "%.1f", value).trimEnd('0').trimEnd('.')
                a >= 1.0 -> String.format(Locale.ROOT, "%.2f", value).trimEnd('0').trimEnd('.')
                a >= 0.01 -> String.format(Locale.ROOT, "%.3f", value).trimEnd('0').trimEnd('.')
                a >= 0.0001 -> String.format(Locale.ROOT, "%.4f", value).trimEnd('0').trimEnd('.')
                else -> String.format(Locale.ROOT, "%.1e", value)
            }
        }
    }
}
