package com.example.assetdashboard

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

    private val density = resources.displayMetrics.density
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 14f * density
        strokeCap = Paint.Cap.ROUND
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = 10f * density
        color = Color.parseColor("#98A2B3")
    }

    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
        textSize = 13f * density
        isFakeBoldText = true
        color = Color.parseColor("#1D2433")
    }

    private var segments: List<Segment> = emptyList()
    private var progress = 0f
    private var centerLabel: String = "总资产"
    private var centerValue: String = ""
    private var animator: ValueAnimator? = null

    private val oval = RectF()

    fun setData(data: List<Segment>) {
        segments = data
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 950L
            interpolator = DecelerateInterpolator(1.5f)
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun setCenter(label: String, value: String) {
        centerLabel = label
        centerValue = value
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val defaultSize = (140f * density).toInt()
        val width = if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.EXACTLY) {
            MeasureSpec.getSize(widthMeasureSpec)
        } else {
            defaultSize
        }
        val height = if (MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.EXACTLY) {
            MeasureSpec.getSize(heightMeasureSpec)
        } else {
            defaultSize
        }
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (segments.isEmpty()) return

        val total = segments.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.0001f)
        val size = minOf(width, height).toFloat()
        val inset = arcPaint.strokeWidth / 2f + 2f * density
        oval.set(inset, inset, size - inset, size - inset)

        val gapDegrees = 3.2f
        var startAngle = -90f
        segments.forEach { segment ->
            val sweep = segment.value / total * 360f - gapDegrees
            arcPaint.color = segment.color
            canvas.drawArc(oval, startAngle, sweep * progress, false, arcPaint)
            startAngle += segment.value / total * 360f
        }

        val centerX = size / 2f
        val centerY = size / 2f
        val lineGap = 2f * density
        val totalTextHeight = labelPaint.textSize() + valuePaint.textSize() + lineGap
        val top = centerY - totalTextHeight / 2f

        canvas.drawText(
            centerLabel,
            centerX,
            top - labelPaint.ascent(),
            labelPaint
        )
        canvas.drawText(
            centerValue,
            centerX,
            top + labelPaint.textSize() + lineGap - valuePaint.ascent(),
            valuePaint
        )
    }
}
