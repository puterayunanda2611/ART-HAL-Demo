package com.example.art_hal_demo.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.art_hal_demo.R
import com.example.art_hal_demo.interfaces.DataProvidingHardware

class AccelerometerManager(private val context: Context) : DataProvidingHardware, SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var onSensorDataChanged: ((String) -> Unit)? = null

    override fun startListening(onDataChanged: (String) -> Unit, onResult: (String) -> Unit) {
        if (accelerometer != null) {
            onSensorDataChanged = onDataChanged
            registerSensorListener()
            onResult(context.getString(R.string.accelerometer_hal_flow))
        } else {
            onResult(context.getString(R.string.no_accelerometer_sensor_found))
        }
    }

    override fun stopListening() {
        unregisterSensorListener()
        clearDataCallback()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let { sensorEvent ->
            if (sensorEvent.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                val accelerometerData = extractAccelerometerData(sensorEvent)
                val formattedData = formatAccelerometerData(accelerometerData)
                onSensorDataChanged?.invoke(formattedData)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Intentionally empty - accuracy changes don't require action for this use case
    }

    override fun isAvailable(): Boolean = accelerometer != null

    private fun registerSensorListener() {
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
    }

    private fun unregisterSensorListener() {
        sensorManager.unregisterListener(this)
    }

    private fun clearDataCallback() {
        onSensorDataChanged = null
    }

    private fun extractAccelerometerData(event: SensorEvent): AccelerometerData {
        return AccelerometerData(
            x = event.values[0],
            y = event.values[1],
            z = event.values[2]
        )
    }

    private fun formatAccelerometerData(data: AccelerometerData): String {
        return context.getString(R.string.accelerometer_format, data.x, data.y, data.z)
    }

    private data class AccelerometerData(
        val x: Float,
        val y: Float,
        val z: Float
    )
}
