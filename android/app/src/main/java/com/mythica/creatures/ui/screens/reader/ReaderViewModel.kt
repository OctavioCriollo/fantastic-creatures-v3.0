package com.mythica.creatures.ui.screens.reader

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mythica.creatures.domain.model.Tale
import com.mythica.creatures.domain.repository.TaleRepository
import com.mythica.creatures.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val taleRepository: TaleRepository,
) : ViewModel() {

    private val taleId: Long = savedStateHandle.get<Long>(Routes.ARG_TALE_ID) ?: 0L

    private val _tale = MutableStateFlow<Tale?>(null)
    val tale = _tale.asStateFlow()

    init {
        viewModelScope.launch { _tale.value = taleRepository.getById(taleId) }
    }
}
