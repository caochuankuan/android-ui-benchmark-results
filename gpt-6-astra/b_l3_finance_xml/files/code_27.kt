package com.example.wealth

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.example.wealth.databinding.ActivityMainBinding
import com.example.wealth.databinding.ItemHoldingBinding
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private enum class AssetCategory {
        CASH,
        FIXED_INCOME,
        EQUITY
    }

    private enum class SortKey {
        AMOUNT,
        DAILY_PROFIT
    }

    private data class Holding(
        val id: String,
        val name: String,
        val type: String,
        val riskLevel: Int,
        val riskLabel: String,
        val category: AssetCategory,
        val amountCents: Long,
        val costCents: Long,
        val dailyProfitCents: Long
    ) {
        val accumulatedProfitCents: Long
            get() = amountCents - costCents

        val returnPercent: Double
            get() = if (costCents == 0L) {
                0.0
            } else {
                accumulatedProfitCents.toDouble() / costCents * 100.0
            }
    }

    private data class ProfitDay(
        val date: String,
        val profitCents: Long
    )

    private val holdings = listOf(
        Holding(
            id = "fixed_90",
            name = "稳享季季盈 · 90 天",
            type = "固收理财",
            riskLevel = 2,
            riskLabel = "R2 中低风险",
            category = AssetCategory.FIXED_INCOME,
            amountCents = 12_000_000L,
            costCents = 11_560_694L,
            dailyProfitCents = 3_562L
        ),
        Holding(
            id = "index_300",
            name = "沪深 300 指数精选",
            type = "指数基金",
            riskLevel = 3,
            riskLabel = "R3 中风险",
            category = AssetCategory.EQUITY,
            amountCents = 8_000_000L,
            costCents = 7_200_000L,
            dailyProfitCents = 10_482L
        ),
        Holding(
            id = "cash_fund",
            name = "安心活钱宝",
            type = "货币基金",
            riskLevel = 1,
            riskLabel = "R1 低风险",
            category = AssetCategory.CASH,
            amountCents = 3_000_000L,
            costCents = 2_950_000L,
            dailyProfitCents = 186L
        ),
        Holding(
            id = "balanced_fund",
            name = "均衡成长混合",
            type = "偏股混合基金",
            riskLevel = 3,
            riskLabel = "R3 中风险",
            category = AssetCategory.EQUITY,
            amountCents = 3_000_000L,
            costCents = 3_095_975L,
            dailyProfitCents = -1_394L
        )
    )

    private var availableCashCents = 2_658_068L
    private var amountsVisible = true
    private var selectedPeriodDays = 7
    private var sortKey = SortKey.AMOUNT
    private var sortDescending = true
    private var weeklyPlanCents = 0L

    private val moneyFormat = DecimalFormat("#,##0.00")
    private val percentFormat = DecimalFormat("0.00")
    private val dateFormat = SimpleDateFormat("MM/dd", Locale.CHINA)

    private val monthlyHistory: List<ProfitDay> by lazy {
        createMockHistory()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        restoreState(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        configureSystemBars()
        bindActions()
        renderAll()
    }

    @Suppress("DEPRECATION")
    private fun configureSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.statusBarColor = Color.TRANSPARENT
            window.navigationBarColor = Color.TRANSPARENT

            window.insetsController?.setSystemBarsAppearance(
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                    WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )

            binding.root.setOnApplyWindowInsetsListener { view, insets ->
                val safeInsets = insets.getInsets(
                    WindowInsets.Type.systemBars() or
                        WindowInsets.Type.displayCutout()
                )
                view.setPadding(
                    safeInsets.left,
                    safeInsets.top,
                    safeInsets.right,
                    safeInsets.bottom
                )
                insets
            }
            binding.root.requestApplyInsets()
        } else {
            var flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
            window.decorView.systemUiVisibility = flags
        }
    }

    private fun bindActions() {
        binding.privacyButton.setOnClickListener {
            amountsVisible = !amountsVisible
            getPreferences(MODE_PRIVATE)
                .edit()
                .putBoolean("amounts_visible", amountsVisible)
                .apply()

            renderAll()
            binding.privacyButton.announceForAccessibility(
                if (amountsVisible) "金额已显示" else "金额已隐藏"
            )
        }

        binding.tabWeek.setOnClickListener {
            selectedPeriodDays = 7
            renderTrend()
        }

        binding.tabMonth.setOnClickListener {
            selectedPeriodDays = 30
            renderTrend()
        }

        binding.sortAmount.setOnClickListener {
            changeSort(SortKey.AMOUNT)
        }

        binding.sortProfit.setOnClickListener {
            changeSort(SortKey.DAILY_PROFIT)
        }

        binding.actionIn.setOnClickListener {
            showTransferDialog(isDeposit = true)
        }

        binding.actionOut.setOnClickListener {
            showTransferDialog(isDeposit = false)
        }

        binding.actionPlan.setOnClickListener {
            showPlanDialog()
        }

        binding.actionBill.setOnClickListener {
            showBillDialog()
        }
    }

    private fun renderAll() {
        val now = Calendar.getInstance()
        binding.updateText.text =
            "每一份积累，都在向未来生长 · ${dateFormat.format(now.time)} 更新"

        renderOverview()
        renderTrend()
        renderAllocation()
        renderHoldings()
        renderPlan()
    }

    private fun renderOverview() {
        val totalAssets = availableCashCents + holdings.sumOf { it.amountCents }
        val yesterdayProfit = holdings.sumOf { it.dailyProfitCents }
        val cost = holdings.sumOf { it.costCents }
        val accumulatedProfit = holdings.sumOf { it.accumulatedProfitCents }
        val returnPercent = if (cost == 0L) {
            0.0
        } else {
            accumulatedProfit.toDouble() / cost * 100.0
        }

        binding.totalAssets.text = money(totalAssets)
        binding.availableCash.text = "可转出现金  ¥ ${money(availableCashCents)}"

        binding.yesterdayProfit.text = signedMoney(yesterdayProfit)
        binding.yesterdayProfit.setTextColor(
            semanticColor(yesterdayProfit.toDouble(), onDark = true)
        )

        binding.totalReturn.text = signedPercent(returnPercent)
        binding.totalReturn.setTextColor(
            semanticColor(returnPercent, onDark = true)
        )

        binding.privacyButton.setImageResource(
            if (amountsVisible) {
                R.drawable.ic_eye_open
            } else {
                R.drawable.ic_eye_closed
            }
        )
        binding.privacyButton.contentDescription =
            if (amountsVisible) "隐藏金额" else "显示金额"
    }

    private fun renderTrend() {
        setTabState(binding.tabWeek, selectedPeriodDays == 7)
        setTabState(binding.tabMonth, selectedPeriodDays == 30)

        val days = monthlyHistory.takeLast(selectedPeriodDays)
        val periodTotal = days.sumOf { it.profitCents }
        val periodName = if (selectedPeriodDays == 7) "近 7 日" else "近 1 月"

        binding.periodCaption.text = "$periodName累计收益（元）"
        binding.periodProfit.text = signedMoney(periodTotal)
        binding.periodProfit.setTextColor(
            semanticColor(periodTotal.toDouble())
        )

        var accumulatedCents = 0L
        val cumulativeValues = days.map { day ->
            accumulatedCents += day.profitCents
            accumulatedCents / 100.0
        }

        binding.profitChart.setData(
            cumulativeValues = cumulativeValues,
            dateLabels = days.map { it.date },
            showAmounts = amountsVisible
        )
    }

    private fun renderAllocation() {
        fun categoryAmount(category: AssetCategory): Long {
            return holdings
                .filter { it.category == category }
                .sumOf { it.amountCents }
        }

        binding.allocationChart.setAmounts(
            cash = (availableCashCents + categoryAmount(AssetCategory.CASH)) / 100.0,
            fixedIncome = categoryAmount(AssetCategory.FIXED_INCOME) / 100.0,
            equity = categoryAmount(AssetCategory.EQUITY) / 100.0
        )
    }

    private fun changeSort(newKey: SortKey) {
        if (sortKey == newKey) {
            sortDescending = !sortDescending
        } else {
            sortKey = newKey
            sortDescending = true
        }

        renderHoldings()

        val field = if (sortKey == SortKey.AMOUNT) "持有金额" else "最新日收益"
        val direction = if (sortDescending) "从高到低" else "从低到高"
        binding.holdingsContainer.announceForAccessibility(
            "已按${field}${direction}排序"
        )
    }

    private fun renderHoldings() {
        setTabState(binding.sortAmount, sortKey == SortKey.AMOUNT)
        setTabState(binding.sortProfit, sortKey == SortKey.DAILY_PROFIT)

        val arrow = if (sortDescending) "↓" else "↑"
        binding.sortAmount.text =
            if (sortKey == SortKey.AMOUNT) "金额 $arrow" else "金额"
        binding.sortProfit.text =
            if (sortKey == SortKey.DAILY_PROFIT) "收益 $arrow" else "收益"

        binding.sortAmount.contentDescription =
            "按持有金额排序，再次点击切换升降序"
        binding.sortProfit.contentDescription =
            "按最新日收益排序，再次点击切换升降序"

        val ascending = when (sortKey) {
            SortKey.AMOUNT -> holdings.sortedWith(
                compareBy<Holding> { it.amountCents }.thenBy { it.id }
            )
            SortKey.DAILY_PROFIT -> holdings.sortedWith(
                compareBy<Holding> { it.dailyProfitCents }.thenBy { it.id }
            )
        }

        val sorted = if (sortDescending) ascending.reversed() else ascending
        binding.holdingsContainer.removeAllViews()

        sorted.forEachIndexed { index, holding ->
            val item = ItemHoldingBinding.inflate(
                layoutInflater,
                binding.holdingsContainer,
                false
            )

            item.productName.text = holding.name
            item.productType.text = holding.type
            item.riskTag.text = holding.riskLabel

            val mediumRisk = holding.riskLevel >= 3
            item.riskTag.setBackgroundResource(
                if (mediumRisk) {
                    R.drawable.bg_risk_medium
                } else {
                    R.drawable.bg_risk_low
                }
            )
            item.riskTag.setTextColor(
                getColor(
                    if (mediumRisk) {
                        R.color.risk_medium_text
                    } else {
                        R.color.risk_low_text
                    }
                )
            )

            item.holdingAmount.text = money(holding.amountCents)
            item.dailyProfit.text = signedMoney(holding.dailyProfitCents)
            item.dailyProfit.setTextColor(
                semanticColor(holding.dailyProfitCents.toDouble())
            )

            item.holdingReturn.text = signedPercent(holding.returnPercent)
            item.holdingReturn.setTextColor(
                semanticColor(holding.returnPercent)
            )

            item.divider.visibility =
                if (index == sorted.lastIndex) View.GONE else View.VISIBLE

            binding.holdingsContainer.addView(item.root)
        }
    }

    private fun setTabState(view: TextView, selected: Boolean) {
        view.isSelected = selected
        view.setTextColor(
            getColor(if (selected) R.color.accent else R.color.text_secondary)
        )
    }

    private fun showTransferDialog(isDeposit: Boolean) {
        val title = if (isDeposit) "模拟转入" else "模拟转出"
        val hint = if (isDeposit) {
            "转入现金账户，单次最高 1,000,000 元"
        } else {
            "仅从可转出现金扣款，当前 ¥ ${money(availableCashCents)}"
        }

        val (container, input) = createAmountInput(hint)
        val dialog = AlertDialog.Builder(this)
            .setTitle(title)
            .setView(container)
            .setNegativeButton("取消", null)
            .setPositiveButton("确认", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val cents = parseCents(input.text.toString())
                if (cents == null || cents <= 0L) {
                    input.error = "请输入大于 0 且最多两位小数的金额"
                    return@setOnClickListener
                }

                if (cents > 100_000_000L) {
                    input.error = "单次金额不能超过 1,000,000 元"
                    return@setOnClickListener
                }

                if (!isDeposit && cents > availableCashCents) {
                    input.error = "可转出现金不足"
                    return@setOnClickListener
                }

                if (isDeposit && availableCashCents + cents > 10_000_000_000L) {
                    input.error = "模拟现金余额不能超过 100,000,000 元"
                    return@setOnClickListener
                }

                availableCashCents += if (isDeposit) cents else -cents
                persistMockState()
                renderOverview()
                renderAllocation()
                dialog.dismiss()

                Toast.makeText(
                    this,
                    if (isDeposit) "模拟转入成功，资产已更新" else "模拟转出成功，资产已更新",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        dialog.show()
    }

    private fun showPlanDialog() {
        val current = if (weeklyPlanCents > 0L) {
            "当前每周一投入 ¥ ${money(weeklyPlanCents)}"
        } else {
            "为沪深 300 指数精选设置每周一定投"
        }

        val (container, input) = createAmountInput(
            "$current\n本地保存计划，不自动扣款；单期最高 100,000 元"
        )

        if (weeklyPlanCents > 0L && amountsVisible) {
            input.setText(BigDecimal.valueOf(weeklyPlanCents, 2).toPlainString())
            input.setSelection(input.text.length)
        }

        val builder = AlertDialog.Builder(this)
            .setTitle("定投计划")
            .setView(container)
            .setNegativeButton("取消", null)
            .setPositiveButton("保存计划", null)

        if (weeklyPlanCents > 0L) {
            builder.setNeutralButton("停止计划") { _, _ ->
                weeklyPlanCents = 0L
                persistMockState()
                renderPlan()
                Toast.makeText(this, "定投计划已停止", Toast.LENGTH_SHORT).show()
            }
        }

        val dialog = builder.create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val cents = parseCents(input.text.toString())

                if (cents == null || cents <= 0L || cents > 10_000_000L) {
                    input.error = "请输入 0.01 至 100,000 元，最多两位小数"
                    return@setOnClickListener
                }

                weeklyPlanCents = cents
                persistMockState()
                renderPlan()
                dialog.dismiss()
                Toast.makeText(this, "每周一定投计划已保存", Toast.LENGTH_SHORT).show()
            }
        }
        dialog.show()
    }

    private fun renderPlan() {
        binding.planLabel.text =
            if (weeklyPlanCents > 0L) "定投已开启" else "定投计划"

        binding.actionPlan.contentDescription =
            if (weeklyPlanCents > 0L) {
                "管理定投计划，每周一投入${money(weeklyPlanCents)}元"
            } else {
                "设置定投计划"
            }
    }

    private fun showBillDialog() {
        val days = monthlyHistory.takeLast(selectedPeriodDays)
        val total = days.sumOf { it.profitCents }
        val rows = days.asReversed().map { day ->
            "${day.date}                 ${signedMoney(day.profitCents)} 元"
        }

        AlertDialog.Builder(this)
            .setTitle("近 ${days.size} 日收益账单 · ${signedMoney(total)}")
            .setItems(rows.toTypedArray(), null)
            .setPositiveButton("完成", null)
            .show()
    }

    private fun createAmountInput(description: String): Pair<LinearLayout, EditText> {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(4))
        }

        val descriptionView = TextView(this).apply {
            text = description
            textSize = 13f
            setTextColor(getColor(R.color.text_secondary))
            setPadding(0, 0, 0, dp(12))
        }

        val input = EditText(this).apply {
            hint = "请输入金额（元）"
            inputType = InputType.TYPE_CLASS_NUMBER or
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            filters = arrayOf(InputFilter.LengthFilter(12))
            setSingleLine(true)
            textSize = 20f
            contentDescription = "金额，单位元"
        }

        container.addView(descriptionView)
        container.addView(
            input,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        return container to input
    }

    private fun parseCents(text: String): Long? {
        val normalized = text.trim()
        if (!Regex("""\d+(\.\d{1,2})?""").matches(normalized)) {
            return null
        }

        return try {
            BigDecimal(normalized)
                .movePointRight(2)
                .setScale(0, RoundingMode.UNNECESSARY)
                .longValueExact()
        } catch (_: NumberFormatException) {
            null
        } catch (_: ArithmeticException) {
            null
        }
    }

    private fun createMockHistory(): List<ProfitDay> {
        val profits = longArrayOf(
            4320L,
            5826L,
            -1860L,
            7234L,
            8466L,
            3180L,
            -2750L,
            9668L,
            10824L,
            6120L,
            -4286L,
            8350L,
            9425L,
            4872L,
            12036L,
            -3650L,
            5628L,
            8916L,
            10382L,
            -2240L,
            7520L,
            11146L,
            6824L,
            6842L,
            8520L,
            -3126L,
            11485L,
            14092L,
            9624L,
            holdings.sumOf { it.dailyProfitCents }
        )

        val calendar = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -profits.size)
        }

        return profits.map { profit ->
            val day = ProfitDay(
                date = dateFormat.format(calendar.time),
                profitCents = profit
            )
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            day
        }
    }

    private fun money(cents: Long): String {
        return if (amountsVisible) {
            moneyFormat.format(BigDecimal.valueOf(cents, 2))
        } else {
            "****"
        }
    }

    private fun signedMoney(cents: Long): String {
        if (!amountsVisible) return "****"

        val sign = when {
            cents > 0L -> "+"
            cents < 0L -> "−"
            else -> ""
        }
        return sign + moneyFormat.format(BigDecimal.valueOf(abs(cents), 2))
    }

    private fun signedPercent(value: Double): String {
        if (!amountsVisible) return "****"

        val sign = when {
            value > 0.0 -> "+"
            value < 0.0 -> "−"
            else -> ""
        }
        return sign + percentFormat.format(abs(value)) + "%"
    }

    private fun semanticColor(value: Double, onDark: Boolean = false): Int {
        if (!amountsVisible) {
            return getColor(
                if (onDark) R.color.on_navy_secondary else R.color.text_secondary
            )
        }

        return getColor(
            when {
                value > 0.0 && onDark -> R.color.gain_on_dark
                value < 0.0 && onDark -> R.color.loss_on_dark
                value > 0.0 -> R.color.gain
                value < 0.0 -> R.color.loss
                onDark -> R.color.on_navy_secondary
                else -> R.color.text_secondary
            }
        )
    }

    private fun restoreState(savedInstanceState: Bundle?) {
        val preferences = getPreferences(MODE_PRIVATE)

        availableCashCents = savedInstanceState?.getLong("cash")
            ?: preferences.getLong("cash", 2_658_068L)

        weeklyPlanCents = savedInstanceState?.getLong("plan")
            ?: preferences.getLong("plan", 0L)

        amountsVisible = savedInstanceState?.getBoolean("visible")
            ?: preferences.getBoolean("amounts_visible", true)

        selectedPeriodDays = savedInstanceState?.getInt("period", 7) ?: 7
        sortDescending = savedInstanceState?.getBoolean("descending", true) ?: true

        sortKey = when (savedInstanceState?.getString("sort")) {
            SortKey.DAILY_PROFIT.name -> SortKey.DAILY_PROFIT
            else -> SortKey.AMOUNT
        }
    }

    private fun persistMockState() {
        getPreferences(MODE_PRIVATE)
            .edit()
            .putLong("cash", availableCashCents)
            .putLong("plan", weeklyPlanCents)
            .apply()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong("cash", availableCashCents)
        outState.putLong("plan", weeklyPlanCents)
        outState.putBoolean("visible", amountsVisible)
        outState.putInt("period", selectedPeriodDays)
        outState.putString("sort", sortKey.name)
        outState.putBoolean("descending", sortDescending)
        super.onSaveInstanceState(outState)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density + 0.5f).toInt()
    }
}
