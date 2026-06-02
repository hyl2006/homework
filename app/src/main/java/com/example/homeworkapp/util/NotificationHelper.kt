package com.example.homeworkapp.util

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.homeworkapp.HomeworkApp
import com.example.homeworkapp.MainActivity

object NotificationHelper {

    fun showHomeworkReminder(
        context: Context,
        homeworkId: Long,
        title: String,
        remindBeforeMinutes: Int = 0
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("homework_id", homeworkId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            homeworkId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val contentText = when {
            remindBeforeMinutes >= 1440 -> {
                val days = remindBeforeMinutes / 1440
                "「$title」将在 ${days} 天后截止，记得完成哦"
            }
            remindBeforeMinutes >= 60 -> {
                val hours = remindBeforeMinutes / 60
                "「$title」将在 ${hours} 小时后截止！"
            }
            remindBeforeMinutes > 0 -> {
                "「$title」将在 ${remindBeforeMinutes} 分钟后截止！"
            }
            else -> "「$title」已到截止时间！"
        }

        val notification = NotificationCompat.Builder(context, HomeworkApp.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("📌 作业提醒")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                NotificationManagerCompat.from(context).notify(homeworkId.toInt(), notification)
            }
        } else {
            NotificationManagerCompat.from(context).notify(homeworkId.toInt(), notification)
        }
    }
}
