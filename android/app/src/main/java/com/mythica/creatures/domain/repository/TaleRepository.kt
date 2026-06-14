package com.mythica.creatures.domain.repository

import com.mythica.creatures.domain.model.Tale
import kotlinx.coroutines.flow.Flow

interface TaleRepository {
    fun observeTalesFor(creatureId: Long): Flow<List<Tale>>
    suspend fun getById(id: Long): Tale?
    suspend fun save(tale: Tale): Long
    suspend fun delete(id: Long)
}
