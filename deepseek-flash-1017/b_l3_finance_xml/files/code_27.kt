package com.example.wealthdash.widget

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/**
 * 资产分布环形图。
 * 支持：分段间隙、圆角描边、从 12 点钟方向顺时针扫入的入场动画。
 */
class DonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Slice(val value: Float, val color: Int)

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(16f)
        strokeCap = Paint.Cap.BUTT
    }

    private val rectF = RectF()
    private var slices: List<Slice> = emptyList()
    private var progress = 1f
    private var animator: ValueAnimator? = null

    fun setData(newSlices: List<Slice>, animate: Boolean = true) {
        slices = newSlices
        animator?.cancel()
        if (animate && newSlices.isNotEmpty()) {
            progress = 0f
            invalidate()
            animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 760L
                interpolator = DecelerateInterpolator()
                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            progress = 1f
            invalidate()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (slices.isEmpty()) return

        val total = slices.sumOf { it.value.toDouble() }.toFloat()
        if (total <= 0f) return

        val size = minOf(width, height).toFloat()
        val stroke = ringPaint.strokeWidth
        val radius = size / 2f - stroke / 2f
        if (radius <= 0f) return

        val centerX = width / 2f
        val centerY = height / 2f
        rectF.set(centerX - radius, centerY - radius, centerX + radius, centerY + radius)

        val gapAngle = 6f
        var startAngle = -90f
        var remaining = 360f * progress

        for (slice in slices) {
            if (remaining <= 0f) break
            val angle = 360f * slice.value / total
            val drawAngle = minOf(angle, remaining)
            if (drawAngle > gapAngle) {
                ringPaint.color = slice.color
                canvas.drawArc(rectF, startAngle + gapAngle / 2f, drawAngle - gapAngle, false, ringPaint)
            }
            startAngle += angle
            remaining -= angle
        }
    }
}
