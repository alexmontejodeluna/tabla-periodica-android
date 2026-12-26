/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.platform.appfunctions

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import es.tablaperiodica.app.TablaPeriodicaApp
import es.tablaperiodica.app.domain.usecase.PeriodicTableAssistantUseCases
import es.tablaperiodica.app.platform.PlatformCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Punto de entrada de AppFunctions para Android 16+ (API 36).
 *
 * Nota sobre `androidx.appfunctions:1.0.0` estable:
 * La anotación preliminar `@AppFunction` de las alphas se consolidó en
 * `@AppFunctionDeclaration(isDescribedByKDoc = true)` junto con `@AppFunctionServiceEntryPoint`,
 * que genera mediante KSP el servicio concreto `TablaPeriodicaAppFunctionService` y el archivo
 * `assets/tabla_periodica_appfunctions.xml`.
 *
 * En Android 15 (API 35) esta clase no se instancia ni se invoca.
 */
@RequiresApi(PlatformCapabilities.API_ANDROID_16)
@AppFunctionServiceEntryPoint(
    serviceName = "TablaPeriodicaAppFunctionService",
    appFunctionXmlFileName = "tabla_periodica_appfunctions",
)
abstract class BaseTablaPeriodicaAppFunctionService : AppFunctionService() {

    private val useCases: PeriodicTableAssistantUseCases
        get() = (application as TablaPeriodicaApp).container.assistantUseCases

    /**
     * Consulta las propiedades científicas reales de un elemento químico por nombre en español,
     * nombre en inglés, alias (p. ej. "tungsteno"), símbolo (p. ej. "Fe") o número atómico (p. ej. "26").
     *
     * @param consulta Nombre, símbolo o número atómico del elemento a consultar.
     * @param unidadTemperatura Unidad para los puntos de fusión y ebullición: "K", "C" o "F".
     * @return Resumen estructurado con las propiedades IUPAC/NIST del elemento o mensaje de error.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun consultarPropiedadesElemento(
        consulta: String,
        unidadTemperatura: String? = null,
    ): ElementoPropiedadesResumen = withContext(Dispatchers.IO) {
        val result = useCases.queryElementProperties(
            query = consulta,
            temperatureUnitCode = unidadTemperatura ?: "K",
        )
        ElementoPropiedadesResumen(
            encontrado = result.found,
            numeroAtomico = result.atomicNumber,
            simbolo = result.symbol,
            nombreEs = result.nameEs,
            serieQuimica = result.seriesEs,
            masaAtomica = result.atomicMass,
            estadoEstandar = result.physicalStateAtStpEs,
            puntoFusion = result.meltingPointFormatted,
            puntoEbullicion = result.boilingPointFormatted,
            electronegatividadPauling = result.electronegativityPauling,
            densidadGCm3 = result.densityGCm3,
            descubrimiento = result.discoveryYearFormatted,
            mensajeError = result.errorMessage,
        )
    }

    /**
     * Lista los elementos químicos que se encuentran en un estado físico determinado
     * (sólido, líquido, gas o desconocido) a una temperatura y unidad especificadas (1 atm).
     *
     * @param temperatura Valor numérico de la temperatura (por ejemplo 298.15).
     * @param unidad Unidad de la temperatura: "K", "C" o "F".
     * @param estado Estado físico buscado: "solido", "liquido", "gas" o "desconocido".
     * @return Lista de elementos coincidentes ordenada por número atómico.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun listarElementosPorEstado(
        temperatura: Double,
        unidad: String? = null,
        estado: String,
    ): ListaElementosPorEstado = withContext(Dispatchers.IO) {
        val result = useCases.listElementsByState(
            temperatureValue = temperatura,
            unitCode = unidad ?: "K",
            requestedState = estado,
        )
        ListaElementosPorEstado(
            estado = result.stateEs,
            temperatura = result.temperatureFormatted,
            totalElementos = result.totalCount,
            elementos = result.items.map {
                ElementoEstadoItem(
                    numeroAtomico = it.atomicNumber,
                    simbolo = it.symbol,
                    nombreEs = it.nameEs,
                )
            },
        )
    }

    /**
     * Compara dos elementos químicos devolviendo un resumen en español y las diferencias
     * numéricas clave (masa atómica, punto de fusión, electronegatividad y densidad).
     *
     * @param primerElemento Nombre, símbolo o número atómico del primer elemento.
     * @param segundoElemento Nombre, símbolo o número atómico del segundo elemento.
     * @param temperaturaKelvin Temperatura de referencia en Kelvin para comparar el estado físico.
     * @return Comparativa estructurada con deltas (segundo - primero).
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun compararElementos(
        primerElemento: String,
        segundoElemento: String,
        temperaturaKelvin: Double? = null,
    ): ComparacionElementosResumen = withContext(Dispatchers.IO) {
        val result = useCases.compareElements(
            firstQuery = primerElemento,
            secondQuery = segundoElemento,
            temperatureKelvin = temperaturaKelvin ?: 298.15,
        )
        ComparacionElementosResumen(
            encontradosAmbos = result.foundBoth,
            resumen = result.summaryTextEs,
            primerSimbolo = result.firstSymbol,
            segundoSimbolo = result.secondSymbol,
            diferenciaMasaAtomica = result.atomicMassDelta,
            diferenciaPuntoFusionK = result.meltingPointDeltaK,
            diferenciaElectronegatividad = result.electronegativityDelta,
            diferenciaDensidadGCm3 = result.densityDeltaGCm3,
            mensajeError = result.errorMessage,
        )
    }
}
