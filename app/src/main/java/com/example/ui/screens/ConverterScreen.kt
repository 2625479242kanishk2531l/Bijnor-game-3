package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.MeasurementUnit
import com.example.model.UnitCategory
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.viewmodel.ConverterViewModel

@Composable
fun ConverterScreen(
  viewModel: ConverterViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val haptic = LocalHapticFeedback.current

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 680.dp

    Column(
      modifier = Modifier.fillMaxHeight().widthIn(max = 760.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Category selector strip
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        UnitCategory.entries.forEach { category ->
          val selected = category == state.category
          FilterChip(
            selected = selected,
            onClick = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onCategorySelected(category)
            },
            label = {
              Text(
                text = category.title,
                style = MaterialTheme.typography.labelLarge,
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("converter_cat_${category.name.lowercase()}"),
          )
        }
      }

      if (isWide) {
        Row(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          ConversionPairCards(
            inputText = state.inputText,
            convertedText = state.convertedText,
            fromUnit = state.fromUnit,
            toUnit = state.toUnit,
            availableUnits = state.availableUnits,
            onFromSelected = viewModel::onFromUnitSelected,
            onToSelected = viewModel::onToUnitSelected,
            onSwap = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              viewModel.onSwapUnits()
            },
            onClear = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onClear()
            },
            modifier = Modifier.weight(1.1f).fillMaxHeight(),
          )

          ConverterKeypad(
            allowNegative = state.category == UnitCategory.TEMPERATURE,
            onDigit = { digit ->
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onKeypadDigit(digit)
            },
            onDecimal = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onKeypadDecimal()
            },
            onToggleNegative = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onToggleNegative()
            },
            onBackspace = {
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
              viewModel.onBackspace()
            },
            modifier = Modifier.weight(0.9f).fillMaxHeight(),
          )
        }
      } else {
        ConversionPairCards(
          inputText = state.inputText,
          convertedText = state.convertedText,
          fromUnit = state.fromUnit,
          toUnit = state.toUnit,
          availableUnits = state.availableUnits,
          onFromSelected = viewModel::onFromUnitSelected,
          onToSelected = viewModel::onToUnitSelected,
          onSwap = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            viewModel.onSwapUnits()
          },
          onClear = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onClear()
          },
          modifier = Modifier.weight(0.46f).fillMaxWidth(),
        )

        ConverterKeypad(
          allowNegative = state.category == UnitCategory.TEMPERATURE,
          onDigit = { digit ->
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onKeypadDigit(digit)
          },
          onDecimal = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onKeypadDecimal()
          },
          onToggleNegative = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onToggleNegative()
          },
          onBackspace = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            viewModel.onBackspace()
          },
          modifier = Modifier.weight(0.54f).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun ConversionPairCards(
  inputText: String,
  convertedText: String,
  fromUnit: MeasurementUnit,
  toUnit: MeasurementUnit,
  availableUnits: List<MeasurementUnit>,
  onFromSelected: (MeasurementUnit) -> Unit,
  onToSelected: (MeasurementUnit) -> Unit,
  onSwap: () -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      UnitValueCard(
        label = stringResource(R.string.converter_from),
        valueText = inputText,
        selectedUnit = fromUnit,
        availableUnits = availableUnits,
        onUnitSelected = onFromSelected,
        isHighlighted = true,
        trailingAction = {
          TextButton(
            onClick = onClear,
            modifier = Modifier.testTag("converter_clear_button"),
          ) {
            Text(stringResource(R.string.converter_clear))
          }
        },
        valueTestTag = "converter_from_value",
        dropdownTestTag = "converter_from_dropdown",
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )

      UnitValueCard(
        label = stringResource(R.string.converter_to),
        valueText = convertedText,
        selectedUnit = toUnit,
        availableUnits = availableUnits,
        onUnitSelected = onToSelected,
        isHighlighted = false,
        trailingAction = null,
        valueTestTag = "converter_to_value",
        dropdownTestTag = "converter_to_dropdown",
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    }

    // Layered overlap swap button
    Surface(
      onClick = onSwap,
      shape = CircleShape,
      color = MaterialTheme.colorScheme.secondary,
      contentColor = MaterialTheme.colorScheme.onSecondary,
      shadowElevation = 4.dp,
      modifier = Modifier
        .zIndex(2f)
        .size(48.dp)
        .offset(y = 0.dp)
        .testTag("converter_swap_button"),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Filled.SwapVert,
          contentDescription = stringResource(R.string.converter_swap_cd),
        )
      }
    }
  }
}

@Composable
private fun UnitValueCard(
  label: String,
  valueText: String,
  selectedUnit: MeasurementUnit,
  availableUnits: List<MeasurementUnit>,
  onUnitSelected: (MeasurementUnit) -> Unit,
  isHighlighted: Boolean,
  trailingAction: (@Composable () -> Unit)?,
  valueTestTag: String,
  dropdownTestTag: String,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(24.dp),
    color = if (isHighlighted) {
      MaterialTheme.colorScheme.surface
    } else {
      MaterialTheme.colorScheme.surfaceContainerLow
    },
    border = BorderStroke(
      width = if (isHighlighted) 1.5.dp else 1.dp,
      color = if (isHighlighted) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
      } else {
        MaterialTheme.colorScheme.outlineVariant
      },
    ),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box {
          Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.minimumInteractiveComponentSize().testTag(dropdownTestTag),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "$label · ${selectedUnit.name} (${selectedUnit.symbol})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = "Choose unit",
                modifier = Modifier.size(18.dp),
              )
            }
          }

          DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
          ) {
            availableUnits.forEach { unit ->
              DropdownMenuItem(
                text = {
                  Text(
                    text = "${unit.name} (${unit.symbol})",
                    style = MaterialTheme.typography.bodyLarge,
                  )
                },
                onClick = {
                  expanded = false
                  onUnitSelected(unit)
                },
              )
            }
          }
        }

        trailingAction?.invoke()
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Text(
          text = valueText,
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = if (valueText.length > 10) 26.sp else 34.sp,
          color = if (isHighlighted) {
            MaterialTheme.colorScheme.onSurface
          } else {
            MaterialTheme.colorScheme.secondary
          },
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).testTag(valueTestTag),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = selectedUnit.symbol,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ConverterKeypad(
  allowNegative: Boolean,
  onDigit: (String) -> Unit,
  onDecimal: () -> Unit,
  onToggleNegative: () -> Unit,
  onBackspace: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rows = listOf(
    listOf("7", "8", "9"),
    listOf("4", "5", "6"),
    listOf("1", "2", "3"),
    listOf(if (allowNegative) "+/−" else ".", "0", "BACKSPACE"),
  )

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    if (allowNegative) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        Surface(
          onClick = onDecimal,
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          modifier = Modifier.testTag("converter_key_dot"),
        ) {
          Text(
            text = "Decimal (.)",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }
    }

    rows.forEach { row ->
      Row(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row.forEach { item ->
          Surface(
            onClick = {
              when (item) {
                "." -> onDecimal()
                "+/−" -> onToggleNegative()
                "BACKSPACE" -> onBackspace()
                else -> onDigit(item)
              }
            },
            shape = RoundedCornerShape(20.dp),
            color = if (item == "BACKSPACE") {
              MaterialTheme.colorScheme.secondaryContainer
            } else {
              MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .testTag("converter_key_${item.lowercase()}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              if (item == "BACKSPACE") {
                Icon(
                  imageVector = Icons.AutoMirrored.Outlined.Backspace,
                  contentDescription = "Backspace",
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              } else {
                Text(
                  text = item,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 22.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }
  }
}
