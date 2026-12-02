package com.example.deliverytracking

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.transition.TransitionManager
import com.example.deliverytracking.databinding.ActivityMainBinding
import com.example.deliverytracking.databinding.ItemFoodBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val handler = Handler(Looper.getMainLooper())
    private var feesExpanded = false
    private var hasTipped = false
    private var riderProgress = 0.66f

    private val basePaidTotal = 98.40
    private val tipAmount = 5.00
    private val deliveryDeadlineMillis by lazy {
        System.currentTimeMillis() + DELIVERY_DURATION_MILLIS
    }

    private val foods = listOf(
        FoodItem(
            name = "招牌黑椒牛肉饭",
            specification = "标准份 · 微辣",
            quantity = 1,
            unitPrice = 32.00,
            thumbText = "牛",
            thumbColor = R.color.food_orange
        ),
        FoodItem(
            name = "照烧鸡排饭",
            specification = "加溏心蛋 · 正常饭量",
            quantity = 1,
            unitPrice = 29.80,
            thumbText = "鸡",
            thumbColor = R.color.food_yellow
        ),
        FoodItem(
            name = "清炒时蔬",
            specification = "少油 · 单份",
            quantity = 1,
            unitPrice = 16.80,
            thumbText = "蔬",
            thumbColor = R.color.food_green
        ),
        FoodItem(
            name = "红豆椰奶西米露",
            specification = "常温 · 500ml",
            quantity = 1,
            unitPrice = 20.80,
            thumbText = "饮",
            thumbColor = R.color.food_red
        )
    )

    private val countdownRunnable = object : Runnable {
        override fun run() {
            updateCountdown()
            handler.postDelayed(this, COUNTDOWN_REFRESH_INTERVAL)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        bindMockData()
        bindInteractions()

        binding.trackingMap.setRiderProgress(riderProgress, animate = false)
        handler.post(countdownRunnable)
    }

    private fun configureSystemBars() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.map_background_top)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.page_background)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        window.attributes = window.attributes.apply {
            flags = flags and Window.FEATURE_ACTION_BAR.inv()
        }
    }

    private fun bindMockData() {
        val itemBindings = listOf(
            binding.foodItem1,
            binding.foodItem2,
            binding.foodItem3,
            binding.foodItem4
        )

        itemBindings.zip(foods).forEach { (itemBinding, food) ->
            bindFoodItem(itemBinding, food)
        }

        binding.tvFoodSubtotal.text = formatCurrency(foods.sumOf { it.totalPrice })
        binding.tvDeliveryFee.text = formatCurrency(3.00)
        binding.tvDiscount.text = "-${formatCurrency(4.00)}"
        updatePaidTotal()
    }

    private fun bindFoodItem(itemBinding: ItemFoodBinding, food: FoodItem) {
        itemBinding.tvFoodName.text = food.name
        itemBinding.tvFoodSpec.text = food.specification
        itemBinding.tvFoodQuantity.text = "×${food.quantity}"
        itemBinding.tvFoodPrice.text = formatCurrency(food.totalPrice)
        itemBinding.tvFoodThumb.text = food.thumbText
        itemBinding.tvFoodThumb.backgroundTintList =
            ContextCompat.getColorStateList(this, food.thumbColor)
    }

    private fun bindInteractions() {
        binding.feeToggle.setOnClickListener {
            setFeesExpanded(!feesExpanded)
        }

        binding.btnContactRider.setOnClickListener {
            binding.btnContactRider.isEnabled = false
            binding.btnContactRider.alpha = 0.72f
            binding.btnContactRider.text = "正在呼叫"

            Toast.makeText(
                this,
                "正在通过隐私号码联系周师傅",
                Toast.LENGTH_SHORT
            ).show()

            handler.postDelayed({
                if (!isFinishing && !isDestroyed) {
                    binding.btnContactRider.isEnabled = true
                    binding.btnContactRider.alpha = 1f
                    binding.btnContactRider.text = "联系骑手"
                    binding.btnContactRider.setCompoundDrawablesWithIntrinsicBounds(
                        R.drawable.ic_phone,
                        0,
                        0,
                        0
                    )
                }
            }, CONTACT_FEEDBACK_DURATION)
        }

        binding.btnTipRider.setOnClickListener {
            if (hasTipped) {
                Toast.makeText(this, "已为骑手打赏 ¥5.00", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            hasTipped = true
            binding.btnTipRider.text = "已打赏 ¥5"
            binding.btnTipRider.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.ic_gift,
                0,
                0,
                0
            )
            binding.tipFeeRow.visibility = View.VISIBLE
            updatePaidTotal()
            setFeesExpanded(true)

            Toast.makeText(
                this,
                "打赏已送达，感谢你的认可",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.trackingMap.setOnClickListener {
            riderProgress = (riderProgress + 0.07f).coerceAtMost(0.88f)
            binding.trackingMap.setRiderProgress(riderProgress, animate = true)

            binding.tvMapHint.text = "骑手位置已更新"
            binding.tvStatusDescription.text = when {
                riderProgress >= 0.84f -> "骑手即将到达，请留意电话"
                riderProgress >= 0.74f -> "骑手已进入你所在的街区"
                else -> "骑手正沿滨河路向你赶来"
            }

            handler.removeCallbacks(resetMapHintRunnable)
            handler.postDelayed(resetMapHintRunnable, MAP_HINT_DURATION)
        }
    }

    private val resetMapHintRunnable = Runnable {
        if (!isFinishing && !isDestroyed) {
            binding.tvMapHint.text = "点击地图刷新位置"
        }
    }

    private fun setFeesExpanded(expanded: Boolean) {
        if (feesExpanded == expanded &&
            binding.feeDetails.visibility == if (expanded) View.VISIBLE else View.GONE
        ) {
            return
        }

        feesExpanded = expanded
        TransitionManager.beginDelayedTransition(binding.contentColumn)

        binding.feeDetails.visibility = if (expanded) View.VISIBLE else View.GONE
        binding.ivFeeArrow.setImageResource(
            if (expanded) R.drawable.ic_chevron_up
            else R.drawable.ic_chevron_down
        )
        binding.ivFeeArrow.contentDescription =
            if (expanded) "收起费用明细" else "展开费用明细"
    }

    private fun updatePaidTotal() {
        val paidTotal = basePaidTotal + if (hasTipped) tipAmount else 0.0
        val formatted = formatCurrency(paidTotal)

        binding.tvPaidTotal.text = formatted
        binding.tvTotalSummary.text = "实付 $formatted"
    }

    private fun updateCountdown() {
        val remainingMillis =
            (deliveryDeadlineMillis - System.currentTimeMillis()).coerceAtLeast(0L)

        val remainingMinutes = ceil(
            remainingMillis / 60_000.0
        ).toInt()

        val etaFormatter = SimpleDateFormat("HH:mm", Locale.CHINA)
        val etaText = etaFormatter.format(Date(deliveryDeadlineMillis))

        binding.tvCountdown.text = when {
            remainingMillis <= 0L -> "即将送达"
            remainingMinutes <= 1 -> "1 分钟"
            else -> "$remainingMinutes 分钟"
        }
        binding.tvEta.text = "预计 $etaText 送达"

        if (remainingMillis <= 5 * 60_000L) {
            binding.tvDeliveryStatus.text = "骑手即将到达"
            binding.tvStatusDescription.text = "请保持电话畅通，准备接收餐品"
        }
    }

    private fun formatCurrency(value: Double): String {
        return String.format(Locale.CHINA, "¥%.2f", value)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private data class FoodItem(
        val name: String,
        val specification: String,
        val quantity: Int,
        val unitPrice: Double,
        val thumbText: String,
        val thumbColor: Int
    ) {
        val totalPrice: Double
            get() = unitPrice * quantity
    }

    private companion object {
        const val DELIVERY_DURATION_MILLIS = 29 * 60 * 1000L
        const val COUNTDOWN_REFRESH_INTERVAL = 1000L
        const val CONTACT_FEEDBACK_DURATION = 1800L
        const val MAP_HINT_DURATION = 1800L
    }
}
