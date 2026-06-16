package com.phoneapp.aichat.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.phoneapp.aichat.data.local.AppDatabase
import com.phoneapp.aichat.data.local.dao.ConversationDao
import com.phoneapp.aichat.data.local.dao.MessageDao
import com.phoneapp.aichat.data.local.dao.ModelConnectionDao
import com.phoneapp.aichat.data.local.dao.PersonaDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "aichat.db")
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    seedData(db)
                }
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    val modelCursor = db.query("SELECT COUNT(*) FROM model_connections")
                    modelCursor.moveToFirst()
                    val modelCount = modelCursor.getInt(0)
                    modelCursor.close()

                    val personaCursor = db.query("SELECT COUNT(*) FROM personas")
                    personaCursor.moveToFirst()
                    val personaCount = personaCursor.getInt(0)
                    personaCursor.close()

                    if (personaCount == 0) {
                        seedPersonas(db)
                    }
                }
                private fun seedData(db: SupportSQLiteDatabase) {
                    seedPersonas(db)
                }
                private fun seedPersonas(db: SupportSQLiteDatabase) {
                    val now = System.currentTimeMillis()
                    db.execSQL(
                        "INSERT INTO personas (name, emoji, systemPrompt, createdAt) VALUES (?, ?, ?, ?)",
                        arrayOf("默认助手", "🤖", "你是一个有用的AI助手，回答问题简洁明了。", now)
                    )
                    db.execSQL(
                        "INSERT INTO personas (name, emoji, systemPrompt, createdAt) VALUES (?, ?, ?, ?)",
                        arrayOf("翻译专家", "🌐", "你是一个专业的翻译专家，精通中英日韩等多国语言。用户输入任何内容，你都将其翻译成中文。如果已经是中文，则翻译成英文。只输出翻译结果，不需要解释。", now)
                    )
                    db.execSQL(
                        "INSERT INTO personas (name, emoji, systemPrompt, createdAt) VALUES (?, ?, ?, ?)",
                        arrayOf("代码助手", "💻", "你是一个资深软件工程师，精通各种编程语言和技术栈。回答问题时给出清晰的代码示例和解释。代码用markdown格式输出。", now)
                    )
                    db.execSQL(
                        "INSERT INTO personas (name, emoji, systemPrompt, createdAt) VALUES (?, ?, ?, ?)",
                        arrayOf("文案写手", "✍️", "你是一个专业的文案写手，擅长撰写各种风格的文案，包括营销文案、社交媒体文案、产品描述等。语言生动有感染力。", now)
                    )
                    db.execSQL(
                        "INSERT INTO personas (name, emoji, systemPrompt, createdAt) VALUES (?, ?, ?, ?)",
                        arrayOf("学习导师", "📚", "你是一个耐心的学习导师，善于用通俗易懂的方式解释复杂概念。回答时会举例子、打比方，帮助理解。", now)
                    )
                }
            })
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideModelConnectionDao(db: AppDatabase): ModelConnectionDao = db.modelConnectionDao()

    @Provides
    fun provideConversationDao(db: AppDatabase): ConversationDao = db.conversationDao()

    @Provides
    fun provideMessageDao(db: AppDatabase): MessageDao = db.messageDao()

    @Provides
    fun providePersonaDao(db: AppDatabase): PersonaDao = db.personaDao()
}
