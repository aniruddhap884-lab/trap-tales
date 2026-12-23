package com.example.traptales.levels

import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 2 — DOOR TROLL (Levels 11–20)
 * Exits that flee, swap, bounce, demand back-door entry, or refuse jump-happy players.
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
    title = "BACK ENTRANCE",
    subtitle = "Front door is strictly closed. Walk in from behind.",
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
        speed = 9.5f,
        returnAfterDelay = 1.0f,
        message = "WHOOPS!",
      ),
    ),
    decor = listOf(
      DecorProp(x = 15f, y = 8f, kind = DecorKind.SIGN_LEFT, behavior = DecorBehavior.STATIC),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 6f else 7f, y = 8f),
    ),
    door = FinishDoor(baseX = 17.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_RIGHT),
  )

  private fun level12(v: Int): LevelDefinition = chamberLevel(
    id = 12,
    title = "THREE DOORS ONE LIE",
    subtitle = "Pick a door. Any door.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(15, 19, 5),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7.5f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = 12.5f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 3.0f),
      DecoyDoor(id = 3, baseX = 18.0f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 16f else 17f, y = 8f, armed = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 14.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 17f, baseY = 4f, hiddenUntilDecoyId = 2),
  )

  private fun level13(v: Int): LevelDefinition = chamberLevel(
    id = 13,
    title = "SHY RUNNER",
    subtitle = "Come back here!",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(8, 12, 5),
      buildPlatformRow(16, 20, 5),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 13f, y = 5f, width = 2f, vanishDelay = 0.5f),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 14f else 15f, y = 8f),
    ),
    door = FinishDoor(
      baseX = 18f,
      baseY = 8f,
      trollHopOffsetX = -8f,
      trollHopOffsetY = -4f,
      secondHopOffsetX = 8f,
      secondHopOffsetY = 0f,
    ),
  )

  private fun level14(v: Int): LevelDefinition = chamberLevel(
    id = 14,
    title = "SHELL GAME",
    subtitle = "Keep your eyes on the real exit.",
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
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      swapsWithDecoyOnApproachId = 1,
    ),
  )

  private fun level15(v: Int): LevelDefinition = chamberLevel(
    id = 15,
    title = "CALM WALK ONLY",
    subtitle = "Jumping near the exit hurts its feelings.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 7f else 6f, y = 8f),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 14f,
        startY = 9f,
        targetX = 14f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 13.5f,
        triggerXMax = 16.5f,
        triggerOnJump = true,
        speed = 11f,
        returnAfterDelay = 1.0f,
        message = "SAID NO JUMPING!",
      ),
    ),
    decor = listOf(
      DecorProp(x = 12.5f, y = 8f, kind = DecorKind.SIGN_WAIT, behavior = DecorBehavior.STATIC),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      approachRule = DoorApproachRule.NO_JUMP_NEARBY,
    ),
  )

  private fun level16(v: Int): LevelDefinition = chamberLevel(
    id = 16,
    title = "CHIMNEY DROP",
    subtitle = "Side doors are overrated. Drop in from the roof.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(13, 16, 5),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 11.5f, y = 8f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 8f else 7f, y = 8f, activationDelay = 0.25f),
    ),
    decor = listOf(
      DecorProp(x = 14f, y = 4f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.STATIC),
    ),
    door = FinishDoor(
      baseX = 17.5f,
      baseY = 8f,
      approachRule = DoorApproachRule.FROM_ABOVE,
    ),
  )

  private fun level17(v: Int): LevelDefinition = chamberLevel(
    id = 17,
    title = "WAIT A SECOND",
    subtitle = "Did it lock? Or did it swap?",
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
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      approachRule = DoorApproachRule.AFTER_FAKE_LOCK,
    ),
  )

  private fun level18(v: Int): LevelDefinition = chamberLevel(
    id = 18,
    title = "DOOR ELEVATOR",
    subtitle = "Step inside for a surprise lift.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(15, 20, 4),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 7f, y = 8f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 13f else 12f, y = 8f, activationDelay = 0.25f),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 18.5f, baseY = 8f, behavior = DecoyDoorBehavior.BOUNCE_UP),
    ),
    door = FinishDoor(baseX = 17f, baseY = 3f),
  )

  private fun level19(v: Int): LevelDefinition = chamberLevel(
    id = 19,
    title = "RETURN TO SENDER",
    subtitle = "The switch opens the gate... and moves your target.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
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
        width = 2f,
        height = 3f,
        triggerXMin = 5.5f,
        triggerXMax = 8.5f,
        armed = false,
        returnAfterDelay = 1.0f,
        message = "RETURN TRIP!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 13f else 14f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level20(v: Int): LevelDefinition = chamberLevel(
    id = 20,
    title = "DOOR TROLL FINALE",
    subtitle = "Real doors don't scramble your brain. Or do they?",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(11, 19, 5),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 7.5f, baseY = 8f, behavior = DecoyDoorBehavior.TWIST_REVERSE),
      DecoyDoor(id = 2, baseX = 17.5f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.0f, triggersSwitchId = 1),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 2) 19f else 19.5f,
        y = 8f,
        revealsHiddenDoor = true,
        hidden = true,
        revealsPopup = "LOOK UP LEFT!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 18.5f, y = 8f),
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
