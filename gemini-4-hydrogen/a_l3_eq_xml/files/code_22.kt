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

    var progress: Int = 0
        set(value) {
            field = value.coerceIn(0, 100)
            invalidate()
        }

    var isEffectEnabled: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    var onProgressChanged: ((Int) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val startAngleDeg = 135f
    private val sweepAngleDeg = 270f

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.track_inactive)
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val activeWavyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val thumbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = 15.5f * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
    }

    private val arcRect = RectF()
    private val wavyPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) / 2f - 10f * density

        arcRect.set(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawArc(arcRect, startAngleDeg, sweepAngleDeg, false, trackPaint)

        val currentSweep = sweepAngleDeg * (progress / 100f)
        val endAngleDeg = startAngleDeg + currentSweep

        // Draw wavy purple arc if progress > 0 and enabled
        if (progress > 0 && isEffectEnabled) {
            wavyPath.reset()
            val steps = (currentSweep * 2).toInt().coerceAtLeast(16)
            val amplitude = 3.2f * density
            val waveFrequency = 10.0

            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val angleDeg = startAngleDeg + t * currentSweep
                val angleRad = angleDeg * (PI / 180.0)
                val envelope = sin(t * PI).toFloat()
                val waveOffset = amplitude * envelope * sin(t * currentSweep * (PI / 180.0) * waveFrequency).toFloat()
                val r = radius + waveOffset
                val x = cx + r * cos(angleRad).toFloat()
                val y = cy + r * sin(angleRad).toFloat()
                if (i == 0) {
                    wavyPath.moveTo(x, y)
                } else {
                    wavyPath.lineTo(x, y)
                }
            }
            canvas.drawPath(wavyPath, activeWavyPaint)
        }

        // Draw thumb circle
        val endRad = endAngleDeg * (PI / 180.0)
        val thumbX = cx + radius * cos(endRad).toFloat()
        val thumbY = cy + radius * sin(endRad).toFloat()
        thumbPaint.color = ContextCompat.getColor(
            context,
            if (isEffectEnabled && progress > 0) R.color.purple_primary else R.color.knob_off_thumb
        )
        canvas.drawCircle(thumbX, thumbY, 5.2f * density, thumbPaint)

        // Draw percentage text in center
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText("$progress%", cx, textY, textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateProgressFromTouch(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun updateProgressFromTouch(x: Float, y: Float) {
        val cx = width / 2f
        val cy = height / 2f
        var angleDeg = Math.toDegrees(atan2((y - cy).toDouble(), (x - cx).toDouble())).toFloat()
        if (angleDeg < 0f) angleDeg += 360f

        var relativeAngle = angleDeg - startAngleDeg
        if (relativeAngle < 0f) relativeAngle += 360f

        if (relativeAngle <= sweepAngleDeg) {
            val newProgress = ((relativeAngle / sweepAngleDeg) * 100f).roundToInt().coerceIn(0, 100)
            if (newProgress != progress) {
                progress = newProgress
                onProgressChanged?.invoke(newProgress)
            }
        }
    }
}
