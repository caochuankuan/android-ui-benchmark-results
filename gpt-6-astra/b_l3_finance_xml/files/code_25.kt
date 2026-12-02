package com.example.wealth.view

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
import com.example.wealth.R
import java.text.DecimalFormat
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class ProfitChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePath = Path()
    private val fillPath = Path()
    private val numberFormat = DecimalFormat("#,##0.##")

    private var values = emptyList<Double>()
    private var labels = emptyList<String>()
    private var amountsVisible = true

    init {
        if (isInEditMode) {
            setData(
                listOf(68.0, 153.0, 122.0, 237.0, 378.0, 474.0, 603.0),
                listOf("06/12", "06/13", "06/14", "06/15", "06/16", "06/17", "06/18"),
                true
            )
        }
    }

    fun setData(
        cumulativeValues: List<Double>,
        dateLabels: List<String>,
        showAmounts: Boolean
    ) {
        require(cumulativeValues.size == dateLabels.size)
        require(cumulativeValues.all { it.isFinite() })

        values = cumulativeValues.toList()
        labels = dateLabels.toList()
        amountsVisible = showAmounts

        contentDescription = if (values.isEmpty()) {
            "暂无收益数据"
        } else if (showAmounts) {
            "${labels.first()}至${labels.last()}累计收益走势，" +
                "期末累计收益${numberFormat.format(values.last())}元"
        } else {
            "累计收益走势图，金额已隐藏"
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (values.isEmpty()) {
            paint.reset()
            paint.isAntiAlias = true
            paint.color = context.getColor(R.color.text_secondary)
            paint.textSize = 12f * scaledDensity
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("暂无收益数据", width / 2f, height / 2f, paint)
            return
        }

        paint.reset()
        paint.isAntiAlias = true
        paint.textSize = 10f * scaledDensity

        val minimum = min(0.0, values.minOrNull() ?: 0.0)
        val maximum = max(0.0, values.maxOrNull() ?: 0.0)
        val rawRange = maximum - minimum
        val extra = if (rawRange < 0.01) 1.0 else rawRange * 0.14
        val lower = minimum - extra
        val upper = maximum + extra

        val tickValues = (0..3).map { upper - (upper - lower) * it / 3.0 }
        val tickLabels = tickValues.map {
            if (amountsVisible) numberFormat.format(it) else "****"
        }

        val left = tickLabels.maxOf { paint.measureText(it) } + dp(9f)
        val right = width - dp(9f)
        val top = dp(12f)
        val bottom = height - dp(32f)

        if (right <= left || bottom <= top) return

        fun x(index: Int): Float {
            return if (values.size == 1) {
                (left + right) / 2f
            } else {
                left + (right - left) * index / (values.size - 1)
            }
        }

        fun y(value: Double): Float {
            return bottom - ((value - lower) / (upper - lower)).toFloat() *
                (bottom - top)
        }

        tickValues.forEachIndexed { index, tick ->
            val gridY = y(tick)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = dp(1f)
            paint.color = context.getColor(R.color.divider)
            paint.pathEffect = DashPathEffect(floatArrayOf(dp(3f), dp(4f)), 0f)
            canvas.drawLine(left, gridY, right, gridY, paint)

            paint.pathEffect = null
            paint.style = Paint.Style.FILL
            paint.color = context.getColor(R.color.text_tertiary)
            paint.textAlign = Paint.Align.RIGHT

            val baseline = gridY - (paint.ascent() + paint.descent()) / 2f
            canvas.drawText(tickLabels[index], left - dp(8f), baseline, paint)
        }

        val zeroY = y(0.0)
        linePath.reset()

        values.forEachIndexed { index, value ->
            if (index == 0) {
                linePath.moveTo(x(index), y(value))
            } else {
                linePath.lineTo(x(index), y(value))
            }
        }

        fillPath.set(linePath)
        fillPath.lineTo(x(values.lastIndex), zeroY)
        fillPath.lineTo(x(0), zeroY)
        fillPath.close()

        val lineColor = context.getColor(R.color.chart_line)
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            intArrayOf(withAlpha(lineColor, 68), withAlpha(lineColor, 4)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(fillPath, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(2.5f)
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.color = lineColor
        canvas.drawPath(linePath, paint)

        val lastX = x(values.lastIndex)
        val lastY = y(values.last())
        paint.style = Paint.Style.FILL
        paint.color = context.getColor(R.color.surface)
        canvas.drawCircle(lastX, lastY, dp(5f), paint)
        paint.color = lineColor
        canvas.drawCircle(lastX, lastY, dp(3f), paint)

        paint.color = context.getColor(R.color.text_tertiary)
        paint.textSize = 10f * scaledDensity
        val dateBaseline = height - dp(7f)

        val dateIndices = listOf(0, values.lastIndex / 2, values.lastIndex).distinct()
        dateIndices.forEach { index ->
            paint.textAlign = when {
                values.size == 1 -> Paint.Align.CENTER
                index == 0 -> Paint.Align.LEFT
                index == values.lastIndex -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }
            canvas.drawText(labels[index], x(index), dateBaseline, paint)
        }
    }

    private fun dp(value: Float): Float = value * density

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
    }
}
