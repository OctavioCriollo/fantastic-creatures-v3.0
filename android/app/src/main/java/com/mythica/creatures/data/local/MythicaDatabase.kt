package com.mythica.creatures.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [CreatureEntity::class, TaleEntity::class, TalePageEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class MythicaDatabase : RoomDatabase() {
    abstract fun creatureDao(): CreatureDao
    abstract fun taleDao(): TaleDao

    companion object {
        const val NAME = "mythica.db"
    }
}
