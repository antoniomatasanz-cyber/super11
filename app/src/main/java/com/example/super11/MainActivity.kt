package com.example.super11

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.ui.theme.Super11Theme

private val Forest = Color(0xFF145C3A)
private val DeepForest = Color(0xFF103F2B)
private val Lime = Color(0xFFD8F26A)
private val Canvas = Color(0xFFF4F6F0)
private val Ink = Color(0xFF17251D)
private val Muted = Color(0xFF69766D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Super11Theme {
                Super11GameScreen()
            }
        }
    }
}

@Composable
private fun Super11GameScreen() {
    val selectedNumbers = remember { mutableStateListOf<Int>() }
    var stake by remember { mutableIntStateOf(1) }
    var drawnNumbers by remember { mutableStateOf<Set<Int>?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Canvas
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TopBrand()
            HeroCard()

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TU COMBINACIÓN", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            Text("Elige de 5 a 11 números", color = Muted, fontSize = 13.sp)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selectedNumbers.size in 5..11) Lime else Color(0xFFF0F2ED)
                        ) {
                            Text(
                                "${selectedNumbers.size} / 11",
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                color = Ink,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 37.dp),
                        modifier = Modifier.fillMaxWidth().height(288.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        userScrollEnabled = true
                    ) {
                        items((1..85).toList()) { number ->
                            val isSelected = number in selectedNumbers
                            val isHit = number in (drawnNumbers ?: emptySet())
                            NumberBall(number, isSelected, isHit) {
                                if (isSelected) {
                                    selectedNumbers.remove(number)
                                    drawnNumbers = null
                                } else if (selectedNumbers.size < 11) {
                                    selectedNumbers.add(number)
                                    drawnNumbers = null
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (selectedNumbers.isEmpty()) "Aún no has elegido números"
                            else "Seleccionados: ${selectedNumbers.sorted().joinToString(", ")}",
                            modifier = Modifier.weight(1f),
                            color = Muted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                        OutlinedButton(
                            onClick = {
                                selectedNumbers.clear()
                                drawnNumbers = null
                            },
                            shape = RoundedCornerShape(50),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text("Borrar", fontSize = 12.sp)
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("IMPORTE DE JUEGO", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text("Elige cuánto quieres simular", color = Muted, fontSize = 13.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        listOf(listOf(1, 2, 3), listOf(4, 5, 10)).forEach { rowAmounts ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                rowAmounts.forEach { amount ->
                                    FilterChip(
                                        selected = stake == amount,
                                        onClick = { stake = amount },
                                        label = { Text("€$amount") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { drawnNumbers = (1..85).shuffled().take(20).toSet() },
                enabled = selectedNumbers.size in 5..11,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Forest,
                    disabledContainerColor = Color(0xFFB8C2BA)
                )
            ) {
                Text(
                    if (drawnNumbers == null) "SIMULAR SORTEO  ·  €$stake" else "VOLVER A SORTEAR  ·  €$stake",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 0.3.sp
                )
            }

            drawnNumbers?.let { result ->
                ResultCard(selectedNumbers.toSet(), result)
            }

            Text(
                "Simulación de entretenimiento. No realiza apuestas ni concede premios.",
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                color = Muted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TopBrand() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).background(Forest),
            contentAlignment = Alignment.Center
        ) {
            Text("11", color = Lime, fontWeight = FontWeight.Black, fontSize = 17.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("SUPER 11", color = Ink, fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.1.sp)
            Text("TU JUEGO, A TU MANERA", color = Muted, fontWeight = FontWeight.Medium, fontSize = 9.sp, letterSpacing = 1.sp)
        }
        Surface(color = Color.White, shape = RoundedCornerShape(50)) {
            Text(
                "SIMULADOR",
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                color = Forest,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.6.sp
            )
        }
    }
}

@Composable
private fun HeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = DeepForest)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("85 NÚMEROS  ·  20 EN EL SORTEO", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.7.sp)
            Text("¿Cuántos\npuedes acertar?", color = Color.White, fontWeight = FontWeight.Black, fontSize = 29.sp, lineHeight = 32.sp)
            Text("Prepara tu combinación y descubre el resultado.", color = Color(0xFFD1DED5), fontSize = 13.sp)
        }
    }
}

@Composable
private fun NumberBall(number: Int, selected: Boolean, hit: Boolean, onClick: () -> Unit) {
    val background = when {
        selected && hit -> Lime
        selected -> Forest
        else -> Color(0xFFF1F3EE)
    }
    val foreground = if (selected) {
        if (hit) DeepForest else Color.White
    } else {
        Ink
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.size(36.dp),
        shape = CircleShape,
        color = background,
        contentColor = foreground,
        border = if (hit && !selected) BorderStroke(1.5.dp, Forest) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(number.toString(), fontSize = 11.sp, fontWeight = if (selected || hit) FontWeight.Bold else FontWeight.Medium)
        }
    }
}

@Composable
private fun ResultCard(selectedNumbers: Set<Int>, drawnNumbers: Set<Int>) {
    val hits = selectedNumbers.intersect(drawnNumbers).sorted()
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DeepForest)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("RESULTADO DEL SORTEO", color = Lime, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.8.sp)
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${hits.size}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 42.sp, lineHeight = 44.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "acierto${if (hits.size == 1) "" else "s"}",
                    modifier = Modifier.padding(bottom = 6.dp),
                    color = Color(0xFFD1DED5),
                    fontSize = 17.sp
                )
            }
            Text(
                if (hits.isEmpty()) "Esta vez no coincidió ninguno. ¡Prueba otra combinación!"
                else "Tus números acertados: ${hits.joinToString(", ")}",
                color = Color.White,
                fontSize = 14.sp
            )
            Text("Números del sorteo", color = Color(0xFFD1DED5), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(drawnNumbers.sorted().joinToString("  ·  "), color = Color.White, fontSize = 13.sp, lineHeight = 21.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Super11Preview() {
    Super11Theme {
        Super11GameScreen()
    }
}
