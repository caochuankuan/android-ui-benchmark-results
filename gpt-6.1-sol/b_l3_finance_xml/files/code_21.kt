package com.example.wealthdashboard

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.example.wealthdashboard.databinding.ActivityMainBinding
import com.example.wealthdashboard.databinding.ItemHoldingBinding
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var binding: ActivityMainBinding

    private enum class Category {
        CASH,
        FIXED_INCOME,
        EQUITY
    }

    private enum class SortField {
        PROFIT,
        AMOUNT
    }

    private data class Holding(
        val id: String,
        val name: String,
        val subtitle: String,
        val category: Category,
        val riskLevel: Int,
        var principalCents: Long,
        val cumulativeProfitCents: Long,
        val yesterdayProfitCents: Long
    ) {
        val amountCents: Long
            get() = principalCents + cumulativeProfitCents

        val previousAmountCents: Long
            get() = amountCents - yesterdayProfitCents

        val dailyRate: Double
            get() = if (previousAmountCents > 0L) {
                yesterdayProfitCents.toDouble() /
                    previousAmountCents.toDouble() * 100.0
            } else {
                0.0
            }
    }

    private val holdings = mutableListOf(
        Holding(
            id = "cash",
            name = "零钱宝 · 灵活现金",
            subtitle = "货币基金 · 灵活申赎",
            category = Category.CASH,
            riskLevel = 1,
            principalCents = 5_200_000L,
            cumulativeProfitCents = 68_068L,
            yesterdayProfitCents = 812L
        ),
        Holding(
            id = "bond",
            name = "稳盈 · 纯债优选",
            subtitle = "纯债基金 · 持有180天",
            category = Category.FIXED_INCOME,
            riskLevel = 2,
            principalCents = 8_300_000L,
            cumulativeProfitCents = 342_000L,
            yesterdayProfitCents = 4_862L
        ),
        Holding(
            id = "deposit",
            name = "安享 · 90天固收",
            subtitle = "固定收益 · 90天持有期",
            category = Category.FIXED_INCOME,
            riskLevel = 2,
            principalCents = 7_000_000L,
            cumulativeProfitCents = 218_000L,
            yesterdayProfitCents = 3_260L
        ),
        Holding(
            id = "equity",
            name = "远见 · 沪深300",
            subtitle = "指数基金 · 长期配置",
            category = Category.EQUITY,
            riskLevel = 4,
            principalCents = 6_800_000L,
            cumulativeProfitCents = 730_000L,
            yesterdayProfitCents = 9_708L
        )
    )

    private val moneyFormat = DecimalFormat("#,##0.00")
    private val percentFormat = DecimalFormat("0.00")
    private val dailyRateFormat = DecimalFormat("0.000")
    private val allocationFormat = DecimalFormat("0.0")

    private var hidden = false
    private var monthSelected = false
    private var sortField = SortField.PROFIT
    private var descending = true
    private var planAmountCents = 50_000L

    private var fullHistory: List<ProfitChartView.Point> = emptyList()

    private val totalAssetsCents: Long
        get() = holdings.sumOf { it.amountCents }

    private val totalPrincipalCents: Long
        get() = holdings.sumOf { it.principalCents }

    private val cumulativeProfitCents: Long
        get() = holdings.sumOf { it.cumulativeProfitCents }

    private val yesterdayProfitCents: Long
        get() = holdings.sumOf { it.yesterdayProfitCents }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        configureWindow()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        installInsets()

        restoreState(savedInstanceState)
        fullHistory = createMockHistory()
        bindActions()
        renderAll()
    }

    @Suppress("DEPRECATION")
    private fun configureWindow() {
        window.statusBarColor = getColor(R.color.page_background)
        window.navigationBarColor = getColor(R.color.page_background)

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            window.decorView.systemUiVisibility =
                window.decorView.systemUiVisibility or
                    View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }

    private fun installInsets() {
        val initialLeft = binding.root.paddingLeft
        val initialTop = binding.root.paddingTop
        val initialRight = binding.root.paddingRight
        val initialBottom = binding.root.paddingBottom

        binding.root.setOnApplyWindowInsetsListener { view, insets ->
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                val bars = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars() or
                        android.view.WindowInsets.Type.displayCutout()
                )
                view.setPadding(
                    initialLeft + bars.left,
                    initialTop + bars.top,
                    initialRight + bars.right,
                    initialBottom + bars.bottom
                )
            } else {
                @Suppress("DEPRECATION")
                view.setPadding(
                    initialLeft + insets.systemWindowInsetLeft,
                    initialTop + insets.systemWindowInsetTop,
                    initialRight + insets.systemWindowInsetRight,
                    initialBottom + insets.systemWindowInsetBottom
                )
            }

            insets
        }

        binding.root.requestApplyInsets()
    }

    private fun restoreState(state: Bundle?) {
        if (state == null) return

        hidden = state.getBoolean("hidden", false)
        monthSelected = state.getBoolean("monthSelected", false)
        descending = state.getBoolean("descending", true)
        planAmountCents = state.getLong("planAmountCents", 50_000L)

        sortField = if (state.getString("sortField") == SortField.AMOUNT.name) {
            SortField.AMOUNT
        } else {
            SortField.PROFIT
        }

        state.getLongArray("principals")?.let { principals ->
            holdings.forEachIndexed { index, holding ->
                if (index < principals.size) {
                    holding.principalCents = principals[index]
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("hidden", hidden)
        outState.putBoolean("monthSelected", monthSelected)
        outState.putBoolean("descending", descending)
        outState.putString("sortField", sortField.name)
        outState.putLong("planAmountCents", planAmountCents)
        outState.putLongArray(
            "principals",
            holdings.map { it.principalCents }.toLongArray()
        )
        super.onSaveInstanceState(outState)
    }

    private fun bindActions() {
        binding.privacyButton.setOnClickListener {
            hidden = !hidden
            renderAll()
        }

        binding.tabWeek.setOnClickListener {
            monthSelected = false
            renderTrend()
        }

        binding.tabMonth.setOnClickListener {
            monthSelected = true
            renderTrend()
        }

        binding.sortProfit.setOnClickListener {
            selectSort(SortField.PROFIT)
        }

        binding.sortAmount.setOnClickListener {
            selectSort(SortField.AMOUNT)
        }

        binding.actionTransferIn.setOnClickListener {
            showTransferDialog(isTransferIn = true)
        }

        binding.actionTransferOut.setOnClickListener {
            showTransferDialog(isTransferIn = false)
        }

        binding.actionPlan.setOnClickListener {
            showPlanDialog()
        }

        binding.actionBill.setOnClickListener {
            showBillDialog()
        }

        binding.profitChart.onPointSelected = { point ->
            binding.chartHint.text = if (hidden) {
                "${point.label} · 当日收益已隐藏"
            } else {
                "${point.label} · 当日收益 ${signedMoney(point.value)} 元"
            }
        }
    }

    private fun renderAll() {
        renderSummary()
        renderTrend()
        renderAllocation()
        renderHoldings()
    }

    private fun renderSummary() {
        binding.totalAssets.text = maskedMoney(totalAssetsCents)
        binding.yesterdayProfit.text = if (hidden) {
            "****"
        } else {
            signedMoney(yesterdayProfitCents / 100.0)
        }

        val totalReturn = if (totalPrincipalCents > 0L) {
            cumulativeProfitCents.toDouble() /
                totalPrincipalCents.toDouble() * 100.0
        } else {
            0.0
        }

        binding.totalReturn.text = if (hidden) {
            "****"
        } else {
            signedPercent(totalReturn)
        }

        binding.yesterdayProfit.setTextColor(
            if (hidden) {
                getColor(R.color.hero_muted)
            } else {
                semanticColor(yesterdayProfitCents.toDouble(), onDark = true)
            }
        )

        binding.totalReturn.setTextColor(
            if (hidden) {
                getColor(R.color.hero_muted)
            } else {
                semanticColor(totalReturn, onDark = true)
            }
        )

        binding.privacyButton.setImageResource(
            if (hidden) R.drawable.ic_eye_off else R.drawable.ic_eye
        )

        binding.privacyButton.contentDescription =
            if (hidden) "显示资产金额" else "隐藏资产金额"

        binding.assetUpdate.text = "截至昨日 · 模拟持仓，转账即时更新"
    }

    private fun renderTrend() {
        binding.tabWeek.isActivated = !monthSelected
        binding.tabMonth.isActivated = monthSelected

        binding.tabWeek.setTextColor(
            getColor(
                if (!monthSelected) R.color.accent else R.color.text_secondary
            )
        )
        binding.tabMonth.setTextColor(
            getColor(
                if (monthSelected) R.color.accent else R.color.text_secondary
            )
        )

        val selected = if (monthSelected) {
            fullHistory
        } else {
            fullHistory.takeLast(7)
        }

        val periodProfit = selected.sumOf { it.value }

        binding.periodCaption.text =
            if (monthSelected) "近1月收益（元）" else "近7日收益（元）"

        binding.periodProfit.text =
            if (hidden) "****" else signedMoney(periodProfit)

        binding.periodProfit.setTextColor(
            if (hidden) {
                getColor(R.color.text_secondary)
            } else {
                semanticColor(periodProfit)
            }
        )

        binding.profitChart.setPrivateMode(hidden)
        binding.profitChart.setData(selected)

        binding.chartHint.text = if (hidden) {
            "每日收益 · 金额已隐藏"
        } else {
            "每日收益 · 点击曲线查看当日数值"
        }
    }

    private fun renderAllocation() {
        fun amount(category: Category): Double {
            return holdings
                .filter { it.category == category }
                .sumOf { it.amountCents }
                .toDouble()
        }

        val cash = amount(Category.CASH)
        val fixedIncome = amount(Category.FIXED_INCOME)
        val equity = amount(Category.EQUITY)
        val total = cash + fixedIncome + equity

        binding.assetDonut.setValues(cash, fixedIncome, equity)

        fun legend(name: String, value: Double): String {
            val percent = if (total > 0.0) value / total * 100.0 else 0.0
            return "●  $name   ${allocationFormat.format(percent)}%"
        }

        binding.cashLegend.text = legend("现金", cash)
        binding.fixedLegend.text = legend("固收", fixedIncome)
        binding.equityLegend.text = legend("权益", equity)
    }

    private fun selectSort(field: SortField) {
        if (sortField == field) {
            descending = !descending
        } else {
            sortField = field
            descending = true
        }

        renderHoldings()
    }

    private fun renderHoldings() {
        val arrow = if (descending) "↓" else "↑"

        binding.sortProfit.text =
            if (sortField == SortField.PROFIT) "收益 $arrow" else "收益"

        binding.sortAmount.text =
            if (sortField == SortField.AMOUNT) "金额 $arrow" else "金额"

        binding.sortProfit.setTextColor(
            getColor(
                if (sortField == SortField.PROFIT) {
                    R.color.accent
                } else {
                    R.color.text_secondary
                }
            )
        )

        binding.sortAmount.setTextColor(
            getColor(
                if (sortField == SortField.AMOUNT) {
                    R.color.accent
                } else {
                    R.color.text_secondary
                }
            )
        )

        binding.sortProfit.contentDescription =
            "按最新日收益金额排序，当前" +
                if (sortField == SortField.PROFIT) {
                    if (descending) "降序" else "升序"
                } else {
                    "未选中"
                }

        binding.sortAmount.contentDescription =
            "按持有金额排序，当前" +
                if (sortField == SortField.AMOUNT) {
                    if (descending) "降序" else "升序"
                } else {
                    "未选中"
                }

        binding.holdingsTitle.text = "我的持仓 · ${holdings.size}"
        binding.holdingsContainer.removeAllViews()

        val ordered = holdings.sortedBy {
            when (sortField) {
                SortField.PROFIT -> it.yesterdayProfitCents
                SortField.AMOUNT -> it.amountCents
            }
        }.let {
            if (descending) it.reversed() else it
        }

        ordered.forEach { holding ->
            val item = ItemHoldingBinding.inflate(
                layoutInflater,
                binding.holdingsContainer,
                false
            )

            item.productName.text = holding.name
            item.productSubtitle.text = holding.subtitle
            item.holdingAmount.text = maskedMoney(holding.amountCents)

            item.dailyProfit.text = if (hidden) {
                "****"
            } else {
                signedMoney(holding.yesterdayProfitCents / 100.0)
            }

            item.dailyRate.text = if (hidden) {
                "****"
            } else {
                signedPercent(holding.dailyRate, dailyRateFormat)
            }

            val profitColor = if (hidden) {
                getColor(R.color.text_secondary)
            } else {
                semanticColor(holding.yesterdayProfitCents.toDouble())
            }

            item.dailyProfit.setTextColor(profitColor)
            item.dailyRate.setTextColor(profitColor)

            val categoryColor = when (holding.category) {
                Category.CASH -> R.color.cash
                Category.FIXED_INCOME -> R.color.fixed_income
                Category.EQUITY -> R.color.equity
            }

            item.categoryMark.backgroundTintList =
                ColorStateList.valueOf(getColor(categoryColor))

            applyRiskTag(item.riskTag, holding.riskLevel)
            binding.holdingsContainer.addView(item.root)
        }
    }

    private fun applyRiskTag(view: TextView, level: Int) {
        val textColor: Int
        val backgroundColor: Int

        when (level) {
            1 -> {
                view.text = "R1 低风险"
                textColor = R.color.risk_low_text
                backgroundColor = R.color.risk_low_background
            }

            2 -> {
                view.text = "R2 中低风险"
                textColor = R.color.risk_low_text
                backgroundColor = R.color.risk_low_background
            }

            3 -> {
                view.text = "R3 中风险"
                textColor = R.color.risk_medium_text
                backgroundColor = R.color.risk_medium_background
            }

            else -> {
                view.text = "R4 中高风险"
                textColor = R.color.risk_high_text
                backgroundColor = R.color.risk_high_background
            }
        }

        view.setTextColor(getColor(textColor))
        view.backgroundTintList =
            ColorStateList.valueOf(getColor(backgroundColor))
    }

    private fun showTransferDialog(isTransferIn: Boolean) {
        if (hidden) {
            toast("请先点击眼睛图标显示资产，再进行模拟转账")
            return
        }

        val cash = holdings.first { it.category == Category.CASH }
        val input = createAmountInput("输入金额，最多两位小数")

        val available = cash.principalCents

        val description = if (isTransferIn) {
            "模拟转入零钱宝，增加现金本金与总资产。\n单次最多转入 1,000,000.00 元。"
        } else {
            "模拟转出零钱宝本金。\n可转出本金：${money(available)} 元。"
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(if (isTransferIn) "转入资产" else "转出资产")
            .setMessage(description)
            .setView(wrapInput(input))
            .setNegativeButton("取消", null)
            .setPositiveButton("确认", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val amount = parseAmountCents(input.text.toString())

                when {
                    amount == null || amount <= 0L -> {
                        input.error = "请输入大于 0 的有效金额，最多两位小数"
                    }

                    amount > 100_000_000L -> {
                        input.error = "单次操作金额不能超过 1,000,000.00 元"
                    }

                    !isTransferIn && amount > available -> {
                        input.error = "超过可转出本金"
                    }

                    else -> {
                        cash.principalCents +=
                            if (isTransferIn) amount else -amount

                        renderAll()
                        dialog.dismiss()

                        toast(
                            if (isTransferIn) {
                                "已模拟转入 ${money(amount)} 元"
                            } else {
                                "已模拟转出 ${money(amount)} 元"
                            }
                        )
                    }
                }
            }

            input.requestFocus()
            dialog.window?.setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
            )
        }

        dialog.show()
    }

    private fun showPlanDialog() {
        if (hidden) {
            toast("请先显示资产，再查看或修改定投金额")
            return
        }

        val input = createAmountInput("每周定投金额")
        input.setText(
            BigDecimal.valueOf(planAmountCents, 2).toPlainString()
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle("定投计划")
            .setMessage(
                "产品：远见 · 沪深300\n" +
                    "频率：每周一\n" +
                    "当前每期金额：${money(planAmountCents)} 元\n\n" +
                    "保存后更新演示计划，本次不会扣减资产。"
            )
            .setView(wrapInput(input))
            .setNegativeButton("取消", null)
            .setPositiveButton("保存计划", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val amount = parseAmountCents(input.text.toString())

                if (amount == null ||
                    amount < 10_000L ||
                    amount > 1_000_000L
                ) {
                    input.error = "请输入 100.00 至 10,000.00 元"
                } else {
                    planAmountCents = amount
                    dialog.dismiss()
                    toast("已保存：每周一定投 ${money(amount)} 元")
                }
            }
        }

        dialog.show()
    }

    private fun showBillDialog() {
        if (hidden) {
            toast("请先显示资产，再查看收益账单")
            return
        }

        val yesterday = fullHistory.last().label

        val detail = buildString {
            append("昨日 $yesterday\n\n")

            holdings.sortedByDescending {
                it.yesterdayProfitCents
            }.forEach { holding ->
                append(holding.name)
                append("\n")
                append(signedMoney(holding.yesterdayProfitCents / 100.0))
                append(" 元 · ")
                append(signedPercent(holding.dailyRate, dailyRateFormat))
                append("\n\n")
            }

            append("昨日合计：")
            append(signedMoney(yesterdayProfitCents / 100.0))
            append(" 元\n")

            append("近7日合计：")
            append(signedMoney(fullHistory.takeLast(7).sumOf { it.value }))
            append(" 元\n")

            append("近1月合计：")
            append(signedMoney(fullHistory.sumOf { it.value }))
            append(" 元\n")

            append("持仓累计收益：")
            append(signedMoney(cumulativeProfitCents / 100.0))
            append(" 元\n\n")

            append("日收益率 = 当日收益 ÷ 前一日持有金额。\n")
            append("累计收益率 = 持仓累计收益 ÷ 当前投入本金。\n")
            append("今日模拟转账只调整本金，历史收益保持不变。")
        }

        AlertDialog.Builder(this)
            .setTitle("收益账单 · 演示")
            .setMessage(detail)
            .setPositiveButton("完成", null)
            .show()
    }

    private fun createMockHistory(): List<ProfitChartView.Point> {
        val dailyValues = doubleArrayOf(
            68.32,
            92.15,
            -38.46,
            116.20,
            83.64,
            145.72,
            98.36,
            124.55,
            -62.18,
            152.80,
            135.42,
            174.30,
            108.56,
            86.24,
            -45.60,
            132.76,
            165.84,
            119.35,
            188.62,
            143.90,
            156.48,
            -28.35,
            167.22,
            86.40,
            138.56,
            112.82,
            162.18,
            148.65,
            212.33,
            yesterdayProfitCents / 100.0
        )

        val formatter = SimpleDateFormat("MM/dd", Locale.CHINA)
        val date = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -dailyValues.size)
        }

        return dailyValues.map { value ->
            val point = ProfitChartView.Point(
                label = formatter.format(date.time),
                value = value
            )

            date.add(Calendar.DAY_OF_YEAR, 1)
            point
        }
    }

    private fun createAmountInput(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            inputType =
                InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
            setSingleLine(true)
            textSize = 20f
            setTextColor(getColor(R.color.text_primary))
            setHintTextColor(getColor(R.color.text_tertiary))
            backgroundTintList =
                ColorStateList.valueOf(getColor(R.color.accent))
            setPadding(dp(4), dp(12), dp(4), dp(12))
        }
    }

    private fun wrapInput(input: EditText): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(8), dp(24), dp(4))
            addView(
                input,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }

    private fun parseAmountCents(raw: String): Long? {
        val trimmed = raw.trim()

        if (!trimmed.matches(Regex("""\d{1,9}(\.\d{1,2})?"""))) {
            return null
        }

        return try {
            BigDecimal(trimmed)
                .setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2)
                .longValueExact()
        } catch (_: ArithmeticException) {
            null
        } catch (_: NumberFormatException) {
            null
        }
    }

    private fun money(cents: Long): String {
        return moneyFormat.format(BigDecimal.valueOf(cents, 2))
    }

    private fun maskedMoney(cents: Long): String {
        return if (hidden) "****" else money(cents)
    }

    private fun signedMoney(value: Double): String {
        return when {
            value > 0.0 -> "+${moneyFormat.format(value)}"
            value < 0.0 -> moneyFormat.format(value)
            else -> moneyFormat.format(0.0)
        }
    }

    private fun signedPercent(
        value: Double,
        formatter: DecimalFormat = percentFormat
    ): String {
        return when {
            value > 0.0 -> "+${formatter.format(value)}%"
            value < 0.0 -> "${formatter.format(value)}%"
            else -> "${formatter.format(0.0)}%"
        }
    }

    private fun semanticColor(
        value: Double,
        onDark: Boolean = false
    ): Int {
        return when {
            value > 0.0 -> getColor(
                if (onDark) {
                    R.color.profit_up_on_dark
                } else {
                    R.color.profit_up
                }
            )

            value < 0.0 -> getColor(
                if (onDark) {
                    R.color.profit_down_on_dark
                } else {
                    R.color.profit_down
                }
            )

            else -> getColor(
                if (onDark) {
                    R.color.hero_muted
                } else {
                    R.color.text_secondary
                }
            )
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density + 0.5f).toInt()
    }
}
