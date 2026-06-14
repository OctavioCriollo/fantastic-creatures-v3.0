package com.mythica.creatures.data.repository

import com.mythica.creatures.data.local.CreatureEntity
import com.mythica.creatures.domain.model.Archetype
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.model.Element
import com.mythica.creatures.domain.model.Genome
import com.mythica.creatures.domain.model.Rarity
import java.time.Instant
import java.time.LocalDate

fun CreatureEntity.toDomain(): Creature = Creature(
    id = id,
    ownerName = ownerName,
    ownerBirthDate = LocalDate.parse(ownerBirthDate),
    name = name,
    species = species,
    story = story,
    abilities = abilities,
    personality = personality,
    appearance = appearance,
    genome = Genome(
        lifeNumber = lifeNumber,
        nameNumber = nameNumber,
        element = Element.valueOf(element),
        archetype = Archetype.valueOf(archetype),
        rarity = Rarity.valueOf(rarity),
        powerTier = powerTier,
        sigil = sigil,
        seed = seed,
    ),
    mintNumber = mintNumber,
    imagePrompt = imagePrompt,
    imageUrl = imageUrl,
    aiEnriched = aiEnriched,
    createdAt = Instant.parse(createdAt),
)

fun Creature.toEntity(): CreatureEntity = CreatureEntity(
    id = id,
    ownerName = ownerName,
    ownerBirthDate = ownerBirthDate.toString(),
    name = name,
    species = species,
    story = story,
    abilities = abilities,
    personality = personality,
    appearance = appearance,
    mintNumber = mintNumber,
    imagePrompt = imagePrompt,
    imageUrl = imageUrl,
    aiEnriched = aiEnriched,
    createdAt = createdAt.toString(),
    lifeNumber = genome.lifeNumber,
    nameNumber = genome.nameNumber,
    element = genome.element.name,
    archetype = genome.archetype.name,
    rarity = genome.rarity.name,
    powerTier = genome.powerTier,
    sigil = genome.sigil,
    seed = genome.seed,
)
