package com.mythica.creatures.data.remote

import com.mythica.creatures.core.Language
import com.mythica.creatures.domain.generation.CreatureNarrator
import com.mythica.creatures.domain.generation.Narration
import com.mythica.creatures.domain.model.Genome
import com.mythica.creatures.domain.model.InvocationRequest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named

/**
 * AI narrator backed by Claude (Anthropic Messages API). Enriches the procedural baseline with a
 * richer, warmer story. The genome is injected into the prompt so the AI respects the user's
 * "destiny" — fixing the original, where numerology never reached the model.
 *
 * If no API key is configured, [enriches] is false and the orchestrator uses the procedural
 * narrator instead, so the app remains fully functional offline.
 */
class ClaudeNarrator @Inject constructor(
    private val api: ClaudeApi,
    @Named("anthropicApiKey") private val apiKey: String,
) : CreatureNarrator {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    override val enriches: Boolean get() = apiKey.isNotBlank()

    override suspend fun narrate(
        request: InvocationRequest,
        genome: Genome,
        language: Language,
    ): Narration {
        val es = language == Language.ES
        val system = if (es) {
            "Eres un creador experto de criaturas mágicas y míticas para niños de 2 a 8 años. " +
                "Escribes en español, cálido, suave y maravilloso, como un cuento antes de dormir. " +
                "Sin miedo ni violencia. Respondes ÚNICAMENTE con un objeto JSON válido, sin markdown."
        } else {
            "You are an expert creator of magical, mythical creatures for children aged 2 to 8. " +
                "You write in English, warm, gentle and wondrous, like a bedtime story. " +
                "No fear or violence. You respond ONLY with a valid JSON object, no markdown."
        }

        val userPrompt = if (es) {
            """
            Crea una criatura mágica única y amistosa para ${request.ownerName}.
            Número de vida: ${genome.lifeNumber}. Número del nombre: ${genome.nameNumber}.
            Elemento: ${genome.element.labelEs}. Arquetipo: ${genome.archetype.labelEs}.
            Rareza: ${genome.rarity.labelEs}. Deseo del niño: "${request.wish}".
            Inventa un nombre mágico (no uses el nombre del niño). Historia de máximo 200 palabras,
            hablándole a ${request.ownerName}, con una conexión astrológica suave.
            Responde con este JSON exacto:
            {"name":"","species":"","story":"","abilities":["","",""],"personality":"","appearance":"solo apariencia física, sin poderes"}
            """.trimIndent()
        } else {
            """
            Create a unique, friendly magical creature for ${request.ownerName}.
            Life number: ${genome.lifeNumber}. Name number: ${genome.nameNumber}.
            Element: ${genome.element.labelEn}. Archetype: ${genome.archetype.labelEn}.
            Rarity: ${genome.rarity.labelEn}. Child's wish: "${request.wish}".
            Invent a magical name (do not use the child's name). Story of at most 200 words,
            speaking to ${request.ownerName}, with a gentle astrological connection.
            Respond with this exact JSON:
            {"name":"","species":"","story":"","abilities":["","",""],"personality":"","appearance":"physical appearance only, no powers"}
            """.trimIndent()
        }

        val response = api.createMessage(
            ClaudeRequest(
                model = ClaudeApi.MODEL,
                maxTokens = 1024,
                system = system,
                messages = listOf(ClaudeMessage(role = "user", content = userPrompt)),
            )
        )

        val raw = response.content.firstOrNull { it.type == "text" }?.text.orEmpty()
        val payload = "{" + raw.substringAfter('{', "").substringBeforeLast('}', "") + "}"
        val parsed = json.decodeFromString<NarrationPayload>(payload)

        val imagePrompt = "A highly detailed, full-body illustration of a friendly mythical " +
            "creature named ${parsed.name}: ${parsed.appearance}. Embodies the ${genome.element.labelEn} " +
            "element. Natural habitat, softly blurred background, whimsical and child-friendly. " +
            "NO TEXT, no symbols, no letters anywhere in the image."

        return Narration(
            name = parsed.name,
            species = parsed.species,
            story = parsed.story,
            abilities = parsed.abilities,
            personality = parsed.personality,
            appearance = parsed.appearance,
            imagePrompt = imagePrompt,
            aiEnriched = true,
        )
    }

    @Serializable
    private data class NarrationPayload(
        val name: String,
        val species: String = "",
        val story: String,
        val abilities: List<String> = emptyList(),
        val personality: String = "",
        val appearance: String = "",
    )
}
