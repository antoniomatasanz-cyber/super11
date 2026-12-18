package com.example.super11.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.CheckResult
import com.example.super11.data.DrawResult
import com.example.super11.data.NumberStatistics
import com.example.super11.data.SavedCombination
import com.example.super11.data.checkCombinationAgainstDraws
import java.util.Locale

@Composable
internal fun CheckScreen(
    savedCombinations: List<SavedCombination>,
    draws: List<DrawResult>,
    statistics: NumberStatistics,
    onDeleteCombination: (String) -> Unit,
    onClearCombinations: () -> Unit
) {
    var selectedCombinationId by remember { mutableStateOf<String?>(null) }
    var showClearConfirmation by remember { mutableStateOf(false) }
    val selectedCombination = savedCombinations.find { it.id == selectedCombinationId }
    val checkResults = remember(selectedCombination, draws) {
        selectedCombination?.let { combination ->
            checkCombinationAgainstDraws(combination.numbers, draws, combination.stake)
        } ?: emptyList()
    }
    val totalPossiblePrize = checkResults.sumOf { it.possiblePrize }
    val prizeDrawCount = checkResults.count { it.possiblePrize > 0 }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "check_header", contentType = "header") {
                PageHeading(
                    eyebrow = "Verificador",
                    title = "Comprobador",
                    subtitle = "Verifica tus combinaciones contra el historial de sorteos."
                )
            }

            if (savedCombinations.isEmpty()) {
                item(key = "check_empty", contentType = "empty") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No hay combinaciones guardadas", color = Ink, fontWeight = FontWeight.Bold)
                            Text(
                                "Genera y guarda una combinación primero para poder verificarla.",
                                color = Muted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            } else if (draws.isEmpty()) {
                item(key = "check_no_draws", contentType = "empty") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No hay sorteos en el historial", color = Ink, fontWeight = FontWeight.Bold)
                            Text(
                                "Actualiza el historial desde la pestaña Historial para poder verificar tus combinaciones.",
                                color = Muted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            } else {
                item(key = "check_selector", contentType = "selector") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "SELECCIONA UNA COMBINACIÓN",
                                    modifier = Modifier.weight(1f),
                                    color = Forest,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp
                                )
                                TextButton(onClick = { showClearConfirmation = true }) {
                                    Text("Borrar todas", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            savedCombinations.forEach { combination ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        onClick = { selectedCombinationId = combination.id },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selectedCombinationId == combination.id) Color(0xFFE8F1D0) else Color(0xFFF4F6F0)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(combination.mode.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(
                                                    "${combination.numbers.size} números · €${combination.stake}",
                                                    color = Muted,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            Text(
                                                combination.numbers.take(3).joinToString(",") { "%02d".format(it) } + "...",
                                                modifier = Modifier.padding(start = 8.dp),
                                                color = Forest,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            if (selectedCombinationId == combination.id) selectedCombinationId = null
                                            onDeleteCombination(combination.id)
                                        }
                                    ) {
                                        Text("×", color = Muted, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                selectedCombination?.let { combination ->
                    item(key = "check_combination_display", contentType = "combination") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = DeepForest)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("TU COMBINACIÓN", color = Lime, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 0.8.sp)
                                Text(
                                    combination.numbers.joinToString(" · ") { "%02d".format(it) },
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                                Text(
                                    "${combination.numbers.size} números · Apuesta: €${combination.stake} por sorteo",
                                    color = Color(0xFFD1DED5),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    item(key = "check_results_header", contentType = "results_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "RESULTADOS (${checkResults.size} sorteos)",
                                color = Forest,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                "Premio posible total: ${formatPrize(totalPossiblePrize)} · $prizeDrawCount sorteos con premio",
                                color = Forest,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    items(
                        items = checkResults,
                        key = { it.draw.id },
                        contentType = { "check_result" }
                    ) { result ->
                        CheckResultCard(result = result, statistics = statistics)
                    }
                }
            }

            item(key = "check_footer", contentType = "footer") {
                Text(
                    "Simulación orientativa. Premios posibles según la tabla oficial; el importe final puede depender de otros acertantes.",
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }

        if (showClearConfirmation) {
            AlertDialog(
                onDismissRequest = { showClearConfirmation = false },
                title = { Text("¿Borrar todas las combinaciones?") },
                text = {
                    Text("Se eliminarán las ${savedCombinations.size} combinaciones guardadas de este dispositivo.")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            selectedCombinationId = null
                            onClearCombinations()
                            showClearConfirmation = false
                        }
                    ) {
                        Text("Borrar todas", color = Forest, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearConfirmation = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun CheckResultCard(result: CheckResult, statistics: NumberStatistics) {
    val cardColor = when {
        result.possiblePrize >= 1_000L -> Color(0xFFE8F5E9)
        result.possiblePrize > 0L -> Color(0xFFFFF8E1)
        else -> Color.White
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(result.draw.dateLabel, color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Sorteo ${result.draw.drawNumber}", color = Muted, fontSize = 10.sp)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        result.possiblePrize >= 1_000L -> Color(0xFF4CAF50)
                        result.possiblePrize > 0L -> Color(0xFFFFA000)
                        else -> Color(0xFF9E9E9E)
                    }
                ) {
                    Text(
                        "${result.matchCount} aciertos",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                if (result.possiblePrize > 0L) "Premio posible: ${formatPrize(result.possiblePrize)}" else "Sin premio",
                color = if (result.possiblePrize > 0L) Forest else Muted,
                fontSize = 11.sp,
                fontWeight = if (result.possiblePrize > 0L) FontWeight.Bold else FontWeight.Normal
            )

            if (result.matchedNumbers.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    result.matchedNumbers.forEach { number ->
                        NumberBall(
                            number = number,
                            fill = Forest,
                            textColor = Color.White,
                            size = 24.dp,
                            textSize = 9
                        )
                    }
                }
            }
        }
    }
}

private fun formatPrize(amount: Long): String =
    "%,d €".format(Locale.forLanguageTag("es-ES"), amount)
