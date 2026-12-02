package com.example.ordertracking

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator

/**
 * 模拟实时配送地图：渐变底图 + 街道/街区 + 贝塞尔配送弧线 + 骑手当前位置。
 */
class TrackingMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val routeBasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routeActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    private val routePath = Path()
    private val walkedPath = Path()
    private val routeMeasure = PathMeasure()
    private val riderPosition = FloatArray(2)
    private val riderTangent = FloatArray(2)
    private val blockRect = RectF()

    private var bgShader: Shader? = null
    private var riderProgress = 0.42f
    private var pulse = 0f

    private val pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1600L
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.RESTART
        interpolator = LinearInterpolator()
        addUpdateListener {
            pulse = it.animatedValue as Float
            invalidate()
        }
    }

    private val progressAnimator = ValueAnimator.ofFloat(0.40f, 0.62f).apply {
        duration = 7000L
        repeatCount = ValueAnimator.INFINITE
        repeatMode = ValueAnimator.REVERSE
        interpolator = AccelerateDecelerateInterpolator()
        addUpdateListener {
            riderProgress = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        routeBasePaint.color = Color.parseColor("#B7C7D8")
        routeBasePaint.strokeWidth = dp(5f)
        routeBasePaint.pathEffect = DashPathEffect(floatArrayOf(dp(10f), dp(9f)), 0f)

        routeActivePaint.color = Color.parseColor("#FF6B35")
        routeActivePaint.strokeWidth = dp(5.5f)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgShader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            Color.parseColor("#E9F1FA"),
            Color.parseColor("#DCE8F5"),
            Shader.TileMode.CLAMP
        )
        buildRoute()
    }

    private fun buildRoute() {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        routePath.reset()
        routePath.moveTo(w * 0.20f, h * 0.78f)
        routePath.cubicTo(
            w * 0.34f, h * 0.80f,
            w * 0.56f, h * 0.20f,
            w * 0.82f, h * 0.25f
        )
        routeMeasure.setPath(routePath, false)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        drawBackground(canvas, w, h)
        drawBlocks(canvas, w, h)
        drawRoads(canvas, w, h)
        drawRoute(canvas)
        drawEndMarker(canvas, w, h)
        drawStartMarker(canvas, w, h)
        drawRider(canvas)
    }

    private fun drawBackground(canvas: Canvas, w: Float, h: Float) {
        blockPaint.shader = bgShader
        canvas.drawRect(0f, 0f, w, h, blockPaint)
        blockPaint.shader = null
    }

    private fun drawBlocks(canvas: Canvas, w: Float, h: Float) {
        val radius = dp(12f)

        blockPaint.color = Color.parseColor("#D5E3F0")
        blockRect.set(w * 0.03f, h * 0.05f, w * 0.21f, h * 0.29f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockRect.set(w * 0.27f, h * 0.04f, w * 0.44f, h * 0.22f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockRect.set(w * 0.52f, h * 0.58f, w * 0.73f, h * 0.88f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockRect.set(w * 0.05f, h * 0.44f, w * 0.20f, h * 0.62f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockPaint.color = Color.parseColor("#CFE7D4")
        blockRect.set(w * 0.78f, h * 0.55f, w * 0.98f, h * 0.80f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)

        blockPaint.color = Color.parseColor("#CBE1F5")
        blockRect.set(w * 0.30f, h * 0.86f, w * 0.48f, h * 0.99f)
        canvas.drawRoundRect(blockRect, radius, radius, blockPaint)
    }

    private fun drawRoads(canvas: Canvas, w: Float, h: Float) {
        roadPaint.strokeWidth = dp(14f)
        roadPaint.color = Color.parseColor("#FFFFFF")
        canvas.drawLine(0f, h * 0.36f, w, h * 0.36f, roadPaint)
        canvas.drawLine(w * 0.24f, 0f, w * 0.24f, h, roadPaint)

        roadPaint.strokeWidth = dp(8f)
        roadPaint.color = Color.parseColor("#F8FBFF")
        canvas.drawLine(0f, h * 0.70f, w, h * 0.70f, roadPaint)
        canvas.drawLine(w * 0.66f, 0f, w * 0.66f, h, roadPaint)
        canvas.drawLine(w * 0.95f, h * 0.30f, w * 0.95f, h, roadPaint)

        lanePaint.color = Color.parseColor("#DFE9F4")
        lanePaint.strokeWidth = dp(1.5f)
        lanePaint.pathEffect = DashPathEffect(floatArrayOf(dp(7f), dp(7f)), 0f)
        canvas.drawLine(0f, h * 0.36f, w, h * 0.36f, lanePaint)
        canvas.drawLine(w * 0.24f, 0f, w * 0.24f, h, lanePaint)
        lanePaint.pathEffect = null
    }

    private fun drawRoute(canvas: Canvas) {
        canvas.drawPath(routePath, routeBasePaint)

        walkedPath.reset()
        val length = routeMeasure.length
        if (length <= 0f) return
        val end = length * riderProgress.coerceIn(0f, 1f)
        routeMeasure.getSegment(0f, end, walkedPath, true)
        canvas.drawPath(walkedPath, routeActivePaint)
    }

    private fun drawStartMarker(canvas: Canvas, w: Float, h: Float) {
        val cx = w * 0.20f
        val cy = h * 0.78f

        shadowPaint.color = Color.parseColor("#1A102040")
        canvas.drawCircle(cx, cy + dp(1.5f), dp(15f), shadowPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, dp(14f), markerPaint)

        markerPaint.color = Color.parseColor("#FF6B35")
        canvas.drawCircle(cx, cy, dp(8f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, dp(3f), markerPaint)
    }

    private fun drawEndMarker(canvas: Canvas, w: Float, h: Float) {
        val cx = w * 0.82f
        val cy = h * 0.25f

        haloPaint.color = Color.parseColor("#33FF6B35")
        canvas.drawCircle(cx, cy, dp(16f), haloPaint)

        shadowPaint.color = Color.parseColor("#1A102040")
        canvas.drawCircle(cx, cy + dp(1.5f), dp(13f), shadowPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, dp(12f), markerPaint)

        markerPaint.color = Color.parseColor("#14161F")
        canvas.drawCircle(cx, cy, dp(7f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, dp(2.6f), markerPaint)
    }

    private fun drawRider(canvas: Canvas) {
        val length = routeMeasure.length
        if (length <= 0f) return

        routeMeasure.getPosTan(length * riderProgress.coerceIn(0f, 1f), riderPosition, riderTangent)
        val x = riderPosition[0]
        val y = riderPosition[1]

        haloPaint.color = Color.parseColor("#26FF6B35")
        canvas.drawCircle(x, y, dp(18f) + dp(10f) * pulse, haloPaint)
        haloPaint.color = Color.parseColor("#1AFF6B35")
        canvas.drawCircle(x, y, dp(14f) + dp(6f) * pulse, haloPaint)

        shadowPaint.color = Color.parseColor("#26000000")
        canvas.drawCircle(x, y + dp(2f), dp(13f), shadowPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(12f), markerPaint)

        markerPaint.color = Color.parseColor("#FF6B35")
        canvas.drawCircle(x, y, dp(8.5f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(3f), markerPaint)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!pulseAnimator.isStarted) pulseAnimator.start()
        if (!progressAnimator.isStarted) progressAnimator.start()
    }

    override fun onDetachedFromWindow() {
        pulseAnimator.cancel()
        progressAnimator.cancel()
        super.onDetachedFromWindow()
    }
}
