package com.example.dashboard.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.dashboard.R
import kotlin.math.max
import kotlin.math.min

class TrendChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 24f
        color = ContextCompat.getColor(context, R.color.text_tertiary)
    }
    private val linePath = Path()
    private val fillPath = Path()

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var lastX = 0f
    private var lastY = 0f
    private var shader: Shader? = null

    fun setData(values: List<Float>, labels: List<String>) {
        this.values = values
        this.labels = labels
        shader = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.size < 2) return
        val w = width.toFloat()
        val h = height.toFloat()
        val bottomPad = 48f
        val topPad = 24f
        val chartH = h - bottomPad - topPad
        val maxV = max(values.max(), 0.0001f)
        val minV = min(values.min(), 0f)
        val range = max(maxV - minV, 0.0001f)
        val step = w / (values.size - 1)

        linePath.reset()
        fillPath.reset()
        values.forEachIndexed { i, v ->
            val x = i * step
            val y = topPad + chartH * (1 - (v - minV) / range)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h - bottomPad)
                fillPath.lineTo(x, y)
            } else {
                val prevX = (i - 1) * step
                val prevY = topPad + chartH * (1 - (values[i - 1] - minV) / range)
                val cx = (prevX + x) / 2
                linePath.cubicTo(cx, prevY, cx, y, x, y)
                fillPath.cubicTo(cx, prevY, cx, y, x, y)
            }
            lastX = x
            lastY = y
        }
        fillPath.lineTo(lastX, h - bottomPad)
        fillPath.close()

        if (shader == null) {
            shader = LinearGradient(
                0f, topPad, 0f, h - bottomPad,
                ContextCompat.getColor(context, R.color.brand_primary),
                ContextCompat.getColor(context, android.R.color.transparent),
                Shader.TileMode.CLAMP
            )
            fillPaint.shader = shader
            linePaint.color = ContextCompat.getColor(context, R.color.brand_primary)
        }

        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)

        haloPaint.color = ContextCompat.getColor(context, R.color.brand_light)
        canvas.drawCircle(lastX, lastY, 18f, haloPaint)
        dotPaint.color = ContextCompat.getColor(context, R.color.brand_primary)
        canvas.drawCircle(lastX, lastY, 8f, dotPaint)

        // 简单的 x 轴标签：首、中、尾
        if (labels.isNotEmpty()) {
            val n = labels.size
            listOf(0, (n - 1) / 2, n - 1).forEach { idx ->
                val x = idx * step
                val lw = labelPaint.measureText(labels[idx])
                var lx = x - lw / 2
                lx = lx.coerceIn(0f, w - lw)
                canvas.drawText(labels[idx], lx, h - 12f, labelPaint)
            }
        }
    }
}