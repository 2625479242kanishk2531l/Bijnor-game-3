package com.example.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TallyCounter(
  val id: Long,
  val label: String,
  val count: Int = 0,
)

data class CounterUiState(
  val counters: List<TallyCounter> = listOf(
    TallyCounter(id = 1L, label = "Quick Tally", count = 0),
  ),
  val activeCounterId: Long = 1L,
) {
  val activeCounter: TallyCounter
    get() = counters.firstOrNull { it.id == activeCounterId } ?: counters.first()
}

class CounterViewModel : ViewModel() {

  private var nextId = 2L

  private val _uiState = MutableStateFlow(CounterUiState())
  val uiState: StateFlow<CounterUiState> = _uiState.asStateFlow()

  fun onSelectCounter(id: Long) {
    _uiState.update { it.copy(activeCounterId = id) }
  }

  fun onIncrement(id: Long, step: Int = 1) {
    _uiState.update { state ->
      state.copy(
        counters = state.counters.map { counter ->
          if (counter.id == id) counter.copy(count = counter.count + step) else counter
        }
      )
    }
  }

  fun onDecrement(id: Long, step: Int = 1) {
    _uiState.update { state ->
      state.copy(
        counters = state.counters.map { counter ->
          if (counter.id == id) counter.copy(count = (counter.count - step).coerceAtLeast(0)) else counter
        }
      )
    }
  }

  fun onReset(id: Long) {
    _uiState.update { state ->
      state.copy(
        counters = state.counters.map { counter ->
          if (counter.id == id) counter.copy(count = 0) else counter
        }
      )
    }
  }

  fun onAddCounter(rawLabel: String) {
    val label = rawLabel.trim().ifEmpty { "Counter $nextId" }
    val newCounter = TallyCounter(id = nextId++, label = label, count = 0)
    _uiState.update { state ->
      state.copy(
        counters = state.counters + newCounter,
        activeCounterId = newCounter.id,
      )
    }
  }

  fun onDeleteCounter(id: Long) {
    _uiState.update { state ->
      if (state.counters.size <= 1) return@update state
      val remaining = state.counters.filterNot { it.id == id }
      val nextActive = if (state.activeCounterId == id) remaining.first().id else state.activeCounterId
      state.copy(
        counters = remaining,
        activeCounterId = nextActive,
      )
    }
  }
}
