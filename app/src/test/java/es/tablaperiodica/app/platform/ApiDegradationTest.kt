/*
 * Tabla Periódica Interactiva
 * Autor: Alejandro Montejo de Luna
 * Copyright (c) 2026 Alejandro Montejo de Luna
 */
package es.tablaperiodica.app.platform

import es.tablaperiodica.app.domain.model.ElementProperty
import es.tablaperiodica.app.domain.model.PtableTab
import es.tablaperiodica.app.domain.model.TemperatureUnit
import es.tablaperiodica.app.platform.handoff.Android17HandoffController
import es.tablaperiodica.app.platform.handoff.HandoffControllerFactory
import es.tablaperiodica.app.platform.handoff.HandoffSessionPayload
import es.tablaperiodica.app.platform.handoff.NoOpHandoffController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiDegradationTest {

    @Test
    fun api35_disablesAppFunctionsAndHandoffSafely() {
        val caps = PlatformCapabilities(sdkInt = 35)
        assertTrue(caps.supportsEdgeToEdgeNative)
        assertFalse(caps.supportsAppFunctions)
        assertFalse(caps.supportsPredictiveBackEnforced)
        assertFalse(caps.supportsHandoff)
        assertFalse(caps.supportsAppBubbles)

        val controller = HandoffControllerFactory.createForSdk(sdkInt = 35)
        assertTrue(controller is NoOpHandoffController)
        assertFalse(controller.isSupported)
    }

    @Test
    fun api36_enablesAppFunctionsWithoutHandoff() {
        val caps = PlatformCapabilities(sdkInt = 36)
        assertTrue(caps.supportsEdgeToEdgeNative)
        assertTrue(caps.supportsAppFunctions)
        assertTrue(caps.supportsPredictiveBackEnforced)
        assertFalse(caps.supportsHandoff)
        assertFalse(caps.supportsAppBubbles)

        val controller = HandoffControllerFactory.createForSdk(sdkInt = 36)
        assertTrue(controller is NoOpHandoffController)
        assertFalse(controller.isSupported)
    }

    @Test
    fun api37_enablesFullFeatureSetIncludingHandoff() {
        val caps = PlatformCapabilities(sdkInt = 37)
        assertTrue(caps.supportsEdgeToEdgeNative)
        assertTrue(caps.supportsAppFunctions)
        assertTrue(caps.supportsPredictiveBackEnforced)
        assertTrue(caps.supportsHandoff)
        assertTrue(caps.supportsAppBubbles)
        assertTrue(caps.supportsLockFreeMessageQueue)

        val controller = HandoffControllerFactory.createForSdk(sdkInt = 37)
        assertTrue(controller is Android17HandoffController)
        assertTrue(controller.isSupported)
    }

    @Test
    fun handoffPayload_roundTripsAllSessionFields() {
        val original = HandoffSessionPayload(
            activeTab = PtableTab.PROPERTIES,
            activeProperty = ElementProperty.IONIZATION_ENERGY,
            ionizationLevel = 3,
            temperatureKelvin = 1200.0,
            temperatureUnit = TemperatureUnit.CELSIUS,
            selectedAtomicNumber = 79,
            comparedAtomicNumber = 47,
            wideLayout = true,
            colorBlindPalette = true,
            discoveryYearLimit = 1900,
        )
        val restored = HandoffSessionPayload.fromKeyValues(original.toKeyValues())
        assertEquals(original, restored)
        assertTrue(original.buildFallbackWebUrl("Oro").contains("Oro"))
        assertNull(HandoffSessionPayload.fromKeyValues(emptyMap()))
    }
}
