package com.example.envirocheck

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var tvWeather: TextView
    private lateinit var rvHistory: RecyclerView
    private lateinit var btnScanner: Button
    private lateinit var btnVisualizer: Button
    private lateinit var etCitySearch: android.widget.EditText
    private lateinit var btnSearch: Button

    private val savedLogs = ArrayList<LogEntry>()
    private lateinit var adapter: LogAdapter


    private var lastSavedLight = "0 lx (Dark)"
    private var lastSavedProximity = "Clear Field"

    private val startSensorActivityForResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data: Intent? = result.data
            val lightValue = data?.getStringExtra("SAVED_LIGHT") ?: "0 lx (Dark)"
            val proximityValue = data?.getStringExtra("SAVED_PROXIMITY") ?: "Clear Field"

            lastSavedLight = lightValue
            lastSavedProximity = proximityValue

            val newEntryNumber = savedLogs.size + 1
            savedLogs.add(0, LogEntry("Log #$newEntryNumber (Captured Live)", "Light: $lightValue | Prox: $proximityValue"))

            adapter.notifyItemInserted(0)
            rvHistory.scrollToPosition(0)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvWeather = findViewById(R.id.tvWeatherApi)
        rvHistory = findViewById(R.id.rvLogHistory)
        btnScanner = findViewById(R.id.btnOpenScanner)
        btnVisualizer = findViewById(R.id.btnOpenVisualizer)
        etCitySearch = findViewById(R.id.etCitySearch)
        btnSearch = findViewById(R.id.btnSearch)

        savedLogs.add(LogEntry("Log #1 (Sample)", "Light: 320 lx (Bright) | Prox: Clear Field"))
        savedLogs.add(LogEntry("Log #2 (Sample)", "Light: 12 lx (Dark) | Prox: Near Objects"))

        adapter = LogAdapter(savedLogs)
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = adapter

        fetchWeatherByLocation(50.72, 10.45, "Schmalkalden")

        btnSearch.setOnClickListener {
            val city = etCitySearch.text.toString().trim()
            if (city.isNotEmpty()) {
                geocodeCityAndFetchWeather(city)
            }
        }

        btnScanner.setOnClickListener {
            val intent = Intent(this, SensorActivity::class.java)
            startSensorActivityForResult.launch(intent)
        }

        btnVisualizer.setOnClickListener {
            val intent = Intent(this, AboutCanvasActivity::class.java)
            intent.putExtra("KEY_LIGHT", lastSavedLight)
            intent.putExtra("KEY_PROXIMITY", lastSavedProximity)
            startActivity(intent)
        }
    }

    private fun geocodeCityAndFetchWeather(cityName: String) {
        thread {
            try {
                val urlString = "https://geocoding-api.open-meteo.com/v1/search?name=$cityName&count=1"
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"

                val reader = BufferedReader(InputStreamReader(connection.getInputStream()))
                val response = reader.readText()
                reader.close()

                val jsonObject = JSONObject(response)
                val results = jsonObject.optJSONArray("results")
                if (results != null && results.length() > 0) {
                    val firstResult = results.getJSONObject(0)
                    val lat = firstResult.getDouble("latitude")
                    val lon = firstResult.getDouble("longitude")
                    val foundName = firstResult.getString("name")

                    fetchWeatherByLocation(lat, lon, foundName)
                } else {
                    runOnUiThread {
                        tvWeather.text = "City not found: $cityName"
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    tvWeather.text = "Error finding city"
                }
            }
        }
    }

    private fun fetchWeatherByLocation(lat: Double, lon: Double, cityName: String) {
        thread {
            try {
                val urlString = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m"
                val url = URL(urlString)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"

                val reader = BufferedReader(InputStreamReader(connection.getInputStream()))
                val response = reader.readText()
                reader.close()

                val jsonObject = JSONObject(response)
                val currentObj = jsonObject.getJSONObject("current")
                val temperature = currentObj.getDouble("temperature_2m")

                runOnUiThread {
                    tvWeather.text = "$cityName: $temperature°C (Live Weather)"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                runOnUiThread {
                    tvWeather.text = "Weather update offline for $cityName"
                }
            }
        }
    }
}