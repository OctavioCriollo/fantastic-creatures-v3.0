package com.mythica.creatures.ui.screens.creature

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mythica.creatures.domain.model.Creature
import com.mythica.creatures.domain.model.Tale
import com.mythica.creatures.domain.model.TaleTheme
import com.mythica.creatures.domain.repository.CreatureRepository
import com.mythica.creatures.domain.repository.SettingsRepository
import com.mythica.creatures.domain.repository.TaleRepository
import com.mythica.creatures.domain.usecase.GenerateTale
import com.mythica.creatures.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreatureUiState(
    val creature: Creature? = null,
    val tales: List<Tale> = emptyList(),
    val creatingTale: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class CreatureViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val creatureRepository: CreatureRepository,
    private val taleRepository: TaleRepository,
    private val generateTale: GenerateTale,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val creatureId: Long = savedStateHandle.get<Long>(Routes.ARG_CREATURE_ID) ?: 0L

    private val _state = MutableStateFlow(CreatureUiState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.update { it.copy(creature = creatureRepository.getById(creatureId)) }
        }
        viewModelScope.launch {
            taleRepository.observeTalesFor(creatureId).collect { tales ->
                _state.update { it.copy(tales = tales) }
            }
        }
    }

    fun createTale(theme: TaleTheme) {
        val creature = _state.value.creature ?: return
        if (_state.value.creatingTale) return
        _state.update { it.copy(creatingTale = true, error = null) }
        viewModelScope.launch {
            runCatching {
                val language = settings.language.first()
                generateTale(creature, theme, language)
            }.onSuccess {
                _state.update { it.copy(creatingTale = false) }
            }.onFailure { e ->
                _state.update { it.copy(creatingTale = false, error = e.message) }
            }
        }
    }
}
