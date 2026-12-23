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
 * WORLD 10 — ULTIMATE TROLL CHALLENGES (Levels 91–100)
 * Peak deception combining every system into multi-stage final gauntlets,
 * culminating in Stage 100: THE GRAND TROLL MASTERPIECE.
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
    title = "STAGE 1'S EVIL TWIN",
    subtitle = "Looks like Stage 1... until the rusher, scoot-spring, and roof hop strike.",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(11, 20, 9),
      buildPlatformRow(14, 20, 5),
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
        triggerXMax = 12f,
        triggerAfterPassX = 11.2f,
        returnAfterDelay = 1.0f,
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = 19.75f,
        startY = 8f,
        targetX = 11f,
        targetY = 8f,
        triggerXMin = 11.5f,
        triggerXMax = 16f,
        speed = 11.5f,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 12.5f else 13f, y = 8f, scootOnApproachX = 1.5f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, trollHopOffsetX = 0f, trollHopOffsetY = -4f),
  )

  private fun level92(v: Int): LevelDefinition = chamberLevel(
    id = 92,
    title = "GRAVITY PING-PONG HELL",
    subtitle = "Launch sideways from heavy gravity onto empty air—don't drop on the spike.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(13, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 8f, twist = EnvTwist.HIGH_GRAVITY, bannerText = "HEAVY LAUNCH!"),
      EnvZone(id = 2, xMin = 12f, xMax = 21f, twist = EnvTwist.LOW_GRAVITY, bannerText = "MOON LANDING!"),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 5f else 5.2f, y = 8f, bounceSpeed = -20.5f, bounceVx = 8f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8.2f,
        startY = 9f,
        targetX = 8.2f,
        targetY = 9f,
        width = 3.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        triggerXMin = 6.5f,
        triggerXMax = 12.5f,
        triggerYMin = 4f,
        message = "CAUGHT YOU!",
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 15.5f, y = 8f, triggerOnFall = true),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level93(v: Int): LevelDefinition = chamberLevel(
    id = 93,
    title = "BOTANICAL WARFARE",
    subtitle = "Ignore the brain-flip attic and find the cowardly leaf key below.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(9, 14, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    decor = listOf(
      DecorProp(x = 4.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.STATIC),
      DecorProp(x = 7.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE),
      DecorProp(x = 12f, y = 4f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_AMBUSH, runOffsetX = -2.5f),
      DecorProp(
        x = if (v == 1) 13.5f else 14f,
        y = 8f,
        kind = DecorKind.BUSH,
        behavior = DecorBehavior.BUSH_RUN_AWAY,
        runOffsetX = 1.5f,
        revealsSwitchId = 1,
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 10.5f, baseY = 4f, behavior = DecoyDoorBehavior.TWIST_REVERSE),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 1) 13.5f else 14f, y = 8f, hidden = true, targetGateId = 1, revealsPopup = "LEAF KEY!"),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level94(v: Int): LevelDefinition = chamberLevel(
    id = 94,
    title = "INVISIBLE LOGIC",
    subtitle = "Step left through brick to freeze the bridge, press 2, then drop into the chimney.",
    spawnX = 6.0f,
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(13, 20, 9),
      tileCol(5, 1, 6, topAtStart = false),
      buildPlatformRow(13, 17, 5),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 5f, y = 7f, width = 1, height = 2),
    ),
    switches = listOf(
      SwitchPlate(id = 1, x = if (v == 2) 2.2f else 2.5f, y = 8f, revealsPopup = "1/2 FROZEN!"),
      SwitchPlate(id = 2, x = 15.5f, y = 8f, requiresSwitchId = 1, unlocksDoor = true, revealsPopup = "2/2 DROP IN!"),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7f, y = 9f, width = 6f, disarmedBySwitchId = 1),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 14f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.FROM_ABOVE, requiredSwitchId = 2),
  )

  private fun level95(v: Int): LevelDefinition = chamberLevel(
    id = 95,
    title = "CLOCKWORK GAUNTLET",
    subtitle = "Pace on the lift, hop crumbling sky, cross the fallen block, bounce the flag.",
    tiles = dedupeTiles(
      buildGroundRange(1, 4, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(14, 20, 4),
    ),
    moving = listOf(
      MovingPlatform(
        id = 1,
        startX = 5f,
        startY = 8f,
        endX = 7.5f,
        endY = 8f,
        width = 2.2f,
        speed = 3.4f,
        pausesWhenPlayerStill = true,
      ),
    ),
    disappearing = listOf(
      DisappearingPlatform(id = 1, x = 10f, y = 8.2f, width = 2.2f, vanishDelay = 0.42f),
    ),
    falling = listOf(
      FallingBlockTrap(
        id = 1,
        startX = 12.8f,
        startY = 1f,
        width = 2.0f,
        height = 1.0f,
        triggerXMin = 11f,
        triggerXMax = 15f,
        triggerYMax = 10f,
        groundStopY = 8f,
        safeAfterLand = true,
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = if (v == 1) 16.5f else 16f, baseY = 8f, trollKind = CheckpointTroll.FAKE_SPRING),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 3f),
  )

  private fun level96(v: Int): LevelDefinition = chamberLevel(
    id = 96,
    title = "PARANOID RETURN",
    subtitle = "Trust the shaky bridge out. Flip the switch and blink backwards across the roof.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(11, 20, 9),
      buildPlatformRow(2, 6, 4),
      buildPlatformRow(15, 20, 4),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 6f,
        startY = 9f,
        targetX = 6f,
        targetY = 9.35f,
        width = 5f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "TRUST ME!",
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 15f, baseY = 8f, trollKind = CheckpointTroll.FAKE_CLEAR),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = if (v == 2) 18f else 18.5f,
        y = 8f,
        triggersEnvTwist = EnvTwist.REVERSE_CONTROLS,
        twistDuration = 5.0f,
        movesDoorToX = 3.5f,
        movesDoorToY = 3f,
        revealsPopup = "BACKWARDS SKY HOME!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 17f, y = 8f),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 8f, y = 4.5f, width = 2.4f, startSolid = true),
      JumpTogglePlatform(id = 2, x = 11.8f, y = 4.5f, width = 2.4f, startSolid = false),
    ),
    door = FinishDoor(baseX = 18f, baseY = 3f),
  )

  private fun level97(v: Int): LevelDefinition = chamberLevel(
    id = 97,
    title = "DECOY MAFIA",
    subtitle = "Rewire the gate upstairs, trigger the shell swap, jump into the sky door.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(7, 13, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 1) 5f else 5.5f, y = 8f),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "MAFIA",
        xMin = 8f,
        xMax = 12f,
        yMin = 2f,
        yMax = 5f,
        opensGateIds = listOf(1),
        popupText = "GATE HACKED!",
      ),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 10f, baseY = 4f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = 14f, baseY = 8f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 1.5f),
      DecoyDoor(id = 3, baseX = 12f, baseY = 8f, behavior = DecoyDoorBehavior.BOUNCE_UP),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      swapsWithDecoyOnApproachId = 1,
      approachRule = DoorApproachRule.WHILE_AIRBORNE,
    ),
  )

  private fun level98(v: Int): LevelDefinition = chamberLevel(
    id = 98,
    title = "ABSOLUTE ZERO FINALE",
    subtitle = "Shattering ice bridge, silent sniper rusher, dead-still ice exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 8, 9),
      buildGroundRange(12, 20, 9),
    ),
    envZones = listOf(
      EnvZone(id = 1, xMin = 1f, xMax = 21f, twist = EnvTwist.LOW_FRICTION, bannerText = "ABSOLUTE ZERO!"),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = if (v == 2) 8.8f else 9f,
        startY = 9f,
        targetX = if (v == 2) 8.8f else 9f,
        targetY = 12f,
        width = 3f,
        height = 3f,
        triggerXMin = 8.5f,
        triggerXMax = 14f,
        triggerAfterPassX = 12f,
        returnAfterDelay = 1.0f,
      ),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = 19.75f,
        startY = 8f,
        targetX = 12f,
        targetY = 8f,
        triggerXMin = 12.5f,
        triggerXMax = 17.5f,
        triggerOnJump = true,
        speed = 11.5f,
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL, waitRequiredSec = 0.7f),
  )

  private fun level99(v: Int): LevelDefinition = chamberLevel(
    id = 99,
    title = "THE FALSE ENDING",
    subtitle = "Survive the victory prank, then chase the 2-hop exit across the rafters.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(3, 8, 4),
      buildPlatformRow(14, 20, 4),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 9.0f, y = 4.5f, width = 2.2f, startSolid = true),
      JumpTogglePlatform(id = 2, x = if (v == 1) 11.6f else 11.8f, y = 4.5f, width = 2.0f, startSolid = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 9.5f, y = 8f),
      SpringPad(id = 2, x = 13.5f, y = 8f),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = 15f, baseY = 8f, trollKind = CheckpointTroll.FAKE_CLEAR, armsHiddenSpikeIds = listOf(1)),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 11.5f, y = 8f, armed = false),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      trollHopOffsetX = -14f,
      trollHopOffsetY = -5f,
      secondHopOffsetX = 13f,
      secondHopOffsetY = 0f,
    ),
  )

  private fun level100(v: Int): LevelDefinition = chamberLevel(
    id = 100,
    title = "THE GRAND TROLL MASTERPIECE",
    subtitle = "Stage 100: Blink void -> switch & fake clear -> spring -> swap -> double-tap victory!",
    tiles = dedupeTiles(
      buildGroundRange(1, 7, 9),
      buildGroundRange(14, 20, 9),
      buildPlatformRow(3, 7, 4),
      buildPlatformRow(14, 20, 4),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    decor = listOf(
      DecorProp(x = 5.5f, y = 8f, kind = DecorKind.BUSH, behavior = DecorBehavior.BUSH_BOUNCE),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 8.2f, y = 8f, width = 2.2f, startSolid = true),
      JumpTogglePlatform(id = 2, x = if (v == 2) 11.0f else 11.2f, y = 7.5f, width = 2.2f, startSolid = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 16f,
        y = 8f,
        targetGateId = 1,
        triggersEnvTwist = EnvTwist.LOW_GRAVITY,
        twistDuration = 4.5f,
        revealsPopup = "FINAL PHASE!",
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = 14.5f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        armsHiddenSpikeIds = listOf(1),
        movesDoorToX = 18.5f,
        movesDoorToY = 3f,
      ),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = 17.5f, y = 8f, armed = false),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 19.2f, y = 8f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 10.8f,
        startY = 4f,
        targetX = 10.8f,
        targetY = 4.35f,
        width = 2.6f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "KEEP GOING!",
      ),
      ReactivePlatform(
        id = 2,
        startX = 7.8f,
        startY = 4.3f,
        targetX = 7.8f,
        targetY = 4.65f,
        width = 2.4f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "ALMOST THERE!",
      ),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 4.5f, baseY = 3f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(
      baseX = 18.5f,
      baseY = 8f,
      swapsWithDecoyOnApproachId = 1,
      approachRule = DoorApproachRule.AFTER_FAKE_LOCK,
    ),
  )
}
