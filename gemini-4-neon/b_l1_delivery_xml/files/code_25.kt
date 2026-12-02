package com.example.deliverytracker

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.deliverytracker.databinding.ActivityMainBinding
import com.example.deliverytracker.databinding.ItemOrderDishBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var currentStageIndex: Int = 2
    private var isFeeExpanded: Boolean = false
    private var tipAmount: Double = 0.0
    private var countDownTimer: CountDownTimer? = null
    private var remainingSeconds: Long = 16 * 60 + 42L

    private val deliveryFee = 3.50
    private val packagingFee = 4.00
    private val promoDiscount = 15.00
    private val couponDiscount = 5.00

    private val mockDishes = listOf(
        DishItem(
            name = "鲜虾蟹籽云吞面",
            spec = "大份 · 碱水面 · 原味高汤",
            quantity = 1,
            unitPrice = 32.00,
            badge = "招牌",
            thumbColorRes = R.color.dish_thumb_1
        ),
        DishItem(
            name = "脆皮烧鹅拼蜜汁叉烧",
            spec = "中份 · 配秘制酸梅酱",
            quantity = 1,
            unitPrice = 38.00,
            badge = "热销",
            thumbColorRes = R.color.dish_thumb_2
        ),
        DishItem(
            name = "港式冰镇丝袜奶茶",
            spec = "少冰 · 五分糖 · 500ml",
            quantity = 1,
            unitPrice = 14.00,
            badge = "饮品",
            thumbColorRes = R.color.dish_thumb_3
        ),
        DishItem(
            name = "白灼广东鲜嫩菜心",
            spec = "常规份 · 少油 · 豉油分装",
            quantity = 1,
            unitPrice = 12.00,
            badge = "清爽",
            thumbColorRes = R.color.dish_thumb_4
        )
    )

    private val stages = listOf(
        OrderStage(
            title = "订单已提交",
            etaTime = "13:52",
            hint = "正在通知商家接单 · 预计 1 分钟内确认",
            mapBadge = "等待商家接单 · 距您 2.8 km",
            bubbleText = "商家待接单",
            mapProgress = 0.02f,
            durationSeconds = 26 * 60L,
            stepTimes = listOf("13:12", "待接单", "待取餐", "预计13:52")
        ),
        OrderStage(
            title = "商家备餐中",
            etaTime = "13:50",
            hint = "云吞记后厨正在现煮制作 · 骑手已赶往门店取餐",
            mapBadge = "商家备餐中 · 距您 2.8 km",
            bubbleText = "骑手已到店",
            mapProgress = 0.14f,
            durationSeconds = 21 * 60 + 15L,
            stepTimes = listOf("13:12", "13:16", "待取餐", "预计13:50")
        ),
        OrderStage(
            title = "骑手配送中",
            etaTime = "13:48",
            hint = "准时宝保障中 · 骑手已取餐，正沿着科技南路向您驶来",
            mapBadge = "距您 1.2 km · 实时定位中",
            bubbleText = "骑手 · 1.2km",
            mapProgress = 0.64f,
            durationSeconds = 16 * 60 + 42L,
            stepTimes = listOf("13:12", "13:16", "13:29", "预计13:48")
        ),
        OrderStage(
            title = "订单已送达",
            etaTime = "13:45",
            hint = "餐品已按要求放置于门卫外卖柜，祝您用餐愉快！",
            mapBadge = "已送达目的地 · 感谢使用",
            bubbleText = "已送达",
            mapProgress = 1.0f,
            durationSeconds = 0L,
            stepTimes = listOf("13:12", "13:16", "13:29", "13:45")
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStaticInfo()
        setupDishList()
        setupListeners()
        applyOrderStage(currentStageIndex, animateMap = false)
        updateFeeSummary()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    private fun setupStaticInfo() {
        binding.tvRiderName.text = "林志远"
        binding.tvRiderRoleTag.text = "专送优选骑手"
        binding.tvRiderRating.text = "4.9分"
        binding.tvRiderMeta.text = "准时率 99.4% · 已送达 3,280 单"
        binding.tvStoreName.text = "云吞记·广式手作面馆（科技园店）"
        val totalCount = mockDishes.sumOf { it.quantity }
        binding.tvOrderCountBadge.text = "共 $totalCount 件"
    }

    private fun setupDishList() {
        binding.rvDishes.layoutManager = LinearLayoutManager(this)
        binding.rvDishes.adapter = DishAdapter(mockDishes)
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            Toast.makeText(this, "返回订单列表", Toast.LENGTH_SHORT).show()
        }

        binding.btnRefresh.setOnClickListener { view ->
            view.animate().rotationBy(360f).setDuration(450L).start()
            val stage = stages[currentStageIndex]
            binding.deliveryMapView.setRiderState(stage.mapProgress, stage.bubbleText, animate = true)
            Toast.makeText(this, "已刷新骑手实时定位", Toast.LENGTH_SHORT).show()
        }

        binding.tvSimulateNext.setOnClickListener {
            val nextIndex = (currentStageIndex + 1) % stages.size
            applyOrderStage(nextIndex, animateMap = true)
        }

        binding.step1Container.setOnClickListener { applyOrderStage(0, animateMap = true) }
        binding.step2Container.setOnClickListener { applyOrderStage(1, animateMap = true) }
        binding.step3Container.setOnClickListener { applyOrderStage(2, animateMap = true) }
        binding.step4Container.setOnClickListener { applyOrderStage(3, animateMap = true) }

        binding.btnContactRider.setOnClickListener {
            showContactRiderDialog()
        }

        binding.btnTipRider.setOnClickListener {
            showTipRiderDialog()
        }

        binding.btnToggleFeeDetails.setOnClickListener {
            toggleFeeDetails()
        }
    }

    private fun applyOrderStage(index: Int, animateMap: Boolean) {
        currentStageIndex = index
        val stage = stages[index]

        binding.tvOrderStatusTitle.text = stage.title
        binding.tvEtaTime.text = stage.etaTime
        binding.tvStatusHint.text = stage.hint
        binding.tvMapBadge.text = stage.mapBadge

        binding.tvEtaPrefix.text = if (index == 3) "已于" else "预计"
        binding.tvEtaSuffix.text = "送达"
        binding.tvSimulateNext.text = if (index == 3) "重新演示 ↺" else "模拟推进 ›"

        binding.deliveryMapView.setRiderState(stage.mapProgress, stage.bubbleText, animateMap)
        updateStepperUI(index, stage.stepTimes)
        startStageCountdown(stage)
    }

    private fun updateStepperUI(activeIndex: Int, stepTimes: List<String>) {
        val activeColor = ContextCompat.getColor(this, R.color.brand_primary)
        val primaryTextColor = ContextCompat.getColor(this, R.color.text_primary)
        val inactiveColor = ContextCompat.getColor(this, R.color.step_inactive)
        val tertiaryTextColor = ContextCompat.getColor(this, R.color.text_tertiary)

        val dots = listOf(binding.dotStep1, binding.dotStep2, binding.dotStep3, binding.dotStep4)
        val labels = listOf(binding.labelStep1, binding.labelStep2, binding.labelStep3, binding.labelStep4)
        val times = listOf(binding.timeStep1, binding.timeStep2, binding.timeStep3, binding.timeStep4)
        val lines = listOf(binding.lineStep1To2, binding.lineStep2To3, binding.lineStep3To4)

        dots.forEachIndexed { idx, dot ->
            dot.setBackgroundResource(
                if (idx <= activeIndex) R.drawable.bg_step_dot_active else R.drawable.bg_step_dot_inactive
            )
        }

        labels.forEachIndexed { idx, label ->
            val color = when {
                idx == activeIndex -> activeColor
                idx < activeIndex -> primaryTextColor
                else -> tertiaryTextColor
            }
            label.setTextColor(color)
        }

        times.forEachIndexed { idx, timeView ->
            timeView.text = stepTimes[idx]
        }

        lines.forEachIndexed { idx, line ->
            line.setBackgroundColor(if (idx < activeIndex) activeColor else inactiveColor)
        }
    }

    private fun startStageCountdown(stage: OrderStage) {
        countDownTimer?.cancel()
        remainingSeconds = stage.durationSeconds
        if (remainingSeconds <= 0L) {
            binding.tvCountdownBadge.text = "已准时送达"
            return
        }

        updateCountdownText(remainingSeconds)
        countDownTimer = object : CountDownTimer(remainingSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingSeconds = millisUntilFinished / 1000L
                updateCountdownText(remainingSeconds)
            }

            override fun onFinish() {
                binding.tvCountdownBadge.text = "即将送达"
            }
        }.start()
    }

    private fun updateCountdownText(seconds: Long) {
        val mins = seconds / 60
        val secs = seconds % 60
        binding.tvCountdownBadge.text = String.format(Locale.CHINA, "倒计时 %02d:%02d", mins, secs)
    }

    private fun showContactRiderDialog() {
        val options = arrayOf(
            "隐私号码拨打（138****6921）",
            "快捷消息：请放在门口，辛苦啦",
            "快捷消息：到楼下请电话联系我"
        )
        AlertDialog.Builder(this)
            .setTitle("联系骑手 · 林志远")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> Toast.makeText(this, "正在通过隐私保护号呼叫骑手...", Toast.LENGTH_SHORT).show()
                    1 -> Toast.makeText(this, "已发送：请放在门口，辛苦啦", Toast.LENGTH_SHORT).show()
                    2 -> Toast.makeText(this, "已发送：到楼下请电话联系我", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showTipRiderDialog() {
        val labels = arrayOf("打赏 ¥2.00（辛苦了）", "打赏 ¥5.00（准时好评）", "打赏 ¥8.00（风里雨里感谢你）", "暂不打赏")
        val amounts = doubleArrayOf(2.0, 5.0, 8.0, 0.0)

        AlertDialog.Builder(this)
            .setTitle("给骑手一点鼓励")
            .setItems(labels) { _, which ->
                tipAmount = amounts[which]
                updateFeeSummary()
                if (tipAmount > 0.0) {
                    Toast.makeText(
                        this,
                        String.format(Locale.CHINA, "已成功打赏 ¥%.2f，骑手将全额收到", tipAmount),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(this, "已取消打赏", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("关闭", null)
            .show()
    }

    private fun toggleFeeDetails() {
        isFeeExpanded = !isFeeExpanded
        binding.layoutFeeDetails.visibility = if (isFeeExpanded) View.VISIBLE else View.GONE
        binding.tvToggleFeeLabel.text = if (isFeeExpanded) "收起详细费用明细" else "展开详细费用明细"
        binding.ivToggleChevron.animate()
            .rotation(if (isFeeExpanded) 180f else 0f)
            .setDuration(220L)
            .start()
    }

    private fun updateFeeSummary() {
        val subtotal = mockDishes.sumOf { it.unitPrice * it.quantity }
        val totalDiscount = promoDiscount + couponDiscount
        val finalPay = subtotal + packagingFee + deliveryFee - totalDiscount + tipAmount

        binding.tvDeliveryFeeValue.text = formatYuan(deliveryFee)
        binding.tvSubtotalValue.text = formatYuan(subtotal)
        binding.tvPackagingFeeValue.text = formatYuan(packagingFee)
        binding.tvPromoDiscountValue.text = "-${formatYuan(promoDiscount)}"
        binding.tvCouponDiscountValue.text = "-${formatYuan(couponDiscount)}"
        binding.tvDiscountSummary.text = "共优惠 ${formatYuan(totalDiscount)}"
        binding.tvTotalPrice.text = formatYuan(finalPay)

        if (tipAmount > 0.0) {
            binding.tvTipStatus.visibility = View.VISIBLE
            binding.tvTipStatus.text = "已打赏骑手 ${formatYuan(tipAmount)}，感谢您的暖心鼓励"
            binding.tvBtnTip.text = "已打赏 ${formatYuan(tipAmount)}"
            binding.rowTipFee.visibility = View.VISIBLE
            binding.tvTipFeeValue.text = formatYuan(tipAmount)
        } else {
            binding.tvTipStatus.visibility = View.GONE
            binding.tvBtnTip.text = "打赏骑手"
            binding.rowTipFee.visibility = View.GONE
        }
    }

    private fun formatYuan(amount: Double): String = String.format(Locale.CHINA, "¥%.2f", amount)

    data class DishItem(
        val name: String,
        val spec: String,
        val quantity: Int,
        val unitPrice: Double,
        val badge: String,
        val thumbColorRes: Int
    )

    data class OrderStage(
        val title: String,
        val etaTime: String,
        val hint: String,
        val mapBadge: String,
        val bubbleText: String,
        val mapProgress: Float,
        val durationSeconds: Long,
        val stepTimes: List<String>
    )

    private class DishAdapter(
        private val items: List<DishItem>
    ) : RecyclerView.Adapter<DishAdapter.DishViewHolder>() {

        class DishViewHolder(val binding: ItemOrderDishBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DishViewHolder {
            val binding = ItemOrderDishBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return DishViewHolder(binding)
        }

        override fun onBindViewHolder(holder: DishViewHolder, position: Int) {
            val item = items[position]
            val ctx = holder.itemView.context
            holder.binding.tvDishName.text = item.name
            holder.binding.tvDishSpec.text = item.spec
            holder.binding.tvDishQuantity.text = "x${item.quantity}"
            holder.binding.tvDishPrice.text = String.format(Locale.CHINA, "¥%.2f", item.unitPrice * item.quantity)
            holder.binding.tvDishBadge.text = item.badge

            val bg = holder.binding.flDishThumb.background.mutate()
            if (bg is GradientDrawable) {
                bg.setColor(ContextCompat.getColor(ctx, item.thumbColorRes))
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
