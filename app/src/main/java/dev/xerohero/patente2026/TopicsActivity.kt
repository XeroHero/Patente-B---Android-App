package dev.xerohero.patente2026

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Topic list shared by "Per argomento" (starts a quiz) and "Appunti" (opens the notes). */
class TopicsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topics)
        padForSystemBars()

        val topics = QuestionBank.load(this).groupingBy { it.topic }.eachCount().toSortedMap().toList()
        val forNotes = intent.getBooleanExtra(EXTRA_NOTES, false)
        findViewById<TextView>(R.id.title).setText(if (forNotes) R.string.notes else R.string.mode_topic)

        val list = findViewById<ListView>(R.id.topic_list)
        list.adapter = object : ArrayAdapter<Pair<String, Int>>(
            this, android.R.layout.simple_list_item_2, android.R.id.text1, topics
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = super.getView(position, convertView, parent)
                val (topic, count) = topics[position]
                row.findViewById<TextView>(android.R.id.text1).text = topic
                row.findViewById<TextView>(android.R.id.text2).text = getString(R.string.question_count, count)
                return row
            }
        }
        list.setOnItemClickListener { _, _, position, _ ->
            val topic = topics[position].first
            startActivity(
                if (forNotes) {
                    Intent(this, NotesActivity::class.java).putExtra(NotesActivity.EXTRA_TOPIC, topic)
                } else {
                    Intent(this, QuizActivity::class.java)
                        .putExtra(QuizActivity.EXTRA_MODE, QuizActivity.MODE_TOPIC)
                        .putExtra(QuizActivity.EXTRA_TOPIC, topic)
                }
            )
        }
    }

    companion object {
        const val EXTRA_NOTES = "notes"
    }
}