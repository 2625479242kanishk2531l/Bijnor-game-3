package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.PocketDestination
import com.example.model.ROUTE_CALCULATOR
import com.example.model.ROUTE_CONVERTER
import com.example.model.ROUTE_COUNTER
import com.example.model.ROUTE_TIMER
import com.example.ui.components.PocketKitTopBar
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.CounterScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.theme.PocketKitTheme
import com.example.viewmodel.CalculatorViewModel
import com.example.viewmodel.ConverterViewModel
import com.example.viewmodel.CounterViewModel
import com.example.viewmodel.TimerViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val systemDark = isSystemInDarkTheme()
      var isDarkTheme by rememberSaveable { mutableStateOf(systemDark) }

      PocketKitTheme(darkTheme = isDarkTheme) {
        PocketKitApp(
          isDarkTheme = isDarkTheme,
          onToggleTheme = { isDarkTheme = !isDarkTheme },
        )
      }
    }
  }
}

@Composable
fun PocketKitApp(
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
) {
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_CALCULATOR

  val calculatorViewModel: CalculatorViewModel = viewModel()
  val converterViewModel: ConverterViewModel = viewModel()
  val timerViewModel: TimerViewModel = viewModel()
  val counterViewModel: CounterViewModel = viewModel()

  val currentSectionTitle = when (currentRoute) {
    ROUTE_CONVERTER -> stringResource(R.string.converter_title)
    ROUTE_TIMER -> stringResource(R.string.timer_title)
    ROUTE_COUNTER -> stringResource(R.string.counter_title)
    else -> stringResource(R.string.calc_title)
  }

  fun navigateTo(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    if (useRail) {
      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxHeight(),
          ) {
            PocketDestination.entries.forEach { destination ->
              val selected = currentRoute == destination.route
              val label = stringResource(destination.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTo(destination.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(destination.testTag),
              )
            }
          }

          Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            PocketKitTopBar(
              sectionTitle = currentSectionTitle,
              isDarkTheme = isDarkTheme,
              onToggleTheme = onToggleTheme,
            )
            Box(modifier = Modifier.weight(1f)) {
              PocketNavHost(
                navController = navController,
                calculatorViewModel = calculatorViewModel,
                converterViewModel = converterViewModel,
                timerViewModel = timerViewModel,
                counterViewModel = counterViewModel,
              )
            }
          }
        }
      }
    } else {
      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
          PocketKitTopBar(
            sectionTitle = currentSectionTitle,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
          )
        },
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            windowInsets = WindowInsets.navigationBars,
          ) {
            PocketDestination.entries.forEach { destination ->
              val selected = currentRoute == destination.route
              val label = stringResource(destination.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTo(destination.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(destination.testTag),
              )
            }
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          PocketNavHost(
            navController = navController,
            calculatorViewModel = calculatorViewModel,
            converterViewModel = converterViewModel,
            timerViewModel = timerViewModel,
            counterViewModel = counterViewModel,
          )
        }
      }
    }
  }
}

@Composable
private fun PocketNavHost(
  navController: androidx.navigation.NavHostController,
  calculatorViewModel: CalculatorViewModel,
  converterViewModel: ConverterViewModel,
  timerViewModel: TimerViewModel,
  counterViewModel: CounterViewModel,
) {
  NavHost(
    navController = navController,
    startDestination = ROUTE_CALCULATOR,
  ) {
    composable(ROUTE_CALCULATOR) {
      CalculatorScreen(viewModel = calculatorViewModel)
    }
    composable(ROUTE_CONVERTER) {
      ConverterScreen(viewModel = converterViewModel)
    }
    composable(ROUTE_TIMER) {
      TimerScreen(viewModel = timerViewModel)
    }
    composable(ROUTE_COUNTER) {
      CounterScreen(viewModel = counterViewModel)
    }
  }
}
