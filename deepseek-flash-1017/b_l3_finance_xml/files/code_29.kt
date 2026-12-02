package com.example.wealthdash

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wealthdash.databinding.ActivityMainBinding
import com.example.wealthdash.widget.DonutChartView
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private enum class Period { WEEK, MONTH }
    private enum class SortMode { PROFIT, AMOUNT }

    private lateinit var binding: ActivityMainBinding
    private lateinit var holdingAdapter: HoldingAdapter

    private var amountVisible = true
    private var currentPeriod = Period.WEEK
    private var currentSort = SortMode.PROFIT

    // ==================== Mock 数据 ====================
    private val allHoldings: List<Holding> = listOf(
        Holding(
            name = "稳盈货币A",
            riskLabel = "低风险",
            riskLevel = RiskLevel.LOW,
            amount = 105_000.00,
            dayProfit = 12.36,
            rate = 2.14
        ),
        Holding(
            name = "安享债券180天",
            riskLabel = "中低风险",
            riskLevel = RiskLevel.MID_LOW,
            amount = 125_000.00,
            dayProfit = 45.80,
            rate = 3.68
        ),
        Holding(
            name = "沪深300指数增强",
            riskLabel = "中风险",
            riskLevel = RiskLevel.MID,
            amount = 68_000.00,
            dayProfit = 96.42,
            rate = 8.45
        ),
        Holding(
            name = "全球科技精选(QDII)",
            riskLabel = "中高风险",
            riskLevel = RiskLevel.MID_HIGH,
            amount = 30_560.42,
            dayProfit = -28.65,
            rate = -3.26
        )
    )

    private val weekProfits: List<Float> =
        listOf(128.40f, -42.30f, 186.20f, 95.60f, -33.10f, 214.50f, 186.35f)
    private val weekLabels: List<String> =
        listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")

    private val monthProfits: List<Float> = listOf(
        -12.4f, 45.2f, 88.6f, -23.5f, 132.8f, 76.4f, -18.9f, 96.2f, 154.7f, 62.3f,
        28.5f, -35.8f, 178.4f, 92.6f, 45.1f, 118.9f, -42.6f, 205.3f, 88.7f, 34.2f,
        156.8f, -28.4f, 132.5f, 76.9f, 98.4f, -15.7f, 186.3f, 124.8f, 62.4f, 186.35f
    )
    private val monthLabels: List<String> = (1..30).map { "${it}日" }

    // ==================== 格式化工具 ====================
    private val moneyFormat = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.CHINA))
    private val signedFormat = DecimalFormat("+#,##0.00;-#,##0.00", DecimalFormatSymbols(Locale.CHINA))
    private val signedPctFormat =
        DecimalFormat("+#,##0.00'%';-#,##0.00'%'", DecimalFormatSymbols(Locale.CHINA))

    // ==================== 派生数据 ====================
    private val totalAssets: Double = allHoldings.sumOf { it.amount }
    private val yesterdayProfit: Double = allHoldings.sumOf { it.dayProfit }
    private val cumulativeRate: Double = 8.62

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupListeners()

        renderAssetCard()
        renderDistribution()
        switchPeriod(Period.WEEK)
        switchSort(SortMode.PROFIT)
    }

    // ==================== 初始化 ====================

    private fun setupRecyclerView() {
        holdingAdapter = HoldingAdapter()
        binding.rvHoldings.layoutManager = LinearLayoutManager(this)
        binding.rvHoldings.isNestedScrollingEnabled = false
        binding.rvHoldings.adapter = holdingAdapter
    }

    private fun setupListeners() {
        binding.ivEye.setOnClickListener {
            amountVisible = !amountVisible
            renderAssetCard()
        }

        binding.tabWeek.setOnClickListener { switchPeriod(Period.WEEK) }
        binding.tabMonth.setOnClickListener { switchPeriod(Period.MONTH) }

        binding.sortByProfit.setOnClickListener { switchSort(SortMode.PROFIT) }
        binding.sortByAmount.setOnClickListener { switchSort(SortMode.AMOUNT) }

        binding.actionTransferIn.setOnClickListener { showToast("转入") }
        binding.actionTransferOut.setOnClickListener { showToast("转出") }
        binding.actionPlan.setOnClickListener { showToast("定投计划") }
        binding.actionBill.setOnClickListener { showToast("收益账单") }
    }

    // ==================== 总资产卡片 ====================

    private fun renderAssetCard() = with(binding) {
        val context = this@MainActivity
        val upColor = ContextCompat.getColor(context, R.color.up_red_on_dark)
        val downColor = ContextCompat.getColor(context, R.color.down_green_on_dark)
        val maskedColor = ContextCompat.getColor(context, R.color.asset_text_muted)

        if (amountVisible) {
            tvTotalAmount.text = moneyFormat.format(totalAssets)
            tvYesterdayProfit.text = signedFormat.format(yesterdayProfit)
            tvTotalRate.text = signedPctFormat.format(cumulativeRate)

            tvYesterdayProfit.setTextColor(if (yesterdayProfit >= 0) upColor else downColor)
            tvTotalRate.setTextColor(if (cumulativeRate >= 0) upColor else downColor)

            ivEye.setImageResource(R.drawable.ic_eye_open)
        } else {
            tvTotalAmount.text = "••••••"
            tvYesterdayProfit.text = "••••"
            tvTotalRate.text = "••••"

            tvYesterdayProfit.setTextColor(maskedColor)
            tvTotalRate.setTextColor(maskedColor)

            ivEye.setImageResource(R.drawable.ic_eye_closed)
        }
    }

    // ==================== 资产分布环 ====================

    private fun renderDistribution() {
        val cash = allHoldings.filter { it.riskLevel == RiskLevel.LOW }.sumOf { it.amount }
        val fixed = allHoldings.filter { it.riskLevel == RiskLevel.MID_LOW }.sumOf { it.amount }
        val equity = allHoldings
            .filter { it.riskLevel == RiskLevel.MID || it.riskLevel == RiskLevel.MID_HIGH }
            .sumOf { it.amount }

        val total = cash + fixed + equity
        if (total <= 0.0) return

        binding.donutChart.setData(
            listOf(
                DonutChartView.Slice(
                    cash.toFloat(),
                    ContextCompat.getColor(this, R.color.donut_cash)
                ),
                DonutChartView.Slice(
                    fixed.toFloat(),
                    ContextCompat.getColor(this, R.color.donut_fixed)
                ),
                DonutChartView.Slice(
                    equity.toFloat(),
                    ContextCompat.getColor(this, R.color.donut_equity)
                )
            )
        )

        binding.tvCashPct.text = formatPercent(cash / total * 100)
        binding.tvFixedPct.text = formatPercent(fixed / total * 100)
        binding.tvEquityPct.text = formatPercent(equity / total * 100)
    }

    // ==================== 走势周期切换 ====================

    private fun switchPeriod(period: Period) {
        currentPeriod = period

        applyTabStyle(binding.tabWeek, period == Period.WEEK)
        applyTabStyle(binding.tabMonth, period == Period.MONTH)

        val values = if (period == Period.WEEK) weekProfits else monthProfits
        val labels = if (period == Period.WEEK) weekLabels else monthLabels

        binding.lineChart.setData(values, labels)

        val sum = values.sum().toDouble()
        val rangeText = if (period == Period.WEEK) "近7日" else "近1月"
        binding.tvChartSummary.text =
            "$rangeText 累计收益 ${signedFormat.format(sum)} 元"
    }

    // ==================== 持仓排序切换 ====================

    private fun switchSort(mode: SortMode) {
        currentSort = mode

        applyTabStyle(binding.sortByProfit, mode == SortMode.PROFIT)
        applyTabStyle(binding.sortByAmount, mode == SortMode.AMOUNT)

        val sorted = when (mode) {
            SortMode.PROFIT -> allHoldings.sortedByDescending { it.dayProfit }
            SortMode.AMOUNT -> allHoldings.sortedByDescending { it.amount }
        }
        holdingAdapter.submit(sorted)
    }

    // ==================== 通用工具 ====================

    private fun applyTabStyle(tab: TextView, active: Boolean) {
        if (active) {
            tab.setBackgroundResource(R.drawable.bg_tab_active)
            tab.setTextColor(ContextCompat.getColor(this, R.color.white))
        } else {
            tab.background = null
            tab.setTextColor(ContextCompat.getColor(this, R.color.tab_inactive_text))
        }
    }

    private fun formatPercent(value: Double): String =
        String.format(Locale.CHINA, "%.1f%%", value)

    private fun showToast(action: String) {
        Toast.makeText(this, "$action 功能演示", Toast.LENGTH_SHORT).show()
    }
}
