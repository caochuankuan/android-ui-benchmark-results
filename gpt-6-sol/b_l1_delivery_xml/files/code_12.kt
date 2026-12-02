package com.example.deliverytracking

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.deliverytracking.databinding.ActivityMainBinding
import com.example.deliverytracking.databinding.ItemFoodBinding
import java.util.Locale
import kotlin.math.pow

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private data class Food(
        val emoji: String,
        val name: String,
        val spec: String,
        val quantity: Int,
        val unitPrice: Int
    )

    private data class MockOrder(
        val store: String,
        val riderPhone: String,
        val foods: List<Food>,
        val deliveryFee: Int,
        val discount: Int
    )

    private val order = MockOrder(
        store = "禾木食堂 · 城南店",
        riderPhone = "13800138000",
        foods = listOf(
            Food("🍚", "招牌牛肉饭", "微辣 · 常规份", 1, 32),
            Food("🍜", "鲜虾云吞面", "清汤 · 常规份", 1, 28),
            Food("🥗", "时蔬沙拉", "油醋汁 · 单份", 1, 19),
            Food("🥤", "杨枝甘露", "少冰 · 中杯", 1, 16)
        ),
        deliveryFee = 5,
        discount = 8
    )

    private var stage = 2
    private var secondsRemaining = 18 * 60
    private var tipAmount = 0
    private var feesExpanded = false

    private val ticker = object : Runnable {
        override fun run() {
            if (stage != 3 && secondsRemaining > 0) {
                secondsRemaining--
                renderTimer()
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        savedInstanceState?.let {
            stage = it.getInt("stage", 2)
            secondsRemaining = it.getInt("secondsRemaining", 18 * 60)
            tipAmount = it.getInt("tipAmount", 0)
            feesExpanded = it.getBoolean("feesExpanded", false)
        }

        binding.storeName.text = order.store
        val rows = listOf(
            binding.rowFood1,
            binding.rowFood2,
            binding.rowFood3,
            binding.rowFood4
        )
        order.foods.zip(rows).forEach { (food, row) -> bindFood(row, food) }

        binding.backButton.setOnClickListener { finish() }
        binding.stageAction.setOnClickListener {
            stage = (stage + 1) % 4
            if (stage == 0) secondsRemaining = 18 * 60
            if (stage == 3) secondsRemaining = 0
            renderStatus()
        }
        binding.contactButton.setOnClickListener {
            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.riderPhone}"))
            try {
                startActivity(dial)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, "当前设备无法打开拨号界面", Toast.LENGTH_SHORT).show()
            }
        }
        binding.tipButton.setOnClickListener {
            tipAmount += 2
            renderFees()
            Toast.makeText(this, "已为骑手打赏 ¥2", Toast.LENGTH_SHORT).show()
        }
        binding.feeToggle.setOnClickListener {
            feesExpanded = !feesExpanded
            renderFees()
        }

        renderStatus()
        renderFees()
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(ticker)
        handler.postDelayed(ticker, 1000L)
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("stage", stage)
        outState.putInt("secondsRemaining", secondsRemaining)
        outState.putInt("tipAmount", tipAmount)
        outState.putBoolean("feesExpanded", feesExpanded)
        super.onSaveInstanceState(outState)
    }

    private fun bindFood(row: ItemFoodBinding, food: Food) {
        row.foodThumb.text = food.emoji
        row.foodName.text = food.name
        row.foodSpec.text = food.spec
        row.foodQuantity.text = "×${food.quantity}"
        row.foodPrice.text = money(food.unitPrice * food.quantity)
    }

    private fun renderStatus() {
        val titles = listOf("订单已下单", "商家备餐中", "骑手配送中", "订单已送达")
        val subtitles = listOf(
            "商家已收到订单",
            "商家正在准备你的餐品",
            "骑手正带着美味向你赶来",
            "餐品已送达，祝你用餐愉快"
        )
        binding.statusTitle.text = titles[stage]
        binding.statusSubtitle.text = subtitles[stage]

        val bars = listOf(
            binding.statusProgress1,
            binding.statusProgress2,
            binding.statusProgress3,
            binding.statusProgress4
        )
        val labels = listOf(
            binding.stageLabel1,
            binding.stageLabel2,
            binding.stageLabel3,
            binding.stageLabel4
        )
        bars.forEachIndexed { index, view ->
            view.setBackgroundResource(
                if (index <= stage) R.drawable.bg_progress_active
                else R.drawable.bg_progress_inactive
            )
        }
        labels.forEachIndexed { index, label ->
            label.setTextColor(
                ContextCompat.getColor(
                    this,
                    if (index <= stage) R.color.teal else R.color.text_secondary
                )
            )
        }
        binding.deliveryMap.riderProgress = when (stage) {
            0 -> 0f
            1 -> 0.12f
            2 -> 0.56f
            else -> 1f
        }
        renderTimer()
    }

    private fun renderTimer() {
        binding.timerText.text = String.format(
            Locale.CHINA,
            "%02d:%02d",
            secondsRemaining / 60,
            secondsRemaining % 60
        )
    }

    private fun renderFees() {
        val subtotal = order.foods.sumOf { it.quantity * it.unitPrice }
        binding.itemsFee.text = "餐品小计"
        binding.deliveryFee.text = "配送费"
        binding.discountFee.text = "优惠减免"
        binding.tipFee.text = "骑手打赏"

        // Fee rows use a right-aligned compound value without depending on text spacing.
        setFeeValue(binding.itemsFee, money(subtotal))
        setFeeValue(binding.deliveryFee, money(order.deliveryFee))
        setFeeValue(binding.discountFee, "-${money(order.discount)}")
        setFeeValue(binding.tipFee, money(tipAmount))

        binding.totalPrice.text =
            money(subtotal + order.deliveryFee - order.discount + tipAmount)
        binding.feeDetails.visibility = if (feesExpanded) View.VISIBLE else View.GONE
        binding.feeToggle.text = if (feesExpanded) "费用明细  ﹀ 收起" else "费用明细  ﹀"
        binding.feeToggle.contentDescription =
            if (feesExpanded) "收起费用明细" else "展开费用明细"
    }

    private fun setFeeValue(label: TextView, value: String) {
        label.text = "${label.text}    $value"
    }

    private fun money(amount: Int): String =
        String.format(Locale.CHINA, "¥%d.00", amount)
}

/**
 * A self-contained, asset-free preview map. The route and rider location share
 * the same cubic curve so stage changes keep the marker on the drawn path.
 */
class DeliveryMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var riderProgress: Float = 0.56f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val route = Path()

    private fun dp(value: Float): Float = value * resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.drawColor(ContextCompat.getColor(context, R.color.map_background))

        paint.style = Paint.Style.FILL
        paint.color = ContextCompat.getColor(context, R.color.map_block)
        val blocks = arrayOf(
            floatArrayOf(.02f, .08f, .20f, .25f),
            floatArrayOf(.29f, .03f, .48f, .23f),
            floatArrayOf(.56f, .08f, .84f, .23f),
            floatArrayOf(.05f, .35f, .24f, .52f),
            floatArrayOf(.39f, .31f, .57f, .52f),
            floatArrayOf(.72f, .40f, .96f, .61f),
            floatArrayOf(.06f, .76f, .31f, .94f),
            floatArrayOf(.45f, .76f, .66f, .95f),
            floatArrayOf(.76f, .77f, .96f, .96f)
        )
        blocks.forEach { block ->
            canvas.drawRoundRect(
                block[0] * w, block[1] * h,
                block[2] * w, block[3] * h,
                dp(8f), dp(8f), paint
            )
        }

        paint.color = Color.WHITE
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(11f)
        paint.strokeCap = Paint.Cap.ROUND
        listOf(.28f, .66f).forEach { x ->
            canvas.drawLine(x * w, 0f, (x + .08f) * w, h, paint)
        }
        listOf(.29f, .69f).forEach { y ->
            canvas.drawLine(0f, y * h, w, (y + .04f) * h, paint)
        }
        paint.style = Paint.Style.FILL

        val startX = .20f * w
        val startY = .68f * h
        val control1X = .40f * w
        val control1Y = .71f * h
        val control2X = .54f * w
        val control2Y = .20f * h
        val endX = .79f * w
        val endY = .36f * h

        route.reset()
        route.moveTo(startX, startY)
        route.cubicTo(
            control1X, control1Y,
            control2X, control2Y,
            endX, endY
        )

        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeWidth = dp(10f)
        paint.color = Color.WHITE
        canvas.drawPath(route, paint)
        paint.strokeWidth = dp(5f)
        paint.shader = LinearGradient(
            startX, startY, endX, endY,
            intArrayOf(Color.rgb(26, 169, 142), Color.rgb(8, 124, 112)),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(route, paint)
        paint.shader = null
        paint.style = Paint.Style.FILL

        drawStop(canvas, startX, startY, Color.rgb(232, 140, 54), "商家")
        drawStop(canvas, endX, endY, Color.rgb(36, 51, 49), "你的位置")

        val t = riderProgress
        val inverse = 1f - t
        val riderX = inverse.pow(3) * startX +
            3f * inverse.pow(2) * t * control1X +
            3f * inverse * t.pow(2) * control2X +
            t.pow(3) * endX
        val riderY = inverse.pow(3) * startY +
            3f * inverse.pow(2) * t * control1Y +
            3f * inverse * t.pow(2) * control2Y +
            t.pow(3) * endY

        paint.color = Color.WHITE
        canvas.drawCircle(riderX, riderY, dp(13f), paint)
        paint.color = Color.rgb(8, 124, 112)
        canvas.drawCircle(riderX, riderY, dp(9f), paint)
        paint.color = Color.WHITE
        canvas.drawCircle(riderX, riderY, dp(3f), paint)
    }

    private fun drawStop(
        canvas: Canvas,
        x: Float,
        y: Float,
        color: Int,
        label: String
    ) {
        paint.color = Color.WHITE
        canvas.drawCircle(x, y, dp(11f), paint)
        paint.color = color
        canvas.drawCircle(x, y, dp(7f), paint)

        paint.textSize = dp(11f)
        paint.typeface = android.graphics.Typeface.create(
            android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD
        )
        val labelWidth = paint.measureText(label)
        val labelX = (x - labelWidth / 2f)
            .coerceIn(dp(6f), width - labelWidth - dp(6f))
        val labelY = y + dp(28f)
        paint.color = Color.rgb(36, 51, 49)
        canvas.drawText(label, labelX, labelY, paint)
    }
}
