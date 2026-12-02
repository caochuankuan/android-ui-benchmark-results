package com.example.deliverytracking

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
import com.example.deliverytracking.databinding.ActivityMainBinding
import com.example.deliverytracking.databinding.ItemOrderDishBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isFeeExpanded = false
    private var currentTipAmount = 0.0
    private var riderProgress = 0.62f
    private var remainingSeconds = 522L // 8分42秒
    private var countDownTimer: CountDownTimer? = null

    private val baseTotalAmount = 66.5
    private val packingFee = 3.0
    private val deliveryFee = 4.5
    private val discountAmount = 12.0

    data class DishItem(
        val name: String,
        val spec: String,
        val quantity: Int,
        val price: Double
    )

    private val mockDishes = listOf(
        DishItem("招牌黑椒牛柳滑蛋饭", "大份 · 微辣 · 少葱", 1, 32.0),
        DishItem("秘制脆皮鸡腿肉燥饭", "常规 · 加卤蛋", 1, 26.0),
        DishItem("冰镇杨梅酸梅汤", "500ml · 少冰", 1, 8.0),
        DishItem("爽口手拍黄瓜小菜", "微辣 · 蒜香", 1, 5.0)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupOrderHeader()
        setupRiderCard()
        setupDishesAndFees()
        setupInteractions()
        startLiveTrackingTimer()
    }

    private fun setupOrderHeader() {
        binding.tvOrderStatusTitle.text = "骑手配送中"
        binding.deliveryMapView.setRiderProgress(riderProgress)
        updateCountdownText()
        updateStepProgress(activeStep = 3)
    }

    private fun setupRiderCard() {
        binding.tvRiderName.text = "王师傅 · 专送骑手"
        binding.tvRiderScore.text = "4.98分 · 准时率99%"
    }

    private fun setupDishesAndFees() {
        binding.tvStoreName.text = "林记小馆 · 现炒盖浇饭（科技园店）"
        val totalCount = mockDishes.sumOf { it.quantity }
        binding.tvOrderCountTag.text = "共${totalCount}件"

        binding.rvDishes.layoutManager = LinearLayoutManager(this)
        binding.rvDishes.adapter = DishAdapter(mockDishes)

        binding.tvPackingFee.text = formatPrice(packingFee)
        binding.tvDeliveryFee.text = formatPrice(deliveryFee)
        binding.tvDiscountAmount.text = "-${formatPrice(discountAmount)}"
        binding.tvSavedHint.text = "已省${formatPrice(discountAmount)}"
        updateTotalDisplay()
    }

    private fun setupInteractions() {
        binding.btnBack.setOnClickListener {
            Toast.makeText(this, "返回订单列表", Toast.LENGTH_SHORT).show()
        }

        binding.btnRefreshMap.setOnClickListener { view ->
            view.animate().rotationBy(360f).setDuration(450).start()
            riderProgress = (riderProgress + 0.08f).let { if (it > 0.94f) 0.62f else it }
            binding.deliveryMapView.setRiderProgress(riderProgress)
            val remainingMeters = ((1f - riderProgress) * 1650).toInt().coerceAtLeast(80)
            binding.tvDistanceHint.text = "距您 ${remainingMeters}m"
            Toast.makeText(this, "已更新骑手实时位置", Toast.LENGTH_SHORT).show()
        }

        binding.layoutTotalToggle.setOnClickListener {
            isFeeExpanded = !isFeeExpanded
            binding.layoutFeeBreakdown.visibility = if (isFeeExpanded) View.VISIBLE else View.GONE
            binding.ivFeeArrow.animate()
                .rotation(if (isFeeExpanded) 180f else 0f)
                .setDuration(200)
                .start()
            binding.tvToggleFeeText.text = if (isFeeExpanded) "收起明细" else "费用明细"
        }

        binding.btnCallRider.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("联系骑手王师傅")
                .setMessage("为保护您的隐私，将使用虚拟号码拨打：138****9024")
                .setPositiveButton("立即拨打") { _, _ ->
                    Toast.makeText(this, "正在呼叫骑手王师傅...", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("取消", null)
                .show()
        }

        binding.btnTipRider.setOnClickListener {
            val tipOptions = arrayOf("打赏 ¥2.0（辛苦了）", "打赏 ¥5.0（风雨无阻）", "打赏 ¥10.0（五星好评）")
            val tipValues = doubleArrayOf(2.0, 5.0, 10.0)
            AlertDialog.Builder(this)
                .setTitle("感谢骑手准时配送")
                .setItems(tipOptions) { _, which ->
                    currentTipAmount = tipValues[which]
                    binding.tvTipLabel.text = "已赏${formatPrice(currentTipAmount)}"
                    binding.rowRiderTip.visibility = View.VISIBLE
                    binding.tvTipFee.text = formatPrice(currentTipAmount)
                    updateTotalDisplay()
                    Toast.makeText(
                        this,
                        "已向王师傅打赏 ${formatPrice(currentTipAmount)}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }

    private fun startLiveTrackingTimer() {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(remainingSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingSeconds = millisUntilFinished / 1000L
                updateCountdownText()
            }

            override fun onFinish() {
                remainingSeconds = 0L
                binding.tvOrderStatusTitle.text = "订单已送达"
                binding.tvEtaCountdown.text = "已于 12:18 准时送达"
                binding.tvDistanceHint.text = "已放至指定位置"
                binding.deliveryMapView.setRiderProgress(0.96f)
                updateStepProgress(activeStep = 4)
            }
        }.start()
    }

    private fun updateCountdownText() {
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        binding.tvEtaCountdown.text = String.format(
            Locale.getDefault(),
            "预计 12:18 送达 · 剩 %02d 分 %02d 秒",
            mins,
            secs
        )
        val remainingMeters = ((1f - riderProgress) * 1650).toInt().coerceAtLeast(80)
        binding.tvDistanceHint.text = "距您 ${remainingMeters}m"
    }

    private fun updateStepProgress(activeStep: Int) {
        val activeColor = ContextCompat.getColor(this, R.color.brand_orange)
        val inactiveColor = ContextCompat.getColor(this, R.color.divider_line)
        val textActive = ContextCompat.getColor(this, R.color.brand_orange)
        val textDone = ContextCompat.getColor(this, R.color.text_secondary)
        val textPending = ContextCompat.getColor(this, R.color.text_muted)

        binding.lineStep1Bg.setBackgroundColor(if (activeStep >= 2) activeColor else inactiveColor)
        binding.lineStep2Bg.setBackgroundColor(if (activeStep >= 3) activeColor else inactiveColor)
        binding.lineStep3Bg.setBackgroundColor(if (activeStep >= 4) activeColor else inactiveColor)

        binding.dotStep4.setBackgroundResource(
            if (activeStep >= 4) R.drawable.bg_rider_avatar else R.drawable.bg_circle_translucent
        )

        binding.tvStep1.setTextColor(textDone)
        binding.tvStep2.setTextColor(textDone)
        binding.tvStep3.setTextColor(if (activeStep == 3) textActive else textDone)
        binding.tvStep4.setTextColor(if (activeStep == 4) textActive else textPending)
    }

    private fun updateTotalDisplay() {
        val finalTotal = baseTotalAmount + currentTipAmount
        binding.tvActualTotal.text = formatPrice(finalTotal)
    }

    private fun formatPrice(value: Double): String {
        return String.format(Locale.getDefault(), "¥%.1f", value)
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    private class DishAdapter(
        private val items: List<DishItem>
    ) : RecyclerView.Adapter<DishAdapter.DishViewHolder>() {

        class DishViewHolder(val binding: ItemOrderDishBinding) :
            RecyclerView.ViewHolder(binding.root)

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
            holder.binding.tvDishName.text = item.name
            holder.binding.tvDishSpec.text = item.spec
            holder.binding.tvDishQty.text = "x${item.quantity}"
            holder.binding.tvDishPrice.text = String.format(Locale.getDefault(), "¥%.1f", item.price)
        }

        override fun getItemCount(): Int = items.size
    }
}
