package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * World 6: MULTI-STAGE TRAPS (Levels 51–60)
 * Layered, chained trap sequences where dodging one surprise sets off the next.
 */
object CampaignWorld06 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    51 -> level51(variant)
    52 -> level52(variant)
    53 -> level53(variant)
    54 -> level54(variant)
    55 -> level55(variant)
    56 -> level56(variant)
    57 -> level57(variant)
    58 -> level58(variant)
    59 -> level59(variant)
    60 -> level60(variant)
    else -> error("CampaignWorld06 does not contain level $id")
  }

  private fun level51(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 51,
    title = "CHAIN DROP",
    subtitle = "ONE TRIGGERS ANOTHER",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(8, 13, 9) +
      buildGroundRange(16, 20, 9),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 5f, startY = 9f, targetX = 5f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 4.4f, triggerXMax = 7.6f, speed = 10.5f, vanishWhenDone = true),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 10.0f, y = 8f, triggerXMin = 9.0f, triggerXMax = 11.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.25f),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 14.5f, startY = 1f, targetX = 14.5f, targetY = 8f, triggerXMin = 12.8f, triggerXMax = 16.0f, speed = 12f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level52(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 52,
    title = "SWITCH TRAP",
    subtitle = "HELP AND HAZARD",
    tiles = buildGroundRange(1, 10, 9) +
      buildGroundRange(14, 20, 9) +
      buildPlatformRow(4, 9, 6),
    switches = listOf(
      SwitchPlate(id = 1, x = 6.0f, y = 5.0f, targetGateId = 1, triggersFallingId = 1, revealsPopup = "CHAINED!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.5f, y = 7f, heightTiles = 2)),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 11.5f, startY = 1f, width = 2f, height = 1f, triggerXMin = 10f, triggerXMax = 13f, triggerYMax = 9.5f, groundStopY = 9f, triggeredByExternal = true, safeAfterLand = true),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 8f, targetX = 10f, targetY = 8f, triggerXMin = 13f, triggerXMax = 16.5f, triggeredBySwitchId = 1, speed = 9.2f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 9f, requiredSwitchId = 1),
  )

  private fun level53(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 53,
    title = "TRIPLE BEAT",
    subtitle = "DROP, SPLIT, RETURN",
    tiles = buildGroundRange(1, 3, 9) +
      buildGroundRange(7, 8, 9) +
      buildGroundRange(13, 14, 9) +
      buildGroundRange(18, 20, 9),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 4f, startY = 9f, targetX = 4f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 3.2f, triggerXMax = 6.8f, speed = 10.5f, vanishWhenDone = true),
      SlidingFloorTrap(id = 2, startX = 9f, startY = 9f, targetX = 6.8f, targetY = 9f, width = 2f, height = 3f, triggerXMin = 8.4f, triggerXMax = 12.2f, speed = 9.5f),
      SlidingFloorTrap(id = 3, startX = 11f, startY = 9f, targetX = 13.2f, targetY = 9f, width = 2f, height = 3f, triggerXMin = 8.4f, triggerXMax = 12.2f, speed = 9.5f),
      SlidingFloorTrap(id = 4, startX = 15f, startY = 9f, targetX = 15f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 14.2f, triggerXMax = 17.8f, speed = 10f, returnAfterDelay = 0.9f),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 9f),
  )

  private fun level54(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 54,
    title = "FALSE RELIEF",
    subtitle = "NOT OVER YET",
    tiles = buildGroundRange(1, 9, 9) +
      buildGroundRange(12, 16, 9) +
      buildGroundRange(18, 20, 9) +
      tileCol(14, 1, 6),
    ghostWalls = listOf(GhostWall(id = 1, x = 14f, y = 7f, width = 1, height = 2)),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 12.6f, baseY = 9f, trollKind = CheckpointTroll.NORMAL)),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 6.0f, startY = 1f, width = 1.5f, height = 1f, triggerXMin = 4.8f, triggerXMax = 7.4f, triggerYMax = 9.5f, groundStopY = 8f, safeAfterLand = true),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 16f, startY = 9f, targetX = 16f, targetY = 12.2f, width = 2f, height = 3f, triggerXMin = 15.2f, triggerXMax = 17.8f, speed = 10.5f, vanishWhenDone = true, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "POST_RELIEF", xMin = 13.0f, xMax = 15.8f, yMin = 6.5f, yMax = 9.5f, onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(1)),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 9f),
  )

  private fun level55(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 55,
    title = "CASCADE PIT",
    subtitle = "DON'T STOP MIDWAY",
    tiles = buildGroundRange(1, 3, 9) +
      buildGroundRange(17, 20, 9) +
      buildPlatformRow(9, 13, 5),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 4.5f, y = 8f, width = 2f, vanishDelay = 0.42f, respawnDelay = 2.0f),
      DisappearingPlatform(id = 2, x = 13.8f, y = 7.5f, width = 2f, vanishDelay = 0.38f, respawnDelay = 2.0f),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 8f, startY = 9f, targetX = 8f, targetY = 12.0f, width = 4f, height = 3f, triggerXMin = 7.4f, triggerXMax = 11.8f, speed = 10f, returnAfterDelay = 0.9f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 10.5f, y = 4f, triggerXMin = 9.5f, triggerXMax = 11.8f, triggerYMin = 1.5f, triggerYMax = 5.5f, activationDelay = 0.22f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 9f),
  )

  private fun level56(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 56,
    title = "DECOY CHAIN",
    subtitle = "PRESS THE RUNNER",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(5, 11, 6) +
      buildPlatformRow(13, 19, 5),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7.5f, baseY = 6f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 3.0f, triggersSwitchId = 1),
      DecoyDoor(id = 2, baseX = 16.0f, baseY = 9f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 10.2f, y = 5.0f, targetGateId = 1, revealsHiddenDoor = false, revealsPopup = "GATE!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 15.0f, y = 3f, heightTiles = 2)),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 13.0f, y = 8f, triggerXMin = 12.0f, triggerXMax = 14.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    door = FinishDoor(baseX = 17.8f, baseY = 5f, requiredSwitchId = 1, hiddenUntilDecoyId = 2),
  )

  private fun level57(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 57,
    title = "SPIKE RELAY",
    subtitle = "DODGE BOTH AXES",
    tiles = buildGroundRange(1, 6, 9) +
      buildGroundRange(14, 20, 9),
    reactive = listOf(
      ReactivePlatform(id = 1, startX = 8f, startY = 8f, targetX = 10.2f, targetY = 8f, width = 3f, behavior = ReactiveBehavior.SHY_SLIDE, triggerRadius = 2.8f, speed = 6.5f, message = "SLIDE!"),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 7f, targetX = 4.0f, targetY = 7f, triggerXMin = 5.0f, triggerXMax = 13.0f, speed = 10.5f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 10f, y = 1f, inverted = true, triggerXMin = 9f, triggerXMax = 11.5f, triggerYMin = 1f, triggerYMax = 8.5f, activationDelay = 0.2f),
      HiddenSpikeTrap(id = 2, x = 16f, y = 8f, triggerXMin = 15f, triggerXMax = 17.2f, triggerYMin = 6.5f, triggerYMax = 9.5f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 9f),
  )

  private fun level58(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 58,
    title = "BRIDGE BREAKER",
    subtitle = "PICK YOUR FOOTING",
    tiles = buildGroundRange(1, 3, 9) +
      buildGroundRange(18, 20, 9),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 4.5f, y = 8.5f, width = 2f, vanishDelay = 0.36f, respawnDelay = 1.9f),
      DisappearingPlatform(id = 2, x = 7.6f, y = 7.5f, width = 2f, vanishDelay = 0.36f, respawnDelay = 1.9f),
    ),
    fakeSafe = listOf(FakeSafePlatform(id = 1, x = 11.2f, y = 8.2f, width = 2.2f)),
    reactive = listOf(
      ReactivePlatform(id = 1, startX = 11.2f, startY = 5.8f, targetX = 11.2f, targetY = 6.2f, width = 2.4f, behavior = ReactiveBehavior.SCARE_DIP, triggerRadius = 2.2f, speed = 7f, message = "SOLID!"),
      ReactivePlatform(id = 2, startX = 14.5f, startY = 7.6f, targetX = 14.5f, targetY = 8.0f, width = 2.2f, behavior = ReactiveBehavior.SCARE_DIP, triggerRadius = 2.2f, speed = 7f, message = "PHEW!"),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 9f),
  )

  private fun level59(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 59,
    title = "FLIP & CRUSH",
    subtitle = "BACKWARDS UNDER FIRE",
    tiles = buildGroundRange(1, 8, 9) +
      buildGroundRange(12, 20, 9) +
      buildPlatformRow(4, 7, 6),
    envZones = listOf(
      EnvZone(id = 1, xMin = 3.5f, xMax = 16.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "REVERSED!"),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 5.5f, y = 5.0f, targetGateId = 1, triggersFallingId = 1, revealsPopup = "DROP!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.8f, y = 7f, heightTiles = 2)),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 9.5f, startY = 1f, width = 2f, height = 1f, triggerXMin = 8f, triggerXMax = 11f, triggerYMax = 9.5f, groundStopY = 9f, triggeredByExternal = true, safeAfterLand = true),
    ),
    staticSpikes = listOf(StaticSpike(x = 14f, y = 8f)),
    door = FinishDoor(baseX = 18.8f, baseY = 9f, requiredSwitchId = 1),
  )

  private fun level60(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 60,
    title = "STAGE MASTER",
    subtitle = "WORLD 6 FINALE",
    tiles = buildGroundRange(1, 7, 9) +
      buildGroundRange(11, 15, 9) +
      buildGroundRange(17, 20, 9) +
      tileCol(12, 1, 6) +
      buildPlatformRow(4, 8, 6),
    ghostWalls = listOf(GhostWall(id = 1, x = 12f, y = 7f, width = 1, height = 2)),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 11.2f, baseY = 9f, trollKind = CheckpointTroll.NORMAL)),
    switches = listOf(
      SwitchPlate(id = 1, x = 6.0f, y = 5.0f, targetGateId = 1, triggersFallingId = 1, disarmsRusherIds = listOf(1), revealsPopup = "CLEAR!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.8f, y = 7f, heightTiles = 2)),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 8.2f, startY = 1f, width = 2f, height = 1f, triggerXMin = 7f, triggerXMax = 10f, triggerYMax = 9.5f, groundStopY = 9f, triggeredByExternal = true, safeAfterLand = true),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 8f, targetX = 11f, targetY = 8f, triggerXMin = 12.5f, triggerXMax = 16.0f, speed = 11f, armed = true),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 14.5f, baseY = 9f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f, requiredSwitchId = 1, hiddenUntilDecoyId = 1, trollHopOffsetX = -1.6f, trollHopOffsetY = 0f),
  )
}
