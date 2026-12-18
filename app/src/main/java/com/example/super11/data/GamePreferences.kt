package com.example.super11.data

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class GamePreferences(context: Context) {
    private val values = context.applicationContext.getSharedPreferences(
        "super11_preferences",
        Context.MODE_PRIVATE
    )

    fun isPinConfigured(): Boolean = values.getString(KEY_PIN_HASH, null) != null

    fun savePin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        values.edit()
            .putString(KEY_PIN_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_PIN_HASH, Base64.encodeToString(derivePin(pin, salt), Base64.NO_WRAP))
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val saltValue = values.getString(KEY_PIN_SALT, null) ?: return false
        val hashValue = values.getString(KEY_PIN_HASH, null) ?: return false
        val salt = runCatching { Base64.decode(saltValue, Base64.NO_WRAP) }.getOrNull() ?: return false
        val expected = runCatching { Base64.decode(hashValue, Base64.NO_WRAP) }.getOrNull() ?: return false
        return MessageDigest.isEqual(expected, derivePin(pin, salt))
    }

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

    fun saveCombinations(combinations: List<SavedCombination>) {
        writeCombinations(KEY_SAVED, combinations)
    }

    fun loadVerifierCombinations(): List<SavedCombination> =
        if (values.contains(KEY_VERIFIER)) readCombinations(KEY_VERIFIER) else loadSavedCombinations()

    fun saveVerifierCombinations(combinations: List<SavedCombination>) {
        writeCombinations(KEY_VERIFIER, combinations)
    }

    private fun readCombinations(key: String): List<SavedCombination> {
        val array = runCatching { JSONArray(values.getString(key, "[]")) }.getOrNull()
            ?: return emptyList()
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

    private fun writeCombinations(key: String, combinations: List<SavedCombination>) {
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
        values.edit().putString(key, array.toString()).apply()
    }

    private fun derivePin(pin: String, salt: ByteArray): ByteArray {
        val specification = PBEKeySpec(pin.toCharArray(), salt, PIN_ITERATIONS, PIN_KEY_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(specification)
            .encoded
            .also { specification.clearPassword() }
    }

    private fun JSONArray.toIntList(): List<Int> = buildList {
        for (index in 0 until length()) {
            optInt(index, -1).takeIf { it in 1..85 }?.let(::add)
        }
    }

    private companion object {
        const val KEY_PIN_SALT = "pin_salt"
        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_HISTORY = "official_history"
        const val KEY_SAVED = "saved_combinations"
        const val KEY_VERIFIER = "verifier_combinations"
        const val PIN_ITERATIONS = 120_000
        const val PIN_KEY_BITS = 256
    }
}
