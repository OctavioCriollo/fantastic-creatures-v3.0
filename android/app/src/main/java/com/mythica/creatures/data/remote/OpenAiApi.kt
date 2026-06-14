package com.mythica.creatures.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST

interface OpenAiApi {
    @POST("v1/images/generations")
    suspend fun generateImage(@Body body: ImageRequest): ImageResponse

    companion object {
        const val BASE_URL = "https://api.openai.com/"
        const val MODEL = "dall-e-3"
    }
}

@Serializable
data class ImageRequest(
    val model: String = OpenAiApi.MODEL,
    val prompt: String,
    val n: Int = 1,
    val size: String = "1024x1024",
    @SerialName("response_format") val responseFormat: String = "url",
)

@Serializable
data class ImageResponse(val data: List<ImageData> = emptyList())

@Serializable
data class ImageData(val url: String = "")
