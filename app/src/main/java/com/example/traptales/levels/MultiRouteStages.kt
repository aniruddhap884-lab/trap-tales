package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * STAGES 25–30 — MULTIPLE POSSIBLE ROUTES (World 5 finale + World 6)
 * Every chamber presents 2–3 apparently safe choices where player decisions
 * dynamically reshape hazards, timing, and exit paths elsewhere in the room.
 */
object MultiRouteStages {

  /** Stage 25: SPLIT TIDE — Walk under a bridge, ride the low ledge, or hop high; each sets a different exit hazard. */
  fun stage25(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(5)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 13, topY = 9)
    // Seamless sliding slab 14..15
    tiles += buildGroundRange(16, 20, topY = 9)
    // Upper route bridge
    tiles += buildPlatformRow(5, 11, y = 7)
    // Secondary small exit perch
    tiles += buildPlatformRow(16, 19, y = 6)

    return LevelDefinition(
      id = 25,
      worldId = 5,
      worldName = world.name,
      title = "SPLIT TIDE",
      subtitle = "L25 · ROUTES",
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
          id = 2501,
          startX = 14f,
          startY = 9f,
          targetX = 14f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 12.8f,
          triggerXMax = 15.8f,
          speed = 12.5f,
          vanishWhenDone = true,
          armed = false,
          returnAfterDelay = 1.1f,
          message = "WAIT FOR IT!",
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 2502,
          x = if (variant % 2 == 1) 17.5f else 18.0f,
          y = 6.0f,
          triggerXMin = 16.0f,
          triggerXMax = 19.2f,
          triggerYMin = 3.0f,
          triggerYMax = 6.5f,
          armed = false,
          activationDelay = 0.25f,
        ),
      ),
      routeZones = listOf(
        RouteDecisionZone(
          id = 2501,
          label = "UNDER",
          xMin = 6.0f,
          xMax = 10.0f,
          yMin = 7.2f,
          yMax = 9.5f,
          mutuallyExclusiveGroup = 1,
          armsSlidingFloorIds = listOf(2501),
          disarmsHiddenSpikeIds = listOf(2502),
          popupText = "LOW CHOSEN",
        ),
        RouteDecisionZone(
          id = 2502,
          label = "OVER",
          xMin = 6.0f,
          xMax = 10.0f,
          yMin = 4.0f,
          yMax = 7.0f,
          mutuallyExclusiveGroup = 1,
          armsHiddenSpikeIds = listOf(2502),
          disarmsSlidingFloorIds = listOf(2501),
          popupText = "HIGH CHOSEN",
        ),
      ),
      springs = listOf(
        SpringPad(id = 2501, x = 12.5f, y = 8.0f, bounceSpeed = -18.5f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 26: DELAYED ECHO — Delayed floor spike vs fake-safe middle shelf vs quiet bypass underneath. */
  fun stage26(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(6)
    val delay = if (variant % 2 == 1) 0.42f else 0.50f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(5, 7, y = 7)
    tiles += buildPlatformRow(12, 15, y = 7)

    return LevelDefinition(
      id = 26,
      worldId = 6,
      worldName = world.name,
      title = "DELAYED ECHO",
      subtitle = "L26 · ROUTES",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      fakeSafe = listOf(
        FakeSafePlatform(id = 2601, x = 8.6f, y = 7.0f, width = 2.4f),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 2601,
          x = 10.0f,
          y = 9.0f,
          triggerXMin = 8.2f,
          triggerXMax = 11.4f,
          triggerYMin = 6.8f,
          triggerYMax = 9.5f,
          activationDelay = delay,
        ),
        HiddenSpikeTrap(
          id = 2602,
          x = 16.5f,
          y = 9.0f,
          triggerXMin = 14.8f,
          triggerXMax = 18.0f,
          triggerYMin = 6.8f,
          triggerYMax = 9.5f,
          activationDelay = 0.35f,
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 27: FALSE ALIBI — Two switches: left disarms a gate rusher, right arms a ceiling drop! */
  fun stage27(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(6)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(5, 8, y = 7)
    tiles += buildPlatformRow(11, 14, y = 7)
    tiles += buildGroundRange(16, 16, topY = 1, bottomY = 6)

    return LevelDefinition(
      id = 27,
      worldId = 6,
      worldName = world.name,
      title = "FALSE ALIBI",
      subtitle = "L27 · ROUTES",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = 6.2f,
          y = 6.0f,
          targetGateId = 1,
          disarmsRusherIds = listOf(2701),
          revealsPopup = "SAFE KEY!",
        ),
        SwitchPlate(
          id = 2,
          x = 12.4f,
          y = 6.0f,
          targetGateId = 1,
          triggersFallingId = 2702,
          revealsPopup = "WHOOPS!",
        ),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2),
      ),
      rushers = listOf(
        RushingHazard(
          id = 2701,
          startX = 20.0f,
          startY = 8.0f,
          targetX = 4.0f,
          targetY = 8.0f,
          triggerXMin = 13.0f,
          triggerXMax = 15.8f,
          speed = if (variant % 2 == 1) 10.6f else 9.4f,
          warnDelay = 0.28f,
        ),
      ),
      falling = listOf(
        FallingBlockTrap(
          id = 2702,
          startX = 14.2f,
          startY = 1.4f,
          width = 1.2f,
          height = 1.0f,
          triggerXMin = 0f,
          triggerXMax = 0f,
          triggerYMax = 10f,
          groundStopY = 8.0f,
          triggeredByExternal = true,
          warnDelay = 0.24f,
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 28: LEFT OR RIGHT — Real exit hides behind a ghost wall to the LEFT of spawn if you rush right into the decoy! */
  fun stage28(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(6)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    // Inner divider wall on the left hiding the real door niche
    tiles += buildGroundRange(4, 4, topY = 1, bottomY = 6)
    tiles += buildPlatformRow(9, 13, y = 7)

    return LevelDefinition(
      id = 28,
      worldId = 6,
      worldName = world.name,
      title = "LEFT OR RIGHT",
      subtitle = "L28 · ROUTES",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 6.5f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      ghostWalls = listOf(
        GhostWall(id = 2801, x = 4f, y = 7f, width = 1, height = 2),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = if (variant % 2 == 1) 11.5f else 10.5f,
          y = 6.0f,
          revealsHiddenDoor = true,
          disarmsHiddenSpikeIds = listOf(2801),
          revealsPopup = "LOOK LEFT!",
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 2801,
          x = 15.8f,
          y = 9.0f,
          triggerXMin = 14.0f,
          triggerXMax = 17.5f,
          triggerYMin = 6.8f,
          triggerYMax = 9.5f,
        ),
      ),
      decoyDoors = listOf(
        DecoyDoor(
          id = 2801,
          baseX = 19.0f,
          baseY = 8.0f,
          behavior = DecoyDoorBehavior.RUN_AWAY,
          runOffsetX = -2.6f,
        ),
      ),
      door = FinishDoor(baseX = 2.0f, baseY = 8.0f, hiddenUntilDecoyId = 2801),
    )
  }

  /** Stage 29: SLIP & SLIDE — First taste of LOW_FRICTION icy floors paired with high dry platforms! */
  fun stage29(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(6)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 11, topY = 9)
    // Gap 12..13
    tiles += buildGroundRange(14, 20, topY = 9)
    tiles += buildPlatformRow(7, 10, y = 7)
    tiles += buildPlatformRow(13, 16, y = 6)

    return LevelDefinition(
      id = 29,
      worldId = 6,
      worldName = world.name,
      title = "SLIP & SLIDE",
      subtitle = "L29 · ROUTES",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      envZones = listOf(
        EnvZone(
          id = 2901,
          xMin = 3.5f,
          xMax = 18.0f,
          yMin = 7.4f,
          yMax = 10.0f,
          twist = EnvTwist.LOW_FRICTION,
          bannerText = "SLIPPERY!",
        ),
      ),
      staticSpikes = listOf(
        StaticSpike(x = if (variant % 2 == 1) 16.5f else 17.0f, y = 8.0f),
      ),
      disappearing = listOf(
        DisappearingPlatform(id = 2901, x = 11.8f, y = 8.8f, width = 2.0f, vanishDelay = 0.55f, respawnDelay = 2.2f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 30: THREE DOORS — Three identical exits at different heights; only one isn't a decoy! */
  fun stage30(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(6)
    val realTop = variant % 2 == 1
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(6, 10, y = 7)
    tiles += buildPlatformRow(14, 19, y = 6)

    return LevelDefinition(
      id = 30,
      worldId = 6,
      worldName = world.name,
      title = "THREE DOORS",
      subtitle = "L30 · ROUTES",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      reactive = listOf(
        ReactivePlatform(
          id = 3001,
          startX = 11.2f,
          startY = 6.8f,
          targetX = 11.6f,
          targetY = 6.0f,
          width = 2.0f,
          behavior = ReactiveBehavior.SCARE_DIP,
          speed = 6.0f,
          message = "HOLD ON!",
        ),
      ),
      decoyDoors = listOf(
        DecoyDoor(id = 3001, baseX = 8.2f, baseY = 6.0f, behavior = DecoyDoorBehavior.BOUNCE_UP),
        DecoyDoor(
          id = 3002,
          baseX = if (realTop) 19.0f else 17.5f,
          baseY = if (realTop) 8.0f else 5.0f,
          behavior = DecoyDoorBehavior.POOF_FAKE,
          armsHiddenSpikeIds = listOf(3001),
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 3001,
          x = 13.0f,
          y = 9.0f,
          triggerXMin = 11.5f,
          triggerXMax = 14.5f,
          triggerYMin = 6.8f,
          triggerYMax = 9.5f,
          armed = false,
        ),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 3001, baseX = 5.0f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      door = FinishDoor(
        baseX = if (realTop) 17.5f else 19.0f,
        baseY = if (realTop) 5.0f else 8.0f,
        trollHopOffsetX = if (realTop) -2.4f else 0f,
        trollHopOffsetY = if (realTop) 0f else 0f,
      ),
    )
  }
}
