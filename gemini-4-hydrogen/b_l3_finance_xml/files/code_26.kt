package com.example.wealthdashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.min

data class AssetSegment(
    val label: String,
    val percentage: Float,
    val color: Int
)

class AssetDonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var segments: List<AssetSegment> = emptyList()
    private val density = resources.displayMetrics.density
    private val arcRect = RectF()

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 18f * density
        strokeCap = Paint.Cap.BUTT
    }

    private val centerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_muted)
        textSize = 11f * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
    }

    private val centerValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = 15f * resources.displayMetrics.scaledDensity
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }

    init {
        if (isInEditMode) {
            segments = listOf(
                AssetSegment("现金类", 26.4f, ContextCompat.getColor(context, R.color.asset_cash)),
                AssetSegment("固收类", 44.8f, ContextCompat.getColor(context, R.color.asset_fixed)),
                AssetSegment("权益类", 28.8f, ContextCompat.getColor(context, R.color.asset_equity))
            )
        }
    }

    fun setSegments(newSegments: List<AssetSegment>) {
        segments = newSegments
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (segments.isEmpty()) return

        val strokeW = 18f * density
        val size = min(width, height).toFloat()
        val halfStroke = strokeW / 2f
        val left = (width - size) / 2f + halfStroke + 4f * density
        val top = (height - size) / 2f + halfStroke + 4f * density
        val right = (width + size) / 2f - halfStroke - 4f * density
        val bottom = (height + size) / 2f - halfStroke - 4f * density
        arcRect.set(left, top, right, bottom)

        val total = segments.sumOf { it.percentage.toDouble() }.toFloat().coerceAtLeast(1f)
        val gapAngle = if (segments.size > 1) 3f else 0f
        var startAngle = -90f

        for (segment in segments) {
            val sweep = (segment.percentage / total) * 360f - gapAngle
            if (sweep > 0f) {
                arcPaint.color = segment.color
                canvas.drawArc(arcRect, startAngle, sweep, false, arcPaint)
            }
            startAngle += sweep + gapAngle
        }

        val centerX = width / 2f
        val centerY = height / 2f
        canvas.drawText("资产配置", centerX, centerY - 4f * density, centerTitlePaint)
        canvas.drawText("${segments.size}大类", centerX, centerY + 15f * density, centerValuePaint)
    }
}
