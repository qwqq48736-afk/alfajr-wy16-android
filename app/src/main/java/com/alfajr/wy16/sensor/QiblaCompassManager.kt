package com.alfajr.wy16.sensor

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class CompassState(
    val trueHeadingDegrees: Float,
    val accuracy: Int,
    val hasCompassSensor: Boolean
)

class QiblaCompassManager(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    fun observeHeading(latitude: Double, longitude: Double): Flow<CompassState> = callbackFlow {
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationSensor == null && (accelSensor == null || magnetSensor == null)) {
            trySend(CompassState(0f, SensorManager.SENSOR_STATUS_NO_CONTACT, hasCompassSensor = false))
            awaitClose { }
            return@callbackFlow
        }

        val declination = GeomagneticField(
            latitude.toFloat(),
            longitude.toFloat(),
            2200f,
            System.currentTimeMillis()
        ).declination

        var smoothedAzimuth = 0f
        var initialized = false
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val lastAccel = FloatArray(3)
        val lastMagnet = FloatArray(3)
        var hasAccel = false
        var hasMagnet = false
        var lastAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM

        fun emitAzimuth(magneticDegrees: Float) {
            val trueNorth = ((magneticDegrees + declination) % 360f + 360f) % 360f
            smoothedAzimuth = if (!initialized) {
                initialized = true
                trueNorth
            } else {
                var diff = trueNorth - smoothedAzimuth
                if (diff > 180f) diff -= 360f
                if (diff < -180f) diff += 360f
                ((smoothedAzimuth + diff * 0.18f) % 360f + 360f) % 360f
            }
            trySend(CompassState(smoothedAzimuth, lastAccuracy, hasCompassSensor = true))
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        emitAzimuth(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, lastAccel, 0, 3)
                        hasAccel = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, lastMagnet, 0, 3)
                        hasMagnet = true
                    }
                }
                if (rotationSensor == null && hasAccel && hasMagnet) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMagnet)) {
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        emitAzimuth(deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                lastAccuracy = accuracy
            }
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
