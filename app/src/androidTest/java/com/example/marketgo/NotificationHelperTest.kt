package com.example.marketgo

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.marketgo.work.NotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationHelperTest {

    private lateinit var context: Context
    private lateinit var manager: NotificationManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        manager = context.getSystemService(NotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }

        manager.cancelAll()
    }

    @Test
    fun createChannel_registersBasketReminderChannel() {
        NotificationHelper.createChannel(context)

        assertNotNull(manager.getNotificationChannel(NotificationHelper.CHANNEL_ID))
    }

    @Test
    fun showBasketReminder_postsNotificationWithItemsAndTotal() {
        NotificationHelper.showBasketReminder(context, itemsCount = 3, totalPrice = 2100)

        assertTrue(
            "Notification did not appear",
            waitUntil { manager.activeNotifications.isNotEmpty() }
        )

        val extras = manager.activeNotifications.first().notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE).toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT).toString()

        assertEquals("Market Go", title)
        assertTrue("Text was: $text", text.contains("3 items"))
        assertTrue("Text was: $text", text.contains("2100"))
    }

    @Test
    fun showBasketReminder_usesSingularWordForOneItem() {
        NotificationHelper.showBasketReminder(context, itemsCount = 1, totalPrice = 650)

        assertTrue(waitUntil { manager.activeNotifications.isNotEmpty() })

        val text = manager.activeNotifications.first()
            .notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString()

        assertTrue("Text was: $text", text.contains("1 item in"))
    }

    @Test
    fun cancelBasketReminder_removesNotification() {
        NotificationHelper.showBasketReminder(context, itemsCount = 2, totalPrice = 1300)
        assertTrue(waitUntil { manager.activeNotifications.isNotEmpty() })

        NotificationHelper.cancelBasketReminder(context)

        assertTrue(
            "Notification was not removed",
            waitUntil { manager.activeNotifications.isEmpty() }
        )
    }

    private fun waitUntil(timeoutMs: Long = 3000, condition: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            if (condition()) return true
            Thread.sleep(100)
        }
        return condition()
    }
}