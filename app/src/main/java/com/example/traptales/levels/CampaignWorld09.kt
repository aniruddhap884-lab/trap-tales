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
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * World 9: SPECIAL CHALLENGES (Levels 81–90)
 * Distinct gimmick showcases combining physics twists, ghost galleries, spring relays, and deceptive exits.
 */
object CampaignWorld09 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    81 -> level81(variant)
    82 -> level82(variant)
    83 -> level83(variant)
    84 -> level84(variant)
    85 -> level85(variant)
    86 -> level86(variant)
    87 -> level87(variant)
    88 -> level88(variant)
    89 -> level89(variant)
    90 -> level90(variant)
    else -> error("CampaignWorld09 does not contain level $id")
  }

  private fun level81(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 81,
    title = "ONE JUMP ROOM",
    subtitle = "TRUST THE SPRING",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(16, 20, 9) +
      buildPlatformRow(9, 13, 3) +
      buildGroundRange(6, 15, 10),
    staticSpikes = (6..15).map { StaticSpike(x = it.toFloat(), y = 9f) },
    springs = listOf(SpringPad(id = 1, x = 4.0f, y = 8.0f, bounceSpeed = -21.0f)),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 16.5f, y = 8f, triggerXMin = 15.5f, triggerXMax = 17.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.25f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f, trollHopOffsetX = -1.6f, trollHopOffsetY = 0f),
  )

  private fun level82(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 82,
    title = "ALL DOORS LIE",
    subtitle = "FIND THE HIDDEN PLATE",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 15, 5) +
      tileCol(17, 1, 6),
    ghostWalls = listOf(GhostWall(id = 1, x = 17f, y = 7f, width = 1, height = 2)),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 6.0f, baseY = 9f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = 11.0f, baseY = 9f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.0f),
      DecoyDoor(id = 3, baseX = 7.0f, baseY = 5f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 4, baseX = 13.0f, baseY = 5f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 18.5f, y = 8.0f, revealsHiddenDoor = true, hidden = true, revealsPopup = "TRUE EXIT!"),
    ),
    door = FinishDoor(baseX = 2.5f, baseY = 5f, hiddenUntilDecoyId = 1, requiredSwitchId = 1),
  )

  private fun level83(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 83,
    title = "ZERO TRUST",
    subtitle = "NOTHING STAYS PUT",
    tiles = buildGroundRange(1, 3, 9) +
      buildGroundRange(18, 20, 9),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 4.2f, y = 8.4f, width = 1.8f, vanishDelay = 0.34f, respawnDelay = 1.8f),
    ),
    fakeSafe = listOf(FakeSafePlatform(id = 1, x = 7.2f, y = 8.2f, width = 1.8f)),
    reactive = listOf(
      ReactivePlatform(id = 1, startX = 7.2f, startY = 6.2f, targetX = 7.2f, targetY = 6.6f, width = 2.0f, behavior = ReactiveBehavior.SCARE_DIP, triggerRadius = 2.2f, speed = 8f, message = "HOLD!"),
      ReactivePlatform(id = 2, startX = 10.6f, startY = 7.4f, targetX = 12.2f, targetY = 7.4f, width = 2.2f, behavior = ReactiveBehavior.SHY_SLIDE, triggerRadius = 2.6f, speed = 7f, message = "OPE!"),
      ReactivePlatform(id = 3, startX = 14.8f, startY = 8.0f, targetX = 14.8f, targetY = 8.4f, width = 2.0f, behavior = ReactiveBehavior.SCARE_DIP, triggerRadius = 2.2f, speed = 8f, message = "OK!"),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 9f),
  )

  private fun level84(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 84,
    title = "MIRROR SWITCH",
    subtitle = "FLIPPED DILEMMA",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(4, 9, 5) +
      buildPlatformRow(12, 17, 5),
    envZones = listOf(
      EnvZone(id = 1, xMin = 3.0f, xMax = 18.0f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "REVERSED!"),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 6.0f, y = 4.0f, targetGateId = 1, disarmsRusherIds = listOf(1), revealsPopup = "SAFE!"),
      SwitchPlate(id = 2, x = 14.5f, y = 4.0f, targetGateId = 1, revealsPopup = "TRAP!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.8f, y = 7f, heightTiles = 2)),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.5f, startY = 8f, targetX = 9.0f, targetY = 8f, triggerXMin = 12.0f, triggerXMax = 16.0f, speed = 11.2f, armed = true),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 9f, requiredSwitchId = 1),
  )

  private fun level85(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 85,
    title = "GRAVITY SHIFT",
    subtitle = "THREE ZONES, ONE RUN",
    tiles = buildGroundRange(1, 6, 9) +
      buildGroundRange(9, 13, 9) +
      buildGroundRange(16, 20, 9),
    envZones = listOf(
      EnvZone(id = 1, xMin = 2.5f, xMax = 8.0f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT!"),
      EnvZone(id = 2, xMin = 13.5f, xMax = 19.5f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICE!"),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 6.0f, y = 1f, inverted = true),
      StaticSpike(x = 11.0f, y = 8f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 17.2f, y = 8f, triggerXMin = 16.2f, triggerXMax = 18.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.25f),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 9f),
  )

  private fun level86(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 86,
    title = "GHOST GALLERY",
    subtitle = "FIVE FALSE WALLS",
    tiles = buildGroundRange(1, 20, 9) +
      tileCol(4, 1, 6) +
      tileCol(7, 1, 6) +
      tileCol(10, 1, 6) +
      tileCol(13, 1, 6) +
      tileCol(16, 1, 6),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 4f, y = 7f, width = 1, height = 2),
      GhostWall(id = 2, x = 7f, y = 7f, width = 1, height = 2),
      GhostWall(id = 3, x = 10f, y = 7f, width = 1, height = 2),
      GhostWall(id = 4, x = 13f, y = 7f, width = 1, height = 2),
      GhostWall(id = 5, x = 16f, y = 7f, width = 1, height = 2),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 5.5f, y = 8f, triggerXMin = 4.6f, triggerXMax = 6.6f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.26f),
      HiddenSpikeTrap(id = 2, x = 11.5f, y = 8f, triggerXMin = 10.6f, triggerXMax = 12.6f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.26f),
      HiddenSpikeTrap(id = 3, x = 14.5f, y = 8f, triggerXMin = 13.6f, triggerXMax = 15.6f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.26f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level87(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 87,
    title = "SPRING FEVER",
    subtitle = "BOUNCE BETWEEN TEETH",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(7, 9, 9) +
      buildGroundRange(12, 14, 9) +
      buildGroundRange(17, 20, 9),
    springs = listOf(
      SpringPad(id = 1, x = 3.2f, y = 8.0f, bounceSpeed = -19.0f),
      SpringPad(id = 2, x = 8.0f, y = 8.0f, bounceSpeed = -19.0f),
      SpringPad(id = 3, x = 13.0f, y = 8.0f, bounceSpeed = -19.0f),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 6.0f, y = 1f, inverted = true),
      StaticSpike(x = 11.0f, y = 1f, inverted = true),
      StaticSpike(x = 16.0f, y = 1f, inverted = true),
    ),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 10.5f, startY = 1f, triggerXMin = 9.5f, triggerXMax = 12.0f, triggerYMax = 9.5f, groundStopY = 8f, confettiOnly = true),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level88(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 88,
    title = "TIME FREEZE",
    subtitle = "PATIENCE PAYS",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(9, 13, 9) +
      buildGroundRange(17, 20, 9),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 6f, startY = 9f, targetX = 6f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 5.2f, triggerXMax = 8.6f, speed = 8.0f, returnAfterDelay = 1.2f),
      SlidingFloorTrap(id = 2, startX = 14f, startY = 9f, targetX = 14f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 13.2f, triggerXMax = 16.6f, speed = 8.0f, returnAfterDelay = 1.2f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 10.5f, y = 8f, triggerXMin = 9.5f, triggerXMax = 11.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.52f),
      HiddenSpikeTrap(id = 2, x = 12.0f, y = 8f, triggerXMin = 11.0f, triggerXMax = 13.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.58f),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 9f),
  )

  private fun level89(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 89,
    title = "RUNAWAY EXIT",
    subtitle = "CHASE IT BACK",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(5, 16, 6),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 12.0f, baseY = 9f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 3.5f),
      DecoyDoor(id = 2, baseX = 17.5f, baseY = 9f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = -3.0f, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 9.5f, y = 8f, triggerXMin = 8.5f, triggerXMax = 10.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    door = FinishDoor(baseX = 3.0f, baseY = 9f, hiddenUntilDecoyId = 2, trollHopOffsetX = 2.0f, trollHopOffsetY = -3.0f),
  )

  private fun level90(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 90,
    title = "SPECIAL TRIAL",
    subtitle = "WORLD 9 FINALE",
    tiles = buildGroundRange(1, 8, 9) +
      buildGroundRange(11, 20, 9) +
      buildPlatformRow(4, 15, 4) +
      tileCol(14, 1, 1),
    envZones = listOf(
      EnvZone(id = 1, xMin = 3.5f, xMax = 10.5f, yMin = 1.0f, yMax = 4.5f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT!"),
      EnvZone(id = 2, xMin = 11.0f, xMax = 17.5f, yMin = 6.5f, yMax = 9.5f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICE!"),
    ),
    ghostWalls = listOf(GhostWall(id = 1, x = 14f, y = 2f, width = 1, height = 2)),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 6.2f, baseY = 9f, trollKind = CheckpointTroll.FAKE_SPRING)),
    switches = listOf(SwitchPlate(id = 1, x = 11.0f, y = 3.0f, targetGateId = 1, disarmsSlidingFloorIds = listOf(1), revealsPopup = "NICE!")),
    gates = listOf(GateBarrier(id = 1, x = 16.5f, y = 7f, heightTiles = 2)),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 8.5f, startY = 9f, targetX = 8.5f, targetY = 12.2f, width = 2.5f, height = 3f, triggerXMin = 7.8f, triggerXMax = 11.0f, speed = 10.5f, vanishWhenDone = true, armed = true),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 13.5f, y = 8f, triggerXMin = 12.5f, triggerXMax = 14.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.30f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f, requiredSwitchId = 1, trollHopOffsetX = -1.5f, secondHopOffsetX = 1.5f, secondHopOffsetY = 0f),
  )
}
