package com.example.super11.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.NumberStatistics

internal val Forest = Color(0xFF145C3A)
internal val DeepForest = Color(0xFF103F2B)
internal val Lime = Color(0xFFD8F26A)
internal val CanvasColor = Color(0xFFF4F6F0)
internal val Ink = Color(0xFF17251D)
internal val Muted = Color(0xFF69766D)
internal val HotColor = Color(0xFFE5824C)
internal val ColdColor = Color(0xFF6488C2)
internal val NeutralBall = Color(0xFFE9EEE8)
internal val NotDrawnBall = Color(0xFFB8C4BB)

@Composable
internal fun BrandMark(size: Dp = 44.dp) {
    val shape = RoundedCornerShape(size * 0.32f)
    Surface(
        modifier = Modifier.size(size),
        shape = shape,
        color = Forest
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(listOf(DeepForest, Forest, Color(0xFF1D7A4F))),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "11",
                color = Lime,
                fontWeight = FontWeight.Black,
                fontSize = (size.value * 0.42f).sp,
                letterSpacing = (-1.5).sp,
                lineHeight = (size.value * 0.44f).sp
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(size * 0.18f)
                    .size(size * 0.12f)
                    .background(Lime, CircleShape)
            )
        }
    }
}

@Composable
internal fun NumberBall(
    number: Int,
    fill: Color,
    textColor: Color = Color.White,
    size: Dp = 28.dp,
    textSize: Int = 11,
    caption: String? = null
) {
    Surface(
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = fill,
        contentColor = textColor
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text(
                number.toString().padStart(2, '0'),
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = textSize.sp
            )
            caption?.let {
                Text(
                    it,
                    color = textColor,
                    fontWeight = FontWeight.Medium,
                    fontSize = (textSize * 0.65f).sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun TicketNumberBall(
    number: Int,
    statistics: NumberStatistics,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val count = statistics.counts[number] ?: 0
    val showMissedDraws = statistics.totalDraws > 0 && (number in statistics.coldest || count == 0)
    val missedDraws = statistics.missedDraws[number]
        ?: (statistics.totalDraws - count).coerceAtLeast(0)
    val fill = if (statistics.totalDraws > 0 && count == 0) {
        ColdColor
    } else {
        colorForNumber(number, statistics)
    }
    val ballModifier = Modifier
        .size(size + 4.dp)
        .border(
            width = if (selected) 2.dp else 0.dp,
            color = Forest,
            shape = CircleShape
        )

    Column(
        modifier = modifier.width(44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = if (onClick != null) {
                ballModifier.clickable(enabled = enabled) { onClick?.invoke() }
            } else {
                ballModifier
            },
            contentAlignment = Alignment.Center
        ) {
            NumberBall(
                number = number,
                fill = fill,
                textColor = textColorForBall(fill),
                size = size,
                textSize = 10
            )
        }
        if (statistics.totalDraws == 0) {
            Text("–", color = Muted, fontSize = 8.sp)
        } else if (showMissedDraws) {
            Text(
                missedDraws.toString(),
                color = ColdColor,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
            Text("sin salir", color = Muted, fontSize = 6.sp, maxLines = 1)
        } else {
            Text(count.toString(), color = Muted, fontSize = 8.sp, maxLines = 1)
        }
    }
}

internal fun colorForNumber(number: Int, statistics: NumberStatistics): Color {
    if (statistics.totalDraws == 0) return NeutralBall
    val count = statistics.counts[number] ?: 0
    if (count == 0) return NotDrawnBall

    return when {
        number in statistics.hottest -> {
            val frequencies = statistics.hottest.map { statistics.counts[it] ?: 0 }
            val minCount = frequencies.minOrNull() ?: count
            val maxCount = frequencies.maxOrNull() ?: count
            val fraction = if (maxCount > minCount) {
                (count - minCount).toFloat() / (maxCount - minCount)
            } else {
                0.5f
            }
            androidx.compose.ui.graphics.lerp(NeutralBall, HotColor, fraction.coerceIn(0.25f, 1f))
        }

        number in statistics.coldest -> {
            val frequencies = statistics.coldest.map { statistics.counts[it] ?: 0 }
            val minCount = frequencies.minOrNull() ?: count
            val maxCount = frequencies.maxOrNull() ?: count
            val fraction = if (maxCount > minCount) {
                (maxCount - count).toFloat() / (maxCount - minCount)
            } else {
                0.5f
            }
            androidx.compose.ui.graphics.lerp(NeutralBall, ColdColor, fraction.coerceIn(0.25f, 1f))
        }

        else -> NeutralBall
    }
}

internal fun textColorForBall(fill: Color): Color {
    val luminance = fill.red * 0.299f + fill.green * 0.587f + fill.blue * 0.114f
    return if (luminance > 0.62f) Ink else Color.White
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BallLegend(statistics: NumberStatistics) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FlowRow(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            LegendItem(HotColor, "Calientes")
            LegendItem(NeutralBall, "Medias", textColor = Ink)
            LegendItem(ColdColor, "Frías")
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LegendItem(NotDrawnBall, "No salió", textColor = Ink)
            Text(
                modifier = Modifier.weight(1f),
                text = if (statistics.totalDraws == 0) {
                    "Carga el historial para ver las frecuencias."
                } else {
                    "El color resume las veces que salió cada número."
                },
                color = Muted,
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, textColor: Color = Color.White) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        NumberBall(number = 11, fill = color, textColor = textColor, size = 17.dp, textSize = 7)
        Text(label, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun PageHeading(eyebrow: String, title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(eyebrow.uppercase(), color = Forest, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
        Text(title, color = Ink, fontSize = 25.sp, lineHeight = 29.sp, fontWeight = FontWeight.Black)
        Text(subtitle, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
    }
}
