package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.StaticSpike

/**
 * World 4: TIME AND MOTION (Levels 31–40)
 * Delayed spikes, returning slabs, rushing spike-blocks, moving platforms, and crumbling chains.
 */
object CampaignWorld04 {
  fun build(id: Int, variant: Int = 0): LevelDefinition = when (id) {
    31 -> level31(variant)
    32 -> level32(variant)
    33 -> level33(variant)
    34 -> level34(variant)
    35 -> level35(variant)
    36 -> level36(variant)
    37 -> level37(variant)
    38 -> level38(variant)
    39 -> level39(variant)
    40 -> level40(variant)
    else -> error("CampaignWorld04 does not contain level $id")
  }

  private fun level31(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 31,
    title = "SLOW BITE",
    subtitle = "THEY WAIT FOR YOU",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(6, 9, 6) +
      buildPlatformRow(13, 16, 6),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 6.5f, y = 8f, triggerXMin = 5.5f, triggerXMax = 7.8f, triggerYMin = 6.6f, triggerYMax = 9.5f, activationDelay = 0.36f),
      HiddenSpikeTrap(id = 2, x = 11.0f, y = 8f, triggerXMin = 10.0f, triggerXMax = 12.2f, triggerYMin = 6.6f, triggerYMax = 9.5f, activationDelay = 0.42f),
      HiddenSpikeTrap(id = 3, x = 15.0f, y = 8f, triggerXMin = 14.0f, triggerXMax = 16.2f, triggerYMin = 6.6f, triggerYMax = 9.5f, activationDelay = 0.38f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 8f),
  )

  private fun level32(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 32,
    title = "RETURNING SLAB",
    subtitle = "WAIT FOR IT BACK",
    tiles = buildGroundRange(1, 6, 9) +
      buildGroundRange(10, 14, 9) +
      buildGroundRange(17, 20, 9),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1, startX = 7f, startY = 9f, targetX = 7f, targetY = 12.0f,
        width = 3f, height = 3f, triggerXMin = 6.0f, triggerXMax = 9.5f,
        speed = 10f, returnAfterDelay = 1.0f, message = "BRB!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 12f, y = 8f, triggerXMin = 11f, triggerXMax = 13.2f, triggerYMin = 6.6f, triggerYMax = 9.5f, activationDelay = 0.32f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 8f),
  )

  private fun level33(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 33,
    title = "CROSSFIRE",
    subtitle = "JUMP THE RUSH",
    tiles = buildGroundRange(1, 10, 9) +
      buildGroundRange(13, 20, 9) +
      buildPlatformRow(7, 9, 6),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.6f, startY = 8f, targetX = 4.0f, targetY = 8f, triggerXMin = 6.0f, triggerXMax = 12.0f, speed = 11.2f),
    ),
    staticSpikes = listOf(StaticSpike(x = 8f, y = 5f)),
    door = FinishDoor(baseX = 18.0f, baseY = 8f),
  )

  private fun level34(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 34,
    title = "VANISH RHYTHM",
    subtitle = "KEEP MOVING",
    tiles = buildGroundRange(1, 3, 9) +
      buildGroundRange(18, 20, 9),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 4.5f, y = 8.5f, width = 2f, vanishDelay = 0.38f, respawnDelay = 1.9f),
      DisappearingPlatform(id = 2, x = 7.8f, y = 7.5f, width = 2f, vanishDelay = 0.32f, respawnDelay = 1.9f),
      DisappearingPlatform(id = 3, x = 11.1f, y = 6.5f, width = 2f, vanishDelay = 0.36f, respawnDelay = 1.9f),
      DisappearingPlatform(id = 4, x = 14.5f, y = 7.8f, width = 2f, vanishDelay = 0.40f, respawnDelay = 1.9f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level35(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 35,
    title = "DUAL SHUTTLES",
    subtitle = "MIND THE GAP",
    tiles = buildGroundRange(1, 4, 9) +
      buildGroundRange(17, 20, 9) +
      buildGroundRange(5, 16, 10),
    staticSpikes = (5..16 step 2).map { StaticSpike(x = it.toFloat(), y = 9f) },
    moving = listOf(
      MovingPlatform(id = 1, startX = 5.0f, startY = 7.2f, endX = 9.5f, endY = 7.2f, width = 2.2f, speed = 2.8f),
      MovingPlatform(id = 2, startX = 14.0f, startY = 5.6f, endX = 10.0f, endY = 5.6f, width = 2.2f, speed = 3.2f),
    ),
    door = FinishDoor(baseX = 18.6f, baseY = 8f),
  )

  private fun level36(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 36,
    title = "WAIT FOR IT",
    subtitle = "FALLING STEPS",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(16, 20, 9),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 6.5f, startY = 1f, width = 2f, height = 1f, triggerXMin = 4.2f, triggerXMax = 8.0f, triggerYMax = 10f, groundStopY = 8.5f, safeAfterLand = true),
      FallingBlockTrap(id = 2, startX = 10.0f, startY = 1f, width = 2f, height = 1f, triggerXMin = 7.5f, triggerXMax = 11.5f, triggerYMax = 10f, groundStopY = 7.5f, safeAfterLand = true),
      FallingBlockTrap(id = 3, startX = 13.5f, startY = 1f, width = 2f, height = 1f, triggerXMin = 11.0f, triggerXMax = 15.0f, triggerYMax = 10f, groundStopY = 8.5f, safeAfterLand = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level37(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 37,
    title = "CHASE LINE",
    subtitle = "OUTRUN THE BLOCK",
    tiles = buildGroundRange(1, 20, 9) +
      buildPlatformRow(6, 8, 6) +
      buildPlatformRow(13, 15, 6),
    spawnX = 2.8f,
    rushers = listOf(
      RushingHazard(id = 1, startX = 1.1f, startY = 8f, targetX = 17.5f, targetY = 8f, triggerXMin = 4.0f, triggerXMax = 16.0f, speed = 8.2f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 10.5f, y = 8f, triggerXMin = 9.5f, triggerXMax = 11.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.28f),
    ),
    door = FinishDoor(baseX = 19.0f, baseY = 8f),
  )

  private fun level38(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 38,
    title = "ELEVATOR RUSH",
    subtitle = "UP, THEN DUCK",
    tiles = buildGroundRange(1, 6, 9) +
      buildPlatformRow(11, 20, 4) +
      buildGroundRange(15, 20, 9),
    moving = listOf(
      MovingPlatform(id = 1, startX = 7.0f, startY = 8.5f, endX = 7.0f, endY = 4.2f, width = 2.6f, speed = 2.8f),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.6f, startY = 3f, targetX = 10.0f, targetY = 3f, triggerXMin = 11.0f, triggerXMax = 16.5f, triggerYMin = 1f, triggerYMax = 4.8f, speed = 11.0f),
    ),
    door = FinishDoor(baseX = 18.0f, baseY = 3f),
  )

  private fun level39(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 39,
    title = "ICE TIMING",
    subtitle = "SLIDE AND WAIT",
    tiles = buildGroundRange(1, 7, 9) +
      buildGroundRange(11, 20, 9) +
      buildPlatformRow(12, 14, 6),
    envZones = listOf(
      EnvZone(id = 1, xMin = 3.0f, xMax = 19.0f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICE FLOOR!"),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 8f, startY = 9f, targetX = 8f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 7.0f, triggerXMax = 10.5f, speed = 9.5f, returnAfterDelay = 0.9f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 15.5f, y = 8f, triggerXMin = 14.5f, triggerXMax = 16.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.30f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level40(@Suppress("UNUSED_PARAMETER") v: Int) = chamberLevel(
    id = 40,
    title = "CLOCKWORK PIT",
    subtitle = "WORLD 4 FINALE",
    tiles = buildGroundRange(1, 5, 9) +
      buildGroundRange(9, 12, 9) +
      buildGroundRange(16, 20, 9) +
      buildPlatformRow(10, 12, 6),
    checkpoints = listOf(CheckpointFlag(id = 1, baseX = 10.5f, baseY = 8f, trollKind = CheckpointTroll.NORMAL)),
    slidingFloors = listOf(
      SlidingFloorTrap(id = 1, startX = 6f, startY = 9f, targetX = 6f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 5.2f, triggerXMax = 8.5f, speed = 10f, returnAfterDelay = 0.95f),
      SlidingFloorTrap(id = 2, startX = 13f, startY = 9f, targetX = 13f, targetY = 12.0f, width = 3f, height = 3f, triggerXMin = 12.2f, triggerXMax = 15.5f, speed = 10.5f, returnAfterDelay = 0.9f),
    ),
    rushers = listOf(
      RushingHazard(id = 1, startX = 19.6f, startY = 8f, targetX = 11f, targetY = 8f, triggerXMin = 12.5f, triggerXMax = 16.5f, speed = 11.2f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 16.8f, y = 8f, triggerXMin = 15.8f, triggerXMax = 17.8f, triggerYMin = 6.5f, triggerYMax = 9.5f, activationDelay = 0.34f),
    ),
    door = FinishDoor(baseX = 18.0f, baseY = 8f, trollHopOffsetX = -1.6f, trollHopOffsetY = 0f),
  )
}
