package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * World 7: COMPLEX ROUTES (Levels 61–70)
 * Multi-tier detours, backtrack unlocks, twin gates, and opposing environmental route branches.
 */
object CampaignWorld07 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    61 -> level61(variant)
    62 -> level62(variant)
    63 -> level63(variant)
    64 -> level64(variant)
    65 -> level65(variant)
    66 -> level66(variant)
    67 -> level67(variant)
    68 -> level68(variant)
    69 -> level69(variant)
    70 -> level70(variant)
    else -> error("CampaignWorld07 does not contain level $id")
  }

  private fun level61(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 61,
    title = "UPPER DETOUR",
    subtitle = "TAKE THE HIGH ROAD",
    tiles = buildGroundRange(1, 9, 9) +
      buildGroundRange(13, 20, 9) +
      buildPlatformRow(5, 16, 4),
    springs = listOf(SpringPad(id = 1, x = 4.0f, y = 8.0f, bounceSpeed = -19.5f)),
    switches = listOf(
      SwitchPlate(id = 1, x = 10.0f, y = 3.0f, disarmsSlidingFloorIds = listOf(1), disarmsRusherIds = listOf(1), revealsPopup = "DISARMED!"),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 9f, startY = 9f, targetX = 9f, targetY = 12.2f, width = 4f, height = 3f, triggerXMin = 8.2f, triggerXMax = 12.8f, speed = 11f, vanishWhenDone = true, armed = true),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.7f, startY = 8f, targetX = 10f, targetY = 8f, triggerXMin = 12.5f, triggerXMax = 16.5f, speed = 11.2f, armed = true),
    ),
    door = FinishDoor(baseX = 18.1f, baseY = 8f),
  )

  private fun level62(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 62,
    title = "TWIN GATES",
    subtitle = "FIND BOTH PLATES",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(3, 10, 6) +
      tileCol(12, 1, 6),
    ghostWalls = listOf(GhostWall(id = 1, x = 12f, y = 7f, width = 1, height = 2)),
    switches = listOf(
      SwitchPlate(id = 1, x = 5.5f, y = 5.0f, targetGateId = 1, revealsPopup = "GATE 1!"),
      SwitchPlate(id = 2, x = 13.8f, y = 8.0f, targetGateId = 2, hidden = true, revealsPopup = "GATE 2!"),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15.5f, y = 7f, heightTiles = 2),
      GateBarrier(id = 2, x = 17.5f, y = 7f, heightTiles = 2),
    ),
    staticSpikes = listOf(StaticSpike(x = 8.5f, y = 8f)),
    door = FinishDoor(baseX = 19.2f, baseY = 8f, requiredSwitchId = 2),
  )

  private fun level63(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 63,
    title = "SKY OR CAVE",
    subtitle = "PICK YOUR PHYSICS",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 15, 5),
    envZones = listOf(
      EnvZone(id = 1, xMin = 4.0f, xMax = 15.5f, yMin = 1.0f, yMax = 5.2f, twist = EnvTwist.LOW_GRAVITY, bannerText = "SKY: FLOAT"),
      EnvZone(id = 2, xMin = 4.0f, xMax = 15.5f, yMin = 6.2f, yMax = 9.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "CAVE: FLIP"),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 9.0f, y = 1f, inverted = true),
      StaticSpike(x = 12.0f, y = 8f),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "SKY_ROUTE", xMin = 5f, xMax = 8f, yMin = 1.5f, yMax = 4.8f, mutuallyExclusiveGroup = 1, disarmsHiddenSpikeIds = listOf(1)),
      RouteDecisionZone(id = 2, label = "CAVE_ROUTE", xMin = 5f, xMax = 8f, yMin = 6.5f, yMax = 9.2f, mutuallyExclusiveGroup = 1, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 16.5f, y = 8f, triggerXMin = 15.5f, triggerXMax = 17.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level64(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 64,
    title = "BACKTRACK HALL",
    subtitle = "PASS IT, THEN RETURN",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(5, 16, 5),
    springs = listOf(SpringPad(id = 1, x = 18.5f, y = 8.0f, bounceSpeed = -20.0f)),
    switches = listOf(
      SwitchPlate(id = 1, x = 6.5f, y = 4.0f, targetGateId = 1, revealsPopup = "UNLOCKED!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 9.0f, y = 7f, heightTiles = 2)),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 13.5f, y = 8f, triggerXMin = 12.5f, triggerXMax = 14.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.25f),
    ),
    door = FinishDoor(baseX = 11.5f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level65(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 65,
    title = "LOOP DE LOOP",
    subtitle = "BOUNCE FOR THE KEY",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(6, 15, 4),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 10.5f, baseY = 8f, behavior = DecoyDoorBehavior.BOUNCE_UP),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 14.0f, y = 3.0f, targetGateId = 1, revealsPopup = "OPEN!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.5f, y = 7f, heightTiles = 2)),
    staticSpikes = listOf(StaticSpike(x = 7.5f, y = 8f)),
    door = FinishDoor(baseX = 18.8f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level66(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 66,
    title = "FOUR PATHS",
    subtitle = "COMBINED CHOICES",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(3, 9, 6) +
      buildPlatformRow(11, 17, 6) +
      buildPlatformRow(12, 16, 3),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 8.0f, y = 8f, triggerXMin = 7f, triggerXMax = 9.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
      HiddenSpikeTrap(id = 2, x = 14.0f, y = 5f, triggerXMin = 13f, triggerXMax = 15.2f, triggerYMin = 3.5f, triggerYMax = 6.5f, armed = false),
      HiddenSpikeTrap(id = 3, x = 16.5f, y = 8f, triggerXMin = 15.5f, triggerXMax = 17.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "A_LOW", xMin = 3.5f, xMax = 6.5f, yMin = 6.8f, yMax = 9.5f, mutuallyExclusiveGroup = 1, armsHiddenSpikeIds = listOf(1)),
      RouteDecisionZone(id = 2, label = "A_HIGH", xMin = 3.5f, xMax = 6.5f, yMin = 3.0f, yMax = 6.2f, mutuallyExclusiveGroup = 1, armsHiddenSpikeIds = listOf(2)),
      RouteDecisionZone(id = 3, label = "B_MID", xMin = 11.5f, xMax = 14.5f, yMin = 3.5f, yMax = 6.2f, mutuallyExclusiveGroup = 2, armsHiddenSpikeIds = listOf(3)),
      RouteDecisionZone(id = 4, label = "B_TOP", xMin = 11.5f, xMax = 14.5f, yMin = 0.8f, yMax = 3.3f, mutuallyExclusiveGroup = 2, disarmsHiddenSpikeIds = listOf(1, 2, 3)),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level67(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 67,
    title = "WALL WALK",
    subtitle = "NOTHING IS SOLID",
    tiles = buildGroundRange(1, 20, 9) +
      tileCol(6, 1, 6) +
      tileCol(11, 1, 6) +
      tileCol(16, 1, 6),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 6f, y = 7f, width = 1, height = 2),
      GhostWall(id = 2, x = 11f, y = 7f, width = 1, height = 2),
      GhostWall(id = 3, x = 16f, y = 7f, width = 1, height = 2),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 8.5f, y = 8f, triggerXMin = 7.5f, triggerXMax = 9.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.24f),
      HiddenSpikeTrap(id = 2, x = 13.5f, y = 8f, triggerXMin = 12.5f, triggerXMax = 14.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.28f),
    ),
    switches = listOf(SwitchPlate(id = 1, x = 13.0f, y = 8.0f, targetGateId = 1, hidden = true, revealsPopup = "AHA!")),
    gates = listOf(GateBarrier(id = 1, x = 17.5f, y = 7f, heightTiles = 2)),
    door = FinishDoor(baseX = 19.2f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level68(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 68,
    title = "ICE LABYRINTH",
    subtitle = "SLIDE WITH CAUTION",
    tiles = buildGroundRange(1, 11, 9) +
      buildGroundRange(15, 20, 9) +
      buildPlatformRow(4, 15, 6),
    envZones = listOf(
      EnvZone(id = 1, xMin = 3.0f, xMax = 19.5f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICE MAZE!"),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 11f, startY = 9f, targetX = 11f, targetY = 12.2f, width = 4f, height = 3f, triggerXMin = 10.2f, triggerXMax = 14.8f, speed = 10.5f, vanishWhenDone = true, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "ICE_LOW", xMin = 5f, xMax = 9f, yMin = 6.5f, yMax = 9.5f, mutuallyExclusiveGroup = 1, armsSlidingFloorIds = listOf(1)),
      RouteDecisionZone(id = 2, label = "ICE_HIGH", xMin = 5f, xMax = 9f, yMin = 3.0f, yMax = 6.2f, mutuallyExclusiveGroup = 1, disarmsSlidingFloorIds = listOf(1)),
    ),
    staticSpikes = listOf(StaticSpike(x = 12.5f, y = 5f)),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level69(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 69,
    title = "SAVE & SWAP",
    subtitle = "EXIT IS BEHIND YOU",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(5, 19, 6),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 15.0f, baseY = 8f, trollKind = CheckpointTroll.NORMAL)),
    switches = listOf(SwitchPlate(id = 1, x = 18.0f, y = 8.0f, targetGateId = 1, revealsHiddenDoor = true, revealsPopup = "RETURN!")),
    gates = listOf(GateBarrier(id = 1, x = 4.5f, y = 7f, heightTiles = 2)),
    decoyDoors = listOf(DecoyDoor(id = 1, baseX = 18.0f, baseY = 5f, behavior = DecoyDoorBehavior.POOF_FAKE)),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 10f, startY = 9f, targetX = 10f, targetY = 12.0f, width = 2f, height = 3f, triggerXMin = 9.2f, triggerXMax = 11.8f, speed = 10f, returnAfterDelay = 0.9f, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "SWAP_BACKTRACK", xMin = 13.0f, xMax = 15.0f, yMin = 6.5f, yMax = 9.5f, onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(1)),
    ),
    door = FinishDoor(baseX = 3.2f, baseY = 8f, requiredSwitchId = 1, hiddenUntilDecoyId = 1),
  )

  private fun level70(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 70,
    title = "ROUTE ARCHITECT",
    subtitle = "WORLD 7 FINALE",
    tiles = buildGroundRange(1, 8, 9) +
      buildGroundRange(11, 20, 9) +
      buildPlatformRow(4, 15, 5) +
      buildPlatformRow(16, 19, 5) +
      tileCol(14, 1, 2),
    ghostWalls = listOf(GhostWall(id = 1, x = 14f, y = 3f, width = 1, height = 2)),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 12.2f, baseY = 8f, trollKind = CheckpointTroll.NORMAL)),
    moving = listOf(MovingPlatform(id = 1, startX = 8.2f, startY = 8.6f, endX = 10.2f, endY = 8.6f, width = 1.8f, speed = 2.4f)),
    springs = listOf(
      SpringPad(id = 1, x = 4.2f, y = 8.0f, bounceSpeed = -19.5f),
      SpringPad(id = 2, x = 13.5f, y = 8.0f, bounceSpeed = -19.5f),
    ),
    switches = listOf(SwitchPlate(id = 1, x = 7.0f, y = 4.0f, targetGateId = 1, disarmsRusherIds = listOf(1), revealsPopup = "PATH OPEN!")),
    gates = listOf(
      GateBarrier(id = 1, x = 16.5f, y = 7f, heightTiles = 2),
      GateBarrier(id = 2, x = 16.9f, y = 3f, heightTiles = 2),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 15.0f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = -2.0f, triggersSwitchId = 1),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.7f, startY = 8f, targetX = 12f, targetY = 8f, triggerXMin = 13.5f, triggerXMax = 16.2f, speed = 11f, armed = true),
    ),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 11f, startY = 1f, triggerXMin = 10f, triggerXMax = 12f, triggerYMax = 9.5f, groundStopY = 8f, confettiOnly = true),
    ),
    door = FinishDoor(baseX = 18.2f, baseY = 8f, requiredSwitchId = 1, trollHopOffsetX = -2.0f, secondHopOffsetX = 2.0f, secondHopOffsetY = -4.0f),
  )
}
