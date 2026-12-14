package com.example.super11.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object HistoryRepository {
    private const val BASE_URL = "https://www.juegosonce.es/historico-resultados-superonce"
    private const val MONTHS_TO_LOAD = 3

    private val datePattern = Regex(
        "(?i)(lunes|martes|miércoles|miercoles|jueves|viernes|sábado|sabado|domingo)\\s+(\\d{1,2})\\s+de\\s+([\\p{L}]+)"
    )
    private val drawPattern = Regex("(?i)sorteo\\s+(\\d+)")

    suspend fun fetchRecentHistory(): List<DrawResult> = withContext(Dispatchers.IO) {
        val draws = mutableListOf<DrawResult>()
        val monthCalendar = Calendar.getInstance()
        val spanishMonth = SimpleDateFormat("MMMM", Locale.forLanguageTag("es-ES"))

        repeat(MONTHS_TO_LOAD) { offset ->
            val calendar = monthCalendar.clone() as Calendar
            calendar.add(Calendar.MONTH, -offset)
            val year = calendar.get(Calendar.YEAR)
            val monthNumber = calendar.get(Calendar.MONTH) + 1
            val url = if (offset == 0) {
                BASE_URL
            } else {
                val monthName = spanishMonth.format(calendar.time).lowercase(Locale.ROOT)
                "$BASE_URL-$monthName-$year"
            }

            val document = runCatching {
                Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/130 Mobile Safari/537.36")
                    .referrer("https://www.juegosonce.es/")
                    .timeout(9_000)
                    .get()
            }.getOrNull() ?: return@repeat

            document.select("div.detresult > div.SUP").forEach { card ->
                val paragraphs = card.select("p").map { it.text().trim() }
                val dateText = paragraphs.firstOrNull { datePattern.containsMatchIn(it) }
                    ?: return@forEach
                val day = datePattern.find(dateText)?.groupValues?.getOrNull(2)?.toIntOrNull()
                    ?: return@forEach
                val drawNumber = paragraphs.firstNotNullOfOrNull { paragraph ->
                    drawPattern.find(paragraph)?.groupValues?.getOrNull(1)?.toIntOrNull()
                } ?: return@forEach
                val numbers = card
                    .select("ul li")
                    .mapNotNull { it.text().trim().toIntOrNull() }
                    .distinct()
                    .sorted()

                if (numbers.size != 20 || numbers.any { it !in 1..85 }) return@forEach

                val dateLabel = "$dateText · $year"
                val id = "%04d-%02d-%02d-%d".format(year, monthNumber, day, drawNumber)
                draws += DrawResult(id, dateLabel, drawNumber, numbers)
            }
        }

        draws.distinctBy { it.id }
    }
}
