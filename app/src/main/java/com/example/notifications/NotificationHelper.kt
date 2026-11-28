package com.example.notifications

import android.Manifest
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
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    const val CHANNEL_GAME_PASS = "apex_game_pass"
    const val CHANNEL_DUEL_READY = "apex_duel_ready"

    private const val PREFS_FCM = "apex_fcm_prefs"
    private const val KEY_FCM_TOKEN = "fcm_token"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val passChannel = NotificationChannel(
                CHANNEL_GAME_PASS,
                "Game Pass",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alertes de récompenses Game Pass débloquées"
            }
            val duelChannel = NotificationChannel(
                CHANNEL_DUEL_READY,
                "Duels en Ligne",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertes quand un adversaire rejoint votre duel"
            }
            nm.createNotificationChannel(passChannel)
            nm.createNotificationChannel(duelChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun saveTokenLocally(context: Context, token: String) {
        context.applicationContext.getSharedPreferences(PREFS_FCM, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()
    }

    fun getSavedToken(context: Context): String? =
        context.applicationContext.getSharedPreferences(PREFS_FCM, Context.MODE_PRIVATE)
            .getString(KEY_FCM_TOKEN, null)

    fun notifyGamePassReward(context: Context, title: String, body: String) {
        showNotification(
            context = context,
            channelId = CHANNEL_GAME_PASS,
            notificationId = (System.currentTimeMillis() % 10000).toInt() + 100,
            title = title,
            body = body
        )
    }

    fun notifyDuelReady(context: Context, title: String, body: String) {
        showNotification(
            context = context,
            channelId = CHANNEL_DUEL_READY,
            notificationId = (System.currentTimeMillis() % 10000).toInt() + 20000,
            title = title,
            body = body
        )
    }

    private fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(
                if (channelId == CHANNEL_DUEL_READY) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
