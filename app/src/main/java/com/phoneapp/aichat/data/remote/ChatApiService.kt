package com.phoneapp.aichat.data.remote

import com.phoneapp.aichat.data.remote.dto.ChatRequest
import com.phoneapp.aichat.data.remote.dto.ChatResponse
import retrofit2.http.*

interface ChatApiService {
    @POST("v1/chat/completions")
    suspend fun chatCompletions(
        @Header("Authorization") auth: String,
        @Body request: ChatRequest
    ): ChatResponse
}
