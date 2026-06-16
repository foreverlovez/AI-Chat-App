package com.phoneapp.aichat.data.repository

import com.phoneapp.aichat.data.local.dao.MessageDao
import com.phoneapp.aichat.data.local.entity.MessageEntity
import com.phoneapp.aichat.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MessageRepositoryImpl @Inject constructor(
    private val dao: MessageDao
) : MessageRepository {
    override fun getByConversationId(conversationId: Long): Flow<List<MessageEntity>> =
        dao.getByConversationId(conversationId)
    override suspend fun addMessage(conversationId: Long, role: String, content: String, imagePaths: String, filePaths: String): Long =
        dao.insert(MessageEntity(conversationId = conversationId, role = role, content = content, imagePaths = imagePaths, filePaths = filePaths))
    override suspend fun deleteByConversationId(conversationId: Long) =
        dao.deleteByConversationId(conversationId)
    override suspend fun deleteAll() = dao.deleteAll()
}
