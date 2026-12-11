package com.example.minipiano

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.minipiano.databinding.ActivityHistoryBinding

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val viewModel: HistoryViewModel by viewModels()
    private val adapter = ResultAdapter()

    private var sortByScore = false
    private var timbreFilter = -1
    private lateinit var filterButtons: List<Pair<AppCompatButton, Int>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.tvHeaderTitle.setText(R.string.menu_history)
        binding.header.btnBack.setOnClickListener { finish() }
        ThemeHelper.applyBars(this)
        binding.tvBest.setTextColor(ThemeHelper.accent(this))

        binding.rvResults.layoutManager = LinearLayoutManager(this)
        binding.rvResults.adapter = adapter

        filterButtons = listOf(
            binding.btnFilterAll to -1,
            binding.btnFilterPiano to AppPrefs.TIMBRE_PIANO,
            binding.btnFilterOrgan to AppPrefs.TIMBRE_ORGAN,
            binding.btnFilterSynth to AppPrefs.TIMBRE_SYNTH
        )

        binding.btnSortDate.setOnClickListener {
            sortByScore = false
            viewModel.setSort(false)
            updateButtons()
        }
        binding.btnSortScore.setOnClickListener {
            sortByScore = true
            viewModel.setSort(true)
            updateButtons()
        }
        for ((button, timbre) in filterButtons) {
            button.setOnClickListener {
                timbreFilter = timbre
                viewModel.setTimbre(timbre)
                updateButtons()
            }
        }

        viewModel.results.observe(this) { list ->
            adapter.submitList(list)
            binding.tvEmpty.isVisible = list.isEmpty()
            binding.rvResults.isVisible = list.isNotEmpty()
        }
        viewModel.best.observe(this) { best ->
            binding.tvBest.text = if (best == null) {
                getString(R.string.history_best_none)
            } else {
                getString(R.string.history_best, best.score, best.total)
            }
        }

        binding.btnClear.setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage(R.string.history_clear_question)
                .setPositiveButton(R.string.history_clear_yes) { _, _ -> viewModel.clear() }
                .setNegativeButton(R.string.history_clear_no, null)
                .show()
        }

        updateButtons()
    }

    private fun updateButtons() {
        styleToggle(binding.btnSortDate, !sortByScore)
        styleToggle(binding.btnSortScore, sortByScore)
        for ((button, timbre) in filterButtons) {
            styleToggle(button, timbre == timbreFilter)
        }
    }

    private fun styleToggle(button: AppCompatButton, selected: Boolean) {
        if (selected) {
            button.setBackgroundResource(R.drawable.bg_card_selected)
            (button.background.mutate() as? GradientDrawable)?.apply {
                setColor(ThemeHelper.light(this@HistoryActivity))
                setStroke(
                    ThemeHelper.dp(this@HistoryActivity, 2),
                    ThemeHelper.primary(this@HistoryActivity)
                )
            }
        } else {
            button.setBackgroundResource(R.drawable.bg_card)
        }
        button.setTextColor(ContextCompat.getColor(this, R.color.text_main))
    }
}