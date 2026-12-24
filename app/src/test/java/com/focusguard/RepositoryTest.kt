package com.focusguard

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.focusguard.routine.loadTasks
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RepositoryTest {
    @org.junit.After fun close() = com.focusguard.data.FocusDatabase.close()

    @Test fun startingAndEndingMakesOneRecord() {
        val store = com.focusguard.session.Store(ApplicationProvider.getApplicationContext<Context>())
        val running = com.focusguard.session.Session().start(60_000, store.now())
        store.save(running)
        store.save(running)
        store.save(running.finish(store.now()))
        assertFalse(store.sessions().single().completed)
    }

    @Test fun oldFocusDataMovesOnce() {
        val c = ApplicationProvider.getApplicationContext<Context>()
        val prefs = c.getSharedPreferences("focus", 0)
        prefs.edit().putLong("day_2026-12-23", 5000).putStringSet("blocked", setOf("a.b")).commit()
        val store = com.focusguard.session.Store(c)
        assertEquals(setOf("a.b"), store.blocked)
        assertEquals(5000L, store.focused(java.time.LocalDate.of(2026, 12, 23)))
        assertFalse(prefs.contains("blocked"))
    }

    @Test fun oldTasksMoveIntoRoom() {
        val c = ApplicationProvider.getApplicationContext<Context>()
        val prefs = c.getSharedPreferences("routine", 0)
        prefs.edit().putString("tasks",
            """[{"id":1,"name":"Read","start":540,"minutes":30,"done":["2026-12-23"]}]""").commit()
        val task = loadTasks(c).single()
        assertEquals("Read", task.name)
        assertEquals(setOf("2026-12-23"), task.done)
        assertFalse(prefs.contains("tasks"))
        assertEquals(task, loadTasks(c).single())
    }
}
