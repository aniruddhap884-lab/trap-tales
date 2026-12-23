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
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * World 2: ENVIRONMENTAL DECEPTION (Levels 11–20)
 * Fake walls, reactive geometry, lying signs, and unexpected physics twist zones.
 */
object CampaignWorld02 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    11 -> level11(variant)
    12 -> level12(variant)
    13 -> level13(variant)
    14 -> level14(variant)
    15 -> level15(variant)
    16 -> level16(variant)
    17 -> level17(variant)
    18 -> level18(variant)
    19 -> level19(variant)
    20 -> level20(variant)
    else -> error("CampaignWorld02 does not contain level $id")
  }

  private fun level11(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 11,
    title = "SHY BRIDGE",
    subtitle = "IT MOVES AWAY",
    tiles = buildGroundRange(1, 6, 9) +
      buildGroundRange(15, 20, 9) +
      buildPlatformRow(10, 12, 5),
    reactive = listOf(
      ReactivePlatform(
        id = 1, startX = 9f, startY = 8f, targetX = 11.5f, targetY = 8f,
        width = 3f, behavior = ReactiveBehavior.SHY_SLIDE, triggerRadius = 3.2f, speed = 7f, message = "NOPE!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 16.2f, y = 8f, triggerXMin = 15.2f, triggerXMax = 17.5f, triggerYMin = 6.5f, triggerYMax = 9.5f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 9f),
  )

  private fun level12(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 12,
    title = "FALSE WALL",
    subtitle = "WALK RIGHT THROUGH",
    tiles = buildGroundRange(1, 20, 9) +
      tileCol(10, 1, 6) +
      buildPlatformRow(6, 9, 6),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 10f, y = 7f, width = 1, height = 2),
      GhostWall(id = 2, x = 15f, y = 7f, width = 1, height = 2),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 8f, y = 5f),
      StaticSpike(x = 13f, y = 8f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 17f, y = 8f, triggerXMin = 16f, triggerXMax = 18.2f, triggerYMin = 6.5f, triggerYMax = 9.5f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level13(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 13,
    title = "MIRROR RUN",
    subtitle = "LEFT IS RIGHT",
    tiles = buildGroundRange(1, 7, 9) +
      buildGroundRange(10, 13, 9) +
      buildGroundRange(16, 20, 9) +
      buildPlatformRow(11, 13, 6),
    envZones = listOf(
      EnvZone(id = 1, xMin = 4.2f, xMax = 16.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "CONTROLS FLIPPED!"),
    ),
    staticSpikes = listOf(StaticSpike(x = 12f, y = 8f)),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 17.2f, y = 8f, triggerXMin = 16.2f, triggerXMax = 18.4f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.2f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 9f),
  )

  private fun level14(v: Int) = chamberLevel(
    id = 14,
    title = "SLIPPERY SLOPE",
    subtitle = "WATCH YOUR BRAKES",
    tiles = buildGroundRange(1, 9, 9) +
      buildGroundRange(12, 20, 9) +
      buildPlatformRow(6, 10, 7) +
      tileRect(14, 15, 7, 8),
    envZones = listOf(
      EnvZone(id = 1, xMin = 3.5f, xMax = 19.0f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICY FLOOR!"),
    ),
    staticSpikes = listOf(StaticSpike(x = 16f, y = 8f)),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v % 2 == 0) 8f else 7f, y = 8f, triggerXMin = 6.5f, triggerXMax = 9.2f, triggerYMin = 6.8f, triggerYMax = 9.5f, activationDelay = 0.22f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 9f),
  )

  private fun level15(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 15,
    title = "FLOAT TRAP",
    subtitle = "CEILING HAS TEETH",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(9, 13, 9) +
      buildGroundRange(17, 20, 9) +
      buildPlatformRow(6, 8, 7) +
      buildPlatformRow(14, 16, 6),
    envZones = listOf(
      EnvZone(id = 1, xMin = 3.0f, xMax = 19.0f, twist = EnvTwist.LOW_GRAVITY, bannerText = "LOW GRAVITY!"),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 6f, y = 1f, inverted = true),
      StaticSpike(x = 10f, y = 1f, inverted = true),
      StaticSpike(x = 15f, y = 1f, inverted = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 9f),
  )

  private fun level16(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 16,
    title = "FAKE ELEVATOR",
    subtitle = "GOING DOWN... THEN UP",
    tiles = buildGroundRange(1, 6, 9) +
      buildPlatformRow(12, 20, 4) +
      buildGroundRange(15, 20, 9),
    reactive = listOf(
      ReactivePlatform(
        id = 1, startX = 7.5f, startY = 8f, targetX = 7.5f, targetY = 4.2f,
        width = 3f, behavior = ReactiveBehavior.ELEVATOR_TEASE, triggerRadius = 3.0f, speed = 7.2f, message = "WHEEE!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 15f, y = 3f, triggerXMin = 14f, triggerXMax = 16.5f, triggerYMin = 1f, triggerYMax = 4.5f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 4f),
  )

  private fun level17(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 17,
    title = "SCARY STEP",
    subtitle = "TWO FLINCH, ONE FALLS",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(17, 20, 9),
    reactive = listOf(
      ReactivePlatform(
        id = 1, startX = 5.5f, startY = 8f, targetX = 5.5f, targetY = 8.45f,
        width = 2.2f, behavior = ReactiveBehavior.SCARE_DIP, triggerRadius = 2.4f, speed = 8f, message = "WHOA!",
      ),
      ReactivePlatform(
        id = 2, startX = 13.0f, startY = 8f, targetX = 13.0f, targetY = 8.45f,
        width = 2.2f, behavior = ReactiveBehavior.SCARE_DIP, triggerRadius = 2.4f, speed = 8f, message = "SAFE!",
      ),
    ),
    fakeSafe = listOf(FakeSafePlatform(id = 1, x = 9.2f, y = 7.5f, width = 2.2f)),
    disappearing = listOf(DisappearingPlatform(id = 1, x = 9.2f, y = 5.5f, width = 2.2f, vanishDelay = 0.6f, respawnDelay = 1.8f)),
    door = FinishDoor(baseX = 18.5f, baseY = 9f),
  )

  private fun level18(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 18,
    title = "SIGNPOST LIES",
    subtitle = "IGNORE THE ARROWS",
    tiles = buildGroundRange(1, 20, 9) +
      tileCol(5, 1, 6) +
      buildPlatformRow(8, 13, 6) +
      tileCol(14, 1, 6),
    ghostWalls = listOf(GhostWall(id = 1, x = 5f, y = 7f, width = 1, height = 2)),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 17.5f, baseY = 9f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = -2.2f, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 11f, y = 8f, triggerXMin = 10f, triggerXMax = 12.2f, triggerYMin = 6.5f, triggerYMax = 9.5f, armed = false),
    ),
    decor = listOf(
      DecorProp(7f, 8f, DecorKind.SIGN_RIGHT, flipsOnApproach = true),
      DecorProp(12f, 5f, DecorKind.SIGN_UP, flipsOnApproach = true),
    ),
    door = FinishDoor(baseX = 2.8f, baseY = 9f, hiddenUntilDecoyId = 1),
  )

  private fun level19(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 19,
    title = "DUAL TWIST",
    subtitle = "FLOAT THEN FLIP",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(8, 12, 9) +
      buildGroundRange(15, 20, 9) +
      buildPlatformRow(5, 8, 6),
    envZones = listOf(
      EnvZone(id = 1, xMin = 2.5f, xMax = 10.0f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT ZONE"),
      EnvZone(id = 2, xMin = 10.5f, xMax = 19.5f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "FLIP ZONE"),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 12f, startY = 9f, targetX = 12f, targetY = 12.2f,
        width = 3f, height = 3f, triggerXMin = 11.4f, triggerXMax = 14.5f,
        speed = 9f, vanishWhenDone = true,
      ),
    ),
    staticSpikes = listOf(StaticSpike(x = 9.5f, y = 1f, inverted = true)),
    door = FinishDoor(baseX = 18.6f, baseY = 9f),
  )

  private fun level20(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 20,
    title = "MIRAGE HALL",
    subtitle = "WORLD 2 FINALE",
    tiles = buildGroundRange(1, 6, 9) +
      buildGroundRange(9, 13, 9) +
      buildGroundRange(16, 20, 9) +
      tileCol(11, 1, 6) +
      buildPlatformRow(4, 8, 6),
    envZones = listOf(
      EnvZone(id = 1, xMin = 12.0f, xMax = 19.5f, twist = EnvTwist.LOW_FRICTION, bannerText = "SLIPPERY!"),
    ),
    ghostWalls = listOf(GhostWall(id = 1, x = 11f, y = 7f, width = 1, height = 2)),
    switches = listOf(
      SwitchPlate(id = 1, x = 5.5f, y = 5.0f, targetGateId = 1, triggersFallingId = 1, revealsPopup = "BRIDGE!"),
    ),
    gates = listOf(GateBarrier(id = 1, x = 16.2f, y = 7f, heightTiles = 2)),
    falling = listOf(
      FallingBlockTrap(
        id = 1, startX = 14f, startY = 1f, width = 2f, height = 1f,
        triggerXMin = 13f, triggerXMax = 16f, triggerYMax = 9.5f, groundStopY = 9f,
        triggeredByExternal = true, safeAfterLand = true,
      ),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1, startX = 6.5f, startY = 8.5f, targetX = 7.4f, targetY = 8.5f,
        width = 2f, behavior = ReactiveBehavior.SHY_SLIDE, triggerRadius = 2.6f, speed = 5.5f, message = "Eek!",
      ),
    ),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 10.0f, baseY = 9f, trollKind = CheckpointTroll.NORMAL)),
    door = FinishDoor(baseX = 18.4f, baseY = 9f, trollHopOffsetX = -1.2f, trollHopOffsetY = 0f),
  )
}
