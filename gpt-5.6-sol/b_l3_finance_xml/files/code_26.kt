package com.example.assetdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.assetdashboard.R
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.min

class AssetDonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(18f)
        strokeCap = Paint.Cap.BUTT
    }

    private val centerLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_tertiary)
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
    }

    private val centerValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = sp(16f)
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD
        )
    }

    private val segmentColors = intArrayOf(
        ContextCompat.getColor(context, R.color.cash),
        ContextCompat.getColor(context, R.color.fixed_income),
        ContextCompat.getColor(context, R.color.equity)
    )

    private var segments = floatArrayOf(28f, 42f, 30f)
    private var totalAsset = 0.0

    fun setDistribution(
        cash: Float,
        fixedIncome: Float,
        equity: Float,
        totalAsset: Double
    ) {
        segments = floatArrayOf(cash, fixedIncome, equity)
        this.totalAsset = totalAsset
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = min(width, height).toFloat()
        val strokeInset = arcPaint.strokeWidth / 2f + dp(4f)
        val left = (width - size) / 2f + strokeInset
        val top = (height - size) / 2f + strokeInset
        val right = (width + size) / 2f - strokeInset
        val bottom = (height + size) / 2f - strokeInset
        val arcBounds = RectF(left, top, right, bottom)

        val gapAngle = 3f
        var startAngle = -90f

        segments.forEachIndexed { index, percentage ->
            val fullSweep = percentage / 100f * 360f
            val visibleSweep = (fullSweep - gapAngle).coerceAtLeast(0f)

            arcPaint.color = segmentColors[index]
            canvas.drawArc(
                arcBounds,
                startAngle + gapAngle / 2f,
                visibleSweep,
                false,
                arcPaint
            )

            startAngle += fullSweep
        }

        val centerX = width / 2f
        val centerY = height / 2f

        canvas.drawText(
            "总资产",
            centerX,
            centerY - dp(7f),
            centerLabelPaint
        )

        val valueBaseline = centerY + dp(17f) -
            (centerValuePaint.ascent() + centerValuePaint.descent()) / 2f

        canvas.drawText(
            compactCurrency(totalAsset),
            centerX,
            valueBaseline,
            centerValuePaint
        )
    }

    private fun compactCurrency(value: Double): String {
        return if (value >= 10_000.0) {
            String.format(Locale.CHINA, "¥%.2f万", value / 10_000.0)
        } else {
            val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
                maximumFractionDigits = 0
            }
            "¥${formatter.format(value)}"
        }
    }

    private fun dp(value: Float): Float = value * density

    private fun sp(value: Float): Float = value * scaledDensity
}
