package com.example.traptales.traps

import androidx.compose.ui.graphics.Color

data class StaticSpike(
  val x: Float,
  val y: Float,
  val inverted: Boolean = false,
)

data class HiddenSpikeTrap(
  val id: Int,
  val x: Float,
  val y: Float,
  val triggerXMin: Float = x - 0.55f,
  val triggerXMax: Float = x + 1.55f,
  val triggerYMin: Float = y - 2.6f,
  val triggerYMax: Float = y + 0.6f,
  val inverted: Boolean = false,
  val activationDelay: Float = 0f,
  var armed: Boolean = true,
  var pendingDelay: Boolean = false,
  var delayTimer: Float = 0f,
  var triggered: Boolean = false,
  var extendProgress: Float = 0f,
  var popTimer: Float = 0f,
)

data class DisappearingPlatform(
  val id: Int,
  val x: Float,
  val y: Float,
  val width: Float = 1f,
  var touched: Boolean = false,
  var timer: Float = 0f,
  var solid: Boolean = true,
  var respawnTimer: Float = 0f,
  val vanishDelay: Float = 0.42f,
  val respawnDelay: Float = 2.6f,
)

data class FakeSafePlatform(
  val id: Int,
  val x: Float,
  val y: Float,
  val width: Float = 1f,
  var collapsed: Boolean = false,
  var fallOffset: Float = 0f,
  var vy: Float = 0f,
  var solid: Boolean = true,
  var respawnTimer: Float = 0f,
)

data class MovingPlatform(
  val id: Int,
  val startX: Float,
  val startY: Float,
  val endX: Float,
  val endY: Float,
  val width: Float = 2f,
  val speed: Float = 2.4f,
  var x: Float = startX,
  var y: Float = startY,
  var dx: Float = 0f,
  var dy: Float = 0f,
  var phase: Float = 0f,
  var movingToEnd: Boolean = true,
)

enum class ReactiveBehavior {
  SHY_SLIDE,       // Slides sideways once when player gets near, then settles safely
  ELEVATOR_TEASE,  // Dips briefly on proximity, then zips up to a target height
  SCARE_DIP,       // Drops slightly when stepped on to startle, then holds solid
}

/**
 * Platforms that react dynamically to player proximity or footsteps!
 */
data class ReactivePlatform(
  val id: Int,
  val startX: Float,
  val startY: Float,
  val targetX: Float,
  val targetY: Float,
  val width: Float = 2f,
  val behavior: ReactiveBehavior,
  val triggerRadius: Float = 3.0f,
  val speed: Float = 6.5f,
  var x: Float = startX,
  var y: Float = startY,
  var dx: Float = 0f,
  var dy: Float = 0f,
  var triggered: Boolean = false,
  var settled: Boolean = false,
  var teaseTimer: Float = 0f,
  var message: String = "WHOA!",
)

data class FallingBlockTrap(
  val id: Int,
  val startX: Float,
  val startY: Float,
  val width: Float = 1f,
  val height: Float = 1f,
  val triggerXMin: Float,
  val triggerXMax: Float,
  val triggerYMax: Float,
  val groundStopY: Float,
  val warnDelay: Float = 0.22f,
  val triggeredByExternal: Boolean = false, // Can be chained by switch or bait coin!
  val safeAfterLand: Boolean = true,         // Becomes a helpful stepping stone!
  val confettiOnly: Boolean = false,         // Harmless scare prank behind the player
  var armed: Boolean = true,
  var y: Float = startY,
  var vy: Float = 0f,
  var state: FallingState = FallingState.IDLE,
  var timer: Float = 0f,
  var deadly: Boolean = !confettiOnly,
)

enum class FallingState {
  IDLE,
  WARNING,
  FALLING,
  LANDED,
}

data class SwitchPlate(
  val id: Int,
  val x: Float,
  val y: Float,
  val targetGateId: Int = -1,
  val triggersFallingId: Int? = null,  // Chained interaction!
  val triggersReactiveId: Int? = null, // Chained interaction!
  val revealsHiddenDoor: Boolean = false,
  val disarmsSlidingFloorIds: List<Int> = emptyList(),
  val disarmsHiddenSpikeIds: List<Int> = emptyList(),
  val disarmsRusherIds: List<Int> = emptyList(),
  val revealsPopup: String = "CLICK!",
  val hidden: Boolean = false,         // Blends subtly until approached/discovered
  var revealed: Boolean = !hidden,
  var pressed: Boolean = false,
)

data class GateBarrier(
  val id: Int,
  val x: Float,
  val y: Float,
  val heightTiles: Int = 2,
  var open: Boolean = false,
  var openProgress: Float = 0f,
)

/**
 * Fake solid stone wall hiding a secret route, coin, or hidden switch!
 */
data class GhostWall(
  val id: Int,
  val x: Float,
  val y: Float,
  val width: Int = 1,
  val height: Int = 2,
  var discovered: Boolean = false,
)

data class SpringPad(
  val id: Int,
  val x: Float,
  val y: Float,
  val bounceSpeed: Float = -20.5f,
  var animTimer: Float = 0f,
)

enum class CheckpointTroll {
  NORMAL,
  SLIDE_AWAY,   // Slides sideways once ("EARN IT!") before saving
  FAKE_SPRING,  // Actually bounces you into a secret upper shortcut ("JK!")
  JOKE_SAVE,    // Genuinely saves with cheeky message
}

data class CheckpointFlag(
  val id: Int,
  val baseX: Float,
  val baseY: Float,
  var x: Float = baseX,
  var y: Float = baseY,
  val trollKind: CheckpointTroll = CheckpointTroll.NORMAL,
  val slideOffsetX: Float = 2.0f,
  var trollTriggered: Boolean = false,
  var slideProgress: Float = 0f,
  var activated: Boolean = false,
) {
  // Convenience constructor for backwards compatibility with older callers
  constructor(id: Int, x: Float, y: Float) : this(
    id = id,
    baseX = x,
    baseY = y,
    x = x,
    y = y,
  )
}

enum class DecoyDoorBehavior {
  POOF_FAKE,   // Vanishes in confetti when approached ("FAKE!")
  RUN_AWAY,    // Runs away sideways and laughs ("BYE!"), revealing a clue/switch
  BOUNCE_UP,   // Launches hero up toward a secret ledge ("WHEEE!")
}

/**
 * Fake exit door that tricks players visually and interactively.
 */
data class DecoyDoor(
  val id: Int,
  val baseX: Float,
  val baseY: Float,
  val behavior: DecoyDoorBehavior,
  val runOffsetX: Float = 3.5f,
  val triggersSwitchId: Int? = null,
  val armsSlidingFloorIds: List<Int> = emptyList(),
  val armsHiddenSpikeIds: List<Int> = emptyList(),
  var x: Float = baseX,
  var y: Float = baseY,
  var triggered: Boolean = false,
  var anim: Float = 0f,
  var vanished: Boolean = false,
)

data class FinishDoor(
  val baseX: Float,
  val baseY: Float,
  var x: Float = baseX,
  var y: Float = baseY,
  val requiredSwitchId: Int? = null,
  var unlocked: Boolean = (requiredSwitchId == null),
  val trollHopOffsetX: Float = 0f,
  val trollHopOffsetY: Float = 0f,
  val secondHopOffsetX: Float = 0f,
  val secondHopOffsetY: Float = 0f,
  var hiddenUntilDecoyId: Int? = null,
  var trollHopDone: Boolean = false,
  var trollHopping: Boolean = false,
  var hopStage: Int = 0,
  var hopStartX: Float = baseX,
  var hopStartY: Float = baseY,
  var hopTargetX: Float = baseX,
  var hopTargetY: Float = baseY,
  var trollAnim: Float = 0f,
)

/**
 * Signature single-screen troll mechanic: floor tiles that suddenly slide apart
 * or retract sideways out from beneath the player's feet!
 */
data class SlidingFloorTrap(
  val id: Int,
  val startX: Float,
  val startY: Float,
  val targetX: Float,
  val targetY: Float,
  val width: Float = 2f,
  val height: Float = 1f,
  val triggerXMin: Float,
  val triggerXMax: Float,
  val triggerYMin: Float = 0f,
  val triggerYMax: Float = 13f,
  val speed: Float = 9.5f,
  val vanishWhenDone: Boolean = false,
  val activationDelay: Float = 0f,
  val returnAfterDelay: Float = 0f,
  var x: Float = startX,
  var y: Float = startY,
  var dx: Float = 0f,
  var dy: Float = 0f,
  var armed: Boolean = true,
  var pendingDelay: Boolean = false,
  var delayTimer: Float = 0f,
  var returnTimer: Float = 0f,
  var returning: Boolean = false,
  var triggered: Boolean = false,
  var done: Boolean = false,
  var message: String = "",
)

/**
 * Fast rushing spike-block ambush sliding across the room on trigger!
 */
data class RushingHazard(
  val id: Int,
  val startX: Float,
  val startY: Float,
  val targetX: Float,
  val targetY: Float,
  val width: Float = 1f,
  val height: Float = 1f,
  val triggerXMin: Float,
  val triggerXMax: Float,
  val triggerYMin: Float = 0f,
  val triggerYMax: Float = 13f,
  val triggeredBySwitchId: Int? = null,
  val speed: Float = 10.5f,
  var armed: Boolean = true,
  var x: Float = startX,
  var y: Float = startY,
  var triggered: Boolean = false,
  var done: Boolean = false,
  var warnTimer: Float = 0f,
  val warnDelay: Float = 0.16f,
)

/**
 * Invisible decision zone enabling multi-possibility chambers where the player's
 * chosen route (low vs high, left vs right, pre- vs post-checkpoint) dynamically
 * arms or disarms traps elsewhere in the room.
 */
data class RouteDecisionZone(
  val id: Int,
  val label: String,
  val xMin: Float,
  val xMax: Float,
  val yMin: Float = 0f,
  val yMax: Float = 14f,
  val mutuallyExclusiveGroup: Int? = null,
  val onlyBeforeCheckpoint: Boolean = false,
  val onlyAfterCheckpoint: Boolean = false,
  val armsHiddenSpikeIds: List<Int> = emptyList(),
  val disarmsHiddenSpikeIds: List<Int> = emptyList(),
  val armsSlidingFloorIds: List<Int> = emptyList(),
  val disarmsSlidingFloorIds: List<Int> = emptyList(),
  val armsRusherIds: List<Int> = emptyList(),
  val disarmsRusherIds: List<Int> = emptyList(),
  val armsFallingIds: List<Int> = emptyList(),
  val disarmsFallingIds: List<Int> = emptyList(),
  val revealsDoor: Boolean = false,
  val popupText: String = "",
  var triggered: Boolean = false,
)

enum class EnvTwist {
  NONE,
  REVERSE_CONTROLS,
  LOW_GRAVITY,
  LOW_FRICTION,
}

/**
 * Unexpected environmental zone (reverse controls, low-gravity float, etc.)
 * Always clearly telegraphed on HUD and ends safely so players laugh and adapt!
 */
data class EnvZone(
  val id: Int,
  val xMin: Float,
  val xMax: Float,
  val yMin: Float = 0f,
  val yMax: Float = 14f,
  val twist: EnvTwist,
  val bannerText: String,
  var announced: Boolean = false,
)

data class ParticleFx(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var size: Float,
  var life: Float,
  val maxLife: Float,
  val color: Color,
  val gravity: Float = 14f,
)

data class PopupText(
  var x: Float,
  var y: Float,
  var vy: Float,
  val text: String,
  val color: Color,
  var life: Float,
  val maxLife: Float,
)

data class DecorProp(
  val x: Float,
  val y: Float,
  val kind: DecorKind,
  val flipsOnApproach: Boolean = false, // Signpost playfully rotates to point the other way!
  var flipped: Boolean = false,
)

enum class DecorKind {
  BUSH,
  SIGN_RIGHT,
  SIGN_LEFT,
  SIGN_UP,
}
