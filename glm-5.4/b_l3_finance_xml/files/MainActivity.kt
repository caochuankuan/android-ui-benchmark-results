package com.example.assetdashboard

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.assetdashboard.databinding.ActivityMainBinding
import com.example.assetdashboard.model.Holding
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val holdingAdapter = HoldingAdapter()

    private var isAmountVisible = true
    private var isWeekPeriod = true
    private var sortMode = SortMode.BY_PROFIT
    private var sortAscending = false

    private enum class SortMode { BY_PROFIT, BY_AMOUNT }

    // ---- Mock 数据 ----
    private val totalAsset = 286540.28
    private val yesterdayProfit = 128.66
    private val totalProfitRate = 0.0532

    private val weekTrend = listOf(-36.2f, 52.8f, 18.4f, -12.6f, 88.3f, -20.1f, 128.66f)
    private val monthTrend = listOf(
        -42f, 15f, 63f, 30f, -18f, 72f, 55f, -35f, 92f, 40f,
        -10f, 66f, 120f, 84f, -25f, 48f, 95f, 30f, 60f, 128.66f
    )

    private val distribution = listOf(0.20f, 0.45f, 0.35f)

    private val holdings = mutableListOf(
        Holding(
            name = "稳盈债券增强 90 天", riskLabel = "低风险",
            riskTagBg = R.drawable.bg_tag_low, riskTagColor = R.color.tag_blue_text,
            amount = 52300.00, dailyProfit = 11.80, dailyProfitRate = 0.02
        ),
        Holding(
            name = "沪深 300 指数增强 A", riskLabel = "高风险",
            riskTagBg = R.drawable.bg_tag_high, riskTagColor = R.color.tag_red_text,
            amount = 98500.00, dailyProfit = 186.42, dailyProfitRate = 0.19
        ),
        Holding(
            name = "安心活期宝", riskLabel = "低风险",
            riskTagBg = R.drawable.bg_tag_low, riskTagColor = R.color.tag_blue_text,
            amount = 35200.00, dailyProfit = 2.75, dailyProfitRate = 0.01
        ),
        Holding(
            name = "优选混合 FOF 三期", riskLabel = "中风险",
            riskTagBg = R.drawable.bg_tag_mid, riskTagColor = R.color.tag_orange_text,
            amount = 100540.28, dailyProfit = -72.31, dailyProfitRate = -0.07
        )
    )

    private val moneyFmt = DecimalFormat("#,##0.00")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTotalCard()
        setupQuickActions()
        setupTrendChart()
        setupDistribution()
        setupHoldings()
    }

    // ---- 1. 总资产卡片 ----
    private fun setupTotalCard() {
        renderAssetCard()
        binding.ivEye.setOnClickListener {
            isAmountVisible = !isAmountVisible
            binding.ivEye.setImageResource(
                if (isAmountVisible) R.drawable.ic_eye_open else R.drawable.ic_eye_closed
            )
            renderAssetCard()
        }
    }

    private fun renderAssetCard() {
        val profitColor = ContextCompat.getColor(
            this, if (yesterdayProfit >= 0) R.color.rise_red else R.color.fall_green
        )
        // 卡片深色底上，涨跌色采用更亮的版本
        val brightProfitColor = if (yesterdayProfit >= 0) 0xFFFF8A8D.toInt() else 0xFF6FE39C.toInt()

        if (isAmountVisible) {
            binding.tvTotalAsset.text = "¥ ${moneyFmt.format(totalAsset)}"
            binding.tvYesterdayProfit.text =
                (if (yesterdayProfit >= 0) "+" else "") + moneyFmt.format(yesterdayProfit)
            binding.tvTotalProfitRate.text =
                (if (totalProfitRate >= 0) "+" else "") + String.format("%.2f", totalProfitRate * 100) + "%"
        } else {
            binding.tvTotalAsset.text = "¥ ****.**"
            binding.tvYesterdayProfit.text = "+****"
            binding.tvTotalProfitRate.text = "+**.**%"
        }
        binding.tvYesterdayProfit.setTextColor(brightProfitColor)
        binding.tvTotalProfitRate.setTextColor(brightProfitColor)
        @Suppress("UNUSED_EXPRESSION") profitColor // 语义色在列表项中使用，此处保留深色卡片专用亮色
    }

    // ---- 3. 快捷功能入口 ----
    private fun setupQuickActions() {
        binding.quickTransferIn.setOnClickListener { showToast("转入") }
        binding.quickTransferOut.setOnClickListener { showToast("转出") }
        binding.quickPlan.setOnClickListener { showToast("定投计划") }
        binding.quickBill.setOnClickListener { showToast("收益账单") }
    }

    private fun showToast(action: String) {
        Toast.makeText(this, "即将打开「$action」", Toast.LENGTH_SHORT).show()
    }

    // ---- 2a. 收益走势：周期 Tab 切换 ----
    private fun setupTrendChart() {
        applyPeriod()
        binding.tvPeriodWeek.setOnClickListener {
            if (!isWeekPeriod) {
                isWeekPeriod = true
                applyPeriod()
            }
        }
        binding.tvPeriodMonth.setOnClickListener {
            if (isWeekPeriod) {
                isWeekPeriod = false
                applyPeriod()
            }
        }
    }

    private fun applyPeriod() {
        binding.tvPeriodWeek.isSelected = isWeekPeriod
        binding.tvPeriodMonth.isSelected = !isWeekPeriod
        binding.tvPeriodWeek.setTextColor(
            ContextCompat.getColor(this, if (isWeekPeriod) R.color.white else R.color.primary_dark)
        )
        binding.tvPeriodMonth.setTextColor(
            ContextCompat.getColor(this, if (!isWeekPeriod) R.color.white else R.color.primary_dark)
        )
        binding.lineChartView.setData(if (isWeekPeriod) weekTrend else monthTrend)
    }

    // ---- 2b. 资产分布环形图 ----
    private fun setupDistribution() {
        binding.donutChartView.setRatios(distribution)
        binding.tvCashRatio.text = String.format("%.1f%%", distribution[0] * 100)
        binding.tvFixedRatio.text = String.format("%.1f%%", distribution[1] * 100)
        binding.tvEquityRatio.text = String.format("%.1f%%", distribution[2] * 100)
    }

    // ---- 4. 持仓列表与排序 ----
    private fun setupHoldings() {
        binding.rvHoldings.adapter = holdingAdapter
        binding.rvHoldings.itemAnimator = null
        applySort()

        binding.tvSortProfit.setOnClickListener {
            if (sortMode == SortMode.BY_PROFIT) {
                sortAscending = !sortAscending
            } else {
                sortMode = SortMode.BY_PROFIT
                sortAscending = false
            }
            applySort()
        }
        binding.tvSortAmount.setOnClickListener {
            if (sortMode == SortMode.BY_AMOUNT) {
                sortAscending = !sortAscending
            } else {
                sortMode = SortMode.BY_AMOUNT
                sortAscending = false
            }
            applySort()
        }
    }

    private fun applySort() {
        val sorted = when (sortMode) {
            SortMode.BY_PROFIT -> holdings.sortedBy { it.dailyProfit }
            SortMode.BY_AMOUNT -> holdings.sortedBy { it.amount }
        }.let { if (sortAscending) it else it.reversed() }

        holdingAdapter.submitList(sorted)

        binding.tvSortProfit.isSelected = sortMode == SortMode.BY_PROFIT
        binding.tvSortAmount.isSelected = sortMode == SortMode.BY_AMOUNT
        binding.tvSortProfit.setTextColor(
            ContextCompat.getColor(
                this,
                if (sortMode == SortMode.BY_PROFIT) R.color.primary else R.color.text_secondary
            )
        )
        binding.tvSortAmount.setTextColor(
            ContextCompat.getColor(
                this,
                if (sortMode == SortMode.BY_AMOUNT) R.color.primary else R.color.text_secondary
            )
        )
        // 箭头指示排序方向
        val arrow = if (sortAscending) " ↑" else " ↓"
        binding.tvSortProfit.text = getString(R.string.sort_by_profit) +
            if (sortMode == SortMode.BY_PROFIT) arrow else ""
        binding.tvSortAmount.text = getString(R.string.sort_by_amount) +
            if (sortMode == SortMode.BY_AMOUNT) arrow else ""
    }
}
