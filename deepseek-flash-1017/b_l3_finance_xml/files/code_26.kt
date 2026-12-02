package com.example.wealthdash.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import com.example.wealthdash.R

/**
 * 近 7 日 / 近 1 日收益走势折线图。
 * 支持：渐变填充、虚线网格、数据点、入场从左到右的绘制动画。
 */
class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.4f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = ContextCompat.getColor(context, R.color.chart_line)
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        color = ContextCompat.getColor(context, R.color.chart_grid)
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(5f)), 0f)
    }

    private val dotFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.chart_dot)
    }

    private val dotStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = ContextCompat.getColor(context, R.color.chart_line)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = dp(10f)
        color = ContextCompat.getColor(context, R.color.chart_label)
        textAlign = Paint.Align.CENTER
    }

    private val linePath = Path()
    private val fillPath = Path()

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var progress = 1f
    private var animator: ValueAnimator? = null

    fun setData(newValues: List<Float>, newLabels: List<String>, animate: Boolean = true) {
        values = newValues
        labels = newLabels
        animator?.cancel()
        if (animate && newValues.isNotEmpty()) {
            progress = 0f
            invalidate()
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 680L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            progress = 1f
            invalidate()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val n = values.size
        if (n < 2) return

        val left = paddingLeft + dp(6f)
        val right = width - paddingRight - dp(6f)
        val top = paddingTop + dp(8f)
        val bottom = height - paddingBottom - dp(20f)
        if (right - left <= 0f || bottom - top <= 0f) return

        var minValue = values.min()
        var maxValue = values.max()
        minValue = minOf(minValue, 0f)
        maxValue = maxOf(maxValue, 0f)
        if (maxValue - minValue < 0.0001f) {
            maxValue += 1f
            minValue -= 1f
        }
        val padding = (maxValue - minValue) * 0.18f
        minValue -= padding
        maxValue += padding

        val chartHeight = bottom - top
        val stepX = (right - left) / (n - 1).toFloat()

        fun xAt(index: Int): Float = left + stepX * index
        fun yAt(value: Float): Float =
            bottom - (value - minValue) / (maxValue - minValue) * chartHeight

        // ---- 网格 ----
        val gridLines = 3
        for (i in 0..gridLines) {
            val y = top + chartHeight * i / gridLines
            canvas.drawLine(left, y, right, y, gridPaint)
        }

        // ---- 构建路径 ----
        linePath.reset()
        fillPath.reset()
        for (i in 0 until n) {
            val x = xAt(i)
            val y = yAt(values[i])
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(xAt(n - 1), bottom)
        fillPath.lineTo(xAt(0), bottom)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            ContextCompat.getColor(context, R.color.chart_fill_top),
            ContextCompat.getColor(context, R.color.chart_fill_bottom),
            Shader.TileMode.CLAMP
        )

        // ---- 裁剪绘制折线 + 渐变填充 ----
        val saveCount = canvas.save()
        canvas.clipRect(0f, 0f, width * progress, height.toFloat())
        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)
        canvas.restoreToCount(saveCount)

        // ---- 数据点 ----
        for (i in 0 until n) {
            val cx = xAt(i)
            if (cx > width * progress) break
            val isLast = i == n - 1
            val radius = if (isLast) dp(4.2f) else dp(2.6f)
            val cy = yAt(values[i])
            canvas.drawCircle(cx, cy, radius, dotFillPaint)
            canvas.drawCircle(cx, cy, radius, dotStrokePaint)
        }

        // ---- 底部标签 ----
        drawLabels(canvas, n) { index -> xAt(index) }
    }

    private fun drawLabels(canvas: Canvas, size: Int, xProvider: (Int) -> Float) {
        if (labels.size != size) return
        val indices: List<Int> = if (size <= 7) {
            (0 until size).toList()
        } else {
            val count = 5
            (0 until count).map { round(it * (size - 1) / (count - 1).toFloat()) }
        }.distinct()

        val textY = height - paddingBottom - dp(4f)
        indices.forEach { index ->
            val x = xProvider(index).coerceIn(paddingLeft + dp(12f), width - paddingRight - dp(12f))
            canvas.drawText(labels[index], x, textY, labelPaint)
        }
    }

    private fun round(value: Float): Int = kotlin.math.roundToInt(value)
}
