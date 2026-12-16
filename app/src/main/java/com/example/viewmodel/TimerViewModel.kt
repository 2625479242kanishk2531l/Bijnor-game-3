package com.example.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TimerMode {
  STOPWATCH,
  COUNTDOWN,
}

data class LapRecord(
  val lapNumber: Int,
  val splitMillis: Long,
  val totalMillis: Long,
)

data class TimerUiState(
  val mode: TimerMode = TimerMode.STOPWATCH,
  val stopwatchMillis: Long = 0L,
  val stopwatchRunning: Boolean = false,
  val laps: List<LapRecord> = emptyList(),
  val countdownTotalMillis: Long = 300_000L, // 5 min default
  val countdownRemainingMillis: Long = 300_000L,
  val countdownRunning: Boolean = false,
  val countdownFinished: Boolean = false,
)

class TimerViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(TimerUiState())
  val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

  private var stopwatchJob: Job? = null
  private var stopwatchAccumulated = 0L
  private var stopwatchStartTime = 0L
  private var lastLapTotal = 0L

  private var countdownJob: Job? = null
  private var countdownEndTime = 0L

  fun onModeSelected(mode: TimerMode) {
    _uiState.update { it.copy(mode = mode) }
  }

  fun onToggleStopwatch() {
    if (_uiState.value.stopwatchRunning) {
      pauseStopwatch()
    } else {
      startStopwatch()
    }
  }

  private fun startStopwatch() {
    stopwatchStartTime = SystemClock.elapsedRealtime()
    _uiState.update { it.copy(stopwatchRunning = true) }
    stopwatchJob?.cancel()
    stopwatchJob = viewModelScope.launch {
      while (isActive) {
        val elapsed = stopwatchAccumulated + (SystemClock.elapsedRealtime() - stopwatchStartTime)
        _uiState.update { it.copy(stopwatchMillis = elapsed) }
        delay(30L)
      }
    }
  }

  private fun pauseStopwatch() {
    stopwatchJob?.cancel()
    stopwatchAccumulated += SystemClock.elapsedRealtime() - stopwatchStartTime
    _uiState.update {
      it.copy(
        stopwatchRunning = false,
        stopwatchMillis = stopwatchAccumulated,
      )
    }
  }

  fun onLapStopwatch() {
    val state = _uiState.value
    if (!state.stopwatchRunning) return
    val currentTotal = state.stopwatchMillis
    val split = (currentTotal - lastLapTotal).coerceAtLeast(0L)
    lastLapTotal = currentTotal
    val newLap = LapRecord(
      lapNumber = state.laps.size + 1,
      splitMillis = split,
      totalMillis = currentTotal,
    )
    _uiState.update { it.copy(laps = listOf(newLap) + it.laps) }
  }

  fun onResetStopwatch() {
    stopwatchJob?.cancel()
    stopwatchAccumulated = 0L
    lastLapTotal = 0L
    _uiState.update {
      it.copy(
        stopwatchMillis = 0L,
        stopwatchRunning = false,
        laps = emptyList(),
      )
    }
  }

  fun onSelectCountdownPreset(minutes: Int) {
    countdownJob?.cancel()
    val millis = minutes * 60_000L
    _uiState.update {
      it.copy(
        countdownTotalMillis = millis,
        countdownRemainingMillis = millis,
        countdownRunning = false,
        countdownFinished = false,
      )
    }
  }

  fun onAdjustCountdownSeconds(deltaSeconds: Int) {
    val state = _uiState.value
    if (state.countdownRunning) return
    val updated = (state.countdownRemainingMillis + deltaSeconds * 1000L).coerceIn(10_000L, 3_600_000L)
    _uiState.update {
      it.copy(
        countdownTotalMillis = updated,
        countdownRemainingMillis = updated,
        countdownFinished = false,
      )
    }
  }

  fun onToggleCountdown() {
    val state = _uiState.value
    if (state.countdownRunning) {
      pauseCountdown()
    } else {
      startCountdown()
    }
  }

  private fun startCountdown() {
    val currentRemaining = _uiState.value.countdownRemainingMillis
    val startRemaining = if (currentRemaining <= 0L) _uiState.value.countdownTotalMillis else currentRemaining
    countdownEndTime = SystemClock.elapsedRealtime() + startRemaining
    _uiState.update {
      it.copy(
        countdownRemainingMillis = startRemaining,
        countdownRunning = true,
        countdownFinished = false,
      )
    }
    countdownJob?.cancel()
    countdownJob = viewModelScope.launch {
      while (isActive) {
        val left = countdownEndTime - SystemClock.elapsedRealtime()
        if (left <= 0L) {
          _uiState.update {
            it.copy(
              countdownRemainingMillis = 0L,
              countdownRunning = false,
              countdownFinished = true,
            )
          }
          break
        }
        _uiState.update { it.copy(countdownRemainingMillis = left) }
        delay(50L)
      }
    }
  }

  private fun pauseCountdown() {
    countdownJob?.cancel()
    val left = (countdownEndTime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
    _uiState.update {
      it.copy(
        countdownRemainingMillis = left,
        countdownRunning = false,
      )
    }
  }

  fun onResetCountdown() {
    countdownJob?.cancel()
    _uiState.update {
      it.copy(
        countdownRemainingMillis = it.countdownTotalMillis,
        countdownRunning = false,
        countdownFinished = false,
      )
    }
  }

  override fun onCleared() {
    super.onCleared()
    stopwatchJob?.cancel()
    countdownJob?.cancel()
  }
}
