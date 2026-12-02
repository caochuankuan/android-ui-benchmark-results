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
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var riderProgress: Float = 0.62f
    private var pulseFraction: Float = 0f
    private var statusTagText: String = "距您 850m"

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val parkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_park)
        style = Paint.Style.FILL
    }
    private val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_water)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val roadCasingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road_casing)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val roadMainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road_main)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routeRemainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFAB91")
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(16f, 12f), 0f)
    }
    private val routeDonePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_orange)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val waterPath = Path()
    private val parkPath = Path()
    private val fullRoutePath = Path()
    private val activeRoutePath = Path()
    private val pathMeasure = PathMeasure()
    private val posBuffer = FloatArray(2)
    private val bubbleRect = RectF()

    private var progressAnimator: ValueAnimator? = null
    private val pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1600L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            pulseFraction = it.animatedValue as Float
            postInvalidateOnAnimation()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!pulseAnimator.isStarted) {
            pulseAnimator.start()
        }
    }

    override fun onDetachedFromWindow() {
        pulseAnimator.cancel()
        progressAnimator?.cancel()
        super.onDetachedFromWindow()
    }

    fun updateDeliveryState(targetProgress: Float, bubbleLabel: String) {
        statusTagText = bubbleLabel
        progressAnimator?.cancel()
        progressAnimator = ValueAnimator.ofFloat(riderProgress, targetProgress.coerceIn(0f, 1f)).apply {
            duration = 650L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                riderProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        bgPaint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            ContextCompat.getColor(context, R.color.map_land),
            Color.parseColor("#E2E8F0"),
            Shader.TileMode.CLAMP
        )

        val dp = resources.displayMetrics.density
        waterPaint.strokeWidth = 22f * dp
        roadCasingPaint.strokeWidth = 14f * dp
        roadMainPaint.strokeWidth = 11f * dp
        routeRemainPaint.strokeWidth = 4.5f * dp
        routeDonePaint.strokeWidth = 5f * dp

        // 城市公园绿地多边形
        parkPath.reset()
        parkPath.moveTo(w * 0.56f, h * 0.08f)
        parkPath.lineTo(w * 0.88f, h * 0.14f)
        parkPath.lineTo(w * 0.82f, h * 0.42f)
        parkPath.lineTo(w * 0.52f, h * 0.35f)
        parkPath.close()

        // 景观河道曲线
        waterPath.reset()
        waterPath.moveTo(-w * 0.05f, h * 0.78f)
        waterPath.cubicTo(w * 0.30f, h * 0.55f, w * 0.62f, h * 0.92f, w * 1.05f, h * 0.64f)

        // 商家起点 -> 用户终点 配送弧线
        val startX = w * 0.17f
        val startY = h * 0.58f
        val endX = w * 0.83f
        val endY = h * 0.44f
        fullRoutePath.reset()
        fullRoutePath.moveTo(startX, startY)
        fullRoutePath.cubicTo(
            w * 0.36f, h * 0.24f,
            w * 0.64f, h * 0.26f,
            endX, endY
        )
        pathMeasure.setPath(fullRoutePath, false)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val dp = resources.displayMetrics.density
        val sp = resources.displayMetrics.scaledDensity

        // 1. 地图底色、绿地与河道
        canvas.drawRect(0f, 0f, w, h, bgPaint)
        canvas.drawPath(parkPath, parkPaint)
        canvas.drawPath(waterPath, waterPaint)

        // 2. 模拟街区主干道与次干道网格
        drawStreet(canvas, -20f, h * 0.32f, w + 20f, h * 0.22f)
        drawStreet(canvas, -20f, h * 0.64f, w + 20f, h * 0.52f)
        drawStreet(canvas, w * 0.24f, -20f, w * 0.16f, h + 20f)
        drawStreet(canvas, w * 0.54f, -20f, w * 0.62f, h + 20f)
        drawStreet(canvas, w * 0.82f, -20f, w * 0.86f, h + 20f)

        // 3. 配送路径（虚线总路径 + 实线已完成轨迹）
        canvas.drawPath(fullRoutePath, routeRemainPaint)

        val totalLen = pathMeasure.length
        activeRoutePath.reset()
        if (totalLen > 0f) {
            pathMeasure.getSegment(0f, totalLen * riderProgress, activeRoutePath, true)
            canvas.drawPath(activeRoutePath, routeDonePaint)
        }

        // 4. 商家起点标记（商）
        pathMeasure.getPosTan(0f, posBuffer, null)
        drawEndpointPin(
            canvas = canvas,
            cx = posBuffer[0],
            cy = posBuffer[1],
            label = "商",
            bgColor = ContextCompat.getColor(context, R.color.map_merchant_pin),
            dp = dp,
            sp = sp
        )

        // 5. 用户终点标记（家）
        pathMeasure.getPosTan(totalLen, posBuffer, null)
        drawEndpointPin(
            canvas = canvas,
            cx = posBuffer[0],
            cy = posBuffer[1],
            label = "家",
            bgColor = ContextCompat.getColor(context, R.color.accent_green),
            dp = dp,
            sp = sp
        )

        // 6. 骑手实时位置动态光晕与悬浮气泡
        pathMeasure.getPosTan(totalLen * riderProgress, posBuffer, null)
        val riderX = posBuffer[0]
        val riderY = posBuffer[1]

        // 呼吸扩散圈
        val maxHaloRadius = 26f * dp
        markerPaint.style = Paint.Style.FILL
        markerPaint.color = ContextCompat.getColor(context, R.color.brand_orange)
        markerPaint.alpha = ((1f - pulseFraction) * 95).toInt()
        canvas.drawCircle(riderX, riderY, 10f * dp + maxHaloRadius * pulseFraction, markerPaint)

        // 骑手圆章主体
        markerPaint.alpha = 255
        markerPaint.color = Color.WHITE
        canvas.drawCircle(riderX, riderY, 14f * dp, markerPaint)
        markerPaint.color = ContextCompat.getColor(context, R.color.brand_orange)
        canvas.drawCircle(riderX, riderY, 11f * dp, markerPaint)

        textPaint.color = Color.WHITE
        textPaint.textSize = 10.5f * sp
        val fontMetrics = textPaint.fontMetrics
        val textCenterOffset = (fontMetrics.descent - fontMetrics.ascent) / 2 - fontMetrics.descent
        canvas.drawText("骑", riderX, riderY + textCenterOffset, textPaint)

        // 骑手上方距离/状态悬浮胶囊气泡
        textPaint.textSize = 11.5f * sp
        val labelWidth = textPaint.measureText(statusTagText) + 22f * dp
        val labelHeight = 26f * dp
        val bubbleBottom = riderY - 19f * dp
        bubbleRect.set(
            riderX - labelWidth / 2f,
            bubbleBottom - labelHeight,
            riderX + labelWidth / 2f,
            bubbleBottom
        )

        markerPaint.color = Color.parseColor("#E6111827")
        canvas.drawRoundRect(bubbleRect, 13f * dp, 13f * dp, markerPaint)

        textPaint.color = Color.WHITE
        val bubbleTextY = bubbleRect.centerY() + textCenterOffset
        canvas.drawText(statusTagText, bubbleRect.centerX(), bubbleTextY, textPaint)
    }

    private fun drawStreet(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float) {
        canvas.drawLine(x1, y1, x2, y2, roadCasingPaint)
        canvas.drawLine(x1, y1, x2, y2, roadMainPaint)
    }

    private fun drawEndpointPin(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        label: String,
        bgColor: Int,
        dp: Float,
        sp: Float
    ) {
        markerPaint.style = Paint.Style.FILL
        markerPaint.color = Color.WHITE
        canvas.drawCircle(cx, cy, 13.5f * dp, markerPaint)

        markerPaint.color = bgColor
        canvas.drawCircle(cx, cy, 11f * dp, markerPaint)

        textPaint.color = Color.WHITE
        textPaint.textSize = 10.5f * sp
        val fm = textPaint.fontMetrics
        val offset = (fm.descent - fm.ascent) / 2 - fm.descent
        canvas.drawText(label, cx, cy + offset, textPaint)
    }
}
