package com.mythica.creatures.di

import com.mythica.creatures.data.generation.ProceduralNarrator
import com.mythica.creatures.data.generation.ProceduralTaleNarrator
import com.mythica.creatures.data.remote.ClaudeNarrator
import com.mythica.creatures.data.remote.ClaudeTaleNarrator
import com.mythica.creatures.data.remote.OpenAiArtist
import com.mythica.creatures.data.repository.CreatureRepositoryImpl
import com.mythica.creatures.data.repository.SettingsRepositoryImpl
import com.mythica.creatures.data.repository.TaleRepositoryImpl
import com.mythica.creatures.domain.generation.CreatureArtist
import com.mythica.creatures.domain.generation.CreatureNarrator
import com.mythica.creatures.domain.generation.TaleNarrator
import com.mythica.creatures.domain.repository.CreatureRepository
import com.mythica.creatures.domain.repository.SettingsRepository
import com.mythica.creatures.domain.repository.TaleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {

    @Binds @Singleton
    abstract fun bindCreatureRepository(impl: CreatureRepositoryImpl): CreatureRepository

    @Binds @Singleton
    abstract fun bindTaleRepository(impl: TaleRepositoryImpl): TaleRepository

    @Binds @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    // Creature narrators: AI enrichment + offline fallback.
    @Binds @Named("remote")
    abstract fun bindRemoteNarrator(impl: ClaudeNarrator): CreatureNarrator

    @Binds @Named("local")
    abstract fun bindLocalNarrator(impl: ProceduralNarrator): CreatureNarrator

    // Tale narrators: AI enrichment + offline fallback.
    @Binds @Named("remote")
    abstract fun bindRemoteTaleNarrator(impl: ClaudeTaleNarrator): TaleNarrator

    @Binds @Named("local")
    abstract fun bindLocalTaleNarrator(impl: ProceduralTaleNarrator): TaleNarrator

    // Real image provider (returns null → UI draws sigil art).
    @Binds @Singleton
    abstract fun bindArtist(impl: OpenAiArtist): CreatureArtist
}
