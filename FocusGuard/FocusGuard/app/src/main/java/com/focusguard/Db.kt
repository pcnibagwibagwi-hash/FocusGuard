package com.focusguard

import android.content.Context
import androidx.room.*

@Entity data class Event(@PrimaryKey(autoGenerate = true) val id: Long = 0, val type: String, val time: Long, val detail: String)

@Dao interface EventDao {
    @Insert fun add(e: Event)
    @Query("SELECT * FROM Event WHERE type = :type ORDER BY time DESC LIMIT 20") fun recent(type: String): List<Event>
    @Query("SELECT COUNT(*) FROM Event WHERE type = 'session'") fun sessions(): Int
    @Query("SELECT COALESCE(SUM(CAST(detail AS INTEGER)), 0) FROM Event WHERE type = 'session'") fun minutes(): Int
}

@Database(entities = [Event::class], version = 1, exportSchema = false)
abstract class Db : RoomDatabase() {
    abstract fun dao(): EventDao
    companion object {
        private var db: Db? = null
        @Synchronized fun dao(c: Context) = (db ?: Room.databaseBuilder(c.applicationContext, Db::class.java, "fg.db")
            .allowMainThreadQueries().build().also { db = it }).dao()
    }
}
