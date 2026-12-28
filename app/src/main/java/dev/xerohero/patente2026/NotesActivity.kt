package dev.xerohero.patente2026

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Study notes: every question of a topic with its answer and explanation. */
class NotesActivity : AppCompatActivity() {
    private var showExplanations = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notes)
        padForSystemBars()

        val topic = intent.getStringExtra(EXTRA_TOPIC).orEmpty()
        findViewById<TextView>(R.id.title).text = topic
        showExplanations = Settings(this).showExplanations
        val questions = QuestionBank.load(this).filter { it.topic == topic }
        findViewById<ListView>(R.id.notes).adapter = NotesAdapter(questions, NoteBank.load(this))
    }

    private inner class NotesAdapter(
        questions: List<Question>,
        private val notes: Map<Int, String>,
    ) : ArrayAdapter<Question>(this, R.layout.item_note, questions) {
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val row = convertView ?: layoutInflater.inflate(R.layout.item_note, parent, false)
            val q = getItem(position)!!
            val image = row.findViewById<ImageView>(R.id.note_image)
            if (q.image != null) {
                assets.open(q.image).use { image.setImageBitmap(BitmapFactory.decodeStream(it)) }
                image.visibility = View.VISIBLE
            } else {
                image.visibility = View.GONE
            }
            row.findViewById<TextView>(R.id.note_question).text = q.text
            row.findViewById<TextView>(R.id.note_answer).setText(if (q.answer) R.string.vero else R.string.falso)
            val explanation = row.findViewById<TextView>(R.id.note_text)
            explanation.text = notes[q.id] ?: getString(R.string.no_note)
            explanation.visibility = if (showExplanations) View.VISIBLE else View.GONE
            return row
        }
    }

    companion object {
        const val EXTRA_TOPIC = "topic"
    }
}
