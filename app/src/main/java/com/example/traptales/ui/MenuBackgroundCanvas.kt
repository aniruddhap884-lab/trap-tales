package com.example.traptales.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.traptales.levels.WorldCatalog
import com.example.traptales.ui.MinimalArt.drawDoor
import com.example.traptales.ui.MinimalArt.drawHazardBlock
import com.example.traptales.ui.MinimalArt.drawHero
import com.example.traptales.ui.MinimalArt.drawSpikes
import com.example.traptales.ui.MinimalArt.drawSpring
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Iconic flat-minimalist Level Devil Main Menu chamber background:
 * warm matte apricot-amber wall, solid dark chocolate framing room,
 * crisp glowing doorway, rhythmic rising spike, and minimalist runner leaping cleanly!
 */
@Composable
fun MenuBackgroundCanvas(
  elapsedTimeProvider: () -> Float,
  modifier: Modifier = Modifier,
) {
  val palette = remember { WorldCatalog.byId(1).palette }
  val spikePath = remember { Path() }
  val bgBrush = remember(palette) {
    Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom))
  }

  Canvas(modifier = modifier.fillMaxSize()) {
    val elapsedTime = elapsedTimeProvider()
    val w = size.width
    val h = size.height
    val tilePx = minOf(w / 22f, h / 12f).coerceAtLeast(22f)
    val groundY = h - tilePx * 2.1f
    val wallW = tilePx * 0.85f

    // 1. Clean warm matte Level Devil chamber background
    drawRect(brush = bgBrush)

    // 2. Solid bold architectural walls, ceiling, and floor
    drawRect(palette.blockFill, Offset.Zero, Size(w, tilePx * 0.65f))
    drawRect(palette.blockFill, Offset.Zero, Size(wallW, h))
    drawRect(palette.blockFill, Offset(w - wallW, 0f), Size(wallW, h))
    drawRect(palette.blockFill, Offset(0f, groundY), Size(w, h - groundY))
    val rimH = (tilePx * 0.14f).coerceAtLeast(3.5f)
    drawRect(palette.blockRim, Offset(wallW, groundY), Size(w - wallW * 2f, rimH))

    // Left spring pad + minimal floating ledge
    drawSpring(wallW + tilePx * 1.1f, groundY - tilePx * 0.90f, tilePx * 0.95f, tilePx * 0.90f, extended = false, inkColor = palette.blockFill)
    val leftShelfY = groundY - tilePx * 2.5f
    drawRect(palette.blockFill, Offset(wallW + tilePx * 0.8f, leftShelfY), Size(tilePx * 2.8f, tilePx * 0.56f))
    drawRect(palette.blockRim, Offset(wallW + tilePx * 0.8f, leftShelfY), Size(tilePx * 2.8f, rimH))

    // Right clean exit doorway + hovering ambush block
    val doorW = tilePx * 1.32f
    val doorH = tilePx * 1.56f
    val doorX = w - wallW - doorW - tilePx * 0.9f
    drawDoor(doorX, groundY - doorH, doorW, doorH, unlocked = true, isDecoy = false, time = elapsedTime, frameColor = palette.blockFill, glowColor = Color(0xFF43C6DB))

    val rusherY = tilePx * 1.85f + sin(elapsedTime * 2.3f) * tilePx * 0.20f
    drawHazardBlock(doorX + tilePx * 0.12f, rusherY, tilePx * 1.08f, tilePx * 1.08f, palette.blockFill, palette.hazardColor, warning = (elapsedTime % 3.2f) > 2.6f)

    // Clean rising floor spike trap in center
    val spikeX = w * 0.32f
    val spikePhase = (elapsedTime % 2.6f) / 2.6f
    val spikeExtend = when {
      spikePhase < 0.16f -> spikePhase / 0.16f
      spikePhase < 0.40f -> 1f
      spikePhase < 0.55f -> 1f - (spikePhase - 0.40f) / 0.15f
      else -> 0f
    }
    if (spikeExtend > 0.02f) {
      drawSpikes(
        x = spikeX,
        y = groundY - tilePx * 0.94f * spikeExtend,
        w = tilePx,
        h = tilePx * 0.94f * spikeExtend,
        inverted = false,
        inkColor = palette.blockFill,
        accentColor = palette.hazardColor,
        reusablePath = spikePath,
      )
    }

    // Minimalist silhouette hero leaping smoothly over the rising spike
    val cycle = (elapsedTime * 0.21f) % 1f
    val travel = if (cycle < 0.5f) cycle * 2f else (1f - cycle) * 2f
    val facingRight = cycle < 0.5f
    val minX = wallW + tilePx * 2.3f
    val maxX = doorX - tilePx * 1.25f
    val heroX = minX + (maxX - minX) * travel
    val dist = abs(heroX - spikeX)
    val inArc = dist < tilePx * 2.2f
    val arcPhase = if (inArc) 1f - dist / (tilePx * 2.2f) else 0f
    val jumpArc = if (inArc) sin(arcPhase * PI.toFloat() * 0.5f) * tilePx * 1.85f else 0f
    val fakeVy = if (inArc) {
      val goingUp = (facingRight && heroX < spikeX) || (!facingRight && heroX > spikeX)
      if (goingUp) -6f else 6f
    } else 0f

    val heroW = tilePx * 0.88f
    val heroH = tilePx * 1.04f
    drawHero(
      x = heroX,
      y = groundY - heroH - jumpArc,
      w = heroW,
      h = heroH,
      facingRight = facingRight,
      animTime = elapsedTime,
      running = true,
      airborne = jumpArc > tilePx * 0.14f,
      dead = false,
      vy = fakeVy,
      bodyColor = palette.blockFill,
      accentColor = palette.hazardColor,
    )
  }
}
