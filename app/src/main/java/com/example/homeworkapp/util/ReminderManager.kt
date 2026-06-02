package com.example.homeworkapp.util

import android.content.Context
import android.util.Log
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
        val remindBeforeMinutes = inputData.getInt("remind_before_minutes", 0)

        NotificationHelper.showHomeworkReminder(
            applicationContext, homeworkId, title, remindBeforeMinutes
        )
        return Result.success()
    }
}

object ReminderManager {

    /**
     * 调度提醒。remindBeforeMinutes 为提前的分钟数：
     * - 360  = 提前6小时
     * - 1440 = 提前1天
     * - 4320 = 提前3天
     * - 其他正数 = 自定义提前时间
     */
    fun scheduleReminder(
        context: Context,
        homeworkId: Long,
        title: String,
        deadlineMillis: Long,
        remindBeforeMinutes: Int
    ) {
        val triggerTime = deadlineMillis - (remindBeforeMinutes * 60_000L)
        val delay = triggerTime - System.currentTimeMillis()
        if (delay <= 0) {
            Log.d("ReminderManager", "提醒时间已过，跳过调度: $title")
            return
        }

        val data = Data.Builder()
            .putLong("homework_id", homeworkId)
            .putString("title", title)
            .putInt("remind_before_minutes", remindBeforeMinutes)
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
