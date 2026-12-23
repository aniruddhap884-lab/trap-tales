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
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 7 — MULTI TROLL (Levels 61–70)
 * Three or more colliding troll systems firing in hilarious chain reactions.
 */
object CampaignWorld07 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    61 -> level61(replayVariant)
    62 -> level62(replayVariant)
    63 -> level63(replayVariant)
    64 -> level64(replayVariant)
    65 -> level65(replayVariant)
    66 -> level66(replayVariant)
    67 -> level67(replayVariant)
    68 -> level68(replayVariant)
    69 -> level69(replayVariant)
    else -> level70(replayVariant)
  }

  private fun level61(v: Int): LevelDefinition = chamberLevel(
    id = 61,
    title = "RHYTHM CHAOS",
    subtitle = "Toggle the bridge, hold your jump over the spike, then tiptoe in.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(13, 20, 9),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 6f, y = 8f, width = 3f, startSolid = false),
      JumpTogglePlatform(id = 2, x = 10f, y = 8f, width = 2f, startSolid = true),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 15f else 15.5f, y = 8f, triggerOnJump = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.NO_JUMP_NEARBY),
  )

  private fun level62(v: Int): LevelDefinition = chamberLevel(
    id = 62,
    title = "DOMINO BETRAYAL",
    subtitle = "Low road arms traps. High road flips the room.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(7, 14, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 5.5f, y = 8f),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "LOW",
        xMin = 8f,
        xMax = 13f,
        yMin = 7f,
        yMax = 10f,
        armsSlidingFloorIds = listOf(1),
        triggersEnvTwist = EnvTwist.LOW_FRICTION,
        twistDuration = 2.5f,
        popupText = "ICE ROAD!",
      ),
      RouteDecisionZone(
        id = 2,
        label = "HIGH",
        xMin = 8f,
        xMax = 13f,
        yMin = 2f,
        yMax = 6f,
        opensGateIds = listOf(1),
        disarmsHiddenSpikeIds = listOf(1),
        popupText = "GATE UNLOCKED!",
      ),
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
        triggerXMin = 11.5f,
        triggerXMax = 14.5f,
        armed = false,
        returnAfterDelay = 1.0f,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 15f else 14.5f, y = 8f, activationDelay = 0.25f),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 10f,
        startY = 1f,
        triggerXMin = 9f,
        triggerXMax = 11.5f,
        triggerYMax = 6f,
        groundStopY = 4f,
        confettiOnly = true,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level63(v: Int): LevelDefinition = chamberLevel(
    id = 63,
    title = "SLIPPERY ELEVATOR",
    subtitle = "Butter floor, jumpy lift, and a door that ditches you.",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(10, 14, 5),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "EXTRA SLIPPERY!"),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8f,
        startY = 8f,
        targetX = 8f,
        targetY = 5.5f,
        width = 2f,
        behavior = ReactiveBehavior.ELEVATOR_TEASE,
        message = "HOLD ON!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 11f,
        startY = 5f,
        targetX = 11f,
        targetY = 12f,
        width = 2.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
        message = "BYE LEDGE!",
      ),
    ),
    staticSpikes = listOf(
      StaticSpike(x = if (v == 1) 16f else 16.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, trollHopOffsetX = -5.5f, trollHopOffsetY = -4f),
  )

  private fun level64(v: Int): LevelDefinition = chamberLevel(
    id = 64,
    title = "THREE-WAY PRANK",
    subtitle = "Hidden wall, hidden switch, and three dishonest doors.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 9, 5),
      buildPlatformRow(13, 19, 5),
      tileCol(12, 1, 6, topAtStart = false),
      tileCol(17, 1, 7, topAtStart = false),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 12f, y = 7f, width = 1, height = 2),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 8f, heightTiles = 1, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 14f, y = 8f, targetGateId = 1, hidden = true, revealsPopup = "SECRET CLICK!"),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 6.5f, baseY = 4f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = 10f, baseY = 8f, behavior = DecoyDoorBehavior.BOUNCE_UP),
      DecoyDoor(id = 3, baseX = 16f, baseY = 4f, behavior = DecoyDoorBehavior.SWAP_WITH_REAL),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 11f else 11.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level65(v: Int): LevelDefinition = chamberLevel(
    id = 65,
    title = "JUMP FLOOR MADNESS",
    subtitle = "Everything here hates when you press Jump.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(14, 20, 9),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 7f,
        startY = 9f,
        targetX = 7f,
        targetY = 12f,
        width = 2.5f,
        height = 3f,
        triggerXMin = 6.2f,
        triggerXMax = 10.5f,
        triggerOnJump = true,
        returnAfterDelay = 1.0f,
        message = "NO JUMPING!",
      ),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 10f,
        startY = 9f,
        targetX = 10f,
        targetY = 7f,
        width = 3f,
        behavior = ReactiveBehavior.SLIDE_ON_JUMP,
        triggerRadius = 3.5f,
        message = "WHOOP!",
      ),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = if (v == 1) 16f else 15.5f,
        startY = 1f,
        triggerXMin = 14.5f,
        triggerXMax = 18f,
        triggerYMax = 9.5f,
        groundStopY = 8f,
        triggerOnJump = true,
      ),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL),
  )

  private fun level66(v: Int): LevelDefinition = chamberLevel(
    id = 66,
    title = "BACKDOOR BOUNCE",
    subtitle = "Bush launch to blink-ledge, dodge the block, circle behind!",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildPlatformRow(10, 20, 5),
    ),
    decor = listOf(
      DecorProp(x = 5.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 7.5f, y = 6.5f, width = 2f, startSolid = true),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = if (v == 2) 19.6f else 19.8f,
        startY = 4f,
        targetX = 11f,
        targetY = 4f,
        triggerXMin = 13f,
        triggerXMax = 16.5f,
        speed = 9.5f,
      ),
    ),
    door = FinishDoor(baseX = 18f, baseY = 4f, approachRule = DoorApproachRule.FROM_RIGHT),
  )

  private fun level67(v: Int): LevelDefinition = chamberLevel(
    id = 67,
    title = "SWITCHEROO TOWER",
    subtitle = "Climb for the save, flip gravity, race the door!",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(2, 6, 4),
      buildPlatformRow(9, 13, 6),
      buildPlatformRow(15, 20, 4),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7f, y = 6f, width = 2f),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 7.5f, y = 8f),
      SpringPad(id = 2, x = if (v == 1) 14f else 14.2f, y = 8f),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 10f, baseY = 5f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 2.0f),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 18f,
        y = 3f,
        movesDoorToX = 3.5f,
        movesDoorToY = 3f,
        triggersEnvTwist = EnvTwist.LOW_GRAVITY,
        twistDuration = 4.0f,
        revealsPopup = "GRAVITY SHIFT!",
      ),
    ),
    door = FinishDoor(baseX = 16f, baseY = 3f),
  )

  private fun level68(v: Int): LevelDefinition = chamberLevel(
    id = 68,
    title = "TRAP SYMPHONY",
    subtitle = "Fading bridges, fake confetti, and a patient door.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(13, 20, 9),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 5f, y = 8f, width = 2.2f, vanishDelay = 0.45f),
      DisappearingPlatform(id = 2, x = 8.5f, y = 7.5f, width = 2.2f, vanishDelay = 0.45f),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 15.5f, y = 8f, targetGateId = 1),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 14f else 14.5f, y = 8f, armed = false, activationDelay = 0.25f),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = 13.5f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        armsHiddenSpikeIds = listOf(1),
      ),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL),
  )

  private fun level69(v: Int): LevelDefinition = chamberLevel(
    id = 69,
    title = "GRAVITY PING PONG",
    subtitle = "Lead boots on the left. Moon shoes on the right.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 8, 7),
      buildPlatformRow(13, 19, 4),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 10.5f, twist = EnvTwist.HIGH_GRAVITY, bannerText = "HEAVY FEET!"),
      EnvZone(id = 2, xMin = 11f, xMax = 21f, twist = EnvTwist.LOW_GRAVITY, bannerText = "MOON WALK!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 9.5f, y = 8f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 10f,
        startY = 5f,
        targetX = 12f,
        targetY = 5f,
        width = 2f,
        behavior = ReactiveBehavior.SHY_SLIDE,
        message = "SHY STEP!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = if (v == 1) 15f else 15.5f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.5f),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f),
  )

  private fun level70(v: Int): LevelDefinition = chamberLevel(
    id = 70,
    title = "MULTI TROLL FINALE",
    subtitle = "Every trick in the book, all at once.",
    tiles = dedupeTiles(
      buildGroundRange(1, 10, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(4, 9, 4),
      buildPlatformRow(13, 19, 4),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    decor = listOf(
      DecorProp(x = 6f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_RUN_AWAY, runOffsetX = 2.2f, revealsSwitchId = 1),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 6f, y = 8f, targetGateId = 1, hidden = true, revealsPopup = "BUSH SWITCH!"),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 11f, y = 8f, width = 2.5f, startSolid = true),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = if (v == 2) 15.5f else 16f, baseY = 8f, trollKind = CheckpointTroll.FAKE_SPRING),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 10f,
        startY = 4f,
        targetX = 10f,
        targetY = 12f,
        width = 2.5f,
        behavior = ReactiveBehavior.CRUMBLE_AFTER_PASS,
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 5f, baseY = 3f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      swapsWithDecoyOnApproachId = 1,
      approachRule = DoorApproachRule.AFTER_FAKE_LOCK,
    ),
  )
}
