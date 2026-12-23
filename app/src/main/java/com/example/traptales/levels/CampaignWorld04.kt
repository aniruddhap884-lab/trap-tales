package com.example.traptales.levels

import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.JumpTogglePlatform
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike

/**
 * WORLD 4 — JUMP TROLL (Levels 31–40)
 * Jump-toggle floors, jump-triggered spikes/crushers, heavy boots, and deceptive landings.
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
    title = "JUMPING IS ILLEGAL",
    subtitle = "Walk calmly. The floor hates hoppers.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 5f, y = 8f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = 9f,
        y = 8f,
        triggerXMin = 7.5f,
        triggerXMax = 10.8f,
        triggerOnJump = true,
      ),
      HiddenSpikeTrap(
        id = 2,
        x = if (v == 1) 14f else 13f,
        y = 8f,
        triggerXMin = 12.0f,
        triggerXMax = 16.0f,
        triggerOnJump = true,
      ),
    ),
    decor = listOf(
      DecorProp(x = 7f, y = 8f, kind = DecorKind.SIGN_SKULL, behavior = DecorBehavior.STATIC),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level32(v: Int): LevelDefinition = chamberLevel(
    id = 32,
    title = "BLINKING BRIDGES",
    subtitle = "Every jump swaps what's solid and what's air.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(17, 20, 6),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 5.5f, y = 8.5f, width = 2.5f, startSolid = true),
      JumpTogglePlatform(id = 2, x = 9.5f, y = 7.5f, width = 2.5f, startSolid = false),
      JumpTogglePlatform(id = 3, x = 13.5f, y = 6.5f, width = 2.5f, startSolid = true),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 17.5f else 17f, y = 5f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 5f),
  )

  private fun level33(v: Int): LevelDefinition = chamberLevel(
    id = 33,
    title = "LOOK UP FIRST",
    subtitle = "Not every green spring is your friend.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(6, 13, 3),
      buildPlatformRow(16, 20, 5),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 7f, y = 4f, inverted = true),
      StaticSpike(x = 8f, y = 4f, inverted = true),
      StaticSpike(x = 9f, y = 4f, inverted = true),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 7.5f, y = 8f),
      SpringPad(id = 2, x = if (v == 1) 14.5f else 15f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 4f),
  )

  private fun level34(v: Int): LevelDefinition = chamberLevel(
    id = 34,
    title = "DODGING LEDGES",
    subtitle = "The platforms flinch every time you jump.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(17, 20, 7),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 6f,
        startY = 8f,
        targetX = 8f,
        targetY = 8f,
        width = 2.5f,
        behavior = ReactiveBehavior.SLIDE_ON_JUMP,
        triggerRadius = 4.0f,
        speed = 7.5f,
        message = "SYKE!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 11.5f,
        startY = 7.5f,
        targetX = 13.5f,
        targetY = 7.5f,
        width = 2.5f,
        behavior = ReactiveBehavior.SLIDE_ON_JUMP,
        triggerRadius = 4.0f,
        speed = 7.5f,
        message = "OVER HERE!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 17.5f else 17f, y = 6f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 6f),
  )

  private fun level35(v: Int): LevelDefinition = chamberLevel(
    id = 35,
    title = "CEILING REACTS",
    subtitle = "Jumping shakes loose the bricks overhead.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 7f,
        startY = 1f,
        triggerXMin = 5.5f,
        triggerXMax = 8.8f,
        triggerYMax = 10f,
        groundStopY = 8f,
        triggerOnJump = true,
        warnDelay = 0.16f,
      ),
      FallingBlockTrap(
        id = 2,
        startX = 11f,
        startY = 1f,
        triggerXMin = 9.8f,
        triggerXMax = 12.8f,
        triggerYMax = 10f,
        groundStopY = 8f,
        triggerOnJump = true,
        warnDelay = 0.16f,
      ),
      FallingBlockTrap(
        id = 3,
        startX = if (v == 1) 15f else 14f,
        startY = 1f,
        triggerXMin = 13.5f,
        triggerXMax = 16.8f,
        triggerYMax = 10f,
        groundStopY = 8f,
        triggerOnJump = true,
        warnDelay = 0.16f,
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level36(v: Int): LevelDefinition = chamberLevel(
    id = 36,
    title = "HEAVY BOOTS",
    subtitle = "Suddenly your legs weigh a ton.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(7, 9, 8),
      buildGroundRange(10, 12, 7),
      buildGroundRange(13, 15, 6),
      buildGroundRange(16, 20, 6),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 5.5f, xMax = 16.0f, twist = EnvTwist.HIGH_GRAVITY, bannerText = "HEAVY BOOTS!"),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 17f else 16.5f, y = 5f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 5f),
  )

  private fun level37(v: Int): LevelDefinition = chamberLevel(
    id = 37,
    title = "BUSH CATAPULT",
    subtitle = "Touch the bush, steer right, dodge the ceiling.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(7, 9, 2),
      buildPlatformRow(13, 19, 5),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 8f, y = 3f, inverted = true),
      StaticSpike(x = if (v == 1) 14f else 13f, y = 8f),
    ),
    decor = listOf(
      DecorProp(x = 8f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE, popupText = "BOTANY BOOST!"),
    ),
    door = FinishDoor(baseX = 18f, baseY = 4f),
  )

  private fun level38(v: Int): LevelDefinition = chamberLevel(
    id = 38,
    title = "PARANOID HOP",
    subtitle = "Only the floor-jumpers trigger the trap.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(10, 20, 9),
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
        triggerXMin = 6.2f,
        triggerXMax = 10.2f,
        triggerOnJump = true,
        returnAfterDelay = 1.0f,
        message = "SAID DON'T JUMP!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 13f, y = 8f),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = 19.8f,
        startY = 7f,
        targetX = if (v == 2) 13.5f else 14f,
        targetY = 7f,
        triggerXMin = 11.5f,
        triggerXMax = 14.5f,
        triggerOnJump = true,
        speed = 9.5f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level39(v: Int): LevelDefinition = chamberLevel(
    id = 39,
    title = "PHANTOM STAIRS",
    subtitle = "Jump into empty air and trust the rhythm.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(17, 20, 4),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 5.5f, y = 8.0f, width = 2.5f, startSolid = false),
      JumpTogglePlatform(id = 2, x = 9.5f, y = 6.5f, width = 2.5f, startSolid = true),
      JumpTogglePlatform(id = 3, x = 13.5f, y = 5.0f, width = 2.5f, startSolid = false),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 17.5f else 17f, y = 3f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 3f),
  )

  private fun level40(v: Int): LevelDefinition = chamberLevel(
    id = 40,
    title = "JUMP TROLL FINALE",
    subtitle = "Jump to build the bridge. Then stop jumping!",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(16, 20, 6),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 5.5f, y = 8.0f, width = 2.2f, startSolid = true),
      JumpTogglePlatform(id = 2, x = 9.2f, y = 7.0f, width = 2.2f, startSolid = false),
      JumpTogglePlatform(id = 3, x = 12.8f, y = 6.0f, width = 2.2f, startSolid = true),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = if (v == 2) 17f else 16.5f,
        startY = 1f,
        triggerXMin = 15.8f,
        triggerXMax = 18.2f,
        triggerYMax = 7f,
        groundStopY = 5f,
        triggerOnJump = true,
        warnDelay = 0.16f,
      ),
    ),
    door = FinishDoor(
      baseX = 18.8f,
      baseY = 5f,
      approachRule = DoorApproachRule.NO_JUMP_NEARBY,
    ),
  )
}
