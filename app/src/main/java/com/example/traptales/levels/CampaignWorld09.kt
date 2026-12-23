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
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 9 — ADVANCED MULTI-STAGE TROLLS (Levels 81–90)
 * Multi-layered bluffs combining stacked decoys, ambush triggers,
 * post-checkpoint floor collapses, and precision timing traps.
 */
object CampaignWorld09 {
  fun build(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    81 -> level81(replayVariant)
    82 -> level82(replayVariant)
    83 -> level83(replayVariant)
    84 -> level84(replayVariant)
    85 -> level85(replayVariant)
    86 -> level86(replayVariant)
    87 -> level87(replayVariant)
    88 -> level88(replayVariant)
    89 -> level89(replayVariant)
    else -> level90(replayVariant)
  }

  private fun level81(v: Int): LevelDefinition = chamberLevel(
    id = 81,
    title = "BLINK DISCIPLINE",
    subtitle = "Blink across three sky platforms, then freeze your jump thumb.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(15, 20, 9),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 5.5f, y = 8f, width = 2.2f, startSolid = true),
      JumpTogglePlatform(id = 2, x = if (v == 1) 8.8f else 9f, y = 7f, width = 2.2f, startSolid = false),
      JumpTogglePlatform(id = 3, x = 12f, y = 8f, width = 2.2f, startSolid = true),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 16.5f,
        startY = 1f,
        width = 1.5f,
        height = 1.0f,
        triggerXMin = 15f,
        triggerXMax = 18f,
        triggerYMax = 9.5f,
        groundStopY = 8f,
        triggerOnJump = true,
        safeAfterLand = false,
      ),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f, approachRule = DoorApproachRule.NO_JUMP_NEARBY),
  )

  private fun level82(v: Int): LevelDefinition = chamberLevel(
    id = 82,
    title = "FIVE DOOR PARADOX",
    subtitle = "Four fake exits. Chase the fleeing one, then sneak behind its roof twin.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 8, 5),
      buildPlatformRow(14, 19, 5),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 6f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = 10f, baseY = 8f, behavior = DecoyDoorBehavior.TWIST_REVERSE),
      DecoyDoor(id = 3, baseX = 6f, baseY = 4f, behavior = DecoyDoorBehavior.BOUNCE_UP),
      DecoyDoor(id = 4, baseX = if (v == 2) 15.8f else 16f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 2.5f),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 14.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 17f, baseY = 4f, hiddenUntilDecoyId = 4, approachRule = DoorApproachRule.FROM_RIGHT),
  )

  private fun level83(v: Int): LevelDefinition = chamberLevel(
    id = 83,
    title = "NERVES OF STEEL",
    subtitle = "Stand dead still under the falling block. Ignore the angry shrub above.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(8, 12, 6),
    ),
    decor = listOf(
      DecorProp(x = 10.5f, y = 5f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_AMBUSH, runOffsetX = -2.5f),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 1) 6.5f else 7f, y = 8f, triggerOnJump = true),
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
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL, waitRequiredSec = 0.85f),
  )

  private fun level84(v: Int): LevelDefinition = chamberLevel(
    id = 84,
    title = "TWO-STAGE BETRAYAL",
    subtitle = "The flag breaks the lower bridge AND the floor right beside it.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(12, 12, 9),
      buildGroundRange(16, 20, 9),
      buildPlatformRow(2, 6, 4),
      buildPlatformRow(8, 13, 5),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6f, y = 9f, width = 6f, onlyFakeAfterCheckpoint = true),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 13f,
        startY = 9f,
        targetX = 13f,
        targetY = 12f,
        width = 3f,
        height = 3f,
        triggerXMin = 12.5f,
        triggerXMax = 16f,
        armed = false,
        returnAfterDelay = 1.0f,
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = if (v == 2) 17f else 17.5f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        armsSlidingFloorIds = listOf(1),
        movesDoorToX = 3f,
        movesDoorToY = 3f,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 16.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level85(v: Int): LevelDefinition = chamberLevel(
    id = 85,
    title = "SHY CIRCUIT",
    subtitle = "Bounce the bush to press Switch 1 upstairs, then pass the brick illusion.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 9, 5),
      tileCol(14, 1, 6, topAtStart = false),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    decor = listOf(
      DecorProp(x = if (v == 1) 11f else 11.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 9.5f, y = 8f),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 14f, y = 7f, width = 1, height = 2),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 6.5f, y = 4f, revealsPopup = "1/2 ARMED!"),
      SwitchPlate(id = 2, x = 15.5f, y = 8f, requiresSwitchId = 1, targetGateId = 1, revealsPopup = "2/2 OPEN!"),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level86(v: Int): LevelDefinition = chamberLevel(
    id = 86,
    title = "CHASING THE ESCAPE",
    subtitle = "Crumbly start, cowardly lift, and a silent walk to the exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(14, 20, 9),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 5.5f, y = 8.5f, width = 2.2f, vanishDelay = 0.4f),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = if (v == 2) 8.2f else 8.5f,
        startY = 8f,
        endX = 11.5f,
        endY = 8f,
        width = 2.5f,
        speed = 5.5f,
        runsAwayFromPlayer = true,
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = 19.75f,
        startY = 8f,
        targetX = 14f,
        targetY = 8f,
        triggerXMin = 14.2f,
        triggerXMax = 17.5f,
        triggerOnJump = true,
        speed = 11f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level87(v: Int): LevelDefinition = chamberLevel(
    id = 87,
    title = "DOUBLE HOP ESCORT",
    subtitle = "Scoot-spring up to chase the fleeing exit twice across sky toggles.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(13, 20, 9),
      buildPlatformRow(4, 10, 4),
      buildPlatformRow(14, 20, 4),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 7f,
        startY = 9f,
        targetX = 7f,
        targetY = 9.35f,
        width = 6f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "STILL SOLID!",
      ),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 11f, y = 4f, width = 2.5f, startSolid = true),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 14f else 14.5f, y = 8f, scootOnApproachX = 1.5f),
    ),
    door = FinishDoor(
      baseX = 17.5f,
      baseY = 8f,
      trollHopOffsetX = -11f,
      trollHopOffsetY = -5f,
      secondHopOffsetX = 11f,
      secondHopOffsetY = 0f,
    ),
  )

  private fun level88(v: Int): LevelDefinition = chamberLevel(
    id = 88,
    title = "THREE SIGNS OF DOOM",
    subtitle = "Two liar signs, a warp flag, and a bush hiding both key and spike.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    decor = listOf(
      DecorProp(x = 4.5f, y = 8f, kind = DecorKind.SIGN_RIGHT, behavior = DecorBehavior.FLIP_SIGN),
      DecorProp(x = 7.5f, y = 8f, kind = DecorKind.SIGN_LEFT, behavior = DecorBehavior.SIGN_FALL_DOWN),
      DecorProp(
        x = if (v == 2) 12f else 12.5f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 1.5f,
        revealsSwitchId = 1,
        armsHiddenSpikeIds = listOf(1),
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 10f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 12f else 12.5f, y = 8f, hidden = true, targetGateId = 1, revealsPopup = "WATCH OUT!"),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 14.5f, y = 8f, armed = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level89(v: Int): LevelDefinition = chamberLevel(
    id = 89,
    title = "MACH 5 SHELL GAME",
    subtitle = "Ice-speed shell swap! Race back left and double-tap the real exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 9, 9),
      buildGroundRange(13, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICE RINK!"),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 1) 3.8f else 3.5f,
        y = 8f,
        triggersEnvTwist = EnvTwist.SUPER_SPEED,
        twistDuration = 5.0f,
        revealsPopup = "MACH 5!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 5.5f, baseY = 8f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    staticSpikes = listOf(
      StaticSpike(x = 15f, y = 8f),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      swapsWithDecoyOnApproachId = 1,
      approachRule = DoorApproachRule.AFTER_FAKE_LOCK,
    ),
  )

  private fun level90(v: Int): LevelDefinition = chamberLevel(
    id = 90,
    title = "NIGHTMARE FINALE",
    subtitle = "World 9 Exam: Blink tiles, shy flag, decoy runner, and roof back-door.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(13, 20, 9),
      buildPlatformRow(14, 20, 4),
      tileCol(17, 5, 6, topAtStart = false),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 6f, y = 8.5f, width = 2.2f, vanishDelay = 0.42f),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = if (v == 2) 9.2f else 9.5f, y = 8f, width = 2.2f, startSolid = false),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 13.5f, baseY = 8f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 1.0f),
    ),
    decoyDoors = listOf(
      DecoyDoor(
        id = 1,
        baseX = 15.5f,
        baseY = 8f,
        behavior = DecoyDoorBehavior.RUN_AWAY,
        runOffsetX = 3.5f,
        triggersSwitchId = 1,
      ),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = 19f, y = 8f, hidden = true, targetGateId = 1, revealsPopup = "GATE UNLOCKED!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 18.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 15.5f, baseY = 3f, approachRule = DoorApproachRule.FROM_RIGHT),
  )
}
