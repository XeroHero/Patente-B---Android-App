package dev.xerohero.patente2026

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** In-memory SharedPreferences, so Progress runs on the JVM without a device. */
private class FakePrefs : SharedPreferences {
    val values = mutableMapOf<String, Any?>()

    override fun getAll(): Map<String, *> = values
    override fun getString(key: String, defValue: String?) = values[key] as String? ?: defValue
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defValues: Set<String>?) = (values[key] as Set<String>?) ?: defValues
    override fun getInt(key: String, defValue: Int) = values[key] as Int? ?: defValue
    override fun getLong(key: String, defValue: Long) = values[key] as Long? ?: defValue
    override fun getFloat(key: String, defValue: Float) = values[key] as Float? ?: defValue
    override fun getBoolean(key: String, defValue: Boolean) = values[key] as Boolean? ?: defValue
    override fun contains(key: String) = key in values
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) {}
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener) {}

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private val changes = mutableMapOf<String, Any?>()
        private val removed = mutableSetOf<String>()
        private var clear = false
        override fun putString(key: String, value: String?) = put { changes[key] = value }
        override fun putStringSet(key: String, values: Set<String>?) = put { changes[key] = values?.toSet() }
        override fun putInt(key: String, value: Int) = put { changes[key] = value }
        override fun putLong(key: String, value: Long) = put { changes[key] = value }
        override fun putFloat(key: String, value: Float) = put { changes[key] = value }
        override fun putBoolean(key: String, value: Boolean) = put { changes[key] = value }
        override fun remove(key: String) = put { removed += key }
        override fun clear() = put { clear = true }
        override fun commit(): Boolean {
            if (clear) values.clear()
            removed.forEach { values.remove(it) }
            values.putAll(changes)
            return true
        }
        override fun apply() { commit() }
        private inline fun put(change: () -> Unit): SharedPreferences.Editor { change(); return this }
    }
}

class ProgressTest {
    private val progress = Progress(FakePrefs())

    @Test
    fun answerIsAttemptedAtOnce() {
        progress.record(5, isCorrect = true)
        assertEquals(setOf(5), progress.attemptedIds)
        assertEquals(1, progress.answered)
        assertEquals(1, progress.correct)
    }

    @Test
    fun answeredQuestionLeavesUnseenAndJoinsSeen() {
        val bank = (1..3).map { Question(it, "q", true, "t", null) }
        progress.record(2, isCorrect = false)
        val seen = buildDeck(bank, QuizActivity.MODE_SEEN, attemptedIds = progress.attemptedIds).map { it.id }
        val unseen = buildDeck(bank, QuizActivity.MODE_UNSEEN, attemptedIds = progress.attemptedIds).map { it.id }
        assertEquals(listOf(2), seen)
        assertEquals(setOf(1, 3), unseen.toSet())
    }

    @Test
    fun missedQuestionStaysWrongAfterALaterCorrectAnswer() {
        progress.record(3, isCorrect = false)
        progress.record(3, isCorrect = true)
        assertEquals(setOf(3), progress.wrongIds)
        assertEquals(2, progress.answered)
        assertEquals(1, progress.correct)
    }

    @Test
    fun resetClearsEverything() {
        progress.record(1, isCorrect = false)
        progress.reset()
        assertEquals(0, progress.answered)
        assertTrue(progress.wrongIds.isEmpty())
        assertTrue(progress.attemptedIds.isEmpty())
    }

    @Test
    fun replaceWithoutAttemptedKeepsTheLocalList() {
        progress.record(1, isCorrect = true)
        progress.replace(answered = 10, correct = 8, wrongIds = setOf(4))
        assertEquals(10, progress.answered)
        assertEquals(setOf(1, 4), progress.attemptedIds)
    }

    @Test
    fun wrongQuestionCountsAsAttemptedEvenWithoutAnAttemptedList() {
        progress.replace(answered = 1, correct = 0, wrongIds = setOf(9), attempted = emptySet())
        assertEquals(setOf(9), progress.attemptedIds)
    }
}
