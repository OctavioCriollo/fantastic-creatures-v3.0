package com.mythica.creatures.data.remote

import com.mythica.creatures.core.Language
import com.mythica.creatures.data.generation.ProceduralNarrator
import com.mythica.creatures.domain.generation.GeneratedTale
import com.mythica.creatures.domain.generation.TaleNarrator
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.model.TalePage
import com.mythica.creatures.domain.model.TaleTheme
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named

/** Generates a short illustrated tale with Claude. Each page gets a child-safe paragraph plus an
 *  illustration prompt (built from the creature's appearance + the page's scene). */
class ClaudeTaleNarrator @Inject constructor(
    private val api: ClaudeApi,
    @Named("anthropicApiKey") private val apiKey: String,
) : TaleNarrator {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    override val enriches: Boolean get() = apiKey.isNotBlank()

    override suspend fun narrate(
        creature: Creature,
        theme: TaleTheme,
        language: Language,
    ): GeneratedTale {
        val es = language == Language.ES
        val system = if (es) {
            "Eres un autor de cuentos infantiles para niños de 2 a 8 años. Tono suave, sin miedo " +
                "ni violencia, final feliz. Respondes ÚNICAMENTE con JSON válido, sin markdown."
        } else {
            "You are a children's storybook author for kids aged 2 to 8. Gentle tone, no fear or " +
                "violence, happy ending. You respond ONLY with valid JSON, no markdown."
        }

        val user = if (es) {
            """
            Escribe un cuento de 6 páginas protagonizado por la criatura "${creature.name}"
            (${creature.species}) y su amigo/a ${creature.ownerName}. Tema: ${theme.labelEs}.
            Apariencia de la criatura: ${creature.appearance}.
            Cada página: máximo 45 palabras, lenguaje sencillo. Incluye un título.
            Responde con este JSON exacto:
            {"title":"","pages":[{"text":"","scene":"breve descripción visual de la escena en inglés"}]}
            """.trimIndent()
        } else {
            """
            Write a 6-page tale starring the creature "${creature.name}" (${creature.species})
            and its friend ${creature.ownerName}. Theme: ${theme.labelEn}.
            Creature appearance: ${creature.appearance}.
            Each page: at most 45 words, simple language. Include a title.
            Respond with this exact JSON:
            {"title":"","pages":[{"text":"","scene":"short visual description of the scene in English"}]}
            """.trimIndent()
        }

        val response = api.createMessage(
            ClaudeRequest(
                model = ClaudeApi.MODEL,
                maxTokens = 1536,
                system = system,
                messages = listOf(ClaudeMessage(role = "user", content = user)),
            )
        )

        val raw = response.content.firstOrNull { it.type == "text" }?.text.orEmpty()
        val payload = "{" + raw.substringAfter('{', "").substringBeforeLast('}', "") + "}"
        val parsed = json.decodeFromString<TalePayload>(payload)

        val base = ProceduralNarrator.buildImagePrompt(creature.name, creature.appearance, creature.genome)
        val pages = parsed.pages.mapIndexed { i, p ->
            TalePage(
                index = i,
                text = p.text,
                illustrationPrompt = "$base Scene: ${p.scene}",
            )
        }

        return GeneratedTale(title = parsed.title, pages = pages, aiEnriched = true)
    }

    @Serializable private data class TalePayload(val title: String = "", val pages: List<PagePayload> = emptyList())
    @Serializable private data class PagePayload(val text: String = "", val scene: String = "")
}
