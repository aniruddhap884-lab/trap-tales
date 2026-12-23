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
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 8 — REALITY BREAK (Levels 71–80)
 * Gravity inversions, reverse brains, phantom stairs, and teleporting exits.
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
    title = "MOON ROOF",
    subtitle = "Heavy boots, feather air, backward brain.",
    tiles = dedupeTiles(
      buildGroundRange(1, 8, 9),
      buildGroundRange(11, 20, 9),
      buildPlatformRow(13, 19, 4),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 8.5f, twist = EnvTwist.HIGH_GRAVITY, bannerText = "LEAD BOOTS!"),
      EnvZone(id = 2, xMin = 9f, xMax = 15f, twist = EnvTwist.LOW_GRAVITY, bannerText = "ZERO-G!"),
      EnvZone(id = 3, xMin = 15.2f, xMax = 21f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "BRAIN FLIP!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 7f, y = 8f),
      SpringPad(id = 2, x = if (v == 1) 12f else 12.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f),
  )

  private fun level72(v: Int): LevelDefinition = chamberLevel(
    id = 72,
    title = "HYPER LEAP",
    subtitle = "Press for turbo speed... try not to overshoot into space.",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(12, 20, 9),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 5.5f,
        y = 8f,
        triggersEnvTwist = EnvTwist.SUPER_SPEED,
        twistDuration = 4.2f,
        revealsPopup = "TURBO ON!",
      ),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 8f,
        startY = 9f,
        targetX = 8f,
        targetY = 12f,
        width = 3f,
        height = 3f,
        triggerXMin = 7.5f,
        triggerXMax = 11.5f,
        triggerAfterPassX = 11.5f,
        returnAfterDelay = 1.1f,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 15f else 14.5f, y = 8f, triggerOnFall = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL),
  )

  private fun level73(v: Int): LevelDefinition = chamberLevel(
    id = 73,
    title = "QUANTUM STAIRS",
    subtitle = "The stairs exist only when you fall where they should be.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildPlatformRow(16, 20, 3),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7.0f, y = 9f, width = 3f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 7f,
        startY = 7.5f,
        targetX = 7f,
        targetY = 7.5f,
        width = 2.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 6f,
        triggerXMax = 10f,
        triggerYMin = 4.5f,
        message = "STEP 1!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 10f,
        startY = 5.5f,
        targetX = 10f,
        targetY = 5.5f,
        width = 2.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 9f,
        triggerXMax = 13f,
        triggerYMin = 2.5f,
        message = "STEP 2!",
      ),
      ReactivePlatform(
        id = 3,
        startX = 13f,
        startY = 4.0f,
        targetX = 13f,
        targetY = 4.0f,
        width = 2.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 12f,
        triggerXMax = 16f,
        triggerYMin = 1.5f,
        message = "STEP 3!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 17f else 16.5f, y = 2f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 2f),
  )

  private fun level74(v: Int): LevelDefinition = chamberLevel(
    id = 74,
    title = "ROOM REWIRE",
    subtitle = "The upper path rebuilds the lower room.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(6, 13, 5),
      buildPlatformRow(16, 20, 4),
      tileCol(15, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 4.5f, y = 8f),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "REWIRE",
        xMin = 7f,
        xMax = 12f,
        yMin = 2f,
        yMax = 6f,
        opensGateIds = listOf(1),
        solidifiesReactiveIds = listOf(1),
        movesDoorToX = 18.5f,
        movesDoorToY = 3f,
        popupText = "ROOM REWIRED!",
      ),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 13.5f,
        startY = 4.5f,
        targetX = 13.5f,
        targetY = 4.5f,
        width = 2f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 10f else 11f, y = 8f, activationDelay = 0.25f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level75(v: Int): LevelDefinition = chamberLevel(
    id = 75,
    title = "BACKWARDS DAY",
    subtitle = "Left is right. Right is left. Up is... still up.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(5, 11, 5),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "LEFT = RIGHT!"),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7.5f, baseY = 4f, behavior = DecoyDoorBehavior.SWAP_WITH_REAL),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 14f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 4f else 12f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level76(v: Int): LevelDefinition = chamberLevel(
    id = 76,
    title = "WARP CHECKPOINT",
    subtitle = "Why is the exit behind a locked door at spawn?",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(4, 1, 6, topAtStart = false),
    ),
    spawnX = 5.6f,
    spawnY = 8.05f,
    gates = listOf(
      GateBarrier(id = 1, x = 4f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 15.5f, y = 8f, targetGateId = 1, revealsPopup = "NOW WARP BACK!"),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 18.5f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 10f else 11f, y = 8f, triggerOnJump = true),
    ),
    door = FinishDoor(baseX = 2.0f, baseY = 8f),
  )

  private fun level77(v: Int): LevelDefinition = chamberLevel(
    id = 77,
    title = "CEILING TEETH",
    subtitle = "Low gravity feels great until you kiss the roof.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 18, 2),
      buildPlatformRow(11, 15, 6),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_GRAVITY, bannerText = "WATCH YOUR HEAD!"),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 6f, y = 3f, inverted = true),
      StaticSpike(x = 10f, y = 3f, inverted = true),
      StaticSpike(x = if (v == 1) 14f else 15f, y = 3f, inverted = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_ABOVE),
  )

  private fun level78(v: Int): LevelDefinition = chamberLevel(
    id = 78,
    title = "ICE WARP",
    subtitle = "Zero friction plus super speed equals panic.",
    tiles = dedupeTiles(
      buildGroundRange(1, 8, 9),
      buildGroundRange(14, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "FRICTION DELETED!"),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 6.5f,
        y = 8f,
        triggersEnvTwist = EnvTwist.SUPER_SPEED,
        twistDuration = 3.5f,
        revealsPopup = "HYPER ICE!",
      ),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 9.5f, y = 8f, width = 3f, startSolid = true),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 15.5f else 16f, y = 8f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f, approachRule = DoorApproachRule.AFTER_FAKE_LOCK),
  )

  private fun level79(v: Int): LevelDefinition = chamberLevel(
    id = 79,
    title = "SPLIT REALITY",
    subtitle = "High road opens the way. Low road awakens chaos.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(6, 14, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 4.5f, y = 8f),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "CHAOS_LOW",
        xMin = 7f,
        xMax = 13f,
        yMin = 7f,
        yMax = 10f,
        mutuallyExclusiveGroup = 1,
        armsRusherIds = listOf(1),
        triggersEnvTwist = EnvTwist.REVERSE_CONTROLS,
        twistDuration = 3.0f,
        popupText = "WRONG TIMELINE!",
      ),
      RouteDecisionZone(
        id = 2,
        label = "TRUE_HIGH",
        xMin = 7f,
        xMax = 13f,
        yMin = 2f,
        yMax = 6f,
        mutuallyExclusiveGroup = 1,
        opensGateIds = listOf(1),
        popupText = "TIMELINE FIXED!",
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = if (v == 1) 14.5f else 15f,
        startY = 8f,
        targetX = 4f,
        targetY = 8f,
        triggerXMin = 7f,
        triggerXMax = 13f,
        armed = false,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level80(v: Int): LevelDefinition = chamberLevel(
    id = 80,
    title = "REALITY BREAK FINALE",
    subtitle = "Every law of physics has resigned.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(14, 20, 9),
      buildPlatformRow(2, 7, 4),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 7.5f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT!"),
      EnvZone(id = 2, xMin = 7.5f, xMax = 14.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "REVERSE!"),
      EnvZone(id = 3, xMin = 14.5f, xMax = 21f, twist = EnvTwist.SUPER_SPEED, bannerText = "WARP SPEED!"),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 7f, y = 7.5f, width = 2.5f, startSolid = true),
      JumpTogglePlatform(id = 2, x = 10.5f, y = 6.5f, width = 2.5f, startSolid = false),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = 16f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        movesDoorToX = 4f,
        movesDoorToY = 3f,
      ),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8f,
        startY = 4f,
        targetX = 8f,
        targetY = 4f,
        width = 3f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 7f,
        triggerXMax = 12f,
        triggerYMin = 1.5f,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 14.2f else 14.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )
}
