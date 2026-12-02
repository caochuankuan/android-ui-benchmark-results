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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class WavyCircularDialView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress = 0 // 0..100
    private var isEnabledEffect = false

    var onProgressChangedListener: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.dial_track_inactive)
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val wavyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.STROKE
        strokeWidth = 2.6f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.dial_thumb_inactive)
        style = Paint.Style.FILL
    }

    private val arcRect = RectF()
    private val wavyPath = Path()

    private val startAngle = 135f
    private val totalSweep = 270f

    fun setDialState(percent: Int, enabled: Boolean) {
        progress = percent.coerceIn(0, 100)
        isEnabledEffect = enabled
        thumbPaint.color = ContextCompat.getColor(
            context,
            if (enabled && progress > 0) R.color.purple_primary else R.color.dial_thumb_inactive
        )
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val padding = 11f * density
        val size = minOf(w, h) - padding * 2f
        val left = (w - size) / 2f
        val top = (h - size) / 2f
        arcRect.set(left, top, left + size, top + size)

        val cx = w / 2f
        val cy = h / 2f
        val radius = size / 2f

        // Background 270-deg arc
        canvas.drawArc(arcRect, startAngle, totalSweep, false, trackPaint)

        val activeSweep = totalSweep * (progress / 100f)

        // Draw wavy purple arc if enabled and progress > 0
        if (isEnabledEffect && progress > 0) {
            wavyPath.reset()
            val waveAmplitude = 3.2f * density
            val waveFreq = 16.0 // cycles per degree factor
            val step = 1.0f
            var deg = 0f
            var first = true
            while (deg <= activeSweep) {
                val angleRad = Math.toRadians((startAngle + deg).toDouble())
                val waveOffset = (sin(Math.toRadians((deg * waveFreq))) * waveAmplitude).toFloat()
                val r = radius + waveOffset
                val x = cx + r * cos(angleRad).toFloat()
                val y = cy + r * sin(angleRad).toFloat()
                if (first) {
                    wavyPath.moveTo(x, y)
                    first = false
                } else {
                    wavyPath.lineTo(x, y)
                }
                deg += step
            }
            canvas.drawPath(wavyPath, wavyPaint)
        }

        // Draw thumb circle at current angle
        val thumbAngleRad = Math.toRadians((startAngle + activeSweep).toDouble())
        val thumbX = cx + radius * cos(thumbAngleRad).toFloat()
        val thumbY = cy + radius * sin(thumbAngleRad).toFloat()
        val thumbRadius = 5.2f * density
        canvas.drawCircle(thumbX, thumbY, thumbRadius, thumbPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabledEffect) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val cx = width / 2f
                val cy = height / 2f
                var angle = Math.toDegrees(atan2((event.y - cy).toDouble(), (event.x - cx).toDouble())).toFloat()
                if (angle < 0f) angle += 360f

                var relative = angle - startAngle
                if (relative < 0f) relative += 360f

                if (relative <= totalSweep) {
                    val newProgress = ((relative / totalSweep) * 100f).roundToInt().coerceIn(0, 100)
                    if (newProgress != progress) {
                        progress = newProgress
                        thumbPaint.color = ContextCompat.getColor(
                            context,
                            if (progress > 0) R.color.purple_primary else R.color.dial_thumb_inactive
                        )
                        invalidate()
                        onProgressChangedListener?.invoke(progress)
                    }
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
