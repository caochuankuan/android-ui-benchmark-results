package com.example.wealthdashboard

import android.graphics.Typeface
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wealthdashboard.databinding.ActivityMainBinding
import com.example.wealthdashboard.view.AssetSlice
import com.example.wealthdashboard.view.ChartPoint
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var holdingAdapter: HoldingAdapter

    private enum class ChartPeriod { SEVEN_DAYS, ONE_MONTH }
    private enum class SortMode { BY_AMOUNT, BY_PROFIT }

    private var isAmountHidden = false
    private var currentPeriod = ChartPeriod.SEVEN_DAYS
    private var currentSortMode = SortMode.BY_AMOUNT

    private val currencyFormat = DecimalFormat("#,##0.00")

    // Mock 持仓产品数据（覆盖现金、固收、权益 3 大类与 4 种风险等级）
    private val mockProducts = listOf(
        HoldingProduct(
            id = "p1",
            name = "活钱宝货币基金",
            category = "现金",
            riskLevel = RiskLevel.LOW,
            holdingAmount = 85000.00,
            dailyProfit = 5.42,
            dailyRatePercent = 0.01
        ),
        HoldingProduct(
            id = "p2",
            name = "安盈纯债30天持有A",
            category = "固收",
            riskLevel = RiskLevel.MEDIUM_LOW,
            holdingAmount = 145200.00,
            dailyProfit = 168.40,
            dailyRatePercent = 0.12
        ),
        HoldingProduct(
            id = "p3",
            name = "稳健红利混合精选",
            category = "权益",
            riskLevel = RiskLevel.MEDIUM,
            holdingAmount = 76820.50,
            dailyProfit = 342.18,
            dailyRatePercent = 0.45
        ),
        HoldingProduct(
            id = "p4",
            name = "沪深300指数增强C",
            category = "权益",
            riskLevel = RiskLevel.MEDIUM_HIGH,
            holdingAmount = 61400.00,
            dailyProfit = -89.20,
            dailyRatePercent = -0.15
        )
    )

    // Mock 近 7 日收益数据
    private val sevenDayEarnings = listOf(
        ChartPoint("11-25", 142.50f),
        ChartPoint("11-26", 215.80f),
        ChartPoint("11-27", 188.20f),
        ChartPoint("11-28", 296.40f),
        ChartPoint("11-29", 264.10f),
        ChartPoint("11-30", 352.60f),
        ChartPoint("12-01", 426.80f)
    )

    // Mock 近 1 月收益数据
    private val oneMonthEarnings = listOf(
        ChartPoint("11-03", 120.0f),
        ChartPoint("11-06", 310.5f),
        ChartPoint("11-09", 275.2f),
        ChartPoint("11-12", 460.8f),
        ChartPoint("11-15", 520.4f),
        ChartPoint("11-18", 485.0f),
        ChartPoint("11-21", 640.6f),
        ChartPoint("11-24", 712.3f),
        ChartPoint("11-27", 805.9f),
        ChartPoint("12-01", 968.4f)
    )

    private val totalAssets: Double by lazy { mockProducts.sumOf { it.holdingAmount } }
    private val yesterdayProfit: Double by lazy { mockProducts.sumOf { it.dailyProfit } }
    private val cumulativeProfit: Double = 29310.20
    private val cumulativeRatePercent: Double = 8.64

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()

        renderHeroCard()
        renderEarningsChart()
        renderAssetDistribution()
        renderHoldingsList()
    }

    private fun setupRecyclerView() {
        holdingAdapter = HoldingAdapter { product ->
            val profitPrefix = if (product.dailyProfit >= 0) "+" else ""
            val message = "${product.name} · 最新日收益 $profitPrefix${currencyFormat.format(product.dailyProfit)} 元"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
        binding.rvHoldings.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = holdingAdapter
        }
    }

    private fun setupClickListeners() {
        // 总资产隐私脱敏切换
        binding.btnToggleVisibility.setOnClickListener {
            isAmountHidden = !isAmountHidden
            renderHeroCard()
            renderEarningsChart()
            renderAssetDistribution()
            holdingAdapter.setAmountHidden(isAmountHidden)
        }

        // 快捷功能入口
        binding.actionDeposit.setOnClickListener {
            Toast.makeText(this, "进入「转入」页面", Toast.LENGTH_SHORT).show()
        }
        binding.actionWithdraw.setOnClickListener {
            Toast.makeText(this, "进入「转出」页面", Toast.LENGTH_SHORT).show()
        }
        binding.actionAutoInvest.setOnClickListener {
            Toast.makeText(this, "查看「定投计划」：当前 2 笔进行中", Toast.LENGTH_SHORT).show()
        }
        binding.actionBill.setOnClickListener {
            Toast.makeText(this, "查看「收益账单」明细", Toast.LENGTH_SHORT).show()
        }

        // 收益走势周期切换
        binding.tabSevenDays.setOnClickListener {
            if (currentPeriod != ChartPeriod.SEVEN_DAYS) {
                currentPeriod = ChartPeriod.SEVEN_DAYS
                renderEarningsChart()
            }
        }
        binding.tabOneMonth.setOnClickListener {
            if (currentPeriod != ChartPeriod.ONE_MONTH) {
                currentPeriod = ChartPeriod.ONE_MONTH
                renderEarningsChart()
            }
        }

        // 持仓列表排序切换
        binding.tabSortByAmount.setOnClickListener {
            if (currentSortMode != SortMode.BY_AMOUNT) {
                currentSortMode = SortMode.BY_AMOUNT
                renderHoldingsList()
            }
        }
        binding.tabSortByProfit.setOnClickListener {
            if (currentSortMode != SortMode.BY_PROFIT) {
                currentSortMode = SortMode.BY_PROFIT
                renderHoldingsList()
            }
        }
    }

    private fun renderHeroCard() {
        binding.btnToggleVisibility.setImageResource(
            if (isAmountHidden) R.drawable.ic_eye_closed else R.drawable.ic_eye_open
        )

        binding.tvTotalAssetAmount.text = if (isAmountHidden) {
            "¥ ****"
        } else {
            "¥ ${currencyFormat.format(totalAssets)}"
        }

        val isYesterdayUp = yesterdayProfit >= 0.0
        val yesterdayColor = ContextCompat.getColor(
            this,
            if (isYesterdayUp) R.color.profit_up_on_dark else R.color.profit_down_on_dark
        )
        binding.tvYesterdayProfit.setTextColor(yesterdayColor)
        binding.tvYesterdayProfit.text = if (isAmountHidden) {
            "****"
        } else {
            val sign = if (isYesterdayUp) "+" else ""
            "$sign${currencyFormat.format(yesterdayProfit)}"
        }

        val isCumulativeUp = cumulativeRatePercent >= 0.0
        val cumulativeColor = ContextCompat.getColor(
            this,
            if (isCumulativeUp) R.color.profit_up_on_dark else R.color.profit_down_on_dark
        )
        val rateSign = if (isCumulativeUp) "+" else ""
        binding.tvCumulativeRate.setTextColor(cumulativeColor)
        binding.tvCumulativeRate.text = String.format("%s%.2f%%", rateSign, cumulativeRatePercent)

        binding.tvCumulativeProfit.text = if (isAmountHidden) {
            "****"
        } else {
            val profitSign = if (cumulativeProfit >= 0.0) "+" else ""
            "$profitSign${currencyFormat.format(cumulativeProfit)}"
        }
    }

    private fun renderEarningsChart() {
        val isSevenDays = currentPeriod == ChartPeriod.SEVEN_DAYS
        val primaryColor = ContextCompat.getColor(this, R.color.text_primary)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)

        binding.tabSevenDays.apply {
            setBackgroundResource(if (isSevenDays) R.drawable.bg_segment_selected else 0)
            setTextColor(if (isSevenDays) primaryColor else secondaryColor)
            setTypeface(null, if (isSevenDays) Typeface.BOLD else Typeface.NORMAL)
        }
        binding.tabOneMonth.apply {
            setBackgroundResource(if (!isSevenDays) R.drawable.bg_segment_selected else 0)
            setTextColor(if (!isSevenDays) primaryColor else secondaryColor)
            setTypeface(null, if (!isSevenDays) Typeface.BOLD else Typeface.NORMAL)
        }

        val data = if (isSevenDays) sevenDayEarnings else oneMonthEarnings
        val periodSum = data.sumOf { it.value.toDouble() }
        val isPositive = periodSum >= 0.0

        binding.tvPeriodSummaryLabel.text = if (isSevenDays) "近7日累计收益" else "近1月累计收益"
        binding.tvPeriodSummaryValue.setTextColor(
            ContextCompat.getColor(
                this,
                if (isPositive) R.color.profit_up else R.color.profit_down
            )
        )
        binding.tvPeriodSummaryValue.text = if (isAmountHidden) {
            "****"
        } else {
            val sign = if (isPositive) "+" else ""
            "${sign}¥ ${currencyFormat.format(periodSum)}"
        }

        binding.earningsLineChart.setAmountHidden(isAmountHidden)
        binding.earningsLineChart.setData(data)
    }

    private fun renderAssetDistribution() {
        val cashAmount = mockProducts.filter { it.category == "现金" }.sumOf { it.holdingAmount }
        val fixedAmount = mockProducts.filter { it.category == "固收" }.sumOf { it.holdingAmount }
        val equityAmount = mockProducts.filter { it.category == "权益" }.sumOf { it.holdingAmount }

        val cashRatio = (cashAmount / totalAssets).toFloat()
        val fixedRatio = (fixedAmount / totalAssets).toFloat()
        val equityRatio = (equityAmount / totalAssets).toFloat()

        binding.assetDonutChart.setSlices(
            listOf(
                AssetSlice("现金管理", cashAmount, cashRatio, ContextCompat.getColor(this, R.color.asset_cash)),
                AssetSlice("稳健固收", fixedAmount, fixedRatio, ContextCompat.getColor(this, R.color.asset_fixed)),
                AssetSlice("进取权益", equityAmount, equityRatio, ContextCompat.getColor(this, R.color.asset_equity))
            )
        )

        binding.tvCashPercent.text = String.format("%.1f%%", cashRatio * 100f)
        binding.tvFixedPercent.text = String.format("%.1f%%", fixedRatio * 100f)
        binding.tvEquityPercent.text = String.format("%.1f%%", equityRatio * 100f)

        binding.tvCashAmount.text = if (isAmountHidden) "****" else "¥${currencyFormat.format(cashAmount)}"
        binding.tvFixedAmount.text = if (isAmountHidden) "****" else "¥${currencyFormat.format(fixedAmount)}"
        binding.tvEquityAmount.text = if (isAmountHidden) "****" else "¥${currencyFormat.format(equityAmount)}"
    }

    private fun renderHoldingsList() {
        val isByAmount = currentSortMode == SortMode.BY_AMOUNT
        val primaryColor = ContextCompat.getColor(this, R.color.text_primary)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)

        binding.tabSortByAmount.apply {
            setBackgroundResource(if (isByAmount) R.drawable.bg_segment_selected else 0)
            setTextColor(if (isByAmount) primaryColor else secondaryColor)
            setTypeface(null, if (isByAmount) Typeface.BOLD else Typeface.NORMAL)
        }
        binding.tabSortByProfit.apply {
            setBackgroundResource(if (!isByAmount) R.drawable.bg_segment_selected else 0)
            setTextColor(if (!isByAmount) primaryColor else secondaryColor)
            setTypeface(null, if (!isByAmount) Typeface.BOLD else Typeface.NORMAL)
        }

        val sortedList = when (currentSortMode) {
            SortMode.BY_AMOUNT -> mockProducts.sortedByDescending { it.holdingAmount }
            SortMode.BY_PROFIT -> mockProducts.sortedByDescending { it.dailyProfit }
        }
        binding.tvHoldingsTitle.text = "我的持仓 (${sortedList.size})"
        holdingAdapter.submitList(sortedList, totalAssets)
        holdingAdapter.setAmountHidden(isAmountHidden)
    }
}
