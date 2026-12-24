package com.focusguard.data

import androidx.room.*

@Entity(tableName = "tasks")
data class TaskEntity(@PrimaryKey val id: Long, val name: String, val start: Int, val minutes: Int,
    val days: String, val remind: Boolean, val block: Boolean)

@Entity(tableName = "completions", primaryKeys = ["taskId", "date"], foreignKeys = [ForeignKey(
    entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)])
data class TaskCompletion(val taskId: Long, val date: String)

@Entity(tableName = "session")
data class SessionRow(@PrimaryKey val id: Int = 0, val state: String, val total: Long, val remaining: Long,
    val since: Long, val until: Long, val boot: Int)

@Entity(tableName = "blocked_apps")
data class BlockedApp(@PrimaryKey val pkg: String)

@Entity(tableName = "focus_days")
data class FocusDay(@PrimaryKey val date: String, val ms: Long)

@Entity(tableName = "block_events", primaryKeys = ["pkg", "time"])
data class BlockEvent(val pkg: String, val time: Long)

@Entity(tableName = "unlock_events")
data class UnlockEvent(@PrimaryKey val time: Long)

@Entity(tableName = "focus_sessions")
data class FocusSession(@PrimaryKey val startedAt: Long, val plannedMs: Long, val focusedMs: Long = 0,
    val endedAt: Long? = null, val completed: Boolean = false)
