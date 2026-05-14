package com.ksheerasagara.app.auth.model

data class AuthUser(
    val id: String,
    val email: String,
    val displayName: String,
    val mobileNumber: String = "",
    val location: String = "",
    val photoUrl: String? = null,
    val provider: String
)

sealed interface AuthStatus {
    data object Loading : AuthStatus
    data object SignedOut : AuthStatus
    data class SignedIn(val user: AuthUser) : AuthStatus
}

data class AuthUiState(
    val authStatus: AuthStatus = AuthStatus.Loading,
    val isLoading: Boolean = false,
    val snackbarMessage: String? = null
)
