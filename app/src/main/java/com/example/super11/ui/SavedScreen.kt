package com.example.super11.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.NumberStatistics
import com.example.super11.data.SavedCombination
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun SavedScreen(
    combinations: List<SavedCombination>,
    statistics: NumberStatistics,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "saved_header", contentType = "header") {
            PageHeading(
                eyebrow = "Tu colección",
                title = "Guardadas",
                subtitle = "Conserva aquí las combinaciones que quieras volver a consultar."
            )
        }

        if (combinations.isEmpty()) {
            item(key = "saved_empty", contentType = "empty") {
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
                        Text("Todavía no tienes combinaciones", color = Ink, fontWeight = FontWeight.Bold)
                        Text(
                            "Genera una combinación y pulsa «Guardar combinación» para tenerla aquí.",
                            color = Muted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        } else {
            items(
                items = combinations,
                key = { it.id },
                contentType = { "saved_combination" }
            ) { combination ->
                SavedCombinationCard(
                    combination = combination,
                    statistics = statistics,
                    onDelete = { onDelete(combination.id) }
                )
            }
        }
        item(key = "saved_footer", contentType = "footer") {
            Text(
                "Las combinaciones guardadas se quedan en este dispositivo.",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedCombinationCard(
    combination: SavedCombination,
    statistics: NumberStatistics,
    onDelete: () -> Unit
) {
    val date = remember(combination.createdAtMillis) {
        SimpleDateFormat("d MMM · HH:mm", Locale.forLanguageTag("es-ES"))
            .format(Date(combination.createdAtMillis))
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(combination.mode.title, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("$date · ${combination.numbers.size} números · €${combination.stake}", color = Muted, fontSize = 11.sp)
                }
                TextButton(onClick = onDelete) {
                    Text("×", color = Muted, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                combination.numbers.forEach { number ->
                    val ballColor = colorForNumber(number, statistics)
                    NumberBall(
                        number = number,
                        fill = ballColor,
                        textColor = textColorForBall(ballColor),
                        size = 32.dp,
                        textSize = 10,
                        caption = if (statistics.totalDraws == 0) "–" else (statistics.counts[number] ?: 0).toString()
                    )
                }
            }
            Surface(shape = RoundedCornerShape(50), color = Color(0xFFF0F4EF)) {
                Text(
                    "Simulación · sin apuesta",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    color = Forest,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
