package com.example.super11.data

import java.util.Calendar
import java.util.TimeZone

enum class GenerationMode(val title: String, val hint: String) {
    RANDOM("Aleatorio", "Cualquier número del 1 al 85"),
    HOT("Calientes", "Más repetidos en el historial"),
    COLD("Frías", "Menos repetidos en el historial"),
    MIXED("Mixto", "Combina calientes y frías"),
    MANUAL("Rellenar", "Elige o cambia tus números")
}

data class DrawResult(
    val id: String,
    val dateLabel: String,
    val drawNumber: Int,
    val numbers: List<Int>
)

data class SavedCombination(
    val id: String,
    val mode: GenerationMode,
    val stake: Int,
    val numbers: List<Int>,
    val createdAtMillis: Long
)

data class NumberStatistics(
    val counts: Map<Int, Int>,
    val hottest: List<Int>,
    val coldest: List<Int>,
    val totalDraws: Int,
    val medium: List<Int> = emptyList(),
    val missedDraws: Map<Int, Int> = emptyMap()
)

data class CheckResult(
    val draw: DrawResult,
    val matchedNumbers: List<Int>,
    val matchCount: Int,
    val possiblePrize: Long
)

private val prizeMultipliersByCombination = mapOf(
    11 to listOf(2, 0, 0, 0, 1, 2, 5, 20, 100, 1_000, 50_000, 1_000_000),
    10 to listOf(2, 0, 0, 0, 1, 2, 10, 50, 500, 5_000, 300_000, 0),
    9 to listOf(2, 0, 0, 0, 1, 3, 10, 100, 3_000, 60_000, 0, 0),
    8 to listOf(1, 0, 0, 0, 2, 10, 25, 400, 10_000, 0, 0, 0),
    7 to listOf(1, 0, 0, 0, 5, 15, 100, 3_000, 0, 0, 0, 0),
    6 to listOf(1, 0, 0, 1, 5, 25, 500, 0, 0, 0, 0, 0),
    5 to listOf(1, 0, 0, 2, 10, 225, 0, 0, 0, 0, 0, 0)
)

fun calculatePossiblePrize(numbersPlayed: Int, matchCount: Int, stake: Int): Long {
    val multipliers = prizeMultipliersByCombination[numbersPlayed] ?: return 0L
    if (matchCount !in multipliers.indices) return 0L
    return multipliers[matchCount].toLong() * stake.coerceAtLeast(0)
}

fun checkCombinationAgainstDraws(
    combinationNumbers: List<Int>,
    draws: List<DrawResult>,
    stake: Int = 1
): List<CheckResult> {
    val combinationSet = combinationNumbers.toSet()
    return draws.map { draw ->
        val drawSet = draw.numbers.toSet()
        val matched = combinationSet.intersect(drawSet).sorted()
        val matchCount = matched.size
        CheckResult(
            draw = draw,
            matchedNumbers = matched,
            matchCount = matchCount,
            possiblePrize = calculatePossiblePrize(combinationNumbers.size, matchCount, stake)
        )
    }.sortedByDescending { it.matchCount }
}

fun drawsFromSavedDate(draws: List<DrawResult>, savedAtMillis: Long): List<DrawResult> =
    draws.filter { draw ->
        drawTimestampMillis(draw)?.let { it >= savedAtMillis } == true
    }

fun drawsAfterSavedDate(draws: List<DrawResult>, savedAtMillis: Long): List<DrawResult> =
    draws.filter { draw ->
        drawTimestampMillis(draw)?.let { it > savedAtMillis } == true
    }

private fun drawTimestampMillis(draw: DrawResult): Long? {
    val dateParts = draw.id.substringBeforeLast("-").split("-")
    if (dateParts.size != 3) return null

    val year = dateParts[0].toIntOrNull() ?: return null
    val month = dateParts[1].toIntOrNull() ?: return null
    val day = dateParts[2].toIntOrNull() ?: return null
    val (hour, minute) = when (draw.drawNumber) {
        1 -> 10 to 0
        2 -> 12 to 0
        3 -> 14 to 0
        4 -> 17 to 0
        5 -> 21 to 15
        else -> return null
    }

    val calendar = Calendar.getInstance(TimeZone.getTimeZone("Europe/Madrid")).apply {
        clear()
        set(year, month - 1, day, hour, minute, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return calendar.timeInMillis
}

fun visibleVerifierCombinations(
    saved: List<SavedCombination>,
    hiddenIds: Set<String>
): List<SavedCombination> = saved.filter { it.id !in hiddenIds }

fun calculateStatistics(draws: List<DrawResult>): NumberStatistics {
    val counts = (1..85).associateWith { number ->
        draws.sumOf { draw -> draw.numbers.count { it == number } }
    }
    val missedDraws = (1..85).associateWith { number ->
        draws.count { draw -> number !in draw.numbers }
    }
    val hot = (1..85)
        .sortedWith(compareByDescending<Int> { counts[it] ?: 0 }.thenBy { it })
        .take(25)
    val hotSet = hot.toSet()
    val cold = (1..85)
        .sortedWith(compareBy<Int> { counts[it] ?: 0 }.thenByDescending { it })
        .filter { it !in hotSet }
        .take(25)
    val coldSet = cold.toSet()
    val medium = (1..85)
        .filter { it !in hotSet && it !in coldSet }
        .sortedWith(compareByDescending<Int> { counts[it] ?: 0 }.thenBy { it })
    return NumberStatistics(
        counts = counts,
        hottest = hot,
        coldest = cold,
        totalDraws = draws.size,
        medium = medium,
        missedDraws = missedDraws
    )
}

fun generateNumbers(
    mode: GenerationMode,
    count: Int,
    statistics: NumberStatistics
): List<Int> {
    val pool = when (mode) {
        GenerationMode.RANDOM -> (1..85).toList()
        GenerationMode.HOT -> if (statistics.totalDraws == 0) (1..85).toList() else statistics.hottest
        GenerationMode.COLD -> if (statistics.totalDraws == 0) (1..85).toList() else statistics.coldest
        GenerationMode.MIXED -> if (statistics.totalDraws == 0) {
            (1..85).toList()
        } else {
            (statistics.hottest.take(13) + statistics.coldest.take(12)).distinct()
        }
        GenerationMode.MANUAL -> emptyList()
    }
    return pool.shuffled().take(count.coerceIn(5, 11)).sorted()
}
