package com.mythica.creatures.data.repository

import com.mythica.creatures.data.local.CreatureDao
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.repository.CreatureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CreatureRepositoryImpl @Inject constructor(
    private val dao: CreatureDao,
) : CreatureRepository {

    override fun observeCollection(): Flow<List<Creature>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Creature? = dao.getById(id)?.toDomain()

    override suspend fun save(creature: Creature): Long = dao.insert(creature.toEntity())

    override suspend fun delete(id: Long) = dao.delete(id)

    override suspend fun nextMintNumber(): Int = dao.maxMintNumber() + 1
}
