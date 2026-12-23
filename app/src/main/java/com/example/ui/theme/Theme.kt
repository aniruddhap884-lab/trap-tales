package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TrapTalesColorScheme = darkColorScheme(
  primary = HeroCoral,
  onPrimary = CreamWhite,
  primaryContainer = CoinGold,
  onPrimaryContainer = VoidInk,
  secondary = LeafEmerald,
  onSecondary = VoidInk,
  secondaryContainer = SkyCyan,
  onSecondaryContainer = VoidInk,
  tertiary = CoinGold,
  onTertiary = VoidInk,
  background = NightIndigo,
  onBackground = CreamWhite,
  surface = PanelSlate,
  onSurface = CreamWhite,
  surfaceVariant = PanelSlateDeep,
  onSurfaceVariant = TextDim,
  outline = PanelBorderLight,
  error = DangerRed,
  onError = CreamWhite,
)

private val MinimalShapes = Shapes(
  small = RoundedCornerShape(6.dp),
  medium = RoundedCornerShape(8.dp),
  large = RoundedCornerShape(10.dp),
  extraLarge = RoundedCornerShape(12.dp),
)

@Composable
fun TrapTalesTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = TrapTalesColorScheme,
    typography = TrapTalesTypography,
    shapes = MinimalShapes,
    content = content,
  )
}
