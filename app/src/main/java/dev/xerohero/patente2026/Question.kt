package dev.xerohero.patente2026

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Question(
    val id: Int,
    val text: String,
    val answer: Boolean,
    val topic: String,
    val image: String?,
)

/** Explanations from assets/notes.json, keyed by question id. A question may have none. */
object NoteBank {
    private var cache: Map<Int, String>? = null

    @Synchronized
    fun load(context: Context): Map<Int, String> =
        cache ?: parse(context.assets.open("notes.json").bufferedReader().use { it.readText() })
            .also { cache = it }

    fun parse(json: String): Map<Int, String> {
        val o = JSONObject(json)
        return o.keys().asSequence().associate { it.toInt() to o.getString(it) }
    }
}

object QuestionBank {
    private var cache: List<Question>? = null
    @Synchronized
    fun load(context: Context): List<Question> =
        cache ?: parse(context).also { cache = it }

    private fun parse(context: Context): List<Question> {
        val json = context.assets.open("questions.json").bufferedReader().use { it.readText() }
        return parse(json)
    }

    fun parse(json: String): List<Question> {
        val arr = JSONArray(json)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            Question(
                id = o.getInt("id"),
                text = o.getString("q"),
                answer = o.getBoolean("a"),
                topic = o.getString("cat").substringBefore(';').trim(),
                image = if (o.isNull("img")) null else o.getString("img"),
            )
        }
    }
}
