页面采用「暖白背景 + 深松绿资产卡 + 薄荷绿图表」的配色，以大字号金额、柔和分隔线和统一圆角建立清晰的信息层级；涨跌遵循国内金融习惯，以红色表示正收益、绿色表示负收益。收益走势采用 Canvas 绘制平滑曲线、渐变填充与零值参考线，支持近 7 日和近 1 月切换，资产环图则与持仓金额实时联动。金额脱敏、周期切换、持仓排序和定投开关均使用 Compose 状态驱动，并加入淡入淡出、尺寸变化或数值过渡动画。下面是完整单文件实现，适用于已启用 Jetpack Compose、Material 3 和 `activity-compose` 的 Android 工程；快捷入口包含可操作的模拟转入转出、定投设置与收益账单，无需额外图标库。

```kotlin
package com.example.wealthdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private object WealthColors {
    val Background = Color(0xFFF5F6F2)
    val Card = Color.White
    val Ink = Color(0xFF20352F)
    val Secondary = Color(0xFF7C8983)
    val Primary = Color(0xFF246C56)
    val DeepGreen = Color(0xFF123D32)
    val CardGreen = Color(0xFF215746)
    val Mint = Color(0xFF7DCEAB)
    val PaleMint = Color(0xFFEDF5EF)
    val Divider = Color(0xFFEDF0EB)
    val Gain = Color(0xFFC6534F)
    val GainOnDark = Color(0xFFFFAAA1)
    val Loss = Color(0xFF218360)
    val Cash = Color(0xFF95CBB2)
    val FixedIncome = Color(0xFF2E7860)
    val Equity = Color(0xFFD8B77A)
}

private val CardShape = RoundedCornerShape(24.dp)
private val SmallShape = RoundedCornerShape(12.dp)

private enum class AssetType(val title: String, val color: Color) {
    CASH("现金", WealthColors.Cash),
    FIXED("固收", WealthColors.FixedIncome),
    EQUITY("权益", WealthColors.Equity)
}

private enum class SortMode(val title: String) {
    AMOUNT("按金额"),
    INCOME("按日收益")
}

private enum class Period(val title: String) {
    WEEK("近 7 日"),
    MONTH("近 1 月")
}

private enum class QuickAction(val title: String) {
    DEPOSIT("转入"),
    WITHDRAW("转出"),
    PLAN("定投计划"),
    BILL("收益账单")
}

private data class Holding(
    val id: String,
    val name: String,
    val subtitle: String,
    val risk: String,
    val type: AssetType,
    val amount: Double,
    val dailyIncome: Double,
    val holdingReturn: Double
)

private data class TrendPoint(
    val date: String,
    val value: Float
)

private data class Allocation(
    val type: AssetType,
    val amount: Double
)

private val MockHoldings = listOf(
    Holding(
        id = "cash",
        name = "安心活钱",
        subtitle = "货币基金 · 灵活申赎",
        risk = "R1 低风险",
        type = AssetType.CASH,
        amount = 36_450.0,
        dailyIncome = 12.65,
        holdingReturn = 1.86
    ),
    Holding(
        id = "fixed",
        name = "稳盈季享 90 天",
        subtitle = "固收理财 · 90 天持有",
        risk = "R2 中低风险",
        type = AssetType.FIXED,
        amount = 100_000.0,
        dailyIncome = 18.42,
        holdingReturn = 3.28
    ),
    Holding(
        id = "bond",
        name = "长青纯债精选",
        subtitle = "债券基金 · 稳健配置",
        risk = "R2 中低风险",
        type = AssetType.FIXED,
        amount = 50_000.0,
        dailyIncome = -8.36,
        holdingReturn = -0.42
    ),
    Holding(
        id = "equity",
        name = "远见沪深 300 指数",
        subtitle = "指数基金 · 长期成长",
        risk = "R3 中风险",
        type = AssetType.EQUITY,
        amount = 100_000.0,
        dailyIncome = 105.89,
        holdingReturn = 8.64
    )
)

private val WeekTrend = listOf(
    TrendPoint("06/06", -38f),
    TrendPoint("06/07", 64f),
    TrendPoint("06/08", 28f),
    TrendPoint("06/09", 112f),
    TrendPoint("06/10", 76f),
    TrendPoint("06/11", 156f),
    TrendPoint("06/12", 128.60f)
)

private val MonthTrend = listOf(
    TrendPoint("05/14", 24f),
    TrendPoint("05/15", 42f),
    TrendPoint("05/16", 18f),
    TrendPoint("05/17", -16f),
    TrendPoint("05/18", 35f),
    TrendPoint("05/19", 62f),
    TrendPoint("05/20", 46f),
    TrendPoint("05/21", 81f),
    TrendPoint("05/22", 55f),
    TrendPoint("05/23", 93f),
    TrendPoint("05/24", 70f),
    TrendPoint("05/25", 34f),
    TrendPoint("05/26", -12f),
    TrendPoint("05/27", 29f),
    TrendPoint("05/28", 68f),
    TrendPoint("05/29", 94f),
    TrendPoint("05/30", 120f),
    TrendPoint("05/31", 88f),
    TrendPoint("06/01", 102f),
    TrendPoint("06/02", 65f),
    TrendPoint("06/03", 47f),
    TrendPoint("06/04", -22f),
    TrendPoint("06/05", 16f)
) + WeekTrend

private fun money(value: Double): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    return DecimalFormat("#,##0.00", symbols).format(value)
}

private fun signedMoney(value: Double): String {
    val prefix = when {
        value > 0.0 -> "+"
        value < 0.0 -> "−"
        else -> ""
    }
    return prefix + money(abs(value))
}

private fun signedPercent(value: Double): String {
    return signedMoney(value) + "%"
}

private fun percentage(value: Double): String {
    return String.format(Locale.US, "%.1f%%", value)
}

private fun changeColor(value: Double): Color {
    return when {
        value > 0.0 -> WealthColors.Gain
        value < 0.0 -> WealthColors.Loss
        else -> WealthColors.Secondary
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WealthTheme {
                WealthDashboard()
            }
        }
    }
}

@Composable
private fun WealthTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = WealthColors.Primary,
            onPrimary = Color.White,
            secondary = WealthColors.Mint,
            background = WealthColors.Background,
            surface = WealthColors.Card,
            onSurface = WealthColors.Ink,
            onBackground = WealthColors.Ink
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WealthDashboard() {
    var amountsVisible by remember { mutableStateOf(true) }
    var period by remember { mutableStateOf(Period.WEEK) }
    var sortMode by remember { mutableStateOf(SortMode.AMOUNT) }
    var cashAmount by remember { mutableStateOf(36_450.0) }
    var activeAction by remember { mutableStateOf<QuickAction?>(null) }
    var planEnabled by remember { mutableStateOf(true) }
    var planAmount by remember { mutableStateOf(1_000) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val holdings = remember(cashAmount) {
        MockHoldings.map {
            if (it.id == "cash") it.copy(amount = cashAmount) else it
        }
    }
    val totalAssets = holdings.sumOf { it.amount }
    val yesterdayIncome = holdings.sumOf { it.dailyIncome }
    val allocations = remember(holdings) {
        AssetType.values().map { type ->
            Allocation(
                type = type,
                amount = holdings.filter { it.type == type }.sumOf { it.amount }
            )
        }
    }

    fun notify(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = WealthColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 18.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                DashboardHeader()
            }
            item {
                TotalAssetsCard(
                    totalAssets = totalAssets,
                    yesterdayIncome = yesterdayIncome,
                    visible = amountsVisible,
                    onToggleVisibility = { amountsVisible = !amountsVisible }
                )
            }
            item {
                QuickActions(
                    planEnabled = planEnabled,
                    onAction = { activeAction = it }
                )
            }
            item {
                TrendCard(
                    period = period,
                    visible = amountsVisible,
                    onPeriodChange = { period = it }
                )
            }
            item {
                AllocationCard(
                    allocations = allocations,
                    visible = amountsVisible
                )
            }
            item {
                HoldingsSection(
                    holdings = holdings,
                    visible = amountsVisible,
                    sortMode = sortMode,
                    onSortChange = { sortMode = it }
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "让每一份积累，都更有方向",
                        fontSize = 12.sp,
                        color = WealthColors.Secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "演示数据 · 历史收益不代表未来表现",
                        fontSize = 10.sp,
                        color = WealthColors.Secondary.copy(alpha = 0.75f)
                    )
                }
            }
        }

        activeAction?.let { action ->
            ModalBottomSheet(
                onDismissRequest = { activeAction = null },
                sheetState = sheetState,
                containerColor = WealthColors.Card,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ) {
                key(action) {
                    ActionSheet(
                        action = action,
                        cashAmount = cashAmount,
                        holdings = holdings,
                        visible = amountsVisible,
                        initialPlanEnabled = planEnabled,
                        initialPlanAmount = planAmount,
                        onTransfer = { delta ->
                            cashAmount = (cashAmount + delta).coerceAtLeast(0.0)
                            activeAction = null
                            notify(
                                if (delta > 0) {
                                    "模拟转入成功，现金资产已更新"
                                } else {
                                    "模拟转出成功，现金资产已更新"
                                }
                            )
                        },
                        onSavePlan = { enabled, amount ->
                            planEnabled = enabled
                            planAmount = amount
                            activeAction = null
                            notify(if (enabled) "定投计划已保存" else "定投计划已暂停")
                        },
                        onClose = { activeAction = null }
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "我的资产",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = WealthColors.Ink,
                letterSpacing = (-0.8).sp
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "每一份积累，都在向未来生长",
                fontSize = 12.sp,
                color = WealthColors.Secondary
            )
        }
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFFE5ECE2)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "林",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = WealthColors.Primary
            )
        }
    }
}

@Composable
private fun TotalAssetsCard(
    totalAssets: Double,
    yesterdayIncome: Double,
    visible: Boolean,
    onToggleVisibility: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(
                Brush.linearGradient(
                    listOf(WealthColors.DeepGreen, WealthColors.CardGreen)
                )
            )
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.035f),
                radius = size.width * 0.48f,
                center = Offset(size.width * 1.03f, size.height * 0.1f)
            )
            drawCircle(
                color = WealthColors.Mint.copy(alpha = 0.06f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.96f, size.height * 0.02f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(Modifier.padding(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "总资产（元）",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.72f)
                )
                IconButton(
                    onClick = onToggleVisibility,
                    modifier = Modifier.size(48.dp)
                ) {
                    EyeIcon(
                        visible = visible,
                        modifier = Modifier
                            .size(21.dp)
                            .semantics {
                                contentDescription =
                                    if (visible) "隐藏资产金额" else "显示资产金额"
                            }
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "资产总览",
                    fontSize = 10.sp,
                    color = WealthColors.Mint,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            Crossfade(
                targetState = visible,
                animationSpec = tween(220),
                label = "assetPrivacy"
            ) { show ->
                Text(
                    text = if (show) money(totalAssets) else "••••••••",
                    fontSize = 36.sp,
                    lineHeight = 44.sp,
                    letterSpacing = (-1).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(22.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
            Spacer(Modifier.height(19.dp))

            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "昨日收益",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = if (visible) signedMoney(yesterdayIncome) else "••••",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (yesterdayIncome >= 0) {
                            WealthColors.GainOnDark
                        } else {
                            WealthColors.Mint
                        }
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "累计收益率",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = if (visible) "+4.82%" else "••••",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WealthColors.GainOnDark
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(5.dp)
                        .background(WealthColors.Mint, CircleShape)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "示例数据更新于 06/12 09:41",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun EyeIcon(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val slashAlpha by animateFloatAsState(
        targetValue = if (visible) 0f else 1f,
        animationSpec = tween(180),
        label = "eyeSlash"
    )

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val color = Color.White.copy(alpha = 0.8f)
        val outline = Path().apply {
            moveTo(w * 0.06f, h * 0.5f)
            cubicTo(w * 0.3f, h * 0.1f, w * 0.7f, h * 0.1f, w * 0.94f, h * 0.5f)
            cubicTo(w * 0.7f, h * 0.9f, w * 0.3f, h * 0.9f, w * 0.06f, h * 0.5f)
            close()
        }
        drawPath(outline, color, style = Stroke(width = 1.5.dp.toPx()))
        drawCircle(
            color = color,
            radius = w * 0.12f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawLine(
            color = color.copy(alpha = slashAlpha),
            start = Offset(w * 0.12f, h * 0.12f),
            end = Offset(w * 0.88f, h * 0.88f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun QuickActions(
    planEnabled: Boolean,
    onAction: (QuickAction) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuickAction.values().forEach { action ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(SmallShape)
                    .clickable(
                        role = Role.Button,
                        onClick = { onAction(action) }
                    )
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(49.dp)
                        .background(
                            color = if (action == QuickAction.PLAN) {
                                Color(0xFFF1EBDD)
                            } else {
                                Color(0xFFE7EFE8)
                            },
                            shape = RoundedCornerShape(17.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ShortcutIcon(action, Modifier.size(25.dp))
                    if (action == QuickAction.PLAN && planEnabled) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(5.dp)
                                .size(5.dp)
                                .background(WealthColors.Primary, CircleShape)
                        )
                    }
                }
                Spacer(Modifier.height(9.dp))
                Text(
                    text = action.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = WealthColors.Ink
                )
            }
        }
    }
}

@Composable
private fun ShortcutIcon(
    action: QuickAction,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()
        val color = WealthColors.Primary

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(
                color = color,
                start = Offset(w * x1, h * y1),
                end = Offset(w * x2, h * y2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }

        when (action) {
            QuickAction.DEPOSIT,
            QuickAction.WITHDRAW -> {
                val incoming = action == QuickAction.DEPOSIT
                line(0.16f, 0.61f, 0.16f, 0.84f)
                line(0.16f, 0.84f, 0.84f, 0.84f)
                line(0.84f, 0.84f, 0.84f, 0.61f)
                line(0.5f, 0.12f, 0.5f, 0.61f)
                val tip = if (incoming) 0.61f else 0.12f
                val wing = if (incoming) 0.42f else 0.31f
                line(0.31f, wing, 0.5f, tip)
                line(0.69f, wing, 0.5f, tip)
            }
            QuickAction.PLAN -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.13f, h * 0.2f),
                    size = Size(w * 0.74f, h * 0.66f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        w * 0.08f,
                        h * 0.08f
                    ),
                    style = Stroke(stroke)
                )
                line(0.13f, 0.4f, 0.87f, 0.4f)
                line(0.33f, 0.11f, 0.33f, 0.28f)
                line(0.67f, 0.11f, 0.67f, 0.28f)
                line(0.34f, 0.62f, 0.46f, 0.73f)
                line(0.46f, 0.73f, 0.68f, 0.52f)
            }
            QuickAction.BILL -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.22f, h * 0.1f),
                    size = Size(w * 0.57f, h * 0.8f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        w * 0.06f,
                        h * 0.06f
                    ),
                    style = Stroke(stroke)
                )
                line(0.36f, 0.34f, 0.65f, 0.34f)
                line(0.36f, 0.51f, 0.65f, 0.51f)
                line(0.36f, 0.68f, 0.54f, 0.68f)
            }
        }
    }
}

@Composable
private fun DashboardCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = WealthColors.Card),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
private fun <T> SegmentedControl(
    options: List<T>,
    selected: T,
    title: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(SmallShape)
            .background(WealthColors.Background)
            .padding(3.dp)
    ) {
        options.forEach { option ->
            val selectedOption = option == selected
            val background by animateColorAsState(
                targetValue = if (selectedOption) {
                    Color.White
                } else {
                    Color.Transparent
                },
                animationSpec = tween(180),
                label = "segmentBackground"
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(background)
                    .clickable(
                        role = Role.Tab,
                        onClick = { onSelected(option) }
                    )
                    .heightIn(min = 40.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title(option),
                    fontSize = 11.sp,
                    fontWeight = if (selectedOption) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    },
                    color = if (selectedOption) {
                        WealthColors.Primary
                    } else {
                        WealthColors.Secondary
                    }
                )
            }
        }
    }
}

@Composable
private fun TrendCard(
    period: Period,
    visible: Boolean,
    onPeriodChange: (Period) -> Unit
) {
    DashboardCard {
        Column(Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "收益走势",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WealthColors.Ink
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "每日收益 · 元",
                        fontSize = 10.sp,
                        color = WealthColors.Secondary
                    )
                }
                SegmentedControl(
                    options = Period.values().toList(),
                    selected = period,
                    title = { it.title },
                    onSelected = onPeriodChange
                )
            }

            Spacer(Modifier.height(18.dp))

            AnimatedContent(
                targetState = period,
                transitionSpec = {
                    fadeIn(tween(300)) togetherWith fadeOut(tween(150))
                },
                label = "trendPeriod"
            ) { selectedPeriod ->
                val points = if (selectedPeriod == Period.WEEK) {
                    WeekTrend
                } else {
                    MonthTrend
                }
                val sum = points.sumOf { it.value.toDouble() }

                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = if (visible) signedMoney(sum) else "••••••",
                            color = changeColor(sum),
                            fontSize = 27.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "区间累计收益",
                            color = WealthColors.Secondary,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    IncomeLineChart(
                        points = points,
                        visible = visible
                    )
                }
            }
        }
    }
}

@Composable
private fun IncomeLineChart(
    points: List<TrendPoint>,
    visible: Boolean
) {
    val minValue = floor(
        minOf(points.minOf { it.value }, 0f).toDouble() / 50.0
    ).toFloat() * 50f
    val maxValue = ceil(
        maxOf(points.maxOf { it.value }, 50f).toDouble() / 50.0
    ).toFloat() * 50f
    val middleValue = (minValue + maxValue) / 2f
    val range = (maxValue - minValue).coerceAtLeast(1f)

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(158.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(34.dp)
                    .height(150.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(maxValue, middleValue, minValue).forEach { value ->
                    Text(
                        text = if (visible) value.roundToInt().toString() else "••",
                        fontSize = 9.sp,
                        color = WealthColors.Secondary
                    )
                }
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(150.dp)
                    .semantics {
                        contentDescription = if (visible) {
                            "每日收益走势图，${points.first().date}至${points.last().date}，" +
                                "最新收益${money(points.last().value.toDouble())}元"
                        } else {
                            "每日收益走势图，金额已隐藏"
                        }
                    }
            ) {
                val top = 7.dp.toPx()
                val bottom = size.height - 7.dp.toPx()
                val plotHeight = bottom - top
                val left = 4.dp.toPx()
                val right = size.width - 6.dp.toPx()
                val plotWidth = right - left

                fun yFor(value: Float): Float {
                    return bottom - (value - minValue) / range * plotHeight
                }

                listOf(maxValue, middleValue, minValue).forEach { value ->
                    drawLine(
                        color = WealthColors.Divider,
                        start = Offset(left, yFor(value)),
                        end = Offset(right, yFor(value)),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(3.dp.toPx(), 5.dp.toPx())
                        )
                    )
                }

                if (minValue < 0f && maxValue > 0f) {
                    drawLine(
                        color = WealthColors.Secondary.copy(alpha = 0.25f),
                        start = Offset(left, yFor(0f)),
                        end = Offset(right, yFor(0f)),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(4.dp.toPx(), 4.dp.toPx())
                        )
                    )
                }

                val positions = points.mapIndexed { index, point ->
                    Offset(
                        x = left + index.toFloat() /
                            (points.size - 1).coerceAtLeast(1) * plotWidth,
                        y = yFor(point.value)
                    )
                }

                val line = Path().apply {
                    moveTo(positions.first().x, positions.first().y)
                    for (index in 1 until positions.size) {
                        val previous = positions[index - 1]
                        val current = positions[index]
                        val centerX = (previous.x + current.x) / 2f
                        cubicTo(
                            centerX,
                            previous.y,
                            centerX,
                            current.y,
                            current.x,
                            current.y
                        )
                    }
                }

                val fill = Path().apply {
                    addPath(line)
                    lineTo(positions.last().x, bottom)
                    lineTo(positions.first().x, bottom)
                    close()
                }

                clipRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height
                ) {
                    drawPath(
                        path = fill,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                WealthColors.Mint.copy(alpha = 0.36f),
                                WealthColors.Mint.copy(alpha = 0.02f)
                            ),
                            startY = top,
                            endY = bottom
                        )
                    )
                    drawPath(
                        path = line,
                        color = WealthColors.Primary,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }

                val last = positions.last()
                drawCircle(
                    color = WealthColors.Mint.copy(alpha = 0.28f),
                    radius = 6.dp.toPx(),
                    center = last
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = last
                )
                drawCircle(
                    color = WealthColors.Primary,
                    radius = 2.8.dp.toPx(),
                    center = last
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 38.dp, end = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf(
                points.first().date,
                points[points.size / 2].date,
                points.last().date
            ).forEach { date ->
                Text(
                    text = date,
                    fontSize = 9.sp,
                    color = WealthColors.Secondary
                )
            }
        }
    }
}

@Composable
private fun AllocationCard(
    allocations: List<Allocation>,
    visible: Boolean
) {
    val total = allocations.sumOf { it.amount }.coerceAtLeast(1.0)
    val cashFraction by animateFloatAsState(
        targetValue = (allocations[0].amount / total).toFloat(),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "cashAllocation"
    )
    val fixedFraction by animateFloatAsState(
        targetValue = (allocations[1].amount / total).toFloat(),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "fixedAllocation"
    )
    val equityFraction = (1f - cashFraction - fixedFraction).coerceAtLeast(0f)
    val fractions = listOf(cashFraction, fixedFraction, equityFraction)

    DashboardCard {
        Column(Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "资产分布",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WealthColors.Ink
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "3 类资产",
                    fontSize = 10.sp,
                    color = WealthColors.Secondary
                )
            }

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics {
                                contentDescription = allocations.joinToString("，") {
                                    "${it.type.title}占比${percentage(it.amount / total * 100)}"
                                }
                            }
                    ) {
                        val stroke = 15.dp.toPx()
                        val inset = stroke / 2f + 2.dp.toPx()
                        val bounds = Rect(
                            inset,
                            inset,
                            size.width - inset,
                            size.height - inset
                        )
                        var start = -90f

                        allocations.forEachIndexed { index, allocation ->
                            val fullSweep = fractions[index] * 360f
                            val gap = minOf(5f, fullSweep * 0.15f)
                            if (fullSweep > 0f) {
                                drawArc(
                                    color = allocation.type.color,
                                    startAngle = start + gap / 2f,
                                    sweepAngle = (fullSweep - gap).coerceAtLeast(0f),
                                    useCenter = false,
                                    topLeft = bounds.topLeft,
                                    size = bounds.size,
                                    style = Stroke(
                                        width = stroke,
                                        cap = StrokeCap.Butt
                                    )
                                )
                            }
                            start += fullSweep
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "100",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WealthColors.Ink
                        )
                        Text(
                            text = "资产占比 %",
                            fontSize = 9.sp,
                            color = WealthColors.Secondary
                        )
                    }
                }

                Spacer(Modifier.width(20.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    allocations.forEach { allocation ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(7.dp)
                                        .background(
                                            allocation.type.color,
                                            CircleShape
                                        )
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = allocation.type.title,
                                    fontSize = 12.sp,
                                    color = WealthColors.Ink
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = percentage(allocation.amount / total * 100),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = WealthColors.Ink
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (visible) {
                                    "¥ ${money(allocation.amount)}"
                                } else {
                                    "¥ ••••••"
                                },
                                fontSize = 10.sp,
                                color = WealthColors.Secondary,
                                modifier = Modifier.padding(start = 13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingsSection(
    holdings: List<Holding>,
    visible: Boolean,
    sortMode: SortMode,
    onSortChange: (SortMode) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "我的持仓",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WealthColors.Ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "共 ${holdings.size} 只产品 · 从高到低",
                    fontSize = 10.sp,
                    color = WealthColors.Secondary
                )
            }
            SegmentedControl(
                options = SortMode.values().toList(),
                selected = sortMode,
                title = { it.title },
                onSelected = onSortChange
            )
        }

        Spacer(Modifier.height(14.dp))

        DashboardCard {
            AnimatedContent(
                targetState = sortMode,
                transitionSpec = {
                    fadeIn(tween(260)) togetherWith fadeOut(tween(130))
                },
                label = "holdingSort"
            ) { mode ->
                val sorted = when (mode) {
                    SortMode.AMOUNT -> holdings.sortedByDescending { it.amount }
                    SortMode.INCOME -> holdings.sortedByDescending { it.dailyIncome }
                }

                Column {
                    sorted.forEachIndexed { index, holding ->
                        HoldingRow(
                            holding = holding,
                            visible = visible
                        )
                        if (index < sorted.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                color = WealthColors.Divider
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingRow(
    holding: Holding,
    visible: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 19.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        holding.type.color.copy(alpha = 0.15f),
                        RoundedCornerShape(11.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (holding.id) {
                        "cash" -> "活"
                        "fixed" -> "稳"
                        "bond" -> "债"
                        else -> "指"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (holding.type == AssetType.EQUITY) {
                        Color(0xFF94733F)
                    } else {
                        WealthColors.Primary
                    }
                )
            }
            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = holding.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WealthColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = holding.subtitle,
                    fontSize = 9.sp,
                    color = WealthColors.Secondary
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = holding.risk,
            fontSize = 9.sp,
            color = if (holding.type == AssetType.EQUITY) {
                Color(0xFF94733F)
            } else {
                WealthColors.Primary
            },
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(
                    if (holding.type == AssetType.EQUITY) {
                        Color(0xFFF7F0E4)
                    } else {
                        WealthColors.PaleMint
                    }
                )
                .padding(horizontal = 7.dp, vertical = 3.dp)
        )

        Spacer(Modifier.height(14.dp))

        Row(Modifier.fillMaxWidth()) {
            HoldingMetric(
                title = "持有金额",
                value = if (visible) money(holding.amount) else "••••••",
                valueColor = WealthColors.Ink,
                modifier = Modifier.weight(1.25f)
            )
            HoldingMetric(
                title = "最新日收益",
                value = if (visible) signedMoney(holding.dailyIncome) else "••••",
                valueColor = changeColor(holding.dailyIncome),
                modifier = Modifier.weight(1f),
                alignment = Alignment.CenterHorizontally
            )
            HoldingMetric(
                title = "持有收益率",
                value = if (visible) signedPercent(holding.holdingReturn) else "••••",
                valueColor = changeColor(holding.holdingReturn),
                modifier = Modifier.weight(1f),
                alignment = Alignment.End
            )
        }
    }
}

@Composable
private fun HoldingMetric(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = title,
            fontSize = 9.sp,
            color = WealthColors.Secondary
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            maxLines = 1
        )
    }
}

@Composable
private fun ActionSheet(
    action: QuickAction,
    cashAmount: Double,
    holdings: List<Holding>,
    visible: Boolean,
    initialPlanEnabled: Boolean,
    initialPlanAmount: Int,
    onTransfer: (Double) -> Unit,
    onSavePlan: (Boolean, Int) -> Unit,
    onClose: () -> Unit
) {
    var transferAmount by remember {
        mutableStateOf(
            if (action == QuickAction.WITHDRAW) {
                minOf(1_000f, cashAmount.toFloat())
            } else {
                1_000f
            }
        )
    }
    var draftPlanEnabled by remember { mutableStateOf(initialPlanEnabled) }
    var draftPlanAmount by remember { mutableStateOf(initialPlanAmount.toFloat()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(
            start = 24.dp,
            end = 24.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = action.title,
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold,
                color = WealthColors.Ink
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = when (action) {
                    QuickAction.DEPOSIT -> "模拟资金转入「安心活钱」"
                    QuickAction.WITHDRAW -> "模拟从「安心活钱」转出资金"
                    QuickAction.PLAN -> "用有节奏的投入，积累长期价值"
                    QuickAction.BILL -> "06/12 收益明细 · 示例数据"
                },
                fontSize = 12.sp,
                color = WealthColors.Secondary
            )
        }

        when (action) {
            QuickAction.DEPOSIT,
            QuickAction.WITHDRAW -> {
                val isDeposit = action == QuickAction.DEPOSIT
                val maximum = if (isDeposit) {
                    50_000f
                } else {
                    minOf(cashAmount, 50_000.0).toFloat()
                }
                val normalizedAmount =
                    (transferAmount.toDouble() * 100).roundToInt() / 100.0
                val canTransfer = normalizedAmount > 0.0 &&
                    (isDeposit || normalizedAmount <= cashAmount)

                item {
                    Surface(
                        color = WealthColors.PaleMint,
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp)) {
                            Text(
                                text = "操作金额（元）",
                                fontSize = 12.sp,
                                color = WealthColors.Secondary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = money(normalizedAmount),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WealthColors.Ink
                            )
                            Spacer(Modifier.height(10.dp))
                            Slider(
                                value = transferAmount.coerceIn(
                                    0f,
                                    maximum.coerceAtLeast(1f)
                                ),
                                onValueChange = { raw ->
                                    transferAmount = if (raw >= maximum - 1f) {
                                        maximum
                                    } else {
                                        ((raw / 100f).roundToInt() * 100f)
                                            .coerceIn(0f, maximum)
                                    }
                                },
                                enabled = maximum > 0f,
                                valueRange = 0f..maximum.coerceAtLeast(1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = WealthColors.Primary,
                                    activeTrackColor = WealthColors.Primary,
                                    inactiveTrackColor = WealthColors.Cash.copy(alpha = 0.3f)
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "¥ 0",
                                    fontSize = 10.sp,
                                    color = WealthColors.Secondary
                                )
                                Text(
                                    text = "¥ ${money(maximum.toDouble())}",
                                    fontSize = 10.sp,
                                    color = WealthColors.Secondary
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = if (visible) {
                            "当前现金资产：¥ ${money(cashAmount)}"
                        } else {
                            "当前现金资产：¥ ••••••"
                        },
                        fontSize = 12.sp,
                        color = WealthColors.Secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "本次仅更新页面演示余额，昨日收益及历史走势保持为示例记录。",
                        fontSize = 11.sp,
                        lineHeight = 17.sp,
                        color = WealthColors.Secondary
                    )
                }

                item {
                    SheetButton(
                        text = if (isDeposit) "确认模拟转入" else "确认模拟转出",
                        enabled = canTransfer,
                        onClick = {
                            onTransfer(
                                if (isDeposit) normalizedAmount else -normalizedAmount
                            )
                        }
                    )
                }
            }

            QuickAction.PLAN -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(WealthColors.PaleMint)
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "每周定投",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WealthColors.Ink
                                )
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = if (draftPlanEnabled) {
                                        "每周一 · 远见沪深 300 指数"
                                    } else {
                                        "计划已暂停"
                                    },
                                    fontSize = 11.sp,
                                    color = WealthColors.Secondary
                                )
                            }
                            Switch(
                                checked = draftPlanEnabled,
                                onCheckedChange = { draftPlanEnabled = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = WealthColors.Primary
                                )
                            )
                        }

                        if (draftPlanEnabled) {
                            Spacer(Modifier.height(20.dp))
                            Text(
                                text = "每期投入",
                                fontSize = 11.sp,
                                color = WealthColors.Secondary
                            )
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = "¥ ${money(draftPlanAmount.toDouble())}",
                                fontSize = 29.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WealthColors.Ink
                            )
                            Slider(
                                value = draftPlanAmount,
                                onValueChange = {
                                    draftPlanAmount =
                                        ((it / 100f).roundToInt() * 100f)
                                            .coerceIn(100f, 5_000f)
                                },
                                valueRange = 100f..5_000f,
                                colors = SliderDefaults.colors(
                                    thumbColor = WealthColors.Primary,
                                    activeTrackColor = WealthColors.Primary
                                )
                            )
                            Text(
                                text = "每期 ¥100–¥5,000，以 ¥100 为步长",
                                fontSize = 10.sp,
                                color = WealthColors.Secondary
                            )
                        }
                    }
                }
                item {
                    Text(
                        text = "此计划仅作交互演示，不会发起真实扣款；设置在本次页面会话内有效。",
                        fontSize = 11.sp,
                        lineHeight = 18.sp,
                        color = WealthColors.Secondary
                    )
                }
                item {
                    SheetButton(
                        text = "保存计划",
                        onClick = {
                            onSavePlan(draftPlanEnabled, draftPlanAmount.roundToInt())
                        }
                    )
                }
            }

            QuickAction.BILL -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(WealthColors.PaleMint)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "昨日合计收益",
                            fontSize = 12.sp,
                            color = WealthColors.Secondary
                        )
                        Spacer(Modifier.height(8.dp))
                        val total = holdings.sumOf { it.dailyIncome }
                        Text(
                            text = if (visible) signedMoney(total) else "••••••",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = changeColor(total)
                        )
                    }
                }

                holdings.forEach { holding ->
                    item(key = holding.id) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = holding.name,
                                    fontSize = 13.sp,
                                    color = WealthColors.Ink
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = holding.type.title,
                                    fontSize = 10.sp,
                                    color = WealthColors.Secondary
                                )
                            }
                            Text(
                                text = if (visible) {
                                    signedMoney(holding.dailyIncome)
                                } else {
                                    "••••"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = changeColor(holding.dailyIncome)
                            )
                        }
                    }
                }

                item {
                    SheetButton(
                        text = "完成",
                        onClick = onClose
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = WealthColors.Primary,
            contentColor = Color.White
        )
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun WealthDashboardPreview() {
    WealthTheme {
        WealthDashboard()
    }
}
```