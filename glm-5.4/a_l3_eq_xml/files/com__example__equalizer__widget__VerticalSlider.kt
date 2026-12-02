package com.example.equalizer.widget

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.example.equalizer.R

class VerticalSlider @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var onProgressChanged: ((Float) -> Unit)? = null

    /** 0f..1f */
    var progress: Float = 0.5f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, 0f, 400f,
            ContextCompatColor(context, R.color.track_top),
            ContextCompatColor(context, R.color.track_bottom),
            Shader.TileMode.CLAMP
        )
    }
    private val knobPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompatColor(context, R.color.purple_knob)
    }
    private val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }
    private val trackRect = RectF()

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val trackW = w * 0.62f
        val half = w / 2f
        val r = trackW / 2f
        trackRect.set(half - r, 0f, half + r, h)
        canvas.drawRoundRect(trackRect, r, r, trackPaint)

        val knobR = w * 0.36f
        val cy = h - progress * (h - knobR) - knobR
        canvas.drawCircle(half, cy, knobR, knobPaint)

        // 白色小花：中心圆 + 8 个花瓣圆
        val petalR = knobR * 0.22f
        val orbit = knobR * 0.45f
        for (i in 0 until 8) {
            val a = Math.toRadians((i * 45).toDouble())
            canvas.drawCircle(
                half + (Math.cos(a) * orbit).toFloat(),
                cy + (Math.sin(a) * orbit).toFloat(),
                petalR, whitePaint
            )
        }
        canvas.drawCircle(half, cy, knobR * 0.3f, whitePaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val knobR = width * 0.36f
                progress = ((height - knobR - event.y) / (height - 2 * knobR))
                    .coerceIn(0f, 1f)
                onProgressChanged?.invoke(progress)
                parent.requestDisallowInterceptTouchEvent(true)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun ContextCompatColor(c: Context, id: Int) = c.getColor(id)
}
