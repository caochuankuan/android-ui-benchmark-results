package com.example.dashboard.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.dashboard.R

class DonutView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val stroke = 26f
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        strokeCap = Paint.Cap.BUTT
    }
    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.white)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textAlign = Paint.Align.CENTER
    }
    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_secondary)
        textAlign = Paint.Align.CENTER
    }
    private val rect = RectF()
    private var segments: List<Pair<Int, Float>> = listOf()

    fun setData(colors: List<Int>, ratios: List<Float>) {
        segments = colors.zip(ratios)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val half = stroke / 2 + 4f
        rect.set(half, half, width - half, height - half)
        if (segments.isEmpty()) {
            paint.color = ContextCompat.getColor(context, R.color.divider)
            canvas.drawArc(rect, 0f, 360f, false, paint)
        } else {
            var start = -90f
            segments.forEach { (color, ratio) ->
                paint.color = color
                val sweep = ratio * 360f - 3f
                canvas.drawArc(rect, start, sweep, false, paint)
                start += ratio * 360f
            }
        }
        textPaint.textSize = width * 0.22f
        subTextPaint.textSize = width * 0.11f
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawText("资产", cx, cy - width * 0.04f, subTextPaint)
        canvas.drawText("100%", cx, cy + width * 0.14f, textPaint)
    }
}