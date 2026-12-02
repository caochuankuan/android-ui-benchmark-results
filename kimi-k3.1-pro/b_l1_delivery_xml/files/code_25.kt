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
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import kotlin.math.atan2

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val routePath = Path()
    private val completedRoutePath = Path()
    private val routeMeasure = PathMeasure()
    private val startPoint = PointF()
    private val endPoint = PointF()

    private var routeLength = 0f
    private var currentProgress = 0.58f
    private var pulsePhase = 0f
    private var riderLabel = "李师傅 · 配送中"
    private var riderAnimator: ValueAnimator? = null
    private var pulseAnimator: ValueAnimator? = null

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }
    private val riderPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val bubbleBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val roadBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(20f)
        color = color(R.color.map_road_border)
    }

    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(15f)
        color = color(R.color.map_road)
    }

    private val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = dp(1f)
        color = color(R.color.map_lane)
        pathEffect = DashPathEffect(floatArrayOf(dp(5f), dp(6f)), 0f)
    }

    private val routeCasingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(10f)
        color = Color.WHITE
    }

    private val routePendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(4f)
        color = color(R.color.route_pending)
        pathEffect = DashPathEffect(floatArrayOf(dp(8f), dp(7f)), 0f)
    }

    private val routeCompletedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = dp(4.5f)
        color = color(R.color.route_completed)
    }

    private val mapTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = color(R.color.text_secondary)
        alpha = 175
        textSize = sp(11f)
        textAlign = Paint.Align.LEFT
    }

    private val markerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val bubbleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(10.5f)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        if (width == 0 || height == 0) return

        backgroundPaint.shader = LinearGradient(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            color(R.color.map_background_start),
            color(R.color.map_background_end),
            Shader.TileMode.CLAMP
        )

        routePath.reset()
        routePath.moveTo(width * 0.16f, height * 0.70f)
        routePath.cubicTo(
            width * 0.30f,
            height * 0.42f,
            width * 0.57f,
            height * 0.80f,
            width * 0.82f,
            height * 0.43f
        )

        routeMeasure.setPath(routePath, false)
        routeLength = routeMeasure.length

        val position = FloatArray(2)
        if (routeLength > 0f) {
            routeMeasure.getPosTan(0f, position, null)
            startPoint.set(position[0], position[1])
            routeMeasure.getPosTan(routeLength, position, null)
            endPoint.set(position[0], position[1])
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)
        drawBlocks(canvas)
        drawRoads(canvas)
        drawMapLabels(canvas)
        drawRoute(canvas)

        drawPlaceMarker(
            canvas = canvas,
            point = startPoint,
            markerText = "商",
            markerColor = color(R.color.primary),
            label = "山野厨房"
        )
        drawPlaceMarker(
            canvas = canvas,
            point = endPoint,
            markerText = "家",
            markerColor = color(R.color.primary_variant),
            label = "我的位置"
        )
        drawRider(canvas)
    }

    private fun drawBlocks(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val radius = dp(16f)

        blockPaint.color = color(R.color.map_block_alt)
        canvas.drawRoundRect(RectF(-w * 0.05f, h * 0.10f, w * 0.29f, h * 0.28f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.33f, h * 0.06f, w * 0.55f, h * 0.23f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.06f, h * 0.48f, w * 0.29f, h * 0.62f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.76f, h * 0.59f, w * 1.05f, h * 0.79f), radius, radius, blockPaint)

        blockPaint.color = color(R.color.map_block)
        canvas.drawRoundRect(RectF(w * 0.34f, h * 0.51f, w * 0.53f, h * 0.67f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.68f, h * 0.29f, w * 0.91f, h * 0.36f), radius, radius, blockPaint)
        canvas.drawRoundRect(RectF(w * 0.27f, h * 0.83f, w * 0.57f, h * 1.05f), radius, radius, blockPaint)

        blockPaint.color = color(R.color.map_park)
        canvas.drawRoundRect(RectF(w * 0.61f, h * 0.07f, w * 0.96f, h * 0.23f), dp(22f), dp(22f), blockPaint)

        blockPaint.color = color(R.color.map_block_alt)
        canvas.drawCircle(w * 0.69f, h * 0.15f, dp(10f), blockPaint)
        canvas.drawCircle(w * 0.86f, h * 0.12f, dp(8f), blockPaint)
    }

    private fun drawRoads(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()

        val firstRoad = Path().apply {
            moveTo(-w * 0.05f, h * 0.35f)
            cubicTo(w * 0.24f, h * 0.27f, w * 0.58f, h * 0.40f, w * 1.05f, h * 0.27f)
        }
        val secondRoad = Path().apply {
            moveTo(w * 0.18f, -h * 0.05f)
            cubicTo(w * 0.24f, h * 0.24f, w * 0.29f, h * 0.63f, w * 0.20f, h * 1.05f)
        }
        val thirdRoad = Path().apply {
            moveTo(w * 0.63f, -h * 0.05f)
            cubicTo(w * 0.59f, h * 0.26f, w * 0.75f, h * 0.61f, w * 0.69f, h * 1.05f)
        }
        val fourthRoad = Path().apply {
            moveTo(-w * 0.05f, h * 0.79f)
            cubicTo(w * 0.27f, h * 0.72f, w * 0.62f, h * 0.90f, w * 1.05f, h * 0.75f)
        }

        drawRoad(canvas, firstRoad)
        drawRoad(canvas, secondRoad)
        drawRoad(canvas, thirdRoad)
        drawRoad(canvas, fourthRoad)
        canvas.drawPath(firstRoad, lanePaint)
        canvas.drawPath(fourthRoad, lanePaint)
    }

    private fun drawRoad(canvas: Canvas, path: Path) {
        canvas.drawPath(path, roadBorderPaint)
        canvas.drawPath(path, roadPaint)
    }

    private fun drawMapLabels(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawText("中央公园", w * 0.69f, h * 0.16f, mapTextPaint)
        canvas.drawText("梧桐路", w * 0.33f, h * 0.33f, mapTextPaint)
        canvas.drawText("万象城", w * 0.05f, h * 0.56f, mapTextPaint)
        canvas.drawText("清风街", w * 0.77f, h * 0.70f, mapTextPaint)
    }

    private fun drawRoute(canvas: Canvas) {
        if (routeLength <= 0f) return

        canvas.drawPath(routePath, routeCasingPaint)
        canvas.drawPath(routePath, routePendingPaint)

        completedRoutePath.reset()
        routeMeasure.getSegment(
            0f,
            routeLength * currentProgress,
            completedRoutePath,
            true
        )
        canvas.drawPath(completedRoutePath, routeCompletedPaint)
    }

    private fun drawPlaceMarker(
        canvas: Canvas,
        point: PointF,
        markerText: String,
        markerColor: Int,
        label: String
    ) {
        canvas.drawCircle(point.x, point.y, dp(18f), haloPaint)
        markerPaint.color = markerColor
        canvas.drawCircle(point.x, point.y, dp(12.5f), markerPaint)

        val baseline = point.y - (markerTextPaint.descent() + markerTextPaint.ascent()) / 2f
        canvas.drawText(markerText, point.x, baseline, markerTextPaint)

        drawBubble(
            canvas = canvas,
            text = label,
            centerX = point.x,
            centerY = point.y - dp(31f),
            backgroundColor = Color.WHITE,
            textColor = color(R.color.primary)
        )
    }

    private fun drawRider(canvas: Canvas) {
        if (routeLength <= 0f) return

        val position = FloatArray(2)
        val tangent = FloatArray(2)
        val foundPosition = routeMeasure.getPosTan(
            routeLength * currentProgress,
            position,
            tangent
        )
        if (!foundPosition) return

        val x = position[0]
        val y = position[1]

        pulsePaint.color = color(R.color.accent)
        pulsePaint.alpha = ((1f - pulsePhase) * 70f).toInt()
        canvas.drawCircle(x, y, dp(18f + 15f * pulsePhase), pulsePaint)

        canvas.drawCircle(x, y, dp(20f), haloPaint)
        riderPaint.color = color(R.color.accent)
        canvas.drawCircle(x, y, dp(15.5f), riderPaint)

        val angle = Math.toDegrees(atan2(tangent[1], tangent[0]).toDouble()).toFloat()
        canvas.save()
        canvas.rotate(angle, x, y)
        val arrow = Path().apply {
            moveTo(x + dp(8f), y)
            lineTo(x - dp(5f), y - dp(5f))
            lineTo(x - dp(2f), y)
            lineTo(x - dp(5f), y + dp(5f))
            close()
        }
        canvas.drawPath(arrow, arrowPaint)
        canvas.restore()

        bubbleTextPaint.textSize = sp(11f)
        val textWidth = bubbleTextPaint.measureText(riderLabel)
        val bubbleWidth = textWidth + dp(22f)
        val halfWidth = bubbleWidth / 2f
        val minimumX = halfWidth + dp(8f)
        val maximumX = width - halfWidth - dp(8f)
        val labelX = if (minimumX <= maximumX) {
            x.coerceIn(minimumX, maximumX)
        } else {
            width / 2f
        }

        drawBubble(
            canvas = canvas,
            text = riderLabel,
            centerX = labelX,
            centerY = (y - dp(39f)).coerceAtLeast(dp(22f)),
            backgroundColor = color(R.color.primary),
            textColor = Color.WHITE
        )
    }

    private fun drawBubble(
        canvas: Canvas,
        text: String,
        centerX: Float,
        centerY: Float,
        backgroundColor: Int,
        textColor: Int
    ) {
        val horizontalPadding = dp(11f)
        val bubbleHeight = dp(25f)
        val textWidth = bubbleTextPaint.measureText(text)
        val bubbleWidth = textWidth + horizontalPadding * 2f
        val bounds = RectF(
            centerX - bubbleWidth / 2f,
            centerY - bubbleHeight / 2f,
            centerX + bubbleWidth / 2f,
            centerY + bubbleHeight / 2f
        )

        bubbleBackgroundPaint.color = backgroundColor
        canvas.drawRoundRect(bounds, dp(12.5f), dp(12.5f), bubbleBackgroundPaint)

        bubbleTextPaint.color = textColor
        val baseline = centerY - (bubbleTextPaint.descent() + bubbleTextPaint.ascent()) / 2f
        canvas.drawText(text, centerX, baseline, bubbleTextPaint)
    }

    fun setRiderProgress(progress: Float, animate: Boolean = true) {
        riderAnimator?.cancel()
        val target = progress.coerceIn(0f, 1f)

        if (!animate || width == 0) {
            currentProgress = target
            invalidate()
            return
        }

        val animator = ValueAnimator.ofFloat(currentProgress, target).apply {
            duration = 650L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                currentProgress = it.animatedValue as Float
                invalidate()
            }
        }
        riderAnimator = animator
        animator.start()
    }

    fun setRiderLabel(label: String) {
        riderLabel = label
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (isInEditMode || pulseAnimator != null) return

        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1800L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                pulsePhase = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        riderAnimator?.cancel()
        riderAnimator = null
        pulseAnimator?.cancel()
        pulseAnimator = null
        super.onDetachedFromWindow()
    }

    private fun color(colorRes: Int): Int = ContextCompat.getColor(context, colorRes)

    private fun dp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)
}
