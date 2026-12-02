package com.example.deliverytrack

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.animation.ScaleAnimation
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.example.deliverytrack.databinding.ActivityMainBinding

data class Dish(
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val dishes = listOf(
        Dish("香辣鸡腿堡", "微辣 / 加芝士", 2, 22.0),
        Dish("双层牛肉堡", "标准 / 不要酸黄瓜", 1, 26.0),
        Dish("黄金薯条(大)", "加番茄酱 x2", 1, 13.0),
        Dish("冰爽可乐", "大杯 / 少冰", 2, 4.0)
    )

    private var deliveryFee = 6.0
    private var packFee = 4.0
    private var couponFee = 10.0

    private var feeExpanded = false
    private var countdownSeconds = 18 * 60 + 30

    private val countdownRunnable = object : Runnable {
        override fun run() {
            countdownSeconds--
            val m = countdownSeconds / 60
            val s = countdownSeconds % 60
            binding.tvCountdown.text = "约 %d 分 %02d 秒".format(m, s)
            binding.root.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDishes()
        setupFees()
        setupInteractions()
        binding.root.post(countdownRunnable)
    }

    override fun onDestroy() {
        binding.root.removeCallbacks(countdownRunnable)
        super.onDestroy()
    }

    private fun subtotal(): Double = dishes.sumOf { it.price * it.quantity }
    private fun total(): Double = subtotal() + deliveryFee + packFee - couponFee

    @SuppressLint("SetTextI18n")
    private fun setupDishes() {
        dishes.forEach { dish ->
            val item = layoutInflater.inflate(R.layout.item_dish, binding.layoutDishes, false)
            item.findViewById<TextView>(R.id.tvName).text = dish.name
            item.findViewById<TextView>(R.id.tvSpec).text = dish.spec
            item.findViewById<TextView>(R.id.tvQty).text = "x${dish.quantity}"
            item.findViewById<TextView>(R.id.tvPrice).text = "¥%.1f".format(dish.price)
            binding.layoutDishes.addView(item)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun setupFees() {
        binding.tvFeeSubtotal.text = "¥%.1f".format(subtotal())
        binding.tvFeePack.text = "¥%.1f".format(packFee)
        binding.tvFeeCoupon.text = "-¥%.1f".format(couponFee)
        binding.tvFeeDelivery.text = "配送费 ¥%.1f".format(deliveryFee)
        binding.tvTotal.text = "实付 ¥%.1f".format(total())
    }

    private fun setupInteractions() {
        // 展开/收起费用明细
        binding.layoutSummary.setOnClickListener { v ->
            bounce(v)
            feeExpanded = !feeExpanded
            binding.layoutFeeDetail.isVisible = feeExpanded
            binding.ivChevron.animate()
                .rotation(if (feeExpanded) 180f else 0f)
                .setDuration(200)
                .start()
        }

        // 联系骑手
        binding.btnCall.setOnClickListener { v ->
            bounce(v)
            Toast.makeText(this, "正在呼叫骑手 王师傅…", Toast.LENGTH_SHORT).show()
        }

        // 打赏
        binding.btnReward.setOnClickListener { v ->
            bounce(v)
            Toast.makeText(this, "已收到您的打赏 🎁 骑手非常感谢！", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bounce(view: View) {
        val anim = ScaleAnimation(
            1f, 0.94f, 1f, 0.94f,
            view.width / 2f, view.height / 2f
        ).apply {
            duration = 100
            repeatMode = ScaleAnimation.REVERSE
            repeatCount = 1
        }
        view.startAnimation(anim)
    }
}
