package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 8 — "CHOICES" (Stages 22–24)
 * Multi-Possibility Deception chambers: every room offers 2–3 apparently safe routes
 * where the player's decision dynamically arms/disarms traps elsewhere in the room.
 */
object World8Stages {
  private val world = WorldCatalog.byId(8)

  /**
   * Stage 22: THREE WAYS — Low floor, High ledge, or Optional Switch.
   * - Low path is unexpectedly solid underneath, disarms the exit pit, and arms a ceiling drop.
   * - High path disarms the ceiling drop and arms a sliding exit pit.
   * - Optional switch on the second ledge disarms BOTH hazards and triggers a harmless confetti scare.
   */
  fun stage22(variant: Int = 0): LevelDefinition {
    val dropSpeed = if (variant % 2 == 1) 12.2f else 10.6f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 16, topY = 9)
    // Gap 17..18 covered seamlessly by sliding floor 2201
    tiles += buildGroundRange(19, 20, topY = 9)
    // Two clean jump-friendly upper platforms (2 tiles above ground)
    tiles += buildPlatformRow(6, 10, y = 7)
    tiles += buildPlatformRow(12, 15, y = 7)

    return LevelDefinition(
      id = 22,
      worldId = 8,
      worldName = world.name,
      title = "THREE WAYS",
      subtitle = "W8 · STAGE 1",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      slidingFloors = listOf(
        SlidingFloorTrap(
          id = 2201,
          startX = 17f,
          startY = 9f,
          targetX = 17f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 15.6f,
          triggerXMax = 18.8f,
          speed = 13.0f,
          vanishWhenDone = true,
          armed = false,
          message = "WATCH IT!",
        ),
      ),
      rushers = listOf(
        RushingHazard(
          id = 2202,
          startX = 15.5f,
          startY = 1.0f,
          targetX = 15.5f,
          targetY = 8.0f,
          width = 1f,
          height = 1f,
          triggerXMin = 13.6f,
          triggerXMax = 16.8f,
          speed = dropSpeed,
          warnDelay = 0.28f,
          armed = false,
        ),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = 13.5f,
          y = 6.0f,
          targetGateId = -1,
          triggersFallingId = 2203,
          disarmsSlidingFloorIds = listOf(2201),
          disarmsRusherIds = listOf(2202),
          revealsPopup = "ALL SAFE!",
        ),
      ),
      falling = listOf(
        FallingBlockTrap(
          id = 2203,
          startX = 14.8f,
          startY = 1.5f,
          width = 1f,
          height = 1f,
          triggerXMin = 0f,
          triggerXMax = 0f,
          triggerYMax = 10f,
          groundStopY = 6.0f,
          warnDelay = 0.16f,
          triggeredByExternal = true,
          confettiOnly = true,
        ),
      ),
      routeZones = listOf(
        RouteDecisionZone(
          id = 2201,
          label = "LOW",
          xMin = 6.5f,
          xMax = 9.5f,
          yMin = 7.2f,
          yMax = 9.6f,
          mutuallyExclusiveGroup = 1,
          armsRusherIds = listOf(2202),
          disarmsSlidingFloorIds = listOf(2201),
          popupText = "LOW ROAD?",
        ),
        RouteDecisionZone(
          id = 2202,
          label = "HIGH",
          xMin = 6.5f,
          xMax = 10.5f,
          yMin = 4.0f,
          yMax = 7.0f,
          mutuallyExclusiveGroup = 1,
          armsSlidingFloorIds = listOf(2201),
          disarmsRusherIds = listOf(2202),
          popupText = "HIGH ROAD?",
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /**
   * Stage 23: AFTER SAVE — A floor that was completely solid and safe before the checkpoint
   * mutates after saving! Taking the upper platform after the checkpoint disarms the ground ambush.
   */
  fun stage23(variant: Int = 0): LevelDefinition {
    val rusherSpeed = if (variant % 2 == 1) 9.4f else 8.4f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 13, topY = 9)
    // Gap 14..15 covered seamlessly by sliding floor 2302 (disarmed until after checkpoint!)
    tiles += buildGroundRange(16, 20, topY = 9)
    // Optional upper routes (2 tiles above ground)
    tiles += buildPlatformRow(4, 8, y = 7)
    tiles += buildPlatformRow(11, 15, y = 7)

    return LevelDefinition(
      id = 23,
      worldId = 8,
      worldName = world.name,
      title = "AFTER SAVE",
      subtitle = "W8 · STAGE 2",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 2301,
          x = 7.0f,
          y = 9.0f,
          triggerXMin = 5.8f,
          triggerXMax = 8.6f,
          triggerYMin = 6.5f,
          triggerYMax = 9.5f,
          armed = false,
        ),
      ),
      slidingFloors = listOf(
        SlidingFloorTrap(
          id = 2302,
          startX = 14f,
          startY = 9f,
          targetX = 14f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 13.1f,
          triggerXMax = 16.0f,
          speed = 12.5f,
          vanishWhenDone = true,
          armed = false,
          message = "NOT SAFE NOW!",
        ),
      ),
      rushers = listOf(
        RushingHazard(
          id = 2303,
          startX = 20.0f,
          startY = 8.0f,
          targetX = 11.5f,
          targetY = 8.0f,
          width = 1f,
          height = 1f,
          triggerXMin = 11.8f,
          triggerXMax = 15.2f,
          triggerYMin = 7.2f,
          triggerYMax = 9.6f,
          speed = rusherSpeed,
          warnDelay = 0.34f,
        ),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 2301, baseX = 10.5f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      routeZones = listOf(
        RouteDecisionZone(
          id = 2301,
          label = "POST_SAVE_FLOOR",
          xMin = 9.5f,
          xMax = 12.5f,
          yMin = 7.2f,
          yMax = 9.6f,
          onlyAfterCheckpoint = true,
          armsSlidingFloorIds = listOf(2302),
          armsHiddenSpikeIds = listOf(2301),
          popupText = "CHANGED!",
        ),
        RouteDecisionZone(
          id = 2302,
          label = "POST_SAVE_UPPER",
          xMin = 11.5f,
          xMax = 14.8f,
          yMin = 4.0f,
          yMax = 7.0f,
          onlyAfterCheckpoint = true,
          disarmsRusherIds = listOf(2303),
          popupText = "SMART!",
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /**
   * Stage 24: PICK YOUR EXIT — Calm chamber with a visible floor door, an optional middle switch,
   * and a high ledge.
   * - Ignoring the switch and approaching the floor decoy pops it, reveals the upper exit, AND
   *   arms both a sliding floor pit and hidden spike behind you.
   * - Taking the middle ledge and pressing the switch skips the decoy entirely, reveals the real
   *   exit immediately, and disarms both traps.
   * - Exploring the high ledge directly triggers a harmless confetti prank block.
   */
  fun stage24(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 9, topY = 9)
    // Gap 10..11 covered seamlessly by sliding floor 2401 (only arms if decoy is poked!)
    tiles += buildGroundRange(12, 20, topY = 9)
    // Middle platform & high real-exit shelf
    tiles += buildPlatformRow(8, 12, y = 7)
    tiles += buildPlatformRow(14, 17, y = 5)

    return LevelDefinition(
      id = 24,
      worldId = 8,
      worldName = world.name,
      title = "PICK YOUR EXIT",
      subtitle = "W8 · FINALE",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      slidingFloors = listOf(
        SlidingFloorTrap(
          id = 2401,
          startX = 10f,
          startY = 9f,
          targetX = 10f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 9.0f,
          triggerXMax = 12.6f,
          speed = 13.2f,
          vanishWhenDone = true,
          armed = false,
          message = "OH NO!",
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 2402,
          x = if (variant % 2 == 1) 12.8f else 12.2f,
          y = 9.0f,
          triggerXMin = 11.4f,
          triggerXMax = 14.0f,
          triggerYMin = 6.5f,
          triggerYMax = 9.5f,
          armed = false,
        ),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = 10.0f,
          y = 6.0f,
          targetGateId = -1,
          revealsHiddenDoor = true,
          disarmsSlidingFloorIds = listOf(2401),
          disarmsHiddenSpikeIds = listOf(2402),
          revealsPopup = "CLEVER!",
        ),
      ),
      springs = listOf(
        SpringPad(id = 2401, x = 13.0f, y = 8.0f, bounceSpeed = -18.8f),
      ),
      falling = listOf(
        FallingBlockTrap(
          id = 2403,
          startX = 15.0f,
          startY = 1.2f,
          width = 1f,
          height = 1f,
          triggerXMin = 14.2f,
          triggerXMax = 17.8f,
          triggerYMax = 6.0f,
          groundStopY = 4.0f,
          warnDelay = 0.14f,
          triggeredByExternal = false,
          armed = false,
          confettiOnly = true,
        ),
      ),
      routeZones = listOf(
        RouteDecisionZone(
          id = 2403,
          label = "HIGH_EXPLORER",
          xMin = 14.5f,
          xMax = 17.5f,
          yMin = 2.0f,
          yMax = 5.0f,
          armsFallingIds = listOf(2403),
          popupText = "PEEKABOO!",
        ),
      ),
      decoyDoors = listOf(
        DecoyDoor(
          id = 2401,
          baseX = 19.0f,
          baseY = 8.0f,
          behavior = DecoyDoorBehavior.POOF_FAKE,
          armsSlidingFloorIds = listOf(2401),
          armsHiddenSpikeIds = listOf(2402),
        ),
      ),
      door = FinishDoor(
        baseX = 16.5f,
        baseY = 4.0f,
        hiddenUntilDecoyId = 2401,
      ),
    )
  }
}
