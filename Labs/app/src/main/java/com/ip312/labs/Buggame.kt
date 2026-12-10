package com.ip312.labs

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import com.ip312.labs.game.Bonus
import com.ip312.labs.game.Explosion
import com.ip312.labs.game.GameEngine
import kotlin.math.atan2
import kotlin.math.sin

class Buggame @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var engine: GameEngine? = null

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val bonusPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val explosionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
    }

    private val skins: Map<BugType, Drawable?> = mapOf(
        BugType.NORMAL to ContextCompat.getDrawable(context, R.drawable.bug_normal),
        BugType.FAST to ContextCompat.getDrawable(context, R.drawable.bug_fast),
        BugType.RARE to ContextCompat.getDrawable(context, R.drawable.bug_rare),
        BugType.GOLD to ContextCompat.getDrawable(context, R.drawable.bug_gold)
    )

    private val fieldColor: Int = run {
        val value = TypedValue()

        if (context.theme.resolveAttribute(android.R.attr.colorBackground, value, true)) {
            value.data
        } else {
            Color.WHITE
        }
    }

    private val isDarkField: Boolean =
        ColorUtils.calculateLuminance(fieldColor) < 0.5

    fun attach(engine: GameEngine) {
        this.engine = engine

        if (width > 0 && height > 0) {
            engine.setFieldSize(width.toFloat(), height.toFloat())
        }

        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        engine?.setFieldSize(w.toFloat(), h.toFloat())
    }

    override fun onDetachedFromWindow() {
        engine?.pause()
        super.onDetachedFromWindow()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {

        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {
                engine?.onTouch(event.x, event.y)
                invalidate()
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                val index = event.actionIndex

                engine?.onTouch(
                    event.getX(index),
                    event.getY(index),
                    extraPointer = true
                )
                invalidate()
            }
        }

        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawColor(fieldColor)

        val engine = engine ?: return

        engine.update(SystemClock.uptimeMillis())

        val now = engine.gameTimeMs
        val useSkins = engine.config.useSkins

        for (bug in engine.bugs) {
            drawBug(canvas, bug, now, useSkins)
        }

        engine.bonus?.let {
            drawBonus(canvas, it, now, engine.bonusLifetimeMs)
        }

        if (engine.isFrozen) {
            canvas.drawColor(Color.argb(45, 80, 170, 255))
        } else if (engine.isSlowed) {
            canvas.drawColor(Color.argb(35, 255, 170, 0))
        }

        engine.lastExplosion?.let {
            drawExplosion(canvas, it, now)
        }

        if (engine.isRunning) {
            postInvalidateOnAnimation()
        }
    }

    private fun drawBug(
        canvas: Canvas,
        bug: Bug,
        now: Long,
        useSkins: Boolean
    ) {
        if (bug.type == BugType.GOLD) {
            if (bug.expiresAt - now < 2_000L && (now / 150L) % 2L == 0L) {
                return
            }

            bodyPaint.color = Color.argb(110, 255, 193, 7)
            canvas.drawCircle(bug.position.x, bug.position.y, bug.size * 1.2f, bodyPaint)
        }

        val skin = if (useSkins) skins[bug.type] else null

        if (skin != null) {
            drawSkin(canvas, bug, skin)
        } else {
            drawDot(canvas, bug)
        }
    }

    private fun drawSkin(canvas: Canvas, bug: Bug, skin: Drawable) {
        val x = bug.position.x
        val y = bug.position.y

        val half = (bug.size * SKIN_SCALE).toInt()

        val velocityX = bug.directionX * bug.speed + bug.driftX
        val velocityY = bug.directionY * bug.speed + bug.driftY

        val angle = atan2(velocityY, velocityX) * 180f / Math.PI.toFloat() + 90f

        canvas.save()
        canvas.rotate(angle, x, y)

        skin.setBounds(
            (x - half).toInt(),
            (y - half).toInt(),
            (x + half).toInt(),
            (y + half).toInt()
        )
        skin.draw(canvas)

        canvas.restore()
    }

    private fun drawDot(canvas: Canvas, bug: Bug) {
        bodyPaint.color = when (bug.type) {
            BugType.NORMAL ->
                if (isDarkField) Color.rgb(210, 210, 210) else Color.rgb(60, 60, 60)

            BugType.FAST -> Color.rgb(255, 0, 0)
            BugType.RARE -> Color.rgb(250, 255, 0)
            BugType.GOLD -> Color.rgb(255, 179, 0)
        }

        canvas.drawCircle(bug.position.x, bug.position.y, bug.size * 0.55f, bodyPaint)
    }

    private fun drawExplosion(
        canvas: Canvas,
        explosion: Explosion,
        now: Long
    ) {
        val age = now - explosion.time

        if (age < 0L || age > EXPLOSION_DURATION_MS) {
            return
        }

        val progress = age / EXPLOSION_DURATION_MS.toFloat()

        explosionPaint.color = Color.argb(
            (255 * (1f - progress)).toInt(),
            255,
            120,
            0
        )

        canvas.drawCircle(
            explosion.position.x,
            explosion.position.y,
            GameEngine.BOMB_RADIUS * progress,
            explosionPaint
        )
    }

    private fun drawBonus(
        canvas: Canvas,
        bonus: Bonus,
        now: Long,
        lifetime: Long
    ) {
        val remaining = lifetime - (now - bonus.spawnTime)

        if (remaining < 1500L && (now / 150L) % 2L == 0L) {
            return
        }

        val radius = bonus.size * (1f + 0.12f * sin(now / 150f))

        val x = bonus.position.x
        val y = bonus.position.y

        val lineColor = if (isDarkField) Color.WHITE else Color.BLACK

        bonusPaint.color = Color.rgb(46, 204, 113)
        canvas.drawCircle(x, y, radius, bonusPaint)

        linePaint.color = lineColor
        canvas.drawCircle(x, y, radius, linePaint)

        val r = radius * 0.5f

        canvas.drawLine(x - r, y - r, x + r, y + r, linePaint)
        canvas.drawLine(x + r, y + r, x + r * 0.1f, y + r, linePaint)
        canvas.drawLine(x + r, y + r, x + r, y + r * 0.1f, linePaint)
    }

    private companion object {
        const val SKIN_SCALE = 0.9f
        const val EXPLOSION_DURATION_MS = 400L
    }
}
