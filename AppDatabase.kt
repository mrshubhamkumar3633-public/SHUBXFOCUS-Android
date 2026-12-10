package com.shubxfocus.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

/** Local database. Tasks, notes and planner tables are added (with migrations) in Module 4. */
@Database(entities = [FocusSessionEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun focusSessionDao(): FocusSessionDao
}
