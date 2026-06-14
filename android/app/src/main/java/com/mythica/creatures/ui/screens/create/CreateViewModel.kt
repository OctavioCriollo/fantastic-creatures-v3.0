package com.mythica.creatures.ui.screens.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mythica.creatures.domain.model.InvocationRequest
import com.mythica.creatures.domain.repository.SettingsRepository
import com.mythica.creatures.domain.usecase.GenerateCreature
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class CreateUiState(
    val name: String = "",
    val birthDate: String = "",
    val wish: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val createdId: Long? = null,
) {
    val canSubmit: Boolean
        get() = name.isNotBlank() && runCatching { LocalDate.parse(birthDate) }.isSuccess && !loading
}

@HiltViewModel
class CreateViewModel @Inject constructor(
    private val generateCreature: GenerateCreature,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CreateUiState())
    val state = _state.asStateFlow()

    fun onName(v: String) = _state.update { it.copy(name = v, error = null) }
    fun onBirthDate(v: String) = _state.update { it.copy(birthDate = v, error = null) }
    fun onWish(v: String) = _state.update { it.copy(wish = v) }

    fun invoke() {
        val current = _state.value
        if (!current.canSubmit) return
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            runCatching {
                val language = settings.language.first()
                val request = InvocationRequest(
                    ownerName = current.name.trim(),
                    birthDate = LocalDate.parse(current.birthDate.trim()),
                    wish = current.wish.trim(),
                )
                generateCreature(request, language)
            }.onSuccess { creature ->
                _state.update { it.copy(loading = false, createdId = creature.id) }
            }.onFailure { e ->
                _state.update { it.copy(loading = false, error = e.message ?: "Error") }
            }
        }
    }
}
