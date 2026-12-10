package com.ip312.labs.game

import com.ip312.labs.Bug
import com.ip312.labs.BugType
import com.ip312.labs.Position
import com.ip312.labs.abilities.AbilityType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AbilityEngineTest {

    private class Recorder : GameListener {
        var score = 0
        var hits = 0
        var misses = 0

        override fun onStatsChanged(score: Int, hits: Int, misses: Int) {
            this.score = score
            this.hits = hits
            this.misses = misses
        }
    }

    private class Clock(private val engine: GameEngine) {

        private var now = 1_000L

        init {
            engine.update(now)
        }

        fun advance(ms: Long) {
            var left = ms

            while (left > 0L) {
                now += STEP_MS
                engine.update(now)
                left -= STEP_MS
            }
        }

        private companion object {
            const val STEP_MS = 50L
        }
    }

    private var nextId = 1L

    private fun engineWith(vararg charges: Pair<AbilityType, Int>): GameEngine {
        val engine = GameEngine(Random(42))

        engine.setFieldSize(1000f, 1000f)
        engine.start(
            GameConfig(
                maxBugs = 0,
                abilityCharges = mapOf(*charges)
            )
        )

        return engine
    }

    private fun bug(
        x: Float,
        y: Float,
        speed: Float = 0f,
        type: BugType = BugType.NORMAL
    ) = Bug(
        id = nextId++,
        position = Position(x, y),
        speed = speed,
        size = 40f,
        type = type,
        points = type.points,
        directionX = 1f,
        directionY = 0f
    )

    @Test
    fun freeze_stopsBugsUntilItExpires() {
        val engine = engineWith(AbilityType.FREEZE to 1)
        val bug = bug(500f, 500f, speed = 100f)
        engine.addBug(bug)
        val clock = Clock(engine)

        assertTrue(engine.useAbility(AbilityType.FREEZE))
        clock.advance(3_000L)

        assertEquals(500f, bug.position.x, 0.001f)

        clock.advance(2_000L)

        assertTrue(bug.position.x > 500f)
    }

    @Test
    fun freeze_doesNotProtectBugsFromBeingHit() {
        val engine = engineWith(AbilityType.FREEZE to 1)
        val recorder = Recorder()
        engine.listener = recorder
        engine.addBug(bug(500f, 500f, speed = 100f))

        engine.useAbility(AbilityType.FREEZE)
        engine.onTouch(500f, 500f)

        assertTrue(engine.bugs.isEmpty())
        assertEquals(BugType.NORMAL.points, recorder.score)
        assertEquals(1, recorder.hits)
    }

    @Test
    fun slow_reducesBugSpeedToTheSlowFactor() {
        val normal = engineWith()
        val normalBug = bug(400f, 500f, speed = 100f)
        normal.addBug(normalBug)
        Clock(normal).advance(1_000L)

        val slowed = engineWith(AbilityType.SLOW to 1)
        val slowedBug = bug(400f, 500f, speed = 100f)
        slowed.addBug(slowedBug)
        val clock = Clock(slowed)
        slowed.useAbility(AbilityType.SLOW)
        clock.advance(1_000L)

        val normalDistance = normalBug.position.x - 400f
        val slowedDistance = slowedBug.position.x - 400f

        assertEquals(100f, normalDistance, 0.01f)
        assertEquals(normalDistance * GameEngine.SLOW_FACTOR, slowedDistance, 0.01f)
    }

    @Test
    fun bomb_destroysOnlyBugsInsideTheRadius_andAwardsPoints() {
        val engine = engineWith(AbilityType.BOMB to 1)
        val recorder = Recorder()
        engine.listener = recorder

        val far = bug(800f, 800f)
        engine.addBug(bug(300f, 300f))
        engine.addBug(bug(350f, 300f))
        engine.addBug(far)

        assertTrue(engine.useAbility(AbilityType.BOMB))
        assertTrue(engine.isBombArmed)

        engine.onTouch(320f, 300f)

        assertEquals(1, engine.bugs.size)
        assertSame(far, engine.bugs[0])
        assertEquals(2 * BugType.NORMAL.points, recorder.score)
        assertEquals(2, recorder.hits)
        assertFalse(engine.isBombArmed)
        assertEquals(0, engine.chargesLeft(AbilityType.BOMB))
    }

    @Test
    fun bomb_isSpentWithoutPenaltyWhenNothingIsInRange() {
        val engine = engineWith(AbilityType.BOMB to 1)
        val recorder = Recorder()
        engine.listener = recorder
        val bug = bug(100f, 900f)
        engine.addBug(bug)

        engine.useAbility(AbilityType.BOMB)
        engine.onTouch(900f, 100f)

        assertSame(bug, engine.bugs.single())
        assertEquals(0, recorder.score)
        assertEquals(0, recorder.misses)
        assertFalse(engine.isBombArmed)
    }

    @Test
    fun multiStrike_extraFingersCountOnlyWhileTheAbilityIsActive() {
        val engine = engineWith(AbilityType.MULTI_STRIKE to 1)
        val recorder = Recorder()
        engine.listener = recorder

        engine.addBug(bug(200f, 200f))
        engine.addBug(bug(700f, 700f))

        engine.onTouch(200f, 200f)
        engine.onTouch(700f, 700f, extraPointer = true)

        assertEquals(1, engine.bugs.size)
        assertEquals(1, recorder.hits)

        engine.useAbility(AbilityType.MULTI_STRIKE)
        engine.onTouch(700f, 700f, extraPointer = true)

        assertTrue(engine.bugs.isEmpty())
        assertEquals(2, recorder.hits)
    }

    @Test
    fun abilities_haveLimitedCharges_andAreNotWastedWhileActive() {
        val engine = engineWith(AbilityType.FREEZE to 2)
        val clock = Clock(engine)

        assertTrue(engine.useAbility(AbilityType.FREEZE))
        assertEquals(1, engine.chargesLeft(AbilityType.FREEZE))

        assertFalse(engine.useAbility(AbilityType.FREEZE))
        assertEquals(1, engine.chargesLeft(AbilityType.FREEZE))

        clock.advance(4_500L)

        assertTrue(engine.useAbility(AbilityType.FREEZE))
        assertEquals(0, engine.chargesLeft(AbilityType.FREEZE))

        clock.advance(4_500L)

        assertFalse(engine.useAbility(AbilityType.FREEZE))
    }

    @Test
    fun abilities_cannotBeUsedWithoutChargesOrOutsideOfARound() {
        val notStarted = GameEngine(Random(1))

        assertFalse(notStarted.useAbility(AbilityType.FREEZE))

        val engine = engineWith()

        assertFalse(engine.useAbility(AbilityType.BOMB))
        assertFalse(engine.isBombArmed)
    }
}
