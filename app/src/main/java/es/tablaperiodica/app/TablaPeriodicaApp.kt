/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app

import android.app.Application
import es.tablaperiodica.app.data.repository.AssetElementRepository
import es.tablaperiodica.app.data.repository.ElementRepository
import es.tablaperiodica.app.domain.usecase.PeriodicTableAssistantUseCases
import es.tablaperiodica.app.platform.PlatformCapabilities

/**
 * Contenedor ligero de dependencias manual (sin overhead de reflexión ni bloqueos en MessageQueue).
 */
class AppContainer(application: Application) {
    val platformCapabilities: PlatformCapabilities = PlatformCapabilities.current()
    val elementRepository: ElementRepository = AssetElementRepository(application.applicationContext)
    val assistantUseCases: PeriodicTableAssistantUseCases = PeriodicTableAssistantUseCases(elementRepository)
}

class TablaPeriodicaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
