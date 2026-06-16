package com.phoneapp.aichat.data.repository

import com.phoneapp.aichat.data.local.dao.PersonaDao
import com.phoneapp.aichat.data.local.entity.PersonaEntity
import com.phoneapp.aichat.domain.repository.PersonaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PersonaRepositoryImpl @Inject constructor(
    private val dao: PersonaDao
) : PersonaRepository {
    override fun getAll(): Flow<List<PersonaEntity>> = dao.getAll()
    override suspend fun getById(id: Long): PersonaEntity? = dao.getById(id)
    override suspend fun save(entity: PersonaEntity): Long = dao.insert(entity)
    override suspend fun update(entity: PersonaEntity) = dao.update(entity)
    override suspend fun delete(id: Long) = dao.deleteById(id)
}
