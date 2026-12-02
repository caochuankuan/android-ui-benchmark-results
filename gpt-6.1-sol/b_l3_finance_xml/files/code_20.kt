package com.example.wealthdashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import java.util.Locale
import kotlin.math.min

class AssetDonutView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arcBounds = RectF()

    private val colors = intArrayOf(
        context.getColor(R.color.cash),
        context.getColor(R.color.fixed_income),
        context.getColor(R.color.equity)
    )

    private var values = doubleArrayOf(0.0, 0.0, 0.0)

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        if (isInEditMode) {
            values = doubleArrayOf(20.0, 55.0, 25.0)
        }

        updateDescription()
    }

    fun setValues(cash: Double, fixedIncome: Double, equity: Double) {
        values = doubleArrayOf(
            cash.coerceAtLeast(0.0),
            fixedIncome.coerceAtLeast(0.0),
            equity.coerceAtLeast(0.0)
        )
        updateDescription()
        invalidate()
    }

    private fun updateDescription() {
        val total = values.sum()

        contentDescription = if (total <= 0.0) {
            "资产分布，暂无资产"
        } else {
            String.format(
                Locale.CHINA,
                "资产分布，现金百分之%.1f，固收百分之%.1f，权益百分之%.1f",
                values[0] / total * 100.0,
                values[1] / total * 100.0,
                values[2] / total * 100.0
            )
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val contentWidth = width - paddingLeft - paddingRight
        val contentHeight = height - paddingTop - paddingBottom
        val size = min(contentWidth, contentHeight).toFloat()

        if (size <= 0f) return

        val centerX = paddingLeft + contentWidth / 2f
        val centerY = paddingTop + contentHeight / 2f
        val strokeWidth = dp(16f).coerceAtMost(size / 5f)
        val radius = size / 2f - strokeWidth / 2f - dp(5f)

        if (radius <= 0f) return

        arcBounds.set(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidth
        paint.strokeCap = Paint.Cap.BUTT
        paint.color = context.getColor(R.color.tab_track)
        canvas.drawOval(arcBounds, paint)

        val total = values.sum()

        if (total > 0.0) {
            var startAngle = -90f
            val nonZeroCount = values.count { it > 0.0 }

            values.forEachIndexed { index, value ->
                if (value > 0.0) {
                    val sweep = (value / total * 360.0).toFloat()
                    val gap = if (nonZeroCount > 1) {
                        min(3.5f, sweep * 0.18f)
                    } else {
                        0f
                    }

                    paint.color = colors[index]

                    canvas.drawArc(
                        arcBounds,
                        startAngle + gap / 2f,
                        sweep - gap,
                        false,
                        paint
                    )

                    startAngle += sweep
                }
            }
        }

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = context.getColor(R.color.text_primary)
        paint.textSize = sp(23f)
        paint.isFakeBoldText = true

        canvas.drawText(
            if (total > 0.0) "100%" else "0%",
            centerX,
            centerY + dp(2f),
            paint
        )

        paint.isFakeBoldText = false
        paint.textSize = sp(10f)
        paint.color = context.getColor(R.color.text_secondary)

        canvas.drawText(
            "资产配置",
            centerX,
            centerY + dp(23f),
            paint
        )
    }

    private fun dp(value: Float): Float =
        value * resources.displayMetrics.density

    private fun sp(value: Float): Float =
        value * resources.displayMetrics.scaledDensity
}
