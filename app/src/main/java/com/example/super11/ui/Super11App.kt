package com.example.super11.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.CombinationsState
import com.example.super11.data.DrawResult
import com.example.super11.data.GamePreferences
import com.example.super11.data.HistoryRepository
import com.example.super11.data.SavedCombination
import com.example.super11.data.calculateStatistics
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun Super11App(
    preferences: GamePreferences,
    isUnlocked: Boolean,
    biometricMessage: String?,
    initialSaved: List<SavedCombination>,
    initialVerifier: List<SavedCombination>,
    onLock: () -> Unit,
    onRequestBiometric: () -> Unit,
    onOpenBiometricSettings: () -> Unit,
    onStateChanged: (CombinationsState, (Boolean) -> Unit) -> Unit
) {
    if (!isUnlocked) {
        BiometricGate(
            message = biometricMessage,
            onRequestBiometric = onRequestBiometric,
            onOpenSettings = onOpenBiometricSettings
        )
    } else {
        Super11Home(
            preferences = preferences,
            initialSaved = initialSaved,
            initialVerifier = initialVerifier,
            onLock = onLock,
            onStateChanged = onStateChanged
        )
    }
}

private enum class HomeTab(val title: String, val glyph: String) {
    GENERATE("Crear", "✦"),
    HISTORY("Historial", "↻"),
    STATISTICS("Estadísticas", "▥"),
    SAVED("Guardadas", "▱"),
    CHECK("Verificar", "✓")
}

@Composable
private fun Super11Home(
    preferences: GamePreferences,
    initialSaved: List<SavedCombination>,
    initialVerifier: List<SavedCombination>,
    onLock: () -> Unit,
    onStateChanged: (CombinationsState, (Boolean) -> Unit) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.GENERATE.name) }
    val stateHolder = rememberSaveableStateHolder()
    val saved = remember {
        mutableStateListOf<SavedCombination>().apply {
            addAll(initialSaved)
        }
    }
    val verifier = remember {
        mutableStateListOf<SavedCombination>().apply {
            addAll(initialVerifier)
        }
    }
    var history by remember { mutableStateOf(preferences.loadHistory()) }
    var refreshing by remember { mutableStateOf(false) }
    var historyStatus by remember { mutableStateOf<String?>(null) }
    val statistics = remember(history) { calculateStatistics(history) }
    val recentDraws = remember(history) {
        val recentDays = recentDrawDayKeys()
        history.filter { it.id.substringBeforeLast("-") in recentDays }
    }
    val scope = rememberCoroutineScope()

    suspend fun refreshHistory() {
        refreshing = true
        historyStatus = null
        try {
            val fresh = HistoryRepository.fetchRecentHistory()
            if (fresh.isNotEmpty()) {
                val window = recentMonthKeys()
                val updated = (fresh + history)
                    .distinctBy { it.id }
                    .filter { it.id.take(7) in window }
                    .sortedByDescending { it.id }
                history = updated
                preferences.saveHistory(updated)
                val recentDrawCount = updated.count {
                    it.id.substringBeforeLast("-") in recentDrawDayKeys()
                }
                historyStatus = "Historial actualizado · $recentDrawCount sorteos en los últimos 7 días"
            } else {
                historyStatus = if (history.isEmpty()) {
                    "No se pudo cargar el archivo. Comprueba la conexión e inténtalo de nuevo."
                } else {
                    "Sin conexión; se muestra la copia guardada."
                }
            }
        } catch (_: Exception) {
            historyStatus = if (history.isEmpty()) {
                "No se pudo cargar el archivo. Comprueba la conexión e inténtalo de nuevo."
            } else {
                "Sin conexión; se muestra la copia guardada."
            }
        } finally {
            refreshing = false
        }
    }

    LaunchedEffect(Unit) {
        refreshHistory()
    }

    fun updateState(newSaved: List<SavedCombination>, newVerifier: List<SavedCombination>) {
        onStateChanged(CombinationsState(newSaved, newVerifier)) { success ->
            if (success) {
                saved.clear()
                saved.addAll(newSaved)
                verifier.clear()
                verifier.addAll(newVerifier)
            }
        }
    }

    fun saveCombination(combination: SavedCombination) {
        val newSaved = if (saved.none { it.id == combination.id }) {
            listOf(combination) + saved.toList()
        } else {
            saved.toList()
        }
        val newVerifier = if (verifier.none { it.id == combination.id }) {
            listOf(combination) + verifier.toList()
        } else {
            verifier.toList()
        }
        updateState(newSaved, newVerifier)
    }

    fun removeCombination(id: String) {
        updateState(saved.filter { it.id != id }, verifier.toList())
    }

    fun removeVerifierCombination(id: String) {
        updateState(saved.toList(), verifier.filter { it.id != id })
    }

    fun clearVerifierCombinations() {
        updateState(saved.toList(), emptyList())
    }

    fun addCombinationsToVerifier(newCombinations: List<SavedCombination>) {
        val existingIds = verifier.map { it.id }.toSet()
        val missing = newCombinations.filter { it.id !in existingIds }
        if (missing.isEmpty()) return
        updateState(saved.toList(), missing + verifier.toList())
    }

    val tab = HomeTab.valueOf(selectedTab)
    val savedIds = saved.map { it.id }.toSet()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CanvasColor,
        bottomBar = {
            NavigationBar(containerColor = androidx.compose.ui.graphics.Color.White, tonalElevation = 2.dp) {
                HomeTab.entries.forEach { item ->
                    val selected = item == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = item.name },
                        icon = {
                            Text(
                                item.glyph,
                                color = if (selected) Forest else Muted,
                                fontSize = 21.sp,
                                lineHeight = 22.sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                        },
                        label = { Text(item.title, fontSize = 10.sp) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Forest,
                            selectedTextColor = Forest,
                            indicatorColor = Lime.copy(alpha = 0.55f),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { insets ->
        Box(modifier = Modifier.fillMaxSize().padding(insets)) {
            stateHolder.SaveableStateProvider(tab.name) {
                when (tab) {
                    HomeTab.GENERATE -> GeneratorScreen(
                        statistics = statistics,
                        onSave = ::saveCombination,
                        savedIds = savedIds,
                        onLock = onLock
                    )
                    HomeTab.HISTORY -> HistoryScreen(
                        draws = recentDraws,
                        statistics = statistics,
                        refreshing = refreshing,
                        statusMessage = historyStatus,
                        onRefresh = { scope.launch { refreshHistory() } }
                    )
                    HomeTab.STATISTICS -> StatisticsScreen(statistics)
                    HomeTab.SAVED -> SavedScreen(
                        combinations = saved,
                        statistics = statistics,
                        onDelete = ::removeCombination
                    )
                    HomeTab.CHECK -> CheckScreen(
                        combinations = verifier,
                        savedCombinations = saved,
                        draws = history,
                        onDeleteCombination = ::removeVerifierCombination,
                        onClearCombinations = ::clearVerifierCombinations,
                        onAddCombinations = ::addCombinationsToVerifier
                    )
                }
            }
        }
    }
}

private fun recentMonthKeys(): Set<String> {
    val calendar = Calendar.getInstance()
    val format = SimpleDateFormat("yyyy-MM", Locale.ROOT)
    return (0 until 3).map { offset ->
        val month = calendar.clone() as Calendar
        month.add(Calendar.MONTH, -offset)
        format.format(month.time)
    }.toSet()
}

private fun recentDrawDayKeys(): Set<String> {
    val calendar = Calendar.getInstance()
    val format = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
    return (0 until 7).map { offset ->
        val day = calendar.clone() as Calendar
        day.add(Calendar.DAY_OF_YEAR, -offset)
        format.format(day.time)
    }.toSet()
}
