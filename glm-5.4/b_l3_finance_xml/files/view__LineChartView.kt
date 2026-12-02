package com.example.assetdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import com.example.assetdashboard.R
import kotlin.math.abs
import kotlin.math.max

/**
 * 收益走势折线图：带渐变填充、数据点与辅助网格线。
 */
class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var data: List<Float> = emptyList()

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.primary)
        style = Paint.Style.STROKE
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val pointPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.primary)
        style = Paint.Style.FILL
    }

    private val pointInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.divider)
        strokeWidth = 1f
    }

    private val zeroLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_tertiary)
        strokeWidth = 1f
        pathEffect = android.graphics.DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }

    private val linePath = Path()
    private val fillPath = Path()

    private val paddingLeft = 8f
    private val paddingRight = 8f
    private val paddingTop = 16f
    private val paddingBottom = 16f
    private val pointRadius = 8f

    fun setData(points: List<Float>) {
        data = points
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.size < 2) return

        val w = width.toFloat()
        val h = height.toFloat()
        val chartW = w - paddingLeft - paddingRight
        val chartH = h - paddingTop - paddingBottom

        val maxAbs = max(1f, data.maxOf { abs(it) })

        val stepX = chartW / (data.size - 1)

        fun xOf(i: Int) = paddingLeft + i * stepX
        fun yOf(v: Float) = paddingTop + chartH / 2f - (v / maxAbs) * (chartH / 2f)

        // 网格线（上/下边界）
        canvas.drawLine(paddingLeft, paddingTop, w - paddingRight, paddingTop, gridPaint)
        canvas.drawLine(paddingLeft, h - paddingBottom, w - paddingRight, h - paddingBottom, gridPaint)
        // 零轴虚线
        val zeroY = yOf(0f)
        canvas.drawLine(paddingLeft, zeroY, w - paddingRight, zeroY, zeroLinePaint)

        // 折线路径
        linePath.reset()
        fillPath.reset()
        data.forEachIndexed { i, v ->
            val x = xOf(i)
            val y = yOf(v)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, zeroY)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(xOf(data.size - 1), zeroY)
        fillPath.close()

        // 渐变填充
        fillPaint.shader = LinearGradient(
            0f, paddingTop, 0f, h - paddingBottom,
            context.getColor(R.color.primary),
            context.getColor(R.color.chart_gradient_end),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fillPath, fillPaint)
        fillPaint.shader = null

        // 折线
        canvas.drawPath(linePath, linePaint)

        // 数据点
        data.forEachIndexed { i, v ->
            val x = xOf(i)
            val y = yOf(v)
            canvas.drawCircle(x, y, pointRadius, pointPaint)
            canvas.drawCircle(x, y, pointRadius / 2f, pointInnerPaint)
        }
    }
}
