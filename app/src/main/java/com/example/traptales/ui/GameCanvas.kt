package com.example.traptales.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.traptales.ScreenPhase
import com.example.traptales.TrapTalesEngine
import com.example.traptales.player.PlayerAnim
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.FallingState
import com.example.traptales.ui.MinimalArt.drawCheckpoint
import com.example.traptales.ui.MinimalArt.drawDoor
import com.example.traptales.ui.MinimalArt.drawHazardBlock
import com.example.traptales.ui.MinimalArt.drawHero
import com.example.traptales.ui.MinimalArt.drawSpikes
import com.example.traptales.ui.MinimalArt.drawSpring
import com.example.traptales.ui.MinimalArt.drawSwitch
import com.example.ui.theme.PressStartFont
import kotlin.math.ceil
import kotlin.math.sin

/**
 * Clean, high-readability Level Devil-inspired 2D chamber renderer.
 * - Calm uncluttered background per world so traps and silhouettes pop instantly.
 * - Reusable Path object eliminates per-frame allocations on mid-range Android devices.
 * - Crisp exact fit inside any landscape viewport with subtle dark frame border.
 */
@Composable
fun GameCanvas(
  engine: TrapTalesEngine,
  frameTickProvider: () -> Long,
  onVisibleTilesChanged: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val spikePath = remember { Path() }
  val popupStyle = remember {
    TextStyle(
      fontFamily = PressStartFont,
      fontSize = 11.sp,
      color = Color.White,
    )
  }
  val popupLayoutCache = remember { HashMap<String, TextLayoutResult>(16) }
  val currentPalette = engine.level.palette
  val skyBrush = remember(currentPalette) {
    Brush.verticalGradient(colors = listOf(currentPalette.skyTop, currentPalette.skyBottom))
  }
  val levelWidthTiles = engine.level.widthTiles
  LaunchedEffect(levelWidthTiles) {
    onVisibleTilesChanged(levelWidthTiles.toFloat())
  }

  Canvas(modifier = modifier.fillMaxSize()) {
    // Reading frameTickProvider ONLY inside DrawScope keeps Compose layout/recomposition at 0/sec!
    @Suppress("UNUSED_EXPRESSION")
    frameTickProvider()

    val level = engine.level
    val palette = level.palette
    val tilePx = minOf(
      size.width / level.widthTiles.toFloat(),
      size.height / level.heightTiles.toFloat(),
    ).coerceAtLeast(16f)
    val roomW = level.widthTiles * tilePx
    val roomH = level.heightTiles * tilePx
    val originX = (size.width - roomW) * 0.5f
    val originY = (size.height - roomH) * 0.5f

    // Outer deep frame matching world wall ink
    drawRect(color = palette.blockFill.copy(alpha = 0.85f))
    drawRect(color = Color(0x55000000))

    translate(left = originX, top = originY) {
      // 1. Calm flat minimalist backdrop (cached vertical gradient brush)
      drawRect(
        brush = if (palette == currentPalette) skyBrush else Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)),
        size = Size(roomW, roomH),
      )

      // Faint architectural grid lines (ultra-low opacity so gameplay always leads)
      val gridColor = palette.blockFill.copy(alpha = 0.055f)
      for (gx in 1 until level.widthTiles) {
        drawLine(gridColor, Offset(gx * tilePx, 0f), Offset(gx * tilePx, roomH), strokeWidth = 1f)
      }
      for (gy in 1 until level.heightTiles) {
        drawLine(gridColor, Offset(0f, gy * tilePx), Offset(roomW, gy * tilePx), strokeWidth = 1f)
      }

      // Subtle atmospheric tint only while an active twist is altering rules
      when (engine.activeTwist) {
        EnvTwist.REVERSE_CONTROLS -> drawRect(color = Color(0x22D62246), size = Size(roomW, roomH))
        EnvTwist.LOW_GRAVITY -> drawRect(color = Color(0x204CDDF7), size = Size(roomW, roomH))
        EnvTwist.NONE -> Unit
      }

      // 2. Chamber world transform + impact shake
      val tx = (-engine.cameraX + engine.shakeOffsetX) * tilePx
      val ty = engine.shakeOffsetY * tilePx
      translate(left = tx, top = ty) {
        // Static walls & floors
        drawSolidTiles(engine, palette, tilePx)

        // Ghost walls (nearly indistinguishable from solid walls until touched!)
        for (gw in engine.level.ghostWalls) {
          val alpha = if (gw.discovered) 0.20f else 0.94f
          drawRect(
            color = palette.blockFill.copy(alpha = alpha),
            topLeft = Offset(gw.x * tilePx, gw.y * tilePx),
            size = Size(gw.width * tilePx, gw.height * tilePx),
          )
          if (gw.discovered) {
            drawRect(
              color = palette.accentColor.copy(alpha = 0.55f),
              topLeft = Offset(gw.x * tilePx + 2f, gw.y * tilePx + 2f),
              size = Size(gw.width * tilePx - 4f, gw.height * tilePx - 4f),
              style = Stroke(width = 2f),
            )
          }
        }

        // Sliding floor slabs (no visual seam hint before triggering)
        for (sf in engine.level.slidingFloors) {
          if (sf.vanishWhenDone && sf.done) continue
          drawBlockSlab(sf.x * tilePx, sf.y * tilePx, sf.width * tilePx, sf.height * tilePx, palette.blockFill, palette.blockRim)
        }

        // Fake safe platforms (indistinguishable from solid ledges before stepping on them)
        for (fp in engine.level.fakeSafe) {
          val yDraw = (fp.y + fp.fallOffset) * tilePx
          if (yDraw > roomH + tilePx * 2f) continue
          val alpha = if (fp.collapsed) 0.55f else 1f
          drawBlockSlab(
            fp.x * tilePx, yDraw, fp.width * tilePx, tilePx * 0.65f,
            palette.blockFill.copy(alpha = alpha),
            palette.blockRim.copy(alpha = alpha),
          )
        }

        // Disappearing stepping stones
        for (dp in engine.level.disappearing) {
          if (!dp.solid) {
            drawRect(
              color = palette.blockFill.copy(alpha = 0.20f),
              topLeft = Offset(dp.x * tilePx, dp.y * tilePx),
              size = Size(dp.width * tilePx, tilePx * 0.6f),
              style = Stroke(width = 2f),
            )
          } else {
            val jitter = if (dp.touched) sin(engine.elapsedTime * 56f) * 3.5f else 0f
            drawBlockSlab(
              dp.x * tilePx + jitter, dp.y * tilePx, dp.width * tilePx, tilePx * 0.65f,
              if (dp.touched) palette.hazardColor else palette.blockFill,
              if (dp.touched) Color(0xFFFFB2A6) else palette.blockRim,
            )
          }
        }

        // Moving shuttle platforms + clean thin rail guide
        for (mp in engine.level.moving) {
          drawLine(
            color = palette.blockFill.copy(alpha = 0.25f),
            start = Offset((mp.startX + mp.width * 0.5f) * tilePx, (mp.startY + 0.30f) * tilePx),
            end = Offset((mp.endX + mp.width * 0.5f) * tilePx, (mp.endY + 0.30f) * tilePx),
            strokeWidth = 3f,
          )
          drawBlockSlab(mp.x * tilePx, mp.y * tilePx, mp.width * tilePx, tilePx * 0.55f, palette.blockFill, palette.accentColor)
        }

        // Reactive proximity platforms
        for (rp in engine.level.reactive) {
          val wiggle = if (rp.teaseTimer > 0f) sin(engine.elapsedTime * 50f) * 3f else 0f
          drawBlockSlab(rp.x * tilePx + wiggle, rp.y * tilePx, rp.width * tilePx, tilePx * 0.55f, palette.blockFill, palette.accentColor)
        }

        // Gates
        for (gate in engine.level.gates) {
          if (gate.openProgress >= 0.99f) continue
          val h = (gate.heightTiles * (1f - gate.openProgress)) * tilePx
          drawBlockSlab(gate.x * tilePx + tilePx * 0.14f, gate.y * tilePx, tilePx * 0.72f, h, palette.hazardColor, Color(0xFFFFB2A6))
        }

        // Hidden spikes popping smoothly out of surfaces
        for (hs in engine.level.hiddenSpikes) {
          if (hs.extendProgress <= 0.02f) continue
          val sy = if (!hs.inverted) (hs.y - hs.extendProgress * 0.96f) * tilePx else (hs.y + 0.04f + hs.extendProgress * 0.96f) * tilePx
          drawSpikes(hs.x * tilePx, sy, tilePx, tilePx, hs.inverted, palette.blockFill, palette.hazardColor, spikePath)
        }

        // Static spikes
        for (sp in engine.level.staticSpikes) {
          drawSpikes(sp.x * tilePx, sp.y * tilePx, tilePx, tilePx, sp.inverted, palette.blockFill, palette.hazardColor, spikePath)
        }

        // Falling blocks
        for (fb in engine.level.falling) {
          val jitter = if (fb.state == FallingState.WARNING) sin(engine.elapsedTime * 68f) * 3.5f else 0f
          drawHazardBlock(
            fb.startX * tilePx + jitter, fb.y * tilePx, fb.width * tilePx, fb.height * tilePx,
            inkColor = palette.blockFill,
            dangerColor = palette.hazardColor,
            warning = fb.state == FallingState.WARNING,
            harmless = fb.confettiOnly,
          )
        }

        // Rushing ambush blocks
        for (rh in engine.level.rushers) {
          val warning = rh.triggered && !rh.done && rh.warnTimer > 0f
          val jitter = if (warning) sin(engine.elapsedTime * 72f) * 3.5f else 0f
          drawHazardBlock(
            rh.x * tilePx + jitter, rh.y * tilePx, rh.width * tilePx, rh.height * tilePx,
            inkColor = palette.blockFill,
            dangerColor = palette.hazardColor,
            warning = warning,
          )
        }

        // Switches
        for (sw in engine.level.switches) {
          drawSwitch(sw.x * tilePx, sw.y * tilePx, tilePx, tilePx, sw.pressed, sw.revealed, palette.blockFill)
        }

        // Springs
        for (sp in engine.level.springs) {
          drawSpring(sp.x * tilePx, sp.y * tilePx, tilePx, tilePx, sp.animTimer > 0f, palette.blockFill)
        }

        // Checkpoints
        for (cp in engine.level.checkpoints) {
          drawCheckpoint(cp.x * tilePx, cp.y * tilePx, tilePx, tilePx, cp.activated, engine.elapsedTime, palette.blockFill)
        }

        // Decoy exit doors
        for (dd in engine.level.decoyDoors) {
          if (dd.vanished) continue
          drawDoor(
            (dd.x - 0.08f) * tilePx, (dd.y - 0.36f) * tilePx, tilePx * 1.16f, tilePx * 1.36f,
            unlocked = true,
            isDecoy = true,
            time = engine.elapsedTime,
            frameColor = palette.blockFill,
            glowColor = Color(0xFFFFD43B),
          )
        }

        // Real Finish Door
        val door = engine.level.door
        if (door.hiddenUntilDecoyId == null) {
          drawDoor(
            (door.x - 0.08f) * tilePx, (door.y - 0.36f) * tilePx, tilePx * 1.16f, tilePx * 1.36f,
            unlocked = door.unlocked,
            isDecoy = false,
            time = engine.elapsedTime,
            frameColor = palette.blockFill,
            glowColor = Color(0xFF4CDDF7),
          )
        }

        // Hero Pip
        if (engine.phase != ScreenPhase.MAIN_MENU && engine.phase != ScreenPhase.LEVEL_SELECT) {
          val p = engine.player
          drawHero(
            x = p.x * tilePx,
            y = p.y * tilePx,
            w = p.width * tilePx,
            h = p.height * tilePx,
            facingRight = p.facingRight,
            animTime = p.animTime,
            running = p.anim == PlayerAnim.WALK || p.anim == PlayerAnim.RUN,
            airborne = !p.onGround,
            dead = p.dead,
            squashX = p.squashX,
            squashY = p.squashY,
            bodyColor = Color(0xFF151218),
            accentColor = Color(0xFFFF5A4E),
          )
        }

        // Crisp square pixel particles
        for (pt in engine.particles) {
          val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
          val sz = pt.size * tilePx
          drawRect(
            color = pt.color.copy(alpha = alpha),
            topLeft = Offset(pt.x * tilePx - sz * 0.5f, pt.y * tilePx - sz * 0.5f),
            size = Size(sz, sz),
          )
        }

        // Floating troll text popups (cached TextLayoutResults)
        drawPopups(engine, tilePx, textMeasurer, popupStyle, popupLayoutCache, palette.blockFill)
      }
    }
  }
}

private fun DrawScope.drawSolidTiles(
  engine: TrapTalesEngine,
  palette: com.example.traptales.levels.LevelPalette,
  tilePx: Float,
) {
  val rowH = ceil(tilePx)
  val rimH = (tilePx * 0.14f).coerceAtLeast(3f)
  val spans = engine.visualSolidSpans
  for (i in 0 until spans.size) {
    val span = spans[i]
    val tx = span.xStart * tilePx
    val ty = span.y * tilePx
    val spanW = ceil(span.width * tilePx)
    drawRect(color = palette.blockFill, topLeft = Offset(tx, ty), size = Size(spanW, rowH))
    if (span.isTop) {
      drawRect(color = palette.blockRim, topLeft = Offset(tx, ty), size = Size(spanW, rimH))
    }
  }
}

private fun DrawScope.drawBlockSlab(
  x: Float,
  y: Float,
  w: Float,
  h: Float,
  fill: Color,
  rim: Color,
) {
  drawRect(color = fill, topLeft = Offset(x, y), size = Size(w, h))
  drawRect(color = rim, topLeft = Offset(x, y), size = Size(w, (h * 0.22f).coerceAtLeast(3f)))
}

private fun DrawScope.drawPopups(
  engine: TrapTalesEngine,
  tilePx: Float,
  textMeasurer: TextMeasurer,
  baseStyle: TextStyle,
  layoutCache: HashMap<String, TextLayoutResult>,
  shadowColor: Color,
) {
  val popups = engine.popups
  for (i in 0 until popups.size) {
    val t = popups[i]
    val alpha = (t.life / t.maxLife).coerceIn(0f, 1f)
    val layout = layoutCache.getOrPut(t.text) {
      textMeasurer.measure(t.text, baseStyle)
    }
    val px = t.x * tilePx - layout.size.width * 0.5f
    val py = t.y * tilePx - layout.size.height * 0.5f
    drawText(
      textLayoutResult = layout,
      color = shadowColor.copy(alpha = alpha * 0.92f),
      topLeft = Offset(px + 2.5f, py + 2.5f),
    )
    drawText(
      textLayoutResult = layout,
      color = Color.White.copy(alpha = alpha),
      topLeft = Offset(px, py),
    )
  }
}
