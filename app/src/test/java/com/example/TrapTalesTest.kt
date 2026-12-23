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
    door = lvl.door,
  )

  @Test
  fun allSevenWorldsAndTwentyOneStagesHaveValidCompactGeometryAndUniqueTitles() {
    assertEquals(7, LevelRegistry.totalWorlds)
    assertEquals(7, WorldCatalog.worlds.size)
    assertEquals(21, LevelRegistry.totalLevels)

    val levels = LevelRegistry.allLevelSummaries()
    assertEquals(21, levels.size)
    assertEquals("All 21 stage titles must be unique", 21, levels.map { it.title }.toSet().size)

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
}
