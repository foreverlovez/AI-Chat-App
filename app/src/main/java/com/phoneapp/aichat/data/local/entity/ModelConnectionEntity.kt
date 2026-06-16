package com.phoneapp.aichat.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "model_connections")
data class ModelConnectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val baseUrl: String,
    val apiKey: String,
    val modelName: String,
    val createdAt: Long = System.currentTimeMillis()
)
