package com.example.assetdashboard

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.max

class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class ChartPoint(val label: String, val value: Float)

    private val density = resources.displayMetrics.density

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 2.5f * density
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = Color.parseColor("#E9EDF3")
        pathEffect = DashPathEffect(floatArrayOf(6f * density, 6f * density), 0f)
    }

    private val zeroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = Color.parseColor("#C4CCD9")
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textSize = 10f * density
        color = Color.parseColor("#98A2B3")
        textAlign = Paint.Align.CENTER
    }

    private val dotHaloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#3310B981")
    }

    private val dotRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val dotCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private var points: List<ChartPoint> = emptyList()
    private var progress = 0f
    private var animator: ValueAnimator? = null

    private val positiveColor = Color.parseColor("#10B981")
    private val negativeColor = Color.parseColor("#F0524D")

    fun setData(data: List<ChartPoint>, animate: Boolean = true) {
        points = data
        animator?.cancel()
        if (!animate || data.isEmpty()) {
            progress = 1f
            invalidate()
            return
        }
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000L
            interpolator = DecelerateInterpolator(1.6f)
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        var heightSpec = heightMeasureSpec
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.EXACTLY) {
            heightSpec = MeasureSpec.makeMeasureSpec((180f * density).toInt(), MeasureSpec.EXACTLY)
        }
        super.onMeasure(widthMeasureSpec, heightSpec)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.isEmpty()) return

        val padLeft = 6f * density
        val padRight = 6f * density
        val padTop = 14f * density
        val padBottom = 26f * density

        val chartWidth = width - padLeft - padRight
        val chartHeight = height - padTop - padBottom
        if (chartWidth <= 0f || chartHeight <= 0f) return

        var minValue = points.minOf { it.value }
        var maxValue = points.maxOf { it.value }
        if (minValue > 0f) minValue = 0f
        if (maxValue < 0f) maxValue = 0f
        maxValue += (maxValue - minValue) * 0.12f

        val range = max(maxValue - minValue, 0.0001f)

        fun xOf(index: Int): Float =
            padLeft + chartWidth * (index.toFloat() / (points.size - 1))

        fun yOf(value: Float): Float =
            padTop + (maxValue - value) / range * chartHeight

        val zeroY = yOf(0f)

        // 三条横向参考网格线
        val gridYs = floatArrayOf(padTop, padTop + chartHeight / 2f, padTop + chartHeight)
        gridYs.forEach { y ->
            canvas.drawLine(padLeft, y, width - padRight, y, gridPaint)
        }

        // 0 轴
        if (minValue < 0f) {
            canvas.drawLine(padLeft, zeroY, width - padRight, zeroY, zeroPaint)
        }

        val coords = points.mapIndexed { i, p -> PointF(xOf(i), yOf(p.value)) }
        val linePath = buildSmoothPath(coords)

        // 以 0 轴闭合的填充路径
        val fillPath = Path(linePath)
        fillPath.lineTo(coords.last().x, zeroY)
        fillPath.lineTo(coords.first().x, zeroY)
        fillPath.close()

        val clipRight = padLeft + chartWidth * progress

        val periodColor = if (points.sumOf { it.value.toDouble() } >= 0.0) {
            positiveColor
        } else {
            negativeColor
        }
        linePaint.color = periodColor
        dotCorePaint.color = periodColor

        canvas.save()
        canvas.clipRect(0f, 0f, clipRight, height.toFloat())

        if (minValue < 0f) {
            val positiveShader = LinearGradient(
                0f, padTop,
                0f, zeroY,
                colorWithAlpha(positiveColor, 58),
                colorWithAlpha(positiveColor, 4),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = positiveShader
            canvas.save()
            canvas.clipRect(padLeft, padTop, width - padRight, zeroY)
            canvas.drawPath(fillPath, fillPaint)
            canvas.restore()

            val negativeShader = LinearGradient(
                0f, zeroY,
                0f, padTop + chartHeight,
                colorWithAlpha(negativeColor, 42),
                colorWithAlpha(negativeColor, 4),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = negativeShader
            canvas.save()
            canvas.clipRect(padLeft, zeroY, width - padRight, padTop + chartHeight + 1f)
            canvas.drawPath(fillPath, fillPaint)
            canvas.restore()

            fillPaint.shader = null
        } else {
            val shader = LinearGradient(
                0f, padTop,
                0f, padTop + chartHeight,
                colorWithAlpha(positiveColor, 58),
                colorWithAlpha(positiveColor, 4),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = shader
            canvas.drawPath(fillPath, fillPaint)
            fillPaint.shader = null
        }

        canvas.drawPath(linePath, linePaint)

        if (progress >= 0.995f) {
            val last = coords.last()
            canvas.drawCircle(last.x, last.y, 9f * density, dotHaloPaint)
            canvas.drawCircle(last.x, last.y, 5.5f * density, dotRingPaint)
            canvas.drawCircle(last.x, last.y, 3.2f * density, dotCorePaint)
        }

        canvas.restore()

        // X 轴日期标签
        val labelIndices = when {
            points.size <= 7 -> points.indices.toList()
            else -> listOf(0, (points.size - 1) / 4, (points.size - 1) * 2 / 4,
                (points.size - 1) * 3 / 4, points.size - 1)
        }
        val labelY = height - 8f * density
        labelIndices.forEach { index ->
            canvas.drawText(points[index].label, xOf(index), labelY, labelPaint)
        }
    }

    private fun buildSmoothPath(points: List<PointF>): Path {
        val path = Path()
        path.moveTo(points.first().x, points.first().y)
        for (i in 0 until points.size - 1) {
            val current = points[i]
            val next = points[i + 1]
            val midX = (current.x + next.x) / 2f
            path.cubicTo(midX, current.y, midX, next.y, next.x, next.y)
        }
        return path
    }

    private fun colorWithAlpha(color: Int, alpha: Int): Int {
        return Color.argb(
            alpha,
            Color.red(color),
            Color.green(color),
            Color.blue(color)
        )
    }
}
