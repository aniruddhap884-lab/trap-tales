package com.example.traptales.levels

object LevelRegistry {
  val totalLevels: Int = 100
  val totalWorlds: Int = WorldCatalog.worlds.size

  fun getLevel(id: Int, replayVariant: Int = 0): LevelDefinition {
    val raw = when (id) {
      in 1..10 -> CampaignWorld01.build(id, replayVariant)
      in 11..20 -> CampaignWorld02.build(id, replayVariant)
      in 21..30 -> CampaignWorld03.build(id, replayVariant)
      in 31..40 -> CampaignWorld04.build(id, replayVariant)
      in 41..50 -> CampaignWorld05.build(id, replayVariant)
      in 51..60 -> CampaignWorld06.build(id, replayVariant)
      in 61..70 -> CampaignWorld07.build(id, replayVariant)
      in 71..80 -> CampaignWorld08.build(id, replayVariant)
      in 81..90 -> CampaignWorld09.build(id, replayVariant)
      in 91..100 -> CampaignWorld10.build(id, replayVariant)
      else -> CampaignWorld01.build(1, replayVariant)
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
    WorldCatalog.byId(worldId).stageIds.filter { it <= totalLevels }.map { getLevel(it) }
}
