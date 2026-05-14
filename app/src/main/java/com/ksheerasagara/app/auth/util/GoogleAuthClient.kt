package com.ksheerasagara.app.auth.util

import android.content.Context
import android.util.Base64
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.security.SecureRandom

data class GoogleAuthPayload(
    val idToken: String,
    val displayName: String?,
    val email: String?,
    val photoUrl: String?
)

class GoogleAuthClient(private val context: Context) {
    private val credentialManager = CredentialManager.create(context)

    suspend fun signIn(webClientId: String): Result<GoogleAuthPayload> = runCatching {
        require(webClientId.isNotBlank() && webClientId != PLACEHOLDER_CLIENT_ID) {
            "Add your Firebase Web Client ID to strings.xml before using Google sign-in."
        }
        val googleOption = GetSignInWithGoogleOption.Builder(webClientId)
            .setNonce(nonce())
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()
        val credential = credentialManager.getCredential(context, request).credential
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val token = GoogleIdTokenCredential.createFrom(credential.data)
            GoogleAuthPayload(
                idToken = token.idToken,
                displayName = token.displayName,
                email = token.id,
                photoUrl = token.profilePictureUri?.toString()
            )
        } else {
            error("Google sign-in did not return a valid token.")
        }
    }.recoverCatching { throwable ->
        when (throwable) {
            is GoogleIdTokenParsingException -> error("Google sign-in response could not be read.")
            is NoCredentialException -> error("No Google account is available on this device. Add a Google account or use an emulator with Google Play.")
            is GetCredentialException -> error(throwable.message ?: "Google sign-in cancelled.")
            else -> throw throwable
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
