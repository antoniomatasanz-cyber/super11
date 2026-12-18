package com.example.super11.data

enum class GenerationMode(val title: String, val hint: String) {
    RANDOM("Aleatorio", "Cualquier número del 1 al 85"),
    HOT("Calientes", "Más repetidos en el historial"),
    COLD("Frías", "Menos repetidos en el historial"),
    MIXED("Mixto", "Combina calientes y frías")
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
    val totalDraws: Int
)

data class CheckResult(
    val draw: DrawResult,
    val matchedNumbers: List<Int>,
    val matchCount: Int
)

fun checkCombinationAgainstDraws(
    combinationNumbers: List<Int>,
    draws: List<DrawResult>
): List<CheckResult> {
    val combinationSet = combinationNumbers.toSet()
    return draws.map { draw ->
        val drawSet = draw.numbers.toSet()
        val matched = combinationSet.intersect(drawSet).sorted()
        CheckResult(
            draw = draw,
            matchedNumbers = matched,
            matchCount = matched.size
        )
    }.sortedByDescending { it.matchCount }
}

fun calculateStatistics(draws: List<DrawResult>): NumberStatistics {
    val counts = (1..85).associateWith { number ->
        draws.sumOf { draw -> draw.numbers.count { it == number } }
    }
    val hot = (1..85)
        .sortedWith(compareByDescending<Int> { counts[it] ?: 0 }.thenBy { it })
        .take(25)
    val cold = (1..85)
        .sortedWith(compareBy<Int> { counts[it] ?: 0 }.thenByDescending { it })
        .take(25)
    return NumberStatistics(counts, hot, cold, draws.size)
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
    }
    return pool.shuffled().take(count.coerceIn(5, 11)).sorted()
}
