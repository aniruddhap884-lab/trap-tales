package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.StaticSpike

/**
 * WORLD 2 — "FLOORS" (Stages 4–6)
 * Every floor has a different kind of betrayal: splitting, crumbling, collapsing.
 */
object World2Stages {
  private val world = WorldCatalog.byId(2)

  /** Stage 4: Central bridge suddenly splits apart outward into a 3-tile chasm! */
  fun stage4(variant: Int = 0): LevelDefinition {
    val v = ((variant % 2) + 2) % 2
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 7, topY = 9)
    tiles += buildGroundRange(11, 20, topY = 9)

    return LevelDefinition(
      id = 4,
      worldId = 2,
      worldName = world.name,
      title = "SPLIT SECOND",
      subtitle = "W2 · STAGE 1",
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
          id = 401,
          startX = 8f,
          startY = 9f,
          targetX = 5.8f,
          targetY = 9f,
          width = 1.5f,
          height = 1f,
          triggerXMin = if (v == 1) 6.6f else 7.0f,
          triggerXMax = 11.2f,
          speed = 9.0f,
          message = "SPLIT!",
        ),
        SlidingFloorTrap(
          id = 402,
          startX = 9.5f,
          startY = 9f,
          targetX = 11.7f,
          targetY = 9f,
          width = 1.5f,
          height = 1f,
          triggerXMin = if (v == 1) 6.6f else 7.0f,
          triggerXMax = 11.2f,
          speed = 9.0f,
        ),
      ),
      door = FinishDoor(baseX = 18.0f, baseY = 8.0f),
    )
  }

  /** Stage 5: Three disappearing stepping stones across a full floor pit—keep moving! */
  fun stage5(variant: Int = 0): LevelDefinition {
    val delay = if (variant % 2 == 1) 0.36f else 0.42f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 4, topY = 9)
    tiles += buildGroundRange(17, 20, topY = 9)

    return LevelDefinition(
      id = 5,
      worldId = 2,
      worldName = world.name,
      title = "CRUMBLE RUN",
      subtitle = "W2 · STAGE 2",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      disappearing = listOf(
        DisappearingPlatform(id = 501, x = 6.0f, y = 9.0f, width = 2.0f, vanishDelay = delay, respawnDelay = 2.2f),
        DisappearingPlatform(id = 502, x = 9.8f, y = 8.2f, width = 2.0f, vanishDelay = delay, respawnDelay = 2.2f),
        DisappearingPlatform(id = 503, x = 13.6f, y = 8.8f, width = 2.0f, vanishDelay = delay, respawnDelay = 2.2f),
      ),
      door = FinishDoor(baseX = 18.5f, baseY = 8.0f),
    )
  }

  /** Stage 6: Inviting high ledge collapses on touch—drop to the checkpoint & real lower route! */
  fun stage6(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 5, topY = 9)
    // Lower safe deck with checkpoint and real exit
    tiles += buildGroundRange(6, 20, topY = 9)
    // Elevated start-step to tempt the high path
    tiles += buildPlatformRow(4, 6, y = 7)
    tiles += buildPlatformRow(13, 15, y = 6)

    return LevelDefinition(
      id = 6,
      worldId = 2,
      worldName = world.name,
      title = "FALSE LEDGE",
      subtitle = "W2 · STAGE 3",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      fakeSafe = listOf(
        FakeSafePlatform(id = 601, x = 8.0f, y = 6.0f, width = 2.0f),
        FakeSafePlatform(id = 602, x = if (variant % 2 == 1) 10.5f else 10.2f, y = 6.0f, width = 2.0f),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 9.0f, y = 8.0f),
        StaticSpike(x = 14.5f, y = 8.0f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 601, baseX = 11.8f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      door = FinishDoor(baseX = 18.5f, baseY = 8.0f),
    )
  }
}
