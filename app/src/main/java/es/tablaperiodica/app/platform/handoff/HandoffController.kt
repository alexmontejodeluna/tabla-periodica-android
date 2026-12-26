/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.platform.handoff

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Build
import androidx.annotation.VisibleForTesting
import es.tablaperiodica.app.platform.PlatformCapabilities

/**
 * Abstracción para la continuidad entre dispositivos (Handoff / Continue On).
 * En API 35 y 36 se usa [NoOpHandoffController]; en API 37+ se activa [Android17HandoffController].
 */
interface HandoffController {
    val isSupported: Boolean
    fun enableHandoff(activity: Activity)
    fun extractIncomingSession(intent: Intent?): HandoffSessionPayload?
}

/** Implementación segura sin efectos para Android 15 (API 35) y Android 16 (API 36). */
object NoOpHandoffController : HandoffController {
    override val isSupported: Boolean = false
    override fun enableHandoff(activity: Activity) = Unit
    override fun extractIncomingSession(intent: Intent?): HandoffSessionPayload? = null
}

/** Factoría controlada por `SDK_INT` para seleccionar la implementación adecuada. */
object HandoffControllerFactory {
    fun create(): HandoffController {
        return if (Build.VERSION.SDK_INT >= PlatformCapabilities.API_ANDROID_17) {
            Android17HandoffController()
        } else {
            NoOpHandoffController
        }
    }

    @VisibleForTesting
    @SuppressLint("NewApi")
    internal fun createForSdk(sdkInt: Int): HandoffController {
        return if (sdkInt >= PlatformCapabilities.API_ANDROID_17) {
            Android17HandoffController()
        } else {
            NoOpHandoffController
        }
    }
}
