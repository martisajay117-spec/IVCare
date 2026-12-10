package com.ivcare.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.ivcare.app.MainActivity

class IVCareMessagingService {

    companion object {
        const val CHANNEL_ALERTS_ID = "iv_care_alerts"
        const val CHANNEL_ALERTS_NAME = "IV Care Critical Alerts"
        const val CHANNEL_UPDATES_ID = "iv_care_updates"
        const val CHANNEL_UPDATES_NAME = "IV Care System Updates"

        fun createNotificationChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val alertsChannel = NotificationChannel(
                    CHANNEL_ALERTS_ID,
                    CHANNEL_ALERTS_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "High priority notifications for low or critical IV fluid levels"
                    enableVibration(true)
                }

                val updatesChannel = NotificationChannel(
                    CHANNEL_UPDATES_ID,
                    CHANNEL_UPDATES_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Updates on patient monitoring and status changes"
                }

                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(alertsChannel)
                notificationManager.createNotificationChannel(updatesChannel)
            }
        }

        fun showNotification(
            context: Context,
            title: String,
            message: String,
            isCritical: Boolean = false
        ) {
            createNotificationChannels(context)

            val channelId = if (isCritical) CHANNEL_ALERTS_ID else CHANNEL_UPDATES_ID

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(if (isCritical) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
        }
    }
}
