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
  val triggerYMin: Float = y - 1.6f,
  val triggerYMax: Float = y + 1.5f,
  val inverted: Boolean = false,
  val activationDelay: Float = 0f,
  val triggerOnJump: Boolean = false,
  val triggerOnFall: Boolean = false,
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
  val onlyFakeAfterCheckpoint: Boolean = false,
  var disarmedBySwitchId: Int? = null,
  var collapsed: Boolean = false,
  var fallOffset: Float = 0f,
  var vy: Float = 0f,
  var solid: Boolean = true,
  var respawnTimer: Float = 0f,
)

/**
 * Platforms that toggle between solid and phantom whenever the player jumps (or lands).
 */
data class JumpTogglePlatform(
  val id: Int,
  val x: Float,
  val y: Float,
  val width: Float = 2f,
  val startSolid: Boolean = true,
  val toggleOnJump: Boolean = true,
  val toggleOnLand: Boolean = false,
  var solid: Boolean = startSolid,
)

data class MovingPlatform(
  val id: Int,
  val startX: Float,
  val startY: Float,
  val endX: Float,
  val endY: Float,
  val width: Float = 2f,
  val speed: Float = 2.4f,
  val runsAwayFromPlayer: Boolean = false,
  val onlyMovesWhenSwitchId: Int? = null,
  val pausesWhenPlayerStill: Boolean = false,
  var active: Boolean = (onlyMovesWhenSwitchId == null && !runsAwayFromPlayer),
  var x: Float = startX,
  var y: Float = startY,
  var dx: Float = 0f,
  var dy: Float = 0f,
  var phase: Float = 0f,
  var movingToEnd: Boolean = true,
)

enum class ReactiveBehavior {
  SHY_SLIDE,         // Slides sideways once when player gets near, then settles safely
  ELEVATOR_TEASE,    // Dips briefly on proximity, then zips up to a target height
  SCARE_DIP,         // Drops slightly when stepped on to startle, then holds solid
  CRUMBLE_AFTER_PASS,// Holds solid while crossing, then drops away AFTER player passes it!
  SLIDE_ON_JUMP,     // Stays calm while walking, slides to target only when player jumps nearby
  APPEAR_ON_FALL,    // Invisible/phantom until player approaches or falls into trigger zone, catching them!
}

/**
 * Platforms that react dynamically to player proximity, jumps, footsteps, or post-pass mutations!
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
  val startSolid: Boolean = true,
  val vanishAfterSettle: Boolean = false,
  val triggerXMin: Float? = null,
  val triggerXMax: Float? = null,
  val triggerYMin: Float? = null,
  var x: Float = startX,
  var y: Float = startY,
  var dx: Float = 0f,
  var dy: Float = 0f,
  var solid: Boolean = startSolid,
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
  val triggeredByExternal: Boolean = false,
  val triggerOnJump: Boolean = false,
  val safeAfterLand: Boolean = true,
  val confettiOnly: Boolean = false,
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
  val closesGateIds: List<Int> = emptyList(),
  val togglesGateIds: List<Int> = emptyList(),
  val requiresSwitchId: Int? = null,
  val resetsSwitchIds: List<Int> = emptyList(),
  val triggersFallingId: Int? = null,
  val triggersReactiveId: Int? = null,
  val solidifiesReactiveIds: List<Int> = emptyList(),
  val revealsHiddenDoor: Boolean = false,
  val unlocksDoor: Boolean = false,
  val locksDoor: Boolean = false,
  val disarmsSlidingFloorIds: List<Int> = emptyList(),
  val armsSlidingFloorIds: List<Int> = emptyList(),
  val disarmsHiddenSpikeIds: List<Int> = emptyList(),
  val armsHiddenSpikeIds: List<Int> = emptyList(),
  val disarmsRusherIds: List<Int> = emptyList(),
  val triggersEnvTwist: EnvTwist = EnvTwist.NONE,
  val twistDuration: Float = 3.5f,
  val movesDoorToX: Float? = null,
  val movesDoorToY: Float? = null,
  val revealsPopup: String = "CLICK!",
  val hidden: Boolean = false,
  var revealed: Boolean = !hidden,
  var pressed: Boolean = false,
  var orderCooldown: Float = 0f,
)

data class GateBarrier(
  val id: Int,
  val x: Float,
  val y: Float,
  val heightTiles: Int = 2,
  var open: Boolean = false,
  var openProgress: Float = if (open) 1f else 0f,
)

/**
 * Fake solid stone wall hiding a secret passage or switch.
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
  val bounceVx: Float = 0f,
  val scootOnApproachX: Float = 0f,
  val opensGateIds: List<Int> = emptyList(),
  val closesGateIds: List<Int> = emptyList(),
  val armsSlidingFloorIds: List<Int> = emptyList(),
  val movesDoorToX: Float? = null,
  val movesDoorToY: Float? = null,
  var currentX: Float = x,
  var scootDone: Boolean = false,
  var animTimer: Float = 0f,
)

enum class CheckpointTroll {
  NORMAL,
  SLIDE_AWAY,     // Slides sideways once ("EARN IT!") before saving
  FAKE_SPRING,    // Actually bounces you into a secret upper shortcut ("JK!")
  JOKE_SAVE,      // Genuinely saves with cheeky message
  TELEPORT_SPAWN, // Looks like a real checkpoint, warps back to start ("NOPE!")
  FAKE_CLEAR,     // Saves + confetti prank ("YOU WIN?!") while arming/moving something!
}

data class CheckpointFlag(
  val id: Int,
  val baseX: Float,
  val baseY: Float,
  var x: Float = baseX,
  var y: Float = baseY,
  val trollKind: CheckpointTroll = CheckpointTroll.NORMAL,
  val slideOffsetX: Float = 2.0f,
  val armsSlidingFloorIds: List<Int> = emptyList(),
  val armsHiddenSpikeIds: List<Int> = emptyList(),
  val movesDoorToX: Float? = null,
  val movesDoorToY: Float? = null,
  var trollTriggered: Boolean = false,
  var slideProgress: Float = 0f,
  var activated: Boolean = false,
) {
  constructor(id: Int, x: Float, y: Float) : this(
    id = id,
    baseX = x,
    baseY = y,
    x = x,
    y = y,
  )
}

enum class DecoyDoorBehavior {
  POOF_FAKE,       // Vanishes in confetti when approached ("FAKE!")
  RUN_AWAY,        // Runs away sideways and laughs ("BYE!"), revealing a clue/switch
  BOUNCE_UP,       // Launches hero up toward a secret ledge ("WHEEE!")
  SWAP_WITH_REAL,  // Swaps position with the real FinishDoor ("SWITCHEROO!")
  TWIST_REVERSE,   // Scrambles controls briefly when approached ("BRAIN FLIP!")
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

enum class DoorApproachRule {
  ANY,
  FROM_RIGHT,      // Only clears when approached from the right side ("BACK DOOR ONLY!")
  FROM_LEFT,       // Only clears when approached from the left side
  FROM_ABOVE,      // Only clears when dropping in from above ("DROP IN!")
  NO_JUMP_NEARBY,  // Jumping near the door temporarily locks it ("STOP JUMPING!")
  WAIT_STILL,      // Stand still near door for waitRequiredSec ("PATIENCE...")
  AFTER_FAKE_LOCK, // Locks briefly on first touch ("LOCKED?!"), then opens ("JK!")
  WHILE_AIRBORNE,  // Only accepts jumping/mid-air contact ("NO WALK-INS!")
}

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
  val approachRule: DoorApproachRule = DoorApproachRule.ANY,
  val waitRequiredSec: Float = 0.7f,
  val swapsWithDecoyOnApproachId: Int? = null,
  var hiddenUntilDecoyId: Int? = null,
  var trollHopDone: Boolean = false,
  var trollHopping: Boolean = false,
  var hopStage: Int = 0,
  var hopStartX: Float = baseX,
  var hopStartY: Float = baseY,
  var hopTargetX: Float = baseX,
  var hopTargetY: Float = baseY,
  var trollAnim: Float = 0f,
  var waitTimer: Float = 0f,
  var lockCooldown: Float = 0f,
  var fakeLockTripped: Boolean = false,
  var swapsDone: Boolean = false,
)

/**
 * Floor tiles that suddenly slide apart or retract out from beneath the player's feet!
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
  val triggerOnJump: Boolean = false,
  val triggerAfterPassX: Float? = null,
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
  val triggerOnJump: Boolean = false,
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
 * Invisible decision zone enabling multi-possibility chambers and rooms that behave
 * differently on return or depending on player memory/decisions.
 */
data class RouteDecisionZone(
  val id: Int,
  val label: String,
  val xMin: Float,
  val xMax: Float,
  val yMin: Float = 0f,
  val yMax: Float = 14f,
  val mutuallyExclusiveGroup: Int? = null,
  val requiresRouteId: Int? = null,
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
  val opensGateIds: List<Int> = emptyList(),
  val closesGateIds: List<Int> = emptyList(),
  val togglesGateIds: List<Int> = emptyList(),
  val resetsSwitchIds: List<Int> = emptyList(),
  val solidifiesReactiveIds: List<Int> = emptyList(),
  val movesDoorToX: Float? = null,
  val movesDoorToY: Float? = null,
  val revealsDoor: Boolean = false,
  val unlocksDoor: Boolean = false,
  val locksDoor: Boolean = false,
  val triggersEnvTwist: EnvTwist = EnvTwist.NONE,
  val twistDuration: Float = 3.0f,
  val popupText: String = "",
  var triggered: Boolean = false,
)

enum class EnvTwist {
  NONE,
  REVERSE_CONTROLS,
  LOW_GRAVITY,
  LOW_FRICTION,
  HIGH_GRAVITY,
  SUPER_SPEED,
}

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

enum class DecorBehavior {
  STATIC,
  FLIP_SIGN,         // Misleading signpost flips arrow on approach
  BUSH_BOUNCE,       // Harmless-looking bush bounces player upward like a spring!
  BUSH_RUN_AWAY,     // Bush scurries sideways revealing hidden switch or spike underneath
  BUSH_AMBUSH,       // Bush lunges toward target on approach!
  SIGN_FALL_DOWN,    // Sign collapses on approach ("LIAR!")
}

data class DecorProp(
  val x: Float,
  val y: Float,
  val kind: DecorKind,
  val flipsOnApproach: Boolean = false,
  val behavior: DecorBehavior = if (flipsOnApproach) DecorBehavior.FLIP_SIGN else DecorBehavior.STATIC,
  val runOffsetX: Float = 2.5f,
  val popupText: String = "",
  val revealsSwitchId: Int? = null,
  val armsHiddenSpikeIds: List<Int> = emptyList(),
  var currentX: Float = x,
  var currentY: Float = y,
  var flipped: Boolean = false,
  var triggered: Boolean = false,
  var anim: Float = 0f,
  var deadly: Boolean = false,
)

enum class DecorKind {
  BUSH,
  SIGN_RIGHT,
  SIGN_LEFT,
  SIGN_UP,
  SIGN_WAIT,
  SIGN_SKULL,
}
