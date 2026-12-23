package com.example.traptales.levels

import androidx.compose.ui.graphics.Color
import com.example.traptales.assets.Biome

/**
 * 10 visually cohesive, flat-minimalist worlds × 10 stages each = 100 unique playable levels:
 * - W1  (1–10):  Wrong Decisions
 * - W2  (11–20): Environmental Deception
 * - W3  (21–30): Decision Maze
 * - W4  (31–40): Time and Motion
 * - W5  (41–50): Psychological Traps
 * - W6  (51–60): Multi-Stage Traps
 * - W7  (61–70): Complex Routes
 * - W8  (71–80): Extreme Difficulty
 * - W9  (81–90): Special Challenges
 * - W10 (91–100): Impossible Challenge
 */
data class WorldInfo(
  val id: Int,
  val name: String,
  val shortName: String,
  val tagline: String,
  val biome: Biome,
  val stageIds: List<Int>,
  val palette: LevelPalette,
)

object WorldCatalog {
  val worlds: List<WorldInfo> = listOf(
    WorldInfo(
      id = 1,
      name = "WRONG DECISIONS",
      shortName = "W1",
      tagline = "WRONG DECISIONS · 1–10",
      biome = Biome.MEADOW,
      stageIds = (1..10).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFF3C68F),
        skyBottom = Color(0xFFEBAC72),
        hillFar = Color(0xFFD9985E),
        hillNear = Color(0xFFC9874E),
        cloudTint = Color(0xFFFFE6C7),
        isChamber = true,
        blockFill = Color(0xFF3E2326),
        blockRim = Color(0xFF5D373B),
        hazardColor = Color(0xFFCF2E43),
        accentColor = Color(0xFFFFD43B),
      ),
    ),
    WorldInfo(
      id = 2,
      name = "ENV DECEPTION",
      shortName = "W2",
      tagline = "ENVIRONMENTAL DECEPTION · 11–20",
      biome = Biome.RUINS,
      stageIds = (11..20).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFEDA898),
        skyBottom = Color(0xFFE08C7B),
        hillFar = Color(0xFFCC7867),
        hillNear = Color(0xFFB86555),
        cloudTint = Color(0xFFFFDDD4),
        isChamber = true,
        blockFill = Color(0xFF361E2C),
        blockRim = Color(0xFF543046),
        hazardColor = Color(0xFFD6294F),
        accentColor = Color(0xFFFFDC66),
      ),
    ),
    WorldInfo(
      id = 3,
      name = "DECISION MAZE",
      shortName = "W3",
      tagline = "DECISION MAZE · 21–30",
      biome = Biome.RUINS,
      stageIds = (21..30).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFB2E2D6),
        skyBottom = Color(0xFF93CFC1),
        hillFar = Color(0xFF7CBAB0),
        hillNear = Color(0xFF68A69C),
        cloudTint = Color(0xFFE4FAF5),
        isChamber = true,
        blockFill = Color(0xFF1A363A),
        blockRim = Color(0xFF2B5258),
        hazardColor = Color(0xFFE03E45),
        accentColor = Color(0xFFFFCE47),
      ),
    ),
    WorldInfo(
      id = 4,
      name = "TIME & MOTION",
      shortName = "W4",
      tagline = "TIME AND MOTION · 31–40",
      biome = Biome.CITADEL,
      stageIds = (31..40).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFBBC9E3),
        skyBottom = Color(0xFF9EB0D1),
        hillFar = Color(0xFF889CBF),
        hillNear = Color(0xFF7388AD),
        cloudTint = Color(0xFFE6EEFC),
        isChamber = true,
        blockFill = Color(0xFF1D243C),
        blockRim = Color(0xFF323C61),
        hazardColor = Color(0xFFE63956),
        accentColor = Color(0xFFFFD84D),
      ),
    ),
    WorldInfo(
      id = 5,
      name = "PSYCH TRAPS",
      shortName = "W5",
      tagline = "PSYCHOLOGICAL TRAPS · 41–50",
      biome = Biome.MEADOW,
      stageIds = (41..50).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFCDE0B4),
        skyBottom = Color(0xFFB3CC95),
        hillFar = Color(0xFF9AB47C),
        hillNear = Color(0xFF839D66),
        cloudTint = Color(0xFFF0F8E4),
        isChamber = true,
        blockFill = Color(0xFF222D21),
        blockRim = Color(0xFF394A37),
        hazardColor = Color(0xFFD9304F),
        accentColor = Color(0xFFFFD84D),
      ),
    ),
    WorldInfo(
      id = 6,
      name = "MULTI-STAGE",
      shortName = "W6",
      tagline = "MULTI-STAGE TRAPS · 51–60",
      biome = Biome.MEADOW,
      stageIds = (51..60).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFECD892),
        skyBottom = Color(0xFFDEC371),
        hillFar = Color(0xFFCBB05D),
        hillNear = Color(0xFFB89B49),
        cloudTint = Color(0xFFFFF3C7),
        isChamber = true,
        blockFill = Color(0xFF282026),
        blockRim = Color(0xFF443742),
        hazardColor = Color(0xFFD62246),
        accentColor = Color(0xFF56E0F5),
      ),
    ),
    WorldInfo(
      id = 7,
      name = "COMPLEX ROUTES",
      shortName = "W7",
      tagline = "COMPLEX ROUTES · 61–70",
      biome = Biome.RUINS,
      stageIds = (61..70).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFD6BFD0),
        skyBottom = Color(0xFFC1A3BA),
        hillFar = Color(0xFFA88AA2),
        hillNear = Color(0xFF93758D),
        cloudTint = Color(0xFFF3E7F0),
        isChamber = true,
        blockFill = Color(0xFF2D1D2F),
        blockRim = Color(0xFF4B314E),
        hazardColor = Color(0xFFD92659),
        accentColor = Color(0xFFFFD43B),
      ),
    ),
    WorldInfo(
      id = 8,
      name = "EXTREME",
      shortName = "W8",
      tagline = "EXTREME DIFFICULTY · 71–80",
      biome = Biome.CITADEL,
      stageIds = (71..80).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFAECBD8),
        skyBottom = Color(0xFF8EB0C2),
        hillFar = Color(0xFF7496A8),
        hillNear = Color(0xFF5F8092),
        cloudTint = Color(0xFFE3F2F8),
        isChamber = true,
        blockFill = Color(0xFF16252F),
        blockRim = Color(0xFF294050),
        hazardColor = Color(0xFFE02B52),
        accentColor = Color(0xFFFFD84D),
      ),
    ),
    WorldInfo(
      id = 9,
      name = "SPECIAL",
      shortName = "W9",
      tagline = "SPECIAL CHALLENGES · 81–90",
      biome = Biome.RUINS,
      stageIds = (81..90).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFE3BFA2),
        skyBottom = Color(0xFFD2A37F),
        hillFar = Color(0xFFBC8A66),
        hillNear = Color(0xFFA67452),
        cloudTint = Color(0xFFFFEAD8),
        isChamber = true,
        blockFill = Color(0xFF211722),
        blockRim = Color(0xFF3E2D40),
        hazardColor = Color(0xFFE02446),
        accentColor = Color(0xFF4CDDF7),
      ),
    ),
    WorldInfo(
      id = 10,
      name = "IMPOSSIBLE",
      shortName = "W10",
      tagline = "IMPOSSIBLE CHALLENGE · 91–100",
      biome = Biome.CITADEL,
      stageIds = (91..100).toList(),
      palette = LevelPalette(
        skyTop = Color(0xFFD8B7A6),
        skyBottom = Color(0xFFB98E7C),
        hillFar = Color(0xFF9C7263),
        hillNear = Color(0xFF7D574C),
        cloudTint = Color(0xFFF6E2D7),
        isChamber = true,
        blockFill = Color(0xFF19131C),
        blockRim = Color(0xFF35283C),
        hazardColor = Color(0xFFFF2E55),
        accentColor = Color(0xFFFFD43B),
      ),
    ),
  )

  fun byId(worldId: Int): WorldInfo = worlds.firstOrNull { it.id == worldId } ?: worlds.first()

  fun worldForStage(stageId: Int): WorldInfo = worlds.firstOrNull { stageId in it.stageIds } ?: worlds.first()
}
