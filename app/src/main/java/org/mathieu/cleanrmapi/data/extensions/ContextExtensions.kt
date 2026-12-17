package org.mathieu.cleanrmapi.data.extensions

import android.content.Context
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Returns the default vibrator of the device, whatever the Android version.
 *
 * Uses [VibratorManager.defaultVibrator] on Android 12 (API 31) and above, and falls back to the
 * legacy [Context.VIBRATOR_SERVICE] below it, which the app still supports since its `minSdk` is 28.
 * Callers therefore don't have to handle the API transition themselves.
 *
 * @receiver The [Context] used to reach the system service; the application context is enough.
 * @return The system [Vibrator]. Check [Vibrator.hasVibrator] before using it.
 * @see VibratorManager
 */
internal fun Context.getVibrator(): Vibrator =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        getSystemService(VibratorManager::class.java).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
