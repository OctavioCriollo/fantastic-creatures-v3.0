package com.mythica.creatures.data.remote

import android.content.Context
import android.net.Uri
import com.mythica.creatures.domain.generation.CreatureArtist
import com.mythica.creatures.domain.model.Genome
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

/**
 * Real image generation via OpenAI Images (dall-e-3). Generated URLs are temporary, so we download
 * the bytes and store them in app-internal storage, returning a local file URI — this makes the
 * collection truly permanent and offline-readable (a deliberate fix vs. the original, which only
 * kept remote/static paths).
 *
 * Returns null when no key is configured or any step fails; the UI then renders the sigil portrait.
 */
class OpenAiArtist @Inject constructor(
    private val api: OpenAiApi,
    @Named("openAiApiKey") private val apiKey: String,
    @Named("download") private val downloader: OkHttpClient,
    @ApplicationContext private val context: Context,
) : CreatureArtist {

    override suspend fun render(prompt: String, genome: Genome): String? {
        if (apiKey.isBlank()) return null
        return withContext(Dispatchers.IO) {
            val response = api.generateImage(ImageRequest(prompt = prompt))
            val url = response.data.firstOrNull()?.url?.takeIf { it.isNotBlank() } ?: return@withContext null
            downloadToFile(url)
        }
    }

    private fun downloadToFile(url: String): String? {
        val dir = File(context.filesDir, "creatures").apply { mkdirs() }
        val file = File(dir, "${UUID.randomUUID()}.png")
        downloader.newCall(Request.Builder().url(url).build()).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val body = resp.body ?: return null
            file.outputStream().use { out -> body.byteStream().copyTo(out) }
        }
        return Uri.fromFile(file).toString()
    }
}
