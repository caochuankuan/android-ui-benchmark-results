package com.example.wealthdashboard

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlin.math.max

data class ChartPoint(
    val dateLabel: String,
    val value: Float
)

class IncomeLineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var points: List<ChartPoint> = emptyList()
    private var animProgress: Float = 1f
    private var animator: ValueAnimator? = null

    private val density = resources.displayMetrics.density

    private val lineColor = ContextCompat.getColor(context, R.color.brand_primary)
    private val gridColor = ContextCompat.getColor(context, R.color.divider_light)
    private val labelColor = ContextCompat.getColor(context, R.color.text_muted)

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        color = lineColor
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = gridColor
        pathEffect = DashPathEffect(floatArrayOf(6f * density, 5f * density), 0f)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = labelColor
        textSize = 11f * resources.displayMetrics.scaledDensity
    }

    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(46, 36, 107, 253)
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = lineColor
    }

    private val dotCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val linePath = Path()
    private val fillPath = Path()

    init {
        if (isInEditMode) {
            points = listOf(
                ChartPoint("11-25", 420f),
                ChartPoint("11-26", 680f),
                ChartPoint("11-27", 590f),
                ChartPoint("11-28", 1120f),
                ChartPoint("11-29", 1540f),
                ChartPoint("11-30", 1380f),
                ChartPoint("12-01", 1920f)
            )
        }
    }

    fun setData(newPoints: List<ChartPoint>, animate: Boolean = true) {
        points = newPoints
        animator?.cancel()
        if (animate && points.size >= 2) {
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 480L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    animProgress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            animProgress = 1f
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.size < 2) return

        val leftPad = 48f * density
        val rightPad = 14f * density
        val topPad = 14f * density
        val bottomPad = 26f * density

        val chartWidth = width - leftPad - rightPad
        val chartHeight = height - topPad - bottomPad
        if (chartWidth <= 0f || chartHeight <= 0f) return

        val rawMin = points.minOf { it.value }
        val rawMax = points.maxOf { it.value }
        val range = max(rawMax - rawMin, 1f)
        val minVal = rawMin - range * 0.12f
        val maxVal = rawMax + range * 0.12f
        val span = max(maxVal - minVal, 1f)

        // 绘制 3 条水平参考虚线与 Y 轴刻度
        val gridSteps = 2
        labelPaint.textAlign = Paint.Align.RIGHT
        for (i in 0..gridSteps) {
            val ratio = i / gridSteps.toFloat()
            val y = topPad + chartHeight * (1f - ratio)
            canvas.drawLine(leftPad, y, width - rightPad, y, gridPaint)

            val tickValue = minVal + span * ratio
            val tickLabel = String.format(Locale.CHINA, "%.0f", tickValue)
            canvas.drawText(tickLabel, leftPad - 8f * density, y + 4f * density, labelPaint)
        }

        // 计算坐标点
        val stepX = chartWidth / (points.size - 1)
        val xs = FloatArray(points.size)
        val ys = FloatArray(points.size)
        for (i in points.indices) {
            xs[i] = leftPad + stepX * i
            val normalized = (points[i].value - minVal) / span
            val targetY = topPad + chartHeight * (1f - normalized)
            val baseY = topPad + chartHeight
            ys[i] = baseY - (baseY - targetY) * animProgress
        }

        // 构建平滑贝塞尔曲线路径
        linePath.reset()
        fillPath.reset()
        linePath.moveTo(xs[0], ys[0])
        fillPath.moveTo(xs[0], topPad + chartHeight)
        fillPath.lineTo(xs[0], ys[0])

        for (i in 0 until points.size - 1) {
            val midX = (xs[i] + xs[i + 1]) / 2f
            linePath.cubicTo(midX, ys[i], midX, ys[i + 1], xs[i + 1], ys[i + 1])
            fillPath.cubicTo(midX, ys[i], midX, ys[i + 1], xs[i + 1], ys[i + 1])
        }

        fillPath.lineTo(xs.last(), topPad + chartHeight)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f, topPad, 0f, topPad + chartHeight,
            Color.argb(72, 36, 107, 253),
            Color.argb(4, 36, 107, 253),
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)

        // 绘制末端高亮点
        val lastX = xs.last()
        val lastY = ys.last()
        canvas.drawCircle(lastX, lastY, 8f * density, haloPaint)
        canvas.drawCircle(lastX, lastY, 4.5f * density, dotPaint)
        canvas.drawCircle(lastX, lastY, 2f * density, dotCenterPaint)

        // 绘制 X 轴起止及中点日期
        val labelY = height - 6f * density
        labelPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(points.first().dateLabel, leftPad, labelY, labelPaint)

        val midIndex = points.size / 2
        labelPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(points[midIndex].dateLabel, xs[midIndex], labelY, labelPaint)

        labelPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(points.last().dateLabel, width - rightPad, labelY, labelPaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
