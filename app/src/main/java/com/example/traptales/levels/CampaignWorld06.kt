package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecorBehavior
import com.example.traptales.traps.DecorKind
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.FakeSafePlatform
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
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 6 — MEMORY & DECISION TRAPS (Levels 51–60)
 * Rooms that remember your route, betray bridges after checkpoints,
 * and punish blind assumptions on return trips.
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
    title = "DOUBLE CROSSROAD",
    subtitle = "The shaky upper bridge holds. Then the checkpoint flips the room.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(1, 5, 4),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 7f,
        startY = 6.5f,
        targetX = 7f,
        targetY = 6.85f,
        width = 4.5f,
        behavior = ReactiveBehavior.SCARE_DIP,
        message = "HOLDING FIRM!",
      ),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7f, y = 9f, width = 5f),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 12f,
        startY = 9f,
        targetX = 12f,
        targetY = 12f,
        width = 3f,
        height = 3f,
        triggerXMin = 11.5f,
        triggerXMax = 15.2f,
        armed = false,
        returnAfterDelay = 1.0f,
      ),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = if (v == 1) 16.5f else 17f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        armsSlidingFloorIds = listOf(1),
        movesDoorToX = 2.5f,
        movesDoorToY = 3f,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 4.5f, y = 8f),
      SpringPad(id = 2, x = 15.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )

  private fun level52(v: Int): LevelDefinition = chamberLevel(
    id = 52,
    title = "BLIND RECALL",
    subtitle = "The switch teleports the door back where you forgot to look.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(3, 1, 6, topAtStart = false),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 3f, y = 7f, width = 1, height = 2),
    ),
    hiddenSpikes = listOf(
      HiddenSpikeTrap(id = 1, x = if (v == 2) 10.5f else 10f, y = 8f, armed = false),
    ),
    switches = listOf(
      SwitchPlate(
        id = 1,
        x = 16f,
        y = 8f,
        movesDoorToX = 1.5f,
        movesDoorToY = 8f,
        armsHiddenSpikeIds = listOf(1),
        revealsPopup = "CHECK BEHIND YOU!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level53(v: Int): LevelDefinition = chamberLevel(
    id = 53,
    title = "ONE-WAY BRIDGE",
    subtitle = "This bridge held on the way out. Do NOT trust it after the flag.",
    tiles = dedupeTiles(
      buildGroundRange(1, 5, 9),
      buildGroundRange(14, 20, 9),
      buildPlatformRow(1, 5, 5),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 6f, y = 9f, width = 8f, onlyFakeAfterCheckpoint = true),
    ),
    jumpToggle = listOf(
      JumpTogglePlatform(id = 1, x = 7.5f, y = 5f, width = 2.5f, startSolid = true),
      JumpTogglePlatform(id = 2, x = if (v == 1) 11f else 11.2f, y = 5f, width = 2.5f, startSolid = false),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = 16.5f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        movesDoorToX = 3f,
        movesDoorToY = 4f,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 15f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level54(v: Int): LevelDefinition = chamberLevel(
    id = 54,
    title = "CHOOSE YOUR CURSE",
    subtitle = "Take the high road for ice, or the low road for regret.",
    tiles = dedupeTiles(
      buildGroundRange(1, 12, 9),
      buildGroundRange(15, 20, 9),
      buildPlatformRow(7, 13, 5),
      tileCol(16, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2, open = false),
    ),
    slidingFloors = listOf(
      SlidingFloorTrap(
        id = 1,
        startX = 13f,
        startY = 9f,
        targetX = 13f,
        targetY = 12f,
        width = 2f,
        height = 3f,
        triggerXMin = 12.2f,
        triggerXMax = 15.5f,
        armed = false,
        returnAfterDelay = 1.0f,
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 5.2f else 5.5f, y = 8f),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "LOW",
        xMin = 8f,
        xMax = 12f,
        yMin = 6f,
        yMax = 10f,
        mutuallyExclusiveGroup = 1,
        armsSlidingFloorIds = listOf(1),
        triggersEnvTwist = EnvTwist.REVERSE_CONTROLS,
        twistDuration = 3.2f,
        popupText = "CURSED LOW!",
      ),
      RouteDecisionZone(
        id = 2,
        label = "HIGH",
        xMin = 8f,
        xMax = 12f,
        yMin = 2f,
        yMax = 5f,
        mutuallyExclusiveGroup = 1,
        opensGateIds = listOf(1),
        triggersEnvTwist = EnvTwist.LOW_FRICTION,
        twistDuration = 3.0f,
        popupText = "ICE KEY!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level55(v: Int): LevelDefinition = chamberLevel(
    id = 55,
    title = "CHECKPOINT PENALTY",
    subtitle = "Cross the middle before saving—touching the flag first turns it hostile.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(17, 1, 6, topAtStart = false),
    ),
    gates = listOf(
      GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2, open = false),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = if (v == 1) 13.5f else 14f, baseY = 8f, trollKind = CheckpointTroll.NORMAL),
    ),
    rushers = listOf(
      RushingHazard(
        id = 1,
        startX = 16f,
        startY = 8f,
        targetX = 6f,
        targetY = 8f,
        triggerXMin = 7f,
        triggerXMax = 12f,
        armed = false,
      ),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "PRE_CP",
        xMin = 8f,
        xMax = 11f,
        onlyBeforeCheckpoint = true,
        opensGateIds = listOf(1),
        popupText = "CLEAR PASS!",
      ),
      RouteDecisionZone(
        id = 2,
        label = "POST_CP",
        xMin = 8f,
        xMax = 11f,
        onlyAfterCheckpoint = true,
        armsRusherIds = listOf(1),
        popupText = "FLAG BETRAYED YOU!",
      ),
    ),
    door = FinishDoor(baseX = 19f, baseY = 8f),
  )

  private fun level56(v: Int): LevelDefinition = chamberLevel(
    id = 56,
    title = "ALTERNATING TRUTH",
    subtitle = "Two signs lie. The third tells the blunt truth.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 8, 5),
    ),
    decor = listOf(
      DecorProp(x = 4.5f, y = 8f, kind = DecorKind.SIGN_UP, behavior = DecorBehavior.FLIP_SIGN, popupText = "FAKE!"),
      DecorProp(x = 8.5f, y = 8f, kind = DecorKind.SIGN_LEFT, behavior = DecorBehavior.SIGN_FALL_DOWN, popupText = "ALSO FAKE!"),
      DecorProp(x = if (v == 2) 14.5f else 15f, y = 8f, kind = DecorKind.SIGN_WAIT, behavior = DecorBehavior.STATIC),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 6f, baseY = 4f, behavior = DecoyDoorBehavior.POOF_FAKE),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, approachRule = DoorApproachRule.WAIT_STILL, waitRequiredSec = 0.7f),
  )

  private fun level57(v: Int): LevelDefinition = chamberLevel(
    id = 57,
    title = "WHICH FLAG SAVES?",
    subtitle = "Skip the open warp flag. The real save hides behind brick.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      tileCol(13, 1, 6, topAtStart = false),
      buildPlatformRow(15, 20, 4),
    ),
    ghostWalls = listOf(
      GhostWall(id = 1, x = 13f, y = 7f, width = 1, height = 2),
    ),
    checkpoints = listOf(
      CheckpointFlag(id = 1, baseX = if (v == 1) 9.5f else 10f, baseY = 8f, trollKind = CheckpointTroll.TELEPORT_SPAWN),
      CheckpointFlag(id = 2, baseX = 14.5f, baseY = 8f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 1.5f),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 17.2f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 3f),
  )

  private fun level58(v: Int): LevelDefinition = chamberLevel(
    id = 58,
    title = "ROUND-TRIP TRIGGER",
    subtitle = "Touch the upper-right memory, then walk back across thin air.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(1, 6, 4),
      buildPlatformRow(14, 20, 4),
    ),
    springs = listOf(
      SpringPad(id = 1, x = if (v == 2) 12.5f else 13f, y = 8f),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8.5f,
        startY = 4f,
        targetX = 8.5f,
        targetY = 4f,
        width = 4f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        message = "SKY BRIDGE FORMED!",
      ),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "MEMORY",
        xMin = 16.5f,
        xMax = 19.8f,
        yMin = 2f,
        yMax = 5f,
        popupText = "MEMORY RECORDED!",
      ),
      RouteDecisionZone(
        id = 2,
        label = "RECALL",
        xMin = 14f,
        xMax = 16.2f,
        yMin = 2f,
        yMax = 5f,
        requiresRouteId = 1,
        solidifiesReactiveIds = listOf(1),
        movesDoorToX = 2.5f,
        movesDoorToY = 3f,
        popupText = "LOOK LEFT!",
      ),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f),
  )

  private fun level59(v: Int): LevelDefinition = chamberLevel(
    id = 59,
    title = "DECOY CHAIN RECALL",
    subtitle = "Remember which door switched places with the exit.",
    tiles = dedupeTiles(
      buildGroundRange(1, 20, 9),
      buildPlatformRow(4, 9, 5),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 10f, y = 8f),
    ),
    decoyDoors = listOf(
      DecoyDoor(id = 1, baseX = 6.5f, baseY = 4f, behavior = DecoyDoorBehavior.POOF_FAKE),
      DecoyDoor(id = 2, baseX = if (v == 1) 12f else 12.5f, baseY = 8f, behavior = DecoyDoorBehavior.SWAP_WITH_REAL),
    ),
    door = FinishDoor(baseX = 18.5f, baseY = 8f, swapsWithDecoyOnApproachId = 1),
  )

  private fun level60(v: Int): LevelDefinition = chamberLevel(
    id = 60,
    title = "MEMORY FINALE",
    subtitle = "World 6 Exam: Bridge betrays after flag, opening a secret sky return.",
    tiles = dedupeTiles(
      buildGroundRange(1, 6, 9),
      buildGroundRange(14, 20, 9),
      buildPlatformRow(1, 6, 4),
    ),
    fakeSafe = listOf(
      FakeSafePlatform(id = 1, x = 7f, y = 9f, width = 7f, onlyFakeAfterCheckpoint = true),
    ),
    checkpoints = listOf(
      CheckpointFlag(
        id = 1,
        baseX = if (v == 2) 16.5f else 17f,
        baseY = 8f,
        trollKind = CheckpointTroll.FAKE_CLEAR,
        movesDoorToX = 2.5f,
        movesDoorToY = 3f,
      ),
    ),
    reactive = listOf(
      ReactivePlatform(
        id = 1,
        startX = 8.5f,
        startY = 5f,
        targetX = 8.5f,
        targetY = 5f,
        width = 3.5f,
        behavior = ReactiveBehavior.APPEAR_ON_FALL,
        startSolid = false,
        message = "RETURN PATH!",
      ),
    ),
    routeZones = listOf(
      RouteDecisionZone(
        id = 1,
        label = "RETURN_AIR",
        xMin = 14f,
        xMax = 16.8f,
        onlyAfterCheckpoint = true,
        solidifiesReactiveIds = listOf(1),
        popupText = "FLY HOME!",
      ),
    ),
    springs = listOf(
      SpringPad(id = 1, x = 14.5f, y = 8f),
    ),
    door = FinishDoor(baseX = 18.8f, baseY = 8f),
  )
}
