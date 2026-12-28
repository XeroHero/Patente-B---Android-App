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
        if (isCorrect) wrong.remove(id.toString()) else wrong.add(id.toString())
        prefs.edit()
            .putInt("answered", answered + 1)
            .putInt("correct", correct + if (isCorrect) 1 else 0)
            .putStringSet("wrong", wrong)
            .apply()
    }

    fun reset() = prefs.edit().clear().apply()
}
