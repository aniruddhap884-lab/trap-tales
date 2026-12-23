package com.example.traptales.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.traptales.ScreenPhase
import com.example.traptales.TrapTalesEngine
import com.example.traptales.audio.ChipAudio
import com.example.traptales.save_system.SaveManager

@Composable
fun TrapTalesApp() {
  val context = LocalContext.current
  val haptics = LocalHapticFeedback.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val focusRequester = remember { FocusRequester() }

  val saveManager = remember { SaveManager(context.applicationContext) }
  val audio = remember { ChipAudio() }
  val engine = remember {
    TrapTalesEngine(
      saveManager = saveManager,
      audio = audio,
      onHaptic = { strong ->
        haptics.performHapticFeedback(
          if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
        )
      },
    )
  }

  val frameTick = remember { mutableLongStateOf(0L) }
  var hud by remember { mutableStateOf(engine.snapshot()) }
  var visibleTiles by remember { mutableFloatStateOf(22f) }
  var debugFps by remember { mutableIntStateOf(60) }

  LaunchedEffect(Unit) {
    focusRequester.requestFocus()
  }

  DisposableEffect(Unit) {
    onDispose { audio.release() }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_PAUSE -> {
          if (engine.phase == ScreenPhase.PLAYING) {
            engine.pauseGame()
            hud = engine.snapshot()
          } else {
            audio.pauseMusic()
          }
        }
        Lifecycle.Event.ON_RESUME -> {
          if (engine.phase == ScreenPhase.PLAYING) {
            audio.startMusic()
          }
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  BackHandler(enabled = hud.phase != ScreenPhase.MAIN_MENU) {
    engine.playUiClick()
    when (hud.phase) {
      ScreenPhase.PLAYING -> engine.pauseGame()
      ScreenPhase.PAUSED -> engine.resumeGame()
      ScreenPhase.LEVEL_SELECT -> engine.openMainMenu()
      ScreenPhase.SETTINGS -> engine.closeSettings()
      ScreenPhase.GAME_OVER -> engine.retryFromCheckpoint()
      ScreenPhase.LEVEL_COMPLETE -> engine.openLevelSelect()
      ScreenPhase.MAIN_MENU -> Unit
    }
    hud = engine.snapshot()
  }

  LaunchedEffect(Unit) {
    var lastNanos = 0L
    var fpsAccumNanos = 0L
    var fpsFrames = 0
    while (true) {
      withFrameNanos { nowNanos ->
        if (lastNanos != 0L) {
          val deltaNanos = nowNanos - lastNanos
          val dt = deltaNanos / 1_000_000_000f
          engine.step(dt, visibleTiles)
          frameTick.longValue = frameTick.longValue + 1L
          if (!engine.matchesHudSnapshot(hud)) {
            hud = engine.snapshot()
          }
          if (BuildConfig.DEBUG) {
            fpsAccumNanos += deltaNanos
            fpsFrames++
            if (fpsAccumNanos >= 500_000_000L) {
              debugFps = ((fpsFrames * 1_000_000_000L) / fpsAccumNanos).toInt()
              fpsAccumNanos = 0L
              fpsFrames = 0
            }
          }
        }
        lastNanos = nowNanos
      }
    }
  }

  val isMenuBackdrop = hud.phase == ScreenPhase.MAIN_MENU ||
    hud.phase == ScreenPhase.LEVEL_SELECT ||
    hud.phase == ScreenPhase.SETTINGS

  Box(
    modifier = Modifier
      .fillMaxSize()
      .focusRequester(focusRequester)
      .focusable()
      .onKeyEvent { event ->
        val down = event.type == KeyEventType.KeyDown
        val up = event.type == KeyEventType.KeyUp
        if (!down && !up) return@onKeyEvent false
        when (event.key) {
          Key.DirectionLeft, Key.A -> {
            if (hud.phase == ScreenPhase.PLAYING) {
              engine.setMoveLeft(down)
              true
            } else false
          }
          Key.DirectionRight, Key.D -> {
            if (hud.phase == ScreenPhase.PLAYING) {
              engine.setMoveRight(down)
              true
            } else false
          }
          Key.Spacebar, Key.W, Key.DirectionUp -> {
            if (hud.phase == ScreenPhase.PLAYING) {
              engine.setJump(down)
              true
            } else false
          }
          Key.R -> {
            if (down && (hud.phase == ScreenPhase.PLAYING || hud.phase == ScreenPhase.GAME_OVER)) {
              engine.retryFromCheckpoint()
              hud = engine.snapshot()
              true
            } else false
          }
          Key.Escape, Key.P -> {
            if (down) {
              when (hud.phase) {
                ScreenPhase.PLAYING -> engine.pauseGame()
                ScreenPhase.PAUSED -> engine.resumeGame()
                ScreenPhase.SETTINGS -> engine.closeSettings()
                else -> return@onKeyEvent false
              }
              hud = engine.snapshot()
              true
            } else false
          }
          else -> false
        }
      },
  ) {
    // Background Layer: Living animated pixel diorama on menu screens, crisp live chamber in game!
    if (isMenuBackdrop) {
      MenuBackgroundCanvas(
        elapsedTimeProvider = {
          @Suppress("UNUSED_EXPRESSION")
          frameTick.longValue
          engine.elapsedTime
        },
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      GameCanvas(
        engine = engine,
        frameTickProvider = { frameTick.longValue },
        onVisibleTilesChanged = { visibleTiles = it },
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Active UI Screen with smooth transitions
    AnimatedContent(
      targetState = hud.phase,
      transitionSpec = {
        fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(110))
      },
      label = "screen_phase",
    ) { phase ->
      when (phase) {
        ScreenPhase.MAIN_MENU -> MainMenuScreen(
          saveData = hud.saveData,
          sfxEnabled = hud.sfxEnabled,
          musicEnabled = hud.musicEnabled,
          onPlay = {
            engine.playUiClick()
            engine.startOrContinueLevel()
            hud = engine.snapshot()
          },
          onOpenLevels = {
            engine.playUiClick()
            engine.openLevelSelect()
            hud = engine.snapshot()
          },
          onOpenSettings = {
            engine.playUiClick()
            engine.openSettings()
            hud = engine.snapshot()
          },
          onToggleSfx = {
            engine.toggleSfx()
            hud = engine.snapshot()
          },
          onToggleMusic = {
            engine.toggleMusic()
            hud = engine.snapshot()
          },
        )

        ScreenPhase.LEVEL_SELECT -> LevelSelectScreen(
          saveData = hud.saveData,
          onSelectLevel = { levelId ->
            engine.playUiClick()
            engine.startOrContinueLevel(levelId)
            hud = engine.snapshot()
          },
          onBack = {
            engine.playUiClick()
            engine.openMainMenu()
            hud = engine.snapshot()
          },
        )

        ScreenPhase.SETTINGS -> SettingsScreen(
          hud = hud,
          onToggleSfx = {
            engine.toggleSfx()
            hud = engine.snapshot()
          },
          onToggleMusic = {
            engine.toggleMusic()
            hud = engine.snapshot()
          },
          onToggleHaptics = {
            engine.toggleHaptics()
            hud = engine.snapshot()
          },
          onToggleAutoRespawn = {
            engine.playUiClick()
            engine.toggleAutoRespawn()
            hud = engine.snapshot()
          },
          onResetProgress = {
            engine.playUiClick()
            engine.resetProgress()
            hud = engine.snapshot()
          },
          onClose = {
            engine.playUiClick()
            engine.closeSettings()
            hud = engine.snapshot()
          },
        )

        ScreenPhase.PLAYING -> Box(modifier = Modifier.fillMaxSize()) {
          PlayingHudOverlay(
            hud = hud,
            onPause = {
              engine.playUiClick()
              engine.pauseGame()
              hud = engine.snapshot()
            },
          )
          TouchControls(
            onLeftChanged = { engine.setMoveLeft(it) },
            onRightChanged = { engine.setMoveRight(it) },
            onJumpChanged = { engine.setJump(it) },
          )
        }

        ScreenPhase.PAUSED -> PauseMenuOverlay(
          hud = hud,
          onResume = {
            engine.playUiClick()
            engine.resumeGame()
            hud = engine.snapshot()
          },
          onRestart = {
            engine.playUiClick()
            engine.restartLevelFull()
            hud = engine.snapshot()
          },
          onLevels = {
            engine.playUiClick()
            engine.openLevelSelect()
            hud = engine.snapshot()
          },
          onToggleSfx = {
            engine.toggleSfx()
            hud = engine.snapshot()
          },
          onToggleMusic = {
            engine.toggleMusic()
            hud = engine.snapshot()
          },
          onHome = {
            engine.playUiClick()
            engine.openMainMenu()
            hud = engine.snapshot()
          },
        )

        ScreenPhase.GAME_OVER -> GameOverOverlay(
          hud = hud,
          elapsedTime = engine.elapsedTime,
          onRetry = {
            engine.playUiClick()
            engine.retryFromCheckpoint()
            hud = engine.snapshot()
          },
          onRestart = {
            engine.playUiClick()
            engine.restartLevelFull()
            hud = engine.snapshot()
          },
          onHome = {
            engine.playUiClick()
            engine.openMainMenu()
            hud = engine.snapshot()
          },
        )

        ScreenPhase.LEVEL_COMPLETE -> LevelCompleteOverlay(
          hud = hud,
          elapsedTime = engine.elapsedTime,
          onNextLevel = {
            engine.playUiClick()
            engine.nextLevel()
            hud = engine.snapshot()
          },
          onReplay = {
            engine.playUiClick()
            engine.restartLevelFull()
            hud = engine.snapshot()
          },
          onHome = {
            engine.playUiClick()
            engine.openMainMenu()
            hud = engine.snapshot()
          },
        )
      }
    }

    // Development-only FPS diagnostic (completely omitted in release APK!)
    if (BuildConfig.DEBUG) {
      Text(
        text = "FPS $debugFps",
        color = Color(0xAA00FF88),
        fontSize = 10.sp,
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = 4.dp),
      )
    }
  }
}
