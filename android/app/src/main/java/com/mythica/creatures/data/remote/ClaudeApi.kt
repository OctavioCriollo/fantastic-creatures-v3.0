package com.mythica.creatures.data.remote

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface ClaudeApi {
    @Headers("anthropic-version: 2023-06-01")
    @POST("v1/messages")
    suspend fun createMessage(@Body body: ClaudeRequest): ClaudeResponse

    companion object {
        const val BASE_URL = "https://api.anthropic.com/"
        const val MODEL = "claude-sonnet-4-6"
    }
}
