package com.mythica.creatures.domain.usecase

import android.util.Log
import com.mythica.creatures.core.Language
import com.mythica.creatures.domain.generation.CreatureArtist
import com.mythica.creatures.domain.generation.CreatureNarrator
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.model.InvocationRequest
import com.mythica.creatures.domain.repository.CreatureRepository
import javax.inject.Inject
import javax.inject.Named

/**
 * Orchestrates the full invocation:
 *  1. numerology → genome
 *  2. AI narrator (Claude) enriches the story; if it fails or is unavailable, fall back to the
 *     deterministic procedural narrator. The user ALWAYS gets a real creature.
 *  3. real image rendering (OpenAI); null → UI draws a deterministic sigil portrait.
 *  4. assign a local mint number and persist offline-first.
 */
class GenerateCreature @Inject constructor(
    private val buildGenome: BuildGenome,
    @Named("remote") private val remoteNarrator: CreatureNarrator,
    @Named("local") private val localNarrator: CreatureNarrator,
    private val artist: CreatureArtist,
    private val repository: CreatureRepository,
) {
    suspend operator fun invoke(request: InvocationRequest, language: Language): Creature {
        val genome = buildGenome(request)

        val narration = runCatching {
            if (remoteNarrator.enriches) remoteNarrator.narrate(request, genome, language)
            else localNarrator.narrate(request, genome, language)
        }.getOrElse {
            Log.w("GenerateCreature", "AI narrator failed, using procedural fallback", it)
            localNarrator.narrate(request, genome, language)
        }

        val imageUrl = runCatching { artist.render(narration.imagePrompt, genome) }.getOrNull()

        val creature = Creature(
            ownerName = request.ownerName,
            ownerBirthDate = request.birthDate,
            name = narration.name,
            species = narration.species,
            story = narration.story,
            abilities = narration.abilities,
            personality = narration.personality,
            appearance = narration.appearance,
            genome = genome,
            mintNumber = repository.nextMintNumber(),
            imagePrompt = narration.imagePrompt,
            imageUrl = imageUrl,
            aiEnriched = narration.aiEnriched,
        )
        val id = repository.save(creature)
        return creature.copy(id = id)
    }
}
