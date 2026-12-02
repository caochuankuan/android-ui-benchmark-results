package com.example.delivery

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.View
import android.view.Window
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.delivery.databinding.ActivityMainBinding
import com.example.delivery.databinding.ItemFoodBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private val handler = Handler(Looper.getMainLooper())
    private val order = createMockOrder()

    private var deadlineElapsedMs = 0L
    private var estimatedArrivalWallMs = 0L
    private var feeExpanded = false
    private var totalTipCents = 0
    private var arrivalAnnounced = false
    private var lastRenderedStage = -1
    private var activeDialog: AlertDialog? = null

    private val ticker = object : Runnable {
        override fun run() {
            val remainingMs =
                (deadlineElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)

            renderTracking(remainingMs)

            if (remainingMs > 0L) {
                handler.postDelayed(this, 1000L)
            } else if (!arrivalAnnounced) {
                arrivalAnnounced = true
                binding.tvStatus.announceForAccessibility("订单已送达，祝你用餐愉快")
                toast("订单已送达，祝你用餐愉快")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestWindowFeature(Window.FEATURE_NO_TITLE)
        configureWindow()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyWindowInsets()
        restoreState(savedInstanceState)
        bindOrder()
        bindActions()
        renderFees()
        renderTip()
        renderTracking(
            (deadlineElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        )
    }

    @Suppress("DEPRECATION")
    private fun configureWindow() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor =
            ContextCompat.getColor(this, R.color.page_background)

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun restoreState(savedInstanceState: Bundle?) {
        val nowWall = System.currentTimeMillis()
        val nowElapsed = SystemClock.elapsedRealtime()

        estimatedArrivalWallMs =
            savedInstanceState?.getLong(KEY_ETA_WALL)
                ?: (nowWall + DELIVERY_DURATION_MS)

        val restoredDeadline =
            savedInstanceState?.getLong(KEY_DEADLINE_ELAPSED)

        val savedElapsed =
            savedInstanceState?.getLong(KEY_SAVED_ELAPSED)

        deadlineElapsedMs =
            if (
                restoredDeadline != null &&
                savedElapsed != null &&
                nowElapsed >= savedElapsed
            ) {
                restoredDeadline
            } else {
                val remaining =
                    (estimatedArrivalWallMs - nowWall)
                        .coerceIn(0L, DELIVERY_DURATION_MS)

                nowElapsed + remaining
            }

        feeExpanded =
            savedInstanceState?.getBoolean(KEY_FEE_EXPANDED) ?: false

        totalTipCents =
            savedInstanceState?.getInt(KEY_TIP_CENTS) ?: 0

        arrivalAnnounced =
            savedInstanceState?.getBoolean(KEY_ARRIVAL_ANNOUNCED) ?: false
    }

    private fun bindOrder() {
        binding.tvStoreName.text = order.storeName
        binding.tvRiderName.text = order.rider.name

        binding.tvRiderRating.text = String.format(
            Locale.CHINA,
            "★ %.1f · 优质骑手",
            order.rider.rating
        )

        binding.tvAddress.text =
            "送至 · ${order.address}\n${order.customerName} · ${order.maskedPhone}"

        binding.tvOrderNumber.text = "订单编号 ${order.orderNumber}"

        val quantity = order.foods.sumOf { it.quantity }
        binding.tvItemCount.text = "${order.foods.size} 道餐品 · 共 $quantity 件"

        binding.foodContainer.removeAllViews()

        order.foods.forEach { food ->
            val itemBinding = ItemFoodBinding.inflate(
                layoutInflater,
                binding.foodContainer,
                false
            )

            itemBinding.ivFood.setImageResource(food.imageRes)
            itemBinding.tvFoodName.text = food.name
            itemBinding.tvFoodSpec.text = food.specification
            itemBinding.tvFoodPrice.text = money(food.unitPriceCents)
            itemBinding.tvFoodQuantity.text = "×${food.quantity}"

            itemBinding.root.contentDescription =
                "${food.name}，${food.specification}，" +
                    "单价${money(food.unitPriceCents)}，${food.quantity}件"

            binding.foodContainer.addView(itemBinding.root)
        }
    }

    private fun bindActions() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnHelp.setOnClickListener {
            showDialog(
                AlertDialog.Builder(this)
                    .setTitle("订单帮助")
                    .setMessage(
                        "骑手正在按预计时间配送。\n\n" +
                            "如需补充门牌、调整交付方式或查询配送情况，" +
                            "可以通过「联系骑手」打开拨号界面。\n\n" +
                            "当前页面为本地演示订单，配送位置与预计时间均为模拟数据。"
                    )
                    .setPositiveButton("知道了", null)
                    .create()
            )
        }

        binding.btnContact.setOnClickListener {
            showContactDialog()
        }

        binding.btnTip.setOnClickListener {
            showTipDialog()
        }

        binding.btnFeeToggle.setOnClickListener {
            TransitionManager.beginDelayedTransition(
                binding.root,
                AutoTransition().apply {
                    duration = 220L
                }
            )

            feeExpanded = !feeExpanded
            renderFeeVisibility()
        }
    }

    private fun renderFees() {
        binding.tvDeliveryFee.text = money(order.deliveryFeeCents)
        binding.tvFoodSubtotal.text = money(order.foodSubtotalCents)
        binding.tvPackingFee.text = money(order.packingFeeCents)
        binding.tvDiscount.text = "−${money(order.discountCents)}"
        binding.tvSavings.text = "本单已优惠 ${money(order.discountCents)}"
        binding.tvTotal.text = money(order.paidTotalCents)

        renderFeeVisibility()
    }

    private fun renderFeeVisibility() {
        binding.feeDetails.visibility =
            if (feeExpanded) View.VISIBLE else View.GONE

        binding.btnFeeToggle.text =
            if (feeExpanded) "收起费用明细  ⌃" else "展开费用明细  ⌄"

        ViewCompat.setStateDescription(
            binding.btnFeeToggle,
            if (feeExpanded) "费用明细已展开" else "费用明细已收起"
        )
    }

    private fun renderTracking(remainingMs: Long) {
        val remainingSeconds =
            ceil(remainingMs / 1000.0).toLong().coerceAtLeast(0L)

        val delivered = remainingSeconds == 0L

        val fractionRemaining =
            (remainingMs.toFloat() / DELIVERY_DURATION_MS)
                .coerceIn(0f, 1f)

        val routeProgress =
            INITIAL_ROUTE_PROGRESS +
                (1f - fractionRemaining) * (1f - INITIAL_ROUTE_PROGRESS)

        binding.deliveryMap.setDeliveryProgress(
            progress = routeProgress,
            isDelivered = delivered
        )

        binding.tvEta.text = SimpleDateFormat(
            "HH:mm",
            Locale.CHINA
        ).format(Date(estimatedArrivalWallMs))

        binding.tvCountdown.text =
            if (delivered) {
                "已送达"
            } else {
                String.format(
                    Locale.CHINA,
                    "%02d:%02d",
                    remainingSeconds / 60,
                    remainingSeconds % 60
                )
            }

        binding.tvCountdown.contentDescription =
            if (delivered) {
                "订单已送达"
            } else {
                "预计剩余${remainingSeconds / 60}分${remainingSeconds % 60}秒"
            }

        binding.tvMapDistance.text =
            if (delivered) {
                "已到达 · 祝你用餐愉快"
            } else {
                val distanceKm = 1.2f * fractionRemaining

                if (distanceKm >= 0.1f) {
                    String.format(
                        Locale.CHINA,
                        "距你 %.1f km · 正在赶来",
                        distanceKm
                    )
                } else {
                    "即将到达 · 请留意来电"
                }
            }

        val stage = if (delivered) 3 else 2
        if (stage != lastRenderedStage) {
            renderStage(stage)
            lastRenderedStage = stage
        }
    }

    private fun renderStage(stage: Int) {
        val delivered = stage == 3

        binding.tvStatus.text =
            if (delivered) "订单已送达" else "骑手配送中"

        binding.tvStatusDescription.text =
            if (delivered) {
                "美味已经送达，愿这一餐带给你好心情"
            } else {
                "你的美味正在路上，请留意骑手来电"
            }

        binding.tvStatusBadge.text =
            if (delivered) "配送已完成" else "准时送达保障"

        binding.tvEtaLabel.text =
            if (delivered) "送达时间" else "预计送达"

        binding.tvCountdownLabel.text =
            if (delivered) "配送状态" else "距离美味到达还有"

        binding.tvMapBadge.text =
            if (delivered) "●  配送完成" else "●  实时配送"

        binding.tvRiderMessage.text =
            if (delivered) {
                "“餐品已送达，感谢你的耐心等待，祝用餐愉快。”"
            } else {
                "“已取到你的餐品，我会尽快送达。”"
            }

        val bars = listOf(
            binding.progressOrder,
            binding.progressPrepare,
            binding.progressDeliver,
            binding.progressComplete
        )

        val labels = listOf(
            binding.labelOrder,
            binding.labelPrepare,
            binding.labelDeliver,
            binding.labelComplete
        )

        bars.forEachIndexed { index, view ->
            val barColorRes = when {
                delivered || index < stage -> R.color.primary
                index == stage -> R.color.accent
                else -> R.color.progress_inactive
            }

            val textColorRes = when {
                delivered || index < stage -> R.color.primary
                index == stage -> R.color.accent
                else -> R.color.text_muted
            }

            view.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, barColorRes)
            )

            labels[index].setTextColor(
                ContextCompat.getColor(this, textColorRes)
            )
        }

        binding.deliveryMap.contentDescription =
            if (delivered) {
                "配送地图，骑手已到达云栖花园"
            } else {
                "配送地图，骑手正从青禾食堂前往云栖花园"
            }
    }

    private fun showContactDialog() {
        showDialog(
            AlertDialog.Builder(this)
                .setTitle("联系${order.rider.name}")
                .setMessage(
                    "骑手配送途中可能暂时不便接听，请耐心等待。\n\n" +
                        "演示号码：${order.rider.phone}\n" +
                        "点击后仅打开系统拨号界面，不会自动拨出。"
                )
                .setNegativeButton("取消", null)
                .setPositiveButton("打开拨号") { _, _ ->
                    val intent = Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:${order.rider.phone}")
                    )

                    try {
                        startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        toast("当前设备未安装拨号应用")
                    }
                }
                .create()
        )
    }

    private fun showTipDialog() {
        val tipOptions = intArrayOf(200, 500, 800)
        val labels = arrayOf(
            "¥2 · 谢谢你的辛苦",
            "¥5 · 为这份服务点赞",
            "¥8 · 送你一份好心情"
        )

        var selectedIndex = 1

        showDialog(
            AlertDialog.Builder(this)
                .setTitle("给骑手一点鼓励")
                .setSingleChoiceItems(labels, selectedIndex) { _, which ->
                    selectedIndex = which
                }
                .setNegativeButton("取消", null)
                .setPositiveButton("下一步") { _, _ ->
                    confirmTip(tipOptions[selectedIndex])
                }
                .create()
        )
    }

    private fun confirmTip(amountCents: Int) {
        showDialog(
            AlertDialog.Builder(this)
                .setTitle("确认打赏 ${money(amountCents)}")
                .setMessage(
                    "感谢你对${order.rider.name}的认可。\n\n" +
                        "这是本地模拟操作，不会实际扣款。" +
                        "打赏金额将单独记录，不改变订单实付金额。"
                )
                .setNegativeButton("再想想", null)
                .setPositiveButton("确认模拟打赏") { _, _ ->
                    totalTipCents += amountCents
                    renderTip()
                    toast("已模拟打赏 ${money(amountCents)}，感谢你的鼓励")
                }
                .create()
        )
    }

    private fun renderTip() {
        val hasTip = totalTipCents > 0

        binding.btnTip.text =
            if (hasTip) "再赏一份心意" else "打赏骑手"

        binding.tvTipSummary.visibility =
            if (hasTip) View.VISIBLE else View.GONE

        binding.tvTipSummary.text =
            "另已打赏骑手 ${money(totalTipCents)}（模拟）"

        binding.btnTip.contentDescription =
            if (hasTip) {
                "已模拟打赏${money(totalTipCents)}，点击继续打赏"
            } else {
                "打赏骑手"
            }
    }

    private fun showDialog(dialog: AlertDialog) {
        activeDialog?.dismiss()
        activeDialog = dialog

        dialog.setOnDismissListener {
            if (activeDialog === dialog) {
                activeDialog = null
            }
        }

        dialog.show()

        val color = ContextCompat.getColor(this, R.color.primary)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(color)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(color)
    }

    private fun money(cents: Int): String {
        return String.format(
            Locale.CHINA,
            "¥%d.%02d",
            cents / 100,
            cents % 100
        )
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onStart() {
        super.onStart()
        handler.removeCallbacks(ticker)
        handler.post(ticker)
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong(KEY_ETA_WALL, estimatedArrivalWallMs)
        outState.putLong(KEY_DEADLINE_ELAPSED, deadlineElapsedMs)
        outState.putLong(KEY_SAVED_ELAPSED, SystemClock.elapsedRealtime())
        outState.putBoolean(KEY_FEE_EXPANDED, feeExpanded)
        outState.putInt(KEY_TIP_CENTS, totalTipCents)
        outState.putBoolean(KEY_ARRIVAL_ANNOUNCED, arrivalAnnounced)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        activeDialog?.dismiss()
        activeDialog = null
        super.onDestroy()
    }

    private data class Food(
        val id: String,
        val name: String,
        val specification: String,
        val quantity: Int,
        val unitPriceCents: Int,
        val imageRes: Int
    )

    private data class Rider(
        val name: String,
        val rating: Double,
        val phone: String
    )

    private data class Order(
        val orderNumber: String,
        val storeName: String,
        val address: String,
        val customerName: String,
        val maskedPhone: String,
        val rider: Rider,
        val foods: List<Food>,
        val deliveryFeeCents: Int,
        val packingFeeCents: Int,
        val discountCents: Int
    ) {
        val foodSubtotalCents: Int
            get() = foods.sumOf { it.unitPriceCents * it.quantity }

        val paidTotalCents: Int
            get() = foodSubtotalCents +
                deliveryFeeCents +
                packingFeeCents -
                discountCents
    }

    private fun createMockOrder(): Order {
        return Order(
            orderNumber = "QH202506180028",
            storeName = "青禾食堂 · 西湖店",
            address = "云栖花园 3 栋 1202",
            customerName = "林女士",
            maskedPhone = "138****8026",
            rider = Rider(
                name = "陈师傅",
                rating = 4.9,
                phone = "13800138000"
            ),
            foods = listOf(
                Food(
                    id = "food_001",
                    name = "照烧鸡腿饭",
                    specification = "标准份 · 少酱",
                    quantity = 1,
                    unitPriceCents = 3200,
                    imageRes = R.drawable.ic_food_bowl
                ),
                Food(
                    id = "food_002",
                    name = "田园鲜蔬沙拉",
                    specification = "油醋汁 · 常温",
                    quantity = 1,
                    unitPriceCents = 1800,
                    imageRes = R.drawable.ic_food_salad
                ),
                Food(
                    id = "food_003",
                    name = "南瓜玉米浓汤",
                    specification = "小份 · 热饮",
                    quantity = 2,
                    unitPriceCents = 1200,
                    imageRes = R.drawable.ic_food_soup
                ),
                Food(
                    id = "food_004",
                    name = "青柠茉莉茶",
                    specification = "中杯 · 少冰",
                    quantity = 1,
                    unitPriceCents = 800,
                    imageRes = R.drawable.ic_food_drink
                )
            ),
            deliveryFeeCents = 400,
            packingFeeCents = 300,
            discountCents = 900
        )
    }

    companion object {
        private const val DELIVERY_DURATION_MS = 12L * 60L * 1000L
        private const val INITIAL_ROUTE_PROGRESS = 0.46f

        private const val KEY_ETA_WALL = "eta_wall"
        private const val KEY_DEADLINE_ELAPSED = "deadline_elapsed"
        private const val KEY_SAVED_ELAPSED = "saved_elapsed"
        private const val KEY_FEE_EXPANDED = "fee_expanded"
        private const val KEY_TIP_CENTS = "tip_cents"
        private const val KEY_ARRIVAL_ANNOUNCED = "arrival_announced"
    }
}
