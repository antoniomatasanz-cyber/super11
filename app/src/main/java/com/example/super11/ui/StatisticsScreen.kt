package com.example.super11.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.NumberStatistics

@Composable
internal fun StatisticsScreen(statistics: NumberStatistics) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "statistics_header", contentType = "header") {
            PageHeading(
                eyebrow = "Frecuencia reciente",
                title = "Estadísticas",
                subtitle = "Frecuencia de las bolas en los sorteos cargados de los últimos tres meses."
            )
        }
        item(key = "statistics_summary", contentType = "summary") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DeepForest)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("SORTEOS ANALIZADOS", color = Color(0xFFC5D8CC), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                        Text(statistics.totalDraws.toString(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                    }
                    Text("85 bolas · 20 por sorteo", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (statistics.totalDraws == 0) {
            item(key = "statistics_empty", contentType = "empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        "Las estadísticas aparecerán al cargar el historial oficial. Conéctate a internet y actualiza la pestaña Historial.",
                        modifier = Modifier.padding(20.dp),
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        } else {
            item(key = "statistics_hot", contentType = "ranking") {
                RankingCard(
                    title = "Top 25 calientes",
                    subtitle = "Las que más han salido",
                    numbers = statistics.hottest,
                    statistics = statistics,
                    color = HotColor
                )
            }
            item(key = "statistics_medium", contentType = "ranking") {
                RankingCard(
                    title = "Medias",
                    subtitle = "Frecuencia intermedia",
                    numbers = statistics.medium,
                    statistics = statistics,
                    color = Muted
                )
            }
            item(key = "statistics_cold", contentType = "ranking") {
                RankingCard(
                    title = "Top 25 frías",
                    subtitle = "Las que menos han salido",
                    numbers = statistics.coldest,
                    statistics = statistics,
                    color = ColdColor
                )
            }
        }
        item(key = "statistics_disclaimer", contentType = "footer") {
            Text(
                "Las frecuencias describen sorteos pasados. Cada sorteo es independiente y estos datos no anticipan el resultado siguiente.",
                modifier = Modifier.padding(vertical = 6.dp),
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun RankingCard(
    title: String,
    subtitle: String,
    numbers: List<Int>,
    statistics: NumberStatistics,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.padding(end = 10.dp),
                    shape = RoundedCornerShape(50),
                    color = color
                ) {
                    Text(numbers.size.toString(), modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
                Column {
                    Text(title, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(subtitle, color = Muted, fontSize = 11.sp)
                }
            }

            val columns = numbers.chunked(5)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                columns.forEachIndexed { columnIndex, column ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        column.forEachIndexed { rowIndex, number ->
                            val ballColor = colorForNumber(number, statistics)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    "#${columnIndex * 5 + rowIndex + 1}",
                                    color = Muted,
                                    fontSize = 9.sp,
                                    textAlign = TextAlign.Center
                                )
                                NumberBall(
                                    number = number,
                                    fill = ballColor,
                                    textColor = textColorForBall(ballColor),
                                    size = 33.dp,
                                    textSize = 11
                                )
                                Text(
                                    "${statistics.counts[number] ?: 0} veces",
                                    color = Muted,
                                    fontSize = 8.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
