package com.example.tracking

import android.graphics.Typeface
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.tracking.databinding.ActivityMainBinding
import com.example.tracking.databinding.ItemFeeBinding
import com.google.android.material.snackbar.Snackbar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var countDownTimer: CountDownTimer

    private var baseTotal = 48.50
    private var hasTipped = false
    private var isExpanded = false

    data class Food(val name: String, val spec: String, val count: Int, val price: Double)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMockData()
        setupInteractions()
        startTracking()
    }

    private fun setupMockData() {
        val foods = listOf(
            Food("香辣鸡腿堡", "微辣 · 单点", 1, 18.00),
            Food("盐酥鸡米花", "大份 · 附番茄酱", 1, 12.00),
            Food("冰镇柠檬茶", "少冰 · 七分糖", 2, 7.50),
            Food("现炸粗薯条", "原味 · 附番茄酱", 1, 8.00)
        )

        // <include> 带 id 时 ViewBinding 直接生成子 Binding 类型
        val binds = listOf(binding.food1, binding.food2, binding.food3, binding.food4)
        foods.forEachIndexed { index, food ->
            binds[index].apply {
                tvName.text = food.name
                tvSpec.text = food.spec
                tvCount.text = "x${food.count}"
                tvPrice.text = "¥${String.format(Locale.CHINA, "%.2f", food.price * food.count)}"
            }
        }

        binding.feeSubtotal.setFee("餐品小计", "¥45.50")
        binding.feeDiscount.setFee("满减优惠", "-¥10.00")
        binding.feeDelivery.setFee("配送费", "¥3.00")
        binding.feePackage.setFee("包装费", "¥2.00")
        binding.tvTotalAmount.text = "¥${String.format(Locale.CHINA, "%.2f", baseTotal)}"
    }

    private fun ItemFeeBinding.setFee(label: String, amount: String) {
        tvFeeLabel.text = label
        tvFeeAmount.text = amount
    }

    private fun setupInteractions() {
        binding.btnToggleDetail.setOnClickListener {
            isExpanded = !isExpanded
            binding.layoutFeeDetail.visibility = if (isExpanded) View.VISIBLE else View.GONE
            binding.ivArrow.animate()
                .rotation(if (isExpanded) 180f else 0f)
                .setDuration(250L)
                .start()
        }

        binding.btnContact.setOnClickListener {
            Snackbar.make(binding.root, "正在呼叫 李师傅 · 138****6621", Snackbar.LENGTH_SHORT).show()
        }

        binding.btnTip.setOnClickListener {
            if (hasTipped) {
                Snackbar.make(binding.root, "已打赏过啦，感谢您的认可 ❤️", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            hasTipped = true

            // 数值联动：实付 +5，明细新增行并自动展开
            baseTotal += 5.00
            binding.tvTotalAmount.text = "¥${String.format(Locale.CHINA, "%.2f", baseTotal)}"

            binding.feeTip.setFee("骑手打赏", "+¥5.00")
            binding.feeTip.tvFeeAmount.setTextColor(
                ContextCompat.getColor(this, R.color.colorPrimary)
            )
            binding.feeTip.root.visibility = View.VISIBLE

            if (!isExpanded) binding.btnToggleDetail.performClick()
            Snackbar.make(binding.root, "打赏成功！已计入实付金额", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun startTracking() {
        val totalMillis = 8 * 60 * 1000L + 24 * 1000L

        countDownTimer = object : CountDownTimer(totalMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSec = millisUntilFinished / 1000
                val timeStr = String.format(Locale.CHINA, "%02d:%02d", totalSec / 60, totalSec % 60)
                val fullText = "距送达还剩  $timeStr"

                val spannable = SpannableString(fullText)
                val start = fullText.indexOf(timeStr)
                val end = start + timeStr.length
                spannable.setSpan(StyleSpan(Typeface.BOLD), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                spannable.setSpan(
                    ForegroundColorSpan(ContextCompat.getColor(this@MainActivity, R.color.colorPrimary)),
                    start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                spannable.setSpan(RelativeSizeSpan(1.25f), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                binding.tvCountdown.text = spannable

                // 骑手沿贝塞尔曲线从 55% 平滑移动至 85%
                val elapsed = 1f - (millisUntilFinished.toFloat() / totalMillis.toFloat())
                binding.mapView.setRiderProgress(0.55f + elapsed * 0.30f)
            }

            override fun onFinish() {
                binding.tvCountdown.text = "骑手已送达，请及时取餐 🎉"
                binding.tvStatusTitle.text = "订单已送达"
                binding.mapView.setRiderProgress(1f)
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::countDownTimer.isInitialized) countDownTimer.cancel()
    }
}
