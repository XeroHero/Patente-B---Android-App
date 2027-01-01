package dev.xerohero.patente2026

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizSessionTest {
    private fun deck(n: Int) = (1..n).map { Question(it, "q$it", answer = true, topic = "t", image = null) }

    @Test
    fun answerCountsAtOnce() {
        val s = QuizSession(deck(3), QuizActivity.MODE_ALL)
        assertEquals(0, s.doneCount)
        assertEquals(true, s.answer(true))
        assertEquals(1, s.doneCount)
        assertEquals(1, s.correctCount)
    }

    @Test
    fun secondAnswerToTheSameQuestionIsIgnored() {
        val s = QuizSession(deck(3), QuizActivity.MODE_ALL)
        assertEquals(false, s.answer(false))
        assertNull(s.answer(true))
        assertEquals(1, s.errors)
    }

    @Test
    fun finishesAfterTheLastQuestion() {
        val s = QuizSession(deck(2), QuizActivity.MODE_ALL)
        s.answer(true); s.next()
        assertTrue(s.isLast)
        s.answer(false); s.next()
        assertTrue(s.isFinished)
        assertNull(s.answer(true))
        assertEquals(2, s.doneCount)
        assertEquals(1, s.correctCount)
    }

    @Test
    fun examPassesWithAtMostMaxErrors() {
        val s = QuizSession(deck(QuizActivity.EXAM_SIZE), QuizActivity.MODE_EXAM)
        repeat(QuizActivity.EXAM_SIZE) { i ->
            s.answer(i >= QuizActivity.MAX_ERRORS)
            if (i < QuizActivity.EXAM_SIZE - 1) s.next()
        }
        assertTrue(s.passed)
    }

    @Test
    fun examFailsWithOneErrorTooMany() {
        val s = QuizSession(deck(QuizActivity.EXAM_SIZE), QuizActivity.MODE_EXAM)
        repeat(QuizActivity.EXAM_SIZE) { i ->
            s.answer(i > QuizActivity.MAX_ERRORS)
            if (i < QuizActivity.EXAM_SIZE - 1) s.next()
        }
        assertFalse(s.passed)
    }

    @Test
    fun interruptedExamDoesNotPass() {
        val s = QuizSession(deck(QuizActivity.EXAM_SIZE), QuizActivity.MODE_EXAM)
        s.answer(true)
        assertFalse(s.passed)
        assertEquals(QuizActivity.EXAM_SIZE, s.total)
    }
}
