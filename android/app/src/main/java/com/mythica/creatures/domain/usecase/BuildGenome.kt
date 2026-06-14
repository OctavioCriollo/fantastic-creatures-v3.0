package com.mythica.creatures.domain.usecase

import com.mythica.creatures.core.numerology.Numerology
import com.mythica.creatures.domain.model.Archetype
import com.mythica.creatures.domain.model.Element
import com.mythica.creatures.domain.model.Genome
import com.mythica.creatures.domain.model.InvocationRequest
import com.mythica.creatures.domain.model.Rarity
import javax.inject.Inject

/** Turns raw user intent into the deterministic genome that drives everything else. */
class BuildGenome @Inject constructor() {
    operator fun invoke(request: InvocationRequest): Genome {
        val life = Numerology.lifeNumber(request.birthDate)
        val name = Numerology.nameNumber(request.ownerName)
        val rarity = Rarity.fromGenome(life, name)
        return Genome(
            lifeNumber = life,
            nameNumber = name,
            element = Element.fromLifeNumber(life),
            archetype = Archetype.fromNameNumber(name),
            rarity = rarity,
            powerTier = (rarity.weight + (if (name in intArrayOf(1, 3, 7)) 1 else 0)).coerceIn(1, 5),
            sigil = Numerology.sigil(request.ownerName, request.birthDate),
            seed = Numerology.seed(request.ownerName, request.birthDate),
        )
    }
}
