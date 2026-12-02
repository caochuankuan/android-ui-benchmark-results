package com.example.deliverytracker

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
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float): Float = value * density

    private var riderProgress: Float = 0.64f
    private var riderBubbleText: String = "骑手 · 1.2km"
    private var pulseFraction: Float = 0f

    private var progressAnimator: ValueAnimator? = null
    private var pulseAnimator: ValueAnimator? = null

    private val landPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_land)
        style = Paint.Style.FILL
    }

    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_block)
        style = Paint.Style.FILL
    }

    private val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_park)
        style = Paint.Style.FILL
    }

    private val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_water)
        style = Paint.Style.FILL
    }

    private val roadMajorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road_major)
        style = Paint.Style.STROKE
        strokeWidth = dp(12f)
        strokeCap = Paint.Cap.ROUND
    }

    private val roadMinorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road_minor)
        style = Paint.Style.STROKE
        strokeWidth = dp(5f)
        strokeCap = Paint.Cap.ROUND
    }

    private val routeRemainingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_route_remaining)
        style = Paint.Style.STROKE
        strokeWidth = dp(4f)
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(dp(8f), dp(6f)), 0f)
    }

    private val routeTraveledPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary)
        style = Paint.Style.STROKE
        strokeWidth = dp(5f)
        strokeCap = Paint.Cap.ROUND
    }

    private val markerShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#241A1D24")
        style = Paint.Style.FILL
    }

    private val whiteFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val merchantPinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary_dark)
        style = Paint.Style.FILL
    }

    private val userPinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.accent_green)
        style = Paint.Style.FILL
    }

    private val riderCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary)
        style = Paint.Style.FILL
    }

    private val riderPulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_primary)
        style = Paint.Style.FILL
    }

    private val pinTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = dp(11f)
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    private val tagBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F2FFFFFF")
        style = Paint.Style.FILL
    }

    private val tagBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A1A1D24")
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    private val tagTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = dp(10.5f)
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    private val bubbleBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        style = Paint.Style.FILL
    }

    private val bubbleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = dp(11f)
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    private val topScrimPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val routePath = Path()
    private val traveledPath = Path()
    private val waterPath = Path()
    private val tempRect = RectF()
    private val posCoords = FloatArray(2)
    private val pathMeasure = PathMeasure()

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startPulseAnimation()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        pulseAnimator?.cancel()
        progressAnimator?.cancel()
    }

    private fun startPulseAnimation() {
        pulseAnimator?.cancel()
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1600L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            addUpdateListener { animator ->
                pulseFraction = animator.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun setRiderState(progress: Float, bubbleLabel: String, animate: Boolean = true) {
        val clamped = progress.coerceIn(0f, 1f)
        riderBubbleText = bubbleLabel
        progressAnimator?.cancel()
        if (!animate) {
            riderProgress = clamped
            invalidate()
            return
        }
        progressAnimator = ValueAnimator.ofFloat(riderProgress, clamped).apply {
            duration = 650L
            interpolator = DecelerateInterpolator()
            addUpdateListener { animator ->
                riderProgress = animator.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        topScrimPaint.shader = LinearGradient(
            0f, 0f, 0f, dp(90f),
            Color.parseColor("#331A1D24"),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        // 1. 底图背景
        canvas.drawRect(0f, 0f, w, h, landPaint)

        // 2. 水系与公园绿地
        waterPath.reset()
        waterPath.moveTo(w * 0.62f, h)
        waterPath.quadTo(w * 0.74f, h * 0.76f, w, h * 0.70f)
        waterPath.lineTo(w, h)
        waterPath.close()
        canvas.drawPath(waterPath, waterPaint)

        drawRoundedBlock(canvas, w * 0.05f, h * 0.22f, w * 0.25f, h * 0.44f, dp(16f), parkPaint)
        drawRoundedBlock(canvas, w * 0.56f, h * 0.18f, w * 0.76f, h * 0.36f, dp(18f), parkPaint)

        // 3. 城市建筑街区
        drawRoundedBlock(canvas, w * 0.28f, h * 0.20f, w * 0.48f, h * 0.38f, dp(10f), blockPaint)
        drawRoundedBlock(canvas, w * 0.78f, h * 0.22f, w * 0.95f, h * 0.46f, dp(10f), blockPaint)
        drawRoundedBlock(canvas, w * 0.08f, h * 0.54f, w * 0.34f, h * 0.78f, dp(10f), blockPaint)
        drawRoundedBlock(canvas, w * 0.39f, h * 0.48f, w * 0.64f, h * 0.72f, dp(10f), blockPaint)

        // 4. 次干道与主干道网格
        canvas.drawLine(0f, h * 0.28f, w, h * 0.34f, roadMinorPaint)
        canvas.drawLine(0f, h * 0.74f, w * 0.72f, h * 0.66f, roadMinorPaint)
        canvas.drawLine(w * 0.32f, 0f, w * 0.27f, h, roadMinorPaint)
        canvas.drawLine(w * 0.72f, 0f, w * 0.66f, h, roadMinorPaint)

        canvas.drawLine(0f, h * 0.48f, w, h * 0.42f, roadMajorPaint)
        canvas.drawLine(w * 0.50f, 0f, w * 0.46f, h, roadMajorPaint)
        canvas.drawLine(w * 0.12f, h, w * 0.88f, h * 0.14f, roadMajorPaint)

        // 5. 配送贝塞尔弧线路径（商家起点 -> 用户终点）
        val startX = w * 0.18f
        val startY = h * 0.66f
        val ctrlX = w * 0.49f
        val ctrlY = h * 0.24f
        val endX = w * 0.82f
        val endY = h * 0.58f

        routePath.reset()
        routePath.moveTo(startX, startY)
        routePath.quadTo(ctrlX, ctrlY, endX, endY)

        // 未完成虚线路径
        canvas.drawPath(routePath, routeRemainingPaint)

        // 已完成高亮实线路径
        pathMeasure.setPath(routePath, false)
        val totalLen = pathMeasure.length
        val currentDist = totalLen * riderProgress

        traveledPath.reset()
        pathMeasure.getSegment(0f, currentDist, traveledPath, true)
        canvas.drawPath(traveledPath, routeTraveledPaint)

        // 6. 商家起点标记与用户终点标记
        drawPinMarker(canvas, startX, startY, "商", "云吞记", merchantPinPaint)
        drawPinMarker(canvas, endX, endY, "我", "收货点", userPinPaint)

        // 7. 骑手当前位置呼吸光环、定位点与悬浮气泡
        pathMeasure.getPosTan(currentDist, posCoords, null)
        val rx = posCoords[0]
        val ry = posCoords[1]

        val maxPulseRadius = dp(26f)
        val currentPulseRadius = dp(10f) + maxPulseRadius * pulseFraction
        riderPulsePaint.alpha = ((1f - pulseFraction) * 90).toInt().coerceIn(0, 90)
        canvas.drawCircle(rx, ry, currentPulseRadius, riderPulsePaint)

        canvas.drawCircle(rx, ry + dp(2f), dp(12f), markerShadowPaint)
        canvas.drawCircle(rx, ry, dp(12f), whiteFillPaint)
        canvas.drawCircle(rx, ry, dp(8.5f), riderCorePaint)
        canvas.drawCircle(rx, ry, dp(3f), whiteFillPaint)

        drawRiderBubble(canvas, rx, ry - dp(22f), riderBubbleText)

        // 8. 顶部状态栏轻微渐变遮罩，保证悬浮按钮清晰可读
        canvas.drawRect(0f, 0f, w, dp(90f), topScrimPaint)
    }

    private fun drawRoundedBlock(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radius: Float,
        paint: Paint
    ) {
        tempRect.set(left, top, right, bottom)
        canvas.drawRoundRect(tempRect, radius, radius, paint)
    }

    private fun drawPinMarker(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        badge: String,
        label: String,
        fillPaint: Paint
    ) {
        val radius = dp(13f)
        canvas.drawCircle(cx, cy + dp(2f), radius + dp(1.5f), markerShadowPaint)
        canvas.drawCircle(cx, cy, radius + dp(2f), whiteFillPaint)
        canvas.drawCircle(cx, cy, radius, fillPaint)

        val textY = cy - (pinTextPaint.descent() + pinTextPaint.ascent()) / 2f
        canvas.drawText(badge, cx, textY, pinTextPaint)

        val labelWidth = tagTextPaint.measureText(label) + dp(14f)
        val labelHeight = dp(20f)
        val top = cy + radius + dp(5f)
        tempRect.set(cx - labelWidth / 2f, top, cx + labelWidth / 2f, top + labelHeight)
        canvas.drawRoundRect(tempRect, dp(10f), dp(10f), tagBgPaint)
        canvas.drawRoundRect(tempRect, dp(10f), dp(10f), tagBorderPaint)

        val labelBaseline = tempRect.centerY() - (tagTextPaint.descent() + tagTextPaint.ascent()) / 2f
        canvas.drawText(label, cx, labelBaseline, tagTextPaint)
    }

    private fun drawRiderBubble(canvas: Canvas, cx: Float, bottomY: Float, text: String) {
        val textWidth = bubbleTextPaint.measureText(text)
        val bubbleWidth = textWidth + dp(18f)
        val bubbleHeight = dp(24f)
        val clampedCx = cx.coerceIn(bubbleWidth / 2f + dp(8f), width - bubbleWidth / 2f - dp(8f))

        tempRect.set(
            clampedCx - bubbleWidth / 2f,
            bottomY - bubbleHeight,
            clampedCx + bubbleWidth / 2f,
            bottomY
        )
        canvas.drawRoundRect(tempRect, dp(12f), dp(12f), bubbleBgPaint)
        val baseline = tempRect.centerY() - (bubbleTextPaint.descent() + bubbleTextPaint.ascent()) / 2f
        canvas.drawText(text, clampedCx, baseline, bubbleTextPaint)
    }
}
