package com.example.equalizer.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.equalizer.R
import kotlin.math.roundToInt

class VerticalEqSliderView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var minValue: Int = -10
    var maxValue: Int = 10

    var value: Int = 3
        set(newValue) {
            val clamped = newValue.coerceIn(minValue, maxValue)
            if (field != clamped) {
                field = clamped
                invalidate()
            }
        }

    var onValueChangedListener: ((Int) -> Unit)? = null

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.slider_track_inactive)
        style = Paint.Style.FILL
    }

    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.purple_primary)
        style = Paint.Style.FILL
    }

    private val trackRect = RectF()
    private val activeRect = RectF()
    private val thumbDrawable: Drawable? =
        ContextCompat.getDrawable(context, R.drawable.ic_thumb_scallop)

    private val thumbSizePx = (20f * resources.displayMetrics.density).roundToInt()

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        activePaint.color = ContextCompat.getColor(
            context,
            if (enabled) R.color.purple_primary else R.color.purple_primary_disabled
        )
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cornerRadius = w / 2f

        // 1. 绘制底层圆角轨道
        trackRect.set(0f, 0f, w, h)
        canvas.drawRoundRect(trackRect, cornerRadius, cornerRadius, trackPaint)

        // 2. 计算激活条高度（保留顶部胶囊最小高度以容纳白色徽标）
        val fraction = (value - minValue).toFloat() / (maxValue - minValue).toFloat()
        val minFillHeight = w
        val usableRange = (h - minFillHeight).coerceAtLeast(0f)
        val activeHeight = minFillHeight + usableRange * fraction
        val activeTop = h - activeHeight

        // 3. 绘制紫色激活填充条
        activeRect.set(0f, activeTop, w, h)
        canvas.drawRoundRect(activeRect, cornerRadius, cornerRadius, activePaint)

        // 4. 在激活条顶部圆帽内绘制白色花瓣徽标
        thumbDrawable?.let { drawable ->
            val centerX = (w / 2f).roundToInt()
            val centerY = (activeTop + cornerRadius).roundToInt()
            val half = thumbSizePx / 2
            drawable.setBounds(centerX - half, centerY - half, centerX + half, centerY + half)
            drawable.draw(canvas)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                updateValueFromTouch(event.y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                updateValueFromTouch(event.y)
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                performClick()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    private fun updateValueFromTouch(touchY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (h <= w) return
        val topLimit = w / 2f
        val bottomLimit = h - w / 2f
        val clampedY = touchY.coerceIn(topLimit, bottomLimit)
        val fraction = 1f - ((clampedY - topLimit) / (bottomLimit - topLimit))
        val newValue = (minValue + fraction * (maxValue - minValue)).roundToInt()
        if (newValue != value) {
            value = newValue
            onValueChangedListener?.invoke(value)
        }
    }
}
