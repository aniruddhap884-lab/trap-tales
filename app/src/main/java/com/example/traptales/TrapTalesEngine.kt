package com.example.traptales

import androidx.compose.ui.graphics.Color
import com.example.traptales.audio.ChipAudio
import com.example.traptales.audio.SfxType
import com.example.traptales.levels.LevelDefinition
import com.example.traptales.levels.LevelRegistry
import com.example.traptales.player.InputState
import com.example.traptales.player.PlayerController
import com.example.traptales.player.PlayerState
import com.example.traptales.player.SolidRect
import com.example.traptales.save_system.SaveData
import com.example.traptales.save_system.SaveManager
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.FallingState
import com.example.traptales.traps.ParticleFx
import com.example.traptales.traps.PopupText
import com.example.traptales.traps.TrapSystem
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class ScreenPhase {
  MAIN_MENU,
  LEVEL_SELECT,
  SETTINGS,
  PLAYING,
  PAUSED,
  GAME_OVER,
  LEVEL_COMPLETE,
}

data class GameUiSnapshot(
  val phase: ScreenPhase = ScreenPhase.MAIN_MENU,
  val levelId: Int = 1,
  val worldId: Int = 1,
  val worldName: String = "LEARNING",
  val levelTitle: String = "",
  val levelSubtitle: String = "",
  val deathsThisRun: Int = 0,
  val runTimeSec: Float = 0f,
  val lastDeathQuip: String = "OOPS! TRY AGAIN!",
  val deathBannerAlpha: Float = 0f,
  val hasCheckpoint: Boolean = false,
  val activeTwist: EnvTwist = EnvTwist.NONE,
  val saveData: SaveData = SaveData(),
  val muted: Boolean = false,
  val sfxEnabled: Boolean = true,
  val musicEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val autoRespawn: Boolean = true,
  val isNewBestTime: Boolean = false,
  val isFinalLevel: Boolean = false,
)

/**
 * Core game engine orchestrating player controller, reusable troll traps,
 * environmental twists, replay variations, camera tracking + shake, particles,
 * popups, chiptune audio, and offline save persistence.
 */
class TrapTalesEngine(
  private val saveManager: SaveManager,
  private val audio: ChipAudio,
  private val onHaptic: (Boolean) -> Unit = {},
) {
  private val playerController = PlayerController()
  private val trapSystem = TrapSystem()
  private val rng = Random(System.currentTimeMillis())

  private val trollQuips = listOf(
    "TRUST ISSUES +1",
    "THE FLOOR LIED!",
    "CLASSIC TRAP!",
    "OH, SO CLOSE!",
    "HEH. GOTCHA!",
    "DIDN'T SEE THAT?",
    "WATCH YOUR STEP!",
  )

  var phase: ScreenPhase = ScreenPhase.MAIN_MENU
    private set

  var saveData: SaveData = saveManager.load()
    private set

  var level: LevelDefinition = LevelRegistry.getLevel(1)
    private set

  val player = PlayerState()
  var input = InputState()
  private var jumpQueuedThisFrame = false

  // Camera state (in tile units)
  var cameraX: Float = 0f
  var cameraShake: Float = 0f
  var shakeOffsetX: Float = 0f
  var shakeOffsetY: Float = 0f

  // Run telemetry & replay surprise counter
  var deathsThisRun: Int = 0
  var runTimeSec: Float = 0f
  var lastDeathQuip: String = trollQuips.first()
  private var deathBannerTimer: Float = 0f
  var isNewBestTime: Boolean = false
  private var phaseBeforeSettings: ScreenPhase = ScreenPhase.MAIN_MENU
  var elapsedTime: Float = 0f
  var menuScrollX: Float = 0f
  private val levelAttempts = mutableMapOf<Int, Int>()

  // Active environmental twist state
  var activeTwist: EnvTwist = EnvTwist.NONE
    private set
  private var baitTwist: EnvTwist = EnvTwist.NONE
  private var baitTwistTimer: Float = 0f
  private var prevFrameJumped: Boolean = false
  private var prevFrameLanded: Boolean = false
  private var playerStillSec: Float = 0f

  // Dynamic FX
  val particles = mutableListOf<ParticleFx>()
  val popups = mutableListOf<PopupText>()

  /** Pre-merged horizontal span for fast single-draw-call rendering of solid tiles. */
  data class VisualTileSpan(
    val xStart: Float,
    val y: Float,
    val width: Float,
    val isTop: Boolean,
  )

  // Prebuilt static solid list, merged visual spans, & reusable dynamic solid pool (zero per-frame alloc)
  private var staticSolids: List<SolidRect> = emptyList()
  var visualSolidSpans: List<VisualTileSpan> = emptyList()
    private set
  private val dynamicSolidPool = ArrayList<SolidRect>(32)
  private var dynamicSolidCount = 0
  private val frameSolids = ArrayList<SolidRect>(64)
  private val hiddenSpikeCoords = mutableSetOf<Pair<Int, Int>>()

  private fun acquireDynamicSolid(l: Float, t: Float, r: Float, b: Float, id: Int? = null): SolidRect {
    val rect = if (dynamicSolidCount < dynamicSolidPool.size) {
      dynamicSolidPool[dynamicSolidCount].also { it.set(l, t, r, b, id) }
    } else {
      SolidRect(l, t, r, b, id).also { dynamicSolidPool.add(it) }
    }
    dynamicSolidCount++
    return rect
  }

  private fun mergeHorizontalSolids(tiles: List<com.example.traptales.levels.TileCoord>): List<SolidRect> {
    if (tiles.isEmpty()) return emptyList()
    val byRow = tiles.groupBy { it.y }
    val merged = ArrayList<SolidRect>(24)
    for ((y, rowTiles) in byRow) {
      val xs = rowTiles.map { it.x }.distinct().sorted()
      var start = xs[0]
      var prev = xs[0]
      for (i in 1 until xs.size) {
        if (xs[i] == prev + 1) {
          prev = xs[i]
        } else {
          merged.add(SolidRect(start.toFloat(), y.toFloat(), (prev + 1).toFloat(), (y + 1).toFloat()))
          start = xs[i]
          prev = xs[i]
        }
      }
      merged.add(SolidRect(start.toFloat(), y.toFloat(), (prev + 1).toFloat(), (y + 1).toFloat()))
    }
    return merged
  }

  private fun mergeVisualSpans(tiles: List<com.example.traptales.levels.TileCoord>): List<VisualTileSpan> {
    if (tiles.isEmpty()) return emptyList()
    val byRowTop = tiles.groupBy { it.y to it.isTop }
    val spans = ArrayList<VisualTileSpan>(24)
    for ((key, rowTiles) in byRowTop) {
      val (y, isTop) = key
      val xs = rowTiles.map { it.x }.distinct().sorted()
      var start = xs[0]
      var prev = xs[0]
      for (i in 1 until xs.size) {
        if (xs[i] == prev + 1) {
          prev = xs[i]
        } else {
          spans.add(VisualTileSpan(start.toFloat(), y.toFloat(), (prev - start + 1).toFloat(), isTop))
          start = xs[i]
          prev = xs[i]
        }
      }
      spans.add(VisualTileSpan(start.toFloat(), y.toFloat(), (prev - start + 1).toFloat(), isTop))
    }
    return spans
  }

  init {
    audio.setSfxEnabled(saveData.sfxEnabled)
    audio.setMusicEnabled(saveData.musicEnabled)
    loadLevelInternal(saveData.currentLevel.coerceIn(1, LevelRegistry.totalLevels), keepCheckpoint = false)
  }

  fun startOrContinueLevel(levelId: Int = saveData.currentLevel) {
    val safeId = levelId.coerceIn(1, LevelRegistry.totalLevels)
    if (!saveData.isUnlocked(safeId)) return
    saveManager.setCurrentLevel(safeId)
    saveData = saveManager.load()
    loadLevelInternal(safeId, keepCheckpoint = false)
    phase = ScreenPhase.PLAYING
    audio.startMusic()
  }

  fun restartLevelFull() {
    loadLevelInternal(level.id, keepCheckpoint = false)
    phase = ScreenPhase.PLAYING
  }

  fun retryFromCheckpoint() {
    val cp = level.checkpoints.firstOrNull { it.activated }
    val rx = player.respawnX
    val ry = player.respawnY
    val checkpointsCopy = level.checkpoints.map { it.activated }
    val switchesCopy = level.switches.map { it.pressed }
    val gatesOpenCopy = level.gates.map { it.open }
    val doorUnlocked = level.door.unlocked

    val variant = nextVariant(level.id)
    level = LevelRegistry.getLevel(level.id, replayVariant = variant)
    rebuildCaches()

    if (cp != null) {
      level.checkpoints.forEachIndexed { idx, f -> if (idx < checkpointsCopy.size) f.activated = checkpointsCopy[idx] }
      level.switches.forEachIndexed { idx, sw ->
        if (idx < switchesCopy.size) {
          sw.pressed = switchesCopy[idx]
          if (sw.pressed) sw.revealed = true
        }
      }
      level.gates.forEachIndexed { idx, g ->
        if (idx < gatesOpenCopy.size) {
          g.open = gatesOpenCopy[idx]
          if (g.open) g.openProgress = 1f
        }
      }
      level.door.unlocked = doorUnlocked
      if (level.switches.any { it.pressed && it.revealsHiddenDoor }) {
        level.door.hiddenUntilDecoyId = null
      }
      player.resetTo(rx, ry)
    } else {
      player.resetTo(level.spawnX, level.spawnY)
    }

    prevFrameJumped = false
    prevFrameLanded = false
    playerStillSec = 0f
    clearTwists()
    particles.clear()
    popups.clear()
    cameraX = if (level.palette.isChamber) 0f else (player.centerX - 6f).coerceAtLeast(0f)
    phase = ScreenPhase.PLAYING
  }

  private fun nextVariant(levelId: Int): Int {
    val count = (levelAttempts[levelId] ?: 0)
    levelAttempts[levelId] = count + 1
    return count % 3
  }

  private fun clearTwists() {
    baitTwist = EnvTwist.NONE
    baitTwistTimer = 0f
    activeTwist = EnvTwist.NONE
  }

  private fun loadLevelInternal(levelId: Int, keepCheckpoint: Boolean) {
    val variant = nextVariant(levelId)
    level = LevelRegistry.getLevel(levelId, replayVariant = variant)
    rebuildCaches()
    if (!keepCheckpoint) {
      deathsThisRun = 0
      runTimeSec = 0f
      isNewBestTime = false
    }
    clearTwists()
    player.resetTo(level.spawnX, level.spawnY)
    prevFrameJumped = false
    prevFrameLanded = false
    playerStillSec = 0f
    particles.clear()
    popups.clear()
    cameraX = 0f
    cameraShake = 0f
    jumpQueuedThisFrame = false
  }

  private fun rebuildCaches() {
    staticSolids = mergeHorizontalSolids(level.tiles)
    visualSolidSpans = mergeVisualSpans(level.tiles)
    hiddenSpikeCoords.clear()
    for (hs in level.hiddenSpikes) {
      hiddenSpikeCoords.add(hs.x.toInt() to hs.y.toInt())
    }
  }

  fun isHiddenSpikeTile(x: Int, y: Int): Boolean = hiddenSpikeCoords.contains(x to y)

  fun openLevelSelect() {
    input = InputState()
    jumpQueuedThisFrame = false
    phase = ScreenPhase.LEVEL_SELECT
    audio.pauseMusic()
  }

  fun openSettings() {
    if (phase != ScreenPhase.SETTINGS) {
      phaseBeforeSettings = phase
      phase = ScreenPhase.SETTINGS
    }
  }

  fun closeSettings() {
    phase = phaseBeforeSettings
  }

  fun openMainMenu() {
    input = InputState()
    jumpQueuedThisFrame = false
    phase = ScreenPhase.MAIN_MENU
    loadLevelInternal(1, keepCheckpoint = false)
    audio.pauseMusic()
  }

  fun pauseGame() {
    if (phase == ScreenPhase.PLAYING) {
      input = InputState()
      jumpQueuedThisFrame = false
      phase = ScreenPhase.PAUSED
      audio.pauseMusic()
    }
  }

  fun resumeGame() {
    if (phase == ScreenPhase.PAUSED) {
      phase = ScreenPhase.PLAYING
      audio.startMusic()
    }
  }

  fun nextLevel() {
    val nextId = level.id + 1
    if (nextId <= LevelRegistry.totalLevels) {
      startOrContinueLevel(nextId)
    } else {
      openLevelSelect()
    }
  }

  fun playUiClick() {
    audio.play(SfxType.UI_CLICK)
  }

  fun toggleMute(): Boolean {
    val muted = audio.toggleMute()
    saveManager.setMuted(muted)
    saveData = saveManager.load()
    return muted
  }

  fun toggleSfx(): Boolean {
    val next = !saveData.sfxEnabled
    audio.setSfxEnabled(next)
    saveData = saveManager.setSfxEnabled(next)
    if (next) audio.play(SfxType.UI_CLICK)
    return next
  }

  fun toggleMusic(): Boolean {
    val next = !saveData.musicEnabled
    audio.setMusicEnabled(next)
    saveData = saveManager.setMusicEnabled(next)
    if (next && phase == ScreenPhase.PLAYING) audio.startMusic()
    return next
  }

  fun toggleHaptics(): Boolean {
    val next = !saveData.hapticsEnabled
    saveData = saveManager.setHapticsEnabled(next)
    if (next) triggerHaptic(false)
    return next
  }

  fun toggleAutoRespawn(): Boolean {
    val next = !saveData.autoRespawn
    saveData = saveManager.setAutoRespawn(next)
    return next
  }

  fun resetProgress() {
    saveData = saveManager.resetProgress()
    loadLevelInternal(1, keepCheckpoint = false)
  }

  private fun triggerHaptic(strong: Boolean) {
    if (saveData.hapticsEnabled) onHaptic(strong)
  }

  fun setMoveLeft(pressed: Boolean) {
    input = input.copy(left = pressed)
  }

  fun setMoveRight(pressed: Boolean) {
    input = input.copy(right = pressed)
  }

  fun setJump(pressed: Boolean) {
    if (pressed && !input.jumpHeld) {
      jumpQueuedThisFrame = true
    }
    input = input.copy(jumpHeld = pressed)
  }

  fun step(rawDt: Float, visibleWidthTiles: Float) {
    val dt = rawDt.coerceIn(0f, 0.05f)
    elapsedTime += dt

    if (phase == ScreenPhase.MAIN_MENU || phase == ScreenPhase.LEVEL_SELECT || phase == ScreenPhase.SETTINGS) {
      menuScrollX = 0f
      updateFx(dt)
      return
    }

    if (phase == ScreenPhase.PAUSED || phase == ScreenPhase.GAME_OVER || phase == ScreenPhase.LEVEL_COMPLETE) {
      updateFx(dt)
      updateShake(dt)
      return
    }

    runTimeSec += dt
    if (deathBannerTimer > 0f) deathBannerTimer = max(0f, deathBannerTimer - dt)

    // Decay timed bait twist
    if (baitTwistTimer > 0f) {
      baitTwistTimer = max(0f, baitTwistTimer - dt)
      if (baitTwistTimer <= 0f) baitTwist = EnvTwist.NONE
    }

    // Reuse preallocated solid collider list & pooled dynamic rects (zero per-frame alloc)
    frameSolids.clear()
    dynamicSolidCount = 0
    frameSolids.addAll(staticSolids)
    for (dp in level.disappearing) {
      if (dp.solid) {
        frameSolids.add(acquireDynamicSolid(dp.x, dp.y, dp.x + dp.width, dp.y + 1f))
      }
    }
    for (fp in level.fakeSafe) {
      if (fp.solid) {
        frameSolids.add(acquireDynamicSolid(fp.x, fp.y, fp.x + fp.width, fp.y + 1f))
      }
    }
    for (jt in level.jumpToggle) {
      if (jt.solid) {
        frameSolids.add(acquireDynamicSolid(jt.x, jt.y, jt.x + jt.width, jt.y + 0.62f, jt.id))
      }
    }
    for (mp in level.moving) {
      frameSolids.add(acquireDynamicSolid(mp.x, mp.y, mp.x + mp.width, mp.y + 0.55f, mp.id))
    }
    for (rp in level.reactive) {
      if (rp.solid) {
        frameSolids.add(acquireDynamicSolid(rp.x, rp.y, rp.x + rp.width, rp.y + 0.55f, rp.id))
      }
    }
    for (sf in level.slidingFloors) {
      if (!sf.vanishWhenDone || !sf.done) {
        frameSolids.add(acquireDynamicSolid(sf.x, sf.y, sf.x + sf.width, sf.y + sf.height, sf.id))
      }
    }
    for (rh in level.rushers) {
      if (rh.done) {
        frameSolids.add(acquireDynamicSolid(rh.x, rh.y, rh.x + rh.width, rh.y + rh.height))
      }
    }
    for (gate in level.gates) {
      if (!gate.open || gate.openProgress < 0.7f) {
        val h = gate.heightTiles * (1f - gate.openProgress)
        frameSolids.add(acquireDynamicSolid(gate.x, gate.y, gate.x + 1f, gate.y + h))
      }
    }
    for (fb in level.falling) {
      if (fb.state == FallingState.LANDED && !fb.confettiOnly) {
        frameSolids.add(acquireDynamicSolid(fb.startX, fb.y, fb.startX + fb.width, fb.y + fb.height))
      }
    }

    if (!player.dead && !input.left && !input.right && !input.jumpHeld && player.onGround && kotlin.math.abs(player.vx) < 0.2f) {
      playerStillSec += dt
    } else {
      playerStillSec = 0f
    }

    // Update traps FIRST so moving/reactive platforms push player accurately
    val trapEvents = trapSystem.updateAll(
      player = player,
      dt = dt,
      hiddenSpikes = level.hiddenSpikes,
      staticSpikes = level.staticSpikes,
      disappearing = level.disappearing,
      fakeSafe = level.fakeSafe,
      moving = level.moving,
      reactive = level.reactive,
      slidingFloors = level.slidingFloors,
      rushers = level.rushers,
      falling = level.falling,
      switches = level.switches,
      gates = level.gates,
      ghostWalls = level.ghostWalls,
      springs = level.springs,
      checkpoints = level.checkpoints,
      decoyDoors = level.decoyDoors,
      envZones = level.envZones,
      decor = level.decor,
      routeZones = level.routeZones,
      door = level.door,
      jumpToggle = level.jumpToggle,
      playerJumped = prevFrameJumped,
      playerLanded = prevFrameLanded,
      playerStillSec = playerStillSec,
      levelSpawnX = level.spawnX,
      levelSpawnY = level.spawnY,
    )

    if (trapEvents.triggeredEnvTwist != EnvTwist.NONE) {
      baitTwist = trapEvents.triggeredEnvTwist
      baitTwistTimer = trapEvents.triggeredTwistDuration
    }

    // Effective active twist: timed bait twist overrides zone twist
    activeTwist = if (baitTwist != EnvTwist.NONE) baitTwist else trapEvents.activeZoneTwist

    val baseInput = input.copy(jumpJustPressed = jumpQueuedThisFrame)
    jumpQueuedThisFrame = false
    val effectiveInput = if (activeTwist == EnvTwist.REVERSE_CONTROLS) {
      baseInput.copy(left = baseInput.right, right = baseInput.left)
    } else {
      baseInput
    }
    val gravityMult = when (activeTwist) {
      EnvTwist.LOW_GRAVITY -> 0.56f
      EnvTwist.HIGH_GRAVITY -> 1.72f
      else -> 1f
    }
    val frictionMult = if (activeTwist == EnvTwist.LOW_FRICTION) 0.16f else 1f
    val speedMult = if (activeTwist == EnvTwist.SUPER_SPEED) 1.65f else 1f

    val moveResult = playerController.update(player, effectiveInput, frameSolids, dt, gravityMult, frictionMult, speedMult)
    prevFrameJumped = moveResult.jumped
    prevFrameLanded = moveResult.landed

    // Keep player inside horizontal world bounds
    player.x = player.x.coerceIn(0f, (level.widthTiles - player.width).coerceAtLeast(0f))

    // Audio & FX feedback
    if (moveResult.jumped) {
      audio.play(SfxType.JUMP)
      triggerHaptic(false)
    } else if (moveResult.landed) {
      audio.play(SfxType.LAND)
    }
    if (moveResult.emitDust) {
      spawnDust(player.centerX, player.bottom, if (moveResult.jumped) 5 else 3)
    }

    for (sfx in trapEvents.sfx) audio.play(sfx)
    if (trapEvents.shake > 0f) cameraShake = max(cameraShake, trapEvents.shake)
    for ((px, py) in trapEvents.burstAt) {
      spawnBurst(px, py, Color(0xFFFFCF33), 9)
    }
    for ((px, py, text) in trapEvents.popups) {
      popups.add(PopupText(px, py, -1.6f, text, Color(0xFFFFF8E7), 1.15f, 1.15f))
    }

    if (trapEvents.checkpointActivated) {
      spawnBurst(player.centerX, player.y, Color(0xFF56E0F5), 14)
      triggerHaptic(true)
    }

    // Check death by pit or trap
    if (!player.dead && (trapEvents.killed || player.y > level.deathY)) {
      triggerPlayerDeath(if (trapEvents.killed) trapEvents.deathReason else "MIND THE GAP!")
    }

    // Instant Die Again auto-respawn OR dramatic troll Game Over screen (user-configurable!)
    if (player.dead && player.deathTimer >= 0.48f && phase == ScreenPhase.PLAYING) {
      if (saveData.autoRespawn) {
        retryFromCheckpoint()
      } else {
        phase = ScreenPhase.GAME_OVER
        audio.pauseMusic()
      }
    }

    if (trapEvents.levelCleared && !player.dead) {
      val prevBest = saveData.bestTime(level.id)
      isNewBestTime = prevBest == null || runTimeSec < prevBest
      spawnBurst(level.door.x + 0.5f, level.door.y + 0.2f, Color(0xFFFFCF33), 24)
      spawnBurst(level.door.x + 0.5f, level.door.y + 0.2f, Color(0xFF56E0F5), 18)
      saveData = saveManager.recordLevelComplete(
        levelId = level.id,
        clearTimeSec = runTimeSec,
        totalLevels = LevelRegistry.totalLevels,
      )
      clearTwists()
      phase = ScreenPhase.LEVEL_COMPLETE
      triggerHaptic(true)
    }

    // Keep compact single-screen chambers rock-steady at cameraX = 0f!
    val maxCamX = max(0f, level.widthTiles - visibleWidthTiles)
    cameraX = if (level.palette.isChamber || maxCamX <= 0.5f) {
      0f
    } else {
      val lookAhead = if (player.facingRight) 2.2f else -1.2f
      val targetCamX = (player.centerX - visibleWidthTiles * 0.42f + lookAhead).coerceIn(0f, maxCamX)
      cameraX + (targetCamX - cameraX) * min(1f, dt * 7.5f)
    }

    updateFx(dt)
    updateShake(dt)
  }

  private fun triggerPlayerDeath(reason: String) {
    player.dead = true
    player.deathTimer = 0f
    player.vy = -10.5f
    deathsThisRun++
    lastDeathQuip = reason.ifBlank { trollQuips[rng.nextInt(trollQuips.size)] }
    deathBannerTimer = 1.6f
    clearTwists()
    saveData = saveManager.recordDeath()
    cameraShake = max(cameraShake, 0.65f)
    spawnBurst(player.centerX, player.centerY, Color(0xFFFF5A4E), 16)
    spawnBurst(player.centerX, player.centerY, Color(0xFFFFF8E7), 8)
    audio.play(SfxType.DEATH)
    triggerHaptic(true)
  }

  private fun spawnDust(x: Float, y: Float, count: Int) {
    repeat(count) {
      if (particles.size >= MAX_PARTICLES) return
      particles.add(
        ParticleFx(
          x = x + (rng.nextFloat() - 0.5f) * 0.4f,
          y = y - 0.05f,
          vx = (rng.nextFloat() - 0.5f) * 2.2f,
          vy = -rng.nextFloat() * 1.4f,
          size = 0.14f + rng.nextFloat() * 0.10f,
          life = 0.28f + rng.nextFloat() * 0.16f,
          maxLife = 0.44f,
          color = Color(0xFFFFF8E7),
          gravity = 4f,
        )
      )
    }
  }

  private fun spawnBurst(x: Float, y: Float, color: Color, count: Int) {
    repeat(count) {
      if (particles.size >= MAX_PARTICLES) return
      val a = rng.nextFloat() * 2f * PI.toFloat()
      val sp = 1.6f + rng.nextFloat() * 4.2f
      val life = 0.35f + rng.nextFloat() * 0.35f
      particles.add(
        ParticleFx(
          x = x,
          y = y,
          vx = cos(a) * sp,
          vy = sin(a) * sp - 1.5f,
          size = 0.14f + rng.nextFloat() * 0.14f,
          life = life,
          maxLife = life,
          color = color,
          gravity = 12f,
        )
      )
    }
  }

  private fun updateFx(dt: Float) {
    var i = particles.size - 1
    while (i >= 0) {
      val p = particles[i]
      p.life -= dt
      if (p.life <= 0f) {
        val last = particles.size - 1
        if (i != last) particles[i] = particles[last]
        particles.removeAt(last)
      } else {
        p.vy += p.gravity * dt
        p.x += p.vx * dt
        p.y += p.vy * dt
      }
      i--
    }

    var j = popups.size - 1
    while (j >= 0) {
      val t = popups[j]
      t.life -= dt
      if (t.life <= 0f) {
        val last = popups.size - 1
        if (j != last) popups[j] = popups[last]
        popups.removeAt(last)
      } else {
        t.y += t.vy * dt
        t.vy *= 0.94f
      }
      j--
    }
  }

  private fun updateShake(dt: Float) {
    if (cameraShake > 0.02f) {
      shakeOffsetX = (rng.nextFloat() * 2f - 1f) * cameraShake * 0.25f
      shakeOffsetY = (rng.nextFloat() * 2f - 1f) * cameraShake * 0.25f
      cameraShake *= (1f - min(1f, dt * 10f))
    } else {
      cameraShake = 0f
      shakeOffsetX = 0f
      shakeOffsetY = 0f
    }
  }

  /**
   * Cheap check used by TrapTalesApp so Compose skips allocating a new snapshot
   * and skips full-tree recomposition during normal 60 FPS gameplay frames.
   */
  fun matchesHudSnapshot(prev: GameUiSnapshot): Boolean {
    val bannerAlpha = (deathBannerTimer / 0.5f).coerceIn(0f, 1f)
    // Only refresh HUD when death banner is actually fading or any discrete field changed
    if (bannerAlpha > 0f || prev.deathBannerAlpha > 0f) return false
    return prev.phase == phase &&
      prev.levelId == level.id &&
      prev.deathsThisRun == deathsThisRun &&
      prev.activeTwist == activeTwist &&
      prev.saveData === saveData &&
      prev.muted == audio.muted &&
      prev.isNewBestTime == isNewBestTime
  }

  fun snapshot(): GameUiSnapshot = GameUiSnapshot(
    phase = phase,
    levelId = level.id,
    worldId = level.worldId,
    worldName = level.worldName,
    levelTitle = level.title,
    levelSubtitle = level.subtitle,
    deathsThisRun = deathsThisRun,
    runTimeSec = runTimeSec,
    lastDeathQuip = lastDeathQuip,
    deathBannerAlpha = (deathBannerTimer / 0.5f).coerceIn(0f, 1f),
    hasCheckpoint = level.checkpoints.any { it.activated },
    activeTwist = activeTwist,
    saveData = saveData,
    muted = audio.muted,
    sfxEnabled = saveData.sfxEnabled,
    musicEnabled = saveData.musicEnabled,
    hapticsEnabled = saveData.hapticsEnabled,
    autoRespawn = saveData.autoRespawn,
    isNewBestTime = isNewBestTime,
    isFinalLevel = level.id >= LevelRegistry.totalLevels,
  )

  companion object {
    private const val MAX_PARTICLES = 96
  }
}
