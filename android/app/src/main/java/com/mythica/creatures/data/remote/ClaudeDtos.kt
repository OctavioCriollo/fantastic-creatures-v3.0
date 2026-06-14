package com.mythica.creatures.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ClaudeRequest(
    val model: String,
    @SerialName("max_tokens") val maxTokens: Int,
    val system: String,
    val messages: List<ClaudeMessage>,
)

@Serializable
data class ClaudeMessage(
    val role: String,
    val content: String,
)

@Serializable
data class ClaudeResponse(
    val content: List<ClaudeContentBlock> = emptyList(),
)

@Serializable
data class ClaudeContentBlock(
    val type: String = "text",
    val text: String = "",
)
