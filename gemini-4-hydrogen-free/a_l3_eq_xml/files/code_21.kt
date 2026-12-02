package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

class VerticalEqSliderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var minLevel = -10
    private var maxLevel = 10
    private var currentLevel = 0
    private var isPowerEnabled = true

    var onLevelChangedListener: ((Int) -> Unit)? = null

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_track_inactive)
        style = Paint.Style.FILL
    }

    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.FILL
    }

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.white)
        style = Paint.Style.FILL
    }

    private val trackRect = RectF()
    private val activeRect = RectF()
    private val flowerPath = Path()

    fun setLevel(level: Int) {
        currentLevel = level.coerceIn(minLevel, maxLevel)
        invalidate()
    }

    fun setPowerEnabled(enabled: Boolean) {
        isPowerEnabled = enabled
        activePaint.alpha = if (enabled) 255 else 110
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cornerRadius = w / 2f

        // Background track pill
        trackRect.set(0f, 0f, w, h)
        canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, trackPaint)

        // Calculate active bar height (fraction from 0.25 to 0.92 so the pill always looks balanced)
        val normalized = (currentLevel - minLevel).toFloat() / (maxLevel - minLevel).toFloat()
        val minFillRatio = 0.28f
        val maxFillRatio = 0.92f
        val fillRatio = minFillRatio + normalized * (maxFillRatio - minFillRatio)

        val activeTop = h * (1f - fillRatio)
        activeRect.set(0f, activeTop, w, h)
        canvas.drawRoundRect(activeRect, cornerRadius, cornerRadius, activePaint)

        // Draw 8-lobed scalloped white thumb centered in the top cap of the active bar
        val cx = w / 2f
        val cy = activeTop + cornerRadius
        val baseRadius = w * 0.24f
        val lobeAmplitude = w * 0.035f

        flowerPath.reset()
        val steps = 120
        for (i in 0..steps) {
            val angle = (2.0 * Math.PI * i) / steps
            val r = baseRadius + lobeAmplitude * cos(8.0 * angle).toFloat()
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) {
                flowerPath.moveTo(x, y)
            } else {
                flowerPath.lineTo(x, y)
            }
        }
        flowerPath.close()
        canvas.drawPath(flowerPath, thumbPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isPowerEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val h = height.toFloat().coerceAtLeast(1f)
                val minFillRatio = 0.28f
                val maxFillRatio = 0.92f
                val touchRatio = 1f - (event.y / h)
                val normalized = ((touchRatio - minFillRatio) / (maxFillRatio - minFillRatio))
                    .coerceIn(0f, 1f)
                val newLevel = (minLevel + normalized * (maxLevel - minLevel)).roundToInt()
                val clamped = max(minLevel, min(maxLevel, newLevel))
                if (clamped != currentLevel) {
                    currentLevel = clamped
                    invalidate()
                    onLevelChangedListener?.invoke(currentLevel)
                }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
