package com.example.ordertracking

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator

/**
 * 4 段式订单进度条：已下单 -> 商家备餐 -> 配送中 -> 已送达。
 * 支持浮点进度以便做平滑推进动画。
 */
class StepProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density
    private fun sp(value: Float): Float = value * resources.displayMetrics.scaledDensity

    private val labels = arrayOf("已下单", "商家备餐", "配送中", "已送达")

    private val activeColor = Color.parseColor("#FF6B35")
    private val trackColor = Color.parseColor("#E7EAF1")
    private val ringColor = Color.parseColor("#D7DCE5")
    private val textActive = Color.parseColor("#14161F")
    private val textInactive = Color.parseColor("#9CA3AF")

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
        strokeCap = Paint.Cap.ROUND
        color = trackColor
    }
    private val activeLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
        strokeCap = Paint.Cap.ROUND
        color = activeColor
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.6f)
    }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.WHITE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
    }
    private val checkPath = Path()

    private var animatedStep = 0f
    private var animator: ValueAnimator? = null

    fun setCurrentStep(step: Int, animate: Boolean = true) {
        val target = step.coerceIn(0, labels.size - 1).toFloat()
        animator?.cancel()
        if (!animate) {
            animatedStep = target
            invalidate()
            return
        }
        animator = ValueAnimator.ofFloat(animatedStep, target).apply {
            duration = 480L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animatedStep = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val desiredWidth = MeasureSpec.getSize(widthMeasureSpec)
        val desiredHeight = dp(62f).toInt()
        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        if (w <= 0f) return

        val segment = w / labels.size
        val centerY = dp(13f)
        val radius = dp(7f)
        val gap = dp(4f)

        for (i in 0 until labels.size - 1) {
            val x1 = segment * i + segment / 2f + radius + gap
            val x2 = segment * (i + 1) + segment / 2f - radius - gap
            canvas.drawLine(x1, centerY, x2, centerY, trackPaint)
            val t = (animatedStep - i).coerceIn(0f, 1f)
            if (t > 0f) {
                canvas.drawLine(x1, centerY, x1 + (x2 - x1) * t, centerY, activeLinePaint)
            }
        }

        for (i in labels.indices) {
            val cx = segment * i + segment / 2f
            val done = animatedStep >= i + 1 - 0.001f
            val current = !done && animatedStep >= i - 0.001f

            when {
                done -> {
                    dotPaint.color = activeColor
                    canvas.drawCircle(cx, centerY, radius, dotPaint)

                    checkPath.reset()
                    checkPath.moveTo(cx - radius * 0.42f, centerY + radius * 0.02f)
                    checkPath.lineTo(cx - radius * 0.08f, centerY + radius * 0.38f)
                    checkPath.lineTo(cx + radius * 0.46f, centerY - radius * 0.34f)
                    canvas.drawPath(checkPath, checkPaint)
                }

                current -> {
                    haloPaint.color = Color.parseColor("#33FF6B35")
                    canvas.drawCircle(cx, centerY, radius + dp(4.5f), haloPaint)

                    dotPaint.color = activeColor
                    canvas.drawCircle(cx, centerY, radius, dotPaint)

                    dotPaint.color = Color.WHITE
                    canvas.drawCircle(cx, centerY, radius * 0.38f, dotPaint)
                }

                else -> {
                    dotPaint.color = Color.WHITE
                    canvas.drawCircle(cx, centerY, radius, dotPaint)

                    ringPaint.color = ringColor
                    canvas.drawCircle(cx, centerY, radius, ringPaint)
                }
            }

            textPaint.color = if (done || current) textActive else textInactive
            val textY = centerY + radius + dp(18f)
            canvas.drawText(labels[i], cx, textY, textPaint)
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
