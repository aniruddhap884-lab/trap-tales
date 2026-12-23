package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val DisplayCartoonFont = FontFamily(
  Font(R.font.fredoka, FontWeight.Normal),
  Font(R.font.fredoka, FontWeight.SemiBold),
  Font(R.font.fredoka, FontWeight.Bold),
)

val BodyRoundedFont = FontFamily(
  Font(R.font.nunito, FontWeight.Normal),
  Font(R.font.nunito, FontWeight.SemiBold),
  Font(R.font.nunito, FontWeight.Bold),
  Font(R.font.nunito, FontWeight.ExtraBold),
)

// Backwards-compatible aliases pointing to the new rounded cartoon fonts
val PressStartFont = DisplayCartoonFont
val SilkscreenFont = BodyRoundedFont

val TrapTalesTypography = Typography(
  displayLarge = TextStyle(
    fontFamily = DisplayCartoonFont,
    fontWeight = FontWeight.Bold,
    fontSize = 42.sp,
    lineHeight = 46.sp,
    letterSpacing = 0.5.sp,
  ),
  displaySmall = TextStyle(
    fontFamily = DisplayCartoonFont,
    fontWeight = FontWeight.Bold,
    fontSize = 26.sp,
    lineHeight = 30.sp,
    letterSpacing = 0.3.sp,
  ),
  headlineMedium = TextStyle(
    fontFamily = DisplayCartoonFont,
    fontWeight = FontWeight.Bold,
    fontSize = 22.sp,
    lineHeight = 26.sp,
    letterSpacing = 0.2.sp,
  ),
  titleMedium = TextStyle(
    fontFamily = DisplayCartoonFont,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
    lineHeight = 22.sp,
    letterSpacing = 0.1.sp,
  ),
  bodyMedium = TextStyle(
    fontFamily = BodyRoundedFont,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 19.sp,
  ),
  labelLarge = TextStyle(
    fontFamily = DisplayCartoonFont,
    fontWeight = FontWeight.Bold,
    fontSize = 15.sp,
    lineHeight = 19.sp,
    letterSpacing = 0.4.sp,
  ),
  labelMedium = TextStyle(
    fontFamily = BodyRoundedFont,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 13.sp,
    lineHeight = 17.sp,
  ),
  labelSmall = TextStyle(
    fontFamily = BodyRoundedFont,
    fontWeight = FontWeight.Bold,
    fontSize = 11.sp,
    lineHeight = 14.sp,
  ),
)
