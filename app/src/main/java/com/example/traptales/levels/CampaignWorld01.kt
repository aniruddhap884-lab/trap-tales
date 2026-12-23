package com.example.traptales.levels

import com.example.traptales.assets.Biome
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
 * WORLD 1 — FAKE SAFETY (Levels 1–10)
 * Normal-looking rooms, deceptive safe paths, and hilarious unexpected environmental reactions.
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
    title = "TOTALLY NORMAL",
    subtitle = "Just walk straight to the exit. Probably.",
    tiles = dedupeTiles(
      buildGroundRange(1, 8, 9),
      buildGroundRange(11, 20, 9),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 9f,
        startY = 9f,
        targetX = 9f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 7.8f,
        triggerXMax = 11.2f,
        speed = 11f,
        returnAfterDelay = 1.0f,
        message = "OOPS, HOLE!",
      ),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = if (v == 1) 14f else 15f,
        startY = 1f,
        triggerXMin = 13.5f,
        triggerXMax = 17.0f,
        triggerYMax = 10f,
        groundStopY = 8f,
        warnDelay = 0.14f,
        confettiOnly = true,
      ),
    ),
    door = FinishDoor(baseX = 17f, baseY = 8f, trollHopOffsetX = 1.5f, trollHopOffsetY = 0f),
  )

  private fun level02(v: Int): LevelDefinition = chamberLevel(
    id = 2,
    title = "HELPFUL SIGN",
    subtitle = "Trust the friendly arrow. Or check the bush.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(7, 19, 5),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = if (v == 2) 13f else 12f,
        y = 8f,
        triggerXMin = 10.5f,
        triggerXMax = 14.5f,
      ),
    ),
    decor = listOf(
      DecorProp(x = 4f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.FLIP_SIGN, popupText = "NO, UP!"),
      DecorProp(x = 5.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE, popupText = "BUSH SPRING?!"),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 18f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(baseX = 17.5f, baseY = 4f),
  )

  private fun level03(v: Int): LevelDefinition = chamberLevel(
    id = 3,
    title = "ANGRY GARDEN",
    subtitle = "What a peaceful, harmless patch of bushes.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(9, 13, 6),
    ),
    decor = listOf(
      DecorProp(
        x = 7f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_AMBUSH,
        runOffsetX = -3.8f,
        popupText = "GET OFF MY LAWN!",
      ),
      DecorProp(
        x = 14f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 2.6f,
        armsHiddenSpikeIds = listOf(1),
        popupText = "NOT MY PROBLEM!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = if (v == 1) 14f else 15f,
        y = 8f,
        armed = false,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level04(v: Int): LevelDefinition = chamberLevel(
    id = 4,
    title = "STURDY BRIDGE",
    subtitle = "Completely solid engineering. Definitely.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(16, 20, 9),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6f, y = 9f, width = 3f),
      FakeSafePlatform(id = 2, x = 12f, y = 9f, width = 3f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 6.5f,
        startY = 9f,
        targetX = 6.5f,
        targetY = 9f,
        width = 4f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 5.5f,
        triggerXMax = 11f,
        triggerYMin = 8.0f,
        message = "GOTCHA SAFE!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 11.5f,
        startY = 8f,
        targetX = 11.5f,
        targetY = 8f,
        width = 3.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 10.5f,
        triggerXMax = 15.5f,
        triggerYMin = 7.0f,
        message = "ALMOST FELL!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = if (v == 2) 17f else 16f,
        y = 8f,
        activationDelay = 0.24f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level05(v: Int): LevelDefinition = chamberLevel(
    id = 5,
    title = "DO NOT PRESS",
    subtitle = "A big friendly switch! Surely it opens something.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(15, 1, 6, topAtStart = false),
      buildPlatformRow(7, 13, 5),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 9f,
        y = 8f,
        closesGateIds = listOf(1),
        triggersEnvTwist = if (v == 1) EnvTwist.SUPER_SPEED else EnvTwist.REVERSE_CONTROLS,
        twistDuration = 2.6f,
        revealsPopup = "WHY PRESS IT?!",
      ),
      SwitchPlate(
        id = 2,
        x = 8f,
        y = 4f,
        targetGateId = 1,
        revealsPopup = "GATE FIXED!",
      ),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2, open = true),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 12f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level06(v: Int): LevelDefinition = chamberLevel(
    id = 6,
    title = "CONFETTI ALARM",
    subtitle = "Watch the ceiling... and stop panic-jumping.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 7f,
        startY = 1f,
        triggerXMin = 5.5f,
        triggerXMax = 9.0f,
        triggerYMax = 10f,
        groundStopY = 8f,
        warnDelay = 0.18f,
        confettiOnly = true,
      ),
      FallingBlockTrap(
        id = 2,
        startX = 12f,
        startY = 1f,
        triggerXMin = 10.8f,
        triggerXMax = 13.8f,
        triggerYMax = 10f,
        groundStopY = 8f,
        warnDelay = 0.24f,
        safeAfterLand = true,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = if (v == 1) 15f else 16f,
        y = 8f,
        triggerXMin = 13.8f,
        triggerXMax = 17.5f,
        triggerOnJump = true,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level07(v: Int): LevelDefinition = chamberLevel(
    id = 7,
    title = "FALSE CHECKPOINT",
    subtitle = "Finally a save flag! Wait a second...",
    tiles = dedupeTiles(
      buildGroundRange(1, 11, 9),
      buildGroundRange(17, 20, 9),
      buildPlatformRow(6, 7, 7),
      buildPlatformRow(8, 12, 5),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 10f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
      CheckpointFlag(id = 2, baseX = 9.5f, baseY = 4f, trollKind = CheckpointTroll.JOKE_SAVE),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 14f,
        startY = 9f,
        targetX = 14f,
        targetY = 12f,
        width = 3f,
        height = 3f,
        triggerXMin = 13.5f,
        triggerXMax = 17.5f,
        speed = 10f,
        returnAfterDelay = 1.0f,
        message = "SYKE!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 4f else 5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level08(v: Int): LevelDefinition = chamberLevel(
    id = 8,
    title = "SHY EXIT",
    subtitle = "Stop rushing! Give the door a moment.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 6f, y = 8f),
      StaticSpike(x = if (v == 1) 12f else 11f, y = 8f),
    ),
    decor = listOf(
      DecorProp(x = 16f, y = 8f, kind = DecorKind.SIGN_WAIT, behavior = DecorBehavior.STATIC),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      approachRule = DoorApproachRule.WAIT_STILL,
      waitRequiredSec = 0.65f,
    ),
  )

  private fun level09(v: Int): LevelDefinition = chamberLevel(
    id = 9,
    title = "HOLLOW BRICKS",
    subtitle = "A dead end? Try walking into the wall.",
    tiles = dedupeTiles(
      buildGroundRange(1, 11, 9),
      buildGroundRange(14, 20, 9),
      tileCol(10, 1, 6, topAtStart = false),
      buildPlatformRow(12, 16, 5),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 10f, y = 7f, width = 1, height = 2),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 12f,
        startY = 9f,
        targetX = 12f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 11.4f,
        triggerXMax = 14.5f,
        speed = 9.5f,
        returnAfterDelay = 1.0f,
        message = "FLOOR?!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 16f else 17f, y = 8f),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 18.5f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(baseX = 13.5f, baseY = 4f, hiddenUntilDecoyId = 1),
  )

  private fun level10(v: Int): LevelDefinition = chamberLevel(
    id = 10,
    title = "FALSE SECURITY",
    subtitle = "Every safe habit gets punished here.",
    tiles = dedupeTiles(
      buildGroundRange(1, 8, 9),
      buildGroundRange(13, 20, 9),
    ),
    decor = listOf(
      DecorProp(x = 4.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE, popupText = "YEET!"),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = if (v == 1) 7f else 6f,
        y = 8f,
        triggerXMin = 5f,
        triggerXMax = 8.2f,
        triggerOnJump = true,
      ),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 9f, y = 5f, width = 3f, vanishDelay = 0.45f),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 9f, y = 9f, width = 3f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 9.5f,
        startY = 9f,
        targetX = 9.5f,
        targetY = 9f,
        width = 3f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 8.8f,
        triggerXMax = 13.2f,
        triggerYMin = 8.2f,
        message = "SAVED!",
      ),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      approachRule = DoorApproachRule.AFTER_FAKE_LOCK,
      trollHopOffsetX = -2.0f,
      trollHopOffsetY = 0f,
    ),
  )
}
