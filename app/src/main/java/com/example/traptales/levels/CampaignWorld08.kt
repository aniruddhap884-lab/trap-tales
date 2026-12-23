package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.JumpTogglePlatform
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 8 — REALITY-BENDING ROOMS (Levels 71–80)
 * Chambers that warp physics across zones, rewrite control rules mid-flight,
 * and reconstruct geometry behind you.
 */
object CampaignWorld08 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    71 -> level71(replayVariant)
    72 -> level72(replayVariant)
    73 -> level73(replayVariant)
    74 -> level74(replayVariant)
    75 -> level75(replayVariant)
    76 -> level76(replayVariant)
    77 -> level77(replayVariant)
    78 -> level78(replayVariant)
    79 -> level79(replayVariant)
    else -> level80(replayVariant)
  }

  private fun level71(v: Int): LevelDefinition = chamberLevel(
    id = 71,
    title = "THREE REALMS",
    subtitle = "Heavy boots, moon bounce, and inverted controls inside one room.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(14, 19, 4),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 8.5f, twist = EnvTwist.HIGH_GRAVITY, bannerText = "REALM I: HEAVY"),
      EnvZone(id = 2, xMin = 8.5f, xMax = 14.5f, twist = EnvTwist.LOW_GRAVITY, bannerText = "REALM II: MOON"),
      EnvZone(id = 3, xMin = 14.5f, xMax = 21f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "REALM III: FLIPPED"),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 1) 10.5f else 11f,
        y = 8f,
        triggersEnvTwist = EnvTwist.SUPER_SPEED,
        twistDuration = 3.2f,
        revealsPopup = "HYPER SHIFT!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 13f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 3f),
  )

  private fun level72(v: Int): LevelDefinition = chamberLevel(
    id = 72,
    title = "STAIRS OF NOTHING",
    subtitle = "The floor collapses. Climb empty air to the ceiling exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildPlatformRow(15, 20, 3),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6f, y = 9f, width = 4f),
      FakeSafePlatform(id = 2, x = 11f, y = 9f, width = 4f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 6.2f,
        startY = 7.2f,
        targetX = 6.2f,
        targetY = 7.2f,
        width = 2.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        message = "STEP 1!",
      ),
      ReactivePlatform(
        id = 2,
        startX = if (v == 2) 9.0f else 9.2f,
        startY = 5.5f,
        targetX = if (v == 2) 9.0f else 9.2f,
        targetY = 5.5f,
        width = 2.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        message = "STEP 2!",
      ),
      ReactivePlatform(
        id = 3,
        startX = 12.2f,
        startY = 4.0f,
        targetX = 12.2f,
        targetY = 4.0f,
        width = 2.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        message = "STEP 3!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 2f),
  )

  private fun level73(v: Int): LevelDefinition = chamberLevel(
    id = 73,
    title = "SPAWN PRISON",
    subtitle = "The exit is behind your cell door. Use the liar flag as a shortcut.",
    spawnX = 6.0f,
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(4, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 4f, y = 7f, heightTiles = 2, open = false),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 10.5f else 11f, y = 8f, triggerOnJump = true),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 15f, y = 8f, targetGateId = 1, revealsPopup = "CELL OPENED!"),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 18.5f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
    ),
    door = FinishDoor(baseX = 2f, baseY = 8f),
  )

  private fun level74(v: Int): LevelDefinition = chamberLevel(
    id = 74,
    title = "KISS THE CEILING",
    subtitle = "Moon gravity sends you headfirst into ceiling teeth unless you feather jumps.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileRect(4, 18, 1, 1),
      buildPlatformRow(12, 15, 5),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_GRAVITY, bannerText = "CEILING DANGER!"),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 6f, y = 2f, inverted = true),
      StaticSpike(x = if (v == 2) 9.5f else 10f, y = 2f, inverted = true),
      StaticSpike(x = 14f, y = 2f, inverted = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_ABOVE),
  )

  private fun level75(v: Int): LevelDefinition = chamberLevel(
    id = 75,
    title = "BACKWARDS SKATES",
    subtitle = "Slide off the ice onto a forward-launch spring into reverse gravity.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(13, 19, 4),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 10.5f, twist = EnvTwist.LOW_FRICTION, bannerText = "SKATE ZONE!"),
      EnvZone(id = 2, xMin = 10.5f, xMax = 21f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "BRAIN REVERSE!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 9f else 9.5f, y = 8f, bounceSpeed = -20.5f, bounceVx = 10f),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 15f, y = 8f),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f),
  )

  private fun level76(v: Int): LevelDefinition = chamberLevel(
    id = 76,
    title = "MOTION REALITY",
    subtitle = "Keep pacing backwards so the lift stays moving, then jump-flip across.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(15, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 4f, xMax = 14.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "MIRROR CONTROLS!"),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = 5f,
        startY = 8f,
        endX = 10f,
        endY = 8f,
        width = 2.5f,
        speed = 3.5f,
        pausesWhenPlayerStill = true,
      ),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = if (v == 2) 12.0f else 12.2f, y = 7.5f, width = 2.2f, startSolid = false),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level77(v: Int): LevelDefinition = chamberLevel(
    id = 77,
    title = "TIMELINE REWIRE",
    subtitle = "High road rewires reality upstairs. Low road unleashes the guard.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(7, 12, 5),
      buildPlatformRow(16, 20, 4),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 4.8f else 5f, y = 8f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 13.5f,
        startY = 4.5f,
        targetX = 13.5f,
        targetY = 4.5f,
        width = 2.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        message = "BRIDGE REWIRED!",
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = 15.5f,
        startY = 8f,
        targetX = 6f,
        targetY = 8f,
        triggerXMin = 8f,
        triggerXMax = 14f,
        armed = false,
      ),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "HIGH",
        xMin = 7f,
        xMax = 12f,
        yMin = 2f,
        yMax = 5f,
        mutuallyExclusiveGroup = 1,
        opensGateIds = listOf(1),
        solidifiesReactiveIds = listOf(1),
        movesDoorToX = 18.5f,
        movesDoorToY = 3f,
        popupText = "TIMELINE SHIFTED!",
      ),
      RouteDecisionZone(
        id = 2,
        label = "LOW",
        xMin = 7f,
        xMax = 12f,
        yMin = 6f,
        yMax = 10f,
        mutuallyExclusiveGroup = 1,
        armsRusherIds = listOf(1),
        triggersEnvTwist = EnvTwist.REVERSE_CONTROLS,
        twistDuration = 3.2f,
        popupText = "WRONG TIMELINE!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level78(v: Int): LevelDefinition = chamberLevel(
    id = 78,
    title = "QUANTUM BLINK",
    subtitle = "Blink across low-gravity void, swap the doors, then blink home.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(16, 20, 9),
      buildPlatformRow(3, 7, 4),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_GRAVITY, bannerText = "QUANTUM MOON!"),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 5.5f, y = 8f, width = 2.2f, startSolid = true),
      JumpTogglePlatform(id = 2, x = if (v == 2) 8.3f else 8.5f, y = 6.5f, width = 2.2f, startSolid = false),
      JumpTogglePlatform(id = 3, x = 11.5f, y = 5.5f, width = 2.2f, startSolid = true),
      JumpTogglePlatform(id = 4, x = 14f, y = 7.5f, width = 2.2f, startSolid = false),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 5f, baseY = 3f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, swapsWithDecoyOnApproachId = 1),
  )

  private fun level79(v: Int): LevelDefinition = chamberLevel(
    id = 79,
    title = "MEMORY REVERSE",
    subtitle = "Touch the upper-right memory, then ride the dipping sky bridge backwards.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(2, 7, 4),
      buildPlatformRow(13, 19, 5),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 13.5f else 14f, y = 8f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8.5f,
        startY = 4.5f,
        targetX = 8.5f,
        targetY = 4.85f,
        width = 3.5f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "HOLDING!",
      ),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "REACH",
        xMin = 16f,
        xMax = 19.8f,
        yMin = 2f,
        yMax = 5f,
        popupText = "RECALLED!",
      ),
      RouteDecisionZone(
        id = 2,
        label = "FLIP",
        xMin = 13f,
        xMax = 15.5f,
        yMin = 2f,
        yMax = 5f,
        requiresRouteId = 1,
        triggersEnvTwist = EnvTwist.REVERSE_CONTROLS,
        twistDuration = 4.5f,
        movesDoorToX = 3.5f,
        movesDoorToY = 3f,
        popupText = "FLIPPED HOME!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 4f),
  )

  private fun level80(v: Int): LevelDefinition = chamberLevel(
    id = 80,
    title = "REALITY COLLAPSE",
    subtitle = "World 8 Exam: Three physics zones into a sky-bridge airborne finish.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(2, 6, 4),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 6.5f, twist = EnvTwist.LOW_GRAVITY, bannerText = "MOON START"),
      EnvZone(id = 2, xMin = 6.5f, xMax = 14.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "MIRROR VOID"),
      EnvZone(id = 3, xMin = 14.5f, xMax = 21f, twist = EnvTwist.SUPER_SPEED, bannerText = "HYPER LAND"),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 7.5f, y = 7.5f, width = 2.2f, startSolid = true),
      JumpTogglePlatform(id = 2, x = if (v == 2) 10.8f else 11f, y = 6.5f, width = 2.2f, startSolid = false),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = 16.5f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        movesDoorToX = 3.5f,
        movesDoorToY = 3f,
      ),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8.5f,
        startY = 4f,
        targetX = 8.5f,
        targetY = 4f,
        width = 4.0f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 7f,
        triggerXMax = 14.5f,
        triggerYMin = 1.5f,
        message = "SKY CATCH!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 15.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WHILE_AIRBORNE),
  )
}
