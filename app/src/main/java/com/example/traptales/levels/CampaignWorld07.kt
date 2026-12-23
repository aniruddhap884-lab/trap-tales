package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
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
 * WORLD 7 — INTERCONNECTED MECHANICS (Levels 61–70)
 * Multi-object cause-and-effect chains linking bushes, switches, lifts, blocks, decoys, and exits.
 */
object CampaignWorld07 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    61 -> level61(replayVariant)
    62 -> level62(replayVariant)
    63 -> level63(replayVariant)
    64 -> level64(replayVariant)
    65 -> level65(replayVariant)
    66 -> level66(replayVariant)
    67 -> level67(replayVariant)
    68 -> level68(replayVariant)
    69 -> level69(replayVariant)
    else -> level70(replayVariant)
  }

  private fun level61(v: Int): LevelDefinition = chamberLevel(
    id = 61,
    title = "BUSH STARTS THE ENGINE",
    subtitle = "Scare the bush -> power the lift -> bounce up -> drop in the chimney.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(15, 18, 5),
    ),
    decor = listOf(
      DecorProp(
        x = if (v == 1) 4.2f else 4f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 1.6f,
        revealsSwitchId = 1,
      ),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 1) 4.2f else 4f, y = 8f, hidden = true, revealsPopup = "ENGINE ON!"),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = 7f,
        startY = 8f,
        endX = 12.5f,
        endY = 8f,
        width = 2.5f,
        speed = 3.4f,
        onlyMovesWhenSwitchId = 1,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 15.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f, approachRule = DoorApproachRule.FROM_ABOVE),
  )

  private fun level62(v: Int): LevelDefinition = chamberLevel(
    id = 62,
    title = "CRUSHER OPENS THE GATE",
    subtitle = "Cross the fallen block, press the switch, jump its angry security.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(7, 9, 10),
      buildGroundRange(10, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 7f, y = 9f),
      StaticSpike(x = 8f, y = 9f),
      StaticSpike(x = 9f, y = 9f),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 7.2f,
        startY = 1f,
        width = 2.0f,
        height = 1.0f,
        triggerXMin = 5.8f,
        triggerXMax = 10f,
        triggerYMax = 10f,
        groundStopY = 8f,
        safeAfterLand = true,
      ),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 12.5f else 12f, y = 8f, targetGateId = 1, revealsPopup = "INCOMING!"),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = 19.75f,
        startY = 8f,
        targetX = 12f,
        targetY = 8f,
        triggerXMin = 10f,
        triggerXMax = 19f,
        triggeredBySwitchId = 1,
        speed = 10.5f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level63(v: Int): LevelDefinition = chamberLevel(
    id = 63,
    title = "BOUNCE WARPS THE EXIT",
    subtitle = "The gate never opens. Bounce the spring to teleport the exit upstairs.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(12, 19, 4),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 7.5f else 7f, y = 8f, movesDoorToX = 17.5f, movesDoorToY = 3f),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 9.2f, y = 5.5f, width = 2.4f, startSolid = false),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level64(v: Int): LevelDefinition = chamberLevel(
    id = 64,
    title = "BUSH LAUNCHES DECOY PROXY",
    subtitle = "Bounce the bush to chase the upper decoy onto the bridge stabilizer.",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(4, 12, 5),
    ),
    decor = listOf(
      DecorProp(x = 4.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE),
    ),
    decoyDoors = listOf(
      DecoyDoor(
        id = 1,
        baseX = if (v == 2) 6.5f else 7f,
        baseY = 4f,
        behavior = DecoyDoorBehavior.RUN_AWAY,
        runOffsetX = 3.5f,
        triggersSwitchId = 1,
      ),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 10.0f else 10.5f, y = 4f, hidden = true, revealsPopup = "BRIDGE SAVED!"),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 8f, y = 9f, width = 7f, disarmedBySwitchId = 1),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level65(v: Int): LevelDefinition = chamberLevel(
    id = 65,
    title = "TURBO TOGGLE BRAKE",
    subtitle = "Speed-hop the blink tile, brake on ice, don't jump near the door.",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(12, 20, 9),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 1) 5f else 5.5f,
        y = 8f,
        triggersEnvTwist = EnvTwist.SUPER_SPEED,
        twistDuration = 3.5f,
        revealsPopup = "FAST + SLIPPERY!",
      ),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 8.5f, y = 8f, width = 2.5f, startSolid = false),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 12f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "BRAKE CAREFULLY!"),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.NO_JUMP_NEARBY),
  )

  private fun level66(v: Int): LevelDefinition = chamberLevel(
    id = 66,
    title = "DOMINO SKYLINE",
    subtitle = "Elevator into shy ledge into fake-flag bounce behind the door.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(12, 20, 9),
      buildPlatformRow(12, 19, 5),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 6f,
        startY = 8f,
        targetX = 6f,
        targetY = 5.5f,
        width = 2.2f,
        behavior = ReactiveBehavior.ELEVATOR_TEASE,
        speed = 5.5f,
      ),
      ReactivePlatform(
        id = 2,
        startX = 8.8f,
        startY = 5.5f,
        targetX = 10.2f,
        targetY = 5.5f,
        width = 2.2f,
        behavior = ReactiveBehavior.SHY_SLIDE,
        speed = 6.5f,
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = if (v == 2) 13f else 13.5f, baseY = 8f, trollKind = CheckpointTroll.FAKE_SPRING),
    ),
    door = FinishDoor(baseX = 17f, baseY = 4f, approachRule = DoorApproachRule.FROM_RIGHT),
  )

  private fun level67(v: Int): LevelDefinition = chamberLevel(
    id = 67,
    title = "THREE-WAY CIRCUIT",
    subtitle = "1 freezes the floor, 2 flips both gates, 3 frees the exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(11, 20, 9),
      tileCol(15, 1, 6, topAtStart = false),
      tileCol(18, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2, open = false),
      GateBarrier(id = 2, x = 18f, y = 7f, heightTiles = 2, open = true),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 4.5f, y = 8f, revealsPopup = "1/3 FROZEN!"),
      SwitchPlate(
        id = 2,
        x = if (v == 1) 12f else 12.5f,
        y = 8f,
        requiresSwitchId = 1,
        togglesGateIds = listOf(1, 2),
        revealsPopup = "2/3 GATE SWAP!",
      ),
      SwitchPlate(
        id = 3,
        x = 16.5f,
        y = 8f,
        requiresSwitchId = 2,
        togglesGateIds = listOf(2),
        unlocksDoor = true,
        revealsPopup = "3/3 OPEN!",
      ),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7f, y = 9f, width = 4f, disarmedBySwitchId = 1),
    ),
    door = FinishDoor(baseX = 19.5f, baseY = 8f, requiredSwitchId = 3),
  )

  private fun level68(v: Int): LevelDefinition = chamberLevel(
    id = 68,
    title = "CLOUD CATCH REWIRE",
    subtitle = "Let the decoy launch you onto an invisible cloud that unlocks the gate.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = if (v == 2) 6.5f else 6f, baseY = 8f, behavior = DecoyDoorBehavior.BOUNCE_UP),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8.5f,
        startY = 4.5f,
        targetX = 8.5f,
        targetY = 4.5f,
        width = 4f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 6.5f,
        triggerXMax = 13f,
        triggerYMin = 2f,
        message = "HIDDEN CLOUD!",
      ),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "CLOUD",
        xMin = 8.5f,
        xMax = 12.5f,
        yMin = 2f,
        yMax = 5.5f,
        opensGateIds = listOf(1),
        popupText = "GATE REWIRED!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level69(v: Int): LevelDefinition = chamberLevel(
    id = 69,
    title = "WEIGHT SHIFT",
    subtitle = "Too heavy to jump the wall. Override gravity with the blue pad.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(12, 6, 8),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.HIGH_GRAVITY, bannerText = "CRUSHING WEIGHT!"),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 1) 8.5f else 9f,
        y = 8f,
        triggersEnvTwist = EnvTwist.LOW_GRAVITY,
        twistDuration = 4.5f,
        revealsPopup = "FEATHER WEIGHT!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level70(v: Int): LevelDefinition = chamberLevel(
    id = 70,
    title = "RUBE GOLDBERG TROLL",
    subtitle = "World 7 Exam: Bush -> lift -> block bridge -> swap -> double-tap exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(10, 12, 10),
      buildGroundRange(13, 20, 9),
      buildPlatformRow(14, 20, 4),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 10f, y = 9f),
      StaticSpike(x = 11f, y = 9f),
      StaticSpike(x = 12f, y = 9f),
    ),
    decor = listOf(
      DecorProp(
        x = if (v == 2) 4.2f else 4f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 1.2f,
        revealsSwitchId = 1,
      ),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 4.2f else 4f, y = 8f, hidden = true, revealsPopup = "CHAIN STARTED!"),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = 6f,
        startY = 8f,
        endX = 8.5f,
        endY = 8f,
        width = 2.2f,
        speed = 3.2f,
        onlyMovesWhenSwitchId = 1,
      ),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 10.5f,
        startY = 1f,
        width = 2.0f,
        height = 1.0f,
        triggerXMin = 8.5f,
        triggerXMax = 13f,
        triggerYMax = 10f,
        groundStopY = 8f,
        safeAfterLand = true,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 14.5f, y = 8f),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 16.5f, baseY = 3f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      swapsWithDecoyOnApproachId = 1,
      approachRule = DoorApproachRule.AFTER_FAKE_LOCK,
    ),
  )
}
