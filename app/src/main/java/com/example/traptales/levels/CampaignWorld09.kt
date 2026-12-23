package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.JumpTogglePlatform
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 9 — NIGHTMARE TROLL (Levels 81–90)
 * Precision multi-layered troll puzzles rewarding keen observation.
 */
object CampaignWorld09 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    81 -> level81(replayVariant)
    82 -> level82(replayVariant)
    83 -> level83(replayVariant)
    84 -> level84(replayVariant)
    85 -> level85(replayVariant)
    86 -> level86(replayVariant)
    87 -> level87(replayVariant)
    88 -> level88(replayVariant)
    89 -> level89(replayVariant)
    else -> level90(replayVariant)
  }

  private fun level81(v: Int): LevelDefinition = chamberLevel(
    id = 81,
    title = "BLINK & FALL",
    subtitle = "Time every jump. Then refuse to jump at the finish.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(15, 20, 9),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 5f, y = 8f, width = 2f, startSolid = true),
      JumpTogglePlatform(id = 2, x = 8.5f, y = 7f, width = 2f, startSolid = false),
      JumpTogglePlatform(id = 3, x = 12f, y = 8f, width = 2f, startSolid = true),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = if (v == 1) 16f else 16.5f,
        startY = 1f,
        triggerXMin = 15f,
        triggerXMax = 18f,
        triggerYMax = 9.5f,
        groundStopY = 8f,
        triggerOnJump = true,
      ),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f, approachRule = DoorApproachRule.NO_JUMP_NEARBY),
  )

  private fun level82(v: Int): LevelDefinition = chamberLevel(
    id = 82,
    title = "FIVE DOOR PARADOX",
    subtitle = "Four lies, one ghost, and a back-side entrance.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(5, 9, 5),
      buildPlatformRow(13, 19, 5),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = 11f, baseY = 8f, behavior = DecoyDoorBehavior.TWIST_REVERSE),
      DecoyDoor(id = 3, baseX = 7f, baseY = 4f, behavior = DecoyDoorBehavior.BOUNCE_UP),
      DecoyDoor(id = 4, baseX = 16f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.5f),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 13.5f else 14f, y = 8f),
    ),
    door = FinishDoor(
      baseX = 17f,
      baseY = 4f,
      hiddenUntilDecoyId = 4,
      approachRule = DoorApproachRule.FROM_RIGHT,
    ),
  )

  private fun level83(v: Int): LevelDefinition = chamberLevel(
    id = 83,
    title = "PATIENT ZERO",
    subtitle = "Do NOT flinch when the sky falls.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(8, 12, 6),
    ),
    decor = listOf(
      DecorProp(x = 10f, y = 5f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_AMBUSH, runOffsetX = -2.5f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 7f else 6.5f, y = 8f, triggerOnJump = true),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 18.5f,
        startY = 1f,
        triggerXMin = 17.5f,
        triggerXMax = 20f,
        triggerYMax = 9.5f,
        groundStopY = 6f,
        confettiOnly = true,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL, waitRequiredSec = 0.85f),
  )

  private fun level84(v: Int): LevelDefinition = chamberLevel(
    id = 84,
    title = "CEILING CRUSHER",
    subtitle = "Every tile wants to drop or squish you.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(8, 11, 9),
      buildGroundRange(14, 20, 9),
      buildPlatformRow(15, 17, 5),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 6f,
        startY = 9f,
        targetX = 6f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 5.5f,
        triggerXMax = 8.5f,
        returnAfterDelay = 1.0f,
      ),
      SlidingFloorTrap(
        id = 2,
        startX = 12f,
        startY = 9f,
        targetX = 12f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 11.5f,
        triggerXMax = 14.5f,
        returnAfterDelay = 1.0f,
      ),
    ),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 9f, startY = 1f, triggerXMin = 8f, triggerXMax = 10.5f, triggerYMax = 9.5f, groundStopY = 8f, warnDelay = 0.25f),
      FallingBlockTrap(id = 2, startX = if (v == 2) 14.5f else 15f, startY = 1f, triggerXMin = 14f, triggerXMax = 16.5f, triggerYMax = 9.5f, groundStopY = 4f, warnDelay = 0.25f),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 14f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_ABOVE),
  )

  private fun level85(v: Int): LevelDefinition = chamberLevel(
    id = 85,
    title = "THE TRAITOR BUTTON",
    subtitle = "The obvious button ruins everything. Find the shy one.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(5, 10, 5),
      tileCol(14, 1, 6, topAtStart = false),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 14f, y = 7f, width = 1, height = 2),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 14f, y = 7f, heightTiles = 2, open = true),
      GateBarrier(id = 2, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 9.5f,
        y = 8f,
        closesGateIds = listOf(1),
        revealsPopup = "OOPS!",
      ),
      SwitchPlate(
        id = 2,
        x = 7.5f,
        y = 4f,
        targetGateId = 2,
        revealsHiddenDoor = true,
        revealsPopup = "TRUE SWITCH!",
      ),
    ),
    decor = listOf(
      DecorProp(x = 12f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 15.5f else 15f, y = 8f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f, requiredSwitchId = 2),
  )

  private fun level86(v: Int): LevelDefinition = chamberLevel(
    id = 86,
    title = "SHADOW STEP",
    subtitle = "Vanishing footholds plus jump-triggered ambush.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(14, 20, 9),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 5f, y = 8.5f, width = 2f, vanishDelay = 0.38f),
      DisappearingPlatform(id = 2, x = 8.2f, y = 8.0f, width = 2f, vanishDelay = 0.38f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 11f,
        startY = 8f,
        targetX = 11f,
        targetY = 6.5f,
        width = 2f,
        behavior = ReactiveBehavior.SLIDE_ON_JUMP,
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = if (v == 2) 19.8f else 20.0f,
        startY = 8f,
        targetX = 14f,
        targetY = 8f,
        triggerXMin = 11f,
        triggerXMax = 16f,
        triggerOnJump = true,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level87(v: Int): LevelDefinition = chamberLevel(
    id = 87,
    title = "LOOP DE LOOP",
    subtitle = "Chase the exit across collapsing air!",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(4, 10, 4),
      buildPlatformRow(14, 20, 4),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 15.5f else 15f, y = 8f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 11f,
        startY = 4f,
        targetX = 11f,
        targetY = 12f,
        width = 2.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
      ),
      ReactivePlatform(
        id = 2,
        startX = 8f,
        startY = 9f,
        targetX = 8f,
        targetY = 9.35f,
        width = 4.5f,
        behavior = ReactiveBehavior.SCARE_DIP,
      ),
    ),
    door = FinishDoor(
      baseX = 17.5f,
      baseY = 8f,
      trollHopOffsetX = -10.5f,
      trollHopOffsetY = -5f,
      secondHopOffsetX = 11.0f,
      secondHopOffsetY = 0f,
    ),
  )

  private fun level88(v: Int): LevelDefinition = chamberLevel(
    id = 88,
    title = "FALSE PROPHET",
    subtitle = "Trust no arrow, no flag, and definitely no bush.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    decor = listOf(
      DecorProp(x = 4.5f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.FLIP_SIGN),
      DecorProp(x = 7.5f, y = 8f, kind = DecorKind.SIGN_LEFT, behavior = DecorBehavior.SIGN_FALL_DOWN),
      DecorProp(x = 12f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_RUN_AWAY, runOffsetX = 2.5f, revealsSwitchId = 1, armsHiddenSpikeIds = listOf(1)),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 12f, y = 8f, targetGateId = 1, hidden = true, revealsPopup = "SECRET OPEN!"),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 14f else 13.5f, y = 8f, armed = false, activationDelay = 0.25f),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 9.5f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level89(v: Int): LevelDefinition = chamberLevel(
    id = 89,
    title = "SPEEDRUN TRAP",
    subtitle = "Too fast to stop. Swapped mid-sprint.",
    tiles = dedupeTiles(
      buildGroundRange(1, 9, 9),
      buildGroundRange(13, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.SUPER_SPEED, bannerText = "MACH 5!"),
      EnvZone(id = 2, xMin = 8f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICE SKATES!"),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 5.5f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 15f else 15.5f, y = 8f),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      swapsWithDecoyOnApproachId = 1,
      approachRule = DoorApproachRule.AFTER_FAKE_LOCK,
    ),
  )

  private fun level90(v: Int): LevelDefinition = chamberLevel(
    id = 90,
    title = "NIGHTMARE FINALE",
    subtitle = "Disappear, chase, toggle, unlock, backdoor!",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(13, 20, 9),
      buildPlatformRow(14, 20, 4),
      tileCol(15, 1, 3, topAtStart = false),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 6f, y = 8.5f, width = 2f, vanishDelay = 0.4f),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 9.5f, y = 8f, width = 2.5f, startSolid = false),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 13.5f, baseY = 8f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 1.5f),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 19f else 19.5f, y = 8f, targetGateId = 1, hidden = true, revealsPopup = "GATE FREE!"),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 15.5f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 3.0f, triggersSwitchId = 1),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 18.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f, approachRule = DoorApproachRule.FROM_RIGHT),
  )
}
