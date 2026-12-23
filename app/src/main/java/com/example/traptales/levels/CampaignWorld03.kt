package com.example.traptales.levels

import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 3 — ENVIRONMENTAL DECEPTION (Levels 21–30)
 * Rooms that conceal bridges, flip gravity boundaries, hide ghost brick passages,
 * and mutate based on your path through the chamber.
 */
object CampaignWorld03 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    21 -> level21(replayVariant)
    22 -> level22(replayVariant)
    23 -> level23(replayVariant)
    24 -> level24(replayVariant)
    25 -> level25(replayVariant)
    26 -> level26(replayVariant)
    27 -> level27(replayVariant)
    28 -> level28(replayVariant)
    29 -> level29(replayVariant)
    else -> level30(replayVariant)
  }

  private fun level21(v: Int): LevelDefinition = chamberLevel(
    id = 21,
    title = "THE PHANTOM CLIFF",
    subtitle = "A deadly chasm... unless you jump right into the air.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(15, 20, 9),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = if (v == 1) 8.2f else 8.5f,
        startY = 8.5f,
        targetX = if (v == 1) 8.2f else 8.5f,
        targetY = 8.5f,
        width = 4.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 6.5f,
        triggerXMax = 13.8f,
        triggerYMin = 4.5f,
        message = "SAVED BY AIR!",
      ),
    ),
    decor = listOf(
      DecorProp(x = 4.2f, y = 8f, kind = DecorKind.SIGN_SKULL, behavior = DecorBehavior.STATIC),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level22(v: Int): LevelDefinition = chamberLevel(
    id = 22,
    title = "CALM BEFORE CRUMBLE",
    subtitle = "Bridges hold going forward, then shatter for the trip home.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(16, 20, 9),
      buildPlatformRow(1, 15, 4),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = if (v == 2) 6.8f else 6.5f,
        startY = 7f,
        targetX = if (v == 2) 6.8f else 6.5f,
        targetY = 12f,
        width = 3.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        vanishAfterSettle = true,
        speed = 9f,
        message = "NO GOING BACK!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 11.5f,
        startY = 7f,
        targetX = 11.5f,
        targetY = 12f,
        width = 3.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        vanishAfterSettle = true,
        speed = 9f,
        message = "CRUMBLED!",
      ),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 18.5f,
        y = 8f,
        movesDoorToX = 3f,
        movesDoorToY = 3f,
        revealsPopup = "TAKE THE ROOF HOME!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 16.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 19.2f, baseY = 8f),
  )

  private fun level23(v: Int): LevelDefinition = chamberLevel(
    id = 23,
    title = "GRAVITY LIAR",
    subtitle = "Lead boots on the left, moon feathers on the right.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(11, 5, 8),
      buildPlatformRow(12, 19, 4),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 9.5f, twist = EnvTwist.HIGH_GRAVITY, bannerText = "LEAD BOOTS!"),
      EnvZone(id = 2, xMin = 9.5f, xMax = 21f, twist = EnvTwist.LOW_GRAVITY, bannerText = "MOON AIR!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 9.6f else 9.8f, y = 8f),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f),
  )

  private fun level24(v: Int): LevelDefinition = chamberLevel(
    id = 24,
    title = "FRICTIONLESS PANIC",
    subtitle = "Whole room is ice. Brake dead still inside the doorway.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "SLIPPERY FLOOR!"),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 9f, y = 8f),
      StaticSpike(x = if (v == 2) 14.5f else 15f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL, waitRequiredSec = 0.7f),
  )

  private fun level25(v: Int): LevelDefinition = chamberLevel(
    id = 25,
    title = "GHOST STONE TOWER",
    subtitle = "A sealed stone wall... except right through the middle.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(11, 1, 4, topAtStart = false),
      tileCol(11, 7, 8),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 11f, y = 5f, width = 1, height = 2),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 7.5f else 8f, y = 8f),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 15f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level26(v: Int): LevelDefinition = chamberLevel(
    id = 26,
    title = "CEILING TEETH",
    subtitle = "Ride the lift just high enough, then bail before the teeth.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(15, 20, 9),
      tileRect(7, 12, 1, 1),
      buildPlatformRow(11, 14, 5),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 8f, y = 2f, inverted = true),
      StaticSpike(x = if (v == 2) 10.5f else 11f, y = 2f, inverted = true),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 7.5f,
        startY = 8f,
        targetX = 7.5f,
        targetY = 3.2f,
        width = 2.5f,
        behavior = ReactiveBehavior.ELEVATOR_TEASE,
        speed = 5.5f,
        message = "GOING UP FAST!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level27(v: Int): LevelDefinition = chamberLevel(
    id = 27,
    title = "FLOOR SWALLOW",
    subtitle = "Every step forward deletes the ledge behind you.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(16, 20, 9),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 5f,
        startY = 9f,
        targetX = 5f,
        targetY = 12f,
        width = 2.5f,
        height = 3f,
        triggerXMin = 4.5f,
        triggerXMax = 9.0f,
        triggerAfterPassX = 7.6f,
        returnAfterDelay = 1.2f,
        message = "YOINK!",
      ),
      SlidingFloorTrap(
        id = 2,
        startX = 9f,
        startY = 9f,
        targetX = 9f,
        targetY = 12f,
        width = 2.5f,
        height = 3f,
        triggerXMin = 8.5f,
        triggerXMax = 13.0f,
        triggerAfterPassX = 11.6f,
        returnAfterDelay = 1.2f,
      ),
      SlidingFloorTrap(
        id = 3,
        startX = if (v == 1) 12.8f else 13f,
        startY = 9f,
        targetX = if (v == 1) 12.8f else 13f,
        targetY = 12f,
        width = 2.5f,
        height = 3f,
        triggerXMin = 12.5f,
        triggerXMax = 17.0f,
        triggerAfterPassX = 15.6f,
        returnAfterDelay = 1.2f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level28(v: Int): LevelDefinition = chamberLevel(
    id = 28,
    title = "TWO-FACED ROOM",
    subtitle = "No switch in sight. Knock on the gate, then walk home.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "KNOCK",
        xMin = if (v == 2) 13.2f else 13.5f,
        xMax = 15.8f,
        popupText = "NOTHING HAPPENED?",
      ),
      RouteDecisionZone(
        id = 2,
        label = "RETURN",
        xMin = 3.5f,
        xMax = 6.0f,
        requiresRouteId = 1,
        opensGateIds = listOf(1),
        triggersEnvTwist = EnvTwist.REVERSE_CONTROLS,
        twistDuration = 3.6f,
        popupText = "GATE OPEN + FLIPPED!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level29(v: Int): LevelDefinition = chamberLevel(
    id = 29,
    title = "SHY ESCAPE",
    subtitle = "Don't jump too early — scare the shy ledges into bridging the gap.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(15, 20, 9),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 6f,
        startY = 7.5f,
        targetX = 8f,
        targetY = 7.5f,
        width = 2.5f,
        behavior = ReactiveBehavior.SHY_SLIDE,
        triggerRadius = 3.0f,
        speed = 7.0f,
        message = "TOO CLOSE!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 13f,
        startY = 7.5f,
        targetX = 11.5f,
        targetY = 7.5f,
        width = 2.5f,
        behavior = ReactiveBehavior.SHY_SLIDE,
        triggerRadius = 3.0f,
        speed = 7.0f,
        message = "WAIT UP!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 16.5f else 16f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level30(v: Int): LevelDefinition = chamberLevel(
    id = 30,
    title = "WORLD THAT LIES",
    subtitle = "World 3 Exam: Ghost wall into falling bridge into crumbling ice.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      tileCol(6, 1, 6, topAtStart = false),
      buildGroundRange(16, 20, 8),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "GLACIER ROOM!"),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 6f, y = 7f, width = 1, height = 2),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = if (v == 2) 8.2f else 8.5f,
        startY = 8.5f,
        targetX = if (v == 2) 8.2f else 8.5f,
        targetY = 8.5f,
        width = 3.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 7f,
        triggerXMax = 12.5f,
        triggerYMin = 4f,
        message = "ICE CLOUD!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 13f,
        startY = 7f,
        targetX = 13f,
        targetY = 12f,
        width = 2.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        vanishAfterSettle = true,
        speed = 9f,
        message = "ONE-WAY!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 7f),
  )
}
