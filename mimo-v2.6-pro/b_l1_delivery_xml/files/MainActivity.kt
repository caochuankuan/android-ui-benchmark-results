package com.example.ordertracking

import android.os.Bundle
import android.os.CountDownTimer
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ordertracking.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val foods = listOf(
        FoodItem("招牌莜面鱼鱼", "微辣 · 2人份", 1, 38.0, R.drawable.bg_food_1),
        FoodItem("黄米凉糕", "冰镇 · 小份", 1, 22.0, R.drawable.bg_food_2),
        FoodItem("炭烤羊肉串", "孜然 · 5串", 2, 9.5, R.drawable.bg_food_3),
        FoodItem("手撕包菜", "少油 · 少盐", 1, 16.0, R.drawable.bg_food_4)
    )

    private val deliveryFee = 5.0
    private val packingFee = 3.0
    private val discount = 10.0

    private var stage = 2
    private var totalSeconds = 12 * 60 + 35
    private var timer: CountDownTimer? = null
    private var feesExpanded = false
    private var tipped = false

    private val stageTitles = arrayOf("订单已下单", "商家备餐中", "骑手配送中", "订单已送达")
    private val stageSubtitles = arrayOf(
        "等待商家确认订单",
        "商家正在出餐，请稍候",
        "预计 12 分钟后送达",
        "订单已完成，感谢您的使用"
    )
    private val stageHints = arrayOf(
        "已通知商家，请耐心等待",
        "商家正在精心制作您的餐品",
        "骑手正在穿越丹棱街，请注意接听电话",
        "祝您用餐愉快，期待再次为您服务"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFoodList()
        setupTotals()
        setupActions()

        binding.stepProgress.setCurrentStep(stage, false)
        applyStage()
    }

    private fun setupFoodList() {
        binding.rvFoods.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = FoodAdapter(foods)
            isNestedScrollingEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
        }
    }

    private fun setupTotals() {
        val subtotal = foods.sumOf { it.price * it.quantity }
        val total = subtotal + deliveryFee + packingFee - discount
        val itemCount = foods.sumOf { it.quantity }

        binding.tvSubtotal.text = formatMoney(subtotal)
        binding.tvDeliveryFee.text = formatMoney(deliveryFee)
        binding.tvPackingFee.text = formatMoney(packingFee)
        binding.tvDiscount.text = "-" + formatMoney(discount)
        binding.tvTotal.text = formatMoney(total)
        binding.tvFeeSummary.text = "含配送费 " + formatMoney(deliveryFee)
        binding.tvItemCount.text = "共 $itemCount 件"
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnMore.setOnClickListener {
            toast("暂无更多操作")
        }

        binding.cardStatus.setOnClickListener {
            advanceStage()
        }

        binding.btnContact.setOnClickListener {
            toast("正在呼叫 ${binding.tvRiderName.text}…")
        }

        binding.btnTip.setOnClickListener {
            handleTip()
        }

        binding.rowExpandFees.setOnClickListener {
            toggleFees()
        }
    }

    private fun advanceStage() {
        if (stage >= stageTitles.size - 1) {
            toast("订单已送达，感谢您的使用")
            return
        }
        stage += 1
        applyStage()
    }

    private fun applyStage() {
        binding.tvStatus.text = stageTitles[stage]
        binding.tvSubStatus.text = stageSubtitles[stage]
        binding.tvRiderHint.text = stageHints[stage]
        binding.stepProgress.setCurrentStep(stage)

        if (stage >= 3) {
            timer?.cancel()
            timer = null
            binding.tvCountdown.text = "已送达"
            binding.tvCountdownLabel.text = "订单完成"
        } else {
            binding.tvCountdownLabel.text = "剩余时间"
            updateCountdownText()
            startTimer()
        }
    }

    private fun startTimer() {
        timer?.cancel()
        if (stage >= 3) return
        timer = object : CountDownTimer(totalSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                totalSeconds = ((millisUntilFinished + 999L) / 1000L).toInt()
                updateCountdownText()
            }

            override fun onFinish() {
                totalSeconds = 0
                if (stage < 3) {
                    stage = 3
                    applyStage()
                }
            }
        }.start()
    }

    private fun updateCountdownText() {
        if (stage >= 3) return
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        binding.tvCountdown.text = String.format(Locale.CHINA, "%d:%02d", minutes, seconds)
    }

    private fun handleTip() {
        if (tipped) {
            toast("您已经打赏过骑手了")
            return
        }
        tipped = true
        binding.btnTip.text = "已打赏 ¥5"
        binding.btnTip.isEnabled = false
        binding.btnTip.alpha = 0.75f
        toast("已打赏骑手 ¥5，感谢您的支持")
    }

    private fun toggleFees() {
        feesExpanded = !feesExpanded
        TransitionManager.beginDelayedTransition(
            binding.contentContainer,
            AutoTransition().setDuration(220L)
        )
        binding.layoutFeesDetail.visibility = if (feesExpanded) View.VISIBLE else View.GONE
        binding.ivChevron.animate()
            .rotation(if (feesExpanded) 180f else 0f)
            .setDuration(220L)
            .start()
    }

    private fun formatMoney(value: Double): String =
        String.format(Locale.CHINA, "¥%.1f", value)

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        timer?.cancel()
        timer = null
        super.onDestroy()
    }
}
