package com.phoneapp.aichat.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phoneapp.aichat.data.local.entity.ModelConnectionEntity
import com.phoneapp.aichat.data.local.entity.PersonaEntity
import com.phoneapp.aichat.domain.repository.MessageRepository
import com.phoneapp.aichat.domain.repository.ModelConnectionRepository
import com.phoneapp.aichat.domain.repository.PersonaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val messageRepository: MessageRepository,
    private val modelConnectionRepository: ModelConnectionRepository,
    private val personaRepository: PersonaRepository
) : ViewModel() {

    val models: StateFlow<List<ModelConnectionEntity>> =
        modelConnectionRepository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personas: StateFlow<List<PersonaEntity>> =
        personaRepository.getAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearAllMessages(onDone: () -> Unit) {
        viewModelScope.launch {
            messageRepository.deleteAll()
            onDone()
        }
    }

    fun deleteModel(id: Long) {
        viewModelScope.launch { modelConnectionRepository.delete(id) }
    }

    fun addPersona(name: String, emoji: String, systemPrompt: String) {
        viewModelScope.launch {
            personaRepository.save(PersonaEntity(name = name, emoji = emoji, systemPrompt = systemPrompt))
        }
    }

    fun updatePersona(id: Long, name: String, emoji: String, systemPrompt: String) {
        viewModelScope.launch {
            personaRepository.update(PersonaEntity(id = id, name = name, emoji = emoji, systemPrompt = systemPrompt))
        }
    }

    fun deletePersona(id: Long) {
        viewModelScope.launch { personaRepository.delete(id) }
    }
}
