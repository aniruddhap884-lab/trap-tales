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
  onPrimaryContainer = PanelShadow,
  secondary = LeafEmerald,
  onSecondary = PanelShadow,
  secondaryContainer = SkyCyan,
  onSecondaryContainer = PanelShadow,
  tertiary = CoinGold,
  onTertiary = PanelShadow,
  background = NightIndigo,
  onBackground = CreamWhite,
  surface = PanelSlate,
  onSurface = CreamWhite,
  surfaceVariant = PanelShadow,
  onSurfaceVariant = TextDim,
  outline = PanelBorderLight,
  error = DangerRed,
  onError = CreamWhite,
)

private val PixelShapes = Shapes(
  small = RoundedCornerShape(4.dp),
  medium = RoundedCornerShape(6.dp),
  large = RoundedCornerShape(8.dp),
  extraLarge = RoundedCornerShape(10.dp),
)

@Composable
fun TrapTalesTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = TrapTalesColorScheme,
    typography = TrapTalesTypography,
    shapes = PixelShapes,
    content = content,
  )
}
