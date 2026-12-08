package com.example.studyflow

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

class ReminderWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val title = inputData.getString("title") ?: "Task"
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26)
            nm.createNotificationChannel(NotificationChannel("tasks", "Task reminders", NotificationManager.IMPORTANCE_DEFAULT))
        val n = NotificationCompat.Builder(applicationContext, "tasks")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Deadline coming up")
            .setContentText(title)
            .setAutoCancel(true).build()
        try { nm.notify(title.hashCode(), n) } catch (_: SecurityException) {}
        return Result.success()
    }
}

fun scheduleReminder(ctx: Context, title: String, deadline: Long) {
    val delay = deadline - 60 * 60 * 1000 - System.currentTimeMillis()  // 1 hour before
    if (delay <= 0) return
    val req = OneTimeWorkRequestBuilder<ReminderWorker>()
        .setInitialDelay(delay, TimeUnit.MILLISECONDS)
        .setInputData(workDataOf("title" to title)).build()
    WorkManager.getInstance(ctx).enqueue(req)
}