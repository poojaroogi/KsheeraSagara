package com.ksheerasagara.app.auth

import android.content.Context
import android.util.Base64
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.ksheerasagara.app.data.AuthUser
import java.security.SecureRandom

class GoogleAuthClient(private val context: Context) {
    private val credentialManager = CredentialManager.create(context)

    suspend fun signIn(webClientId: String): AuthUser {
        if (webClientId.isBlank() || webClientId == PLACEHOLDER_CLIENT_ID) {
            error("Add your Google Web Client ID in strings.xml before using Google sign-in.")
        }

        val googleOption = GetSignInWithGoogleOption.Builder(webClientId)
            .setNonce(nonce())
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        return try {
            val credential = credentialManager.getCredential(context, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleUser = GoogleIdTokenCredential.createFrom(credential.data)
                AuthUser(
                    id = googleUser.id,
                    email = googleUser.id,
                    displayName = googleUser.displayName.orEmpty().ifBlank { googleUser.id.substringBefore('@') },
                    photoUrl = googleUser.profilePictureUri?.toString(),
                    provider = "google"
                )
            } else {
                error("Google sign-in did not return a Google ID token.")
            }
        } catch (exception: GoogleIdTokenParsingException) {
            error("Google sign-in response could not be read.")
        } catch (exception: GetCredentialException) {
            error(exception.message ?: "Google sign-in was cancelled.")
        }
    }

    suspend fun signOut() {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }

    private fun nonce(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private companion object {
        const val PLACEHOLDER_CLIENT_ID = "REPLACE_WITH_GOOGLE_WEB_CLIENT_ID"
    }
}
