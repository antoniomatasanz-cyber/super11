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
internal val HotColor = Color(0xFFB3261E)
internal val MediumColor = Color(0xFF5F6B63)
internal val ColdColor = Color(0xFF3F5F9F)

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
    caption: String? = null,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val interactionModifier = if (onClick != null) {
        Modifier.clickable(enabled = enabled) { onClick.invoke() }
    } else {
        Modifier
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .size(size)
                .border(
                    width = if (selected) 2.dp else 0.dp,
                    color = Forest,
                    shape = CircleShape
                )
                .then(interactionModifier),
            shape = CircleShape,
            color = fill,
            contentColor = textColor
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    number.toString().padStart(2, '0'),
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = textSize.sp
                )
            }
        }
        if (caption != null) {
            Text(
                caption,
                color = Muted,
                fontWeight = FontWeight.Bold,
                fontSize = 7.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun TicketNumberBall(
    number: Int,
    statistics: NumberStatistics,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val count = statistics.counts[number] ?: 0
    val fill = colorForNumber(number, statistics)
    val caption = if (statistics.totalDraws == 0) "–" else "${count}x"

    NumberBall(
        number = number,
        fill = fill,
        textColor = textColorForBall(fill),
        size = size,
        textSize = 10,
        caption = caption,
        modifier = modifier.width(38.dp),
        selected = selected,
        enabled = enabled,
        onClick = onClick
    )
}

internal fun colorForNumber(number: Int, statistics: NumberStatistics): Color {
    if (statistics.totalDraws == 0) return MediumColor
    val count = statistics.counts[number] ?: 0
    return when {
        count == 0 -> ColdColor
        number in statistics.hottest -> HotColor
        number in statistics.coldest -> ColdColor
        else -> MediumColor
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
            LegendItem(MediumColor, "Medias")
            LegendItem(ColdColor, "Frías")
        }
        Text(
            text = if (statistics.totalDraws == 0) {
                "Carga el historial para ver las frecuencias."
            } else {
                "El contador dentro de cada bola indica las veces que salió."
            },
            color = Muted,
            fontSize = 9.sp
        )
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
