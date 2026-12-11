package com.example.minipiano

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.minipiano.data.Melody
import com.example.minipiano.data.NoteCodec
import com.example.minipiano.databinding.ActivityMelodiesBinding

class MelodiesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMelodiesBinding
    private val viewModel: MelodiesViewModel by viewModels()
    private lateinit var player: NotePlayer
    private val handler = Handler(Looper.getMainLooper())
    private val activeStreams = mutableListOf<Int>()
    private val adapter = MelodyAdapter(
        onPlay = { play(it) },
        onDelete = { confirmDelete(it) }
    )
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMelodiesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.tvHeaderTitle.setText(R.string.menu_melodies)
        binding.header.btnBack.setOnClickListener { finish() }
        ThemeHelper.applyBars(this)

        player = NotePlayer(this, AppPrefs.getSoundRes(this))

        binding.rvMelodies.layoutManager = LinearLayoutManager(this)
        binding.rvMelodies.adapter = adapter

        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            query = text?.toString().orEmpty()
            viewModel.setQuery(query)
        }

        viewModel.melodies.observe(this) { list ->
            adapter.submitList(list)
            binding.tvEmpty.setText(
                if (query.isBlank()) R.string.melody_empty else R.string.melody_not_found
            )
            binding.tvEmpty.isVisible = list.isEmpty()
            binding.rvMelodies.isVisible = list.isNotEmpty()
        }
    }

    private fun play(melody: Melody) {
        stopPlayback()
        val holdDecayMs =
            if (AppPrefs.getTimbre(this) == AppPrefs.TIMBRE_ORGAN) 6000L else 2200L

        var time = 0L
        for (note in NoteCodec.decode(melody.notes)) {
            time += note.delayMs
            val startAt = time
            val stopAt = startAt + note.holdMs
            val streamRef = IntArray(1)

            handler.postDelayed({
                val streamId = player.noteOn(note.semitones, holdDecayMs)
                streamRef[0] = streamId
                if (streamId != 0) activeStreams.add(streamId)
            }, startAt)

            handler.postDelayed({
                val streamId = streamRef[0]
                if (streamId != 0) {
                    activeStreams.remove(streamId)
                    player.noteOff(streamId)
                }
            }, stopAt)
        }
    }

    private fun stopPlayback() {
        handler.removeCallbacksAndMessages(null)
        for (streamId in activeStreams) {
            player.noteOff(streamId, releaseMs = 40L)
        }
        activeStreams.clear()
    }

    private fun confirmDelete(melody: Melody) {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.melody_delete_question, melody.name))
            .setPositiveButton(R.string.history_clear_yes) { _, _ -> viewModel.delete(melody) }
            .setNegativeButton(R.string.history_clear_no, null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopPlayback()
        player.release()
    }
}
