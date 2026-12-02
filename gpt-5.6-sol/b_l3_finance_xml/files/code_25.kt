package com.example.assetdashboard.view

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
import androidx.core.content.ContextCompat
import com.example.assetdashboard.R
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class ProfitLineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_grid)
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_tertiary)
        textSize = sp(10f)
        textAlign = Paint.Align.CENTER
    }

    private val selectedLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary_line)
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    private val selectedOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        setShadowLayer(dp(4f), 0f, dp(1f), 0x33000000)
    }

    private val selectedInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.primary)
        style = Paint.Style.FILL
    }

    private val tooltipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.asset_card_start)
        style = Paint.Style.FILL
    }

    private val tooltipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
    }

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var selectedIndex = -1
    private val points = mutableListOf<Pair<Float, Float>>()

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        isClickable = true
    }

    fun setChartData(newValues: List<Float>, newLabels: List<String>) {
        values = newValues
        labels = newLabels
        selectedIndex = if (newValues.isNotEmpty()) newValues.lastIndex else -1
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (values.size < 2) return

        val left = dp(4f)
        val right = width - dp(4f)
        val top = dp(28f)
        val bottom = height - dp(28f)
        val chartHeight = bottom - top
        val chartWidth = right - left

        drawGrid(canvas, left, right, top, bottom)

        val dataMin = values.minOrNull() ?: 0f
        val dataMax = values.maxOrNull() ?: 1f
        val rangePadding = max((dataMax - dataMin) * 0.18f, 1f)
        val minValue = dataMin - rangePadding
        val maxValue = dataMax + rangePadding
        val valueRange = maxValue - minValue

        points.clear()
        values.forEachIndexed { index, value ->
            val x = left + chartWidth * index / values.lastIndex.toFloat()
            val normalized = (value - minValue) / valueRange
            val y = bottom - chartHeight * normalized
            points += x to y
        }

        val linePath = buildSmoothPath(points)
        val fillPath = Path(linePath).apply {
            lineTo(points.last().first, bottom)
            lineTo(points.first().first, bottom)
            close()
        }

        fillPaint.shader = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            intArrayOf(
                0x4D2878F0,
                0x142878F0,
                0x002878F0
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)
        drawLabels(canvas, left, right, bottom)

        if (selectedIndex in points.indices) {
            drawSelection(canvas, selectedIndex, top, bottom, left, right)
        }
    }

    private fun drawGrid(
        canvas: Canvas,
        left: Float,
        right: Float,
        top: Float,
        bottom: Float
    ) {
        repeat(4) { index ->
            val y = top + (bottom - top) * index / 3f
            canvas.drawLine(left, y, right, y, gridPaint)
        }
    }

    private fun buildSmoothPath(source: List<Pair<Float, Float>>): Path {
        val path = Path()
        val first = source.first()
        path.moveTo(first.first, first.second)

        for (index in 1 until source.size) {
            val previous = source[index - 1]
            val current = source[index]
            val controlX = (previous.first + current.first) / 2f
            path.cubicTo(
                controlX,
                previous.second,
                controlX,
                current.second,
                current.first,
                current.second
            )
        }
        return path
    }

    private fun drawLabels(
        canvas: Canvas,
        left: Float,
        right: Float,
        bottom: Float
    ) {
        if (labels.isEmpty()) return

        labels.forEachIndexed { index, label ->
            val x = if (labels.size == values.size) {
                left + (right - left) * index / max(labels.lastIndex, 1).toFloat()
            } else {
                left + (right - left) * index / max(labels.lastIndex, 1).toFloat()
            }

            labelPaint.textAlign = when (index) {
                0 -> Paint.Align.LEFT
                labels.lastIndex -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }

            canvas.drawText(label, x, bottom + dp(20f), labelPaint)
        }
    }

    private fun drawSelection(
        canvas: Canvas,
        index: Int,
        top: Float,
        bottom: Float,
        left: Float,
        right: Float
    ) {
        val point = points[index]
        canvas.drawLine(point.first, top, point.first, bottom, selectedLinePaint)
        canvas.drawCircle(point.first, point.second, dp(6f), selectedOuterPaint)
        canvas.drawCircle(point.first, point.second, dp(3.2f), selectedInnerPaint)

        val valueText = formatProfit(values[index])
        val textWidth = tooltipTextPaint.measureText(valueText)
        val tooltipWidth = textWidth + dp(18f)
        val tooltipHeight = dp(28f)

        var tooltipLeft = point.first - tooltipWidth / 2f
        tooltipLeft = max(left, min(tooltipLeft, right - tooltipWidth))

        var tooltipTop = point.second - tooltipHeight - dp(12f)
        if (tooltipTop < 0f) {
            tooltipTop = point.second + dp(12f)
        }

        val rect = RectF(
            tooltipLeft,
            tooltipTop,
            tooltipLeft + tooltipWidth,
            tooltipTop + tooltipHeight
        )

        canvas.drawRoundRect(rect, dp(5f), dp(5f), tooltipPaint)

        val baseline = rect.centerY() -
            (tooltipTextPaint.ascent() + tooltipTextPaint.descent()) / 2f
        canvas.drawText(valueText, rect.centerX(), baseline, tooltipTextPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (points.isEmpty()) return super.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                selectedIndex = points.indices.minByOrNull { index ->
                    abs(points[index].first - event.x)
                } ?: -1
                invalidate()
                return true
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
        }

        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun formatProfit(value: Float): String {
        val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }

        return when {
            value > 0f -> "+¥${formatter.format(value)}"
            value < 0f -> "-¥${formatter.format(abs(value))}"
            else -> "¥0.00"
        }
    }

    private fun dp(value: Float): Float = value * density

    private fun sp(value: Float): Float = value * scaledDensity
}
