package com.example.modernmusic.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class SmartSleepManager(
    context: Context,
    private val onSleepDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isRunning = false
    private var lastMovementTime: Long = 0
    private var requiredInactivityMs: Long = 20 * 60 * 1000 // default 20 minutes

    // We consider movement if variance is above a tiny threshold
    private val MOVEMENT_THRESHOLD = 0.3f 

    fun start(inactivityMs: Long) {
        if (isRunning) return
        this.requiredInactivityMs = inactivityMs
        this.lastMovementTime = System.currentTimeMillis()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            isRunning = true
        }
    }

    fun stop() {
        if (!isRunning) return
        sensorManager.unregisterListener(this)
        isRunning = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !isRunning) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val gX = x / SensorManager.GRAVITY_EARTH
        val gY = y / SensorManager.GRAVITY_EARTH
        val gZ = z / SensorManager.GRAVITY_EARTH
        val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

        val now = System.currentTimeMillis()

        // If gForce deviates from 1.0 by more than threshold, user is moving
        if (Math.abs(gForce - 1.0f) > MOVEMENT_THRESHOLD) {
            lastMovementTime = now
        } else {
            // Check if inactivity period has passed
            if (now - lastMovementTime >= requiredInactivityMs) {
                onSleepDetected()
                stop() // Auto-stop after sleep detected
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
