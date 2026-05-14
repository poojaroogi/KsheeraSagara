package com.ksheerasagara.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUser(
    val id: String,
    val email: String,
    val displayName: String,
    val mobileNumber: String = "",
    val location: String = "",
    val photoUrl: String? = null,
    val provider: String
)

class AuthRepository(context: Context) {
    private val prefs = context.getSharedPreferences("ksheera_auth", Context.MODE_PRIVATE)
    private val _user = MutableStateFlow(loadUser())
    val user: StateFlow<AuthUser?> = _user.asStateFlow()

    fun signIn(user: AuthUser) {
        val saved = loadUser()
        val profile = if (saved?.id == user.id) {
            user.copy(
                mobileNumber = user.mobileNumber.ifBlank { saved.mobileNumber },
                location = user.location.ifBlank { saved.location }
            )
        } else {
            user
        }
        prefs.edit()
            .putString(KEY_ID, profile.id)
            .putString(KEY_EMAIL, profile.email)
            .putString(KEY_NAME, profile.displayName)
            .putString(KEY_MOBILE, profile.mobileNumber)
            .putString(KEY_LOCATION, profile.location)
            .putString(KEY_PHOTO, profile.photoUrl)
            .putString(KEY_PROVIDER, profile.provider)
            .apply()
        _user.value = profile
    }

    fun updateProfile(displayName: String, mobileNumber: String, location: String) {
        val current = _user.value ?: return
        signIn(
            current.copy(
                displayName = displayName.trim().ifBlank { current.displayName },
                mobileNumber = mobileNumber.trim(),
                location = location.trim()
            )
        )
    }

    fun signOut() {
        prefs.edit().clear().apply()
        _user.value = null
    }

    private fun loadUser(): AuthUser? {
        val id = prefs.getString(KEY_ID, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        return AuthUser(
            id = id,
            email = email,
            displayName = prefs.getString(KEY_NAME, null).orEmpty().ifBlank { email.substringBefore('@') },
            mobileNumber = prefs.getString(KEY_MOBILE, null).orEmpty(),
            location = prefs.getString(KEY_LOCATION, null).orEmpty(),
            photoUrl = prefs.getString(KEY_PHOTO, null),
            provider = prefs.getString(KEY_PROVIDER, null).orEmpty().ifBlank { "local" }
        )
    }

    private companion object {
        const val KEY_ID = "id"
        const val KEY_EMAIL = "email"
        const val KEY_NAME = "name"
        const val KEY_MOBILE = "mobile"
        const val KEY_LOCATION = "location"
        const val KEY_PHOTO = "photo"
        const val KEY_PROVIDER = "provider"
    }
}
