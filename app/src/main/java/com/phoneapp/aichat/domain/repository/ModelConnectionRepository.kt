package com.phoneapp.aichat.domain.repository

import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import kotlinx.coroutines.flow.Flow

interface ModelConnectionRepository {
    fun getAll(): Flow<List<ModelConnectionEntity>>
    suspend fun getById(id: Long): ModelConnectionEntity?
    suspend fun save(entity: ModelConnectionEntity): Long
    suspend fun update(entity: ModelConnectionEntity)
    suspend fun delete(id: Long)
}
