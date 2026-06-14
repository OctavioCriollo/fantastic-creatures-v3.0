package com.mythica.creatures.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mythica.creatures.core.Language
import com.mythica.creatures.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {

    val language = settings.language.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = Language.ES,
    )

    fun setLanguage(language: Language) {
        viewModelScope.launch { settings.setLanguage(language) }
    }
}
