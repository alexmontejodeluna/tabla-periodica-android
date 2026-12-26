/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.platform

import android.os.Build
import androidx.compose.runtime.Immutable

/**
 * Capacidades reales del sistema operativo para degradación elegante entre
 * Android 15 (API 35), Android 16 (API 36) y Android 17 (API 37).
 */
@Immutable
data class PlatformCapabilities(
    val sdkInt: Int,
) {
    val supportsEdgeToEdgeNative: Boolean get() = sdkInt >= API_ANDROID_15
    val supportsAppFunctions: Boolean get() = sdkInt >= API_ANDROID_16
    val supportsPredictiveBackEnforced: Boolean get() = sdkInt >= API_ANDROID_16
    val supportsHandoff: Boolean get() = sdkInt >= API_ANDROID_17
    val supportsAppBubbles: Boolean get() = sdkInt >= API_ANDROID_17
    val supportsLockFreeMessageQueue: Boolean get() = sdkInt >= API_ANDROID_17

    val apiLabel: String
        get() = when {
            sdkInt >= API_ANDROID_17 -> "Android 17+ (API $sdkInt)"
            sdkInt >= API_ANDROID_16 -> "Android 16 (API $sdkInt)"
            else -> "Android 15 (API $sdkInt)"
        }

    companion object {
        const val API_ANDROID_15 = 35
        const val API_ANDROID_16 = 36
        const val API_ANDROID_17 = 37

        fun current(): PlatformCapabilities = PlatformCapabilities(sdkInt = Build.VERSION.SDK_INT)
    }
}
