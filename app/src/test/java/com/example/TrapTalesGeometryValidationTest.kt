package com.example

import com.example.traptales.levels.LevelDefinition
import com.example.traptales.levels.LevelRegistry
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.EnvTwist
import org.junit.Assert.fail
import org.junit.Test
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Exhaustive geometry, placement, overlap, support, physics-jump, and exit-reachability
 * audit across all 100 levels (and all 3 replay variants).
 */
class TrapTalesGeometryValidationTest {

  private data class SurfaceSpan(
    val x1: Float,
    val x2: Float,
    val y: Float,
    val gateIdBlocked: Int? = null,
    val ceilingMinY: Float = 1f,
    val kind: String = "SOLID",
  )

  private fun rectOverlaps(
    l1: Float, t1: Float, r1: Float, b1: Float,
    l2: Float, t2: Float, r2: Float, b2: Float,
  ): Boolean = r1 > l2 + 0.02f && l1 < r2 - 0.02f && b1 > t2 + 0.02f && t1 < b2 - 0.02f

  @Test
  fun allOneHundredLevelsPassStrictGeometryOverlapSupportAndReachabilityAudit() {
    val allErrors = mutableListOf<String>()

    for (id in 1..100) {
      for (variant in 0..2) {
        val lvl = LevelRegistry.getLevel(id, replayVariant = variant)
        val errors = auditLevel(lvl)
        if (errors.isNotEmpty() && variant == 0) {
          allErrors.addAll(errors)
        } else if (errors.isNotEmpty()) {
          allErrors.addAll(errors.map { "[var=$variant] $it" })
        }
      }
    }

    if (allErrors.isNotEmpty()) {
      fail("Geometry audit found ${allErrors.size} issue(s):\n" + allErrors.take(120).joinToString("\n"))
    }
  }

  private fun auditLevel(lvl: LevelDefinition): List<String> {
    val errors = mutableListOf<String>()
    val tag = "L${lvl.id}(${lvl.title})"
    val solidSet = lvl.tiles.map { it.x to it.y }.toHashSet()

    fun hasTile(tx: Int, ty: Int): Boolean = (tx to ty) in solidSet

    fun hasSupportRowBelow(xStart: Float, xEnd: Float, rowBelow: Int, requireAll: Boolean = false): Boolean {
      val xs = (floor(xStart + 0.10f).toInt()..floor(xEnd - 0.10f).toInt())
      val tileSupported = if (requireAll) {
        xs.all { hasTile(it, rowBelow) }
      } else {
        xs.any { hasTile(it, rowBelow) }
      }
      if (tileSupported) return true

      val yTarget = rowBelow.toFloat()
      val dynamicSupported =
        lvl.slidingFloors.any { abs(it.startY - yTarget) < 0.05f && xEnd > it.startX + 0.05f && xStart < it.startX + it.width - 0.05f } ||
          lvl.fakeSafe.any { abs(it.y - yTarget) < 0.05f && xEnd > it.x + 0.05f && xStart < it.x + it.width - 0.05f } ||
          lvl.disappearing.any { abs(it.y - yTarget) < 0.05f && xEnd > it.x + 0.05f && xStart < it.x + it.width - 0.05f } ||
          lvl.moving.any { abs(it.startY - yTarget) < 0.05f && xEnd > it.startX + 0.05f && xStart < it.startX + it.width - 0.05f } ||
          lvl.reactive.any { abs(it.startY - yTarget) < 0.05f && xEnd > it.startX + 0.05f && xStart < it.startX + it.width - 0.05f }
      return dynamicSupported
    }

    fun overlapsAnySolidTile(l: Float, t: Float, r: Float, b: Float): Boolean {
      val x0 = floor(l + 0.04f).toInt()
      val x1 = floor(r - 0.04f).toInt()
      val y0 = floor(t + 0.04f).toInt()
      val y1 = floor(b - 0.04f).toInt()
      for (x in x0..x1) {
        for (y in y0..y1) {
          if (hasTile(x, y)) return true
        }
      }
      return false
    }

    // 1. Player spawn validity
    val px1 = lvl.spawnX
    val py1 = lvl.spawnY
    val px2 = px1 + 0.72f
    val py2 = py1 + 0.88f

    if (overlapsAnySolidTile(px1, py1, px2, py2)) {
      errors.add("$tag: Spawn overlaps solid tile at ($px1,$py1)")
    }
    val spawnFloorY = floor(py2 + 0.15f).toInt()
    if (!hasSupportRowBelow(px1, px2, spawnFloorY, requireAll = true)) {
      errors.add("$tag: Spawn ($px1,$py1) lacks solid support underneath at y=$spawnFloorY")
    }
    for (sp in lvl.staticSpikes) {
      if (rectOverlaps(px1, py1, px2, py2, sp.x, sp.y, sp.x + 1f, sp.y + 1f)) {
        errors.add("$tag: Spawn overlaps StaticSpike at (${sp.x},${sp.y})")
      }
    }
    for (hs in lvl.hiddenSpikes) {
      if (rectOverlaps(px1, py1, px2, py2, hs.x, hs.y, hs.x + 1f, hs.y + 1f) ||
        (hs.armed && (px1 + 0.36f) in hs.triggerXMin..hs.triggerXMax && (py1 + 0.44f) in hs.triggerYMin..hs.triggerYMax)
      ) {
        errors.add("$tag: Spawn overlaps or triggers HiddenSpike id=${hs.id} at (${hs.x},${hs.y})")
      }
    }
    for (rh in lvl.rushers) {
      if (rectOverlaps(px1, py1, px2, py2, rh.startX, rh.startY, rh.startX + rh.width, rh.startY + rh.height)) {
        errors.add("$tag: Spawn overlaps idle RushingHazard id=${rh.id} at (${rh.startX},${rh.startY})")
      }
    }
    for (g in lvl.gates) {
      if (rectOverlaps(px1, py1, px2, py2, g.x, g.y, g.x + 1f, g.y + g.heightTiles)) {
        errors.add("$tag: Spawn overlaps GateBarrier id=${g.id} at (${g.x},${g.y})")
      }
    }
    for (dd in lvl.decoyDoors) {
      if (rectOverlaps(px1, py1, px2, py2, dd.baseX - 0.1f, dd.baseY - 0.42f, dd.baseX + 1.1f, dd.baseY + 1f)) {
        errors.add("$tag: Spawn overlaps DecoyDoor id=${dd.id} at (${dd.baseX},${dd.baseY})")
      }
    }
    val door = lvl.door
    if (rectOverlaps(px1, py1, px2, py2, door.baseX - 0.25f, door.baseY - 0.42f, door.baseX + 1.25f, door.baseY + 1f)) {
      errors.add("$tag: Spawn overlaps or is flush against FinishDoor at (${door.baseX},${door.baseY})")
    }

    // 2. Spikes support & overlap checks
    for (sp in lvl.staticSpikes) {
      if (overlapsAnySolidTile(sp.x, sp.y, sp.x + 1f, sp.y + 1f)) {
        errors.add("$tag: StaticSpike at (${sp.x},${sp.y}) overlaps solid tile")
      }
      if (!sp.inverted) {
        if (!hasSupportRowBelow(sp.x, sp.x + 1f, (sp.y + 1f).toInt(), requireAll = true)) {
          errors.add("$tag: StaticSpike at (${sp.x},${sp.y}) floats/overhangs without full support at y=${(sp.y + 1f).toInt()}")
        }
      } else {
        if (!hasSupportRowBelow(sp.x, sp.x + 1f, (sp.y - 1f).toInt(), requireAll = true)) {
          errors.add("$tag: Inverted StaticSpike at (${sp.x},${sp.y}) floats/overhangs without ceiling at y=${(sp.y - 1f).toInt()}")
        }
      }
    }

    for (hs in lvl.hiddenSpikes) {
      if (overlapsAnySolidTile(hs.x, hs.y, hs.x + 1f, hs.y + 1f)) {
        errors.add("$tag: HiddenSpike id=${hs.id} at (${hs.x},${hs.y}) overlaps solid tile")
      }
      if (!hs.inverted) {
        if (!hasSupportRowBelow(hs.x, hs.x + 1f, (hs.y + 1f).toInt(), requireAll = true)) {
          errors.add("$tag: HiddenSpike id=${hs.id} at (${hs.x},${hs.y}) floats/overhangs without full support at y=${(hs.y + 1f).toInt()}")
        }
      } else {
        if (!hasSupportRowBelow(hs.x, hs.x + 1f, (hs.y - 1f).toInt(), requireAll = true)) {
          errors.add("$tag: Inverted HiddenSpike id=${hs.id} at (${hs.x},${hs.y}) floats/overhangs without ceiling at y=${(hs.y - 1f).toInt()}")
        }
      }
    }

    // 3. Doors, Decoys, Checkpoints, Switches, Springs grounding & no-overlap checks
    fun checkStandingProp(name: String, x: Float, y: Float) {
      if (x < 1f || x + 1f > 21f || y < 1f || y + 1f > 11f) {
        errors.add("$tag: $name out of chamber bounds at ($x,$y)")
      }
      if (overlapsAnySolidTile(x, y, x + 1f, y + 1f)) {
        errors.add("$tag: $name at ($x,$y) sinks into/overlaps solid tile")
      }
      val rowBelow = (y + 1f).toInt()
      if (!hasSupportRowBelow(x, x + 1f, rowBelow, requireAll = true)) {
        errors.add("$tag: $name at ($x,$y) floats/overhangs without full floor at y=$rowBelow")
      }
    }

    checkStandingProp("FinishDoor(base)", door.baseX, door.baseY)
    val hasHop1 = door.trollHopOffsetX != 0f || door.trollHopOffsetY != 0f
    val hasHop2 = door.secondHopOffsetX != 0f || door.secondHopOffsetY != 0f
    val hop1X = door.baseX + door.trollHopOffsetX
    val hop1Y = door.baseY + door.trollHopOffsetY
    if (hasHop1) {
      checkStandingProp("FinishDoor(hop1)", hop1X, hop1Y)
    }
    val finalDoorX = if (hasHop2) hop1X + door.secondHopOffsetX else if (hasHop1) hop1X else door.baseX
    val finalDoorY = if (hasHop2) hop1Y + door.secondHopOffsetY else if (hasHop1) hop1Y else door.baseY
    if (hasHop2) {
      checkStandingProp("FinishDoor(hop2)", finalDoorX, finalDoorY)
    }

    for (dd in lvl.decoyDoors) {
      checkStandingProp("DecoyDoor(id=${dd.id})", dd.baseX, dd.baseY)
    }
    for (cp in lvl.checkpoints) {
      checkStandingProp("Checkpoint(id=${cp.id})", cp.baseX, cp.baseY)
      if (cp.trollKind.name == "SLIDE_AWAY") {
        checkStandingProp("Checkpoint(id=${cp.id},slid)", cp.baseX + cp.slideOffsetX, cp.baseY)
      }
    }
    for (sw in lvl.switches) {
      checkStandingProp("Switch(id=${sw.id})", sw.x, sw.y)
    }
    for (sp in lvl.springs) {
      checkStandingProp("Spring(id=${sp.id})", sp.x, sp.y)
    }

    // 4. Gates, GhostWalls, Rushers, FallingBlocks placement checks
    for (g in lvl.gates) {
      if (overlapsAnySolidTile(g.x, g.y, g.x + 1f, g.y + g.heightTiles)) {
        errors.add("$tag: Gate id=${g.id} at (${g.x},${g.y},h=${g.heightTiles}) overlaps solid tile")
      }
      if (!hasSupportRowBelow(g.x, g.x + 1f, (g.y + g.heightTiles).toInt())) {
        errors.add("$tag: Gate id=${g.id} floats without floor at y=${(g.y + g.heightTiles).toInt()}")
      }
    }
    for (gw in lvl.ghostWalls) {
      if (overlapsAnySolidTile(gw.x, gw.y, gw.x + gw.width, gw.y + gw.height)) {
        errors.add("$tag: GhostWall id=${gw.id} at (${gw.x},${gw.y}) overlaps solid tile")
      }
      if (!hasSupportRowBelow(gw.x, gw.x + gw.width, (gw.y + gw.height).toInt())) {
        errors.add("$tag: GhostWall id=${gw.id} floats without support at y=${(gw.y + gw.height).toInt()}")
      }
    }
    for (rh in lvl.rushers) {
      if (overlapsAnySolidTile(rh.startX, rh.startY, rh.startX + rh.width, rh.startY + rh.height)) {
        errors.add("$tag: Rusher id=${rh.id} start overlaps solid tile at (${rh.startX},${rh.startY})")
      }
      if (abs(rh.startX - rh.targetX) < 0.1f && rh.targetY > rh.startY) {
        // Vertical ceiling crusher must attach to ceiling or platform above startY
        if (!hasSupportRowBelow(rh.startX, rh.startX + rh.width, (rh.startY - 1f).toInt())) {
          errors.add("$tag: Vertical Rusher id=${rh.id} floats below ceiling at (${rh.startX},${rh.startY})")
        }
      }
      if (rectOverlaps(rh.startX, rh.startY, rh.startX + rh.width, rh.startY + rh.height, door.baseX - 0.05f, door.baseY - 0.2f, door.baseX + 1.05f, door.baseY + 1f)) {
        errors.add("$tag: Idle Rusher id=${rh.id} at (${rh.startX},${rh.startY}) overlaps FinishDoor at (${door.baseX},${door.baseY})")
      }
      if (rectOverlaps(rh.startX, rh.startY, rh.startX + rh.width, rh.startY + rh.height, finalDoorX - 0.05f, finalDoorY - 0.2f, finalDoorX + 1.05f, finalDoorY + 1f)) {
        errors.add("$tag: Idle Rusher id=${rh.id} at (${rh.startX},${rh.startY}) overlaps final FinishDoor at ($finalDoorX,$finalDoorY)")
      }
      for (dd in lvl.decoyDoors) {
        if (rectOverlaps(rh.startX, rh.startY, rh.startX + rh.width, rh.startY + rh.height, dd.baseX, dd.baseY, dd.baseX + 1f, dd.baseY + 1f)) {
          errors.add("$tag: Idle Rusher id=${rh.id} overlaps DecoyDoor id=${dd.id}")
        }
      }
    }
    for (fb in lvl.falling) {
      if (overlapsAnySolidTile(fb.startX, fb.startY, fb.startX + fb.width, fb.startY + fb.height)) {
        errors.add("$tag: FallingBlock id=${fb.id} start overlaps solid tile at (${fb.startX},${fb.startY})")
      }
      if (!hasSupportRowBelow(fb.startX, fb.startX + fb.width, (fb.startY - 1f).toInt())) {
        errors.add("$tag: FallingBlock id=${fb.id} start (${fb.startX},${fb.startY}) floats below ceiling")
      }
    }

    // 5. Overlap check between FinishDoor (all stages) and static spikes / decoy doors, plus dynamic platforms vs solid tiles
    for (sp in lvl.staticSpikes) {
      if (rectOverlaps(sp.x, sp.y, sp.x + 1f, sp.y + 1f, door.baseX, door.baseY, door.baseX + 1f, door.baseY + 1f) ||
        (hasHop1 && rectOverlaps(sp.x, sp.y, sp.x + 1f, sp.y + 1f, hop1X, hop1Y, hop1X + 1f, hop1Y + 1f)) ||
        rectOverlaps(sp.x, sp.y, sp.x + 1f, sp.y + 1f, finalDoorX, finalDoorY, finalDoorX + 1f, finalDoorY + 1f)
      ) {
        errors.add("$tag: StaticSpike at (${sp.x},${sp.y}) overlaps FinishDoor")
      }
    }
    for (dd in lvl.decoyDoors) {
      if (rectOverlaps(dd.baseX, dd.baseY, dd.baseX + 1f, dd.baseY + 1f, door.baseX, door.baseY, door.baseX + 1f, door.baseY + 1f)) {
        errors.add("$tag: DecoyDoor id=${dd.id} overlaps FinishDoor")
      }
    }
    for (dp in lvl.disappearing) {
      if (overlapsAnySolidTile(dp.x, dp.y, dp.x + dp.width, dp.y + 0.5f)) {
        errors.add("$tag: DisappearingPlatform id=${dp.id} overlaps solid tile")
      }
    }
    for (fs in lvl.fakeSafe) {
      if (overlapsAnySolidTile(fs.x, fs.y, fs.x + fs.width, fs.y + 0.5f)) {
        errors.add("$tag: FakeSafePlatform id=${fs.id} overlaps solid tile")
      }
    }

    // 6. Physics reachability & connected route check (can player reach all required switches/decoys and FinishDoor?)
    errors.addAll(checkReachability(lvl, hasTile = ::hasTile, finalDoorX = finalDoorX, finalDoorY = finalDoorY))

    return errors
  }

  private fun checkReachability(
    lvl: LevelDefinition,
    hasTile: (Int, Int) -> Boolean,
    finalDoorX: Float,
    finalDoorY: Float,
  ): List<String> {
    val errors = mutableListOf<String>()
    val tag = "L${lvl.id}(${lvl.title})"
    val door = lvl.door

    // Collect walkable surface spans
    val surfaces = mutableListOf<SurfaceSpan>()

    // A) Solid tiles with no solid tile directly above them (or passable ghost wall above? Still walkable surface)
    for (y in 1..10) {
      var x = 1
      while (x <= 20) {
        if (hasTile(x, y) && !hasTile(x, y - 1)) {
          val startX = x
          while (x <= 20 && hasTile(x, y) && !hasTile(x, y - 1)) x++
          val endX = x
          // Split by any solid static spikes sitting directly on (y-1)
          var segStart = startX.toFloat()
          for (sx in startX until endX) {
            val hasStaticSpikeOnTile = lvl.staticSpikes.any { !it.inverted && abs(it.y - (y - 1f)) < 0.05f && abs(it.x - sx.toFloat()) < 0.45f }
            if (hasStaticSpikeOnTile) {
              if (sx.toFloat() - segStart >= 0.4f) {
                surfaces.add(SurfaceSpan(segStart, sx.toFloat(), y.toFloat(), kind = "TILE"))
              }
              // Allow jumping over single spike by keeping individual segments around it
              segStart = sx.toFloat() + 1f
            }
          }
          if (endX.toFloat() - segStart >= 0.4f) {
            surfaces.add(SurfaceSpan(segStart, endX.toFloat(), y.toFloat(), kind = "TILE"))
          }
        } else {
          x++
        }
      }
    }

    // B) Reliable non-tile dynamic platforms (Returning/safe sliding floors, Disappearing, Moving, Reactive, safe Falling stepping stones)
    for (dp in lvl.disappearing) {
      surfaces.add(SurfaceSpan(dp.x, dp.x + dp.width, dp.y, kind = "DISAPPEAR_${dp.id}"))
    }
    for (mp in lvl.moving) {
      val minX = min(mp.startX, mp.endX)
      val maxX = max(mp.startX, mp.endX) + mp.width
      val minY = min(mp.startY, mp.endY)
      val maxY = max(mp.startY, mp.endY)
      surfaces.add(SurfaceSpan(minX, maxX, mp.startY, kind = "MOVING_${mp.id}_S"))
      surfaces.add(SurfaceSpan(minX, maxX, mp.endY, kind = "MOVING_${mp.id}_E"))
      if (abs(minY - maxY) > 0.2f) {
        var yy = minY
        while (yy <= maxY) {
          surfaces.add(SurfaceSpan(minX, maxX, yy, kind = "MOVING_${mp.id}_M"))
          yy += 1.5f
        }
      }
    }
    for (rp in lvl.reactive) {
      surfaces.add(SurfaceSpan(rp.startX, rp.startX + rp.width, rp.startY, kind = "REACTIVE_${rp.id}_S"))
      if (rp.targetY < 10.5f) {
        surfaces.add(SurfaceSpan(rp.targetX, rp.targetX + rp.width, rp.targetY, kind = "REACTIVE_${rp.id}_T"))
      }
    }
    for (sf in lvl.slidingFloors) {
      // Safe to cross if it returns OR moves horizontally without vanishing, OR can be disarmed!
      val isSafeOrDisarmable = !sf.vanishWhenDone || sf.returnAfterDelay > 0f ||
        !sf.armed ||
        lvl.switches.any { sf.id in it.disarmsSlidingFloorIds } ||
        lvl.routeZones.any { sf.id in it.disarmsSlidingFloorIds }
      if (isSafeOrDisarmable) {
        surfaces.add(SurfaceSpan(sf.startX, sf.startX + sf.width, sf.startY, kind = "SLIDE_${sf.id}"))
      }
    }
    for (fb in lvl.falling) {
      if (fb.safeAfterLand && !fb.confettiOnly && fb.groundStopY <= 10f) {
        surfaces.add(SurfaceSpan(fb.startX, fb.startX + fb.width, fb.groundStopY, kind = "FALL_${fb.id}"))
      }
    }

    // Helper: check if player can travel between two surfaces considering physics and vertical blockers
    fun canReach(from: SurfaceSpan, to: SurfaceSpan, openedGateIds: Set<Int>): Boolean {
      // Check horizontal gap
      val dxGap = when {
        to.x1 > from.x2 -> to.x1 - from.x2
        from.x1 > to.x2 -> from.x1 - to.x2
        else -> 0f
      }
      val dy = to.y - from.y // negative means jumping UP

      // If going vertically on a reactive elevator or vertical moving platform, allow straight climb
      if (from.kind.startsWith("MOVING_") && to.kind.startsWith("MOVING_") &&
        from.kind.substringBeforeLast("_") == to.kind.substringBeforeLast("_")
      ) {
        return true
      }
      if (from.kind.startsWith("REACTIVE_") && to.kind.startsWith("REACTIVE_") &&
        from.kind.substringBeforeLast("_") == to.kind.substringBeforeLast("_")
      ) {
        return true
      }

      // Check springs / bounce decoys / fake-spring checkpoints reachable from `from`
      var bestUpReach = 3.15f // normal jump height (~3.20 tiles)
      val hasLowGravity = lvl.envZones.any {
        it.twist == EnvTwist.LOW_GRAVITY &&
          from.x2 > it.xMin && from.x1 < it.xMax &&
          from.y in it.yMin..it.yMax
      }
      if (hasLowGravity) bestUpReach = 5.3f

      for (sp in lvl.springs) {
        if (abs((sp.y + 1f) - from.y) < 0.2f && sp.x + 0.9f >= from.x1 && sp.x + 0.1f <= from.x2) {
          val springHeight = (sp.bounceSpeed * sp.bounceSpeed) / (2f * 38.5f)
          bestUpReach = max(bestUpReach, springHeight - 0.15f)
        }
      }
      for (cp in lvl.checkpoints) {
        if (cp.trollKind.name == "FAKE_SPRING" &&
          abs((cp.baseY + 1f) - from.y) < 0.2f && cp.baseX + 0.9f >= from.x1 && cp.baseX + 0.1f <= from.x2
        ) {
          bestUpReach = max(bestUpReach, 5.25f)
        }
      }
      for (dd in lvl.decoyDoors) {
        if (dd.behavior == DecoyDoorBehavior.BOUNCE_UP &&
          abs((dd.baseY + 1f) - from.y) < 0.2f && dd.baseX + 0.9f >= from.x1 && dd.baseX + 0.1f <= from.x2
        ) {
          bestUpReach = max(bestUpReach, 5.25f)
        }
      }

      if (dy < -bestUpReach) return false

      // Max horizontal jump reach shrinks if climbing up
      val maxHorizGap = when {
        dy <= -2.5f -> 3.0f
        dy <= -1.2f -> 3.8f
        dy <= 0.2f -> 4.9f
        else -> 5.8f
      }
      if (dxGap > maxHorizGap) return false

      // Check solid vertical walls or closed gates strictly between [minX..maxX] at standing height
      val xMin = min(from.x2, to.x2)
      val xMax = max(from.x1, to.x1)
      if (xMax > xMin + 0.1f) {
        val checkYBot = min(from.y, to.y) - 0.2f
        val checkYTop = max(1.0f, min(from.y, to.y) - bestUpReach)
        // Check each integer column strictly between xMin and xMax
        val colStart = ceil(xMin + 0.05f).toInt()
        val colEnd = floor(xMax - 0.05f).toInt()
        for (cx in colStart..colEnd) {
          // If an entire column has solid tiles blocking all heights from ceiling down to standing height (excluding ghost walls)
          var blockedEverywhere = true
          for (cy in 1..floor(checkYBot).toInt()) {
            if (!hasTile(cx, cy)) {
              blockedEverywhere = false
              break
            }
          }
          if (blockedEverywhere) return false
        }
        // Check closed gates blocking passage if gate+wall seals full height
        for (g in lvl.gates) {
          if (g.id !in openedGateIds && g.x + 0.5f in (xMin - 0.2f)..(xMax + 0.2f)) {
            val gateTop = g.y
            val gateBottom = g.y + g.heightTiles
            val wallAbove = (1 until gateTop.toInt()).all { hasTile(g.x.toInt(), it) }
            val spansCorridor = checkYBot < gateBottom && checkYTop >= gateTop - 0.2f
            if ((wallAbove || spansCorridor) && from.y <= gateBottom + 0.2f && to.y <= gateBottom + 0.2f &&
              from.y >= gateTop - 1.2f && to.y >= gateTop - 1.2f
            ) {
              return false
            }
          }
        }
      }
      return true
    }

    // BFS over (surfaceIndex, pressedSwitchBitmask)
    val startIdx = surfaces.indexOfFirst {
      abs(it.y - (lvl.spawnY + 0.88f)) < 0.3f && lvl.spawnX + 0.36f in it.x1..it.x2
    }
    if (startIdx < 0) {
      errors.add("$tag: Could not locate walkable spawn surface under (${lvl.spawnX},${lvl.spawnY})")
      return errors
    }

    fun surfaceContainsTarget(s: SurfaceSpan, tx: Float, ty: Float): Boolean {
      return abs(s.y - (ty + 1f)) < 0.25f && tx + 0.5f in (s.x1 - 0.4f)..(s.x2 + 0.4f)
    }

    val revealedBit = 1 shl 30
    val initialMask = if (door.hiddenUntilDecoyId == null) revealedBit else 0

    val visited = HashSet<Pair<Int, Int>>()
    val queue = ArrayDeque<Pair<Int, Int>>()
    queue.add(startIdx to initialMask)
    visited.add(startIdx to initialMask)

    var reachedDoor = false
    val reachedSwitches = BooleanArray(lvl.switches.size)

    while (queue.isNotEmpty()) {
      val (curIdx, mask) = queue.removeFirst()
      val cur = surfaces[curIdx]

      val openedGates = HashSet<Int>()
      lvl.switches.forEachIndexed { i, sw ->
        if ((mask and (1 shl i)) != 0) {
          if (sw.targetGateId >= 0) openedGates.add(sw.targetGateId)
        }
      }

      // Check switches on this surface
      var nextMask = mask
      lvl.switches.forEachIndexed { i, sw ->
        if (surfaceContainsTarget(cur, sw.x, sw.y)) {
          reachedSwitches[i] = true
          nextMask = nextMask or (1 shl i)
          if (sw.revealsHiddenDoor) nextMask = nextMask or revealedBit
        }
      }
      // Check RUN_AWAY decoy doors triggering switches
      for (dd in lvl.decoyDoors) {
        if (surfaceContainsTarget(cur, dd.baseX, dd.baseY)) {
          if (door.hiddenUntilDecoyId == dd.id) nextMask = nextMask or revealedBit
          dd.triggersSwitchId?.let { swId ->
            val si = lvl.switches.indexOfFirst { it.id == swId }
            if (si >= 0) {
              reachedSwitches[si] = true
              nextMask = nextMask or (1 shl si)
            }
          }
        }
      }
      // Check RouteDecisionZones revealing door
      for (rz in lvl.routeZones) {
        if (rz.revealsDoor && cur.x2 > rz.xMin && cur.x1 < rz.xMax && (cur.y - 0.5f) in rz.yMin..rz.yMax) {
          nextMask = nextMask or revealedBit
        }
      }

      val revealedNow = (nextMask and revealedBit) != 0
      val doorUnlocked = door.requiredSwitchId == null ||
        lvl.switches.indexOfFirst { it.id == door.requiredSwitchId }.let { idx -> idx >= 0 && (nextMask and (1 shl idx)) != 0 }

      if (doorUnlocked && revealedNow && surfaceContainsTarget(cur, finalDoorX, finalDoorY)) {
        reachedDoor = true
      }

      if (nextMask != mask && visited.add(curIdx to nextMask)) {
        queue.add(curIdx to nextMask)
      }

      for (nxtIdx in surfaces.indices) {
        if (nxtIdx == curIdx) continue
        if ((nxtIdx to nextMask) in visited) continue
        if (canReach(cur, surfaces[nxtIdx], openedGates)) {
          visited.add(nxtIdx to nextMask)
          queue.add(nxtIdx to nextMask)
        }
      }
    }

    if (!reachedDoor) {
      errors.add("$tag: FinishDoor at ($finalDoorX,$finalDoorY) is UNREACHABLE or locked/unrevealed from spawn!")
    }

    return errors
  }
}
