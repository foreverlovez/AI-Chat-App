package com.phoneapp.aichat.di

import com.phoneapp.aichat.data.local.dao.ConversationDao
import com.phoneapp.aichat.data.local.dao.MessageDao
import com.phoneapp.aichat.data.local.dao.ModelConnectionDao
import com.phoneapp.aichat.data.local.dao.PersonaDao
import com.phoneapp.aichat.data.remote.SseStreamParser
import com.phoneapp.aichat.data.repository.ConversationRepositoryImpl
import com.phoneapp.aichat.data.repository.MessageRepositoryImpl
import com.phoneapp.aichat.data.repository.ModelConnectionRepositoryImpl
import com.phoneapp.aichat.data.repository.PersonaRepositoryImpl
import com.phoneapp.aichat.domain.repository.ConversationRepository
import com.phoneapp.aichat.domain.repository.MessageRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import com.phoneapp.aichat.domain.repository.PersonaRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideSseStreamParser(client: OkHttpClient): SseStreamParser = SseStreamParser(client)

    @Provides
    @Singleton
    fun provideConversationRepository(dao: ConversationDao): ConversationRepository =
        ConversationRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideMessageRepository(dao: MessageDao): MessageRepository =
        MessageRepositoryImpl(dao)

    @Provides
    @Singleton
    fun provideModelConnectionRepository(dao: ModelConnectionDao): ModelConnectionRepository =
        ModelConnectionRepositoryImpl(dao)

    @Provides
    @Singleton
    fun providePersonaRepository(dao: PersonaDao): PersonaRepository =
        PersonaRepositoryImpl(dao)
}
