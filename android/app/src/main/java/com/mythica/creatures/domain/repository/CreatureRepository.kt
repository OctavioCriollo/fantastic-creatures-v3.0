package com.mythica.creatures.domain.repository

import com.mythica.creatures.domain.model.Creature
import kotlinx.coroutines.flow.Flow

/** Offline-first source of truth for the collection. Unlike the original backend, nothing here
 *  is ever silently wiped — the collection belongs to the user, on the device, forever. */
interface CreatureRepository {
    fun observeCollection(): Flow<List<Creature>>
    suspend fun getById(id: Long): Creature?
    suspend fun save(creature: Creature): Long
    suspend fun delete(id: Long)
    suspend fun nextMintNumber(): Int
}
