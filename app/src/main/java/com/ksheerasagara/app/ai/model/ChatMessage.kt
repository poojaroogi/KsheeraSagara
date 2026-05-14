package com.ksheerasagara.app.ai.model

enum class MessageAuthor {
    USER,
    ASSISTANT
}

data class ChatMessage(
    val id: Long = System.nanoTime(),
    val content: String,
    val author: MessageAuthor,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
