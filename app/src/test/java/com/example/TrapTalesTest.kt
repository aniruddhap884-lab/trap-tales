package com.example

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
    lvl: com.example.traptales.levels.LevelDefinition,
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

  @Test
  fun allTenWorldsAndFiftyStagesHaveValidCompactGeometryAndUniqueTitles() {
    assertEquals(10, LevelRegistry.totalWorlds)
    assertEquals(10, WorldCatalog.worlds.size)
    assertEquals(50, LevelRegistry.totalLevels)

    val levels = LevelRegistry.allLevelSummaries()
    assertEquals(50, levels.size)
    assertEquals("All 50 stage titles must be unique", 50, levels.map { it.title }.toSet().size)

    for (lvl in levels) {
      assertEquals("Stage ${lvl.id} must be 22 tiles wide", 22, lvl.widthTiles)
      assertEquals("Stage ${lvl.id} must be 12 tiles tall", 12, lvl.heightTiles)
      assertTrue("Stage ${lvl.id} must be a chamber", lvl.palette.isChamber)
      assertTrue("Stage ${lvl.id} spawn inside bounds", lvl.spawnX in 1f..(lvl.widthTiles - 2).toFloat())
      assertTrue("Stage ${lvl.id} door inside bounds", lvl.door.baseX in 1f..(lvl.widthTiles - 2).toFloat())
      assertTrue(
        "Stage ${lvl.id} must have solid ground under spawn",
        lvl.tiles.any { it.x == lvl.spawnX.toInt() && it.y == (lvl.spawnY + 1f).toInt() },
      )
      assertTrue(
        "Stage ${lvl.id} must have outer wall framing",
        lvl.tiles.any { it.x == 0 && it.y == 6 } && lvl.tiles.any { it.x == 21 && it.y == 6 },
      )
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

    // Spring bounce without holding Jump must clear the y=5.0 upper shelf in Stage 14!
    springy.vy = -18.5f
    springy.onGround = false
    springy.springAirborne = true
    var minBottom = springy.bottom
    repeat(40) {
      controller.update(springy, InputState(jumpHeld = false), ground, 0.016f)
      if (springy.bottom < minBottom) minBottom = springy.bottom
    }
    assertTrue("Spring clears y=5.0 ledge even without holding Jump (minBottom=$minBottom)", minBottom < 5.0f)
  }

  @Test
  fun world1MechanicsWorkAcrossStages1To3() {
    val ts = TrapSystem()
    val player = PlayerState()

    // Stage 1: dropping floor opens 2-tile pit
    val s1 = LevelRegistry.getLevel(1)
    player.resetTo(8.5f, 8.1f)
    repeat(40) { stepTraps(ts, player, s1) }
    assertTrue("Stage 1 dropping floor finishes", s1.slidingFloors.first().done)

    // Stage 2: hidden spike pops up
    val s2 = LevelRegistry.getLevel(2)
    val s2v1 = LevelRegistry.getLevel(2, replayVariant = 1)
    assertNotEquals("Stage 2 variant shifts spike", s2.hiddenSpikes.first().x, s2v1.hiddenSpikes.first().x)
    player.resetTo(s2.hiddenSpikes.first().x - 0.8f, 8.1f)
    repeat(20) { stepTraps(ts, player, s2) }
    assertTrue("Stage 2 hidden spike pops", s2.hiddenSpikes.first().triggered)

    // Stage 3: exit hops right + ceiling block drops
    val s3 = LevelRegistry.getLevel(3)
    player.resetTo(14.6f, 8.1f)
    repeat(60) { stepTraps(ts, player, s3) }
    assertTrue("Stage 3 door hops right", s3.door.trollHopDone)
    assertEquals(18.5f, s3.door.x, 0.05f)
    assertTrue("Stage 3 rusher drops cleanly", s3.rushers.first().done)
  }

  @Test
  fun world2AndWorld3MechanicsWork() {
    val ts = TrapSystem()
    val player = PlayerState()

    // Stage 4: split bridge
    val s4 = LevelRegistry.getLevel(4)
    player.resetTo(7.4f, 8.1f)
    repeat(30) { stepTraps(ts, player, s4) }
    assertTrue("Left half splits left", s4.slidingFloors[0].x < s4.slidingFloors[0].startX)
    assertTrue("Right half splits right", s4.slidingFloors[1].x > s4.slidingFloors[1].startX)

    // Stage 5: crumbling stepping stones
    val s5 = LevelRegistry.getLevel(5)
    assertEquals(3, s5.disappearing.size)

    // Stage 6: fake ledge + checkpoint
    val s6 = LevelRegistry.getLevel(6)
    assertEquals(2, s6.fakeSafe.size)
    assertEquals(1, s6.checkpoints.size)

    // Stage 7: decoy door hides real door until popped
    val s7 = LevelRegistry.getLevel(7)
    player.resetTo(10.5f, 8.1f)
    assertFalse("Hidden real door blocked early", stepTraps(ts, player, s7).levelCleared)
    player.resetTo(s7.decoyDoors.first().baseX, 8.1f)
    stepTraps(ts, player, s7)
    assertNull("Real door revealed after decoy pops", s7.door.hiddenUntilDecoyId)

    // Stage 8: ghost wall + hidden switch
    val s8 = LevelRegistry.getLevel(8)
    player.resetTo(8.1f, 8.1f)
    stepTraps(ts, player, s8)
    assertTrue("Ghost wall discovered", s8.ghostWalls.first().discovered)
    player.resetTo(s8.switches.first().x, 8.1f)
    stepTraps(ts, player, s8)
    assertTrue("Hidden switch unlocks gate & door", s8.gates.first().open && s8.door.unlocked)

    // Stage 9: sliding checkpoint moves before saving
    val s9 = LevelRegistry.getLevel(9)
    player.resetTo(8.1f, 8.1f)
    stepTraps(ts, player, s9)
    assertTrue("Sliding checkpoint dodges first touch", s9.checkpoints.first().trollTriggered)
    assertFalse("Not yet activated", s9.checkpoints.first().activated)
  }

  @Test
  fun world4AndWorld5MechanicsWork() {
    val ts = TrapSystem()
    val player = PlayerState()

    // Stage 10: horizontal crossfire rusher
    val s10 = LevelRegistry.getLevel(10)
    player.resetTo(7.0f, 8.1f)
    repeat(120) { stepTraps(ts, player, s10) }
    assertTrue("Crossfire rusher reaches target", s10.rushers.first().done)

    // Stage 11: shy bridge reacts
    val s11 = LevelRegistry.getLevel(11)
    player.resetTo(11.4f, 8.1f)
    repeat(30) { stepTraps(ts, player, s11) }
    assertTrue("Shy platform triggers", s11.reactive.first().triggered)

    // Stage 12: chained switch opens gate and drops stepping stone
    val s12 = LevelRegistry.getLevel(12)
    player.resetTo(7.5f, 8.1f)
    stepTraps(ts, player, s12)
    assertTrue("Switch opens gate", s12.gates.first().open)
    assertNotEquals("Switch triggers falling block", FallingState.IDLE, s12.falling.first().state)

    // Stage 13: reverse controls zone
    val s13 = LevelRegistry.getLevel(13)
    player.resetTo(5.0f, 8.1f)
    assertEquals(EnvTwist.REVERSE_CONTROLS, stepTraps(ts, player, s13).activeZoneTwist)

    // Stage 14: low gravity + vertical door hop
    val s14 = LevelRegistry.getLevel(14)
    player.resetTo(5.0f, 8.1f)
    assertEquals(EnvTwist.LOW_GRAVITY, stepTraps(ts, player, s14).activeZoneTwist)
    player.resetTo(17.5f, 8.1f)
    repeat(40) { stepTraps(ts, player, s14) }
    assertTrue("Stage 14 door hops upward", s14.door.trollHopDone)
    assertEquals(4f, s14.door.y, 0.05f)

    // Stage 15: finale combines decoy door, switch, rusher, and harmless confetti block
    val s15 = LevelRegistry.getLevel(15)
    assertTrue("Finale has harmless confetti prank block", s15.falling.first().confettiOnly)
    player.resetTo(9.8f, 8.1f)
    stepTraps(ts, player, s15)
    assertTrue("Finale switch unlocks gate & triggers rusher", s15.gates.first().open && s15.rushers.first().triggered)
  }

  @Test
  fun world6AndWorld7MechanicsWork() {
    val ts = TrapSystem()
    val player = PlayerState()

    // Stage 16: twin dropping slabs + landing spike
    val s16 = LevelRegistry.getLevel(16)
    player.resetTo(5.8f, 8.1f)
    repeat(35) { stepTraps(ts, player, s16) }
    assertTrue("Stage 16 first dropping slab finishes", s16.slidingFloors[0].done)
    player.resetTo(11.6f, 8.1f)
    repeat(35) { stepTraps(ts, player, s16) }
    assertTrue("Stage 16 second dropping slab finishes", s16.slidingFloors[1].done)
    player.resetTo(15.5f, 8.1f)
    repeat(20) { stepTraps(ts, player, s16) }
    assertTrue("Stage 16 landing spike triggers", s16.hiddenSpikes.first().triggered)

    // Stage 17: twin decoy doors reveal real door behind spawn when second pops
    val s17 = LevelRegistry.getLevel(17)
    player.resetTo(3.8f, 8.1f)
    assertFalse("Stage 17 real door hidden initially", stepTraps(ts, player, s17).levelCleared)
    player.resetTo(s17.decoyDoors[1].baseX, 8.1f)
    stepTraps(ts, player, s17)
    assertNull("Stage 17 real door revealed after far-right decoy pops", s17.door.hiddenUntilDecoyId)

    // Stage 18: FAKE_SPRING checkpoint launches player upward with springAirborne enabled
    val s18 = LevelRegistry.getLevel(18)
    player.resetTo(6.8f, 8.1f)
    stepTraps(ts, player, s18)
    assertTrue("Stage 18 fake-spring checkpoint triggers", s18.checkpoints.first().trollTriggered)
    assertTrue("Stage 18 fake-spring sets springAirborne", player.springAirborne)
    assertTrue("Stage 18 fake-spring launches upward", player.vy < 0f)

    // Stage 19: switch opens gate and triggers rushing spike block
    val s19 = LevelRegistry.getLevel(19)
    player.resetTo(9.5f, 8.1f)
    stepTraps(ts, player, s19)
    assertTrue("Stage 19 switch opens gate", s19.gates.first().open)
    assertTrue("Stage 19 switch triggers rusher", s19.rushers.first().triggered)

    // Stage 20: reverse-controls chasm + checkpoint
    val s20 = LevelRegistry.getLevel(20)
    player.resetTo(5.0f, 8.1f)
    assertEquals(EnvTwist.REVERSE_CONTROLS, stepTraps(ts, player, s20).activeZoneTwist)
    assertEquals(1, s20.checkpoints.size)

    // Stage 21: TRUE FINALE combines ghost wall, hidden switch, confetti prank block, and decoy revealing upper exit
    val s21 = LevelRegistry.getLevel(21)
    assertTrue("Stage 21 has harmless confetti prank block", s21.falling.first().confettiOnly)
    player.resetTo(8.1f, 8.1f)
    stepTraps(ts, player, s21)
    assertTrue("Stage 21 ghost wall discovered", s21.ghostWalls.first().discovered)
    player.resetTo(s21.switches.first().x, 8.1f)
    stepTraps(ts, player, s21)
    assertTrue("Stage 21 hidden switch opens gate & unlocks door", s21.gates.first().open && s21.door.unlocked)
    player.resetTo(s21.decoyDoors.first().baseX, 8.1f)
    stepTraps(ts, player, s21)
    assertNull("Stage 21 decoy reveals real upper exit", s21.door.hiddenUntilDecoyId)
  }

  @Test
  fun world8MultiPossibilityDeceptionWorks() {
    val ts = TrapSystem()
    val player = PlayerState()

    // Stage 22 — THREE WAYS (LOW route arms ceiling drop & disarms exit pit)
    val s22Low = LevelRegistry.getLevel(22)
    assertFalse("Stage 22 sliding floor starts disarmed", s22Low.slidingFloors.first().armed)
    assertFalse("Stage 22 ceiling drop starts disarmed", s22Low.rushers.first().armed)
    player.resetTo(7.5f, 8.1f)
    stepTraps(ts, player, s22Low)
    assertTrue("LOW route arms ceiling rusher", s22Low.rushers.first().armed)
    assertFalse("LOW route keeps sliding floor disarmed", s22Low.slidingFloors.first().armed)
    // Mutual exclusion: walking up later must NOT swap the committed choice
    player.resetTo(7.5f, 6.0f)
    stepTraps(ts, player, s22Low)
    assertFalse("Mutually exclusive HIGH zone skipped after LOW committed", s22Low.slidingFloors.first().armed)

    // Stage 22 — THREE WAYS (HIGH route arms sliding floor & disarms ceiling drop)
    val s22High = LevelRegistry.getLevel(22)
    player.resetTo(7.5f, 6.0f)
    stepTraps(ts, player, s22High)
    assertTrue("HIGH route arms exit sliding floor", s22High.slidingFloors.first().armed)
    assertFalse("HIGH route keeps ceiling rusher disarmed", s22High.rushers.first().armed)
    // Optional switch disarms both hazards and triggers harmless confetti block
    player.resetTo(s22High.switches.first().x, 6.0f)
    stepTraps(ts, player, s22High)
    assertFalse("Optional switch disarms sliding floor", s22High.slidingFloors.first().armed)
    assertFalse("Optional switch disarms ceiling rusher", s22High.rushers.first().armed)
    assertNotEquals("Optional switch drops harmless confetti block", FallingState.IDLE, s22High.falling.first().state)

    // Stage 23 — AFTER SAVE (safe floor mutates after checkpoint!)
    val s23 = LevelRegistry.getLevel(23)
    player.resetTo(10.0f, 8.1f)
    stepTraps(ts, player, s23)
    assertFalse("Before checkpoint: sliding floor stays disarmed", s23.slidingFloors.first().armed)
    assertFalse("Before checkpoint: backtrack spike stays disarmed", s23.hiddenSpikes.first().armed)
    // Activate checkpoint
    player.resetTo(10.5f, 8.1f)
    stepTraps(ts, player, s23)
    assertTrue("Checkpoint activated", s23.checkpoints.first().activated)
    // Step again on floor post-checkpoint -> route mutates!
    stepTraps(ts, player, s23)
    assertTrue("After checkpoint: floor pit arms", s23.slidingFloors.first().armed)
    assertTrue("After checkpoint: backtrack spike arms", s23.hiddenSpikes.first().armed)
    // Taking upper route after checkpoint disarms ground rusher!
    player.resetTo(12.5f, 6.0f)
    stepTraps(ts, player, s23)
    assertFalse("After checkpoint: upper route disarms rusher", s23.rushers.first().armed)

    // Stage 24 — PICK YOUR EXIT (Route A: ignore switch -> poke decoy -> arms traps & reveals exit)
    val s24Decoy = LevelRegistry.getLevel(24)
    player.resetTo(s24Decoy.decoyDoors.first().baseX, 8.1f)
    stepTraps(ts, player, s24Decoy)
    assertNull("Decoy pops and reveals upper real exit", s24Decoy.door.hiddenUntilDecoyId)
    assertTrue("Ignoring switch & poking decoy arms sliding floor", s24Decoy.slidingFloors.first().armed)
    assertTrue("Ignoring switch & poking decoy arms hidden spike", s24Decoy.hiddenSpikes.first().armed)

    // Stage 24 — PICK YOUR EXIT (Route B: press optional switch -> reveals exit safely & disarms traps)
    val s24Switch = LevelRegistry.getLevel(24)
    player.resetTo(s24Switch.switches.first().x, 6.0f)
    stepTraps(ts, player, s24Switch)
    assertNull("Optional switch reveals hidden real exit directly", s24Switch.door.hiddenUntilDecoyId)
    assertFalse("Optional switch leaves floor pit disarmed", s24Switch.slidingFloors.first().armed)
    assertFalse("Optional switch leaves hidden spike disarmed", s24Switch.hiddenSpikes.first().armed)

    // Stage 24 — Route C: high explorer triggers harmless confetti prank block
    val s24High = LevelRegistry.getLevel(24)
    player.resetTo(15.5f, 4.0f)
    repeat(2) { stepTraps(ts, player, s24High) }
    assertTrue("High explorer arms confetti block", s24High.falling.first().armed)
    assertNotEquals("High explorer triggers confetti block", FallingState.IDLE, s24High.falling.first().state)
  }

  @Test
  fun delayedTrapsReturningSlabsTwoStageDoorIceTwistAndStage50Work() {
    val ts = TrapSystem()
    val player = PlayerState()

    // Stage 26: delayed hidden spike waits before popping!
    val s26 = LevelRegistry.getLevel(26)
    player.resetTo(9.8f, 8.1f)
    stepTraps(ts, player, s26, dt = 0.016f)
    assertTrue("Delayed spike enters pendingDelay", s26.hiddenSpikes.first().pendingDelay)
    assertFalse("Delayed spike has NOT popped immediately", s26.hiddenSpikes.first().triggered)
    repeat(40) { stepTraps(ts, player, s26, dt = 0.016f) }
    assertTrue("Delayed spike pops after delay elapses", s26.hiddenSpikes.first().triggered)

    // Stage 29: LOW_FRICTION twist activates on icy floor
    val s29 = LevelRegistry.getLevel(29)
    player.resetTo(6.0f, 8.1f)
    assertEquals(EnvTwist.LOW_FRICTION, stepTraps(ts, player, s29).activeZoneTwist)

    // Stage 31: returning sliding floor drops then comes back!
    val s31 = LevelRegistry.getLevel(31)
    player.resetTo(6.5f, 8.1f)
    repeat(160) { stepTraps(ts, player, s31, dt = 0.016f) }
    assertTrue("Returning slab entered returning state", s31.slidingFloors.first().returning)
    assertTrue("Returning slab finished back at start", s31.slidingFloors.first().done)
    assertEquals(s31.slidingFloors.first().startY, s31.slidingFloors.first().y, 0.05f)

    // Stage 32: two-stage exit door hops twice before becoming final!
    val s32 = LevelRegistry.getLevel(32)
    player.resetTo(14.8f, 8.1f)
    repeat(30) { stepTraps(ts, player, s32, dt = 0.016f) }
    assertEquals("Door completes first hop", 1, s32.door.hopStage)
    assertFalse("Door still has second hop remaining", s32.door.trollHopDone)
    player.resetTo(s32.door.x, 8.1f)
    repeat(30) { stepTraps(ts, player, s32, dt = 0.016f) }
    assertEquals("Door completes second hop", 2, s32.door.hopStage)
    assertTrue("Door finishes both hops", s32.door.trollHopDone)

    // Stage 27: left switch disarms rusher; right switch triggers falling block
    val s27 = LevelRegistry.getLevel(27)
    player.resetTo(s27.switches[0].x, 6.0f)
    stepTraps(ts, player, s27)
    assertFalse("Left switch disarms rusher", s27.rushers.first().armed)
    assertTrue("Left switch opens gate", s27.gates.first().open)

    // Stage 45: memory drop mutates after checkpoint
    val s45 = LevelRegistry.getLevel(45)
    assertFalse("Stage 45 second slab disarmed before save", s45.slidingFloors[1].armed)
    player.resetTo(9.5f, 8.1f)
    stepTraps(ts, player, s45)
    stepTraps(ts, player, s45)
    assertTrue("Stage 45 second slab arms after save", s45.slidingFloors[1].armed)

    // Stage 50: TRAP MASTER finale verifies switch + gate + decoy + hidden exit
    val s50 = LevelRegistry.getLevel(50)
    assertTrue("Stage 50 has harmless confetti block", s50.falling.first().confettiOnly)
    player.resetTo(s50.switches.first().x, 6.0f)
    stepTraps(ts, player, s50)
    assertTrue("Stage 50 switch unlocks gate & door", s50.gates.first().open && s50.door.unlocked)
    assertNull("Stage 50 switch reveals hidden upper exit", s50.door.hiddenUntilDecoyId)

    // Verify every world has exactly 5 stages and all 1..50 are mapped without gaps
    val mappedIds = WorldCatalog.worlds.flatMap { it.stageIds }.sorted()
    assertEquals((1..50).toList(), mappedIds)
    assertTrue("Every world holds exactly 5 stages", WorldCatalog.worlds.all { it.stageIds.size == 5 })
  }
}
