package com.mythica.creatures.domain.model

import com.mythica.creatures.core.Language

/**
 * The deterministic "destiny" of a creature, derived from the owner's name and birth date.
 * Every field here is computed from numerology — this is what makes a creature *personal*.
 */
data class Genome(
    val lifeNumber: Int,
    val nameNumber: Int,
    val element: Element,
    val archetype: Archetype,
    val rarity: Rarity,
    val powerTier: Int, // 1..5
    val sigil: String,
    val seed: Long,
)

enum class Element(val labelEs: String, val labelEn: String, val emoji: String) {
    FIRE("Fuego", "Fire", "🔥"),
    WATER("Agua", "Water", "💧"),
    EARTH("Tierra", "Earth", "🌱"),
    AIR("Aire", "Air", "🌬️"),
    AETHER("Éter", "Aether", "✨");

    fun label(lang: Language) = if (lang == Language.EN) labelEn else labelEs

    companion object {
        /** Life number 1..9 mapped onto the five classical elements. */
        fun fromLifeNumber(n: Int): Element = when (n) {
            1, 6 -> FIRE
            2, 7 -> WATER
            3, 8 -> EARTH
            4, 9 -> AIR
            else -> AETHER // 5
        }
    }
}

enum class Archetype(val labelEs: String, val labelEn: String) {
    GUARDIAN("Guardián", "Guardian"),
    TRICKSTER("Travieso", "Trickster"),
    SAGE("Sabio", "Sage"),
    WANDERER("Errante", "Wanderer"),
    DREAMER("Soñador", "Dreamer"),
    WARRIOR("Valiente", "Warrior"),
    HEALER("Sanador", "Healer"),
    SHAPESHIFTER("Cambiante", "Shapeshifter"),
    SOVEREIGN("Soberano", "Sovereign");

    fun label(lang: Language) = if (lang == Language.EN) labelEn else labelEs

    companion object {
        /** Name number 1..9 maps to one of nine archetypes. */
        fun fromNameNumber(n: Int): Archetype = entries[(n - 1).coerceIn(0, entries.size - 1)]
    }
}

enum class Rarity(val labelEs: String, val labelEn: String, val weight: Int) {
    COMMON("Común", "Common", 0),
    UNCOMMON("Poco común", "Uncommon", 1),
    RARE("Rara", "Rare", 2),
    EPIC("Épica", "Epic", 3),
    LEGENDARY("Legendaria", "Legendary", 4),
    MYTHIC("Mítica", "Mythic", 5);

    fun label(lang: Language) = if (lang == Language.EN) labelEn else labelEs

    companion object {
        /**
         * Rarity now actually depends on the genome (the original computed it and discarded it).
         * Higher resonance between the two sacred numbers yields rarer creatures.
         */
        fun fromGenome(lifeNumber: Int, nameNumber: Int): Rarity {
            val resonance = when {
                lifeNumber == nameNumber -> 5            // perfect resonance
                (lifeNumber + nameNumber) % 9 == 0 -> 4  // harmonic
                lifeNumber in intArrayOf(1, 3, 7) && nameNumber in intArrayOf(1, 3, 7) -> 3
                (lifeNumber + nameNumber) % 2 == 0 -> 2
                kotlin.math.abs(lifeNumber - nameNumber) <= 2 -> 1
                else -> 0
            }
            return entries[resonance]
        }
    }
}
