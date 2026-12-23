package com.example.traptales.player

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class SolidRect(
  var left: Float,
  var top: Float,
  var right: Float,
  var bottom: Float,
  var platformId: Int? = null,
) {
  fun set(l: Float, t: Float, r: Float, b: Float, id: Int? = null) {
    left = l
    top = t
    right = r
    bottom = b
    platformId = id
  }
}

/**
 * Responsive platformer controller tuned for mobile touchscreen fairness:
 * - Coyote time (0.11s)
 * - Jump buffering (0.12s)
 * - Variable jump height when releasing Jump early
 * - Max horizontal jump reach ~5.3 tiles, max jump height ~3.15 tiles
 */
class PlayerController {
  companion object {
    const val MOVE_SPEED = 7.4f         // tiles / sec
    const val RUN_THRESHOLD = 4.9f      // anim switch to sprint
    const val GROUND_ACCEL = 58f
    const val GROUND_FRICTION = 52f
    const val AIR_ACCEL = 42f
    const val AIR_FRICTION = 16f

    const val GRAVITY = 38.5f           // tiles / sec^2
    const val FALL_GRAVITY_MULT = 1.28f // snappier descent
    const val MAX_FALL_SPEED = 18.5f
    const val JUMP_SPEED = -16.0f       // discrete 60fps height ~= 3.20 tiles (clears 3-tile ledges)
    const val JUMP_CUT_MULT = 0.50f
    const val SPRING_SPEED = -20.5f     // height ~= 5.45 tiles!

    const val COYOTE_TIME = 0.11f
    const val JUMP_BUFFER_TIME = 0.12f
  }

  data class StepResult(
    val jumped: Boolean = false,
    val landed: Boolean = false,
    val emitDust: Boolean = false,
  )

  fun update(
    player: PlayerState,
    input: InputState,
    solids: List<SolidRect>,
    dt: Float,
    gravityMultiplier: Float = 1f,
    frictionMultiplier: Float = 1f,
    moveSpeedMultiplier: Float = 1f,
  ): StepResult {
    if (player.dead) {
      player.deathTimer += dt
      player.vy = min(MAX_FALL_SPEED, player.vy + GRAVITY * 0.72f * dt)
      player.y += player.vy * dt
      player.anim = PlayerAnim.DEATH
      player.animTime += dt
      return StepResult()
    }

    val wasOnGround = player.onGround
    var jumped = false
    var emitDust = false

    // Horizontal movement
    val moveDir = (if (input.right) 1f else 0f) - (if (input.left) 1f else 0f)
    if (moveDir != 0f) {
      player.facingRight = moveDir > 0f
      val accel = (if (player.onGround) GROUND_ACCEL else AIR_ACCEL) * (if (frictionMultiplier < 0.5f) 0.52f else 1f) * moveSpeedMultiplier
      val target = moveDir * MOVE_SPEED * moveSpeedMultiplier
      player.vx = moveToward(player.vx, target, accel * dt)
    } else {
      val friction = (if (player.onGround) GROUND_FRICTION else AIR_FRICTION) * frictionMultiplier
      player.vx = moveToward(player.vx, 0f, friction * dt)
    }

    // Coyote & jump buffer timers
    if (player.onGround) {
      player.coyoteTimer = COYOTE_TIME
    } else {
      player.coyoteTimer = max(0f, player.coyoteTimer - dt)
    }

    if (input.jumpJustPressed) {
      player.jumpBufferTimer = JUMP_BUFFER_TIME
    } else {
      player.jumpBufferTimer = max(0f, player.jumpBufferTimer - dt)
    }

    // Execute jump
    if (player.jumpBufferTimer > 0f && player.coyoteTimer > 0f) {
      player.vy = JUMP_SPEED
      player.onGround = false
      player.coyoteTimer = 0f
      player.jumpBufferTimer = 0f
      player.ridingPlatformId = null
      player.springAirborne = false
      player.squashX = 0.78f
      player.squashY = 1.24f
      jumped = true
      emitDust = true
    }

    // Variable jump height cut (skipped for spring launches so bounces are always consistent)
    if (!player.springAirborne && !input.jumpHeld && player.vy < -3.5f) {
      player.vy *= (1f - min(1f, dt * 11f * (1f - JUMP_CUT_MULT)))
    }

    // Gravity (heavier on fall for crisp platform feel, scaled by environmental twists)
    val baseG = if (player.vy > 0f) GRAVITY * FALL_GRAVITY_MULT else GRAVITY
    val g = baseG * gravityMultiplier
    player.vy = min(MAX_FALL_SPEED, player.vy + g * dt)

    // Move & resolve X axis
    player.x += player.vx * dt
    for (s in solids) {
      if (overlapsX(player.x, player.y, player.right, player.bottom, s)) {
        if (player.vx > 0f) {
          player.x = s.left - player.width
          player.vx = 0f
        } else if (player.vx < 0f) {
          player.x = s.right
          player.vx = 0f
        }
      }
    }

    // Move & resolve Y axis
    player.onGround = false
    player.ridingPlatformId = null
    player.y += player.vy * dt
    for (s in solids) {
      if (overlapsY(player.x, player.y, player.right, player.bottom, s)) {
        if (player.vy >= 0f) {
          player.y = s.top - player.height
          player.vy = 0f
          player.onGround = true
          player.ridingPlatformId = s.platformId
        } else if (player.vy < 0f) {
          player.y = s.bottom
          player.vy = 0f
        }
      }
    }

    // Tiny ground probe to keep onGround rock-solid with zero frame flickering
    if (!player.onGround && player.vy >= 0f) {
      for (s in solids) {
        if (player.right > s.left + 0.03f && player.x < s.right - 0.03f &&
          abs(player.bottom - s.top) <= 0.025f
        ) {
          player.y = s.top - player.height
          player.vy = 0f
          player.onGround = true
          player.ridingPlatformId = s.platformId
          break
        }
      }
    }

    val landed = !wasOnGround && player.onGround
    if (landed) {
      player.springAirborne = false
      player.squashX = 1.24f
      player.squashY = 0.78f
      emitDust = true
    }

    // Squash & stretch spring recovery
    player.squashX += (1f - player.squashX) * min(1f, dt * 14f)
    player.squashY += (1f - player.squashY) * min(1f, dt * 14f)

    // Running dust puff cadence
    if (player.onGround && abs(player.vx) > RUN_THRESHOLD) {
      player.dustCooldown -= dt
      if (player.dustCooldown <= 0f) {
        player.dustCooldown = 0.16f
        emitDust = true
      }
    } else {
      player.dustCooldown = 0.04f
    }

    // Animation selection
    player.animTime += dt
    player.anim = when {
      !player.onGround && player.vy < 0f -> PlayerAnim.JUMP
      !player.onGround && player.vy >= 0f -> PlayerAnim.FALL
      abs(player.vx) > RUN_THRESHOLD -> PlayerAnim.RUN
      abs(player.vx) > 0.35f -> PlayerAnim.WALK
      else -> PlayerAnim.IDLE
    }

    return StepResult(jumped = jumped, landed = landed, emitDust = emitDust)
  }

  private fun moveToward(current: Float, target: Float, maxDelta: Float): Float {
    return when {
      abs(target - current) <= maxDelta -> target
      current < target -> current + maxDelta
      else -> current - maxDelta
    }
  }

  private fun overlapsX(l: Float, t: Float, r: Float, b: Float, s: SolidRect): Boolean {
    return r > s.left && l < s.right && b > s.top + 0.04f && t < s.bottom - 0.04f
  }

  private fun overlapsY(l: Float, t: Float, r: Float, b: Float, s: SolidRect): Boolean {
    return r > s.left + 0.03f && l < s.right - 0.03f && b > s.top && t < s.bottom
  }
}
