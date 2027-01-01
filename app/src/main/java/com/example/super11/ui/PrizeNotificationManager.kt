package com.example.super11.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.super11.MainActivity
import com.example.super11.R
import com.example.super11.data.CheckResult
import com.example.super11.data.GamePreferences
import java.util.Locale

class PrizeNotificationManager(
    private val context: Context,
    private val preferences: GamePreferences
) {
    private val notifiedKeys = preferences.loadNotifiedPrizeKeys().toMutableSet()

    init {
        createNotificationChannel()
    }

    fun onPrizesFound(combinationId: String, results: List<CheckResult>) {
        val newResults = results.filter { result ->
            result.possiblePrize > 0L && "$combinationId:${result.draw.id}" !in notifiedKeys
        }
        if (newResults.isEmpty() || !notificationsAllowed()) return

        val notificationKey = newResults.joinToString(
            separator = "|",
            prefix = "$combinationId:"
        ) { it.draw.id }
        val totalPrize = newResults.sumOf { it.possiblePrize }
        showNotification(notificationKey.hashCode(), newResults.size, totalPrize)
        newResults.forEach { result ->
            notifiedKeys += "$combinationId:${result.draw.id}"
        }
        preferences.saveNotifiedPrizeKeys(notifiedKeys)
    }

    private fun notificationsAllowed(): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Premios obtenidos",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("MissingPermission")
    private fun showNotification(notificationId: Int, drawCount: Int, totalPrize: Long) {

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val formattedPrize = "%,d €".format(Locale.forLanguageTag("es-ES"), totalPrize)
        val text = "$drawCount sorteos con premio · Premio posible total: $formattedPrize"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Has tenido Suerte")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private companion object {
        const val CHANNEL_ID = "super11_prizes"
    }
}
