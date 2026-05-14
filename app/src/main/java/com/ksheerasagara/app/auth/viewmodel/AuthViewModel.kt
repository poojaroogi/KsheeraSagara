package com.ksheerasagara.app.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksheerasagara.app.auth.model.AuthStatus
import com.ksheerasagara.app.auth.model.AuthUiState
import com.ksheerasagara.app.auth.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.restoreSessionIfPossible()
        }
        viewModelScope.launch {
            repository.observeAuthState().collectLatest { user ->
                _uiState.update {
                    it.copy(
                        authStatus = user?.let(AuthStatus::SignedIn) ?: AuthStatus.SignedOut,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun login(email: String, password: String) {
        launchAuthAction { repository.login(email, password).errorMessage ?: "Welcome back." }
    }

    fun signup(name: String, email: String, password: String, confirmPassword: String) {
        if (password != confirmPassword) {
            showMessage("Passwords do not match.")
            return
        }
        launchAuthAction { repository.signup(name, email, password).errorMessage ?: "Account created successfully." }
    }

    fun signInWithGoogle() {
        launchAuthAction { repository.signInWithGoogle().errorMessage ?: "Signed in with Google." }
    }

    fun sendPasswordReset(email: String) {
        launchAuthAction { repository.resetPassword(email).errorMessage ?: "Password reset email sent." }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.logout()
            _uiState.update { it.copy(isLoading = false, snackbarMessage = "Logged out.") }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun launchAuthAction(block: suspend () -> String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val message = block()
            _uiState.update { it.copy(isLoading = false, snackbarMessage = message) }
        }
    }

    private fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }
}
