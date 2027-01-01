package com.example.super11.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.GenerationMode
import com.example.super11.data.NumberStatistics
import com.example.super11.data.SavedCombination
import com.example.super11.data.generateNumbers
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GeneratorScreen(
    recentStatistics: NumberStatistics,
    onSave: (SavedCombination) -> Unit,
    savedIds: Set<String>,
    onLock: () -> Unit
) {
    var modeName by rememberSaveable { mutableStateOf(GenerationMode.RANDOM.name) }
    var numberCount by rememberSaveable { mutableIntStateOf(11) }
    var stake by rememberSaveable { mutableIntStateOf(1) }
    var generatedNumbersText by rememberSaveable { mutableStateOf("") }
    var generatedModeName by rememberSaveable { mutableStateOf(GenerationMode.RANDOM.name) }
    var generatedStake by rememberSaveable { mutableIntStateOf(1) }
    var generatedId by rememberSaveable { mutableStateOf("") }
    var manualNumbersText by rememberSaveable { mutableStateOf("") }
    val mode = GenerationMode.valueOf(modeName)
    val generatedNumbers = remember(generatedNumbersText) {
        generatedNumbersText.split(",").mapNotNull { it.trim().toIntOrNull() }
    }
    val manualNumbers = remember(manualNumbersText) {
        manualNumbersText.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    fun clearGeneratedCombination() {
        generatedNumbersText = ""
        generatedModeName = GenerationMode.RANDOM.name
        generatedStake = 1
        generatedId = ""
    }

    fun clearGenerator() {
        modeName = GenerationMode.RANDOM.name
        numberCount = 11
        stake = 1
        manualNumbersText = ""
        clearGeneratedCombination()
    }

    fun changeNumberCount(newCount: Int) {
        numberCount = newCount
        if (manualNumbers.size > newCount) {
            manualNumbersText = manualNumbers.sorted().take(newCount).joinToString(",")
        }
    }

    fun toggleManualNumber(number: Int) {
        val updated = if (number in manualNumbers) {
            manualNumbers - number
        } else if (manualNumbers.size < numberCount) {
            manualNumbers + number
        } else {
            manualNumbers
        }
        manualNumbersText = updated.sorted().joinToString(",")
        clearGeneratedCombination()
    }

    fun setManualNumbers(numbers: List<Int>) {
        manualNumbersText = numbers.sorted().joinToString(",")
        clearGeneratedCombination()
    }

    fun selectMode(option: GenerationMode) {
        if (mode == option) return
        if (option == GenerationMode.MANUAL && generatedNumbers.isNotEmpty()) {
            manualNumbersText = generatedNumbersText
            numberCount = generatedNumbers.size
        }
        modeName = option.name
        if (option != GenerationMode.MANUAL) {
            clearGeneratedCombination()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                PageHeading(
                    eyebrow = "Bienvenido",
                    title = "Crea tu combinación",
                    subtitle = "Elige un criterio y prepara tus números."
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onLock) {
                    Text("Bloquear", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                BrandMark(size = 48.dp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepForest)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("SUPER 11", color = Lime, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text("85 bolas · 20 en cada sorteo", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text("Las tendencias usan el historial reciente.", color = Color(0xFFD1DED5), fontSize = 11.sp)
                }
                Text("11", color = Lime, fontWeight = FontWeight.Black, fontSize = 34.sp)
            }
        }

        SectionCard(title = "CRITERIO DE GENERACIÓN", subtitle = "Elige cómo formar la combinación") {
            GenerationMode.entries.chunked(2).forEach { rowModes ->
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    rowModes.forEach { option ->
                        ModeCard(
                            mode = option,
                            selected = mode == option,
                            modifier = Modifier.weight(1f),
                            onClick = { selectMode(option) }
                        )
                    }
                }
            }
        }

        SectionCard(title = "TU JUGADA", subtitle = "Selecciona la cantidad de números y el coste") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Números", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("De 5 a 11 por combinación", color = Muted, fontSize = 11.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { if (numberCount > 5) changeNumberCount(numberCount - 1) }) {
                        Text("−", color = Forest, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(numberCount.toString(), color = Ink, fontWeight = FontWeight.Black, fontSize = 23.sp)
                    TextButton(onClick = { if (numberCount < 11) changeNumberCount(numberCount + 1) }) {
                        Text("+", color = Forest, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text("Coste de la simulación", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            listOf(listOf(1, 2, 3), listOf(4, 5, 10)).forEach { rowAmounts ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowAmounts.forEach { amount ->
                        StakeOption(
                            amount = amount,
                            selected = stake == amount,
                            modifier = Modifier.weight(1f),
                            onClick = { stake = amount }
                        )
                    }
                }
            }
        }

        if (mode == GenerationMode.MANUAL) {
            SectionCard(
                title = "BOLETO DE RELLENAR",
                subtitle = "Copia, elige o cambia números del 1 al 85"
            ) {
                Text(
                    "Seleccionados: ${manualNumbers.size}/$numberCount",
                    color = if (manualNumbers.size == numberCount) Forest else Muted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF4F6F0)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "PREVISUALIZACIÓN",
                            color = Forest,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (manualNumbers.isEmpty()) {
                            Text(
                                "Selecciona bolas para verlas aquí.",
                                color = Muted,
                                fontSize = 10.sp
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                manualNumbers.sorted().forEach { number ->
                                    TicketNumberBall(
                                        number = number,
                                        statistics = recentStatistics,
                                        size = 30.dp
                                    )
                                }
                            }
                        }
                    }
                }
                Text(
                    "Toca las bolas para elegirlas. El contador muestra las veces en 7 días.",
                    color = Muted,
                    fontSize = 9.sp,
                    lineHeight = 12.sp
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (1..85).forEach { number ->
                        val selected = number in manualNumbers
                        val locked = !selected && manualNumbers.size >= numberCount
                        TicketNumberBall(
                            number = number,
                            statistics = recentStatistics,
                            size = 32.dp,
                            selected = selected,
                            enabled = !locked,
                            onClick = { toggleManualNumber(number) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            manualNumbersText = ""
                            clearGeneratedCombination()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Limpiar", color = Muted, fontSize = 11.sp)
                    }
                    TextButton(
                        onClick = { setManualNumbers((1..85).shuffled().take(numberCount).toList()) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Aleatorio", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Button(
            enabled = mode != GenerationMode.MANUAL || manualNumbers.size == numberCount,
            onClick = {
                val numbers = if (mode == GenerationMode.MANUAL) {
                    manualNumbers.sorted()
                } else {
                    generateNumbers(mode, numberCount, recentStatistics)
                }
                if (numbers.size == numberCount) {
                    clearGeneratedCombination()
                    generatedNumbersText = numbers.joinToString(",")
                    generatedModeName = mode.name
                    generatedStake = stake
                    generatedId = UUID.randomUUID().toString()
                }
            },
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp,
                pressedElevation = 4.dp
            )
        ) {
            Text(
                if (mode == GenerationMode.MANUAL) "USAR BOLETO DE RELLENAR" else "GENERAR COMBINACIÓN",
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (mode == GenerationMode.MANUAL) 13.sp else 15.sp,
                letterSpacing = 0.4.sp
            )
        }

        TextButton(
            onClick = ::clearGenerator,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Vaciar pantalla", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        if (generatedNumbers.isNotEmpty()) {
            val resultMode = GenerationMode.valueOf(generatedModeName)
            val alreadySaved = generatedId in savedIds
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("TU COMBINACIÓN", color = Forest, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, letterSpacing = 0.8.sp)
                            Text(resultMode.title, color = Ink, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        }
                        Surface(shape = RoundedCornerShape(50), color = Color(0xFFF0F4EF)) {
                            Text(
                                "€$generatedStake",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                color = Forest,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Text(
                        "Apariciones en 7 días; en frías, sorteos en los que no apareció",
                        color = Muted,
                        fontSize = 9.sp
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        generatedNumbers.forEach { number ->
                            TicketNumberBall(
                                number = number,
                                statistics = recentStatistics,
                                size = 30.dp
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onSave(
                                SavedCombination(
                                    id = generatedId,
                                    mode = resultMode,
                                    stake = generatedStake,
                                    numbers = generatedNumbers,
                                    createdAtMillis = System.currentTimeMillis()
                                )
                            )
                        },
                        enabled = !alreadySaved,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Forest,
                            disabledContainerColor = Color(0xFFE7EEE7),
                            disabledContentColor = Forest
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 1.dp,
                            pressedElevation = 3.dp
                        )
                    ) {
                        Text(
                            if (alreadySaved) "COMBINACIÓN GUARDADA" else "GUARDAR COMBINACIÓN",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    TextButton(
                        onClick = ::clearGeneratedCombination,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Descartar combinación", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Text(
            "Las frecuencias históricas no predicen los próximos resultados. Simulación orientativa, sin apuestas reales.",
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            color = Muted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp),
            content = {
                Text(title, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, letterSpacing = 0.6.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp)
                content()
            }
        )
    }
}

@Composable
private fun ModeCard(
    mode: GenerationMode,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) Forest else Color(0xFFF4F6F0)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                mode.title,
                color = if (selected) Color.White else Ink,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                mode.hint,
                color = if (selected) Color(0xFFD1DED5) else Muted,
                fontSize = 9.sp,
                lineHeight = 12.sp
            )
        }
    }
}

@Composable
private fun StakeOption(amount: Int, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFFE8F1D0) else Color(0xFFF4F6F0)
    ) {
        Text(
            "€$amount",
            modifier = Modifier.padding(vertical = 12.dp),
            color = if (selected) Forest else Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
