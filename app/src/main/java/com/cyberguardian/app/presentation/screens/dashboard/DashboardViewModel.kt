package com.cyberguardian.app.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberguardian.app.accessibility.SmartMonitorService
import com.cyberguardian.app.domain.model.BullyingEvent
import com.cyberguardian.app.domain.repository.BullyingEventRepository
import com.cyberguardian.app.domain.repository.PreferencesRepository
import com.cyberguardian.app.domain.usecase.MonitorMessagesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: BullyingEventRepository,
    private val preferencesRepository: PreferencesRepository,
    private val monitorMessagesUseCase: MonitorMessagesUseCase
) : ViewModel() {

    val isServiceEnabled = preferencesRepository.isServiceEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val recentEvents = repository.getAllEvents()
        .map { it.take(10) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyStats = repository.getEventsInRange(
        System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000,
        System.currentTimeMillis()
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        observeMessages()
    }

    private fun observeMessages() {
        viewModelScope.launch {
            SmartMonitorService.messageFlow.collect { messageData ->
                monitorMessagesUseCase(messageData)
            }
        }
    }

    fun toggleService(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setServiceEnabled(enabled)
        }
    }
}
