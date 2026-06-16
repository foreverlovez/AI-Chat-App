package com.phoneapp.aichat.ui.screen.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoneapp.aichat.data.local.entity.ConversationEntity
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.data.local.entity.PersonaEntity
import com.phoneapp.aichat.domain.repository.ConversationRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import com.phoneapp.aichat.domain.repository.PersonaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversationListViewModel @Inject constructor(
    private val conversationRepository: ConversationRepository,
    private val modelConnectionRepository: ModelConnectionRepository,
    private val personaRepository: PersonaRepository
) : ViewModel() {

    val conversations: StateFlow<List<ConversationEntity>> =
        conversationRepository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val models: StateFlow<List<ModelConnectionEntity>> =
        modelConnectionRepository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personas: StateFlow<List<PersonaEntity>> =
        personaRepository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createConversation(title: String, modelConnectionId: Long, personaId: Long = 0, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val id = conversationRepository.create(title, modelConnectionId, personaId)
            onCreated(id)
        }
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch { conversationRepository.delete(id) }
    }

    fun renameConversation(id: Long, newTitle: String) {
        viewModelScope.launch { conversationRepository.updateTitle(id, newTitle) }
    }
}
