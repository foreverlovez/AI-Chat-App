package com.phoneapp.aichat.data.repository

import com.phoneapp.aichat.data.local.dao.ModelConnectionDao
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ModelConnectionRepositoryImpl @Inject constructor(
    private val dao: ModelConnectionDao
) : ModelConnectionRepository {
    override fun getAll(): Flow<List<ModelConnectionEntity>> = dao.getAll()
    override suspend fun getById(id: Long): ModelConnectionEntity? = dao.getById(id)
    override suspend fun save(entity: ModelConnectionEntity): Long = dao.insert(entity)
    override suspend fun update(entity: ModelConnectionEntity) = dao.update(entity)
    override suspend fun delete(id: Long) = dao.deleteById(id)
}
