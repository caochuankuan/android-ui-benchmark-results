package com.example.tracking

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class MapTraceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 14f
        alpha = 150
        style = Paint.Style.STROKE
    }
    private val pathBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.colorMapPathBg)
        strokeWidth = 12f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val pathPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.colorPrimary)
        strokeWidth = 6f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 26f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val riderFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.colorPrimary)
        style = Paint.Style.FILL
    }
    private val riderBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val routePath = Path()
    private var pathMeasure: PathMeasure? = null
    private var progress = 0.55f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgPaint.shader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            ContextCompat.getColor(context, R.color.colorMapBgStart),
            ContextCompat.getColor(context, R.color.colorMapBgEnd),
            Shader.TileMode.CLAMP
        )

        val startX = w * 0.18f
        val startY = h * 0.78f
        val endX = w * 0.82f
        val endY = h * 0.28f

        routePath.reset()
        routePath.moveTo(startX, startY)
        routePath.cubicTo(w * 0.35f, h * 0.88f, w * 0.60f, h * 0.14f, endX, endY)
        pathMeasure = PathMeasure(routePath, false)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // 模拟街道网格
        canvas.save()
        canvas.rotate(-15f, w / 2f, h / 2f)
        for (i in -2..6) {
            val y = h * (i / 5f)
            canvas.drawLine(-120f, y, w + 120f, y, roadPaint)
        }
        for (i in -1..4) {
            val x = w * (i / 3f)
            canvas.drawLine(x, -120f, x, h + 120f, roadPaint)
        }
        canvas.restore()

        // 路径底 + 已走高亮
        canvas.drawPath(routePath, pathBgPaint)
        pathMeasure?.let { pm ->
            val walked = Path()
            if (pm.getSegment(0f, pm.length * progress, walked, true)) {
                canvas.drawPath(walked, pathPaint)
            }
        }

        val startX = w * 0.18f
        val startY = h * 0.78f
        val endX = w * 0.82f
        val endY = h * 0.28f

        drawMarker(canvas, startX, startY, "商", ContextCompat.getColor(context, R.color.colorTextPrimary))
        drawMarker(canvas, endX, endY, "我", ContextCompat.getColor(context, R.color.colorSuccess))

        // 骑手实时位置
        pathMeasure?.let { pm ->
            val pos = FloatArray(2)
            pm.getPosTan(pm.length * progress, pos, null)
            canvas.drawCircle(pos[0], pos[1], 17f, riderBorder)
            canvas.drawCircle(pos[0], pos[1], 12f, riderFill)
            canvas.drawCircle(pos[0] + 4f, pos[1] - 4f, 3f, riderBorder)
        }
    }

    private fun drawMarker(canvas: Canvas, x: Float, y: Float, label: String, color: Int) {
        markerPaint.color = color
        markerPaint.style = Paint.Style.FILL
        canvas.drawCircle(x, y, 18f, markerPaint)

        markerPaint.color = Color.WHITE
        markerPaint.style = Paint.Style.STROKE
        markerPaint.strokeWidth = 3f
        canvas.drawCircle(x, y, 18f, markerPaint)

        val fm = textPaint.fontMetrics
        canvas.drawText(label, x, y - (fm.ascent + fm.descent) / 2f, textPaint)

        markerPaint.color = color
        markerPaint.style = Paint.Style.FILL
        val tri = Path().apply {
            moveTo(x - 6f, y + 14f)
            lineTo(x + 6f, y + 14f)
            lineTo(x, y + 24f)
            close()
        }
        canvas.drawPath(tri, markerPaint)
    }

    fun setRiderProgress(p: Float) {
        progress = p.coerceIn(0f, 1f)
        invalidate()
    }
}
