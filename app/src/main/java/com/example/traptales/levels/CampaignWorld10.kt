package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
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
 * World 10: IMPOSSIBLE CHALLENGE (Levels 91–100)
 * Peak multi-mechanic rooms culminating in the exact user-specified finale stages 97–100.
 */
object CampaignWorld10 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    91 -> level91(variant)
    92 -> level92(variant)
    93 -> level93(variant)
    94 -> level94(variant)
    95 -> level95(variant)
    96 -> level96(variant)
    97 -> level97(variant)
    98 -> level98(variant)
    99 -> level99(variant)
    100 -> level100(variant)
    else -> error("CampaignWorld10 does not contain level $id")
  }

  private fun level91(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 91,
    title = "NO SAFE TILE",
    subtitle = "EVERY STEP MOVES",
    tiles = buildGroundRange(1, 3, 9) +
      buildGroundRange(11, 12, 9) +
      buildGroundRange(18, 20, 9),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 4.2f, y = 8.4f, width = 1.6f, vanishDelay = 0.28f, respawnDelay = 1.8f),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 6.5f, startY = 9f, targetX = 5.0f, targetY = 9f, width = 2f, height = 3f, triggerXMin = 6.0f, triggerXMax = 9.5f, speed = 10.5f),
      SlidingFloorTrap(id = 2, startX = 8.5f, startY = 9f, targetX = 10.0f, targetY = 9f, width = 2f, height = 3f, triggerXMin = 6.0f, triggerXMax = 9.5f, speed = 10.5f),
      SlidingFloorTrap(id = 3, startX = 13.5f, startY = 9f, targetX = 13.5f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 12.6f, triggerXMax = 16.2f, speed = 10.5f, returnAfterDelay = 0.85f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 11.5f, y = 8f, triggerXMin = 10.5f, triggerXMax = 12.6f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.22f),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 8f),
  )

  private fun level92(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 92,
    title = "DOUBLE REVERSE",
    subtitle = "FLIP, FLOAT, SURVIVE",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(16, 20, 9) +
      buildGroundRange(6, 15, 10),
    envZones = listOf(
      EnvZone(id = 1, xMin = 2.5f, xMax = 10.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "FLIP!"),
      EnvZone(id = 2, xMin = 10.8f, xMax = 18.5f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT!"),
    ),
    staticSpikes = (6..15 step 2).flatMap { listOf(StaticSpike(x = it.toFloat(), y = 9f), StaticSpike(x = it.toFloat(), y = 1f, inverted = true)) },
    moving = listOf(
      MovingPlatform(id = 1, startX = 6.0f, startY = 7.4f, endX = 13.5f, endY = 6.2f, width = 2.0f, speed = 3.4f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 8f),
  )

  private fun level93(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 93,
    title = "AMBUSH CORE",
    subtitle = "ALL DIRECTIONS ATTACK",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(5, 8, 6) +
      buildPlatformRow(13, 16, 6),
    spawnX = 2.6f,
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 10.5f, baseY = 8f, trollKind = CheckpointTroll.NORMAL)),
    rushers = listOf(
      RushingHazard(id = 1, startX = 1.1f, startY = 8f, targetX = 10.0f, targetY = 8f, triggerXMin = 3.5f, triggerXMax = 9.5f, speed = 9.0f),
      RushingHazard(id = 2, startX = 10.5f, startY = 1f, targetX = 10.5f, targetY = 8f, triggerXMin = 9.2f, triggerXMax = 12.2f, speed = 12.5f),
      RushingHazard(id = 3, startX = 19.7f, startY = 8f, targetX = 11.5f, targetY = 8f, triggerXMin = 12.5f, triggerXMax = 17.0f, speed = 11.8f),
    ),
    door = FinishDoor(baseX = 18.1f, baseY = 8f),
  )

  private fun level94(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 94,
    title = "DECOY EMPIRE",
    subtitle = "THREE LIES, ONE KEY",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 16, 6) +
      tileCol(14, 1, 3),
    ghostWalls = listOf(GhostWall(id = 1, x = 14f, y = 4f, width = 1, height = 2)),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 6.5f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
      DecoyDoor(id = 2, baseX = 12.0f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.8f, triggersSwitchId = 1),
      DecoyDoor(id = 3, baseX = 8.5f, baseY = 5f, behavior = DecoyDoorBehavior.BOUNCE_UP),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 15.2f, y = 5.0f, targetGateId = 1, revealsPopup = "SEAL 1!"),
      SwitchPlate(id = 2, x = 17.5f, y = 8.0f, targetGateId = 2, revealsHiddenDoor = true, hidden = true, revealsPopup = "REAL!"),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16.0f, y = 7f, heightTiles = 2),
      GateBarrier(id = 2, x = 4.6f, y = 7f, heightTiles = 2),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 9.0f, y = 8f, triggerXMin = 8f, triggerXMax = 10.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    door = FinishDoor(baseX = 3.2f, baseY = 8f, requiredSwitchId = 2, hiddenUntilDecoyId = 1),
  )

  private fun level95(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 95,
    title = "SLIDE & PRAY",
    subtitle = "NO BRAKES ALLOWED",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(8, 10, 9) +
      buildGroundRange(14, 20, 9),
    envZones = listOf(
      EnvZone(id = 1, xMin = 2.0f, xMax = 19.5f, twist = EnvTwist.LOW_FRICTION, bannerText = "GLACIER!"),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 5f, startY = 9f, targetX = 5f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 4.2f, triggerXMax = 7.6f, speed = 10.8f, returnAfterDelay = 0.85f),
      SlidingFloorTrap(id = 2, startX = 11f, startY = 9f, targetX = 11f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 10.2f, triggerXMax = 13.6f, speed = 10.8f, returnAfterDelay = 0.85f),
    ),
    fakeSafe = listOf(FakeSafePlatform(id = 1, x = 8.0f, y = 6.5f, width = 2f)),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 15.2f, y = 8f, triggerXMin = 14.2f, triggerXMax = 16.5f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.22f),
      HiddenSpikeTrap(id = 2, x = 17.2f, y = 8f, triggerXMin = 16.2f, triggerXMax = 18.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.26f),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 8f),
  )

  private fun level96(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 96,
    title = "FALSE FINISH",
    subtitle = "ALMOST ISN'T DONE",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 10, 5) +
      buildPlatformRow(13, 19, 5),
    switches = listOf(
      SwitchPlate(id = 1, x = 5.5f, y = 4.0f, targetGateId = 1, revealsPopup = "UNLOCKED!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 17.2f, y = 3f, heightTiles = 2)),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 18.4f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 15.0f, y = 8f, triggerXMin = 14.0f, triggerXMax = 16.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    springs = listOf(SpringPad(id = 1, x = 11.5f, y = 8.0f, bounceSpeed = -19.5f)),
    door = FinishDoor(
      baseX = 15.0f, baseY = 4f, requiredSwitchId = 1, hiddenUntilDecoyId = 1,
      trollHopOffsetX = -5.5f, trollHopOffsetY = 0f,
      secondHopOffsetX = 9.0f, secondHopOffsetY = 0f,
    ),
  )

  /**
   * Level 97 — RETURN BEFORE END (শেষের আগে প্রত্যাবর্তন)
   * Player must cross to the right side, step on the plate to open the earlier left chamber,
   * backtrack into the earlier room (where new traps arm after checkpoint!), hit the second plate,
   * and return forward to exit.
   */
  private fun level97(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 97,
    title = "RETURN BEFORE END",
    subtitle = "GO BACK TO FINISH",
    tiles = buildGroundRange(1, 9, 9) +
      buildGroundRange(12, 20, 9) +
      buildPlatformRow(3, 8, 5) +
      buildPlatformRow(13, 19, 5),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 12.8f, baseY = 8f, trollKind = CheckpointTroll.NORMAL),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 17.5f, y = 8.0f, targetGateId = 1, disarmsRusherIds = listOf(1), revealsPopup = "BACK LEFT!"),
      SwitchPlate(id = 2, x = 4.2f, y = 4.0f, targetGateId = 2, revealsHiddenDoor = true, revealsPopup = "EXIT OPEN!"),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 6.5f, y = 3f, heightTiles = 2),
      GateBarrier(id = 2, x = 16.5f, y = 7f, heightTiles = 2),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 9f, startY = 9f, targetX = 9f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 8.2f, triggerXMax = 11.8f, speed = 10.5f, returnAfterDelay = 0.9f, armed = false),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.7f, startY = 8f, targetX = 13.0f, targetY = 8f, triggerXMin = 13.5f, triggerXMax = 16.2f, speed = 11.5f, armed = true),
    ),
    springs = listOf(SpringPad(id = 1, x = 7.5f, y = 8.0f, bounceSpeed = -19.5f)),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1, label = "BACKTRACK_MUTATION", xMin = 11.5f, xMax = 13.5f, yMin = 6.5f, yMax = 9.5f,
        onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(1), popupText = "WAY BACK CHANGED!",
      ),
    ),
    decoyDoors = listOf(DecoyDoor(id = 1, baseX = 18.2f, baseY = 4f, behavior = DecoyDoorBehavior.POOF_FAKE)),
    door = FinishDoor(baseX = 18.2f, baseY = 8f, requiredSwitchId = 2, hiddenUntilDecoyId = 1),
  )

  /**
   * Level 98 — FINAL LABYRINTH (চূড়ান্ত গোলকধাঁধা)
   * Multi-decision maze combining consequences of two mutually exclusive choice groups,
   * ghost walls, twin gates, and a hidden switch shortcut.
   */
  private fun level98(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 98,
    title = "FINAL LABYRINTH",
    subtitle = "CHOICES REMEMBER",
    tiles = buildGroundRange(1, 10, 9) +
      buildGroundRange(13, 20, 9) +
      buildPlatformRow(3, 9, 6) +
      buildPlatformRow(11, 17, 6) +
      buildPlatformRow(5, 13, 3) +
      tileCol(14, 1, 1),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 14f, y = 2f, width = 1, height = 4),
      GhostWall(id = 2, x = 15f, y = 7f, width = 1, height = 2),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 7.5f, y = 8f, triggerXMin = 6.5f, triggerXMax = 8.8f, triggerYMin = 6.6f, triggerYMax = 9.5f, armed = false),
      HiddenSpikeTrap(id = 2, x = 14.2f, y = 5f, triggerXMin = 13.2f, triggerXMax = 15.2f, triggerYMin = 3.2f, triggerYMax = 6.4f, armed = false),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 10f, startY = 9f, targetX = 10f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 9.2f, triggerXMax = 12.8f, speed = 11f, vanishWhenDone = true, armed = false),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.7f, startY = 8f, targetX = 13f, targetY = 8f, triggerXMin = 13.5f, triggerXMax = 16.5f, speed = 11.8f, armed = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 8.5f, y = 2.0f, targetGateId = 1, disarmsRusherIds = listOf(1), disarmsSlidingFloorIds = listOf(1), revealsPopup = "PATH 1!"),
      SwitchPlate(id = 2, x = 16.0f, y = 8.0f, targetGateId = 2, hidden = true, revealsPopup = "UNLOCK!"),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15.0f, y = 4f, heightTiles = 2),
      GateBarrier(id = 2, x = 17.0f, y = 7f, heightTiles = 2),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "MAZE1_LOW", xMin = 3.5f, xMax = 6.2f, yMin = 6.8f, yMax = 9.5f, mutuallyExclusiveGroup = 1, armsHiddenSpikeIds = listOf(1), armsRusherIds = listOf(1)),
      RouteDecisionZone(id = 2, label = "MAZE1_MID", xMin = 3.5f, xMax = 6.2f, yMin = 3.6f, yMax = 6.2f, mutuallyExclusiveGroup = 1, armsSlidingFloorIds = listOf(1)),
      RouteDecisionZone(id = 3, label = "MAZE2_MID", xMin = 11.0f, xMax = 13.5f, yMin = 3.6f, yMax = 6.2f, mutuallyExclusiveGroup = 2, armsHiddenSpikeIds = listOf(2)),
      RouteDecisionZone(id = 4, label = "MAZE2_TOP", xMin = 11.0f, xMax = 13.5f, yMin = 0.8f, yMax = 3.2f, mutuallyExclusiveGroup = 2, disarmsHiddenSpikeIds = listOf(1, 2)),
    ),
    door = FinishDoor(baseX = 18.3f, baseY = 8f, requiredSwitchId = 2),
  )

  /**
   * Level 99 — MASTER TRAP (মাস্টার ট্র্যাপ)
   * Combines delayed spikes, returning slabs, reverse-control twist zone, moving ambush rusher,
   * gate/switch chain, checkpoint mutation, and two-stage fleeing door.
   */
  private fun level99(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 99,
    title = "MASTER TRAP",
    subtitle = "EVERY TRICK AT ONCE",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(9, 13, 9) +
      buildGroundRange(16, 20, 9) +
      buildPlatformRow(4, 9, 5) +
      buildPlatformRow(12, 19, 5),
    envZones = listOf(
      EnvZone(id = 1, xMin = 4.2f, xMax = 12.2f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "MASTER FLIP!"),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 10.6f, baseY = 8f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 1.6f),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 6f, startY = 9f, targetX = 6f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 5.2f, triggerXMax = 8.6f, speed = 10.2f, returnAfterDelay = 0.9f),
      SlidingFloorTrap(id = 2, startX = 13f, startY = 9f, targetX = 13f, targetY = 12.2f, width = 3f, height = 3f, triggerXMin = 12.2f, triggerXMax = 15.8f, speed = 11f, vanishWhenDone = true, armed = false),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 9.8f, y = 8f, triggerXMin = 8.8f, triggerXMax = 10.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.32f),
      HiddenSpikeTrap(id = 2, x = 16.5f, y = 8f, triggerXMin = 15.5f, triggerXMax = 17.5f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.28f),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.7f, startY = 8f, targetX = 11.0f, targetY = 8f, triggerXMin = 12.5f, triggerXMax = 16.2f, speed = 11.5f, armed = true),
    ),
    springs = listOf(SpringPad(id = 1, x = 3.2f, y = 8.0f, bounceSpeed = -19.5f)),
    switches = listOf(
      SwitchPlate(id = 1, x = 6.0f, y = 4.0f, targetGateId = 1, disarmsRusherIds = listOf(1), triggersFallingId = 1, revealsPopup = "MASTER!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.8f, y = 7f, heightTiles = 2)),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 13.5f, startY = 1f, width = 2f, height = 1f, triggerXMin = 12f, triggerXMax = 15f, triggerYMax = 9.5f, groundStopY = 9f, triggeredByExternal = true, safeAfterLand = true),
    ),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "MASTER_POST_SAVE", xMin = 11.5f, xMax = 13.2f, yMin = 6.5f, yMax = 9.5f, onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(2)),
    ),
    door = FinishDoor(
      baseX = 18.2f, baseY = 8f, requiredSwitchId = 1,
      trollHopOffsetX = -3.0f, trollHopOffsetY = 0f,
      secondHopOffsetX = 3.0f, secondHopOffsetY = -4.0f,
    ),
  )

  /**
   * Level 100 — THE LAST TROLL (দ্য লাস্ট ট্রল)
   * Grand finale combining:
   * - 3 mutually exclusive routes (LOW / MID / HIGH)
   * - Decision-dependent environmental twists (LOW_GRAVITY high vs REVERSE_CONTROLS low)
   * - Post-checkpoint mutation
   * - Decoy trio (POOF_FAKE, RUN_AWAY, BOUNCE_UP)
   * - Harmless confetti scare block
   * - Two-stage fleeing exit door & switch-gated final puzzle
   */
  private fun level100(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 100,
    title = "THE LAST TROLL",
    subtitle = "GRAND FINALE · 100/100",
    tiles = buildGroundRange(1, 9, 9) +
      buildGroundRange(12, 20, 9) +
      buildPlatformRow(4, 14, 6) +
      buildPlatformRow(5, 13, 3) +
      buildPlatformRow(14, 19, 5) +
      tileCol(14, 1, 1),
    envZones = listOf(
      EnvZone(id = 1, xMin = 4.5f, xMax = 12.8f, yMin = 6.8f, yMax = 9.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "LOW: REVERSED"),
      EnvZone(id = 2, xMin = 4.5f, xMax = 12.8f, yMin = 0.8f, yMax = 3.4f, twist = EnvTwist.LOW_GRAVITY, bannerText = "HIGH: FLOAT"),
    ),
    ghostWalls = listOf(GhostWall(id = 1, x = 14f, y = 2f, width = 1, height = 3)),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 12.4f, baseY = 8f, trollKind = CheckpointTroll.JOKE_SAVE),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 9f, startY = 9f, targetX = 9f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 8.2f, triggerXMax = 11.8f, speed = 10.5f, returnAfterDelay = 0.9f, armed = false),
      SlidingFloorTrap(id = 2, startX = 14.5f, startY = 9f, targetX = 14.5f, targetY = 12.2f, width = 2f, height = 3f, triggerXMin = 13.8f, triggerXMax = 16.2f, speed = 11f, vanishWhenDone = true, armed = false),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 11.0f, y = 8f, triggerXMin = 10.0f, triggerXMax = 12.0f, triggerYMin = 6.6f, triggerYMax = 9.5f, activationDelay = 0.28f, armed = false),
      HiddenSpikeTrap(id = 2, x = 16.2f, y = 4f, triggerXMin = 15.2f, triggerXMax = 17.2f, triggerYMin = 1.8f, triggerYMax = 5.4f, activationDelay = 0.24f, armed = false),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.7f, startY = 8f, targetX = 12.0f, targetY = 8f, triggerXMin = 13.2f, triggerXMax = 16.5f, speed = 11.8f, armed = false),
    ),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 8.0f, startY = 1f, triggerXMin = 7f, triggerXMax = 9.2f, triggerYMax = 9.5f, groundStopY = 8f, confettiOnly = true),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 15.5f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
      DecoyDoor(id = 2, baseX = 10.5f, baseY = 5f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.0f, triggersSwitchId = 1),
      DecoyDoor(id = 3, baseX = 17.0f, baseY = 8f, behavior = DecoyDoorBehavior.BOUNCE_UP),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 11.8f, y = 2.0f, targetGateId = 1, disarmsRusherIds = listOf(1), disarmsSlidingFloorIds = listOf(2), revealsHiddenDoor = true, revealsPopup = "FINAL KEY!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 17.2f, y = 3f, heightTiles = 2)),
    routeZones = listOf(
      RouteDecisionZone(id = 1, label = "FINALE_LOW", xMin = 4.5f, xMax = 7.8f, yMin = 6.8f, yMax = 9.5f, mutuallyExclusiveGroup = 1, onlyBeforeCheckpoint = true, armsRusherIds = listOf(1), armsHiddenSpikeIds = listOf(1), popupText = "LOW ROUTE"),
      RouteDecisionZone(id = 2, label = "FINALE_MID", xMin = 4.5f, xMax = 7.8f, yMin = 3.6f, yMax = 6.2f, mutuallyExclusiveGroup = 1, onlyBeforeCheckpoint = true, armsSlidingFloorIds = listOf(1), popupText = "MID ROUTE"),
      RouteDecisionZone(id = 3, label = "FINALE_HIGH", xMin = 4.5f, xMax = 7.8f, yMin = 0.8f, yMax = 3.2f, mutuallyExclusiveGroup = 1, onlyBeforeCheckpoint = true, armsHiddenSpikeIds = listOf(2), popupText = "HIGH ROUTE"),
      RouteDecisionZone(id = 4, label = "FINALE_POST_SAVE", xMin = 12.8f, xMax = 15.0f, yMin = 6.5f, yMax = 9.5f, onlyAfterCheckpoint = true, armsSlidingFloorIds = listOf(2), popupText = "FINAL TWIST!"),
    ),
    decor = listOf(DecorProp(3.5f, 8f, DecorKind.SIGN_RIGHT, flipsOnApproach = true)),
    door = FinishDoor(
      baseX = 18.2f, baseY = 4f, requiredSwitchId = 1, hiddenUntilDecoyId = 1,
      trollHopOffsetX = -3.0f, trollHopOffsetY = 0f,
      secondHopOffsetX = 3.0f, secondHopOffsetY = 4.0f,
    ),
  )
}
