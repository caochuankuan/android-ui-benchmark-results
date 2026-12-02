package com.example.deliverytracking

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import kotlin.math.atan2

class TrackingMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val minorRoadPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pendingRoutePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val completedRoutePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val markerStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val routePath = Path()
    private val completedRoutePath = Path()
    private val routeMeasure = PathMeasure()
    private val position = FloatArray(2)
    private val tangent = FloatArray(2)

    private var riderProgress = 0.66f
    private var progressAnimator: ValueAnimator? = null

    init {
        isClickable = true
        isFocusable = true

        blockPaint.color = color(R.color.map_block)
        blockBorderPaint.apply {
            color = color(R.color.map_block_border)
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
        }

        roadEdgePaint.apply {
            color = color(R.color.map_road_edge)
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        roadPaint.apply {
            color = color(R.color.map_road)
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        minorRoadPaint.apply {
            color = Color.argb(150, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = dp(9f)
            strokeCap = Paint.Cap.ROUND
        }

        pendingRoutePaint.apply {
            color = color(R.color.map_route_pending)
            style = Paint.Style.STROKE
            strokeWidth = dp(4f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(6f)), 0f)
        }

        completedRoutePaint.apply {
            color = color(R.color.delivery_orange)
            style = Paint.Style.STROKE
            strokeWidth = dp(5f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        markerStrokePaint.apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        labelPaint.apply {
            color = Color.argb(232, 255, 255, 255)
            style = Paint.Style.FILL
            setShadowLayer(dp(4f), 0f, dp(2f), Color.argb(35, 0, 0, 0))
        }

        labelTextPaint.apply {
            color = color(R.color.text_primary)
            textSize = sp(11f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    fun setRiderProgress(progress: Float, animate: Boolean = true) {
        val target = progress.coerceIn(0f, 1f)
        progressAnimator?.cancel()

        if (!animate) {
            riderProgress = target
            invalidate()
            return
        }

        progressAnimator = ValueAnimator.ofFloat(riderProgress, target).apply {
            duration = 650L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                riderProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        drawBackground(canvas)
        drawBlocks(canvas)
        drawRoads(canvas)
        buildRoute()
        drawRoute(canvas)
        drawLocationMarkers(canvas)
        drawRider(canvas)
    }

    private fun drawBackground(canvas: Canvas) {
        backgroundPaint.shader = LinearGradient(
            0f,
            0f,
            0f,
            height.toFloat(),
            color(R.color.map_background_top),
            color(R.color.map_background_bottom),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)
        backgroundPaint.shader = null
    }

    private fun drawBlocks(canvas: Canvas) {
        val blocks = listOf(
            RectF(0.03f, 0.16f, 0.23f, 0.38f),
            RectF(0.31f, 0.08f, 0.53f, 0.28f),
            RectF(0.64f, 0.08f, 0.83f, 0.27f),
            RectF(0.86f, 0.10f, 1.04f, 0.32f),
            RectF(-0.04f, 0.48f, 0.19f, 0.66f),
            RectF(0.28f, 0.42f, 0.48f, 0.62f),
            RectF(0.58f, 0.39f, 0.79f, 0.57f),
            RectF(0.84f, 0.42f, 1.04f, 0.61f),
            RectF(0.03f, 0.76f, 0.25f, 0.96f),
            RectF(0.35f, 0.72f, 0.56f, 0.94f),
            RectF(0.67f, 0.70f, 0.88f, 0.92f)
        )

        blocks.forEach { normalized ->
            val rect = RectF(
                normalized.left * width,
                normalized.top * height,
                normalized.right * width,
                normalized.bottom * height
            )
            canvas.drawRoundRect(rect, dp(7f), dp(7f), blockPaint)
            canvas.drawRoundRect(rect, dp(7f), dp(7f), blockBorderPaint)
        }

        markerPaint.color = Color.argb(75, 58, 139, 102)
        canvas.drawCircle(width * 0.54f, height * 0.22f, dp(13f), markerPaint)
        canvas.drawCircle(width * 0.76f, height * 0.77f, dp(9f), markerPaint)
    }

    private fun drawRoads(canvas: Canvas) {
        val mainRoad = Path().apply {
            moveTo(-dp(20f), height * 0.72f)
            cubicTo(
                width * 0.25f,
                height * 0.55f,
                width * 0.57f,
                height * 0.46f,
                width + dp(20f),
                height * 0.22f
            )
        }

        roadEdgePaint.strokeWidth = dp(30f)
        roadPaint.strokeWidth = dp(26f)
        canvas.drawPath(mainRoad, roadEdgePaint)
        canvas.drawPath(mainRoad, roadPaint)

        val crossRoad = Path().apply {
            moveTo(width * 0.25f, -dp(12f))
            cubicTo(
                width * 0.27f,
                height * 0.32f,
                width * 0.30f,
                height * 0.62f,
                width * 0.34f,
                height + dp(18f)
            )
        }

        roadEdgePaint.strokeWidth = dp(22f)
        roadPaint.strokeWidth = dp(18f)
        canvas.drawPath(crossRoad, roadEdgePaint)
        canvas.drawPath(crossRoad, roadPaint)

        canvas.drawLine(
            width * 0.58f,
            -dp(10f),
            width * 0.59f,
            height + dp(10f),
            minorRoadPaint
        )
        canvas.drawLine(
            -dp(10f),
            height * 0.36f,
            width + dp(10f),
            height * 0.34f,
            minorRoadPaint
        )
        canvas.drawLine(
            width * 0.82f,
            -dp(10f),
            width * 0.79f,
            height + dp(10f),
            minorRoadPaint
        )
    }

    private fun buildRoute() {
        routePath.reset()
        routePath.moveTo(width * 0.14f, height * 0.77f)
        routePath.cubicTo(
            width * 0.30f,
            height * 0.62f,
            width * 0.54f,
            height * 0.55f,
            width * 0.65f,
            height * 0.40f
        )
        routePath.cubicTo(
            width * 0.72f,
            height * 0.31f,
            width * 0.78f,
            height * 0.27f,
            width * 0.86f,
            height * 0.22f
        )
        routeMeasure.setPath(routePath, false)
    }

    private fun drawRoute(canvas: Canvas) {
        canvas.drawPath(routePath, pendingRoutePaint)

        completedRoutePath.reset()
        routeMeasure.getSegment(
            0f,
            routeMeasure.length * riderProgress,
            completedRoutePath,
            true
        )
        canvas.drawPath(completedRoutePath, completedRoutePaint)
    }

    private fun drawLocationMarkers(canvas: Canvas) {
        val merchant = PointF(width * 0.14f, height * 0.77f)
        val destination = PointF(width * 0.86f, height * 0.22f)

        drawMerchantMarker(canvas, merchant)
        drawDestinationMarker(canvas, destination)

        drawLabel(
            canvas = canvas,
            text = "谷田稻香",
            centerX = merchant.x,
            bottomY = merchant.y - dp(18f)
        )

        drawLabel(
            canvas = canvas,
            text = "送达位置",
            centerX = destination.x,
            bottomY = destination.y - dp(18f)
        )
    }

    private fun drawMerchantMarker(canvas: Canvas, point: PointF) {
        markerPaint.color = Color.argb(38, 0, 0, 0)
        canvas.drawCircle(point.x, point.y + dp(3f), dp(12f), markerPaint)

        markerPaint.color = color(R.color.delivery_orange)
        canvas.drawCircle(point.x, point.y, dp(11f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawRoundRect(
            point.x - dp(5f),
            point.y - dp(4f),
            point.x + dp(5f),
            point.y + dp(5f),
            dp(2f),
            dp(2f),
            markerPaint
        )

        markerStrokePaint.color = color(R.color.delivery_orange)
        markerStrokePaint.strokeWidth = dp(1.5f)
        canvas.drawLine(
            point.x - dp(6f),
            point.y - dp(4f),
            point.x,
            point.y - dp(8f),
            markerStrokePaint
        )
        canvas.drawLine(
            point.x,
            point.y - dp(8f),
            point.x + dp(6f),
            point.y - dp(4f),
            markerStrokePaint
        )
    }

    private fun drawDestinationMarker(canvas: Canvas, point: PointF) {
        markerPaint.color = Color.argb(38, 0, 0, 0)
        canvas.drawCircle(point.x, point.y + dp(3f), dp(12f), markerPaint)

        markerPaint.color = color(R.color.service_green)
        canvas.drawCircle(point.x, point.y, dp(11f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(point.x, point.y, dp(4f), markerPaint)
    }

    private fun drawRider(canvas: Canvas) {
        routeMeasure.getPosTan(
            routeMeasure.length * riderProgress,
            position,
            tangent
        )

        val x = position[0]
        val y = position[1]
        val angle = Math.toDegrees(
            atan2(tangent[1], tangent[0]).toDouble()
        ).toFloat()

        markerPaint.color = Color.argb(42, 0, 0, 0)
        canvas.drawCircle(x, y + dp(4f), dp(17f), markerPaint)

        markerPaint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(16f), markerPaint)

        markerPaint.color = color(R.color.delivery_orange)
        canvas.drawCircle(x, y, dp(13f), markerPaint)

        canvas.save()
        canvas.rotate(angle, x, y)

        markerStrokePaint.color = Color.WHITE
        markerStrokePaint.strokeWidth = dp(1.8f)

        canvas.drawCircle(x - dp(5f), y + dp(4f), dp(3.5f), markerStrokePaint)
        canvas.drawCircle(x + dp(5f), y + dp(4f), dp(3.5f), markerStrokePaint)
        canvas.drawLine(
            x - dp(5f),
            y + dp(4f),
            x,
            y - dp(2f),
            markerStrokePaint
        )
        canvas.drawLine(
            x,
            y - dp(2f),
            x + dp(5f),
            y + dp(4f),
            markerStrokePaint
        )
        canvas.drawLine(
            x - dp(2f),
            y + dp(4f),
            x + dp(2f),
            y + dp(4f),
            markerStrokePaint
        )
        canvas.drawCircle(x, y - dp(6f), dp(2f), markerPaint.apply {
            color = Color.WHITE
        })

        canvas.restore()
    }

    private fun drawLabel(
        canvas: Canvas,
        text: String,
        centerX: Float,
        bottomY: Float
    ) {
        val horizontalPadding = dp(8f)
        val verticalPadding = dp(5f)
        val textWidth = labelTextPaint.measureText(text)
        val fontMetrics = labelTextPaint.fontMetrics
        val textHeight = fontMetrics.descent - fontMetrics.ascent

        val left = (centerX - textWidth / 2f - horizontalPadding)
            .coerceIn(dp(6f), width - textWidth - horizontalPadding * 2f - dp(6f))
        val top = bottomY - textHeight - verticalPadding * 2f
        val rect = RectF(
            left,
            top,
            left + textWidth + horizontalPadding * 2f,
            bottomY
        )

        canvas.drawRoundRect(rect, dp(6f), dp(6f), labelPaint)
        canvas.drawText(
            text,
            rect.left + horizontalPadding,
            rect.top + verticalPadding - fontMetrics.ascent,
            labelTextPaint
        )
    }

    override fun onDetachedFromWindow() {
        progressAnimator?.cancel()
        super.onDetachedFromWindow()
    }

    private fun color(resourceId: Int): Int {
        return ContextCompat.getColor(context, resourceId)
    }

    private fun dp(value: Float): Float = value * density

    private fun sp(value: Float): Float {
        return value * resources.displayMetrics.scaledDensity
    }
}
