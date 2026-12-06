package com.example.stitchgrid.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.PatternSummary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface DetailsUiState {
    data object Loading : DetailsUiState
    data object NotFound : DetailsUiState
    data object Failed : DetailsUiState
    data class Loaded(val summary: PatternSummary) : DetailsUiState
}

class PatternDetailsViewModel(repository: PatternRepository, patternId: Long) : ViewModel() {

    val uiState: StateFlow<DetailsUiState> = repository.observeSummary(patternId)
        .map<PatternSummary?, DetailsUiState> { summary ->
            if (summary == null) DetailsUiState.NotFound else DetailsUiState.Loaded(summary)
        }
        .catch { emit(DetailsUiState.Failed) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailsUiState.Loading)
}
