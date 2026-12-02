package com.example.deliverytrack

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.format.DateFormat
import android.view.View
import android.widget.Toast
import com.example.deliverytrack.databinding.ActivityMainBinding
import com.example.deliverytrack.databinding.ItemFoodBinding
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : Activity() {

    private enum class Stage(
        val label: String,
        val title: String,
        val detail: String,
        val durationMs: Long
    ) {
        PLACED("已下单", "订单已提交", "正在等待商家确认订单", 8_000L),
        PREPARING("商家备餐", "商家备餐中", "商家正在准备餐品", 12_000L),
        DELIVERING("配送中", "骑手配送中", "骑手已取餐，正在前往收货点", 1_080_000L),
        DELIVERED("已送达", "订单已送达", "餐品已送达收货点，祝您用餐愉快", 0L)
    }

    private data class Food(
        val name: String,
        val spec: String,
        val quantity: Int,
        val unitFen: Int,
        val background: Int,
        val foreground: Int
    )

    private data class Order(
        val number: String,
        val store: String,
        val rider: String,
        val rating: String,
        val foods: List<Food>,
        val deliveryFen: Int,
        val discountFen: Int
    ) {
        val subtotalFen: Int get() = foods.sumOf { it.quantity * it.unitFen }
        val quantity: Int get() = foods.sumOf { it.quantity }
        fun totalFen(tipFen: Int): Int = subtotalFen + deliveryFen - discountFen + tipFen
    }

    private val order = Order(
        number = "0528",
        store = "禾日小馆 · 梧桐路店",
        rider = "周师傅",
        rating = "4.9",
        foods = listOf(
            Food("酱香鸡腿饭", "标准份 · 少酱", 1, 2800, R.color.peach, R.color.eta),
            Food("番茄牛肉轻汤", "300 mL · 热", 1, 1600, R.color.lavender, R.color.lavender_ink),
            Food("桂花乌龙", "350 mL · 去冰", 2, 800, R.color.yellow, R.color.yellow_ink),
            Food("海盐毛豆", "小份 · 微咸", 1, 600, R.color.mint, R.color.brand_dark)
        ),
        deliveryFen = 400,
        discountFen = 800
    )

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())
    private var stage = Stage.DELIVERING
    private var stageStartedAt = 0L
    private var etaWallTime = 0L
    private var tipFen = 0
    private var feesExpanded = false
    private var renderedStage: Stage? = null

    private val ticker = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            renderTracking(now)
            if (stage != Stage.DELIVERED) {
                val elapsed = (now - stageStartedAt).coerceAtLeast(0L)
                handler.postDelayed(this, 1000L - elapsed % 1000L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val now = SystemClock.elapsedRealtime()
        val restoredStage = savedInstanceState?.getInt("stage", Stage.DELIVERING.ordinal)
        stage = restoredStage?.let { Stage.entries.getOrNull(it) } ?: Stage.DELIVERING
        stageStartedAt = savedInstanceState?.getLong("stageStartedAt", now)
            ?.takeIf { it in 0L..now } ?: now
        etaWallTime = savedInstanceState?.getLong("etaWallTime")
            ?: (System.currentTimeMillis() + timeToDelivery(stage))
        tipFen = savedInstanceState?.getInt("tipFen") ?: 0
        feesExpanded = savedInstanceState?.getBoolean("feesExpanded") ?: false

        bindOrder()
        bindActions()
        renderFees()
        renderTracking(now)
    }

    override fun onStart() {
        super.onStart()
        restartTicker()
    }

    override fun onStop() {
        handler.removeCallbacks(ticker)
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("stage", stage.ordinal)
        outState.putLong("stageStartedAt", stageStartedAt)
        outState.putLong("etaWallTime", etaWallTime)
        outState.putInt("tipFen", tipFen)
        outState.putBoolean("feesExpanded", feesExpanded)
        super.onSaveInstanceState(outState)
    }

    private fun bindOrder() = with(binding) {
        orderNumber.text = "订单 #${order.number}"
        storeName.text = order.store
        orderSummary.text = "${order.foods.size} 种餐品 · 共 ${order.quantity} 件"
        riderName.text = order.rider
        riderRating.text = "评分 ${order.rating}"
        listOf(foodOne, foodTwo, foodThree, foodFour)
            .zip(order.foods).forEach { (row, food) -> bindFood(row, food) }
    }

    private fun bindFood(row: ItemFoodBinding, food: Food) = with(row) {
        foodName.text = food.name
        foodSpec.text = food.spec
        foodPrice.text = money(food.unitFen)
        foodPrice.contentDescription = "单价 ${money(food.unitFen)}"
        foodQuantity.text = "×${food.quantity}"
        foodQuantity.contentDescription = "数量 ${food.quantity} 件"
        foodThumb.backgroundTintList = ColorStateList.valueOf(getColor(food.background))
        foodThumb.imageTintList = ColorStateList.valueOf(getColor(food.foreground))
    }

    private fun bindActions() = with(binding) {
        stageButton.setOnClickListener {
            val labels = Stage.entries.map { it.label }.toTypedArray()
            AlertDialog.Builder(this@MainActivity)
                .setTitle("切换模拟配送节点")
                .setSingleChoiceItems(labels, stage.ordinal) { dialog, selected ->
                    stage = Stage.entries[selected]
                    stageStartedAt = SystemClock.elapsedRealtime()
                    etaWallTime = System.currentTimeMillis() + timeToDelivery(stage)
                    dialog.dismiss()
                    restartTicker()
                }
                .setNegativeButton("取消", null)
                .show()
        }

        contactButton.setOnClickListener {
            AlertDialog.Builder(this@MainActivity)
                .setTitle("联系${order.rider}")
                .setItems(arrayOf("到了请留言", "请放在门口", "请先联系我")) { _, selected ->
                    val messages = listOf("到了请留言", "请放在门口", "请先联系我")
                    feedback("模拟发送：${messages[selected]}")
                }
                .setNegativeButton("取消", null)
                .show()
        }

        tipButton.setOnClickListener { showTipDialog() }

        feeToggle.setOnClickListener {
            feesExpanded = !feesExpanded
            renderFees()
        }
    }

    private fun showTipDialog() {
        if (tipFen > 0) {
            AlertDialog.Builder(this)
                .setTitle("已打赏 ${money(tipFen)}")
                .setMessage("这是模拟记录，未发生实际扣款。")
                .setPositiveButton("知道了", null)
                .show()
            return
        }

        val amounts = intArrayOf(200, 500, 1000)
        var selected = 1
        AlertDialog.Builder(this)
            .setTitle("感谢${order.rider}")
            .setSingleChoiceItems(amounts.map { money(it) }.toTypedArray(), selected) { _, index ->
                selected = index
            }
            .setNegativeButton("取消", null)
            .setPositiveButton("确认模拟打赏") { _, _ ->
                tipFen = amounts[selected]
                feesExpanded = true
                renderFees()
                feedback("已记录打赏 ${money(tipFen)}，未扣款")
            }
            .show()
    }

    private fun renderFees() = with(binding) {
        deliveryFee.text = money(order.deliveryFen)
        subtotal.text = money(order.subtotalFen)
        discount.text = "−${money(order.discountFen)}"
        tipFee.text = money(tipFen)
        paidLabel.text = if (tipFen > 0) "实付总价（含打赏）" else "实付总价"
        paidTotal.text = money(order.totalFen(tipFen))
        paidTotal.contentDescription = "${paidLabel.text} ${paidTotal.text}"
        subtotalRow.visibility = visibleWhen(feesExpanded)
        discountRow.visibility = visibleWhen(feesExpanded)
        tipRow.visibility = visibleWhen(feesExpanded && tipFen > 0)
        feeToggle.text = if (feesExpanded) "收起明细" else "费用明细"
        feeToggle.setCompoundDrawablesRelativeWithIntrinsicBounds(
            0, 0, if (feesExpanded) R.drawable.ic_collapse else R.drawable.ic_expand, 0
        )
        tipButton.text = if (tipFen > 0) "已打赏" else "打赏"
    }

    private fun restartTicker() {
        handler.removeCallbacks(ticker)
        ticker.run()
    }

    private fun renderTracking(now: Long) = with(binding) {
        // 按节点截止时间推进，应用在后台停留时不会丢失已过去的节点。
        while (stage != Stage.DELIVERED && now - stageStartedAt >= stage.durationMs) {
            stageStartedAt += stage.durationMs
            stage = Stage.entries[stage.ordinal + 1]
        }

        if (renderedStage != stage) {
            renderedStage = stage
            statusTitle.text = stage.title
            statusDetail.text = stage.detail
            deliveryMap.contentDescription = "模拟配送地图，禾日小馆至梧桐里，${stage.title}"
            renderSteps()
        }

        val elapsed = (now - stageStartedAt).coerceAtLeast(0L)
        if (stage == Stage.DELIVERED) {
            countdown.text = "送达"
            etaLabel.text = "配送已完成"
            deliveryMap.update(1f, showRider = false)
        } else {
            val remaining = (timeToDelivery(stage) - elapsed).coerceAtLeast(0L)
            val seconds = (remaining + 999L) / 1000L
            countdown.text = String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
            countdown.contentDescription = "剩余 ${seconds / 60} 分 ${seconds % 60} 秒"
            val eta = DateFormat.getTimeFormat(this@MainActivity).format(Date(etaWallTime))
            etaLabel.text = "预计 $eta 送达"
            val delivering = stage == Stage.DELIVERING
            val progress = if (delivering) 0.52f + 0.48f * elapsed.toFloat() / stage.durationMs else 0f
            deliveryMap.update(progress, showRider = delivering)
        }
        if (stage == Stage.DELIVERED) countdown.contentDescription = null
    }

    private fun renderSteps() = with(binding) {
        val steps = listOf(stepPlaced, stepPreparing, stepDelivering, stepDelivered)
        val segmentWidth = dp(44)
        steps.forEachIndexed { index, text ->
            val current = index == stage.ordinal
            val complete = index < stage.ordinal || stage == Stage.DELIVERED
            val lineColor = when {
                current -> R.color.brand
                complete -> R.color.map_route_pending
                else -> R.color.track
            }
            val segment = GradientDrawable().apply {
                setColor(getColor(lineColor))
                cornerRadius = dp(3).toFloat()
                setBounds(0, 0, segmentWidth, dp(if (current) 5 else 4))
            }
            text.setCompoundDrawables(null, segment, null, null)
            text.setTextColor(getColor(if (current || complete) R.color.brand_dark else R.color.secondary))
            text.setTypeface(null, if (current) Typeface.BOLD else Typeface.NORMAL)
            val nodeState = when {
                stage == Stage.DELIVERED -> "已完成"
                current -> "当前节点"
                complete -> "已完成"
                else -> "未开始"
            }
            text.contentDescription = "${text.text}，$nodeState"
        }
    }

    private fun timeToDelivery(from: Stage): Long =
        Stage.entries.drop(from.ordinal).sumOf { it.durationMs }

    private fun money(fen: Int): String =
        String.format(Locale.ROOT, "¥%d.%02d", fen / 100, fen % 100)

    private fun visibleWhen(visible: Boolean): Int = if (visible) View.VISIBLE else View.GONE

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    private fun feedback(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
