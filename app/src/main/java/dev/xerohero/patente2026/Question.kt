package dev.xerohero.patente2026

import android.content.Context
import org.json.JSONArray

data class Question(
    val id: Int,
    val text: String,
    val answer: Boolean,
    val topic: String,
    val image: String?,
)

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
