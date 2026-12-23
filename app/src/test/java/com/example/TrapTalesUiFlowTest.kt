package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.traptales.ScreenPhase
import com.example.traptales.TrapTalesEngine
import com.example.traptales.audio.ChipAudio
import com.example.traptales.save_system.SaveManager
import com.example.traptales.ui.formatTimerCompact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TrapTalesUiFlowTest {

  private lateinit var context: Context
  private lateinit var saveManager: SaveManager
  private lateinit var audio: ChipAudio
  private lateinit var engine: TrapTalesEngine

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    context.getSharedPreferences("trap_tales_save_v1", Context.MODE_PRIVATE).edit().clear().commit()
    saveManager = SaveManager(context)
    audio = ChipAudio(initiallyMuted = false)
    engine = TrapTalesEngine(saveManager = saveManager, audio = audio)
  }

  @Test
  fun fullMenuNavigationPauseResumeRestartAndSettingsFlowWorks() {
    assertEquals(ScreenPhase.MAIN_MENU, engine.phase)

    // Main Menu -> Settings -> Back to Main Menu
    engine.openSettings()
    assertEquals(ScreenPhase.SETTINGS, engine.phase)
    engine.closeSettings()
    assertEquals(ScreenPhase.MAIN_MENU, engine.phase)

    // Main Menu -> Level Select -> Back to Main Menu
    engine.openLevelSelect()
    assertEquals(ScreenPhase.LEVEL_SELECT, engine.phase)
    engine.openMainMenu()
    assertEquals(ScreenPhase.MAIN_MENU, engine.phase)

    // Play Level 1
    engine.startOrContinueLevel(1)
    assertEquals(ScreenPhase.PLAYING, engine.phase)
    assertEquals(1, engine.level.id)

    // Locked Level 2 cannot be launched directly before completing Level 1
    engine.startOrContinueLevel(2)
    assertEquals(1, engine.level.id)

    // Hold movement then Pause — input must clear cleanly so Resume is safe
    engine.setMoveRight(true)
    engine.pauseGame()
    assertEquals(ScreenPhase.PAUSED, engine.phase)
    assertFalse("Paused game clears held right input", engine.input.right)

    // Step during pause must NOT advance runTimeSec
    val pausedTime = engine.runTimeSec
    engine.step(0.05f, 22f)
    assertEquals(pausedTime, engine.runTimeSec, 0.0001f)

    // Resume advances runTimeSec
    engine.resumeGame()
    assertEquals(ScreenPhase.PLAYING, engine.phase)
    engine.step(0.05f, 22f)
    assertTrue("Resumed game advances timer", engine.runTimeSec > pausedTime)

    // Restart resets level cleanly
    engine.deathsThisRun = 3
    engine.restartLevelFull()
    assertEquals(ScreenPhase.PLAYING, engine.phase)
    assertEquals(0, engine.deathsThisRun)
  }

  @Test
  fun independentAudioHapticsAndResetProgressPersistCorrectly() {
    assertTrue(engine.snapshot().sfxEnabled)
    assertTrue(engine.snapshot().musicEnabled)
    assertTrue(engine.snapshot().hapticsEnabled)

    // Disable SFX only — Music stays ON and overall muted stays false
    engine.toggleSfx()
    assertFalse(engine.snapshot().sfxEnabled)
    assertTrue(engine.snapshot().musicEnabled)
    assertFalse(engine.snapshot().muted)

    // Disable Music too — now overall muted is true
    engine.toggleMusic()
    assertFalse(engine.snapshot().musicEnabled)
    assertTrue(engine.snapshot().muted)

    // Disable haptics and auto-respawn
    engine.toggleHaptics()
    engine.toggleAutoRespawn()
    val reloaded = saveManager.load()
    assertFalse(reloaded.sfxEnabled)
    assertFalse(reloaded.musicEnabled)
    assertFalse(reloaded.hapticsEnabled)
    assertFalse(reloaded.autoRespawn)

    // Record progress including World 10 Stage 100 then wipe via resetProgress — settings must stay intact!
    saveManager.recordLevelComplete(1, clearTimeSec = 12.4f, totalLevels = 100)
    saveManager.recordLevelComplete(100, clearTimeSec = 18.2f, totalLevels = 100)
    val savedHigh = saveManager.load()
    assertTrue("Stage 100 completion persists", savedHigh.isCompleted(100))
    assertEquals(18.2f, savedHigh.bestTime(100) ?: 0f, 0.01f)
    saveManager.recordDeath()
    engine.resetProgress()
    val afterReset = saveManager.load()
    assertEquals(0, afterReset.totalDeaths)
    assertTrue(afterReset.completedLevels.isEmpty())
    assertFalse("SFX setting survives progress reset", afterReset.sfxEnabled)
    assertFalse("Music setting survives progress reset", afterReset.musicEnabled)
    assertFalse("Haptics setting survives progress reset", afterReset.hapticsEnabled)
    assertFalse("Auto-respawn setting survives progress reset", afterReset.autoRespawn)
  }

  @Test
  fun deathFlowSupportsBothInstantAutoRespawnAndGameOverModal() {
    // 1. Auto-respawn OFF -> shows GAME_OVER screen after death animation
    engine.toggleAutoRespawn()
    assertFalse(engine.snapshot().autoRespawn)
    engine.startOrContinueLevel(1)
    engine.player.y = engine.level.deathY + 1f
    engine.step(0.05f, 22f)
    assertTrue(engine.player.dead)
    repeat(12) { engine.step(0.05f, 22f) }
    assertEquals(ScreenPhase.GAME_OVER, engine.phase)
    assertEquals(1, engine.deathsThisRun)

    // Retry from Game Over returns cleanly to PLAYING
    engine.retryFromCheckpoint()
    assertEquals(ScreenPhase.PLAYING, engine.phase)
    assertFalse(engine.player.dead)

    // 2. Auto-respawn ON -> skips modal and respawns directly in PLAYING
    engine.toggleAutoRespawn()
    assertTrue(engine.snapshot().autoRespawn)
    engine.player.y = engine.level.deathY + 1f
    engine.step(0.05f, 22f)
    assertTrue(engine.player.dead)
    repeat(12) { engine.step(0.05f, 22f) }
    assertEquals(ScreenPhase.PLAYING, engine.phase)
    assertFalse("Instant auto-respawn resets player alive", engine.player.dead)
  }

  @Test
  fun timerFormattingIsAccurate() {
    assertEquals("00:00", formatTimerCompact(0f))
    assertEquals("00:42", formatTimerCompact(42.8f))
    assertEquals("02:05", formatTimerCompact(125.1f))
  }

  @Test
  fun hudSnapshotDirtyCheckSkipsRedundantUpdatesWhileIdle() {
    engine.startOrContinueLevel(1)
    val initial = engine.snapshot()
    assertTrue("Unchanged engine matches previous HUD snapshot", engine.matchesHudSnapshot(initial))

    engine.step(0.016f, 22f)
    assertTrue("Steady gameplay frame without HUD changes matches snapshot", engine.matchesHudSnapshot(initial))

    engine.pauseGame()
    assertFalse("Phase transition invalidates previous HUD snapshot", engine.matchesHudSnapshot(initial))
  }

  @Test
  fun legacyFiftyLevelSaveMigratesCleanlyWhileKeepingSettings() {
    val prefs = context.getSharedPreferences("trap_tales_save_v1", Context.MODE_PRIVATE)
    prefs.edit().clear()
      .putStringSet("unlocked_levels", setOf("1", "25", "50"))
      .putStringSet("completed_levels", setOf("1", "25", "50"))
      .putInt("current_level", 50)
      .putInt("total_deaths", 42)
      .putFloat("time_lvl_50", 14.5f)
      .putBoolean("sfx_enabled", false)
      .putBoolean("music_enabled", true)
      .putBoolean("haptics_enabled", false)
      .putBoolean("auto_respawn", false)
      .commit()

    val migrated = saveManager.load()
    assertEquals("Current level resets to 1", 1, migrated.currentLevel)
    assertEquals("Unlocked resets to {1}", setOf(1), migrated.unlockedLevels)
    assertTrue("Completed levels cleared on migration", migrated.completedLevels.isEmpty())
    assertTrue("Best times cleared on migration", migrated.bestTimeByLevel.isEmpty())
    assertEquals("Total deaths reset on migration", 0, migrated.totalDeaths)
    assertFalse("SFX preference preserved", migrated.sfxEnabled)
    assertTrue("Music preference preserved", migrated.musicEnabled)
    assertFalse("Haptics preference preserved", migrated.hapticsEnabled)
    assertFalse("Auto-respawn preference preserved", migrated.autoRespawn)
    assertEquals(
      "Campaign version stamped to current",
      SaveManager.CURRENT_CAMPAIGN_VERSION,
      prefs.getInt("campaign_version", 0),
    )
  }

  @Test
  fun fullHundredLevelProgressionUnlocksSequentiallyToStage100() {
    var data = saveManager.load()
    assertEquals(setOf(1), data.unlockedLevels)

    for (lvl in 1..100) {
      data = saveManager.recordLevelComplete(lvl, clearTimeSec = 10f + lvl * 0.1f, totalLevels = 100)
      val expectedNext = (lvl + 1).coerceAtMost(100)
      assertTrue("Stage $lvl marked completed", data.isCompleted(lvl))
      assertTrue("Stage $expectedNext unlocked after clearing $lvl", data.isUnlocked(expectedNext))
    }
    assertEquals(100, data.completedLevels.size)
    assertEquals(100, data.currentLevel)
  }
}
