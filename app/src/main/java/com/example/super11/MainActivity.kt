package com.example.super11

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import com.example.super11.data.BiometricCombinationsCrypto
import com.example.super11.data.CombinationsState
import com.example.super11.data.GamePreferences
import com.example.super11.data.SavedCombination
import com.example.super11.ui.Super11App
import com.example.super11.ui.theme.Super11Theme

class MainActivity : FragmentActivity() {
    private val isUnlocked = mutableStateOf(false)
    private val biometricMessage = mutableStateOf<String?>(null)
    private val initialSaved = mutableStateOf<List<SavedCombination>>(emptyList())
    private val initialVerifier = mutableStateOf<List<SavedCombination>>(emptyList())
    private lateinit var preferences: GamePreferences
    private lateinit var crypto: BiometricCombinationsCrypto

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        preferences = GamePreferences(applicationContext)
        crypto = BiometricCombinationsCrypto(this, preferences)
        setContent {
            SideEffect {
                val bars = WindowCompat.getInsetsController(window, window.decorView)
                bars.isAppearanceLightStatusBars = isUnlocked.value
                bars.isAppearanceLightNavigationBars = isUnlocked.value
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
            }
            Super11Theme(darkTheme = false, dynamicColor = false) {
                Super11App(
                    preferences = preferences,
                    isUnlocked = isUnlocked.value,
                    biometricMessage = biometricMessage.value,
                    initialSaved = initialSaved.value,
                    initialVerifier = initialVerifier.value,
                    onLock = { isUnlocked.value = false },
                    onRequestBiometric = ::authenticateWithBiometric,
                    onOpenBiometricSettings = ::openBiometricSettings,
                    onStateChanged = ::changeCombinationsState
                )
            }
        }
        authenticateWithBiometric()
    }

    private fun authenticateWithBiometric() {
        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> crypto.loadInitialState { result ->
                if (result.isSuccess) {
                    val state = result.getOrThrow()
                    initialSaved.value = state.saved
                    initialVerifier.value = state.verifier
                    biometricMessage.value = null
                    isUnlocked.value = true
                } else {
                    isUnlocked.value = false
                    biometricMessage.value = result.exceptionOrNull()?.message
                        ?: "No se pudieron descifrar Guardadas."
                }
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                biometricMessage.value = "Este dispositivo no tiene sensor de huellas."
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                biometricMessage.value = "El sensor de huellas no está disponible."
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                biometricMessage.value = "Configura una huella en los ajustes del móvil para abrir la app."
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED ->
                biometricMessage.value = "Actualiza la seguridad del sistema para usar huella."
            else -> biometricMessage.value = "No se puede comprobar la huella en este dispositivo."
        }
    }

    private fun changeCombinationsState(state: CombinationsState, onComplete: (Boolean) -> Unit) {
        crypto.updateState(state) { result ->
            if (result.isSuccess) {
                initialSaved.value = state.saved
                initialVerifier.value = state.verifier
                biometricMessage.value = null
                onComplete(true)
            } else {
                val message = result.exceptionOrNull()?.message
                    ?: "No se pudieron proteger las combinaciones."
                biometricMessage.value = message
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                onComplete(false)
            }
        }
    }

    private fun openBiometricSettings() {
        val intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
        runCatching { startActivity(intent) }.onFailure {
            biometricMessage.value = "No se pueden abrir los ajustes de huella."
        }
    }

    override fun onStop() {
        super.onStop()
        isUnlocked.value = false
    }
}
