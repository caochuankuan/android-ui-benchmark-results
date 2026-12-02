package com.example.equalizer.widget

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import com.example.equalizer.R

/**
 * 底部效果卡片：270° 弧形 + 端点深色圆点 + 居中百分比文本
 */
class CircleArcView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    var percentText: String = "0%"
        set(value) { field = value; invalidate() }

    /** 0f..1f 圆点位置 */
    var dotPosition: Float = 0.3f
        set(value) { field = value.coerceIn(0f, 1f); invalidate() }

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f * context.resources.displayMetrics.density / 2f
        color = context.getColor(R.color.arc_bg)
        strokeCap = Paint.Cap.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.dot_dark)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_dark)
        textSize = 20f * context.resources.displayMetrics.scaledDensity / 2f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val rect = RectF()
    private val startAngle = 135f
    private val sweepAngle = 270f

    override fun onDraw(canvas: Canvas) {
        val size = minOf(width, height).toFloat()
        val pad = arcPaint.strokeWidth / 2f + 4f
        rect.set(pad, pad, size - pad, size - pad)

        canvas.drawArc(rect, startAngle, sweepAngle, false, arcPaint)

        val angle = Math.toRadians((startAngle + sweepAngle * dotPosition).toDouble())
        val radius = size / 2f - pad
        val cx = size / 2f + (Math.cos(angle) * radius).toFloat()
        val cy = size / 2f + (Math.sin(angle) * radius).toFloat()
        canvas.drawCircle(cx, cy, 10f * context.resources.displayMetrics.density / 2f, dotPaint)

        val baseline = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(percentText, size / 2f, baseline, textPaint)
    }
}
