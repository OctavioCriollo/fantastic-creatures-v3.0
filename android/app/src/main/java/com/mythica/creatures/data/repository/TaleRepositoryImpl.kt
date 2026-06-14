package com.mythica.creatures.data.repository

import com.mythica.creatures.data.local.TaleDao
import com.mythica.creatures.domain.model.Tale
import com.mythica.creatures.domain.repository.TaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaleRepositoryImpl @Inject constructor(
    private val dao: TaleDao,
) : TaleRepository {

    override fun observeTalesFor(creatureId: Long): Flow<List<Tale>> =
        dao.observeForCreature(creatureId).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Tale? = dao.getById(id)?.toDomain()

    override suspend fun save(tale: Tale): Long =
        dao.insertTaleWithPages(tale.toEntity()) { taleId -> tale.pageEntities(taleId) }

    override suspend fun delete(id: Long) = dao.delete(id)
}
