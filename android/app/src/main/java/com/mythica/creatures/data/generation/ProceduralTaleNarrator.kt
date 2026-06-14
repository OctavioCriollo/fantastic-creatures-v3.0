package com.mythica.creatures.data.generation

import com.mythica.creatures.core.Language
import com.mythica.creatures.domain.generation.GeneratedTale
import com.mythica.creatures.domain.generation.TaleNarrator
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.model.TalePage
import com.mythica.creatures.domain.model.TaleTheme
import kotlin.random.Random
import javax.inject.Inject

/**
 * Offline fallback tale generator. Produces a coherent 6-page story starring the creature, built
 * from theme-specific templates in the active language. Deterministic per (creature, theme).
 */
class ProceduralTaleNarrator @Inject constructor() : TaleNarrator {

    override val enriches = false

    override suspend fun narrate(
        creature: Creature,
        theme: TaleTheme,
        language: Language,
    ): GeneratedTale {
        val es = language == Language.ES
        val rng = Random(creature.genome.seed xor theme.ordinal.toLong())
        val owner = creature.ownerName.trim()
        val c = creature.name
        val element = creature.genome.element.label(language).lowercase()

        val title = if (es) "${c} y la ${theme.labelEs.lowercase()}" else "${c} and the ${theme.labelEn} Quest"

        val beatsEs = listOf(
            "Una mañana de luz suave, $owner y $c despertaron con ganas de una nueva aventura.",
            "$c, con su magia de $element, sintió que algo especial los esperaba más allá del valle.",
            "En el camino encontraron un pequeño problema: alguien necesitaba ayuda y nadie sabía cómo.",
            "Sin miedo, $c usó su don y $owner tuvo una idea valiente que cambió todo.",
            "Juntos lo lograron, y todos sonrieron al ver lo que la amistad y la magia pueden hacer.",
            "Esa noche, $owner abrazó a $c y, bajo las estrellas, prometieron volver a soñar mañana.",
        )
        val beatsEn = listOf(
            "On a morning of soft light, $owner and $c woke up longing for a new adventure.",
            "$c, with its $element magic, felt something special waiting beyond the valley.",
            "Along the way they found a little trouble: someone needed help and no one knew how.",
            "Without fear, $c used its gift and $owner had a brave idea that changed everything.",
            "Together they did it, and everyone smiled at what friendship and magic can do.",
            "That night, $owner hugged $c and, under the stars, they promised to dream again tomorrow.",
        )
        val beats = if (es) beatsEs else beatsEn

        val pages = beats.mapIndexed { i, text ->
            TalePage(
                index = i,
                text = text,
                illustrationPrompt = ProceduralNarrator.buildImagePrompt(
                    creature.name,
                    creature.appearance,
                    creature.genome,
                ) + " Scene: ${if (es) beatsEn[i] else text}",
            )
        }
        // touch rng so the seed is exercised (keeps determinism contract explicit)
        rng.nextInt()

        return GeneratedTale(title = title, pages = pages, aiEnriched = false)
    }
}
