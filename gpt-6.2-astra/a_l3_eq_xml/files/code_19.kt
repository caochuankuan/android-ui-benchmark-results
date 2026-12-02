package com.example.equalizer

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.*

abstract class PaintedControl(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    protected val density = resources.displayMetrics.density
    protected val pen = Paint(Paint.ANTI_ALIAS_FLAG)
    protected val w get() = width / density
    protected fun color(id: Int) = context.getColor(id)
    protected fun fill(id: Int) {
        pen.style = Paint.Style.FILL
        pen.color = color(id)
    }
    protected fun label(c: Canvas, text: String, x: Float, y: Float, sp: Float, bold: Boolean = false) {
        fill(R.color.ink)
        pen.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        pen.textSize = sp * resources.displayMetrics.scaledDensity / density
        pen.textAlign = Paint.Align.CENTER
        c.drawText(text, x, y - (pen.ascent() + pen.descent()) / 2f, pen)
    }
    final override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.scale(density, density)
        paintControl(canvas)
        canvas.restore()
    }
    protected abstract fun paintControl(c: Canvas)
    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}

class BandPanel(context: Context, attrs: AttributeSet?) : PaintedControl(context, attrs) {
    var preset = "POP"
    var gains = intArrayOf(-1, 2, 4, 5, 5, 3, 1, 0, 2, 4)
    var page = 0
    var onEdit: () -> Unit = {}
    private val hz = listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz",
        "1kHz", "2kHz", "4kHz", "8kHz", "16kHz")
    private val flower = context.getDrawable(R.drawable.thumb_flower)!!
    private val step get() = (w - 16f) / 5f
    private var active = -1
    init { isClickable = true }
    fun flip() {
        page = 1 - page
        invalidate()
    }
    override fun paintControl(c: Canvas) {
        val mid = w / 2
        val pill = max(27f, preset.length * 4.5f + 10f)
        fill(R.color.label_fill)
        c.drawRoundRect(mid-pill, 16f, mid+pill, 46f, 15f, 15f, pen)
        label(c, preset, mid, 31f, 14f, true)
        for (i in 0 until 5) {
            val x = 8f + step * (i + 0.5f)
            val index = page * 5 + i
            val v = gains[index]
            val top = 155f - v * 4.15f
            fill(R.color.badge)
            c.drawCircle(x, 72f, 15f, pen)
            label(c, if (v > 0) "+$v" else "$v", x, 72f, 10f, true)
            fill(R.color.track)
            c.drawRoundRect(x-15.5f, 93f, x+15.5f, 247f, 16f, 16f, pen)
            fill(R.color.purple)
            c.drawRoundRect(x-15.5f, top, x+15.5f, 247f, 16f, 16f, pen)
            c.save()
            c.translate(x - 8f, top + 7.5f)
            flower.setBounds(0, 0, 16, 16)
            flower.draw(c)
            c.restore()
            label(c, hz[index], x, 260f, 10f)
        }
        for (i in 0..1) {
            fill(if (page == i) R.color.purple else R.color.track)
            c.drawCircle(mid - 6f + i*13f, 285f, if (page == i) 4f else 3f, pen)
        }
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (!isEnabled) return false
        val x = e.x / density
        val y = e.y / density
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (y >= 270f) { active = -2; return true }
                if (y !in 90f..250f) return false
                active = page * 5 + ((x - 8f) / step).toInt().coerceIn(0, 4)
                parent.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_UP -> {
                if (active == -2 && y >= 270f) flip()
                active = -1
                parent.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                active = -1
                parent.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        if (active >= 0) {
            val value = ((170.5f-y)/4.15f).roundToInt().coerceIn(-15, 15)
            if (gains[active] != value) {
                gains[active] = value
                preset = "CUSTOM"
                onEdit()
                invalidate()
            }
        }
        return true
    }
}

class EffectDial(context: Context, attrs: AttributeSet?) : PaintedControl(context, attrs) {
    var value = 29
    var engaged = true
    var onValue: (Int) -> Unit = {}
    private val path = Path()
    private var initialY = 0f
    private var initialValue = 0
    init { isClickable = true }
    override fun paintControl(c: Canvas) {
        val x = w / 2
        val y = 50f
        val r = 43.5f
        fill(R.color.track)
        pen.style = Paint.Style.STROKE
        pen.strokeWidth = 3f
        pen.strokeCap = Paint.Cap.ROUND
        c.drawArc(x-r, y-r, x+r, y+r, 136f, 268f, false, pen)
        val fraction = if (engaged) value / 100f else 0f
        pen.color = color(if (engaged) R.color.purple else R.color.muted)
        path.reset()
        var endX = x
        var endY = y
        for (i in 0..120) {
            val t = i / 120.0
            val angle = Math.toRadians(136.0 + 268 * fraction * t)
            val radius = r + 2.1 * sin(2 * PI * t * fraction * 15) * sin(PI * t)
            endX = x + (cos(angle) * radius).toFloat()
            endY = y + (sin(angle) * radius).toFloat()
            if (i == 0) path.moveTo(endX, endY) else path.lineTo(endX, endY)
        }
        c.drawPath(path, pen)
        pen.style = Paint.Style.FILL
        c.drawCircle(endX, endY, 6.3f, pen)
        label(c, "${if (engaged) value else 0}%", x, y, 16f)
    }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (!isEnabled || !engaged) return false
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                initialY = e.y
                initialValue = value
                parent.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_MOVE -> {
                value = (initialValue + (initialY-e.y)/density).roundToInt().coerceIn(0, 100)
                onValue(value)
                invalidate()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent.requestDisallowInterceptTouchEvent(false)
                if (e.actionMasked == MotionEvent.ACTION_UP) performClick()
            }
        }
        return true
    }
}
