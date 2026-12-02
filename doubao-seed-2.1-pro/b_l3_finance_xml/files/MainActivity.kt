package com.example.assetdashboard

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.assetdashboard.LineChartView.ChartPoint
import com.example.assetdashboard.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private enum class SortKey { INCOME, AMOUNT }

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: HoldingsAdapter

    private var masked = false
    private var period7Day = true
    private var sortKey = SortKey.INCOME
    private var sortAscending = false

    private val totalAmount = 286432.58f
    private val yesterdayIncome = 128.36f
    private val cumulativeRate = 6.82f

    private val cashAmount = 52989.00f
    private val fixedAmount = 149804.20f
    private val equityAmount = 83639.38f

    private val weekValues = floatArrayOf(
        68.42f, 32.18f, -18.66f, 96.74f, 54.20f, 76.92f, 128.36f
    )

    private val monthValues = floatArrayOf(
        22.4f, 18.6f, 35.2f, 28.1f, -12.8f, 44.6f, 52.3f,
        38.9f, 26.7f, 41.2f, 58.4f, 33.1f, -8.6f, 47.9f,
        62.5f, 55.3f, 71.8f, 49.2f, 36.6f, 58.9f, 82.4f,
        67.3f, 45.1f, 73.6f, 88.2f, 61.5f, 95.8f, 78.4f,
        104.2f, 128.36f
    )

    private lateinit var holdings: List<Holding>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initMockData()
        initRecyclerView()
        initAssetCard()
        initCharts()
        initQuickActions()
        initSort()
    }

    private fun initMockData() {
        holdings = listOf(
            Holding(
                id = 1,
                name = "现金宝活期A",
                riskLevel = RiskLevel.LOW,
                amount = 52989.00f,
                dayIncome = 12.32f,
                dayRatePercent = 0.023f,
                iconRes = R.drawable.ic_wallet,
                iconBackgroundColor = ContextCompat.getColor(this, R.color.cash_blue)
            ),
            Holding(
                id = 2,
                name = "安享固收90天",
                riskLevel = RiskLevel.MID_LOW,
                amount = 149804.20f,
                dayIncome = 45.80f,
                dayRatePercent = 0.031f,
                iconRes = R.drawable.ic_shield,
                iconBackgroundColor = ContextCompat.getColor(this, R.color.fixed_green)
            ),
            Holding(
                id = 3,
                name = "多元混合优选",
                riskLevel = RiskLevel.MID,
                amount = 48621.38f,
                dayIncome = 38.46f,
                dayRatePercent = 0.079f,
                iconRes = R.drawable.ic_pie,
                iconBackgroundColor = ContextCompat.getColor(this, R.color.equity_amber)
            ),
            Holding(
                id = 4,
                name = "进取股票基金",
                riskLevel = RiskLevel.MID_HIGH,
                amount = 35018.00f,
                dayIncome = 31.78f,
                dayRatePercent = 0.091f,
                iconRes = R.drawable.ic_trending,
                iconBackgroundColor = ContextCompat.getColor(this, R.color.brand_primary)
            )
        )
    }

    private fun initRecyclerView() {
        adapter = HoldingsAdapter()
        binding.rvHoldings.layoutManager = LinearLayoutManager(this)
        binding.rvHoldings.adapter = adapter
        applySort()
    }

    private fun initAssetCard() {
        renderAssetSensitiveInfo()

        binding.btnEye.setOnClickListener {
            masked = !masked
            renderAssetSensitiveInfo()
        }

        binding.btnBell.setOnClickListener {
            Toast.makeText(this, "暂无新的资产通知", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderAssetSensitiveInfo() {
        binding.ivEye.setImageResource(
            if (masked) R.drawable.ic_eye_off else R.drawable.ic_eye
        )

        binding.tvTotalAmount.text = if (masked) {
            "¥ ******"
        } else {
            "¥ " + formatAmount(totalAmount)
        }

        binding.tvYesterdayIncome.text = if (masked) {
            "****"
        } else {
            "+¥" + formatAmount(yesterdayIncome)
        }

        binding.tvCumulativeRate.text = String.format(
            Locale.US,
            "%+.2f%%",
            cumulativeRate
        )

        binding.tvCashAmount.text = if (masked) "¥ ****" else "¥ " + formatAmount(cashAmount)
        binding.tvFixedAmount.text = if (masked) "¥ ****" else "¥ " + formatAmount(fixedAmount)
        binding.tvEquityAmount.text = if (masked) "¥ ****" else "¥ " + formatAmount(equityAmount)

        binding.donutChart.setCenter(
            "总资产",
            if (masked) "¥ ******" else "¥ " + formatAmount(totalAmount)
        )

        adapter.masked = masked
    }

    private fun initCharts() {
        binding.tab7Day.setOnClickListener {
            if (!period7Day) {
                period7Day = true
                updatePeriodTabs()
                binding.lineChart.setData(buildChartPoints(7, weekValues.toList()))
            }
        }
        binding.tab1Month.setOnClickListener {
            if (period7Day) {
                period7Day = false
                updatePeriodTabs()
                binding.lineChart.setData(buildChartPoints(30, monthValues.toList()))
            }
        }

        updatePeriodTabs()
        binding.lineChart.setData(buildChartPoints(7, weekValues.toList()))

        val segments = listOf(
            DonutChartView.Segment(18.5f, ContextCompat.getColor(this, R.color.cash_blue)),
            DonutChartView.Segment(52.3f, ContextCompat.getColor(this, R.color.fixed_green)),
            DonutChartView.Segment(29.2f, ContextCompat.getColor(this, R.color.equity_amber))
        )
        binding.donutChart.setData(segments)
        binding.donutChart.setCenter(
            "总资产",
            if (masked) "¥ ******" else "¥ " + formatAmount(totalAmount)
        )

        binding.tvCashPercent.text = "18.5%"
        binding.tvFixedPercent.text = "52.3%"
        binding.tvEquityPercent.text = "29.2%"
    }

    private fun updatePeriodTabs() {
        binding.tab7Day.isSelected = period7Day
        binding.tab1Month.isSelected = !period7Day
    }

    private fun buildChartPoints(days: Int, values: List<Float>): List<ChartPoint> {
        val labels = recentDateLabels(days)
        return values.mapIndexed { index, value ->
            ChartPoint(labels[index], value)
        }
    }

    private fun recentDateLabels(days: Int): List<String> {
        val formatter = SimpleDateFormat("MM/dd", Locale.US)
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -(days - 1))
        return List(days) {
            val label = formatter.format(calendar.time)
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            label
        }
    }

    private fun initQuickActions() {
        binding.actionTransferIn.setOnClickListener {
            Toast.makeText(this, "进入转入流程", Toast.LENGTH_SHORT).show()
        }
        binding.actionTransferOut.setOnClickListener {
            Toast.makeText(this, "进入转出流程", Toast.LENGTH_SHORT).show()
        }
        binding.actionPlan.setOnClickListener {
            Toast.makeText(this, "查看定投计划", Toast.LENGTH_SHORT).show()
        }
        binding.actionBill.setOnClickListener {
            Toast.makeText(this, "打开收益账单", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initSort() {
        binding.sortTabIncome.setOnClickListener {
            if (sortKey == SortKey.INCOME) {
                sortAscending = !sortAscending
            } else {
                sortKey = SortKey.INCOME
                sortAscending = false
            }
            applySort()
        }

        binding.sortTabAmount.setOnClickListener {
            if (sortKey == SortKey.AMOUNT) {
                sortAscending = !sortAscending
            } else {
                sortKey = SortKey.AMOUNT
                sortAscending = false
            }
            applySort()
        }
    }

    private fun applySort() {
        val sorted = when (sortKey) {
            SortKey.INCOME -> holdings.sortedByDescending { it.dayIncome }
            SortKey.AMOUNT -> holdings.sortedByDescending { it.amount }
        }
        val result = if (sortAscending) sorted.reversed() else sorted
        adapter.submitList(result)
        updateSortTabs()
    }

    private fun updateSortTabs() {
        binding.sortTabIncome.isSelected = sortKey == SortKey.INCOME
        binding.sortTabAmount.isSelected = sortKey == SortKey.AMOUNT

        binding.ivSortIncomeArrow.visibility =
            if (sortKey == SortKey.INCOME) View.VISIBLE else View.INVISIBLE
        binding.ivSortAmountArrow.visibility =
            if (sortKey == SortKey.AMOUNT) View.VISIBLE else View.INVISIBLE

        val rotation = if (sortAscending) 0f else 180f
        binding.ivSortIncomeArrow.rotation = rotation
        binding.ivSortAmountArrow.rotation = rotation
    }

    private fun formatAmount(value: Float): String =
        String.format(Locale.US, "%,.2f", value)
}
