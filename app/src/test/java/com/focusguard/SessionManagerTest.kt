package com.focusguard

import androidx.test.core.app.ApplicationProvider
import com.focusguard.data.FocusDatabase
import com.focusguard.session.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SessionManagerTest {
    @org.junit.After fun close() = FocusDatabase.close()

    @Test fun onlyOneSessionCanBeActive() {
        val manager = SessionManager(Store(ApplicationProvider.getApplicationContext()))
        assertTrue(manager.start(25))
        assertFalse(manager.start(45))
        manager.finish()
        assertEquals(State.FINISHED, manager.current().state)
        assertTrue(manager.start(45))
    }
}
