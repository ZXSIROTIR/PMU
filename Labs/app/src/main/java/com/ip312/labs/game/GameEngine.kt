package com.ip312.labs.game

import android.graphics.PointF
import com.ip312.labs.Bug
import com.ip312.labs.BugType
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class Bonus(
    val position: PointF,
    val size: Float,
    val spawnTime: Long
)

class GameEngine(
    private val random: Random = Random.Default
) {

    var listener: GameListener? = null

    var config: GameConfig = GameConfig()
        private set

    var isRunning: Boolean = false
        private set

    var gameTimeMs: Long = 0L
        private set

    var bonus: Bonus? = null
        private set

    val bonusLifetimeMs: Long
        get() = minOf(BONUS_LIFETIME_MS, config.bonusIntervalMs)

    private val _bugs = mutableListOf<Bug>()
    val bugs: List<Bug> get() = _bugs

    private var score = 0
    private var hits = 0
    private var misses = 0

    private var fieldWidth = 0f
    private var fieldHeight = 0f

    private var nextId = 1L
    private var pendingInitialBugs = 0

    private var lastFrameMs = 0L
    private var lastSpawnTime = 0L
    private var lastBonusTime = 0L
    private var lastGoldTime = 0L
    private var lastSecondsLeft = -1L

    private var tiltUntil = 0L
    private var lastTiltSeconds = 0L

    private var tiltX = 0f
    private var tiltY = 0f

    private val hasField: Boolean
        get() = fieldWidth > 0f && fieldHeight > 0f

    fun start(config: GameConfig) {
        this.config = config

        _bugs.clear()
        bonus = null

        score = 0
        hits = 0
        misses = 0

        gameTimeMs = 0L
        lastFrameMs = 0L
        lastSpawnTime = 0L
        lastBonusTime = 0L
        lastGoldTime = 0L
        lastSecondsLeft = -1L

        tiltUntil = 0L
        lastTiltSeconds = 0L

        nextId = 1L
        pendingInitialBugs = minOf(INITIAL_BUGS, config.maxBugs)

        isRunning = true

        listener?.onStatsChanged(score, hits, misses)
    }

    fun pause() {
        lastFrameMs = 0L
    }

    fun setTilt(gravityX: Float, gravityY: Float) {
        tiltX = gravityX
        tiltY = gravityY
    }

    fun setGoldPoints(points: Int) {
        config = config.copy(goldPoints = points)
    }

    fun setFieldSize(width: Float, height: Float) {
        if (width <= 0f || height <= 0f) {
            return
        }

        if (hasField && (width != fieldWidth || height != fieldHeight)) {
            val kx = width / fieldWidth
            val ky = height / fieldHeight

            for (bug in _bugs) {
                bug.position.x *= kx
                bug.position.y *= ky
            }

            bonus?.let {
                it.position.x *= kx
                it.position.y *= ky
            }
        }

        fieldWidth = width
        fieldHeight = height
    }

    fun update(nowMs: Long) {

        if (!isRunning) {
            return
        }

        val delta =
            if (lastFrameMs == 0L) 0L
            else (nowMs - lastFrameMs).coerceIn(0L, MAX_FRAME_MS)

        lastFrameMs = nowMs
        gameTimeMs += delta

        val remaining = config.durationMs - gameTimeMs

        notifyTime(remaining)

        if (remaining <= 0L) {
            finish()
            return
        }

        spawnInitialBugs()

        _bugs.removeAll { it.expiresAt <= gameTimeMs }

        val tiltActive = tiltUntil > gameTimeMs

        notifyBonusTick()
        updateBugs(delta / 1000f, tiltActive)

        if (gameTimeMs - lastSpawnTime >= SPAWN_INTERVAL_MS) {
            spawnRandomBug()
            lastSpawnTime = gameTimeMs
        }

        if (gameTimeMs - lastGoldTime >= GOLD_INTERVAL_MS) {
            spawnBug(
                type = BugType.GOLD,
                points = config.goldPoints,
                expiresAt = gameTimeMs + GOLD_LIFETIME_MS
            )
            lastGoldTime = gameTimeMs
        }

        updateBonus()
    }

    private fun finish() {
        isRunning = false
        bonus = null
        tiltUntil = 0L

        notifyBonusTick()

        listener?.onGameFinished(GameResult(score, hits, misses))
    }

    fun onTouch(x: Float, y: Float) {

        if (!isRunning) {
            return
        }

        val touchedBonus = bonus

        if (touchedBonus != null) {
            val dx = x - touchedBonus.position.x
            val dy = y - touchedBonus.position.y

            if (sqrt(dx * dx + dy * dy) <= touchedBonus.size * BONUS_TOUCH_FACTOR) {
                bonus = null
                tiltUntil = gameTimeMs + TILT_DURATION_MS

                notifyBonusTick()
                listener?.onBonusCollected()
                return
            }
        }

        val hitBug = _bugs.lastOrNull {
            val dx = x - it.position.x
            val dy = y - it.position.y
            sqrt(dx * dx + dy * dy) <= it.size
        }

        if (hitBug != null) {
            _bugs.remove(hitBug)

            score += hitBug.points
            hits++

            listener?.onStatsChanged(score, hits, misses)

            if (hitBug.type == BugType.GOLD) {
                listener?.onGoldenBugCaught(hitBug.points)
            }
        } else {
            score -= MISS_PENALTY
            misses++

            listener?.onStatsChanged(score, hits, misses)
        }
    }

    private fun spawnInitialBugs() {
        if (pendingInitialBugs == 0 || !hasField) {
            return
        }

        repeat(pendingInitialBugs) { spawnRandomBug() }
        pendingInitialBugs = 0
    }

    private fun spawnRandomBug() {

        if (!hasField || _bugs.size >= config.maxBugs) {
            return
        }

        val type = when (random.nextInt(100)) {
            in 0..59 -> BugType.NORMAL
            in 60..89 -> BugType.FAST
            else -> BugType.RARE
        }

        spawnBug(type, type.points)
    }

    private fun spawnBug(
        type: BugType,
        points: Int,
        expiresAt: Long = Long.MAX_VALUE
    ) {
        if (!hasField) {
            return
        }

        val size = type.size * config.sizeMultiplier
        val margin = size

        val x = margin + random.nextFloat() * (fieldWidth - margin * 2).coerceAtLeast(1f)
        val y = margin + random.nextFloat() * (fieldHeight - margin * 2).coerceAtLeast(1f)

        val angle = random.nextFloat() * (2f * Math.PI.toFloat())

        _bugs.add(
            Bug(
                id = nextId++,
                position = PointF(x, y),
                speed = type.baseSpeed * config.speedMultiplier,
                size = size,
                type = type,
                points = points,
                directionX = cos(angle),
                directionY = sin(angle),
                expiresAt = expiresAt
            )
        )
    }

    private fun updateBonus() {

        val current = bonus

        if (current != null && gameTimeMs - current.spawnTime >= bonusLifetimeMs) {
            bonus = null
        }

        if (gameTimeMs - lastBonusTime >= config.bonusIntervalMs) {
            lastBonusTime = gameTimeMs
            spawnBonus()
        }
    }

    private fun spawnBonus() {
        if (!hasField) {
            return
        }

        val margin = BONUS_SIZE * 1.5f

        val x = margin + random.nextFloat() * (fieldWidth - margin * 2).coerceAtLeast(1f)
        val y = margin + random.nextFloat() * (fieldHeight - margin * 2).coerceAtLeast(1f)

        bonus = Bonus(PointF(x, y), BONUS_SIZE, gameTimeMs)
    }

    private fun updateBugs(
        deltaTime: Float,
        tiltActive: Boolean
    ) {

        val tiltStrength =
            (sqrt(tiltX * tiltX + tiltY * tiltY) / TILT_FULL)
                .coerceIn(0f, 1f)

        val selfFactor =
            if (tiltActive) 1f - (1f - TILT_MIN_SELF_FACTOR) * tiltStrength
            else 1f

        for (bug in _bugs) {

            if (tiltActive) {
                bug.driftX += tiltX * TILT_ACCEL * deltaTime
                bug.driftY += tiltY * TILT_ACCEL * deltaTime

                val drift = sqrt(bug.driftX * bug.driftX + bug.driftY * bug.driftY)

                if (drift > TILT_MAX_DRIFT) {
                    val k = TILT_MAX_DRIFT / drift
                    bug.driftX *= k
                    bug.driftY *= k
                }
            } else {
                val k = (1f - DRIFT_DECAY * deltaTime).coerceAtLeast(0f)
                bug.driftX *= k
                bug.driftY *= k
            }

            bug.position.x +=
                (bug.directionX * bug.speed * selfFactor + bug.driftX) * deltaTime

            bug.position.y +=
                (bug.directionY * bug.speed * selfFactor + bug.driftY) * deltaTime

            if (bug.position.x < bug.size) {
                bug.position.x = bug.size
                bug.directionX = abs(bug.directionX)
                if (bug.driftX < 0f) bug.driftX = 0f
            }

            if (bug.position.x > fieldWidth - bug.size) {
                bug.position.x = fieldWidth - bug.size
                bug.directionX = -abs(bug.directionX)
                if (bug.driftX > 0f) bug.driftX = 0f
            }

            if (bug.position.y < bug.size) {
                bug.position.y = bug.size
                bug.directionY = abs(bug.directionY)
                if (bug.driftY < 0f) bug.driftY = 0f
            }

            if (bug.position.y > fieldHeight - bug.size) {
                bug.position.y = fieldHeight - bug.size
                bug.directionY = -abs(bug.directionY)
                if (bug.driftY > 0f) bug.driftY = 0f
            }
        }
    }

    private fun notifyTime(remainingMs: Long) {
        val seconds = (remainingMs / 1000L).coerceAtLeast(0L)

        if (seconds != lastSecondsLeft) {
            lastSecondsLeft = seconds
            listener?.onTimeChanged(seconds)
        }
    }

    private fun notifyBonusTick() {
        val seconds =
            if (tiltUntil > gameTimeMs) ceil((tiltUntil - gameTimeMs) / 1000.0).toLong()
            else 0L

        if (seconds != lastTiltSeconds) {
            lastTiltSeconds = seconds
            listener?.onBonusTick(seconds)
        }
    }

    private companion object {
        const val INITIAL_BUGS = 3
        const val SPAWN_INTERVAL_MS = 1_000L
        const val MISS_PENALTY = 5

        const val MAX_FRAME_MS = 100L

        const val BONUS_SIZE = 48f
        const val BONUS_LIFETIME_MS = 5_000L
        const val BONUS_TOUCH_FACTOR = 1.3f

        const val GOLD_INTERVAL_MS = 20_000L
        const val GOLD_LIFETIME_MS = 10_000L

        const val TILT_DURATION_MS = 10_000L
        const val TILT_ACCEL = 60f
        const val TILT_MAX_DRIFT = 600f
        const val TILT_FULL = 4f
        const val TILT_MIN_SELF_FACTOR = 0.25f
        const val DRIFT_DECAY = 3f
    }
}
