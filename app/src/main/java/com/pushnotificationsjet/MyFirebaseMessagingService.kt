package com.pushnotificationsjet

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title ?: "Notification"
        val body = remoteMessage.notification?.body ?: "You have a new message"

        showCustomNotification(title, body)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send this token to your server
        println("FCM Token: $token")
    }

    private fun showCustomNotification(title: String, body: String) {
        val channelId = "custom_sound_channel"
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 🔊 Custom Sound URI (place your sound in res/raw/)
        val soundUri = Uri.parse(
            "android.resource://${packageName}/raw/custom_sound"
        )

        // Create Notification Channel (Required for Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                channelId,
                "Custom Sound Channel",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel with custom notification sound"
                setSound(soundUri, audioAttributes) // 🔊 Set custom sound
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Pending Intent — Opens MainActivity on tap
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build Notification
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.outline_account_balance_wallet_24) // your icon
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setSound(soundUri) // 🔊 For below Android 8
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}