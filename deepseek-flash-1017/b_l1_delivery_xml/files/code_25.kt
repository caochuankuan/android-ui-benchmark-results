文件：DeliveryMapView.kt
package com.example.foodtracker

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val roadLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routeShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routeWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val decorPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val smallTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private val path = Path()
    private val startPoint = PointF()
    private val controlPoint = PointF()
    private val endPoint = PointF()
    private val riderPoint = PointF()

    private var progress = 0.62f
    private var delivered = false
    private var pulse = 0f
    private var pulseAnimator: ValueAnimator? = null
    private var progressAnimator: ValueAnimator? = null

    init {
        setWillNotDraw(false)
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1500L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                pulse = it.animatedValue as Float
                invalidate()
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (pulseAnimator?.isStarted != true) {
            pulseAnimator?.start()
        }
    }

    override fun onDetachedFromWindow() {
        pulseAnimator?.cancel()
        progressAnimator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateGeometry(w.toFloat(), h.toFloat())
    }

    private fun dp(value: Float): Float {
        return value * density
    }

    private fun updateGeometry(w: Float, h: Float) {
        startPoint.set(w * 0.16f, h * 0.72f)
        controlPoint.set(w * 0.46f, h * 0.16f)
        endPoint.set(w * 0.82f, h * 0.38f)
    }

    fun setRouteProgress(targetProgress: Float, animate: Boolean = true) {
        val safeTarget = targetProgress.coerceIn(0f, 1f)
        progressAnimator?.cancel()

        if (animate) {
            progressAnimator = ValueAnimator.ofFloat(progress, safeTarget).apply {
                duration = 600L
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener {
                    progress = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            progress = safeTarget
            invalidate()
        }
    }

    fun setDelivered(isDelivered: Boolean, animate: Boolean = true) {
        delivered = isDelivered
        if (isDelivered) {
            setRouteProgress(1f, animate)
        } else {
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) {
            return
        }

        drawBackground(canvas, w, h)
        drawBlocks(canvas, w, h)
        drawRoads(canvas, w, h)
        drawRoute(canvas)
        drawMarkers(canvas)
    }

    private fun drawBackground(canvas: Canvas, w: Float, h: Float) {
        val gradient = LinearGradient(
            0f,
            0f,
            w,
            h,
            intArrayOf(
                Color.parseColor("#FFF2E8"),
                Color.parseColor("#F7F0E8"),
                Color.parseColor("#EAF4EE")
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )

        bgPaint.shader = gradient
        canvas.drawRect(0f, 0f, w, h, bgPaint)
        bgPaint.shader = null

        decorPaint.style = Paint.Style.FILL
        decorPaint.color = Color.parseColor("#12FF6B35")
        canvas.drawCircle(w * 0.08f, h * 0.18f, dp(54f), decorPaint)
        decorPaint.color = Color.parseColor("#1010B981")
        canvas.drawCircle(w * 0.94f, h * 0.28f, dp(70f), decorPaint)
    }

    private fun drawBlocks(canvas: Canvas, w: Float, h: Float) {
        blockPaint.style = Paint.Style.FILL

        blockPaint.color = Color.parseColor("#F6E4D8")
        canvas.save()
        canvas.rotate(-8f, w * 0.24f, h * 0.20f)
        canvas.drawRoundRect(
            w * 0.04f,
            h * 0.10f,
            w * 0.29f,
            h * 0.24f,
            dp(12f),
            dp(12f),
            blockPaint
        )
        canvas.restore()

        blockPaint.color = Color.parseColor("#E8F1EB")
        canvas.save()
        canvas.rotate(5f, w * 0.54f, h * 0.18f)
        canvas.drawRoundRect(
            w * 0.43f,
            h * 0.10f,
            w * 0.64f,
            h * 0.22f,
            dp(12f),
            dp(12f),
            blockPaint
        )
        canvas.restore()

        blockPaint.color = Color.parseColor("#F1E6D8")
        canvas.save()
        canvas.rotate(6f, w * 0.65f, h * 0.68f)
        canvas.drawRoundRect(
            w * 0.55f,
            h * 0.57f,
            w * 0.76f,
            h * 0.70f,
            dp(12f),
            dp(12f),
            blockPaint
        )
        canvas.restore()

        blockPaint.color = Color.parseColor("#E7F0EA")
        canvas.drawRoundRect(
            w * 0.86f,
            h * 0.52f,
            w * 1.02f,
            h * 0.66f,
            dp(12f),
            dp(12f),
            blockPaint
        )
    }

    private fun drawRoads(canvas: Canvas, w: Float, h: Float) {
        val horizontal = Path().apply {
            moveTo(-dp(20f), h * 0.49f)
            cubicTo(w * 0.28f, h * 0.43f, w * 0.67f, h * 0.54f, w + dp(20f), h * 0.47f)
        }

        roadPaint.strokeWidth = dp(18f)
        roadPaint.color = Color.WHITE
        canvas.drawPath(horizontal, roadPaint)

        roadLinePaint.strokeWidth = dp(1.5f)
        roadLinePaint.color = Color.parseColor("#E9E0D8")
        roadLinePaint.pathEffect = DashPathEffect(floatArrayOf(dp(8f), dp(8f)), 0f)
        canvas.drawPath(horizontal, roadLinePaint)
        roadLinePaint.pathEffect = null

        val diagonal = Path().apply {
            moveTo(w * 0.02f, h * 0.02f)
            cubicTo(w * 0.23f, h * 0.28f, w * 0.54f, h * 0.43f, w * 0.98f, h * 0.94f)
        }

        roadPaint.strokeWidth = dp(11f)
        canvas.drawPath(diagonal, roadPaint)

        roadLinePaint.strokeWidth = dp(1.2f)
        canvas.drawPath(diagonal, roadLinePaint)

        val vertical = Path().apply {
            moveTo(w * 0.72f, -dp(10f))
            lineTo(w * 0.66f, h * 0.75f)
        }

        roadPaint.strokeWidth = dp(12f)
        canvas.drawPath(vertical, roadPaint)

        roadLinePaint.strokeWidth = dp(1.2f)
        canvas.drawPath(vertical, roadLinePaint)

        smallTextPaint.textSize = dp(9f)
        smallTextPaint.color = Color.parseColor("#B6ACA3")
        canvas.drawText("建国路", w * 0.18f, h * 0.515f, smallTextPaint)
        canvas.save()
        canvas.rotate(-62f, w * 0.83f, h * 0.24f)
        canvas.drawText("光华路", w * 0.80f, h * 0.22f, smallTextPaint)
        canvas.restore()
    }

    private fun drawRoute(canvas: Canvas) {
        if (startPoint.x == 0f || endPoint.x == 0f) {
            return
        }

        path.reset()
        path.moveTo(startPoint.x, startPoint.y)
        path.quadTo(controlPoint.x, controlPoint.y, endPoint.x, endPoint.y)

        routeShadowPaint.strokeWidth = dp(14f)
        routeShadowPaint.color = Color.parseColor("#22FF6B35")
        canvas.drawPath(path, routeShadowPaint)

        routeWhitePaint.strokeWidth = dp(8f)
        routeWhitePaint.color = Color.WHITE
        canvas.drawPath(path, routeWhitePaint)

        routePaint.strokeWidth = dp(4f)
        routePaint.color = Color.parseColor("#FF6B35")
        canvas.drawPath(path, routePaint)
    }

    private fun drawMarkers(canvas: Canvas) {
        drawEndpoint(
            canvas = canvas,
            point = startPoint,
            color = Color.parseColor("#FF6B35"),
            label = "商家"
        )

        drawEndpoint(
            canvas = canvas,
            point = endPoint,
            color = Color.parseColor("#10B981"),
            label = "你"
        )

        drawRider(canvas)
    }

    private fun drawEndpoint(canvas: Canvas, point: PointF, color: Int, label: String) {
        markerPaint.style = Paint.Style.FILL
        markerPaint.color = Color.WHITE
        canvas.drawCircle(point.x, point.y, dp(13f), markerPaint)

        markerPaint.style = Paint.Style.STROKE
        markerPaint.strokeWidth = dp(3f)
        markerPaint.color = color
        canvas.drawCircle(point.x, point.y, dp(13f), markerPaint)

        markerPaint.style = Paint.Style.FILL
        markerPaint.color = color
        canvas.drawCircle(point.x, point.y, dp(5f), markerPaint)

        drawPillLabel(
            canvas = canvas,
            text = label,
            anchorX = point.x,
            anchorY = point.y - dp(21f),
            bgColor = Color.WHITE,
            textColor = color
        )
    }

    private fun drawRider(canvas: Canvas) {
        pointAt(progress, riderPoint)

        val pulseAlpha = (50 * (1f - pulse)).toInt().coerceIn(0, 255)
        pulsePaint.style = Paint.Style.FILL
        pulsePaint.color = Color.argb(pulseAlpha, 255, 107, 53)
        canvas.drawCircle(
            riderPoint.x,
            riderPoint.y,
            dp(19f) + dp(8f) * pulse,
            pulsePaint
        )

        markerPaint.style = Paint.Style.FILL
        markerPaint.color = Color.WHITE
        canvas.drawCircle(riderPoint.x, riderPoint.y, dp(13f), markerPaint)

        markerPaint.style = Paint.Style.STROKE
        markerPaint.strokeWidth = dp(3f)
        markerPaint.color = Color.parseColor("#FF6B35")
        canvas.drawCircle(riderPoint.x, riderPoint.y, dp(13f), markerPaint)

        markerPaint.style = Paint.Style.FILL
        markerPaint.color = Color.parseColor("#FF6B35")
        canvas.drawCircle(riderPoint.x, riderPoint.y, dp(5f), markerPaint)
    }

    private fun drawPillLabel(
        canvas: Canvas,
        text: String,
        anchorX: Float,
        anchorY: Float,
        bgColor: Int,
        textColor: Int
    ) {
        pillPaint.style = Paint.Style.FILL
        pillPaint.color = bgColor

        textPaint.textSize = dp(10f)
        textPaint.color = textColor
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        textPaint.textAlign = Paint.Align.CENTER

        val textWidth = textPaint.measureText(text)
        val pillWidth = textWidth + dp(16f)
        val pillHeight = dp(20f)

        val rect = RectF(
            anchorX - pillWidth / 2f,
            anchorY - pillHeight,
            anchorX + pillWidth / 2f,
            anchorY
        )

        canvas.drawRoundRect(rect, pillHeight / 2f, pillHeight / 2f, pillPaint)

        val baseline = rect.centerY() - (textPaint.ascent() + textPaint.descent()) / 2f
        canvas.drawText(text, rect.centerX(), baseline, textPaint)
    }

    private fun pointAt(t: Float, out: PointF) {
        val safeT = t.coerceIn(0f, 1f)
        val inv = 1f - safeT
        out.x = inv * inv * startPoint.x + 2f * inv * safeT * controlPoint.x + safeT * safeT * endPoint.x
        out.y = inv * inv * startPoint.y + 2f * inv * safeT * controlPoint.y + safeT * safeT * endPoint.y
    }
}
