package com.cyberguardian.app.presentation.screens.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberguardian.app.domain.model.BullyingEvent
import com.cyberguardian.app.domain.repository.BullyingEventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LogsViewModel @Inject constructor(
    private val repository: BullyingEventRepository
) : ViewModel() {

    val allEvents = repository.getAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteEvent(id: Long) {
        viewModelScope.launch {
            repository.deleteEvent(id)
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.deleteAllEvents()
        }
    }
}
