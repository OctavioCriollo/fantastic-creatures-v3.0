package com.mythica.creatures.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creatures")
data class CreatureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerName: String,
    val ownerBirthDate: String, // ISO-8601
    val name: String,
    val species: String,
    val story: String,
    val abilities: List<String>,
    val personality: String,
    val appearance: String,
    val mintNumber: Int,
    val imagePrompt: String,
    val imageUrl: String?,
    val aiEnriched: Boolean,
    val createdAt: String, // ISO-8601 instant
    // genome (flattened)
    val lifeNumber: Int,
    val nameNumber: Int,
    val element: String,
    val archetype: String,
    val rarity: String,
    val powerTier: Int,
    val sigil: String,
    val seed: Long,
)
