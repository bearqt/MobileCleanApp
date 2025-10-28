package com.example.cleanapp.details.vm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.entity.ListElementEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.cleanapp.toRoute

class DetailsViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _state = MutableStateFlow<DetailsState>(DetailsState.Loading)
    val state: StateFlow<DetailsState> get() = _state

    init {
        viewModelScope.launch {

            val route = savedStateHandle.toRoute<com.example.cleanapp.details.DetailsScreenRoute>()
            val element = ListElementEntity(
                id = route.id,
                title = route.title,
                image = route.image,
                like = route.like
            )

            _state.emit(DetailsState.Content(element))
        }
    }
}