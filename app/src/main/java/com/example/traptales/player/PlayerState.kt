package com.example.traptales.player

enum class PlayerAnim {
  IDLE,
  WALK,
  RUN,
  JUMP,
  FALL,
  DEATH,
}

data class InputState(
  val left: Boolean = false,
  val right: Boolean = false,
  val jumpHeld: Boolean = false,
  val jumpJustPressed: Boolean = false,
)

data class PlayerState(
  var x: Float = 0f,
  var y: Float = 0f,
  val width: Float = 0.72f,  // in tiles (leaves cozy pixel padding vs 1.0 tile sprite!)
  val height: Float = 0.88f,
  var vx: Float = 0f,
  var vy: Float = 0f,
  var facingRight: Boolean = true,
  var onGround: Boolean = false,
  var coyoteTimer: Float = 0f,
  var jumpBufferTimer: Float = 0f,
  var anim: PlayerAnim = PlayerAnim.IDLE,
  var animTime: Float = 0f,
  var dead: Boolean = false,
  var deathTimer: Float = 0f,
  var squashX: Float = 1f,
  var squashY: Float = 1f,
  var respawnX: Float = 0f,
  var respawnY: Float = 0f,
  var dustCooldown: Float = 0f,
  var ridingPlatformId: Int? = null,
  var springAirborne: Boolean = false,
) {
  val centerX: Float get() = x + width * 0.5f
  val centerY: Float get() = y + height * 0.5f
  val bottom: Float get() = y + height
  val right: Float get() = x + width

  fun resetTo(nx: Float, ny: Float) {
    x = nx
    y = ny
    respawnX = nx
    respawnY = ny
    vx = 0f
    vy = 0f
    facingRight = true
    onGround = false
    coyoteTimer = 0f
    jumpBufferTimer = 0f
    anim = PlayerAnim.IDLE
    animTime = 0f
    dead = false
    deathTimer = 0f
    squashX = 1f
    squashY = 1f
    ridingPlatformId = null
    springAirborne = false
  }
}
