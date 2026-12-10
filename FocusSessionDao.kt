package com.shubxfocus.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions WHERE deleted_at IS NULL ORDER BY started_at DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    /** Soft delete so the deletion can be synced later. */
    @Query("UPDATE focus_sessions SET deleted_at = :now, updated_at = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)
}
