package com.example.wealthdashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class ProfitChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Point(
        val label: String,
        val value: Double
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePath = Path()
    private val fillPath = Path()
    private val plot = RectF()

    private val accent = context.getColor(R.color.accent)
    private val muted = context.getColor(R.color.text_tertiary)
    private val grid = context.getColor(R.color.divider)
    private val amountFormat = DecimalFormat("#,##0.00")
    private val axisFormat = DecimalFormat("0")

    private var points: List<Point> = emptyList()
    private var selectedIndex = -1
    private var privateMode = false

    private var minimum = 0.0
    private var maximum = 1.0

    var onPointSelected: ((Point) -> Unit)? = null

    init {
        isClickable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        if (isInEditMode) {
            points = listOf(
                Point("06/12", 86.0),
                Point("06/13", 138.0),
                Point("06/14", 112.0),
                Point("06/15", 162.0),
                Point("06/16", 149.0),
                Point("06/17", 213.0),
                Point("06/18", 186.42)
            )
        }

        updateDescription()
    }

    fun setData(data: List<Point>) {
        points = data.toList()
        selectedIndex = -1
        updateDescription()
        invalidate()
    }

    fun setPrivateMode(enabled: Boolean) {
        privateMode = enabled
        updateDescription()
        invalidate()
    }

    private fun updateDescription() {
        contentDescription = if (privateMode) {
            "每日收益走势图，金额已隐藏"
        } else {
            "每日收益走势图，共${points.size}个数据点，点击查看对应日期收益"
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (width <= 0 || height <= 0) return

        plot.set(
            dp(3f),
            dp(18f),
            width.toFloat() - dp(45f),
            height.toFloat() - dp(30f)
        )

        if (plot.width() <= 0f || plot.height() <= 0f) return

        if (points.isEmpty()) {
            paint.style = Paint.Style.FILL
            paint.color = muted
            paint.textSize = sp(12f)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("暂无收益数据", width / 2f, height / 2f, paint)
            return
        }

        val rawMin = min(0.0, points.minOf { it.value })
        val rawMax = max(0.0, points.maxOf { it.value })
        val range = max(rawMax - rawMin, 1.0)
        minimum = rawMin - range * 0.12
        maximum = rawMax + range * 0.16

        drawGrid(canvas)
        drawCurve(canvas)
        drawDateLabels(canvas)

        val active = if (selectedIndex in points.indices) {
            selectedIndex
        } else {
            points.lastIndex
        }

        drawMarker(canvas, active, selectedIndex in points.indices)
    }

    private fun drawGrid(canvas: Canvas) {
        paint.shader = null
        paint.strokeWidth = dp(1f)
        paint.style = Paint.Style.STROKE
        paint.color = grid

        for (index in 0..3) {
            val y = plot.top + plot.height() * index / 3f
            canvas.drawLine(plot.left, y, plot.right, y, paint)

            val value = maximum - (maximum - minimum) * index / 3.0
            paint.style = Paint.Style.FILL
            paint.color = muted
            paint.textSize = sp(9f)
            paint.textAlign = Paint.Align.LEFT

            canvas.drawText(
                if (privateMode) "**" else axisFormat.format(value),
                plot.right + dp(8f),
                y + dp(3f),
                paint
            )

            paint.style = Paint.Style.STROKE
            paint.color = grid
        }
    }

    private fun drawCurve(canvas: Canvas) {
        linePath.reset()
        linePath.moveTo(xAt(0), yAt(points.first().value))

        for (index in 1 until points.size) {
            val previousX = xAt(index - 1)
            val previousY = yAt(points[index - 1].value)
            val currentX = xAt(index)
            val currentY = yAt(points[index].value)
            val middleX = (previousX + currentX) / 2f

            linePath.cubicTo(
                middleX,
                previousY,
                middleX,
                currentY,
                currentX,
                currentY
            )
        }

        fillPath.set(linePath)
        fillPath.lineTo(xAt(points.lastIndex), plot.bottom)
        fillPath.lineTo(xAt(0), plot.bottom)
        fillPath.close()

        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f,
            plot.top,
            0f,
            plot.bottom,
            Color.argb(65, 40, 135, 119),
            Color.argb(0, 40, 135, 119),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fillPath, paint)

        paint.shader = null
        paint.color = accent
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2.4f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(linePath, paint)
        paint.style = Paint.Style.FILL
    }

    private fun drawDateLabels(canvas: Canvas) {
        val indices = listOf(
            0,
            points.lastIndex / 2,
            points.lastIndex
        ).distinct()

        paint.color = muted
        paint.textSize = sp(9f)
        paint.style = Paint.Style.FILL

        indices.forEach { index ->
            paint.textAlign = when (index) {
                0 -> Paint.Align.LEFT
                points.lastIndex -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }

            canvas.drawText(
                points[index].label,
                xAt(index),
                height - dp(8f),
                paint
            )
        }
    }

    private fun drawMarker(
        canvas: Canvas,
        index: Int,
        showTooltip: Boolean
    ) {
        val x = xAt(index)
        val y = yAt(points[index].value)

        if (showTooltip) {
            paint.color = Color.argb(70, 40, 135, 119)
            paint.strokeWidth = dp(1f)
            canvas.drawLine(x, plot.top, x, plot.bottom, paint)
        }

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(5f), paint)
        paint.color = accent
        canvas.drawCircle(x, y, dp(3f), paint)

        if (!showTooltip) return

        val point = points[index]
        val value = if (privateMode) {
            "****"
        } else {
            val sign = if (point.value > 0) "+" else ""
            sign + amountFormat.format(point.value)
        }

        val text = "${point.label}  $value"
        paint.textSize = sp(10f)
        paint.textAlign = Paint.Align.LEFT

        val bubbleWidth = paint.measureText(text) + dp(18f)
        val bubbleHeight = dp(27f)
        val left = (x - bubbleWidth / 2f).coerceIn(
            0f,
            max(0f, width.toFloat() - bubbleWidth)
        )
        val top = max(dp(1f), y - bubbleHeight - dp(12f))

        paint.color = context.getColor(R.color.hero_start)
        canvas.drawRoundRect(
            left,
            top,
            left + bubbleWidth,
            top + bubbleHeight,
            dp(7f),
            dp(7f),
            paint
        )

        paint.color = Color.WHITE
        val baseline = top + bubbleHeight / 2f -
            (paint.ascent() + paint.descent()) / 2f

        canvas.drawText(text, left + dp(9f), baseline, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (points.isEmpty() || plot.width() <= 0f) return false

        return when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> true

            MotionEvent.ACTION_UP -> {
                if (event.x >= plot.left - dp(12f) &&
                    event.x <= plot.right + dp(12f) &&
                    event.y >= 0f &&
                    event.y <= height.toFloat()
                ) {
                    val fraction = (
                        (event.x - plot.left) / plot.width()
                    ).coerceIn(0f, 1f)

                    selectedIndex = (
                        fraction * points.lastIndex
                    ).roundToInt()

                    onPointSelected?.invoke(points[selectedIndex])
                    invalidate()
                    performClick()
                }
                true
            }

            MotionEvent.ACTION_CANCEL -> true
            else -> true
        }
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun xAt(index: Int): Float {
        return if (points.size <= 1) {
            plot.centerX()
        } else {
            plot.left + plot.width() * index / points.lastIndex
        }
    }

    private fun yAt(value: Double): Float {
        val range = maximum - minimum
        if (abs(range) < 0.000001) return plot.centerY()

        return plot.bottom -
            ((value - minimum) / range * plot.height()).toFloat()
    }

    private fun dp(value: Float): Float =
        value * resources.displayMetrics.density

    private fun sp(value: Float): Float =
        value * resources.displayMetrics.scaledDensity
}
