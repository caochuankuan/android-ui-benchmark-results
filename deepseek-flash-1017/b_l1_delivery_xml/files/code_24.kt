文件：MainActivity.kt
package com.example.foodtracker

import android.animation.ObjectAnimator
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.foodtracker.databinding.ActivityMainBinding
import com.example.foodtracker.databinding.ItemDishBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var countDownTimer: CountDownTimer? = null
    private var currentStep = 2
    private var feeExpanded = false
    private var tipGiven = false
    private var remainingSeconds = INITIAL_SECONDS

    private data class DishItem(
        val name: String,
        val spec: String,
        val quantity: Int,
        val unitPrice: Double,
        val emoji: String,
        val thumbRes: Int
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindow()
        populateDishes()
        bindActions()
        renderTrackingState(false)
        startCountdown()
    }

    private fun setupWindow() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_screen)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.bg_screen)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }

    private fun populateDishes() {
        val dishes = listOf(
            DishItem(
                name = "招牌黑椒牛肉饭",
                spec = "现炒黑椒汁 · 可选辣度",
                quantity = 1,
                unitPrice = 32.00,
                emoji = "🍱",
                thumbRes = R.drawable.bg_thumb_orange
            ),
            DishItem(
                name = "温泉蛋",
                spec = "流心 · 单颗",
                quantity = 1,
                unitPrice = 6.00,
                emoji = "🥚",
                thumbRes = R.drawable.bg_thumb_yellow
            ),
            DishItem(
                name = "香辣鸡翅",
                spec = "外酥里嫩 · 2 只",
                quantity = 2,
                unitPrice = 9.00,
                emoji = "🍗",
                thumbRes = R.drawable.bg_thumb_pink
            ),
            DishItem(
                name = "冰柠檬茶",
                spec = "少冰 · 少糖",
                quantity = 1,
                unitPrice = 12.00,
                emoji = "🍋",
                thumbRes = R.drawable.bg_thumb_green
            )
        )

        binding.dishContainer.removeAllViews()
        var totalQuantity = 0

        dishes.forEach { dish ->
            totalQuantity += dish.quantity
            val itemBinding = ItemDishBinding.inflate(layoutInflater, binding.dishContainer, false)
            itemBinding.tvDishThumb.text = dish.emoji
            itemBinding.tvDishThumb.setBackgroundResource(dish.thumbRes)
            itemBinding.tvDishName.text = dish.name
            itemBinding.tvDishSpec.text = dish.spec
            itemBinding.tvDishPrice.text = String.format(Locale.CHINA, "¥%.2f", dish.unitPrice)
            itemBinding.tvDishQty.text = "x${dish.quantity}"
            binding.dishContainer.addView(itemBinding.root)
        }

        binding.tvDishSummary.text = "餐品明细 · 共 $totalQuantity 件"
        binding.tvTotal.text = "¥74.00"
    }

    private fun bindActions() {
        binding.ivBack.setOnClickListener {
            animateClick(it)
            finish()
        }

        binding.btnSimulate.setOnClickListener {
            animateClick(it)
            advanceSimulation()
        }

        binding.btnContact.setOnClickListener {
            animateClick(it)
            Toast.makeText(this, "正在为你呼叫李师傅", Toast.LENGTH_SHORT).show()
        }

        binding.btnTip.setOnClickListener {
            animateClick(it)
            handleTip()
        }

        binding.feeSummaryRow.setOnClickListener {
            toggleFeeDetails()
        }
    }

    private fun handleTip() {
        if (tipGiven) {
            Toast.makeText(this, "本次订单已打赏李师傅", Toast.LENGTH_SHORT).show()
            return
        }

        tipGiven = true
        binding.tvTipLabel.text = "已打赏 ¥5"
        Toast.makeText(this, "已向李师傅打赏 ¥5.00，感谢支持", Toast.LENGTH_SHORT).show()
    }

    private fun toggleFeeDetails() {
        feeExpanded = !feeExpanded
        binding.feeDetailContainer.visibility = if (feeExpanded) View.VISIBLE else View.GONE
        binding.tvFeeToggle.text = if (feeExpanded) "收起明细" else "展开明细"

        val targetRotation = if (feeExpanded) 180f else 0f
        binding.ivChevron.animate()
            .rotation(targetRotation)
            .setDuration(180L)
            .start()

        if (feeExpanded) {
            binding.feeDetailContainer.alpha = 0f
            binding.feeDetailContainer.translationY = -8f
            binding.feeDetailContainer.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180L)
                .start()
        }
    }

    private fun advanceSimulation() {
        if (currentStep < 3) {
            currentStep += 1
            if (currentStep >= 3) {
                currentStep = 3
                remainingSeconds = 0L
                countDownTimer?.cancel()
                Toast.makeText(this, "订单已送达，本次配送完成", Toast.LENGTH_SHORT).show()
            }
            renderTrackingState(true)
            if (currentStep < 3) {
                startCountdown()
            }
        } else {
            currentStep = 2
            remainingSeconds = INITIAL_SECONDS
            renderTrackingState(false)
            startCountdown()
            Toast.makeText(this, "已重新开始模拟配送", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderTrackingState(animateMap: Boolean) {
        val delivered = currentStep == 3
        binding.orderProgress.setCurrentStep(currentStep)

        binding.tvStatus.text = when (currentStep) {
            0 -> "商家已接单"
            1 -> "商家备餐中"
            2 -> "骑手配送中"
            else -> "订单已送达"
        }

        binding.tvStatusHint.text = when (currentStep) {
            0 -> "商家正在确认订单，请稍候"
            1 -> "商家正在制作你的餐品"
            2 -> "李师傅正在赶来，请保持电话畅通"
            else -> "感谢你的耐心等待，记得给骑手一个好评"
        }

        binding.tvDistance.text = if (delivered) "已到达" else "距你 1.2km"
        binding.tvRiderMeta.text = if (delivered) {
            "已安全送达 2,417 单 · 好评率 99%"
        } else {
            "已安全送达 2,416 单 · 好评率 99%"
        }

        if (delivered) {
            binding.tvCountdownLabel.text = "订单状态"
            binding.tvCountdown.text = "已送达"
            binding.tvEtaWindow.text = "送达时间 ${formatTime(System.currentTimeMillis())} · 餐品已放在门口"
            binding.tvSimulateLabel.text = "重新演示"
            binding.mapView.setDelivered(true, animateMap)
        } else {
            binding.tvCountdownLabel.text = "预计送达"
            binding.tvSimulateLabel.text = "模拟进度"
            binding.mapView.setDelivered(false, false)
            updateCountdownUi()
        }
    }

    private fun startCountdown() {
        countDownTimer?.cancel()
        if (currentStep == 3) {
            return
        }

        countDownTimer = object : CountDownTimer(remainingSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingSeconds = (millisUntilFinished / 1000L).coerceAtLeast(0L)
                updateCountdownUi()
            }

            override fun onFinish() {
                remainingSeconds = 0L
                if (currentStep < 3) {
                    currentStep = 3
                    renderTrackingState(true)
                    Toast.makeText(this@MainActivity, "订单已送达，本次配送完成", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun updateCountdownUi() {
        if (currentStep == 3) {
            return
        }

        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        binding.tvCountdown.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

        val targetTime = System.currentTimeMillis() + remainingSeconds * 1000L
        binding.tvEtaWindow.text = "预计 ${formatTime(targetTime)} 前送达"

        val elapsed = (INITIAL_SECONDS - remainingSeconds).toFloat() / INITIAL_SECONDS.toFloat()
        val routeProgress = 0.54f + elapsed * 0.36f
        binding.mapView.setRouteProgress(routeProgress.coerceIn(0.54f, 0.90f), false)
    }

    private fun formatTime(timeMillis: Long): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timeMillis))
    }

    private fun animateClick(view: View) {
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(80L)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(120L)
                    .start()
            }
            .start()
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }

    companion object {
        private const val INITIAL_SECONDS = 12 * 60L + 30L
    }
}
