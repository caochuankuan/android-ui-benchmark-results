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
import kotlin.math.roundToInt
import kotlin.math.sin

class VerticalEqSliderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var minDb: Int = -10
    var maxDb: Int = 10
    var currentDb: Int = 0
        set(value) {
            field = value.coerceIn(minDb, maxDb)
            invalidate()
        }

    var onValueChanged: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val trackWidthPx = 28f * density
    private val cornerRadiusPx = trackWidthPx / 2f
    private val thumbRadiusPx = 7.5f * density

    private val trackBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.track_inactive)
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
    private val scallopedPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val left = cx - trackWidthPx / 2f
        val right = cx + trackWidthPx / 2f
        val top = 0f
        val bottom = height.toFloat()

        // Inactive full pill track
        trackRect.set(left, top, right, bottom)
        canvas.drawRoundRect(trackRect, cornerRadiusPx, cornerRadiusPx, trackBgPaint)

        // Calculate active top based on currentDb
        val ratio = (currentDb - minDb).toFloat() / (maxDb - minDb).toFloat()
        val minActiveHeight = trackWidthPx
        val usableHeight = height - minActiveHeight
        val activeTop = (height - minActiveHeight) - (ratio * usableHeight)

        activeRect.set(left, activeTop, right, bottom)
        canvas.drawRoundRect(activeRect, cornerRadiusPx, cornerRadiusPx, activePaint)

        // Draw white 8-lobed scalloped badge inside top of active purple bar
        val thumbCenterY = activeTop + cornerRadiusPx
        drawScallopedBadge(canvas, cx, thumbCenterY, thumbRadiusPx)
    }

    private fun drawScallopedBadge(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        scallopedPath.reset()
        val lobes = 8
        val steps = lobes * 8
        for (i in 0..steps) {
            val angle = (2.0 * Math.PI * i) / steps
            val r = radius * (0.86f + 0.14f * cos(lobes * angle).toFloat())
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) {
                scallopedPath.moveTo(x, y)
            } else {
                scallopedPath.lineTo(x, y)
            }
        }
        scallopedPath.close()
        canvas.drawPath(scallopedPath, thumbPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateFromTouch(event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun updateFromTouch(y: Float) {
        val clampedY = y.coerceIn(cornerRadiusPx, height - cornerRadiusPx)
        val usable = (height - trackWidthPx).coerceAtLeast(1f)
        val ratio = 1f - ((clampedY - cornerRadiusPx) / usable)
        val newDb = (minDb + ratio * (maxDb - minDb)).roundToInt().coerceIn(minDb, maxDb)
        if (newDb != currentDb) {
            currentDb = newDb
            onValueChanged?.invoke(newDb)
        }
    }
}
