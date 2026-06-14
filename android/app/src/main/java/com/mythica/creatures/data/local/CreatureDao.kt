package com.mythica.creatures.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatureDao {
    @Query("SELECT * FROM creatures ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CreatureEntity>>

    @Query("SELECT * FROM creatures WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CreatureEntity?

    @Insert
    suspend fun insert(entity: CreatureEntity): Long

    @Query("DELETE FROM creatures WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COALESCE(MAX(mintNumber), 0) FROM creatures")
    suspend fun maxMintNumber(): Int
}
