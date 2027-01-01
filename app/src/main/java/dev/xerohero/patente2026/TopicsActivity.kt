package dev.xerohero.patente2026

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Topic list shared by "Per argomento", "Domande mai fatte", "Domande già fatte" and "Ripassa errori" (start a quiz) and "Appunti" (opens the notes). */
class TopicsActivity : AppCompatActivity() {
    private val forNotes by lazy { intent.getBooleanExtra(EXTRA_NOTES, false) }
    private val forUnseen by lazy { intent.getBooleanExtra(EXTRA_UNSEEN, false) }
    private val forSeen by lazy { intent.getBooleanExtra(EXTRA_SEEN, false) }
    private val forWrong by lazy { intent.getBooleanExtra(EXTRA_WRONG, false) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topics)
        padForSystemBars()
        findViewById<TextView>(R.id.title).text = when {
            forWrong -> getString(R.string.review_title)
            forUnseen -> getString(R.string.unseen_title)
            forSeen -> getString(R.string.seen_title)
            forNotes -> getString(R.string.notes)
            else -> getString(R.string.mode_topic)
        }
    }

    // Filled here, not in onCreate, so the mistake and unanswered counts are current after returning from a quiz.
    override fun onResume() {
        super.onResume()
        var questions = QuestionBank.load(this)
        if (forWrong) {
            val wrong = Progress(this).wrongIds
            questions = questions.filter { it.id in wrong }
        } else if (forUnseen) {
            val attempted = Progress(this).attemptedIds
            questions = questions.filter { it.id !in attempted }
        } else if (forSeen) {
            val attempted = Progress(this).attemptedIds
            questions = questions.filter { it.id in attempted }
        }
        // A null topic is the "all topics" row, offered for mistakes, unanswered and answered questions.
        val topics: List<Pair<String?, Int>> =
            (if (forWrong || forUnseen || forSeen) listOf(null to questions.size) else emptyList()) +
                questions.groupingBy { it.topic }.eachCount().toSortedMap().toList()

        val list = findViewById<ListView>(R.id.topic_list)
        val position = list.onSaveInstanceState()
        list.adapter = object : ArrayAdapter<Pair<String?, Int>>(
            this, android.R.layout.simple_list_item_2, android.R.id.text1, topics
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = super.getView(position, convertView, parent)
                val (topic, count) = topics[position]
                row.findViewById<TextView>(android.R.id.text1).text = topic ?: getString(R.string.all_topics)
                row.findViewById<TextView>(android.R.id.text2).text =
                    resources.getQuantityString(R.plurals.question_count, count, count)
                return row
            }
        }
        position?.let(list::onRestoreInstanceState)
        list.setOnItemClickListener { _, _, index, _ ->
            val topic = topics[index].first
            startActivity(
                if (forNotes) {
                    Intent(this, NotesActivity::class.java).putExtra(NotesActivity.EXTRA_TOPIC, topic)
                } else {
                    Intent(this, QuizActivity::class.java)
                        .putExtra(
                            QuizActivity.EXTRA_MODE,
                            when {
                                forWrong -> QuizActivity.MODE_WRONG
                                forUnseen -> QuizActivity.MODE_UNSEEN
                                forSeen -> QuizActivity.MODE_SEEN
                                else -> QuizActivity.MODE_TOPIC
                            }
                        )
                        .putExtra(QuizActivity.EXTRA_TOPIC, topic)
                }
            )
        }
    }

    companion object {
        const val EXTRA_NOTES = "notes"
        const val EXTRA_WRONG = "wrong"
        const val EXTRA_UNSEEN = "unseen"
        const val EXTRA_SEEN = "seen"
    }
}
