package com.example.super11.data

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class BiometricCombinationsCrypto(
    private val activity: FragmentActivity,
    private val preferences: GamePreferences
) {
    private var promptInProgress = false

    fun loadInitialState(onResult: (Result<CombinationsState>) -> Unit) {
        val blob = preferences.loadSecureCombinationsBlob()
        val legacySaved = preferences.loadSavedCombinations()
        val legacyVerifier = preferences.loadVerifierCombinations()
        when {
            blob != null -> decryptState(blob, onResult)
            legacySaved.isNotEmpty() || legacyVerifier.isNotEmpty() ->
                encryptAndStore(CombinationsState(legacySaved, legacyVerifier), onResult)
            else -> authenticate(
                cipher = null,
                onSuccess = {
                    onResult(Result.success(CombinationsState(emptyList(), emptyList())))
                },
                onError = { onResult(Result.failure(Exception(it))) }
            )
        }
    }

    fun updateState(state: CombinationsState, onResult: (Result<CombinationsState>) -> Unit) {
        encryptAndStore(state, onResult)
    }

    private fun decryptState(blob: String, onResult: (Result<CombinationsState>) -> Unit) {
        try {
            val (iv, ciphertext) = decodeBlob(blob)
            val cipher = newCipher(Cipher.DECRYPT_MODE, iv)
            authenticate(
                cipher = cipher,
                onSuccess = { authenticatedCipher ->
                    try {
                        val plaintext = authenticatedCipher?.doFinal(ciphertext)
                            ?: error("No se pudo descifrar Guardadas.")
                        val state = CombinationsStateCodec.decodeState(plaintext.decodeToString())
                        onResult(Result.success(state))
                    } catch (e: Exception) {
                        onResult(Result.failure(e))
                    }
                },
                onError = { onResult(Result.failure(Exception(it))) }
            )
        } catch (e: Exception) {
            onResult(Result.failure(e))
        }
    }

    private fun encryptAndStore(state: CombinationsState, onResult: (Result<CombinationsState>) -> Unit) {
        try {
            val cipher = newCipher(Cipher.ENCRYPT_MODE, null)
            authenticate(
                cipher = cipher,
                onSuccess = { authenticatedCipher ->
                    try {
                        val encrypted = authenticatedCipher?.doFinal(
                            CombinationsStateCodec.encodeState(state).encodeToByteArray()
                        ) ?: error("No se pudieron cifrar las combinaciones.")
                        val iv = authenticatedCipher.iv ?: error("Falta el IV de cifrado.")
                        preferences.saveSecureCombinationsBlob(encodeBlob(iv, encrypted))
                        preferences.clearLegacyCombinations()
                        onResult(Result.success(state))
                    } catch (e: Exception) {
                        onResult(Result.failure(e))
                    }
                },
                onError = { onResult(Result.failure(Exception(it))) }
            )
        } catch (e: Exception) {
            onResult(Result.failure(e))
        }
    }

    private fun authenticate(
        cipher: Cipher?,
        onSuccess: (Cipher?) -> Unit,
        onError: (String) -> Unit
    ) {
        if (promptInProgress) {
            onError("Espera a que termine la autenticación anterior.")
            return
        }
        promptInProgress = true
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    promptInProgress = false
                    onSuccess(result.cryptoObject?.cipher)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    promptInProgress = false
                    onError(errString.toString().ifBlank { "Autenticación cancelada." })
                }

                override fun onAuthenticationFailed() = Unit
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Proteger Guardadas")
            .setSubtitle("Usa tu huella dactilar")
            .setNegativeButtonText("Cancelar")
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .setConfirmationRequired(false)
            .build()
        try {
            if (cipher != null) {
                prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
            } else {
                prompt.authenticate(promptInfo)
            }
        } catch (e: Exception) {
            promptInProgress = false
            onError(e.message ?: "No se pudo iniciar la autenticación.")
        }
    }

    private fun newCipher(mode: Int, iv: ByteArray?): Cipher {
        val key = getOrCreateKey()
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            if (mode == Cipher.DECRYPT_MODE) {
                init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv ?: error("Falta el IV.")))
            } else {
                init(Cipher.ENCRYPT_MODE, key)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_NAME, null) as? SecretKey)?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val builder = KeyGenParameterSpec.Builder(
            KEY_NAME,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
        } else {
            builder.setUserAuthenticationValidityDurationSeconds(-1)
        }
        keyGenerator.init(builder.build())
        return keyGenerator.generateKey()
    }

    private fun encodeBlob(iv: ByteArray, ciphertext: ByteArray): String =
        Base64.encodeToString(iv, Base64.NO_WRAP) + "." +
            Base64.encodeToString(ciphertext, Base64.NO_WRAP)

    private fun decodeBlob(blob: String): Pair<ByteArray, ByteArray> {
        val parts = blob.split('.')
        require(parts.size == 2) { "Blob cifrado inválido." }
        return Base64.decode(parts[0], Base64.NO_WRAP) to
            Base64.decode(parts[1], Base64.NO_WRAP)
    }

    private companion object {
        const val KEY_NAME = "super11_guardadas_key"
    }
}
