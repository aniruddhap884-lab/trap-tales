package com.example

import com.example.traptales.TrapTalesEngine
import com.example.traptales.audio.ChipAudio
import com.example.traptales.levels.LevelDefinition
import com.example.traptales.levels.LevelRegistry
import com.example.traptales.levels.WorldCatalog
import com.example.traptales.player.InputState
import com.example.traptales.player.PlayerController
import com.example.traptales.player.PlayerState
import com.example.traptales.player.SolidRect
import com.example.traptales.save_system.SaveManager
import com.example.traptales.traps.DoorApproachRule
import com.example.traptales.traps.EnvTwist
import com.example.traptales.traps.TrapSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.test.core.app.ApplicationProvider

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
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
    append("|HS:").append(lvl.hiddenSpikes.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.activationDelay}:${it.triggerOnJump}:${it.triggerOnFall}:${it.armed}" })
    append("|SF:").append(lvl.slidingFloors.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.targetX}:${it.targetY}:${it.returnAfterDelay}:${it.triggerOnJump}:${it.triggerAfterPassX}:${it.armed}" })
    append("|DP:").append(lvl.disappearing.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}" })
    append("|FS:").append(lvl.fakeSafe.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}:${it.onlyFakeAfterCheckpoint}:${it.disarmedBySwitchId}" })
    append("|JT:").append(lvl.jumpToggle.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}:${it.startSolid}" })
    append("|MV:").append(lvl.moving.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.endX}:${it.endY}:${it.width}:${it.runsAwayFromPlayer}:${it.onlyMovesWhenSwitchId}:${it.pausesWhenPlayerStill}" })
    append("|RC:").append(lvl.reactive.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.behavior}" })
    append("|RH:").append(lvl.rushers.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.targetX}:${it.targetY}:${it.triggerOnJump}:${it.armed}" })
    append("|FB:").append(lvl.falling.joinToString(",") { "${it.id}:${it.startX}:${it.startY}:${it.confettiOnly}:${it.triggerOnJump}:${it.armed}" })
    append("|SW:").append(lvl.switches.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.targetGateId}:${it.togglesGateIds}:${it.requiresSwitchId}:${it.resetsSwitchIds}:${it.locksDoor}:${it.unlocksDoor}:${it.hidden}" })
    append("|GT:").append(lvl.gates.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.heightTiles}:${it.open}" })
    append("|GW:").append(lvl.ghostWalls.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.width}:${it.height}" })
    append("|SP:").append(lvl.springs.joinToString(",") { "${it.id}:${it.x}:${it.y}:${it.bounceSpeed}:${it.bounceVx}:${it.scootOnApproachX}:${it.opensGateIds}:${it.closesGateIds}" })
    append("|CP:").append(lvl.checkpoints.joinToString(",") { "${it.id}:${it.baseX}:${it.baseY}:${it.trollKind}" })
    append("|DD:").append(lvl.decoyDoors.joinToString(",") { "${it.id}:${it.baseX}:${it.baseY}:${it.behavior}" })
    append("|DC:").append(lvl.decor.joinToString(",") { "${it.x}:${it.y}:${it.kind}:${it.behavior}" })
    append("|EZ:").append(lvl.envZones.joinToString(",") { "${it.id}:${it.xMin}:${it.xMax}:${it.twist}" })
    append("|RZ:").append(lvl.routeZones.joinToString(",") { "${it.id}:${it.label}:${it.xMin}:${it.xMax}:${it.yMin}:${it.yMax}:${it.requiresRouteId}" })
    append("|DR:").append("${lvl.door.baseX}:${lvl.door.baseY}:${lvl.door.approachRule}:${lvl.door.trollHopOffsetX}:${lvl.door.trollHopOffsetY}:${lvl.door.secondHopOffsetX}:${lvl.door.secondHopOffsetY}")
  }

  internal fun assertValidBatch(range: IntRange, expectedWorldId: Int) {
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
      val routeIds = lvl.routeZones.map { it.id }.toSet()

      lvl.door.requiredSwitchId?.let { assertTrue("Stage ${lvl.id} door requiredSwitchId=$it missing", it in switchIds) }
      lvl.door.hiddenUntilDecoyId?.let { assertTrue("Stage ${lvl.id} door hiddenUntilDecoyId=$it missing", it in decoyIds) }
      lvl.door.swapsWithDecoyOnApproachId?.let { assertTrue("Stage ${lvl.id} door swapsWithDecoy=$it missing", it in decoyIds) }

      for (fs in lvl.fakeSafe) {
        fs.disarmedBySwitchId?.let { assertTrue("Stage ${lvl.id} fakeSafe ${fs.id} switch $it missing", it in switchIds) }
      }
      for (sp in lvl.springs) {
        sp.opensGateIds.forEach { assertTrue("Stage ${lvl.id} spring ${sp.id} openGate $it missing", it in gateIds) }
        sp.closesGateIds.forEach { assertTrue("Stage ${lvl.id} spring ${sp.id} closeGate $it missing", it in gateIds) }
        sp.armsSlidingFloorIds.forEach { assertTrue("Stage ${lvl.id} spring ${sp.id} armSliding $it missing", it in slidingIds) }
      }
      for (sw in lvl.switches) {
        if (sw.targetGateId >= 0) assertTrue("Stage ${lvl.id} switch ${sw.id} gate ${sw.targetGateId} missing", sw.targetGateId in gateIds)
        sw.closesGateIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} closeGate $it missing", it in gateIds) }
        sw.togglesGateIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} toggleGate $it missing", it in gateIds) }
        sw.requiresSwitchId?.let { assertTrue("Stage ${lvl.id} switch ${sw.id} requiresSwitch $it missing", it in switchIds) }
        sw.resetsSwitchIds.forEach { assertTrue("Stage ${lvl.id} switch ${sw.id} resetsSwitch $it missing", it in switchIds) }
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
        rz.requiresRouteId?.let { assertTrue("Stage ${lvl.id} route ${rz.id} requiresRoute $it missing", it in routeIds) }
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
        rz.togglesGateIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} toggle gate $it missing", it in gateIds) }
        rz.resetsSwitchIds.forEach { assertTrue("Stage ${lvl.id} route ${rz.id} reset switch $it missing", it in switchIds) }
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
  fun world01DeceptiveExpectationsBatchTests() {
    assertValidBatch(1..10, expectedWorldId = 1)
    val ts = TrapSystem()
    val player = PlayerState()

    // L1: Post-pass slab retraction + door vertical hop + BUSH_BOUNCE recovery
    val l1 = LevelRegistry.getLevel(1)
    player.resetTo(10.0f, 8.05f)
    stepTraps(ts, player, l1)
    assertFalse("L1 slab stays steady before passing", l1.slidingFloors[0].triggered)
    player.resetTo(11.4f, 8.05f)
    repeat(20) { stepTraps(ts, player, l1) }
    assertTrue("L1 slab drops behind after passing", l1.slidingFloors[0].triggered)
    player.resetTo(16.8f, 8.05f)
    repeat(30) { stepTraps(ts, player, l1) }
    assertTrue("L1 door hops to upper shelf", l1.door.trollHopDone && l1.door.y < 5f)
    player.resetTo(14.5f, 8.05f)
    stepTraps(ts, player, l1)
    assertTrue("L1 bush bounces hero up to door shelf", player.vy < -18f && player.springAirborne)

    // L2: GhostWall passage + WHILE_AIRBORNE door locks when grounded, clears in air
    val l2 = LevelRegistry.getLevel(2)
    player.resetTo(15.8f, 8.05f)
    stepTraps(ts, player, l2)
    assertTrue("L2 GhostWall discovers cleanly", l2.ghostWalls[0].discovered)
    player.resetTo(18.5f, 4.05f)
    player.onGround = true
    assertFalse("L2 WHILE_AIRBORNE rejects grounded entry", stepTraps(ts, player, l2).levelCleared)
    player.resetTo(5f, 8.05f)
    repeat(30) { stepTraps(ts, player, l2) }
    player.resetTo(18.5f, 4.05f)
    player.onGround = false
    assertTrue("L2 WHILE_AIRBORNE clears mid-air", stepTraps(ts, player, l2).levelCleared)

    // L3: Bush ambush & run-away bush revealing hidden switch
    val l3 = LevelRegistry.getLevel(3)
    player.resetTo(14.0f, 8.05f)
    stepTraps(ts, player, l3)
    assertTrue("L3 runaway bush reveals switch", l3.switches[0].revealed)
    stepTraps(ts, player, l3)
    assertTrue("L3 revealed switch opens gate", l3.gates[0].open)

    // L4: Bait button closes already-open gate + adds HIGH_GRAVITY; upper switch fixes it
    val l4 = LevelRegistry.getLevel(4)
    assertTrue("L4 gate starts open", l4.gates[0].open)
    player.resetTo(9.5f, 8.05f)
    val ev4 = stepTraps(ts, player, l4)
    assertFalse("L4 bait switch closes gate", l4.gates[0].open)
    assertEquals(EnvTwist.HIGH_GRAVITY, ev4.triggeredEnvTwist)
    player.resetTo(11.0f, 4.05f)
    stepTraps(ts, player, l4)
    assertTrue("L4 upper switch reopens gate", l4.gates[0].open)

    // L5: Smooth upper platforms collapse; skull-marked SCARE_DIP holds solid
    val l5 = LevelRegistry.getLevel(5)
    player.resetTo(9.8f, 8.12f)
    player.onGround = true
    repeat(20) { stepTraps(ts, player, l5) }
    assertTrue("L5 skull bridge holds solid", l5.reactive[0].triggered && l5.reactive[0].solid)

    // L6: Panic-jump triggers spikes, calm walk passes cleanly
    val l6 = LevelRegistry.getLevel(6)
    player.resetTo(8.0f, 8.05f)
    stepTraps(ts, player, l6, playerJumped = false)
    assertFalse("L6 calm walk stays safe", l6.hiddenSpikes[0].triggered)
    stepTraps(ts, player, l6, playerJumped = true)
    assertTrue("L6 jump triggers spike", l6.hiddenSpikes[0].triggered)

    // L7 & L8: Warp flag & WAIT_STILL door
    val l7 = LevelRegistry.getLevel(7)
    player.resetTo(16.5f, 8.05f)
    stepTraps(ts, player, l7)
    assertEquals("L7 teleport flag warps back to spawn", l7.spawnX, player.x, 0.05f)

    val l8 = LevelRegistry.getLevel(8)
    player.resetTo(18.5f, 8.05f)
    player.vx = 0f
    assertTrue("L8 clears after standing still under fake crashing block", stepTraps(ts, player, l8, playerStillSec = 0.85f).levelCleared)

    // L9: Spring scoots sideways on approach, door requires airborne entry
    val l9 = LevelRegistry.getLevel(9)
    player.resetTo(9.2f, 8.05f)
    stepTraps(ts, player, l9)
    assertTrue("L9 spring scoots right", l9.springs[0].scootDone && l9.springs[0].currentX > 12f)

    // L10: Exam — bush -> switch -> fake lock -> full restart reset check
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    context.getSharedPreferences("trap_tales_save_v1", android.content.Context.MODE_PRIVATE).edit().clear().commit()
    val engine = TrapTalesEngine(SaveManager(context), ChipAudio(initiallyMuted = true))
    val l10 = LevelRegistry.getLevel(10)
    player.resetTo(6.0f, 8.05f)
    stepTraps(ts, player, l10)
    assertTrue("L10 bush reveals switch 1", l10.switches[0].revealed)
    stepTraps(ts, player, l10)
    assertTrue("L10 switch 1 opens gate", l10.gates[0].open)
    player.resetTo(18.5f, 3.05f)
    assertFalse("L10 first touch trips fake lock", stepTraps(ts, player, l10).levelCleared)
    player.resetTo(2f, 8.05f)
    repeat(45) { stepTraps(ts, player, l10) }
    player.resetTo(18.5f, 3.05f)
    assertTrue("L10 second touch clears", stepTraps(ts, player, l10).levelCleared)

    // Verify full restart resets all mutated level state cleanly
    engine.startOrContinueLevel(1)
    engine.level.door.trollHopDone = true
    engine.level.slidingFloors[0].triggered = true
    engine.restartLevelFull()
    assertFalse("Full restart resets L1 door hop", engine.level.door.trollHopDone)
    assertFalse("Full restart resets L1 slab trigger", engine.level.slidingFloors[0].triggered)
  }

  @Test
  fun world02DoorManipulationBatchTests() {
    assertValidBatch(11..20, expectedWorldId = 2)
    val ts = TrapSystem()
    val player = PlayerState()

    // L11: FROM_RIGHT blocks left entry, clears from right
    val l11 = LevelRegistry.getLevel(11)
    player.resetTo(16.0f, 8.05f)
    player.vx = 4f
    assertFalse("L11 blocks left approach", stepTraps(ts, player, l11).levelCleared)
    player.resetTo(5f, 8.05f)
    repeat(35) { stepTraps(ts, player, l11) }
    player.resetTo(17.1f, 8.05f)
    player.vx = -4f
    assertTrue("L11 clears from right", stepTraps(ts, player, l11).levelCleared)

    // L12: FROM_ABOVE requires downward drop velocity
    val l12 = LevelRegistry.getLevel(12)
    assertEquals(DoorApproachRule.FROM_ABOVE, l12.door.approachRule)
    player.resetTo(17.5f, 8.05f)
    player.vy = 0f
    assertFalse("L12 rejects horizontal entry", stepTraps(ts, player, l12).levelCleared)
    player.resetTo(5f, 8.05f)
    repeat(30) { stepTraps(ts, player, l12) }
    player.resetTo(17.5f, 7.65f)
    player.vy = 4.5f
    assertTrue("L12 clears when dropping in from above", stepTraps(ts, player, l12).levelCleared)

    // L13: 2-stage fleeing door
    val l13 = LevelRegistry.getLevel(13)
    player.resetTo(17.0f, 8.05f)
    repeat(30) { stepTraps(ts, player, l13) }
    assertEquals("L13 reaches hop stage 1", 1, l13.door.hopStage)
    player.resetTo(l13.door.x, l13.door.y)
    repeat(30) { stepTraps(ts, player, l13) }
    assertEquals("L13 reaches hop stage 2", 2, l13.door.hopStage)
    assertTrue("L13 completes both hops", l13.door.trollHopDone)

    // L14: swapsWithDecoyOnApproachId
    val l14 = LevelRegistry.getLevel(14)
    player.resetTo(17.0f, 8.05f)
    stepTraps(ts, player, l14)
    assertTrue("L14 swaps door with upper decoy", l14.door.swapsDone)
    assertEquals(5.5f, l14.door.x, 0.05f)
    assertEquals(4f, l14.door.y, 0.05f)

    // L15: Decoy 1 arms floor behind player; Decoy 3 reveals upper door
    val l15 = LevelRegistry.getLevel(15)
    player.resetTo(6.0f, 8.05f)
    stepTraps(ts, player, l15)
    assertTrue("L15 decoy 1 arms sliding floor", l15.slidingFloors[0].armed)
    player.resetTo(18.0f, 8.05f)
    repeat(30) { stepTraps(ts, player, l15) }
    assertEquals("L15 decoy 3 reveals hidden upper door", null, l15.door.hiddenUntilDecoyId)

    // L16: SlidingFloor triggerOnJump + WHILE_AIRBORNE door
    val l16 = LevelRegistry.getLevel(16)
    player.resetTo(15.0f, 8.05f)
    stepTraps(ts, player, l16, playerJumped = false)
    assertFalse("L16 calm walk across bridge does not drop floor", l16.slidingFloors[0].triggered)
    player.resetTo(18.5f, 8.05f)
    player.onGround = false
    assertTrue("L16 jumping into door clears", stepTraps(ts, player, l16).levelCleared)

    // L17: SWAP_WITH_REAL decoy + AFTER_FAKE_LOCK
    val l17 = LevelRegistry.getLevel(17)
    player.resetTo(10.0f, 5.05f)
    assertFalse("L17 first touch trips fake lock after swap", stepTraps(ts, player, l17).levelCleared)
    assertTrue(l17.door.fakeLockTripped)
    player.resetTo(2f, 8.05f)
    repeat(45) { stepTraps(ts, player, l17) }
    player.resetTo(10.0f, 5.05f)
    assertTrue("L17 second touch clears", stepTraps(ts, player, l17).levelCleared)

    // L19: Switch moves door to spawn + arms return slab
    val l19 = LevelRegistry.getLevel(19)
    player.resetTo(10.0f, 4.05f)
    stepTraps(ts, player, l19)
    assertTrue("L19 opens gate and arms slab", l19.gates[0].open && l19.slidingFloors[0].armed)
    assertEquals(3.5f, l19.door.x, 0.05f)

    // L20: Finale decoy runner triggers hidden switch + unlocks FROM_RIGHT exit
    val l20 = LevelRegistry.getLevel(20)
    player.resetTo(16.5f, 8.05f)
    repeat(30) { stepTraps(ts, player, l20) }
    assertTrue("L20 runaway decoy presses hidden switch", l20.switches[0].pressed && l20.door.unlocked)
    assertEquals(null, l20.door.hiddenUntilDecoyId)
    player.resetTo(14.1f, 4.05f)
    player.vx = -3f
    assertTrue("L20 upper door clears from right", stepTraps(ts, player, l20).levelCleared)
  }

  @Test
  fun world03EnvironmentalDeceptionBatchTests() {
    assertValidBatch(21..30, expectedWorldId = 3)
    val ts = TrapSystem()
    val player = PlayerState()

    // L21: APPEAR_ON_FALL phantom cliff solidifies when player drops into zone
    val l21 = LevelRegistry.getLevel(21)
    assertFalse(l21.reactive[0].solid)
    player.resetTo(9.5f, 5.5f)
    stepTraps(ts, player, l21)
    assertTrue("L21 phantom cliff solidifies mid-fall", l21.reactive[0].solid)

    // L22: CRUMBLE_AFTER_PASS holds while crossing, drops after passing
    val l22 = LevelRegistry.getLevel(22)
    player.resetTo(8.0f, 6.05f)
    stepTraps(ts, player, l22)
    assertFalse("L22 bridge holds while crossing", l22.reactive[0].triggered)
    player.resetTo(10.5f, 6.05f)
    repeat(35) { stepTraps(ts, player, l22) }
    assertTrue("L22 bridge crumbles after passing", l22.reactive[0].triggered && !l22.reactive[0].solid)

    // L28: RouteZone 1 -> RouteZone 2 opens gate and triggers REVERSE_CONTROLS
    val l28 = LevelRegistry.getLevel(28)
    player.resetTo(4.8f, 8.05f)
    stepTraps(ts, player, l28)
    assertFalse("L28 Zone 2 does not open gate before visiting Zone 1", l28.gates[0].open)
    player.resetTo(14.5f, 8.05f)
    stepTraps(ts, player, l28)
    assertTrue("L28 Zone 1 records visit", l28.routeZones[0].triggered)
    player.resetTo(4.8f, 8.05f)
    val ev28 = stepTraps(ts, player, l28)
    assertTrue("L28 Zone 2 opens gate after Zone 1", l28.gates[0].open)
    assertEquals(EnvTwist.REVERSE_CONTROLS, ev28.triggeredEnvTwist)
  }

  @Test
  fun world04MovementAndTimingBatchTests() {
    assertValidBatch(31..40, expectedWorldId = 4)
    val ts = TrapSystem()
    val player = PlayerState()

    // L31: JumpTogglePlatform flips on each jump
    val l31 = LevelRegistry.getLevel(31)
    assertTrue(l31.jumpToggle[0].solid)
    assertFalse(l31.jumpToggle[1].solid)
    player.resetTo(6.0f, 7.05f)
    stepTraps(ts, player, l31, playerJumped = true)
    assertFalse("L31 plat 1 goes phantom on jump", l31.jumpToggle[0].solid)
    assertTrue("L31 plat 2 turns solid on jump", l31.jumpToggle[1].solid)

    // L33: Stalker MovingPlatform flees to endX on proximity
    val l33 = LevelRegistry.getLevel(33)
    assertFalse(l33.moving[0].active)
    player.resetTo(5.6f, 8.05f)
    repeat(60) { stepTraps(ts, player, l33) }
    assertTrue("L33 fleeing platform activates and reaches endX", l33.moving[0].active && l33.moving[0].x > 10f)

    // L34: MovingPlatform pauses when player stands still
    val l34 = LevelRegistry.getLevel(34)
    val startX34 = l34.moving[0].x
    player.resetTo(6.0f, 7.05f)
    stepTraps(ts, player, l34, playerStillSec = 0.5f)
    assertEquals("L34 platform pauses when player is still", startX34, l34.moving[0].x, 0.001f)
    stepTraps(ts, player, l34, playerStillSec = 0f)
    assertTrue("L34 platform moves while player keeps pacing", l34.moving[0].x > startX34)

    // L36: SpringPad applies negative horizontal bounceVx
    val l36 = LevelRegistry.getLevel(36)
    player.resetTo(12.5f, 8.1f)
    player.vy = 1f
    stepTraps(ts, player, l36)
    assertTrue("L36 backflip spring launches left", player.vx < -9f && player.vy < -18f)

    // L38: Rusher only fires when jumping in zone
    val l38 = LevelRegistry.getLevel(38)
    player.resetTo(14.5f, 8.05f)
    stepTraps(ts, player, l38, playerJumped = false)
    assertFalse("L38 calm walk leaves rusher idle", l38.rushers[0].triggered)
    stepTraps(ts, player, l38, playerJumped = true)
    assertTrue("L38 jump triggers rusher", l38.rushers[0].triggered)

    // L39: FallingBlock becomes safe bridge after landing
    val l39 = LevelRegistry.getLevel(39)
    player.resetTo(6.2f, 8.05f)
    repeat(60) { stepTraps(ts, player, l39) }
    assertFalse("L39 landed block is non-deadly bridge", l39.falling[0].deadly)
    assertEquals(8f, l39.falling[0].y, 0.05f)
  }

  @Test
  fun world05LogicPuzzlesBatchTests() {
    assertValidBatch(41..50, expectedWorldId = 5)
    val ts = TrapSystem()
    val player = PlayerState()

    // L41: Order-locked switch 2 refuses early press
    val l41 = LevelRegistry.getLevel(41)
    player.resetTo(6.0f, 8.05f)
    stepTraps(ts, player, l41)
    assertFalse("L41 switch 2 rejects early press", l41.switches[1].pressed || l41.gates[0].open)
    player.resetTo(11.5f, 4.05f)
    stepTraps(ts, player, l41)
    assertTrue("L41 switch 1 presses", l41.switches[0].pressed)
    player.resetTo(6.0f, 8.05f)
    stepTraps(ts, player, l41)
    assertTrue("L41 switch 2 opens gate after switch 1", l41.switches[1].pressed && l41.gates[0].open)

    // L42: XOR gate parity toggles
    val l42 = LevelRegistry.getLevel(42)
    player.resetTo(6.0f, 8.05f)
    stepTraps(ts, player, l42)
    assertTrue("L42 switch 1 opens gate 1 and closes gate 2", l42.gates[0].open && !l42.gates[1].open)
    player.resetTo(14.5f, 8.05f)
    stepTraps(ts, player, l42)
    assertTrue("L42 switch 2 reopens gate 2", l42.gates[0].open && l42.gates[1].open)

    // L43: Sabotage button resets switch 1 & allows re-pressing without softlock
    val l43 = LevelRegistry.getLevel(43)
    player.resetTo(5.0f, 8.05f)
    stepTraps(ts, player, l43)
    assertTrue("L43 switch 1 opens gate", l43.gates[0].open)
    player.resetTo(10.5f, 8.05f)
    stepTraps(ts, player, l43)
    assertFalse("L43 sabotage switch 2 closes gate and un-presses switch 1", l43.gates[0].open || l43.switches[0].pressed)
    player.resetTo(5.0f, 8.05f)
    stepTraps(ts, player, l43)
    assertTrue("L43 switch 1 can be re-pressed cleanly", l43.gates[0].open)

    // L44: FakeSafePlatform collapses until disarmedBySwitchId=1 is pressed
    val l44 = LevelRegistry.getLevel(44)
    player.resetTo(1.8f, 8.05f)
    stepTraps(ts, player, l44)
    assertTrue("L44 stabilizer switch pressed", l44.switches[0].pressed)
    player.resetTo(9.0f, 8.12f)
    player.onGround = true
    stepTraps(ts, player, l44)
    assertTrue("L44 stabilized chasm stays solid", l44.fakeSafe[0].solid && !l44.fakeSafe[0].collapsed)

    // L45: Dormant moving platform activates when bush-hidden switch pressed
    val l45 = LevelRegistry.getLevel(45)
    assertFalse(l45.moving[0].active)
    player.resetTo(4.0f, 8.05f)
    stepTraps(ts, player, l45)
    stepTraps(ts, player, l45)
    assertTrue("L45 switch activates powered bridge", l45.switches[0].pressed && l45.moving[0].active)

    // L48: Spring 1 opens gate, Spring 2 closes gate
    val l48 = LevelRegistry.getLevel(48)
    player.resetTo(6.0f, 8.1f)
    player.vy = 1f
    stepTraps(ts, player, l48)
    assertTrue("L48 spring 1 opens gate", l48.gates[0].open)
    player.resetTo(13.5f, 8.1f)
    player.vy = 1f
    stepTraps(ts, player, l48)
    assertFalse("L48 spring 2 closes gate", l48.gates[0].open)

    // L50: Order 1->2 freezes chasm, WHILE_AIRBORNE door clears mid-air
    val l50 = LevelRegistry.getLevel(50)
    player.resetTo(3.0f, 3.05f)
    stepTraps(ts, player, l50)
    player.resetTo(3.5f, 8.05f)
    stepTraps(ts, player, l50)
    assertTrue("L50 switch 2 freezes chasm", l50.switches[1].pressed)
    player.resetTo(18.5f, 8.05f)
    player.onGround = false
    assertTrue("L50 airborne clear", stepTraps(ts, player, l50).levelCleared)
  }

  @Test
  fun world06MemoryAndDecisionBatchTests() {
    assertValidBatch(51..60, expectedWorldId = 6)
    val ts = TrapSystem()
    val player = PlayerState()

    // L53: FakeSafePlatform with onlyFakeAfterCheckpoint stays solid before flag, collapses after flag
    val l53 = LevelRegistry.getLevel(53)
    player.resetTo(9.0f, 8.12f)
    player.onGround = true
    stepTraps(ts, player, l53)
    assertTrue("L53 bridge holds before checkpoint", l53.fakeSafe[0].solid && !l53.fakeSafe[0].collapsed)
    player.resetTo(16.5f, 8.05f)
    stepTraps(ts, player, l53)
    assertTrue("L53 fake clear checkpoint activates and moves door to (3,4)", l53.checkpoints[0].activated && l53.door.x == 3f)
    player.resetTo(9.0f, 8.12f)
    player.onGround = true
    stepTraps(ts, player, l53)
    assertTrue("L53 bridge collapses after checkpoint", l53.fakeSafe[0].collapsed && !l53.fakeSafe[0].solid)

    // L54: Mutually exclusive RouteDecisionZone locks out group partner
    val l54 = LevelRegistry.getLevel(54)
    player.resetTo(10.0f, 4.05f)
    val ev54 = stepTraps(ts, player, l54)
    assertTrue("L54 high route opens gate and adds ice", l54.gates[0].open)
    assertEquals(EnvTwist.LOW_FRICTION, ev54.triggeredEnvTwist)
    player.resetTo(10.0f, 8.05f)
    stepTraps(ts, player, l54)
    assertFalse("L54 low route locked out after taking high route", l54.routeZones[0].triggered)

    // L55: Pre-checkpoint vs post-checkpoint RouteDecisionZone
    val l55Pre = LevelRegistry.getLevel(55)
    player.resetTo(9.5f, 8.05f)
    stepTraps(ts, player, l55Pre)
    assertTrue("L55 crossing before checkpoint opens gate", l55Pre.gates[0].open)

    val l55Post = LevelRegistry.getLevel(55)
    player.resetTo(14.0f, 8.05f)
    stepTraps(ts, player, l55Post)
    assertTrue("L55 checkpoint activated", l55Post.checkpoints[0].activated)
    player.resetTo(9.5f, 8.05f)
    stepTraps(ts, player, l55Post)
    assertFalse("L55 pre-cp route blocked after saving", l55Post.gates[0].open)
    assertTrue("L55 post-cp route arms rusher", l55Post.rushers[0].armed)

    // L58: Round-trip RouteDecisionZone chain solidifies sky bridge & moves door
    val l58 = LevelRegistry.getLevel(58)
    player.resetTo(15.0f, 3.05f)
    stepTraps(ts, player, l58)
    assertFalse("L58 Zone 2 waits for Zone 1", l58.reactive[0].solid)
    player.resetTo(18.0f, 3.05f)
    stepTraps(ts, player, l58)
    player.resetTo(15.0f, 3.05f)
    stepTraps(ts, player, l58)
    assertTrue("L58 Zone 2 solidifies sky bridge and moves door", l58.reactive[0].solid && l58.door.x == 2.5f)
  }

  @Test
  fun world07InterconnectedMechanicsBatchTests() {
    assertValidBatch(61..70, expectedWorldId = 7)
    val ts = TrapSystem()
    val player = PlayerState()

    // L63: SpringPad teleports exit out from behind closed gate
    val l63 = LevelRegistry.getLevel(63)
    player.resetTo(7.0f, 8.1f)
    player.vy = 1f
    stepTraps(ts, player, l63)
    assertEquals(17.5f, l63.door.x, 0.05f)
    assertEquals(3f, l63.door.y, 0.05f)

    // L64: Bush bounce -> Runaway decoy triggers switch -> stabilizes chasm
    val l64 = LevelRegistry.getLevel(64)
    player.resetTo(7.0f, 4.05f)
    repeat(30) { stepTraps(ts, player, l64) }
    assertTrue("L64 decoy triggers stabilizer switch", l64.switches[0].pressed)
    player.resetTo(10.0f, 8.12f)
    player.onGround = true
    stepTraps(ts, player, l64)
    assertTrue("L64 stabilized chasm holds", l64.fakeSafe[0].solid && !l64.fakeSafe[0].collapsed)

    // L67: Three-way circuit 1 -> 2 -> 3
    val l67 = LevelRegistry.getLevel(67)
    player.resetTo(4.5f, 8.05f)
    stepTraps(ts, player, l67)
    player.resetTo(12.5f, 8.05f)
    stepTraps(ts, player, l67)
    assertTrue("L67 switch 2 opens gate 1 and closes gate 2", l67.gates[0].open && !l67.gates[1].open)
    player.resetTo(16.5f, 8.05f)
    stepTraps(ts, player, l67)
    assertTrue("L67 switch 3 reopens gate 2 and unlocks door", l67.gates[1].open && l67.door.unlocked)

    // L69: High gravity overridden by LOW_GRAVITY switch
    val l69 = LevelRegistry.getLevel(69)
    player.resetTo(9.0f, 8.05f)
    val ev69 = stepTraps(ts, player, l69)
    assertEquals(EnvTwist.HIGH_GRAVITY, ev69.activeZoneTwist)
    assertEquals(EnvTwist.LOW_GRAVITY, ev69.triggeredEnvTwist)
  }

  @Test
  fun world08RealityBendingBatchTests() {
    assertValidBatch(71..80, expectedWorldId = 8)
    val ts = TrapSystem()
    val player = PlayerState()

    // L73: Spawn prison switch opens gate 1, TELEPORT_SPAWN warps hero home
    val l73 = LevelRegistry.getLevel(73)
    player.resetTo(15.0f, 8.05f)
    stepTraps(ts, player, l73)
    assertTrue("L73 switch opens cell gate", l73.gates[0].open)
    player.resetTo(18.5f, 8.05f)
    stepTraps(ts, player, l73)
    assertEquals(l73.spawnX, player.x, 0.05f)

    // L77: HIGH timeline opens gate, solidifies sky bridge, moves exit upstairs
    val l77 = LevelRegistry.getLevel(77)
    player.resetTo(9.5f, 4.05f)
    stepTraps(ts, player, l77)
    assertTrue("L77 HIGH timeline rewires room", l77.gates[0].open && l77.reactive[0].solid && l77.door.y == 3f)

    // L79: Round-trip memory triggers REVERSE_CONTROLS & moves exit to (3.5, 3)
    val l79 = LevelRegistry.getLevel(79)
    player.resetTo(17.5f, 4.05f)
    stepTraps(ts, player, l79)
    player.resetTo(14.0f, 4.05f)
    val ev79 = stepTraps(ts, player, l79)
    assertEquals(EnvTwist.REVERSE_CONTROLS, ev79.triggeredEnvTwist)
    assertEquals(3.5f, l79.door.x, 0.05f)
  }

  @Test
  fun world09AdvancedMultiStageBatchTests() {
    assertValidBatch(81..90, expectedWorldId = 9)
    val ts = TrapSystem()
    val player = PlayerState()

    // L82: Five-door paradox — only runaway decoy 4 reveals hidden FROM_RIGHT exit
    val l82 = LevelRegistry.getLevel(82)
    player.resetTo(16.0f, 8.05f)
    repeat(35) { stepTraps(ts, player, l82) }
    assertEquals(null, l82.door.hiddenUntilDecoyId)
    player.resetTo(17.6f, 4.05f)
    player.vx = -3f
    assertTrue("L82 clears from right after reveal", stepTraps(ts, player, l82).levelCleared)

    // L85: Order-locked circuit behind GhostWall
    val l85 = LevelRegistry.getLevel(85)
    player.resetTo(15.5f, 8.05f)
    stepTraps(ts, player, l85)
    assertFalse("L85 switch 2 rejects early press", l85.gates[0].open)
    player.resetTo(6.5f, 4.05f)
    stepTraps(ts, player, l85)
    player.resetTo(15.5f, 8.05f)
    stepTraps(ts, player, l85)
    assertTrue("L85 switch 2 opens gate after switch 1", l85.gates[0].open)
  }

  @Test
  fun world10UltimateChallengesBatchTests() {
    assertValidBatch(91..100, expectedWorldId = 10)
    val ts = TrapSystem()
    val player = PlayerState()

    // L94: GhostWall left switch 1 stabilizes chasm & enables switch 2 for FROM_ABOVE door
    val l94 = LevelRegistry.getLevel(94)
    player.resetTo(2.5f, 8.05f)
    stepTraps(ts, player, l94)
    assertTrue("L94 switch 1 freezes chasm", l94.switches[0].pressed)
    player.resetTo(15.5f, 8.05f)
    stepTraps(ts, player, l94)
    assertTrue("L94 switch 2 unlocks exit", l94.door.unlocked)
    player.resetTo(18.5f, 7.65f)
    player.vy = 4.0f
    assertTrue("L94 FROM_ABOVE clears", stepTraps(ts, player, l94).levelCleared)

    // L100: Multi-stage Grand Troll Masterpiece end-to-end verification + full restart reset
    val l100 = LevelRegistry.getLevel(100)
    player.resetTo(16.0f, 8.05f)
    val ev100Sw = stepTraps(ts, player, l100)
    assertTrue("L100 switch opens gate", l100.gates[0].open)
    assertEquals(EnvTwist.LOW_GRAVITY, ev100Sw.triggeredEnvTwist)

    player.resetTo(14.5f, 8.05f)
    val ev100Cp = stepTraps(ts, player, l100)
    assertFalse("L100 FAKE_CLEAR does not end stage", ev100Cp.levelCleared)
    assertTrue("L100 FAKE_CLEAR arms spike & moves door upstairs", l100.hiddenSpikes[0].armed && l100.door.y == 3f)

    player.resetTo(18.2f, 3.05f)
    stepTraps(ts, player, l100)
    assertTrue("L100 swaps door to (4.5, 3)", l100.door.swapsDone && l100.door.x == 4.5f)

    player.resetTo(4.5f, 3.05f)
    assertFalse("L100 first touch trips fake lock", stepTraps(ts, player, l100).levelCleared)
    player.resetTo(2f, 8.05f)
    repeat(45) { stepTraps(ts, player, l100) }
    player.resetTo(4.5f, 3.05f)
    assertTrue("L100 second touch clears the entire 100-level campaign!", stepTraps(ts, player, l100).levelCleared)

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    context.getSharedPreferences("trap_tales_save_v1", android.content.Context.MODE_PRIVATE).edit().clear().commit()
    val saveManager = SaveManager(context)
    for (id in 1..99) {
      saveManager.recordLevelComplete(id, 5f, LevelRegistry.totalLevels)
    }
    val engine = TrapTalesEngine(saveManager, ChipAudio(initiallyMuted = true))
    engine.startOrContinueLevel(100)
    engine.level.gates[0].open = true
    engine.level.door.fakeLockTripped = true
    engine.restartLevelFull()
    assertFalse("L100 full restart closes gate", engine.level.gates[0].open)
    assertFalse("L100 full restart clears fake lock", engine.level.door.fakeLockTripped)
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
