package dev.xerohero.patente2026

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BuildDeckTest {
    private val all = (1..10).map { id ->
        Question(id, "Domanda $id", answer = id % 2 == 0, topic = if (id <= 5) "Segnali" else "Precedenze", image = null)
    }
    private val attempted = setOf(1, 2, 6)

    private fun ids(mode: String, topic: String? = null, wrong: Set<Int> = emptySet()) =
        buildDeck(all, mode, topic, wrong, Random(1), attempted).map { it.id }.toSet()

    @Test
    fun seenHoldsOnlyAnsweredQuestions() {
        assertEquals(setOf(1, 2, 6), ids(QuizActivity.MODE_SEEN))
    }

    @Test
    fun seenFiltersByTopic() {
        assertEquals(setOf(1, 2), ids(QuizActivity.MODE_SEEN, "Segnali"))
        assertEquals(setOf(6), ids(QuizActivity.MODE_SEEN, "Precedenze"))
    }

    @Test
    fun seenAndUnseenSplitTheBank() {
        val seen = ids(QuizActivity.MODE_SEEN)
        val unseen = ids(QuizActivity.MODE_UNSEEN)
        assertTrue(seen.intersect(unseen).isEmpty())
        assertEquals(all.map { it.id }.toSet(), seen + unseen)
    }

    @Test
    fun seenIsEmptyBeforeAnyAnswer() {
        assertTrue(buildDeck(all, QuizActivity.MODE_SEEN, attemptedIds = emptySet()).isEmpty())
    }

    @Test
    fun unseenFiltersByTopic() {
        assertEquals(setOf(3, 4, 5), ids(QuizActivity.MODE_UNSEEN, "Segnali"))
    }

    @Test
    fun wrongFiltersByTopic() {
        assertEquals(setOf(2, 7), ids(QuizActivity.MODE_WRONG, wrong = setOf(2, 7)))
        assertEquals(setOf(7), ids(QuizActivity.MODE_WRONG, "Precedenze", wrong = setOf(2, 7)))
    }

    @Test
    fun topicHoldsTheWholeTopic() {
        assertEquals(setOf(6, 7, 8, 9, 10), ids(QuizActivity.MODE_TOPIC, "Precedenze"))
    }

    @Test
    fun examTakesAtMostExamSizeDistinctQuestions() {
        val big = (1..100).map { Question(it, "q", true, "t", null) }
        val deck = buildDeck(big, QuizActivity.MODE_EXAM, random = Random(1))
        assertEquals(QuizActivity.EXAM_SIZE, deck.size)
        assertEquals(QuizActivity.EXAM_SIZE, deck.map { it.id }.toSet().size)
    }

    @Test
    fun allHoldsEveryQuestion() {
        assertEquals(all.map { it.id }.toSet(), ids(QuizActivity.MODE_ALL))
    }
}
