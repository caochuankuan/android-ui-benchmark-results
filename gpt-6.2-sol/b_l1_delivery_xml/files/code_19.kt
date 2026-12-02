package com.example.deliverytrack

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelTypeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val mapGradient = LinearGradient(
        0f, 0f, MAP_WIDTH, MAP_HEIGHT,
        context.getColor(R.color.map_base), context.getColor(R.color.map_end),
        Shader.TileMode.CLAMP
    )
    private val white = context.getColor(R.color.surface)
    private val brand = context.getColor(R.color.brand)
    private val pending = context.getColor(R.color.map_route_pending)
    private val ink = context.getColor(R.color.ink)
    private val muted = context.getColor(R.color.secondary)
    private val park = context.getColor(R.color.map_park)
    private val water = context.getColor(R.color.map_water)
    private val block = context.getColor(R.color.map_block)
    private val roadEdge = context.getColor(R.color.map_road_edge)
    private val destination = context.getColor(R.color.eta)

    private val river = Path().apply {
        moveTo(251f, -23f)
        cubicTo(245f, 39f, 213f, 58f, 226f, 108f)
        cubicTo(238f, 154f, 285f, 163f, 274f, 239f)
    }

    private val route = Path().apply {
        moveTo(44f, 151f)
        cubicTo(72f, 151f, 95f, 147f, 113f, 132f)
        cubicTo(138f, 111f, 138f, 85f, 169f, 83f)
        cubicTo(207f, 80f, 226f, 111f, 258f, 100f)
        cubicTo(280f, 92f, 282f, 62f, 311f, 61f)
    }

    private val sideRoads = Path().apply {
        moveTo(-15f, 87f)
        cubicTo(77f, 105f, 109f, 66f, 188f, 39f)
        cubicTo(240f, 21f, 292f, 29f, 373f, 42f)
        moveTo(-12f, 191f)
        cubicTo(74f, 185f, 113f, 193f, 171f, 170f)
        cubicTo(241f, 140f, 301f, 163f, 372f, 125f)
        moveTo(83f, -12f)
        cubicTo(75f, 36f, 96f, 64f, 96f, 93f)
        cubicTo(95f, 135f, 69f, 170f, 70f, 229f)
        moveTo(154f, -12f)
        cubicTo(163f, 23f, 164f, 47f, 153f, 72f)
        cubicTo(139f, 110f, 149f, 153f, 183f, 226f)
        moveTo(328f, -10f)
        cubicTo(320f, 35f, 297f, 77f, 314f, 110f)
        cubicTo(332f, 145f, 333f, 177f, 324f, 229f)
        moveTo(15f, 101f)
        cubicTo(37f, 125f, 22f, 169f, 26f, 221f)
        moveTo(187f, 123f)
        cubicTo(196f, 150f, 210f, 189f, 224f, 220f)
    }

    private val localRoad = Path().apply {
        moveTo(-14f, 156f)
        quadTo(18f, 153f, 44f, 151f)
        addPath(route)
        moveTo(311f, 61f)
        quadTo(335f, 64f, 373f, 78f)
    }

    private val buildings = arrayOf(
        floatArrayOf(108f, 17f, 136f, 31f),
        floatArrayOf(105f, 39f, 126f, 51f),
        floatArrayOf(166f, 51f, 196f, 64f),
        floatArrayOf(176f, 108f, 201f, 121f),
        floatArrayOf(158f, 126f, 174f, 145f),
        floatArrayOf(104f, 159f, 132f, 174f),
        floatArrayOf(91f, 193f, 120f, 207f),
        floatArrayOf(286f, 118f, 306f, 131f),
        floatArrayOf(298f, 165f, 317f, 181f),
        floatArrayOf(336f, 91f, 354f, 106f),
        floatArrayOf(336f, 176f, 357f, 193f)
    )

    private val routeMeasure = PathMeasure(route, false)
    private val coveredRoute = Path()
    private val riderPosition = FloatArray(2)
    private var travel = 0.52f
    private var drawRider = true

    fun update(progress: Float, showRider: Boolean) {
        val next = progress.coerceIn(0f, 1f)
        if (next == travel && showRider == drawRider) return
        travel = next
        drawRider = showRider
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        val sx = width / MAP_WIDTH
        val sy = height / MAP_HEIGHT
        // 街道填满容器，标记独立缩放，宽屏时仍保持圆形。
        val markerScale = minOf(sx, sy)
        canvas.save()
        canvas.scale(sx, sy)
        fill(white)
        paint.shader = mapGradient
        canvas.drawRect(0f, 0f, MAP_WIDTH, MAP_HEIGHT, paint)
        paint.shader = null

        fill(park)
        canvas.drawRoundRect(6f, 33f, 69f, 77f, 11f, 11f, paint)
        canvas.drawRoundRect(35f, 101f, 78f, 130f, 9f, 9f, paint)
        canvas.drawRoundRect(280f, 188f, 317f, 218f, 9f, 9f, paint)
        fill(block)
        buildings.forEach { rect ->
            canvas.drawRoundRect(rect[0], rect[1], rect[2], rect[3], 3f, 3f, paint)
        }

        stroke(canvas, river, water, 25f)
        stroke(canvas, sideRoads, roadEdge, 10f)
        stroke(canvas, sideRoads, white, 8f)
        stroke(canvas, localRoad, roadEdge, 14f)
        stroke(canvas, localRoad, white, 12f)
        label(canvas, "梧桐公园", 14f, 60f, muted, 10f)
        label(canvas, "春溪路", 111f, 202f, muted, 10f)

        stroke(canvas, route, pending, 5f)
        val distance = routeMeasure.length * travel
        coveredRoute.rewind()
        if (routeMeasure.getSegment(0f, distance, coveredRoute, true)) {
            stroke(canvas, coveredRoute, brand, 5f)
        }
        canvas.restore()

        marker(canvas, 44f * sx, 151f * sy, markerScale, brand, "店", "禾日小馆", false)
        marker(canvas, 311f * sx, 61f * sy, markerScale, destination, "家", "梧桐里", true)
        if (drawRider && routeMeasure.getPosTan(distance, riderPosition, null)) {
            rider(canvas, riderPosition[0] * sx, riderPosition[1] * sy, markerScale)
        }
    }

    private fun marker(
        canvas: Canvas,
        x: Float,
        y: Float,
        scale: Float,
        accent: Int,
        glyph: String,
        name: String,
        labelAbove: Boolean
    ) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(scale, scale)

        fill(white)
        canvas.drawCircle(0f, 0f, 12f, paint)
        fill(accent)
        canvas.drawCircle(0f, 0f, 9.5f, paint)
        label(canvas, glyph, -5f, 3.8f, white, 10f)

        paint.typeface = labelTypeface
        paint.textSize = 10f
        val nameWidth = paint.measureText(name)
        val top = if (labelAbove) -35f else 15f
        fill(white)
        canvas.drawRoundRect(-nameWidth / 2 - 7f, top, nameWidth / 2 + 7f, top + 18f, 5f, 5f, paint)
        label(canvas, name, -nameWidth / 2, top + 12.5f, ink, 10f)
        canvas.restore()
    }

    private fun rider(canvas: Canvas, x: Float, y: Float, scale: Float) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(scale, scale)

        fill(Color.argb(48, 8, 114, 90))
        canvas.drawCircle(0f, 0f, 20f, paint)
        fill(white)
        canvas.drawCircle(0f, 0f, 15f, paint)
        fill(brand)
        canvas.drawCircle(0f, 0f, 12.5f, paint)

        paint.style = Paint.Style.STROKE
        paint.color = white
        paint.strokeWidth = 1.35f
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawCircle(-5.4f, 3f, 2.5f, paint)
        canvas.drawCircle(5.4f, 3f, 2.5f, paint)
        canvas.drawLine(-5.4f, 3f, -1.6f, -2f, paint)
        canvas.drawLine(-1.6f, -2f, 2f, 3f, paint)
        canvas.drawLine(2f, 3f, -5.4f, 3f, paint)
        canvas.drawLine(2f, 3f, 4f, -4f, paint)
        canvas.drawLine(4f, -4f, 6f, -4f, paint)
        canvas.drawLine(4f, -4f, 5.4f, 3f, paint)
        canvas.drawLine(-3.2f, -2f, -0.5f, -2f, paint)
        canvas.restore()
    }

    private fun fill(color: Int) {
        paint.style = Paint.Style.FILL
        paint.color = color
    }

    private fun stroke(canvas: Canvas, path: Path, color: Int, width: Float) {
        paint.style = Paint.Style.STROKE
        paint.color = color
        paint.strokeWidth = width
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        canvas.drawPath(path, paint)
    }

    private fun label(canvas: Canvas, text: String, x: Float, y: Float, color: Int, size: Float) {
        fill(color)
        paint.typeface = labelTypeface
        paint.textSize = size
        canvas.drawText(text, x, y, paint)
    }

    private companion object {
        const val MAP_WIDTH = 360f
        const val MAP_HEIGHT = 216f
    }
}
