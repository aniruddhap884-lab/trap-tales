package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DisappearingPlatform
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
 * World 1: WRONG DECISIONS (Levels 1–10)
 * Introduces sudden floor drops, decoy routes, reactive traps, and choice consequences.
 */
object CampaignWorld01 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    1 -> level01(variant)
    2 -> level02(variant)
    3 -> level03(variant)
    4 -> level04(variant)
    5 -> level05(variant)
    6 -> level06(variant)
    7 -> level07(variant)
    8 -> level08(variant)
    9 -> level09(variant)
    10 -> level10(variant)
    else -> error("CampaignWorld01 does not contain level $id")
  }

  private fun level01(v: Int) = chamberLevel(
    id = 1,
    title = "FALSE FLOOR",
    subtitle = "TRUST NOTHING BELOW",
    tiles = buildGroundRange(1, 7, 9) +
      buildGroundRange(11, 20, 9) +
      buildPlatformRow(7, 13, 6),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 8f, startY = 9f, targetX = 8f, targetY = 12.2f,
        width = 3f, height = 3f,
        triggerXMin = if (v % 2 == 0) 7.4f else 7.9f, triggerXMax = 11.2f,
        speed = 11.5f, vanishWhenDone = true, message = "OOPS!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 10f, y = 5f, triggerXMin = 9.0f, triggerXMax = 11.4f, triggerYMin = 3f, triggerYMax = 6.6f),
    ),
    decor = listOf(DecorProp(5f, 8f, DecorKind.SIGN_RIGHT, flipsOnApproach = true)),
    door = FinishDoor(baseX = 18.2f, baseY = 8f),
  )

  private fun level02(v: Int) = chamberLevel(
    id = 2,
    title = "TWIN PATHS",
    subtitle = "HIGH OR LOW",
    tiles = buildGroundRange(1, 12, 9) +
      buildGroundRange(15, 20, 9) +
      buildPlatformRow(5, 11, 6) +
      buildPlatformRow(13, 19, 6),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v % 2 == 0) 9f else 10f, y = 8f, triggerXMin = 8.0f, triggerXMax = 11.5f, triggerYMin = 6.6f, triggerYMax = 9.5f, armed = false),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 12f, startY = 6f, targetX = 12f, targetY = 11f,
        width = 1f, height = 1f,
        triggerXMin = 10.5f, triggerXMax = 13.5f, triggerYMin = 3f, triggerYMax = 6.8f,
        speed = 9f, armed = false, vanishWhenDone = true,
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1, startX = 16f, startY = 1f, targetX = 16f, targetY = 8f,
        width = 1f, height = 1f,
        triggerXMin = 14.5f, triggerXMax = 17.5f, triggerYMin = 6.5f, triggerYMax = 9.8f,
        speed = 11f, armed = false,
      ),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1, label = "LOW", xMin = 5.5f, xMax = 9.5f, yMin = 7.0f, yMax = 9.5f,
        mutuallyExclusiveGroup = 1, armsRusherIds = listOf(1), armsHiddenSpikeIds = listOf(1),
        disarmsSlidingFloorIds = listOf(1), popupText = "LOW CHOSEN",
      ),
      RouteDecisionZone(
        id = 2, label = "HIGH", xMin = 5.5f, xMax = 9.5f, yMin = 3.0f, yMax = 6.4f,
        mutuallyExclusiveGroup = 1, armsSlidingFloorIds = listOf(1),
        disarmsRusherIds = listOf(1), disarmsHiddenSpikeIds = listOf(1), popupText = "HIGH CHOSEN",
      ),
    ),
    door = FinishDoor(baseX = 18.4f, baseY = 8f),
  )

  private fun level03(v: Int) = chamberLevel(
    id = 3,
    title = "FIRST BLINK",
    subtitle = "THE EXIT IS SHY",
    tiles = buildGroundRange(1, 20, 9) +
      tileRect(6, 7, 7, 8) +
      buildPlatformRow(10, 12, 6),
    staticSpikes = listOf(StaticSpike(x = 9f, y = 8f)),
    rushers = listOf(
      RushingHazard(
        id = 1, startX = 15f, startY = 1f, targetX = 15f, targetY = 8f,
        width = 1f, height = 1f,
        triggerXMin = 13.5f, triggerXMax = 16.5f,
        speed = 12f,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v % 2 == 0) 12f else 13f, y = 8f, triggerXMin = 11.2f, triggerXMax = 13.8f, triggerYMin = 6.5f, triggerYMax = 9.5f),
    ),
    door = FinishDoor(baseX = 14.5f, baseY = 8f, trollHopOffsetX = 4.0f),
  )

  private fun level04(v: Int) = chamberLevel(
    id = 4,
    title = "SPLIT PROMISE",
    subtitle = "PARTS LEFT AND RIGHT",
    tiles = buildGroundRange(1, 6, 9) +
      buildGroundRange(15, 20, 9) +
      buildPlatformRow(8, 13, 6),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 7f, startY = 9f, targetX = 4.5f, targetY = 9f,
        width = 4f, height = 3f, triggerXMin = 7.2f, triggerXMax = 12.8f,
        speed = 9.5f, message = "SPLIT!",
      ),
      SlidingFloorTrap(
        id = 2, startX = 11f, startY = 9f, targetX = 13.5f, targetY = 9f,
        width = 4f, height = 3f, triggerXMin = 7.2f, triggerXMax = 12.8f,
        speed = 9.5f,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v % 2 == 0) 16f else 17f, y = 8f, triggerXMin = 14.8f, triggerXMax = 17.8f, triggerYMin = 6.5f, triggerYMax = 9.5f),
    ),
    staticSpikes = listOf(StaticSpike(x = 10f, y = 5f)),
    door = FinishDoor(baseX = 18.6f, baseY = 8f),
  )

  private fun level05(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 5,
    title = "FAKE SHELTER",
    subtitle = "NOT EVERY LEDGE HOLDS",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(16, 20, 9) +
      buildPlatformRow(10, 14, 4),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6f, y = 8f, width = 2f),
      FakeSafePlatform(id = 2, x = 11f, y = 8f, width = 2f),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 8.5f, y = 7f, width = 2f, vanishDelay = 0.45f, respawnDelay = 2.0f),
      DisappearingPlatform(id = 2, x = 13.5f, y = 7f, width = 2f, vanishDelay = 0.45f, respawnDelay = 2.0f),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1, startX = 12f, startY = 1f, width = 1f, height = 1f,
        triggerXMin = 11f, triggerXMax = 13.5f, triggerYMax = 9.5f, groundStopY = 8f,
        confettiOnly = true,
      ),
    ),
    door = FinishDoor(baseX = 18.3f, baseY = 8f),
  )

  private fun level06(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 6,
    title = "DECOY WELCOME",
    subtitle = "WHICH DOOR IS REAL",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(13, 19, 5) +
      buildPlatformRow(8, 11, 7),
    decoyDoors = listOf(
      DecoyDoor(
        id = 1, baseX = 17.5f, baseY = 8f,
        behavior = DecoyDoorBehavior.POOF_FAKE,
        armsHiddenSpikeIds = listOf(1),
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 13f, y = 8f, triggerXMin = 11.8f, triggerXMax = 14.5f, triggerYMin = 6.6f, triggerYMax = 9.5f, armed = false),
    ),
    springs = listOf(SpringPad(id = 1, x = 9.5f, y = 6.0f, bounceSpeed = -18.0f)),
    door = FinishDoor(baseX = 17.5f, baseY = 4f, hiddenUntilDecoyId = 1),
  )

  private fun level07(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 7,
    title = "THREE DOORS",
    subtitle = "CHOOSE WISELY",
    tiles = buildGroundRange(1, 14, 9) +
      buildGroundRange(16, 20, 9) +
      buildPlatformRow(5, 7, 6) +
      buildPlatformRow(10, 13, 6) +
      tileCol(12, 1, 4) +
      buildPlatformRow(15, 20, 4),
    ghostWalls = listOf(GhostWall(id = 1, x = 12f, y = 7f, width = 1, height = 2)),
    switches = listOf(
      SwitchPlate(
        id = 1, x = 13.0f, y = 8.0f, targetGateId = 1,
        disarmsSlidingFloorIds = listOf(1), hidden = true, revealsPopup = "SECRET!",
      ),
    ),
    gates = listOf(GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2)),
    fakeSafe = listOf(FakeSafePlatform(id = 1, x = 8f, y = 6f, width = 2f)),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 14f, startY = 9f, targetX = 14f, targetY = 12.2f,
        width = 2f, height = 3f, triggerXMin = 13.2f, triggerXMax = 16.0f,
        speed = 10f, vanishWhenDone = true, armed = true,
      ),
    ),
    staticSpikes = listOf(StaticSpike(x = 6f, y = 8f)),
    door = FinishDoor(baseX = 18.8f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level08(v: Int) = chamberLevel(
    id = 8,
    title = "BAD HABIT",
    subtitle = "STOP RUSHING RIGHT",
    tiles = buildGroundRange(1, 8, 9) +
      buildGroundRange(11, 14, 9) +
      buildGroundRange(17, 20, 9) +
      buildPlatformRow(6, 8, 6),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1, x = if (v % 2 == 0) 11.5f else 12.5f, y = 8f,
        triggerXMin = 10.6f, triggerXMax = 13.2f, triggerYMin = 6.2f, triggerYMax = 9.5f,
        activationDelay = 0.28f,
      ),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 15f, startY = 9f, targetX = 15f, targetY = 12f,
        width = 2f, height = 3f, triggerXMin = 14.2f, triggerXMax = 16.8f,
        speed = 10.5f, activationDelay = 0.14f, vanishWhenDone = true,
      ),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 9f, y = 9f, width = 2f, vanishDelay = 0.36f, respawnDelay = 2.0f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level09(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 9,
    title = "WRONG SWITCH",
    subtitle = "NOT BOTH PLATES HELP",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 9, 6) +
      buildPlatformRow(11, 15, 6),
    switches = listOf(
      SwitchPlate(
        id = 1, x = 6.0f, y = 5.0f, targetGateId = 1,
        disarmsRusherIds = listOf(1), revealsPopup = "SAFE!",
      ),
      SwitchPlate(
        id = 2, x = 13.0f, y = 5.0f, targetGateId = 1,
        triggersFallingId = 1, revealsPopup = "OOPS!",
      ),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.5f, y = 7f, heightTiles = 2)),
    rushers = listOf(
      RushingHazard(
        id = 1, startX = 19.6f, startY = 8f, targetX = 11f, targetY = 8f,
        width = 1f, height = 1f, triggerXMin = 12.2f, triggerXMax = 15.5f,
        speed = 10.5f, armed = true,
      ),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1, startX = 13f, startY = 1f, width = 1f, height = 1f,
        triggerXMin = 12f, triggerXMax = 14f, triggerYMax = 9.5f, groundStopY = 8f,
        triggeredByExternal = true, safeAfterLand = true,
      ),
    ),
    door = FinishDoor(baseX = 18.0f, baseY = 8f),
  )

  private fun level10(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 10,
    title = "BETRAYAL ROOM",
    subtitle = "WORLD 1 FINALE",
    tiles = buildGroundRange(1, 9, 9) +
      buildGroundRange(12, 20, 9) +
      buildPlatformRow(5, 11, 6) +
      buildPlatformRow(14, 18, 6),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 12.6f, baseY = 8f, trollKind = CheckpointTroll.JOKE_SAVE),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 9.5f, startY = 9f, targetX = 9.5f, targetY = 12.2f,
        width = 2.5f, height = 3f, triggerXMin = 8.8f, triggerXMax = 12.0f,
        speed = 10f, vanishWhenDone = true, armed = false,
      ),
      SlidingFloorTrap(
        id = 2, startX = 14.5f, startY = 9f, targetX = 14.5f, targetY = 12.2f,
        width = 2f, height = 3f, triggerXMin = 13.8f, triggerXMax = 16.4f,
        speed = 11f, vanishWhenDone = true, armed = false,
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 16.0f, baseY = 5f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 14.2f, y = 5f, triggerXMin = 13.5f, triggerXMax = 15.2f, triggerYMin = 3f, triggerYMax = 6.5f, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1, label = "LOW_EARLY", xMin = 4.5f, xMax = 8.5f, yMin = 7f, yMax = 9.5f,
        mutuallyExclusiveGroup = 1, onlyBeforeCheckpoint = true,
        armsSlidingFloorIds = listOf(1), popupText = "TRAP ARMED",
      ),
      RouteDecisionZone(
        id = 2, label = "HIGH_EARLY", xMin = 4.5f, xMax = 8.5f, yMin = 3f, yMax = 6.5f,
        mutuallyExclusiveGroup = 1, onlyBeforeCheckpoint = true,
        disarmsSlidingFloorIds = listOf(1),
      ),
      RouteDecisionZone(
        id = 3, label = "POST_SAVE", xMin = 12.8f, xMax = 16f, yMin = 6.8f, yMax = 9.6f,
        onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(2), popupText = "CHANGED!",
      ),
    ),
    door = FinishDoor(baseX = 18.2f, baseY = 8f, trollHopOffsetY = -3f, trollHopOffsetX = -0.2f),
  )
}
