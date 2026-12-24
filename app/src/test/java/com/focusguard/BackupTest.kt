package com.focusguard

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.focusguard.data.*
import com.focusguard.session.Store
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    @org.junit.After fun close() = FocusDatabase.close()

    @Test fun invalidFileChangesNothingAndBackupRoundTrips() {
        val store = Store(context)
        store.blocked = setOf("a.b")
        assertThrows(Exception::class.java) { restore(context, store, """{"version":2}""") }
        assertEquals(setOf("a.b"), store.blocked)
        val text = export(context, store)
        store.blocked = emptySet()
        restore(context, store, text)
        assertEquals(setOf("a.b"), store.blocked)
    }
}
