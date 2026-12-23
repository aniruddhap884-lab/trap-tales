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
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * World 8: EXTREME DIFFICULTY (Levels 71–80)
 * Precision timing, dual-axis rushes, physics gauntlets, and unforgiving troll chains.
 */
object CampaignWorld08 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    71 -> level71(variant)
    72 -> level72(variant)
    73 -> level73(variant)
    74 -> level74(variant)
    75 -> level75(variant)
    76 -> level76(variant)
    77 -> level77(variant)
    78 -> level78(variant)
    79 -> level79(variant)
    80 -> level80(variant)
    else -> error("CampaignWorld08 does not contain level $id")
  }

  private fun level71(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 71,
    title = "RAZOR BRIDGE",
    subtitle = "NO PAUSING HERE",
    tiles = buildGroundRange(1, 3, 9) +
      buildGroundRange(17, 20, 9),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 4.6f, y = 8.2f, width = 1.6f, vanishDelay = 0.28f, respawnDelay = 1.8f),
      DisappearingPlatform(id = 2, x = 8.0f, y = 7.4f, width = 1.6f, vanishDelay = 0.26f, respawnDelay = 1.8f),
      DisappearingPlatform(id = 3, x = 11.4f, y = 6.6f, width = 1.6f, vanishDelay = 0.28f, respawnDelay = 1.8f),
      DisappearingPlatform(id = 4, x = 14.5f, y = 7.6f, width = 1.6f, vanishDelay = 0.26f, respawnDelay = 1.8f),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 5.8f, targetX = 3.5f, targetY = 5.8f, triggerXMin = 5.5f, triggerXMax = 14.0f, speed = 11.8f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 17.8f, y = 8f, triggerXMin = 16.8f, triggerXMax = 18.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.2f),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 9f),
  )

  private fun level72(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 72,
    title = "DUAL RUSH",
    subtitle = "ABOVE AND AHEAD",
    tiles = buildGroundRange(1, 6, 9) +
      buildGroundRange(14, 20, 9),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 7f, startY = 9f, targetX = 4.5f, targetY = 9f, width = 3f, height = 3f, triggerXMin = 7.2f, triggerXMax = 12.6f, speed = 10.5f),
      SlidingFloorTrap(id = 2, startX = 10f, startY = 9f, targetX = 12.5f, targetY = 9f, width = 3f, height = 3f, triggerXMin = 7.2f, triggerXMax = 12.6f, speed = 10.5f),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 10.0f, startY = 1f, targetX = 10.0f, targetY = 8f, triggerXMin = 8.4f, triggerXMax = 11.8f, speed = 12.5f),
      RushingHazard(id = 2, startX = 19.5f, startY = 8f, targetX = 12.0f, targetY = 8f, triggerXMin = 13.0f, triggerXMax = 17.2f, speed = 12.2f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level73(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 73,
    title = "BLIND DROP",
    subtitle = "RIDE THE SMALL LIFT",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(17, 20, 9) +
      buildGroundRange(5, 16, 10),
    staticSpikes = (5..16).map { StaticSpike(x = it.toFloat(), y = 9f) },
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6.5f, y = 6.2f, width = 2f),
      FakeSafePlatform(id = 2, x = 12.5f, y = 6.2f, width = 2f),
    ),
    moving = listOf(
      MovingPlatform(id = 1, startX = 5.5f, startY = 7.6f, endX = 14.5f, endY = 7.6f, width = 1.9f, speed = 3.6f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level74(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 74,
    title = "FLIPPED GAUNTLET",
    subtitle = "MASTER REVERSE",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(11, 14, 9) +
      buildGroundRange(17, 20, 9),
    envZones = listOf(
      EnvZone(id = 1, xMin = 2.0f, xMax = 19.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "MIRRORED!"),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 5.5f, y = 8.4f, width = 2f, vanishDelay = 0.32f, respawnDelay = 1.9f),
      DisappearingPlatform(id = 2, x = 8.5f, y = 7.8f, width = 1.8f, vanishDelay = 0.30f, respawnDelay = 1.9f),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 14f, startY = 9f, targetX = 14f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 13.2f, triggerXMax = 16.8f, speed = 11f, vanishWhenDone = true),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 12.5f, y = 8f, triggerXMin = 11.5f, triggerXMax = 13.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.22f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level75(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 75,
    title = "ICE GAUNTLET",
    subtitle = "FULL DRIFT TIMING",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(8, 10, 9) +
      buildGroundRange(14, 20, 9),
    envZones = listOf(
      EnvZone(id = 1, xMin = 2.5f, xMax = 19.5f, twist = EnvTwist.LOW_FRICTION, bannerText = "BLACK ICE!"),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 5f, startY = 9f, targetX = 5f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 4.2f, triggerXMax = 7.6f, speed = 10.5f, returnAfterDelay = 0.85f),
      SlidingFloorTrap(id = 2, startX = 11f, startY = 9f, targetX = 11f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 10.2f, triggerXMax = 13.6f, speed = 10.5f, returnAfterDelay = 0.85f),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 8f, targetX = 13f, targetY = 8f, triggerXMin = 14.0f, triggerXMax = 17.5f, speed = 12f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level76(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 76,
    title = "CEILING TEETH",
    subtitle = "TINY HOPS ONLY",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(16, 20, 9) +
      buildGroundRange(5, 15, 10),
    envZones = listOf(
      EnvZone(id = 1, xMin = 2.5f, xMax = 18.5f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT HAZARD"),
    ),
    staticSpikes = (5..15 step 2).flatMap { listOf(StaticSpike(x = it.toFloat(), y = 9f), StaticSpike(x = it.toFloat(), y = 1f, inverted = true)) },
    reactive = listOf(
      ReactivePlatform(id = 1, startX = 8.5f, startY = 6.2f, targetX = 11.2f, targetY = 6.2f, width = 2.6f, behavior = ReactiveBehavior.SHY_SLIDE, triggerRadius = 2.8f, speed = 7.5f, message = "WHOA!"),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 9f),
  )

  private fun level77(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 77,
    title = "TRAP SYMPHONY",
    subtitle = "CHAIN EVERYTHING",
    tiles = buildGroundRange(1, 8, 9) +
      buildGroundRange(12, 20, 9) +
      buildPlatformRow(4, 9, 5),
    switches = listOf(
      SwitchPlate(id = 1, x = 5.5f, y = 4.0f, targetGateId = 1, triggersFallingId = 1, revealsPopup = "PLAY!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.5f, y = 7f, heightTiles = 2)),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 9.0f, startY = 1f, width = 2f, height = 1f, triggerXMin = 8f, triggerXMax = 11f, triggerYMax = 9.5f, groundStopY = 9f, triggeredByExternal = true, safeAfterLand = true),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 8f, targetX = 11f, targetY = 8f, triggerXMin = 12.2f, triggerXMax = 15.8f, triggeredBySwitchId = 1, speed = 10.2f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 13.5f, y = 8f, triggerXMin = 12.5f, triggerXMax = 14.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.24f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f, requiredSwitchId = 1),
  )

  private fun level78(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 78,
    title = "FALSE SANCTUARY",
    subtitle = "SAFE? NEVER.",
    tiles = buildGroundRange(1, 20, 9) +
      tileCol(14, 1, 6),
    ghostWalls = listOf(GhostWall(id = 1, x = 14f, y = 7f, width = 1, height = 2)),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 9.0f, baseY = 9f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 2.4f)),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 12f, startY = 9f, targetX = 12f, targetY = 12.2f, width = 2f, height = 3f, triggerXMin = 11.2f, triggerXMax = 13.8f, speed = 11f, vanishWhenDone = true, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "SANCTUARY_TRAP", xMin = 10.8f, xMax = 13.0f, yMin = 6.5f, yMax = 9.5f, onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(1)),
    ),
    decoyDoors = listOf(DecoyDoor(id = 1, baseX = 18.5f, baseY = 9f, behavior = DecoyDoorBehavior.POOF_FAKE)),
    switches = listOf(SwitchPlate(id = 1, x = 15.8f, y = 8.0f, targetGateId = 1, hidden = true, revealsPopup = "KEY!")),
    gates = listOf(GateBarrier(id = 1, x = 4.5f, y = 7f, heightTiles = 2)),
    door = FinishDoor(baseX = 2.5f, baseY = 9f, requiredSwitchId = 1, hiddenUntilDecoyId = 1),
  )

  private fun level79(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 79,
    title = "SPLIT SECOND",
    subtitle = "CHASE THE EXIT",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(9, 15, 9) +
      buildGroundRange(17, 20, 9) +
      buildPlatformRow(11, 19, 5),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 6.0f, y = 8.5f, width = 2f, vanishDelay = 0.28f, respawnDelay = 1.7f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 10.2f, y = 8f, triggerXMin = 9.2f, triggerXMax = 11.4f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.18f),
      HiddenSpikeTrap(id = 2, x = 14.2f, y = 4f, triggerXMin = 13.2f, triggerXMax = 15.5f, triggerYMin = 1.5f, triggerYMax = 5.5f, activationDelay = 0.2f),
    ),
    springs = listOf(SpringPad(id = 1, x = 15.0f, y = 8.0f, bounceSpeed = -19.5f)),
    door = FinishDoor(baseX = 18.6f, baseY = 9f, trollHopOffsetX = -3.0f, trollHopOffsetY = 0f, secondHopOffsetX = 3.0f, secondHopOffsetY = -4.0f),
  )

  private fun level80(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 80,
    title = "EXTREME CITADEL",
    subtitle = "WORLD 8 FINALE",
    tiles = buildGroundRange(1, 8, 9) +
      buildGroundRange(12, 20, 9) +
      buildPlatformRow(4, 15, 5) +
      tileCol(14, 1, 2),
    ghostWalls = listOf(GhostWall(id = 1, x = 14f, y = 3f, width = 1, height = 2)),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 12.6f, baseY = 9f, trollKind = CheckpointTroll.NORMAL)),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 9f, startY = 9f, targetX = 9f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 8.2f, triggerXMax = 11.8f, speed = 10.5f, returnAfterDelay = 0.9f),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 6.2f, y = 4.0f, targetGateId = 1, disarmsRusherIds = listOf(1), revealsPopup = "SEAL 1!"),
      SwitchPlate(id = 2, x = 16.0f, y = 4.0f, targetGateId = 2, revealsPopup = "SEAL 2!"),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15.5f, y = 7f, heightTiles = 2),
      GateBarrier(id = 2, x = 17.5f, y = 7f, heightTiles = 2),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 8f, targetX = 12f, targetY = 8f, triggerXMin = 13.0f, triggerXMax = 15.5f, speed = 11.5f, armed = true),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 14.2f, y = 8f, triggerXMin = 13.2f, triggerXMax = 15.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.22f),
    ),
    springs = listOf(SpringPad(id = 1, x = 13.5f, y = 8.0f, bounceSpeed = -19.5f)),
    door = FinishDoor(baseX = 19.0f, baseY = 9f, requiredSwitchId = 2, trollHopOffsetX = -1.2f, secondHopOffsetX = 1.2f, secondHopOffsetY = 0f),
  )
}
