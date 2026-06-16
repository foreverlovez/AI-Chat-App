package com.phoneapp.aichat.domain.repository

import com.phoneapp.aichat.data.local.entity.PersonaEntity
import kotlinx.coroutines.flow.Flow

interface PersonaRepository {
    fun getAll(): Flow<List<PersonaEntity>>
    suspend fun getById(id: Long): PersonaEntity?
    suspend fun save(entity: PersonaEntity): Long
    suspend fun update(entity: PersonaEntity)
    suspend fun delete(id: Long)
}
