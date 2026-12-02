文件：OrderProgressView.kt
package com.example.foodtracker

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

class OrderProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val nodePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val checkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private val labels = arrayOf("已下单", "商家备餐", "配送中", "已送达")
    private var currentStep = 2

    fun setCurrentStep(step: Int) {
        currentStep = step.coerceIn(0, 3)
        invalidate()
    }

    private fun dp(value: Float): Float {
        return value * density
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) {
            return
        }

        val startX = dp(18f)
        val endX = w - dp(18f)
        val gap = (endX - startX) / 3f
        val y = dp(23f)

        linePaint.strokeWidth = dp(2.5f)
        linePaint.color = Color.parseColor("#ECE8E3")
        canvas.drawLine(startX, y, endX, y, linePaint)

        linePaint.color = Color.parseColor("#FF6B35")
        canvas.drawLine(startX, y, startX + gap * currentStep, y, linePaint)

        for (index in 0..3) {
            val cx = startX + gap * index
            val isCompleted = index < currentStep
            val isCurrent = index == currentStep

            if (isCompleted) {
                nodePaint.style = Paint.Style.FILL
                nodePaint.color = Color.parseColor("#FF6B35")
                canvas.drawCircle(cx, y, dp(8f), nodePaint)
                drawCheck(canvas, cx, y)
            } else if (isCurrent) {
                nodePaint.style = Paint.Style.FILL
                nodePaint.color = Color.parseColor("#FF6B35")
                canvas.drawCircle(cx, y, dp(8.5f), nodePaint)

                if (currentStep == 3) {
                    drawCheck(canvas, cx, y)
                } else {
                    nodePaint.color = Color.WHITE
                    canvas.drawCircle(cx, y, dp(3f), nodePaint)
                }
            } else {
                nodePaint.style = Paint.Style.FILL
                nodePaint.color = Color.WHITE
                canvas.drawCircle(cx, y, dp(8.5f), nodePaint)

                nodePaint.style = Paint.Style.STROKE
                nodePaint.strokeWidth = dp(2f)
                nodePaint.color = Color.parseColor("#D8D2CB")
                canvas.drawCircle(cx, y, dp(8.5f), nodePaint)
            }

            textPaint.color = if (index <= currentStep) {
                Color.parseColor("#E95520")
            } else {
                Color.parseColor("#9CA3AF")
            }
            textPaint.textSize = dp(11f)
            textPaint.typeface = if (index == currentStep) {
                Typeface.create("sans-serif-medium", Typeface.NORMAL)
            } else {
                Typeface.create("sans-serif", Typeface.NORMAL)
            }
            canvas.drawText(labels[index], cx, y + dp(28f), textPaint)
        }
    }

    private fun drawCheck(canvas: Canvas, cx: Float, cy: Float) {
        checkPaint.strokeWidth = dp(2f)
        checkPaint.color = Color.WHITE

        val checkPath = Path().apply {
            moveTo(cx - dp(3.5f), cy)
            lineTo(cx - dp(0.5f), cy + dp(3f))
            lineTo(cx + dp(4.5f), cy - dp(3f))
        }

        canvas.drawPath(checkPath, checkPaint)
    }
}
