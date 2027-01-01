package dev.xerohero.patente2026

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var progress: Progress
    private lateinit var stats: TextView
    private lateinit var wrongButton: Button
    private lateinit var unseenButton: Button
    private lateinit var seenButton: Button
    private var questions: List<Question> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        padForSystemBars()
        progress = Progress(this)
        stats = findViewById(R.id.stats)
        wrongButton = findViewById(R.id.btn_wrong)
        unseenButton = findViewById(R.id.btn_unseen)
        seenButton = findViewById(R.id.btn_seen)

        val buttons = listOf(R.id.btn_exam, R.id.btn_topic, R.id.btn_all, R.id.btn_wrong, R.id.btn_unseen, R.id.btn_seen)
        buttons.forEach { findViewById<Button>(it).isEnabled = false }

        findViewById<Button>(R.id.btn_exam).setOnClickListener { start(QuizActivity.MODE_EXAM) }
        findViewById<Button>(R.id.btn_all).setOnClickListener { start(QuizActivity.MODE_ALL) }
        wrongButton.setOnClickListener {
            startActivity(
                Intent(this, TopicsActivity::class.java).putExtra(TopicsActivity.EXTRA_WRONG, true)
            )
        }
        unseenButton.setOnClickListener {
            startActivity(
                Intent(this, TopicsActivity::class.java).putExtra(TopicsActivity.EXTRA_UNSEEN, true)
            )
        }
        seenButton.setOnClickListener {
            startActivity(
                Intent(this, TopicsActivity::class.java).putExtra(TopicsActivity.EXTRA_SEEN, true)
            )
        }
        findViewById<Button>(R.id.btn_topic).setOnClickListener {
            startActivity(Intent(this, TopicsActivity::class.java))
        }

        findViewById<Button>(R.id.btn_notes).setOnClickListener {
            startActivity(
                Intent(this, TopicsActivity::class.java).putExtra(TopicsActivity.EXTRA_NOTES, true)
            )
        }

        findViewById<Button>(R.id.btn_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<Button>(R.id.btn_reset).setOnClickListener {
            startActivity(MessageActivity.confirmReset(this))
        }

        thread {
            val loaded = QuestionBank.load(applicationContext)
            runOnUiThread {
                questions = loaded
                buttons.forEach { findViewById<Button>(it).isEnabled = true }
                refresh()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (questions.isNotEmpty()) refresh()
    }

    private fun refresh() {
        val pct = if (progress.answered == 0) 0 else progress.correct * 100 / progress.answered
        stats.text = getString(R.string.stats, questions.size, progress.answered, pct)
        val wrong = progress.wrongIds.size
        wrongButton.text = getString(R.string.mode_wrong, wrong)
        wrongButton.isEnabled = wrong > 0
        val attempted = progress.attemptedIds
        val unseen = questions.count { it.id !in attempted }
        unseenButton.text = getString(R.string.mode_unseen, unseen)
        unseenButton.isEnabled = unseen > 0
        val seen = questions.size - unseen
        seenButton.text = getString(R.string.mode_seen, seen)
        seenButton.isEnabled = seen > 0
    }

    private fun start(mode: String) {
        startActivity(
            Intent(this, QuizActivity::class.java)
                .putExtra(QuizActivity.EXTRA_MODE, mode)
        )
    }
}
