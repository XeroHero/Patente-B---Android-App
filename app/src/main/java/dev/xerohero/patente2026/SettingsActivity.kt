package dev.xerohero.patente2026

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        padForSystemBars()

        val settings = Settings(this)
        val toggle = findViewById<SwitchCompat>(R.id.switch_explanations)
        toggle.isChecked = settings.showExplanations
        toggle.setOnCheckedChangeListener { _, checked -> settings.showExplanations = checked }
    }
}
