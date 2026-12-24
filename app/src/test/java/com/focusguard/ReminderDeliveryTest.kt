package com.focusguard

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.focusguard.data.FocusDatabase
import com.focusguard.routine.*
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class ReminderDeliveryTest {
    @org.junit.After fun close() = FocusDatabase.close()

    @Test fun reminderPostsOneNotificationWithStartAction() {
        val c = ApplicationProvider.getApplicationContext<Context>()
        saveTasks(c, listOf(Task(1, "Read", 540, 30, emptySet(), remind = true, block = true)))
        ReminderReceiver().onReceive(c, Intent().setData(Uri.parse("task:1")))
        val posted = shadowOf(c.getSystemService(NotificationManager::class.java)).allNotifications
        assertEquals(1, posted.size)
        assertEquals("Start Focus", posted.single().actions.single().title.toString())
    }
}
