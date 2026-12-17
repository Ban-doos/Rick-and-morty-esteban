package org.mathieu.cleanrmapi.data.managers

import android.content.Context
import android.os.VibrationEffect
import org.mathieu.cleanrmapi.data.extensions.getVibrator
import org.mathieu.cleanrmapi.domain.managers.VibrationManager

/** Duration of the click feedback, short enough not to be intrusive. */
private const val VIBRATION_DURATION_MS = 50L

/**
 * [VibrationManager] backed by the system vibrator, reached through [getVibrator].
 *
 * Needs the `VIBRATE` permission, declared in the Manifest.
 *
 * @property context The application context, injected by Koin.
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
