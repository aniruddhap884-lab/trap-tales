package com.example.traptales.levels

import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap

/**
 * WORLD 1 — "LEARNING" (Stages 1–3)
 * Teaches the rules of deception one clean twist at a time.
 */
object World1Stages {
  private val world = WorldCatalog.byId(1)

  /** Stage 1: Clean floor drops straight away beneath you (2-tile pit). */
  fun stage1(variant: Int = 0): LevelDefinition {
    val v = ((variant % 2) + 2) % 2
    val gapX = if (v == 1) 10f else 9f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, gapX.toInt() - 1, topY = 9)
    tiles += buildGroundRange(gapX.toInt() + 2, 20, topY = 9)

    return LevelDefinition(
      id = 1,
      worldId = 1,
      worldName = world.name,
      title = "FIRST STEP",
      subtitle = "W1 · STAGE 1",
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
          id = 101,
          startX = gapX,
          startY = 9f,
          targetX = gapX,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = gapX - 0.8f,
          triggerXMax = gapX + 2.2f,
          speed = 12.0f,
          vanishWhenDone = true,
          message = "OOPS!",
        ),
      ),
      door = FinishDoor(baseX = 18.0f, baseY = 8.0f),
    )
  }

  /** Stage 2: Plain bridge with a single sudden popup floor spike on approach. */
  fun stage2(variant: Int = 0): LevelDefinition {
    val v = ((variant % 2) + 2) % 2
    val spikeX = if (v == 1) 12f else 11f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)

    return LevelDefinition(
      id = 2,
      worldId = 1,
      worldName = world.name,
      title = "MIND THE TIP",
      subtitle = "W1 · STAGE 2",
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
          id = 201,
          x = spikeX,
          y = 9f,
          triggerXMin = spikeX - 1.3f,
          triggerXMax = spikeX + 1.4f,
          triggerYMin = 6.0f,
          triggerYMax = 9.5f,
        ),
      ),
      door = FinishDoor(baseX = 18.0f, baseY = 8.0f),
    )
  }

  /** Stage 3: Exit door hops right 3 tiles while a fast spike block drops between you! */
  fun stage3(variant: Int = 0): LevelDefinition {
    val v = ((variant % 2) + 2) % 2
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)

    return LevelDefinition(
      id = 3,
      worldId = 1,
      worldName = world.name,
      title = "SHY EXIT",
      subtitle = "W1 · STAGE 3",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      rushers = listOf(
        RushingHazard(
          id = 301,
          startX = if (v == 1) 16f else 17f,
          startY = 1f,
          targetX = if (v == 1) 16f else 17f,
          targetY = 8f,
          width = 1f,
          height = 1f,
          triggerXMin = 13.8f,
          triggerXMax = 17.5f,
          speed = 14.5f,
          warnDelay = 0.16f,
        ),
      ),
      door = FinishDoor(
        baseX = 15.5f,
        baseY = 8.0f,
        trollHopOffsetX = 3.0f,
      ),
    )
  }
}
