package com.ip312.labs.game

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class TiltSensor(
    context: Context,
    private val displayRotation: () -> Int,
    private val onTilt: (gravityX: Float, gravityY: Float) -> Unit
) : SensorEventListener, DefaultLifecycleObserver {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val accelerometer: Sensor? =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val isAvailable: Boolean
        get() = accelerometer != null

    private var gravityX = 0f
    private var gravityY = 0f

    override fun onResume(owner: LifecycleOwner) {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause(owner: LifecycleOwner) {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {

        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) {
            return
        }

        val ax = event.values[0]
        val ay = event.values[1]

        val (gx, gy) = when (displayRotation()) {
            Surface.ROTATION_90 -> ay to ax
            Surface.ROTATION_180 -> ax to -ay
            Surface.ROTATION_270 -> -ay to -ax
            else -> -ax to ay
        }

        gravityX += ALPHA * (gx - gravityX)
        gravityY += ALPHA * (gy - gravityY)

        onTilt(gravityX, gravityY)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    private companion object {
        const val ALPHA = 0.15f
    }
}
