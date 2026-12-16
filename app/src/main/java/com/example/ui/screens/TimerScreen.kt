package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.LapRecord
import com.example.viewmodel.TimerMode
import com.example.viewmodel.TimerUiState
import com.example.viewmodel.TimerViewModel

@Composable
fun TimerScreen(
  viewModel: TimerViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val haptic = LocalHapticFeedback.current

  LaunchedEffect(state.countdownFinished) {
    if (state.countdownFinished) {
      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
  }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 680.dp

    Column(
      modifier = Modifier.fillMaxHeight().widthIn(max = 760.dp).fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SingleChoiceSegmentedButtonRow(
        modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
      ) {
        SegmentedButton(
          selected = state.mode == TimerMode.STOPWATCH,
          onClick = { viewModel.onModeSelected(TimerMode.STOPWATCH) },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("timer_mode_stopwatch"),
        ) {
          Text(stringResource(R.string.timer_mode_stopwatch))
        }
        SegmentedButton(
          selected = state.mode == TimerMode.COUNTDOWN,
          onClick = { viewModel.onModeSelected(TimerMode.COUNTDOWN) },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("timer_mode_countdown"),
        ) {
          Text(stringResource(R.string.timer_mode_countdown))
        }
      }

      if (isWide) {
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          TimerDialSection(
            state = state,
            onToggleStopwatch = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onToggleStopwatch()
            },
            onLapStopwatch = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onLapStopwatch()
            },
            onResetStopwatch = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              viewModel.onResetStopwatch()
            },
            onToggleCountdown = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onToggleCountdown()
            },
            onResetCountdown = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              viewModel.onResetCountdown()
            },
            onAdjustSeconds = viewModel::onAdjustCountdownSeconds,
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )

          TimerSecondaryPanel(
            state = state,
            onSelectPreset = viewModel::onSelectCountdownPreset,
            modifier = Modifier.weight(1f).fillMaxHeight(),
          )
        }
      } else {
        TimerDialSection(
          state = state,
          onToggleStopwatch = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onToggleStopwatch()
          },
          onLapStopwatch = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onLapStopwatch()
          },
          onResetStopwatch = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.onResetStopwatch()
          },
          onToggleCountdown = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onToggleCountdown()
          },
          onResetCountdown = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.onResetCountdown()
          },
          onAdjustSeconds = viewModel::onAdjustCountdownSeconds,
          modifier = Modifier.weight(0.58f).fillMaxWidth(),
        )

        TimerSecondaryPanel(
          state = state,
          onSelectPreset = viewModel::onSelectCountdownPreset,
          modifier = Modifier.weight(0.42f).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun TimerDialSection(
  state: TimerUiState,
  onToggleStopwatch: () -> Unit,
  onLapStopwatch: () -> Unit,
  onResetStopwatch: () -> Unit,
  onToggleCountdown: () -> Unit,
  onResetCountdown: () -> Unit,
  onAdjustSeconds: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isStopwatch = state.mode == TimerMode.STOPWATCH
  val progress = if (isStopwatch) {
    ((state.stopwatchMillis % 60_000L) / 60_000f).coerceIn(0f, 1f)
  } else {
    if (state.countdownTotalMillis > 0L) {
      (state.countdownRemainingMillis.toFloat() / state.countdownTotalMillis.toFloat()).coerceIn(0f, 1f)
    } else {
      0f
    }
  }

  val formattedMain = if (isStopwatch) {
    formatStopwatch(state.stopwatchMillis)
  } else {
    formatCountdown(state.countdownRemainingMillis)
  }

  val isRunning = if (isStopwatch) state.stopwatchRunning else state.countdownRunning
  val ringTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
  val ringAccentColor = if (isStopwatch) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceEvenly,
  ) {
    Box(
      modifier = Modifier.size(210.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        val strokePx = 12.dp.toPx()
        val diameter = minOf(size.width, size.height) - strokePx
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)

        drawArc(
          color = ringTrackColor,
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )

        drawArc(
          color = ringAccentColor,
          startAngle = -90f,
          sweepAngle = progress * 360f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = formattedMain,
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = if (isStopwatch) 32.sp else 38.sp,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.testTag("timer_display_text"),
        )
        AnimatedVisibility(visible = !isStopwatch && state.countdownFinished) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.NotificationsActive,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = stringResource(R.string.timer_finished),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }

    if (!isStopwatch && !isRunning) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = { onAdjustSeconds(-30) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("timer_minus_30s"),
        ) {
          Text("−30s", fontFamily = JetBrainsMonoFontFamily)
        }
        OutlinedButton(
          onClick = { onAdjustSeconds(30) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("timer_plus_30s"),
        ) {
          Text("+30s", fontFamily = JetBrainsMonoFontFamily)
        }
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (isStopwatch) {
        FilledTonalButton(
          onClick = if (isRunning) onLapStopwatch else onResetStopwatch,
          enabled = isRunning || state.stopwatchMillis > 0L,
          modifier = Modifier.height(52.dp).testTag("timer_secondary_button"),
        ) {
          Icon(
            imageVector = if (isRunning) Icons.Filled.Flag else Icons.Filled.Refresh,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(if (isRunning) R.string.timer_lap else R.string.timer_reset),
          )
        }

        Button(
          onClick = onToggleStopwatch,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isRunning) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
          ),
          modifier = Modifier.height(52.dp).widthIn(min = 132.dp).testTag("timer_primary_button"),
        ) {
          Icon(
            imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(
              when {
                isRunning -> R.string.timer_pause
                state.stopwatchMillis > 0L -> R.string.timer_resume
                else -> R.string.timer_start
              }
            ),
          )
        }
      } else {
        FilledTonalButton(
          onClick = onResetCountdown,
          modifier = Modifier.height(52.dp).testTag("timer_secondary_button"),
        ) {
          Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.timer_reset))
        }

        Button(
          onClick = onToggleCountdown,
          modifier = Modifier.height(52.dp).widthIn(min = 132.dp).testTag("timer_primary_button"),
        ) {
          Icon(
            imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = null,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(if (isRunning) R.string.timer_pause else R.string.timer_start),
          )
        }
      }
    }
  }
}

@Composable
private fun TimerSecondaryPanel(
  state: TimerUiState,
  onSelectPreset: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    if (state.mode == TimerMode.STOPWATCH) {
      if (state.laps.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().padding(20.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.timer_laps_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(state.laps, key = { it.lapNumber }) { lap ->
            LapRow(lap = lap)
          }
        }
      }
    } else {
      val presets = listOf(1, 3, 5, 10, 15, 25)
      Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Quick Presets",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          presets.forEach { mins ->
            val selected = state.countdownTotalMillis == mins * 60_000L
            FilterChip(
              selected = selected,
              onClick = { onSelectPreset(mins) },
              label = {
                Text(
                  text = "${mins}m",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.SemiBold,
                )
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("timer_preset_${mins}m"),
            )
          }
        }
        Text(
          text = "Tap a preset anytime or fine-tune with ±30s before starting.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun LapRow(lap: LapRecord) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Lap ${lap.lapNumber.toString().padStart(2, '0')}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
      )
      Text(
        text = "+${formatStopwatch(lap.splitMillis)}",
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = formatStopwatch(lap.totalMillis),
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

private fun formatStopwatch(millis: Long): String {
  val totalCentis = millis / 10L
  val centis = (totalCentis % 100L).toInt()
  val totalSeconds = totalCentis / 100L
  val seconds = (totalSeconds % 60L).toInt()
  val minutes = (totalSeconds / 60L).toInt()
  return "%02d:%02d.%02d".format(minutes, seconds, centis)
}

private fun formatCountdown(millis: Long): String {
  val totalSeconds = ((millis + 999L) / 1000L).coerceAtLeast(0L)
  val seconds = (totalSeconds % 60L).toInt()
  val minutes = (totalSeconds / 60L).toInt()
  return "%02d:%02d".format(minutes, seconds)
}
