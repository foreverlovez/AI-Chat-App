package com.phoneapp.aichat.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.phoneapp.aichat.data.local.dao.ConversationDao
import com.phoneapp.aichat.data.local.dao.MessageDao
import com.phoneapp.aichat.data.local.dao.ModelConnectionDao
import com.phoneapp.aichat.data.local.dao.PersonaDao
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.data.local.entity.MessageEntity
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.data.local.entity.PersonaEntity

@Database(
    entities = [ModelConnectionEntity::class, ConversationEntity::class, MessageEntity::class, PersonaEntity::class],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun modelConnectionDao(): ModelConnectionDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun personaDao(): PersonaDao
}
