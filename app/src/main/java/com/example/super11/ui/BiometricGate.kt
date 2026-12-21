package com.example.super11.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BiometricGate(
    message: String?,
    onRequestBiometric: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepForest)
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        BrandMark(size = 82.dp)
        Spacer(Modifier.height(18.dp))
        Text("SUPER 11", color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp, letterSpacing = 2.sp)
        Text("TU COMBINACIÓN, A TU MANERA", color = Color(0xFFC5D8CC), fontSize = 10.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(34.dp))
        Text("Abrir con huella", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 23.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "Usa tu huella dactilar para desbloquear Super 11.",
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFFC5D8CC),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(26.dp))
        if (!message.isNullOrBlank()) {
            Text(
                message,
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFC4B7),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(12.dp))
        }
        Button(
            onClick = onRequestBiometric,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Lime,
                contentColor = DeepForest
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp,
                pressedElevation = 4.dp
            )
        ) {
            Text("ABRIR CON HUELLA", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
        TextButton(
            onClick = onOpenSettings,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Configurar huella", color = Color(0xFFC5D8CC), fontSize = 12.sp)
        }
        Spacer(Modifier.weight(1f))
        Text("SIMULADOR DE ENTRETENIMIENTO", color = Color(0xFF9FB5A7), fontSize = 9.sp, letterSpacing = 1.sp)
    }
}
