package com.example.marketgo.work

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class BasketReminderScheduler(private val context: Context) {

    private val workManager = WorkManager.getInstance(context)

    fun scheduleReminder() {
        val request = OneTimeWorkRequestBuilder<BasketReminderWorker>()
            .setInitialDelay(REMINDER_DELAY_MINUTES, TimeUnit.MINUTES)
            .build()

        workManager.enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancelReminder() {
        workManager.cancelUniqueWork(WORK_NAME)
        NotificationHelper.cancelBasketReminder(context)
    }

    companion object {
        const val WORK_NAME = "basket_reminder"

        const val REMINDER_DELAY_MINUTES = 1L
    }
}