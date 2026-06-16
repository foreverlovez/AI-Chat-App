package com.phoneapp.aichat.domain.repository

import com.phoneapp.aichat.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun getByConversationId(conversationId: Long): Flow<List<MessageEntity>>
    suspend fun addMessage(conversationId: Long, role: String, content: String, imagePaths: String = "", filePaths: String = ""): Long
    suspend fun deleteByConversationId(conversationId: Long)
    suspend fun deleteAll()
}
