package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.CalculatorUiState
import com.example.viewmodel.CalculatorViewModel

private enum class CalcKeyStyle {
  NUMERIC,
  UTILITY,
  OPERATOR,
  EQUALS,
}

private data class CalcKey(
  val label: String,
  val style: CalcKeyStyle,
  val testTag: String,
  val onClick: () -> Unit,
)

@Composable
fun CalculatorScreen(
  viewModel: CalculatorViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val haptic = LocalHapticFeedback.current

  fun trigger(action: () -> Unit) {
    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    action()
  }

  val rows = listOf(
    listOf(
      CalcKey("AC", CalcKeyStyle.UTILITY, "calc_key_ac") { trigger(viewModel::onClear) },
      CalcKey("( )", CalcKeyStyle.UTILITY, "calc_key_paren") { trigger(viewModel::onParenthesis) },
      CalcKey("%", CalcKeyStyle.UTILITY, "calc_key_percent") { trigger(viewModel::onPercent) },
      CalcKey("÷", CalcKeyStyle.OPERATOR, "calc_key_div") { trigger { viewModel.onOperator("÷") } },
    ),
    listOf(
      CalcKey("7", CalcKeyStyle.NUMERIC, "calc_key_7") { trigger { viewModel.onDigit("7") } },
      CalcKey("8", CalcKeyStyle.NUMERIC, "calc_key_8") { trigger { viewModel.onDigit("8") } },
      CalcKey("9", CalcKeyStyle.NUMERIC, "calc_key_9") { trigger { viewModel.onDigit("9") } },
      CalcKey("×", CalcKeyStyle.OPERATOR, "calc_key_mul") { trigger { viewModel.onOperator("×") } },
    ),
    listOf(
      CalcKey("4", CalcKeyStyle.NUMERIC, "calc_key_4") { trigger { viewModel.onDigit("4") } },
      CalcKey("5", CalcKeyStyle.NUMERIC, "calc_key_5") { trigger { viewModel.onDigit("5") } },
      CalcKey("6", CalcKeyStyle.NUMERIC, "calc_key_6") { trigger { viewModel.onDigit("6") } },
      CalcKey("−", CalcKeyStyle.OPERATOR, "calc_key_sub") { trigger { viewModel.onOperator("-") } },
    ),
    listOf(
      CalcKey("1", CalcKeyStyle.NUMERIC, "calc_key_1") { trigger { viewModel.onDigit("1") } },
      CalcKey("2", CalcKeyStyle.NUMERIC, "calc_key_2") { trigger { viewModel.onDigit("2") } },
      CalcKey("3", CalcKeyStyle.NUMERIC, "calc_key_3") { trigger { viewModel.onDigit("3") } },
      CalcKey("+", CalcKeyStyle.OPERATOR, "calc_key_add") { trigger { viewModel.onOperator("+") } },
    ),
    listOf(
      CalcKey("+/−", CalcKeyStyle.UTILITY, "calc_key_sign") { trigger(viewModel::onToggleSign) },
      CalcKey("0", CalcKeyStyle.NUMERIC, "calc_key_0") { trigger { viewModel.onDigit("0") } },
      CalcKey(".", CalcKeyStyle.NUMERIC, "calc_key_dot") { trigger(viewModel::onDecimal) },
      CalcKey("=", CalcKeyStyle.EQUALS, "calc_key_equals") {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        viewModel.onEquals()
      },
    ),
  )

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isCompactHeight = maxHeight < 580.dp

    Column(
      modifier = Modifier.fillMaxHeight().widthIn(max = 560.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CalculatorDisplayCard(
        state = state,
        onBackspace = { trigger(viewModel::onBackspace) },
        onHistoryClick = { entry -> trigger { viewModel.onHistorySelected(entry) } },
        onClearHistory = { trigger(viewModel::onClearHistory) },
        modifier = Modifier.weight(if (isCompactHeight) 0.34f else 0.38f).fillMaxWidth(),
      )

      Column(
        modifier = Modifier.weight(if (isCompactHeight) 0.66f else 0.62f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rows.forEach { rowKeys ->
          Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            rowKeys.forEach { key ->
              CalculatorButton(
                key = key,
                modifier = Modifier.weight(1f).fillMaxHeight(),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CalculatorDisplayCard(
  state: CalculatorUiState,
  onBackspace: () -> Unit,
  onHistoryClick: (com.example.viewmodel.CalcHistoryEntry) -> Unit,
  onClearHistory: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val gradientBrush = Brush.verticalGradient(
    colors = listOf(
      MaterialTheme.colorScheme.surface,
      MaterialTheme.colorScheme.surfaceContainerLow,
    )
  )

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(28.dp),
    tonalElevation = 2.dp,
    border = androidx.compose.foundation.BorderStroke(
      width = 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant,
    ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(gradientBrush)
        .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // History strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (state.history.isEmpty()) {
            Icon(
              imageVector = Icons.Outlined.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.calc_history_empty),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
          } else {
            state.history.forEachIndexed { index, entry ->
              AssistChip(
                onClick = { onHistoryClick(entry) },
                label = {
                  Text(
                    text = "${entry.expression} = ${entry.result}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    maxLines = 1,
                  )
                },
                colors = AssistChipDefaults.assistChipColors(
                  containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                modifier = Modifier.testTag("calc_history_chip_$index"),
              )
            }
          }
        }

        AnimatedVisibility(
          visible = state.history.isNotEmpty(),
          enter = fadeIn(),
          exit = fadeOut(),
        ) {
          IconButton(
            onClick = onClearHistory,
            modifier = Modifier.testTag("calc_clear_history_button").minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteSweep,
              contentDescription = stringResource(R.string.calc_clear_history),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Main expression & preview
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
      ) {
        val displayFontSize = when {
          state.expression.length > 16 -> 26.sp
          state.expression.length > 11 -> 34.sp
          else -> 44.sp
        }

        Text(
          text = if (state.hasError) stringResource(R.string.calc_error) else state.expression,
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = displayFontSize,
          lineHeight = displayFontSize * 1.15f,
          color = if (state.hasError) {
            MaterialTheme.colorScheme.error
          } else {
            MaterialTheme.colorScheme.onSurface
          },
          textAlign = TextAlign.End,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.fillMaxWidth().testTag("calc_expression_text"),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = onBackspace,
            modifier = Modifier.testTag("calc_key_backspace").minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.Backspace,
              contentDescription = "Backspace",
              tint = MaterialTheme.colorScheme.primary,
            )
          }

          Text(
            text = if (state.livePreview.isNotEmpty()) "= ${state.livePreview}" else "",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("calc_preview_text"),
          )
        }
      }
    }
  }
}

@Composable
private fun CalculatorButton(
  key: CalcKey,
  modifier: Modifier = Modifier,
) {
  val containerColor: Color
  val contentColor: Color
  when (key.style) {
    CalcKeyStyle.NUMERIC -> {
      containerColor = MaterialTheme.colorScheme.surface
      contentColor = MaterialTheme.colorScheme.onSurface
    }
    CalcKeyStyle.UTILITY -> {
      containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
      contentColor = MaterialTheme.colorScheme.onSurface
    }
    CalcKeyStyle.OPERATOR -> {
      containerColor = MaterialTheme.colorScheme.secondaryContainer
      contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    }
    CalcKeyStyle.EQUALS -> {
      containerColor = MaterialTheme.colorScheme.primary
      contentColor = MaterialTheme.colorScheme.onPrimary
    }
  }

  Surface(
    onClick = key.onClick,
    modifier = modifier.minimumInteractiveComponentSize().testTag(key.testTag),
    shape = RoundedCornerShape(22.dp),
    color = containerColor,
    contentColor = contentColor,
    tonalElevation = if (key.style == CalcKeyStyle.NUMERIC) 1.dp else 0.dp,
    border = if (key.style == CalcKeyStyle.NUMERIC) {
      androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    } else {
      null
    },
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
      Text(
        text = key.label,
        fontFamily = if (key.style == CalcKeyStyle.NUMERIC) {
          JetBrainsMonoFontFamily
        } else {
          MaterialTheme.typography.titleLarge.fontFamily
        },
        fontWeight = FontWeight.SemiBold,
        fontSize = if (key.label.length > 2) 18.sp else 23.sp,
      )
    }
  }
}
