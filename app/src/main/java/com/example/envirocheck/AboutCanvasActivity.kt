package com.example.envirocheck

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutCanvasActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_EnviroCheck_Inspector)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_canvas)

        val customCanvas = findViewById<SimpleCanvasView>(R.id.myCustomCanvas)
        val tvDetails = findViewById<TextView>(R.id.tvVisualDetails)
        val btnBack = findViewById<Button>(R.id.btnBackHome)

        val lastLightLog = intent.getStringExtra("KEY_LIGHT") ?: "0 lx"
        val lastProximityLog = intent.getStringExtra("KEY_PROXIMITY") ?: "Clear Field"

        tvDetails.text = "Rendering Last Captured Log Profiles:\nAmbient Lux: $lastLightLog | Boundary: $lastProximityLog"

        customCanvas.updateVisuals(lastLightLog, lastProximityLog)

        btnBack.setOnClickListener {
            finish()
        }
    }
}