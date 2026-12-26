/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.platform.appfunctions

import androidx.appfunctions.AppFunctionSerializable

/**
 * Resumen estructurado de propiedades de un elemento químico para asistentes (Gemini / AppFunctions).
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class ElementoPropiedadesResumen(
    /** Indica si se encontró el elemento solicitado. */
    val encontrado: Boolean,
    /** Número atómico (Z) del elemento. */
    val numeroAtomico: Int?,
    /** Símbolo químico IUPAC. */
    val simbolo: String?,
    /** Nombre oficial del elemento en español. */
    val nombreEs: String?,
    /** Serie química a la que pertenece el elemento. */
    val serieQuimica: String?,
    /** Masa atómica estándar (u), si está disponible. */
    val masaAtomica: Double?,
    /** Estado físico en condiciones estándar (298,15 K, 1 atm). */
    val estadoEstandar: String?,
    /** Punto de fusión formateado en la unidad solicitada (o "N/A"). */
    val puntoFusion: String?,
    /** Punto de ebullición formateado en la unidad solicitada (o "N/A"). */
    val puntoEbullicion: String?,
    /** Electronegatividad en la escala de Pauling (nulo si no existe). */
    val electronegatividadPauling: Double?,
    /** Densidad en g/cm³ (nulo si no está disponible). */
    val densidadGCm3: Double?,
    /** Año o época de descubrimiento. */
    val descubrimiento: String?,
    /** Mensaje de error legible cuando no se encuentra el elemento. */
    val mensajeError: String? = null,
)

/**
 * Elemento individual devuelto en listados filtrados por estado físico.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class ElementoEstadoItem(
    /** Número atómico (Z). */
    val numeroAtomico: Int,
    /** Símbolo químico IUPAC. */
    val simbolo: String,
    /** Nombre oficial en español. */
    val nombreEs: String,
)

/**
 * Resultado de listar elementos según su estado físico a una temperatura dada.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class ListaElementosPorEstado(
    /** Estado físico consultado (Sólido, Líquido, Gas o Desconocido). */
    val estado: String,
    /** Temperatura consultada formateada con unidad. */
    val temperatura: String,
    /** Cantidad total de elementos que cumplen la condición. */
    val totalElementos: Int,
    /** Lista ordenada por número atómico. */
    val elementos: List<ElementoEstadoItem>,
)

/**
 * Resultado de comparar dos elementos químicos.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class ComparacionElementosResumen(
    /** Indica si ambos elementos fueron localizados. */
    val encontradosAmbos: Boolean,
    /** Resumen comparativo redactado en español. */
    val resumen: String,
    /** Símbolo del primer elemento. */
    val primerSimbolo: String?,
    /** Símbolo del segundo elemento. */
    val segundoSimbolo: String?,
    /** Diferencia de masa atómica (segundo - primero). */
    val diferenciaMasaAtomica: Double?,
    /** Diferencia de punto de fusión en Kelvin (segundo - primero). */
    val diferenciaPuntoFusionK: Double?,
    /** Diferencia de electronegatividad de Pauling (segundo - primero). */
    val diferenciaElectronegatividad: Double?,
    /** Diferencia de densidad en g/cm³ (segundo - primero). */
    val diferenciaDensidadGCm3: Double?,
    /** Mensaje de error si faltó alguno de los elementos. */
    val mensajeError: String? = null,
)
