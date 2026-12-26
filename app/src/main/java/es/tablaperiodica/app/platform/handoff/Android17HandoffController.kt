/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.platform.handoff

import android.app.Activity
import android.app.HandoffActivityData
import android.app.HandoffActivityParams
import android.content.Intent
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import es.tablaperiodica.app.platform.PlatformCapabilities

/**
 * Implementación nativa de Handoff ("Continue On") exclusiva para Android 17 (API 37+).
 * Permite continuar la pestaña, propiedad, temperatura, unidad y elemento abierto en otro
 * dispositivo cercano del usuario, con respaldo web a Ptable si la app no está instalada.
 */
@RequiresApi(PlatformCapabilities.API_ANDROID_17)
class Android17HandoffController : HandoffController {

    override val isSupported: Boolean = true

    override fun enableHandoff(activity: Activity) {
        val params = HandoffActivityParams.Builder()
            .setAllowHandoffWithoutPackageInstalled(true)
            .build()
        activity.setHandoffEnabled(true, params)
    }

    override fun extractIncomingSession(intent: Intent?): HandoffSessionPayload? =
        HandoffSessionPayload.fromBundle(intent?.extras)

    fun buildHandoffActivityData(
        activity: Activity,
        payload: HandoffSessionPayload,
        selectedElementNameEs: String? = null,
    ): HandoffActivityData {
        val fallbackUri = payload.buildFallbackWebUrl(selectedElementNameEs).toUri()
        return HandoffActivityData.Builder(activity.componentName)
            .setExtras(payload.toPersistableBundle())
            .setFallbackUri(fallbackUri)
            .build()
    }
}
