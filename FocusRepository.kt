package com.shubxfocus.app.data

import com.shubxfocus.app.data.db.FocusSessionDao
import com.shubxfocus.app.data.db.FocusSessionEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusRepository @Inject constructor(private val dao: FocusSessionDao) {
    fun observeAll(): Flow<List<FocusSessionEntity>> = dao.observeAll()
    suspend fun save(entity: FocusSessionEntity) = dao.upsert(entity)
    suspend fun delete(id: String) = dao.softDelete(id, System.currentTimeMillis())
}
