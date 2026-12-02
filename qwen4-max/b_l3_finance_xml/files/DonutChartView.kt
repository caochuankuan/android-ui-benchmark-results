package com.example.wealth

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Segment(val value: Float, val color: Int)

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity

    private var segments: List<Segment> = emptyList()
    private var progress = 0f
    private var animator: ValueAnimator? = null

    private var centerTitle = "总资产"
    private var centerValue = ""

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 13f * d
        strokeCap = Paint.Cap.BUTT
    }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 13f * d
        color = Color.parseColor("#1E2740")
    }

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 10f * sp
        color = Color.parseColor("#98A2B8")
        textAlign = Paint.Align.CENTER
    }

    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 15f * sp
        color = Color.parseColor("#F4F7FC")
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val arcRect = RectF()

    fun setData(newSegments: List<Segment>, newCenterValue: String) {
        segments = newSegments
        centerValue = newCenterValue
        animator?.cancel()
        progress = 0f
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 800L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun setCenterValue(text: String) {
        centerValue = text
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        val stroke = 13f * d
        val inset = stroke / 2f + 2f * d
        arcRect.set(inset, inset, width - inset, height - inset)
        canvas.drawArc(arcRect, 0f, 360f, false, trackPaint)

        val total = segments.sumOf { it.value.toDouble() }.toFloat()
        if (total > 0f && segments.isNotEmpty()) {
            val gap = if (segments.size > 1) 5f else 0f
            var start = -90f
            for (s in segments) {
                val fullSweep = s.value / total * 360f * progress
                val sweep = (fullSweep - gap).coerceAtLeast(0f)
                arcPaint.color = s.color
                canvas.drawArc(arcRect, start + gap / 2f, sweep, false, arcPaint)
                start += fullSweep
            }
        }

        val cx = width / 2f
        val cy = height / 2f
        canvas.drawText(centerTitle, cx, cy - 5f * d, titlePaint)
        canvas.drawText(centerValue, cx, cy + 14f * d, valuePaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
