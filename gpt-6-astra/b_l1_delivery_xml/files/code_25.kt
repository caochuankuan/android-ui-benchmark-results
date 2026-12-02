package com.example.delivery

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
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import kotlin.math.min

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val routePath = Path()
    private val traveledPath = Path()
    private val remainingPath = Path()
    private val routeMeasure = PathMeasure()
    private val riderPosition = FloatArray(2)

    private val primary = ContextCompat.getColor(context, R.color.primary)
    private val secondary = ContextCompat.getColor(context, R.color.text_secondary)
    private val park = ContextCompat.getColor(context, R.color.map_park)
    private val water = ContextCompat.getColor(context, R.color.map_water)
    private val building = ContextCompat.getColor(context, R.color.map_building)
    private val road = ContextCompat.getColor(context, R.color.map_road)

    private val mapGradient = LinearGradient(
        0f,
        0f,
        360f,
        280f,
        intArrayOf(
            Color.rgb(238, 241, 229),
            Color.rgb(225, 233, 217)
        ),
        null,
        Shader.TileMode.CLAMP
    )

    private val riderDrawable =
        ContextCompat.getDrawable(context, R.drawable.ic_rider)?.mutate()

    private val blocks = arrayOf(
        RectF(15f, 62f, 66f, 93f),
        RectF(88f, 60f, 143f, 91f),
        RectF(164f, 58f, 210f, 91f),
        RectF(17f, 119f, 66f, 149f),
        RectF(91f, 117f, 141f, 149f),
        RectF(16f, 174f, 66f, 208f),
        RectF(89f, 174f, 143f, 208f),
        RectF(166f, 177f, 210f, 208f),
        RectF(232f, 174f, 272f, 207f),
        RectF(294f, 174f, 342f, 208f),
        RectF(91f, 232f, 143f, 271f),
        RectF(164f, 232f, 210f, 271f),
        RectF(232f, 231f, 273f, 270f)
    )

    private val riverPath = Path().apply {
        moveTo(321f, -20f)
        cubicTo(277f, 41f, 342f, 68f, 319f, 116f)
        cubicTo(293f, 170f, 334f, 212f, 381f, 254f)
    }

    private val diagonalRoad = Path().apply {
        moveTo(-20f, 269f)
        cubicTo(88f, 200f, 150f, 183f, 203f, 115f)
        cubicTo(229f, 81f, 241f, 38f, 255f, -20f)
    }

    private var routeProgress = 0.46f
    private var delivered = false
    private var pulse = 0f

    private val pulseAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 1800L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            pulse = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        routePath.moveTo(76f, 109f)
        routePath.cubicTo(111f, 107f, 111f, 160f, 157f, 159f)
        routePath.cubicTo(213f, 159f, 225f, 111f, 278f, 111f)
        routeMeasure.setPath(routePath, false)
        updateRouteSegments()
    }

    fun setDeliveryProgress(progress: Float, isDelivered: Boolean) {
        routeProgress = progress.coerceIn(0f, 1f)
        delivered = isDelivered
        updateRouteSegments()
        updateAnimator()
        invalidate()
    }

    private fun updateRouteSegments() {
        val distance = routeMeasure.length * routeProgress

        traveledPath.reset()
        remainingPath.reset()

        routeMeasure.getSegment(0f, distance, traveledPath, true)
        routeMeasure.getSegment(
            distance,
            routeMeasure.length,
            remainingPath,
            true
        )
        routeMeasure.getPosTan(distance, riderPosition, null)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        updateAnimator()
    }

    override fun onDetachedFromWindow() {
        pulseAnimator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        updateAnimator()
    }

    private fun updateAnimator() {
        if (isInEditMode) return

        val shouldAnimate =
            isAttachedToWindow && windowVisibility == VISIBLE && !delivered

        if (shouldAnimate && !pulseAnimator.isStarted) {
            pulseAnimator.start()
        } else if (!shouldAnimate && pulseAnimator.isStarted) {
            pulseAnimator.cancel()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (width == 0 || height == 0) return

        resetPaint()
        paint.shader = mapGradient
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null

        val scale = min(width / 360f, height / 280f)
        val offsetX = (width - 360f * scale) / 2f
        val offsetY = (height - 280f * scale) / 2f

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        drawNeighborhood(canvas)
        drawRoads(canvas)
        drawMapLabels(canvas)
        drawRoute(canvas)

        drawPlaceMarker(canvas, 76f, 109f, "商", "青禾食堂", false)
        drawPlaceMarker(canvas, 278f, 111f, "家", "你的地址", true)

        if (!delivered) {
            drawRider(canvas)
        } else {
            drawDeliveredHalo(canvas)
        }

        canvas.restore()
    }

    private fun drawNeighborhood(canvas: Canvas) {
        resetPaint()
        paint.color = building
        blocks.forEach {
            canvas.drawRoundRect(it, 6f, 6f, paint)
        }

        paint.color = park
        canvas.drawRoundRect(230f, 18f, 289f, 83f, 18f, 18f, paint)
        canvas.drawRoundRect(16f, 231f, 66f, 282f, 12f, 12f, paint)

        paint.color = Color.rgb(190, 211, 176)
        canvas.drawCircle(245f, 38f, 9f, paint)
        canvas.drawCircle(270f, 37f, 11f, paint)
        canvas.drawCircle(260f, 61f, 10f, paint)
        canvas.drawCircle(36f, 252f, 10f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 28f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = water
        canvas.drawPath(riverPath, paint)

        paint.strokeWidth = 1f
        paint.color = Color.rgb(179, 209, 204)
        canvas.drawPath(riverPath, paint)
    }

    private fun drawRoads(canvas: Canvas) {
        resetPaint()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 14f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = road

        floatArrayOf(105f, 161f, 220f).forEach { y ->
            canvas.drawLine(-10f, y, 370f, y, paint)
        }

        floatArrayOf(77f, 154f, 221f, 283f).forEach { x ->
            canvas.drawLine(x, -10f, x, 290f, paint)
        }

        paint.strokeWidth = 20f
        canvas.drawPath(diagonalRoad, paint)

        paint.strokeWidth = 1f
        paint.color = Color.rgb(226, 228, 213)
        paint.pathEffect = DashPathEffect(floatArrayOf(5f, 6f), 0f)
        canvas.drawPath(diagonalRoad, paint)
        paint.pathEffect = null
    }

    private fun drawMapLabels(canvas: Canvas) {
        text(canvas, "桂 花 路", 150f, 102f, 9f, secondary)
        text(canvas, "云 栖 路", 229f, 217f, 9f, secondary)
        text(canvas, "湖畔公园", 259f, 76f, 8f, secondary)
        text(canvas, "青禾街区", 42f, 195f, 8f, secondary)

        canvas.save()
        canvas.rotate(-61f, 187f, 143f)
        text(canvas, "文 三 路", 187f, 143f, 8f, secondary)
        canvas.restore()
    }

    private fun drawRoute(canvas: Canvas) {
        resetPaint()
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND

        paint.color = Color.WHITE
        paint.strokeWidth = 9f
        canvas.drawPath(routePath, paint)

        paint.color = Color.rgb(138, 171, 141)
        paint.strokeWidth = 4f
        paint.pathEffect = DashPathEffect(floatArrayOf(5f, 6f), 0f)
        canvas.drawPath(traveledPath, paint)

        paint.pathEffect = null
        paint.color = primary
        paint.strokeWidth = 5f
        canvas.drawPath(remainingPath, paint)
    }

    private fun drawPlaceMarker(
        canvas: Canvas,
        x: Float,
        y: Float,
        symbol: String,
        label: String,
        isHome: Boolean
    ) {
        resetPaint()
        paint.color = Color.argb(20, 36, 89, 75)
        canvas.drawOval(x - 15f, y + 9f, x + 15f, y + 17f, paint)

        val pin = Path().apply {
            moveTo(x - 6f, y + 4f)
            lineTo(x, y + 17f)
            lineTo(x + 6f, y + 4f)
            close()
        }

        paint.color = if (isHome) primary else Color.WHITE
        canvas.drawPath(pin, paint)
        canvas.drawCircle(x, y, 14f, paint)

        if (isHome) {
            text(canvas, symbol, x, y + 4f, 12f, Color.WHITE, true)
        } else {
            paint.style = Paint.Style.STROKE
            paint.color = primary
            paint.strokeWidth = 2f
            canvas.drawCircle(x, y, 13f, paint)
            text(canvas, symbol, x, y + 4f, 12f, primary, true)
        }

        resetPaint()
        paint.color = Color.WHITE
        val halfWidth = if (isHome) 31f else 33f
        canvas.drawRoundRect(
            x - halfWidth,
            y - 43f,
            x + halfWidth,
            y - 22f,
            7f,
            7f,
            paint
        )
        text(canvas, label, x, y - 29f, 10f, primary, true)
    }

    private fun drawRider(canvas: Canvas) {
        val x = riderPosition[0]
        val y = riderPosition[1]

        resetPaint()
        paint.color = primary
        paint.alpha = ((1f - pulse) * 38).toInt()
        canvas.drawCircle(x, y, 23f + pulse * 17f, paint)

        paint.alpha = 255
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, 21f, paint)

        paint.color = primary
        canvas.drawCircle(x, y, 18f, paint)

        paint.color = Color.rgb(233, 236, 201)
        canvas.drawCircle(x, y, 15f, paint)

        canvas.save()
        val clip = Path().apply {
            addCircle(x, y, 15f, Path.Direction.CW)
        }
        canvas.clipPath(clip)

        riderDrawable?.setBounds(
            (x - 16f).toInt(),
            (y - 16f).toInt(),
            (x + 16f).toInt(),
            (y + 16f).toInt()
        )
        riderDrawable?.draw(canvas)
        canvas.restore()

        resetPaint()
        paint.color = primary
        canvas.drawRoundRect(
            x - 30f,
            y + 25f,
            x + 30f,
            y + 45f,
            10f,
            10f,
            paint
        )
        text(canvas, "正在配送", x, y + 39f, 9f, Color.WHITE, true)
    }

    private fun drawDeliveredHalo(canvas: Canvas) {
        resetPaint()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.argb(80, 36, 89, 75)
        canvas.drawCircle(278f, 111f, 23f, paint)
    }

    private fun text(
        canvas: Canvas,
        value: String,
        x: Float,
        baseline: Float,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) {
        resetPaint()
        paint.color = color
        paint.textSize = size
        paint.textAlign = Paint.Align.CENTER
        paint.isFakeBoldText = bold
        canvas.drawText(value, x, baseline, paint)
    }

    private fun resetPaint() {
        paint.reset()
        paint.isAntiAlias = true
        paint.style = Paint.Style.FILL
    }
}
