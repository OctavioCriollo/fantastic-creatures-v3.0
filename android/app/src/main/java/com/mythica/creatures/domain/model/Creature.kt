package com.mythica.creatures.domain.model

import java.time.Instant
import java.time.LocalDate

/**
 * A fully-formed magical companion. Built from a [Genome] plus generated narrative content.
 * [aiEnriched] tells whether the story came from the AI narrator (Claude) or the offline
 * procedural generator — the app always produces a real creature either way.
 */
data class Creature(
    val id: Long = 0,
    val ownerName: String,
    val ownerBirthDate: LocalDate,
    val name: String,
    val species: String,
    val story: String,
    val abilities: List<String>,
    val personality: String,
    val appearance: String,
    val genome: Genome,
    val mintNumber: Int,
    val imagePrompt: String,
    val imageUrl: String? = null,
    val aiEnriched: Boolean = false,
    val createdAt: Instant = Instant.now(),
)

/** The raw user intent that kicks off the invocation ritual. */
data class InvocationRequest(
    val ownerName: String,
    val birthDate: LocalDate,
    val wish: String,
)
