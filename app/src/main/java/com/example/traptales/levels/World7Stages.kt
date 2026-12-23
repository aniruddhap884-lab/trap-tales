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
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * WORLD 7 — "MASTER" (Stages 19–21)
 * High-intensity fair troll gauntlets combining every deception cleanly.
 */
object World7Stages {
  private val world = WorldCatalog.byId(7)

  /** Stage 19: Switch opens the gate AND triggers both a sliding floor drop and a rushing spike block! */
  fun stage19(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 4, topY = 9)
    // Shuttle gap 5..8
    tiles += buildGroundRange(9, 10, topY = 9)
    // Dropping floor gap 11..12 right beside the switch
    tiles += buildGroundRange(13, 20, topY = 9)
    tiles += buildGroundRange(14, 14, topY = 1, bottomY = 6)

    return LevelDefinition(
      id = 19,
      worldId = 7,
      worldName = world.name,
      title = "BAIT SWITCH",
      subtitle = "W7 · STAGE 1",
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
          id = 1901,
          startX = 5.2f,
          startY = 8.6f,
          endX = 7.1f,
          endY = 8.6f,
          width = 1.9f,
          speed = 2.7f,
        ),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = 9.5f,
          y = 8.0f,
          targetGateId = 1,
          revealsPopup = "RUN!",
        ),
      ),
      slidingFloors = listOf(
        SlidingFloorTrap(
          id = 1901,
          startX = 11f,
          startY = 9f,
          targetX = 11f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 10.6f,
          triggerXMax = 13.2f,
          speed = 13.5f,
          vanishWhenDone = true,
        ),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 14f, y = 7f, heightTiles = 2),
      ),
      rushers = listOf(
        RushingHazard(
          id = 1901,
          startX = 20.0f,
          startY = 8.0f,
          targetX = 9.0f,
          targetY = 8.0f,
          width = 1f,
          height = 1f,
          triggerXMin = 0f,
          triggerXMax = 0f,
          triggeredBySwitchId = 1,
          speed = if (variant % 2 == 1) 11.4f else 10.0f,
          warnDelay = 0.28f,
        ),
      ),
      door = FinishDoor(
        baseX = 16.5f,
        baseY = 8.0f,
        requiredSwitchId = 1,
        trollHopOffsetX = 2.7f,
      ),
    )
  }

  /** Stage 20: Reversed-control crumbling stones over a chasm, checkpoint, spring launch, and surprise exit spike! */
  fun stage20(variant: Int = 0): LevelDefinition {
    val delay = if (variant % 2 == 1) 0.40f else 0.46f
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 4, topY = 9)
    // Crumbling reverse chasm 5..12
    tiles += buildGroundRange(13, 20, topY = 9)
    // Raised exit ledge reachable cleanly by spring
    tiles += buildPlatformRow(17, 20, y = 6)

    return LevelDefinition(
      id = 20,
      worldId = 7,
      worldName = world.name,
      title = "MIRROR RUN",
      subtitle = "W7 · STAGE 2",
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
          id = 2001,
          xMin = 3.2f,
          xMax = 13.8f,
          twist = EnvTwist.REVERSE_CONTROLS,
          bannerText = "REVERSED <->",
        ),
      ),
      disappearing = listOf(
        DisappearingPlatform(id = 2001, x = 6.2f, y = 8.8f, width = 2.0f, vanishDelay = delay, respawnDelay = 2.1f),
        DisappearingPlatform(id = 2002, x = 9.8f, y = 8.4f, width = 2.0f, vanishDelay = delay, respawnDelay = 2.1f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 2001, baseX = 14.0f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      springs = listOf(
        SpringPad(id = 2001, x = 15.6f, y = 8.0f, bounceSpeed = -19.2f),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(
          id = 2002,
          x = 17.6f,
          y = 6.0f,
          triggerXMin = 16.2f,
          triggerXMax = 18.8f,
          triggerYMin = 2.5f,
          triggerYMax = 6.5f,
        ),
      ),
      door = FinishDoor(baseX = 19.1f, baseY = 5.0f),
    )
  }

  /** Stage 21: TRUE FINALE — Dropping slab, ghost wall, splitting bridge, checkpoint, low-G switch, confetti scare, and decoy exit! */
  fun stage21(variant: Int = 0): LevelDefinition {
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 3, topY = 9)
    // Dropping slab gap 4..5
    tiles += buildGroundRange(6, 8, topY = 9)
    // Splitting bridge gap 9..10
    tiles += buildGroundRange(11, 20, topY = 9)
    // Gate column above locked gate
    tiles += buildGroundRange(15, 15, topY = 1, bottomY = 6)
    // Secret real-exit upper shelf (reachable by spring in low-G!)
    tiles += buildPlatformRow(17, 20, y = 6)

    return LevelDefinition(
      id = 21,
      worldId = 7,
      worldName = world.name,
      title = "TRUE FINALE",
      subtitle = "W7 · FINALE",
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
          id = 2101,
          startX = 4f,
          startY = 9f,
          targetX = 4f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 3.2f,
          triggerXMax = 6.1f,
          speed = 13.2f,
          vanishWhenDone = true,
          message = "FINALE!",
        ),
        SlidingFloorTrap(
          id = 2102,
          startX = 9f,
          startY = 9f,
          targetX = 9f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 8.4f,
          triggerXMax = 11.2f,
          speed = 13.0f,
          vanishWhenDone = true,
        ),
      ),
      ghostWalls = listOf(
        GhostWall(id = 2101, x = 8f, y = 7f, width = 1, height = 2),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 2101, baseX = 11.5f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      envZones = listOf(
        EnvZone(
          id = 2101,
          xMin = 12.0f,
          xMax = 19.5f,
          twist = EnvTwist.LOW_GRAVITY,
          bannerText = "LOW GRAVITY",
        ),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = if (variant % 2 == 1) 13.6f else 13.2f,
          y = 8.0f,
          targetGateId = 1,
          hidden = true,
          revealsPopup = "OPEN!",
        ),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 15f, y = 7f, heightTiles = 2),
      ),
      springs = listOf(
        SpringPad(id = 2101, x = 16.0f, y = 8.0f, bounceSpeed = -18.5f),
      ),
      falling = listOf(
        FallingBlockTrap(
          id = 2101,
          startX = 16.8f,
          startY = 1.5f,
          width = 1.2f,
          height = 1.0f,
          triggerXMin = 15.8f,
          triggerXMax = 18.2f,
          triggerYMax = 10f,
          groundStopY = 5.0f,
          warnDelay = 0.18f,
          confettiOnly = true,
        ),
      ),
      decoyDoors = listOf(
        DecoyDoor(
          id = 2101,
          baseX = 19.2f,
          baseY = 8.0f,
          behavior = DecoyDoorBehavior.POOF_FAKE,
        ),
      ),
      door = FinishDoor(
        baseX = 18.9f,
        baseY = 5.0f,
        requiredSwitchId = 1,
        hiddenUntilDecoyId = 2101,
      ),
    )
  }
}
