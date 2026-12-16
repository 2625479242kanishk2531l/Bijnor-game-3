package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.MeasurementUnit
import com.example.model.UnitCatalog
import com.example.model.UnitCategory
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ConverterUiState(
  val category: UnitCategory = UnitCategory.LENGTH,
  val availableUnits: List<MeasurementUnit> = UnitCatalog.unitsByCategory.getValue(UnitCategory.LENGTH),
  val fromUnit: MeasurementUnit = UnitCatalog.unitsByCategory.getValue(UnitCategory.LENGTH)[0],
  val toUnit: MeasurementUnit = UnitCatalog.unitsByCategory.getValue(UnitCategory.LENGTH)[4],
  val inputText: String = "1",
  val convertedText: String = formatConverted(
    UnitCatalog.convert(
      1.0,
      UnitCatalog.unitsByCategory.getValue(UnitCategory.LENGTH)[0],
      UnitCatalog.unitsByCategory.getValue(UnitCategory.LENGTH)[4],
    )
  ),
) {
  companion object {
    fun formatConverted(value: Double): String {
      if (value.isNaN() || value.isInfinite()) return "0"
      val bd = BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros()
      val plain = bd.toPlainString()
      return if (plain == "-0") "0" else plain
    }
  }
}

class ConverterViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(ConverterUiState())
  val uiState: StateFlow<ConverterUiState> = _uiState.asStateFlow()

  fun onCategorySelected(category: UnitCategory) {
    val units = UnitCatalog.unitsByCategory.getValue(category)
    val from = units.first()
    val to = units.getOrElse(1) { units.first() }
    _uiState.update { state ->
      recalculate(
        state.copy(
          category = category,
          availableUnits = units,
          fromUnit = from,
          toUnit = to,
        )
      )
    }
  }

  fun onFromUnitSelected(unit: MeasurementUnit) {
    _uiState.update { state -> recalculate(state.copy(fromUnit = unit)) }
  }

  fun onToUnitSelected(unit: MeasurementUnit) {
    _uiState.update { state -> recalculate(state.copy(toUnit = unit)) }
  }

  fun onSwapUnits() {
    _uiState.update { state ->
      recalculate(state.copy(fromUnit = state.toUnit, toUnit = state.fromUnit))
    }
  }

  fun onKeypadDigit(digit: String) {
    _uiState.update { state ->
      val nextInput = when {
        state.inputText == "0" -> digit
        state.inputText == "-0" -> "-$digit"
        state.inputText.length >= 14 -> state.inputText
        else -> state.inputText + digit
      }
      recalculate(state.copy(inputText = nextInput))
    }
  }

  fun onKeypadDecimal() {
    _uiState.update { state ->
      if (state.inputText.contains('.')) return@update state
      val nextInput = if (state.inputText.isEmpty() || state.inputText == "-") {
        "${state.inputText}0."
      } else {
        "${state.inputText}."
      }
      recalculate(state.copy(inputText = nextInput))
    }
  }

  fun onToggleNegative() {
    _uiState.update { state ->
      if (state.category != UnitCategory.TEMPERATURE) return@update state
      val next = if (state.inputText.startsWith("-")) {
        state.inputText.drop(1).ifEmpty { "0" }
      } else if (state.inputText == "0") {
        "-"
      } else {
        "-${state.inputText}"
      }
      recalculate(state.copy(inputText = next))
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      val next = if (state.inputText.length <= 1) "0" else state.inputText.dropLast(1)
      recalculate(state.copy(inputText = next))
    }
  }

  fun onClear() {
    _uiState.update { state -> recalculate(state.copy(inputText = "0")) }
  }

  private fun recalculate(state: ConverterUiState): ConverterUiState {
    val numeric = state.inputText.toDoubleOrNull() ?: 0.0
    val converted = UnitCatalog.convert(numeric, state.fromUnit, state.toUnit)
    return state.copy(convertedText = ConverterUiState.formatConverted(converted))
  }
}
