package com.example.assetdashboard

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class AssetDonutView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = minOf(width, height).toFloat()
        val stroke = size * 0.15f
        val rect = RectF(
            stroke,
            stroke,
            size - stroke,
            size - stroke
        )

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.strokeCap = Paint.Cap.BUTT

        paint.color = Color.rgb(37, 184, 154)
        canvas.drawArc(rect, -90f, 90f, false, paint)

        paint.color = Color.rgb(77, 137, 216)
        canvas.drawArc(rect, 0f, 162f, false, paint)

        paint.color = Color.rgb(239, 154, 85)
        canvas.drawArc(rect, 162f, 108f, false, paint)

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.rgb(22, 43, 58)
        paint.textSize = size * 0.16f
        canvas.drawText("¥28.6万", size / 2f, size / 2f + 5f, paint)

        paint.color = Color.rgb(113, 128, 140)
        paint.textSize = size * 0.085f
        canvas.drawText("总资产", size / 2f, size / 2f + 25f, paint)
    }
}
