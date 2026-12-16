package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val PocketKitDarkColorScheme = darkColorScheme(
  primary = CoralPrimaryDark,
  onPrimary = CoralOnPrimaryDark,
  primaryContainer = CoralPrimaryContainerDark,
  onPrimaryContainer = CoralOnPrimaryContainerDark,
  secondary = TealSecondaryDark,
  onSecondary = TealOnSecondaryDark,
  secondaryContainer = TealSecondaryContainerDark,
  onSecondaryContainer = TealOnSecondaryContainerDark,
  tertiary = NavyTertiaryDark,
  onTertiary = NavyOnTertiaryDark,
  tertiaryContainer = NavyTertiaryContainerDark,
  onTertiaryContainer = NavyOnTertiaryContainerDark,
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  surfaceContainerLow = DarkSurfaceContainerLow,
  surfaceContainer = DarkSurfaceContainer,
  surfaceContainerHigh = DarkSurfaceContainerHigh,
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant,
  error = ErrorRedDark,
)

private val PocketKitLightColorScheme = lightColorScheme(
  primary = CoralPrimary,
  onPrimary = CoralOnPrimary,
  primaryContainer = CoralPrimaryContainer,
  onPrimaryContainer = CoralOnPrimaryContainer,
  secondary = TealSecondary,
  onSecondary = TealOnSecondary,
  secondaryContainer = TealSecondaryContainer,
  onSecondaryContainer = TealOnSecondaryContainer,
  tertiary = NavyTertiary,
  onTertiary = NavyOnTertiary,
  tertiaryContainer = NavyTertiaryContainer,
  onTertiaryContainer = NavyOnTertiaryContainer,
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  surfaceContainerLow = LightSurfaceContainerLow,
  surfaceContainer = LightSurfaceContainer,
  surfaceContainerHigh = LightSurfaceContainerHigh,
  outline = LightOutline,
  outlineVariant = LightOutlineVariant,
  error = ErrorRed,
)

val PocketKitShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun PocketKitTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> PocketKitDarkColorScheme
      else -> PocketKitLightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = PocketKitTypography,
    shapes = PocketKitShapes,
    content = content,
  )
}
