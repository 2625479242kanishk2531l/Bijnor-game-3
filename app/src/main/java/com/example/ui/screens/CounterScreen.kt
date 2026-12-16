package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.CounterViewModel
import com.example.viewmodel.TallyCounter

@Composable
fun CounterScreen(
  viewModel: CounterViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val haptic = LocalHapticFeedback.current
  var showCreateDialog by remember { mutableStateOf(false) }

  val active = state.activeCounter

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 680.dp

    Column(
      modifier = Modifier.fillMaxHeight().widthIn(max = 760.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (isWide) {
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          ActiveCounterHeroCard(
            counter = active,
            onIncrement = { step ->
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onIncrement(active.id, step)
            },
            onDecrement = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onDecrement(active.id)
            },
            onReset = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              viewModel.onReset(active.id)
            },
            modifier = Modifier.weight(1.1f).fillMaxHeight(),
          )

          CounterListSection(
            counters = state.counters,
            activeCounterId = state.activeCounterId,
            onSelect = viewModel::onSelectCounter,
            onQuickIncrement = { id ->
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onIncrement(id)
            },
            onDelete = viewModel::onDeleteCounter,
            onOpenCreate = { showCreateDialog = true },
            modifier = Modifier.weight(0.9f).fillMaxHeight(),
          )
        }
      } else {
        ActiveCounterHeroCard(
          counter = active,
          onIncrement = { step ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onIncrement(active.id, step)
          },
          onDecrement = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onDecrement(active.id)
          },
          onReset = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.onReset(active.id)
          },
          modifier = Modifier.weight(0.55f).fillMaxWidth(),
        )

        CounterListSection(
          counters = state.counters,
          activeCounterId = state.activeCounterId,
          onSelect = viewModel::onSelectCounter,
          onQuickIncrement = { id ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onIncrement(id)
          },
          onDelete = viewModel::onDeleteCounter,
          onOpenCreate = { showCreateDialog = true },
          modifier = Modifier.weight(0.45f).fillMaxWidth(),
        )
      }
    }
  }

  if (showCreateDialog) {
    AddCounterDialog(
      onDismiss = { showCreateDialog = false },
      onConfirm = { label ->
        viewModel.onAddCounter(label)
        showCreateDialog = false
      },
    )
  }
}

@Composable
private fun ActiveCounterHeroCard(
  counter: TallyCounter,
  onIncrement: (Int) -> Unit,
  onDecrement: () -> Unit,
  onReset: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(20.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = counter.label,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        IconButton(
          onClick = onReset,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("counter_reset_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = stringResource(R.string.counter_reset_cd),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Text(
        text = counter.count.toString(),
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 68.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.testTag("counter_active_value"),
      )

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilledTonalIconButton(
            onClick = onDecrement,
            enabled = counter.count > 0,
            modifier = Modifier.size(64.dp).testTag("counter_decrement_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Remove,
              contentDescription = stringResource(R.string.counter_decrement_cd),
              modifier = Modifier.size(28.dp),
            )
          }

          Button(
            onClick = { onIncrement(1) },
            shape = CircleShape,
            modifier = Modifier.size(width = 132.dp, height = 64.dp).testTag("counter_increment_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Add,
              contentDescription = stringResource(R.string.counter_increment_cd),
              modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "+1",
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          AssistChip(
            onClick = { onIncrement(5) },
            label = { Text("+5", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold) },
            modifier = Modifier.testTag("counter_plus_5_chip"),
          )
          AssistChip(
            onClick = { onIncrement(10) },
            label = { Text("+10", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold) },
            modifier = Modifier.testTag("counter_plus_10_chip"),
          )
        }
      }
    }
  }
}

@Composable
private fun CounterListSection(
  counters: List<TallyCounter>,
  activeCounterId: Long,
  onSelect: (Long) -> Unit,
  onQuickIncrement: (Long) -> Unit,
  onDelete: (Long) -> Unit,
  onOpenCreate: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "All Counters",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        FilledTonalButton(
          onClick = onOpenCreate,
          modifier = Modifier.testTag("counter_add_button"),
        ) {
          Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(stringResource(R.string.counter_add))
        }
      }

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(counters, key = { it.id }) { item ->
          val isSelected = item.id == activeCounterId
          Surface(
            onClick = { onSelect(item.id) },
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            } else {
              MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
              width = if (isSelected) 1.5.dp else 1.dp,
              color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier.testTag("counter_card_${item.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.label,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${item.count}",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 18.sp,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                if (counters.size > 1) {
                  IconButton(
                    onClick = { onDelete(item.id) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("counter_delete_${item.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.DeleteOutline,
                      contentDescription = stringResource(R.string.counter_delete_cd),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                FilledTonalIconButton(
                  onClick = { onQuickIncrement(item.id) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("counter_quick_add_${item.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.counter_increment_cd),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AddCounterDialog(
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var label by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.counter_dialog_title)) },
    text = {
      OutlinedTextField(
        value = label,
        onValueChange = { if (it.length <= 28) label = it },
        label = { Text(stringResource(R.string.counter_name_hint)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("counter_label_input"),
      )
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(label) },
        modifier = Modifier.testTag("counter_dialog_confirm"),
      ) {
        Text(stringResource(R.string.dialog_create))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.dialog_cancel))
      }
    },
  )
}
