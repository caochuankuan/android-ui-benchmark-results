package com.example.assetdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.example.assetdashboard.R

/**
 * 资产分布环形图：三段圆弧（现金 / 固收 / 权益），间隙分隔，中心显示占比主题。
 */
class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var ratios = listOf(0.20f, 0.45f, 0.35f)
    private var colors = listOf(
        context.getColor(R.color.chart_cash),
        context.getColor(R.color.chart_fixed),
        context.getColor(R.color.chart_equity)
    )

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }

    private val rect = RectF()
    private val gapAngle = 4f
    private var strokeWidthDp = 22f

    fun setRatios(list: List<Float>) {
        ratios = list
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = minOf(width, height).toFloat()
        val strokeW = strokeWidthDp * resources.displayMetrics.density
        arcPaint.strokeWidth = strokeW

        val half = strokeW / 2f + 4f * resources.displayMetrics.density
        rect.set(half, half, size - half, size - half)

        val totalGap = gapAngle * ratios.size
        val available = 360f - totalGap
        var startAngle = -90f + gapAngle / 2f

        ratios.forEachIndexed { i, ratio ->
            val sweep = ratio * available
            arcPaint.color = colors[i % colors.size]
            canvas.drawArc(rect, startAngle, sweep, false, arcPaint)
            startAngle += sweep + gapAngle
        }
    }
}
