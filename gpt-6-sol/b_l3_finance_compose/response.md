页面采用深青色总资产卡片作为视觉重心，以暖红、绿色区分收益涨跌，其余区域保持浅色、克制的仪表盘风格。收益走势支持 7 日与 1 月切换，资产分布随现金余额变化实时更新。金额隐藏会覆盖页面内的资产与收益金额；转入、转出、定投开关、账单查看和持仓排序均有实际状态响应。以下代码使用 Compose Material 3，保存为一个 Kotlin 文件即可使用。

```kotlin
package com.example.wealthdashboard

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.max

private val Ink = Color(0xFF18343A)
private val Subtle = Color(0xFF738287)
private val Background = Color(0xFFF4F7F6)
private val DeepTeal = Color(0xFF173F42)
private val Teal = Color(0xFF29877B)
private val TealLight = Color(0xFFE5F3EF)
private val Gain = Color(0xFFC95749)
private val Loss = Color(0xFF218672)
private val Divider = Color(0xFFE8EEEC)
private val Gold = Color(0xFFE6A756)
private val White = Color.White

private data class Holding(
    val name: String,
    val category: String,
    val risk: String,
    val amount: Double,
    val dailyGain: Double,
    val rate: Double,
    val color: Color
)

private val holdings = listOf(
    Holding("稳享30天", "固收", "低风险", 35200.00, 12.36, 3.82, Teal),
    Holding("红利优选组合", "权益", "中高风险", 28480.56, -18.42, 8.64, Gain),
    Holding("日日盈货币", "现金", "低风险", 18900.00, 1.28, 1.96, Gold),
    Holding("科技成长精选", "权益", "高风险", 8000.00, 26.80, 12.37, Color(0xFF7182B0))
)

private val weeklyTrend = listOf(18f, 27f, 21f, 38f, 31f, 48f, 56f)
private val monthlyTrend = listOf(
    15f, 19f, 17f, 24f, 22f, 28f, 25f, 20f, 26f, 31f,
    29f, 36f, 32f, 38f, 35f, 30f, 39f, 43f, 40f, 46f,
    42f, 48f, 45f, 51f, 47f, 54f, 50f, 57f, 53f, 61f
)

private enum class Period { WEEK, MONTH }
private enum class SortMode { GAIN, AMOUNT }
private enum class Action { DEPOSIT, WITHDRAW, PLAN, BILL }

private fun money(value: Double): String = String.format(Locale.CHINA, "%,.2f", value)
private fun signedMoney(value: Double): String =
    "${if (value >= 0) "+" else "-"}¥${money(kotlin.math.abs(value))}"

private fun privateMoney(value: Double, visible: Boolean): String =
    if (visible) "¥${money(value)}" else "¥ ****"

private fun privateSignedMoney(value: Double, visible: Boolean): String =
    if (visible) signedMoney(value) else "¥ ****"

@Composable
fun WealthDashboard() {
    var visible by remember { mutableStateOf(true) }
    var period by remember { mutableStateOf(Period.WEEK) }
    var sortMode by remember { mutableStateOf(SortMode.GAIN) }
    var selectedAction by remember { mutableStateOf<Action?>(null) }
    var cash by remember { mutableDoubleStateOf(28900.00) }
    var planEnabled by remember { mutableStateOf(true) }
    var amountInput by remember { mutableStateOf("") }

    val fixedIncome = 55200.00
    val equity = 36480.56
    val total = cash + fixedIncome + equity

    MaterialTheme {
        Surface(color = Background, modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("我的资产", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("每一份积累，都清晰可见", fontSize = 12.sp, color = Subtle)
                    }
                    Text(
                        "资产总览",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Teal,
                        modifier = Modifier
                            .background(TealLight, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                TotalAssetCard(total, visible) { visible = !visible }

                SectionTitle("收益走势", "近期表现")
                TrendSection(period, visible) { period = it }

                SectionTitle("资产分布", "配置概览")
                DistributionSection(cash, fixedIncome, equity, visible)

                SectionTitle("快捷操作", null)
                ActionRow { action ->
                    amountInput = ""
                    selectedAction = action
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 22.dp, end = 22.dp, top = 30.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("我的持仓", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.weight(1f))
                    SortSelector(sortMode) { sortMode = it }
                }

                val sortedHoldings = when (sortMode) {
                    SortMode.GAIN -> holdings.sortedByDescending { it.dailyGain }
                    SortMode.AMOUNT -> holdings.sortedByDescending { it.amount }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(White)
                        .animateContentSize()
                ) {
                    sortedHoldings.forEachIndexed { index, holding ->
                        HoldingRow(holding, visible)
                        if (index < sortedHoldings.lastIndex) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(1.dp)
                                    .background(Divider)
                            )
                        }
                    }
                }
            }
        }

        selectedAction?.let { action ->
            ActionDialog(
                action = action,
                cash = cash,
                visible = visible,
                planEnabled = planEnabled,
                amountInput = amountInput,
                onAmountChange = { amountInput = it },
                onPlanChange = { planEnabled = it },
                onDismiss = { selectedAction = null },
                onConfirmAmount = { value ->
                    cash += if (action == Action.DEPOSIT) value else -value
                    selectedAction = null
                }
            )
        }
    }
}

@Composable
private fun TotalAssetCard(total: Double, visible: Boolean, onVisibilityClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(DeepTeal)
            .padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("总资产（元）", color = Color(0xFFC4DCDA), fontSize = 13.sp)
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = onVisibilityClick,
                modifier = Modifier.size(32.dp)
            ) {
                VisibilityGlyph(visible)
            }
        }
        Text(
            text = if (visible) money(total) else "****",
            color = White,
            fontSize = 35.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(top = 5.dp, bottom = 22.dp)
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.18f))
        )
        Row(modifier = Modifier.padding(top = 18.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("昨日收益", color = Color(0xFFB7D1CE), fontSize = 12.sp)
                Text(
                    privateSignedMoney(42.02, visible),
                    color = Color(0xFFFFB8A7),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 7.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("累计收益率", color = Color(0xFFB7D1CE), fontSize = 12.sp)
                Text(
                    "+6.84%",
                    color = Color(0xFFFFB8A7),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun VisibilityGlyph(visible: Boolean) {
    Canvas(Modifier.size(21.dp)) {
        val w = size.width
        val h = size.height
        val eye = Path().apply {
            moveTo(w * 0.06f, h * 0.5f)
            cubicTo(w * 0.28f, h * 0.14f, w * 0.72f, h * 0.14f, w * 0.94f, h * 0.5f)
            cubicTo(w * 0.72f, h * 0.86f, w * 0.28f, h * 0.86f, w * 0.06f, h * 0.5f)
            close()
        }
        drawPath(eye, Color.White, style = Stroke(width = 1.8.dp.toPx()))
        drawCircle(Color.White, radius = w * 0.12f, center = center)
        if (!visible) {
            drawLine(
                DeepTeal,
                Offset(w * 0.08f, h * 0.92f),
                Offset(w * 0.92f, h * 0.08f),
                strokeWidth = 5.dp.toPx()
            )
            drawLine(
                Color.White,
                Offset(w * 0.08f, h * 0.92f),
                Offset(w * 0.92f, h * 0.08f),
                strokeWidth = 1.8.dp.toPx()
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String, detail: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 22.dp, end = 22.dp, top = 30.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.weight(1f))
        if (detail != null) Text(detail, fontSize = 12.sp, color = Subtle)
    }
}

@Composable
private fun TrendSection(
    period: Period,
    visible: Boolean,
    onPeriodChange: (Period) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(White)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("区间收益", fontSize = 12.sp, color = Subtle)
                Text(
                    privateSignedMoney(
                        if (period == Period.WEEK) 186.24 else 624.81,
                        visible
                    ),
                    fontSize = 22.sp,
                    color = Gain,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Background)
                    .padding(3.dp)
            ) {
                PeriodTab("近7日", period == Period.WEEK) { onPeriodChange(Period.WEEK) }
                PeriodTab("近1月", period == Period.MONTH) { onPeriodChange(Period.MONTH) }
            }
        }

        Crossfade(targetState = period, label = "收益周期") { current ->
            TrendChart(
                values = if (current == Period.WEEK) weeklyTrend else monthlyTrend,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(top = 19.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (period == Period.WEEK) "6月01日" else "5月09日", color = Subtle, fontSize = 11.sp)
            Text("6月07日", color = Subtle, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PeriodTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(if (selected) White else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Ink else Subtle
        )
    }
}

@Composable
private fun TrendChart(values: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val left = 2.dp.toPx()
        val right = size.width - 6.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = size.height - 8.dp.toPx()
        val low = values.minOrNull() ?: 0f
        val high = values.maxOrNull() ?: 1f
        val range = max(1f, high - low)
        val points = values.mapIndexed { index, value ->
            Offset(
                x = left + (right - left) * index / (values.size - 1),
                y = bottom - (value - low) / range * (bottom - top) * 0.82f -
                    (bottom - top) * 0.08f
            )
        }

        repeat(3) { index ->
            val y = top + (bottom - top) * index / 2f
            drawLine(Divider, Offset(left, y), Offset(right, y), 1.dp.toPx())
        }

        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (index in 1 until points.size) {
                val previous = points[index - 1]
                val current = points[index]
                val middleX = (previous.x + current.x) / 2f
                cubicTo(middleX, previous.y, middleX, current.y, current.x, current.y)
            }
        }
        val fill = Path().apply {
            addPath(line)
            lineTo(points.last().x, bottom)
            lineTo(points.first().x, bottom)
            close()
        }
        drawPath(
            fill,
            brush = Brush.verticalGradient(
                listOf(Teal.copy(alpha = 0.28f), Teal.copy(alpha = 0.01f)),
                startY = top,
                endY = bottom
            )
        )
        drawPath(line, color = Teal, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(White, 5.dp.toPx(), points.last())
        drawCircle(Teal, 3.dp.toPx(), points.last())
    }
}

@Composable
private fun DistributionSection(
    cash: Double,
    fixedIncome: Double,
    equity: Double,
    visible: Boolean
) {
    val total = cash + fixedIncome + equity
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(White)
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(130.dp), contentAlignment = Alignment.Center) {
            DonutChart(listOf(cash, fixedIncome, equity), Modifier.fillMaxSize())
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("资产配置", fontSize = 11.sp, color = Subtle)
                Text("3 类", fontSize = 17.sp, color = Ink, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.weight(1f)) {
            DistributionLegend("现金", cash, total, Teal, visible)
            DistributionLegend("固收", fixedIncome, total, Gold, visible)
            DistributionLegend("权益", equity, total, Color(0xFF7182B0), visible)
        }
    }
}

@Composable
private fun DonutChart(values: List<Double>, modifier: Modifier = Modifier) {
    val total = values.sum()
    val colors = listOf(Teal, Gold, Color(0xFF7182B0))
    val gap = 3f
    Canvas(modifier) {
        var start = -90f
        values.forEachIndexed { index, value ->
            val sweep = (value / total * 360f).toFloat()
            drawArc(
                color = colors[index],
                startAngle = start + gap / 2,
                sweepAngle = (sweep - gap).coerceAtLeast(0f),
                useCenter = false,
                style = Stroke(width = 15.dp.toPx(), cap = StrokeCap.Butt)
            )
            start += sweep
        }
    }
}

@Composable
private fun DistributionLegend(
    label: String,
    value: Double,
    total: Double,
    color: Color,
    visible: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 12.sp, color = Subtle, modifier = Modifier.weight(1f))
        Text(
            "${(value / total * 100).toInt()}%",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Ink
        )
    }
    Text(
        privateMoney(value, visible),
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = Ink,
        modifier = Modifier.padding(start = 16.dp)
    )
}

@Composable
private fun ActionRow(onAction: (Action) -> Unit) {
    val actions = listOf(
        Action.DEPOSIT to "转入",
        Action.WITHDRAW to "转出",
        Action.PLAN to "定投计划",
        Action.BILL to "收益账单"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(White)
            .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        actions.forEach { (action, label) ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onAction(action) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(TealLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (action) {
                            Action.DEPOSIT -> Icons.Filled.Add
                            Action.WITHDRAW -> Icons.Filled.ArrowForward
                            Action.PLAN -> Icons.Filled.Edit
                            Action.BILL -> Icons.Filled.List
                        },
                        contentDescription = null,
                        tint = Teal,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    label,
                    fontSize = 12.sp,
                    color = Ink,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 9.dp)
                )
            }
        }
    }
}

@Composable
private fun SortSelector(sortMode: SortMode, onChange: (SortMode) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(White)
            .border(1.dp, Divider, RoundedCornerShape(6.dp))
            .padding(3.dp)
    ) {
        listOf(SortMode.GAIN to "按收益", SortMode.AMOUNT to "按金额").forEach { (mode, label) ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (sortMode == mode) TealLight else Color.Transparent)
                    .clickable { onChange(mode) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    label,
                    fontSize = 11.sp,
                    color = if (sortMode == mode) Teal else Subtle,
                    fontWeight = if (sortMode == mode) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun HoldingRow(holding: Holding, visible: Boolean) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(holding.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    holding.category.first().toString(),
                    fontSize = 15.sp,
                    color = holding.color,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                holding.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                holding.risk,
                fontSize = 10.sp,
                color = Subtle,
                modifier = Modifier
                    .border(1.dp, Divider, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.height(17.dp))
        Row {
            HoldingMetric("持有金额", privateMoney(holding.amount, visible), Ink, Modifier.weight(1f))
            HoldingMetric(
                "最新日收益",
                privateSignedMoney(holding.dailyGain, visible),
                if (holding.dailyGain >= 0) Gain else Loss,
                Modifier.weight(1f)
            )
            HoldingMetric(
                "收益率",
                "${if (holding.rate >= 0) "+" else ""}${String.format(Locale.CHINA, "%.2f", holding.rate)}%",
                if (holding.rate >= 0) Gain else Loss,
                Modifier.weight(0.8f),
                TextAlign.End
            )
        }
    }
}

@Composable
private fun HoldingMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier,
    alignment: TextAlign = TextAlign.Start
) {
    Column(modifier = modifier) {
        Text(label, fontSize = 11.sp, color = Subtle, textAlign = alignment, modifier = Modifier.fillMaxWidth())
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            textAlign = alignment,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
        )
    }
}

@Composable
private fun ActionDialog(
    action: Action,
    cash: Double,
    visible: Boolean,
    planEnabled: Boolean,
    amountInput: String,
    onAmountChange: (String) -> Unit,
    onPlanChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    onConfirmAmount: (Double) -> Unit
) {
    val title = when (action) {
        Action.DEPOSIT -> "转入资金"
        Action.WITHDRAW -> "转出资金"
        Action.PLAN -> "定投计划"
        Action.BILL -> "收益账单"
    }
    val amount = amountInput.toDoubleOrNull()
    val validAmount = amount != null && amount.isFinite() && amount > 0 &&
        (action != Action.WITHDRAW || amount <= cash)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            when (action) {
                Action.DEPOSIT, Action.WITHDRAW -> Column {
                    Text(
                        "当前现金余额：${privateMoney(cash, visible)}",
                        fontSize = 13.sp,
                        color = Subtle
                    )
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { input ->
                            if (input.isEmpty() || input.matches(Regex("""\d{0,9}(\.\d{0,2})?"""))) {
                                onAmountChange(input)
                            }
                        },
                        label = { Text("金额（元）") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
                    )
                    if (action == Action.WITHDRAW && amount != null && amount > cash) {
                        Text(
                            "转出金额不能超过现金余额",
                            color = Gain,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
                Action.PLAN -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("每月定投", fontWeight = FontWeight.Medium, color = Ink)
                        Text(
                            if (planEnabled) "计划已开启 · 每月 15 日" else "计划已暂停",
                            fontSize = 12.sp,
                            color = Subtle,
                            modifier = Modifier.padding(top = 5.dp)
                        )
                    }
                    Switch(checked = planEnabled, onCheckedChange = onPlanChange)
                }
                Action.BILL -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BillLine("稳享30天", "+¥12.36", Gain)
                    BillLine("科技成长精选", "+¥26.80", Gain)
                    BillLine("红利优选组合", "-¥18.42", Loss)
                    BillLine("日日盈货币", "+¥1.28", Gain)
                }
            }
        },
        confirmButton = {
            if (action == Action.DEPOSIT || action == Action.WITHDRAW) {
                Button(
                    onClick = { amount?.let(onConfirmAmount) },
                    enabled = validAmount,
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) {
                    Text("确认${if (action == Action.DEPOSIT) "转入" else "转出"}")
                }
            } else {
                TextButton(onClick = onDismiss) { Text("完成", color = Teal) }
            }
        },
        dismissButton = {
            if (action == Action.DEPOSIT || action == Action.WITHDRAW) {
                TextButton(onClick = onDismiss) { Text("取消", color = Subtle) }
            }
        },
        shape = RoundedCornerShape(8.dp),
        containerColor = White
    )
}

@Composable
private fun BillLine(name: String, amount: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(name, color = Ink, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(amount, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WealthDashboardPreview() {
    WealthDashboard()
}
```