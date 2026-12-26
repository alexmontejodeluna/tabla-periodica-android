/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.domain.model

/**
 * Pestañas de nivel superior fieles a la navegación de Ptable.
 * En esta entrega `Propiedades` está implementada al 100 %.
 */
enum class PtableTab(
    val titleEs: String,
    val isImplemented: Boolean,
    val roadmapSummaryEs: String,
) {
    PROPERTIES(
        titleEs = "Propiedades",
        isImplemented = true,
        roadmapSummaryEs = "Tabla interactiva completa con temperatura, gradientes de calor, filtros y comparativa.",
    ),
    ELECTRONS(
        titleEs = "Electrones",
        isImplemented = false,
        roadmapSummaryEs = "Planificado: visualización interactiva de orbitales s/p/d/f, diagrama de Aufbau, números cuánticos y capas de Bohr animadas.",
    ),
    ISOTOPES(
        titleEs = "Isótopos",
        isImplemented = false,
        roadmapSummaryEs = "Planificado: nuclidos estables y radiactivos por elemento, abundancia isotópica natural, semivida y modos de desintegración.",
    ),
    COMPOUNDS(
        titleEs = "Compuestos",
        isImplemented = false,
        roadmapSummaryEs = "Planificado: explorador y combinador estequiométrico offline de compuestos frecuentes con fórmulas, masa molar y estado físico.",
    ),
}
