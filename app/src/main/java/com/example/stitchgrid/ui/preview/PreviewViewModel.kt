package com.example.stitchgrid.ui.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.Pattern
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PreviewUiState {
    data object Loading : PreviewUiState
    data object NotFound : PreviewUiState
    data object Failed : PreviewUiState
    data class Ready(val pattern: Pattern, val style: PreviewStyle) : PreviewUiState
}

/** Loads a pattern once and keeps the chosen look. The preview is read-only. */
class PreviewViewModel(repository: PatternRepository, patternId: Long) : ViewModel() {

    private val _state = MutableStateFlow<PreviewUiState>(PreviewUiState.Loading)
    val state: StateFlow<PreviewUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = try {
                val pattern = repository.getPattern(patternId)
                if (pattern == null) {
                    PreviewUiState.NotFound
                } else {
                    PreviewUiState.Ready(pattern, PreviewStyle.forCraft(pattern.craftType))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                PreviewUiState.Failed
            }
        }
    }

    fun setStyle(style: PreviewStyle) {
        val current = _state.value as? PreviewUiState.Ready ?: return
        _state.value = current.copy(style = style)
    }
}
