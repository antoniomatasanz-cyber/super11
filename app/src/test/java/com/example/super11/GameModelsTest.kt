package com.example.super11

import com.example.super11.data.DrawResult
import com.example.super11.data.GenerationMode
import com.example.super11.data.SavedCombination
import com.example.super11.data.calculatePossiblePrize
import com.example.super11.data.checkCombinationAgainstDraws
import com.example.super11.data.calculateStatistics
import com.example.super11.data.drawsAfterSavedDate
import com.example.super11.data.drawsFromSavedDate
import com.example.super11.data.visibleVerifierCombinations
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class GameModelsTest {
    @Test
    fun possiblePrize_matchesOfficialTable() {
        assertEquals(1_000_000L, calculatePossiblePrize(11, 11, 1))
        assertEquals(300_000L, calculatePossiblePrize(10, 10, 1))
        assertEquals(60_000L, calculatePossiblePrize(9, 9, 1))
        assertEquals(10_000L, calculatePossiblePrize(8, 8, 1))
        assertEquals(3_000L, calculatePossiblePrize(7, 7, 1))
        assertEquals(500L, calculatePossiblePrize(6, 6, 1))
        assertEquals(225L, calculatePossiblePrize(5, 5, 1))
        assertEquals(2L, calculatePossiblePrize(5, 3, 1))
        assertEquals(1L, calculatePossiblePrize(6, 3, 1))
        assertEquals(2L, calculatePossiblePrize(11, 0, 1))
        assertEquals(1L, calculatePossiblePrize(5, 0, 1))
        assertEquals(0L, calculatePossiblePrize(11, 3, 1))
        assertEquals(0L, calculatePossiblePrize(10, 11, 1))
    }

    @Test
    fun possiblePrize_multipliesStake() {
        assertEquals(10_000_000L, calculatePossiblePrize(11, 11, 10))
        assertEquals(500L, calculatePossiblePrize(11, 8, 5))
    }

    @Test
    fun checkCombinationAgainstDraws_includesPossiblePrize() {
        val draw = DrawResult(
            id = "2026-12-18-1",
            dateLabel = "viernes 18 de diciembre",
            drawNumber = 1,
            numbers = (1..20).toList()
        )
        val results = checkCombinationAgainstDraws(
            combinationNumbers = (1..11).toList(),
            draws = listOf(draw),
            stake = 2
        )

        assertEquals(1, results.size)
        assertEquals(11, results.single().matchCount)
        assertEquals(2_000_000L, results.single().possiblePrize)
    }

    @Test
    fun drawsFromSavedDate_includesSavedDayAndLater() {
        val savedCalendar = Calendar.getInstance(TimeZone.getTimeZone("Europe/Madrid")).apply {
            set(2026, Calendar.DECEMBER, 18, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val draws = listOf(
            DrawResult("2026-12-17-1", "", 1, emptyList()),
            DrawResult("2026-12-18-1", "", 2, emptyList()),
            DrawResult("2026-12-19-1", "", 3, emptyList())
        )

        val result = drawsFromSavedDate(draws, savedCalendar.timeInMillis)

        assertEquals(listOf("2026-12-18-1", "2026-12-19-1"), result.map { it.id })
    }

    @Test
    fun drawsAfterSavedDate_excludesSavedDayAndPrevious() {
        val savedCalendar = Calendar.getInstance(TimeZone.getTimeZone("Europe/Madrid")).apply {
            set(2026, Calendar.DECEMBER, 18, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val draws = listOf(
            DrawResult("2026-12-17-1", "", 1, emptyList()),
            DrawResult("2026-12-18-1", "", 2, emptyList()),
            DrawResult("2026-12-19-1", "", 3, emptyList())
        )

        val result = drawsAfterSavedDate(draws, savedCalendar.timeInMillis)

        assertEquals(listOf("2026-12-19-1"), result.map { it.id })
    }

    @Test
    fun drawsAfterSavedDate_includesLaterDrawOnSameDay() {
        val savedCalendar = Calendar.getInstance(TimeZone.getTimeZone("Europe/Madrid")).apply {
            set(2026, Calendar.DECEMBER, 18, 11, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val draws = listOf(
            DrawResult("2026-12-18-1", "", 1, emptyList()),
            DrawResult("2026-12-18-2", "", 2, emptyList()),
            DrawResult("2026-12-18-3", "", 3, emptyList())
        )

        val result = drawsAfterSavedDate(draws, savedCalendar.timeInMillis)

        assertEquals(listOf("2026-12-18-2", "2026-12-18-3"), result.map { it.id })
    }

    @Test
    fun calculateStatistics_dividesAllNumbersIntoThreeGroups() {
        val draw = DrawResult(
            id = "2026-12-18-1",
            dateLabel = "viernes 18 de diciembre",
            drawNumber = 1,
            numbers = (1..20).toList()
        )

        val statistics = calculateStatistics(listOf(draw))
        val allNumbers = statistics.hottest + statistics.medium + statistics.coldest

        assertEquals(25, statistics.hottest.size)
        assertEquals(35, statistics.medium.size)
        assertEquals(25, statistics.coldest.size)
        assertEquals((1..85).toSet(), allNumbers.toSet())
        assertEquals(85, allNumbers.distinct().size)
        assertEquals(1, statistics.counts.getValue(1))
        assertEquals(0, statistics.counts.getValue(85))
        assertEquals(0, statistics.missedDraws.getValue(1))
        assertEquals(1, statistics.missedDraws.getValue(85))
    }

    @Test
    fun visibleVerifierCombinations_hidesOnlySelectedIds() {
        val first = SavedCombination("first", GenerationMode.RANDOM, 1, listOf(1, 2, 3, 4, 5), 1L)
        val second = SavedCombination("second", GenerationMode.HOT, 2, listOf(6, 7, 8, 9, 10), 2L)

        val visible = visibleVerifierCombinations(listOf(first, second), setOf(first.id))

        assertEquals(listOf(second), visible)
    }
}
