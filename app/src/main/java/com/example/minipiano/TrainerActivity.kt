package com.example.minipiano

import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.minipiano.data.AppDatabase
import com.example.minipiano.data.GameRepository
import com.example.minipiano.data.GameResult
import com.example.minipiano.databinding.ActivityTrainerBinding
import kotlinx.coroutines.launch
import kotlin.random.Random

class TrainerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrainerBinding
    private lateinit var player: NotePlayer
    private lateinit var answerButtons: List<AppCompatButton>
    private val handler = Handler(Looper.getMainLooper())

    // название ноты и сдвиг в полутонах от «До»
    private val notes = listOf(
        R.string.note_do to 0,
        R.string.note_re to 2,
        R.string.note_mi to 4,
        R.string.note_fa to 5,
        R.string.note_sol to 7,
        R.string.note_la to 9,
        R.string.note_si to 11
    )

    private val totalRounds = 10
    private var answered = 0
    private var score = 0
    private var correctNote = 0
    private var optionNotes: List<Int> = emptyList()
    private var canAnswer = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrainerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.header.tvHeaderTitle.setText(R.string.menu_trainer)
        binding.header.btnBack.setOnClickListener { finish() }

        answerButtons = listOf(
            binding.btnAnswer1, binding.btnAnswer2,
            binding.btnAnswer3, binding.btnAnswer4
        )
        for (i in answerButtons.indices) {
            answerButtons[i].setOnClickListener { onAnswer(i) }
        }

        binding.btnPlay.setOnClickListener { playCurrentNote() }
        binding.btnAgain.setOnClickListener { restartGame() }

        updateScore()
        applyTheme()
        // начинаем игру, когда звук загрузился
        player = NotePlayer(this, AppPrefs.getSoundRes(this)) {
            runOnUiThread { startRound() }
        }
    }

    private fun startRound() {
        if (answered == totalRounds) {
            finishGame()
            return
        }
        correctNote = Random.nextInt(notes.size)

        // 3 неправильных варианта + правильный, в случайном порядке
        val wrong = notes.indices.filter { it != correctNote }.shuffled().take(3)
        optionNotes = (wrong + correctNote).shuffled()

        for (i in answerButtons.indices) {
            answerButtons[i].setText(notes[optionNotes[i]].first)
            answerButtons[i].setBackgroundResource(R.drawable.bg_answer)
        }
        canAnswer = true
        playCurrentNote()
    }

    private fun playCurrentNote() {
        player.play(notes[correctNote].second)
    }

    private fun onAnswer(buttonIndex: Int) {
        if (!canAnswer) return
        canAnswer = false
        answered++

        if (optionNotes[buttonIndex] == correctNote) {
            score++
            answerButtons[buttonIndex].setBackgroundResource(R.drawable.bg_answer_correct)
        } else {
            answerButtons[buttonIndex].setBackgroundResource(R.drawable.bg_answer_wrong)
            val correctButton = optionNotes.indexOf(correctNote)
            answerButtons[correctButton].setBackgroundResource(R.drawable.bg_answer_correct)
        }
        updateScore()
        handler.postDelayed({ startRound() }, 1200)
    }

    private fun updateScore() {
        binding.tvScore.text = getString(R.string.trainer_score, score, answered)
    }

    private fun finishGame() {
        saveResult()
        binding.tvQuestion.text = getString(R.string.trainer_finish, score, totalRounds)
        binding.btnPlay.isVisible = false
        binding.answersContainer.isVisible = false
        binding.btnAgain.isVisible = true
    }

    private fun restartGame() {
        score = 0
        answered = 0
        binding.tvQuestion.setText(R.string.trainer_question)
        binding.btnPlay.isVisible = true
        binding.answersContainer.isVisible = true
        binding.btnAgain.isVisible = false
        updateScore()
        startRound()
    }

    private fun applyTheme() {
        ThemeHelper.applyBars(this)
        val accent = ThemeHelper.accent(this)
        binding.tvScore.setTextColor(accent)
        binding.btnPlay.imageTintList = ColorStateList.valueOf(accent)
        (binding.btnPlay.background.mutate() as? GradientDrawable)?.apply {
            setColor(ThemeHelper.light(this@TrainerActivity))
            setStroke(
                ThemeHelper.dp(this@TrainerActivity, 2),
                ThemeHelper.primary(this@TrainerActivity)
            )
        }
        ThemeHelper.styleFilled(binding.btnAgain)
    }

    private fun saveResult() {
        val repo = GameRepository(AppDatabase.get(this).gameResultDao())
        val result = GameResult(
            date = System.currentTimeMillis(),
            score = score,
            total = totalRounds,
            timbre = AppPrefs.getTimbre(this)
        )
        lifecycleScope.launch { repo.add(result) }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        player.release()
    }
}
