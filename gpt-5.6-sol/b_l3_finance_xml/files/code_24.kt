package com.example.assetdashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.assetdashboard.databinding.ActivityMainBinding
import com.example.assetdashboard.databinding.ItemHoldingBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var assetVisible = true
    private var selectedPeriod = Period.SEVEN_DAYS
    private var sortMode = SortMode.AMOUNT
    private var sortDescending = true

    private val holdings = mutableListOf(
        HoldingProduct(
            name = "稳健精选固收 90 天",
            risk = RiskLevel.LOW,
            category = AssetCategory.FIXED_INCOME,
            amount = 246_200.00,
            dailyProfit = 168.35,
            yieldRate = 4.28
        ),
        HoldingProduct(
            name = "现金宝灵活理财",
            risk = RiskLevel.LOW,
            category = AssetCategory.CASH,
            amount = 164_120.48,
            dailyProfit = 35.82,
            yieldRate = 2.16
        ),
        HoldingProduct(
            name = "沪深 300 指数增强",
            risk = RiskLevel.MEDIUM,
            category = AssetCategory.EQUITY,
            amount = 108_000.00,
            dailyProfit = 214.70,
            yieldRate = 12.64
        ),
        HoldingProduct(
            name = "科技成长混合精选",
            risk = RiskLevel.HIGH,
            category = AssetCategory.EQUITY,
            amount = 68_000.00,
            dailyProfit = -32.63,
            yieldRate = -1.82
        )
    )

    private val sevenDayData = listOf(
        86f, 142f, 118f, 296f, 264f, 592f, 386.24f
    )

    private val monthData = listOf(
        92f, 138f, 86f, 176f, 235f, 198f, 310f, 276f,
        352f, 418f, 386f, 495f, 462f, 538f, 504f, 610f,
        568f, 642f, 718f, 684f, 755f, 696f, 782f, 845f,
        806f, 912f, 875f, 946f, 1018f, 1086f
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configureSystemBars()
        bindSummaryData()
        bindDistributionData()
        bindChartData()
        renderHoldings()
        bindInteractions()
    }

    private fun configureSystemBars() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.page_background)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.page_background)

        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or
                android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }

    private fun bindSummaryData() {
        val totalAsset = holdings.sumOf { it.amount }
        val yesterdayProfit = holdings.sumOf { it.dailyProfit }
        val accumulatedRate = weightedYieldRate()

        binding.tvTotalAsset.text = if (assetVisible) {
            formatCurrency(totalAsset, showSymbol = true)
        } else {
            "¥ ••••••••"
        }

        binding.tvYesterdayProfit.text = formatSignedNumber(yesterdayProfit)
        binding.tvAccumulatedRate.text = formatSignedPercent(accumulatedRate)

        binding.tvYesterdayProfit.setTextColor(profitColor(yesterdayProfit))
        binding.tvAccumulatedRate.setTextColor(profitColor(accumulatedRate))

        binding.btnToggleVisibility.setImageResource(
            if (assetVisible) R.drawable.ic_eye_visible
            else R.drawable.ic_eye_hidden
        )
        binding.btnToggleVisibility.contentDescription =
            if (assetVisible) "隐藏总资产" else "显示总资产"
    }

    private fun bindDistributionData() {
        val total = holdings.sumOf { it.amount }.coerceAtLeast(1.0)
        val cash = holdings
            .filter { it.category == AssetCategory.CASH }
            .sumOf { it.amount }
        val fixedIncome = holdings
            .filter { it.category == AssetCategory.FIXED_INCOME }
            .sumOf { it.amount }
        val equity = holdings
            .filter { it.category == AssetCategory.EQUITY }
            .sumOf { it.amount }

        val cashPercent = (cash / total * 100.0).toFloat()
        val fixedPercent = (fixedIncome / total * 100.0).toFloat()
        val equityPercent = (equity / total * 100.0).toFloat()

        binding.assetDonutChart.setDistribution(
            cash = cashPercent,
            fixedIncome = fixedPercent,
            equity = equityPercent,
            totalAsset = total
        )

        binding.tvCashPercent.text = "${cashPercent.toInt()}%"
        binding.tvFixedPercent.text = "${fixedPercent.toInt()}%"
        binding.tvEquityPercent.text =
            "${100 - cashPercent.toInt() - fixedPercent.toInt()}%"
    }

    private fun bindChartData() {
        if (selectedPeriod == Period.SEVEN_DAYS) {
            val labels = listOf("06/14", "06/15", "06/16", "06/17", "06/18", "06/19", "今日")
            binding.profitChart.setChartData(sevenDayData, labels)
            binding.tvPeriodProfit.text = "+¥ 2,284.72"
            binding.tvPeriodCaption.text = "近 7 日累计收益"
        } else {
            val labels = listOf("05/21", "05/28", "06/04", "06/11", "今日")
            binding.profitChart.setChartData(monthData, labels)
            binding.tvPeriodProfit.text = "+¥ 16,842.56"
            binding.tvPeriodCaption.text = "近 1 月累计收益"
        }

        updatePeriodTabs()
    }

    private fun updatePeriodTabs() {
        val sevenSelected = selectedPeriod == Period.SEVEN_DAYS

        binding.tabSevenDays.setBackgroundResource(
            if (sevenSelected) R.drawable.bg_tab_selected
            else R.drawable.bg_tab_unselected
        )
        binding.tabOneMonth.setBackgroundResource(
            if (sevenSelected) R.drawable.bg_tab_unselected
            else R.drawable.bg_tab_selected
        )

        binding.tabSevenDays.setTextColor(
            ContextCompat.getColor(
                this,
                if (sevenSelected) R.color.surface else R.color.text_secondary
            )
        )
        binding.tabOneMonth.setTextColor(
            ContextCompat.getColor(
                this,
                if (sevenSelected) R.color.text_secondary else R.color.surface
            )
        )
    }

    private fun bindInteractions() {
        binding.btnToggleVisibility.setOnClickListener {
            assetVisible = !assetVisible
            bindSummaryData()
        }

        binding.tabSevenDays.setOnClickListener {
            if (selectedPeriod != Period.SEVEN_DAYS) {
                selectedPeriod = Period.SEVEN_DAYS
                bindChartData()
            }
        }

        binding.tabOneMonth.setOnClickListener {
            if (selectedPeriod != Period.ONE_MONTH) {
                selectedPeriod = Period.ONE_MONTH
                bindChartData()
            }
        }

        binding.btnSort.setOnClickListener {
            when (sortMode) {
                SortMode.AMOUNT -> {
                    sortMode = SortMode.PROFIT
                    sortDescending = true
                }

                SortMode.PROFIT -> {
                    if (sortDescending) {
                        sortDescending = false
                    } else {
                        sortMode = SortMode.AMOUNT
                        sortDescending = true
                    }
                }
            }
            renderHoldings()
        }

        binding.actionTransferIn.setOnClickListener {
            showActionMessage("进入转入资产")
        }
        binding.actionTransferOut.setOnClickListener {
            showActionMessage("进入转出资产")
        }
        binding.actionPlan.setOnClickListener {
            showActionMessage("查看定投计划")
        }
        binding.actionBill.setOnClickListener {
            showActionMessage("查看收益账单")
        }
    }

    private fun renderHoldings() {
        binding.holdingsContainer.removeAllViews()

        val sorted = when (sortMode) {
            SortMode.AMOUNT -> {
                if (sortDescending) holdings.sortedByDescending { it.amount }
                else holdings.sortedBy { it.amount }
            }

            SortMode.PROFIT -> {
                if (sortDescending) holdings.sortedByDescending { it.dailyProfit }
                else holdings.sortedBy { it.dailyProfit }
            }
        }

        sorted.forEach { product ->
            val itemBinding = ItemHoldingBinding.inflate(
                LayoutInflater.from(this),
                binding.holdingsContainer,
                false
            )

            itemBinding.tvProductName.text = product.name
            itemBinding.tvHoldingAmount.text = formatCurrency(product.amount, showSymbol = true)
            itemBinding.tvDailyProfit.text = formatSignedNumber(product.dailyProfit)
            itemBinding.tvYieldRate.text = formatSignedPercent(product.yieldRate)

            val semanticColor = profitColor(product.dailyProfit)
            itemBinding.tvDailyProfit.setTextColor(semanticColor)
            itemBinding.tvYieldRate.setTextColor(profitColor(product.yieldRate))

            bindRiskStyle(itemBinding, product.risk)

            itemBinding.itemRoot.setOnClickListener {
                showActionMessage("${product.name}：查看持仓详情")
            }

            binding.holdingsContainer.addView(itemBinding.root)
        }

        binding.btnSort.text = when (sortMode) {
            SortMode.AMOUNT -> {
                if (sortDescending) "金额：高到低" else "金额：低到高"
            }

            SortMode.PROFIT -> {
                if (sortDescending) "收益：高到低" else "收益：低到高"
            }
        }
    }

    private fun bindRiskStyle(
        itemBinding: ItemHoldingBinding,
        riskLevel: RiskLevel
    ) {
        when (riskLevel) {
            RiskLevel.LOW -> {
                itemBinding.tvRiskTag.text = "低风险"
                itemBinding.tvRiskTag.setBackgroundResource(R.drawable.bg_risk_low)
                itemBinding.tvRiskTag.setTextColor(
                    ContextCompat.getColor(this, R.color.risk_low_text)
                )
            }

            RiskLevel.MEDIUM -> {
                itemBinding.tvRiskTag.text = "中风险"
                itemBinding.tvRiskTag.setBackgroundResource(R.drawable.bg_risk_medium)
                itemBinding.tvRiskTag.setTextColor(
                    ContextCompat.getColor(this, R.color.risk_medium_text)
                )
            }

            RiskLevel.HIGH -> {
                itemBinding.tvRiskTag.text = "中高风险"
                itemBinding.tvRiskTag.setBackgroundResource(R.drawable.bg_risk_high)
                itemBinding.tvRiskTag.setTextColor(
                    ContextCompat.getColor(this, R.color.risk_high_text)
                )
            }
        }
    }

    private fun weightedYieldRate(): Double {
        val total = holdings.sumOf { it.amount }
        if (total == 0.0) return 0.0

        return holdings.sumOf { it.amount * it.yieldRate } / total
    }

    private fun profitColor(value: Double): Int {
        return when {
            value > 0.0 -> ContextCompat.getColor(this, R.color.positive)
            value < 0.0 -> ContextCompat.getColor(this, R.color.negative)
            else -> ContextCompat.getColor(this, R.color.text_secondary)
        }
    }

    private fun formatCurrency(value: Double, showSymbol: Boolean): String {
        val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val valueText = formatter.format(value)
        return if (showSymbol) "¥ $valueText" else valueText
    }

    private fun formatSignedNumber(value: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return when {
            value > 0.0 -> "+${formatter.format(value)}"
            value < 0.0 -> "-${formatter.format(abs(value))}"
            else -> formatter.format(value)
        }
    }

    private fun formatSignedPercent(value: Double): String {
        return when {
            value > 0.0 -> String.format(Locale.CHINA, "+%.2f%%", value)
            value < 0.0 -> String.format(Locale.CHINA, "-%.2f%%", abs(value))
            else -> "0.00%"
        }
    }

    private fun showActionMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private data class HoldingProduct(
        val name: String,
        val risk: RiskLevel,
        val category: AssetCategory,
        val amount: Double,
        val dailyProfit: Double,
        val yieldRate: Double
    )

    private enum class RiskLevel {
        LOW,
        MEDIUM,
        HIGH
    }

    private enum class AssetCategory {
        CASH,
        FIXED_INCOME,
        EQUITY
    }

    private enum class Period {
        SEVEN_DAYS,
        ONE_MONTH
    }

    private enum class SortMode {
        AMOUNT,
        PROFIT
    }
}
