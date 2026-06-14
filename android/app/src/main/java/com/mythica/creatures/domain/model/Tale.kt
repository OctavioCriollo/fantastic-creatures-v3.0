package com.mythica.creatures.domain.model

import com.mythica.creatures.core.Language
import java.time.Instant

/**
 * A short illustrated tale starring a [Creature]. This is the feature that completes the original
 * project's abandoned vision (its unused `Book`/`Scene` tables): the creature is not a sticker,
 * it is the hero of its own little story. A creature can have many tales (different themes).
 */
data class Tale(
    val id: Long = 0,
    val creatureId: Long,
    val title: String,
    val theme: TaleTheme,
    val language: Language,
    val pages: List<TalePage>,
    val aiEnriched: Boolean = false,
    val createdAt: Instant = Instant.now(),
)

data class TalePage(
    val index: Int,
    val text: String,
    val illustrationPrompt: String,
    val illustrationUrl: String? = null,
)

enum class TaleTheme(val labelEs: String, val labelEn: String, val emoji: String) {
    ADVENTURE("Aventura", "Adventure", "🗺️"),
    FRIENDSHIP("Amistad", "Friendship", "🤝"),
    COURAGE("Valentía", "Courage", "🦁"),
    DISCOVERY("Descubrimiento", "Discovery", "🔭"),
    BEDTIME("Para dormir", "Bedtime", "🌙"),
    KINDNESS("Bondad", "Kindness", "💛");

    fun label(lang: Language) = if (lang == Language.EN) labelEn else labelEs
}
