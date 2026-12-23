package com.example.traptales.levels

import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.JumpTogglePlatform
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 2 — DOOR MANIPULATION (Levels 11–20)
 * Exits that flee, swap, require back-door entry, roof-drop, or mid-air leaps.
 */
object CampaignWorld02 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    11 -> level11(replayVariant)
    12 -> level12(replayVariant)
    13 -> level13(replayVariant)
    14 -> level14(replayVariant)
    15 -> level15(replayVariant)
    16 -> level16(replayVariant)
    17 -> level17(replayVariant)
    18 -> level18(replayVariant)
    19 -> level19(replayVariant)
    else -> level20(replayVariant)
  }

  private fun level11(v: Int): LevelDefinition = chamberLevel(
    id = 11,
    title = "BACK DOOR ONLY",
    subtitle = "Front door is strictly locked. Sneak behind it.",
    tiles = dedupeTiles(
      buildGroundRange(1, 9, 9),
      buildGroundRange(12, 20, 9),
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
        returnAfterDelay = 1.0f,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 14.5f else 15f, y = 8f, activationDelay = 0.25f),
    ),
    decor = listOf(
      DecorProp(x = 18.5f, y = 8f, kind = DecorKind.SIGN_LEFT, behavior = DecorBehavior.STATIC),
    ),
    door = FinishDoor(baseX = 16.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_RIGHT),
  )

  private fun level12(v: Int): LevelDefinition = chamberLevel(
    id = 12,
    title = "SKY CHIMNEY",
    subtitle = "Ground-level walk-ins are banned. Drop from the rafters.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(13, 16, 5),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 11f else 11.5f, y = 8f),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 7f, y = 8f),
    ),
    decor = listOf(
      DecorProp(x = 14f, y = 4f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.STATIC),
    ),
    door = FinishDoor(baseX = 17.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_ABOVE),
  )

  private fun level13(v: Int): LevelDefinition = chamberLevel(
    id = 13,
    title = "DOUBLE TAKE",
    subtitle = "Catch it once. Catch it twice across blinking air.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 9, 4),
      buildPlatformRow(14, 20, 4),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 10.5f, y = 4f, width = 2.5f, startSolid = true),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 14.5f else 15f, y = 8f),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      trollHopOffsetX = -12f,
      trollHopOffsetY = -5f,
      secondHopOffsetX = 11f,
      secondHopOffsetY = 0f,
    ),
  )

  private fun level14(v: Int): LevelDefinition = chamberLevel(
    id = 14,
    title = "THREE-CARD MONTE",
    subtitle = "Watch closely as the exit teleports behind your back.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(3, 8, 5),
      buildPlatformRow(10, 12, 7),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 5.5f, baseY = 4f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 14f else 13f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, swapsWithDecoyOnApproachId = 1),
  )

  private fun level15(v: Int): LevelDefinition = chamberLevel(
    id = 15,
    title = "DOOR MOVES FLOOR",
    subtitle = "Wrong doors sabotage the ground behind you.",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(11, 20, 9),
      buildPlatformRow(14, 20, 4),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 8f,
        startY = 9f,
        targetX = 8f,
        targetY = 12f,
        width = 3f,
        height = 3f,
        triggerXMin = 7.5f,
        triggerXMax = 11.5f,
        armed = false,
        returnAfterDelay = 1.0f,
        message = "DOOR BETRAYED YOU!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = if (v == 1) 5.5f else 6f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE, armsSlidingFloorIds = listOf(1)),
      DecoyDoor(id = 2, baseX = 12.5f, baseY = 8f, behavior = DecoyDoorBehavior.BOUNCE_UP),
      DecoyDoor(id = 3, baseX = 18f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 1.8f),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f, hiddenUntilDecoyId = 3),
  )

  private fun level16(v: Int): LevelDefinition = chamberLevel(
    id = 16,
    title = "NO WALK-INS",
    subtitle = "Jump over the bridge and it vanishes. Walk into the door and it locks.",
    tiles = dedupeTiles(
      buildGroundRange(1, 13, 9),
      buildGroundRange(17, 20, 9),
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
        triggerXMax = 16.8f,
        triggerOnJump = true,
        returnAfterDelay = 1.0f,
        message = "DON'T JUMP YET!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 7.5f else 7f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WHILE_AIRBORNE),
  )

  private fun level17(v: Int): LevelDefinition = chamberLevel(
    id = 17,
    title = "FAKE LOCK PARADOX",
    subtitle = "It swapped. Then it pretended to lock. Try knocking again.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(7, 13, 6),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 10f, baseY = 5f, behavior = DecoyDoorBehavior.SWAP_WITH_REAL),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 5.5f else 6f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.AFTER_FAKE_LOCK),
  )

  private fun level18(v: Int): LevelDefinition = chamberLevel(
    id = 18,
    title = "BRAIN-FLIP EXIT",
    subtitle = "The decoy scrambles your brain. The real door wants left-side entry.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(2, 10, 4),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = if (v == 2) 13.5f else 14f, baseY = 8f, behavior = DecoyDoorBehavior.TWIST_REVERSE),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 8f, y = 8f),
    ),
    door = FinishDoor(baseX = 5.5f, baseY = 3f, approachRule = DoorApproachRule.FROM_LEFT),
  )

  private fun level19(v: Int): LevelDefinition = chamberLevel(
    id = 19,
    title = "RETURN TO SENDER",
    subtitle = "Flip the switch, warp the exit home, survive the return trip.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(9, 20, 9),
      buildPlatformRow(8, 12, 5),
      tileCol(15, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 10f,
        y = 4f,
        targetGateId = 1,
        movesDoorToX = 3.5f,
        movesDoorToY = 8f,
        armsSlidingFloorIds = listOf(1),
        revealsPopup = "BACK AT SPAWN!",
      ),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 6f,
        startY = 9f,
        targetX = 6f,
        targetY = 12f,
        width = 3f,
        height = 3f,
        triggerXMin = 5.5f,
        triggerXMax = 9.2f,
        armed = false,
        returnAfterDelay = 1.0f,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 13f else 13.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level20(v: Int): LevelDefinition = chamberLevel(
    id = 20,
    title = "DOOR SYNDICATE FINALE",
    subtitle = "Chase the runner to unlock the sky. Enter from the back.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(11, 19, 5),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7.5f, baseY = 8f, behavior = DecoyDoorBehavior.TWIST_REVERSE),
      DecoyDoor(id = 2, baseX = 16.5f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 3.0f, triggersSwitchId = 1),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 19f else 19.5f, y = 8f, revealsHiddenDoor = true, hidden = true, revealsPopup = "LOOK UP!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 18f, y = 8f),
    ),
    door = FinishDoor(
      baseX = 13.5f,
      baseY = 4f,
      requiredSwitchId = 1,
      hiddenUntilDecoyId = 2,
      approachRule = DoorApproachRule.FROM_RIGHT,
    ),
  )
}
