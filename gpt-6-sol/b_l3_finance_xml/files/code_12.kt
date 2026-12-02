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
import android.view.View
import androidx.core.content.ContextCompat
import kotlin.math.min

class TrendChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var values: List<Float> = emptyList()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val lineColor = ContextCompat.getColor(context, R.color.positive)
    private val gridColor = ContextCompat.getColor(context, R.color.line)

    fun setValues(newValues: List<Float>) {
        values = newValues.toList()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.size < 2) return

        val left = dp(4f)
        val right = width - dp(4f)
        val top = dp(12f)
        val bottom = height - dp(15f)
        val chartHeight = bottom - top

        paint.shader = null
        paint.color = gridColor
        paint.strokeWidth = dp(1f)
        for (fraction in listOf(0f, 0.5f, 1f)) {
            val y = top + chartHeight * fraction
            canvas.drawLine(left, y, right, y, paint)
        }

        val minimum = minOf(0f, values.minOrNull() ?: 0f)
        val maximum = maxOf(0f, values.maxOrNull() ?: 0f)
        val range = (maximum - minimum).takeIf { it > 0f } ?: 1f
        val points = values.mapIndexed { index, value ->
            val x = left + (right - left) * index / (values.size - 1)
            val y = bottom - (value - minimum) / range * chartHeight
            x to y
        }

        val line = Path().apply {
            moveTo(points.first().first, points.first().second)
            for (index in 1 until points.size) {
                val previous = points[index - 1]
                val current = points[index]
                val middleX = (previous.first + current.first) / 2f
                cubicTo(
                    middleX, previous.second,
                    middleX, current.second,
                    current.first, current.second
                )
            }
        }

        val fill = Path(line).apply {
            lineTo(points.last().first, bottom)
            lineTo(points.first().first, bottom)
            close()
        }

        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f, top, 0f, bottom,
            intArrayOf(Color.argb(105, 46, 157, 132), Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fill, paint)

        paint.shader = null
        paint.color = lineColor
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2.5f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(line, paint)

        paint.style = Paint.Style.FILL
        val last = points.last()
        paint.color = Color.WHITE
        canvas.drawCircle(last.first, last.second, dp(5.5f), paint)
        paint.color = lineColor
        canvas.drawCircle(last.first, last.second, dp(3.5f), paint)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}

class DistributionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var portions = listOf(0.38f, 0.436f, 0.184f)
    private var centerText = "100%"
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val colors = listOf(
        R.color.cash, R.color.fixed_income, R.color.equity
    ).map { ContextCompat.getColor(context, it) }

    fun setDistribution(values: List<Float>, label: String) {
        require(values.size == 3)
        portions = values.toList()
        centerText = label
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        val stroke = dp(18f)
        val radius = (size - stroke) / 2f
        val cx = width / 2f
        val cy = height / 2f
        val bounds = RectF(cx - radius, cy - radius, cx + radius, cy + radius)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.BUTT
        var startAngle = -90f
        portions.forEachIndexed { index, portion ->
            val sweep = portion * 360f
            paint.color = colors[index]
            canvas.drawArc(bounds, startAngle + 1.5f, sweep - 3f, false, paint)
            startAngle += sweep
        }

        paint.style = Paint.Style.FILL
        paint.color = ContextCompat.getColor(context, R.color.secondary_text)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = dp(10f)
        canvas.drawText("资产配置", cx, cy - dp(3f), paint)

        paint.color = ContextCompat.getColor(context, R.color.ink)
        paint.textSize = dp(16f)
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        canvas.drawText(centerText, cx, cy + dp(18f), paint)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
