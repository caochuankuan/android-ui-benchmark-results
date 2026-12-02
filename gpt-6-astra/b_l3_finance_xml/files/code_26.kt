package com.example.wealth.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import com.example.wealth.R
import java.util.Locale
import kotlin.math.min

class AllocationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arcBounds = RectF()

    private val names = listOf("现金", "固收", "权益")
    private val colors = listOf(
        context.getColor(R.color.cash),
        context.getColor(R.color.fixed_income),
        context.getColor(R.color.equity)
    )

    private var amounts = listOf(0.0, 0.0, 0.0)

    init {
        if (isInEditMode) {
            setAmounts(56580.68, 120000.0, 110000.0)
        }
    }

    fun setAmounts(cash: Double, fixedIncome: Double, equity: Double) {
        val newValues = listOf(cash, fixedIncome, equity)
        require(newValues.all { it.isFinite() && it >= 0.0 })

        amounts = newValues
        val total = amounts.sum()

        contentDescription = if (total == 0.0) {
            "暂无资产"
        } else {
            names.indices.joinToString("，") { index ->
                "${names[index]}占比${percentage(amounts[index], total)}"
            }
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val total = amounts.sum()
        val centerX = width * 0.235f
        val centerY = height / 2f
        val radius = min(width * 0.19f, height * 0.36f)
        val strokeWidth = dp(15f)
        val arcRadius = radius - strokeWidth / 2f

        if (arcRadius <= 0f) return

        arcBounds.set(
            centerX - arcRadius,
            centerY - arcRadius,
            centerX + arcRadius,
            centerY + arcRadius
        )

        paint.reset()
        paint.isAntiAlias = true
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidth
        paint.strokeCap = Paint.Cap.BUTT
        paint.color = context.getColor(R.color.divider)
        canvas.drawOval(arcBounds, paint)

        if (total > 0.0) {
            var startAngle = -90f
            amounts.forEachIndexed { index, amount ->
                val sweep = (amount / total * 360.0).toFloat()
                if (sweep > 0f) {
                    val gap = min(4f, sweep * 0.18f)
                    paint.color = colors[index]
                    canvas.drawArc(
                        arcBounds,
                        startAngle + gap / 2f,
                        sweep - gap,
                        false,
                        paint
                    )
                }
                startAngle += sweep
            }
        }

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        paint.textSize = 23f * scaledDensity
        paint.color = context.getColor(R.color.ink)
        val count = amounts.count { it > 0.0 }
        canvas.drawText(count.toString(), centerX, centerY + dp(1f), paint)

        paint.typeface = Typeface.DEFAULT
        paint.textSize = 10f * scaledDensity
        paint.color = context.getColor(R.color.text_secondary)
        canvas.drawText("资产类别", centerX, centerY + dp(22f), paint)

        val legendLeft = width * 0.51f
        val legendRight = width - dp(2f)
        val rowHeight = dp(43f)
        val startY = centerY - rowHeight

        names.forEachIndexed { index, name ->
            val rowY = startY + index * rowHeight

            paint.color = colors[index]
            canvas.drawCircle(legendLeft + dp(4f), rowY, dp(4f), paint)

            paint.textSize = 12f * scaledDensity
            paint.color = context.getColor(R.color.text_secondary)
            paint.textAlign = Paint.Align.LEFT
            val baseline = rowY - (paint.ascent() + paint.descent()) / 2f
            canvas.drawText(name, legendLeft + dp(16f), baseline, paint)

            paint.textAlign = Paint.Align.RIGHT
            paint.color = context.getColor(R.color.ink)
            paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            canvas.drawText(
                percentage(amounts[index], total),
                legendRight,
                baseline,
                paint
            )
            paint.typeface = Typeface.DEFAULT
        }
    }

    private fun percentage(amount: Double, total: Double): String {
        val value = if (total > 0.0) amount / total * 100.0 else 0.0
        return String.format(Locale.US, "%.1f%%", value)
    }

    private fun dp(value: Float): Float = value * density
}
