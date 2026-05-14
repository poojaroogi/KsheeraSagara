package com.ksheerasagara.app.auth.model

data class AuthResult<T>(
    val data: T? = null,
    val errorMessage: String? = null
) {
    val isSuccess: Boolean get() = data != null && errorMessage == null
}
