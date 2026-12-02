package com.example.deliverytrack

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val density get() = resources.displayMetrics.density
    private fun Float.dp() = this * density

    private val bgPaint = Paint().apply {
        shader = LinearGradient(0f, 0f, 0f, 600f.dp(),
            Color.parseColor("#EAF0F6"), Color.parseColor("#E3EAF2"), Shader.TileMode.CLAMP)
    }
    private val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#DCEBD8") }
    private val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D2E6F2") }
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E9EFF5") }
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; strokeWidth = 14f.dp()
    }
    private val roadMinorPaint = Paint(roadPaint).apply { strokeWidth = 6f.dp() }
    private val roadDashPaint = Paint(roadPaint).apply { strokeWidth = 1.5f.dp(); color = Color.parseColor("#D5DCE4") }

    private val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B35")
        style = Paint.Style.STROKE
        strokeWidth = 5f.dp()
        strokeCap = Paint.Cap.ROUND
    }
    private val routeGlowPaint = Paint(routePaint).apply {
        strokeWidth = 12f.dp(); alpha = 40
    }
    private val pinShopPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5A623") }
    private val pinHomePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#27AE60") }
    private val pinCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val riderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2F80ED") }
    private val riderRingPaint = Paint(riderPaint).apply {
        style = Paint.Style.STROKE; strokeWidth = 3f.dp(); alpha = 90
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1F2937"); textSize = 11f.dp(); isFakeBoldText = true
    }
    private val labelBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

    private val routePath = Path()
    private val pathMeasure = PathMeasure()
    private val pos = FloatArray(2)
    private val blockRect = RectF()

    private var progress = 0.55f
    private var ringPhase = 0f

    init {
        val anim = ValueAnimator.ofFloat(0.5f, 0.62f).apply {
            duration = 6000
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener {
                progress = it.animatedValue as Float
                invalidate()
            }
        }
        val ringAnim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1500
            repeatMode = ValueAnimator.RESTART
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { ringPhase = it.animatedValue as Float; invalidate() }
        }
        anim.start(); ringAnim.start()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        canvas.drawRect(0f, 0f, w, h, bgPaint)

        // 城市街区
        blockPaint.color = Color.parseColor("#E9EFF5")
        val cell = 70f.dp()
        var y = 10f.dp()
        var row = 0
        while (y < h) {
            var x = 10f.dp() + (if (row % 2 == 1) cell / 2 else 0f)
            while (x < w) {
                blockRect.set(x, y, x + cell - 8f.dp(), y + cell - 8f.dp())
                canvas.drawRoundRect(blockRect, 6f.dp(), 6f.dp(), blockPaint)
                x += cell
            }
            y += cell
            row++
        }
        // 公园与水域
        canvas.drawRoundRect(RectF(w * 0.05f, h * 0.55f, w * 0.30f, h * 0.85f), 10f.dp(), 10f.dp(), parkPaint)
        canvas.drawRoundRect(RectF(w * 0.72f, h * 0.08f, w * 1.05f, h * 0.30f), 10f.dp(), 10f.dp(), waterPaint)

        // 主干道
        canvas.drawLine(0f, h * 0.38f, w, h * 0.38f, roadPaint)
        canvas.drawLine(w * 0.62f, 0f, w * 0.62f, h, roadPaint)
        // 次干道
        canvas.drawLine(0f, h * 0.72f, w, h * 0.72f, roadMinorPaint)
        canvas.drawLine(w * 0.25f, 0f, w * 0.25f, h, roadMinorPaint)
        // 中心虚线
        canvas.drawLine(0f, h * 0.38f, w, h * 0.38f, roadDashPaint)

        // 起点（商家）与终点（家）
        val start = floatArrayOf(w * 0.16f, h * 0.24f)
        val end = floatArrayOf(w * 0.84f, h * 0.66f)

        // 弧形配送路径
        routePath.reset()
        routePath.moveTo(start[0], start[1])
        routePath.cubicTo(
            w * 0.40f, h * 0.10f,
            w * 0.85f, h * 0.28f,
            end[0], end[1]
        )
        canvas.drawPath(routePath, routeGlowPaint)
        canvas.drawPath(routePath, routePaint)

        // 起终点标记
        drawPin(canvas, start, pinShopPaint, "商家·汉堡先生", above = true)
        drawPin(canvas, end, pinHomePaint, "我家", above = true)

        // 骑手当前位置
        pathMeasure.setPath(routePath, false)
        pathMeasure.getPosTan(pathMeasure.length * progress, pos, null)
        val ripple = (8f + 10f * ringPhase).dp()
        riderRingPaint.alpha = (90 * (1 - ringPhase)).toInt()
        canvas.drawCircle(pos[0], pos[1], ripple, riderRingPaint)
        canvas.drawCircle(pos[0], pos[1], 9f.dp(), riderPaint)
        canvas.drawCircle(pos[0], pos[1], 4f.dp(), pinCorePaint)
    }

    private fun drawPin(canvas: Canvas, p: FloatArray, paint: Paint, label: String, above: Boolean) {
        canvas.drawCircle(p[0], p[1], 8f.dp(), paint)
        canvas.drawCircle(p[0], p[1], 3.5f.dp(), pinCorePaint)
        val tw = textPaint.measureText(label)
        val pad = 6f.dp()
        val top = if (above) p[1] - 30f.dp() else p[1] + 12f.dp()
        val rect = RectF(p[0] - tw / 2 - pad, top, p[0] + tw / 2 + pad, top + 20f.dp())
        canvas.drawRoundRect(rect, 8f.dp(), 8f.dp(), labelBgPaint)
        canvas.drawText(label, p[0], top + 14f.dp(), textPaint.apply { textAlign = Paint.Align.CENTER })
    }
}
