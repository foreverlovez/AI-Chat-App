package com.phoneapp.aichat.ui.screen.model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.domain.repository.ConversationRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ModelManageViewModel @Inject constructor(
    private val repository: ModelConnectionRepository,
    private val conversationRepository: ConversationRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val modelId: Long = savedStateHandle["modelId"] ?: -1L

    val models: StateFlow<List<ModelConnectionEntity>> =
        repository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _editingModel = MutableStateFlow<ModelConnectionEntity?>(null)
    val editingModel: StateFlow<ModelConnectionEntity?> = _editingModel.asStateFlow()

    init {
        if (modelId != -1L) {
            viewModelScope.launch {
                _editingModel.value = repository.getById(modelId)
            }
        }
    }

    fun saveModel(
        name: String,
        baseUrl: String,
        apiKey: String,
        modelName: String,
        existingId: Long?,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            if (existingId != null && existingId != -1L) {
                repository.update(
                    ModelConnectionEntity(
                        id = existingId,
                        name = name,
                        baseUrl = baseUrl.trimEnd('/'),
                        apiKey = apiKey,
                        modelName = modelName
                    )
                )
            } else {
                repository.save(
                    ModelConnectionEntity(
                        name = name,
                        baseUrl = baseUrl.trimEnd('/'),
                        apiKey = apiKey,
                        modelName = modelName
                    )
                )
            }
            onDone()
        }
    }

    fun deleteModel(id: Long) {
        viewModelScope.launch { repository.delete(id) }
    }

    suspend fun hasConversationsForModel(modelId: Long): Boolean {
        val conversations = conversationRepository.getAll().first()
        return conversations.any { it.modelConnectionId == modelId }
    }
}
