package com.example.stitchgrid.ui.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Creates an empty pattern from a chosen size and reports its id. */
class CreateCanvasViewModel(private val repository: PatternRepository) : ViewModel() {

    private val createdChannel = Channel<Long>(Channel.BUFFERED)

    /** The id of a pattern that was just created. */
    val created: Flow<Long> = createdChannel.receiveAsFlow()

    private val _failed = MutableStateFlow(false)

    /** True after a pattern could not be saved; cleared by [failureShown]. */
    val failed: StateFlow<Boolean> = _failed.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    fun create(name: String, craft: CraftType, width: Int, height: Int, shape: PatternShape) {
        if (_busy.value || !PatternRules.isValidName(name)) return
        _busy.value = true
        viewModelScope.launch {
            try {
                createdChannel.send(repository.create(name, craft, width, height, shape))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _failed.value = true
            } finally {
                _busy.value = false
            }
        }
    }

    fun failureShown() {
        _failed.value = false
    }
}
