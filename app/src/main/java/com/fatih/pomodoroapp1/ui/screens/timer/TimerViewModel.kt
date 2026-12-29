package com.fatih.pomodoroapp1.ui.screens.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fatih.pomodoroapp1.domain.model.TimerPhase
import com.fatih.pomodoroapp1.domain.usecase.GetNextTimerPhaseUseCase
import com.fatih.pomodoroapp1.domain.usecase.ObserveSettingsUseCase
import com.fatih.pomodoroapp1.domain.usecase.SaveCompletedPomodoroUseCase
import com.fatih.pomodoroapp1.presentation.model.TimerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimerViewModel @Inject constructor(
    private val observeSettingsUseCase: ObserveSettingsUseCase,
    private val getNextTimerPhaseUseCase: GetNextTimerPhaseUseCase,
    private val saveCompletedPomodoroUseCase: SaveCompletedPomodoroUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        observeSettings()
    }

    private fun observeSettings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            observeSettingsUseCase().collect { settings ->
                val currentState = _uiState.value

                // Eğer timer çalışmıyorsa ve phase POMODORO ise, ayarları uygula
                if (currentState.isPaused && currentState.phase == TimerPhase.POMODORO) {
                    val pomodoroSeconds = settings.pomodoroMinutes * 60
                    _uiState.update {
                        it.copy(
                            timeRemainingSeconds = pomodoroSeconds,
                            totalTimeSeconds = pomodoroSeconds,
                            totalPomodoros = settings.pomodoroCount,
                            isLoading = false
                        )
                    }
                } else {
                    // Sadece totalPomodoros'u güncelle
                    _uiState.update {
                        it.copy(
                            totalPomodoros = settings.pomodoroCount,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onPlayPauseClick() {
        val currentState = _uiState.value

        if (currentState.isPaused) {
            startTimer()
        } else {
            pauseTimer()
        }
    }

    private fun startTimer() {
        _uiState.update { it.copy(isPaused = false) }

        timerJob = viewModelScope.launch {
            while (_uiState.value.timeRemainingSeconds > 0 && !_uiState.value.isPaused) {
                delay(1000)
                _uiState.update {
                    it.copy(timeRemainingSeconds = it.timeRemainingSeconds - 1)
                }
            }

            // Timer bitti
            if (_uiState.value.timeRemainingSeconds == 0) {
                onTimerComplete()
            }
        }
    }

    private fun pauseTimer() {
        _uiState.update { it.copy(isPaused = true) }
        timerJob?.cancel()
    }

    private fun onTimerComplete() {
        val currentState = _uiState.value

        viewModelScope.launch {
            // Pomodoro tamamlandıysa kaydet
            if (currentState.phase == TimerPhase.POMODORO) {
                saveCompletedPomodoroUseCase()
            }

            // Sonraki faza geç
            moveToNextPhase()
        }
    }

    fun onSkipClick() {
        pauseTimer()
        viewModelScope.launch {
            moveToNextPhase()
        }
    }

    private suspend fun moveToNextPhase() {
        val currentState = _uiState.value

        // Domain state oluştur
        val domainState = com.fatih.pomodoroapp1.domain.model.TimerState(
            timeRemainingSeconds = currentState.timeRemainingSeconds,
            totalTimeSeconds = currentState.totalTimeSeconds,
            isPaused = true,
            currentPomodoro = currentState.currentPomodoro,
            totalPomodoros = currentState.totalPomodoros,
            phase = currentState.phase
        )

        getNextTimerPhaseUseCase(domainState).fold(
            onSuccess = { nextState ->
                _uiState.update {
                    it.copy(
                        timeRemainingSeconds = nextState.timeRemainingSeconds,
                        totalTimeSeconds = nextState.totalTimeSeconds,
                        isPaused = true,
                        currentPomodoro = nextState.currentPomodoro,
                        phase = nextState.phase
                    )
                }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(error = error.message ?: "Sonraki faza geçilemedi")
                }
            }
        )
    }

    fun onRestartClick() {
        pauseTimer()
        viewModelScope.launch {
            observeSettingsUseCase().collect { settings ->
                val pomodoroSeconds = settings.pomodoroMinutes * 60
                _uiState.update {
                    TimerUiState(
                        timeRemainingSeconds = pomodoroSeconds,
                        totalTimeSeconds = pomodoroSeconds,
                        isPaused = true,
                        currentPomodoro = 1,
                        totalPomodoros = settings.pomodoroCount,
                        phase = TimerPhase.POMODORO
                    )
                }
                return@collect // İlk ayar alındıktan sonra çık
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}