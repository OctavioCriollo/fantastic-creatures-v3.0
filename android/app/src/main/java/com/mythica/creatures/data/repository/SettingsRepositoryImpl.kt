package com.mythica.creatures.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mythica.creatures.core.Language
import com.mythica.creatures.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {

    private val languageKey = stringPreferencesKey("language")

    override val language: Flow<Language> = context.dataStore.data.map { prefs ->
        prefs[languageKey]?.let { Language.fromCode(it) } ?: deviceDefault()
    }

    override suspend fun setLanguage(language: Language) {
        context.dataStore.edit { it[languageKey] = language.code }
    }

    private fun deviceDefault(): Language =
        if (Locale.getDefault().language.equals("es", ignoreCase = true)) Language.ES else Language.EN
}
