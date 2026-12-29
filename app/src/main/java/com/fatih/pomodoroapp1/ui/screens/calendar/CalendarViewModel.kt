package com.fatih.pomodoroapp1.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fatih.pomodoroapp1.domain.usecase.GetHistoricalEventsUseCase
import com.fatih.pomodoroapp1.domain.usecase.ObserveWorkDaysUseCase
import com.fatih.pomodoroapp1.presentation.model.CalendarUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val observeWorkDaysUseCase: ObserveWorkDaysUseCase,
    private val getHistoricalEventsUseCase: GetHistoricalEventsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        loadWorkDays()
        loadSelectedDayData(LocalDate.now())
    }

    private fun loadWorkDays() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            observeWorkDaysUseCase().collect { workDays ->
                _uiState.update {
                    it.copy(
                        workDays = workDays,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onMonthChange(yearMonth: YearMonth) {
        _uiState.update { it.copy(currentMonth = yearMonth) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
        loadSelectedDayData(date)
    }

    private fun loadSelectedDayData(date: LocalDate) {
        viewModelScope.launch {
            // Tarihi olayları yükle
            getHistoricalEventsUseCase(date).fold(
                onSuccess = { events ->
                    _uiState.update {
                        it.copy(
                            historicalEvents = events,
                            error = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(error = "Tarihi olaylar yüklenemedi: ${error.message}")
                    }
                }
            )
        }
    }
}