package com.ksheerasagara.app.data

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {
    fun scheduleDailyLedgerReminder() {
        val request = PeriodicWorkRequestBuilder<LedgerReminderWorker>(1, TimeUnit.DAYS)
            .addTag("daily-ledger-reminder")
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "daily-ledger-reminder",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}

class LedgerReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = Result.success()
}
