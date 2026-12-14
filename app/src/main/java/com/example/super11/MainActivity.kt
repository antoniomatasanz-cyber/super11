package com.example.super11

import android.os.Bundle
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.core.view.WindowCompat
import com.example.super11.data.GamePreferences
import com.example.super11.ui.Super11App
import com.example.super11.ui.theme.Super11Theme

class MainActivity : ComponentActivity() {
    private val isUnlocked = mutableStateOf(false)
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
                    onUnlock = { isUnlocked.value = true },
                    onLock = { isUnlocked.value = false }
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        isUnlocked.value = false
    }
}
