package com.example.wealthdashboard

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.wealthdashboard.databinding.ActivityMainBinding
import com.example.wealthdashboard.databinding.ItemHoldingBinding
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var amountsVisible = true
    private var showingWeek = true
    private var sortByAmount = true

    private enum class Category { CASH, FIXED, EQUITY }

    private data class Holding(
        val name: String,
        val risk: String,
        val category: Category,
        val amount: Double,
        val dailyReturn: Double,
        val yieldPercent: Double
    )

    private val holdings = listOf(
        Holding("灵活现金管理", "低风险", Category.CASH, 38000.0, 5.02, 2.16),
        Holding("稳盈优选债券 A", "中低风险", Category.FIXED, 26500.0, 2.26, 4.82),
        Holding("成长精选混合", "中高风险", Category.EQUITY, 18400.0, -3.70, -1.32),
        Holding("安心中短债", "中低风险", Category.FIXED, 17100.0, 1.15, 3.14)
    )

    private val weekTrend = listOf(1.2f, 3.8f, 2.7f, 5.1f, 4.0f, 6.4f, 4.73f)
    private val monthTrend = listOf(
        1.1f, 2.4f, 1.8f, -0.5f, 2.1f, 3.3f, 2.6f, 4.2f, 3.7f, 2.0f,
        1.4f, 3.0f, 4.8f, 3.5f, 5.2f, 4.4f, 2.9f, 3.6f, 5.7f, 4.6f,
        3.1f, 4.0f, 6.2f, 5.5f, 3.8f, 4.9f, 6.7f, 5.8f, 4.1f, 4.73f
    )

    private val currency = NumberFormat.getNumberInstance(Locale.CHINA).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.statusBarColor = ContextCompat.getColor(this, R.color.page_background)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        binding.visibilityButton.setOnClickListener {
            amountsVisible = !amountsVisible
            renderAssetSummary()
            renderDistribution()
            renderHoldings()
        }
        binding.weekTab.setOnClickListener {
            showingWeek = true
            renderTrend()
        }
        binding.monthTab.setOnClickListener {
            showingWeek = false
            renderTrend()
        }
        binding.sortButton.setOnClickListener {
            sortByAmount = !sortByAmount
            renderHoldings()
        }

        listOf(
            binding.depositAction to "转入",
            binding.withdrawAction to "转出",
            binding.planAction to "定投计划",
            binding.billAction to "收益账单"
        ).forEach { (view, title) ->
            view.setOnClickListener {
                Toast.makeText(this, "$title 功能待接入", Toast.LENGTH_SHORT).show()
            }
        }

        renderAssetSummary()
        renderTrend()
        renderDistribution()
        renderHoldings()
    }

    private fun renderAssetSummary() {
        val total = holdings.sumOf { it.amount }
        val daily = holdings.sumOf { it.dailyReturn }
        val initialCost = 94090.0
        val cumulativeYield = (total - initialCost) / initialCost * 100

        binding.totalAmount.text = money(total)
        binding.yesterdayValue.text = signedMoney(daily)
        binding.returnValue.text = signedPercent(cumulativeYield)
        binding.yesterdayValue.setTextColor(assetReturnColor(daily))
        binding.returnValue.setTextColor(assetReturnColor(cumulativeYield))
        binding.visibilityButton.contentDescription =
            if (amountsVisible) "隐藏金额" else "显示金额"
        binding.visibilityButton.alpha = if (amountsVisible) 1f else 0.55f
    }

    private fun renderTrend() {
        binding.trendChart.setValues(if (showingWeek) weekTrend else monthTrend)
        binding.chartStart.text = if (showingWeek) "6 天前" else "30 天前"
        binding.chartEnd.text = "今天"
        styleTab(binding.weekTab, showingWeek)
        styleTab(binding.monthTab, !showingWeek)
    }

    private fun styleTab(tab: TextView, selected: Boolean) {
        tab.setBackgroundResource(if (selected) R.drawable.bg_selected else 0)
        tab.setTextColor(
            if (selected) Color.WHITE
            else ContextCompat.getColor(this, R.color.secondary_text)
        )
    }

    private fun renderDistribution() {
        val total = holdings.sumOf { it.amount }
        val cash = holdings.filter { it.category == Category.CASH }.sumOf { it.amount }
        val fixed = holdings.filter { it.category == Category.FIXED }.sumOf { it.amount }
        val equity = holdings.filter { it.category == Category.EQUITY }.sumOf { it.amount }

        binding.distributionChart.setDistribution(
            listOf(cash, fixed, equity).map { (it / total).toFloat() },
            if (amountsVisible) "100%" else "****"
        )
        binding.cashLegend.text = "现金    ${(cash / total * 100).roundToInt()}%"
        binding.fixedLegend.text = "固收    ${(fixed / total * 100).roundToInt()}%"
        binding.equityLegend.text = "权益    ${(equity / total * 100).roundToInt()}%"
    }

    private fun renderHoldings() {
        binding.sortButton.text =
            if (sortByAmount) "按金额排序 ↓" else "按收益排序 ↓"

        val sorted = if (sortByAmount) {
            holdings.sortedByDescending { it.amount }
        } else {
            holdings.sortedByDescending { it.dailyReturn }
        }

        binding.holdingsContainer.removeAllViews()
        sorted.forEachIndexed { index, holding ->
            val item = ItemHoldingBinding.inflate(
                layoutInflater, binding.holdingsContainer, false
            )
            item.productName.text = holding.name
            item.riskLabel.text = holding.risk
            item.amountValue.text = money(holding.amount)
            item.dailyValue.text = signedMoney(holding.dailyReturn)
            item.yieldValue.text = "持有收益率 ${signedPercent(holding.yieldPercent)}"

            item.dailyValue.setTextColor(returnColor(holding.dailyReturn))
            item.yieldValue.setTextColor(returnColor(holding.yieldPercent))

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            if (index > 0) {
                params.topMargin = (10 * resources.displayMetrics.density).roundToInt()
            }
            binding.holdingsContainer.addView(item.root, params)
        }
    }

    private fun money(value: Double): String =
        if (amountsVisible) "¥ ${currency.format(value)}" else "¥ ****"

    private fun signedMoney(value: Double): String {
        if (!amountsVisible) return "****"
        val sign = if (value >= 0) "+" else "−"
        return "$sign¥ ${currency.format(abs(value))}"
    }

    private fun signedPercent(value: Double): String {
        val sign = if (value >= 0) "+" else "−"
        return "$sign${String.format(Locale.CHINA, "%.2f", abs(value))}%"
    }

    private fun returnColor(value: Double): Int =
        ContextCompat.getColor(
            this, if (value >= 0) R.color.positive else R.color.negative
        )

    private fun assetReturnColor(value: Double): Int =
        ContextCompat.getColor(
            this, if (value >= 0) R.color.positive_light else R.color.negative
        )
}
