package com.mythica.creatures.di

import android.content.Context
import androidx.room.Room
import com.mythica.creatures.data.local.CreatureDao
import com.mythica.creatures.data.local.MythicaDatabase
import com.mythica.creatures.data.local.TaleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MythicaDatabase =
        Room.databaseBuilder(context, MythicaDatabase::class.java, MythicaDatabase.NAME)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()

    @Provides
    fun provideCreatureDao(db: MythicaDatabase): CreatureDao = db.creatureDao()

    @Provides
    fun provideTaleDao(db: MythicaDatabase): TaleDao = db.taleDao()
}
