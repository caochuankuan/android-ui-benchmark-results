package com.example.delivery

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.delivery.databinding.ActivityMainBinding
import com.example.delivery.databinding.ItemFoodBinding
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())
    private var remainingSeconds = 28 * 60
    private var feeExpanded = false
    private var tipped = false

    private val foods = listOf(
        Food("招牌牛肉面", "大份 / 加牛肉", 32.0, 1, "🍜"),
        Food("香煎鸡扒饭", "标准份 / 微辣", 22.0, 1, "🍛"),
        Food("酸梅汤", "冰镇 / 500ml", 8.0, 1, "🥤"),
        Food("凉拌海带丝", "小份", 6.0, 1, "🥗")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFoodList()
        setupInteractions()
        startCountdown()
    }

    private fun setupFoodList() {
        binding.foodList.removeAllViews()

        foods.forEach { food ->
            val itemBinding = ItemFoodBinding.inflate(
                layoutInflater,
                binding.foodList,
                false
            )

            itemBinding.foodThumb.text = food.emoji
            itemBinding.foodName.text = food.name
            itemBinding.foodSpec.text = food.spec
            itemBinding.foodPrice.text = "¥%.2f".format(food.price)
            itemBinding.foodCount.text = "×${food.count}"

            binding.foodList.addView(itemBinding.root)
        }
    }

    private fun setupInteractions() {
        binding.contactButton.setOnClickListener {
            Toast.makeText(
                this,
                "正在为你呼叫李师傅…",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.phoneButton.setOnClickListener {
            Toast.makeText(
                this,
                "骑手电话：138****2580",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.tipButton.setOnClickListener {
            tipped = !tipped

            if (tipped) {
                binding.tipButton.text = "已打赏 ¥2"
                Toast.makeText(this, "感谢你的支持 ❤️", Toast.LENGTH_SHORT).show()
            } else {
                binding.tipButton.text = "给个小费"
            }
        }

        binding.feeToggle.setOnClickListener {
            feeExpanded = !feeExpanded
            binding.feeDetail.isVisible = feeExpanded
            binding.feeToggle.text =
                if (feeExpanded) {
                    "费用明细                         收起⌃"
                } else {
                    "费用明细                         展开⌄"
                }
        }
    }

    private fun startCountdown() {
        handler.post(object : Runnable {
            override fun run() {
                val minutes = remainingSeconds / 60
                val seconds = remainingSeconds % 60

                binding.countdownText.text =
                    "约 %02d分%02d秒".format(minutes, seconds)

                if (remainingSeconds > 0) {
                    remainingSeconds--
                    handler.postDelayed(this, 1000L)
                } else {
                    binding.statusTitle.text = "即将送达"
                    binding.statusSubtitle.text = "骑手已到达附近，请准备收餐"
                }
            }
        })
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    data class Food(
        val name: String,
        val spec: String,
        val price: Double,
        val count: Int,
        val emoji: String
    )
}

class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: android.util.AttributeSet? = null
) : View(context, attrs) {

    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val thinRoadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(218, 231, 222)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 100, 56)
        style = Paint.Style.STROKE
        strokeWidth = 7f
        strokeCap = Paint.Cap.ROUND
    }

    private val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(125, 165, 140)
        textSize = 12f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()

        canvas.drawColor(Color.rgb(234, 245, 239))

        drawWater(canvas, width, height)
        drawBlocks(canvas, width, height)
        drawRoads(canvas, width, height)
        drawRoute(canvas, width, height)
        drawMarkers(canvas, width, height)
    }

    private fun drawWater(canvas: Canvas, width: Float, height: Float) {
        val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(221, 242, 246)
            style = Paint.Style.FILL
        }

        val waterPath = Path().apply {
            moveTo(width * 0.78f, 0f)
            cubicTo(
                width * 0.68f,
                height * 0.2f,
                width * 0.92f,
                height * 0.38f,
                width * 0.76f,
                height * 0.55f
            )
            cubicTo(
                width * 0.65f,
                height * 0.72f,
                width * 0.86f,
                height * 0.86f,
                width * 0.72f,
                height
            )
            lineTo(width, height)
            lineTo(width, 0f)
            close()
        }

        canvas.drawPath(waterPath, waterPaint)
    }

    private fun drawBlocks(canvas: Canvas, width: Float, height: Float) {
        val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(224, 240, 228)
            style = Paint.Style.FILL
        }

        val blocks = listOf(
            RectF(width * 0.02f, height * 0.20f, width * 0.25f, height * 0.40f),
            RectF(width * 0.08f, height * 0.57f, width * 0.31f, height * 0.82f),
            RectF(width * 0.36f, height * 0.10f, width * 0.57f, height * 0.27f),
            RectF(width * 0.40f, height * 0.62f, width * 0.61f, height * 0.90f)
        )

        blocks.forEach {
            canvas.drawRoundRect(it, 18f, 18f, blockPaint)
        }
    }

    private fun drawRoads(canvas: Canvas, width: Float, height: Float) {
        roadPaint.strokeWidth = 16f
        val mainRoads = listOf(
            Path().apply {
                moveTo(-20f, height * 0.78f)
                cubicTo(width * 0.25f, height * 0.61f, width * 0.52f, height * 0.70f, width + 20f, height * 0.30f)
            },
            Path().apply {
                moveTo(width * 0.15f, -20f)
                cubicTo(width * 0.28f, height * 0.25f, width * 0.35f, height * 0.62f, width * 0.18f, height + 20f)
            }
        )

        mainRoads.forEach { canvas.drawPath(it, roadPaint) }

        thinRoadPaint.strokeWidth = 5f
        val sideRoads = listOf(
            Path().apply {
                moveTo(width * 0.02f, height * 0.35f)
                lineTo(width * 0.64f, height * 0.12f)
            },
            Path().apply {
                moveTo(width * 0.30f, height * 0.02f)
                lineTo(width * 0.72f, height * 0.88f)
            },
            Path().apply {
                moveTo(width * 0.02f, height * 0.56f)
                lineTo(width * 0.65f, height * 0.48f)
            }
        )

        sideRoads.forEach { canvas.drawPath(it) }

        canvas.drawText("滨江路", width * 0.48f, height * 0.28f, labelPaint)
        canvas.drawText("幸福街", width * 0.12f, height * 0.48f, labelPaint)
    }

    private fun drawRoute(canvas: Canvas, width: Float, height: Float) {
        val route = Path().apply {
            moveTo(width * 0.16f, height * 0.27f)
            cubicTo(
                width * 0.30f,
                height * 0.44f,
                width * 0.48f,
                height * 0.50f,
                width * 0.74f,
                height * 0.73f
            )
        }

        canvas.drawPath(route, routePaint)

        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 2f
            pathEffect = android.graphics.DashPathEffect(floatArrayOf(7f, 8f), 0f)
        }

        canvas.drawPath(route, dashPaint)
    }

    private fun drawMarkers(canvas: Canvas, width: Float, height: Float) {
        drawPin(canvas, width * 0.16f, height * 0.27f, Color.rgb(255, 117, 63), "店")
        drawPin(canvas, width * 0.74f, height * 0.73f, Color.rgb(49, 123, 226), "我")

        val riderX = width * 0.47f
        val riderY = height * 0.49f

        markerPaint.color = Color.WHITE
        canvas.drawCircle(riderX, riderY, 19f, markerPaint)

