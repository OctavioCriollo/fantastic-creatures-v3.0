package com.mythica.creatures.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TaleDao {

    @Transaction
    @Query("SELECT * FROM tales WHERE creatureId = :creatureId ORDER BY createdAt DESC")
    abstract fun observeForCreature(creatureId: Long): Flow<List<TaleWithPages>>

    @Transaction
    @Query("SELECT * FROM tales WHERE id = :id LIMIT 1")
    abstract suspend fun getById(id: Long): TaleWithPages?

    @Insert
    abstract suspend fun insertTale(tale: TaleEntity): Long

    @Insert
    abstract suspend fun insertPages(pages: List<TalePageEntity>)

    @Query("DELETE FROM tales WHERE id = :id")
    abstract suspend fun delete(id: Long)

    @Transaction
    open suspend fun insertTaleWithPages(tale: TaleEntity, pages: (Long) -> List<TalePageEntity>): Long {
        val taleId = insertTale(tale)
        insertPages(pages(taleId))
        return taleId
    }
}
