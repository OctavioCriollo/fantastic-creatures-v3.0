package com.mythica.creatures.ui.screens.reader

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.mythica.creatures.core.Language
import java.util.Locale

/** Lightweight Text-To-Speech holder bound to the composition lifecycle. */
class TtsController(context: Context, language: Language) {
    private var ready = false
    private val locale = Locale.forLanguageTag(language.ttsTag)
    private val tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = true
        }
    }

    init {
        // Language is applied lazily on first speak() to ensure the engine is initialized.
    }

    fun speak(text: String) {
        if (ready) {
            tts.language = locale
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "page")
        }
    }

    fun stop() = tts.stop()
    fun shutdown() = tts.shutdown()
}

@Composable
fun rememberTts(language: Language): TtsController {
    val context = LocalContext.current
    val controller = remember(language) { TtsController(context, language) }
    DisposableEffect(controller) {
        onDispose { controller.shutdown() }
    }
    return controller
}
