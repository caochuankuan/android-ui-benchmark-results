package com.example.wealth

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wealth.databinding.ActivityMainBinding
import com.example.wealth.databinding.ItemProductBinding
import java.text.DecimalFormat
import java.util.Locale
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // ---------- 状态 ----------
    private var masked = false
    private var sortByGain = true
    private var periodDays = 7

    // ---------- Mock 数据 ----------
    data class Product(
        val name: String,
        val badge: String,
        val typeDesc: String,
        val riskLabel: String,
        val accentColor: Int,
        val amount: Double,
        val dailyGain: Double,
        val dailyRate: Double
    )

    private val totalAsset = 1286450.80
    private val yesterdayGain = 1268.42
    private val totalRate = 12.68

    private val cashAmount = 192967.62
    private val fixedAmount = 578902.86
    private val equityAmount = 514580.32

    private val products = listOf(
        Product(
            name = "活期宝·货币A", badge = "货", typeDesc = "货币型 · 随存随取",
            riskLabel = "低风险", accentColor = R.color.teal,
            amount = 192967.62, dailyGain = 12.86, dailyRate = 0.01
        ),
        Product(
            name = "安鑫固收90天", badge = "债", typeDesc = "债券型 · 持有 62 天",
            riskLabel = "中低风险", accentColor = R.color.blue,
            amount = 578902.86, dailyGain = 263.45, dailyRate = 0.05
        ),
        Product(
            name = "沪深300指数增强", badge = "指", typeDesc = "指数型 · 持有 128 天",
            riskLabel = "中高风险", accentColor = R.color.gold,
            amount = 385940.32, dailyGain = 1024.60, dailyRate = 0.27
        ),
        Product(
            name = "全球科技先锋混合", badge = "混", typeDesc = "混合型 · 持有 45 天",
            riskLabel = "高风险", accentColor = R.color.purple,
            amount = 128640.00, dailyGain = -32.49, dailyRate = -0.03
        )
    )

    private val weekValues = listOf(860.2f, -320.5f, 1120.8f, 640.3f, -150.6f, 980.4f, 1268.42f)
    private val weekLabels = (4..10).map { String.format(Locale.CHINA, "06/%02d", it) }

    private val monthValues = listOf(
        210.5f, -180.2f, 420.8f, 350.6f, -90.4f, 510.2f, 620.8f, -240.6f,
        380.5f, 450.2f, 120.6f, -310.8f, 560.4f, 720.6f, 340.2f, -120.5f,
        480.6f, 610.3f, 290.8f, -200.4f, 530.6f, 680.2f, 410.5f,
        860.2f, -320.5f, 1120.8f, 640.3f, -150.6f, 980.4f, 1268.42f
    )
    private val monthLabels =
        (12..31).map { String.format(Locale.CHINA, "05/%02d", it) } +
        (1..10).map { String.format(Locale.CHINA, "06/%02d", it) }

    private val moneyFmt = DecimalFormat("#,##0.00")
    private lateinit var adapter: ProductAdapter

    // ---------- 生命周期 ----------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = ContextCompat.getColor(this, R.color.bg_page)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.bg_page)

        setupList()
        setupListeners()
        applyPeriod(7, animateTabs = false)
        setupDonut()
        renderMoney()
    }

    // ---------- 列表 ----------
    private fun setupList() {
        adapter = ProductAdapter { product ->
            Toast.makeText(this, "「${product.name}」产品详情（演示）", Toast.LENGTH_SHORT).show()
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter
        binding.tvProductCount.text = "${products.size} 只产品"
        submitProducts()
    }

    private fun submitProducts() {
        val sorted = if (sortByGain) {
            products.sortedByDescending { it.dailyGain }
        } else {
            products.sortedByDescending { it.amount }
        }
        adapter.submit(sorted)
    }

    // ---------- 交互 ----------
    private fun setupListeners() {
        binding.ivEye.setOnClickListener {
            masked = !masked
            binding.ivEye.setImageResource(
                if (masked) R.drawable.ic_eye_closed else R.drawable.ic_eye_open
            )
            binding.lineChart.maskValues = masked
            binding.donutChart.setCenterValue(if (masked) "****" else "128.6万")
            renderMoney()
            adapter.notifyDataSetChanged()
        }

        binding.tvTab7.setOnClickListener { applyPeriod(7, animateTabs = true) }
        binding.tvTab30.setOnClickListener { applyPeriod(30, animateTabs = true) }

        binding.tvSort.setOnClickListener {
            sortByGain = !sortByGain
            binding.tvSort.text = if (sortByGain) "收益优先" else "金额优先"
            submitProducts()
            Toast.makeText(
                this,
                if (sortByGain) "已按昨日收益从高到低排序" else "已按持有金额从高到低排序",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.qaTransferIn.setOnClickListener { quickToast("转入") }
        binding.qaTransferOut.setOnClickListener { quickToast("转出") }
        binding.qaPlan.setOnClickListener { quickToast("定投计划") }
        binding.qaBill.setOnClickListener { quickToast("收益账单") }
        binding.ivBell.setOnClickListener { quickToast("消息中心") }
    }

    private fun quickToast(name: String) {
        Toast.makeText(this, "$name 功能入口（演示）", Toast.LENGTH_SHORT).show()
    }

    // ---------- 周期 Tab ----------
    private fun applyPeriod(days: Int, animateTabs: Boolean) {
        periodDays = days
        val isWeek = days == 7

        styleTab(binding.tvTab7, isWeek)
        styleTab(binding.tvTab30, !isWeek)

        if (isWeek) {
            binding.lineChart.setData(weekValues, weekLabels)
        } else {
            binding.lineChart.setData(monthValues, monthLabels)
        }
        binding.lineChart.maskValues = masked

        binding.tvChartSumLabel.text = if (isWeek) "近7日累计收益 (元)" else "近1月累计收益 (元)"
        renderChartSum()

        if (animateTabs) {
            val target = if (isWeek) binding.tvTab7 else binding.tvTab30
            target.animate().scaleX(1.06f).scaleY(1.06f).setDuration(90L)
                .withEndAction {
                    target.animate().scaleX(1f).scaleY(1f).setDuration(90L).start()
                }.start()
        }
    }

    private fun styleTab(tab: TextView, selected: Boolean) {
        if (selected) {
            tab.setBackgroundResource(R.drawable.bg_tab_selected)
            tab.setTextColor(ContextCompat.getColor(this, R.color.gold_on))
            tab.paint.isFakeBoldText = true
        } else {
            tab.background = null
            tab.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            tab.paint.isFakeBoldText = false
        }
        tab.invalidate()
    }

    // ---------- 环形图 ----------
    private fun setupDonut() {
        binding.donutChart.setData(
            listOf(
                DonutChartView.Segment(cashAmount.toFloat(), ContextCompat.getColor(this, R.color.teal)),
                DonutChartView.Segment(fixedAmount.toFloat(), ContextCompat.getColor(this, R.color.blue)),
                DonutChartView.Segment(equityAmount.toFloat(), ContextCompat.getColor(this, R.color.gold))
            ),
            if (masked) "****" else "128.6万"
        )
        binding.tvCashPercent.text = percentText(cashAmount)
        binding.tvFixedPercent.text = percentText(fixedAmount)
        binding.tvEquityPercent.text = percentText(equityAmount)
    }

    private fun percentText(part: Double): String =
        String.format(Locale.CHINA, "%.0f%%", part / totalAsset * 100)

    // ---------- 金额渲染（脱敏联动） ----------
    private fun renderMoney() {
        binding.tvTotalAmount.text = if (masked) "****" else moneyFmt.format(totalAsset)

        binding.tvYesterdayGain.text =
            if (masked) "****" else signedMoney(yesterdayGain)
        binding.tvYesterdayGain.setTextColor(
            ContextCompat.getColor(this, if (masked) R.color.text_secondary else semanticColor(yesterdayGain))
        )

        binding.tvTotalRate.text = String.format(Locale.CHINA, "%+.2f%%", totalRate)
        binding.tvTotalRate.setBackgroundResource(
            if (totalRate >= 0) R.drawable.bg_chip_gain else R.drawable.bg_chip_loss
        )
        binding.tvTotalRate.setTextColor(
            ContextCompat.getColor(this, semanticColor(totalRate))
        )

        binding.tvCashAmount.text = if (masked) "****" else moneyFmt.format(cashAmount)
        binding.tvFixedAmount.text = if (masked) "****" else moneyFmt.format(fixedAmount)
        binding.tvEquityAmount.text = if (masked) "****" else moneyFmt.format(equityAmount)

        renderChartSum()
    }

    private fun renderChartSum() {
        val sum = if (periodDays == 7) weekValues.sum() else monthValues.sum()
        binding.tvChartSum.text = if (masked) "****" else signedMoney(sum.toDouble())
        binding.tvChartSum.setTextColor(
            ContextCompat.getColor(this, if (masked) R.color.text_secondary else semanticColor(sum.toDouble()))
        )
    }

    private fun signedMoney(v: Double): String =
        (if (v >= 0) "+" else "-") + moneyFmt.format(abs(v))

    private fun semanticColor(v: Double): Int = if (v >= 0) R.color.gain else R.color.loss

    private fun alphaColor(colorRes: Int, alpha: Int): Int {
        val c = ContextCompat.getColor(this, colorRes)
        return (alpha shl 24) or (c and 0x00FFFFFF)
    }

    // ---------- 持仓适配器 ----------
    inner class ProductAdapter(
        private val onClick: (Product) -> Unit
    ) : RecyclerView.Adapter<ProductAdapter.VH>() {

        private val items = mutableListOf<Product>()

        fun submit(list: List<Product>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        inner class VH(val itemBinding: ItemProductBinding) :
            RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val p = items[position]
            val b = holder.itemBinding
            val accent = ContextCompat.getColor(this@MainActivity, p.accentColor)
            val accentBg = alphaColor(p.accentColor, 0x26)

            b.tvBadge.text = p.badge
            b.tvBadge.setTextColor(accent)
            b.tvBadge.backgroundTintList = ColorStateList.valueOf(accentBg)

            b.tvProductName.text = p.name
            b.tvProductType.text = p.typeDesc

            b.tvRiskTag.text = p.riskLabel
            b.tvRiskTag.setTextColor(accent)
            b.tvRiskTag.backgroundTintList = ColorStateList.valueOf(accentBg)

            b.tvAmount.text = if (masked) "****" else moneyFmt.format(p.amount)

            val gainColor = ContextCompat.getColor(
                this@MainActivity,
                if (masked) R.color.text_secondary else semanticColor(p.dailyGain)
            )
            b.tvDailyGain.text = if (masked) "****" else signedMoney(p.dailyGain)
            b.tvDailyGain.setTextColor(gainColor)

            b.tvDailyRate.text = String.format(Locale.CHINA, "%+.2f%%", p.dailyRate)
            b.tvDailyRate.setTextColor(
                if (masked) ContextCompat.getColor(this@MainActivity, R.color.text_tertiary)
                else gainColor
            )

            b.root.setOnClickListener { onClick(p) }
        }
    }
}
