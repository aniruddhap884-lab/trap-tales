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
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 1 — DECEPTIVE EXPECTATIONS (Levels 1–10)
 * Every familiar platformer rule is inverted to establish pure troll distrust.
 */
object CampaignWorld01 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    1 -> level01(replayVariant)
    2 -> level02(replayVariant)
    3 -> level03(replayVariant)
    4 -> level04(replayVariant)
    5 -> level05(replayVariant)
    6 -> level06(replayVariant)
    7 -> level07(replayVariant)
    8 -> level08(replayVariant)
    9 -> level09(replayVariant)
    else -> level10(replayVariant)
  }

  private fun level01(v: Int): LevelDefinition = chamberLevel(
    id = 1,
    title = "WELCOME BACK?",
    subtitle = "A peaceful tutorial walk... surely nothing will happen.",
    tiles = dedupeTiles(
      buildGroundRange(1, 9, 9),
      buildGroundRange(12, 20, 9),
      buildPlatformRow(14, 20, 5),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 10f,
        startY = 9f,
        targetX = 10f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 9.2f,
        triggerXMax = 12.2f,
        triggerAfterPassX = 11.2f,
        speed = 10f,
        returnAfterDelay = 1.0f,
        message = "SYKE!",
      ),
    ),
    decor = listOf(
      DecorProp(
        x = if (v == 1) 14.2f else 14.5f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_BOUNCE,
        popupText = "BUSH LIFT!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, trollHopOffsetX = 0f, trollHopOffsetY = -4f),
  )

  private fun level02(v: Int): LevelDefinition = chamberLevel(
    id = 2,
    title = "HELPFUL ARROWS",
    subtitle = "The arrows are definitely trying to help you.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(16, 20, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 16f, y = 7f, width = 1, height = 2),
    ),
    decor = listOf(
      DecorProp(x = 5f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.FLIP_SIGN, popupText = "OR UP?!"),
      DecorProp(x = 11f, y = 8f, kind = DecorKind.SIGN_LEFT, behavior = DecorBehavior.SIGN_FALL_DOWN, popupText = "LIAR!"),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = if (v == 2) 13.5f else 14f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 17.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 4f, approachRule = DoorApproachRule.WHILE_AIRBORNE),
  )

  private fun level03(v: Int): LevelDefinition = chamberLevel(
    id = 3,
    title = "FRIENDLY BUSHES",
    subtitle = "One is scenery. One bounces. One hides a key. One bites.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(8, 14, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 14f, y = 8f, targetGateId = 1, hidden = true, revealsPopup = "FOUND ME!"),
    ),
    decor = listOf(
      DecorProp(x = 5.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.STATIC),
      DecorProp(x = 9.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE, popupText = "BOING!"),
      DecorProp(x = 14f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_RUN_AWAY, runOffsetX = 1.0f, revealsSwitchId = 1),
      DecorProp(x = if (v == 1) 11.5f else 11f, y = 4f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_AMBUSH, runOffsetX = -2.5f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level04(v: Int): LevelDefinition = chamberLevel(
    id = 4,
    title = "TOO EASY BUTTON",
    subtitle = "Big shiny buttons always help... right?",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(8, 13, 5),
      tileCol(15, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2, open = true),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 9.5f,
        y = 8f,
        closesGateIds = listOf(1),
        triggersEnvTwist = EnvTwist.HIGH_GRAVITY,
        twistDuration = 3.2f,
        revealsPopup = "WHY DID YOU PRESS IT?!",
      ),
      SwitchPlate(
        id = 2,
        x = 11f,
        y = 4f,
        targetGateId = 1,
        revealsPopup = "FIXED IT!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 6f else 6.5f, y = 8f),
    ),
    decor = listOf(
      DecorProp(x = 8f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.STATIC),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level05(v: Int): LevelDefinition = chamberLevel(
    id = 5,
    title = "SCARY SKULL BRIDGE",
    subtitle = "Smooth bridges lie. Trust the skull.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(16, 20, 9),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6.5f, y = 7f, width = 3.5f),
      FakeSafePlatform(id = 2, x = 11.5f, y = 7f, width = 3.5f),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 7f, y = 5.2f, width = 3f, vanishDelay = 0.25f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 9.5f,
        startY = 9f,
        targetX = 9.5f,
        targetY = 9.35f,
        width = 3f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "JUST SCARING YOU!",
      ),
    ),
    decor = listOf(
      DecorProp(x = 4.2f, y = 8f, kind = DecorKind.SIGN_SKULL, behavior = DecorBehavior.STATIC),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 17f else 16.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level06(v: Int): LevelDefinition = chamberLevel(
    id = 6,
    title = "PANIC TAX",
    subtitle = "Keep your thumb off Jump. Seriously.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 8f, y = 8f, triggerOnJump = true),
      HiddenSpikeTrap(id = 2, x = if (v == 2) 13.5f else 13f, y = 8f, triggerOnJump = true),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 10f,
        startY = 1f,
        triggerXMin = 9f,
        triggerXMax = 11.5f,
        triggerYMax = 9.5f,
        groundStopY = 6.5f,
        confettiOnly = true,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.NO_JUMP_NEARBY),
  )

  private fun level07(v: Int): LevelDefinition = chamberLevel(
    id = 7,
    title = "WRONG SAVE FLAG",
    subtitle = "Checkpoints are always safe... aren't they?",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(14, 20, 4),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = if (v == 1) 12f else 12.5f, baseY = 8f, trollKind = CheckpointTroll.FAKE_SPRING),
      CheckpointFlag(id = 2, baseX = 16.5f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 3f),
  )

  private fun level08(v: Int): LevelDefinition = chamberLevel(
    id = 8,
    title = "PATIENCE CHECK",
    subtitle = "Stand still at the exit. Don't look up.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 7.5f else 7f, y = 8f),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 18.5f,
        startY = 1f,
        triggerXMin = 17.5f,
        triggerXMax = 20f,
        triggerYMax = 9.5f,
        groundStopY = 6.5f,
        confettiOnly = true,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL, waitRequiredSec = 0.8f),
  )

  private fun level09(v: Int): LevelDefinition = chamberLevel(
    id = 9,
    title = "STEP RIGHT IN?",
    subtitle = "The spring dodges you. The door rejects walk-ins.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(14, 20, 5),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 9.5f else 10f, y = 8f, scootOnApproachX = 2.5f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 4f, approachRule = DoorApproachRule.WHILE_AIRBORNE),
  )

  private fun level10(v: Int): LevelDefinition = chamberLevel(
    id = 10,
    title = "TRUST ISSUES 101",
    subtitle = "World 1 Exam: suspect the bush, the switch, the flag, and the door.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(15, 20, 4),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    decor = listOf(
      DecorProp(
        x = 6f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 2.0f,
        revealsSwitchId = 1,
      ),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 6f, y = 8f, targetGateId = 1, hidden = true, revealsPopup = "SECRET OPEN!"),
      SwitchPlate(id = 2, x = if (v == 2) 10.5f else 10f, y = 8f, closesGateIds = listOf(1), revealsPopup = "BAIT!"),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 13.5f, baseY = 8f, trollKind = CheckpointTroll.FAKE_SPRING),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 3f, approachRule = DoorApproachRule.AFTER_FAKE_LOCK),
  )
}
