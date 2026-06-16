package com.phoneapp.aichat.data.local.dao

import androidx.room.*
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ModelConnectionDao {
    @Query("SELECT * FROM model_connections ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ModelConnectionEntity>>

    @Query("SELECT * FROM model_connections WHERE id = :id")
    suspend fun getById(id: Long): ModelConnectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ModelConnectionEntity): Long

    @Update
    suspend fun update(entity: ModelConnectionEntity)

    @Query("DELETE FROM model_connections WHERE id = :id")
    suspend fun deleteById(id: Long)
}
