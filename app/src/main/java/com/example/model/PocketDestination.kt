package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ExposurePlus1
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ExposurePlus1
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

const val ROUTE_CALCULATOR = "calculator"
const val ROUTE_CONVERTER = "converter"
const val ROUTE_TIMER = "timer"
const val ROUTE_COUNTER = "counter"

enum class PocketDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  Calculator(
    route = ROUTE_CALCULATOR,
    labelRes = R.string.nav_calculator,
    selectedIcon = Icons.Filled.Calculate,
    unselectedIcon = Icons.Outlined.Calculate,
    testTag = "nav_calculator",
  ),
  Converter(
    route = ROUTE_CONVERTER,
    labelRes = R.string.nav_converter,
    selectedIcon = Icons.Filled.SwapHoriz,
    unselectedIcon = Icons.Outlined.SwapHoriz,
    testTag = "nav_converter",
  ),
  Timer(
    route = ROUTE_TIMER,
    labelRes = R.string.nav_timer,
    selectedIcon = Icons.Filled.Timer,
    unselectedIcon = Icons.Outlined.Timer,
    testTag = "nav_timer",
  ),
  Counter(
    route = ROUTE_COUNTER,
    labelRes = R.string.nav_counter,
    selectedIcon = Icons.Filled.ExposurePlus1,
    unselectedIcon = Icons.Outlined.ExposurePlus1,
    testTag = "nav_counter",
  ),
}
