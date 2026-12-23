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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.traptales.ScreenPhase
import com.example.traptales.TrapTalesEngine
import com.example.traptales.levels.LevelPalette
import com.example.traptales.player.PlayerAnim
import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.FallingState
import com.example.traptales.ui.MinimalArt.drawCheckpoint
import com.example.traptales.ui.MinimalArt.drawDecorProp
import com.example.traptales.ui.MinimalArt.drawDoor
import com.example.traptales.ui.MinimalArt.drawHazardBlock
import com.example.traptales.ui.MinimalArt.drawHero
import com.example.traptales.ui.MinimalArt.drawSpikes
import com.example.traptales.ui.MinimalArt.drawSpring
import com.example.traptales.ui.MinimalArt.drawSwitch
import com.example.ui.theme.DisplayCartoonFont
import kotlin.math.ceil
import kotlin.math.sin

/**
 * Clean, bold, flat-minimalist Level Devil-style chamber renderer.
 * - Solid matte warm/cool world backdrop with whisper-soft gradient depth
 * - Razor-sharp solid dark architectural walls, floors, and ledges
 * - 100% seamless SlidingFloorTrap and FakeSafePlatform slabs (zero visual giveaways)
 * - Zero noisy textures, zero allocations inside DrawScope, locked 60 FPS clarity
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
      fontFamily = DisplayCartoonFont,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      color = Color(0xFFFFF8EC),
    )
  }
  val popupLayoutCache = remember { HashMap<String, TextLayoutResult>(24) }
  val currentPalette = engine.level.palette
  val bgBrush = remember(currentPalette) {
    Brush.verticalGradient(
      0f to currentPalette.skyTop,
      1f to currentPalette.skyBottom,
    )
  }

  val levelWidthTiles = engine.level.widthTiles
  LaunchedEffect(levelWidthTiles) {
    onVisibleTilesChanged(levelWidthTiles.toFloat())
  }

  Canvas(modifier = modifier.fillMaxSize()) {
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

    // Solid dark outer frame seamlessly matching room walls
    drawRect(color = palette.blockFill)

    translate(left = originX, top = originY) {
      // 1. Signature clean flat matte Level Devil room background
      drawRect(
        brush = if (palette == currentPalette) bgBrush else Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)),
        size = Size(roomW, roomH),
      )

      // Subtle gameplay twist atmospheric wash (kept whisper-clean)
      when (engine.activeTwist) {
        EnvTwist.REVERSE_CONTROLS -> drawRect(color = Color(0x22D92B48), size = Size(roomW, roomH))
        EnvTwist.LOW_GRAVITY -> drawRect(color = Color(0x1F43C6DB), size = Size(roomW, roomH))
        EnvTwist.LOW_FRICTION -> drawRect(color = Color(0x24A8EBFF), size = Size(roomW, roomH))
        EnvTwist.HIGH_GRAVITY -> drawRect(color = Color(0x224B2C5E), size = Size(roomW, roomH))
        EnvTwist.SUPER_SPEED -> drawRect(color = Color(0x22FFD43B), size = Size(roomW, roomH))
        EnvTwist.NONE -> Unit
      }

      // 2. World transform + impact shake
      val tx = (-engine.cameraX + engine.shakeOffsetX) * tilePx
      val ty = engine.shakeOffsetY * tilePx
      translate(left = tx, top = ty) {
        // Static solid walls, ceiling & floors
        drawSolidTiles(engine, palette, tilePx)

        // Ghost walls (seamless until discovered)
        for (gw in engine.level.ghostWalls) {
          val alpha = if (gw.discovered) 0.16f else 1f
          drawRect(
            color = palette.blockFill.copy(alpha = alpha),
            topLeft = Offset(gw.x * tilePx, gw.y * tilePx),
            size = Size(gw.width * tilePx, gw.height * tilePx),
          )
          if (gw.discovered) {
            drawRect(
              color = palette.accentColor.copy(alpha = 0.72f),
              topLeft = Offset(gw.x * tilePx + 1.5f, gw.y * tilePx + 1.5f),
              size = Size((gw.width * tilePx - 3f).coerceAtLeast(2f), (gw.height * tilePx - 3f).coerceAtLeast(2f)),
              style = Stroke(width = 2f),
            )
          }
        }

        // Sliding floor slabs (100% indistinguishable from solid floor!)
        for (sf in engine.level.slidingFloors) {
          if (sf.vanishWhenDone && sf.done) continue
          drawFlatSlab(
            sf.x * tilePx, sf.y * tilePx, sf.width * tilePx, sf.height * tilePx,
            palette.blockFill, palette.blockRim, tilePx,
          )
        }

        // Fake safe platforms (100% indistinguishable from solid ledge!)
        for (fp in engine.level.fakeSafe) {
          val yDraw = (fp.y + fp.fallOffset) * tilePx
          if (yDraw > roomH + tilePx * 2f) continue
          val alpha = if (fp.collapsed) 0.48f else 1f
          drawFlatSlab(
            fp.x * tilePx, yDraw, fp.width * tilePx, tilePx * 0.68f,
            palette.blockFill.copy(alpha = alpha),
            palette.blockRim.copy(alpha = alpha),
            tilePx,
          )
        }

        // Disappearing stepping slabs
        for (dp in engine.level.disappearing) {
          if (!dp.solid) {
            drawRect(
              color = palette.blockFill.copy(alpha = 0.18f),
              topLeft = Offset(dp.x * tilePx, dp.y * tilePx),
              size = Size(dp.width * tilePx, tilePx * 0.56f),
              style = Stroke(width = 2f),
            )
          } else {
            val jitter = if (dp.touched) sin(engine.elapsedTime * 56f) * 3.5f else 0f
            drawFlatSlab(
              dp.x * tilePx + jitter, dp.y * tilePx, dp.width * tilePx, tilePx * 0.64f,
              if (dp.touched) palette.hazardColor else palette.blockFill,
              if (dp.touched) Color(0xFFFFC5B8) else palette.blockRim,
              tilePx,
            )
          }
        }

        // Jump-toggle platforms (solid slab when active, crisp outlined outline when phantom)
        for (jt in engine.level.jumpToggle) {
          if (jt.solid) {
            drawFlatSlab(
              jt.x * tilePx, jt.y * tilePx, jt.width * tilePx, tilePx * 0.60f,
              palette.blockFill, palette.accentColor, tilePx,
            )
          } else {
            drawRect(
              color = palette.blockFill.copy(alpha = 0.20f),
              topLeft = Offset(jt.x * tilePx, jt.y * tilePx),
              size = Size(jt.width * tilePx, tilePx * 0.56f),
              style = Stroke(width = 2.5f),
            )
          }
        }

        // Moving flat platforms with crisp hairline rail
        for (mp in engine.level.moving) {
          val rStart = Offset((mp.startX + mp.width * 0.5f) * tilePx, (mp.startY + 0.27f) * tilePx)
          val rEnd = Offset((mp.endX + mp.width * 0.5f) * tilePx, (mp.endY + 0.27f) * tilePx)
          drawLine(palette.blockFill.copy(alpha = 0.24f), rStart, rEnd, strokeWidth = 3f)
          drawCircle(palette.blockFill.copy(alpha = 0.45f), radius = 3.5f, center = rStart)
          drawCircle(palette.blockFill.copy(alpha = 0.45f), radius = 3.5f, center = rEnd)
          drawFlatSlab(
            mp.x * tilePx, mp.y * tilePx, mp.width * tilePx, tilePx * 0.54f,
            palette.blockFill, palette.accentColor, tilePx,
          )
        }

        // Reactive proximity / jump / post-pass platforms
        for (rp in engine.level.reactive) {
          if (!rp.solid) continue
          val wiggle = if (rp.teaseTimer > 0f) sin(engine.elapsedTime * 52f) * 3f else 0f
          drawFlatSlab(
            rp.x * tilePx + wiggle, rp.y * tilePx, rp.width * tilePx, tilePx * 0.54f,
            palette.blockFill, palette.accentColor, tilePx,
          )
        }

        // Clean flat crimson barrier gates
        for (gate in engine.level.gates) {
          if (gate.openProgress >= 0.99f) continue
          val h = (gate.heightTiles * (1f - gate.openProgress)) * tilePx
          val gx = gate.x * tilePx
          val gy = gate.y * tilePx
          drawRect(palette.blockFill, Offset(gx + tilePx * 0.12f, gy - 3f), Size(tilePx * 0.76f, 6f))
          drawRect(palette.hazardColor, Offset(gx + tilePx * 0.20f, gy), Size(tilePx * 0.60f, h))
        }

        // Hidden spikes popping cleanly out of floors/ceilings
        for (hs in engine.level.hiddenSpikes) {
          if (hs.extendProgress <= 0.02f) continue
          val drawH = tilePx * hs.extendProgress
          val sy = if (!hs.inverted) (hs.y + 1f - hs.extendProgress) * tilePx else hs.y * tilePx
          drawSpikes(hs.x * tilePx, sy, tilePx, drawH, hs.inverted, palette.blockFill, palette.hazardColor, spikePath)
        }

        // Static spikes
        for (sp in engine.level.staticSpikes) {
          drawSpikes(sp.x * tilePx, sp.y * tilePx, tilePx, tilePx, sp.inverted, palette.blockFill, palette.hazardColor, spikePath)
        }

        // Falling & rushing crusher blocks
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
          drawSpring(sp.currentX * tilePx, sp.y * tilePx, tilePx, tilePx, sp.animTimer > 0f, palette.blockFill)
        }

        // Decorative props (signposts & bushes — some innocent, some traitors!)
        for (d in engine.level.decor) {
          val arrowDir = when (d.kind) {
            DecorKind.SIGN_RIGHT -> 0
            DecorKind.SIGN_LEFT -> 1
            DecorKind.SIGN_UP -> 2
            DecorKind.SIGN_WAIT -> 3
            DecorKind.SIGN_SKULL -> 4
            DecorKind.BUSH -> 0
          }
          drawDecorProp(
            x = d.currentX * tilePx,
            y = d.currentY * tilePx,
            w = tilePx,
            h = tilePx,
            isBush = d.kind == DecorKind.BUSH,
            arrowDir = arrowDir,
            flipped = d.flipped,
            angry = d.behavior == DecorBehavior.BUSH_AMBUSH && d.triggered,
            inkColor = palette.blockFill,
            accentColor = palette.accentColor,
            dangerColor = palette.hazardColor,
          )
        }

        // Checkpoints
        for (cp in engine.level.checkpoints) {
          drawCheckpoint(cp.x * tilePx, cp.y * tilePx, tilePx, tilePx, cp.activated, engine.elapsedTime, palette.blockFill)
        }

        // Decoy doors (100% identical to real exit door)
        for (dd in engine.level.decoyDoors) {
          if (dd.vanished) continue
          drawDoor(
            (dd.x - 0.10f) * tilePx, (dd.y - 0.42f) * tilePx, tilePx * 1.20f, tilePx * 1.42f,
            unlocked = true,
            isDecoy = true,
            time = engine.elapsedTime,
            frameColor = palette.blockFill,
            glowColor = Color(0xFF43C6DB),
          )
        }

        // Real finish door
        val door = engine.level.door
        if (door.hiddenUntilDecoyId == null) {
          drawDoor(
            (door.x - 0.10f) * tilePx, (door.y - 0.42f) * tilePx, tilePx * 1.20f, tilePx * 1.42f,
            unlocked = door.unlocked,
            isDecoy = false,
            time = engine.elapsedTime,
            frameColor = palette.blockFill,
            glowColor = Color(0xFF43C6DB),
          )
        }

        // Minimalist Level Devil silhouette hero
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
            vy = p.vy,
            bodyColor = palette.blockFill,
            accentColor = palette.hazardColor,
          )
        }

        // Crisp flat geometric particles
        for (pt in engine.particles) {
          val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
          val sz = pt.size * tilePx * (0.5f + 0.5f * alpha)
          drawRect(
            color = pt.color.copy(alpha = alpha),
            topLeft = Offset(pt.x * tilePx - sz * 0.5f, pt.y * tilePx - sz * 0.5f),
            size = Size(sz, sz),
          )
        }

        drawPopups(engine, tilePx, textMeasurer, popupStyle, popupLayoutCache, palette.blockFill)
      }
    }
  }
}

private fun DrawScope.drawSolidTiles(
  engine: TrapTalesEngine,
  palette: LevelPalette,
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

private fun DrawScope.drawFlatSlab(
  x: Float,
  y: Float,
  w: Float,
  h: Float,
  fill: Color,
  rim: Color,
  tilePx: Float,
) {
  drawRect(color = fill, topLeft = Offset(x, y), size = Size(w, h))
  val rimH = (tilePx * 0.14f).coerceAtMost(h * 0.30f).coerceAtLeast(2.5f)
  drawRect(color = rim, topLeft = Offset(x, y), size = Size(w, rimH))
}

private fun DrawScope.drawPopups(
  engine: TrapTalesEngine,
  tilePx: Float,
  textMeasurer: TextMeasurer,
  baseStyle: TextStyle,
  layoutCache: HashMap<String, TextLayoutResult>,
  inkColor: Color,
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
    drawRect(
      color = inkColor.copy(alpha = alpha * 0.85f),
      topLeft = Offset(px - 8f, py - 4f),
      size = Size(layout.size.width + 16f, layout.size.height + 8f),
    )
    drawText(
      textLayoutResult = layout,
      color = Color(0xFFFFF8EC).copy(alpha = alpha),
      topLeft = Offset(px, py),
    )
  }
}
