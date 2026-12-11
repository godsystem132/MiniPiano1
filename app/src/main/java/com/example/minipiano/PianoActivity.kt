package com.example.minipiano

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.InputType
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.minipiano.data.AppDatabase
import com.example.minipiano.data.Melody
import com.example.minipiano.data.MelodyRepository
import com.example.minipiano.data.MelodyRules
import com.example.minipiano.data.NoteCodec
import com.example.minipiano.data.RecordedNote
import com.example.minipiano.databinding.ActivityPianoBinding
import kotlinx.coroutines.launch

class PianoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPianoBinding
    private lateinit var player: NotePlayer

    private var recording = false
    private val recorded = mutableListOf<RecordedNote>()
    private var lastNoteTime = 0L
    private val downTime = mutableMapOf<Int, Pair<Int, Long>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPianoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.tvHeaderTitle.setText(R.string.menu_piano)
        binding.header.btnBack.setOnClickListener { finish() }

        player = NotePlayer(this, AppPrefs.getSoundRes(this))
        val timbreName = getString(AppPrefs.timbreNameRes(AppPrefs.getTimbre(this)))
        binding.tvTimbre.text = getString(R.string.timbre_label, timbreName)

        setupKeys()
        applyLabels()
        applyTheme()

        binding.btnRecord.setOnClickListener { toggleRecording() }
        updateRecordUi()
    }

    private fun setupKeys() {
        val keys: List<Triple<View, Int, Int>> = listOf(
            Triple(binding.keyDo, R.string.note_do, 0),
            Triple(binding.keyRe, R.string.note_re, 2),
            Triple(binding.keyMi, R.string.note_mi, 4),
            Triple(binding.keyFa, R.string.note_fa, 5),
            Triple(binding.keySol, R.string.note_sol, 7),
            Triple(binding.keyLa, R.string.note_la, 9),
            Triple(binding.keySi, R.string.note_si, 11),
            Triple(binding.keyDoS, R.string.note_do_s, 1),
            Triple(binding.keyReS, R.string.note_re_s, 3),
            Triple(binding.keyFaS, R.string.note_fa_s, 6),
            Triple(binding.keySolS, R.string.note_sol_s, 8),
            Triple(binding.keyLaS, R.string.note_la_s, 10)
        )

        val holdDecayMs =
            if (AppPrefs.getTimbre(this) == AppPrefs.TIMBRE_ORGAN) 6000L else 2200L

        for ((key, nameRes, semitones) in keys) {
            var streamId = 0

            key.setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        if (streamId != 0) player.noteOff(streamId, releaseMs = 40L)
                        v.isPressed = true
                        binding.tvNote.setText(nameRes)
                        streamId = player.noteOn(semitones, holdDecayMs)
                        if (AppPrefs.isVibration(this)) vibrate()
                        if (recording) {
                            val idx = recordNote(semitones)
                            downTime[semitones] = idx to SystemClock.elapsedRealtime()
                        }
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.isPressed = false
                        player.noteOff(streamId)
                        streamId = 0
                        downTime.remove(semitones)?.let { (idx, startedAt) ->
                            if (idx in recorded.indices) {
                                val held = (SystemClock.elapsedRealtime() - startedAt).coerceAtLeast(50L)
                                recorded[idx] = recorded[idx].copy(holdMs = held)
                            }
                        }
                        if (event.actionMasked == MotionEvent.ACTION_UP) v.performClick()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    private fun recordNote(semitones: Int): Int {
        val now = SystemClock.elapsedRealtime()
        val delay = if (recorded.isEmpty()) 0L else now - lastNoteTime
        recorded.add(RecordedNote(semitones, delay))
        lastNoteTime = now
        updateRecordUi()
        return recorded.lastIndex
    }

    private fun toggleRecording() {
        if (!recording) {
            recorded.clear()
            downTime.clear()
            recording = true
        } else {
            recording = false
            downTime.clear()
            if (recorded.isEmpty()) {
                Toast.makeText(this, R.string.record_empty, Toast.LENGTH_SHORT).show()
            } else {
                askName()
            }
        }
        updateRecordUi()
    }

    private fun updateRecordUi() {
        val button = binding.btnRecord
        if (recording) {
            button.setText(R.string.record_stop)
            button.setBackgroundResource(R.drawable.bg_button_danger)
            button.setTextColor(ContextCompat.getColor(this, R.color.error))
            binding.tvRecordStatus.text = getString(R.string.record_status, recorded.size)
        } else {
            button.setText(R.string.record_start)
            button.setBackgroundResource(R.drawable.bg_button_filled)
            ThemeHelper.styleFilled(button)
            button.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.tvRecordStatus.text = ""
        }
    }

    private fun askName() {
        val input = EditText(this).apply {
            hint = getString(R.string.melody_name_hint)
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine()
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val container = FrameLayout(this).apply {
            val side = ThemeHelper.dp(this@PianoActivity, 20)
            setPadding(side, ThemeHelper.dp(this@PianoActivity, 8), side, 0)
            addView(input)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.melody_save_title)
            .setView(container)
            .setPositiveButton(R.string.melody_save, null)
            .setNegativeButton(R.string.history_clear_no, null)
            .create()
        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = input.text.toString()
            if (!MelodyRules.isValidName(name)) {
                input.error = getString(R.string.melody_name_error)
            } else {
                saveMelody(name.trim())
                dialog.dismiss()
            }
        }
    }

    private fun saveMelody(name: String) {
        val repo = MelodyRepository(AppDatabase.get(this).melodyDao())
        val melody = Melody(
            name = name,
            date = System.currentTimeMillis(),
            notes = NoteCodec.encode(recorded),
            noteCount = recorded.size
        )
        lifecycleScope.launch { repo.add(melody) }
        Toast.makeText(this, R.string.melody_saved, Toast.LENGTH_SHORT).show()
    }

    private fun applyLabels() {
        val show = AppPrefs.isLabels(this)
        val labeled = listOf(
            binding.keyDo to R.string.note_do,
            binding.keyRe to R.string.note_re,
            binding.keyMi to R.string.note_mi,
            binding.keyFa to R.string.note_fa,
            binding.keySol to R.string.note_sol,
            binding.keyLa to R.string.note_la,
            binding.keySi to R.string.note_si
        )
        for ((key, res) in labeled) {
            if (show) key.setText(res) else key.text = ""
        }
    }

    private fun applyTheme() {
        ThemeHelper.applyBars(this)
        val accent = ThemeHelper.accent(this)
        binding.tvNote.setTextColor(accent)
        binding.tvTimbre.setTextColor(accent)
    }

    private fun vibrate() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(25)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }
}
