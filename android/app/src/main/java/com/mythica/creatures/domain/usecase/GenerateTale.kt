package com.mythica.creatures.domain.usecase

import android.util.Log
import com.mythica.creatures.core.Language
import com.mythica.creatures.domain.generation.CreatureArtist
import com.mythica.creatures.domain.generation.TaleNarrator
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.model.Tale
import com.mythica.creatures.domain.model.TaleTheme
import com.mythica.creatures.domain.repository.TaleRepository
import javax.inject.Inject
import javax.inject.Named

/**
 * Generates a short illustrated tale starring [creature], in the chosen theme and language.
 * Like creature generation, it tries the AI narrator first and falls back to the procedural one,
 * then renders an illustration per page (or leaves it to the sigil-art fallback), and persists.
 */
class GenerateTale @Inject constructor(
    @Named("remote") private val remoteNarrator: TaleNarrator,
    @Named("local") private val localNarrator: TaleNarrator,
    private val artist: CreatureArtist,
    private val repository: TaleRepository,
) {
    suspend operator fun invoke(creature: Creature, theme: TaleTheme, language: Language): Tale {
        val generated = runCatching {
            if (remoteNarrator.enriches) remoteNarrator.narrate(creature, theme, language)
            else localNarrator.narrate(creature, theme, language)
        }.getOrElse {
            Log.w("GenerateTale", "AI tale narrator failed, using procedural fallback", it)
            localNarrator.narrate(creature, theme, language)
        }

        val illustrated = generated.pages.map { page ->
            val url = runCatching { artist.render(page.illustrationPrompt, creature.genome) }.getOrNull()
            page.copy(illustrationUrl = url)
        }

        val tale = Tale(
            creatureId = creature.id,
            title = generated.title,
            theme = theme,
            language = language,
            pages = illustrated,
            aiEnriched = generated.aiEnriched,
        )
        val id = repository.save(tale)
        return tale.copy(id = id)
    }
}
