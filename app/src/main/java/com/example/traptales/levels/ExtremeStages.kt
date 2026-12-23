package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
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
 * STAGES 41–50 — EXTREME DIFFICULTY (Worlds 9 & 10)
 * Precision multi-stage troll gauntlets that remain 100% fair, readable on retry,
 * and completely completable with zero coins, collectibles, or advance trap hints.
 */
object ExtremeStages {

  /** Stage 41: TRIPLE SPLIT — Three sequential dropping slabs with delayed ambush & checkpoint! */
  fun stage41(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(9)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 3, topY = 9)
    // Slab 4..5
    tiles += buildGroundRange(6, 8, topY = 9)
    // Slab 9..10
    tiles += buildGroundRange(11, 13, topY = 9)
    // Slab 14..15
    tiles += buildGroundRange(16, 20, topY = 9)

    return LevelDefinition(
      id = 41,
      worldId = 9,
      worldName = world.name,
      title = "TRIPLE SPLIT",
      subtitle = "L41 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      slidingFloors = listOf(
        SlidingFloorTrap(id = 4101, startX = 4f, startY = 9f, targetX = 4f, targetY = 13.8f, width = 2f, triggerXMin = 3.1f, triggerXMax = 5.9f, speed = 13.5f, vanishWhenDone = true),
        SlidingFloorTrap(id = 4102, startX = 9f, startY = 9f, targetX = 9f, targetY = 13.8f, width = 2f, triggerXMin = 8.1f, triggerXMax = 10.9f, speed = 14.0f, vanishWhenDone = true, activationDelay = 0.14f),
        SlidingFloorTrap(id = 4103, startX = 14f, startY = 9f, targetX = 14f, targetY = 13.8f, width = 2f, triggerXMin = 13.1f, triggerXMax = 15.9f, speed = 14.2f, vanishWhenDone = true),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 4101, baseX = 11.8f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(id = 4101, x = if (variant % 2 == 1) 17.5f else 17.0f, y = 9.0f, triggerXMin = 15.8f, triggerXMax = 18.6f, activationDelay = 0.22f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 42: PHANTOM GAUNTLET — Dual crossfire rushers timed across disappearing stones! */
  fun stage42(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(9)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 3, topY = 9)
    tiles += buildGroundRange(9, 12, topY = 9)
    tiles += buildGroundRange(17, 20, topY = 9)

    return LevelDefinition(
      id = 42,
      worldId = 9,
      worldName = world.name,
      title = "PHANTOM RUSH",
      subtitle = "L42 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      disappearing = listOf(
        DisappearingPlatform(id = 4201, x = 4.8f, y = 8.4f, width = 2.2f, vanishDelay = 0.36f, respawnDelay = 1.9f),
        DisappearingPlatform(id = 4202, x = 13.6f, y = 8.2f, width = 2.2f, vanishDelay = 0.34f, respawnDelay = 1.9f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 4201, baseX = 10.5f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      rushers = listOf(
        RushingHazard(id = 4201, startX = 11.2f, startY = 1.0f, targetX = 11.2f, targetY = 8.0f, triggerXMin = 8.8f, triggerXMax = 12.2f, speed = 12.2f, warnDelay = 0.24f),
        RushingHazard(id = 4202, startX = 20.0f, startY = 8.0f, targetX = 12.0f, targetY = 8.0f, triggerXMin = 13.0f, triggerXMax = 16.8f, speed = if (variant % 2 == 1) 12.0f else 10.6f, warnDelay = 0.28f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 43: REVERSE ICE — Slippery + Reversed controls room with high safe stone shortcut! */
  fun stage43(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(9)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(6, 10, y = 7)
    tiles += buildPlatformRow(12, 16, y = 7)

    return LevelDefinition(
      id = 43,
      worldId = 9,
      worldName = world.name,
      title = "REVERSE ICE",
      subtitle = "L43 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      envZones = listOf(
        EnvZone(id = 4301, xMin = 3.2f, xMax = 17.8f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "REVERSED!"),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 7.5f, y = 8.0f),
        StaticSpike(x = if (variant % 2 == 1) 13.5f else 14.0f, y = 8.0f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 4301, baseX = 11.2f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(id = 4301, x = 8.0f, y = 7.0f, triggerXMin = 6.2f, triggerXMax = 9.5f, triggerYMin = 4.0f, triggerYMax = 7.2f, activationDelay = 0.25f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 44: DECOY GAUNTLET — Three doors across the room; popping the middle unlocks the final upper escape! */
  fun stage44(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(9)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(15, 20, y = 5)

    return LevelDefinition(
      id = 44,
      worldId = 9,
      worldName = world.name,
      title = "DECOY TRIO",
      subtitle = "L44 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      checkpoints = listOf(
        CheckpointFlag(id = 4401, baseX = 9.2f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      decoyDoors = listOf(
        DecoyDoor(id = 4401, baseX = 6.5f, baseY = 8.0f, behavior = DecoyDoorBehavior.POOF_FAKE, armsHiddenSpikeIds = listOf(4401)),
        DecoyDoor(id = 4402, baseX = 12.8f, baseY = 8.0f, behavior = DecoyDoorBehavior.RUN_AWAY, runOffsetX = 3.0f),
        DecoyDoor(id = 4403, baseX = 18.8f, baseY = 8.0f, behavior = DecoyDoorBehavior.BOUNCE_UP),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(id = 4401, x = if (variant % 2 == 1) 11.2f else 10.8f, y = 9.0f, triggerXMin = 9.6f, triggerXMax = 12.5f, armed = false),
      ),
      springs = listOf(
        SpringPad(id = 4401, x = 14.0f, y = 8.0f, bounceSpeed = -19.2f),
      ),
      door = FinishDoor(baseX = 18.8f, baseY = 4.0f, hiddenUntilDecoyId = 4402),
    )
  }

  /** Stage 45: MEMORY DROP — Floor mutates completely after checkpoint! */
  fun stage45(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(9)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 5, topY = 9)
    // Slab 6..7
    tiles += buildGroundRange(8, 12, topY = 9)
    // Slab 13..14
    tiles += buildGroundRange(15, 20, topY = 9)
    tiles += buildPlatformRow(11, 16, y = 7)

    return LevelDefinition(
      id = 45,
      worldId = 9,
      worldName = world.name,
      title = "MEMORY DROP",
      subtitle = "L45 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      slidingFloors = listOf(
        SlidingFloorTrap(id = 4501, startX = 6f, startY = 9f, targetX = 6f, targetY = 13.8f, width = 2f, triggerXMin = 5.0f, triggerXMax = 7.8f, speed = 13.5f, vanishWhenDone = true),
        SlidingFloorTrap(id = 4502, startX = 13f, startY = 9f, targetX = 13f, targetY = 13.8f, width = 2f, triggerXMin = 12.0f, triggerXMax = 15.0f, speed = 14.0f, vanishWhenDone = true, armed = false, message = "MEMORIZE!"),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 4501, baseX = 9.5f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      rushers = listOf(
        RushingHazard(id = 4501, startX = 20.0f, startY = 8.0f, targetX = 10.5f, targetY = 8.0f, triggerXMin = 11.5f, triggerXMax = 15.5f, triggerYMin = 7.2f, triggerYMax = 9.6f, speed = if (variant % 2 == 1) 11.5f else 10.2f, warnDelay = 0.28f),
      ),
      routeZones = listOf(
        RouteDecisionZone(
          id = 4501,
          label = "POST_SAVE",
          xMin = 8.5f,
          xMax = 11.5f,
          yMin = 7.2f,
          yMax = 9.6f,
          onlyAfterCheckpoint = true,
          armsSlidingFloorIds = listOf(4502),
          popupText = "NEW TRAP!",
        ),
        RouteDecisionZone(
          id = 4502,
          label = "HIGH_SAFE",
          xMin = 11.5f,
          xMax = 15.5f,
          yMin = 4.0f,
          yMax = 7.0f,
          onlyAfterCheckpoint = true,
          disarmsRusherIds = listOf(4501),
          popupText = "CLEAN!",
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 46: SKY SHUTTLE — Moving shuttle + disappearing hop + inverted ceiling spikes + gate switch! */
  fun stage46(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(10)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 3, topY = 9)
    tiles += buildGroundRange(16, 20, topY = 9)
    tiles += buildGroundRange(17, 17, topY = 1, bottomY = 6)
    tiles += buildPlatformRow(9, 11, y = 7)

    return LevelDefinition(
      id = 46,
      worldId = 10,
      worldName = world.name,
      title = "SKY SHUTTLE",
      subtitle = "L46 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      moving = listOf(
        MovingPlatform(id = 4601, startX = 4.5f, startY = 8.4f, endX = 6.8f, endY = 8.4f, width = 2.0f, speed = if (variant % 2 == 1) 3.4f else 2.8f),
      ),
      disappearing = listOf(
        DisappearingPlatform(id = 4602, x = 12.6f, y = 8.0f, width = 2.0f, vanishDelay = 0.36f, respawnDelay = 1.9f),
      ),
      switches = listOf(
        SwitchPlate(id = 1, x = 10.0f, y = 6.0f, targetGateId = 1, revealsPopup = "GATE UP!"),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 17f, y = 7f, heightTiles = 2),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 10.0f, y = 1.0f, inverted = true),
        StaticSpike(x = 14.0f, y = 1.0f, inverted = true),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 47: ZERO MERCY — Delayed spikes + falling blocks + shy exit bridge + two-stage door! */
  fun stage47(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(10)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 10, topY = 9)
    tiles += buildGroundRange(15, 20, topY = 9)
    tiles += buildPlatformRow(16, 20, y = 6)

    return LevelDefinition(
      id = 47,
      worldId = 10,
      worldName = world.name,
      title = "ZERO MERCY",
      subtitle = "L47 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      hiddenSpikes = listOf(
        HiddenSpikeTrap(id = 4701, x = 5.5f, y = 9.0f, triggerXMin = 4.0f, triggerXMax = 7.0f, activationDelay = 0.20f),
        HiddenSpikeTrap(id = 4702, x = if (variant % 2 == 1) 8.5f else 8.0f, y = 9.0f, triggerXMin = 6.8f, triggerXMax = 9.6f, activationDelay = 0.26f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 4701, baseX = 9.5f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      reactive = listOf(
        ReactivePlatform(id = 4701, startX = 11.4f, startY = 8.6f, targetX = 12.2f, targetY = 8.6f, width = 2.2f, behavior = ReactiveBehavior.SHY_SLIDE, speed = 7.2f, message = "NOPE!"),
      ),
      falling = listOf(
        FallingBlockTrap(id = 4701, startX = 16.5f, startY = 1.4f, width = 1.2f, height = 1.0f, triggerXMin = 15.2f, triggerXMax = 18.2f, triggerYMax = 10f, groundStopY = 5.0f, warnDelay = 0.20f),
      ),
      springs = listOf(
        SpringPad(id = 4701, x = 15.1f, y = 8.0f, bounceSpeed = -18.5f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f, trollHopOffsetX = -0.2f, trollHopOffsetY = -3.0f),
    )
  }

  /** Stage 48: LOW-G LAB — Low-gravity precision bounce gauntlet with inverted ceiling spikes & hidden switch! */
  fun stage48(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(10)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 5, topY = 9)
    tiles += buildGroundRange(15, 20, topY = 9)
    tiles += buildPlatformRow(7, 13, y = 7)
    tiles += buildGroundRange(16, 16, topY = 1, bottomY = 6)

    return LevelDefinition(
      id = 48,
      worldId = 10,
      worldName = world.name,
      title = "LOW-G LAB",
      subtitle = "L48 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      envZones = listOf(
        EnvZone(id = 4801, xMin = 3.2f, xMax = 19.2f, twist = EnvTwist.LOW_GRAVITY, bannerText = "LOW GRAVITY!"),
      ),
      switches = listOf(
        SwitchPlate(id = 1, x = if (variant % 2 == 1) 11.2f else 9.8f, y = 6.0f, targetGateId = 1, hidden = true, revealsPopup = "OPEN!"),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 16f, y = 7f, heightTiles = 2),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 8.5f, y = 1.0f, inverted = true),
        StaticSpike(x = 12.5f, y = 1.0f, inverted = true),
      ),
      rushers = listOf(
        RushingHazard(id = 4801, startX = 20.0f, startY = 8.0f, targetX = 12.0f, targetY = 8.0f, triggerXMin = 0f, triggerXMax = 0f, triggeredBySwitchId = 1, speed = 10.6f, warnDelay = 0.34f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 49: GRAND ILLUSION — Ghost walls, twin decoys, returning pit, and post-checkpoint twist! */
  fun stage49(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(10)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 10, topY = 9)
    // Returning slab 11..12
    tiles += buildGroundRange(13, 20, topY = 9)
    tiles += buildGroundRange(8, 8, topY = 1, bottomY = 6)
    tiles += buildPlatformRow(15, 20, y = 6)

    return LevelDefinition(
      id = 49,
      worldId = 10,
      worldName = world.name,
      title = "GRAND ILLUSION",
      subtitle = "L49 · EXTREME",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      ghostWalls = listOf(
        GhostWall(id = 4901, x = 8f, y = 7f, width = 1, height = 2),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 4901, baseX = 9.6f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      slidingFloors = listOf(
        SlidingFloorTrap(id = 4901, startX = 11f, startY = 9f, targetX = 11f, targetY = 13.8f, width = 2f, triggerXMin = 10.0f, triggerXMax = 13.2f, speed = 13.8f, returnAfterDelay = 0.85f, armed = false, message = "AGAIN!"),
      ),
      routeZones = listOf(
        RouteDecisionZone(
          id = 4901,
          label = "POST_CHECKPOINT",
          xMin = 9.0f,
          xMax = 11.2f,
          yMin = 7.2f,
          yMax = 9.6f,
          onlyAfterCheckpoint = true,
          armsSlidingFloorIds = listOf(4901),
          popupText = "TWIST!",
        ),
      ),
      decoyDoors = listOf(
        DecoyDoor(id = 4901, baseX = 19.0f, baseY = 8.0f, behavior = DecoyDoorBehavior.POOF_FAKE),
      ),
      springs = listOf(
        SpringPad(id = 4901, x = 14.0f, y = 8.0f, bounceSpeed = -18.5f),
      ),
      staticSpikes = listOf(
        StaticSpike(x = if (variant % 2 == 1) 17.5f else 17.0f, y = 1.0f, inverted = true),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 5.0f, hiddenUntilDecoyId = 4901),
    )
  }

  /** Stage 50: TRAP MASTER — The ultimate fair 50th stage combining every lesson learned! */
  fun stage50(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(10)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 3, topY = 9)
    // Sliding slab 4..5
    tiles += buildGroundRange(6, 10, topY = 9)
    // Crumbling gap 11..12
    tiles += buildGroundRange(13, 20, topY = 9)
    tiles += buildGroundRange(15, 15, topY = 1, bottomY = 6)
    tiles += buildPlatformRow(7, 10, y = 7)
    tiles += buildPlatformRow(16, 20, y = 5)

    return LevelDefinition(
      id = 50,
      worldId = 10,
      worldName = world.name,
      title = "TRAP MASTER",
      subtitle = "L50 · FINALE",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      slidingFloors = listOf(
        SlidingFloorTrap(id = 5001, startX = 4f, startY = 9f, targetX = 4f, targetY = 13.8f, width = 2f, triggerXMin = 3.1f, triggerXMax = 5.9f, speed = 13.8f, vanishWhenDone = true, message = "FINAL!"),
      ),
      disappearing = listOf(
        DisappearingPlatform(id = 5001, x = 11.1f, y = 8.5f, width = 1.8f, vanishDelay = 0.36f, respawnDelay = 1.9f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 5001, baseX = 9.2f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = if (variant % 2 == 1) 8.4f else 8.0f,
          y = 6.0f,
          targetGateId = 1,
          revealsHiddenDoor = true,
          triggersFallingId = 5001,
          revealsPopup = "APEX!",
        ),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2),
      ),
      falling = listOf(
        FallingBlockTrap(id = 5001, startX = 16.5f, startY = 1.4f, width = 1.2f, height = 1.0f, triggerXMin = 0f, triggerXMax = 0f, triggerYMax = 10f, groundStopY = 4.0f, triggeredByExternal = true, confettiOnly = true, warnDelay = 0.16f),
      ),
      springs = listOf(
        SpringPad(id = 5001, x = 14.0f, y = 8.0f, bounceSpeed = -19.2f),
      ),
      decoyDoors = listOf(
        DecoyDoor(id = 5001, baseX = 19.0f, baseY = 8.0f, behavior = DecoyDoorBehavior.POOF_FAKE),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 4.0f, requiredSwitchId = 1, hiddenUntilDecoyId = 5001),
    )
  }
}
