package com.phoneapp.aichat.data.remote.dto

data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val stream: Boolean = true
)

data class ChatMessage(
    val role: String,
    val content: Any
)

fun textMessage(role: String, text: String): ChatMessage =
    ChatMessage(role = role, content = text)

fun multimodalMessage(role: String, text: String, base64Images: List<String>): ChatMessage {
    val parts = mutableListOf<Map<String, Any>>()
    parts.add(mapOf("type" to "text", "text" to text))
    for (base64 in base64Images) {
        parts.add(mapOf("type" to "image_url", "image_url" to mapOf("url" to "data:image/jpeg;base64,$base64")))
    }
    return ChatMessage(role = role, content = parts)
}
