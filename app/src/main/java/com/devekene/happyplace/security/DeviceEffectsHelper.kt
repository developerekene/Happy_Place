package com.devekene.happyplace.security

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.sqrt

object DeviceEffectsHelper {

    /**
     * Triggers a subtle tactile haptic pulse for Timed Tease timers and Guided Aftercare breathing.
     */
    fun triggerSubtlePulse(context: Context, durationMs: Long = 55L, amplitude: Int = 90) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    /**
     * Toggles the real Android home-screen launcher icon & label between Happy Place and Daily Notes.
     */
    fun setDisguisedLauncherIcon(context: Context, disguised: Boolean): Boolean {
        return runCatching {
            val pm = context.packageManager
            val pkg = context.packageName
            val defaultAlias = ComponentName(pkg, "$pkg.DefaultLauncherAlias")
            val disguisedAlias = ComponentName(pkg, "$pkg.DisguisedNotesAlias")

            pm.setComponentEnabledSetting(
                disguisedAlias,
                if (disguised) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            pm.setComponentEnabledSetting(
                defaultAlias,
                if (disguised) PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                else PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            true
        }.getOrDefault(false)
    }

    /**
     * Registers an accelerometer listener to trigger Quick-Hide on brisk shake or face-down flip.
     * Returns an unregister callback for clean lifecycle disposal.
     */
    fun registerPanicMotionListener(
        context: Context,
        onPanicTriggered: () -> Unit
    ): () -> Unit {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            ?: return {}
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            ?: return {}

        var lastTriggerAt = 0L
        var wasFaceUp = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val now = System.currentTimeMillis()

                // Track face-up -> face-down flip
                if (z > 7.5f) {
                    wasFaceUp = true
                } else if (wasFaceUp && z < -8.2f && now - lastTriggerAt > 1500L) {
                    wasFaceUp = false
                    lastTriggerAt = now
                    onPanicTriggered()
                    return
                }

                // Brisk shake detection (~2.4G)
                val gForce = sqrt((x * x + y * y + z * z).toDouble()) / SensorManager.GRAVITY_EARTH
                if (gForce > 2.45 && now - lastTriggerAt > 1500L) {
                    lastTriggerAt = now
                    onPanicTriggered()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        runCatching {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        return {
            runCatching { sensorManager.unregisterListener(listener) }
        }
    }
}
