package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val PressStartFont = FontFamily(
  Font(R.font.press_start_2p, FontWeight.Normal),
)

val SilkscreenFont = FontFamily(
  Font(R.font.silkscreen, FontWeight.Normal),
  Font(R.font.silkscreen, FontWeight.Bold),
)

val TrapTalesTypography = Typography(
  displayLarge = TextStyle(
    fontFamily = PressStartFont,
    fontSize = 36.sp,
    lineHeight = 44.sp,
    letterSpacing = 2.sp,
  ),
  displaySmall = TextStyle(
    fontFamily = PressStartFont,
    fontSize = 22.sp,
    lineHeight = 30.sp,
    letterSpacing = 1.sp,
  ),
  headlineMedium = TextStyle(
    fontFamily = PressStartFont,
    fontSize = 18.sp,
    lineHeight = 26.sp,
    letterSpacing = 1.sp,
  ),
  titleMedium = TextStyle(
    fontFamily = SilkscreenFont,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
    lineHeight = 22.sp,
    letterSpacing = 0.5.sp,
  ),
  bodyMedium = TextStyle(
    fontFamily = SilkscreenFont,
    fontSize = 13.sp,
    lineHeight = 18.sp,
  ),
  labelLarge = TextStyle(
    fontFamily = PressStartFont,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    letterSpacing = 1.sp,
  ),
  labelMedium = TextStyle(
    fontFamily = SilkscreenFont,
    fontWeight = FontWeight.Bold,
    fontSize = 12.sp,
    lineHeight = 16.sp,
  ),
  labelSmall = TextStyle(
    fontFamily = SilkscreenFont,
    fontSize = 10.sp,
    lineHeight = 14.sp,
  ),
)
