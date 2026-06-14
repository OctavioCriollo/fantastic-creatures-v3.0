package com.mythica.creatures.domain.repository

import com.mythica.creatures.core.Language
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val language: Flow<Language>
    suspend fun setLanguage(language: Language)
}
