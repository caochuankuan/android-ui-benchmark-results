package com.example.deliverytracker

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.example.deliverytracker.databinding.ActivityMainBinding
import com.example.deliverytracker.databinding.ItemFoodOrderBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var countdownTimer: CountDownTimer? = null

    data class FoodItem(
        val name: String,
        val spec: String,
        val count: Int,
        val unitPrice: Double,
        val iconTintHex: String
    )

    data class OrderStageConfig(
        val stageIndex: Int,
        val title: String,
        val subtitle: String,
        val etaBadgeTitle: String,
        val mapProgress: Float,
        val mapBubble: String,
        val remainingSeconds: Long
    )

    // 4 道精选餐品完整 Mock 数据
    private val mockFoods = listOf(
        FoodItem(
            name = "招牌厚切安格斯炙烤牛排饭",
            spec = "大份 · 加流心温泉蛋 · 微辣",
            count = 1,
            unitPrice = 38.00,
            iconTintHex = "#EA580C"
        ),
        FoodItem(
            name = "炭烤黑豚梅花肉双拼小食盒",
            spec = "标准份 · 秘制日式烧肉汁",
            count = 1,
            unitPrice = 26.00,
            iconTintHex = "#D97706"
        ),
        FoodItem(
            name = "柚子胡椒脆皮爆汁炸鸡块",
            spec = "5块装 · 附蜂蜜芥末酱",
            count = 1,
            unitPrice = 16.50,
            iconTintHex = "#F59E0B"
        ),
        FoodItem(
            name = "手捣香水柠檬鸭屎香冰茶",
            spec = "大杯 650ml · 少冰 · 五分糖",
            count = 1,
            unitPrice = 12.00,
            iconTintHex = "#10B981"
        )
    )

    // 4 段式订单实时追踪配置
    private val stageConfigs = listOf(
        OrderStageConfig(
            stageIndex = 0,
            title = "订单已提交，等待商家接单",
            subtitle = "系统已将订单推送至门店，马上为您安排制作",
            etaBadgeTitle = "预计送达",
            mapProgress = 0.04f,
            mapBubble = "等待商家接单",
            remainingSeconds = 24 * 60L
        ),
        OrderStageConfig(
            stageIndex = 1,
            title = "商家正在炭火现烤备餐中",
            subtitle = "骑手林晓峰已接单，正在赶往门店取餐",
            etaBadgeTitle = "预计送达",
            mapProgress = 0.22f,
            mapBubble = "骑手前往门店",
            remainingSeconds = 18 * 60L
        ),
        OrderStageConfig(
            stageIndex = 2,
            title = "骑手正在火速配送中",
            subtitle = "由专送提供准时保障，骑手距您仅剩 850m",
            etaBadgeTitle = "剩余时间",
            mapProgress = 0.65f,
            mapBubble = "距您 850m",
            remainingSeconds = 11 * 60L + 28L
        ),
        OrderStageConfig(
            stageIndex = 3,
            title = "餐品已准时送达，祝您用餐愉快",
            subtitle = "餐品已放置于您指定的门口取餐架，请及时享用",
            etaBadgeTitle = "送达状态",
            mapProgress = 1.0f,
            mapBubble = "已准时送达",
            remainingSeconds = 0L
        )
    )

    private var currentStageIndex = 2 // 默认展示“配送中”状态
    private var isFeeExpanded = false
    private var isTipPanelOpen = false
    private var selectedTipOption = 2
    private var confirmedTipAmount = 0.0

    // 基础账单数值
    private val packingFee = 2.00
    private val deliveryFee = 3.50
    private val storePromoDiscount = 12.00
    private val vipCouponDiscount = 5.00

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        renderFoodListAndPrices()
        setupStatusInteractions()
        setupRiderInteractions()
        setupFeeBreakdownToggle()
        setupTopBarButtons()

        // 初始化进入“配送中”状态
        applyOrderStage(currentStageIndex, animateMap = false)
    }

    private fun renderFoodListAndPrices() {
        binding.llFoodList.removeAllViews()
        var foodSubtotal = 0.0

        mockFoods.forEach { item ->
            foodSubtotal += item.unitPrice * item.count
            val itemBinding = ItemFoodOrderBinding.inflate(
                layoutInflater,
                binding.llFoodList,
                false
            )
            itemBinding.tvFoodName.text = item.name
            itemBinding.tvFoodSpec.text = item.spec
            itemBinding.tvFoodCount.text = "x${item.count}"
            itemBinding.tvFoodPrice.text = formatCurrency(item.unitPrice * item.count)
            ImageViewCompat.setImageTintList(
                itemBinding.ivFoodIcon,
                ColorStateList.valueOf(Color.parseColor(item.iconTintHex))
            )
            binding.llFoodList.addView(itemBinding.root)
        }

        updatePriceSummaryUI(foodSubtotal)
    }

    private fun updatePriceSummaryUI(foodSubtotal: Double) {
        val totalDiscount = storePromoDiscount + vipCouponDiscount
        val finalPaid = (foodSubtotal + packingFee + deliveryFee - totalDiscount + confirmedTipAmount)
            .coerceAtLeast(0.0)

        binding.tvDeliveryFeeBrief.text = formatCurrency(deliveryFee)
        binding.tvDetailSubtotal.text = formatCurrency(foodSubtotal)
        binding.tvDetailPackFee.text = formatCurrency(packingFee)
        binding.tvDetailStorePromo.text = "-${formatCurrency(storePromoDiscount)}"
        binding.tvDetailVipCoupon.text = "-${formatCurrency(vipCouponDiscount)}"
        binding.tvDiscountSummary.text = "已优惠 ${formatCurrency(totalDiscount)}"
        binding.tvTotalPaid.text = formatCurrency(finalPaid)

        if (confirmedTipAmount > 0) {
            binding.llDetailTipRow.visibility = View.VISIBLE
            binding.tvDetailTipAmount.text = formatCurrency(confirmedTipAmount)
        } else {
            binding.llDetailTipRow.visibility = View.GONE
        }
    }

    private fun setupStatusInteractions() {
        // 点击地图右下角胶囊循环推进订单阶段
        binding.btnSimulateStep.setOnClickListener {
            val nextStage = (currentStageIndex + 1) % stageConfigs.size
            applyOrderStage(nextStage, animateMap = true)
        }

        // 支持直接点击 4 段式进度节点快速预览对应状态
        val stepClickMapping = listOf(
            binding.nodeStep1 to 0,
            binding.tvStep1 to 0,
            binding.nodeStep2 to 1,
            binding.tvStep2 to 1,
            binding.nodeStep3 to 2,
            binding.tvStep3 to 2,
            binding.nodeStep4 to 3,
            binding.tvStep4 to 3
        )
        stepClickMapping.forEach { (view, targetStage) ->
            view.setOnClickListener {
                applyOrderStage(targetStage, animateMap = true)
            }
        }
    }

    private fun applyOrderStage(stageIndex: Int, animateMap: Boolean) {
        currentStageIndex = stageIndex
        val config = stageConfigs[stageIndex]

        binding.tvOrderStatus.text = config.title
        binding.tvStatusDesc.text = config.subtitle
        binding.tvEtaLabel.text = config.etaBadgeTitle

        if (animateMap) {
            binding.deliveryMapView.updateDeliveryState(config.mapProgress, config.mapBubble)
        } else {
            binding.deliveryMapView.post {
                binding.deliveryMapView.updateDeliveryState(config.mapProgress, config.mapBubble)
            }
        }

        updateStepperVisuals(stageIndex)
        startStageCountdown(config.remainingSeconds)
    }

    private fun updateStepperVisuals(activeIndex: Int) {
        val colorOrange = ContextCompat.getColor(this, R.color.brand_orange)
        val colorInactiveLine = ContextCompat.getColor(this, R.color.progress_inactive)
        val colorTextSecondary = ContextCompat.getColor(this, R.color.text_secondary)
        val colorTextTertiary = ContextCompat.getColor(this, R.color.text_tertiary)

        val nodes = listOf(
            binding.nodeStep1,
            binding.nodeStep2,
            binding.nodeStep3,
            binding.nodeStep4
        )
        val labels = listOf(
            binding.tvStep1,
            binding.tvStep2,
            binding.tvStep3,
            binding.tvStep4
        )
        val lines = listOf(
            binding.lineStep12,
            binding.lineStep23,
            binding.lineStep34
        )

        nodes.forEachIndexed { idx, node ->
            val reached = idx <= activeIndex
            node.setBackgroundResource(
                if (reached) R.drawable.bg_step_dot_active else R.drawable.bg_step_dot_inactive
            )
            node.scaleX = if (idx == activeIndex) 1.18f else 1.0f
            node.scaleY = if (idx == activeIndex) 1.18f else 1.0f
        }

        labels.forEachIndexed { idx, tv ->
            when {
                idx == activeIndex -> {
                    tv.setTextColor(colorOrange)
                    tv.paint.isFakeBoldText = true
                }
                idx < activeIndex -> {
                    tv.setTextColor(colorTextSecondary)
                    tv.paint.isFakeBoldText = false
                }
                else -> {
                    tv.setTextColor(colorTextTertiary)
                    tv.paint.isFakeBoldText = false
                }
            }
            tv.invalidate()
        }

        lines.forEachIndexed { idx, line ->
            line.setBackgroundColor(if (idx < activeIndex) colorOrange else colorInactiveLine)
        }
    }

    private fun startStageCountdown(seconds: Long) {
        countdownTimer?.cancel()
        if (seconds <= 0L) {
            binding.tvEtaCountdown.text = "12:46 已送达"
            return
        }

        countdownTimer = object : CountDownTimer(seconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSec = millisUntilFinished / 1000L
                val min = totalSec / 60L
                val sec = totalSec % 60L
                binding.tvEtaCountdown.text = String.format(
                    Locale.getDefault(),
                    "%02d分%02d秒",
                    min,
                    sec
                )
            }

            override fun onFinish() {
                binding.tvEtaCountdown.text = "即将送达"
            }
        }.start()
    }

    private fun setupRiderInteractions() {
        binding.btnCallRider.setOnClickListener {
            Toast.makeText(
                this,
                "正在通过隐私中间号呼叫骑手 林晓峰 (138****6921)...",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnTipRider.setOnClickListener {
            isTipPanelOpen = !isTipPanelOpen
            binding.llTipSelector.visibility = if (isTipPanelOpen) View.VISIBLE else View.GONE
        }

        val tipChips = listOf(
            binding.chipTip2 to 2,
            binding.chipTip5 to 5,
            binding.chipTip8 to 8
        )

        tipChips.forEach { (chipView, amount) ->
            chipView.setOnClickListener {
                selectedTipOption = amount
                updateTipChipSelection(tipChips)
            }
        }

        binding.btnConfirmTip.setOnClickListener {
            confirmedTipAmount += selectedTipOption.toDouble()
            isTipPanelOpen = false
            binding.llTipSelector.visibility = View.GONE
            binding.tvTipBtnLabel.text = "已打赏 ¥${confirmedTipAmount.toInt()}"
            binding.tvTipBtnLabel.setTextColor(ContextCompat.getColor(this, R.color.brand_orange))

            val foodSubtotal = mockFoods.sumOf { it.unitPrice * it.count }
            updatePriceSummaryUI(foodSubtotal)

            Toast.makeText(
                this,
                "感谢您的善意！¥$selectedTipOption 打赏已送达骑手林晓峰",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun updateTipChipSelection(chips: List<Pair<TextView, Int>>) {
        val orange = ContextCompat.getColor(this, R.color.brand_orange)
        val primary = ContextCompat.getColor(this, R.color.text_primary)

        chips.forEach { (tv, value) ->
            val isSelected = value == selectedTipOption
            tv.setBackgroundResource(
                if (isSelected) R.drawable.bg_tip_chip_selected else R.drawable.bg_tip_chip_normal
            )
            tv.setTextColor(if (isSelected) orange else primary)
        }
    }

    private fun setupFeeBreakdownToggle() {
        binding.llFeeToggle.setOnClickListener {
            isFeeExpanded = !isFeeExpanded
            binding.llFeeDetailContainer.visibility = if (isFeeExpanded) View.VISIBLE else View.GONE
            binding.tvFeeToggleText.text = if (isFeeExpanded) {
                "收起完整费用与优惠明细"
            } else {
                "展开完整费用与优惠明细"
            }
            binding.ivFeeChevron.animate()
                .rotation(if (isFeeExpanded) 180f else 0f)
                .setDuration(220L)
                .start()
        }
    }

    private fun setupTopBarButtons() {
        binding.btnBack.setOnClickListener {
            Toast.makeText(this, "返回订单列表", Toast.LENGTH_SHORT).show()
        }
        binding.btnCustomerService.setOnClickListener {
            Toast.makeText(this, "已为您接入订单专属在线客服", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatCurrency(value: Double): String {
        return String.format(Locale.getDefault(), "¥%.2f", value)
    }

    override fun onDestroy() {
        countdownTimer?.cancel()
        super.onDestroy()
    }
}
