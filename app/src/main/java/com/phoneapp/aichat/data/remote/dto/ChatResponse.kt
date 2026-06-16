package com.phoneapp.aichat.data.remote.dto

data class ChatResponse(
    val id: String?,
    val choices: List<Choice>?
)

data class Choice(
    val delta: Delta?,
    val message: Delta?
)

data class Delta(
    val content: String?,
    val role: String?
)
