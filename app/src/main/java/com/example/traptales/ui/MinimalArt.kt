package com.example.traptales.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.abs
import kotlin.math.sin

/**
 * Clean, bold, flat-minimalist Level Devil-inspired 2D silhouette renderers.
 * Ultra-sharp contrast, zero visual clutter, expressive animated stick/capsule hero,
 * razor-clean geometric traps, and identical real/decoy exit doors.
 */
object MinimalArt {

  private val heroInk = Color(0xFF1A1014)
  private val eyeWhite = Color(0xFFFFF8EC)

  /**
   * Iconic minimalist dark-silhouette runner hero:
   * - Clean geometric head & rounded torso block
   * - Snappy articulated running legs & counter-swinging arms
   * - Subtle forward sprint lean, rising jump tuck, falling flare, and idle bob
   * - Crisp white expressive eyes (blink when idle, X X when dead)
   */
  fun DrawScope.drawHero(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    facingRight: Boolean,
    animTime: Float,
    running: Boolean,
    airborne: Boolean,
    dead: Boolean,
    squashX: Float = 1f,
    squashY: Float = 1f,
    vy: Float = 0f,
    bodyColor: Color = heroInk,
    accentColor: Color = Color(0xFFE03E45),
    eyeColor: Color = eyeWhite,
  ) {
    val cx = x + w * 0.5f
    val bottom = y + h
    val flip = if (facingRight) 1f else -1f

    val breathe = if (!running && !airborne && !dead) sin(animTime * 3.8f) * h * 0.02f else 0f
    val runBob = if (running && !airborne && !dead) abs(sin(animTime * 19f)) * h * 0.055f else 0f
    val leanDeg = when {
      dead -> 0f
      running && !airborne -> 7.0f * flip
      airborne && vy < -2f -> -5.5f * flip
      airborne && vy > 2f -> 5.0f * flip
      else -> 0f
    }

    rotate(degrees = leanDeg, pivot = Offset(cx, bottom)) {
      scale(scaleX = flip * squashX, scaleY = squashY, pivot = Offset(cx, bottom)) {
        val bodyTop = y + h * 0.08f + breathe - runBob
        val torsoW = w * 0.72f
        val torsoH = h * 0.44f
        val torsoX = cx - torsoW * 0.50f
        val torsoY = bodyTop + h * 0.28f
        val legW = (w * 0.21f).coerceAtLeast(3f)
        val legH = h * 0.30f
        val legR = CornerRadius(legW * 0.40f, legW * 0.40f)

        // Articulated crisp silhouette legs
        val lX: Float
        val rX: Float
        val lY: Float
        val rY: Float
        when {
          dead -> {
            lX = cx - w * 0.32f
            rX = cx + w * 0.12f
            lY = bottom - legH * 0.88f
            rY = bottom - legH * 0.96f
          }
          airborne && vy < 0f -> {
            lX = cx - w * 0.34f
            rX = cx + w * 0.08f
            lY = bottom - legH * 1.24f
            rY = bottom - legH * 1.02f
          }
          airborne -> {
            lX = cx - w * 0.36f
            rX = cx + w * 0.14f
            lY = bottom - legH * 0.92f
            rY = bottom - legH * 1.12f
          }
          running -> {
            val s = sin(animTime * 19f)
            lX = cx + s * w * 0.26f - legW * 0.5f
            rX = cx - s * w * 0.26f - legW * 0.5f
            lY = bottom - legH - maxOf(0f, s) * h * 0.08f
            rY = bottom - legH - maxOf(0f, -s) * h * 0.08f
          }
          else -> {
            lX = cx - w * 0.27f
            rX = cx + w * 0.07f
            lY = bottom - legH
            rY = bottom - legH
          }
        }
        drawRoundRect(bodyColor, Offset(lX, lY), Size(legW, legH), legR)
        drawRoundRect(bodyColor, Offset(rX, rY), Size(legW, legH), legR)

        // Minimalist swinging arm nub behind & in front
        val armW = (w * 0.18f).coerceAtLeast(2.5f)
        val armH = h * 0.24f
        val armSwing = if (running) sin(animTime * 19f) * 28f else if (airborne) -34f else 0f
        rotate(degrees = armSwing, pivot = Offset(cx - w * 0.26f, torsoY + h * 0.06f)) {
          drawRoundRect(bodyColor, Offset(cx - w * 0.38f, torsoY + h * 0.04f), Size(armW, armH), CornerRadius(armW * 0.5f, armW * 0.5f))
        }
        rotate(degrees = -armSwing, pivot = Offset(cx + w * 0.24f, torsoY + h * 0.06f)) {
          drawRoundRect(bodyColor, Offset(cx + w * 0.18f, torsoY + h * 0.04f), Size(armW, armH), CornerRadius(armW * 0.5f, armW * 0.5f))
        }

        // Sleek flat rounded-rectangle torso
        drawRoundRect(
          color = bodyColor,
          topLeft = Offset(torsoX, torsoY),
          size = Size(torsoW, torsoH),
          cornerRadius = CornerRadius(torsoW * 0.24f, torsoW * 0.24f),
        )

        // Subtle crisp collar/belt accent band (pure flat Level Devil pop)
        drawRect(
          color = accentColor,
          topLeft = Offset(torsoX + w * 0.04f, torsoY + torsoH * 0.08f),
          size = Size(torsoW - w * 0.08f, (h * 0.085f).coerceAtLeast(2.5f)),
        )

        // Clean solid silhouette head
        val headW = w * 0.84f
        val headH = h * 0.38f
        val headX = cx - headW * 0.50f
        drawRoundRect(
          color = bodyColor,
          topLeft = Offset(headX, bodyTop),
          size = Size(headW, headH),
          cornerRadius = CornerRadius(headW * 0.36f, headW * 0.36f),
        )

        // Crisp expressive white eyes facing forward
        val eyeGazeY = when {
          airborne && vy < -2f -> -h * 0.025f
          airborne && vy > 2f -> h * 0.025f
          else -> 0f
        }
        val eyeY = bodyTop + headH * 0.34f + eyeGazeY
        val leftEyeX = headX + headW * 0.34f
        val rightEyeX = headX + headW * 0.68f
        val eyeSize = (headW * 0.19f).coerceAtLeast(3.5f)

        if (dead) {
          val sw = (w * 0.08f).coerceAtLeast(2f)
          drawLine(eyeColor, Offset(leftEyeX, eyeY), Offset(leftEyeX + eyeSize, eyeY + eyeSize), sw, cap = StrokeCap.Round)
          drawLine(eyeColor, Offset(leftEyeX + eyeSize, eyeY), Offset(leftEyeX, eyeY + eyeSize), sw, cap = StrokeCap.Round)
          drawLine(eyeColor, Offset(rightEyeX, eyeY), Offset(rightEyeX + eyeSize, eyeY + eyeSize), sw, cap = StrokeCap.Round)
          drawLine(eyeColor, Offset(rightEyeX + eyeSize, eyeY), Offset(rightEyeX, eyeY + eyeSize), sw, cap = StrokeCap.Round)
        } else {
          val blink = (animTime % 3.5f) > 3.36f
          val eh = if (blink) eyeSize * 0.25f else eyeSize * 1.15f
          val eyOff = if (blink) eyeSize * 0.45f else 0f
          val er = CornerRadius(eyeSize * 0.35f, eyeSize * 0.35f)
          drawRoundRect(eyeColor, Offset(leftEyeX, eyeY + eyOff), Size(eyeSize, eh), er)
          drawRoundRect(eyeColor, Offset(rightEyeX, eyeY + eyOff), Size(eyeSize, eh), er)
        }
      }
    }
  }

  /**
   * Razor-sharp flat minimalist 3-tooth triangular spikes.
   */
  fun DrawScope.drawSpikes(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    inverted: Boolean,
    inkColor: Color,
    accentColor: Color,
    reusablePath: Path,
  ) {
    val teeth = 3
    val toothW = w / teeth
    val rootY = if (!inverted) y + h else y
    val tipY = if (!inverted) y + h * 0.04f else y + h * 0.96f

    for (i in 0 until teeth) {
      val tx = x + i * toothW
      val midX = tx + toothW * 0.50f

      // Crisp solid silhouette tooth
      reusablePath.reset()
      reusablePath.moveTo(tx, rootY)
      reusablePath.lineTo(midX, tipY)
      reusablePath.lineTo(tx + toothW, rootY)
      reusablePath.close()
      drawPath(reusablePath, color = inkColor)

      // High-contrast flat crimson inner blade
      reusablePath.reset()
      reusablePath.moveTo(tx + toothW * 0.22f, rootY)
      reusablePath.lineTo(midX, tipY + (if (!inverted) h * 0.14f else -h * 0.14f))
      reusablePath.lineTo(tx + toothW * 0.78f, rootY)
      reusablePath.close()
      drawPath(reusablePath, color = accentColor)
    }
  }

  /**
   * Iconic flat minimalist Level Devil exit doorway — crisp dark rectangular frame,
   * flat glowing bright doorway opening (or solid lock bar when locked).
   * Decoy doors look 100% identical to the real exit door.
   */
  fun DrawScope.drawDoor(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    unlocked: Boolean,
    @Suppress("UNUSED_PARAMETER") isDecoy: Boolean,
    time: Float,
    frameColor: Color,
    glowColor: Color,
  ) {
    val pad = w * 0.15f
    val topR = CornerRadius(w * 0.14f, w * 0.14f)

    // Bold flat outer doorframe
    drawRoundRect(
      color = frameColor,
      topLeft = Offset(x, y),
      size = Size(w, h),
      cornerRadius = topR,
    )
    drawRect(
      color = frameColor,
      topLeft = Offset(x, y + h * 0.50f),
      size = Size(w, h * 0.50f),
    )

    val ix = x + pad
    val iy = y + pad
    val iw = w - pad * 2f
    val ih = h - pad

    if (unlocked) {
      val pulse = 0.88f + 0.12f * abs(sin(time * 3.0f))
      drawRect(color = glowColor.copy(alpha = 0.22f * pulse), topLeft = Offset(x - w * 0.18f, y - h * 0.10f), size = Size(w * 1.36f, h * 1.12f))
      drawRect(color = glowColor, topLeft = Offset(ix, iy), size = Size(iw, ih))
      drawRect(color = Color(0xFFFFF8EC).copy(alpha = 0.72f * pulse), topLeft = Offset(ix + iw * 0.18f, iy + ih * 0.14f), size = Size(iw * 0.64f, ih * 0.76f))
      // Crisp tiny minimalist knob circle
      drawCircle(color = frameColor, radius = (iw * 0.08f).coerceAtLeast(2f), center = Offset(ix + iw * 0.78f, iy + ih * 0.54f))
    } else {
      // Closed locked dark doorway + flat crossbar padlock
      drawRect(color = Color(0xFF1A1216), topLeft = Offset(ix, iy), size = Size(iw, ih))
      drawRect(color = frameColor.copy(alpha = 0.85f), topLeft = Offset(ix, iy + ih * 0.45f), size = Size(iw, ih * 0.12f))
      drawRect(color = Color(0xFFF4B942), topLeft = Offset(ix + iw * 0.34f, iy + ih * 0.38f), size = Size(iw * 0.32f, ih * 0.24f))
      drawCircle(color = frameColor, radius = (iw * 0.06f).coerceAtLeast(1.8f), center = Offset(ix + iw * 0.50f, iy + ih * 0.50f))
    }
  }

  /**
   * Minimalist flat bounce spring pad.
   */
  fun DrawScope.drawSpring(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    extended: Boolean,
    inkColor: Color,
    capColor: Color = Color(0xFF39C46E),
  ) {
    val capH = h * 0.24f
    val capY = if (extended) y + h * 0.06f else y + h * 0.42f
    val baseY = y + h * 0.80f
    val sw = (w * 0.085f).coerceAtLeast(2.2f)

    // Clean zig-zag flat coil lines
    drawLine(inkColor, Offset(x + w * 0.26f, capY + capH), Offset(x + w * 0.74f, (capY + capH + baseY) * 0.5f), sw, cap = StrokeCap.Round)
    drawLine(inkColor, Offset(x + w * 0.74f, (capY + capH + baseY) * 0.5f), Offset(x + w * 0.26f, baseY), sw, cap = StrokeCap.Round)

    drawRect(inkColor, Offset(x + w * 0.08f, baseY), Size(w * 0.84f, h * 0.20f))
    drawRect(capColor, Offset(x + w * 0.04f, capY), Size(w * 0.92f, capH))
  }

  /**
   * Minimalist flat flush pressure switch plate.
   */
  fun DrawScope.drawSwitch(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    pressed: Boolean,
    revealed: Boolean,
    inkColor: Color,
  ) {
    val alpha = if (revealed || pressed) 1f else 0.14f
    val col = if (pressed) Color(0xFF39C46E) else Color(0xFFE03E45)
    val plateH = if (pressed) h * 0.16f else h * 0.34f
    val baseY = y + h * 0.78f
    drawRect(col.copy(alpha = alpha), Offset(x + w * 0.14f, baseY - plateH), Size(w * 0.72f, plateH))
    drawRect(inkColor.copy(alpha = alpha), Offset(x + w * 0.04f, baseY), Size(w * 0.92f, h * 0.22f))
  }

  /**
   * Minimalist flat checkpoint flag.
   */
  fun DrawScope.drawCheckpoint(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    activated: Boolean,
    time: Float,
    inkColor: Color,
  ) {
    val flagColor = if (activated) Color(0xFF43C6DB) else Color(0xFF8C7C82)
    val flutter = if (activated) sin(time * 8f) * h * 0.04f else 0f
    drawRect(inkColor, Offset(x + w * 0.18f, y + h * 0.08f), Size(w * 0.12f, h * 0.92f))
    val flagPath = Path().apply {
      moveTo(x + w * 0.30f, y + h * 0.10f)
      lineTo(x + w * 0.90f, y + h * 0.28f + flutter)
      lineTo(x + w * 0.30f, y + h * 0.48f)
      close()
    }
    drawPath(flagPath, color = flagColor)
  }

  /**
   * Bold flat Level Devil geometric crusher/ambush hazard block.
   */
  fun DrawScope.drawHazardBlock(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    inkColor: Color,
    dangerColor: Color,
    warning: Boolean,
    harmless: Boolean = false,
  ) {
    val body = if (harmless) Color(0xFF7B6E75) else inkColor
    val trim = when {
      warning -> Color(0xFFF4B942)
      harmless -> Color(0xFFB5AAB0)
      else -> dangerColor
    }
    drawRect(body, Offset(x, y), Size(w, h))
    val inset = (minOf(w, h) * 0.14f).coerceAtLeast(3f)
    drawRect(
      color = trim,
      topLeft = Offset(x + inset, y + inset),
      size = Size((w - inset * 2f).coerceAtLeast(2f), (h - inset * 2f).coerceAtLeast(2f)),
      style = Stroke(width = (inset * 0.60f).coerceAtLeast(2f)),
    )
    // Crisp flat minimalist eyes
    val ey = y + h * (if (warning) 0.45f else 0.42f)
    val ew = w * 0.18f
    val eh = h * (if (warning) 0.11f else 0.18f)
    val eyeFill = if (warning) Color(0xFFFFD670) else eyeWhite
    drawRect(eyeFill, Offset(x + w * 0.23f, ey), Size(ew, eh))
    drawRect(eyeFill, Offset(x + w * 0.59f, ey), Size(ew, eh))
  }

  /**
   * Minimalist flat Level Devil signpost & innocent bush props (which may betray the player).
   */
  fun DrawScope.drawDecorProp(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    isBush: Boolean,
    arrowDir: Int, // 0=right, 1=left, 2=up, 3=wait/clock, 4=skull
    flipped: Boolean,
    angry: Boolean,
    inkColor: Color,
    accentColor: Color,
    dangerColor: Color,
  ) {
    if (isBush) {
      val fill = if (angry) dangerColor else Color(0xFF4B8F56)
      val rim = if (angry) inkColor else Color(0xFF6AB876)
      val baseY = y + h
      drawRoundRect(
        color = fill,
        topLeft = Offset(x + w * 0.08f, y + h * 0.42f),
        size = Size(w * 0.84f, h * 0.58f),
        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
      )
      drawCircle(color = rim, radius = w * 0.24f, center = Offset(x + w * 0.34f, y + h * 0.54f))
      drawCircle(color = fill, radius = w * 0.28f, center = Offset(x + w * 0.54f, y + h * 0.44f))
      drawCircle(color = rim, radius = w * 0.21f, center = Offset(x + w * 0.70f, y + h * 0.58f))
      drawRect(inkColor, Offset(x + w * 0.06f, baseY - h * 0.08f), Size(w * 0.88f, h * 0.08f))
      if (angry) {
        drawRect(eyeWhite, Offset(x + w * 0.32f, y + h * 0.54f), Size(w * 0.12f, h * 0.12f))
        drawRect(eyeWhite, Offset(x + w * 0.58f, y + h * 0.54f), Size(w * 0.12f, h * 0.12f))
      }
      return
    }

    // Minimalist wooden/ink signpost
    val postW = (w * 0.14f).coerceAtLeast(3f)
    drawRect(inkColor, Offset(x + (w - postW) * 0.5f, y + h * 0.32f), Size(postW, h * 0.68f))
    val boardY = y + h * 0.06f
    val boardH = h * 0.44f
    drawRoundRect(
      color = inkColor,
      topLeft = Offset(x + w * 0.06f, boardY),
      size = Size(w * 0.88f, boardH),
      cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
    )
    val effectiveDir = if (flipped && arrowDir == 0) 2 else if (flipped && arrowDir == 1) 0 else arrowDir
    val cx = x + w * 0.50f
    val cy = boardY + boardH * 0.50f
    val glyphColor = if (effectiveDir == 4) dangerColor else accentColor
    val sw = (w * 0.09f).coerceAtLeast(2.2f)
    when (effectiveDir) {
      0 -> {
        drawLine(glyphColor, Offset(x + w * 0.24f, cy), Offset(x + w * 0.72f, cy), sw, cap = StrokeCap.Round)
        drawLine(glyphColor, Offset(x + w * 0.56f, cy - boardH * 0.22f), Offset(x + w * 0.74f, cy), sw, cap = StrokeCap.Round)
        drawLine(glyphColor, Offset(x + w * 0.56f, cy + boardH * 0.22f), Offset(x + w * 0.74f, cy), sw, cap = StrokeCap.Round)
      }
      1 -> {
        drawLine(glyphColor, Offset(x + w * 0.28f, cy), Offset(x + w * 0.76f, cy), sw, cap = StrokeCap.Round)
        drawLine(glyphColor, Offset(x + w * 0.44f, cy - boardH * 0.22f), Offset(x + w * 0.26f, cy), sw, cap = StrokeCap.Round)
        drawLine(glyphColor, Offset(x + w * 0.44f, cy + boardH * 0.22f), Offset(x + w * 0.26f, cy), sw, cap = StrokeCap.Round)
      }
      2 -> {
        drawLine(glyphColor, Offset(cx, boardY + boardH * 0.78f), Offset(cx, boardY + boardH * 0.22f), sw, cap = StrokeCap.Round)
        drawLine(glyphColor, Offset(cx - w * 0.16f, boardY + boardH * 0.44f), Offset(cx, boardY + boardH * 0.20f), sw, cap = StrokeCap.Round)
        drawLine(glyphColor, Offset(cx + w * 0.16f, boardY + boardH * 0.44f), Offset(cx, boardY + boardH * 0.20f), sw, cap = StrokeCap.Round)
      }
      3 -> {
        drawCircle(glyphColor, radius = boardH * 0.28f, center = Offset(cx, cy), style = Stroke(width = sw))
      }
      else -> {
        drawLine(glyphColor, Offset(cx - w * 0.16f, cy - boardH * 0.22f), Offset(cx + w * 0.16f, cy + boardH * 0.22f), sw, cap = StrokeCap.Round)
        drawLine(glyphColor, Offset(cx + w * 0.16f, cy - boardH * 0.22f), Offset(cx - w * 0.16f, cy + boardH * 0.22f), sw, cap = StrokeCap.Round)
      }
    }
  }
}
