package com.focusguard

import android.content.Context
import androidx.room.withTransaction
import androidx.test.core.app.ApplicationProvider
import com.focusguard.blocker.protectedApps
import com.focusguard.data.*
import com.focusguard.session.Store
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DataSafetyTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    @org.junit.After fun close() = FocusDatabase.close()

    @Test fun failedWriteRollsBack() = runBlocking {
        val db = FocusDatabase.get(context)
        runCatching { db.withTransaction { db.focus().add(BlockEvent("a.b", 1)); error("disk failure") } }
        assertTrue(db.focus().events().isEmpty())
    }

    @Test fun deleteAllClearsSelections() {
        val store = Store(context)
        store.blocked = setOf("a.b")
        FocusRepository(context, store).deleteAll()
        assertTrue(store.blocked.isEmpty())
    }

    @Test fun systemAppsAreProtected() {
        val hidden = protectedApps(context)
        assertTrue(hidden.containsAll(listOf(context.packageName, "com.android.settings", "com.android.systemui")))
    }
}
