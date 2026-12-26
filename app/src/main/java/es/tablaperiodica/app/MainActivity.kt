/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app

import android.app.HandoffActivityData
import android.app.HandoffActivityDataRequestInfo
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.tablaperiodica.app.platform.PlatformCapabilities
import es.tablaperiodica.app.platform.handoff.Android17HandoffController
import es.tablaperiodica.app.platform.handoff.HandoffController
import es.tablaperiodica.app.platform.handoff.HandoffControllerFactory
import es.tablaperiodica.app.ui.screen.PeriodicTableScreen
import es.tablaperiodica.app.ui.state.PeriodicTableViewModel
import es.tablaperiodica.app.ui.theme.TablaPeriodicaTheme

/**
 * Actividad principal Edge-to-Edge sin bloqueos de orientación ni tamaño,
 * preparada para tablets, plegables, multiventana, App Bubbles (API 37) y
 * continuidad Handoff entre dispositivos cercanos (API 37+).
 */
class MainActivity : ComponentActivity() {

    private val viewModel: PeriodicTableViewModel by viewModels { PeriodicTableViewModel.Factory }
    private lateinit var handoffController: HandoffController

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handoffController = HandoffControllerFactory.create()
        if (savedInstanceState == null) {
            handoffController.extractIncomingSession(intent)?.let { payload ->
                viewModel.restoreFromHandoff(payload)
            }
        }
        handoffController.enableHandoff(this)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            TablaPeriodicaTheme(
                themeMode = state.themeMode,
                colorBlindPalette = state.colorBlindPalette,
            ) {
                PeriodicTableScreen(
                    state = state,
                    onIntent = viewModel::onIntent,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (::handoffController.isInitialized) {
            handoffController.extractIncomingSession(intent)?.let { payload ->
                viewModel.restoreFromHandoff(payload)
            }
        }
    }

    /**
     * Callback de continuidad "Continue On" invocado exclusivamente por Android 17 (API 37+).
     * En API 35/36 no se llama nunca porque `NoOpHandoffController` no habilita Handoff.
     */
    @RequiresApi(PlatformCapabilities.API_ANDROID_17)
    override fun onHandoffActivityDataRequested(
        handoffRequestInfo: HandoffActivityDataRequestInfo,
    ): HandoffActivityData {
        val controller = handoffController as? Android17HandoffController
            ?: Android17HandoffController()
        val payload = viewModel.exportHandoffPayload()
        val selectedName = viewModel.uiState.value.selectedElement?.nameEs
        return controller.buildHandoffActivityData(
            activity = this,
            payload = payload,
            selectedElementNameEs = selectedName,
        )
    }
}
