package org.mathieu.cleanrmapi.domain.managers

/**
 * Contract to make the device vibrate, without depending on the Android framework, Full Kotlin Domain.
 *
 * Implemented in the data layer; the UI calls it through its view models, never the system service.
 */
interface VibrationManager {

    /** Emits a short vibration, or does nothing when the device has no "vibrator" ^-. */
    fun vibrate()
}
