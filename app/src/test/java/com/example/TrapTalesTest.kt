package com.example

import com.example.traptales.levels.LevelDefinition
import com.example.traptales.levels.LevelRegistry
import com.example.traptales.levels.WorldCatalog
import com.example.traptales.player.InputState
import com.example.traptales.player.PlayerController
import com.example.traptales.player.PlayerState
import com.example.traptales.player.SolidRect
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.FallingState
import com.example.traptales.traps.TrapSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrapTalesTest {

  private fun stepTraps(
    trapSystem: TrapSystem,
    player: PlayerState,
    lvl: LevelDefinition,
    dt: Float = 0.016f,
  ) = trapSystem.updateAll(
    player = player,
    dt = dt,
    hiddenSpikes = lvl.hiddenSpikes,
    staticSpikes = lvl.staticSpikes,
    disappearing = lvl.disappearing,
    fakeSafe = lvl.fakeSafe,
    moving = lvl.moving,
    reactive = lvl.reactive,
    slidingFloors = lvl.slidingFloors,
    rushers = lvl.rushers,
    falling = lvl.falling,
    switches = lvl.switches,
    gates = lvl.gates,
    ghostWalls = lvl.ghostWalls,
    springs = lvl.springs,
    checkpoints = lvl.checkpoints,
    decoyDoors = lvl.decoyDoors,
    envZones = lvl.envZones,
    decor = lvl.decor,
    routeZones = lvl.routeZones,
    door = lvl.door,
  )

  private fun layoutFingerprint(lvl: LevelDefinition): String = buildString {
    append("T:").append(lvl.tiles.sortedWith(compareBy({ it.x }, { it.y })).joinToString(",") { "${it.x}:${it.y}" })
    append("|SS:").append(lvl.staticSpikes.joinToString(",") { "${it.x}:${it.y}:${it.inverted}" })
    append("|HS:").append(lvl.hiddenSpikes.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.activationDelay}:${it.armed}" })
    append("|SF:").append(lvl.slidingFloors.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.targetX}:${it.targetY}:${it.returnAfterDelay}:${it.armed}" })
    append("|DP:").append(lvl.disappearing.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}" })
    append("|FS:").append(lvl.fakeSafe.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}" })
    append("|MV:").append(lvl.moving.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.endX}:${it.endY}:${it.width}" })
    append("|RC:").append(lvl.reactive.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.behavior}" })
    append("|RH:").append(lvl.rushers.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.targetX}:${it.targetY}:${it.armed}" })
    append("|FB:").append(lvl.falling.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.confettiOnly}:${it.armed}" })
    append("|SW:").append(lvl.switches.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.targetGateId}:${it.hidden}" })
    append("|GT:").append(lvl.gates.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.heightTiles}" })
    append("|GW:").append(lvl.ghostWalls.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}:${it.height}" })
    append("|SP:").append(lvl.springs.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.bounceSpeed}" })
    append("|CP:").append(lvl.checkpoints.joinToString(",") { "${it.id}:${it.baseX}:${it.baseY}:${it.trollKind}" })
    append("|DD:").append(lvl.decoyDoors.joinToString(",") { "${it.id}:${it.baseX}:${it.baseY}:${it.behavior}" })
    append("|EZ:").append(lvl.envZones.joinToString(",") { "${it.id}:${it.xMin}:${it.xMax}:${it.twist}" })
    append("|RZ:").append(lvl.routeZones.joinToString(",") { "${it.id}:${it.label}:${it.xMin}:${it.xMax}:${it.yMin}:${it.yMax}" })
    append("|DR:").append("${lvl.door.baseX}:${lvl.door.baseY}:${lvl.door.trollHopOffsetX}:${lvl.door.trollHopOffsetY}:${lvl.door.secondHopOffsetX}:${lvl.door.secondHopOffsetY}")
  }

  private fun assertValidBatch(range: IntRange, expectedWorldId: Int) {
    val levels = range.map { LevelRegistry.getLevel(it) }
    val world = WorldCatalog.byId(expectedWorldId)
    assertEquals(10, levels.size)
    assertEquals("Batch titles must be unique", 10, levels.map { it.title }.toSet().size)
    assertEquals("Batch layouts must be unique", 10, levels.map { layoutFingerprint(it) }.toSet().size)

    for (lvl in levels) {
      assertEquals("Stage ${lvl.id} worldId", expectedWorldId, lvl.worldId)
      assertEquals("Stage ${lvl.id} worldName", world.name, lvl.worldName)
      assertEquals("Stage ${lvl.id} width", 22, lvl.widthTiles)
      assertEquals("Stage ${lvl.id} height", 12, lvl.heightTiles)
      assertTrue("Stage ${lvl.id} must be chamber", lvl.palette.isChamber)
      assertTrue("Stage ${lvl.id} spawn X in bounds", lvl.spawnX in 1f..20f)
      assertTrue("Stage ${lvl.id} spawn Y in bounds", lvl.spawnY in 1f..10.5f)
      assertTrue("Stage ${lvl.id} door X in bounds", lvl.door.baseX in 1f..20f)
      assertTrue("Stage ${lvl.id} door Y in bounds", lvl.door.baseY in 1f..11f)
      assertTrue(
        "Stage ${lvl.id} solid ground under spawn (${lvl.spawnX}, ${lvl.spawnY})",
        lvl.tiles.any { it.x == lvl.spawnX.toInt() && it.y == (lvl.spawnY + 1f).toInt() },
      )
      assertTrue(
        "Stage ${lvl.id} outer walls present",
        lvl.tiles.any { it.x == 0 && it.y == 6 } && lvl.tiles.any { it.x == 21 && it.y == 6 },
      )

      val gateIds = lvl.gates.map { it.id }.toSet()
      val switchIds = lvl.switches.map { it.id }.toSet()
      val decoyIds = lvl.decoyDoors.map { it.id }.toSet()
      val fallingIds = lvl.falling.map { it.id }.toSet()
      val reactiveIds = lvl.reactive.map { it.id }.toSet()
      val slidingIds = lvl.slidingFloors.map { it.id }.toSet()
      val hiddenIds = lvl.hiddenSpikes.map { it.id }.toSet()
      val rusherIds = lvl.rushers.map { it.id }.toSet()

      lvl.door.requiredSwitchId?.let { assertTrue("Stage ${lvl.id} door requiredSwitchId=$it missing", it in switchIds) }
      lvl.door.hiddenUntilDecoyId?.let { assertTrue("Stage ${lvl.id} door hiddenUntilDecoyId=$it missing", it in decoyIds) }

      for (sw in lvl.switches) {
        if (sw.targetGateId >= 0) assertTrue("Stage ${lvl.id} switch ${sw.id} gate ${sw.targetGateId} missing", sw.targetGateId in gateIds)
        sw.triggersFallingId?.let { assertTrue("Stage ${lvl.id} switch ${sw.id} falling $it missing", it in fallingIds) }
        sw.triggersReactiveId?.let { assertTrue("Stage ${lvl.id} switch ${sw.id} reactive $it missing", it in reactiveIds) }
        sw.disarmsSlidingFloorIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} sliding $it missing", it in slidingIds) }
        sw.disarmsHiddenSpikeIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} spike $it missing", it in hiddenIds) }
        sw.disarmsRusherIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} rusher $it missing", it in rusherIds) }
      }
      for (dd in lvl.decoyDoors) {
        dd.triggersSwitchId?.let { assertTrue("Stage ${lvl.id} decoy ${dd.id} switch $it missing", it in switchIds) }
        dd.armsSlidingFloorIds.forEach { assertTrue("Stage ${lvl.id} decoy ${dd.id} sliding $it missing", it in slidingIds) }
        dd.armsHiddenSpikeIds.forEach { assertTrue("Stage ${lvl.id} decoy ${dd.id} spike $it missing", it in hiddenIds) }
      }
      for (rh in lvl.rushers) {
        rh.triggeredBySwitchId?.let { assertTrue("Stage ${lvl.id} rusher ${rh.id} switch $it missing", it in switchIds) }
      }
      for (rz in lvl.routeZones) {
        rz.armsHiddenSpikeIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} arm spike $it missing", it in hiddenIds) }
        rz.disarmsHiddenSpikeIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} disarm spike $it missing", it in hiddenIds) }
        rz.armsSlidingFloorIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} arm sliding $it missing", it in slidingIds) }
        rz.disarmsSlidingFloorIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} disarm sliding $it missing", it in slidingIds) }
        rz.armsRusherIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} arm rusher $it missing", it in rusherIds) }
        rz.disarmsRusherIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} disarm rusher $it missing", it in rusherIds) }
        rz.armsFallingIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} arm falling $it missing", it in fallingIds) }
        rz.disarmsFallingIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} disarm falling $it missing", it in fallingIds) }
      }
    }
  }

  @Test
  fun playerMovementJumpLowGravityAndSpringLaunchWork() {
    val controller = PlayerController()
    val normal = PlayerState().apply { resetTo(2f, 8f) }
    val floaty = PlayerState().apply { resetTo(2f, 8f) }
    val springy = PlayerState().apply { resetTo(2f, 8f) }
    val ground = listOf(SolidRect(0f, 9f, 20f, 12f))

    repeat(20) {
      controller.update(normal, InputState(), ground, 0.016f)
      controller.update(floaty, InputState(), ground, 0.016f)
      controller.update(springy, InputState(), ground, 0.016f)
    }
    assertTrue("Player rests cleanly on ground", normal.onGround)

    val jumpRes = controller.update(normal, InputState(right = true, jumpHeld = true, jumpJustPressed = true), ground, 0.016f)
    controller.update(floaty, InputState(right = true, jumpHeld = true, jumpJustPressed = true), ground, 0.016f, gravityMultiplier = 0.56f)
    assertTrue("Jump fires", jumpRes.jumped)
    assertFalse("Player becomes airborne", normal.onGround)

    repeat(10) {
      controller.update(normal, InputState(right = true, jumpHeld = true), ground, 0.016f, gravityMultiplier = 1f)
      controller.update(floaty, InputState(right = true, jumpHeld = true), ground, 0.016f, gravityMultiplier = 0.56f)
    }
    assertTrue("Low gravity jump climbs higher", floaty.y < normal.y)

    springy.vy = -18.5f
    springy.onGround = false
    springy.springAirborne = true
    var minBottom = springy.bottom
    repeat(40) {
      controller.update(springy, InputState(jumpHeld = false), ground, 0.016f)
      if (springy.bottom < minBottom) minBottom = springy.bottom
    }
    assertTrue("Spring clears y=5.0 ledge without holding Jump (minBottom=$minBottom)", minBottom < 5.0f)
  }

  @Test
  fun world01WrongDecisionsBatchTests() {
    assertValidBatch(1..10, expectedWorldId = 1)
    val ts = TrapSystem()
    val player = PlayerState()

    // L1: False Floor drops when stepped on
    val l1 = LevelRegistry.getLevel(1)
    player.resetTo(8.5f, 8.05f)
    repeat(40) { stepTraps(ts, player, l1) }
    assertTrue("L1 dropping floor completes", l1.slidingFloors.first().done)

    // L2: Mutually exclusive LOW vs HIGH route choices
    val l2Low = LevelRegistry.getLevel(2)
    player.resetTo(7.5f, 8.05f)
    stepTraps(ts, player, l2Low)
    assertTrue("L2 LOW arms rusher", l2Low.rushers.first().armed)
    assertFalse("L2 LOW keeps sliding floor disarmed", l2Low.slidingFloors.first().armed)
    player.resetTo(7.5f, 5.0f)
    stepTraps(ts, player, l2Low)
    assertFalse("L2 HIGH blocked after LOW chosen", l2Low.slidingFloors.first().armed)

    // L3: Shy exit door hops right + rusher drops
    val l3 = LevelRegistry.getLevel(3)
    player.resetTo(14.5f, 8.05f)
    repeat(60) { stepTraps(ts, player, l3) }
    assertTrue("L3 door hops", l3.door.trollHopDone)
    assertEquals(18.5f, l3.door.x, 0.05f)
    assertTrue("L3 rusher finishes", l3.rushers.first().done)

    // L4: Split bridge moves left & right
    val l4 = LevelRegistry.getLevel(4)
    player.resetTo(9.0f, 8.05f)
    repeat(30) { stepTraps(ts, player, l4) }
    assertTrue("L4 left half slides left", l4.slidingFloors[0].x < l4.slidingFloors[0].startX)
    assertTrue("L4 right half slides right", l4.slidingFloors[1].x > l4.slidingFloors[1].startX)

    // L6: Decoy reveals real upper exit and arms spike
    val l6 = LevelRegistry.getLevel(6)
    player.resetTo(17.5f, 8.05f)
    stepTraps(ts, player, l6)
    assertNull("L6 decoy reveals exit", l6.door.hiddenUntilDecoyId)
    assertTrue("L6 decoy arms floor spike", l6.hiddenSpikes.first().armed)

    // L7: Ghost wall conceals hidden switch disarming floor trap
    val l7 = LevelRegistry.getLevel(7)
    player.resetTo(12.2f, 8.05f)
    stepTraps(ts, player, l7)
    assertTrue("L7 ghost wall discovered", l7.ghostWalls.first().discovered)
    player.resetTo(13.0f, 8.05f)
    stepTraps(ts, player, l7)
    assertTrue("L7 hidden switch opens gate", l7.gates.first().open)
    assertFalse("L7 hidden switch disarms floor drop", l7.slidingFloors.first().armed)

    // L8: Delayed spike waits before popping
    val l8 = LevelRegistry.getLevel(8)
    player.resetTo(11.5f, 8.05f)
    stepTraps(ts, player, l8, dt = 0.016f)
    assertTrue("L8 spike enters pendingDelay", l8.hiddenSpikes.first().pendingDelay)
    assertFalse("L8 spike not popped immediately", l8.hiddenSpikes.first().triggered)
    repeat(30) { stepTraps(ts, player, l8, dt = 0.016f) }
    assertTrue("L8 spike pops after delay", l8.hiddenSpikes.first().triggered)

    // L9: Safe switch opens gate and disarms rusher
    val l9 = LevelRegistry.getLevel(9)
    player.resetTo(6.0f, 5.0f)
    stepTraps(ts, player, l9)
    assertTrue("L9 left switch opens gate", l9.gates.first().open)
    assertFalse("L9 left switch disarms rusher", l9.rushers.first().armed)

    // L10: Post-checkpoint route mutation arms second sliding floor
    val l10 = LevelRegistry.getLevel(10)
    player.resetTo(12.6f, 8.05f)
    stepTraps(ts, player, l10)
    assertTrue("L10 checkpoint activated", l10.checkpoints.first().activated)
    assertFalse("L10 second slab starts disarmed", l10.slidingFloors[1].armed)
    player.resetTo(14.0f, 8.05f)
    stepTraps(ts, player, l10)
    assertTrue("L10 post-save slab arms", l10.slidingFloors[1].armed)
  }

  @Test
  fun world02EnvDeceptionBatchTests() {
    assertValidBatch(11..20, expectedWorldId = 2)
    val ts = TrapSystem()
    val player = PlayerState()

    val l11 = LevelRegistry.getLevel(11)
    player.resetTo(7.5f, 8.05f)
    repeat(20) { stepTraps(ts, player, l11) }
    assertTrue("L11 shy bridge triggers", l11.reactive.first().triggered)

    val l12 = LevelRegistry.getLevel(12)
    player.resetTo(10.2f, 8.05f)
    stepTraps(ts, player, l12)
    assertTrue("L12 ghost wall discovered", l12.ghostWalls.first().discovered)

    val l13 = LevelRegistry.getLevel(13)
    player.resetTo(6.0f, 8.05f)
    assertEquals(EnvTwist.REVERSE_CONTROLS, stepTraps(ts, player, l13).activeZoneTwist)

    val l14 = LevelRegistry.getLevel(14)
    player.resetTo(6.0f, 8.05f)
    assertEquals(EnvTwist.LOW_FRICTION, stepTraps(ts, player, l14).activeZoneTwist)

    val l15 = LevelRegistry.getLevel(15)
    player.resetTo(6.0f, 8.05f)
    assertEquals(EnvTwist.LOW_GRAVITY, stepTraps(ts, player, l15).activeZoneTwist)

    val l16 = LevelRegistry.getLevel(16)
    player.resetTo(8.5f, 8.0f - player.height)
    player.onGround = true
    repeat(20) { stepTraps(ts, player, l16) }
    assertTrue("L16 elevator tease triggers", l16.reactive.first().triggered)

    val l18 = LevelRegistry.getLevel(18)
    player.resetTo(17.5f, 8.05f)
    repeat(30) { stepTraps(ts, player, l18) }
    assertNull("L18 decoy reveals left door", l18.door.hiddenUntilDecoyId)

    val l20 = LevelRegistry.getLevel(20)
    player.resetTo(5.5f, 5.05f)
    stepTraps(ts, player, l20)
    assertTrue("L20 switch opens gate", l20.gates.first().open)
    assertNotEquals("L20 switch drops stepping stone", FallingState.IDLE, l20.falling.first().state)
  }

  @Test
  fun world03DecisionMazeBatchTests() {
    assertValidBatch(21..30, expectedWorldId = 3)
    val ts = TrapSystem()
    val player = PlayerState()

    val l21 = LevelRegistry.getLevel(21)
    player.resetTo(6.0f, 8.05f)
    stepTraps(ts, player, l21)
    assertTrue("L21 LOW fork arms spike 1", l21.hiddenSpikes[0].armed)
    assertFalse("L21 LOW fork keeps floor disarmed", l21.slidingFloors[0].armed)

    val l22 = LevelRegistry.getLevel(22)
    player.resetTo(7.0f, 5.0f)
    stepTraps(ts, player, l22)
    assertTrue("L22 MID lane arms sliding floor", l22.slidingFloors[0].armed)
    assertFalse("L22 MID lane does not arm rusher", l22.rushers[0].armed)

    val l24 = LevelRegistry.getLevel(24)
    player.resetTo(12.0f, 8.05f)
    stepTraps(ts, player, l24)
    assertTrue("L24 hidden switch opens gate", l24.gates.first().open)
    assertNull("L24 hidden switch reveals door", l24.door.hiddenUntilDecoyId)

    val l26 = LevelRegistry.getLevel(26)
    player.resetTo(11.0f, 3.0f)
    stepTraps(ts, player, l26)
    assertNull("L26 upper route reveals real door", l26.door.hiddenUntilDecoyId)

    val l28 = LevelRegistry.getLevel(28)
    player.resetTo(14.0f, 8.05f)
    stepTraps(ts, player, l28)
    assertTrue("L28 bounce decoy launches player upward", player.vy < -10f)

    val l29 = LevelRegistry.getLevel(29)
    player.resetTo(12.2f, 8.05f)
    stepTraps(ts, player, l29)
    assertTrue("L29 checkpoint activates", l29.checkpoints.first().activated)
    player.resetTo(13.5f, 8.05f)
    stepTraps(ts, player, l29)
    assertTrue("L29 post-save floor trap arms", l29.slidingFloors[1].armed)

    val l30 = LevelRegistry.getLevel(30)
    player.resetTo(8.5f, 2.05f)
    stepTraps(ts, player, l30)
    assertTrue("L30 switch opens gate and unlocks door", l30.gates.first().open && l30.door.unlocked)
    assertFalse("L30 switch disarms rusher", l30.rushers.first().armed)
    assertFalse("L30 switch disarms sliding floor", l30.slidingFloors.first().armed)
    assertNull("L30 switch reveals real door", l30.door.hiddenUntilDecoyId)
  }

  @Test
  fun world04TimeAndMotionBatchTests() {
    assertValidBatch(31..40, expectedWorldId = 4)
    val ts = TrapSystem()
    val player = PlayerState()

    val l31 = LevelRegistry.getLevel(31)
    player.resetTo(6.5f, 8.05f)
    stepTraps(ts, player, l31, dt = 0.016f)
    assertTrue("L31 delayed spike enters pendingDelay", l31.hiddenSpikes[0].pendingDelay)
    repeat(35) { stepTraps(ts, player, l31, dt = 0.016f) }
    assertTrue("L31 delayed spike pops after wait", l31.hiddenSpikes[0].triggered)

    val l32 = LevelRegistry.getLevel(32)
    player.resetTo(7.5f, 8.05f)
    repeat(160) { stepTraps(ts, player, l32, dt = 0.016f) }
    assertTrue("L32 returning slab returns to start", l32.slidingFloors[0].returning && l32.slidingFloors[0].done)
    assertEquals(l32.slidingFloors[0].startY, l32.slidingFloors[0].y, 0.05f)

    val l33 = LevelRegistry.getLevel(33)
    player.resetTo(8.0f, 8.05f)
    repeat(120) { stepTraps(ts, player, l33, dt = 0.016f) }
    assertTrue("L33 horizontal rusher finishes", l33.rushers[0].done)

    val l36 = LevelRegistry.getLevel(36)
    player.resetTo(5.0f, 8.05f)
    stepTraps(ts, player, l36)
    assertNotEquals("L36 falling stepping stone activates", FallingState.IDLE, l36.falling[0].state)

    val l40 = LevelRegistry.getLevel(40)
    player.resetTo(10.5f, 8.05f)
    stepTraps(ts, player, l40)
    assertTrue("L40 checkpoint saves", l40.checkpoints[0].activated)
  }

  @Test
  fun world05PsychTrapsBatchTests() {
    assertValidBatch(41..50, expectedWorldId = 5)
    val ts = TrapSystem()
    val player = PlayerState()

    val l41 = LevelRegistry.getLevel(41)
    assertTrue("L41 empty room scare block is confetti only", l41.falling[0].confettiOnly)

    val l42 = LevelRegistry.getLevel(42)
    player.resetTo(16.5f, 8.05f)
    repeat(30) { stepTraps(ts, player, l42) }
    assertEquals("L42 door completes hop 1", 1, l42.door.hopStage)
    player.resetTo(l42.door.x, 8.05f)
    repeat(30) { stepTraps(ts, player, l42) }
    assertEquals("L42 door completes hop 2", 2, l42.door.hopStage)
    assertTrue("L42 door finishes both hops", l42.door.trollHopDone)

    val l43 = LevelRegistry.getLevel(43)
    player.resetTo(9.0f, 8.05f)
    stepTraps(ts, player, l43)
    assertTrue("L43 sliding checkpoint dodges first touch", l43.checkpoints[0].trollTriggered)

    val l45 = LevelRegistry.getLevel(45)
    assertFalse("L45 second slab disarmed before save", l45.slidingFloors[1].armed)
    player.resetTo(10.0f, 8.05f)
    stepTraps(ts, player, l45)
    player.resetTo(11.0f, 8.05f)
    stepTraps(ts, player, l45)
    assertTrue("L45 second slab armed after save", l45.slidingFloors[1].armed)

    val l47 = LevelRegistry.getLevel(47)
    player.resetTo(7.5f, 8.05f)
    stepTraps(ts, player, l47)
    assertTrue("L47 fake spring checkpoint launches upward", player.springAirborne && player.vy < 0f)

    val l49 = LevelRegistry.getLevel(49)
    player.resetTo(12.2f, 8.05f)
    stepTraps(ts, player, l49)
    assertTrue("L49 switch opens gate & disarms floor", l49.gates[0].open && !l49.slidingFloors[0].armed)
  }

  @Test
  fun world06MultiStageBatchTests() {
    assertValidBatch(51..60, expectedWorldId = 6)
    val ts = TrapSystem()
    val player = PlayerState()

    val l52 = LevelRegistry.getLevel(52)
    player.resetTo(6.0f, 5.05f)
    stepTraps(ts, player, l52)
    assertTrue("L52 switch opens gate", l52.gates[0].open)
    assertNotEquals("L52 switch drops bridge", FallingState.IDLE, l52.falling[0].state)
    assertTrue("L52 switch triggers rusher", l52.rushers[0].triggered)

    val l54 = LevelRegistry.getLevel(54)
    player.resetTo(12.6f, 8.05f)
    stepTraps(ts, player, l54)
    player.resetTo(14.0f, 8.05f)
    stepTraps(ts, player, l54)
    assertTrue("L54 post-save slab armed", l54.slidingFloors[0].armed)

    val l56 = LevelRegistry.getLevel(56)
    player.resetTo(7.5f, 5.05f)
    repeat(30) { stepTraps(ts, player, l56) }
    assertTrue("L56 decoy triggers switch and gate", l56.gates[0].open)

    val l59 = LevelRegistry.getLevel(59)
    player.resetTo(6.0f, 8.05f)
    assertEquals(EnvTwist.REVERSE_CONTROLS, stepTraps(ts, player, l59).activeZoneTwist)

    val l60 = LevelRegistry.getLevel(60)
    player.resetTo(6.0f, 5.05f)
    stepTraps(ts, player, l60)
    assertTrue("L60 switch opens gate & disarms rusher", l60.gates[0].open && !l60.rushers[0].armed)
  }

  @Test
  fun world07ComplexRoutesBatchTests() {
    assertValidBatch(61..70, expectedWorldId = 7)
    val ts = TrapSystem()
    val player = PlayerState()

    val l61 = LevelRegistry.getLevel(61)
    player.resetTo(10.0f, 3.05f)
    stepTraps(ts, player, l61)
    assertFalse("L61 upper switch disarms floor", l61.slidingFloors[0].armed)
    assertFalse("L61 upper switch disarms rusher", l61.rushers[0].armed)

    val l63 = LevelRegistry.getLevel(63)
    player.resetTo(6.5f, 3.0f)
    assertEquals(EnvTwist.LOW_GRAVITY, stepTraps(ts, player, l63).activeZoneTwist)
    player.resetTo(6.5f, 8.05f)
    assertEquals(EnvTwist.REVERSE_CONTROLS, stepTraps(ts, player, l63).activeZoneTwist)

    val l64 = LevelRegistry.getLevel(64)
    player.resetTo(6.5f, 4.05f)
    stepTraps(ts, player, l64)
    assertTrue("L64 backtrack switch opens gate & unlocks door", l64.gates[0].open && l64.door.unlocked)

    val l69 = LevelRegistry.getLevel(69)
    player.resetTo(15.0f, 8.05f)
    stepTraps(ts, player, l69)
    player.resetTo(14.0f, 8.05f)
    stepTraps(ts, player, l69)
    assertTrue("L69 post-checkpoint backtrack arms trap", l69.slidingFloors[0].armed)
    player.resetTo(18.0f, 8.05f)
    stepTraps(ts, player, l69)
    assertNull("L69 switch reveals backtrack exit", l69.door.hiddenUntilDecoyId)
  }

  @Test
  fun world08ExtremeDifficultyBatchTests() {
    assertValidBatch(71..80, expectedWorldId = 8)
    val ts = TrapSystem()
    val player = PlayerState()

    val l72 = LevelRegistry.getLevel(72)
    player.resetTo(9.0f, 8.05f)
    repeat(30) { stepTraps(ts, player, l72) }
    assertTrue("L72 split floors part both ways", l72.slidingFloors[0].x < l72.slidingFloors[0].startX && l72.slidingFloors[1].x > l72.slidingFloors[1].startX)
    assertTrue("L72 vertical rusher triggers", l72.rushers[0].triggered)

    val l74 = LevelRegistry.getLevel(74)
    player.resetTo(3.0f, 8.05f)
    assertEquals(EnvTwist.REVERSE_CONTROLS, stepTraps(ts, player, l74).activeZoneTwist)

    val l75 = LevelRegistry.getLevel(75)
    player.resetTo(3.0f, 8.05f)
    assertEquals(EnvTwist.LOW_FRICTION, stepTraps(ts, player, l75).activeZoneTwist)

    val l76 = LevelRegistry.getLevel(76)
    player.resetTo(3.0f, 8.05f)
    assertEquals(EnvTwist.LOW_GRAVITY, stepTraps(ts, player, l76).activeZoneTwist)

    val l80 = LevelRegistry.getLevel(80)
    player.resetTo(6.2f, 4.05f)
    stepTraps(ts, player, l80)
    assertTrue("L80 seal 1 opens gate 1 & disarms rusher", l80.gates[0].open && !l80.rushers[0].armed)
    player.resetTo(16.0f, 4.05f)
    stepTraps(ts, player, l80)
    assertTrue("L80 seal 2 opens gate 2 & unlocks door", l80.gates[1].open && l80.door.unlocked)
  }

  @Test
  fun world09SpecialChallengesBatchTests() {
    assertValidBatch(81..90, expectedWorldId = 9)
    val ts = TrapSystem()
    val player = PlayerState()

    val l82 = LevelRegistry.getLevel(82)
    player.resetTo(18.5f, 8.05f)
    stepTraps(ts, player, l82)
    assertNull("L82 hidden switch reveals true exit", l82.door.hiddenUntilDecoyId)
    assertTrue("L82 hidden switch unlocks true exit", l82.door.unlocked)

    val l86 = LevelRegistry.getLevel(86)
    assertEquals("L86 has five ghost walls", 5, l86.ghostWalls.size)

    val l88 = LevelRegistry.getLevel(88)
    player.resetTo(10.5f, 8.05f)
    stepTraps(ts, player, l88, dt = 0.016f)
    assertTrue("L88 ultra-delayed spike enters pendingDelay", l88.hiddenSpikes[0].pendingDelay)
    assertFalse("L88 spike has not popped early", l88.hiddenSpikes[0].triggered)

    val l89 = LevelRegistry.getLevel(89)
    player.resetTo(17.5f, 8.05f)
    repeat(30) { stepTraps(ts, player, l89) }
    assertNull("L89 second runaway decoy reveals exit at spawn", l89.door.hiddenUntilDecoyId)
    assertTrue("L89 second runaway decoy arms spike", l89.hiddenSpikes[0].armed)

    val l90 = LevelRegistry.getLevel(90)
    player.resetTo(6.2f, 8.05f)
    stepTraps(ts, player, l90)
    assertTrue("L90 fake spring checkpoint launches player", player.springAirborne && player.vy < 0f)
    player.resetTo(11.0f, 3.05f)
    stepTraps(ts, player, l90)
    assertTrue("L90 switch opens gate & disarms floor", l90.gates[0].open && !l90.slidingFloors[0].armed)
  }

  @Test
  fun world10ImpossibleChallengeBatchTests() {
    assertValidBatch(91..100, expectedWorldId = 10)
    val ts = TrapSystem()
    val player = PlayerState()

    // Level 97 — RETURN BEFORE END (backtrack after checkpoint opens final route)
    val l97 = LevelRegistry.getLevel(97)
    assertEquals("RETURN BEFORE END", l97.title)
    player.resetTo(12.8f, 8.05f)
    stepTraps(ts, player, l97)
    assertTrue("L97 checkpoint saves", l97.checkpoints[0].activated)
    player.resetTo(17.5f, 8.05f)
    stepTraps(ts, player, l97)
    assertTrue("L97 right switch opens left backtrack gate & disarms rusher", l97.gates[0].open && !l97.rushers[0].armed)
    player.resetTo(12.2f, 8.05f)
    stepTraps(ts, player, l97)
    assertTrue("L97 backtrack zone mutates bridge", l97.slidingFloors[0].armed)
    player.resetTo(4.2f, 4.05f)
    stepTraps(ts, player, l97)
    assertTrue("L97 left room switch opens exit gate & unlocks door", l97.gates[1].open && l97.door.unlocked)
    assertNull("L97 left room switch reveals exit door", l97.door.hiddenUntilDecoyId)

    // Level 98 — FINAL LABYRINTH (combined mutually-exclusive route choices)
    val l98 = LevelRegistry.getLevel(98)
    assertEquals("FINAL LABYRINTH", l98.title)
    player.resetTo(5.0f, 8.05f)
    stepTraps(ts, player, l98)
    assertTrue("L98 stage1 low arms spike 1 & rusher", l98.hiddenSpikes[0].armed && l98.rushers[0].armed)
    player.resetTo(12.0f, 2.0f)
    stepTraps(ts, player, l98)
    assertFalse("L98 stage2 top disarms spikes", l98.hiddenSpikes[0].armed || l98.hiddenSpikes[1].armed)

    // Level 99 — MASTER TRAP (twist + delayed spike + returning slab + switch + post-save + two-stage door)
    val l99 = LevelRegistry.getLevel(99)
    assertEquals("MASTER TRAP", l99.title)
    player.resetTo(5.5f, 8.05f)
    assertEquals(EnvTwist.REVERSE_CONTROLS, stepTraps(ts, player, l99).activeZoneTwist)
    assertTrue("L99 delayed spike configured", l99.hiddenSpikes.any { it.activationDelay > 0f })
    assertTrue("L99 returning slab configured", l99.slidingFloors.any { it.returnAfterDelay > 0f })
    assertTrue("L99 two-stage door configured", l99.door.secondHopOffsetX != 0f || l99.door.secondHopOffsetY != 0f)
    player.resetTo(6.0f, 4.05f)
    stepTraps(ts, player, l99)
    assertTrue("L99 switch opens gate & disarms rusher", l99.gates[0].open && !l99.rushers[0].armed)

    // Level 100 — THE LAST TROLL (3 routes + twist + post-checkpoint mutation + decoy trio + two-stage door)
    val l100 = LevelRegistry.getLevel(100)
    assertEquals("THE LAST TROLL", l100.title)
    assertEquals("L100 has decoy trio", 3, l100.decoyDoors.size)
    assertTrue("L100 has harmless confetti prank block", l100.falling[0].confettiOnly)
    assertTrue("L100 has two-stage door hop", l100.door.secondHopOffsetX != 0f || l100.door.secondHopOffsetY != 0f)
    player.resetTo(6.0f, 8.05f)
    assertEquals(EnvTwist.REVERSE_CONTROLS, stepTraps(ts, player, l100).activeZoneTwist)
    assertTrue("L100 LOW route arms rusher & spike", l100.rushers[0].armed && l100.hiddenSpikes[0].armed)
    player.resetTo(12.4f, 8.05f)
    stepTraps(ts, player, l100)
    assertTrue("L100 checkpoint saves", l100.checkpoints[0].activated)
    player.resetTo(13.5f, 8.05f)
    stepTraps(ts, player, l100)
    assertTrue("L100 post-checkpoint mutation arms slab 2", l100.slidingFloors[1].armed)
    player.resetTo(11.8f, 2.05f)
    stepTraps(ts, player, l100)
    assertTrue("L100 switch opens gate, unlocks & reveals final door", l100.gates[0].open && l100.door.unlocked && l100.door.hiddenUntilDecoyId == null)
    assertFalse("L100 switch disarms rusher & slab 2", l100.rushers[0].armed || l100.slidingFloors[1].armed)
  }

  @Test
  fun allOneHundredLevelsAcrossTenWorldsAreUniqueValidAndMapped() {
    assertEquals(10, LevelRegistry.totalWorlds)
    assertEquals(10, WorldCatalog.worlds.size)
    assertEquals(100, LevelRegistry.totalLevels)

    val all = LevelRegistry.allLevelSummaries()
    assertEquals(100, all.size)
    assertEquals("All 100 level titles must be globally unique", 100, all.map { it.title }.toSet().size)
    assertEquals("All 100 level layouts must be globally unique", 100, all.map { layoutFingerprint(it) }.toSet().size)

    val mappedIds = WorldCatalog.worlds.flatMap { it.stageIds }.sorted()
    assertEquals((1..100).toList(), mappedIds)
    assertTrue("Every world holds exactly 10 stages", WorldCatalog.worlds.all { it.stageIds.size == 10 })

    // Verify all replay variants also return valid levels for all 100 stages
    for (id in 1..100) {
      val v1 = LevelRegistry.getLevel(id, replayVariant = 1)
      assertEquals(id, v1.id)
      assertTrue("Variant $id spawn grounded", v1.tiles.any { it.x == v1.spawnX.toInt() && it.y == (v1.spawnY + 1f).toInt() })
    }
  }
}
