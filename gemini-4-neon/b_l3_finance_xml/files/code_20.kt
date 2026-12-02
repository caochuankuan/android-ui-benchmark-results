package com.example.wealthdashboard.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import com.example.wealthdashboard.R
import kotlin.math.min

data class AssetSlice(
    val label: String,
    val amount: Double,
    val ratio: Float,
    @ColorInt val color: Int
)

class AssetDonutChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var slices: List<AssetSlice> = listOf(
        AssetSlice("现金管理", 85000.0, 0.231f, ContextCompat.getColor(context, R.color.asset_cash)),
        AssetSlice("稳健固收", 145200.0, 0.394f, ContextCompat.getColor(context, R.color.asset_fixed)),
        AssetSlice("进取权益", 138220.5, 0.375f, ContextCompat.getColor(context, R.color.asset_equity))
    )

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density
    private fun sp(v: Float): Float = v * resources.displayMetrics.scaledDensity

    private val strokeWidthPx = dp(16f)
    private val arcRect = RectF()

    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
        strokeCap = Paint.Cap.BUTT
    }

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.bg_segment)
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
    }

    private val centerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_primary)
        textSize = sp(14f)
        isFakeBoldText = true
        textAlign = Paint.Align.CENTER
    }

    private val centerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.text_tertiary)
        textSize = sp(11f)
        textAlign = Paint.Align.CENTER
    }

    fun setSlices(newSlices: List<AssetSlice>) {
        slices = newSlices
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        if (size <= 0f) return

        val inset = strokeWidthPx / 2f + dp(4f)
        val left = (width - size) / 2f + inset
        val top = (height - size) / 2f + inset
        val right = (width + size) / 2f - inset
        val bottom = (height + size) / 2f - inset
        arcRect.set(left, top, right, bottom)

        // 底环
        canvas.drawOval(arcRect, trackPaint)

        // 分段圆弧（带微小间隙提升精致度）
        val totalRatio = slices.sumOf { it.ratio.toDouble() }.toFloat().coerceAtLeast(0.001f)
        val gapAngle = 2.6f
        var startAngle = -90f

        slices.forEach { slice ->
            val rawSweep = (slice.ratio / totalRatio) * 360f
            val sweepAngle = (rawSweep - gapAngle).coerceAtLeast(1f)
            arcPaint.color = slice.color
            canvas.drawArc(arcRect, startAngle, sweepAngle, false, arcPaint)
            startAngle += rawSweep
        }

        // 中心文案
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawText("${slices.size}大类", cx, cy - dp(2f), centerTitlePaint)
        canvas.drawText("资产配置", cx, cy + dp(14f), centerSubPaint)
    }
}
