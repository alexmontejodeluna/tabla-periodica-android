/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.model

const val KJ_MOL_PER_EV = 96.48533212

/** Unidades de densidad disponibles en el panel de detalle y tabla. */
enum class DensityUnit(val symbol: String, val labelEs: String) {
    G_CM3("g/cm³", "g/cm³"),
    KG_M3("kg/m³", "kg/m³");

    fun convertFromGCm3(value: Double): Double = when (this) {
        G_CM3 -> value
        KG_M3 -> value * 1000.0
    }
}

/** Unidades de energía molar/atómica (afinidad electrónica y energías de ionización). */
enum class EnergyUnit(val symbol: String, val labelEs: String) {
    KJ_MOL("kJ/mol", "kJ/mol"),
    EV("eV", "eV");

    fun convertFromKjMol(value: Double): Double = when (this) {
        KJ_MOL -> value
        EV -> value / KJ_MOL_PER_EV
    }
}

/** Unidades de conductividad eléctrica. */
enum class ConductivityElectricUnit(val symbol: String, val labelEs: String) {
    S_M("S/m", "S/m"),
    MS_M("MS/m", "MS/m");

    fun convertFromSM(value: Double): Double = when (this) {
        S_M -> value
        MS_M -> value / 1_000_000.0
    }
}
