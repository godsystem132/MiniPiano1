package com.example.minipiano

import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import com.example.minipiano.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var colorViews: List<View>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.tvHeaderTitle.setText(R.string.menu_settings)
        binding.header.btnBack.setOnClickListener { finish() }

        // цвет темы
        colorViews = listOf(
            binding.viewColor0, binding.viewColor1,
            binding.viewColor2, binding.viewColor3
        )
        for (i in colorViews.indices) {
            colorViews[i].setOnClickListener {
                AppPrefs.setTheme(this, i)
                applyTheme()
            }
        }

        // громкость
        binding.seekVolume.progress = AppPrefs.getVolume(this)
        updateVolumeText(binding.seekVolume.progress)
        binding.seekVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateVolumeText(progress)
                if (fromUser) AppPrefs.setVolume(this@SettingsActivity, progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // переключатели
        binding.swDark.isChecked = AppPrefs.isDark(this)
        binding.swLabels.isChecked = AppPrefs.isLabels(this)
        binding.swVibration.isChecked = AppPrefs.isVibration(this)

        binding.swDark.setOnCheckedChangeListener { _, checked ->
            AppPrefs.setDark(this, checked)
            AppCompatDelegate.setDefaultNightMode(
                if (checked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
        binding.swLabels.setOnCheckedChangeListener { _, checked ->
            AppPrefs.setLabels(this, checked)
        }
        binding.swVibration.setOnCheckedChangeListener { _, checked ->
            AppPrefs.setVibration(this, checked)
        }

        // сброс
        binding.btnReset.setOnClickListener {
            AppPrefs.reset(this)
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            Toast.makeText(this, R.string.settings_reset_done, Toast.LENGTH_SHORT).show()
            recreate()
        }

        applyTheme()
    }

    private fun updateVolumeText(progress: Int) {
        binding.tvVolume.text = getString(R.string.settings_volume, progress)
    }

    private fun applyTheme() {
        ThemeHelper.applyBars(this)

        val current = AppPrefs.getTheme(this)
        val strokeColor = ContextCompat.getColor(this, R.color.text_main)
        for (i in colorViews.indices) {
            val d = colorViews[i].background.mutate() as? GradientDrawable
            d?.setColor(ThemeHelper.primaryOf(i))
            d?.setStroke(if (i == current) ThemeHelper.dp(this, 3) else 0, strokeColor)
        }

        val tint = ColorStateList.valueOf(ThemeHelper.primary(this))
        binding.seekVolume.progressTintList = tint
        binding.seekVolume.thumbTintList = tint
    }
}