package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.CheckpointTroll
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DecoyDoorBehavior
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 5 — "ADVANCED" (Stages 13–15)
 * Final twist combinations: reversed controls, low-gravity vertical hop, and the grand finale.
 */
object World5Stages {
  private val world = WorldCatalog.byId(5)

  /** Stage 13: Left half flips Left/Right controls over spikes with a checkpoint halfway! */
  fun stage13(variant: Int = 0): LevelDefinition {
    val spikeX = if (variant % 2 == 1) 7f else 6f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)

    return LevelDefinition(
      id = 13,
      worldId = 5,
      worldName = world.name,
      title = "BACKWARDS",
      subtitle = "W5 · STAGE 1",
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
          id = 1301,
          xMin = 3.2f,
          xMax = 11.4f,
          twist = EnvTwist.REVERSE_CONTROLS,
          bannerText = "REVERSED <->",
        ),
      ),
      staticSpikes = listOf(
        StaticSpike(x = spikeX, y = 8.0f),
        StaticSpike(x = 15.0f, y = 8.0f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 1301, baseX = 12.4f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      door = FinishDoor(baseX = 18.8f, baseY = 8.0f),
    )
  }

  /** Stage 14: Low-gravity spring launch where the Exit Door hops straight UP to the upper shelf! */
  fun stage14(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    // Upper victory shelf (y=5)
    tiles += buildPlatformRow(15, 20, y = 5)

    return LevelDefinition(
      id = 14,
      worldId = 5,
      worldName = world.name,
      title = "MOON BOUNCE",
      subtitle = "W5 · STAGE 2",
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
          id = 1401,
          xMin = 2.8f,
          xMax = 14.5f,
          twist = EnvTwist.LOW_GRAVITY,
          bannerText = "LOW GRAVITY",
        ),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 8.0f, y = 1.0f, inverted = true),
        StaticSpike(x = if (variant % 2 == 1) 10.0f else 9.0f, y = 8.0f),
      ),
      springs = listOf(
        SpringPad(id = 1401, x = 13.5f, y = 8.0f, bounceSpeed = -18.5f),
      ),
      door = FinishDoor(
        baseX = 18.2f,
        baseY = 8.0f,
        trollHopOffsetX = 0f,
        trollHopOffsetY = -4f,
      ),
    )
  }

  /** Stage 15: Grand Finale — splitting bridge, fake door, switch-triggered rusher, checkpoint & harmless BOO prank! */
  fun stage15(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 4, topY = 9)
    // Gap 5..6 covered by splitting floor
    tiles += buildGroundRange(7, 20, topY = 9)
    // Gate framing column at x=12
    tiles += buildGroundRange(12, 12, topY = 1, bottomY = 6)

    return LevelDefinition(
      id = 15,
      worldId = 5,
      worldName = world.name,
      title = "FINAL TROLL",
      subtitle = "W5 · FINALE",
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
          id = 1501,
          startX = 5f,
          startY = 9f,
          targetX = 5f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 4.3f,
          triggerXMax = 7.4f,
          speed = 11.8f,
          vanishWhenDone = true,
          message = "LAST ONE!",
        ),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 1501, baseX = 7.8f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = 9.8f,
          y = 8.0f,
          targetGateId = 1,
          revealsPopup = "RUN!",
        ),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 12f, y = 7f, heightTiles = 2),
      ),
      rushers = listOf(
        RushingHazard(
          id = 1501,
          startX = 19.5f,
          startY = 8f,
          targetX = 3.0f,
          targetY = 8f,
          width = 1f,
          height = 1f,
          triggerXMin = 0f,
          triggerXMax = 0f,
          triggeredBySwitchId = 1,
          speed = if (variant % 2 == 1) 10.2f else 9.0f,
          warnDelay = 0.28f,
        ),
      ),
      decoyDoors = listOf(
        DecoyDoor(
          id = 1,
          baseX = 19.0f,
          baseY = 8.0f,
          behavior = DecoyDoorBehavior.POOF_FAKE,
        ),
      ),
      falling = listOf(
        // Harmless celebratory confetti scare behind the revealed real exit!
        FallingBlockTrap(
          id = 1502,
          startX = 14.5f,
          startY = 1.5f,
          width = 1.2f,
          height = 1.0f,
          triggerXMin = 13.0f,
          triggerXMax = 16.5f,
          triggerYMax = 10f,
          groundStopY = 8.0f,
          warnDelay = 0.20f,
          confettiOnly = true,
        ),
      ),
      door = FinishDoor(
        baseX = 15.8f,
        baseY = 8.0f,
        requiredSwitchId = 1,
        hiddenUntilDecoyId = 1,
      ),
    )
  }
}
