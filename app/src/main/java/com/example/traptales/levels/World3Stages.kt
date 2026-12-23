package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 3 — "FAKE SAFE" (Stages 7–9)
 * Every familiar safe symbol lies: decoy doors, ghost walls, and a sliding checkpoint.
 */
object World3Stages {
  private val world = WorldCatalog.byId(3)

  /** Stage 7: Right-side door is a fake decoy—popping it reveals the real door behind you! */
  fun stage7(variant: Int = 0): LevelDefinition {
    val decoyX = if (variant % 2 == 1) 17.5f else 18.0f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)

    return LevelDefinition(
      id = 7,
      worldId = 3,
      worldName = world.name,
      title = "DECOY DOOR",
      subtitle = "W3 · STAGE 1",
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
          id = 701,
          x = 14.5f,
          y = 9f,
          triggerXMin = 13.3f,
          triggerXMax = 15.8f,
          triggerYMin = 6.0f,
          triggerYMax = 9.5f,
        ),
      ),
      decoyDoors = listOf(
        DecoyDoor(
          id = 1,
          baseX = decoyX,
          baseY = 8.0f,
          behavior = DecoyDoorBehavior.POOF_FAKE,
        ),
      ),
      door = FinishDoor(baseX = 10.5f, baseY = 8.0f, hiddenUntilDecoyId = 1),
    )
  }

  /** Stage 8: Walk straight through the fake Ghost Wall to reach the hidden Switch unlocking the Gate! */
  fun stage8(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    // Solid upper divider framing the locked gate
    tiles += buildGroundRange(14, 14, topY = 1, bottomY = 6)

    return LevelDefinition(
      id = 8,
      worldId = 3,
      worldName = world.name,
      title = "GHOST WALL",
      subtitle = "W3 · STAGE 2",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      ghostWalls = listOf(
        GhostWall(id = 801, x = 8f, y = 7f, width = 1, height = 2),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = if (variant % 2 == 1) 10.2f else 9.8f,
          y = 8.0f,
          targetGateId = 1,
          hidden = true,
          revealsPopup = "FOUND IT!",
        ),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 14f, y = 7f, heightTiles = 2),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 5.5f, y = 8.0f),
      ),
      door = FinishDoor(baseX = 18.5f, baseY = 8.0f, requiredSwitchId = 1),
    )
  }

  /** Stage 9: Checkpoint flag slides away once before saving—plus inverted ceiling trap! */
  fun stage9(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    // Low overhead bar holding an inverted hidden spike
    tiles += buildGroundRange(13, 17, topY = 5, bottomY = 5)

    return LevelDefinition(
      id = 9,
      worldId = 3,
      worldName = world.name,
      title = "CHECKPOINT?",
      subtitle = "W3 · STAGE 3",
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
          id = 901,
          baseX = 8.0f,
          baseY = 8.0f,
          trollKind = CheckpointTroll.SLIDE_AWAY,
          slideOffsetX = 2.4f,
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 902,
          x = if (variant % 2 == 1) 15.5f else 14.5f,
          y = 5.0f,
          inverted = true,
          triggerXMin = 13.0f,
          triggerXMax = 16.8f,
          triggerYMin = 6.0f,
          triggerYMax = 9.5f,
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }
}
