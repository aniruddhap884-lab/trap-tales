package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * World 3: DECISION MAZE (Levels 21–30)
 * Multi-lane branching chambers where early route decisions reshape hazards ahead.
 */
object CampaignWorld03 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    21 -> level21(variant)
    22 -> level22(variant)
    23 -> level23(variant)
    24 -> level24(variant)
    25 -> level25(variant)
    26 -> level26(variant)
    27 -> level27(variant)
    28 -> level28(variant)
    29 -> level29(variant)
    30 -> level30(variant)
    else -> error("CampaignWorld03 does not contain level $id")
  }

  private fun level21(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 21,
    title = "FORK IN STONE",
    subtitle = "TWO ROADS, TWO TRAPS",
    tiles = buildGroundRange(1, 13, 9) +
      buildGroundRange(16, 20, 9) +
      buildPlatformRow(4, 12, 6) +
      tileCol(8, 3, 5),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 11f, y = 8f, triggerXMin = 10f, triggerXMax = 12.2f, triggerYMin = 6.8f, triggerYMax = 9.5f, armed = false),
      HiddenSpikeTrap(id = 2, x = 17f, y = 8f, triggerXMin = 16f, triggerXMax = 18.2f, triggerYMin = 6.8f, triggerYMax = 9.5f, armed = false),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 13f, startY = 9f, targetX = 13f, targetY = 12.2f,
        width = 3f, height = 3f, triggerXMin = 12.2f, triggerXMax = 15.8f,
        speed = 9.5f, vanishWhenDone = true, armed = false,
      ),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1, label = "LOW_FORK", xMin = 4.5f, xMax = 8.0f, yMin = 6.8f, yMax = 9.5f,
        mutuallyExclusiveGroup = 1, armsHiddenSpikeIds = listOf(1), disarmsSlidingFloorIds = listOf(1),
      ),
      RouteDecisionZone(
        id = 2, label = "HIGH_FORK", xMin = 4.5f, xMax = 8.0f, yMin = 2.0f, yMax = 6.2f,
        mutuallyExclusiveGroup = 1, armsSlidingFloorIds = listOf(1), armsHiddenSpikeIds = listOf(2),
      ),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 9f),
  )

  private fun level22(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 22,
    title = "THREE LANES",
    subtitle = "LOW, MID, OR HIGH",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 14, 6) +
      buildPlatformRow(5, 13, 3),
    rushers = listOf(
      RushingHazard(id = 1, startX = 17f, startY = 2f, targetX = 17f, targetY = 8f, triggerXMin = 15.5f, triggerXMax = 18.2f, speed = 11f, armed = false),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 15f, startY = 9f, targetX = 15f, targetY = 12.2f, width = 2f, height = 3f, triggerXMin = 14.2f, triggerXMax = 16.8f, speed = 10f, vanishWhenDone = true, armed = false),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 16f, y = 8f, triggerXMin = 15f, triggerXMax = 17.5f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "LANE_LOW", xMin = 5f, xMax = 10f, yMin = 6.8f, yMax = 9.5f, mutuallyExclusiveGroup = 1, armsRusherIds = listOf(1)),
      RouteDecisionZone(id = 2, label = "LANE_MID", xMin = 5f, xMax = 10f, yMin = 3.8f, yMax = 6.3f, mutuallyExclusiveGroup = 1, armsSlidingFloorIds = listOf(1)),
      RouteDecisionZone(id = 3, label = "LANE_HIGH", xMin = 5f, xMax = 10f, yMin = 0.8f, yMax = 3.3f, mutuallyExclusiveGroup = 1, armsHiddenSpikeIds = listOf(1)),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level23(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 23,
    title = "GATEKEEPER",
    subtitle = "TWO KEYS, ONE FAIR",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 11, 6) +
      buildPlatformRow(13, 18, 6),
    switches = listOf(
      SwitchPlate(id = 1, x = 6.0f, y = 5.0f, targetGateId = 1, disarmsRusherIds = listOf(1), revealsPopup = "CLEAN!"),
      SwitchPlate(id = 2, x = 10.5f, y = 8.0f, targetGateId = 1, revealsPopup = "CAREFUL!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.5f, y = 7f, heightTiles = 2)),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 8f, targetX = 11f, targetY = 8f, triggerXMin = 12f, triggerXMax = 15.8f, speed = 10.5f, armed = true),
    ),
    staticSpikes = listOf(StaticSpike(x = 9f, y = 5f)),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level24(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 24,
    title = "SECRET ARCH",
    subtitle = "CHECK THE WALLS",
    tiles = buildGroundRange(1, 20, 9) +
      tileCol(9, 1, 6) +
      buildPlatformRow(10, 15, 6) +
      tileCol(15, 1, 5),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 9f, y = 7f, width = 1, height = 2),
      GhostWall(id = 2, x = 15f, y = 6f, width = 1, height = 3),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 12.0f, y = 8.0f, targetGateId = 1, revealsHiddenDoor = true, hidden = true, revealsPopup = "FOUND!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 17.0f, y = 7f, heightTiles = 2)),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 12.5f, baseY = 6f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f, hiddenUntilDecoyId = 1),
  )

  private fun level25(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 25,
    title = "CROSSROADS",
    subtitle = "TWO CHOICES IN ROW",
    tiles = buildGroundRange(1, 10, 9) +
      buildGroundRange(12, 20, 9) +
      buildPlatformRow(3, 8, 6) +
      buildPlatformRow(11, 17, 6),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 8.5f, y = 8f, triggerXMin = 7.6f, triggerXMax = 9.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
      HiddenSpikeTrap(id = 2, x = 15.5f, y = 8f, triggerXMin = 14.5f, triggerXMax = 16.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 10f, startY = 9f, targetX = 10f, targetY = 12.2f, width = 2f, height = 3f, triggerXMin = 9.2f, triggerXMax = 11.8f, speed = 10f, vanishWhenDone = true, armed = false),
      SlidingFloorTrap(id = 2, startX = 17f, startY = 9f, targetX = 17f, targetY = 12.2f, width = 2f, height = 3f, triggerXMin = 16.2f, triggerXMax = 18.5f, speed = 10f, vanishWhenDone = true, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "C1_LOW", xMin = 3.5f, xMax = 6.5f, yMin = 6.8f, yMax = 9.5f, mutuallyExclusiveGroup = 1, armsHiddenSpikeIds = listOf(1)),
      RouteDecisionZone(id = 2, label = "C1_HIGH", xMin = 3.5f, xMax = 6.5f, yMin = 3.0f, yMax = 6.2f, mutuallyExclusiveGroup = 1, armsSlidingFloorIds = listOf(1)),
      RouteDecisionZone(id = 3, label = "C2_LOW", xMin = 12.0f, xMax = 14.8f, yMin = 6.8f, yMax = 9.5f, mutuallyExclusiveGroup = 2, armsHiddenSpikeIds = listOf(2)),
      RouteDecisionZone(id = 4, label = "C2_HIGH", xMin = 12.0f, xMax = 14.8f, yMin = 3.0f, yMax = 6.2f, mutuallyExclusiveGroup = 2, armsSlidingFloorIds = listOf(2)),
    ),
    door = FinishDoor(baseX = 19.2f, baseY = 9f),
  )

  private fun level26(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 26,
    title = "BOUNCE CHOICE",
    subtitle = "FLY OR WALK",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(9, 19, 4) +
      buildPlatformRow(5, 7, 7),
    springs = listOf(SpringPad(id = 1, x = 6.0f, y = 6.0f, bounceSpeed = -18.5f)),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 18.0f, baseY = 9f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 14f, y = 8f, triggerXMin = 13f, triggerXMax = 15.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "UPPER_EXPLORE", xMin = 9.5f, xMax = 14.0f, yMin = 1.0f, yMax = 4.2f, revealsDoor = true, popupText = "REAL EXIT!"),
    ),
    door = FinishDoor(baseX = 18.0f, baseY = 4f, hiddenUntilDecoyId = 1),
  )

  private fun level27(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 27,
    title = "LOCKED LOOP",
    subtitle = "BACK TO MOVE FORWARD",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 15, 5) +
      tileCol(14, 1, 2),
    springs = listOf(SpringPad(id = 1, x = 17.5f, y = 8.0f, bounceSpeed = -20.0f)),
    ghostWalls = listOf(GhostWall(id = 1, x = 14f, y = 3f, width = 1, height = 2)),
    switches = listOf(
      SwitchPlate(id = 1, x = 5.5f, y = 8.0f, targetGateId = 1, revealsPopup = "GATE 1!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 10.5f, y = 3f, heightTiles = 2)),
    staticSpikes = listOf(StaticSpike(x = 12f, y = 8f)),
    door = FinishDoor(baseX = 4.8f, baseY = 5f, requiredSwitchId = 1),
  )

  private fun level28(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 28,
    title = "DEAD END JOKE",
    subtitle = "THE DOOR IS A LIFT",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(11, 19, 4) +
      tileCol(18, 5, 8),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 14.0f, baseY = 9f, behavior = DecoyDoorBehavior.BOUNCE_UP),
    ),
    fakeSafe = listOf(FakeSafePlatform(id = 1, x = 10f, y = 7f, width = 2f)),
    staticSpikes = listOf(StaticSpike(x = 8f, y = 8f)),
    door = FinishDoor(baseX = 17.5f, baseY = 4f),
  )

  private fun level29(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 29,
    title = "SHIFTING MAZE",
    subtitle = "CHECKPOINT REMEMBERS",
    tiles = buildGroundRange(1, 7, 9) +
      buildGroundRange(11, 15, 9) +
      buildGroundRange(17, 20, 9) +
      buildPlatformRow(5, 13, 6),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 12.2f, baseY = 9f, trollKind = CheckpointTroll.JOKE_SAVE)),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 8f, startY = 9f, targetX = 8f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 7.2f, triggerXMax = 10.8f, speed = 10f, vanishWhenDone = true, armed = false),
      SlidingFloorTrap(id = 2, startX = 15f, startY = 9f, targetX = 15f, targetY = 12.2f, width = 2f, height = 3f, triggerXMin = 14.2f, triggerXMax = 16.8f, speed = 10f, vanishWhenDone = true, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "PRE_LOW", xMin = 4.5f, xMax = 7.2f, yMin = 7.0f, yMax = 9.5f, onlyBeforeCheckpoint = true, armsSlidingFloorIds = listOf(1)),
      RouteDecisionZone(id = 2, label = "POST_SAVE_FLOOR", xMin = 12.5f, xMax = 15.0f, yMin = 6.8f, yMax = 9.5f, onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(2), popupText = "TRAP ARMED!"),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level30(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 30,
    title = "MAZE WARDEN",
    subtitle = "WORLD 3 FINALE",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 14, 6) +
      buildPlatformRow(6, 12, 3) +
      tileCol(15, 1, 6),
    ghostWalls = listOf(GhostWall(id = 1, x = 15f, y = 7f, width = 1, height = 2)),
    switches = listOf(
      SwitchPlate(id = 1, x = 8.5f, y = 2.0f, targetGateId = 1, disarmsRusherIds = listOf(1), disarmsSlidingFloorIds = listOf(1), revealsHiddenDoor = true, revealsPopup = "MASTER KEY!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.8f, y = 7f, heightTiles = 2)),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.2f, startY = 8f, targetX = 10f, targetY = 8f, triggerXMin = 11.5f, triggerXMax = 15.2f, speed = 11f, armed = true),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 12f, startY = 9f, targetX = 12f, targetY = 12.2f, width = 2f, height = 3f, triggerXMin = 11.2f, triggerXMax = 13.8f, speed = 10f, vanishWhenDone = true, armed = true),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 13.0f, baseY = 6f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 3.6f, baseY = 9f, trollKind = CheckpointTroll.NORMAL)),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 10f, startY = 1f, triggerXMin = 9f, triggerXMax = 11.2f, triggerYMax = 9.5f, groundStopY = 8f, confettiOnly = true),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f, requiredSwitchId = 1, hiddenUntilDecoyId = 1),
  )
}
