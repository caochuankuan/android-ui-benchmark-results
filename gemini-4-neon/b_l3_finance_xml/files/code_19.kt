package com.example.wealthdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.wealthdashboard.R
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class ChartPoint(
    val dateLabel: String,
    val value: Float
)

class EarningsLineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var points: List<ChartPoint> = listOf(
        ChartPoint("11-25", 142f),
        ChartPoint("11-26", 215f),
        ChartPoint("11-27", 188f),
        ChartPoint("11-28", 296f),
        ChartPoint("11-29", 264f),
        ChartPoint("11-30", 352f),
        ChartPoint("12-01", 426.8f)
    )

    private var selectedIndex: Int = points.lastIndex
    private var isAmountHidden: Boolean = false
    private val pointCoords = mutableListOf<PointF>()

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density
    private fun sp(v: Float): Float = v * resources.displayMetrics.scaledDensity

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_grid)
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        pathEffect = DashPathEffect(floatArrayOf(dp(4f), dp(4f)), 0f)
    }

    private val axisTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_tertiary)
        textSize = sp(10.5f)
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_blue)
        style = Paint.Style.STROKE
        strokeWidth = dp(2.4f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val guideLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_blue)
        alpha = 90
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        pathEffect = DashPathEffect(floatArrayOf(dp(3f), dp(3f)), 0f)
    }

    private val dotOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.white)
        style = Paint.Style.FILL
    }

    private val dotInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_blue)
        style = Paint.Style.FILL
    }

    private val tooltipBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.chart_tooltip_bg)
        style = Paint.Style.FILL
    }

    private val tooltipTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.white)
        textSize = sp(11f)
        isFakeBoldText = true
    }

    private val linePath = Path()
    private val fillPath = Path()
    private val tooltipRect = RectF()

    fun setData(newPoints: List<ChartPoint>) {
        points = newPoints
        selectedIndex = if (newPoints.isNotEmpty()) newPoints.lastIndex else -1
        invalidate()
    }

    fun setAmountHidden(hidden: Boolean) {
        isAmountHidden = hidden
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.size < 2) return

        val leftPad = dp(42f)
        val rightPad = dp(14f)
        val topPad = dp(34f)
        val bottomPad = dp(24f)

        val chartLeft = leftPad
        val chartRight = width - rightPad
        val chartTop = topPad
        val chartBottom = height - bottomPad
        val chartWidth = chartRight - chartLeft
        val chartHeight = chartBottom - chartTop
        if (chartWidth <= 0f || chartHeight <= 0f) return

        val rawMin = points.minOf { it.value }
        val rawMax = points.maxOf { it.value }
        val paddingRange = max((rawMax - rawMin) * 0.18f, 20f)
        val minVal = rawMin - paddingRange
        val maxVal = rawMax + paddingRange
        val range = max(maxVal - minVal, 1f)

        // 1. 绘制 4 条水平虚线网格与 Y 轴刻度
        val gridRows = 3
        axisTextPaint.textAlign = Paint.Align.RIGHT
        for (i in 0..gridRows) {
            val fraction = i.toFloat() / gridRows
            val y = chartTop + chartHeight * fraction
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint)

            val tickValue = maxVal - range * fraction
            val tickLabel = if (isAmountHidden) "***" else String.format("%.0f", tickValue)
            canvas.drawText(tickLabel, chartLeft - dp(8f), y + dp(3.5f), axisTextPaint)
        }

        // 2. 计算数据点坐标
        pointCoords.clear()
        val stepX = chartWidth / (points.size - 1)
        points.forEachIndexed { index, pt ->
            val x = chartLeft + index * stepX
            val normalizedY = (pt.value - minVal) / range
            val y = chartBottom - normalizedY * chartHeight
            pointCoords.add(PointF(x, y))
        }

        // 3. 构建平滑三阶贝塞尔路径与渐变填充路径
        linePath.reset()
        fillPath.reset()
        linePath.moveTo(pointCoords[0].x, pointCoords[0].y)
        fillPath.moveTo(pointCoords[0].x, chartBottom)
        fillPath.lineTo(pointCoords[0].x, pointCoords[0].y)

        for (i in 0 until pointCoords.size - 1) {
            val p0 = pointCoords[i]
            val p1 = pointCoords[i + 1]
            val midX = (p0.x + p1.x) / 2f
            linePath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            fillPath.cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
        }

        fillPath.lineTo(pointCoords.last().x, chartBottom)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f,
            chartTop,
            0f,
            chartBottom,
            ContextCompat.getColor(context, R.color.chart_fill_start),
            ContextCompat.getColor(context, R.color.chart_fill_end),
            Shader.TileMode.CLAMP
        )

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)

        // 4. 绘制 X 轴日期标签（避免过密）
        axisTextPaint.textAlign = Paint.Align.CENTER
        val labelStep = if (points.size <= 7) 1 else max(1, points.size / 5)
        for (i in points.indices) {
            val shouldDraw = i == 0 || i == points.lastIndex || i % labelStep == 0
            if (shouldDraw) {
                val x = pointCoords[i].x
                val safeX = min(max(x, chartLeft + dp(14f)), chartRight - dp(14f))
                canvas.drawText(points[i].dateLabel, safeX, height - dp(5f), axisTextPaint)
            }
        }

        // 5. 绘制选中节点竖向指示线、圆环和顶部气泡
        if (selectedIndex in pointCoords.indices) {
            val selectedCoord = pointCoords[selectedIndex]
            val selectedPoint = points[selectedIndex]

            canvas.drawLine(
                selectedCoord.x,
                chartTop,
                selectedCoord.x,
                chartBottom,
                guideLinePaint
            )

            canvas.drawCircle(selectedCoord.x, selectedCoord.y, dp(6f), dotOuterPaint)
            canvas.drawCircle(selectedCoord.x, selectedCoord.y, dp(4f), dotInnerPaint)

            val valueText = if (isAmountHidden) {
                "****"
            } else {
                val sign = if (selectedPoint.value >= 0) "+" else ""
                String.format("%s%.2f", sign, selectedPoint.value)
            }
            val tipText = "${selectedPoint.dateLabel}  $valueText"
            val textWidth = tooltipTextPaint.measureText(tipText)
            val boxW = textWidth + dp(18f)
            val boxH = dp(24f)

            val desiredLeft = selectedCoord.x - boxW / 2f
            val clampedLeft = min(max(desiredLeft, chartLeft), chartRight - boxW)
            val boxTop = dp(2f)

            tooltipRect.set(clampedLeft, boxTop, clampedLeft + boxW, boxTop + boxH)
            canvas.drawRoundRect(tooltipRect, dp(6f), dp(6f), tooltipBgPaint)

            val textBaseline = tooltipRect.centerY() -
                (tooltipTextPaint.descent() + tooltipTextPaint.ascent()) / 2f
            canvas.drawText(tipText, tooltipRect.left + dp(9f), textBaseline, tooltipTextPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (pointCoords.isEmpty()) return super.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateSelectedPoint(event.x)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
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

    private fun updateSelectedPoint(touchX: Float) {
        var nearestIndex = 0
        var minDistance = Float.MAX_VALUE
        pointCoords.forEachIndexed { index, pointF ->
            val distance = abs(pointF.x - touchX)
            if (distance < minDistance) {
                minDistance = distance
                nearestIndex = index
            }
        }
        if (nearestIndex != selectedIndex) {
            selectedIndex = nearestIndex
            invalidate()
        }
    }
}
