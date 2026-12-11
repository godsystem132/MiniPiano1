package com.example.minipiano

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.minipiano.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPiano.setOnClickListener {
            startActivity(Intent(this, PianoActivity::class.java))
        }
        binding.btnTrainer.setOnClickListener {
            startActivity(Intent(this, TrainerActivity::class.java))
        }
        binding.btnTimbres.setOnClickListener {
            startActivity(Intent(this, TimbreActivity::class.java))
        }
        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        binding.btnMelodies.setOnClickListener {
            startActivity(Intent(this, MelodiesActivity::class.java))
        }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
    }

    private fun applyTheme() {
        ThemeHelper.applyBars(this)
        ThemeHelper.styleFilled(binding.btnPiano)
        ThemeHelper.styleOutline(binding.btnTrainer)
        ThemeHelper.styleOutline(binding.btnTimbres)
        ThemeHelper.styleOutline(binding.btnSettings)
        ThemeHelper.styleOutline(binding.btnHistory)
        ThemeHelper.styleOutline(binding.btnMelodies)
    }
}
