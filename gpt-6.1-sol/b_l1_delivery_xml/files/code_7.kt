package com.example.deliverytracking

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.deliverytracking.databinding.ActivityMainBinding

data class FoodItem(
    val name: String,
    val specification: String,
    val quantity: Int,
    val price: Double,
    val color: Int
)

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var tipped = false
    private var feesExpanded = false

    private val items = listOf(
        FoodItem("招牌红烧牛肉饭", "微辣 · 米饭", 1, 26.0, Color.rgb(225, 153, 91)),
        FoodItem("香煎鸡腿排", "黑椒风味", 1, 16.0, Color.rgb(193, 126, 83)),
        FoodItem("清爽时蔬", "当季蔬菜", 1, 7.0, Color.rgb(118, 166, 112)),
        FoodItem("桂花酸梅汤", "常温 · 300ml", 1, 4.0, Color.rgb(164, 102, 103))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderProgress()
        renderFoodItems()
        bindInteractions()
    }

    private fun renderProgress() {
        val labels = listOf("已下单", "商家备餐", "配送中", "已送达")
        labels.forEachIndexed { index, label ->
            val column = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, dp(38), 1f)
            }
            val dot = TextView(this).apply {
                text = if (index < 3) "✓" else "4"
                gravity = Gravity.CENTER
                textSize = 10f
                setTextColor(Color.WHITE)
                background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    setColor(color(if (index < 3) R.color.green else R.color.line))
                }
                layoutParams = LinearLayout.LayoutParams(dp(20), dp(20))
            }
            val text = TextView(this).apply {
                this.text = label
                textSize = 10f
                setTextColor(color(if (index < 3) R.color.green else R.color.muted))
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, 0)
            }
            column.addView(dot)
            column.addView(text)
            binding.progressSteps.addView(column)
        }
    }

    private fun renderFoodItems() {
        items.forEach { item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(8), 0, dp(8))
            }
            val thumb = TextView(this).apply {
                text = "食"
                gravity = Gravity.CENTER
                textSize = 13f
                setTextColor(Color.WHITE)
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(item.color)
                    cornerRadius = dp(10).toFloat()
                }
                layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            }
            val description = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(10), 0, dp(8), 0)
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
            }
            description.addView(TextView(this).apply {
                text = item.name
                textSize = 13f
                setTextColor(color(R.color.ink))
            })
            description.addView(TextView(this).apply {
                text = item.specification
                textSize = 11f
                setTextColor(color(R.color.muted))
                setPadding(0, dp(4), 0, 0)
            })
            val amount = TextView(this).apply {
                text = "×${item.quantity}    ¥${"%.2f".format(item.price)}"
                textSize = 12f
                setTextColor(color(R.color.ink))
            }
            row.addView(thumb)
            row.addView(description)
            row.addView(amount)
            binding.foodList.addView(row)
        }
    }

    private fun bindInteractions() {
        binding.contactButton.setOnClickListener {
            Toast.makeText(this, "正在为你联系林师傅", Toast.LENGTH_SHORT).show()
        }
        binding.tipButton.setOnClickListener {
            tipped = !tipped
            binding.tipButton.text = if (tipped) "♥  已打赏" else "♡  打赏骑手"
            Toast.makeText(
                this,
                if (tipped) "感谢你的心意" else "已取消打赏",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.feeToggle.setOnClickListener {
            feesExpanded = !feesExpanded
            binding.feeDetails.visibility = if (feesExpanded) View.VISIBLE else View.GONE
            binding.feeToggle.text = if (feesExpanded) "费用明细   ⌃" else "费用明细   ⌄"
        }
    }

    private fun color(id: Int) = ContextCompat.getColor(this, id)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

class TrackingMapView(context: Context, attrs: android.util.AttributeSet? = null) :
    View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        paint.color = Color.rgb(232, 239, 231)
        canvas.drawRect(0f, 0f, w, h, paint)

        paint.color = Color.rgb(213, 231, 212)
        canvas.drawRoundRect(RectF(w * 0.02f, h * 0.12f, w * 0.29f, h * 0.39f), 24f, 24f, paint)
        canvas.drawRoundRect(RectF(w * 0.69f, h * 0.64f, w * 0.97f, h * 0.94f), 28f, 28f, paint)

        paint.color = Color.rgb(213, 233, 231)
        canvas.drawRoundRect(RectF(w * 0.76f, h * 0.08f, w * 1.08f, h * 0.27f), 28f, 28f, paint)

        paint.color = Color.rgb(216, 226, 215)
        val roads = listOf(
            RectF(-w * .1f, h * .47f, w * 1.1f, h * .55f),
            RectF(w * .38f, -h * .1f, w * .45f, h * 1.1f),
            RectF(w * .73f, -h * .1f, w * .80f, h * 1.1f)
        )
        roads.forEach { canvas.drawRect(it, paint) }

        paint.color = Color.rgb(250, 251, 248)
        roads.forEach {
            canvas.drawRect(
                it.left + dp(2), it.top + dp(2),
                it.right - dp(2), it.bottom - dp(2), paint
            )
        }

        paint.color = Color.rgb(250, 251, 248)
        val diagonal = Path().apply {
            moveTo(w * .05f, h * .79f)
            lineTo(w * .26f, h * .71f)
            lineTo(w * .57f, h * .82f)
            lineTo(w * .94f, h * .36f)
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(24).toFloat()
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawPath(diagonal, paint)

        paint.color = Color.rgb(216, 226, 215)
        paint.strokeWidth = dp(1).toFloat()
        canvas.drawPath(diagonal, paint)

        val route = Path().apply {
            moveTo(w * .17f, h * .73f)
            cubicTo(w * .36f, h * .48f, w * .57f, h * .91f, w * .82f, h * .40f)
        }
        paint.color = Color.rgb(242, 107, 79)
        paint.strokeWidth = dp(4).toFloat()
        paint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(dp(8).toFloat(), dp(6).toFloat()), 0f)
        canvas.drawPath(route, paint)
        paint.pathEffect = null
        paint.style = Paint.Style.FILL

        marker(canvas, w * .17f, h * .73f, Color.rgb(67, 135, 108), "店")
        marker(canvas, w * .82f, h * .40f, Color.rgb(242, 107, 79), "你")

        paint.color = Color.WHITE
        canvas.drawCircle(w * .52f, h * .67f, dp(13).toFloat(), paint)
        paint.color = Color.rgb(242, 107, 79)
        canvas.drawCircle(w * .52f, h * .67f, dp(8).toFloat(), paint)
        paint.color = Color.WHITE
        canvas.drawCircle(w * .52f, h * .67f, dp(3).toFloat(), paint)
    }

    private fun marker(canvas: Canvas, x: Float, y: Float, color: Int, label: String) {
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(17).toFloat(), paint)
        paint.color = color
        canvas.drawCircle(x, y, dp(13).toFloat(), paint)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = dp(10).toFloat()
        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
        canvas.drawText(label, x, y + dp(3).toFloat(), paint)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
