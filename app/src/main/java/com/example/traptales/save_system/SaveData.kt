package com.example.traptales.save_system

data class SaveData(
  val unlockedLevels: Set<Int> = setOf(1),
  val completedLevels: Set<Int> = emptySet(),
  val currentLevel: Int = 1,
  val bestTimeByLevel: Map<Int, Float> = emptyMap(),
  val totalDeaths: Int = 0,
  val muted: Boolean = false,
  val sfxEnabled: Boolean = true,
  val musicEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val autoRespawn: Boolean = true,
) {
  val isAudioMuted: Boolean
    get() = muted || (!sfxEnabled && !musicEnabled)

  fun isUnlocked(levelId: Int): Boolean = unlockedLevels.contains(levelId)
  fun isCompleted(levelId: Int): Boolean = completedLevels.contains(levelId)
  fun bestTime(levelId: Int): Float? = bestTimeByLevel[levelId]
}
