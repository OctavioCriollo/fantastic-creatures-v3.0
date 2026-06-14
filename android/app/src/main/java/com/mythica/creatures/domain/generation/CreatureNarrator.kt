package com.mythica.creatures.domain.generation

import com.mythica.creatures.core.Language
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.model.Genome
import com.mythica.creatures.domain.model.InvocationRequest
import com.mythica.creatures.domain.model.TalePage
import com.mythica.creatures.domain.model.TaleTheme

/**
 * Produces the narrative flesh of a creature from its genome.
 *
 * This is the key decoupling the original lacked: the domain depends only on this interface, never
 * on OpenAI/Claude/etc. Two implementations exist: a procedural one (offline, deterministic, free)
 * and an AI one (Claude) that enriches the story when a key and network are available.
 */
interface CreatureNarrator {
    val enriches: Boolean
    suspend fun narrate(request: InvocationRequest, genome: Genome, language: Language): Narration
}

data class Narration(
    val name: String,
    val species: String,
    val story: String,
    val abilities: List<String>,
    val personality: String,
    val appearance: String,
    val imagePrompt: String,
    val aiEnriched: Boolean,
)

/** Generates a short illustrated tale starring an existing creature, in the chosen theme/language. */
interface TaleNarrator {
    val enriches: Boolean
    suspend fun narrate(creature: Creature, theme: TaleTheme, language: Language): GeneratedTale
}

data class GeneratedTale(
    val title: String,
    val pages: List<TalePage>,
    val aiEnriched: Boolean,
)

/**
 * Renders an image from a prompt. Implementations: a real provider (OpenAI Images) and a
 * procedural fallback that returns null so the UI can draw a deterministic sigil portrait.
 */
interface CreatureArtist {
    suspend fun render(prompt: String, genome: Genome): String?
}
