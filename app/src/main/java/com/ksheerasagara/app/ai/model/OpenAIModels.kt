package com.ksheerasagara.app.ai.model

import com.google.gson.annotations.SerializedName

data class OpenAIRequest(
    val model: String,
    val messages: List<OpenAIMessage>,
    val temperature: Double = 0.4,
    @SerializedName("max_tokens") val maxTokens: Int = 320
)

data class OpenAIMessage(
    val role: String,
    val content: String
)

data class OpenAIResponse(
    val choices: List<OpenAIChoice> = emptyList()
)

data class OpenAIChoice(
    val message: OpenAIMessage? = null
)

data class OpenAIErrorResponse(
    val error: OpenAIError? = null
)

data class OpenAIError(
    val message: String? = null,
    val type: String? = null
)
