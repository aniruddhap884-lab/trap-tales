package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.traptales.TrapTalesEngine
import com.example.traptales.audio.ChipAudio
import com.example.traptales.save_system.SaveManager
import com.example.traptales.ui.GameCanvas
import com.example.traptales.ui.TrapTalesApp
import com.example.ui.theme.TrapTalesTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w892dp-h412dp-land")
class TrapTalesComposeSmokeTest {

  @get:Rule
  val composeRule = createComposeRule()

  private lateinit var context: Context

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    context.getSharedPreferences("trap_tales_save_v1", Context.MODE_PRIVATE).edit().clear().commit()
  }

  @Test
  fun mainMenuAndLevelSelectComposeCleanly() {
    composeRule.mainClock.autoAdvance = false
    composeRule.setContent {
      TrapTalesTheme {
        TrapTalesApp()
      }
    }
    repeat(10) { composeRule.mainClock.advanceTimeBy(16) }

    composeRule.onNodeWithTag("play_button").assertIsDisplayed()
    composeRule.onNodeWithTag("levels_button").assertIsDisplayed().performClick()
    repeat(30) { composeRule.mainClock.advanceTimeBy(16) }

    composeRule.onNodeWithTag("world_tab_1").assertIsDisplayed()
    composeRule.onNodeWithTag("level_card_1").assertIsDisplayed().performClick()
    repeat(30) { composeRule.mainClock.advanceTimeBy(16) }

    composeRule.onNodeWithTag("pause_button").assertIsDisplayed()
  }

  @Test
  fun gameCanvasRendersRepresentativePureTrollStagesWithoutError() {
    val saveManager = SaveManager(context)
    for (lvl in 1..100) {
      saveManager.recordLevelComplete(lvl, clearTimeSec = 10f, totalLevels = 100)
    }
    val engine = TrapTalesEngine(saveManager = saveManager, audio = ChipAudio(initiallyMuted = true))

    val sampledLevels = listOf(1, 25, 50, 75, 100)
    var activeIndex = androidx.compose.runtime.mutableIntStateOf(0)

    composeRule.setContent {
      TrapTalesTheme {
        val currentLevel = sampledLevels[activeIndex.intValue]
        engine.startOrContinueLevel(currentLevel)
        engine.step(0.016f, 22f)
        val tick by remember { mutableLongStateOf(1L) }
        Box(modifier = Modifier.size(412.dp, 892.dp)) {
          GameCanvas(
            engine = engine,
            frameTickProvider = { tick },
            onVisibleTilesChanged = {},
          )
        }
      }
    }
    composeRule.waitForIdle()
    for (idx in 1 until sampledLevels.size) {
      activeIndex.intValue = idx
      composeRule.waitForIdle()
    }
  }
}
