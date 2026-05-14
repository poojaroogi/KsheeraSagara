package com.ksheerasagara.app.ai.repository

import com.ksheerasagara.app.BuildConfig
import com.ksheerasagara.app.ai.api.OpenAIApiService
import com.ksheerasagara.app.ai.model.ChatMessage
import com.ksheerasagara.app.ai.model.MessageAuthor
import com.ksheerasagara.app.ai.model.OpenAIMessage
import com.ksheerasagara.app.ai.model.OpenAIRequest
import com.ksheerasagara.app.ai.utils.AIAssistantPrompts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class OpenAIRepository(
    private val api: OpenAIApiService,
    private val apiKey: String = BuildConfig.OPENAI_API_KEY
) {
    suspend fun askDairyAssistant(history: List<ChatMessage>, prompt: String): Result<String> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext Result.failure(IllegalStateException("OpenAI API key is missing. Add OPENAI_API_KEY to local.properties."))
        }

        val messages = buildList {
            add(OpenAIMessage("system", AIAssistantPrompts.SYSTEM_PROMPT.trimIndent()))
            history.takeLast(8).forEach { chat ->
                add(
                    OpenAIMessage(
                        role = if (chat.author == MessageAuthor.USER) "user" else "assistant",
                        content = chat.content
                    )
                )
            }
            add(OpenAIMessage("user", prompt))
        }

        runCatching {
            val response = api.createChatCompletion(
                authorization = "Bearer $apiKey",
                request = OpenAIRequest(
                    model = "gpt-5.4-mini",
                    messages = messages
                )
            )
            response.choices.firstOrNull()?.message?.content?.trim().orEmpty()
                .ifBlank { "I could not prepare a clear answer. Please try again." }
        }.recoverCatching { error ->
            throw when (error) {
                is UnknownHostException -> IllegalStateException("No internet connection. Please check network and retry.")
                is SocketTimeoutException -> IllegalStateException("The AI assistant took too long. Please retry.")
                is HttpException -> IllegalStateException(apiErrorMessage(error))
                else -> IllegalStateException(error.message ?: "AI service failed. Please try again.")
            }
        }
    }

    private fun apiErrorMessage(error: HttpException): String = when (error.code()) {
        401 -> "OpenAI API key is invalid. Please check local.properties."
        429 -> "AI usage limit reached. Please wait and try again."
        in 500..599 -> "OpenAI service is busy. Please retry shortly."
        else -> "AI request failed (${error.code()}). Please try again."
    }
}
