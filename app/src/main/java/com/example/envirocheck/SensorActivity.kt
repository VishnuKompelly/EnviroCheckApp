package com.example.envirocheck

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class SensorActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var lightSensor: Sensor? = null
    private var proximitySensor: Sensor? = null

    private lateinit var tvLight: TextView
    private lateinit var tvProximity: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var trackingSwitch: Switch
    private lateinit var btnSave: Button

    private var currentLux: Float = 0.0f
    private var currentProximity: Float = 5.0f
    private var isSimulationMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor)

        tvLight = findViewById(R.id.tvLightValue)
        tvProximity = findViewById(R.id.tvProximityValue)
        progressBar = findViewById(R.id.sensorProgressBar)
        trackingSwitch = findViewById(R.id.sensorSwitch)
        btnSave = findViewById(R.id.btnSaveData)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        if (lightSensor == null || proximitySensor == null) {
            isSimulationMode = true
            Toast.makeText(this, "Hardware restricted. Activating Mechatronics Simulator!", Toast.LENGTH_LONG).show()
            runSensorSimulator()
        } else {
            tvLight.text = "Light Level: Initializing streams..."
            tvProximity.text = "Proximity: Initializing streams..."
        }

        tvLight.setOnClickListener {
            if (currentLux < 100f) currentLux = 650.0f else currentLux = 45.0f
            updateUIWithLightValues(currentLux)
            Toast.makeText(this, "Simulated Light Shift!", Toast.LENGTH_SHORT).show()
        }

        tvProximity.setOnClickListener {
            if (currentProximity > 1.0f) currentProximity = 0.0f else currentProximity = 5.0f
            updateUIWithProximityValues(currentProximity)
            Toast.makeText(this, "Simulated Proximity Shift!", Toast.LENGTH_SHORT).show()
        }

        trackingSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (!isSimulationMode) registerSensorStreams()
                else runSensorSimulator()
            } else {
                unregisterSensorStreams()
                tvLight.text = "Light Level: Sensor Paused"
                tvProximity.text = "Proximity: Sensor Paused"
            }
        }

        btnSave.setOnClickListener {
            val finalLux = currentLux
            val lightStatus = if (finalLux > 100f) "Bright" else "Dark"
            val finalProximityStatus = if (currentProximity < 1.0f) "Near Objects" else "Clear Field"

            val resultIntent = Intent()
            resultIntent.putExtra("SAVED_LIGHT", "$finalLux lx ($lightStatus)")
            resultIntent.putExtra("SAVED_PROXIMITY", finalProximityStatus)

            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }

    private fun runSensorSimulator() {
        currentLux = Random.nextInt(20, 850).toFloat()
        currentProximity = if (Random.nextBoolean()) 0.0f else 5.0f

        updateUIWithLightValues(currentLux)
        updateUIWithProximityValues(currentProximity)
    }

    private fun updateUIWithLightValues(lux: Float) {
        val status = if (lux > 100f) "Bright" else "Dark"
        tvLight.text = "Light Level: $lux lx ($status)"
        val dynamicPercentage = (lux / 1000f * 100f).coerceIn(0f, 100f).toInt()
        progressBar.progress = dynamicPercentage
    }

    private fun updateUIWithProximityValues(prox: Float) {
        if (prox < 3.0f) {
            tvProximity.text = "Proximity: Near Objects (<3.0 cm)"
        } else {
            tvProximity.text = "Proximity: Clear Field (>3.0 cm)"
        }
    }

    private fun registerSensorStreams() {
        if (trackingSwitch.isChecked) {
            lightSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST) }
            proximitySensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST) }
        }
    }

    private fun unregisterSensorStreams() {
        sensorManager.unregisterListener(this)
    }

    override fun onResume() {
        super.onResume()
        if (!isSimulationMode) registerSensorStreams()
    }

    override fun onPause() {
        super.onPause()
        unregisterSensorStreams()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !trackingSwitch.isChecked || isSimulationMode) return

        when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> {
                currentLux = event.values[0]
                updateUIWithLightValues(currentLux)
            }
            Sensor.TYPE_PROXIMITY -> {
                currentProximity = event.values[0]
                updateUIWithProximityValues(currentProximity)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }
}