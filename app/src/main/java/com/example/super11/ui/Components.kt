package com.example.super11.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@Composable
internal fun BrandMark(size: Dp = 44.dp) {
    Surface(
        modifier = Modifier.size(size),
        shape = CircleShape,
        color = Forest
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("11", color = Lime, fontWeight = FontWeight.Black, fontSize = (size.value * 0.39f).sp, lineHeight = (size.value * 0.42f).sp)
        }
    }
}

@Composable
internal fun NumberBall(
    number: Int,
    fill: Color,
    textColor: Color = Color.White,
    size: Dp = 28.dp,
    textSize: Int = 11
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
        }
    }
}

internal fun colorForNumber(number: Int, statistics: NumberStatistics): Color {
    if (statistics.totalDraws == 0) return NeutralBall
    return when {
    number in statistics.hottest -> HotColor
    number in statistics.coldest -> ColdColor
    else -> NeutralBall
    }
}

@Composable
internal fun BallLegend(statistics: NumberStatistics) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(HotColor, "Calientes")
        LegendItem(ColdColor, "Frías")
        LegendItem(NeutralBall, "Intermedias", textColor = Ink)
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
