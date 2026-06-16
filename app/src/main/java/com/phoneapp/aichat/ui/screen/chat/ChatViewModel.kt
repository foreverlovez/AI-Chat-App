package com.phoneapp.aichat.ui.screen.chat

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.data.local.entity.MessageEntity
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.data.local.entity.PersonaEntity
import com.phoneapp.aichat.domain.repository.ConversationRepository
import com.phoneapp.aichat.domain.repository.MessageRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import com.phoneapp.aichat.domain.repository.PersonaRepository
import com.phoneapp.aichat.service.ChatService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val messageRepository: MessageRepository,
    private val conversationRepository: ConversationRepository,
    private val modelConnectionRepository: ModelConnectionRepository,
    private val personaRepository: PersonaRepository,
    private val chatService: ChatService
) : ViewModel() {

    private val conversationId: Long = savedStateHandle["conversationId"]!!
    private val modelConnectionId: Long = savedStateHandle["modelConnectionId"]!!

    val messages: StateFlow<List<MessageEntity>> =
        messageRepository.getByConversationId(conversationId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _modelConnection = MutableStateFlow<ModelConnectionEntity?>(null)
    val modelConnection: StateFlow<ModelConnectionEntity?> = _modelConnection.asStateFlow()

    private val _conversation = MutableStateFlow<ConversationEntity?>(null)
    val conversation: StateFlow<ConversationEntity?> = _conversation.asStateFlow()

    private val _persona = MutableStateFlow<PersonaEntity?>(null)
    val persona: StateFlow<PersonaEntity?> = _persona.asStateFlow()

    private val streamState: StateFlow<com.phoneapp.aichat.service.StreamState> =
        chatService.activeStreams.map { it[conversationId] ?: com.phoneapp.aichat.service.StreamState() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.phoneapp.aichat.service.StreamState())

    val isStreaming: StateFlow<Boolean> = streamState.map { it.isStreaming }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val streamingContent: StateFlow<String> = streamState.map { it.content }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val error: StateFlow<String?> = streamState.map { it.error }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _pendingImages = MutableStateFlow<List<Uri>>(emptyList())
    val pendingImages: StateFlow<List<Uri>> = _pendingImages.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    val models: StateFlow<List<ModelConnectionEntity>> =
        modelConnectionRepository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personas: StateFlow<List<PersonaEntity>> =
        personaRepository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    companion object {
        const val MAX_IMAGES = Int.MAX_VALUE
    }

    init {
        viewModelScope.launch {
            _modelConnection.value = modelConnectionRepository.getById(modelConnectionId)
            _conversation.value = conversationRepository.getById(conversationId)
            _conversation.value?.personaId?.let { pid ->
                if (pid > 0) {
                    _persona.value = personaRepository.getById(pid)
                }
            }
        }
    }

    fun createConversation(title: String, modelId: Long, personaId: Long = 0, onCreated: (Long, Long) -> Unit) {
        viewModelScope.launch {
            val id = conversationRepository.create(title, modelId, personaId)
            onCreated(id, modelId)
        }
    }

    fun addImage(uri: Uri) {
        if (_pendingImages.value.size < MAX_IMAGES) {
            _pendingImages.value = _pendingImages.value + uri
        }
    }

    fun removeImage(index: Int) {
        _pendingImages.value = _pendingImages.value.toMutableList().apply { removeAt(index) }
    }

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    fun sendMessage() {
        val content = _inputText.value.trim()
        val images = _pendingImages.value

        // 先清空（如果发送失败会恢复）
        _pendingImages.value = emptyList()
        _inputText.value = ""

        val savedPaths = images.map { uri -> chatService.saveImageToLocal(uri) }
        chatService.sendMessage(conversationId, modelConnectionId, content, savedPaths)
    }

    fun clearError() {
        // error is managed by ChatService
    }
}
