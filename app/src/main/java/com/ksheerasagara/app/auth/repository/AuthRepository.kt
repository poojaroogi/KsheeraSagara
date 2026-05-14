package com.ksheerasagara.app.auth.repository

import android.content.Context
import androidx.core.util.PatternsCompat
import com.ksheerasagara.app.auth.model.AuthResult
import com.ksheerasagara.app.auth.model.AuthUser
import com.ksheerasagara.app.auth.util.FirebaseInitializer
import com.ksheerasagara.app.auth.util.GoogleAuthClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.security.MessageDigest
import java.util.UUID
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class AuthRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("ksheera_auth_profile", Context.MODE_PRIVATE)
    private val localAccounts = context.getSharedPreferences("ksheera_local_auth_accounts", Context.MODE_PRIVATE)
    private val googleAuthClient = GoogleAuthClient(context)
    private val _user = MutableStateFlow(loadSession()?.user)
    val user: StateFlow<AuthUser?> = _user.asStateFlow()

    fun observeAuthState(): StateFlow<AuthUser?> = user
    fun getCurrentUser(): AuthUser? = _user.value

    suspend fun restoreSessionIfPossible() {
        val session = loadSession() ?: return
        if (session.refreshToken.isBlank()) return
        val apiKey = apiKey() ?: return
        runCatching {
            val refreshed = refreshToken(apiKey, session.refreshToken)
            val profile = lookupProfile(apiKey, refreshed.idToken)
            saveSession(
                user = session.user.copy(
                    id = profile.optString("localId", session.user.id),
                    email = profile.optString("email", session.user.email),
                    displayName = profile.optString("displayName", session.user.displayName).ifBlank { session.user.displayName },
                    photoUrl = profile.optString("photoUrl").takeIf { it.isNotBlank() } ?: session.user.photoUrl
                ),
                idToken = refreshed.idToken,
                refreshToken = refreshed.refreshToken
            )
        }.onFailure {
            clearSession()
        }
    }

    suspend fun login(email: String, password: String): AuthResult<AuthUser> = withContext(Dispatchers.IO) {
        val apiKey = apiKey() ?: return@withContext localLogin(email, password)
        runCatching {
            validateEmail(email)
            require(password.length >= 6) { "Password must be at least 6 characters." }
            val json = postJson(
                "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=$apiKey",
                JSONObject()
                    .put("email", email.trim())
                    .put("password", password)
                    .put("returnSecureToken", true)
            )
            val user = parseUser(json, provider = "password")
            saveSession(user, json.optString("idToken"), json.optString("refreshToken"))
            user
        }.fold(
            onSuccess = { AuthResult(data = it) },
            onFailure = { AuthResult(errorMessage = mapAuthError(it)) }
        )
    }

    suspend fun signup(name: String, email: String, password: String): AuthResult<AuthUser> = withContext(Dispatchers.IO) {
        val apiKey = apiKey() ?: return@withContext localSignup(name, email, password)
        runCatching {
            validateEmail(email)
            require(name.trim().isNotBlank()) { "Full name is required." }
            require(password.length >= 6) { "Password must be at least 6 characters." }
            val created = postJson(
                "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey",
                JSONObject()
                    .put("email", email.trim())
                    .put("password", password)
                    .put("returnSecureToken", true)
            )
            val updated = postJson(
                "https://identitytoolkit.googleapis.com/v1/accounts:update?key=$apiKey",
                JSONObject()
                    .put("idToken", created.getString("idToken"))
                    .put("displayName", name.trim())
                    .put("returnSecureToken", true)
            )
            val user = parseUser(updated, provider = "password")
            saveSession(user, updated.optString("idToken"), updated.optString("refreshToken"))
            user
        }.fold(
            onSuccess = { AuthResult(data = it) },
            onFailure = { AuthResult(errorMessage = mapAuthError(it)) }
        )
    }

    suspend fun signInWithGoogle(): AuthResult<AuthUser> = withContext(Dispatchers.IO) {
        val apiKey = apiKey() ?: return@withContext AuthResult(errorMessage = firebaseConfigError())
        val webClientIdRes = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        val webClientId = if (webClientIdRes == 0) "" else context.getString(webClientIdRes)
        val payload = googleAuthClient.signIn(webClientId).getOrElse { return@withContext AuthResult(errorMessage = it.message ?: "Google sign-in failed.") }
        runCatching {
            val json = postJson(
                "https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key=$apiKey",
                JSONObject()
                    .put("postBody", "id_token=${payload.idToken}&providerId=google.com")
                    .put("requestUri", "http://localhost")
                    .put("returnSecureToken", true)
                    .put("returnIdpCredential", true)
            )
            val user = parseUser(json, provider = "google.com").copy(
                displayName = payload.displayName.orEmpty().ifBlank { json.optString("displayName") }.ifBlank { json.optString("email").substringBefore('@') },
                photoUrl = payload.photoUrl ?: json.optString("photoUrl").takeIf { it.isNotBlank() }
            )
            saveSession(user, json.optString("idToken"), json.optString("refreshToken"))
            user
        }.fold(
            onSuccess = { AuthResult(data = it) },
            onFailure = { AuthResult(errorMessage = mapAuthError(it)) }
        )
    }

    suspend fun logout() {
        withContext(Dispatchers.IO) {
            clearSession()
            runCatching { googleAuthClient.signOut() }
        }
    }

    suspend fun resetPassword(email: String): AuthResult<Unit> = withContext(Dispatchers.IO) {
        val apiKey = apiKey() ?: return@withContext AuthResult(errorMessage = "Password reset needs Firebase configuration.")
        runCatching {
            validateEmail(email)
            postJson(
                "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=$apiKey",
                JSONObject()
                    .put("requestType", "PASSWORD_RESET")
                    .put("email", email.trim())
            )
            Unit
        }.fold(
            onSuccess = { AuthResult(data = Unit) },
            onFailure = { AuthResult(errorMessage = mapAuthError(it)) }
        )
    }

    suspend fun updateProfile(displayName: String, mobileNumber: String, location: String): AuthResult<AuthUser> = withContext(Dispatchers.IO) {
        val session = loadSession() ?: return@withContext AuthResult(errorMessage = "Please login again.")
        val apiKey = apiKey() ?: return@withContext AuthResult(errorMessage = firebaseConfigError())
        runCatching {
            val updated = postJson(
                "https://identitytoolkit.googleapis.com/v1/accounts:update?key=$apiKey",
                JSONObject()
                    .put("idToken", session.idToken)
                    .put("displayName", displayName.trim().ifBlank { session.user.displayName })
                    .put("returnSecureToken", true)
            )
            val user = parseUser(updated, provider = session.user.provider).copy(
                mobileNumber = mobileNumber.trim(),
                location = location.trim(),
                photoUrl = session.user.photoUrl
            )
            saveSession(user, updated.optString("idToken"), updated.optString("refreshToken").ifBlank { session.refreshToken })
            user
        }.fold(
            onSuccess = { AuthResult(data = it) },
            onFailure = { AuthResult(errorMessage = mapAuthError(it)) }
        )
    }

    private fun apiKey(): String? = FirebaseInitializer.apiKey(context)

    private fun validateEmail(email: String) {
        require(PatternsCompat.EMAIL_ADDRESS.matcher(email.trim()).matches()) { "Enter a valid email address." }
    }

    private fun parseUser(json: JSONObject, provider: String): AuthUser =
        AuthUser(
            id = json.optString("localId"),
            email = json.optString("email"),
            displayName = json.optString("displayName").ifBlank { json.optString("email").substringBefore('@') },
            mobileNumber = prefs.getString(KEY_MOBILE, "").orEmpty(),
            location = prefs.getString(KEY_LOCATION, "").orEmpty(),
            photoUrl = json.optString("photoUrl").takeIf { it.isNotBlank() },
            provider = provider
        )

    private fun saveSession(user: AuthUser, idToken: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_ID, user.id)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_NAME, user.displayName)
            .putString(KEY_PHOTO, user.photoUrl)
            .putString(KEY_PROVIDER, user.provider)
            .putString(KEY_MOBILE, user.mobileNumber)
            .putString(KEY_LOCATION, user.location)
            .putString(KEY_ID_TOKEN, idToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
        _user.value = user
    }

    private fun clearSession() {
        prefs.edit().clear().apply()
        _user.value = null
    }

    private fun loadSession(): AuthSession? {
        val id = prefs.getString(KEY_ID, null) ?: return null
        val email = prefs.getString(KEY_EMAIL, null) ?: return null
        return AuthSession(
            user = AuthUser(
                id = id,
                email = email,
                displayName = prefs.getString(KEY_NAME, null).orEmpty().ifBlank { email.substringBefore('@') },
                mobileNumber = prefs.getString(KEY_MOBILE, "").orEmpty(),
                location = prefs.getString(KEY_LOCATION, "").orEmpty(),
                photoUrl = prefs.getString(KEY_PHOTO, null),
                provider = prefs.getString(KEY_PROVIDER, null).orEmpty().ifBlank { "firebase" }
            ),
            idToken = prefs.getString(KEY_ID_TOKEN, "").orEmpty(),
            refreshToken = prefs.getString(KEY_REFRESH_TOKEN, "").orEmpty()
        )
    }

    private suspend fun refreshToken(apiKey: String, refreshToken: String): RefreshedToken {
        val body = "grant_type=refresh_token&refresh_token=${URLEncoder.encode(refreshToken, "UTF-8")}"
        val json = postForm("https://securetoken.googleapis.com/v1/token?key=$apiKey", body)
        return RefreshedToken(
            idToken = json.getString("id_token"),
            refreshToken = json.getString("refresh_token")
        )
    }

    private suspend fun lookupProfile(apiKey: String, idToken: String): JSONObject {
        val json = postJson(
            "https://identitytoolkit.googleapis.com/v1/accounts:lookup?key=$apiKey",
            JSONObject().put("idToken", idToken)
        )
        val users = json.optJSONArray("users") ?: JSONArray()
        return users.optJSONObject(0) ?: JSONObject()
    }

    private fun postJson(endpoint: String, payload: JSONObject): JSONObject {
        val connection = openConnection(endpoint, "application/json")
        connection.outputStream.use { it.write(payload.toString().toByteArray()) }
        return readResponse(connection)
    }

    private fun postForm(endpoint: String, payload: String): JSONObject {
        val connection = openConnection(endpoint, "application/x-www-form-urlencoded")
        connection.outputStream.use { it.write(payload.toByteArray()) }
        return readResponse(connection)
    }

    private fun openConnection(endpoint: String, contentType: String): HttpURLConnection =
        (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doInput = true
            doOutput = true
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Content-Type", contentType)
        }

    private fun readResponse(connection: HttpURLConnection): JSONObject {
        val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
        val text = stream.bufferedReader().use { it.readText() }
        val json = JSONObject(text.ifBlank { "{}" })
        if (connection.responseCode !in 200..299) {
            val error = json.optJSONObject("error")
            throw IOException(error?.optString("message").orEmpty().ifBlank { "Authentication failed." })
        }
        return json
    }

    private fun mapAuthError(error: Throwable): String {
        val message = error.message.orEmpty()
        return when {
            message.contains("INVALID_EMAIL", true) -> "Invalid email address."
            message.contains("EMAIL_NOT_FOUND", true) -> "User not found."
            message.contains("INVALID_LOGIN_CREDENTIALS", true) -> "Wrong email or password."
            message.contains("OPERATION_NOT_ALLOWED", true) -> "Enable Email/Password in Firebase Console > Authentication > Sign-in method."
            message.contains("WEAK_PASSWORD", true) -> "Weak password. Use at least 6 characters."
            message.contains("EMAIL_EXISTS", true) -> "An account with this email already exists."
            message.contains("NETWORK", true) -> "Network issue. Check your internet and try again."
            message.contains("CREDENTIAL", true) -> "Google sign-in failed."
            else -> message.ifBlank { "Authentication failed. Please try again." }
        }
    }

    private fun firebaseConfigError(): String =
        "Firebase is not configured yet. Add google-services.json values or Firebase string resources."

    private fun localSignup(name: String, email: String, password: String): AuthResult<AuthUser> = runCatching {
        validateEmail(email)
        require(name.trim().isNotBlank()) { "Full name is required." }
        require(password.length >= 6) { "Password must be at least 6 characters." }
        val normalizedEmail = email.trim().lowercase()
        val key = localAccountKey(normalizedEmail)
        require(localAccounts.getString("${key}_email", null) == null) { "An account with this email already exists." }
        val salt = UUID.randomUUID().toString()
        val user = AuthUser(
            id = UUID.randomUUID().toString(),
            email = normalizedEmail,
            displayName = name.trim(),
            provider = "local"
        )
        localAccounts.edit()
            .putString("${key}_id", user.id)
            .putString("${key}_email", user.email)
            .putString("${key}_name", user.displayName)
            .putString("${key}_salt", salt)
            .putString("${key}_password", hashPassword(password, salt))
            .apply()
        saveSession(user, idToken = "", refreshToken = "")
        user
    }.fold(
        onSuccess = { AuthResult(data = it) },
        onFailure = { AuthResult(errorMessage = mapAuthError(it)) }
    )

    private fun localLogin(email: String, password: String): AuthResult<AuthUser> = runCatching {
        validateEmail(email)
        require(password.length >= 6) { "Password must be at least 6 characters." }
        val normalizedEmail = email.trim().lowercase()
        val key = localAccountKey(normalizedEmail)
        val storedEmail = localAccounts.getString("${key}_email", null) ?: error("User not found.")
        val salt = localAccounts.getString("${key}_salt", null).orEmpty()
        val passwordHash = localAccounts.getString("${key}_password", null).orEmpty()
        require(passwordHash == hashPassword(password, salt)) { "Wrong email or password." }
        val user = AuthUser(
            id = localAccounts.getString("${key}_id", null).orEmpty(),
            email = storedEmail,
            displayName = localAccounts.getString("${key}_name", null).orEmpty().ifBlank { storedEmail.substringBefore('@') },
            mobileNumber = prefs.getString(KEY_MOBILE, "").orEmpty(),
            location = prefs.getString(KEY_LOCATION, "").orEmpty(),
            photoUrl = prefs.getString(KEY_PHOTO, null),
            provider = "local"
        )
        saveSession(user, idToken = "", refreshToken = "")
        user
    }.fold(
        onSuccess = { AuthResult(data = it) },
        onFailure = { AuthResult(errorMessage = mapAuthError(it)) }
    )

    private fun localAccountKey(email: String): String =
        "account_${email.lowercase().replace(Regex("[^a-z0-9_]"), "_")}"

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest("$salt:$password".toByteArray())
            .joinToString(separator = "") { "%02x".format(it) }
    }

    private data class AuthSession(
        val user: AuthUser,
        val idToken: String,
        val refreshToken: String
    )

    private data class RefreshedToken(
        val idToken: String,
        val refreshToken: String
    )

    private companion object {
        const val KEY_ID = "id"
        const val KEY_EMAIL = "email"
        const val KEY_NAME = "name"
        const val KEY_PHOTO = "photo"
        const val KEY_PROVIDER = "provider"
        const val KEY_MOBILE = "mobile"
        const val KEY_LOCATION = "location"
        const val KEY_ID_TOKEN = "id_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
    }
}
