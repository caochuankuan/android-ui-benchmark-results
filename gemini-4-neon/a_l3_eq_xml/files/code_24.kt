package com.example.equalizer.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.equalizer.R
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

class WavyKnobView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var progress: Int = 29
        set(value) {
            val clamped = value.coerceIn(0, 100)
            if (field != clamped) {
                field = clamped
                invalidate()
            }
        }

    var isActive: Boolean = true
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    var onProgressChangedListener: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity

    private val startAngleDeg = 135f
    private val totalSweepDeg = 270f

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.knob_track_inactive)
        style = Paint.Style.STROKE
        strokeWidth = 3f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val wavyArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.STROKE
        strokeWidth = 3.2f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = 19f * scaledDensity
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private val arcRect = RectF()
    private val wavyPath = Path()

    private val activeColor = ContextCompat.getColor(context, R.color.purple_primary)
    private val inactiveThumbColor = ContextCompat.getColor(context, R.color.knob_thumb_inactive)

    private val thumbRadius = 6f * density
    private val waveAmplitude = 3.2f * density
    private val waveFrequency = 16.5f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val inset = thumbRadius + waveAmplitude + 2f * density
        val radius = (min(width, height) / 2f - inset).coerceAtLeast(10f)

        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius)

        // 1. 绘制底层灰色未激活轨道弧
        val activeSweep = if (isActive) (progress / 100f) * totalSweepDeg else 0f
        canvas.drawArc(
            arcRect,
            startAngleDeg + activeSweep,
            totalSweepDeg - activeSweep,
            false,
            trackPaint
        )

        // 2. 激活且进度 > 0 时绘制 Material 3 Expressive 正弦波浪弧
        if (isActive && progress > 0) {
            wavyPath.reset()
            val steps = (activeSweep * 2f).roundToInt().coerceAtLeast(16)
            for (i in 0..steps) {
                val t = i.toFloat() / steps.toFloat()
                val angleDeg = startAngleDeg + activeSweep * t
                val angleRad = Math.toRadians(angleDeg.toDouble())
                val deltaRad = Math.toRadians((activeSweep * t).toDouble())

                // 端点处衰减振幅，使波浪平滑衔接圆点与起点
                val endFade = when {
                    t > 0.88f -> (1f - t) / 0.12f
                    t < 0.06f -> t / 0.06f
                    else -> 1f
                }
                val r = radius + waveAmplitude * endFade * sin(deltaRad * waveFrequency).toFloat()
                val x = cx + r * cos(angleRad).toFloat()
                val y = cy + r * sin(angleRad).toFloat()
                if (i == 0) {
                    wavyPath.moveTo(x, y)
                } else {
                    wavyPath.lineTo(x, y)
                }
            }
            canvas.drawPath(wavyPath, wavyArcPaint)
        }

        // 3. 绘制指示圆点
        val thumbAngleDeg = startAngleDeg + activeSweep
        val thumbAngleRad = Math.toRadians(thumbAngleDeg.toDouble())
        val thumbX = cx + radius * cos(thumbAngleRad).toFloat()
        val thumbY = cy + radius * sin(thumbAngleRad).toFloat()
        thumbPaint.color = if (isActive) activeColor else inactiveThumbColor
        canvas.drawCircle(thumbX, thumbY, thumbRadius, thumbPaint)

        // 4. 绘制中心百分比文字
        val label = "${if (isActive) progress else 0}%"
        val fontMetrics = textPaint.fontMetrics
        val textBaselineY = cy - (fontMetrics.ascent + fontMetrics.descent) / 2f
        canvas.drawText(label, cx, textBaselineY, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isActive) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateProgressFromTouch(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                updateProgressFromTouch(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    private fun updateProgressFromTouch(x: Float, y: Float) {
        val cx = width / 2f
        val cy = height / 2f
        var angleDeg = (atan2((y - cy).toDouble(), (x - cx).toDouble()) * 180.0 / PI).toFloat()
        if (angleDeg < 0f) angleDeg += 360f

        var relativeAngle = angleDeg - startAngleDeg
        if (relativeAngle < 0f) relativeAngle += 360f

        // 忽略底部 90° 缺口区域的误触，吸附至 0% 或 100%
        val clampedAngle = if (relativeAngle > totalSweepDeg) {
            if (relativeAngle > totalSweepDeg + 45f) 0f else totalSweepDeg
        } else {
            relativeAngle
        }

        val newProgress = ((clampedAngle / totalSweepDeg) * 100f).roundToInt()
        if (newProgress != progress) {
            progress = newProgress
            onProgressChangedListener?.invoke(progress)
        }
    }
}
