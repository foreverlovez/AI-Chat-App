package com.phoneapp.aichat.domain.repository

import com.phoneapp.aichat.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

interface ConversationRepository {
    fun getAll(): Flow<List<ConversationEntity>>
    suspend fun getById(id: Long): ConversationEntity?
    suspend fun create(title: String, modelConnectionId: Long, personaId: Long = 0): Long
    suspend fun updateTitle(id: Long, title: String)
    suspend fun touch(id: Long)
    suspend fun delete(id: Long)
}
