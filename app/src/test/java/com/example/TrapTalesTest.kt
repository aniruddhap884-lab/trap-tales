package com.example

import com.example.traptales.levels.LevelDefinition
import com.example.traptales.levels.LevelRegistry
import com.example.traptales.levels.WorldCatalog
import com.example.traptales.player.InputState
import com.example.traptales.player.PlayerController
import com.example.traptales.player.PlayerState
import com.example.traptales.player.SolidRect
import com.example.traptales.traps.TrapSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrapTalesTest {

  internal fun stepTraps(
    trapSystem: TrapSystem,
    player: PlayerState,
    lvl: LevelDefinition,
    dt: Float = 0.016f,
    playerJumped: Boolean = false,
    playerLanded: Boolean = false,
    playerStillSec: Float = 0f,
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
    jumpToggle = lvl.jumpToggle,
    playerJumped = playerJumped,
    playerLanded = playerLanded,
    playerStillSec = playerStillSec,
    levelSpawnX = lvl.spawnX,
    levelSpawnY = lvl.spawnY,
  )

  private fun layoutFingerprint(lvl: LevelDefinition): String = buildString {
    append("T:").append(lvl.tiles.sortedWith(compareBy({ it.x }, { it.y })).joinToString(",") { "${it.x}:${it.y}" })
    append("|SS:").append(lvl.staticSpikes.joinToString(",") { "${it.x}:${it.y}:${it.inverted}" })
    append("|HS:").append(lvl.hiddenSpikes.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.activationDelay}:${it.triggerOnJump}:${it.armed}" })
    append("|SF:").append(lvl.slidingFloors.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.targetX}:${it.targetY}:${it.returnAfterDelay}:${it.triggerOnJump}:${it.armed}" })
    append("|DP:").append(lvl.disappearing.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}" })
    append("|FS:").append(lvl.fakeSafe.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}" })
    append("|JT:").append(lvl.jumpToggle.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}:${it.startSolid}" })
    append("|MV:").append(lvl.moving.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.endX}:${it.endY}:${it.width}" })
    append("|RC:").append(lvl.reactive.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.behavior}" })
    append("|RH:").append(lvl.rushers.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.targetX}:${it.targetY}:${it.triggerOnJump}:${it.armed}" })
    append("|FB:").append(lvl.falling.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.confettiOnly}:${it.triggerOnJump}:${it.armed}" })
    append("|SW:").append(lvl.switches.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.targetGateId}:${it.locksDoor}:${it.hidden}" })
    append("|GT:").append(lvl.gates.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.heightTiles}:${it.open}" })
    append("|GW:").append(lvl.ghostWalls.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}:${it.height}" })
    append("|SP:").append(lvl.springs.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.bounceSpeed}" })
    append("|CP:").append(lvl.checkpoints.joinToString(",") { "${it.id}:${it.baseX}:${it.baseY}:${it.trollKind}" })
    append("|DD:").append(lvl.decoyDoors.joinToString(",") { "${it.id}:${it.baseX}:${it.baseY}:${it.behavior}" })
    append("|DC:").append(lvl.decor.joinToString(",") { "${it.x}:${it.y}:${it.kind}:${it.behavior}" })
    append("|EZ:").append(lvl.envZones.joinToString(",") { "${it.id}:${it.xMin}:${it.xMax}:${it.twist}" })
    append("|RZ:").append(lvl.routeZones.joinToString(",") { "${it.id}:${it.label}:${it.xMin}:${it.xMax}:${it.yMin}:${it.yMax}" })
    append("|DR:").append("${lvl.door.baseX}:${lvl.door.baseY}:${lvl.door.approachRule}:${lvl.door.trollHopOffsetX}:${lvl.door.trollHopOffsetY}:${lvl.door.secondHopOffsetX}:${lvl.door.secondHopOffsetY}")
  }

  private fun assertValidBatch(range: IntRange, expectedWorldId: Int) {
    TrapTalesGeometryValidationTest().assertRangePassesAudit(range)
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
      lvl.door.swapsWithDecoyOnApproachId?.let { assertTrue("Stage ${lvl.id} door swapsWithDecoy=$it missing", it in decoyIds) }

      for (sw in lvl.switches) {
        if (sw.targetGateId >= 0) assertTrue("Stage ${lvl.id} switch ${sw.id} gate ${sw.targetGateId} missing", sw.targetGateId in gateIds)
        sw.closesGateIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} closeGate $it missing", it in gateIds) }
        sw.triggersFallingId?.let { assertTrue("Stage ${lvl.id} switch ${sw.id} falling $it missing", it in fallingIds) }
        sw.triggersReactiveId?.let { assertTrue("Stage ${lvl.id} switch ${sw.id} reactive $it missing", it in reactiveIds) }
        sw.solidifiesReactiveIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} reactive $it missing", it in reactiveIds) }
        sw.disarmsSlidingFloorIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} sliding $it missing", it in slidingIds) }
        sw.armsSlidingFloorIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} arm sliding $it missing", it in slidingIds) }
        sw.disarmsHiddenSpikeIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} spike $it missing", it in hiddenIds) }
        sw.armsHiddenSpikeIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} arm spike $it missing", it in hiddenIds) }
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
        rz.opensGateIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} open gate $it missing", it in gateIds) }
        rz.closesGateIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} close gate $it missing", it in gateIds) }
        rz.solidifiesReactiveIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} reactive $it missing", it in reactiveIds) }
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
  fun world01FakeSafetyBatchTests() {
    assertValidBatch(1..10, expectedWorldId = 1)
    val ts = TrapSystem()
    val player = PlayerState()

    // L1: Floor drops & returns, door hops right
    val l1 = LevelRegistry.getLevel(1)
    player.resetTo(8.5f, 8.05f)
    repeat(30) { stepTraps(ts, player, l1) }
    assertTrue("L1 floor drops", l1.slidingFloors[0].y > 9f)
    player.resetTo(16.0f, 8.05f)
    repeat(40) { stepTraps(ts, player, l1) }
    assertTrue("L1 door hops right", l1.door.trollHopDone && l1.door.x > 18f)

    // L2: Sign flips and bounce bush launches player up
    val l2 = LevelRegistry.getLevel(2)
    player.resetTo(4.0f, 8.05f)
    stepTraps(ts, player, l2)
    assertTrue("L2 sign flips", l2.decor[0].flipped)
    player.resetTo(5.5f, 8.05f)
    stepTraps(ts, player, l2)
    assertTrue("L2 bounce bush launches player", player.vy < -15f && player.springAirborne)

    // L3: Bush ambush & run-away bush arming spike
    val l3 = LevelRegistry.getLevel(3)
    player.resetTo(6.0f, 8.05f)
    stepTraps(ts, player, l3)
    assertTrue("L3 ambush bush triggers", l3.decor[0].triggered && l3.decor[0].deadly)
    player.resetTo(13.0f, 8.05f)
    stepTraps(ts, player, l3)
    assertTrue("L3 runaway bush arms spike", l3.decor[1].triggered && l3.hiddenSpikes[0].armed)

    // L5: Bait switch closes gate & triggers twist, upper switch reopens gate
    val l5 = LevelRegistry.getLevel(5)
    player.resetTo(9.0f, 8.05f)
    val ev5 = stepTraps(ts, player, l5)
    assertFalse("L5 bait switch closes gate", l5.gates[0].open)
    assertTrue("L5 bait switch triggers twist", ev5.triggeredEnvTwist != com.example.traptales.traps.EnvTwist.NONE)
    player.resetTo(8.0f, 4.05f)
    stepTraps(ts, player, l5)
    assertTrue("L5 upper undo switch reopens gate", l5.gates[0].open)

    // L6: Panic-jump triggers hidden spike, walking does not
    val l6Walk = LevelRegistry.getLevel(6)
    player.resetTo(15.5f, 8.05f)
    stepTraps(ts, player, l6Walk, playerJumped = false)
    assertFalse("L6 calm walk does not trigger jump-spike", l6Walk.hiddenSpikes[0].triggered)
    stepTraps(ts, player, l6Walk, playerJumped = true)
    assertTrue("L6 jump triggers jump-spike", l6Walk.hiddenSpikes[0].triggered)

    // L7: Fake teleport checkpoint warps back to spawn
    val l7 = LevelRegistry.getLevel(7)
    player.resetTo(10.0f, 8.05f)
    stepTraps(ts, player, l7)
    assertEquals(l7.spawnX, player.x, 0.05f)
    assertFalse("L7 fake checkpoint does not save", l7.checkpoints[0].activated)

    // L8: WAIT_STILL door rejects moving entry, allows calm wait
    val l8 = LevelRegistry.getLevel(8)
    player.resetTo(18.5f, 8.05f)
    player.vx = 5f
    val ev8Move = stepTraps(ts, player, l8, playerStillSec = 0f)
    assertFalse("L8 rejects rushing into door", ev8Move.levelCleared)
    player.resetTo(5f, 8.05f)
    repeat(35) { stepTraps(ts, player, l8) } // expire lockCooldown safely away from door
    player.resetTo(18.5f, 8.05f)
    player.vx = 0f
    val ev8Still = stepTraps(ts, player, l8, playerStillSec = 0.8f)
    assertTrue("L8 clears after standing still", ev8Still.levelCleared)
  }

  @Test
  fun world02DoorTrollBatchTests() {
    assertValidBatch(11..20, expectedWorldId = 2)
    val ts = TrapSystem()
    val player = PlayerState()

    // L11: FROM_RIGHT blocks left entry, clears from right
    val l11 = LevelRegistry.getLevel(11)
    player.resetTo(17.1f, 8.05f)
    player.vx = 4f
    assertFalse("L11 blocks left approach", stepTraps(ts, player, l11).levelCleared)
    player.resetTo(5f, 8.05f)
    repeat(35) { stepTraps(ts, player, l11) }
    player.resetTo(18.2f, 8.05f)
    player.vx = -4f
    assertTrue("L11 clears from right", stepTraps(ts, player, l11).levelCleared)

    // L13: 2-stage runaway door hops left-up then right
    val l13 = LevelRegistry.getLevel(13)
    player.resetTo(16.8f, 8.05f)
    repeat(30) { stepTraps(ts, player, l13) }
    assertEquals("L13 door reaches stage 1", 1, l13.door.hopStage)
    player.resetTo(l13.door.x, l13.door.y)
    repeat(30) { stepTraps(ts, player, l13) }
    assertEquals("L13 door reaches stage 2", 2, l13.door.hopStage)
    assertTrue("L13 door completes both hops", l13.door.trollHopDone)

    // L14: Shell game swaps real door with decoy on approach
    val l14 = LevelRegistry.getLevel(14)
    player.resetTo(17.0f, 8.05f)
    stepTraps(ts, player, l14)
    assertTrue("L14 door swapped with decoy", l14.door.swapsDone)
    assertEquals(5.5f, l14.door.x, 0.05f)
    assertEquals(4f, l14.door.y, 0.05f)

    // L15: NO_JUMP_NEARBY locks door when jumping near it
    val l15 = LevelRegistry.getLevel(15)
    player.resetTo(17.0f, 8.05f)
    stepTraps(ts, player, l15, playerJumped = true)
    assertTrue("L15 locks door on nearby jump", l15.door.lockCooldown > 0f)
    player.resetTo(18.5f, 8.05f)
    assertFalse("L15 cannot clear while jump-locked", stepTraps(ts, player, l15).levelCleared)

    // L17: SWAP_WITH_REAL decoy + AFTER_FAKE_LOCK door
    val l17 = LevelRegistry.getLevel(17)
    player.resetTo(10.0f, 5.05f)
    val ev17First = stepTraps(ts, player, l17)
    assertFalse("L17 first touch triggers fake lock after swap", ev17First.levelCleared)
    assertTrue("L17 fakeLockTripped", l17.door.fakeLockTripped)
    player.resetTo(2f, 8.05f)
    repeat(45) { stepTraps(ts, player, l17) }
    player.resetTo(10.0f, 5.05f)
    assertTrue("L17 second touch clears", stepTraps(ts, player, l17).levelCleared)

    // L19: Switch opens gate, moves door to spawn, and arms return slab
    val l19 = LevelRegistry.getLevel(19)
    player.resetTo(10.0f, 4.05f)
    stepTraps(ts, player, l19)
    assertTrue("L19 gate opens and slab arms", l19.gates[0].open && l19.slidingFloors[0].armed)
    assertEquals(3.5f, l19.door.x, 0.05f)
  }

  @Test
  fun world03GroundTrollBatchTests() {
    assertValidBatch(21..30, expectedWorldId = 3)
    val ts = TrapSystem()
    val player = PlayerState()

    // L21: CRUMBLE_AFTER_PASS only triggers after player crosses right edge
    val l21 = LevelRegistry.getLevel(21)
    player.resetTo(7.0f, 7.05f)
    stepTraps(ts, player, l21)
    assertFalse("L21 bridge stays solid while crossing", l21.reactive[0].triggered)
    player.resetTo(9.5f, 7.05f)
    repeat(40) { stepTraps(ts, player, l21) }
    assertTrue("L21 bridge crumbles after passing", l21.reactive[0].triggered && !l21.reactive[0].solid)

    // L22: Return betrayal triggers only after reaching switch side
    val l22 = LevelRegistry.getLevel(22)
    player.resetTo(7.5f, 8.05f)
    stepTraps(ts, player, l22)
    assertFalse("L22 first slab does not drop on initial walk", l22.slidingFloors[0].triggered)
    player.resetTo(18.5f, 8.05f)
    stepTraps(ts, player, l22)
    assertTrue("L22 switch opens gate and arms spike", l22.gates[0].open && l22.hiddenSpikes[0].armed)
  }

  @Test
  fun world04JumpTrollBatchTests() {
    assertValidBatch(31..40, expectedWorldId = 4)
    val ts = TrapSystem()
    val player = PlayerState()

    // L32: JumpTogglePlatform flips solid/phantom on each jump
    val l32 = LevelRegistry.getLevel(32)
    assertTrue(l32.jumpToggle[0].solid)
    assertFalse(l32.jumpToggle[1].solid)
    player.resetTo(6.0f, 7.5f)
    stepTraps(ts, player, l32, playerJumped = true)
    assertFalse("L32 Plat 1 becomes phantom on jump", l32.jumpToggle[0].solid)
    assertTrue("L32 Plat 2 becomes solid on jump", l32.jumpToggle[1].solid)

    // L34: SLIDE_ON_JUMP only moves when player jumps near it
    val l34 = LevelRegistry.getLevel(34)
    player.resetTo(4.0f, 8.05f)
    stepTraps(ts, player, l34, playerJumped = false)
    assertFalse("L34 stays still without jump", l34.reactive[0].triggered)
    stepTraps(ts, player, l34, playerJumped = true)
    assertTrue("L34 slides on jump", l34.reactive[0].triggered)
  }

  @Test
  fun world05BrainTrollBatchTests() {
    assertValidBatch(41..50, expectedWorldId = 5)
    val ts = TrapSystem()
    val player = PlayerState()

    // L42: Mirror Room B switch 1 is a trap, switch 2 opens gate
    val l42 = LevelRegistry.getLevel(42)
    player.resetTo(10.0f, 8.05f)
    stepTraps(ts, player, l42)
    assertFalse("L42 wrong switch keeps gate closed", l42.gates[0].open)
    assertTrue("L42 wrong switch arms hidden spike", l42.hiddenSpikes[0].armed)
    player.resetTo(12.5f, 5.05f)
    stepTraps(ts, player, l42)
    assertTrue("L42 upper switch opens gate", l42.gates[0].open)

    // L45: Bush runs away to reveal hidden switch
    val l45 = LevelRegistry.getLevel(45)
    assertFalse(l45.switches[0].revealed)
    player.resetTo(11.0f, 8.05f)
    stepTraps(ts, player, l45)
    assertTrue("L45 bush reveals switch", l45.switches[0].revealed)

    // L47: Decoy runs away and presses hidden switch behind gate
    val l47 = LevelRegistry.getLevel(47)
    player.resetTo(13.0f, 8.05f)
    repeat(30) { stepTraps(ts, player, l47) }
    assertTrue("L47 runaway decoy triggers switch and unlocks exit", l47.gates[0].open && l47.door.unlocked)
  }

  @Test
  fun world06PsychTrollBatchTests() {
    assertValidBatch(51..60, expectedWorldId = 6)
    val ts = TrapSystem()
    val player = PlayerState()

    // L54: FAKE_CLEAR checkpoint moves door back to 3.6 and arms backtrack traps
    val l54 = LevelRegistry.getLevel(54)
    player.resetTo(16.0f, 8.05f)
    val ev54 = stepTraps(ts, player, l54)
    assertFalse("L54 fake clear does not clear level", ev54.levelCleared)
    assertTrue("L54 arms backtrack floor and spike", l54.slidingFloors[0].armed && l54.hiddenSpikes[0].armed)
    assertEquals(3.6f, l54.door.x, 0.05f)

    // L55: SCARE_DIP bridge stays solid after dipping
    val l55 = LevelRegistry.getLevel(55)
    player.resetTo(10.5f, 8.12f)
    player.onGround = true
    repeat(20) { stepTraps(ts, player, l55) }
    assertTrue("L55 scare dip bridge stays solid", l55.reactive[0].triggered && l55.reactive[0].solid)

    // L57: Decoy RUN_AWAY unlocks the hidden switch & door
    val l57 = LevelRegistry.getLevel(57)
    player.resetTo(10.2f, 8.05f)
    repeat(35) { stepTraps(ts, player, l57) }
    assertTrue("L57 decoy presses hidden switch", l57.switches[0].pressed && l57.gates[0].open && l57.door.unlocked)
  }

  @Test
  fun world07MultiTrollBatchTests() {
    assertValidBatch(61..70, expectedWorldId = 7)
    val ts = TrapSystem()
    val player = PlayerState()

    // L62: RouteDecisionZone HIGH opens gate and disarms spike
    val l62 = LevelRegistry.getLevel(62)
    player.resetTo(10.0f, 4.05f)
    stepTraps(ts, player, l62)
    assertTrue("L62 high route opens gate and disarms spike", l62.gates[0].open && !l62.hiddenSpikes[0].armed)

    // L70: Bush runs away revealing hidden switch 1, opening gate, and door swaps to upper decoy
    val l70 = LevelRegistry.getLevel(70)
    player.resetTo(6.2f, 8.05f)
    stepTraps(ts, player, l70)
    assertTrue("L70 bush reveals switch 1", l70.switches[0].revealed)
    player.resetTo(6.2f, 8.05f)
    stepTraps(ts, player, l70)
    assertTrue("L70 switch opens gate", l70.gates[0].open)
    player.resetTo(17.5f, 8.05f)
    stepTraps(ts, player, l70)
    assertTrue("L70 door swaps to upper decoy", l70.door.swapsDone && l70.door.y < 4f)
  }

  @Test
  fun world08RealityBreakBatchTests() {
    assertValidBatch(71..80, expectedWorldId = 8)
    val ts = TrapSystem()
    val player = PlayerState()

    // L72: SUPER_SPEED switch triggers twist and post-pass floor trap arms cleanly
    val l72 = LevelRegistry.getLevel(72)
    player.resetTo(5.5f, 8.05f)
    val ev72 = stepTraps(ts, player, l72)
    assertEquals(com.example.traptales.traps.EnvTwist.SUPER_SPEED, ev72.triggeredEnvTwist)

    // L76: Switch opens spawn gate and teleport checkpoint warps back to spawn
    val l76 = LevelRegistry.getLevel(76)
    player.resetTo(15.5f, 8.05f)
    stepTraps(ts, player, l76)
    assertTrue("L76 switch opens spawn gate", l76.gates[0].open)
    player.resetTo(18.5f, 8.05f)
    stepTraps(ts, player, l76)
    assertEquals(l76.spawnX, player.x, 0.05f)

    // L79: Mutually exclusive RouteDecisionZone HIGH opens gate while LOW does not fire after HIGH
    val l79 = LevelRegistry.getLevel(79)
    player.resetTo(10.0f, 4.05f)
    stepTraps(ts, player, l79)
    assertTrue("L79 high route opens gate", l79.gates[0].open)
  }

  @Test
  fun world09NightmareTrollBatchTests() {
    assertValidBatch(81..90, expectedWorldId = 9)
    val ts = TrapSystem()
    val player = PlayerState()

    // L82: Decoy 4 RUN_AWAY reveals real FROM_RIGHT door
    val l82 = LevelRegistry.getLevel(82)
    player.resetTo(16.0f, 8.05f)
    repeat(30) { stepTraps(ts, player, l82) }
    assertEquals(null, l82.door.hiddenUntilDecoyId)

    // L85: Traitor switch closes gate 1; hidden upper switch opens gate 2
    val l85 = LevelRegistry.getLevel(85)
    player.resetTo(9.5f, 8.05f)
    stepTraps(ts, player, l85)
    assertFalse("L85 traitor button closes gate 1", l85.gates[0].open)
    player.resetTo(7.5f, 4.05f)
    stepTraps(ts, player, l85)
    assertTrue("L85 true button opens gate 2", l85.gates[1].open)
  }

  @Test
  fun world10UltimateTrollBatchTests() {
    assertValidBatch(91..100, expectedWorldId = 10)
    val ts = TrapSystem()
    val player = PlayerState()

    // L96: SCARE_DIP bridge holds, switch moves door and triggers REVERSE_CONTROLS
    val l96 = LevelRegistry.getLevel(96)
    player.resetTo(18.5f, 8.05f)
    val ev96 = stepTraps(ts, player, l96)
    assertEquals(com.example.traptales.traps.EnvTwist.REVERSE_CONTROLS, ev96.triggeredEnvTwist)
    assertEquals(3.5f, l96.door.x, 0.05f)
    assertEquals(3.0f, l96.door.y, 0.05f)

    // L100: Final Prank multi-stage progression (bush -> switch -> fake clear -> decoy swap -> fake lock -> clear!)
    val l100 = LevelRegistry.getLevel(100)
    player.resetTo(16.0f, 8.05f)
    val ev100Sw = stepTraps(ts, player, l100)
    assertTrue("L100 switch opens gate", l100.gates[0].open)
    assertEquals(com.example.traptales.traps.EnvTwist.LOW_GRAVITY, ev100Sw.triggeredEnvTwist)
    player.resetTo(14.2f, 8.05f)
    val ev100Cp = stepTraps(ts, player, l100)
    assertFalse("L100 fake clear checkpoint does not clear stage", ev100Cp.levelCleared)
    assertTrue("L100 arms final spike", l100.hiddenSpikes[0].armed)
    player.resetTo(18.2f, 3.05f)
    stepTraps(ts, player, l100)
    assertTrue("L100 door swaps with upper-left decoy", l100.door.swapsDone)
    assertEquals(4.5f, l100.door.x, 0.05f)
    assertEquals(3.0f, l100.door.y, 0.05f)
    player.resetTo(4.5f, 3.05f)
    assertFalse("L100 first touch trips fake lock", stepTraps(ts, player, l100).levelCleared)
    player.resetTo(1.5f, 8.05f)
    repeat(45) { stepTraps(ts, player, l100) }
    player.resetTo(4.5f, 3.05f)
    assertTrue("L100 second touch clears the 100-level campaign!", stepTraps(ts, player, l100).levelCleared)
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

    for (id in 1..100) {
      val v1 = LevelRegistry.getLevel(id, replayVariant = 1)
      assertEquals(id, v1.id)
      assertTrue("Variant $id spawn grounded", v1.tiles.any { it.x == v1.spawnX.toInt() && it.y == (v1.spawnY + 1f).toInt() })
    }
  }
}
