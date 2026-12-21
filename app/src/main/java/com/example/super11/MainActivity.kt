package com.example.super11

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.example.super11.data.GamePreferences
import com.example.super11.ui.Super11App
import com.example.super11.ui.theme.Super11Theme

class MainActivity : FragmentActivity() {
    private val isUnlocked = mutableStateOf(false)
    private val biometricMessage = mutableStateOf<String?>(null)
    private lateinit var preferences: GamePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        preferences = GamePreferences(applicationContext)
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
                    onLock = { isUnlocked.value = false },
                    onRequestBiometric = ::authenticateWithBiometric,
                    onOpenBiometricSettings = ::openBiometricSettings
                )
            }
        }
        authenticateWithBiometric()
    }

    private fun authenticateWithBiometric() {
        val biometricManager = BiometricManager.from(this)
        when (biometricManager.canAuthenticate(BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                biometricMessage.value = null
                val executor = ContextCompat.getMainExecutor(this)
                val prompt = BiometricPrompt(
                    this,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                            biometricMessage.value = null
                            isUnlocked.value = true
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                            biometricMessage.value = when (errorCode) {
                                BiometricPrompt.ERROR_USER_CANCELED ->
                                    "Desbloqueo cancelado. Pulsa «Abrir con huella» para intentarlo de nuevo."
                                BiometricPrompt.ERROR_NO_BIOMETRICS ->
                                    "Configura una huella en los ajustes del móvil."
                                BiometricPrompt.ERROR_SECURITY_UPDATE_REQUIRED ->
                                    "Actualiza la seguridad del sistema para usar huella."
                                else -> errString.toString()
                            }
                        }

                        override fun onAuthenticationFailed() {
                            biometricMessage.value = "Huella no reconocida. Inténtalo otra vez."
                        }
                    }
                )
                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Abrir Super 11")
                    .setSubtitle("Usa tu huella dactilar")
                    .setNegativeButtonText("Cancelar")
                    .setAllowedAuthenticators(BIOMETRIC_STRONG)
                    .setConfirmationRequired(false)
                    .build()
                prompt.authenticate(promptInfo)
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
