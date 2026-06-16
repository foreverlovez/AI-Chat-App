package com.phoneapp.aichat.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.phoneapp.aichat.data.local.entity.MessageEntity
import com.phoneapp.aichat.data.remote.SseStreamParser
import com.phoneapp.aichat.data.remote.dto.ChatRequest
import com.phoneapp.aichat.data.remote.dto.multimodalMessage
import com.phoneapp.aichat.data.remote.dto.textMessage
import com.phoneapp.aichat.domain.repository.ConversationRepository
import com.phoneapp.aichat.domain.repository.MessageRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import com.phoneapp.aichat.domain.repository.PersonaRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val messageRepository: MessageRepository,
    private val conversationRepository: ConversationRepository,
    private val modelConnectionRepository: ModelConnectionRepository,
    private val personaRepository: PersonaRepository,
    private val sseStreamParser: SseStreamParser
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _activeStreams = MutableStateFlow<Map<Long, StreamState>>(emptyMap())
    val activeStreams: StateFlow<Map<Long, StreamState>> = _activeStreams.asStateFlow()

    fun saveImageToLocal(uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri)
        val dir = File(context.filesDir, "chat_images")
        dir.mkdirs()
        val file = File(dir, "${UUID.randomUUID()}.jpg")
        inputStream?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        return file.absolutePath
    }

    fun sendMessage(conversationId: Long, modelConnectionId: Long, content: String, imagePaths: List<String> = emptyList()) {
        val currentState = _activeStreams.value[conversationId]
        if (currentState?.isStreaming == true) return

        scope.launch {
            // 先校验模型配置
            val conn = modelConnectionRepository.getById(modelConnectionId)
            if (conn == null) {
                updateState(conversationId) { it.copy(error = "模型连接不存在，请先配置模型") }
                return@launch
            }
            if (conn.baseUrl.isBlank() || conn.apiKey.isBlank() || conn.modelName.isBlank()) {
                updateState(conversationId) { it.copy(error = "模型配置不完整，请检查 Base URL、API Key 和模型名称") }
                return@launch
            }

            // 校验通过后再保存消息
            for (path in imagePaths) {
                messageRepository.addMessage(conversationId, "user", "", path, "")
            }
            if (content.isNotBlank()) {
                messageRepository.addMessage(conversationId, "user", content, "", "")
            }
            conversationRepository.touch(conversationId)

            if (content.trim() == "/newchat") {
                messageRepository.addMessage(conversationId, "assistant", "已开启新对话，之前的消息不会发送给模型。", "", "")
                conversationRepository.touch(conversationId)
                return@launch
            }

            updateState(conversationId) { it.copy(isStreaming = true, content = "", error = null) }

            try {
                val conversation = conversationRepository.getById(conversationId)
                val persona = if (conversation?.personaId != null && conversation.personaId > 0) {
                    personaRepository.getById(conversation.personaId)
                } else null

                val allMessages = messageRepository.getByConversationId(conversationId).first()
                val lastNewChatIndex = allMessages.indexOfLast { it.content.trim() == "/newchat" }
                val relevantMessages = if (lastNewChatIndex >= 0) allMessages.drop(lastNewChatIndex + 1) else allMessages
                val history = relevantMessages.filter { it.content.trim() != "/newchat" || it.imagePaths.isNotBlank() }
                    .map { msg -> buildChatMessage(msg) }

                if (history.isEmpty()) {
                    updateState(conversationId) { StreamState() }
                    return@launch
                }

                val finalHistory = if (persona != null && persona.systemPrompt.isNotBlank()) {
                    listOf(com.phoneapp.aichat.data.remote.dto.textMessage("system", persona.systemPrompt)) + history
                } else {
                    history
                }

                val request = ChatRequest(model = conn.modelName, messages = finalHistory, stream = true)
                val fullContent = StringBuilder()

                sseStreamParser.streamChat(conn.baseUrl, conn.apiKey, request).collect { chunk ->
                    fullContent.append(chunk)
                    updateState(conversationId) { it.copy(content = fullContent.toString()) }
                }

                if (fullContent.isNotEmpty()) {
                    messageRepository.addMessage(conversationId, "assistant", fullContent.toString())
                    conversationRepository.touch(conversationId)
                }
            } catch (e: Exception) {
                val streamed = _activeStreams.value[conversationId]?.content ?: ""
                if (streamed.isNotEmpty()) {
                    messageRepository.addMessage(conversationId, "assistant", streamed)
                }
                updateState(conversationId) { it.copy(error = e.message ?: "请求失败") }
            } finally {
                updateState(conversationId) { StreamState() }
            }
        }
    }

    private fun buildChatMessage(msg: MessageEntity): com.phoneapp.aichat.data.remote.dto.ChatMessage {
        val imgPaths = msg.imagePaths.split(",").filter { it.isNotBlank() }
        return if (imgPaths.isEmpty()) {
            textMessage(msg.role, msg.content)
        } else {
            val base64Images = imgPaths.mapNotNull { path ->
                try {
                    val file = File(path)
                    if (file.exists()) {
                        val bitmap = BitmapFactory.decodeFile(path)
                        bitmapToBase64(bitmap)
                    } else null
                } catch (_: Exception) { null }
            }
            multimodalMessage(msg.role, msg.content, base64Images)
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val maxDim = 1024
        val scale = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        } else bitmap
        val stream = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    }

    fun isStreaming(conversationId: Long): Boolean =
        _activeStreams.value[conversationId]?.isStreaming == true

    private fun updateState(conversationId: Long, transform: (StreamState) -> StreamState) {
        _activeStreams.value = _activeStreams.value.toMutableMap().apply {
            this[conversationId] = transform(this[conversationId] ?: StreamState())
        }
    }
}

data class StreamState(
    val isStreaming: Boolean = false,
    val content: String = "",
    val error: String? = null
)
