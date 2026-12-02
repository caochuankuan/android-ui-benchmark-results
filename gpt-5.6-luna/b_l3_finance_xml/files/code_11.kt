package com.example.assetdashboard

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.math.min

class ProfitChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var values = listOf(120f, 165f, 142f, 215f, 198f, 260f, 328f)
    private var labels = listOf("06/01", "06/02", "06/03", "06/04", "06/05", "06/06", "06/07")

    fun setPeriod(month: Boolean) {
        if (month) {
            values = listOf(80f, 120f, 112f, 155f, 130f, 188f, 172f, 225f, 240f, 268f, 251f, 328f)
            labels = listOf("05/08", "05/10", "05/12", "05/14", "05/16", "05/18", "05/20", "05/22", "05/24", "05/26", "05/28", "05/30")
        } else {
            values = listOf(120f, 165f, 142f, 215f, 198f, 260f, 328f)
            labels = listOf("06/01", "06/02", "06/03", "06/04", "06/05", "06/06", "06/07")
        }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val left = 28f
        val right = width - 20f
        val top = 24f
        val bottom = height - 32f
        val maxValue = max(values.maxOrNull() ?: 1f, 1f)
        val stepX = (right - left) / (values.size - 1)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        paint.color = Color.rgb(232, 238, 241)

        for (index in 0..3) {
            val y = top + (bottom - top) * index / 3f
            canvas.drawLine(left, y, right, y, paint)
        }

        val path = Path()
        values.forEachIndexed { index, value ->
            val x = left + stepX * index
            val y = bottom - (value / maxValue) * (bottom - top)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        val fillPath = Path(path)
        fillPath.lineTo(right, bottom)
        fillPath.lineTo(left, bottom)
        fillPath.close()

        val gradient = LinearGradient(
            0f,
            top,
            0f,
            bottom,
            Color.argb(90, 32, 183, 152),
            Color.argb(5, 32, 183, 152),
            Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.FILL
        paint.shader = gradient
        canvas.drawPath(fillPath, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = Color.rgb(24, 167, 127)
        canvas.drawPath(path, paint)

        paint.style = Paint.Style.FILL
        paint.textSize = 10f
        paint.color = Color.rgb(167, 178, 185)

        labels.forEachIndexed { index, label ->
            val x = left + stepX * index
            canvas.drawText(label, x - 15f, height - 10f, paint)
        }

        val lastX = left + stepX * (values.size - 1)
        val lastY = bottom - (values.last() / maxValue) * (bottom - top)
        paint.color = Color.WHITE
        canvas.drawCircle(lastX, lastY, 5f, paint)
        paint.color = Color.rgb(24, 167, 127)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        canvas.drawCircle(lastX, lastY, 5f, paint)
    }
}
