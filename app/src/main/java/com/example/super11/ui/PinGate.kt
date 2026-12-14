package com.example.super11.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.super11.data.GamePreferences

private val PinBackground = Color(0xFF103F2B)
private val PinAccent = Color(0xFFD8F26A)

@Composable
fun PinGate(
    pinConfigured: Boolean,
    preferences: GamePreferences,
    onPinCreated: (String) -> Unit,
    onUnlocked: () -> Unit
) {
    var phase by remember(pinConfigured) {
        mutableStateOf(if (pinConfigured) PinPhase.UNLOCK else PinPhase.CREATE)
    }
    var pin by remember { mutableStateOf("") }
    var firstPin by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    fun submit() {
        if (pin.length != 4) {
            message = "Introduce los cuatro dígitos"
            return
        }
        when (phase) {
            PinPhase.CREATE -> {
                firstPin = pin
                pin = ""
                phase = PinPhase.CONFIRM
                message = null
            }
            PinPhase.CONFIRM -> {
                if (pin == firstPin) {
                    onPinCreated(pin)
                    onUnlocked()
                } else {
                    pin = ""
                    firstPin = ""
                    phase = PinPhase.CREATE
                    message = "Los PIN no coinciden. Empieza de nuevo."
                }
            }
            PinPhase.UNLOCK -> {
                if (preferences.verifyPin(pin)) {
                    message = null
                    onUnlocked()
                } else {
                    pin = ""
                    message = "PIN incorrecto. Inténtalo otra vez."
                }
            }
        }
    }

    val title = when (phase) {
        PinPhase.CREATE -> "Crea tu PIN"
        PinPhase.CONFIRM -> "Confirma tu PIN"
        PinPhase.UNLOCK -> "Introduce tu PIN"
    }
    val subtitle = when (phase) {
        PinPhase.CREATE -> "Elige un código de cuatro cifras para proteger la app."
        PinPhase.CONFIRM -> "Escribe de nuevo el código que acabas de elegir."
        PinPhase.UNLOCK -> "Tus combinaciones y estadísticas están a buen recaudo."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PinBackground)
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(82.dp)
                .background(Color(0xFF1D6040), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("11", color = PinAccent, fontSize = 34.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(18.dp))
        Text("SUPER 11", color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp, letterSpacing = 2.sp)
        Text("TU COMBINACIÓN, A TU MANERA", color = Color(0xFFC5D8CC), fontSize = 10.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(34.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 23.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFFC5D8CC),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(26.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            repeat(4) { index ->
                Surface(
                    modifier = Modifier.size(15.dp),
                    shape = CircleShape,
                    color = if (index < pin.length) PinAccent else Color(0xFF50715E)
                ) {}
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            message.orEmpty(),
            modifier = Modifier.height(21.dp),
            color = Color(0xFFFFC4B7),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))

        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("←", "0", "✓")
        ).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key ->
                    val isAction = key == "←" || key == "✓"
                    Button(
                        onClick = {
                            message = null
                            when (key) {
                                "←" -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                "✓" -> submit()
                                else -> if (pin.length < 4) pin += key
                            }
                        },
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAction) Color(0xFF1D6040) else Color(0xFF245A3E),
                            contentColor = if (key == "✓") PinAccent else Color.White
                        )
                    ) {
                        Text(
                            key,
                            fontSize = if (key == "✓") 22.sp else 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.weight(1f))
        Text("SIMULADOR DE ENTRETENIMIENTO", color = Color(0xFF9FB5A7), fontSize = 9.sp, letterSpacing = 1.sp)
    }
}

private enum class PinPhase {
    CREATE,
    CONFIRM,
    UNLOCK
}
