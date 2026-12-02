package com.example.deliverytracking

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
import androidx.core.content.ContextCompat

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var riderProgress: Float = 0.62f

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

    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_road)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val routeDashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.map_route_bg)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val routeActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_orange)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val markerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
        setShadowLayer(8f, 0f, 3f, Color.argb(45, 0, 0, 0))
    }

    private val merchantDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        style = Paint.Style.FILL
    }

    private val userDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.accent_green)
        style = Paint.Style.FILL
    }

    private val riderPulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(48, 255, 90, 31)
        style = Paint.Style.FILL
    }

    private val riderDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.brand_orange)
        style = Paint.Style.FILL
    }

    private val labelTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val routePath = Path()
    private val activeRoutePath = Path()
    private val waterPath = Path()
    private val pathMeasure = PathMeasure()
    private val riderPos = FloatArray(2)
    private val blockRect = RectF()

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    fun setRiderProgress(progress: Float) {
        riderProgress = progress.coerceIn(0.05f, 0.96f)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val dp = resources.displayMetrics.density
        labelTextPaint.textSize = 11f * dp

        // 1. 地图背景
        canvas.drawRect(0f, 0f, w, h, landPaint)

        // 2. 河流与绿地公园装饰
        waterPath.reset()
        waterPath.moveTo(w * 0.72f, 0f)
        waterPath.cubicTo(w * 0.68f, h * 0.35f, w * 0.85f, h * 0.65f, w * 0.78f, h)
        waterPath.lineTo(w, h)
        waterPath.lineTo(w, 0f)
        waterPath.close()
        canvas.drawPath(waterPath, waterPaint)

        blockRect.set(w * 0.08f, h * 0.18f, w * 0.28f, h * 0.44f)
        canvas.drawRoundRect(blockRect, 12f * dp, 12f * dp, parkPaint)

        // 3. 街区建筑色块
        val blocks = listOf(
            RectF(w * 0.33f, h * 0.14f, w * 0.56f, h * 0.34f),
            RectF(w * 0.10f, h * 0.52f, w * 0.34f, h * 0.76f),
            RectF(w * 0.42f, h * 0.48f, w * 0.64f, h * 0.72f),
            RectF(w * 0.60f, h * 0.16f, w * 0.72f, h * 0.38f)
        )
        for (rect in blocks) {
            canvas.drawRoundRect(rect, 8f * dp, 8f * dp, blockPaint)
        }

        // 4. 模拟城市道路网格
        roadPaint.strokeWidth = 7f * dp
        canvas.drawLine(0f, h * 0.45f, w, h * 0.40f, roadPaint)
        canvas.drawLine(w * 0.30f, 0f, w * 0.38f, h, roadPaint)
        canvas.drawLine(w * 0.58f, 0f, w * 0.66f, h, roadPaint)

        roadPaint.strokeWidth = 4.5f * dp
        canvas.drawLine(0f, h * 0.74f, w * 0.82f, h * 0.78f, roadPaint)
        canvas.drawLine(w * 0.14f, 0f, w * 0.10f, h, roadPaint)

        // 5. 商家起点 -> 用户终点 配送路径弧线
        val startX = w * 0.22f
        val startY = h * 0.60f
        val endX = w * 0.80f
        val endY = h * 0.34f

        routePath.reset()
        routePath.moveTo(startX, startY)
        routePath.cubicTo(
            w * 0.36f, h * 0.22f,
            w * 0.62f, h * 0.70f,
            endX, endY
        )

        routeDashedPaint.strokeWidth = 4f * dp
        routeDashedPaint.pathEffect = DashPathEffect(floatArrayOf(8f * dp, 6f * dp), 0f)
        canvas.drawPath(routePath, routeDashedPaint)

        // 6. 已配送高亮轨迹
        pathMeasure.setPath(routePath, false)
        val totalLen = pathMeasure.length
        activeRoutePath.reset()
        pathMeasure.getSegment(0f, totalLen * riderProgress, activeRoutePath, true)

        routeActivePaint.strokeWidth = 4.5f * dp
        routeActivePaint.shader = LinearGradient(
            startX, startY, endX, endY,
            ContextCompat.getColor(context, R.color.brand_orange),
            ContextCompat.getColor(context, R.color.brand_orange_dark),
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(activeRoutePath, routeActivePaint)

        // 7. 商家起点标记
        canvas.drawCircle(startX, startY, 11f * dp, markerBgPaint)
        canvas.drawCircle(startX, startY, 6f * dp, merchantDotPaint)
        canvas.drawText("商家", startX, startY + 23f * dp, labelTextPaint)

        // 8. 用户终点标记
        canvas.drawCircle(endX, endY, 11f * dp, markerBgPaint)
        canvas.drawCircle(endX, endY, 6f * dp, userDotPaint)
        canvas.drawText("我的位置", endX, endY - 16f * dp, labelTextPaint)

        // 9. 骑手当前位置脉冲标记
        pathMeasure.getPosTan(totalLen * riderProgress, riderPos, null)
        val rx = riderPos[0]
        val ry = riderPos[1]
        canvas.drawCircle(rx, ry, 20f * dp, riderPulsePaint)
        canvas.drawCircle(rx, ry, 11.5f * dp, markerBgPaint)
        canvas.drawCircle(rx, ry, 7.5f * dp, riderDotPaint)
    }
}
