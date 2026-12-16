package com.example.viewmodel

import androidx.lifecycle.ViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CalcHistoryEntry(
  val expression: String,
  val result: String,
)

data class CalculatorUiState(
  val expression: String = "0",
  val livePreview: String = "",
  val hasError: Boolean = false,
  val justEvaluated: Boolean = false,
  val history: List<CalcHistoryEntry> = emptyList(),
)

class CalculatorViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(CalculatorUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  fun onDigit(digit: String) {
    _uiState.update { state ->
      val base = if (state.justEvaluated || state.hasError) "" else state.expression
      val next = when {
        base.isEmpty() || base == "0" -> digit
        else -> base + digit
      }
      state.copy(
        expression = next,
        livePreview = computePreview(next),
        hasError = false,
        justEvaluated = false,
      )
    }
  }

  fun onDecimal() {
    _uiState.update { state ->
      val base = if (state.justEvaluated || state.hasError) "0" else state.expression
      val lastToken = base.takeLastWhile { it.isDigit() || it == '.' }
      if (lastToken.contains('.')) return@update state
      val next = if (base.lastOrNull()?.let { !it.isDigit() && it != '.' } == true) {
        "${base}0."
      } else {
        "$base."
      }
      state.copy(
        expression = next,
        livePreview = computePreview(next),
        hasError = false,
        justEvaluated = false,
      )
    }
  }

  fun onOperator(op: String) {
    _uiState.update { state ->
      if (state.hasError) return@update state
      val expr = state.expression
      val lastChar = expr.lastOrNull()
      val next = when {
        expr == "0" && op == "-" -> "-"
        lastChar != null && isOperatorChar(lastChar) -> expr.dropLast(1) + op
        lastChar == '(' && op != "-" -> expr
        else -> expr + op
      }
      state.copy(
        expression = next,
        livePreview = computePreview(next),
        justEvaluated = false,
      )
    }
  }

  fun onParenthesis() {
    _uiState.update { state ->
      val expr = if (state.justEvaluated || state.hasError) "" else state.expression
      val openCount = expr.count { it == '(' }
      val closeCount = expr.count { it == ')' }
      val last = expr.lastOrNull()
      val next = when {
        expr.isEmpty() || expr == "0" -> "("
        openCount > closeCount && (last?.isDigit() == true || last == ')' || last == '%') -> "$expr)"
        last?.isDigit() == true || last == ')' || last == '%' -> "$expr×("
        else -> "$expr("
      }
      state.copy(
        expression = next,
        livePreview = computePreview(next),
        hasError = false,
        justEvaluated = false,
      )
    }
  }

  fun onPercent() {
    _uiState.update { state ->
      if (state.hasError) return@update state
      val expr = state.expression
      val last = expr.lastOrNull()
      if (last == null || (!last.isDigit() && last != ')')) return@update state
      val next = "$expr%"
      state.copy(
        expression = next,
        livePreview = computePreview(next),
        justEvaluated = false,
      )
    }
  }

  fun onToggleSign() {
    _uiState.update { state ->
      if (state.hasError || state.expression == "0") return@update state
      val expr = state.expression
      val next = if (expr.startsWith("-(") && expr.endsWith(")")) {
        expr.drop(2).dropLast(1)
      } else if (expr.startsWith("-") && expr.drop(1).all { it.isDigit() || it == '.' }) {
        expr.drop(1)
      } else if (expr.all { it.isDigit() || it == '.' }) {
        "-$expr"
      } else {
        "-($expr)"
      }
      state.copy(
        expression = next,
        livePreview = computePreview(next),
        justEvaluated = false,
      )
    }
  }

  fun onBackspace() {
    _uiState.update { state ->
      if (state.hasError || state.justEvaluated) {
        return@update state.copy(expression = "0", livePreview = "", hasError = false, justEvaluated = false)
      }
      val next = if (state.expression.length <= 1) "0" else state.expression.dropLast(1)
      state.copy(
        expression = next,
        livePreview = computePreview(next),
      )
    }
  }

  fun onClear() {
    _uiState.update { state ->
      state.copy(
        expression = "0",
        livePreview = "",
        hasError = false,
        justEvaluated = false,
      )
    }
  }

  fun onClearHistory() {
    _uiState.update { it.copy(history = emptyList()) }
  }

  fun onHistorySelected(entry: CalcHistoryEntry) {
    _uiState.update {
      it.copy(
        expression = entry.result,
        livePreview = "",
        hasError = false,
        justEvaluated = true,
      )
    }
  }

  fun onEquals() {
    _uiState.update { state ->
      if (state.hasError) return@update state
      val evaluated = evaluateExpression(state.expression)
      if (evaluated == null) {
        state.copy(livePreview = "", hasError = true, justEvaluated = false)
      } else {
        val formatted = formatResult(evaluated)
        val updatedHistory = if (state.expression != formatted) {
          (listOf(CalcHistoryEntry(state.expression, formatted)) + state.history).take(20)
        } else {
          state.history
        }
        state.copy(
          expression = formatted,
          livePreview = "",
          hasError = false,
          justEvaluated = true,
          history = updatedHistory,
        )
      }
    }
  }

  private fun computePreview(expression: String): String {
    if (expression.all { it.isDigit() || it == '.' || it == '-' }) return ""
    val value = evaluateExpression(expression) ?: return ""
    return formatResult(value)
  }

  private fun isOperatorChar(c: Char): Boolean = c == '+' || c == '-' || c == '×' || c == '÷'

  private fun formatResult(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    val bd = BigDecimal.valueOf(value).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
  }

  private fun evaluateExpression(raw: String): Double? {
    val sanitized = raw
      .replace('×', '*')
      .replace('÷', '/')
      .replace(" ", "")
    if (sanitized.isEmpty()) return null
    val parser = ExpressionParser(sanitized)
    return try {
      val value = parser.parseExpression()
      if (parser.isAtEnd() && !value.isNaN() && !value.isInfinite()) value else null
    } catch (_: Exception) {
      null
    }
  }

  private class ExpressionParser(private val input: String) {
    private var pos = 0

    fun isAtEnd(): Boolean = pos >= input.length

    fun parseExpression(): Double {
      var x = parseTerm()
      while (pos < input.length) {
        when (input[pos]) {
          '+' -> {
            pos++
            x += parseTerm()
          }
          '-' -> {
            pos++
            x -= parseTerm()
          }
          else -> break
        }
      }
      return x
    }

    private fun parseTerm(): Double {
      var x = parseFactor()
      while (pos < input.length) {
        when (input[pos]) {
          '*' -> {
            pos++
            x *= parseFactor()
          }
          '/' -> {
            pos++
            val denom = parseFactor()
            if (denom == 0.0) throw ArithmeticException("Division by zero")
            x /= denom
          }
          else -> break
        }
      }
      return x
    }

    private fun parseFactor(): Double {
      if (pos < input.length && input[pos] == '+') {
        pos++
        return parseFactor()
      }
      if (pos < input.length && input[pos] == '-') {
        pos++
        return -parseFactor()
      }

      var x: Double
      if (pos < input.length && input[pos] == '(') {
        pos++
        x = parseExpression()
        if (pos >= input.length || input[pos] != ')') {
          throw IllegalArgumentException("Missing closing parenthesis")
        }
        pos++
      } else {
        val start = pos
        while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
          pos++
        }
        if (start == pos) throw IllegalArgumentException("Unexpected character")
        x = input.substring(start, pos).toDouble()
      }

      while (pos < input.length && input[pos] == '%') {
        pos++
        x /= 100.0
      }

      return x
    }
  }
}
