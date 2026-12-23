package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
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
 * World 5: PSYCHOLOGICAL TRAPS (Levels 41–50)
 * Mind games, harmless scare blocks, deceptive checkpoints, decoy chains, and double-bluffs.
 */
object CampaignWorld05 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    41 -> level41(variant)
    42 -> level42(variant)
    43 -> level43(variant)
    44 -> level44(variant)
    45 -> level45(variant)
    46 -> level46(variant)
    47 -> level47(variant)
    48 -> level48(variant)
    49 -> level49(variant)
    50 -> level50(variant)
    else -> error("CampaignWorld05 does not contain level $id")
  }

  private fun level41(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 41,
    title = "EMPTY ROOM",
    subtitle = "TOO QUIET HERE",
    tiles = buildGroundRange(1, 9, 9) +
      buildGroundRange(12, 20, 9),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 6f, startY = 1f, triggerXMin = 5.2f, triggerXMax = 7.4f, triggerYMax = 9.5f, groundStopY = 8f, confettiOnly = true),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 9f, startY = 9f, targetX = 9f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 8.4f, triggerXMax = 11.8f, speed = 10.5f, vanishWhenDone = true),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 14.5f, y = 8f, triggerXMin = 13.5f, triggerXMax = 15.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.25f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 8f),
  )

  private fun level42(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 42,
    title = "TWICE SHY",
    subtitle = "STAY STILL, DOOR",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(6, 10, 6) +
      buildPlatformRow(13, 18, 5),
    staticSpikes = listOf(StaticSpike(x = 11f, y = 8f)),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 7.5f, y = 5f, triggerXMin = 6.5f, triggerXMax = 8.8f, triggerYMin = 3f, triggerYMax = 6.5f),
    ),
    door = FinishDoor(
      baseX = 16.5f, baseY = 8f,
      trollHopOffsetX = -3.0f, trollHopOffsetY = 0f,
      secondHopOffsetX = 3.0f, secondHopOffsetY = -4.0f,
    ),
  )

  private fun level43(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 43,
    title = "FAKE CHECKPOINT",
    subtitle = "EARN YOUR SAVE",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 7, 6) +
      buildPlatformRow(14, 17, 6),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 9.0f, baseY = 8f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 2.6f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 13.0f, y = 8f, triggerXMin = 12.0f, triggerXMax = 14.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.24f),
    ),
    decor = listOf(DecorProp(7.5f, 8f, DecorKind.SIGN_RIGHT, flipsOnApproach = true)),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level44(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 44,
    title = "DECOY PARADE",
    subtitle = "ALL LOOK IDENTICAL",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(6, 9, 6) +
      buildPlatformRow(11, 14, 6) +
      buildPlatformRow(16, 19, 6),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7.5f, baseY = 5f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = 12.5f, baseY = 5f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.2f),
      DecoyDoor(id = 3, baseX = 17.5f, baseY = 5f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 10f, y = 8f, triggerXMin = 9f, triggerXMax = 11.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    door = FinishDoor(baseX = 3.8f, baseY = 8f, hiddenUntilDecoyId = 3),
  )

  private fun level45(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 45,
    title = "MEMORY DROP",
    subtitle = "SAFE UNTIL SAVED",
    tiles = buildGroundRange(1, 6, 9) +
      buildGroundRange(9, 13, 9) +
      buildGroundRange(16, 20, 9),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 10.0f, baseY = 8f, trollKind = CheckpointTroll.JOKE_SAVE),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 6f, startY = 9f, targetX = 6f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 5.4f, triggerXMax = 8.6f, speed = 10f, vanishWhenDone = true, armed = true),
      SlidingFloorTrap(id = 2, startX = 13f, startY = 9f, targetX = 13f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 12.2f, triggerXMax = 15.8f, speed = 10.5f, vanishWhenDone = true, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "MUTATE_AFTER_SAVE", xMin = 10.2f, xMax = 13.0f, yMin = 6.5f, yMax = 9.5f, onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(2), popupText = "NO LONGER SAFE!"),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 8f),
  )

  private fun level46(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 46,
    title = "TRUST FALL",
    subtitle = "THE FIRST ONE IS FAKE",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(8, 9, 6) +
      buildPlatformRow(12, 13, 6),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 7.5f, startY = 1f, triggerXMin = 6.2f, triggerXMax = 9.0f, triggerYMax = 9.5f, groundStopY = 8f, confettiOnly = true),
      FallingBlockTrap(id = 2, startX = 15.0f, startY = 1f, triggerXMin = 14.0f, triggerXMax = 16.5f, triggerYMax = 9.5f, groundStopY = 8f, safeAfterLand = false),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 11.5f, y = 8f, triggerXMin = 10.5f, triggerXMax = 12.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.28f),
    ),
    fakeSafe = listOf(FakeSafePlatform(id = 1, x = 10f, y = 6f, width = 2f)),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level47(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 47,
    title = "FAKE SPRING",
    subtitle = "FLAG LAUNCHES YOU",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(5, 19, 4) +
      tileCol(12, 1, 1),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 7.5f, baseY = 8f, trollKind = CheckpointTroll.FAKE_SPRING),
    ),
    ghostWalls = listOf(GhostWall(id = 1, x = 12f, y = 2f, width = 1, height = 2)),
    staticSpikes = listOf(
      StaticSpike(x = 13f, y = 8f),
      StaticSpike(x = 15f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.4f, baseY = 3f),
  )

  private fun level48(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 48,
    title = "REVERSE FEAR",
    subtitle = "TRUST THE HIGH LEDGE",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 15, 6),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 8f, y = 8f, triggerXMin = 7f, triggerXMax = 9.2f, triggerYMin = 6.8f, triggerYMax = 9.5f, armed = false),
      HiddenSpikeTrap(id = 2, x = 12f, y = 8f, triggerXMin = 11f, triggerXMax = 13.2f, triggerYMin = 6.8f, triggerYMax = 9.5f, armed = false),
      HiddenSpikeTrap(id = 3, x = 10f, y = 5f, triggerXMin = 9f, triggerXMax = 11.2f, triggerYMin = 3f, triggerYMax = 6.5f, armed = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "SAFE_HIGH", xMin = 4.5f, xMax = 8.0f, yMin = 3f, yMax = 6.2f, mutuallyExclusiveGroup = 1, disarmsHiddenSpikeIds = listOf(1, 2, 3), popupText = "SAFE PATH!"),
      RouteDecisionZone(id = 2, label = "SCARY_LOW", xMin = 4.5f, xMax = 8.0f, yMin = 6.8f, yMax = 9.5f, mutuallyExclusiveGroup = 1, armsHiddenSpikeIds = listOf(1, 2), popupText = "WRONG WAY!"),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 8f),
  )

  private fun level49(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 49,
    title = "DOUBLE BLUFF",
    subtitle = "CHASE THE FAKE DOOR",
    tiles = buildGroundRange(1, 13, 9) +
      buildGroundRange(16, 20, 9) +
      tileCol(17, 1, 6),
    ghostWalls = listOf(GhostWall(id = 1, x = 17f, y = 7f, width = 1, height = 2)),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 9.5f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 3.2f, triggersSwitchId = 1),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 12.2f, y = 8.0f, targetGateId = 1, disarmsSlidingFloorIds = listOf(1), revealsPopup = "BLUFF CALLED!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.0f, y = 7f, heightTiles = 2)),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 13f, startY = 9f, targetX = 13f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 12.2f, triggerXMax = 15.8f, speed = 10f, vanishWhenDone = true, armed = true),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level50(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 50,
    title = "PARANOIA HALL",
    subtitle = "WORLD 5 FINALE",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 9, 6) +
      buildPlatformRow(12, 18, 5),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 8.0f, baseY = 8f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 2.0f),
    ),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 6f, startY = 1f, triggerXMin = 5f, triggerXMax = 7.2f, triggerYMax = 9.5f, groundStopY = 8f, confettiOnly = true),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 15.5f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
      DecoyDoor(id = 2, baseX = 13.5f, baseY = 4f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.0f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 12f, y = 8f, triggerXMin = 11f, triggerXMax = 13.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    springs = listOf(SpringPad(id = 1, x = 10.8f, y = 8.0f, bounceSpeed = -19.0f)),
    door = FinishDoor(
      baseX = 17.5f, baseY = 4f,
      hiddenUntilDecoyId = 2,
      trollHopOffsetX = -3.0f, trollHopOffsetY = 0f,
      secondHopOffsetX = 3.0f, secondHopOffsetY = 4.0f,
    ),
  )
}
