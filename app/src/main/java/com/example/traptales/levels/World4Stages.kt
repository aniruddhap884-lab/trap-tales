package com.example.traptales.levels

import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.ReactiveBehavior
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 4 — "MOVING" (Stages 10–12)
 * Dynamic timing traps: charging hazards, shy platforms, and switch-chained drops.
 */
object World4Stages {
  private val world = WorldCatalog.byId(4)

  /** Stage 10: A fast rushing spike block charges left across the floor—jump over it! */
  fun stage10(variant: Int = 0): LevelDefinition {
    val speed = if (variant % 2 == 1) 12.0f else 10.6f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)

    return LevelDefinition(
      id = 10,
      worldId = 4,
      worldName = world.name,
      title = "CROSSFIRE",
      subtitle = "W4 · STAGE 1",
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
          id = 1001,
          startX = 20f,
          startY = 8f,
          targetX = 5f,
          targetY = 8f,
          width = 1f,
          height = 1f,
          triggerXMin = 5.2f,
          triggerXMax = 12.0f,
          speed = speed,
          warnDelay = 0.24f,
        ),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 14.5f, y = 8.0f),
      ),
      door = FinishDoor(baseX = 18.8f, baseY = 8.0f),
    )
  }

  /** Stage 11: Moving shuttle platform paired with a proximity-reactive shy platform! */
  fun stage11(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 4, topY = 9)
    tiles += buildGroundRange(17, 20, topY = 9)

    return LevelDefinition(
      id = 11,
      worldId = 4,
      worldName = world.name,
      title = "SHY BRIDGE",
      subtitle = "W4 · STAGE 2",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      moving = listOf(
        MovingPlatform(
          id = 1101,
          startX = 5.5f,
          startY = 8.5f,
          endX = 8.8f,
          endY = 8.5f,
          width = 2.2f,
          speed = 2.6f,
        ),
      ),
      reactive = listOf(
        ReactivePlatform(
          id = 1102,
          startX = 12.5f,
          startY = 8.2f,
          targetX = 13.8f,
          targetY = if (variant % 2 == 1) 7.4f else 8.8f,
          width = 2.2f,
          behavior = ReactiveBehavior.SHY_SLIDE,
          triggerRadius = 3.0f,
          speed = 6.2f,
          message = "NOPE!",
        ),
      ),
      door = FinishDoor(baseX = 18.8f, baseY = 8.0f),
    )
  }

  /** Stage 12: Switch opens the gate AND drops a chained block that becomes your stepping stone! */
  fun stage12(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    // Raised exit shelf (3 tiles high — comfortably reached via landed falling block!)
    tiles += buildPlatformRow(16, 20, y = 6)
    tiles += buildGroundRange(11, 11, topY = 1, bottomY = 6)

    return LevelDefinition(
      id = 12,
      worldId = 4,
      worldName = world.name,
      title = "CHAIN DROP",
      subtitle = "W4 · STAGE 3",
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
          x = 7.5f,
          y = 8.0f,
          targetGateId = 1,
          triggersFallingId = 1201,
          revealsPopup = "HEADS UP!",
        ),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 11f, y = 7f, heightTiles = 2),
      ),
      falling = listOf(
        FallingBlockTrap(
          id = 1201,
          startX = if (variant % 2 == 1) 13.8f else 13.5f,
          startY = 1.5f,
          width = 1.6f,
          height = 1.0f,
          triggerXMin = 0f,
          triggerXMax = 0f,
          triggerYMax = 10f,
          groundStopY = 8.0f,
          warnDelay = 0.25f,
          triggeredByExternal = true,
          safeAfterLand = true,
        ),
      ),
      door = FinishDoor(baseX = 18.5f, baseY = 5.0f, requiredSwitchId = 1),
    )
  }
}
