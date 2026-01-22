package com.example.youtubeskipad

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val skipSwitch = findViewById<Switch>(R.id.skipSwitch)
        val btnSettings = findViewById<Button>(R.id.btnSettings)

        // When toggle changes, update the Service's variable
        skipSwitch.setOnCheckedChangeListener { _, isChecked ->
            AutoClickerService.isEnabled = isChecked
        }

        // Help the user find the Accessibility settings
        btnSettings.setOnClickListener {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
        }
    }
}