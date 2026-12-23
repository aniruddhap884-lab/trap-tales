package com.example.traptales.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.abs
import kotlin.math.sin

/**
 * Shared minimalist, high-readability Level Devil-inspired geometric pixel-art renderers.
 * Keeps player character, spikes, doors, switches, and springs 100% cohesive
 * across gameplay, main menu diorama, world previews, game over, and clear screens.
 */
object MinimalArt {

  /**
   * Original minimalist hooded trickster hero ("Pip") with expressive blinking eyes,
   * subtle scarf tail, animated running legs, squash & stretch, and dizzy X-eyes on death.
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
    bodyColor: Color = Color(0xFF1A141A),
    accentColor: Color = Color(0xFFFF5A4E),
    eyeColor: Color = Color(0xFFFFF8E7),
  ) {
    val cx = x + w * 0.5f
    val bottom = y + h
    val flip = if (facingRight) 1f else -1f

    scale(scaleX = flip * squashX, scaleY = squashY, pivot = Offset(cx, bottom)) {
      val legSwing = if (running && !airborne && !dead) sin(animTime * 18f) * w * 0.14f else 0f
      val legLift = if (airborne && !dead) -h * 0.08f else 0f
      val legW = w * 0.22f
      val legH = h * 0.24f

      // Subtle trailing hood scarf nub
      val scarfSway = sin(animTime * 9f) * h * 0.04f
      drawRect(
        color = accentColor,
        topLeft = Offset(x - w * 0.18f, y + h * 0.42f + scarfSway),
        size = Size(w * 0.24f, h * 0.14f),
      )

      // Stubby animated legs
      drawRect(
        color = bodyColor,
        topLeft = Offset(x + w * 0.18f + legSwing, bottom - legH + legLift),
        size = Size(legW, legH),
      )
      drawRect(
        color = bodyColor,
        topLeft = Offset(x + w * 0.60f - legSwing, bottom - legH - legLift * 0.4f),
        size = Size(legW, legH),
      )

      // Main crisp silhouette torso & hood
      val bodyH = h * 0.78f
      drawRect(
        color = bodyColor,
        topLeft = Offset(x, y + h * 0.06f),
        size = Size(w, bodyH),
      )
      // Cute pointed hood crown (gives unmistakable iconic silhouette!)
      drawRect(
        color = accentColor,
        topLeft = Offset(x + w * 0.12f, y),
        size = Size(w * 0.76f, h * 0.20f),
      )
      drawRect(
        color = bodyColor,
        topLeft = Offset(x + w * 0.06f, y + h * 0.18f),
        size = Size(w * 0.88f, h * 0.12f),
      )

      // Crisp inner highlight stripe along forehead for readability against dark walls
      drawRect(
        color = Color.White.copy(alpha = 0.18f),
        topLeft = Offset(x + w * 0.18f, y + h * 0.03f),
        size = Size(w * 0.42f, h * 0.05f),
      )

      // Expressive face band shifted slightly toward facing direction
      val eyeY = y + h * 0.36f
      val leftEyeX = x + w * 0.36f
      val rightEyeX = x + w * 0.70f
      val eyeSize = (w * 0.16f).coerceAtLeast(3f)

      if (dead) {
        val sw = (w * 0.08f).coerceAtLeast(2f)
        drawLine(eyeColor, Offset(leftEyeX, eyeY), Offset(leftEyeX + eyeSize, eyeY + eyeSize), sw)
        drawLine(eyeColor, Offset(leftEyeX + eyeSize, eyeY), Offset(leftEyeX, eyeY + eyeSize), sw)
        drawLine(eyeColor, Offset(rightEyeX, eyeY), Offset(rightEyeX + eyeSize, eyeY + eyeSize), sw)
        drawLine(eyeColor, Offset(rightEyeX + eyeSize, eyeY), Offset(rightEyeX, eyeY + eyeSize), sw)
      } else {
        val blink = (animTime % 3.4f) > 3.24f
        val eh = if (blink) eyeSize * 0.25f else eyeSize * 1.15f
        val eyOff = if (blink) eyeSize * 0.45f else 0f
        drawRect(eyeColor, Offset(leftEyeX, eyeY + eyOff), Size(eyeSize, eh))
        drawRect(eyeColor, Offset(rightEyeX, eyeY + eyOff), Size(eyeSize, eh))
      }
    }
  }

  /**
   * Razor-sharp 3-tooth triangular spike cluster in crisp ink + danger accent.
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
    for (i in 0 until teeth) {
      val tx = x + i * toothW
      reusablePath.reset()
      if (!inverted) {
        reusablePath.moveTo(tx + toothW * 0.06f, y + h)
        reusablePath.lineTo(tx + toothW * 0.50f, y + h * 0.08f)
        reusablePath.lineTo(tx + toothW * 0.94f, y + h)
      } else {
        reusablePath.moveTo(tx + toothW * 0.06f, y)
        reusablePath.lineTo(tx + toothW * 0.50f, y + h * 0.92f)
        reusablePath.lineTo(tx + toothW * 0.94f, y)
      }
      reusablePath.close()
      drawPath(reusablePath, color = inkColor)

      // Crisp inner danger highlight tip for instant visual readability
      reusablePath.reset()
      if (!inverted) {
        reusablePath.moveTo(tx + toothW * 0.28f, y + h)
        reusablePath.lineTo(tx + toothW * 0.50f, y + h * 0.28f)
        reusablePath.lineTo(tx + toothW * 0.72f, y + h)
      } else {
        reusablePath.moveTo(tx + toothW * 0.28f, y)
        reusablePath.lineTo(tx + toothW * 0.50f, y + h * 0.72f)
        reusablePath.lineTo(tx + toothW * 0.72f, y)
      }
      reusablePath.close()
      drawPath(reusablePath, color = accentColor)
    }
  }

  /**
   * Iconic minimalist arched doorway silhouette (unlocked glowing portal vs locked barred frame vs subtle decoy wobble).
   */
  fun DrawScope.drawDoor(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    unlocked: Boolean,
    isDecoy: Boolean,
    time: Float,
    frameColor: Color,
    glowColor: Color,
  ) {
    val wobble = if (isDecoy) sin(time * 10f) * w * 0.025f else 0f
    val dx = x + wobble

    // Outer solid doorway silhouette
    drawRect(color = frameColor, topLeft = Offset(dx, y), size = Size(w, h))
    val pad = w * 0.14f
    val innerX = dx + pad
    val innerY = y + pad
    val innerW = w - pad * 2f
    val innerH = h - pad

    if (unlocked) {
      val pulse = 0.72f + 0.28f * abs(sin(time * 4.2f))
      drawRect(color = glowColor.copy(alpha = 0.35f * pulse), topLeft = Offset(dx - pad * 0.6f, y - pad * 0.6f), size = Size(w + pad * 1.2f, h + pad * 0.8f))
      drawRect(color = glowColor, topLeft = Offset(innerX, innerY), size = Size(innerW, innerH))
      drawRect(color = Color.White.copy(alpha = 0.75f * pulse), topLeft = Offset(innerX + innerW * 0.18f, innerY + innerH * 0.10f), size = Size(innerW * 0.64f, innerH * 0.76f))
    } else {
      // Locked doorway with crisp crossbar
      drawRect(color = Color(0xFF191923), topLeft = Offset(innerX, innerY), size = Size(innerW, innerH))
      drawRect(color = Color(0xFF5A627A), topLeft = Offset(innerX, innerY + innerH * 0.42f), size = Size(innerW, innerH * 0.16f))
      drawRect(color = Color(0xFFFFD43B), topLeft = Offset(innerX + innerW * 0.36f, innerY + innerH * 0.36f), size = Size(innerW * 0.28f, innerH * 0.28f))
    }
  }

  /**
   * Crisp spring bounce pad with animated coil height.
   */
  fun DrawScope.drawSpring(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    extended: Boolean,
    inkColor: Color,
    capColor: Color = Color(0xFF39D96E),
  ) {
    val capH = h * 0.26f
    val capY = if (extended) y + h * 0.08f else y + h * 0.42f
    // Base
    drawRect(color = inkColor, topLeft = Offset(x + w * 0.08f, y + h * 0.82f), size = Size(w * 0.84f, h * 0.18f))
    // Coil bars
    drawRect(color = Color(0xFF9EA8C2), topLeft = Offset(x + w * 0.24f, capY + capH), size = Size(w * 0.16f, (y + h * 0.82f - (capY + capH)).coerceAtLeast(2f)))
    drawRect(color = Color(0xFF9EA8C2), topLeft = Offset(x + w * 0.60f, capY + capH), size = Size(w * 0.16f, (y + h * 0.82f - (capY + capH)).coerceAtLeast(2f)))
    // Bright bounce cap
    drawRect(color = inkColor, topLeft = Offset(x + w * 0.04f, capY - 2f), size = Size(w * 0.92f, capH + 4f))
    drawRect(color = capColor, topLeft = Offset(x + w * 0.08f, capY), size = Size(w * 0.84f, capH))
  }

  /**
   * Minimalist pressure switch plate.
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
    val alpha = if (revealed || pressed) 1f else 0.16f
    val plateColor = if (pressed) Color(0xFF39D96E) else Color(0xFFFF5A4E)
    val plateH = if (pressed) h * 0.16f else h * 0.36f
    drawRect(color = inkColor.copy(alpha = alpha), topLeft = Offset(x + w * 0.05f, y + h * 0.78f), size = Size(w * 0.90f, h * 0.22f))
    drawRect(color = plateColor.copy(alpha = alpha), topLeft = Offset(x + w * 0.14f, y + h * 0.78f - plateH), size = Size(w * 0.72f, plateH))
  }

  /**
   * Sharp checkpoint flag with waving banner when saved.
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
    // Pole
    drawRect(color = inkColor, topLeft = Offset(x + w * 0.18f, y), size = Size(w * 0.14f, h))
    val flagColor = if (activated) Color(0xFF4CDDF7) else Color(0xFF7D859C)
    val flutter = if (activated) sin(time * 8f) * h * 0.05f else 0f
    drawRect(color = inkColor, topLeft = Offset(x + w * 0.30f, y + h * 0.08f + flutter), size = Size(w * 0.56f, h * 0.36f))
    drawRect(color = flagColor, topLeft = Offset(x + w * 0.32f, y + h * 0.12f + flutter), size = Size(w * 0.50f, h * 0.28f))
  }

  /**
   * Bold geometric rushing hazard / spike block with telegraph outline!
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
    val fill = if (harmless) Color(0xFF7A859E) else inkColor
    drawRect(color = fill, topLeft = Offset(x, y), size = Size(w, h))
    val inset = (minOf(w, h) * 0.16f).coerceAtLeast(3f)
    drawRect(
      color = if (warning) Color(0xFFFFD43B) else dangerColor,
      topLeft = Offset(x + inset, y + inset),
      size = Size((w - inset * 2f).coerceAtLeast(2f), (h - inset * 2f).coerceAtLeast(2f)),
      style = Stroke(width = (inset * 0.65f).coerceAtLeast(2f)),
    )
    // Angry minimalist inner eyes
    val ey = y + h * 0.42f
    val ew = w * 0.16f
    val eh = h * 0.18f
    drawRect(color = Color.White, topLeft = Offset(x + w * 0.24f, ey), size = Size(ew, eh))
    drawRect(color = Color.White, topLeft = Offset(x + w * 0.60f, ey), size = Size(ew, eh))
  }
}
