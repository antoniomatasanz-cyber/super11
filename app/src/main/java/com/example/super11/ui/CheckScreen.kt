package com.example.super11.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.CheckResult
import com.example.super11.data.DrawResult
import com.example.super11.data.SavedCombination
import com.example.super11.data.checkCombinationAgainstDraws
import com.example.super11.data.drawsFromSavedDate
import java.util.Locale

@Composable
internal fun CheckScreen(
    combinations: List<SavedCombination>,
    savedCombinations: List<SavedCombination>,
    draws: List<DrawResult>,
    onDeleteCombination: (String) -> Unit,
    onClearCombinations: () -> Unit,
    onAddCombinations: (List<SavedCombination>) -> Unit
) {
    var selectedCombinationId by rememberSaveable { mutableStateOf<String?>(null) }
    var showClearConfirmation by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var addSelection by remember { mutableStateOf<Set<String>>(emptySet()) }
    val selectedCombination = combinations.find { it.id == selectedCombinationId }
    val verifierIds = combinations.map { it.id }.toSet()
    val availableCombinations = savedCombinations.filter { it.id !in verifierIds }
    val checkResults = remember(selectedCombination, draws) {
        selectedCombination?.let { combination ->
            checkCombinationAgainstDraws(
                combination.numbers,
                drawsFromSavedDate(draws, combination.createdAtMillis),
                combination.stake
            )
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
                    subtitle = "Verifica tus combinaciones sin modificar las guardadas."
                )
            }

            if (combinations.isEmpty()) {
                item(key = "check_empty", contentType = "empty") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("No hay combinaciones para verificar", color = Ink, fontWeight = FontWeight.Bold)
                            Text(
                                if (availableCombinations.isNotEmpty()) {
                                    "Tienes combinaciones en Guardadas que puedes añadir."
                                } else {
                                    "Genera y guarda una combinación para poder verificarla."
                                },
                                color = Muted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                            if (availableCombinations.isNotEmpty()) {
                                Button(
                                    onClick = {
                                        addSelection = availableCombinations.map { it.id }.toSet()
                                        showAddDialog = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Forest)
                                ) {
                                    Text("Añadir desde Guardadas", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                item(key = "check_selector_header", contentType = "selector_header") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    "TUS COMBINACIONES",
                                    color = Forest,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    "Borrar aquí no elimina de Guardadas",
                                    color = Muted,
                                    fontSize = 10.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (availableCombinations.isNotEmpty()) {
                                    TextButton(
                                        onClick = {
                                            addSelection = availableCombinations.map { it.id }.toSet()
                                            showAddDialog = true
                                        }
                                    ) {
                                        Text("Añadir", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                TextButton(onClick = { showClearConfirmation = true }) {
                                    Text("Borrar todas", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                items(
                    items = combinations,
                    key = { it.id },
                    contentType = { "combination_selector" }
                ) { combination ->
                    CombinationSelectorCard(
                        combination = combination,
                        isSelected = { selectedCombinationId == combination.id },
                        onSelect = { selectedCombinationId = combination.id },
                        onDelete = {
                            if (selectedCombinationId == combination.id) selectedCombinationId = null
                            onDeleteCombination(combination.id)
                        }
                    )
                }

                if (draws.isEmpty()) {
                    item(key = "check_no_draws", contentType = "empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("No hay sorteos en el historial", color = Ink, fontWeight = FontWeight.Bold)
                                Text(
                                    "Actualiza el historial desde la pestaña Historial para ver los resultados.",
                                    color = Muted,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                } else {
                    selectedCombination?.let { combination ->
                        item(key = "check_combination_display", contentType = "combination") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = DeepForest),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                    "RESULTADOS DESDE LA FECHA DE GUARDADA (${checkResults.size} sorteos)",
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
                            CheckResultCard(result = result)
                        }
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
                title = { Text("¿Borrar todas del verificador?") },
                text = {
                    Text("Se eliminarán las ${combinations.size} combinaciones del verificador. No se borrarán de Guardadas.")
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

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Añadir desde Guardadas") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Elige las combinaciones que quieres verificar. No se borrarán de Guardadas.",
                            color = Muted,
                            fontSize = 12.sp
                        )
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(
                                items = availableCombinations,
                                key = { it.id },
                                contentType = { "add_combination" }
                            ) { combination ->
                                AddCombinationRow(
                                    combination = combination,
                                    isChecked = { combination.id in addSelection },
                                    onCheckedChange = { checked ->
                                        addSelection = if (checked) {
                                            addSelection + combination.id
                                        } else {
                                            addSelection - combination.id
                                        }
                                    }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = addSelection.isNotEmpty(),
                        onClick = {
                            onAddCombinations(availableCombinations.filter { it.id in addSelection })
                            showAddDialog = false
                            addSelection = emptySet()
                        }
                    ) {
                        Text("Añadir", color = Forest, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showAddDialog = false
                            addSelection = emptySet()
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
private fun AddCombinationRow(
    combination: SavedCombination,
    isChecked: () -> Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = isChecked(),
            onCheckedChange = onCheckedChange
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                combination.mode.title,
                color = Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                "${combination.numbers.size} números · €${combination.stake}",
                color = Muted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CombinationSelectorCard(
    combination: SavedCombination,
    isSelected: () -> Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val selected = isSelected()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.weight(1f),
            onClick = onSelect,
            shape = RoundedCornerShape(18.dp),
            color = if (selected) Color(0xFFE8F1D0) else Color.White
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(combination.mode.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        "${combination.numbers.size} números · €${combination.stake}",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
                Text(
                    combination.numbers.take(3).joinToString(", ") { "%02d".format(it) } + "…",
                    modifier = Modifier.padding(start = 8.dp),
                    color = Forest,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        TextButton(onClick = onDelete) {
            Text("Borrar", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CheckResultCard(result: CheckResult) {
    val cardColor = when {
        result.possiblePrize >= 1_000L -> Color(0xFFE8F5E9)
        result.possiblePrize > 0L -> Color(0xFFFFF8E1)
        else -> Color.White
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
