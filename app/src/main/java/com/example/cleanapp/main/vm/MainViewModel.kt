package com.example.cleanapp.main.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.entity.ListElementEntity
import com.example.domain.repository.ListRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val listRepository: ListRepository
) : ViewModel() {
    private val _state = MutableStateFlow<MainState>(MainState.Loading)
    val state: StateFlow<MainState> = _state.asStateFlow()


    private val _navigationEvent = Channel<String>()
    val navigationEvent = _navigationEvent.receiveAsFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.value = MainState.Loading
            listRepository.getElements()
                .onSuccess { list ->
                    _state.value = MainState.Content(list)
                }
                .onFailure { error ->
                    _state.value = MainState.Error(
                        error.localizedMessage ?: "Unknown error"
                    )
                }
        }
    }


    fun onElementClick(elementId: String) {
        viewModelScope.launch {

            _navigationEvent.send(elementId)
        }
    }
}