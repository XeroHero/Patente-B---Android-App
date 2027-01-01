package dev.xerohero.patente2026

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class QuizActivity : AppCompatActivity() {
    private lateinit var progress: Progress
    private lateinit var session: QuizSession
    private lateinit var mode: String
    private lateinit var header: TextView
    private lateinit var topicView: TextView
    private lateinit var image: ImageView
    private lateinit var text: TextView
    private lateinit var feedback: TextView
    private lateinit var trueBtn: Button
    private lateinit var falseBtn: Button
    private lateinit var nextBtn: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)
        padForSystemBars()
        progress = Progress(this)
        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_ALL
        val topic = intent.getStringExtra(EXTRA_TOPIC)

        val deck = buildDeck(QuestionBank.load(this), mode, topic, progress.wrongIds,
            attemptedIds = progress.attemptedIds)
        session = QuizSession(deck, mode)

        header = findViewById(R.id.header)
        topicView = findViewById(R.id.topic)
        image = findViewById(R.id.image)
        text = findViewById(R.id.question)
        feedback = findViewById(R.id.feedback)
        trueBtn = findViewById(R.id.btn_true)
        falseBtn = findViewById(R.id.btn_false)
        nextBtn = findViewById(R.id.btn_next)

        trueBtn.setOnClickListener { answer(true) }
        falseBtn.setOnClickListener { answer(false) }
        nextBtn.setOnClickListener { session.next(); show() }
        findViewById<Button>(R.id.btn_quit).setOnClickListener { finishQuiz() }

        if (deck.isEmpty()) finish() else show()
    }

    private fun show() {
        if (session.isFinished) return finishQuiz()
        val q = session.current
        updateHeader()
        topicView.text = q.topic
        text.text = q.text
        feedback.visibility = View.GONE
        findViewById<TextView>(R.id.explanation).visibility = View.GONE
        nextBtn.visibility = View.GONE
        trueBtn.isEnabled = true
        falseBtn.isEnabled = true
        resetColors()

        if (q.image != null) {
            assets.open(q.image).use { image.setImageBitmap(BitmapFactory.decodeStream(it)) }
            image.visibility = View.VISIBLE
        } else {
            image.visibility = View.GONE
        }
    }

    private fun updateHeader() {
        header.text = getString(R.string.quiz_header, session.index + 1, "/${session.total}", session.errors)
    }

    private fun answer(given: Boolean) {
        val q = session.current
        val ok = session.answer(given) ?: return
        progress.record(q.id, ok)

        trueBtn.isEnabled = false
        falseBtn.isEnabled = false
        tint(if (q.answer) trueBtn else falseBtn, R.color.correct)
        if (!ok) tint(if (given) trueBtn else falseBtn, R.color.wrong)

        feedback.setText(if (ok) R.string.correct else R.string.wrong)
        feedback.setTextColor(ContextCompat.getColor(this, if (ok) R.color.correct else R.color.wrong))
        feedback.visibility = View.VISIBLE
        val note = if (Settings(this).showExplanations) NoteBank.load(this)[q.id] else null
        findViewById<TextView>(R.id.explanation).apply {
            text = note
            visibility = if (note == null) View.GONE else View.VISIBLE
        }
        updateHeader()
        nextBtn.visibility = View.VISIBLE
        nextBtn.setText(if (session.isLast) R.string.finish else R.string.next)
    }

    private fun tint(b: Button, color: Int) {
        b.backgroundTintList = ContextCompat.getColorStateList(this, color)
        b.setTextColor(ContextCompat.getColor(this, android.R.color.white))
    }

    private fun resetColors() {
        for (b in listOf(trueBtn, falseBtn)) {
            b.backgroundTintList = ContextCompat.getColorStateList(this, R.color.primary)
            b.setTextColor(ContextCompat.getColor(this, R.color.on_primary))
        }
    }

    private fun finishQuiz() {
        val done = session.doneCount
        if (done == 0) return finish()
        val msg = if (session.isExam && done < EXAM_SIZE) {
            getString(R.string.exam_interrupted, done, EXAM_SIZE, session.errors)
        } else if (session.isExam) {
            getString(
                if (session.passed) R.string.exam_passed else R.string.exam_failed,
                session.errors, MAX_ERRORS
            )
        } else {
            getString(R.string.result_plain, session.correctCount, done)
        }
        startActivity(MessageActivity.result(this, msg))
        finish()
    }

    companion object {
        const val EXTRA_MODE = "mode"
        const val EXTRA_TOPIC = "topic"
        const val MODE_EXAM = "exam"
        const val MODE_ALL = "all"
        const val MODE_TOPIC = "topic"
        const val MODE_WRONG = "wrong"
        const val MODE_UNSEEN = "unseen"
        const val MODE_SEEN = "seen"
        const val EXAM_SIZE = 30
        const val MAX_ERRORS = 3
    }
}
