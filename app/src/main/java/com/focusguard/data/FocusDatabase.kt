package com.focusguard.data

import android.content.Context
import androidx.room.*

@Database(entities = [TaskEntity::class, TaskCompletion::class, SessionRow::class, BlockedApp::class,
    FocusDay::class, BlockEvent::class, UnlockEvent::class, FocusSession::class], version = 1)
abstract class FocusDatabase : RoomDatabase() {
    abstract fun tasks(): TaskDao
    abstract fun focus(): FocusDao
    companion object {
        @Volatile private var instance: FocusDatabase? = null
        fun close() { instance?.close(); instance = null }
        fun get(c: Context) = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(c.applicationContext, FocusDatabase::class.java, "focus.db")
                .addMigrations(*MIGRATIONS).build().also { instance = it }
        }
    }
}
