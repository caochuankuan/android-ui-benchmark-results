package com.example.wealthdashboard

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wealthdashboard.databinding.ActivityMainBinding
import java.text.DecimalFormat
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var holdingAdapter: HoldingProductAdapter

    private val moneyFormat = DecimalFormat("#,##0.00")

    // 状态字段
    private var isAmountVisible = true
    private var isSevenDaySelected = true
    private var sortCriterion = SortCriterion.AMOUNT
    private var isSortDescending = true

    // Mock 核心资产数据
    private val totalAsset = 486920.58
    private val yesterdayReturn = 1248.36
    private val totalReturn = 42618.90
    private val totalReturnRate = 9.59

    // Mock 7日 / 1月收益曲线数据
    private val sevenDayPoints = listOf(
        ChartPoint("11-25", 320.5f),
        ChartPoint("11-26", 640.2f),
        ChartPoint("11-27", 510.8f),
        ChartPoint("11-28", 1180.0f),
        ChartPoint("11-29", 1890.4f),
        ChartPoint("11-30", 2410.6f),
        ChartPoint("12-01", 3658.9f)
    )

    private val oneMonthPoints = listOf(
        ChartPoint("11-02", 850.0f),
        ChartPoint("11-06", 1920.5f),
        ChartPoint("11-10", 1640.0f),
        ChartPoint("11-14", 3420.8f),
        ChartPoint("11-18", 4890.2f),
        ChartPoint("11-22", 6120.4f),
        ChartPoint("11-26", 7850.0f),
        ChartPoint("12-01", 10460.8f)
    )

    // Mock 持仓产品列表
    private val mockProducts = listOf(
        HoldingProduct(
            id = "p1",
            name = "招商朝朝宝货币增强A",
            categoryDesc = "现金管理 · 灵活申赎",
            riskTag = "R1 低风险",
            riskLevel = RiskLevel.LOW,
            holdingAmount = 128540.00,
            dailyReturn = 18.42,
            returnRate = 2.35
        ),
        HoldingProduct(
            id = "p2",
            name = "稳健添利纯债30天持有",
            categoryDesc = "固收理财 · 稳健票息",
            riskTag = "R2 中低风险",
            riskLevel = RiskLevel.MID,
            holdingAmount = 218140.58,
            dailyReturn = 326.80,
            returnRate = 4.68
        ),
        HoldingProduct(
            id = "p3",
            name = "沪深300指数增强C",
            categoryDesc = "权益基金 · 宽基配置",
            riskTag = "R3 中风险",
            riskLevel = RiskLevel.HIGH,
            holdingAmount = 94240.00,
            dailyReturn = 945.24,
            returnRate = 18.42
        ),
        HoldingProduct(
            id = "p4",
            name = "全球科技精选混合QDII",
            categoryDesc = "海外权益 · 成长赛道",
            riskTag = "R4 中高风险",
            riskLevel = RiskLevel.HIGH,
            holdingAmount = 46000.00,
            dailyReturn = -42.10,
            returnRate = -1.85
        )
    )

    enum class SortCriterion {
        AMOUNT, RETURN
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupHeroCard()
        setupQuickActions()
        setupLineChart()
        setupDonutChart()
        setupHoldingsList()
    }

    private fun setupHeroCard() {
        renderAssetAmounts()
        binding.ivToggleEye.setOnClickListener {
            isAmountVisible = !isAmountVisible
            renderAssetAmounts()
            holdingAdapter.setAmountVisible(isAmountVisible)
        }
    }

    private fun renderAssetAmounts() {
        if (isAmountVisible) {
            binding.ivToggleEye.setImageResource(R.drawable.ic_eye_open)
            binding.tvTotalAssetAmount.text = moneyFormat.format(totalAsset)

            val ySign = if (yesterdayReturn >= 0) "+" else "-"
            binding.tvYesterdayReturn.text = "$ySign${moneyFormat.format(abs(yesterdayReturn))}"

            val tSign = if (totalReturn >= 0) "+" else "-"
            binding.tvTotalReturn.text = "$tSign${moneyFormat.format(abs(totalReturn))}"
        } else {
            binding.ivToggleEye.setImageResource(R.drawable.ic_eye_closed)
            binding.tvTotalAssetAmount.text = "****.**"
            binding.tvYesterdayReturn.text = "****"
            binding.tvTotalReturn.text = "****"
        }

        val yColor = ContextCompat.getColor(
            this,
            if (yesterdayReturn >= 0) R.color.profit_up else R.color.profit_down
        )
        binding.tvYesterdayReturn.setTextColor(yColor)

        val tColor = ContextCompat.getColor(
            this,
            if (totalReturn >= 0) R.color.profit_up else R.color.profit_down
        )
        binding.tvTotalReturn.setTextColor(tColor)
        binding.tvTotalReturnRate.setTextColor(tColor)
        binding.tvTotalReturnRate.setBackgroundResource(
            if (totalReturnRate >= 0) R.drawable.profit_up_bg else R.drawable.profit_down_bg
        )
        val rateSign = if (totalReturnRate >= 0) "+" else "-"
        binding.tvTotalReturnRate.text = String.format("%s%.2f%%", rateSign, abs(totalReturnRate))
    }

    private fun setupQuickActions() {
        binding.actionTransferIn.setOnClickListener {
            showToast("进入「资金转入」")
        }
        binding.actionTransferOut.setOnClickListener {
            showToast("进入「资金转出」")
        }
        binding.actionAutoInvest.setOnClickListener {
            showToast("查看「定投计划」")
        }
        binding.actionIncomeBill.setOnClickListener {
            showToast("查看「收益账单」")
        }
    }

    private fun setupLineChart() {
        renderLineChartPeriod(animate = false)

        binding.tab7Days.setOnClickListener {
            if (!isSevenDaySelected) {
                isSevenDaySelected = true
                renderLineChartPeriod(animate = true)
            }
        }
        binding.tab1Month.setOnClickListener {
            if (isSevenDaySelected) {
                isSevenDaySelected = false
                renderLineChartPeriod(animate = true)
            }
        }
    }

    private fun renderLineChartPeriod(animate: Boolean) {
        if (isSevenDaySelected) {
            binding.tab7Days.setBackgroundResource(R.drawable.bg_tab_selected)
            binding.tab7Days.setTextColor(ContextCompat.getColor(this, R.color.brand_primary))
            binding.tab1Month.background = null
            binding.tab1Month.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvPeriodReturnSummary.text = "近7日累计 +3,658.90 元 (+0.76%)"
            binding.lineChartView.setData(sevenDayPoints, animate)
        } else {
            binding.tab1Month.setBackgroundResource(R.drawable.bg_tab_selected)
            binding.tab1Month.setTextColor(ContextCompat.getColor(this, R.color.brand_primary))
            binding.tab7Days.background = null
            binding.tab7Days.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            binding.tvPeriodReturnSummary.text = "近1月累计 +10,460.80 元 (+2.19%)"
            binding.lineChartView.setData(oneMonthPoints, animate)
        }
    }

    private fun setupDonutChart() {
        val cashPct = 26.4f
        val fixedPct = 44.8f
        val equityPct = 28.8f

        binding.tvCashPercent.text = String.format("%.1f%%", cashPct)
        binding.tvFixedPercent.text = String.format("%.1f%%", fixedPct)
        binding.tvEquityPercent.text = String.format("%.1f%%", equityPct)

        binding.donutChartView.setSegments(
            listOf(
                AssetSegment("现金类", cashPct, ContextCompat.getColor(this, R.color.asset_cash)),
                AssetSegment("固收类", fixedPct, ContextCompat.getColor(this, R.color.asset_fixed)),
                AssetSegment("权益类", equityPct, ContextCompat.getColor(this, R.color.asset_equity))
            )
        )
    }

    private fun setupHoldingsList() {
        holdingAdapter = HoldingProductAdapter { product ->
            showToast("${product.name} · ${product.riskTag}")
        }
        binding.rvHoldings.layoutManager = LinearLayoutManager(this)
        binding.rvHoldings.adapter = holdingAdapter
        binding.tvHoldingsCount.text = "(${mockProducts.size}只)"

        binding.btnSortByAmount.setOnClickListener {
            if (sortCriterion == SortCriterion.AMOUNT) {
                isSortDescending = !isSortDescending
            } else {
                sortCriterion = SortCriterion.AMOUNT
                isSortDescending = true
            }
            renderHoldingsSort()
        }

        binding.btnSortByReturn.setOnClickListener {
            if (sortCriterion == SortCriterion.RETURN) {
                isSortDescending = !isSortDescending
            } else {
                sortCriterion = SortCriterion.RETURN
                isSortDescending = true
            }
            renderHoldingsSort()
        }

        renderHoldingsSort()
    }

    private fun renderHoldingsSort() {
        val arrow = if (isSortDescending) "↓" else "↑"
        val primaryColor = ContextCompat.getColor(this, R.color.brand_primary)
        val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)

        if (sortCriterion == SortCriterion.AMOUNT) {
            binding.btnSortByAmount.setBackgroundResource(R.drawable.bg_sort_pill_active)
            binding.btnSortByAmount.setTextColor(primaryColor)
            binding.btnSortByAmount.text = "按金额 $arrow"

            binding.btnSortByReturn.setBackgroundResource(R.drawable.bg_sort_pill_inactive)
            binding.btnSortByReturn.setTextColor(secondaryColor)
            binding.btnSortByReturn.text = "按收益"
        } else {
            binding.btnSortByReturn.setBackgroundResource(R.drawable.bg_sort_pill_active)
            binding.btnSortByReturn.setTextColor(primaryColor)
            binding.btnSortByReturn.text = "按收益 $arrow"

            binding.btnSortByAmount.setBackgroundResource(R.drawable.bg_sort_pill_inactive)
            binding.btnSortByAmount.setTextColor(secondaryColor)
            binding.btnSortByAmount.text = "按金额"
        }

        val sorted = when (sortCriterion) {
            SortCriterion.AMOUNT -> {
                if (isSortDescending) mockProducts.sortedByDescending { it.holdingAmount }
                else mockProducts.sortedBy { it.holdingAmount }
            }
            SortCriterion.RETURN -> {
                if (isSortDescending) mockProducts.sortedByDescending { it.dailyReturn }
                else mockProducts.sortedBy { it.dailyReturn }
            }
        }
        holdingAdapter.submitList(sorted, isAmountVisible)
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
