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
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 6 — PSYCHOLOGICAL TROLL (Levels 51–60)
 * Mind games that invert every rule the player thought they learned.
 */
object CampaignWorld06 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    51 -> level51(replayVariant)
    52 -> level52(replayVariant)
    53 -> level53(replayVariant)
    54 -> level54(replayVariant)
    55 -> level55(replayVariant)
    56 -> level56(replayVariant)
    57 -> level57(replayVariant)
    58 -> level58(replayVariant)
    59 -> level59(replayVariant)
    else -> level60(replayVariant)
  }

  private fun level51(v: Int): LevelDefinition = chamberLevel(
    id = 51,
    title = "BUSH TRAUMA",
    subtitle = "Some bushes help. Some ambush. Good luck guessing.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(9, 20, 5),
    ),
    decor = listOf(
      DecorProp(x = 5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.STATIC),
      DecorProp(x = 8.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE, popupText = "FRIEND!"),
      DecorProp(x = 14f, y = 4f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_AMBUSH, runOffsetX = -3.0f, popupText = "TRAITOR BUSH!"),
      DecorProp(x = 15f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_RUN_AWAY, runOffsetX = 2.5f, armsHiddenSpikeIds = listOf(1), popupText = "NOPE!"),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 16f else 15f, y = 8f, armed = false),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 4f),
  )

  private fun level52(v: Int): LevelDefinition = chamberLevel(
    id = 52,
    title = "THE HONEST SIGN",
    subtitle = "Two signs lie. One tells the truth.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(3, 7, 6),
    ),
    decor = listOf(
      DecorProp(x = 5f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.FLIP_SIGN, popupText = "OR LEFT?!"),
      DecorProp(x = 9.5f, y = 8f, kind = DecorKind.SIGN_LEFT, behavior = DecorBehavior.SIGN_FALL_DOWN, popupText = "LIAR!"),
      DecorProp(x = 15f, y = 8f, kind = DecorKind.SIGN_WAIT, behavior = DecorBehavior.STATIC),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 4.5f, baseY = 5f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 12f else 11.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL, waitRequiredSec = 0.7f),
  )

  private fun level53(v: Int): LevelDefinition = chamberLevel(
    id = 53,
    title = "EMPTY ROOM?",
    subtitle = "Wait... how are you supposed to get up there?",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(17, 20, 4),
      tileCol(14, 1, 7, topAtStart = false),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 14f, y = 8f, width = 1, height = 1),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 9f,
        startY = 6.5f,
        targetX = 9f,
        targetY = 6.5f,
        width = 3f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 7.5f,
        triggerXMax = 12.5f,
        triggerYMin = 4.0f,
        message = "HIDDEN STEP!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 15.5f else 16f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 3f),
  )

  private fun level54(v: Int): LevelDefinition = chamberLevel(
    id = 54,
    title = "VICTORY CONFETTI",
    subtitle = "Yay, you reached the flag! ...Wait a second.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(8, 12, 9),
      buildGroundRange(15, 20, 9),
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
        armed = false,
        returnAfterDelay = 1.0f,
        message = "BACKTRACK TRAP!",
      ),
      SlidingFloorTrap(
        id = 2,
        startX = 13f,
        startY = 9f,
        targetX = 13f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 12.5f,
        triggerXMax = 15.5f,
        returnAfterDelay = 1.0f,
        message = "WHOOPS!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 9f else 10f, y = 8f, armed = false, activationDelay = 0.2f),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = 16f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        armsSlidingFloorIds = listOf(1),
        armsHiddenSpikeIds = listOf(1),
        movesDoorToX = 3.6f,
        movesDoorToY = 8f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level55(v: Int): LevelDefinition = chamberLevel(
    id = 55,
    title = "SAFE FLOOR PARANOIA",
    subtitle = "The scariest-looking bridge is the only one that holds.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(16, 20, 9),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6f, y = 9f, width = 3f),
      FakeSafePlatform(id = 2, x = 13f, y = 9f, width = 3f),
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
        message = "JUST KIDDING!",
      ),
    ),
    decor = listOf(
      DecorProp(x = 4.2f, y = 8f, kind = DecorKind.SIGN_SKULL, behavior = DecorBehavior.STATIC),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 17.5f else 17f, y = 8f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level56(v: Int): LevelDefinition = chamberLevel(
    id = 56,
    title = "DOUBLE REVERSE",
    subtitle = "Controls flipped! Wait... did they just flip again?",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(9, 13, 6),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7f, baseY = 8f, behavior = DecoyDoorBehavior.TWIST_REVERSE),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 13.5f, xMax = 20.5f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT ZONE!"),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 15f else 14.5f, y = 8f),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 8.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_RIGHT),
  )

  private fun level57(v: Int): LevelDefinition = chamberLevel(
    id = 57,
    title = "CHASE THE FAKE",
    subtitle = "The decoy door is the only thing that can unlock the real one.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(14, 20, 5),
      tileCol(15, 1, 6, topAtStart = false),
      tileCol(18, 1, 4, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 16.5f,
        y = 8f,
        targetGateId = 1,
        revealsHiddenDoor = true,
        hidden = true,
        revealsPopup = "DECOY PRESSED IT!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(
        id = 1,
        baseX = 10f,
        baseY = 8f,
        behavior = DecoyDoorBehavior.RUN_AWAY,
        runOffsetX = 3.5f,
        triggersSwitchId = 1,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 13.5f else 13f, y = 8f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 4f, requiredSwitchId = 1, hiddenUntilDecoyId = 1),
  )

  private fun level58(v: Int): LevelDefinition = chamberLevel(
    id = 58,
    title = "IGNORANCE IS BLISS",
    subtitle = "Whatever you do, do NOT press the shiny button.",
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
        x = 10f,
        y = 8f,
        closesGateIds = listOf(1),
        triggersEnvTwist = EnvTwist.HIGH_GRAVITY,
        twistDuration = 3.0f,
        revealsPopup = "TOLD YOU NOT TO!",
      ),
      SwitchPlate(
        id = 2,
        x = 10.5f,
        y = 4f,
        targetGateId = 1,
        revealsPopup = "PHEW! REOPENED!",
      ),
    ),
    decor = listOf(
      DecorProp(x = 8.5f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.STATIC),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 6.5f else 7f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.AFTER_FAKE_LOCK),
  )

  private fun level59(v: Int): LevelDefinition = chamberLevel(
    id = 59,
    title = "TRUST FALL",
    subtitle = "Jump off the edge. Yes, really.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 4),
      buildGroundRange(13, 20, 9),
    ),
    spawnX = 2.0f,
    spawnY = 3.05f,
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7f, y = 4f, width = 3f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 7.5f,
        startY = 9f,
        targetX = 7.5f,
        targetY = 9f,
        width = 4.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 6.0f,
        triggerXMax = 13.0f,
        triggerYMin = 4.8f,
        message = "CAUGHT YOU!",
      ),
    ),
    decor = listOf(
      DecorProp(x = 5f, y = 3f, kind = DecorKind.SIGN_SKULL, behavior = DecorBehavior.STATIC),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 15f else 16f, y = 8f, activationDelay = 0.25f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level60(v: Int): LevelDefinition = chamberLevel(
    id = 60,
    title = "MIND GAMES FINALE",
    subtitle = "Fake save. Fake exit. Hidden bounce. Classic.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(13, 20, 4),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 13f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
      CheckpointFlag(id = 2, baseX = 10f, baseY = 8f, trollKind = CheckpointTroll.FAKE_SPRING),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 18.5f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 7f else 6f, y = 8f),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f, approachRule = DoorApproachRule.AFTER_FAKE_LOCK),
  )
}
