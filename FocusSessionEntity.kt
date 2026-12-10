package com.shubxfocus.app.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One saved timer segment (a focus block or a break). Column names match the Supabase
 * `focus_sessions` table so Module 7 (sync) can map rows 1:1. Times are epoch milliseconds.
 */
@Entity(tableName = "focus_sessions", indices = [Index("started_at")])
data class FocusSessionEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val profile: String,
    val label: String?,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "ended_at") val endedAt: Long?,
    @ColumnInfo(name = "planned_seconds") val plannedSeconds: Int,
    /** Seconds actually spent in this segment. */
    @ColumnInfo(name = "focused_seconds") val focusedSeconds: Int,
    val completed: Boolean,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long?,
)
