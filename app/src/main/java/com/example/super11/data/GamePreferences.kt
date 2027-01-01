package com.example.super11.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class GamePreferences(context: Context) {
    private val values = context.applicationContext.getSharedPreferences(
        "super11_preferences",
        Context.MODE_PRIVATE
    )

    fun loadHistory(): List<DrawResult> {
        val array = runCatching { JSONArray(values.getString(KEY_HISTORY, "[]")) }.getOrNull()
            ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                runCatching {
                    val item = array.getJSONObject(index)
                    DrawResult(
                        id = item.getString("id"),
                        dateLabel = item.getString("date"),
                        drawNumber = item.getInt("draw"),
                        numbers = item.getJSONArray("numbers").toIntList()
                    )
                }.getOrNull()?.let(::add)
            }
        }
    }

    fun saveHistory(draws: List<DrawResult>) {
        val array = JSONArray()
        draws.forEach { draw ->
            array.put(
                JSONObject()
                    .put("id", draw.id)
                    .put("date", draw.dateLabel)
                    .put("draw", draw.drawNumber)
                    .put("numbers", JSONArray(draw.numbers))
            )
        }
        values.edit()
            .putString(KEY_HISTORY, array.toString())
            .apply()
    }

    fun loadSavedCombinations(): List<SavedCombination> = readCombinations(KEY_SAVED)

    fun loadVerifierCombinations(): List<SavedCombination> =
        if (values.contains(KEY_VERIFIER)) readCombinations(KEY_VERIFIER) else loadSavedCombinations()

    fun loadSecureCombinationsBlob(): String? = values.getString(KEY_SECURE_COMBINATIONS, null)

    fun saveSecureCombinationsBlob(blob: String) {
        values.edit().putString(KEY_SECURE_COMBINATIONS, blob).apply()
    }

    fun loadHiddenVerifierIds(): Set<String> {
        val json = values.getString(KEY_HIDDEN_VERIFIER_IDS, null) ?: return emptySet()
        val array = runCatching { JSONArray(json) }.getOrNull() ?: return emptySet()
        return buildSet {
            for (index in 0 until array.length()) {
                array.optString(index).takeIf { it.isNotEmpty() }?.let(::add)
            }
        }
    }

    fun saveHiddenVerifierIds(ids: Set<String>) {
        val array = JSONArray()
        ids.forEach { id -> array.put(id) }
        values.edit().putString(KEY_HIDDEN_VERIFIER_IDS, array.toString()).apply()
    }

    fun loadNotifiedPrizeKeys(): Set<String> =
        values.getStringSet(KEY_NOTIFIED_PRIZE_KEYS, null)?.toSet() ?: emptySet()

    fun saveNotifiedPrizeKeys(keys: Set<String>) {
        values.edit().putStringSet(KEY_NOTIFIED_PRIZE_KEYS, keys).apply()
    }

    fun clearLegacyCombinations() {
        values.edit()
            .remove(KEY_SAVED)
            .remove(KEY_VERIFIER)
            .apply()
    }

    private fun readCombinations(key: String): List<SavedCombination> {
        val json = values.getString(key, null) ?: return emptyList()
        return runCatching { CombinationsStateCodec.decodeCombinations(json) }.getOrElse { emptyList() }
    }

    private fun JSONArray.toIntList(): List<Int> = buildList {
        for (index in 0 until length()) {
            optInt(index, -1).takeIf { it in 1..85 }?.let(::add)
        }
    }

    private companion object {
        const val KEY_HISTORY = "official_history"
        const val KEY_SAVED = "saved_combinations"
        const val KEY_VERIFIER = "verifier_combinations"
        const val KEY_SECURE_COMBINATIONS = "secure_combinations_v1"
        const val KEY_HIDDEN_VERIFIER_IDS = "hidden_verifier_ids"
        const val KEY_NOTIFIED_PRIZE_KEYS = "notified_prize_keys"
    }
}
