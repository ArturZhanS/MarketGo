package com.example.marketgo.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.marketgo.MarketApplication
import kotlinx.coroutines.flow.first

class BasketReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as MarketApplication).container

        val notificationsEnabled = container.userPreferencesRepository.notificationsEnabled.first()
        if (!notificationsEnabled) return Result.success()

        val items = container.basketRepository.getBasketStream().first()
        if (items.isEmpty()) return Result.success()

        val itemsCount = items.sumOf { it.quantity }
        val totalPrice = items.sumOf { it.totalPrice }
        NotificationHelper.showBasketReminder(applicationContext, itemsCount, totalPrice)

        return Result.success()
    }
}