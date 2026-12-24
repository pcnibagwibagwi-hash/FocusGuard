package com.focusguard

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.focusguard.data.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    @Test fun duplicateBlockEventIsStoredOnce() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), FocusDatabase::class.java).build()
        repeat(2) { db.focus().add(BlockEvent("a.b", 1)) }
        assertEquals(1, db.focus().events().size)
        db.close()
    }
}
