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
 * Clean, iconic Level Devil-inspired animated Main Menu diorama.
 * Warm uncluttered sand backdrop, bold dark espresso ink ground & ceiling frame,
 * rhythmic popping spike trap, glowing portal door, and Pip leaping joyfully!
 */
@Composable
fun MenuBackgroundCanvas(
  elapsedTimeProvider: () -> Float,
  modifier: Modifier = Modifier,
) {
  val world = remember { WorldCatalog.byId(1) }
  val palette = world.palette
  val spikePath = remember { Path() }
  val skyBrush = remember(palette) {
    Brush.verticalGradient(colors = listOf(palette.skyTop, palette.skyBottom))
  }

  Canvas(modifier = modifier.fillMaxSize()) {
    val elapsedTime = elapsedTimeProvider()
    val tilePx = minOf(size.width / 22f, size.height / 12f).coerceAtLeast(22f)
    val groundY = size.height - tilePx * 2.1f
    val wallW = tilePx * 0.85f

    // 1. Calm warm Level Devil-inspired gradient backdrop (cached brush)
    drawRect(brush = skyBrush)

    // Ultra-subtle architectural tile grid
    val gridColor = palette.blockFill.copy(alpha = 0.055f)
    var gx = wallW
    while (gx < size.width - wallW) {
      drawLine(gridColor, Offset(gx, 0f), Offset(gx, groundY), strokeWidth = 1f)
      gx += tilePx
    }
    var gy = tilePx * 0.6f
    while (gy < groundY) {
      drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
      gy += tilePx
    }

    // 2. Crisp dark-ink chamber ceiling, walls, and floor silhouette
    drawRect(color = palette.blockFill, topLeft = Offset.Zero, size = Size(size.width, tilePx * 0.62f))
    drawRect(color = palette.blockFill, topLeft = Offset.Zero, size = Size(wallW, size.height))
    drawRect(color = palette.blockFill, topLeft = Offset(size.width - wallW, 0f), size = Size(wallW, size.height))
    drawRect(color = palette.blockFill, topLeft = Offset(0f, groundY), size = Size(size.width, size.height - groundY))
    drawRect(color = palette.blockRim, topLeft = Offset(wallW, groundY), size = Size(size.width - wallW * 2f, (tilePx * 0.14f).coerceAtLeast(4f)))

    // Left spring pad + clean floating shelf
    drawSpring(wallW + tilePx * 1.1f, groundY - tilePx * 0.9f, tilePx * 0.95f, tilePx * 0.9f, extended = false, inkColor = palette.blockFill)
    val leftShelfY = groundY - tilePx * 2.5f
    drawRect(palette.blockFill, Offset(wallW + tilePx * 0.8f, leftShelfY), Size(tilePx * 2.8f, tilePx * 0.55f))
    drawRect(palette.blockRim, Offset(wallW + tilePx * 0.8f, leftShelfY), Size(tilePx * 2.8f, tilePx * 0.14f))

    // Right glowing exit door + playful hovering hazard block above it
    val doorW = tilePx * 1.25f
    val doorH = tilePx * 1.48f
    val doorX = size.width - wallW - doorW - tilePx * 0.9f
    drawDoor(doorX, groundY - doorH, doorW, doorH, unlocked = true, isDecoy = false, time = elapsedTime, frameColor = palette.blockFill, glowColor = Color(0xFF4CDDF7))

    val rusherY = tilePx * 1.9f + sin(elapsedTime * 2.5f) * tilePx * 0.18f
    drawHazardBlock(doorX + tilePx * 0.08f, rusherY, tilePx * 1.05f, tilePx * 1.05f, palette.blockFill, palette.hazardColor, warning = (elapsedTime % 3.2f) > 2.6f)

    // Rhythmic hidden spike popping in the middle-left floor
    val spikeX = size.width * 0.30f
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
        y = groundY - tilePx * 0.92f * spikeExtend,
        w = tilePx,
        h = tilePx * 0.92f * spikeExtend,
        inverted = false,
        inkColor = palette.blockFill,
        accentColor = palette.hazardColor,
        reusablePath = spikePath,
      )
    }

    // Animated Pip running across the chamber and leaping cleanly over the spike!
    val cycle = (elapsedTime * 0.21f) % 1f
    val travel = if (cycle < 0.5f) cycle * 2f else (1f - cycle) * 2f
    val facingRight = cycle < 0.5f
    val minX = wallW + tilePx * 2.3f
    val maxX = doorX - tilePx * 1.2f
    val heroX = minX + (maxX - minX) * travel
    val dist = abs(heroX - spikeX)
    val jumpArc = if (dist < tilePx * 2.2f) {
      sin((1f - dist / (tilePx * 2.2f)) * PI.toFloat() * 0.5f) * tilePx * 1.85f
    } else 0f

    val heroW = tilePx * 0.85f
    val heroH = tilePx * 1.02f
    drawHero(
      x = heroX,
      y = groundY - heroH - jumpArc,
      w = heroW,
      h = heroH,
      facingRight = facingRight,
      animTime = elapsedTime,
      running = true,
      airborne = jumpArc > tilePx * 0.15f,
      dead = false,
      bodyColor = Color(0xFF151218),
      accentColor = Color(0xFFFF5A4E),
    )

    // Ultra-subtle warm scrim in upper center so logo & buttons stay razor-legible
    drawRect(color = Color(0x18201210), size = size)
  }
}
