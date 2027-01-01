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
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.DrawResult
import com.example.super11.data.NumberStatistics

@Composable
internal fun HistoryScreen(
    draws: List<DrawResult>,
    statistics: NumberStatistics,
    refreshing: Boolean,
    statusMessage: String?,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "history_header", contentType = "header") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    PageHeading(
                        eyebrow = "Archivo oficial",
                        title = "Historial",
                        subtitle = "Últimos 7 días · colores y contadores de ese periodo."
                    )
                }
                TextButton(onClick = onRefresh, enabled = !refreshing) {
                    Text("↻", color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item(key = "history_legend", contentType = "legend") { BallLegend(statistics) }
        if (refreshing) {
            item(key = "history_refresh", contentType = "progress") {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = Forest,
                    trackColor = Color(0xFFDCE6DD)
                )
            }
        }
        if (statusMessage != null) {
            item(key = "history_status", contentType = "status") {
                Text(statusMessage, color = Muted, fontSize = 12.sp)
            }
        }
        if (draws.isEmpty()) {
            item(key = "history_empty", contentType = "empty") {
                EmptyHistory(refreshing = refreshing, onRefresh = onRefresh)
            }
        } else {
            items(
                items = draws,
                key = { it.id },
                contentType = { "draw" }
            ) { draw ->
                DrawCard(draw = draw, statistics = statistics)
            }
        }
        item(key = "history_source", contentType = "footer") {
            Text(
                "Fuente: JuegosONCE · el color resume frecuencias recientes, no predice resultados.",
                modifier = Modifier.padding(vertical = 8.dp),
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DrawCard(draw: DrawResult, statistics: NumberStatistics) {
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
                    Text(draw.dateLabel, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Sorteo ${draw.drawNumber}", color = Muted, fontSize = 11.sp)
                }
                Surface(shape = RoundedCornerShape(50), color = Color(0xFFF0F4EF)) {
                    Text(
                        "${draw.numbers.size} bolas",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = Forest,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                draw.numbers.forEach { number ->
                    val ballColor = colorForNumber(number, statistics)
                    NumberBall(
                        number = number,
                        fill = ballColor,
                        textColor = textColorForBall(ballColor),
                        size = 30.dp,
                        textSize = 10,
                        caption = if (statistics.totalDraws == 0) "–" else "${statistics.counts[number] ?: 0}x"
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHistory(refreshing: Boolean, onRefresh: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(if (refreshing) "Cargando sorteos…" else "Aún no hay sorteos de los últimos 7 días", color = Ink, fontWeight = FontWeight.Bold)
            Text(
                "Conéctate a internet para cargar el historial oficial. La próxima actualización quedará guardada en el móvil.",
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
            Button(onClick = onRefresh, enabled = !refreshing) {
                Text("Actualizar")
            }
        }
    }
}
