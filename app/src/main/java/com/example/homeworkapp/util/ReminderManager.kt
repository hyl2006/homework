package com.example.homeworkapp.util

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val homeworkId = inputData.getLong("homework_id", 0)
        val title = inputData.getString("title") ?: return Result.failure()

        NotificationHelper.showHomeworkReminder(applicationContext, homeworkId, title)
        return Result.success()
    }
}

object ReminderManager {

    fun scheduleReminder(context: Context, homeworkId: Long, title: String, deadlineMillis: Long) {
        val delay = deadlineMillis - System.currentTimeMillis()
        if (delay <= 0) return

        val data = Data.Builder()
            .putLong("homework_id", homeworkId)
            .putString("title", title)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("homework_reminder_$homeworkId")
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "homework_reminder_$homeworkId",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )
    }

    fun cancelReminder(context: Context, homeworkId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("homework_reminder_$homeworkId")
    }
}
