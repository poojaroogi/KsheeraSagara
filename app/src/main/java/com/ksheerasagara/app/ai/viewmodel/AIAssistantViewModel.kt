package com.ksheerasagara.app.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksheerasagara.app.ai.model.ChatMessage
import com.ksheerasagara.app.ai.model.MessageAuthor
import com.ksheerasagara.app.ai.repository.OpenAIRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AIAssistantUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null,
    val lastFailedPrompt: String? = null
)

class AIAssistantViewModel(
    private val repository: OpenAIRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AIAssistantUiState())
    val uiState: StateFlow<AIAssistantUiState> = _uiState

    fun updateInput(value: String) {
        _uiState.update { it.copy(input = value, errorMessage = null) }
    }

    fun sendCurrentMessage() {
        sendPrompt(_uiState.value.input)
    }

    fun sendPrompt(rawPrompt: String, appendUserMessage: Boolean = true) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank()) {
            _uiState.update { it.copy(snackbarMessage = "Please type a question first") }
            return
        }
        if (_uiState.value.isLoading) return

        val currentMessages = _uiState.value.messages
        val apiHistory = if (
            !appendUserMessage &&
            currentMessages.lastOrNull()?.author == MessageAuthor.USER &&
            currentMessages.lastOrNull()?.content == prompt
        ) {
            currentMessages.dropLast(1)
        } else {
            currentMessages
        }
        val userMessage = ChatMessage(content = prompt, author = MessageAuthor.USER)
        _uiState.update {
            it.copy(
                messages = if (appendUserMessage) currentMessages + userMessage else currentMessages,
                input = "",
                isLoading = true,
                errorMessage = null,
                lastFailedPrompt = null
            )
        }

        viewModelScope.launch {
            repository.askDairyAssistant(apiHistory, prompt)
                .onSuccess { answer ->
                    _uiState.update {
                        it.copy(
                            messages = it.messages + ChatMessage(content = answer, author = MessageAuthor.ASSISTANT),
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Something went wrong. Please retry.",
                            lastFailedPrompt = prompt
                        )
                    }
                }
        }
    }

    fun retryLastMessage() {
        _uiState.value.lastFailedPrompt?.let { sendPrompt(it, appendUserMessage = false) }
    }

    fun toggleFavorite(id: Long) {
        _uiState.update { state ->
            state.copy(messages = state.messages.map { if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it })
        }
    }

    fun showVoiceComingSoon() {
        _uiState.update { it.copy(snackbarMessage = "Voice assistant coming soon") }
    }

    fun showCopied() {
        _uiState.update { it.copy(snackbarMessage = "Response copied") }
    }

    fun showShared() {
        _uiState.update { it.copy(snackbarMessage = "Opening share options") }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
