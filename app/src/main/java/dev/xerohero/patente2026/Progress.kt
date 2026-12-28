package dev.xerohero.patente2026

import android.content.Context
import android.content.SharedPreferences


class Progress(private val prefs: SharedPreferences) {
    constructor(context: Context) : this(context.getSharedPreferences("progress", Context.MODE_PRIVATE))

    val answered: Int get() = prefs.getInt("answered", 0)
    val correct: Int get() = prefs.getInt("correct", 0)
    val wrongIds: Set<Int> get() = prefs.getStringSet("wrong", emptySet())!!.map { it.toInt() }.toSet()

    fun record(id: Int, isCorrect: Boolean) {
        val wrong = prefs.getStringSet("wrong", emptySet())!!.toMutableSet()
        // A question missed once stays in the review list, even after later correct answers.
        if (!isCorrect) wrong.add(id.toString())
        prefs.edit()
            .putInt("answered", answered + 1)
            .putInt("correct", correct + if (isCorrect) 1 else 0)
            .putStringSet("wrong", wrong)
            .apply()
        CloudSync.record(id, isCorrect)
    }

    fun reset() {
        prefs.edit().remove("answered").remove("correct").remove("wrong").apply()
        CloudSync.reset()
    }

    /** Overwrites the local copy with the cloud one. */
    fun replace(answered: Int, correct: Int, wrongIds: Set<Int>) =
        prefs.edit()
            .putInt("answered", answered)
            .putInt("correct", correct)
            .putStringSet("wrong", wrongIds.map { it.toString() }.toSet())
            .apply()
}
