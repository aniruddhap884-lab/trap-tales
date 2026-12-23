package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.StaticSpike

/**
 * WORLD 6 — "MINDGAMES" (Stages 16–18)
 * Double-layered traps, twin decoy doors, and prank checkpoints that launch you upward.
 */
object World6Stages {
  private val world = WorldCatalog.byId(6)

  /** Stage 16: Twin sequential dropping/sliding slabs plus a surprise landing spike. */
  fun stage16(variant: Int = 0): LevelDefinition {
    val v = ((variant % 2) + 2) % 2
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 5, topY = 9)
    // Gap 6..7 drops away straight down
    tiles += buildGroundRange(8, 11, topY = 9)
    // Gap 12..13 slides left after crossing
    tiles += buildGroundRange(14, 20, topY = 9)

    return LevelDefinition(
      id = 16,
      worldId = 6,
      worldName = world.name,
      title = "DOUBLE CROSS",
      subtitle = "W6 · STAGE 1",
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
          id = 1601,
          startX = 6f,
          startY = 9f,
          targetX = 6f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 5.1f,
          triggerXMax = 8.0f,
          speed = 13.0f,
          vanishWhenDone = true,
          message = "AGAIN!",
        ),
        SlidingFloorTrap(
          id = 1602,
          startX = 12f,
          startY = 9f,
          targetX = 12f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = if (v == 1) 10.6f else 11.0f,
          triggerXMax = 14.2f,
          speed = 13.5f,
          vanishWhenDone = true,
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 1603,
          x = if (v == 1) 16.5f else 16.0f,
          y = 9f,
          triggerXMin = 14.8f,
          triggerXMax = 17.8f,
          triggerYMin = 6.0f,
          triggerYMax = 9.5f,
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 17: Twin decoy doors guard a rushing ambush — real exit unlocks behind spawn! */
  fun stage17(variant: Int = 0): LevelDefinition {
    val rusherSpeed = if (variant % 2 == 1) 12.2f else 11.0f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)

    return LevelDefinition(
      id = 17,
      worldId = 6,
      worldName = world.name,
      title = "WRONG WAY",
      subtitle = "W6 · STAGE 2",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      staticSpikes = listOf(
        StaticSpike(x = 7.0f, y = 8.0f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 1701, baseX = 10.5f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      rushers = listOf(
        RushingHazard(
          id = 1701,
          startX = 20.0f,
          startY = 8.0f,
          targetX = 4.0f,
          targetY = 8.0f,
          width = 1f,
          height = 1f,
          triggerXMin = 11.5f,
          triggerXMax = 16.0f,
          speed = rusherSpeed,
          warnDelay = 0.24f,
        ),
      ),
      decoyDoors = listOf(
        DecoyDoor(
          id = 1701,
          baseX = 14.5f,
          baseY = 8.0f,
          behavior = DecoyDoorBehavior.RUN_AWAY,
          runOffsetX = 3.0f,
        ),
        DecoyDoor(
          id = 1702,
          baseX = 18.8f,
          baseY = 8.0f,
          behavior = DecoyDoorBehavior.POOF_FAKE,
        ),
      ),
      door = FinishDoor(baseX = 3.8f, baseY = 8.0f, hiddenUntilDecoyId = 1702),
    )
  }

  /** Stage 18: Fake-spring checkpoint launches you onto a high path with an elevator tease! */
  fun stage18(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    // High solid landing ledge after the prank checkpoint launch
    tiles += buildPlatformRow(9, 12, y = 5)
    // Raised exit shelf reachable via elevator tease platform
    tiles += buildPlatformRow(17, 20, y = 5)

    return LevelDefinition(
      id = 18,
      worldId = 6,
      worldName = world.name,
      title = "PRANK FLAG",
      subtitle = "W6 · STAGE 3",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      checkpoints = listOf(
        CheckpointFlag(
          id = 1801,
          baseX = 6.8f,
          baseY = 8.0f,
          trollKind = CheckpointTroll.FAKE_SPRING,
        ),
        CheckpointFlag(
          id = 1802,
          baseX = 10.8f,
          baseY = 4.0f,
          trollKind = CheckpointTroll.JOKE_SAVE,
        ),
      ),
      reactive = listOf(
        ReactivePlatform(
          id = 1801,
          startX = 13.4f,
          startY = 6.2f,
          targetX = 13.8f,
          targetY = if (variant % 2 == 1) 4.8f else 5.2f,
          width = 2.2f,
          behavior = ReactiveBehavior.ELEVATOR_TEASE,
          speed = 6.5f,
          message = "WAIT!",
        ),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 12.0f, y = 8.0f),
        StaticSpike(x = 15.0f, y = 8.0f),
        StaticSpike(x = 18.0f, y = 1.0f, inverted = true),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 4.0f),
    )
  }
}
