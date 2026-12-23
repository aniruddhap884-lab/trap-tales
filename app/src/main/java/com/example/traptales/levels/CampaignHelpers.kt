package com.example.traptales.levels

import com.example.traptales.traps.CheckpointFlag
import com.example.traptales.traps.DecorProp
import com.example.traptales.traps.DecoyDoor
import com.example.traptales.traps.DisappearingPlatform
import com.example.traptales.traps.EnvZone
import com.example.traptales.traps.FakeSafePlatform
import com.example.traptales.traps.FallingBlockTrap
import com.example.traptales.traps.FinishDoor
import com.example.traptales.traps.GateBarrier
import com.example.traptales.traps.GhostWall
import com.example.traptales.traps.HiddenSpikeTrap
import com.example.traptales.traps.JumpTogglePlatform
import com.example.traptales.traps.MovingPlatform
import com.example.traptales.traps.ReactivePlatform
import com.example.traptales.traps.RouteDecisionZone
import com.example.traptales.traps.RushingHazard
import com.example.traptales.traps.SlidingFloorTrap
import com.example.traptales.traps.SpringPad
import com.example.traptales.traps.StaticSpike
import com.example.traptales.traps.SwitchPlate

/**
 * Shared geometry and factory helpers for the 100-level campaign.
 * Every chamber uses the compact 22×12 Level Devil-style room grid framed by outer walls.
 */
internal fun tileCol(x: Int, yStart: Int, yEnd: Int, topAtStart: Boolean = true): List<TileCoord> =
  (yStart..yEnd).map { y -> TileCoord(x, y, isTop = (topAtStart && y == yStart)) }

internal fun tileRect(xStart: Int, xEnd: Int, yStart: Int, yEnd: Int): List<TileCoord> {
  val list = mutableListOf<TileCoord>()
  for (x in xStart..xEnd) {
    for (y in yStart..yEnd) {
      list.add(TileCoord(x, y, isTop = (y == yStart)))
    }
  }
  return list
}

internal fun dedupeTiles(vararg groups: List<TileCoord>): List<TileCoord> {
  val map = linkedMapOf<Pair<Int, Int>, TileCoord>()
  for (group in groups) {
    for (t in group) {
      val key = t.x to t.y
      val existing = map[key]
      if (existing == null || (!existing.isTop && t.isTop)) {
        map[key] = t
      }
    }
  }
  return map.values.toList()
}

internal fun chamberLevel(
  id: Int,
  title: String,
  subtitle: String,
  tiles: List<TileCoord>,
  spawnX: Float = 2.0f,
  spawnY: Float = 8.05f,
  door: FinishDoor,
  staticSpikes: List<StaticSpike> = emptyList(),
  hiddenSpikes: List<HiddenSpikeTrap> = emptyList(),
  disappearing: List<DisappearingPlatform> = emptyList(),
  fakeSafe: List<FakeSafePlatform> = emptyList(),
  jumpToggle: List<JumpTogglePlatform> = emptyList(),
  moving: List<MovingPlatform> = emptyList(),
  reactive: List<ReactivePlatform> = emptyList(),
  slidingFloors: List<SlidingFloorTrap> = emptyList(),
  rushers: List<RushingHazard> = emptyList(),
  falling: List<FallingBlockTrap> = emptyList(),
  switches: List<SwitchPlate> = emptyList(),
  gates: List<GateBarrier> = emptyList(),
  ghostWalls: List<GhostWall> = emptyList(),
  springs: List<SpringPad> = emptyList(),
  checkpoints: List<CheckpointFlag> = emptyList(),
  decoyDoors: List<DecoyDoor> = emptyList(),
  envZones: List<EnvZone> = emptyList(),
  decor: List<DecorProp> = emptyList(),
  routeZones: List<RouteDecisionZone> = emptyList(),
): LevelDefinition {
  val w = WorldCatalog.worldForStage(id)
  return LevelDefinition(
    id = id,
    worldId = w.id,
    worldName = w.name,
    title = title,
    subtitle = subtitle,
    biome = w.biome,
    palette = w.palette,
    widthTiles = 22,
    heightTiles = 12,
    spawnX = spawnX,
    spawnY = spawnY,
    deathY = 12.6f,
    tiles = dedupeTiles(buildChamberWalls(22, 12), tiles),
    staticSpikes = staticSpikes,
    hiddenSpikes = hiddenSpikes,
    disappearing = disappearing,
    fakeSafe = fakeSafe,
    jumpToggle = jumpToggle,
    moving = moving,
    reactive = reactive,
    slidingFloors = slidingFloors,
    rushers = rushers,
    falling = falling,
    switches = switches,
    gates = gates,
    ghostWalls = ghostWalls,
    springs = springs,
    checkpoints = checkpoints,
    decoyDoors = decoyDoors,
    envZones = envZones,
    decor = decor,
    routeZones = routeZones,
    door = door,
  )
}
