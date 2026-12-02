package com.example.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.dashboard.databinding.ActivityMainBinding
import com.example.dashboard.databinding.ItemHoldingBinding

data class Holding(
    val name: String,
    val riskTag: String,
    val amount: Double,
    val dailyProfit: Double,
    val dailyRate: Double
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var assetVisible = true
    private var sortByProfit = true

    private val weekProfit = listOf(38.2f, 56.1f, 24.8f, 72.5f, 48.0f, 96.3f, 128.5f)
    private val weekLabels = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
    private val monthProfit = listOf(
        120f, 98f, 156f, 134f, 188f, 142f, 210f, 176f, 198f, 164f,
        226f, 190f, 245f, 218f, 262f, 234f, 288f, 254f, 310f, 296f,
        322f, 284f, 348f, 320f, 365f, 338f, 392f, 360f, 418f, 486f
    )
    private val monthLabels = listOf(
        "1日", "2日", "3日", "4日", "5日", "6日", "7日", "8日", "9日", "10日",
        "11日", "12日", "13日", "14日", "15日", "16日", "17日", "18日", "19日", "20日",
        "21日", "22日", "23日", "24日", "25日", "26日", "27日", "28日", "29日", "30日"
    )

    private val holdings = listOf(
        Holding("稳健添利债券A", "中低风险", 48200.00, 12.36, 0.03),
        Holding("活期现金宝", "低风险", 44642.56, 3.21, 0.008),
        Holding("沪深300指数增强C", "中高风险", 27800.00, -156.80, -0.56),
        Holding("安心90天滚动持有", "中低风险", 6200.00, 1.02, 0.016)
    )
    private val holdingAdapter = HoldingAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAssetCard()
        setupChart()
        setupDonut()
        setupQuickActions()
        setupHoldings()
    }

    private fun setupAssetCard() {
        renderTotalAsset()
        binding.tvYesterdayProfit.text = "+128.45"
        binding.tvCumulativeRate.text = "+12.36%"
        binding.ivEye.setOnClickListener {
            assetVisible = !assetVisible
            binding.ivEye.setImageResource(
                if (assetVisible) R.drawable.ic_eye_open else R.drawable.ic_eye_closed
            )
            renderTotalAsset()
        }
    }

    private fun renderTotalAsset() {
        binding.tvTotalAsset.text =
            if (assetVisible) "¥ 126,842.56" else "¥ ****,***.**"
        binding.tvYesterdayProfit.text = if (assetVisible) "+128.45" else "****"
        binding.tvCumulativeRate.text = if (assetVisible) "+12.36%" else "****"
    }

    private fun setupChart() {
        binding.trendChart.setData(weekProfit, weekLabels)
        binding.tvPeriodProfit.text = "区间收益 +464.40"
        selectChartChip(week = true)

        binding.chipWeek.setOnClickListener {
            binding.trendChart.setData(weekProfit, weekLabels)
            binding.tvPeriodProfit.text = "区间收益 +464.40"
            selectChartChip(week = true)
        }
        binding.chipMonth.setOnClickListener {
            binding.trendChart.setData(monthProfit, monthLabels)
            binding.tvPeriodProfit.text = "区间收益 +3,682.15"
            selectChartChip(week = false)
        }
    }

    private fun selectChartChip(week: Boolean) {
        if (week) {
            binding.chipWeek.setBackgroundResource(R.drawable.bg_chip_selected)
            binding.chipWeek.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.chipMonth.setBackgroundResource(R.drawable.bg_chip_normal)
            binding.chipMonth.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        } else {
            binding.chipMonth.setBackgroundResource(R.drawable.bg_chip_selected)
            binding.chipMonth.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.chipWeek.setBackgroundResource(R.drawable.bg_chip_normal)
            binding.chipWeek.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    private fun setupDonut() {
        val colors = listOf(
            ContextCompat.getColor(this, R.color.card_cash),
            ContextCompat.getColor(this, R.color.card_fixed),
            ContextCompat.getColor(this, R.color.card_equity)
        )
        binding.donutView.setData(colors, listOf(0.352f, 0.428f, 0.220f))
    }

    private fun setupQuickActions() {
        val actions = mapOf(
            binding.btnTransferIn to "转入",
            binding.btnTransferOut to "转出",
            binding.btnPlan to "定投计划",
            binding.btnBill to "收益账单"
        )
        actions.forEach { (view, name) ->
            view.setOnClickListener {
                Toast.makeText(this, "「$name」功能演示", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupHoldings() {
        binding.rvHoldings.layoutManager = LinearLayoutManager(this)
        binding.rvHoldings.adapter = holdingAdapter
        holdingAdapter.submit(sortedHoldings())
        selectSortChip(byProfit = true)

        binding.chipSortByProfit.setOnClickListener {
            sortByProfit = true
            holdingAdapter.submit(sortedHoldings())
            selectSortChip(byProfit = true)
        }
        binding.chipSortByAmount.setOnClickListener {
            sortByProfit = false
            holdingAdapter.submit(sortedHoldings())
            selectSortChip(byProfit = false)
        }
    }

    private fun sortedHoldings(): List<Holding> =
        if (sortByProfit) holdings.sortedByDescending { it.dailyProfit }
        else holdings.sortedByDescending { it.amount }

    private fun selectSortChip(byProfit: Boolean) {
        if (byProfit) {
            binding.chipSortByProfit.setBackgroundResource(R.drawable.bg_chip_selected)
            binding.chipSortByProfit.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.chipSortByAmount.setBackgroundResource(R.drawable.bg_chip_normal)
            binding.chipSortByAmount.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        } else {
            binding.chipSortByAmount.setBackgroundResource(R.drawable.bg_chip_selected)
            binding.chipSortByAmount.setTextColor(ContextCompat.getColor(this, R.color.white))
            binding.chipSortByProfit.setBackgroundResource(R.drawable.bg_chip_normal)
            binding.chipSortByProfit.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    inner class HoldingAdapter : RecyclerView.Adapter<HoldingAdapter.VH>() {

        private val items = mutableListOf<Holding>()

        fun submit(list: List<Holding>) {
            items.clear()
            items.addAll(list)
            notifyDataSetChanged()
        }

        inner class VH(val vb: ItemHoldingBinding) : RecyclerView.ViewHolder(vb.root)

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): VH {
            val vb = ItemHoldingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(vb)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.vb.tvName.text = item.name
            holder.vb.tvRiskTag.text = item.riskTag
            holder.vb.tvHoldAmount.text = String.format("持有 ¥%,.2f", item.amount)
            val profitText = String.format("%+,.2f", item.dailyProfit)
            holder.vb.tvDailyProfit.text = profitText
            holder.vb.tvDailyRate.text = String.format("%+.2f%%", item.dailyRate)
            val colorRes = if (item.dailyProfit >= 0) R.color.profit_red else R.color.loss_green
            val color = ContextCompat.getColor(holder.vb.root.context, colorRes)
            holder.vb.tvDailyProfit.setTextColor(color)
            holder.vb.tvDailyRate.setTextColor(color)
            holder.vb.root.setOnClickListener {
                Toast.makeText(holder.vb.root.context, "查看「${item.name}」详情", Toast.LENGTH_SHORT).show()
            }
        }

        override fun getItemCount() = items.size
    }
}