package com.example.traptales.levels

object LevelRegistry {
  val totalLevels: Int = 50
  val totalWorlds: Int = WorldCatalog.worlds.size

  fun getLevel(id: Int, replayVariant: Int = 0): LevelDefinition {
    val raw = when (id) {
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
      22 -> World8Stages.stage22(replayVariant)
      23 -> World8Stages.stage23(replayVariant)
      24 -> World8Stages.stage24(replayVariant)
      25 -> MultiRouteStages.stage25(replayVariant)
      26 -> MultiRouteStages.stage26(replayVariant)
      27 -> MultiRouteStages.stage27(replayVariant)
      28 -> MultiRouteStages.stage28(replayVariant)
      29 -> MultiRouteStages.stage29(replayVariant)
      30 -> MultiRouteStages.stage30(replayVariant)
      31 -> ComboStages.stage31(replayVariant)
      32 -> ComboStages.stage32(replayVariant)
      33 -> ComboStages.stage33(replayVariant)
      34 -> ComboStages.stage34(replayVariant)
      35 -> ComboStages.stage35(replayVariant)
      36 -> ComboStages.stage36(replayVariant)
      37 -> ComboStages.stage37(replayVariant)
      38 -> ComboStages.stage38(replayVariant)
      39 -> ComboStages.stage39(replayVariant)
      40 -> ComboStages.stage40(replayVariant)
      41 -> ExtremeStages.stage41(replayVariant)
      42 -> ExtremeStages.stage42(replayVariant)
      43 -> ExtremeStages.stage43(replayVariant)
      44 -> ExtremeStages.stage44(replayVariant)
      45 -> ExtremeStages.stage45(replayVariant)
      46 -> ExtremeStages.stage46(replayVariant)
      47 -> ExtremeStages.stage47(replayVariant)
      48 -> ExtremeStages.stage48(replayVariant)
      49 -> ExtremeStages.stage49(replayVariant)
      50 -> ExtremeStages.stage50(replayVariant)
      else -> World1Stages.stage1(replayVariant)
    }
    val w = WorldCatalog.worldForStage(raw.id)
    return if (raw.worldId == w.id && raw.worldName == w.name && raw.palette == w.palette && raw.biome == w.biome) {
      raw
    } else {
      raw.copy(
        worldId = w.id,
        worldName = w.name,
        biome = w.biome,
        palette = w.palette,
      )
    }
  }

  fun allLevelSummaries(): List<LevelDefinition> = (1..totalLevels).map { getLevel(it) }

  fun levelsForWorld(worldId: Int): List<LevelDefinition> =
    WorldCatalog.byId(worldId).stageIds.map { getLevel(it) }
}
