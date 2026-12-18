package com.example.super11

import com.example.super11.data.DrawResult
import com.example.super11.data.calculatePossiblePrize
import com.example.super11.data.checkCombinationAgainstDraws
import org.junit.Assert.assertEquals
import org.junit.Test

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
}
