package com.example.super11

import com.example.super11.data.CombinationsState
import com.example.super11.data.CombinationsStateCodec
import com.example.super11.data.GenerationMode
import com.example.super11.data.SavedCombination
import org.junit.Assert.assertEquals
import org.junit.Test

class CombinationsStateTest {
    @Test
    fun stateCodec_roundTripsSavedAndVerifier() {
        val saved = SavedCombination(
            id = "saved-1",
            mode = GenerationMode.RANDOM,
            stake = 2,
            numbers = listOf(1, 2, 3, 4, 5),
            createdAtMillis = 123L
        )
        val verifier = SavedCombination(
            id = "verifier-1",
            mode = GenerationMode.HOT,
            stake = 1,
            numbers = listOf(6, 7, 8, 9, 10),
            createdAtMillis = 456L
        )
        val state = CombinationsState(saved = listOf(saved), verifier = listOf(verifier))

        val decoded = CombinationsStateCodec.decodeState(CombinationsStateCodec.encodeState(state))

        assertEquals(state, decoded)
    }
}
