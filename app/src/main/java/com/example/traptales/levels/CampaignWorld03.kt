package com.example.traptales.levels

import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 3 — GROUND TROLL (Levels 21–30)
 * Floors, bridges, and ledges that split, retreat, crumble after passing, or betray return trips.
 */
object CampaignWorld03 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    21 -> level21(replayVariant)
    22 -> level22(replayVariant)
    23 -> level23(replayVariant)
    24 -> level24(replayVariant)
    25 -> level25(replayVariant)
    26 -> level26(replayVariant)
    27 -> level27(replayVariant)
    28 -> level28(replayVariant)
    29 -> level29(replayVariant)
    else -> level30(replayVariant)
  }

  private fun level21(v: Int): LevelDefinition = chamberLevel(
    id = 21,
    title = "BURNED BRIDGES",
    subtitle = "The floor remembers every step you take behind you.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(14, 15, 9),
      buildGroundRange(18, 20, 9),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 6f,
        startY = 8f,
        targetX = 6f,
        targetY = 13f,
        width = 3f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        speed = 11f,
        vanishAfterSettle = true,
        message = "NO GOING BACK!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 10f,
        startY = 8f,
        targetX = 12f,
        targetY = 8f,
        width = 2.5f,
        behavior = ReactiveBehavior.SHY_SLIDE,
        triggerRadius = 2.3f,
        speed = 7.5f,
        message = "EXCUSE ME!",
      ),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 16f,
        startY = 9f,
        targetX = 16f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 15.2f,
        triggerXMax = 18.0f,
        returnAfterDelay = 1.0f,
        message = "ALMOST THERE!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 4f else 3.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level22(v: Int): LevelDefinition = chamberLevel(
    id = 22,
    title = "RETURN BETRAYAL",
    subtitle = "Getting the switch is easy. Walking back is the prank.",
    spawnX = 6.2f,
    spawnY = 8.05f,
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(9, 12, 9),
      buildGroundRange(15, 20, 9),
      tileCol(4, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 4f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 18.5f,
        y = 8f,
        targetGateId = 1,
        armsHiddenSpikeIds = listOf(1),
        revealsPopup = "NOW GO BACK!",
      ),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 7f,
        startY = 9f,
        targetX = 7f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 6.2f,
        triggerXMax = 9.8f,
        triggerAfterPassX = 16.0f,
        returnAfterDelay = 1.1f,
        message = "SURPRISE PIT!",
      ),
      SlidingFloorTrap(
        id = 2,
        startX = 13f,
        startY = 9f,
        targetX = 13f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 12.2f,
        triggerXMax = 15.8f,
        triggerAfterPassX = 16.0f,
        returnAfterDelay = 1.1f,
        message = "ANOTHER ONE!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = if (v == 2) 10f else 11f,
        y = 8f,
        armed = false,
      ),
    ),
    door = FinishDoor(baseX = 2.0f, baseY = 8f, requiredSwitchId = 1),
  )

  private fun level23(v: Int): LevelDefinition = chamberLevel(
    id = 23,
    title = "EARTHQUAKE SPLIT",
    subtitle = "The floor refuses to stay in one piece.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(9, 12, 6),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 7f,
        startY = 9f,
        targetX = 5.5f,
        targetY = 9f,
        width = 3f,
        height = 3f,
        triggerXMin = 6.5f,
        triggerXMax = 11.5f,
        speed = 9f,
        returnAfterDelay = 1.1f,
        message = "LEFT!",
      ),
      SlidingFloorTrap(
        id = 2,
        startX = 11f,
        startY = 9f,
        targetX = 12.5f,
        targetY = 9f,
        width = 3f,
        height = 3f,
        triggerXMin = 6.5f,
        triggerXMax = 11.5f,
        speed = 9f,
        returnAfterDelay = 1.1f,
        message = "RIGHT!",
      ),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 15f,
        startY = 7f,
        targetX = 15f,
        targetY = 7.5f,
        width = 3f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "BOOP!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 17f else 16f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level24(v: Int): LevelDefinition = chamberLevel(
    id = 24,
    title = "SHY ELEVATOR",
    subtitle = "Platforms that panic when you step on them.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(16, 20, 5),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 6f,
        startY = 8f,
        targetX = 8.5f,
        targetY = 8f,
        width = 2.5f,
        behavior = ReactiveBehavior.SHY_SLIDE,
        triggerRadius = 2.5f,
        speed = 7.0f,
        message = "WHOA!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 12f,
        startY = 8f,
        targetX = 12f,
        targetY = 4.5f,
        width = 2.5f,
        behavior = ReactiveBehavior.ELEVATOR_TEASE,
        speed = 6.5f,
        message = "GOING UP!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 17f else 16.5f, y = 4f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 4f),
  )

  private fun level25(v: Int): LevelDefinition = chamberLevel(
    id = 25,
    title = "TWIN BRIDGES",
    subtitle = "One bridge is brick. One bridge is pure hope.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(9, 13, 9),
      buildGroundRange(16, 20, 5),
      buildPlatformRow(6, 8, 7),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 10f, y = 7f, width = 3f),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 11f else 11.5f, y = 8f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 17f, y = 4f, activationDelay = 0.25f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 4f),
  )

  private fun level26(v: Int): LevelDefinition = chamberLevel(
    id = 26,
    title = "PATIENCE FLOOR",
    subtitle = "Some floors wait a second before betraying you.",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(11, 14, 9),
      buildGroundRange(17, 20, 9),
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
        triggerXMin = 7.4f,
        triggerXMax = 11.2f,
        activationDelay = 0.34f,
        returnAfterDelay = 1.0f,
        message = "TOO SLOW!",
      ),
    ),
    decor = listOf(
      DecorProp(
        x = 12.5f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 2.4f,
        armsHiddenSpikeIds = listOf(1),
        popupText = "GOOD LUCK!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 13f else 12.5f, y = 8f, armed = false),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 15f, y = 8f, width = 2f, vanishDelay = 0.40f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level27(v: Int): LevelDefinition = chamberLevel(
    id = 27,
    title = "ONE WAY STAIRS",
    subtitle = "Every step vanishes once you leave it behind.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(17, 20, 5),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 5f,
        startY = 8f,
        targetX = 5f,
        targetY = 13f,
        width = 2.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        speed = 11f,
        vanishAfterSettle = true,
        message = "BYE STEP 1!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 9f,
        startY = 6.5f,
        targetX = 9f,
        targetY = 13f,
        width = 2.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        speed = 11f,
        vanishAfterSettle = true,
        message = "BYE STEP 2!",
      ),
      ReactivePlatform(
        id = 3,
        startX = 13f,
        startY = 5f,
        targetX = 13f,
        targetY = 13f,
        width = 2.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        speed = 11f,
        vanishAfterSettle = true,
        message = "BYE STEP 3!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 17.5f else 17f, y = 4f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 4f),
  )

  private fun level28(v: Int): LevelDefinition = chamberLevel(
    id = 28,
    title = "SLIPPERY TRAP",
    subtitle = "Careful braking on polished dungeon tile.",
    tiles = dedupeTiles(
      buildGroundRange(1, 9, 9),
      buildGroundRange(12, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 4.5f, xMax = 16.5f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICE FLOOR!"),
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
        triggerXMin = 9.0f,
        triggerXMax = 12.2f,
        returnAfterDelay = 1.0f,
        message = "SLIP!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(
        id = 1,
        x = if (v == 2) 15f else 14f,
        y = 8f,
        activationDelay = 0.22f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level29(v: Int): LevelDefinition = chamberLevel(
    id = 29,
    title = "SKY BRIDGE SWITCH",
    subtitle = "Ride the lift, flip the switch, don't look down.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(17, 20, 9),
      tileCol(17, 1, 6, topAtStart = false),
      buildPlatformRow(14, 16, 5),
    ),
    moving = listOf(
      MovingPlatform(id = 1, startX = 5f, startY = 8f, endX = 11f, endY = 5f, width = 2.5f, speed = 2.8f),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 1) 15.5f else 15f,
        y = 4f,
        targetGateId = 1,
        revealsPopup = "GATE OPEN!",
      ),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 11.5f,
        startY = 9f,
        targetX = 11.5f,
        targetY = 9f,
        width = 5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 11f,
        triggerXMax = 16.5f,
        triggerYMin = 7.8f,
        message = "NICE CATCH!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level30(v: Int): LevelDefinition = chamberLevel(
    id = 30,
    title = "GROUND TROLL FINALE",
    subtitle = "Every tile in this room has trust issues.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(17, 20, 5),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 5f,
        startY = 9f,
        targetX = 5f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 4.2f,
        triggerXMax = 7.5f,
        returnAfterDelay = 1.0f,
        message = "FIRST FLOOR!",
      ),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8f,
        startY = 9f,
        targetX = 8f,
        targetY = 9f,
        width = 3f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 7.5f,
        triggerXMax = 11.2f,
        triggerYMin = 7.8f,
        message = "SAVED!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 11.5f,
        startY = 8f,
        targetX = 11.5f,
        targetY = 5f,
        width = 2f,
        behavior = ReactiveBehavior.ELEVATOR_TEASE,
        speed = 6.8f,
        message = "LIFT!",
      ),
      ReactivePlatform(
        id = 3,
        startX = 14f,
        startY = 5f,
        targetX = 14f,
        targetY = 13f,
        width = 2.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        speed = 11f,
        vanishAfterSettle = true,
        message = "GOODBYE!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 2) 17.5f else 17f, y = 4f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 4f, approachRule = DoorApproachRule.AFTER_FAKE_LOCK),
  )
}
