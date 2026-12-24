package com.focusguard.data

import androidx.room.*

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY start") suspend fun tasks(): List<TaskEntity>
    @Query("SELECT * FROM completions") suspend fun completions(): List<TaskCompletion>
    @Query("DELETE FROM tasks") suspend fun clear()
    @Insert suspend fun insertTasks(items: List<TaskEntity>)
    @Insert suspend fun insertCompletions(items: List<TaskCompletion>)

    @Transaction
    suspend fun replace(tasks: List<TaskEntity>, done: List<TaskCompletion>) {
        clear()
        insertTasks(tasks)
        insertCompletions(done)
    }
}

@Dao
interface FocusDao {
    @Query("SELECT * FROM session WHERE id = 0") suspend fun session(): SessionRow?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(row: SessionRow)
    @Query("SELECT pkg FROM blocked_apps") suspend fun blocked(): List<String>
    @Query("DELETE FROM blocked_apps") suspend fun clearBlocked()
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun block(apps: List<BlockedApp>)
    @Query("SELECT * FROM focus_days") suspend fun days(): List<FocusDay>
    @Query("SELECT ms FROM focus_days WHERE date = :date") suspend fun day(date: String): Long?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(day: FocusDay)
    @Query("DELETE FROM focus_days") suspend fun clearDays()
    @Query("SELECT * FROM block_events") suspend fun events(): List<BlockEvent>
    @Query("SELECT MAX(time) FROM block_events WHERE pkg = :pkg") suspend fun lastEvent(pkg: String): Long?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun add(event: BlockEvent)
    @Query("DELETE FROM block_events") suspend fun clearEvents()
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun add(event: UnlockEvent)
    @Query("SELECT * FROM unlock_events") suspend fun unlocks(): List<UnlockEvent>
    @Query("DELETE FROM unlock_events") suspend fun clearUnlocks()
    @Query("SELECT * FROM focus_sessions ORDER BY startedAt") suspend fun sessions(): List<FocusSession>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun add(session: FocusSession)
    @Query("UPDATE focus_sessions SET focusedMs = focusedMs + :ms WHERE endedAt IS NULL") suspend fun credit(ms: Long)
    @Query("UPDATE focus_sessions SET endedAt = :at, completed = :completed WHERE endedAt IS NULL")
    suspend fun end(at: Long, completed: Boolean)
    @Query("DELETE FROM focus_sessions") suspend fun clearSessions()
}
