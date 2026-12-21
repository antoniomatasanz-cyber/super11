package com.example.super11.data

import org.json.JSONArray
import org.json.JSONObject

data class CombinationsState(
    val saved: List<SavedCombination>,
    val verifier: List<SavedCombination>
)

object CombinationsStateCodec {
    fun encodeCombinations(combinations: List<SavedCombination>): String {
        val array = JSONArray()
        combinations.forEach { combination ->
            array.put(
                JSONObject()
                    .put("id", combination.id)
                    .put("mode", combination.mode.name)
                    .put("stake", combination.stake)
                    .put("numbers", JSONArray(combination.numbers))
                    .put("createdAt", combination.createdAtMillis)
            )
        }
        return array.toString()
    }

    fun decodeCombinations(json: String): List<SavedCombination> {
        val array = JSONArray(json)
        return buildList {
            for (index in 0 until array.length()) {
                runCatching {
                    val item = array.getJSONObject(index)
                    SavedCombination(
                        id = item.getString("id"),
                        mode = GenerationMode.valueOf(item.getString("mode")),
                        stake = item.getInt("stake"),
                        numbers = item.getJSONArray("numbers").toIntList(),
                        createdAtMillis = item.getLong("createdAt")
                    )
                }.getOrNull()?.let(::add)
            }
        }
    }

    fun encodeState(state: CombinationsState): String =
        JSONObject()
            .put("saved", JSONArray(encodeCombinations(state.saved)))
            .put("verifier", JSONArray(encodeCombinations(state.verifier)))
            .toString()

    fun decodeState(json: String): CombinationsState {
        val root = JSONObject(json)
        return CombinationsState(
            saved = decodeCombinations(root.getJSONArray("saved").toString()),
            verifier = decodeCombinations(root.getJSONArray("verifier").toString())
        )
    }

    private fun JSONArray.toIntList(): List<Int> = buildList {
        for (index in 0 until length()) {
            optInt(index, -1).takeIf { it in 1..85 }?.let(::add)
        }
    }
}
