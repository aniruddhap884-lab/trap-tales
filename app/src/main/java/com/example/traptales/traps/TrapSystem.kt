package com.example.traptales.traps

import com.example.traptales.audio.SfxType
import com.example.traptales.player.PlayerState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class TrapEvents(
  var killed: Boolean = false,
  var deathReason: String = "",
  var checkpointActivated: Boolean = false,
  var levelCleared: Boolean = false,
  var shake: Float = 0f,
  var triggeredEnvTwist: EnvTwist = EnvTwist.NONE,
  var triggeredTwistDuration: Float = 0f,
  var activeZoneTwist: EnvTwist = EnvTwist.NONE,
  val sfx: MutableList<SfxType> = ArrayList(4),
  val popups: MutableList<Triple<Float, Float, String>> = ArrayList(4),
  val burstAt: MutableList<Pair<Float, Float>> = ArrayList(4),
) {
  fun reset() {
    killed = false
    deathReason = ""
    checkpointActivated = false
    levelCleared = false
    shake = 0f
    triggeredEnvTwist = EnvTwist.NONE
    triggeredTwistDuration = 0f
    activeZoneTwist = EnvTwist.NONE
    sfx.clear()
    popups.clear()
    burstAt.clear()
  }
}

/**
 * Modular update and collision logic for all Pure Troll Rebirth mechanics:
 * jump-toggle platforms, jump-triggered traps, post-pass mutating floors,
 * traitor decor props, approach-conditional doors, decoy swaps, and route mutations.
 */
class TrapSystem {
  private val events = TrapEvents()

  fun updateAll(
    player: PlayerState,
    dt: Float,
    hiddenSpikes: List<HiddenSpikeTrap>,
    staticSpikes: List<StaticSpike>,
    disappearing: List<DisappearingPlatform>,
    fakeSafe: List<FakeSafePlatform>,
    moving: List<MovingPlatform>,
    reactive: List<ReactivePlatform> = emptyList(),
    slidingFloors: List<SlidingFloorTrap> = emptyList(),
    rushers: List<RushingHazard> = emptyList(),
    falling: List<FallingBlockTrap>,
    switches: List<SwitchPlate>,
    gates: List<GateBarrier>,
    ghostWalls: List<GhostWall> = emptyList(),
    springs: List<SpringPad>,
    checkpoints: List<CheckpointFlag>,
    decoyDoors: List<DecoyDoor> = emptyList(),
    envZones: List<EnvZone> = emptyList(),
    decor: List<DecorProp> = emptyList(),
    routeZones: List<RouteDecisionZone> = emptyList(),
    door: FinishDoor,
    jumpToggle: List<JumpTogglePlatform> = emptyList(),
    playerJumped: Boolean = false,
    playerLanded: Boolean = false,
    playerStillSec: Float = 0f,
    levelSpawnX: Float = 2f,
    levelSpawnY: Float = 8.05f,
  ): TrapEvents {
    events.reset()
    var killed = false
    var reason = ""
    var checkpointGot = false
    var cleared = false
    var shake = 0f
    var newTwist = EnvTwist.NONE
    var newTwistDuration = 0f
    var zoneTwist = EnvTwist.NONE
    val sfx = events.sfx
    val popups = events.popups
    val bursts = events.burstAt

    // 0. Multi-possibility route decision zones
    if (!player.dead && routeZones.isNotEmpty()) {
      var hasActivatedCheckpoint = false
      for (ci in checkpoints.indices) {
        if (checkpoints[ci].activated) {
          hasActivatedCheckpoint = true
          break
        }
      }
      for (zi in routeZones.indices) {
        val rz = routeZones[zi]
        if (rz.triggered) continue
        if (rz.onlyBeforeCheckpoint && hasActivatedCheckpoint) continue
        if (rz.onlyAfterCheckpoint && !hasActivatedCheckpoint) continue
        val reqRouteId = rz.requiresRouteId
        if (reqRouteId != null && routeZones.none { it.id == reqRouteId && it.triggered }) continue
        if (player.centerX !in rz.xMin..rz.xMax || player.centerY !in rz.yMin..rz.yMax) continue

        val group = rz.mutuallyExclusiveGroup
        if (group != null) {
          var groupTaken = false
          for (oj in routeZones.indices) {
            val other = routeZones[oj]
            if (other.mutuallyExclusiveGroup == group && other.triggered) {
              groupTaken = true
              break
            }
          }
          if (groupTaken) continue
        }

        rz.triggered = true
        setHiddenSpikesArmed(hiddenSpikes, rz.armsHiddenSpikeIds, true)
        setHiddenSpikesArmed(hiddenSpikes, rz.disarmsHiddenSpikeIds, false)
        setSlidingFloorsArmed(slidingFloors, rz.armsSlidingFloorIds, true)
        setSlidingFloorsArmed(slidingFloors, rz.disarmsSlidingFloorIds, false)
        setRushersArmed(rushers, rz.armsRusherIds, true)
        setRushersArmed(rushers, rz.disarmsRusherIds, false)
        setFallingArmed(falling, rz.armsFallingIds, true)
        setFallingArmed(falling, rz.disarmsFallingIds, false)
        setGatesOpen(gates, rz.opensGateIds, true)
        setGatesOpen(gates, rz.closesGateIds, false)
        toggleGates(gates, rz.togglesGateIds)
        resetSwitches(switches, rz.resetsSwitchIds)
        solidifyReactive(reactive, rz.solidifiesReactiveIds)
        if (rz.revealsDoor && door.hiddenUntilDecoyId != null) {
          door.hiddenUntilDecoyId = null
        }
        if (rz.unlocksDoor) door.unlocked = true
        if (rz.locksDoor) door.unlocked = false
        if (rz.movesDoorToX != null && rz.movesDoorToY != null) {
          door.x = rz.movesDoorToX
          door.y = rz.movesDoorToY
          bursts.add(Pair(door.x + 0.5f, door.y + 0.5f))
        }
        if (rz.triggersEnvTwist != EnvTwist.NONE) {
          newTwist = rz.triggersEnvTwist
          newTwistDuration = rz.twistDuration
        }
        if (rz.popupText.isNotBlank()) {
          popups.add(Triple(player.centerX, player.y - 0.55f, rz.popupText))
        }
      }
    }

    // 0b. Jump-toggle platforms (flip solid/phantom whenever hero jumps or lands)
    if (!player.dead && (playerJumped || playerLanded) && jumpToggle.isNotEmpty()) {
      var anyFlipped = false
      for (i in jumpToggle.indices) {
        val jt = jumpToggle[i]
        if ((playerJumped && jt.toggleOnJump) || (playerLanded && jt.toggleOnLand)) {
          jt.solid = !jt.solid
          anyFlipped = true
        }
      }
      if (anyFlipped) {
        sfx.add(SfxType.SWITCH)
      }
    }

    // 1. Moving platforms (carry player along delta + conditional/runaway/pause modes!)
    for (mp in moving) {
      val prevX = mp.x
      val prevY = mp.y
      if (!mp.active && mp.runsAwayFromPlayer && !player.dead) {
        val near = hypot(player.centerX - (mp.x + mp.width * 0.5f), player.centerY - mp.y) < 1.8f
        if (near) {
          mp.active = true
          sfx.add(SfxType.DOOR_TROLL)
          popups.add(Triple(mp.x + mp.width * 0.5f, mp.y - 0.45f, "CATCH ME!"))
        }
      }
      if (!mp.active && mp.onlyMovesWhenSwitchId != null) {
        if (switches.any { it.id == mp.onlyMovesWhenSwitchId && it.pressed }) {
          mp.active = true
        }
      }
      val pausedByStillness = mp.pausesWhenPlayerStill && playerStillSec > 0.08f
      if (mp.active && !pausedByStillness) {
        val tx = if (mp.movingToEnd) mp.endX else mp.startX
        val ty = if (mp.movingToEnd) mp.endY else mp.startY
        val dist = hypot(tx - mp.x, ty - mp.y)
        val step = mp.speed * dt
        if (dist <= step || dist < 0.01f) {
          mp.x = tx
          mp.y = ty
          if (!mp.runsAwayFromPlayer) mp.movingToEnd = !mp.movingToEnd
        } else {
          mp.x += (tx - mp.x) / dist * step
          mp.y += (ty - mp.y) / dist * step
        }
      }
      mp.dx = mp.x - prevX
      mp.dy = mp.y - prevY
      if (!player.dead && player.ridingPlatformId == mp.id) {
        player.x += mp.dx
        player.y += mp.dy
      }
    }

    // 2. Proximity / jump / post-pass reactive platforms
    for (rp in reactive) {
      val prevX = rp.x
      val prevY = rp.y
      val distToPlayer = hypot(player.centerX - (rp.x + rp.width * 0.5f), player.centerY - (rp.y + 0.4f))
      val standingOn = !player.dead && rp.solid && player.onGround &&
        player.right > rp.x + 0.04f && player.x < rp.x + rp.width - 0.04f &&
        abs(player.bottom - rp.y) < 0.16f

      if (!rp.triggered && !player.dead) {
        val shouldTrigger = when (rp.behavior) {
          ReactiveBehavior.SHY_SLIDE -> distToPlayer < rp.triggerRadius
          ReactiveBehavior.ELEVATOR_TEASE -> standingOn
          ReactiveBehavior.SCARE_DIP -> standingOn
          ReactiveBehavior.CRUMBLE_AFTER_PASS -> player.x > rp.x + rp.width + 0.15f
          ReactiveBehavior.SLIDE_ON_JUMP -> playerJumped && distToPlayer < rp.triggerRadius
          ReactiveBehavior.APPEAR_ON_FALL -> {
            val xMatch = rp.triggerXMin == null || rp.triggerXMax == null ||
              (player.centerX in rp.triggerXMin..rp.triggerXMax)
            val yMatch = rp.triggerYMin == null || player.centerY >= rp.triggerYMin
            if (rp.triggerXMin != null || rp.triggerYMin != null) xMatch && yMatch else distToPlayer < rp.triggerRadius
          }
        }
        if (shouldTrigger) {
          rp.triggered = true
          if (rp.behavior == ReactiveBehavior.APPEAR_ON_FALL) {
            rp.solid = true
            bursts.add(Pair(rp.x + rp.width * 0.5f, rp.y + 0.3f))
          }
          rp.teaseTimer = if (rp.behavior == ReactiveBehavior.ELEVATOR_TEASE) 0.28f else 0f
          sfx.add(if (rp.behavior == ReactiveBehavior.SHY_SLIDE || rp.behavior == ReactiveBehavior.SLIDE_ON_JUMP) SfxType.DOOR_TROLL else SfxType.TRAP_POP)
          if (rp.message.isNotBlank()) {
            popups.add(Triple(rp.x + rp.width * 0.5f, rp.y - 0.45f, rp.message))
          }
          shake = max(shake, 0.20f)
        }
      }

      if (rp.triggered && !rp.settled) {
        if (rp.teaseTimer > 0f) {
          rp.teaseTimer -= dt
          rp.y = min(rp.startY + 0.45f, rp.y + 1.8f * dt)
        } else {
          val dist = hypot(rp.targetX - rp.x, rp.targetY - rp.y)
          val step = rp.speed * dt
          if (dist <= step || dist < 0.02f) {
            rp.x = rp.targetX
            rp.y = rp.targetY
            rp.settled = true
            if (rp.vanishAfterSettle) rp.solid = false
          } else {
            rp.x += (rp.targetX - rp.x) / dist * step
            rp.y += (rp.targetY - rp.y) / dist * step
          }
        }
      }
      rp.dx = rp.x - prevX
      rp.dy = rp.y - prevY
      if (!player.dead && rp.solid && player.ridingPlatformId == rp.id) {
        player.x += rp.dx
        player.y += rp.dy
      }
    }

    // 2b. Sliding Floor Traps
    for (sf in slidingFloors) {
      val prevX = sf.x
      val prevY = sf.y
      if (sf.armed && !sf.triggered && !player.dead) {
        if (sf.pendingDelay) {
          sf.delayTimer -= dt
          if (sf.delayTimer <= 0f) {
            sf.pendingDelay = false
            sf.triggered = true
            sfx.add(SfxType.TRAP_POP)
            if (sf.message.isNotBlank()) {
              popups.add(Triple(sf.x + sf.width * 0.5f, sf.y - 0.5f, sf.message))
            }
            shake = max(shake, 0.28f)
          }
        } else {
          val inZone = player.centerX in sf.triggerXMin..sf.triggerXMax &&
            player.centerY in sf.triggerYMin..sf.triggerYMax
          val passCondition = sf.triggerAfterPassX == null || player.x >= sf.triggerAfterPassX
          val jumpCondition = !sf.triggerOnJump || playerJumped
          if (inZone && passCondition && jumpCondition) {
            if (sf.activationDelay > 0f) {
              sf.pendingDelay = true
              sf.delayTimer = sf.activationDelay
            } else {
              sf.triggered = true
              sfx.add(SfxType.TRAP_POP)
              if (sf.message.isNotBlank()) {
                popups.add(Triple(sf.x + sf.width * 0.5f, sf.y - 0.5f, sf.message))
              }
              shake = max(shake, 0.28f)
            }
          }
        }
      }
      if (sf.triggered && !sf.done) {
        val tx = if (sf.returning) sf.startX else sf.targetX
        val ty = if (sf.returning) sf.startY else sf.targetY
        val dist = hypot(tx - sf.x, ty - sf.y)
        val step = sf.speed * dt
        if (dist <= step || dist < 0.02f) {
          sf.x = tx
          sf.y = ty
          if (!sf.returning && sf.returnAfterDelay > 0f) {
            sf.returnTimer += dt
            if (sf.returnTimer >= sf.returnAfterDelay) {
              sf.returning = true
              sf.returnTimer = 0f
              sfx.add(SfxType.DOOR_TROLL)
            }
          } else {
            sf.done = true
          }
        } else {
          sf.x += (tx - sf.x) / dist * step
          sf.y += (ty - sf.y) / dist * step
        }
      }
      sf.dx = sf.x - prevX
      sf.dy = sf.y - prevY
      if (!player.dead && player.ridingPlatformId == sf.id && !sf.vanishWhenDone) {
        player.x += sf.dx
        player.y += sf.dy
      }
    }

    // 2c. Rushing Spike-Block Ambushes
    for (rh in rushers) {
      if (rh.armed && !rh.triggered && rh.triggeredBySwitchId == null && !player.dead) {
        val inZone = player.centerX in rh.triggerXMin..rh.triggerXMax &&
          player.centerY in rh.triggerYMin..rh.triggerYMax
        if (inZone && (!rh.triggerOnJump || playerJumped)) {
          rh.triggered = true
          rh.warnTimer = rh.warnDelay
          sfx.add(SfxType.TRAP_POP)
          shake = max(shake, 0.22f)
        }
      }
      if (rh.triggered && !rh.done) {
        if (rh.warnTimer > 0f) {
          rh.warnTimer -= dt
        } else {
          val dist = hypot(rh.targetX - rh.x, rh.targetY - rh.y)
          val step = rh.speed * dt
          if (dist <= step || dist < 0.02f) {
            rh.x = rh.targetX
            rh.y = rh.targetY
            rh.done = true
            shake = max(shake, 0.35f)
            sfx.add(SfxType.CRUMBLE)
          } else {
            rh.x += (rh.targetX - rh.x) / dist * step
            rh.y += (rh.targetY - rh.y) / dist * step
          }
        }
      }
      if (rh.armed && !player.dead && !rh.done) {
        val hit = rectsOverlap(
          player.x + 0.12f, player.y + 0.12f, player.right - 0.12f, player.bottom - 0.08f,
          rh.x + 0.10f, rh.y + 0.10f, rh.x + rh.width - 0.10f, rh.y + rh.height - 0.10f,
        )
        if (hit) {
          killed = true
          reason = "SURPRISE!"
        }
      }
    }

    // 3. Disappearing platforms
    for (dp in disappearing) {
      if (dp.solid) {
        val standingOn = !player.dead && player.onGround &&
          player.right > dp.x + 0.04f && player.x < dp.x + dp.width - 0.04f &&
          abs(player.bottom - dp.y) < 0.14f
        if (standingOn && !dp.touched) {
          dp.touched = true
          dp.timer = dp.vanishDelay
          sfx.add(SfxType.CRUMBLE)
        }
        if (dp.touched) {
          dp.timer -= dt
          if (dp.timer <= 0f) {
            dp.solid = false
            dp.respawnTimer = dp.respawnDelay
            bursts.add(Pair(dp.x + dp.width * 0.5f, dp.y + 0.4f))
            shake = max(shake, 0.18f)
          }
        }
      } else {
        dp.respawnTimer -= dt
        if (dp.respawnTimer <= 0f) {
          dp.solid = true
          dp.touched = false
          dp.timer = 0f
        }
      }
    }

    // 4. Fake safe platforms (including post-checkpoint betrayal & switch-stabilized variants!)
    val anyCheckpointActive = checkpoints.any { it.activated }
    for (fp in fakeSafe) {
      val stabilized = fp.disarmedBySwitchId != null && switches.any { it.id == fp.disarmedBySwitchId && it.pressed }
      val armedNow = !stabilized && (!fp.onlyFakeAfterCheckpoint || anyCheckpointActive)
      if (fp.solid) {
        val standingOn = armedNow && !player.dead && player.onGround &&
          player.right > fp.x + 0.05f && player.x < fp.x + fp.width - 0.05f &&
          abs(player.bottom - fp.y) < 0.16f
        if (standingOn && !fp.collapsed) {
          fp.collapsed = true
          fp.solid = false
          fp.vy = 2.0f
          fp.respawnTimer = 2.8f
          sfx.add(SfxType.CRUMBLE)
          popups.add(Triple(fp.x + fp.width * 0.5f, fp.y - 0.35f, "SYKE!"))
          bursts.add(Pair(fp.x + fp.width * 0.5f, fp.y + 0.4f))
          shake = max(shake, 0.28f)
        }
      } else {
        fp.vy = min(14f, fp.vy + 28f * dt)
        fp.fallOffset += fp.vy * dt
        fp.respawnTimer -= dt
        if (fp.respawnTimer <= 0f) {
          fp.solid = true
          fp.collapsed = false
          fp.fallOffset = 0f
          fp.vy = 0f
        }
      }
    }

    // 5. Ghost walls
    if (!player.dead) {
      for (gw in ghostWalls) {
        if (!gw.discovered) {
          val near = rectsOverlap(
            player.x - 0.2f, player.y, player.right + 0.2f, player.bottom,
            gw.x, gw.y, gw.x + gw.width, gw.y + gw.height,
          )
          if (near) {
            gw.discovered = true
            sfx.add(SfxType.SWITCH)
            popups.add(Triple(gw.x + gw.width * 0.5f, gw.y - 0.35f, "SECRET!"))
            bursts.add(Pair(gw.x + gw.width * 0.5f, gw.y + gw.height * 0.5f))
          }
        }
      }
    }

    // 6. Interactive & Traitor DecorProps (signs & bushes that betray you!)
    for (d in decor) {
      val dist = hypot(player.centerX - (d.currentX + 0.5f), player.centerY - (d.currentY + 0.5f))
      when (d.behavior) {
        DecorBehavior.STATIC -> Unit
        DecorBehavior.FLIP_SIGN -> {
          if (!player.dead && !d.flipped && dist < 2.2f) {
            d.flipped = true
            d.triggered = true
            sfx.add(SfxType.DOOR_TROLL)
            popups.add(Triple(d.currentX + 0.5f, d.currentY - 0.45f, d.popupText.ifBlank { "NO, UP!" }))
          }
        }
        DecorBehavior.SIGN_FALL_DOWN -> {
          if (!player.dead && !d.triggered && dist < 2.0f) {
            d.triggered = true
            sfx.add(SfxType.CRUMBLE)
            popups.add(Triple(d.currentX + 0.5f, d.currentY - 0.45f, d.popupText.ifBlank { "LIAR!" }))
          }
          if (d.triggered && d.anim < 1f) {
            d.anim = min(1f, d.anim + dt * 4.5f)
            d.currentY = d.y + d.anim * 0.45f
          }
        }
        DecorBehavior.BUSH_BOUNCE -> {
          if (!player.dead && player.vy >= -1f) {
            val hitBush = rectsOverlap(
              player.x + 0.05f, player.y + 0.1f, player.right - 0.05f, player.bottom + 0.05f,
              d.currentX + 0.08f, d.currentY + 0.25f, d.currentX + 0.92f, d.currentY + 1.0f,
            )
            if (hitBush) {
              d.triggered = true
              d.anim = 0.35f
              player.vy = -20.5f
              player.onGround = false
              player.coyoteTimer = 0f
              player.springAirborne = true
              player.squashX = 0.72f
              player.squashY = 1.32f
              sfx.add(SfxType.SPRING)
              bursts.add(Pair(d.currentX + 0.5f, d.currentY + 0.5f))
              popups.add(Triple(d.currentX + 0.5f, d.currentY - 0.5f, d.popupText.ifBlank { "BUSH SPRING?!" }))
            }
          }
          if (d.anim > 0f) d.anim = max(0f, d.anim - dt)
        }
        DecorBehavior.BUSH_RUN_AWAY -> {
          if (!player.dead && !d.triggered && dist < 2.3f) {
            d.triggered = true
            sfx.add(SfxType.DOOR_TROLL)
            popups.add(Triple(d.currentX + 0.5f, d.currentY - 0.45f, d.popupText.ifBlank { "EXCUSE ME!" }))
            d.revealsSwitchId?.let { swId ->
              for (sw in switches) {
                if (sw.id == swId) sw.revealed = true
              }
            }
            setHiddenSpikesArmed(hiddenSpikes, d.armsHiddenSpikeIds, true)
          }
          if (d.triggered && d.anim < 1f) {
            d.anim = min(1f, d.anim + dt * 3.4f)
            d.currentX = d.x + d.runOffsetX * d.anim
          }
        }
        DecorBehavior.BUSH_AMBUSH -> {
          if (!player.dead && !d.triggered && dist < 2.6f) {
            d.triggered = true
            d.deadly = true
            sfx.add(SfxType.TRAP_POP)
            popups.add(Triple(d.currentX + 0.5f, d.currentY - 0.45f, d.popupText.ifBlank { "ANGRY BUSH!" }))
          }
          if (d.triggered && d.anim < 1f) {
            d.anim = min(1f, d.anim + dt * 3.2f)
            d.currentX = d.x + d.runOffsetX * d.anim
            if (d.anim >= 1f) d.deadly = false
          }
          if (!player.dead && d.deadly) {
            val hit = rectsOverlap(
              player.x + 0.12f, player.y + 0.12f, player.right - 0.12f, player.bottom - 0.08f,
              d.currentX + 0.12f, d.currentY + 0.25f, d.currentX + 0.88f, d.currentY + 0.96f,
            )
            if (hit) {
              killed = true
              reason = "ATTACKED BY A BUSH!"
            }
          }
        }
      }
    }

    // 7. Hidden spike traps
    for (hs in hiddenSpikes) {
      if (hs.armed && !hs.triggered && !player.dead) {
        if (hs.pendingDelay) {
          hs.delayTimer -= dt
          if (hs.delayTimer <= 0f) {
            hs.pendingDelay = false
            hs.triggered = true
            hs.popTimer = 0f
            sfx.add(SfxType.TRAP_POP)
            shake = max(shake, 0.24f)
          }
        } else {
          val inZone = player.centerX in hs.triggerXMin..hs.triggerXMax &&
            player.centerY in hs.triggerYMin..hs.triggerYMax
          val triggerCond = (!hs.triggerOnJump || playerJumped) && (!hs.triggerOnFall || player.vy > 1.0f)
          if (inZone && triggerCond) {
            if (hs.activationDelay > 0f) {
              hs.pendingDelay = true
              hs.delayTimer = hs.activationDelay
            } else {
              hs.triggered = true
              hs.popTimer = 0f
              sfx.add(SfxType.TRAP_POP)
              shake = max(shake, 0.24f)
            }
          }
        }
      }
      if (hs.triggered) {
        hs.popTimer += dt
        hs.extendProgress = min(1f, hs.extendProgress + dt * 11f)
        if (!player.dead && hs.extendProgress > 0.35f) {
          val hit = if (!hs.inverted) {
            rectsOverlap(
              player.x + 0.12f, player.y + 0.14f, player.right - 0.12f, player.bottom - 0.04f,
              hs.x + 0.16f, hs.y + 1f - 0.62f * hs.extendProgress, hs.x + 0.84f, hs.y + 0.98f,
            )
          } else {
            rectsOverlap(
              player.x + 0.12f, player.y + 0.04f, player.right - 0.12f, player.bottom - 0.14f,
              hs.x + 0.16f, hs.y + 0.02f, hs.x + 0.84f, hs.y + 0.62f * hs.extendProgress,
            )
          }
          if (hit) {
            killed = true
            reason = "THE FLOOR LIED"
          }
        }
      }
    }

    // 8. Static spikes
    if (!player.dead) {
      for (sp in staticSpikes) {
        val hit = if (!sp.inverted) {
          rectsOverlap(
            player.x + 0.12f, player.y + 0.14f, player.right - 0.12f, player.bottom - 0.04f,
            sp.x + 0.16f, sp.y + 0.38f, sp.x + 0.84f, sp.y + 0.98f,
          )
        } else {
          rectsOverlap(
            player.x + 0.12f, player.y + 0.04f, player.right - 0.12f, player.bottom - 0.14f,
            sp.x + 0.16f, sp.y + 0.02f, sp.x + 0.84f, sp.y + 0.62f,
          )
        }
        if (hit) {
          killed = true
          reason = "OUCH! SHARP."
          break
        }
      }
    }

    // 9. Falling blocks
    for (fb in falling) {
      when (fb.state) {
        FallingState.IDLE -> {
          val inZone = fb.armed && !fb.triggeredByExternal && !player.dead &&
            player.centerX in fb.triggerXMin..fb.triggerXMax &&
            player.centerY <= fb.triggerYMax &&
            player.centerY >= fb.startY - 0.5f
          if (inZone && (!fb.triggerOnJump || playerJumped)) {
            fb.state = FallingState.WARNING
            fb.timer = fb.warnDelay
            sfx.add(SfxType.TRAP_POP)
          }
        }
        FallingState.WARNING -> {
          fb.timer -= dt
          if (fb.timer <= 0f) {
            fb.state = FallingState.FALLING
            fb.vy = 2.0f
          }
        }
        FallingState.FALLING -> {
          fb.vy = min(19f, fb.vy + 46f * dt)
          fb.y += fb.vy * dt
          if (fb.y >= fb.groundStopY) {
            fb.y = fb.groundStopY
            fb.vy = 0f
            fb.state = FallingState.LANDED
            if (fb.safeAfterLand) fb.deadly = false
            shake = max(shake, if (fb.confettiOnly) 0.25f else 0.55f)
            sfx.add(if (fb.confettiOnly) SfxType.DOOR_TROLL else SfxType.CRUMBLE)
            bursts.add(Pair(fb.startX + fb.width * 0.5f, fb.y + fb.height))
            if (fb.confettiOnly) {
              popups.add(Triple(fb.startX + fb.width * 0.5f, fb.y - 0.35f, "BOO!"))
            }
          } else if (!player.dead && fb.deadly && !fb.confettiOnly) {
            val hit = rectsOverlap(
              player.x + 0.10f, player.y + 0.08f, player.right - 0.10f, player.bottom - 0.06f,
              fb.startX + 0.08f, fb.y + 0.08f, fb.startX + fb.width - 0.08f, fb.y + fb.height + 0.05f,
            )
            if (hit) {
              killed = true
              reason = "WATCH YOUR HEAD!"
            }
          }
        }
        FallingState.LANDED -> Unit
      }
    }

    // 10. Springs (including scoot-away & gate/door-toggling springs!)
    for (sp in springs) {
      if (sp.animTimer > 0f) sp.animTimer = max(0f, sp.animTimer - dt)
      if (!sp.scootDone && sp.scootOnApproachX != 0f && !player.dead) {
        val near = hypot(player.centerX - (sp.currentX + 0.5f), player.centerY - (sp.y + 0.5f)) < 1.9f
        if (near) {
          sp.scootDone = true
          sp.currentX = sp.x + sp.scootOnApproachX
          sfx.add(SfxType.DOOR_TROLL)
          popups.add(Triple(sp.currentX + 0.5f, sp.y - 0.45f, "NOPE!"))
        }
      }
      if (!player.dead && player.vy >= -0.5f) {
        val hit = rectsOverlap(
          player.x + 0.05f, player.bottom - 0.35f, player.right - 0.05f, player.bottom + 0.06f,
          sp.currentX + 0.08f, sp.y + 0.45f, sp.currentX + 0.92f, sp.y + 1.0f,
        )
        if (hit) {
          player.vy = sp.bounceSpeed
          if (sp.bounceVx != 0f) player.vx = sp.bounceVx
          player.onGround = false
          player.coyoteTimer = 0f
          player.springAirborne = true
          player.squashX = 0.72f
          player.squashY = 1.32f
          sp.animTimer = 0.35f
          setGatesOpen(gates, sp.opensGateIds, true)
          setGatesOpen(gates, sp.closesGateIds, false)
          setSlidingFloorsArmed(slidingFloors, sp.armsSlidingFloorIds, true)
          if (sp.movesDoorToX != null && sp.movesDoorToY != null) {
            door.x = sp.movesDoorToX
            door.y = sp.movesDoorToY
            popups.add(Triple(door.x + 0.5f, door.y - 0.5f, "WARP!"))
          }
          sfx.add(SfxType.SPRING)
          bursts.add(Pair(sp.currentX + 0.5f, sp.y + 0.5f))
        }
      }
    }

    // 11. Switches (order-dependent, gate-toggling, resetting, & traitor switches!)
    for (sw in switches) {
      if (sw.orderCooldown > 0f) sw.orderCooldown = max(0f, sw.orderCooldown - dt)
      if (!sw.revealed && !player.dead && hypot(player.centerX - (sw.x + 0.5f), player.centerY - (sw.y + 0.5f)) < 2.2f) {
        sw.revealed = true
        popups.add(Triple(sw.x + 0.5f, sw.y - 0.45f, "?!"))
      }
      if (!sw.pressed && !player.dead) {
        val hit = rectsOverlap(
          player.x, player.y, player.right, player.bottom,
          sw.x + 0.12f, sw.y + 0.48f, sw.x + 0.88f, sw.y + 1.0f,
        )
        if (hit) {
          val reqId = sw.requiresSwitchId
          if (reqId != null && switches.none { it.id == reqId && it.pressed }) {
            if (sw.orderCooldown <= 0f) {
              sw.orderCooldown = 0.85f
              sfx.add(SfxType.DOOR_TROLL)
              popups.add(Triple(sw.x + 0.5f, sw.y - 0.4f, "WRONG ORDER!"))
            }
            continue
          }
          sw.pressed = true
          sw.revealed = true
          if (sw.targetGateId >= 0) {
            for (g in gates) {
              if (g.id == sw.targetGateId) g.open = true
            }
          }
          setGatesOpen(gates, sw.closesGateIds, false)
          toggleGates(gates, sw.togglesGateIds)
          resetSwitches(switches, sw.resetsSwitchIds)
          solidifyReactive(reactive, sw.solidifiesReactiveIds)
          sw.triggersFallingId?.let { fId ->
            for (fb in falling) {
              if (fb.id == fId && fb.state == FallingState.IDLE) {
                fb.state = FallingState.WARNING
                fb.timer = fb.warnDelay
              }
            }
          }
          sw.triggersReactiveId?.let { rId ->
            for (rp in reactive) {
              if (rp.id == rId) {
                rp.triggered = true
                rp.solid = true
              }
            }
          }
          for (rh in rushers) {
            if (rh.triggeredBySwitchId == sw.id && !rh.triggered) {
              rh.triggered = true
              rh.warnTimer = rh.warnDelay
              sfx.add(SfxType.TRAP_POP)
            }
          }
          setSlidingFloorsArmed(slidingFloors, sw.disarmsSlidingFloorIds, false)
          setSlidingFloorsArmed(slidingFloors, sw.armsSlidingFloorIds, true)
          setHiddenSpikesArmed(hiddenSpikes, sw.disarmsHiddenSpikeIds, false)
          setHiddenSpikesArmed(hiddenSpikes, sw.armsHiddenSpikeIds, true)
          setRushersArmed(rushers, sw.disarmsRusherIds, false)
          if (sw.revealsHiddenDoor && door.hiddenUntilDecoyId != null) {
            door.hiddenUntilDecoyId = null
            popups.add(Triple(door.x + 0.5f, door.y - 0.55f, "REAL EXIT!"))
          }
          if (sw.locksDoor) {
            door.unlocked = false
            popups.add(Triple(door.x + 0.5f, door.y - 0.55f, "DOOR LOCKED!"))
          }
          if (sw.unlocksDoor || door.requiredSwitchId == sw.id) {
            door.unlocked = true
            popups.add(Triple(door.x + 0.5f, door.y - 0.55f, "REAL OPEN!"))
          }
          if (sw.movesDoorToX != null && sw.movesDoorToY != null) {
            door.x = sw.movesDoorToX
            door.y = sw.movesDoorToY
            bursts.add(Pair(door.x + 0.5f, door.y + 0.5f))
          }
          if (sw.triggersEnvTwist != EnvTwist.NONE) {
            newTwist = sw.triggersEnvTwist
            newTwistDuration = sw.twistDuration
          }
          sfx.add(SfxType.SWITCH)
          popups.add(Triple(sw.x + 0.5f, sw.y - 0.35f, sw.revealsPopup))
          shake = max(shake, 0.25f)
        }
      }
    }

    for (gate in gates) {
      if (gate.open && gate.openProgress < 1f) {
        gate.openProgress = min(1f, gate.openProgress + dt * 3.8f)
      } else if (!gate.open && gate.openProgress > 0f) {
        gate.openProgress = max(0f, gate.openProgress - dt * 4.2f)
      }
    }

    // 12. Checkpoints
    for (cp in checkpoints) {
      if (cp.trollKind == CheckpointTroll.SLIDE_AWAY && cp.trollTriggered && !cp.activated && cp.slideProgress < 1f) {
        cp.slideProgress = min(1f, cp.slideProgress + dt * 4.5f)
        cp.x = cp.baseX + cp.slideOffsetX * cp.slideProgress
      }

      if (!player.dead && !cp.activated) {
        val hit = rectsOverlap(
          player.x, player.y, player.right, player.bottom,
          cp.x + 0.05f, cp.y - 0.2f, cp.x + 0.95f, cp.y + 1.1f,
        )
        if (hit) {
          when (cp.trollKind) {
            CheckpointTroll.SLIDE_AWAY -> {
              if (!cp.trollTriggered) {
                cp.trollTriggered = true
                sfx.add(SfxType.DOOR_TROLL)
                popups.add(Triple(cp.x + 0.5f, cp.y - 0.45f, "EARN IT!"))
              } else if (cp.slideProgress >= 0.95f) {
                cp.activated = true
                player.respawnX = cp.x + 0.14f
                player.respawnY = cp.y + 0.08f
                checkpointGot = true
                sfx.add(SfxType.CHECKPOINT)
                popups.add(Triple(cp.x + 0.5f, cp.y - 0.45f, "FINE, SAVED!"))
              }
            }
            CheckpointTroll.FAKE_SPRING -> {
              if (!cp.trollTriggered) {
                cp.trollTriggered = true
                player.vy = -20.6f
                player.onGround = false
                player.springAirborne = true
                player.squashX = 0.72f
                player.squashY = 1.35f
                sfx.add(SfxType.SPRING)
                popups.add(Triple(cp.x + 0.5f, cp.y - 0.45f, "JK! BOING!"))
                bursts.add(Pair(cp.x + 0.5f, cp.y + 0.3f))
                shake = max(shake, 0.30f)
              }
            }
            CheckpointTroll.TELEPORT_SPAWN -> {
              if (!cp.trollTriggered) {
                cp.trollTriggered = true
                bursts.add(Pair(player.centerX, player.centerY))
                player.x = levelSpawnX
                player.y = levelSpawnY
                player.vx = 0f
                player.vy = 0f
                sfx.add(SfxType.DOOR_TROLL)
                popups.add(Triple(cp.x + 0.5f, cp.y - 0.45f, "WRONG SAVE!"))
              }
            }
            CheckpointTroll.FAKE_CLEAR -> {
              cp.activated = true
              cp.trollTriggered = true
              player.respawnX = cp.x + 0.14f
              player.respawnY = cp.y + 0.08f
              checkpointGot = true
              setSlidingFloorsArmed(slidingFloors, cp.armsSlidingFloorIds, true)
              setHiddenSpikesArmed(hiddenSpikes, cp.armsHiddenSpikeIds, true)
              if (cp.movesDoorToX != null && cp.movesDoorToY != null) {
                door.x = cp.movesDoorToX
                door.y = cp.movesDoorToY
              }
              sfx.add(SfxType.DOOR_TROLL)
              bursts.add(Pair(cp.x + 0.5f, cp.y + 0.2f))
              popups.add(Triple(cp.x + 0.5f, cp.y - 0.5f, "STAGE CLEAR?! JK!"))
            }
            CheckpointTroll.JOKE_SAVE -> {
              cp.activated = true
              player.respawnX = cp.x + 0.14f
              player.respawnY = cp.y + 0.08f
              checkpointGot = true
              sfx.add(SfxType.CHECKPOINT)
              popups.add(Triple(cp.x + 0.5f, cp.y - 0.45f, "OK, REAL ONE!"))
            }
            CheckpointTroll.NORMAL -> {
              cp.activated = true
              player.respawnX = cp.x + 0.14f
              player.respawnY = cp.y + 0.08f
              checkpointGot = true
              sfx.add(SfxType.CHECKPOINT)
              popups.add(Triple(cp.x + 0.5f, cp.y - 0.45f, "SAVED!"))
            }
          }
        }
      }
    }

    // 14. Decoy Exit Doors
    for (dd in decoyDoors) {
      if (dd.vanished) continue
      if (!dd.triggered && !player.dead) {
        val dist = abs(player.centerX - (dd.x + 0.5f))
        if (dist < 1.25f && abs(player.centerY - (dd.y + 0.5f)) < 1.8f) {
          dd.triggered = true
          dd.anim = 0f
          sfx.add(SfxType.DOOR_TROLL)
          when (dd.behavior) {
            DecoyDoorBehavior.POOF_FAKE -> {
              dd.vanished = true
              bursts.add(Pair(dd.x + 0.5f, dd.y + 0.5f))
              popups.add(Triple(dd.x + 0.5f, dd.y - 0.55f, "NICE TRY!"))
              shake = max(shake, 0.25f)
              if (door.hiddenUntilDecoyId == dd.id) {
                door.hiddenUntilDecoyId = null
                popups.add(Triple(door.x + 0.5f, door.y - 0.65f, "OVER HERE!"))
              }
              setSlidingFloorsArmed(slidingFloors, dd.armsSlidingFloorIds, true)
              setHiddenSpikesArmed(hiddenSpikes, dd.armsHiddenSpikeIds, true)
            }
            DecoyDoorBehavior.RUN_AWAY -> {
              popups.add(Triple(dd.x + 0.5f, dd.y - 0.55f, "BYE!"))
            }
            DecoyDoorBehavior.BOUNCE_UP -> {
              player.vy = -20.6f
              player.onGround = false
              player.coyoteTimer = 0f
              player.springAirborne = true
              player.squashX = 0.72f
              player.squashY = 1.32f
              popups.add(Triple(dd.x + 0.5f, dd.y - 0.55f, "WHEEE!"))
              bursts.add(Pair(dd.x + 0.5f, dd.y + 0.5f))
            }
            DecoyDoorBehavior.SWAP_WITH_REAL -> {
              val oldDx = door.x
              val oldDy = door.y
              door.x = dd.x
              door.y = dd.y
              dd.x = oldDx
              dd.y = oldDy
              dd.vanished = true
              if (door.hiddenUntilDecoyId == dd.id) door.hiddenUntilDecoyId = null
              bursts.add(Pair(door.x + 0.5f, door.y + 0.5f))
              popups.add(Triple(door.x + 0.5f, door.y - 0.6f, "SWITCHEROO!"))
            }
            DecoyDoorBehavior.TWIST_REVERSE -> {
              dd.vanished = true
              newTwist = EnvTwist.REVERSE_CONTROLS
              newTwistDuration = 2.8f
              bursts.add(Pair(dd.x + 0.5f, dd.y + 0.5f))
              popups.add(Triple(dd.x + 0.5f, dd.y - 0.55f, "BRAIN FLIPPED!"))
              if (door.hiddenUntilDecoyId == dd.id) door.hiddenUntilDecoyId = null
            }
          }
        }
      }
      if (dd.triggered && dd.behavior == DecoyDoorBehavior.RUN_AWAY && !dd.vanished) {
        dd.anim += dt * 2.8f
        if (dd.anim >= 1f) {
          dd.x = dd.baseX + dd.runOffsetX
          dd.y = dd.baseY
          dd.vanished = true
          bursts.add(Pair(dd.x + 0.5f, dd.y + 0.5f))
          popups.add(Triple(dd.x + 0.5f, dd.y - 0.55f, "POOF!"))
          if (door.hiddenUntilDecoyId == dd.id) {
            door.hiddenUntilDecoyId = null
          }
          setSlidingFloorsArmed(slidingFloors, dd.armsSlidingFloorIds, true)
          setHiddenSpikesArmed(hiddenSpikes, dd.armsHiddenSpikeIds, true)
          val linkedSwitchId = dd.triggersSwitchId
          if (linkedSwitchId != null) {
            for (sw in switches) {
              if (sw.id == linkedSwitchId && !sw.pressed) {
                sw.revealed = true
                sw.pressed = true
                for (g in gates) {
                  if (g.id == sw.targetGateId) g.open = true
                }
                setSlidingFloorsArmed(slidingFloors, sw.disarmsSlidingFloorIds, false)
                setHiddenSpikesArmed(hiddenSpikes, sw.disarmsHiddenSpikeIds, false)
                setRushersArmed(rushers, sw.disarmsRusherIds, false)
                if (sw.revealsHiddenDoor && door.hiddenUntilDecoyId != null) {
                  door.hiddenUntilDecoyId = null
                }
                if (door.requiredSwitchId == sw.id) {
                  door.unlocked = true
                }
                sfx.add(SfxType.SWITCH)
                popups.add(Triple(sw.x + 0.5f, sw.y - 0.35f, sw.revealsPopup))
              }
            }
          }
        } else {
          dd.x = dd.baseX + dd.runOffsetX * dd.anim
          dd.y = dd.baseY - abs(sin(dd.anim * PI.toFloat() * 2f)) * 0.5f
        }
      }
    }

    // 15. Environmental Twist Zones
    if (!player.dead) {
      for (ez in envZones) {
        if (player.centerX in ez.xMin..ez.xMax && player.centerY in ez.yMin..ez.yMax) {
          zoneTwist = ez.twist
          if (!ez.announced) {
            ez.announced = true
            sfx.add(SfxType.DOOR_TROLL)
            popups.add(Triple(player.centerX, player.y - 0.65f, ez.bannerText))
          }
        }
      }
    }

    // 16. Real Finish Door (approach conditions, decoy swaps, 1- or 2-stage hops!)
    if (door.lockCooldown > 0f) {
      door.lockCooldown = max(0f, door.lockCooldown - dt)
    }

    if (!player.dead && door.unlocked && door.hiddenUntilDecoyId == null) {
      val distToDoor = abs(player.centerX - (door.x + 0.5f))

      // Optional shell-game swap with decoy on approach
      val swapDecoyId = door.swapsWithDecoyOnApproachId
      if (swapDecoyId != null && !door.swapsDone && distToDoor < 2.2f && abs(player.centerY - (door.y + 0.5f)) < 2.2f) {
        val targetDecoy = decoyDoors.firstOrNull { it.id == swapDecoyId }
        if (targetDecoy != null) {
          door.swapsDone = true
          val oldX = door.x
          val oldY = door.y
          door.x = targetDecoy.x
          door.y = targetDecoy.y
          targetDecoy.x = oldX
          targetDecoy.y = oldY
          sfx.add(SfxType.DOOR_TROLL)
          bursts.add(Pair(door.x + 0.5f, door.y + 0.5f))
          popups.add(Triple(door.x + 0.5f, door.y - 0.6f, "SWAP!"))
        }
      }

      // NO_JUMP_NEARBY rule: jumping near the door locks it briefly!
      if (door.approachRule == DoorApproachRule.NO_JUMP_NEARBY && playerJumped &&
        distToDoor < 3.2f && abs(player.centerY - (door.y + 0.5f)) < 3.0f
      ) {
        door.lockCooldown = 0.75f
        sfx.add(SfxType.DOOR_TROLL)
        popups.add(Triple(door.x + 0.5f, door.y - 0.65f, "DON'T JUMP!"))
      }

      val hasHop1 = door.trollHopOffsetX != 0f || door.trollHopOffsetY != 0f
      val hasHop2 = door.secondHopOffsetX != 0f || door.secondHopOffsetY != 0f
      if (!door.trollHopDone && !door.trollHopping) {
        if (distToDoor < 2.2f && abs(player.centerY - (door.y + 0.5f)) < 2.5f) {
          if (door.hopStage == 0 && hasHop1) {
            door.trollHopping = true
            door.trollAnim = 0f
            door.hopStartX = door.x
            door.hopStartY = door.y
            door.hopTargetX = door.baseX + door.trollHopOffsetX
            door.hopTargetY = door.baseY + door.trollHopOffsetY
            door.hopStage = 1
            sfx.add(SfxType.DOOR_TROLL)
            popups.add(
              Triple(
                door.x + 0.5f,
                door.y - 0.6f,
                if (door.trollHopOffsetY < 0f) "UP HERE!" else "NOPE!",
              ),
            )
          } else if (door.hopStage == 1 && hasHop2) {
            door.trollHopping = true
            door.trollAnim = 0f
            door.hopStartX = door.x
            door.hopStartY = door.y
            door.hopTargetX = door.x + door.secondHopOffsetX
            door.hopTargetY = door.y + door.secondHopOffsetY
            door.hopStage = 2
            sfx.add(SfxType.DOOR_TROLL)
            popups.add(Triple(door.x + 0.5f, door.y - 0.6f, "ONE MORE!"))
          }
        }
      }
      if (door.trollHopping) {
        door.trollAnim += dt * 3.8f
        if (door.trollAnim >= 1f) {
          door.x = door.hopTargetX
          door.y = door.hopTargetY
          door.trollHopping = false
          if (door.hopStage >= 2 || !hasHop2) {
            door.trollHopDone = true
          }
        } else {
          val dy = door.hopTargetY - door.hopStartY
          door.x = door.hopStartX + (door.hopTargetX - door.hopStartX) * door.trollAnim
          door.y = door.hopStartY + dy * door.trollAnim -
            if (dy == 0f) sin(door.trollAnim * PI.toFloat()) * 1.4f else 0f
        }
      } else {
        val hitDoor = rectsOverlap(
          player.x, player.y, player.right, player.bottom,
          door.x + 0.12f, door.y + 0.1f, door.x + 0.88f, door.y + 1.0f,
        )
        if (hitDoor && door.lockCooldown <= 0f) {
          val canEnter = when (door.approachRule) {
            DoorApproachRule.ANY -> true
            DoorApproachRule.NO_JUMP_NEARBY -> true
            DoorApproachRule.FROM_RIGHT -> {
              if (player.centerX > door.x + 0.55f || player.vx < -0.35f) {
                true
              } else {
                door.lockCooldown = 0.45f
                sfx.add(SfxType.DOOR_TROLL)
                popups.add(Triple(door.x + 0.5f, door.y - 0.65f, "BACK SIDE ONLY!"))
                false
              }
            }
            DoorApproachRule.FROM_LEFT -> {
              if (player.centerX < door.x + 0.45f || player.vx > 0.35f) {
                true
              } else {
                door.lockCooldown = 0.45f
                sfx.add(SfxType.DOOR_TROLL)
                popups.add(Triple(door.x + 0.5f, door.y - 0.65f, "LEFT SIDE ONLY!"))
                false
              }
            }
            DoorApproachRule.FROM_ABOVE -> {
              if (player.vy > 0.6f && player.bottom <= door.y + 0.72f) {
                true
              } else {
                door.lockCooldown = 0.40f
                sfx.add(SfxType.DOOR_TROLL)
                popups.add(Triple(door.x + 0.5f, door.y - 0.65f, "DROP IN ABOVE!"))
                false
              }
            }
            DoorApproachRule.WAIT_STILL -> {
              if (abs(player.vx) < 0.25f && playerStillSec >= door.waitRequiredSec) {
                true
              } else {
                door.lockCooldown = 0.35f
                sfx.add(SfxType.DOOR_TROLL)
                popups.add(Triple(door.x + 0.5f, door.y - 0.65f, "STAND STILL!"))
                false
              }
            }
            DoorApproachRule.AFTER_FAKE_LOCK -> {
              if (door.fakeLockTripped) {
                true
              } else {
                door.fakeLockTripped = true
                door.lockCooldown = 0.60f
                shake = max(shake, 0.25f)
                sfx.add(SfxType.DOOR_TROLL)
                popups.add(Triple(door.x + 0.5f, door.y - 0.65f, "LOCKED?! JK!"))
                false
              }
            }
            DoorApproachRule.WHILE_AIRBORNE -> {
              if (!player.onGround) {
                true
              } else {
                door.lockCooldown = 0.40f
                sfx.add(SfxType.DOOR_TROLL)
                popups.add(Triple(door.x + 0.5f, door.y - 0.65f, "JUMP IN!"))
                false
              }
            }
          }
          if (canEnter) {
            cleared = true
            sfx.add(SfxType.LEVEL_CLEAR)
            bursts.add(Pair(door.x + 0.5f, door.y + 0.5f))
          }
        }
      }
    }

    events.killed = killed
    events.deathReason = reason
    events.checkpointActivated = checkpointGot
    events.levelCleared = cleared
    events.shake = shake
    events.triggeredEnvTwist = newTwist
    events.triggeredTwistDuration = newTwistDuration
    events.activeZoneTwist = zoneTwist
    return events
  }

  private fun setHiddenSpikesArmed(list: List<HiddenSpikeTrap>, ids: List<Int>, armed: Boolean) {
    if (ids.isEmpty()) return
    for (i in list.indices) {
      val item = list[i]
      if (ids.contains(item.id)) item.armed = armed
    }
  }

  private fun setSlidingFloorsArmed(list: List<SlidingFloorTrap>, ids: List<Int>, armed: Boolean) {
    if (ids.isEmpty()) return
    for (i in list.indices) {
      val item = list[i]
      if (ids.contains(item.id)) item.armed = armed
    }
  }

  private fun setRushersArmed(list: List<RushingHazard>, ids: List<Int>, armed: Boolean) {
    if (ids.isEmpty()) return
    for (i in list.indices) {
      val item = list[i]
      if (ids.contains(item.id)) item.armed = armed
    }
  }

  private fun setFallingArmed(list: List<FallingBlockTrap>, ids: List<Int>, armed: Boolean) {
    if (ids.isEmpty()) return
    for (i in list.indices) {
      val item = list[i]
      if (ids.contains(item.id)) item.armed = armed
    }
  }

  private fun setGatesOpen(list: List<GateBarrier>, ids: List<Int>, open: Boolean) {
    if (ids.isEmpty()) return
    for (i in list.indices) {
      val g = list[i]
      if (ids.contains(g.id)) g.open = open
    }
  }

  private fun toggleGates(list: List<GateBarrier>, ids: List<Int>) {
    if (ids.isEmpty()) return
    for (i in list.indices) {
      val g = list[i]
      if (ids.contains(g.id)) g.open = !g.open
    }
  }

  private fun resetSwitches(list: List<SwitchPlate>, ids: List<Int>) {
    if (ids.isEmpty()) return
    for (i in list.indices) {
      val s = list[i]
      if (ids.contains(s.id)) s.pressed = false
    }
  }

  private fun solidifyReactive(list: List<ReactivePlatform>, ids: List<Int>) {
    if (ids.isEmpty()) return
    for (i in list.indices) {
      val rp = list[i]
      if (ids.contains(rp.id)) {
        rp.solid = true
        rp.triggered = true
        rp.settled = true
      }
    }
  }

  private fun rectsOverlap(
    l1: Float, t1: Float, r1: Float, b1: Float,
    l2: Float, t2: Float, r2: Float, b2: Float,
  ): Boolean = r1 > l2 && l1 < r2 && b1 > t2 && t1 < b2
}
