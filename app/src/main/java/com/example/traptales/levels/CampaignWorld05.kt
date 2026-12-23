package com.example.traptales.levels

import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 5 — LOGIC PUZZLES (Levels 41–50)
 * Order-locked switches, XOR gate parity, sabotage buttons, remote proxies, and stabilizer plates.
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
    title = "SEQUENCE 1-2",
    subtitle = "That floor button rejects impatient hands. Climb upstairs first.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(9, 14, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 7.5f else 8f, y = 8f),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 11.5f, y = 4f, revealsPopup = "1/2 DONE!"),
      SwitchPlate(id = 2, x = 6f, y = 8f, requiresSwitchId = 1, targetGateId = 1, revealsPopup = "2/2 OPEN!"),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level42(v: Int): LevelDefinition = chamberLevel(
    id = 42,
    title = "GATE PARITY",
    subtitle = "Opening Gate 1 secretly shuts Gate 2. Find the second toggle.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(12, 1, 6, topAtStart = false),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 12f, y = 7f, heightTiles = 2, open = false),
      GateBarrier(id = 2, x = 17f, y = 7f, heightTiles = 2, open = true),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 6.5f else 6f, y = 8f, togglesGateIds = listOf(1, 2), revealsPopup = "FLIPS BOTH!"),
      SwitchPlate(id = 2, x = 14.5f, y = 8f, togglesGateIds = listOf(2), revealsPopup = "FLIPPED #2!"),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level43(v: Int): LevelDefinition = chamberLevel(
    id = 43,
    title = "SABOTAGE BUTTON",
    subtitle = "The middle button resets your progress and locks the door again.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(9, 13, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 7.5f else 8f, y = 8f),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 5f, y = 8f, targetGateId = 1, revealsPopup = "OPENED!"),
      SwitchPlate(
        id = 2,
        x = 10.5f,
        y = 8f,
        resetsSwitchIds = listOf(1),
        closesGateIds = listOf(1),
        revealsPopup = "RESET! HAHA!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level44(v: Int): LevelDefinition = chamberLevel(
    id = 44,
    title = "THE STABILIZER",
    subtitle = "The chasm bridge collapses unless you stabilize it behind the left wall.",
    spawnX = 5.0f,
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(15, 20, 9),
      tileCol(3, 1, 6, topAtStart = false),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 3f, y = 7f, width = 1, height = 2),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 1.5f else 1.8f, y = 8f, revealsPopup = "BRIDGE FROZEN!"),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7f, y = 9f, width = 8f, disarmedBySwitchId = 1),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level45(v: Int): LevelDefinition = chamberLevel(
    id = 45,
    title = "POWERED BRIDGE",
    subtitle = "The ferry has no power. Check under the nervous foliage.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(15, 20, 9),
    ),
    decor = listOf(
      DecorProp(
        x = if (v == 1) 4.2f else 4f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 1.6f,
        revealsSwitchId = 1,
        popupText = "POWER LINE!",
      ),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 1) 4.2f else 4f, y = 8f, hidden = true, revealsPopup = "FERRY ONLINE!"),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = 7.5f,
        startY = 8f,
        endX = 12.5f,
        endY = 8f,
        width = 2.5f,
        speed = 3.2f,
        onlyMovesWhenSwitchId = 1,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level46(v: Int): LevelDefinition = chamberLevel(
    id = 46,
    title = "THREE-STEP CIPHER",
    subtitle = "Right roof -> bottom floor -> left roof -> exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(3, 8, 5),
      buildPlatformRow(13, 18, 5),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 7f, y = 8f),
      SpringPad(id = 2, x = if (v == 2) 11.5f else 12f, y = 8f),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 16f, y = 4f, revealsPopup = "STEP 1!"),
      SwitchPlate(id = 2, x = 10f, y = 8f, requiresSwitchId = 1, revealsPopup = "STEP 2!"),
      SwitchPlate(id = 3, x = 5f, y = 4f, requiresSwitchId = 2, targetGateId = 1, unlocksDoor = true, revealsPopup = "STEP 3!"),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f, requiredSwitchId = 3),
  )

  private fun level47(v: Int): LevelDefinition = chamberLevel(
    id = 47,
    title = "REMOTE PROXY",
    subtitle = "The switch is sealed in concrete. Scare the decoy into pressing it.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(14, 1, 8, topAtStart = false),
      tileCol(18, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 18f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 15.5f,
        y = 8f,
        targetGateId = 1,
        hidden = true,
        revealsHiddenDoor = true,
        revealsPopup = "PROXY HIT!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(
        id = 1,
        baseX = if (v == 1) 11f else 11.5f,
        baseY = 8f,
        behavior = DecoyDoorBehavior.RUN_AWAY,
        runOffsetX = 4.0f,
        triggersSwitchId = 1,
      ),
    ),
    door = FinishDoor(baseX = 19.2f, baseY = 8f, requiredSwitchId = 1, hiddenUntilDecoyId = 1),
  )

  private fun level48(v: Int): LevelDefinition = chamberLevel(
    id = 48,
    title = "SPRING SWITCHBOARD",
    subtitle = "The first spring opens the exit. The second shuts it in your face.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(9, 13, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 6.5f else 6f, y = 8f, opensGateIds = listOf(1)),
      SpringPad(id = 2, x = 13.5f, y = 8f, closesGateIds = listOf(1)),
    ),
    decor = listOf(
      DecorProp(x = 10.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level49(v: Int): LevelDefinition = chamberLevel(
    id = 49,
    title = "TWINS OF TRUTH",
    subtitle = "Two mirrored lofts. One locks your exit forever; one frees it.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 8, 5),
      buildPlatformRow(12, 16, 5),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 3f, y = 8f),
      SpringPad(id = 2, x = if (v == 1) 11.5f else 11f, y = 8f),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 6f, y = 4f, locksDoor = true, closesGateIds = listOf(1), revealsPopup = "EVIL TWIN!"),
      SwitchPlate(id = 2, x = 14f, y = 4f, targetGateId = 1, unlocksDoor = true, revealsPopup = "TRUE TWIN!"),
    ),
    decor = listOf(
      DecorProp(x = 9.5f, y = 8f, kind = DecorKind.SIGN_LEFT, behavior = DecorBehavior.FLIP_SIGN),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level50(v: Int): LevelDefinition = chamberLevel(
    id = 50,
    title = "MASTER LOGIC EXAM",
    subtitle = "World 5 Exam: Sequence 1->2 freezes the bridge for a mid-air finish.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(2, 6, 4),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 4.8f else 5.2f, y = 8f),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 3f, y = 3f, revealsPopup = "STEP 1: ARMED"),
      SwitchPlate(id = 2, x = 3.5f, y = 8f, requiresSwitchId = 1, revealsPopup = "STEP 2: FROZEN!"),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7f, y = 9f, width = 8f, disarmedBySwitchId = 2),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WHILE_AIRBORNE),
  )
}
