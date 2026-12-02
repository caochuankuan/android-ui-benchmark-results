页面以深墨绿资产卡片为视觉焦点，浅灰底和细分隔线让走势、配置与持仓保持清晰的阅读顺序；收益采用红涨绿跌，并保留正负号。两张图都用 `Canvas` 绘制：折线支持 7 日与 1 月切换，环图会随模拟资金变动更新。隐私开关会同步遮蔽页面中的金额和收益率，持仓可按最新日收益或持有金额降序排列。四个快捷入口均可操作，但只处理本地 Mock 数据；代码适用于启用 Compose 的 Android 工程，使用 Material 3、Compose Foundation 1.7+ 和 `material-icons-extended`。

```kotlin
package com.example.wealthdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlinx.coroutines.launch

private val Page = Color(0xFFF2F5F4)
private val Paper = Color.White
private val Ink = Color(0xFF142722)
private val Muted = Color(0xFF526660)
private val Line = Color(0xFFE1E9E6)
private val Pine = Color(0xFF123831)
private val Accent = Color(0xFF116B58)
private val AccentWash = Color(0xFFE5F3EE)
private val OnPineMuted = Color(0xFFB7D4CC)
private val Gain = Color(0xFFAD352F)
private val Loss = Color(0xFF00714F)
private val GainOnPine = Color(0xFFFFB4AA)
private val LossOnPine = Color(0xFF8EE6C1)
private val CashColor = Color(0xFF268774)
private val FixedColor = Color(0xFF5875AC)
private val EquityColor = Color(0xFFBD7835)
private val CardShape = RoundedCornerShape(8.dp)

private val DashboardColors = lightColorScheme(
    primary = Accent,
    onPrimary = Paper,
    background = Page,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    onSurfaceVariant = Muted,
    outlineVariant = Line,
    error = Gain
)

private const val Mask = "******"
private const val CumulativeReturn = 8.64
private val AmountPattern = Regex("[0-9]{0,7}(\\.[0-9]{0,2})?")

private enum class AssetClass(val title: String, val color: Color) {
    Cash("现金", CashColor),
    FixedIncome("固收", FixedColor),
    Equity("权益", EquityColor)
}

private enum class Risk(val title: String, val ink: Color, val wash: Color) {
    Low("低风险", Accent, AccentWash),
    MediumLow("中低风险", Color(0xFF3B5D94), Color(0xFFEDF2FB)),
    Medium("中风险", Color(0xFF83500F), Color(0xFFFFF2DF)),
    High("高风险", Gain, Color(0xFFFBEDEB))
}

private data class Holding(
    val id: String,
    val name: String,
    val category: AssetClass,
    val risk: Risk,
    val balance: Long,
    val dailyProfit: Long,
    val returnRate: Double
)

private val MockHoldings = listOf(
    Holding("cash", "现金管理账户", AssetClass.Cash, Risk.Low, 3_268_050L, 268L, 0.82),
    Holding("bond", "稳健纯债基金", AssetClass.FixedIncome, Risk.MediumLow, 7_820_000L, 1_874L, 3.26),
    Holding("index", "沪深 300 指数基金", AssetClass.Equity, Risk.Medium, 9_650_000L, 31_852L, 12.35),
    Holding("theme", "中证科技 ETF", AssetClass.Equity, Risk.High, 3_910_000L, -5_392L, -2.18)
)

private enum class Period(
    val title: String,
    val dates: List<String>,
    val values: List<Float>
) {
    Week(
        "近 7 日",
        listOf("06/24", "06/27", "06/30"),
        listOf(76f, -42f, 104f, 68f, 192f, 148f, 286.02f)
    ),
    Month(
        "近 1 月",
        listOf("06/01", "06/15", "06/30"),
        listOf(
            20f, 52f, -36f, -112f, -44f, 30f, 92f, 40f, 63f, -68f,
            -21f, 82f, 119f, 75f, 136f, 184f, 127f, 210f, 174f, 254f,
            175f, 131f, 48f, 76f, -42f, 104f, 68f, 192f, 148f, 286.02f
        )
    )
}

private enum class SortMode(val title: String) {
    Profit("按日收益"),
    Balance("按金额")
}

private enum class QuickAction(val title: String, val icon: ImageVector) {
    Deposit("转入", Icons.Filled.ArrowDownward),
    Withdraw("转出", Icons.Filled.ArrowUpward),
    Plan("定投计划", Icons.Filled.DateRange),
    Statement("收益账单", Icons.Filled.ReceiptLong)
}

private fun money(cents: Long): String =
    String.format(Locale.CHINA, "¥%,.2f", cents / 100.0)

private fun signedMoney(cents: Long): String = when {
    cents > 0L -> "+${money(cents)}"
    cents < 0L -> "−${money(-cents)}"
    else -> money(0L)
}

private fun signedPercent(value: Double): String = when {
    value > 0.0 -> String.format(Locale.CHINA, "+%.2f%%", value)
    value < 0.0 -> String.format(Locale.CHINA, "−%.2f%%", -value)
    else -> "0.00%"
}

private fun movementColor(value: Double, hidden: Boolean, dark: Boolean = false): Color =
    when {
        hidden || value == 0.0 -> if (dark) OnPineMuted else Muted
        value > 0.0 -> if (dark) GainOnPine else Gain
        else -> if (dark) LossOnPine else Loss
    }

class WealthDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { WealthDashboard() }
    }
}

@Composable
fun WealthDashboard() {
    MaterialTheme(colorScheme = DashboardColors) {
        DashboardContent()
    }
}

@Composable
private fun DashboardContent() {
    var hidden by rememberSaveable { mutableStateOf(false) }
    var period by rememberSaveable { mutableStateOf(Period.Week) }
    var sort by rememberSaveable { mutableStateOf(SortMode.Balance) }
    var activeAction by rememberSaveable { mutableStateOf<QuickAction?>(null) }
    var cashDelta by rememberSaveable { mutableStateOf(0L) }
    var planAmount by rememberSaveable { mutableStateOf(0L) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val holdings = remember(cashDelta) {
        MockHoldings.map {
            if (it.category == AssetClass.Cash) it.copy(balance = it.balance + cashDelta) else it
        }
    }
    val ordered = remember(holdings, sort) {
        when (sort) {
            SortMode.Profit -> holdings.sortedByDescending { it.dailyProfit }
            SortMode.Balance -> holdings.sortedByDescending { it.balance }
        }
    }
    val total = holdings.sumOf { it.balance }
    val dailyProfit = holdings.sumOf { it.dailyProfit }
    val cashBalance = holdings.filter { it.category == AssetClass.Cash }.sumOf { it.balance }

    Surface(modifier = Modifier.fillMaxSize(), color = Page) {
        Box(contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()
                    .systemBarsPadding().padding(horizontal = 16.dp)
            ) {
                item(key = "header") { DashboardHeader() }
                item(key = "summary") {
                    AssetCard(total, dailyProfit, hidden) { hidden = !hidden }
                }
                item(key = "quick") { QuickActions { activeAction = it } }
                item(key = "trend") { TrendPanel(period, hidden) { period = it } }
                item(key = "allocation") { AllocationPanel(holdings, total, hidden) }
                item(key = "holdingHeader") {
                    Column(modifier = Modifier.padding(top = 22.dp, bottom = 10.dp)) {
                        SectionTitle("持仓产品", "共 ${holdings.size} 项")
                        Spacer(Modifier.height(10.dp))
                        Segments(SortMode.values().toList(), sort, { it.title }) { sort = it }
                    }
                }
                items(ordered, key = { it.id }) { holding ->
                    Box(Modifier.animateItem().padding(bottom = 8.dp)) {
                        HoldingCard(holding, hidden)
                    }
                }
                item(key = "footer") { Spacer(Modifier.height(16.dp)) }
            }

            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        activeAction?.let { action ->
            if (action == QuickAction.Statement) {
                StatementDialog(holdings, dailyProfit, hidden) { activeAction = null }
            } else {
                AmountDialog(
                    action = action,
                    cashBalance = cashBalance,
                    planAmount = planAmount,
                    hidden = hidden,
                    onDismiss = { activeAction = null },
                    onConfirm = { amount ->
                        val message = when (action) {
                            QuickAction.Deposit -> {
                                cashDelta += amount
                                "模拟转入已完成"
                            }
                            QuickAction.Withdraw -> {
                                cashDelta -= amount
                                "模拟转出已完成"
                            }
                            QuickAction.Plan -> {
                                planAmount = amount
                                "模拟定投计划已更新"
                            }
                            QuickAction.Statement -> "收益账单已关闭"
                        }
                        activeAction = null
                        scope.launch { snackbar.showSnackbar(message) }
                    }
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader() {
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 14.dp)) {
        Text(
            text = "个人理财",
            color = Muted,
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            text = "我的资产",
            modifier = Modifier.semantics { heading() },
            color = Ink,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AssetCard(total: Long, daily: Long, hidden: Boolean, onToggle: () -> Unit) {
    val rotation by animateFloatAsState(
        targetValue = if (hidden) -12f else 0f,
        animationSpec = tween(180),
        label = "visibility"
    )
    Surface(shape = CardShape, color = Pine, contentColor = Paper) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("总资产（人民币）", color = OnPineMuted, fontSize = 13.sp)
                IconButton(onClick = onToggle) {
                    Icon(
                        imageVector = if (hidden) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (hidden) "显示资产数据" else "隐藏资产数据",
                        modifier = Modifier.rotate(rotation),
                        tint = OnPineMuted
                    )
                }
            }
            Text(
                text = if (hidden) Mask else money(total),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(
                modifier = Modifier.padding(top = 14.dp, bottom = 12.dp),
                color = Paper.copy(alpha = 0.18f)
            )
            Row(
                modifier = Modifier.padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Metric(
                    label = "昨日收益",
                    value = if (hidden) Mask else signedMoney(daily),
                    valueColor = movementColor(daily.toDouble(), hidden, dark = true),
                    labelColor = OnPineMuted,
                    modifier = Modifier.weight(1f)
                )
                Metric(
                    label = "累计收益率",
                    value = if (hidden) Mask else signedPercent(CumulativeReturn),
                    valueColor = movementColor(CumulativeReturn, hidden, dark = true),
                    labelColor = OnPineMuted,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun Metric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    labelColor: Color = Muted,
    alignEnd: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        val alignment = if (alignEnd) TextAlign.End else TextAlign.Start
        Text(label, color = labelColor, style = MaterialTheme.typography.labelMedium, textAlign = alignment)
        Text(
            value,
            color = valueColor,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = alignment
        )
    }
}

@Composable
private fun QuickActions(onAction: (QuickAction) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        QuickAction.values().forEach { action ->
            Surface(
                onClick = { onAction(action) },
                modifier = Modifier.weight(1f),
                shape = CardShape,
                color = Page
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).background(AccentWash, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(action.icon, contentDescription = null, tint = Accent, modifier = Modifier.size(21.dp))
                    }
                    Text(action.title, color = Ink, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Text(detail, color = Muted, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End)
    }
}

@Composable
private fun <T> Segments(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(CardShape).background(Line)
            .selectableGroup().padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val fill by animateColorAsState(
                targetValue = if (isSelected) Paper else Line,
                animationSpec = tween(180),
                label = "segmentFill"
            )
            Box(
                modifier = Modifier.weight(1f).clip(CardShape).background(fill)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(option) })
                    .padding(horizontal = 4.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(option),
                    textAlign = TextAlign.Center,
                    color = if (isSelected) Accent else Muted,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), shape = CardShape, color = Paper) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
private fun TrendPanel(period: Period, hidden: Boolean, onSelect: (Period) -> Unit) {
    Panel {
        SectionTitle("收益走势", "日收益 · 元")
        Spacer(Modifier.height(10.dp))
        Segments(Period.values().toList(), period, { it.title }, onSelect)
        Spacer(Modifier.height(14.dp))
        if (hidden) {
            Box(
                modifier = Modifier.fillMaxWidth().height(170.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("收益走势已隐藏", color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        } else {
            Crossfade(targetState = period, animationSpec = tween(240), label = "trendPeriod") {
                LineChart(it)
            }
        }
    }
}

@Composable
private fun LineChart(period: Period) {
    val ticks = listOf(400, 200, 0, -200)
    Column(modifier = Modifier.height(170.dp)) {
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.height(144.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                ticks.forEach { tick ->
                    Text(tick.toString(), color = Muted, style = MaterialTheme.typography.labelSmall)
                }
            }
            Canvas(
                modifier = Modifier.weight(1f).height(144.dp).semantics {
                    contentDescription = "${period.title}日收益走势，最新日收益 ${signedMoney(28_602L)}"
                }
            ) {
                val inset = 7.dp.toPx()
                val left = inset
                val right = size.width - inset
                val bottom = size.height - inset
                fun y(value: Float): Float = inset + (400f - value) / 600f * (bottom - inset)

                ticks.forEach { tick ->
                    drawLine(
                        color = if (tick == 0) Muted.copy(alpha = 0.38f) else Line,
                        start = Offset(left, y(tick.toFloat())),
                        end = Offset(right, y(tick.toFloat())),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val points = period.values.mapIndexed { index, value ->
                    Offset(left + (right - left) * index / period.values.lastIndex, y(value))
                }
                val stroke = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                val fill = Path().apply {
                    addPath(stroke)
                    lineTo(points.last().x, bottom)
                    lineTo(points.first().x, bottom)
                    close()
                }
                drawPath(
                    path = fill,
                    brush = Brush.verticalGradient(
                        colors = listOf(Accent.copy(alpha = 0.24f), Accent.copy(alpha = 0.02f)),
                        startY = inset,
                        endY = bottom
                    )
                )
                drawPath(stroke, color = Accent, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(Paper, radius = 4.5.dp.toPx(), center = points.last())
                drawCircle(Accent, radius = 2.8.dp.toPx(), center = points.last())
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 32.dp, top = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            period.dates.forEach { Text(it, color = Muted, style = MaterialTheme.typography.labelSmall) }
        }
    }
}

@Composable
private fun AllocationPanel(holdings: List<Holding>, total: Long, hidden: Boolean) {
    val categories = AssetClass.values()
    val amounts = categories.map { category ->
        holdings.filter { it.category == category }.sumOf { it.balance }
    }
    val shares = amounts.map { if (total > 0) it.toFloat() / total else 0f }
    val cashArc by animateFloatAsState(shares[0], tween(360), label = "cashShare")
    val fixedArc by animateFloatAsState(shares[1], tween(360), label = "fixedShare")
    val equityArc by animateFloatAsState(shares[2], tween(360), label = "equityShare")

    Panel(modifier = Modifier.padding(top = 10.dp)) {
        SectionTitle("资产分布", "按持有金额")
        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val strokeWidth = 11.dp.toPx()
                    val margin = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val arcOffset = Offset(margin, margin)
                    val arcStroke = Stroke(strokeWidth)
                    drawCircle(Line, radius = arcSize.width / 2f, style = arcStroke)
                    var start = -90f
                    listOf(cashArc, fixedArc, equityArc).forEachIndexed { index, share ->
                        val sweep = share * 360f
                        val gap = minOf(3f, sweep * 0.3f)
                        if (sweep > 0f) {
                            drawArc(
                                color = categories[index].color,
                                startAngle = start + gap / 2f,
                                sweepAngle = sweep - gap,
                                useCenter = false,
                                topLeft = arcOffset,
                                size = arcSize,
                                style = arcStroke
                            )
                        }
                        start += sweep
                    }
                }
                Text("配置", color = Ink, style = MaterialTheme.typography.labelLarge)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEachIndexed { index, category ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.padding(top = 5.dp).size(7.dp).background(category.color, CircleShape))
                        Column(Modifier.weight(1f)) {
                            Text(category.title, color = Ink, style = MaterialTheme.typography.labelLarge)
                            Text(
                                if (hidden) Mask else money(amounts[index]),
                                color = Muted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Text(
                            String.format(Locale.CHINA, "%.1f%%", shares[index] * 100f),
                            color = Ink,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingCard(holding: Holding, hidden: Boolean) {
    Panel {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.size(8.dp).background(holding.category.color, CircleShape))
            Text(
                holding.name,
                modifier = Modifier.weight(1f),
                color = Ink,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                holding.risk.title,
                modifier = Modifier.background(holding.risk.wash, CardShape)
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                color = holding.risk.ink,
                style = MaterialTheme.typography.labelSmall
            )
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Line)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Metric(
                "持有金额", if (hidden) Mask else money(holding.balance),
                if (hidden) Muted else Ink, Modifier.weight(1.2f)
            )
            Metric(
                "最新日收益", if (hidden) Mask else signedMoney(holding.dailyProfit),
                movementColor(holding.dailyProfit.toDouble(), hidden),
                Modifier.weight(1f), alignEnd = true
            )
            Metric(
                "持有收益率", if (hidden) Mask else signedPercent(holding.returnRate),
                movementColor(holding.returnRate, hidden),
                Modifier.weight(1f), alignEnd = true
            )
        }
    }
}

@Composable
private fun AmountDialog(
    action: QuickAction,
    cashBalance: Long,
    planAmount: Long,
    hidden: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var input by rememberSaveable(action.name) { mutableStateOf("") }
    val cents = input.toBigDecimalOrNull()?.movePointRight(2)?.toLong() ?: 0L
    val error = when {
        input.isNotEmpty() && cents <= 0L -> "请输入大于 0 的金额"
        action == QuickAction.Withdraw && cents > cashBalance -> "可转出余额不足"
        else -> null
    }
    val detail = when (action) {
        QuickAction.Deposit -> "转入账户：现金管理账户"
        QuickAction.Withdraw -> "可转出余额：${if (hidden) Mask else money(cashBalance)}"
        QuickAction.Plan -> when {
            planAmount == 0L -> "每月 1 日 · 沪深 300 指数基金"
            hidden -> "每月 1 日 · 当前金额 $Mask"
            else -> "每月 1 日 · 当前金额 ${money(planAmount)}"
        }
        QuickAction.Statement -> "昨日收益"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = CardShape,
        title = { Text("模拟${action.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(detail)
                OutlinedTextField(
                    value = input,
                    onValueChange = { if (AmountPattern.matches(it)) input = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (action == QuickAction.Plan) "每月金额（元）" else "金额（元）") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = error != null,
                    supportingText = { if (error != null) Text(error) }
                )
            }
        },
        confirmButton = {
            Button(enabled = cents > 0L && error == null, onClick = { onConfirm(cents) }) {
                Text(if (action == QuickAction.Plan) "保存计划" else "确认${action.title}")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun StatementDialog(holdings: List<Holding>, daily: Long, hidden: Boolean, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = CardShape,
        title = { Text("收益账单") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Metric(
                    "昨日收益合计",
                    if (hidden) Mask else signedMoney(daily),
                    movementColor(daily.toDouble(), hidden)
                )
                HorizontalDivider(color = Line)
                holdings.forEach { holding ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            holding.name,
                            modifier = Modifier.weight(1f),
                            color = Ink,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            if (hidden) Mask else signedMoney(holding.dailyProfit),
                            color = movementColor(holding.dailyProfit.toDouble(), hidden),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WealthDashboardPreview() {
    WealthDashboard()
}
```