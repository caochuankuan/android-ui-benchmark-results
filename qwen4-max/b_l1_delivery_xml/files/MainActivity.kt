package com.example.foodtrack

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.foodtrack.databinding.ActivityMainBinding
import com.example.foodtrack.databinding.DialogTipBinding
import com.example.foodtrack.databinding.ItemFoodBinding
import com.example.foodtrack.databinding.ItemProgressStepBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    data class FoodItem(
        val name: String,
        val spec: String,
        val qty: Int,
        val price: Double,
        val emoji: String,
        val thumbColorRes: Int
    )

    private val foods = listOf(
        FoodItem("香辣鸡腿堡", "单点 / 微辣", 1, 22.0, "🍔", R.color.thumb_orange),
        FoodItem("黄金脆薯条", "大份 / 番茄酱×2", 1, 12.0, "🍟", R.color.thumb_yellow),
        FoodItem("冰鲜柠檬茶", "中杯 / 少冰三分糖", 2, 9.0, "🥤", R.color.thumb_green),
        FoodItem("葡式蛋挞", "现烤 / 2只装", 2, 6.5, "🥧", R.color.thumb_purple)
    )

    private val deliveryFee = 3.0
    private val packFee = 2.0
    private val discount = 8.0
    private var tipAmount = 0.0

    private val totalDurationMs = 15 * 60 * 1000L
    private var countdownTimer: CountDownTimer? = null
    private var currentStep = 2
    private var feeExpanded = false
    private var delivered = false

    private val stepLabels = listOf("已下单", "商家备餐", "配送中", "已送达")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFoodList()
        setupStepLabels()
        renderSteps()
        setupButtonIcons()
        setupListeners()
        updateFees()

        binding.tvEtaTime.text = SimpleDateFormat("HH:mm", Locale.CHINA)
            .format(Date(System.currentTimeMillis() + totalDurationMs))

        startCountdown()
    }

    private fun setupFoodList() {
        binding.rvFoods.layoutManager = LinearLayoutManager(this)
        binding.rvFoods.adapter = FoodAdapter(foods)
    }

    private fun setupStepLabels() {
        steps().forEachIndexed { index, step ->
            step.tvStepLabel.text = stepLabels[index]
        }
        steps().first().lineLeft.visibility = View.INVISIBLE
        steps().last().lineRight.visibility = View.INVISIBLE
    }

    private fun steps(): List<ItemProgressStepBinding> = listOf(
        binding.stepOrder, binding.stepKitchen, binding.stepDelivery, binding.stepDone
    )

    private fun setupButtonIcons() {
        scaleDrawable(binding.btnContact, R.drawable.ic_phone, 14)
        scaleDrawable(binding.btnTip, R.drawable.ic_gift, 14)
    }

    private fun scaleDrawable(tv: TextView, drawableRes: Int, sizeDp: Int) {
        val d: Drawable = ContextCompat.getDrawable(this, drawableRes)?.mutate() ?: return
        val px = (sizeDp * resources.displayMetrics.density).toInt()
        d.setBounds(0, 0, px, px)
        tv.setCompoundDrawablesRelative(d, null, null, null)
    }

    private fun renderSteps() {
        val active = ContextCompat.getColor(this, R.color.brand_primary)
        val inactive = ContextCompat.getColor(this, R.color.progress_inactive)
        val labelDone = ContextCompat.getColor(this, R.color.text_secondary)
        val labelPending = ContextCompat.getColor(this, R.color.text_tertiary)

        steps().forEachIndexed { index, step ->
            val reached = index <= currentStep
            step.dot.backgroundTintList =
                ColorStateList.valueOf(if (reached) active else inactive)
            step.lineLeft.backgroundTintList =
                ColorStateList.valueOf(if (index <= currentStep) active else inactive)
            step.lineRight.backgroundTintList =
                ColorStateList.valueOf(if (index < currentStep) active else inactive)
            step.tvStepLabel.setTextColor(
                when {
                    index == currentStep -> active
                    reached -> labelDone
                    else -> labelPending
                }
            )
            step.tvStepLabel.setTypeface(
                null,
                if (index == currentStep) android.graphics.Typeface.BOLD
                else android.graphics.Typeface.NORMAL
            )
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            pressFeedback(it) { toast("返回上一页（演示）") }
        }
        binding.btnService.setOnClickListener {
            pressFeedback(it) { toast("已接入在线客服，请稍候…（演示）") }
        }
        binding.btnRecenter.setOnClickListener {
            pressFeedback(it) { toast("已定位到骑手当前位置") }
        }
        binding.btnContact.setOnClickListener {
            pressFeedback(it) { toast("正在拨通骑手虚拟号 170****8842…（演示）") }
        }
        binding.btnTip.setOnClickListener {
            pressFeedback(it) { showTipDialog() }
        }
        binding.layoutFeeToggle.setOnClickListener { toggleFeeDetail() }
    }

    private fun pressFeedback(view: View, action: () -> Unit) {
        view.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80)
            .withEndAction {
                view.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                action()
            }.start()
    }

    private fun startCountdown() {
        countdownTimer = object : CountDownTimer(totalDurationMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSec = millisUntilFinished / 1000
                binding.tvCountdown.text = String.format(
                    Locale.CHINA, "%02d:%02d", totalSec / 60, totalSec % 60
                )
                val fraction = 1f - millisUntilFinished.toFloat() / totalDurationMs
                binding.mapView.setProgress(0.42f + 0.58f * fraction)
            }

            override fun onFinish() {
                onDelivered()
            }
        }.start()
    }

    private fun onDelivered() {
        if (delivered) return
        delivered = true
        currentStep = 3
        renderSteps()
        binding.mapView.setProgress(1f)
        binding.tvStatusTitle.text = "订单已送达"
        binding.tvStatusChip.text = "已完成"
        binding.tvStatusDesc.text = "感谢您的耐心等待，祝您用餐愉快 🎉"
        binding.tvCountdown.text = "00:00"
        binding.tvCountdownSuffix.text = "已送达"
        toast("骑手已送达，请及时取餐～")
    }

    private fun toggleFeeDetail() {
        feeExpanded = !feeExpanded
        binding.feeDetailContainer.visibility = if (feeExpanded) View.VISIBLE else View.GONE
        binding.tvFeeToggle.text = if (feeExpanded) "收起明细" else "费用明细"
        binding.ivFeeChevron.animate()
            .rotation(if (feeExpanded) 180f else 0f)
            .setDuration(200).start()
    }

    private fun showTipDialog() {
        val dialogBinding = DialogTipBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this).setView(dialogBinding.root).create()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        dialogBinding.tipOption2.setOnClickListener { applyTip(2.0); dialog.dismiss() }
        dialogBinding.tipOption5.setOnClickListener { applyTip(5.0); dialog.dismiss() }
        dialogBinding.tipOption10.setOnClickListener { applyTip(10.0); dialog.dismiss() }
        dialogBinding.btnTipCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun applyTip(amount: Double) {
        tipAmount = amount
        updateFees()
        binding.btnTip.text = "已打赏"
        if (!feeExpanded) toggleFeeDetail()
        toast("已打赏 ¥${String.format(Locale.CHINA, "%.0f", amount)}，骑手收到您的心意啦 ❤")
    }

    private fun updateFees() {
        val subtotal = foods.sumOf { it.price * it.qty }
        val total = subtotal + packFee + deliveryFee - discount + tipAmount
        val count = foods.sumOf { it.qty }

        binding.tvItemCount.text = "共 $count 件商品"
        binding.tvSubtotal.text = money(subtotal)
        binding.tvPackFee.text = money(packFee)
        binding.tvDeliveryFee.text = money(deliveryFee)
        binding.tvDiscount.text = "-${money(discount)}"
        binding.tvTotal.text = money(total)
        binding.tvDetailTotal.text = money(total)

        if (tipAmount > 0) {
            binding.rowTip.visibility = View.VISIBLE
            binding.tvTipFee.text = "+${money(tipAmount)}"
        } else {
            binding.rowTip.visibility = View.GONE
        }
    }

    private fun money(v: Double): String =
        String.format(Locale.CHINA, "¥%.1f", v)

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        countdownTimer?.cancel()
        countdownTimer = null
        super.onDestroy()
    }

    private inner class FoodAdapter(
        private val items: List<FoodItem>
    ) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

        inner class FoodViewHolder(val itemBinding: ItemFoodBinding) :
            RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
            val ib = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return FoodViewHolder(ib)
        }

        override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
            val item = items[position]
            with(holder.itemBinding) {
                thumbBg.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(this@MainActivity, item.thumbColorRes)
                )
                tvThumbEmoji.text = item.emoji
                tvFoodName.text = item.name
                tvFoodSpec.text = item.spec
                tvFoodQty.text = "×${item.qty}"
                tvFoodPrice.text = money(item.price)
                root.setOnClickListener {
                    toast("「${item.name}」${item.spec}（演示详情）")
                }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
