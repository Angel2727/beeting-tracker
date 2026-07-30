package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.R

object YouTubeNotificationHelper {

    private const val CHANNEL_ID = "youtube_real_channels_channel"
    private const val CHANNEL_NAME = "إشعارات قنوات يوتيوب الحقيقية"
    private const val CHANNEL_DESC = "إشعارات فورية عند نشر فيديوهات جديدة للقنوات المتابعة"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendVideoNotification(
        context: Context,
        channelTitle: String,
        videoTitle: String,
        videoUrl: String,
        notificationId: Int = (1000..9999).random()
    ) {
        createNotificationChannel(context)

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🔴 فيديو جديد من $channelTitle")
            .setContentText(videoTitle)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$videoTitle\nاضغط الآن للمشاهدة المباشرة على يوتيوب.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        try {
            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, builder.build())
            }
        } catch (e: SecurityException) {
            // Permission not granted or notification disabled
        }
    }
}
