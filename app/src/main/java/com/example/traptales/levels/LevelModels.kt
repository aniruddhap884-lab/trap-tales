package com.example.traptales.levels

import androidx.compose.ui.graphics.Color
import com.example.traptales.assets.Biome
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

data class LevelPalette(
  val skyTop: Color,
  val skyBottom: Color,
  val hillFar: Color,
  val hillNear: Color,
  val cloudTint: Color,
  val hasStars: Boolean = false,
  val isChamber: Boolean = true,
  val blockFill: Color = Color(0xFF3E2326),
  val blockRim: Color = Color(0xFF5C3538),
  val hazardColor: Color = Color(0xFFD93848),
  val accentColor: Color = Color(0xFFFFD43B),
)

data class TileCoord(
  val x: Int,
  val y: Int,
  val isTop: Boolean,
)

data class LevelDefinition(
  val id: Int,
  val worldId: Int = ((id - 1) / 3) + 1,
  val worldName: String = "WORLD ${((id - 1) / 3) + 1}",
  val title: String,
  val subtitle: String,
  val biome: Biome,
  val palette: LevelPalette,
  val widthTiles: Int,
  val heightTiles: Int,
  val spawnX: Float,
  val spawnY: Float,
  val deathY: Float,
  val tiles: List<TileCoord>,
  val staticSpikes: List<StaticSpike> = emptyList(),
  val hiddenSpikes: List<HiddenSpikeTrap> = emptyList(),
  val disappearing: List<DisappearingPlatform> = emptyList(),
  val fakeSafe: List<FakeSafePlatform> = emptyList(),
  val jumpToggle: List<JumpTogglePlatform> = emptyList(),
  val moving: List<MovingPlatform> = emptyList(),
  val reactive: List<ReactivePlatform> = emptyList(),
  val slidingFloors: List<SlidingFloorTrap> = emptyList(),
  val rushers: List<RushingHazard> = emptyList(),
  val falling: List<FallingBlockTrap> = emptyList(),
  val switches: List<SwitchPlate> = emptyList(),
  val gates: List<GateBarrier> = emptyList(),
  val ghostWalls: List<GhostWall> = emptyList(),
  val springs: List<SpringPad> = emptyList(),
  val checkpoints: List<CheckpointFlag> = emptyList(),
  val decoyDoors: List<DecoyDoor> = emptyList(),
  val envZones: List<EnvZone> = emptyList(),
  val decor: List<DecorProp> = emptyList(),
  val routeZones: List<RouteDecisionZone> = emptyList(),
  val door: FinishDoor,
)

fun buildGroundRange(xStart: Int, xEnd: Int, topY: Int, bottomY: Int = 11): List<TileCoord> {
  val list = mutableListOf<TileCoord>()
  for (x in xStart..xEnd) {
    for (y in topY..bottomY) {
      list.add(TileCoord(x, y, isTop = (y == topY)))
    }
  }
  return list
}

fun buildPlatformRow(xStart: Int, xEnd: Int, y: Int): List<TileCoord> {
  return (xStart..xEnd).map { TileCoord(it, y, isTop = true) }
}

/**
 * Clean outer walls + ceiling frame matching Die Again compact puzzle chambers.
 */
fun buildChamberWalls(width: Int = 22, height: Int = 12): List<TileCoord> {
  val list = mutableListOf<TileCoord>()
  for (x in 0 until width) {
    list.add(TileCoord(x, 0, isTop = false))
  }
  for (y in 1 until height) {
    list.add(TileCoord(0, y, isTop = false))
    list.add(TileCoord(width - 1, y, isTop = false))
  }
  return list
}
