package com.example.traptales.levels

object LevelRegistry {
  val totalLevels: Int = 21
  val totalWorlds: Int = WorldCatalog.worlds.size

  fun getLevel(id: Int, replayVariant: Int = 0): LevelDefinition = when (id) {
    1 -> World1Stages.stage1(replayVariant)
    2 -> World1Stages.stage2(replayVariant)
    3 -> World1Stages.stage3(replayVariant)
    4 -> World2Stages.stage4(replayVariant)
    5 -> World2Stages.stage5(replayVariant)
    6 -> World2Stages.stage6(replayVariant)
    7 -> World3Stages.stage7(replayVariant)
    8 -> World3Stages.stage8(replayVariant)
    9 -> World3Stages.stage9(replayVariant)
    10 -> World4Stages.stage10(replayVariant)
    11 -> World4Stages.stage11(replayVariant)
    12 -> World4Stages.stage12(replayVariant)
    13 -> World5Stages.stage13(replayVariant)
    14 -> World5Stages.stage14(replayVariant)
    15 -> World5Stages.stage15(replayVariant)
    16 -> World6Stages.stage16(replayVariant)
    17 -> World6Stages.stage17(replayVariant)
    18 -> World6Stages.stage18(replayVariant)
    19 -> World7Stages.stage19(replayVariant)
    20 -> World7Stages.stage20(replayVariant)
    21 -> World7Stages.stage21(replayVariant)
    else -> World1Stages.stage1(replayVariant)
  }

  fun allLevelSummaries(): List<LevelDefinition> = (1..totalLevels).map { getLevel(it) }

  fun levelsForWorld(worldId: Int): List<LevelDefinition> =
    WorldCatalog.byId(worldId).stageIds.map { getLevel(it) }
}
