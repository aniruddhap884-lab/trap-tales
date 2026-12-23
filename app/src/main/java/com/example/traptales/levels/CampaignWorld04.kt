package com.example.traptales.levels

import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.JumpTogglePlatform
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 4 — MOVEMENT & TIMING DECEPTION (Levels 31–40)
 * Every jump, pause, sprint, or delayed fuse turns player habits against them.
 */
object CampaignWorld04 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    31 -> level31(replayVariant)
    32 -> level32(replayVariant)
    33 -> level33(replayVariant)
    34 -> level34(replayVariant)
    35 -> level35(replayVariant)
    36 -> level36(replayVariant)
    37 -> level37(replayVariant)
    38 -> level38(replayVariant)
    39 -> level39(replayVariant)
    else -> level40(replayVariant)
  }

  private fun level31(v: Int): LevelDefinition = chamberLevel(
    id = 31,
    title = "JUMP FLIP",
    subtitle = "Each jump flips reality between solid and phantom sky.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(16, 20, 9),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 5.5f, y = 8f, width = 2.5f, startSolid = true),
      JumpTogglePlatform(id = 2, x = if (v == 1) 8.8f else 9.0f, y = 7f, width = 2.5f, startSolid = false),
      JumpTogglePlatform(id = 3, x = 12.5f, y = 8f, width = 2.5f, startSolid = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level32(v: Int): LevelDefinition = chamberLevel(
    id = 32,
    title = "DON'T JUMP TWICE",
    subtitle = "Jumping near the green ledge blasts it out of reach.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(14, 20, 9),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = if (v == 2) 7.2f else 7.5f,
        startY = 8f,
        targetX = if (v == 2) 7.2f else 7.5f,
        targetY = 4.5f,
        width = 3.0f,
        behavior = ReactiveBehavior.SLIDE_ON_JUMP,
        triggerRadius = 3.2f,
        speed = 9f,
        message = "TOO JUMPY!",
      ),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 11f, y = 8f, width = 2.5f, vanishDelay = 0.55f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level33(v: Int): LevelDefinition = chamberLevel(
    id = 33,
    title = "STALKER PLATFORM",
    subtitle = "It's terrified of you. Chase it across the void.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(15, 20, 9),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = 6f,
        startY = 8f,
        endX = 11.5f,
        endY = 8f,
        width = 3.0f,
        speed = 6.5f,
        runsAwayFromPlayer = true,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 16.2f else 16.5f, y = 8f, activationDelay = 0.2f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level34(v: Int): LevelDefinition = chamberLevel(
    id = 34,
    title = "FREEZE FRAME",
    subtitle = "The ferry stops dead whenever you stand still.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(16, 20, 9),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = 5.5f,
        startY = 8f,
        endX = 12.5f,
        endY = 8f,
        width = 3.0f,
        speed = 3.8f,
        pausesWhenPlayerStill = true,
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 16.5f else 17f, y = 8f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level35(v: Int): LevelDefinition = chamberLevel(
    id = 35,
    title = "TURBO TRAP",
    subtitle = "Super speed sounds fun until there's a spike in your landing zone.",
    tiles = dedupeTiles(
      buildGroundRange(1, 9, 9),
      buildGroundRange(12, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 1) 5.5f else 5f,
        y = 8f,
        targetGateId = 1,
        triggersEnvTwist = EnvTwist.SUPER_SPEED,
        twistDuration = 4.2f,
        revealsPopup = "TURBO!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 14.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level36(v: Int): LevelDefinition = chamberLevel(
    id = 36,
    title = "REVERSE BACKFLIP",
    subtitle = "This spring hates forward momentum.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(2, 8, 4),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 12f else 12.5f, y = 8f, bounceSpeed = -20.5f, bounceVx = -11f),
    ),
    door = FinishDoor(baseX = 4f, baseY = 3f),
  )

  private fun level37(v: Int): LevelDefinition = chamberLevel(
    id = 37,
    title = "DELAYED BETRAYAL",
    subtitle = "Every trap waits 0.45s before firing. Keep moving.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(10, 13, 9),
      buildGroundRange(15, 20, 9),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 7f,
        startY = 9f,
        targetX = 7f,
        targetY = 12f,
        width = 3f,
        height = 3f,
        triggerXMin = 6.8f,
        triggerXMax = 10.2f,
        activationDelay = 0.45f,
        returnAfterDelay = 1.0f,
        message = "TOO SLOW!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = if (v == 1) 11.2f else 11.5f,
        y = 8f,
        activationDelay = 0.45f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level38(v: Int): LevelDefinition = chamberLevel(
    id = 38,
    title = "VANISHING RHYTHM",
    subtitle = "Hop fast over crumbling sky, then walk gently once you land.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(13, 20, 9),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 5.5f, y = 8.5f, width = 2.5f, vanishDelay = 0.42f),
      DisappearingPlatform(id = 2, x = if (v == 2) 9.2f else 9.5f, y = 8f, width = 2.5f, vanishDelay = 0.42f),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = 19.75f,
        startY = 8f,
        targetX = 13f,
        targetY = 8f,
        triggerXMin = 13.5f,
        triggerXMax = 17.5f,
        triggerOnJump = true,
        speed = 11.5f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level39(v: Int): LevelDefinition = chamberLevel(
    id = 39,
    title = "FALLING BAIT",
    subtitle = "Wait for the falling block to plug the spikes below.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(7, 10, 10),
      buildGroundRange(11, 20, 9),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 7f, y = 9f),
      StaticSpike(x = 8f, y = 9f),
      StaticSpike(x = 9f, y = 9f),
      StaticSpike(x = 10f, y = 9f),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = if (v == 1) 7.8f else 7.5f,
        startY = 1f,
        width = 2.0f,
        height = 1.0f,
        triggerXMin = 5.8f,
        triggerXMax = 10.5f,
        triggerYMax = 10f,
        groundStopY = 8f,
        warnDelay = 0.22f,
        safeAfterLand = true,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level40(v: Int): LevelDefinition = chamberLevel(
    id = 40,
    title = "TIMING FINALE",
    subtitle = "World 4 Exam: Pace the ferry, flip the air block, double-tap the exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(15, 20, 9),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = 5f,
        startY = 8f,
        endX = 9.5f,
        endY = 8f,
        width = 2.5f,
        speed = 3.5f,
        pausesWhenPlayerStill = true,
      ),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = if (v == 2) 12.0f else 12.2f, y = 7.5f, width = 2.2f, startSolid = false),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.AFTER_FAKE_LOCK),
  )
}
