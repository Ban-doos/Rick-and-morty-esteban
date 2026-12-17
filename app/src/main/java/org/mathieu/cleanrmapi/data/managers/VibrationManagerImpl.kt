package org.mathieu.cleanrmapi.data.managers

import android.content.Context
import android.os.VibrationEffect
import org.mathieu.cleanrmapi.data.extensions.getVibrator
import org.mathieu.cleanrmapi.domain.managers.VibrationManager

/** Duration of the click feedback, short enough not to be intrusive. */
private const val VIBRATION_DURATION_MS = 40L

/**
 * Android side of [VibrationManager]: the only class that touches the vibrator hardware.
 *
 * Silently skips devices without a vibrator. Calling it without `VIBRATE` in the Manifest
 * would throw a `SecurityException`.
 *
 * @property context Long-lived context, so that this singleton never keeps a screen alive.
 */
internal class VibrationManagerImpl(private val context: Context) : VibrationManager {

    override fun vibrate() {
        val vibrator = context.getVibrator()
        if (!vibrator.hasVibrator()) return

        vibrator.vibrate(
            VibrationEffect.createOneShot(VIBRATION_DURATION_MS, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }
}
