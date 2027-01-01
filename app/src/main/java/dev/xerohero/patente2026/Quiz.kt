package dev.xerohero.patente2026

import kotlin.random.Random

fun buildDeck(
    all: List<Question>,
    mode: String,
    topic: String? = null,
    wrongIds: Set<Int> = emptySet(),
    random: Random = Random.Default,
    attemptedIds: Set<Int> = emptySet(),
): List<Question> = when (mode) {
    QuizActivity.MODE_EXAM -> all.shuffled(random).take(QuizActivity.EXAM_SIZE)
    QuizActivity.MODE_TOPIC -> all.filter { it.topic == topic }.shuffled(random)
    QuizActivity.MODE_WRONG -> all.filter { it.id in wrongIds && (topic == null || it.topic == topic) }.shuffled(random)
    QuizActivity.MODE_UNSEEN -> all.filter { it.id !in attemptedIds && (topic == null || it.topic == topic) }.shuffled(random)
    QuizActivity.MODE_SEEN -> all.filter { it.id in attemptedIds && (topic == null || it.topic == topic) }.shuffled(random)
    else -> all.shuffled(random)
}


class QuizSession(val deck: List<Question>, private val mode: String) {
    var index = 0
        private set
    var errors = 0
        private set
    var answered = false
        private set

    val current: Question get() = deck[index]
    val isExam: Boolean get() = mode == QuizActivity.MODE_EXAM
    val total: Int get() = if (isExam) QuizActivity.EXAM_SIZE else deck.size
    val isLast: Boolean get() = index == deck.size - 1
    val isFinished: Boolean get() = index >= deck.size


    val doneCount: Int get() = if (answered) index + 1 else index
    val correctCount: Int get() = doneCount - errors
    val passed: Boolean get() = errors <= QuizActivity.MAX_ERRORS && doneCount == QuizActivity.EXAM_SIZE


    fun answer(given: Boolean): Boolean? {
        if (answered || isFinished) return null
        answered = true
        val ok = given == current.answer
        if (!ok) errors++
        return ok
    }

    fun next() {
        index++
        answered = false
    }
}
