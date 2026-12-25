# Super 11

Aplicación Android de práctica para generar y guardar combinaciones de Super 11. Está desarrollada en Kotlin con Jetpack Compose.

## Funciones

- Apertura con huella dactilar mediante BiometricPrompt; si no hay huella configurada, se muestran los ajustes del móvil.
- Guardadas cifradas con AES/GCM en Android Keystore; cada cambio requiere huella.
- Verificador automático desde Guardadas, con fichas compactas; puedes ocultar combinaciones sin borrarlas de Guardadas.
- El verificador comprueba solo los sorteos desde la fecha de guardada de cada combinación.
- Generador aleatorio, de bolas calientes, frías, mixto y boleto de Rellenar editable con colores calientes/fríos.
- Combinaciones de 5 a 11 números, con importes de simulación de 1, 2, 3, 4, 5 o 10 €.
- Historial oficial de los últimos 7 días, con bolas coloreadas según las frecuencias de los últimos tres meses.
- Estadísticas Top 25 calientes y Top 25 frías, organizadas en columnas de cinco.
- Combinaciones guardadas localmente.
- Icono y tema propios de Super 11.

Al abrir la app se consulta el archivo oficial de JuegosONCE; los resultados nuevos y sus fechas se guardan en el dispositivo para consultarlos sin conexión. Si no hay internet, se conserva la última copia disponible. Las frecuencias describen resultados pasados y no predicen sorteos futuros.

## Abrir y compilar

Abre esta carpeta en Android Studio y ejecuta la configuración `app`. También puedes compilar desde PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```

La aplicación es un simulador de entretenimiento: no acepta apuestas, no vende boletos y no concede premios. No es una aplicación oficial de la ONCE.
