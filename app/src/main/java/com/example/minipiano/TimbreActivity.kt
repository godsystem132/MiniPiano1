package com.example.minipiano

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.minipiano.databinding.ActivityTimbreBinding

class TimbreActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTimbreBinding
    private var selected = AppPrefs.TIMBRE_PIANO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTimbreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.tvHeaderTitle.setText(R.string.menu_timbres)
        binding.header.btnBack.setOnClickListener { finish() }

        ThemeHelper.applyBars(this)
        ThemeHelper.styleFilled(binding.btnApply)

        selected = AppPrefs.getTimbre(this)
        updateSelection()

        binding.cardPiano.setOnClickListener {
            selected = AppPrefs.TIMBRE_PIANO
            updateSelection()
        }
        binding.cardOrgan.setOnClickListener {
            selected = AppPrefs.TIMBRE_ORGAN
            updateSelection()
        }
        binding.cardSynth.setOnClickListener {
            selected = AppPrefs.TIMBRE_SYNTH
            updateSelection()
        }

        binding.btnApply.setOnClickListener {
            AppPrefs.setTimbre(this, selected)
            Toast.makeText(this, R.string.timbre_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun updateSelection() {
        val cards: List<View> = listOf(binding.cardPiano, binding.cardOrgan, binding.cardSynth)
        val checks: List<View> = listOf(binding.ivCheckPiano, binding.ivCheckOrgan, binding.ivCheckSynth)

        for (i in cards.indices) {
            val isSelected = (i == selected)
            if (isSelected) {
                cards[i].setBackgroundResource(R.drawable.bg_card_selected)
                (cards[i].background.mutate() as? GradientDrawable)?.apply {
                    setColor(ThemeHelper.light(this@TimbreActivity))
                    setStroke(
                        ThemeHelper.dp(this@TimbreActivity, 2),
                        ThemeHelper.primary(this@TimbreActivity)
                    )
                }
            } else {
                cards[i].setBackgroundResource(R.drawable.bg_card)
            }
            checks[i].isVisible = isSelected
        }
    }
}
