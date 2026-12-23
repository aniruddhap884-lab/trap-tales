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
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.JumpTogglePlatform
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 10 — ULTIMATE TROLL (Levels 91–100)
 * Peak troll choreography culminating in the Stage 100 Masterpiece.
 */
object CampaignWorld10 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    91 -> level91(replayVariant)
    92 -> level92(replayVariant)
    93 -> level93(replayVariant)
    94 -> level94(replayVariant)
    95 -> level95(replayVariant)
    96 -> level96(replayVariant)
    97 -> level97(replayVariant)
    98 -> level98(replayVariant)
    99 -> level99(replayVariant)
    else -> level100(replayVariant)
  }

  private fun level91(v: Int): LevelDefinition = chamberLevel(
    id = 91,
    title = "DEJA VU NIGHTMARE",
    subtitle = "Wait... wasn't this Level 1?!",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(10, 20, 9),
      buildPlatformRow(14, 20, 5),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 8f,
        startY = 9f,
        targetX = 8f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 7.4f,
        triggerXMax = 10.6f,
        returnAfterDelay = 1.0f,
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = if (v == 1) 19.8f else 20.0f,
        startY = 8f,
        targetX = 11f,
        targetY = 8f,
        triggerXMin = 11.5f,
        triggerXMax = 15.5f,
        speed = 11.5f,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 13f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, trollHopOffsetX = 0f, trollHopOffsetY = -4f),
  )

  private fun level92(v: Int): LevelDefinition = chamberLevel(
    id = 92,
    title = "GRAVITY TORTURE",
    subtitle = "Fall into invisible safety, dodge the drop-spike.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(13, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 9.5f, twist = EnvTwist.HIGH_GRAVITY, bannerText = "HEAVY!"),
      EnvZone(id = 2, xMin = 10f, xMax = 21f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 5f, y = 8f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 7.5f,
        startY = 9f,
        targetX = 7.5f,
        targetY = 9f,
        width = 4f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 6.5f,
        triggerXMax = 12f,
        triggerYMin = 4.5f,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 14.5f else 15f, y = 8f, triggerOnFall = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level93(v: Int): LevelDefinition = chamberLevel(
    id = 93,
    title = "THE BETRAYAL GARDEN",
    subtitle = "Botany has never been this hostile.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(9, 14, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    decor = listOf(
      DecorProp(x = 4.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.STATIC),
      DecorProp(x = 7.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE),
      DecorProp(x = 12f, y = 4f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_AMBUSH, runOffsetX = -2.5f),
      DecorProp(x = 14f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_RUN_AWAY, runOffsetX = 1.5f, revealsSwitchId = 1),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 14f, y = 8f, targetGateId = 1, hidden = true, revealsPopup = "GARDEN KEY!"),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = if (v == 1) 10f else 10.5f, baseY = 4f, behavior = DecoyDoorBehavior.TWIST_REVERSE),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level94(v: Int): LevelDefinition = chamberLevel(
    id = 94,
    title = "PHANTOM GAUNTLET",
    subtitle = "Fake stone, blinking ledges, and a roof drop exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(14, 20, 9),
      buildPlatformRow(13, 17, 5),
      tileCol(5, 1, 6, topAtStart = false),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 5f, y = 7f, width = 1, height = 2),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 8f, y = 8f, width = 2f, startSolid = true),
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
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 15f else 15.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_ABOVE),
  )

  private fun level95(v: Int): LevelDefinition = chamberLevel(
    id = 95,
    title = "CLOCKWORK CHAOS",
    subtitle = "Ride, crumble, bounce, survive.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(14, 20, 9),
      buildPlatformRow(14, 20, 4),
    ),
    moving = listOf(
      MovingPlatform(id = 1, startX = 5f, startY = 8f, endX = 8.5f, endY = 8f, width = 2f, speed = 2.6f),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 11f, y = 8f, width = 2f, vanishDelay = 0.4f),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = if (v == 1) 15.5f else 16f, baseY = 8f, trollKind = CheckpointTroll.FAKE_SPRING),
    ),
    falling = listOf(
      FallingBlockTrap(id = 1, startX = 15f, startY = 1f, triggerXMin = 14f, triggerXMax = 16.5f, triggerYMax = 5f, groundStopY = 3f, warnDelay = 0.25f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 3f),
  )

  private fun level96(v: Int): LevelDefinition = chamberLevel(
    id = 96,
    title = "PARANOIA PEAK",
    subtitle = "Trust the shaking bridge, flip the room, race back up!",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(16, 20, 9),
      buildPlatformRow(2, 6, 4),
      buildPlatformRow(15, 20, 4),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6f, y = 9f, width = 3f),
      FakeSafePlatform(id = 2, x = 12.5f, y = 9f, width = 3f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 9.5f,
        startY = 9f,
        targetX = 9.5f,
        targetY = 9.35f,
        width = 2.5f,
        behavior = ReactiveBehavior.SCARE_DIP,
      ),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 18.5f,
        y = 8f,
        movesDoorToX = 3.5f,
        movesDoorToY = 3f,
        triggersEnvTwist = EnvTwist.REVERSE_CONTROLS,
        twistDuration = 4.0f,
        revealsPopup = "REVERSE RETURN!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 16.5f else 17f, y = 8f),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 8f, y = 4f, width = 2.5f, startSolid = true),
      JumpTogglePlatform(id = 2, x = 12f, y = 4f, width = 2.5f, startSolid = false),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f),
  )

  private fun level97(v: Int): LevelDefinition = chamberLevel(
    id = 97,
    title = "DECOY SYNDICATE",
    subtitle = "The decoys run the whole room.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(7, 13, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 5.5f, y = 8f),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "UPPER_GATE",
        xMin = 7.5f,
        xMax = 12.5f,
        yMin = 2f,
        yMax = 6f,
        opensGateIds = listOf(1),
        popupText = "GATE OPENED!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 10f, baseY = 4f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = if (v == 1) 14f else 14.5f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 3.0f),
      DecoyDoor(id = 3, baseX = 12f, baseY = 8f, behavior = DecoyDoorBehavior.BOUNCE_UP),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, swapsWithDecoyOnApproachId = 1),
  )

  private fun level98(v: Int): LevelDefinition = chamberLevel(
    id = 98,
    title = "ABSOLUTE ZERO",
    subtitle = "Slip, drop, dodge the jump-rusher, freeze at the exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 8, 9),
      buildGroundRange(12, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "SOLID ICE!"),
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
        triggerXMin = 8.5f,
        triggerXMax = 11.5f,
        triggerAfterPassX = 11.5f,
        returnAfterDelay = 1.0f,
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = if (v == 2) 19.8f else 20.0f,
        startY = 8f,
        targetX = 12f,
        targetY = 8f,
        triggerXMin = 12f,
        triggerXMax = 16f,
        triggerOnJump = true,
        speed = 11.0f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL, waitRequiredSec = 0.8f),
  )

  private fun level99(v: Int): LevelDefinition = chamberLevel(
    id = 99,
    title = "ONE MORE THING",
    subtitle = "Almost at 100! Surely the exit won't prank you twice.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(3, 8, 4),
      buildPlatformRow(14, 20, 4),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 9.5f, y = 8f),
      SpringPad(id = 2, x = if (v == 1) 13.2f else 13.5f, y = 8f),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = 15f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        armsHiddenSpikeIds = listOf(1),
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 11.5f, y = 8f, armed = false, activationDelay = 0.25f),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 9.5f, y = 4.5f, width = 3f, startSolid = true),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      trollHopOffsetX = -14.0f,
      trollHopOffsetY = -5f,
      secondHopOffsetX = 13.0f,
      secondHopOffsetY = 0f,
    ),
  )

  private fun level100(v: Int): LevelDefinition = chamberLevel(
    id = 100,
    title = "THE FINAL PRANK",
    subtitle = "Stage 100: Every rule breaks one last time. Good luck!",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(14, 20, 9),
      buildPlatformRow(3, 7, 4),
      buildPlatformRow(14, 20, 4),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    decor = listOf(
      DecorProp(x = 5.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE, popupText = "FINAL BOOST!"),
      DecorProp(x = 15f, y = 8f, kind = DecorKind.SIGN_SKULL, behavior = DecorBehavior.FLIP_SIGN, popupText = "ALMOST?"),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 8.5f, y = 8f, width = 2f, startSolid = true),
      JumpTogglePlatform(id = 2, x = 11.5f, y = 7.5f, width = 2f, startSolid = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 2) 15.5f else 16f,
        y = 8f,
        targetGateId = 1,
        triggersEnvTwist = EnvTwist.LOW_GRAVITY,
        twistDuration = 4.5f,
        revealsPopup = "FINAL GATE!",
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = 14.2f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        armsHiddenSpikeIds = listOf(1),
        movesDoorToX = 18.5f,
        movesDoorToY = 3f,
      ),
      CheckpointFlag(
        id = 2,
        baseX = 16f,
        baseY = 3f,
        trollKind = CheckpointTroll.JOKE_SAVE,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 17.5f, y = 8f, armed = false, activationDelay = 0.25f),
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
        message = "GOODBYE FLOOR!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 8f,
        startY = 4.5f,
        targetX = 8f,
        targetY = 4.85f,
        width = 2.5f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "HEART ATTACK!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 4.5f, baseY = 3f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 19.2f, y = 8f),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      swapsWithDecoyOnApproachId = 1,
      approachRule = DoorApproachRule.AFTER_FAKE_LOCK,
    ),
  )
}
