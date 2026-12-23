package com.example.traptales.save_system

import android.content.Context
import com.example.traptales.levels.LevelRegistry

class SaveManager(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun load(): SaveData {
    ensureCampaignMigration()

    val unlocked = prefs.getStringSet(KEY_UNLOCKED, setOf("1"))
      ?.mapNotNull { it.toIntOrNull() }
      ?.toSet()
      ?.ifEmpty { setOf(1) }
      ?: setOf(1)

    val completed = prefs.getStringSet(KEY_COMPLETED, emptySet())
      ?.mapNotNull { it.toIntOrNull() }
      ?.toSet()
      ?: emptySet()

    val times = mutableMapOf<Int, Float>()
    for (id in 1..MAX_LEVEL_ID) {
      val t = prefs.getFloat(keyTime(id), -1f)
      if (t > 0f) times[id] = t
    }

    val legacyMuted = prefs.getBoolean(KEY_MUTED, false)
    val sfx = if (prefs.contains(KEY_SFX_ENABLED)) prefs.getBoolean(KEY_SFX_ENABLED, true) else !legacyMuted
    val music = if (prefs.contains(KEY_MUSIC_ENABLED)) prefs.getBoolean(KEY_MUSIC_ENABLED, true) else !legacyMuted

    return SaveData(
      unlockedLevels = unlocked + 1,
      completedLevels = completed,
      currentLevel = prefs.getInt(KEY_CURRENT_LEVEL, 1).coerceIn(1, MAX_LEVEL_ID),
      bestTimeByLevel = times,
      totalDeaths = prefs.getInt(KEY_TOTAL_DEATHS, 0),
      muted = !sfx && !music,
      sfxEnabled = sfx,
      musicEnabled = music,
      hapticsEnabled = prefs.getBoolean(KEY_HAPTICS_ENABLED, true),
      autoRespawn = prefs.getBoolean(KEY_AUTO_RESPAWN, true),
    )
  }

  fun recordLevelComplete(
    levelId: Int,
    clearTimeSec: Float,
    totalLevels: Int,
  ): SaveData {
    val current = load()
    val nextLevel = (levelId + 1).coerceAtMost(totalLevels)
    val unlocked = current.unlockedLevels + levelId + nextLevel
    val completed = current.completedLevels + levelId
    val prevTime = current.bestTimeByLevel[levelId]
    val bestTime = if (prevTime == null || clearTimeSec < prevTime) clearTimeSec else prevTime

    prefs.edit()
      .putStringSet(KEY_UNLOCKED, unlocked.map { it.toString() }.toSet())
      .putStringSet(KEY_COMPLETED, completed.map { it.toString() }.toSet())
      .putInt(KEY_CURRENT_LEVEL, nextLevel)
      .putFloat(keyTime(levelId), bestTime)
      .apply()

    return load()
  }

  fun recordDeath(): SaveData {
    val deaths = prefs.getInt(KEY_TOTAL_DEATHS, 0) + 1
    prefs.edit().putInt(KEY_TOTAL_DEATHS, deaths).apply()
    return load()
  }

  fun setCurrentLevel(levelId: Int) {
    prefs.edit().putInt(KEY_CURRENT_LEVEL, levelId).apply()
  }

  fun setMuted(muted: Boolean) {
    prefs.edit()
      .putBoolean(KEY_MUTED, muted)
      .putBoolean(KEY_SFX_ENABLED, !muted)
      .putBoolean(KEY_MUSIC_ENABLED, !muted)
      .apply()
  }

  fun setSfxEnabled(enabled: Boolean): SaveData {
    val music = prefs.getBoolean(KEY_MUSIC_ENABLED, !prefs.getBoolean(KEY_MUTED, false))
    prefs.edit()
      .putBoolean(KEY_SFX_ENABLED, enabled)
      .putBoolean(KEY_MUTED, !enabled && !music)
      .apply()
    return load()
  }

  fun setMusicEnabled(enabled: Boolean): SaveData {
    val sfx = prefs.getBoolean(KEY_SFX_ENABLED, !prefs.getBoolean(KEY_MUTED, false))
    prefs.edit()
      .putBoolean(KEY_MUSIC_ENABLED, enabled)
      .putBoolean(KEY_MUTED, !sfx && !enabled)
      .apply()
    return load()
  }

  fun setHapticsEnabled(enabled: Boolean): SaveData {
    prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, enabled).apply()
    return load()
  }

  fun setAutoRespawn(enabled: Boolean): SaveData {
    prefs.edit().putBoolean(KEY_AUTO_RESPAWN, enabled).apply()
    return load()
  }

  fun resetProgress(): SaveData {
    val keepSfx = resolveSfxEnabled()
    val keepMusic = resolveMusicEnabled()
    val keepHaptics = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)
    val keepAuto = prefs.getBoolean(KEY_AUTO_RESPAWN, true)
    prefs.edit().clear()
      .putInt(KEY_CAMPAIGN_VERSION, CURRENT_CAMPAIGN_VERSION)
      .putBoolean(KEY_SFX_ENABLED, keepSfx)
      .putBoolean(KEY_MUSIC_ENABLED, keepMusic)
      .putBoolean(KEY_MUTED, !keepSfx && !keepMusic)
      .putBoolean(KEY_HAPTICS_ENABLED, keepHaptics)
      .putBoolean(KEY_AUTO_RESPAWN, keepAuto)
      .apply()
    return load()
  }

  private fun resolveSfxEnabled(): Boolean {
    val legacyMuted = prefs.getBoolean(KEY_MUTED, false)
    return if (prefs.contains(KEY_SFX_ENABLED)) prefs.getBoolean(KEY_SFX_ENABLED, true) else !legacyMuted
  }

  private fun resolveMusicEnabled(): Boolean {
    val legacyMuted = prefs.getBoolean(KEY_MUTED, false)
    return if (prefs.contains(KEY_MUSIC_ENABLED)) prefs.getBoolean(KEY_MUSIC_ENABLED, true) else !legacyMuted
  }

  /**
   * Migrates saves from the removed 50-level campaign (no campaign_version or < 2)
   * safely to the 100-level campaign by wiping obsolete stage progression/times/deaths
   * while preserving player settings (SFX, music, haptics, auto-respawn).
   */
  private fun ensureCampaignMigration() {
    val storedVersion = prefs.getInt(KEY_CAMPAIGN_VERSION, 1)
    if (storedVersion >= CURRENT_CAMPAIGN_VERSION) return

    val keepSfx = resolveSfxEnabled()
    val keepMusic = resolveMusicEnabled()
    val keepHaptics = prefs.getBoolean(KEY_HAPTICS_ENABLED, true)
    val keepAuto = prefs.getBoolean(KEY_AUTO_RESPAWN, true)

    prefs.edit().clear()
      .putInt(KEY_CAMPAIGN_VERSION, CURRENT_CAMPAIGN_VERSION)
      .putStringSet(KEY_UNLOCKED, setOf("1"))
      .putStringSet(KEY_COMPLETED, emptySet())
      .putInt(KEY_CURRENT_LEVEL, 1)
      .putInt(KEY_TOTAL_DEATHS, 0)
      .putBoolean(KEY_SFX_ENABLED, keepSfx)
      .putBoolean(KEY_MUSIC_ENABLED, keepMusic)
      .putBoolean(KEY_MUTED, !keepSfx && !keepMusic)
      .putBoolean(KEY_HAPTICS_ENABLED, keepHaptics)
      .putBoolean(KEY_AUTO_RESPAWN, keepAuto)
      .apply()
  }

  companion object {
    private const val PREFS_NAME = "trap_tales_save_v1"
    private const val KEY_CAMPAIGN_VERSION = "campaign_version"
    const val CURRENT_CAMPAIGN_VERSION = 4
    private const val KEY_UNLOCKED = "unlocked_levels"
    private const val KEY_COMPLETED = "completed_levels"
    private const val KEY_CURRENT_LEVEL = "current_level"
    private const val KEY_TOTAL_DEATHS = "total_deaths"
    private const val KEY_MUTED = "muted"
    private const val KEY_SFX_ENABLED = "sfx_enabled"
    private const val KEY_MUSIC_ENABLED = "music_enabled"
    private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
    private const val KEY_AUTO_RESPAWN = "auto_respawn"
    private val MAX_LEVEL_ID get() = LevelRegistry.totalLevels

    private fun keyTime(id: Int) = "time_lvl_$id"
  }
}
