package dev.xerohero.patente2026

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var progress: Progress
    private lateinit var stats: TextView
    private lateinit var wrongButton: Button
    private var questions: List<Question> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        progress = Progress(this)
        stats = findViewById(R.id.stats)
        wrongButton = findViewById(R.id.btn_wrong)

        val buttons = listOf(R.id.btn_exam, R.id.btn_topic, R.id.btn_all, R.id.btn_wrong)
        buttons.forEach { findViewById<Button>(it).isEnabled = false }

        findViewById<Button>(R.id.btn_exam).setOnClickListener { start(QuizActivity.MODE_EXAM) }
        findViewById<Button>(R.id.btn_all).setOnClickListener { start(QuizActivity.MODE_ALL) }
        wrongButton.setOnClickListener { start(QuizActivity.MODE_WRONG) }
        findViewById<Button>(R.id.btn_topic).setOnClickListener { pickTopic() }
        findViewById<Button>(R.id.btn_reset).setOnClickListener {
            AlertDialog.Builder(this)
                .setMessage(R.string.reset_confirm)
                .setPositiveButton(android.R.string.ok) { _, _ -> progress.reset(); refresh() }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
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
    }

    private fun start(mode: String, topic: String? = null) {
        startActivity(
            Intent(this, QuizActivity::class.java)
                .putExtra(QuizActivity.EXTRA_MODE, mode)
                .putExtra(QuizActivity.EXTRA_TOPIC, topic)
        )
    }

    private fun pickTopic() {
        val topics = questions.groupingBy { it.topic }.eachCount().entries.sortedBy { it.key }
        val labels = topics.map { "${it.key} (${it.value})" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.mode_topic)
            .setItems(labels) { _, i -> start(QuizActivity.MODE_TOPIC, topics[i].key) }
            .show()
    }
}
