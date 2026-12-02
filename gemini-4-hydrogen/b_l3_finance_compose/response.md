### 设计思路

1. **视觉与色彩体系**：采用“深海藏青 + 暖金点缀”的私行级金融视觉基调，顶部总资产卡片使用深邃渐变（`#0F1D32` 至 `#1A2F4E`）建立视觉重心，下方数据卡片采用高对比度的纯白表面与浅灰蓝画布（`#F4F6FA`）区隔层级；遵循国内理财应用习惯，以暖珊瑚红（`#E14B4B`）标识正收益、以翡翠绿（`#16A34A`）标识负收益，强化涨跌语义。
2. **排版与数值规范**：对所有金额与收益率启用等宽数字特性（`fontFeatureSettings = "tnum"`），避免切换隐私脱敏、时间周期或排序方式时数字发生水平抖动；通过圆角（`20.dp` 主卡、`16.dp` 列表卡）与微弱描边（`#E6ECF4`）营造轻量且有序的卡片呼吸感。
3. **数据可视化交互**：折线图使用 `Canvas` 绘制平滑三阶贝塞尔曲线与垂直渐变填充，切换「近 7 日 / 近 1 月」时通过 `animateFloatAsState` 触发路径渐进动画；资产分布环形图支持点击图例或色块高亮对应品类（现金、固收、权益），并在环心实时呈现该品类的占比与金额。
4. **状态响应与工程细节**：通过 `remember` 与 `mutableStateOf` 管理隐私开关、周期切换、品类选中及持仓排序（支持按金额、日收益、收益率切换并支持升降序反转），配合 `AnimatedContent` 与 `SnackbarHost` 提供细腻的过渡反馈。

```kotlin
package com.example.wealthdashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import kotlin.math.abs

// ==========================================
// 1. 配色与设计系统常量
// ==========================================
object WealthColors {
    val Background = Color(0xFFF4F6FA)
    val CardSurface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE6ECF4)
    val Divider = Color(0xFFF0F3F8)

    val HeroGradientStart = Color(0xFF0F1D32)
    val HeroGradientEnd = Color(0xFF1B3358)
    val HeroAccentGold = Color(0xFFE8C68E)
    val HeroSubText = Color(0xFFB3C2D9)

    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF5A6577)
    val TextMuted = Color(0xFF94A3B8)

    val BrandBlue = Color(0xFF2563EB)
    val BrandBlueSoft = Color(0xFFEFF5FF)

    // 涨跌语义色（国内理财：红涨绿跌）
    val GainRed = Color(0xFFE14B4B)
    val GainRedSoft = Color(0xFFFDECEC)
    val LossGreen = Color(0xFF16A34A)
    val LossGreenSoft = Color(0xFFDCFCE7)

    // 资产分布图色彩
    val CashColor = Color(0xFF3B82F6)
    val FixedIncomeColor = Color(0xFF14B8A6)
    val EquityColor = Color(0xFFF59E0B)

    // 风险等级标签色
    val RiskLowBg = Color(0xFFE0F2FE)
    val RiskLowText = Color(0xFF0369A1)
    val RiskMidBg = Color(0xFFFEF3C7)
    val RiskMidText = Color(0xFFB45309)
    val RiskHighBg = Color(0xFFFEE2E2)
    val RiskHighText = Color(0xFFB91C1C)
}

// ==========================================
// 2. 数据模型与枚举
// ==========================================
enum class TimeRange(val label: String) {
    SEVEN_DAYS("近7日"),
    THIRTY_DAYS("近1月")
}

enum class SortField(val label: String) {
    AMOUNT("按金额"),
    DAILY_RETURN("按日收益"),
    RETURN_RATE("按收益率")
}

enum class QuickActionType(val label: String) {
    DEPOSIT("转入"),
    WITHDRAW("转出"),
    AUTO_INVEST("定投计划"),
    BILL("收益账单")
}

enum class RiskLevel(val label: String, val bgColor: Color, val textColor: Color) {
    R1("R1 低风险", WealthColors.RiskLowBg, WealthColors.RiskLowText),
    R2("R2 中低风险", WealthColors.RiskLowBg, WealthColors.RiskLowText),
    R3("R3 中风险", WealthColors.RiskMidBg, WealthColors.RiskMidText),
    R4("R4 中高风险", WealthColors.RiskHighBg, WealthColors.RiskHighText)
}

data class AssetOverview(
    val totalAssets: Double,
    val yesterdayReturn: Double,
    val totalReturnRate: Double,
    val cumulativeProfit: Double
)

data class YieldPoint(
    val dateLabel: String,
    val value: Double
)

data class AssetAllocation(
    val name: String,
    val amount: Double,
    val ratio: Float,
    val color: Color
)

data class WealthProduct(
    val id: String,
    val name: String,
    val category: String,
    val riskLevel: RiskLevel,
    val holdingAmount: Double,
    val dailyReturn: Double,
    val returnRate: Double
)

// ==========================================
// 3. Mock 数据
// ==========================================
object WealthMockData {
    val overview = AssetOverview(
        totalAssets = 284100.00,
        yesterdayReturn = 360.45,
        totalReturnRate = 8.64,
        cumulativeProfit = 22584.20
    )

    val sevenDayYields = listOf(
        YieldPoint("11/25", 112.40),
        YieldPoint("11/26", 186.20),
        YieldPoint("11/27", 142.80),
        YieldPoint("11/28", 268.50),
        YieldPoint("11/29", 315.10),
        YieldPoint("11/30", 294.30),
        YieldPoint("12/01", 360.45)
    )

    val thirtyDayYields = listOf(
        YieldPoint("11/02", 68.00),
        YieldPoint("11/05", 125.40),
        YieldPoint("11/08", 94.20),
        YieldPoint("11/11", 178.60),
        YieldPoint("11/14", 210.80),
        YieldPoint("11/17", 192.50),
        YieldPoint("11/20", 254.00),
        YieldPoint("11/23", 232.10),
        YieldPoint("11/26", 288.40),
        YieldPoint("11/29", 315.10),
        YieldPoint("12/01", 360.45)
    )

    val allocations = listOf(
        AssetAllocation("现金", 42580.00, 0.15f, WealthColors.CashColor),
        AssetAllocation("固收", 182600.00, 0.64f, WealthColors.FixedIncomeColor),
        AssetAllocation("权益", 58920.00, 0.21f, WealthColors.EquityColor)
    )

    val products = listOf(
        WealthProduct(
            id = "p1",
            name = "添利宝货币增强 A",
            category = "现金管理",
            riskLevel = RiskLevel.R1,
            holdingAmount = 42580.00,
            dailyReturn = 2.68,
            returnRate = 2.31
        ),
        WealthProduct(
            id = "p2",
            name = "安享季季红纯债 C",
            category = "稳健固收",
            riskLevel = RiskLevel.R2,
            holdingAmount = 118400.00,
            dailyReturn = 248.86,
            returnRate = 4.18
        ),
        WealthProduct(
            id = "p3",
            name = "稳健双利混合精选",
            category = "固收增强",
            riskLevel = RiskLevel.R3,
            holdingAmount = 64200.00,
            dailyReturn = 291.56,
            returnRate = 6.85
        ),
        WealthProduct(
            id = "p4",
            name = "沪深300增强指数 A",
            category = "权益指数",
            riskLevel = RiskLevel.R4,
            holdingAmount = 58920.00,
            dailyReturn = -182.65,
            returnRate = 11.42
        )
    )
}

// ==========================================
// 4. 格式化工具函数
// ==========================================
private val currencyFormatter = DecimalFormat("#,##0.00")
private val percentFormatter = DecimalFormat("0.00")

private fun formatCurrency(amount: Double): String = "¥${currencyFormatter.format(amount)}"

private fun formatSignedCurrency(amount: Double): String {
    val prefix = if (amount >= 0) "+" else "-"
    return "${prefix}¥${currencyFormatter.format(abs(amount))}"
}

private fun formatSignedPercent(rate: Double): String {
    val prefix = if (rate >= 0) "+" else "-"
    return "$prefix${percentFormatter.format(abs(rate))}%"
}

private val tabularTextStyle = TextStyle(fontFeatureSettings = "tnum")

// ==========================================
// 5. 主页面 Composable
// ==========================================
@Composable
fun WealthDashboardScreen(
    modifier: Modifier = Modifier
) {
    var isAmountVisible by remember { mutableStateOf(true) }
    var selectedRange by remember { mutableStateOf(TimeRange.SEVEN_DAYS) }
    var selectedAllocationIndex by remember { mutableIntStateOf(1) }
    var sortField by remember { mutableStateOf(SortField.AMOUNT) }
    var sortDescending by remember { mutableStateOf(true) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val sortedProducts = remember(sortField, sortDescending) {
        val base = WealthMockData.products
        val sorted = when (sortField) {
            SortField.AMOUNT -> base.sortedBy { it.holdingAmount }
            SortField.DAILY_RETURN -> base.sortedBy { it.dailyReturn }
            SortField.RETURN_RATE -> base.sortedBy { it.returnRate }
        }
        if (sortDescending) sorted.reversed() else sorted
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = WealthColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DashboardTopBar(
                    onUpdateTipClick = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("资产数据已同步至最新净值（12/01）")
                        }
                    }
                )
            }

            item {
                TotalAssetHeroCard(
                    overview = WealthMockData.overview,
                    isAmountVisible = isAmountVisible,
                    onToggleVisibility = { isAmountVisible = !isAmountVisible }
                )
            }

            item {
                QuickActionsBar(
                    onActionClick = { action ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("进入「${action.label}」功能")
                        }
                    }
                )
            }

            item {
                YieldTrendSection(
                    selectedRange = selectedRange,
                    onRangeSelected = { selectedRange = it },
                    points = if (selectedRange == TimeRange.SEVEN_DAYS) {
                        WealthMockData.sevenDayYields
                    } else {
                        WealthMockData.thirtyDayYields
                    },
                    isAmountVisible = isAmountVisible
                )
            }

            item {
                AssetAllocationSection(
                    allocations = WealthMockData.allocations,
                    selectedIndex = selectedAllocationIndex,
                    onSelectSlice = { selectedAllocationIndex = it },
                    isAmountVisible = isAmountVisible
                )
            }

            item {
                HoldingsSectionHeader(
                    sortField = sortField,
                    sortDescending = sortDescending,
                    onSortFieldClick = { clicked ->
                        if (sortField == clicked) {
                            sortDescending = !sortDescending
                        } else {
                            sortField = clicked
                            sortDescending = true
                        }
                    }
                )
            }

            items(
                items = sortedProducts,
                key = { it.id }
            ) { product ->
                HoldingProductCard(
                    product = product,
                    isAmountVisible = isAmountVisible,
                    onClick = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("查看「${product.name}」持仓详情")
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// ==========================================
// 6. 子组件拆分
// ==========================================
@Composable
private fun DashboardTopBar(
    onUpdateTipClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "个人财富总览",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = WealthColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "稳健配置 · 收益每日更新",
                fontSize = 12.sp,
                color = WealthColors.TextMuted
            )
        }

        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onUpdateTipClick),
            color = WealthColors.CardSurface,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, WealthColors.CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(WealthColors.LossGreen)
                )
                Text(
                    text = "净值已更新",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = WealthColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun TotalAssetHeroCard(
    overview: AssetOverview,
    isAmountVisible: Boolean,
    onToggleVisibility: () -> Unit
) {
    val heroBrush = Brush.linearGradient(
        colors = listOf(WealthColors.HeroGradientStart, WealthColors.HeroGradientEnd),
        start = Offset.Zero,
        end = Offset(900f, 600f)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(heroBrush)
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "总资产 (元)",
                        fontSize = 13.sp,
                        color = WealthColors.HeroSubText,
                        fontWeight = FontWeight.Medium
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onToggleVisibility)
                            .padding(6.dp)
                    ) {
                        EyeVisibilityIcon(
                            visible = isAmountVisible,
                            tint = WealthColors.HeroSubText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "资产配置健康度 92",
                        fontSize = 11.sp,
                        color = WealthColors.HeroAccentGold,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedContent(
                targetState = isAmountVisible,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
                label = "TotalAssetsMask"
            ) { visible ->
                Text(
                    text = if (visible) formatCurrency(overview.totalAssets) else "¥****.**",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = tabularTextStyle
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HeroMetricItem(
                    label = "昨日收益",
                    valueText = if (isAmountVisible) {
                        formatSignedCurrency(overview.yesterdayReturn)
                    } else {
                        "****"
                    },
                    isPositive = overview.yesterdayReturn >= 0,
                    showSemanticDot = isAmountVisible
                )

                HeroMetricItem(
                    label = "累计收益",
                    valueText = if (isAmountVisible) {
                        formatSignedCurrency(overview.cumulativeProfit)
                    } else {
                        "****"
                    },
                    isPositive = overview.cumulativeProfit >= 0,
                    showSemanticDot = isAmountVisible
                )

                HeroMetricItem(
                    label = "累计收益率",
                    valueText = formatSignedPercent(overview.totalReturnRate),
                    isPositive = overview.totalReturnRate >= 0,
                    showSemanticDot = true,
                    alignEnd = true
                )
            }
        }
    }
}

@Composable
private fun HeroMetricItem(
    label: String,
    valueText: String,
    isPositive: Boolean,
    showSemanticDot: Boolean,
    alignEnd: Boolean = false
) {
    val valueColor = if (!showSemanticDot) {
        Color.White
    } else if (isPositive) {
        Color(0xFFFF8A8A)
    } else {
        Color(0xFF6EE7B7)
    }

    Column(
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = WealthColors.HeroSubText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = valueText,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            style = tabularTextStyle
        )
    }
}

@Composable
private fun QuickActionsBar(
    onActionClick: (QuickActionType) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WealthColors.CardSurface),
        border = BorderStroke(1.dp, WealthColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionType.entries.forEach { action ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onActionClick(action) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(WealthColors.BrandBlueSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        QuickActionIcon(
                            type = action,
                            tint = WealthColors.BrandBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = action.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = WealthColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun YieldTrendSection(
    selectedRange: TimeRange,
    onRangeSelected: (TimeRange) -> Unit,
    points: List<YieldPoint>,
    isAmountVisible: Boolean
) {
    val latestValue = points.lastOrNull()?.value ?: 0.0
    val periodTotal = points.sumOf { it.value }
    val chartProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "ChartDrawProgress"
    )
    // 切换周期时触发重绘动画
    var animationKey by remember(selectedRange) { mutableStateOf(0f) }
    val animatedSweep by animateFloatAsState(
        targetValue = if (animationKey == 0f) 1f else 1f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "RangeAnimation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = WealthColors.CardSurface),
        border = BorderStroke(1.dp, WealthColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "收益走势",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = WealthColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isAmountVisible) {
                            "${selectedRange.label}累计 ${formatSignedCurrency(periodTotal)}"
                        } else {
                            "${selectedRange.label}累计 ****"
                        },
                        fontSize = 12.sp,
                        color = WealthColors.GainRed,
                        fontWeight = FontWeight.Medium,
                        style = tabularTextStyle
                    )
                }

                // 时间周期 Tab 切换
                Surface(
                    color = WealthColors.Background,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        TimeRange.entries.forEach { range ->
                            val isSelected = range == selectedRange
                            val bgColor by animateColorAsState(
                                targetValue = if (isSelected) WealthColors.CardSurface else Color.Transparent,
                                label = "TabBg"
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(bgColor)
                                    .clickable {
                                        animationKey += 1f
                                        onRangeSelected(range)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = range.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) WealthColors.BrandBlue else WealthColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            YieldLineChartCanvas(
                points = points,
                progress = chartProgress * animatedSweep,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // X轴起止日期与最新值提示
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = points.firstOrNull()?.dateLabel.orEmpty(),
                    fontSize = 11.sp,
                    color = WealthColors.TextMuted
                )
                Text(
                    text = if (isAmountVisible) {
                        "最新单日 ${formatSignedCurrency(latestValue)}"
                    } else {
                        "最新单日 ****"
                    },
                    fontSize = 11.sp,
                    color = WealthColors.TextSecondary,
                    style = tabularTextStyle
                )
                Text(
                    text = points.lastOrNull()?.dateLabel.orEmpty(),
                    fontSize = 11.sp,
                    color = WealthColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun YieldLineChartCanvas(
    points: List<YieldPoint>,
    progress: Float,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return

    Canvas(modifier = modifier) {
        val paddingTop = 12.dp.toPx()
        val paddingBottom = 8.dp.toPx()
        val paddingHorizontal = 6.dp.toPx()

        val chartWidth = size.width - paddingHorizontal * 2
        val chartHeight = size.height - paddingTop - paddingBottom

        val minVal = (points.minOf { it.value }) * 0.85
        val maxVal = (points.maxOf { it.value }) * 1.1
        val valueSpan = (maxVal - minVal).coerceAtLeast(1.0)

        // 绘制 3 条背景虚线网格
        val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        for (i in 0..2) {
            val y = paddingTop + (chartHeight / 2f) * i
            drawLine(
                color = WealthColors.CardBorder,
                start = Offset(paddingHorizontal, y),
                end = Offset(size.width - paddingHorizontal, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = gridDash
            )
        }

        val coords = points.mapIndexed { index, point ->
            val x = paddingHorizontal + (index.toFloat() / (points.size - 1)) * chartWidth
            val normalizedY = ((point.value - minVal) / valueSpan).toFloat()
            val y = paddingTop + chartHeight * (1f - normalizedY)
            Offset(x, y)
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 0 until coords.size - 1) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val controlX1 = p0.x + (p1.x - p0.x) * 0.45f
                val controlX2 = p0.x + (p1.x - p0.x) * 0.55f
                cubicTo(controlX1, p0.y, controlX2, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, size.height - paddingBottom)
            lineTo(coords.first().x, size.height - paddingBottom)
            close()
        }

        // 渐变填充
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    WealthColors.BrandBlue.copy(alpha = 0.24f * progress),
                    WealthColors.BrandBlue.copy(alpha = 0.0f)
                ),
                startY = paddingTop,
                endY = size.height - paddingBottom
            )
        )

        // 主折线
        drawPath(
            path = linePath,
            color = WealthColors.BrandBlue,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // 末位高亮圆点
        val lastPoint = coords.last()
        drawCircle(
            color = WealthColors.BrandBlue.copy(alpha = 0.2f),
            radius = 8.dp.toPx(),
            center = lastPoint
        )
        drawCircle(
            color = Color.White,
            radius = 4.5.dp.toPx(),
            center = lastPoint
        )
        drawCircle(
            color = WealthColors.BrandBlue,
            radius = 3.dp.toPx(),
            center = lastPoint
        )
    }
}

@Composable
private fun AssetAllocationSection(
    allocations: List<AssetAllocation>,
    selectedIndex: Int,
    onSelectSlice: (Int) -> Unit,
    isAmountVisible: Boolean
) {
    val selectedItem = allocations.getOrElse(selectedIndex) { allocations.first() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = WealthColors.CardSurface),
        border = BorderStroke(1.dp, WealthColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "资产分布",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = WealthColors.TextPrimary
                )
                Text(
                    text = "点击图例切换品类",
                    fontSize = 11.sp,
                    color = WealthColors.TextMuted
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 环形比例图
                Box(
                    modifier = Modifier.size(134.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AllocationDonutCanvas(
                        allocations = allocations,
                        selectedIndex = selectedIndex,
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = selectedItem.name,
                            fontSize = 12.sp,
                            color = WealthColors.TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${(selectedItem.ratio * 100).toInt()}%",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = WealthColors.TextPrimary,
                            style = tabularTextStyle
                        )
                    }
                }

                // 右侧图例列表
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    allocations.forEachIndexed { index, item ->
                        val isSelected = index == selectedIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) WealthColors.Background else Color.Transparent
                                )
                                .clickable { onSelectSlice(index) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(item.color)
                                )
                                Text(
                                    text = item.name,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = WealthColors.TextPrimary
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${(item.ratio * 100).toInt()}%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WealthColors.TextPrimary,
                                    style = tabularTextStyle
                                )
                                Text(
                                    text = if (isAmountVisible) {
                                        formatCurrency(item.amount)
                                    } else {
                                        "****"
                                    },
                                    fontSize = 11.sp,
                                    color = WealthColors.TextMuted,
                                    style = tabularTextStyle
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AllocationDonutCanvas(
    allocations: List<AssetAllocation>,
    selectedIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val baseStroke = 16.dp.toPx()
        val selectedStroke = 21.dp.toPx()
        val maxStroke = selectedStroke
        val diameter = size.minDimension - maxStroke
        val topLeft = Offset(maxStroke / 2f, maxStroke / 2f)
        val arcSize = Size(diameter, diameter)

        val gapDegrees = 3.5f
        val totalGap = gapDegrees * allocations.size
        val availableDegrees = 360f - totalGap
        var startAngle = -90f

        allocations.forEachIndexed { index, slice ->
            val sweep = slice.ratio * availableDegrees
            val isSelected = index == selectedIndex
            drawArc(
                color = slice.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(
                    width = if (isSelected) selectedStroke else baseStroke,
                    cap = StrokeCap.Butt
                )
            )
            startAngle += sweep + gapDegrees
        }
    }
}

@Composable
private fun HoldingsSectionHeader(
    sortField: SortField,
    sortDescending: Boolean,
    onSortFieldClick: (SortField) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "持仓产品 (${WealthMockData.products.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = WealthColors.TextPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SortField.entries.forEach { field ->
                    val isSelected = field == sortField
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onSortFieldClick(field) },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) WealthColors.BrandBlueSoft else WealthColors.CardSurface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) WealthColors.BrandBlue.copy(alpha = 0.4f) else WealthColors.CardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = field.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) WealthColors.BrandBlue else WealthColors.TextSecondary
                            )
                            if (isSelected) {
                                SortDirectionIcon(
                                    descending = sortDescending,
                                    tint = WealthColors.BrandBlue,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingProductCard(
    product: WealthProduct,
    isAmountVisible: Boolean,
    onClick: () -> Unit
) {
    val isDailyGain = product.dailyReturn >= 0
    val dailyColor = if (isDailyGain) WealthColors.GainRed else WealthColors.LossGreen
    val rateColor = if (product.returnRate >= 0) WealthColors.GainRed else WealthColors.LossGreen

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WealthColors.CardSurface),
        border = BorderStroke(1.dp, WealthColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = product.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WealthColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = product.riskLevel.bgColor,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = product.riskLevel.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = product.riskLevel.textColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = product.category,
                fontSize = 12.sp,
                color = WealthColors.TextMuted
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = WealthColors.Divider)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "持有金额",
                        fontSize = 11.sp,
                        color = WealthColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isAmountVisible) formatCurrency(product.holdingAmount) else "****",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WealthColors.TextPrimary,
                        style = tabularTextStyle
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "最新日收益",
                        fontSize = 11.sp,
                        color = WealthColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isAmountVisible) formatSignedCurrency(product.dailyReturn) else "****",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isAmountVisible) dailyColor else WealthColors.TextPrimary,
                        style = tabularTextStyle
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "持有收益率",
                        fontSize = 11.sp,
                        color = WealthColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Surface(
                        color = if (product.returnRate >= 0) WealthColors.GainRedSoft else WealthColors.LossGreenSoft,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = formatSignedPercent(product.returnRate),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = rateColor,
                            style = tabularTextStyle,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. 自定义矢量绘制图标（零外部图标库依赖）
// ==========================================
@Composable
private fun EyeVisibilityIcon(
    visible: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        val eyePath = Path().apply {
            moveTo(w * 0.1f, h * 0.5f)
            cubicTo(w * 0.3f, h * 0.18f, w * 0.7f, h * 0.18f, w * 0.9f, h * 0.5f)
            cubicTo(w * 0.7f, h * 0.82f, w * 0.3f, h * 0.82f, w * 0.1f, h * 0.5f)
            close()
        }
        drawPath(path = eyePath, color = tint, style = stroke)

        if (visible) {
            drawCircle(
                color = tint,
                radius = w * 0.14f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
        } else {
            drawLine(
                color = tint,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun QuickActionIcon(
    type: QuickActionType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.8.dp.toPx()

        when (type) {
            QuickActionType.DEPOSIT -> {
                // 向下箭头 + 底托
                drawLine(tint, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.65f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.48f), Offset(w * 0.5f, h * 0.66f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.68f, h * 0.48f), Offset(w * 0.5f, h * 0.66f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.22f, h * 0.82f), Offset(w * 0.78f, h * 0.82f), strokeWidth, StrokeCap.Round)
            }
            QuickActionType.WITHDRAW -> {
                // 向上箭头 + 底托
                drawLine(tint, Offset(w * 0.5f, h * 0.66f), Offset(w * 0.5f, h * 0.18f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.36f), Offset(w * 0.5f, h * 0.18f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.68f, h * 0.36f), Offset(w * 0.5f, h * 0.18f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.22f, h * 0.82f), Offset(w * 0.78f, h * 0.82f), strokeWidth, StrokeCap.Round)
            }
            QuickActionType.AUTO_INVEST -> {
                // 周期循环弧线
                drawArc(
                    color = tint,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = tint,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(w * 0.18f, h * 0.18f),
                    size = Size(w * 0.64f, h * 0.64f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            QuickActionType.BILL -> {
                // 账单矩形 + 横线
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.22f, h * 0.15f),
                    size = Size(w * 0.56f, h * 0.70f),
                    style = Stroke(width = strokeWidth, join = StrokeJoin.Round)
                )
                drawLine(tint, Offset(w * 0.34f, h * 0.38f), Offset(w * 0.66f, h * 0.38f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.54f), Offset(w * 0.66f, h * 0.54f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.70f), Offset(w * 0.54f, h * 0.70f), strokeWidth, StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun SortDirectionIcon(
    descending: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.5.dp.toPx()
        drawLine(tint, Offset(w * 0.5f, h * 0.15f), Offset(w * 0.5f, h * 0.85f), stroke, StrokeCap.Round)
        if (descending) {
            drawLine(tint, Offset(w * 0.22f, h * 0.58f), Offset(w * 0.5f, h * 0.85f), stroke, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.78f, h * 0.58f), Offset(w * 0.5f, h * 0.85f), stroke, StrokeCap.Round)
        } else {
            drawLine(tint, Offset(w * 0.22f, h * 0.42f), Offset(w * 0.5f, h * 0.15f), stroke, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.78f, h * 0.42f), Offset(w * 0.5f, h * 0.15f), stroke, StrokeCap.Round)
        }
    }
}

// ==========================================
// 8. Preview
// ==========================================
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WealthDashboardPreview() {
    MaterialTheme {
        WealthDashboardScreen()
    }
}
```