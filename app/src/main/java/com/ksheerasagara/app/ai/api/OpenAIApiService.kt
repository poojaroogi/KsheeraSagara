package com.ksheerasagara.app.ai.api

import com.ksheerasagara.app.ai.model.OpenAIRequest
import com.ksheerasagara.app.ai.model.OpenAIResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenAIApiService {
    @POST("v1/chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: OpenAIRequest
    ): OpenAIResponse
}
