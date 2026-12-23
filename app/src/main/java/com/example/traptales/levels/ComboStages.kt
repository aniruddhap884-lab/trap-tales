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
 * STAGES 31–40 — COMPLEX TRAP COMBINATIONS (Worlds 7 & 8)
 * Chains multiple mechanics together: delayed drops, returning bridges, ice+reverse twists,
 * sliding checkpoints, two-stage doors, and synchronized cross-room triggers.
 */
object ComboStages {

  /** Stage 31: SNAP BACK — Floor drops away then slides BACK into place right after the panic jump! */
  fun stage31(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(7)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 5, topY = 9)
    // Seamless returning slab 6..8
    tiles += buildGroundRange(9, 12, topY = 9)
    // Seamless returning slab 13..15
    tiles += buildGroundRange(16, 20, topY = 9)

    return LevelDefinition(
      id = 31,
      worldId = 7,
      worldName = world.name,
      title = "SNAP BACK",
      subtitle = "L31 · COMBOS",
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
          id = 3101,
          startX = 6f,
          startY = 9f,
          targetX = 6f,
          targetY = 13.5f,
          width = 3f,
          height = 1f,
          triggerXMin = 4.6f,
          triggerXMax = 8.8f,
          speed = 13.5f,
          returnAfterDelay = 0.85f,
          message = "WAIT!",
        ),
        SlidingFloorTrap(
          id = 3102,
          startX = 13f,
          startY = 9f,
          targetX = 13f,
          targetY = 13.5f,
          width = 3f,
          height = 1f,
          triggerXMin = 11.6f,
          triggerXMax = 15.8f,
          speed = if (variant % 2 == 1) 14.5f else 13.0f,
          returnAfterDelay = 0.90f,
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(id = 3103, x = 10.5f, y = 9.0f, triggerXMin = 9.2f, triggerXMax = 11.8f, activationDelay = 0.25f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 32: DOUBLE HOP — Exit door dodges TWICE (right, then UP to a spring shelf)! */
  fun stage32(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(7)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(15, 20, y = 6)

    return LevelDefinition(
      id = 32,
      worldId = 7,
      worldName = world.name,
      title = "DOUBLE HOP",
      subtitle = "L32 · COMBOS",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      staticSpikes = listOf(
        StaticSpike(x = if (variant % 2 == 1) 6.5f else 7.0f, y = 8.0f),
        StaticSpike(x = 12.0f, y = 8.0f),
      ),
      springs = listOf(
        SpringPad(id = 3201, x = 14.0f, y = 8.0f, bounceSpeed = -18.5f),
      ),
      door = FinishDoor(
        baseX = 15.2f,
        baseY = 8.0f,
        trollHopOffsetX = 3.2f,
        trollHopOffsetY = 0f,
        secondHopOffsetX = -0.2f,
        secondHopOffsetY = -3.0f,
      ),
    )
  }

  /** Stage 33: ICE REVERSED — Slippery ground zone transitions into a low-gravity spring jump! */
  fun stage33(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(7)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(16, 20, y = 5)

    return LevelDefinition(
      id = 33,
      worldId = 7,
      worldName = world.name,
      title = "ICE FLOAT",
      subtitle = "L33 · COMBOS",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      envZones = listOf(
        EnvZone(id = 3301, xMin = 3.0f, xMax = 11.8f, twist = EnvTwist.LOW_FRICTION, bannerText = "ICE FLOOR!"),
        EnvZone(id = 3302, xMin = 12.0f, xMax = 19.5f, twist = EnvTwist.LOW_GRAVITY, bannerText = "FLOAT ON!"),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(id = 3301, x = 7.2f, y = 9.0f, triggerXMin = 5.4f, triggerXMax = 9.0f, activationDelay = 0.22f),
      ),
      staticSpikes = listOf(
        StaticSpike(x = if (variant % 2 == 1) 11.0f else 10.6f, y = 8.0f),
        StaticSpike(x = 17.0f, y = 1.0f, inverted = true),
      ),
      springs = listOf(
        SpringPad(id = 3301, x = 13.8f, y = 8.0f, bounceSpeed = -17.5f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 4.0f),
    )
  }

  /** Stage 34: ELEVATOR TRAP — Tease elevator lifts you toward ceiling spikes unless you jump off onto the shuttle! */
  fun stage34(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(7)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 5, topY = 9)
    tiles += buildGroundRange(15, 20, topY = 9)
    tiles += buildPlatformRow(16, 20, y = 6)

    return LevelDefinition(
      id = 34,
      worldId = 7,
      worldName = world.name,
      title = "ELEVATOR TRAP",
      subtitle = "L34 · COMBOS",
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
          id = 3401,
          startX = 6.2f,
          startY = 8.2f,
          targetX = 6.6f,
          targetY = 5.0f,
          width = 2.2f,
          behavior = ReactiveBehavior.ELEVATOR_TEASE,
          speed = if (variant % 2 == 1) 7.5f else 6.4f,
          message = "GOING UP!",
        ),
      ),
      moving = listOf(
        MovingPlatform(id = 3402, startX = 10.2f, startY = 6.2f, endX = 13.4f, endY = 6.2f, width = 2.0f, speed = 3.2f),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 7.0f, y = 1.0f, inverted = true),
        StaticSpike(x = 17.5f, y = 8.0f),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 5.0f),
    )
  }

  /** Stage 35: CRUMBLE CHAIN — Disappearing stepping stones chained with a falling stone bridge & rusher! */
  fun stage35(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(7)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 3, topY = 9)
    tiles += buildGroundRange(15, 20, topY = 9)
    tiles += buildPlatformRow(9, 10, y = 7)

    return LevelDefinition(
      id = 35,
      worldId = 7,
      worldName = world.name,
      title = "CRUMBLE CHAIN",
      subtitle = "L35 · COMBOS",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      disappearing = listOf(
        DisappearingPlatform(id = 3501, x = 4.6f, y = 8.5f, width = 1.8f, vanishDelay = 0.36f, respawnDelay = 2.0f),
        DisappearingPlatform(id = 3502, x = 11.8f, y = 8.0f, width = 1.8f, vanishDelay = 0.36f, respawnDelay = 2.0f),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = 9.5f,
          y = 6.0f,
          triggersFallingId = 3501,
          revealsPopup = "STEP!",
        ),
      ),
      falling = listOf(
        FallingBlockTrap(
          id = 3501,
          startX = 7.0f,
          startY = 2.0f,
          width = 1.4f,
          height = 1.0f,
          triggerXMin = 0f,
          triggerXMax = 0f,
          triggerYMax = 10f,
          groundStopY = 8.0f,
          triggeredByExternal = true,
          safeAfterLand = true,
          warnDelay = 0.18f,
        ),
      ),
      rushers = listOf(
        RushingHazard(
          id = 3501,
          startX = 20.0f,
          startY = 8.0f,
          targetX = 14.5f,
          targetY = 8.0f,
          triggerXMin = 11.0f,
          triggerXMax = 14.5f,
          speed = if (variant % 2 == 1) 11.2f else 9.8f,
          warnDelay = 0.30f,
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 36: GHOST MAZE — Two fake walls conceal the real route while a spike guard tricks rushing players. */
  fun stage36(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(8)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildGroundRange(7, 7, topY = 1, bottomY = 6)
    tiles += buildGroundRange(13, 13, topY = 1, bottomY = 6)
    tiles += buildPlatformRow(8, 12, y = 7)

    return LevelDefinition(
      id = 36,
      worldId = 8,
      worldName = world.name,
      title = "GHOST MAZE",
      subtitle = "L36 · COMBOS",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      ghostWalls = listOf(
        GhostWall(id = 3601, x = 7f, y = 7f, width = 1, height = 2),
        GhostWall(id = 3602, x = 13f, y = 7f, width = 1, height = 2),
      ),
      switches = listOf(
        SwitchPlate(
          id = 1,
          x = if (variant % 2 == 1) 11.0f else 9.2f,
          y = 6.0f,
          hidden = true,
          revealsHiddenDoor = true,
          revealsPopup = "FOUND!",
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(id = 3601, x = 9.8f, y = 9.0f, triggerXMin = 8.0f, triggerXMax = 11.8f, activationDelay = 0.26f),
      ),
      decoyDoors = listOf(
        DecoyDoor(id = 3601, baseX = 16.5f, baseY = 8.0f, behavior = DecoyDoorBehavior.POOF_FAKE),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f, hiddenUntilDecoyId = 3601),
    )
  }

  /** Stage 37: SLY CHECKPOINT — Slide-away checkpoint followed by fake-spring bounce into high exit! */
  fun stage37(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(8)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(14, 20, y = 5)

    return LevelDefinition(
      id = 37,
      worldId = 8,
      worldName = world.name,
      title = "SLY CHECKPOINT",
      subtitle = "L37 · COMBOS",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      checkpoints = listOf(
        CheckpointFlag(id = 3701, baseX = 6.2f, baseY = 8.0f, trollKind = CheckpointTroll.SLIDE_AWAY, slideOffsetX = 2.4f),
        CheckpointFlag(id = 3702, baseX = 12.2f, baseY = 8.0f, trollKind = CheckpointTroll.FAKE_SPRING),
      ),
      slidingFloors = listOf(
        SlidingFloorTrap(
          id = 3701,
          startX = 14f,
          startY = 9f,
          targetX = 14f,
          targetY = 13.8f,
          width = 2f,
          height = 1f,
          triggerXMin = 12.6f,
          triggerXMax = 16.0f,
          speed = if (variant % 2 == 1) 14.5f else 13.0f,
          vanishWhenDone = true,
        ),
      ),
      staticSpikes = listOf(
        StaticSpike(x = 16.8f, y = 8.0f),
        StaticSpike(x = 17.8f, y = 1.0f, inverted = true),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 4.0f),
    )
  }

  /** Stage 38: CROSSROADS — Switch triggers a gate + rusher + delayed spike, with a high safe skip! */
  fun stage38(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(8)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildGroundRange(13, 13, topY = 1, bottomY = 6)
    tiles += buildPlatformRow(5, 11, y = 7)

    return LevelDefinition(
      id = 38,
      worldId = 8,
      worldName = world.name,
      title = "CROSSROADS",
      subtitle = "L38 · COMBOS",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      switches = listOf(
        SwitchPlate(id = 1, x = 8.0f, y = 8.0f, targetGateId = 1, revealsPopup = "DUCK!"),
      ),
      gates = listOf(
        GateBarrier(id = 1, x = 13f, y = 7f, heightTiles = 2),
      ),
      rushers = listOf(
        RushingHazard(
          id = 3801,
          startX = 20.0f,
          startY = 8.0f,
          targetX = 5.0f,
          targetY = 8.0f,
          triggerXMin = 0f,
          triggerXMax = 0f,
          triggeredBySwitchId = 1,
          speed = if (variant % 2 == 1) 11.4f else 10.2f,
          warnDelay = 0.30f,
        ),
      ),
      hiddenSpikes = listOf(
        HiddenSpikeTrap(id = 3801, x = 16.0f, y = 9.0f, triggerXMin = 14.5f, triggerXMax = 17.5f, activationDelay = 0.25f),
      ),
      routeZones = listOf(
        RouteDecisionZone(
          id = 3801,
          label = "HIGH_BYPASS",
          xMin = 6.0f,
          xMax = 10.5f,
          yMin = 4.0f,
          yMax = 7.0f,
          disarmsHiddenSpikeIds = listOf(3801),
          popupText = "DISARMED!",
        ),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 39: MIRROR SHIFT — Reverse controls over collapsing fake ledges + shy exit platform! */
  fun stage39(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(8)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 4, topY = 9)
    tiles += buildGroundRange(15, 20, topY = 9)

    return LevelDefinition(
      id = 39,
      worldId = 8,
      worldName = world.name,
      title = "MIRROR SHIFT",
      subtitle = "L39 · COMBOS",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      envZones = listOf(
        EnvZone(id = 3901, xMin = 3.2f, xMax = 14.8f, twist = EnvTwist.REVERSE_CONTROLS, bannerText = "FLIPPED <->"),
      ),
      moving = listOf(
        MovingPlatform(id = 3901, startX = 5.4f, startY = 8.4f, endX = 8.0f, endY = 8.4f, width = 2.0f, speed = 2.6f),
      ),
      fakeSafe = listOf(
        FakeSafePlatform(id = 3902, x = 10.6f, y = 7.4f, width = 2.0f),
      ),
      reactive = listOf(
        ReactivePlatform(
          id = 3903,
          startX = 11.4f,
          startY = 8.8f,
          targetX = 12.2f,
          targetY = 8.8f,
          width = 2.2f,
          behavior = ReactiveBehavior.SHY_SLIDE,
          speed = if (variant % 2 == 1) 7.4f else 6.2f,
          message = "SLIP!",
        ),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 3901, baseX = 15.8f, baseY = 8.0f, trollKind = CheckpointTroll.JOKE_SAVE),
      ),
      door = FinishDoor(baseX = 19.0f, baseY = 8.0f),
    )
  }

  /** Stage 40: SKY CRUSHER — Dual falling blocks, spring pad, and vertical two-stage doorway! */
  fun stage40(variant: Int = 0): LevelDefinition {
    val world = WorldCatalog.byId(8)
    val tiles = mutableListOf<TileCoord>()
    tiles += buildChamberWalls()
    tiles += buildGroundRange(1, 20, topY = 9)
    tiles += buildPlatformRow(15, 20, y = 5)

    return LevelDefinition(
      id = 40,
      worldId = 8,
      worldName = world.name,
      title = "SKY CRUSHER",
      subtitle = "L40 · COMBOS",
      biome = world.biome,
      palette = world.palette,
      widthTiles = 22,
      heightTiles = 12,
      spawnX = 2.0f,
      spawnY = 8.0f,
      deathY = 12.6f,
      tiles = tiles,
      falling = listOf(
        FallingBlockTrap(id = 4001, startX = 6.5f, startY = 1.4f, width = 1.2f, height = 1.0f, triggerXMin = 5.4f, triggerXMax = 8.0f, triggerYMax = 10f, groundStopY = 8.0f, warnDelay = 0.20f),
        FallingBlockTrap(id = 4002, startX = 11.2f, startY = 1.4f, width = 1.2f, height = 1.0f, triggerXMin = 10.0f, triggerXMax = 12.6f, triggerYMax = 10f, groundStopY = 8.0f, warnDelay = if (variant % 2 == 1) 0.16f else 0.22f),
      ),
      checkpoints = listOf(
        CheckpointFlag(id = 4001, baseX = 9.0f, baseY = 8.0f, trollKind = CheckpointTroll.NORMAL),
      ),
      springs = listOf(
        SpringPad(id = 4001, x = 13.6f, y = 8.0f, bounceSpeed = -19.2f),
      ),
      door = FinishDoor(baseX = 16.5f, baseY = 4.0f, trollHopOffsetX = 2.5f, trollHopOffsetY = 0f),
    )
  }
}
