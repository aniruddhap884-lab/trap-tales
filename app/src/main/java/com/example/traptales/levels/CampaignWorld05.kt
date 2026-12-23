package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DoorApproachRule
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
 * WORLD 5 — BRAIN TROLL (Levels 41–50)
 * Multi-step deception puzzles where identical-looking rooms have opposite solutions.
 */
object CampaignWorld05 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    41 -> level41(replayVariant)
    42 -> level42(replayVariant)
    43 -> level43(replayVariant)
    44 -> level44(replayVariant)
    45 -> level45(replayVariant)
    46 -> level46(replayVariant)
    47 -> level47(replayVariant)
    48 -> level48(replayVariant)
    49 -> level49(replayVariant)
    else -> level50(replayVariant)
  }

  private fun level41(v: Int): LevelDefinition = chamberLevel(
    id = 41,
    title = "MIRROR ROOM A",
    subtitle = "Remember this room carefully. Trust the bottom button.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6f, y = 6f, width = 3f),
      FakeSafePlatform(id = 2, x = 11f, y = 6f, width = 3f),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 10f, y = 8f, targetGateId = 1, revealsPopup = "EASY!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 4f else 4.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level42(v: Int): LevelDefinition = chamberLevel(
    id = 42,
    title = "MIRROR ROOM B",
    subtitle = "Exact same room! Exact opposite truth.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
      buildPlatformRow(6, 9, 6),
      buildPlatformRow(11, 14, 6),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 10f,
        y = 8f,
        closesGateIds = listOf(1),
        armsHiddenSpikeIds = listOf(1),
        triggersFallingId = 1,
        revealsPopup = "WRONG BUTTON!",
      ),
      SwitchPlate(
        id = 2,
        x = 12.5f,
        y = 5f,
        targetGateId = 1,
        revealsPopup = "THIS ONE!",
      ),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 10f,
        startY = 1f,
        triggerXMin = 9f,
        triggerXMax = 11f,
        triggerYMax = 10f,
        groundStopY = 8f,
        triggeredByExternal = true,
        confettiOnly = true,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 13f else 12f, y = 8f, armed = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 4.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level43(v: Int): LevelDefinition = chamberLevel(
    id = 43,
    title = "OPEN MEANS CLOSED",
    subtitle = "Do not fix what isn't broken.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
      buildPlatformRow(7, 11, 5),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = true),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 10f,
        y = 8f,
        closesGateIds = listOf(1),
        revealsPopup = "IT WAS ALREADY OPEN!",
      ),
      SwitchPlate(
        id = 2,
        x = 9f,
        y = 4f,
        targetGateId = 1,
        revealsPopup = "RE-OPENED!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 5.5f else 6f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level44(v: Int): LevelDefinition = chamberLevel(
    id = 44,
    title = "SECRET IN THE STONE",
    subtitle = "Three stone pillars. Only one is lying.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(7, 4, 8, topAtStart = true),
      tileCol(11, 1, 6, topAtStart = false),
      tileCol(15, 4, 8, topAtStart = true),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 11f, y = 7f, width = 1, height = 2),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 13f,
        y = 8f,
        targetGateId = 1,
        hidden = true,
        revealsPopup = "HIDDEN SWITCH!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 8f else 9f, y = 8f, activationDelay = 0.2f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level45(v: Int): LevelDefinition = chamberLevel(
    id = 45,
    title = "BUSH KEY KEEPER",
    subtitle = "Someone is sitting on the hidden switch.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
      buildPlatformRow(7, 11, 5),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    decor = listOf(
      DecorProp(
        x = 12f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 2.6f,
        revealsSwitchId = 1,
        popupText = "FOUND IT!",
      ),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 12f,
        y = 8f,
        targetGateId = 1,
        hidden = true,
        revealsPopup = "DOOR UNLOCKED!",
      ),
      SwitchPlate(
        id = 2,
        x = 9f,
        y = 4f,
        armsHiddenSpikeIds = listOf(1),
        revealsPopup = "DECOY SWITCH!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 14f else 15f, y = 8f, armed = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 5.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level46(v: Int): LevelDefinition = chamberLevel(
    id = 46,
    title = "COMPULSIVE LIARS",
    subtitle = "Every arrow points to the wrong half of the room.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(2, 7, 5),
      buildPlatformRow(13, 18, 5),
    ),
    decor = listOf(
      DecorProp(x = 6f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.SIGN_FALL_DOWN, popupText = "HAHA!"),
      DecorProp(x = 14f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.FLIP_SIGN, popupText = "ACTUALLY LEFT!"),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 16.5f, baseY = 4f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 8f else 8.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 3.5f, baseY = 4f),
  )

  private fun level47(v: Int): LevelDefinition = chamberLevel(
    id = 47,
    title = "USE THE DECOY",
    subtitle = "You cannot reach the switch yourself. Scare the door into it.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(15, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2, open = false),
    ),
    decoyDoors = listOf(
      DecoyDoor(
        id = 1,
        baseX = 13.5f,
        baseY = 8f,
        behavior = DecoyDoorBehavior.RUN_AWAY,
        runOffsetX = 3.5f,
        triggersSwitchId = 1,
      ),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 17f,
        y = 8f,
        targetGateId = 1,
        hidden = true,
        revealsPopup = "THANKS DECOY!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 7f else 8f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level48(v: Int): LevelDefinition = chamberLevel(
    id = 48,
    title = "THINK ABOVE THE BOX",
    subtitle = "The front entrance is welded shut. Drop in.",
    tiles = dedupeTiles(
      buildGroundRange(1, 14, 9),
      buildGroundRange(16, 20, 9),
      buildPlatformRow(11, 15, 4),
    ),
    decor = listOf(
      DecorProp(x = 9.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE, popupText = "AIRBORNE!"),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 14f,
        startY = 9f,
        targetX = 14f,
        targetY = 9f,
        width = 2f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 13.5f,
        triggerXMax = 16.5f,
        triggerYMin = 7.8f,
        message = "SAFETY NET!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 6f else 5f, y = 8f, activationDelay = 0.2f),
    ),
    door = FinishDoor(baseX = 18f, baseY = 8f, approachRule = DoorApproachRule.FROM_ABOVE),
  )

  private fun level49(v: Int): LevelDefinition = chamberLevel(
    id = 49,
    title = "FAST TRAVEL PRANK",
    subtitle = "Wait... a teleporting checkpoint is actually useful here?",
    spawnX = 5.0f,
    spawnY = 8.05f,
    tiles = dedupeTiles(
      buildGroundRange(1, 10, 9),
      buildGroundRange(13, 20, 9),
      buildPlatformRow(14, 19, 5),
      tileCol(4, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 4f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 16.5f,
        y = 4f,
        targetGateId = 1,
        revealsPopup = "TOUCH THE FLAG!",
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 18.5f, baseY = 4f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 11f,
        startY = 9f,
        targetX = 11f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 10.2f,
        triggerXMax = 13.5f,
        returnAfterDelay = 1.0f,
        message = "BOOP!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 14f else 14.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 2.0f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level50(v: Int): LevelDefinition = chamberLevel(
    id = 50,
    title = "BRAIN TROLL FINALE",
    subtitle = "Outsmart the bush, the switch, and the swapped back door.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(5, 11, 5),
      tileCol(14, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 14f, y = 7f, heightTiles = 2, open = false),
    ),
    decor = listOf(
      DecorProp(
        x = 8f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 2.5f,
        revealsSwitchId = 1,
        popupText = "OOPS!",
      ),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 8f,
        y = 8f,
        targetGateId = 1,
        hidden = true,
        revealsPopup = "GATE OPEN!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7.5f, baseY = 4f, behavior = DecoyDoorBehavior.SWAP_WITH_REAL),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 12f else 12.5f, y = 8f),
    ),
    door = FinishDoor(
      baseX = 18.0f,
      baseY = 8f,
      requiredSwitchId = 1,
      approachRule = DoorApproachRule.FROM_RIGHT,
    ),
  )
}
