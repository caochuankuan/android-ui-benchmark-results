package com.example.wealth

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val d = resources.displayMetrics.density
    private val sp = resources.displayMetrics.scaledDensity

    private var values: List<Float> = emptyList()
    private var labels: List<String> = emptyList()
    private var animProgress = 0f
    private var selectedIndex = -1
    private var animator: ValueAnimator? = null

    /** 脱敏开关：为 true 时触摸气泡中的金额显示为 **** */
    var maskValues = false
        set(value) {
            field = value
            invalidate()
        }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f * d
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.parseColor("#EAC57E")
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * d
        color = Color.parseColor("#223049")
        pathEffect = DashPathEffect(floatArrayOf(4f * d, 4f * d), 0f)
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 10f * sp
        color = Color.parseColor("#5C6780")
        textAlign = Paint.Align.CENTER
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#EAC57E")
    }

    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#33EAC57E")
    }

    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * d
        color = Color.parseColor("#80EAC57E")
        pathEffect = DashPathEffect(floatArrayOf(3f * d, 3f * d), 0f)
    }

    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#2A3550")
    }

    private val bubbleStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * d
        color = Color.parseColor("#4DEAC57E")
    }

    private val bubbleTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 10f * sp
        color = Color.parseColor("#F4F7FC")
        textAlign = Paint.Align.CENTER
    }

    private val linePath = Path()
    private val fillPath = Path()
    private val bubbleRect = RectF()

    private val padL = 10f * d
    private val padR = 10f * d
    private val padT = 30f * d
    private val padB = 22f * d

    fun setData(newValues: List<Float>, newLabels: List<String>) {
        values = newValues
        labels = newLabels
        selectedIndex = -1
        animator?.cancel()
        animProgress = 0f
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 650L
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                animProgress = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.size < 2 || width == 0 || height == 0) return

        val plotLeft = padL
        val plotRight = width - padR
        val plotTop = padT
        val plotBottom = height - padB
        val plotW = plotRight - plotLeft
        val plotH = plotBottom - plotTop

        var minV = values.min()
        var maxV = values.max()
        if (abs(maxV - minV) < 0.0001f) {
            maxV += 1f
            minV -= 1f
        }
        val rangePad = (maxV - minV) * 0.18f
        minV -= rangePad
        maxV += rangePad

        val stepX = plotW / (values.size - 1)
        val xs = FloatArray(values.size) { plotLeft + it * stepX }
        val ys = FloatArray(values.size) {
            plotBottom - (values[it] - minV) / (maxV - minV) * plotH
        }

        // 网格
        canvas.drawLine(plotLeft, plotTop, plotRight, plotTop, gridPaint)
        canvas.drawLine(plotLeft, (plotTop + plotBottom) / 2f, plotRight, (plotTop + plotBottom) / 2f, gridPaint)
        canvas.drawLine(plotLeft, plotBottom, plotRight, plotBottom, gridPaint)

        // 平滑曲线
        linePath.reset()
        linePath.moveTo(xs[0], ys[0])
        for (i in 1 until values.size) {
            val midX = (xs[i - 1] + xs[i]) / 2f
            linePath.cubicTo(midX, ys[i - 1], midX, ys[i], xs[i], ys[i])
        }
        fillPath.set(linePath)
        fillPath.lineTo(xs.last(), plotBottom)
        fillPath.lineTo(xs.first(), plotBottom)
        fillPath.close()

        fillPaint.shader = LinearGradient(
            0f, plotTop, 0f, plotBottom,
            Color.parseColor("#59EAC57E"), Color.parseColor("#00EAC57E"),
            Shader.TileMode.CLAMP
        )

        // 入场动画：横向裁剪揭示
        canvas.save()
        canvas.clipRect(0f, 0f, width * animProgress, height.toFloat())
        canvas.drawPath(fillPath, fillPaint)
        canvas.drawPath(linePath, linePaint)
        if (animProgress > 0.98f && selectedIndex == -1) {
            canvas.drawCircle(xs.last(), ys.last(), 7f * d, haloPaint)
            canvas.drawCircle(xs.last(), ys.last(), 3.2f * d, dotPaint)
        }
        canvas.restore()

        // 横轴标签
        val labelIndices: List<Int> = if (values.size <= 7) {
            values.indices.toList()
        } else {
            val n = values.size - 1
            listOf(0, n / 4, n / 2, n * 3 / 4, n)
        }
        for (i in labelIndices) {
            if (i >= labels.size) continue
            labelPaint.textAlign = when (i) {
                0 -> Paint.Align.LEFT
                values.size - 1 -> Paint.Align.RIGHT
                else -> Paint.Align.CENTER
            }
            canvas.drawText(labels[i], xs[i], height - 6f * d, labelPaint)
        }
        labelPaint.textAlign = Paint.Align.CENTER

        // 触摸选中：辅助线 + 高亮点 + 气泡
        if (selectedIndex in values.indices && animProgress > 0.98f) {
            val sx = xs[selectedIndex]
            val sy = ys[selectedIndex]
            canvas.drawLine(sx, plotTop, sx, plotBottom, guidePaint)
            canvas.drawCircle(sx, sy, 8f * d, haloPaint)
            canvas.drawCircle(sx, sy, 3.6f * d, dotPaint)

            val v = values[selectedIndex]
            val valueText = if (maskValues) "****"
            else (if (v >= 0) "+" else "") + String.format(Locale.CHINA, "%.2f", v)
            val text = "${labels.getOrElse(selectedIndex) { "" }}  $valueText"
            val tw = bubbleTextPaint.measureText(text)
            val bw = tw + 16f * d
            val bh = 22f * d
            var bx = sx - bw / 2f
            bx = bx.coerceIn(2f * d, width - bw - 2f * d)
            val by = (sy - bh - 10f * d).coerceAtLeast(2f * d)
            bubbleRect.set(bx, by, bx + bw, by + bh)
            canvas.drawRoundRect(bubbleRect, 7f * d, 7f * d, bubblePaint)
            canvas.drawRoundRect(bubbleRect, 7f * d, 7f * d, bubbleStrokePaint)
            val fm = bubbleTextPaint.fontMetrics
            canvas.drawText(text, bx + bw / 2f, by + bh / 2f - (fm.ascent + fm.descent) / 2f, bubbleTextPaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (values.size < 2) return super.onTouchEvent(event)
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val plotW = width - padL - padR
                val stepX = plotW / (values.size - 1)
                val idx = ((event.x - padL) / stepX).roundToInt().coerceIn(0, values.size - 1)
                if (idx != selectedIndex) {
                    selectedIndex = idx
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}
