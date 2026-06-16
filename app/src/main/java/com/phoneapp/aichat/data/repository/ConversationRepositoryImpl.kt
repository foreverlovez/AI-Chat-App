package com.phoneapp.aichat.data.repository

import com.phoneapp.aichat.data.local.dao.ConversationDao
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ConversationRepositoryImpl @Inject constructor(
    private val dao: ConversationDao
) : ConversationRepository {
    override fun getAll(): Flow<List<ConversationEntity>> = dao.getAll()
    override suspend fun getById(id: Long): ConversationEntity? = dao.getById(id)
    override suspend fun create(title: String, modelConnectionId: Long, personaId: Long): Long =
        dao.insert(ConversationEntity(title = title, modelConnectionId = modelConnectionId, personaId = personaId))
    override suspend fun updateTitle(id: Long, title: String) = dao.updateTitle(id, title)
    override suspend fun touch(id: Long) = dao.touch(id)
    override suspend fun delete(id: Long) = dao.deleteById(id)
}
