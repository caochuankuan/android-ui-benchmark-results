### 设计思路

1. **视觉与色彩体系**：采用“私人银行级”克制视觉语言，以冷调浅灰白（`#F4F6FA`）为底衬托纯净卡片，核心资产卡采用深海午夜蓝渐变搭配香槟金微光点缀，建立高信任感与视觉重心；收益标识严格遵循国内金融“红涨绿跌”语义（`#E13B3B` / `#129A63`）并辅以正负号与数字等宽字体（`tnum`），保证金额动态切换时排版零抖动。
2. **信息层级与留白规范**：整体以 `16.dp` 外边距与 `16.dp` 模块间距划分“资产总览—快捷操作—可视化分析—持仓明细”四层信息流，卡片采用 `20.dp` 大圆角与 `1.dp` 极细冷灰描边，兼顾呼吸感与精致度。
3. **可视化与交互细节**：使用原生 `Canvas` 绘制带平滑贝塞尔曲线、渐变填充及可点击定位十字准星的收益折线图，以及支持图例/扇区双向联动高亮的资产分布环形图；同时通过 `remember` 与 `mutableStateOf` 驱动脱敏切换、周期切换、资产详情展开收起、持仓多维度升降序排列及操作反馈提示，实现丝滑过渡动画。

---

```kotlin
package com.wealth.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// ==========================================
// 1. 配色与设计规范常量
// ==========================================
object WealthColors {
    val Background = Color(0xFFF4F6FA)
    val CardSurface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE7ECF4)
    val SubtleSurface = Color(0xFFF7F9FC)

    // 英雄卡片深邃午夜蓝渐变 & 香槟金点缀
    val HeroGradientStart = Color(0xFF0E1B33)
    val HeroGradientMid = Color(0xFF172C52)
    val HeroGradientEnd = Color(0xFF1E3A6B)
    val ChampagneGold = Color(0xFFE3C16F)
    val ChampagneGoldSoft = Color(0x29E3C16F)

    // 文本层级
    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF5B6475)
    val TextMuted = Color(0xFF8C95A6)
    val TextOnHeroPrimary = Color(0xFFFFFFFF)
    val TextOnHeroSecondary = Color(0xB8DCE6F7)

    // 金融语义色彩（红涨绿跌）
    val GainRed = Color(0xFFE13B3B)
    val GainRedSoft = Color(0xFFFFF0F0)
    val GainOnHero = Color(0xFFFF8585)

    val LossGreen = Color(0xFF129A63)
    val LossGreenSoft = Color(0xFFECF9F3)
    val LossOnHero = Color(0xFF5BE0A5)

    // 品牌交互色 & 图表色系
    val AccentBlue = Color(0xFF2563EB)
    val AccentBlueSoft = Color(0xFFEEF4FF)
    val CashTeal = Color(0xFF0EA5E9)
    val FixedBlue = Color(0xFF2563EB)
    val EquityAmber = Color(0xFFF59E0B)

    // 风险等级标签配色
    val RiskLowBg = Color(0xFFECF9F3)
    val RiskLowText = Color(0xFF129A63)
    val RiskMidBg = Color(0xFFEEF4FF)
    val RiskMidText = Color(0xFF2563EB)
    val RiskHighBg = Color(0xFFFFF4E5)
    val RiskHighText = Color(0xFFD97706)
}

// ==========================================
// 2. 数据模型与 Mock 数据
// ==========================================
enum class ProfitPeriod(val label: String) {
    SEVEN_DAYS("近7日"),
    ONE_MONTH("近1月")
}

enum class QuickActionType(val label: String, val message: String) {
    DEPOSIT("转入", "已打开「转入」快捷通道，支持 0 费率极速申购"),
    WITHDRAW("转出", "已打开「转出」页面，快赎额度实时可用"),
    AUTO_INVEST("定投计划", "当前有 2 笔智能定投运行中，点击可调整周期"),
    PROFIT_BILL("收益账单", "本月累计收益已跑赢 86% 同风险偏好投资者")
}

enum class HoldingSortField(val label: String) {
    AMOUNT("金额"),
    DAILY_PROFIT("日收益"),
    DAILY_RATE("收益率")
}

enum class AssetCategory(
    val title: String,
    val color: Color,
    val description: String
) {
    CASH("现金", WealthColors.CashTeal, "活期及货币增强"),
    FIXED_INCOME("固收", WealthColors.FixedBlue, "纯债及固收+产品"),
    EQUITY("权益", WealthColors.EquityAmber, "指数及偏股增强")
}

data class ProfitPoint(
    val dateLabel: String,
    val value: Double
)

data class AssetAllocationItem(
    val category: AssetCategory,
    val amount: Double,
    val percentage: Float
)

data class HoldingProduct(
    val id: String,
    val name: String,
    val code: String,
    val category: AssetCategory,
    val riskTag: String,
    val riskLevel: Int,
    val holdingAmount: Double,
    val dailyProfit: Double,
    val dailyReturnRate: Double,
    val totalProfit: Double,
    val holdingShares: String,
    val updateDate: String
)

data class AssetOverview(
    val totalAssets: Double,
    val yesterdayProfit: Double,
    val totalProfit: Double,
    val cumulativeReturnRate: Double,
    val cashInTransit: Double,
    val monthlyDividend: Double
)

object WealthMockData {
    val overview = AssetOverview(
        totalAssets = 1_284_560.85,
        yesterdayProfit = 1_842.36,
        totalProfit = 164_560.85,
        cumulativeReturnRate = 14.68,
        cashInTransit = 12_000.00,
        monthlyDividend = 2_380.40
    )

    val sevenDayProfits = listOf(
        ProfitPoint("11-25", 412.80),
        ProfitPoint("11-26", 685.40),
        ProfitPoint("11-27", 320.15),
        ProfitPoint("11-28", 1_120.60),
        ProfitPoint("11-29", -245.30),
        ProfitPoint("11-30", 784.49),
        ProfitPoint("12-01", 1_842.36)
    )

    val oneMonthProfits = listOf(
        ProfitPoint("11-02", 520.00),
        ProfitPoint("11-05", 980.40),
        ProfitPoint("11-08", 1_450.20),
        ProfitPoint("11-11", 890.10),
        ProfitPoint("11-14", -380.50),
        ProfitPoint("11-17", 1_620.80),
        ProfitPoint("11-20", 2_190.40),
        ProfitPoint("11-23", 1_740.25),
        ProfitPoint("11-26", 2_685.40),
        ProfitPoint("11-29", 2_105.10),
        ProfitPoint("12-01", 3_842.36)
    )

    val allocations = listOf(
        AssetAllocationItem(AssetCategory.CASH, 256_912.17, 20.0f),
        AssetAllocationItem(AssetCategory.FIXED_INCOME, 642_280.43, 50.0f),
        AssetAllocationItem(AssetCategory.EQUITY, 385_368.25, 30.0f)
    )

    val holdings = listOf(
        HoldingProduct(
            id = "p1",
            name = "招银朝朝盈 · 现金添利",
            code = "003482",
            category = AssetCategory.CASH,
            riskTag = "R1 低风险",
            riskLevel = 1,
            holdingAmount = 256_912.17,
            dailyProfit = 17.64,
            dailyReturnRate = 0.01,
            totalProfit = 5_842.17,
            holdingShares = "256,912.17 份",
            updateDate = "12-01"
        ),
        HoldingProduct(
            id = "p2",
            name = "稳盈月月享 · 纯债优选",
            code = "010924",
            category = AssetCategory.FIXED_INCOME,
            riskTag = "R2 中低风险",
            riskLevel = 2,
            holdingAmount = 460_000.00,
            dailyProfit = 276.00,
            dailyReturnRate = 0.06,
            totalProfit = 28_450.00,
            holdingShares = "412,186.38 份",
            updateDate = "12-01"
        ),
        HoldingProduct(
            id = "p3",
            name = "安泰平衡配置 · 固收+",
            code = "008715",
            category = AssetCategory.FIXED_INCOME,
            riskTag = "R3 中风险",
            riskLevel = 3,
            holdingAmount = 182_280.43,
            dailyProfit = -236.96,
            dailyReturnRate = -0.13,
            totalProfit = 14_310.43,
            holdingShares = "154,213.56 份",
            updateDate = "12-01"
        ),
        HoldingProduct(
            id = "p4",
            name = "沪深300指数增强 A",
            code = "005812",
            category = AssetCategory.EQUITY,
            riskTag = "R4 中高风险",
            riskLevel = 4,
            holdingAmount = 385_368.25,
            dailyProfit = 1_785.68,
            dailyReturnRate = 0.47,
            totalProfit = 115_958.25,
            holdingShares = "228,434.05 份",
            updateDate = "12-01"
        )
    )
}

// ==========================================
// 3. 格式化工具函数
// ==========================================
private fun formatCurrency(amount: Double, masked: Boolean = false): String {
    if (masked) return "¥ ****.**"
    val sign = if (amount < 0) "-" else ""
    return "${sign}¥ ${String.format(Locale.US, "%,.2f", abs(amount))}"
}

private fun formatSignedCurrency(amount: Double, masked: Boolean = false): String {
    if (masked) return "****"
    val sign = if (amount >= 0) "+" else "-"
    return "${sign}¥ ${String.format(Locale.US, "%,.2f", abs(amount))}"
}

private fun formatSignedPercent(rate: Double): String {
    val sign = if (rate >= 0) "+" else "-"
    return "$sign${String.format(Locale.US, "%.2f", abs(rate))}%"
}

private fun tabularStyle(
    fontSize: Int,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = WealthColors.TextPrimary
): TextStyle = TextStyle(
    fontSize = fontSize.sp,
    fontWeight = fontWeight,
    color = color,
    fontFeatureSettings = "tnum"
)

// ==========================================
// 4. 主页面 Composable
// ==========================================
@Composable
fun WealthDashboardScreen() {
    var isBalanceVisible by remember { mutableStateOf(true) }
    var isAssetDetailExpanded by remember { mutableStateOf(false) }
    var selectedPeriod by remember { mutableStateOf(ProfitPeriod.SEVEN_DAYS) }
    var selectedChartIndex by remember(selectedPeriod) {
        mutableIntStateOf(
            if (selectedPeriod == ProfitPeriod.SEVEN_DAYS) {
                WealthMockData.sevenDayProfits.lastIndex
            } else {
                WealthMockData.oneMonthProfits.lastIndex
            }
        )
    }
    var selectedAllocation by remember { mutableStateOf<AssetCategory?>(null) }
    var sortField by remember { mutableStateOf(HoldingSortField.AMOUNT) }
    var sortDescending by remember { mutableStateOf(true) }
    var expandedProductId by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val sortedHoldings = remember(sortField, sortDescending) {
        val comparator = when (sortField) {
            HoldingSortField.AMOUNT -> compareBy<HoldingProduct> { it.holdingAmount }
            HoldingSortField.DAILY_PROFIT -> compareBy<HoldingProduct> { it.dailyProfit }
            HoldingSortField.DAILY_RATE -> compareBy<HoldingProduct> { it.dailyReturnRate }
        }
        val list = WealthMockData.holdings.sortedWith(comparator)
        if (sortDescending) list.reversed() else list
    }

    Scaffold(
        containerColor = WealthColors.Background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = WealthColors.HeroGradientStart,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 顶部问候栏
            item {
                DashboardTopBar()
            }

            // 1. 总资产核心卡片
            item {
                TotalAssetHeroCard(
                    overview = WealthMockData.overview,
                    isBalanceVisible = isBalanceVisible,
                    isDetailExpanded = isAssetDetailExpanded,
                    onToggleVisibility = { isBalanceVisible = !isBalanceVisible },
                    onToggleDetail = { isAssetDetailExpanded = !isAssetDetailExpanded }
                )
            }

            // 3. 快捷功能入口栏
            item {
                QuickActionsBar(
                    onActionClick = { action ->
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(action.message)
                        }
                    }
                )
            }

            // 2A. 收益走势折线图卡片
            item {
                val points = if (selectedPeriod == ProfitPeriod.SEVEN_DAYS) {
                    WealthMockData.sevenDayProfits
                } else {
                    WealthMockData.oneMonthProfits
                }
                ProfitTrendChartCard(
                    points = points,
                    selectedPeriod = selectedPeriod,
                    selectedIndex = selectedChartIndex.coerceIn(0, points.lastIndex),
                    isBalanceVisible = isBalanceVisible,
                    onPeriodChange = { selectedPeriod = it },
                    onPointSelect = { selectedChartIndex = it }
                )
            }

            // 2B. 资产分布环形比例图卡片
            item {
                AssetAllocationCard(
                    allocations = WealthMockData.allocations,
                    selectedCategory = selectedAllocation,
                    isBalanceVisible = isBalanceVisible,
                    onCategorySelect = { category ->
                        selectedAllocation = if (selectedAllocation == category) null else category
                    }
                )
            }

            // 4. 持仓产品列表标题与排序栏
            item {
                HoldingsHeaderBar(
                    count = sortedHoldings.size,
                    activeField = sortField,
                    descending = sortDescending,
                    onSortClick = { field ->
                        if (sortField == field) {
                            sortDescending = !sortDescending
                        } else {
                            sortField = field
                            sortDescending = true
                        }
                    }
                )
            }

            // 持仓产品列表项
            items(
                items = sortedHoldings,
                key = { it.id }
            ) { product ->
                HoldingProductCard(
                    product = product,
                    isBalanceVisible = isBalanceVisible,
                    isExpanded = expandedProductId == product.id,
                    onClick = {
                        expandedProductId =
                            if (expandedProductId == product.id) null else product.id
                    }
                )
            }
        }
    }
}

// ==========================================
// 5. 子组件拆分
// ==========================================
@Composable
private fun DashboardTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "个人财富驾驶舱",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = WealthColors.TextPrimary,
                letterSpacing = (-0.3).sp
            )
            Text(
                text = "数据更新至 2026-12-01 净值",
                fontSize = 12.sp,
                color = WealthColors.TextMuted
            )
        }

        Surface(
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
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(WealthColors.ChampagneGold)
                )
                Text(
                    text = "私享配置",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WealthColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun TotalAssetHeroCard(
    overview: AssetOverview,
    isBalanceVisible: Boolean,
    isDetailExpanded: Boolean,
    onToggleVisibility: () -> Unit,
    onToggleDetail: () -> Unit
) {
    val yesterdayPositive = overview.yesterdayProfit >= 0
    val cumulativePositive = overview.cumulativeReturnRate >= 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        WealthColors.HeroGradientStart,
                        WealthColors.HeroGradientMid,
                        WealthColors.HeroGradientEnd
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        // 右上角装饰性柔光圆环
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WealthColors.ChampagneGold.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.12f),
                    radius = size.width * 0.45f
                ),
                center = Offset(size.width * 0.92f, size.height * 0.12f),
                radius = size.width * 0.45f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 卡片顶部：标题 + 脱敏眼睛按钮 + 明细展开按钮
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
                        fontSize = 14.sp,
                        color = WealthColors.TextOnHeroSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable(onClick = onToggleVisibility),
                        contentAlignment = Alignment.Center
                    ) {
                        EyeToggleIcon(
                            isVisible = isBalanceVisible,
                            tint = WealthColors.TextOnHeroSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    color = WealthColors.ChampagneGoldSoft,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.clickable(onClick = onToggleDetail)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isDetailExpanded) "收起明细" else "资产明细",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = WealthColors.ChampagneGold
                        )
                        ChevronIcon(
                            expanded = isDetailExpanded,
                            tint = WealthColors.ChampagneGold,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 总资产主数值（支持过渡动画）
            AnimatedContent(
                targetState = isBalanceVisible,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                },
                label = "TotalAssetsMaskAnim"
            ) { visible ->
                Text(
                    text = formatCurrency(overview.totalAssets, masked = !visible),
                    style = tabularStyle(
                        fontSize = 34,
                        fontWeight = FontWeight.Bold,
                        color = WealthColors.TextOnHeroPrimary
                    ),
                    letterSpacing = (-0.5).sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 昨日收益 & 累计收益率双栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "昨日收益",
                        fontSize = 12.sp,
                        color = WealthColors.TextOnHeroSecondary
                    )
                    AnimatedContent(
                        targetState = isBalanceVisible,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "YesterdayProfitAnim"
                    ) { visible ->
                        Text(
                            text = formatSignedCurrency(
                                overview.yesterdayProfit,
                                masked = !visible
                            ),
                            style = tabularStyle(
                                fontSize = 17,
                                fontWeight = FontWeight.Bold,
                                color = if (yesterdayPositive) {
                                    WealthColors.GainOnHero
                                } else {
                                    WealthColors.LossOnHero
                                }
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.14f))
                )

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "累计收益率",
                        fontSize = 12.sp,
                        color = WealthColors.TextOnHeroSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = (if (cumulativePositive) {
                                WealthColors.GainOnHero
                            } else {
                                WealthColors.LossOnHero
                            }).copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = formatSignedPercent(overview.cumulativeReturnRate),
                                style = tabularStyle(
                                    fontSize = 14,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cumulativePositive) {
                                        WealthColors.GainOnHero
                                    } else {
                                        WealthColors.LossOnHero
                                    }
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // 可展开收起的附加资产明细
            AnimatedVisibility(
                visible = isDetailExpanded,
                enter = expandVertically(tween(260)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(220)) + fadeOut(tween(180))
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        HeroSubMetric(
                            label = "累计总收益",
                            value = formatSignedCurrency(
                                overview.totalProfit,
                                masked = !isBalanceVisible
                            )
                        )
                        HeroSubMetric(
                            label = "在途资金",
                            value = formatCurrency(
                                overview.cashInTransit,
                                masked = !isBalanceVisible
                            )
                        )
                        HeroSubMetric(
                            label = "本月分红",
                            value = formatSignedCurrency(
                                overview.monthlyDividend,
                                masked = !isBalanceVisible
                            ),
                            alignment = Alignment.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSubMetric(
    label: String,
    value: String,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = WealthColors.TextOnHeroSecondary
        )
        Text(
            text = value,
            style = tabularStyle(
                fontSize = 13,
                fontWeight = FontWeight.SemiBold,
                color = WealthColors.TextOnHeroPrimary
            )
        )
    }
}

@Composable
private fun QuickActionsBar(
    onActionClick: (QuickActionType) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = WealthColors.CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WealthColors.CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickActionType.entries.forEach { action ->
                QuickActionItem(
                    action = action,
                    onClick = { onActionClick(action) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    action: QuickActionType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bgColor, iconColor) = when (action) {
        QuickActionType.DEPOSIT -> WealthColors.AccentBlueSoft to WealthColors.AccentBlue
        QuickActionType.WITHDRAW -> Color(0xFFECF9F3) to WealthColors.LossGreen
        QuickActionType.AUTO_INVEST -> Color(0xFFFFF4E5) to WealthColors.EquityAmber
        QuickActionType.PROFIT_BILL -> Color(0xFFF3EEFF) to Color(0xFF7C3AED)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            QuickActionCanvasIcon(
                action = action,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = action.label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = WealthColors.TextPrimary
        )
    }
}

@Composable
private fun ProfitTrendChartCard(
    points: List<ProfitPoint>,
    selectedPeriod: ProfitPeriod,
    selectedIndex: Int,
    isBalanceVisible: Boolean,
    onPeriodChange: (ProfitPeriod) -> Unit,
    onPointSelect: (Int) -> Unit
) {
    val activePoint = points[selectedIndex]
    val periodTotal = remember(points) { points.sumOf { it.value } }
    val minValue = remember(points) { points.minOf { it.value } }
    val maxValue = remember(points) { points.maxOf { it.value } }

    // 切换周期时触发线条平滑绘制动画
    val drawProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "ChartDrawProgress"
    )
    // 切换选中点时平滑移动指示器索引
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ChartSelectedPointAnim"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = WealthColors.CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WealthColors.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // 顶部标题与周期 Tab
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "收益走势",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = WealthColors.TextPrimary
                    )
                    Text(
                        text = "${selectedPeriod.label}累计 ${
                            formatSignedCurrency(periodTotal, masked = !isBalanceVisible)
                        }",
                        style = tabularStyle(
                            fontSize = 12,
                            fontWeight = FontWeight.Medium,
                            color = if (periodTotal >= 0) {
                                WealthColors.GainRed
                            } else {
                                WealthColors.LossGreen
                            }
                        )
                    )
                }

                // 分段式 Tab 切换
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(WealthColors.SubtleSurface)
                        .border(1.dp, WealthColors.CardBorder, RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    ProfitPeriod.entries.forEach { period ->
                        val isSelected = period == selectedPeriod
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) Color.White else Color.Transparent,
                            animationSpec = tween(200),
                            label = "PeriodPillBg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                WealthColors.AccentBlue
                            } else {
                                WealthColors.TextSecondary
                            },
                            animationSpec = tween(200),
                            label = "PeriodPillText"
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(pillBg)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onPeriodChange(period) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = period.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 交互式选中日期与数值提示条
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WealthColors.SubtleSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(WealthColors.AccentBlue)
                    )
                    Text(
                        text = "${activePoint.dateLabel} 当日收益",
                        fontSize = 12.sp,
                        color = WealthColors.TextSecondary
                    )
                }

                Text(
                    text = formatSignedCurrency(activePoint.value, masked = !isBalanceVisible),
                    style = tabularStyle(
                        fontSize = 14,
                        fontWeight = FontWeight.Bold,
                        color = if (activePoint.value >= 0) {
                            WealthColors.GainRed
                        } else {
                            WealthColors.LossGreen
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 折线图画布与左侧极值刻度
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .height(144.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isBalanceVisible) {
                            String.format(Locale.US, "%.0f", maxValue)
                        } else {
                            "***"
                        },
                        style = tabularStyle(10, color = WealthColors.TextMuted)
                    )
                    Text(
                        text = if (isBalanceVisible) {
                            String.format(Locale.US, "%.0f", (maxValue + minValue) / 2.0)
                        } else {
                            "***"
                        },
                        style = tabularStyle(10, color = WealthColors.TextMuted)
                    )
                    Text(
                        text = if (isBalanceVisible) {
                            String.format(Locale.US, "%.0f", minValue)
                        } else {
                            "***"
                        },
                        style = tabularStyle(10, color = WealthColors.TextMuted)
                    )
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(150.dp)
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                if (points.size > 1) {
                                    val paddingX = 12f
                                    val usableWidth = (size.width - paddingX * 2).coerceAtLeast(1f)
                                    val ratio = ((offset.x - paddingX) / usableWidth).coerceIn(0f, 1f)
                                    val index = (ratio * (points.size - 1)).roundToInt()
                                    onPointSelect(index.coerceIn(0, points.lastIndex))
                                }
                            }
                        }
                ) {
                    if (points.size < 2) return@Canvas

                    val padH = 12.dp.toPx()
                    val padV = 12.dp.toPx()
                    val chartW = size.width - padH * 2
                    val chartH = size.height - padV * 2
                    val range = (maxValue - minValue).takeIf { it > 0.0 } ?: 1.0

                    // 水平虚线网格
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    listOf(0f, 0.5f, 1f).forEach { fraction ->
                        val y = padV + chartH * fraction
                        drawLine(
                            color = WealthColors.CardBorder,
                            start = Offset(padH, y),
                            end = Offset(size.width - padH, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    // 计算节点坐标
                    val coords = points.mapIndexed { index, point ->
                        val x = padH + chartW * (index.toFloat() / (points.size - 1))
                        val normalized = ((point.value - minValue) / range).toFloat()
                        val y = padV + chartH * (1f - normalized)
                        Offset(x, y)
                    }

                    // 构造三次贝塞尔平滑路径
                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 0 until coords.lastIndex) {
                            val p0 = coords[i]
                            val p1 = coords[i + 1]
                            val controlX = (p0.x + p1.x) / 2f
                            cubicTo(
                                controlX, p0.y,
                                controlX, p1.y,
                                p1.x, p1.y
                            )
                        }
                    }

                    // 构造渐变填充区域路径
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, padV + chartH)
                        lineTo(coords.first().x, padV + chartH)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                WealthColors.AccentBlue.copy(alpha = 0.24f * drawProgress),
                                WealthColors.AccentBlue.copy(alpha = 0.02f)
                            ),
                            startY = padV,
                            endY = padV + chartH
                        )
                    )

                    drawPath(
                        path = linePath,
                        color = WealthColors.AccentBlue,
                        style = Stroke(
                            width = 2.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // 绘制高亮选中垂直标尺与圆点
                    val clampedIdx = animatedIndex.coerceIn(0f, (coords.size - 1).toFloat())
                    val lowIdx = clampedIdx.toInt()
                    val highIdx = (lowIdx + 1).coerceAtMost(coords.lastIndex)
                    val t = clampedIdx - lowIdx
                    val indicatorCenter = Offset(
                        x = coords[lowIdx].x + (coords[highIdx].x - coords[lowIdx].x) * t,
                        y = coords[lowIdx].y + (coords[highIdx].y - coords[lowIdx].y) * t
                    )

                    drawLine(
                        color = WealthColors.AccentBlue.copy(alpha = 0.35f),
                        start = Offset(indicatorCenter.x, padV),
                        end = Offset(indicatorCenter.x, padV + chartH),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = dashEffect
                    )

                    drawCircle(
                        color = WealthColors.AccentBlue.copy(alpha = 0.20f),
                        radius = 10.dp.toPx(),
                        center = indicatorCenter
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 5.5.dp.toPx(),
                        center = indicatorCenter
                    )
                    drawCircle(
                        color = WealthColors.AccentBlue,
                        radius = 3.5.dp.toPx(),
                        center = indicatorCenter
                    )
                }
            }

            // 底部 X 轴起止日期
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 34.dp, end = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = points.first().dateLabel,
                    fontSize = 11.sp,
                    color = WealthColors.TextMuted
                )
                Text(
                    text = points[points.size / 2].dateLabel,
                    fontSize = 11.sp,
                    color = WealthColors.TextMuted
                )
                Text(
                    text = points.last().dateLabel,
                    fontSize = 11.sp,
                    color = WealthColors.TextMuted
                )
            }
        }
    }
}

@Composable
private fun AssetAllocationCard(
    allocations: List<AssetAllocationItem>,
    selectedCategory: AssetCategory?,
    isBalanceVisible: Boolean,
    onCategorySelect: (AssetCategory) -> Unit
) {
    val activeItem = allocations.find { it.category == selectedCategory }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = WealthColors.CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WealthColors.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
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
                    text = if (activeItem != null) "点击图例取消聚焦" else "点击扇区查看占比",
                    fontSize = 11.sp,
                    color = WealthColors.TextMuted
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 环形比例图
                Box(
                    modifier = Modifier.size(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DonutChartCanvas(
                        allocations = allocations,
                        selectedCategory = selectedCategory,
                        onCategoryClick = onCategorySelect,
                        modifier = Modifier.fillMaxSize()
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = activeItem?.category?.title ?: "配置均衡",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = WealthColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (activeItem != null) {
                                "${String.format(Locale.US, "%.1f", activeItem.percentage)}%"
                            } else {
                                "3 类资产"
                            },
                            style = tabularStyle(
                                fontSize = 16,
                                fontWeight = FontWeight.Bold,
                                color = activeItem?.category?.color ?: WealthColors.TextPrimary
                            )
                        )
                    }
                }

                // 右侧图例列表
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    allocations.forEach { item ->
                        val isSelected = item.category == selectedCategory
                        val rowBg by animateColorAsState(
                            targetValue = if (isSelected) {
                                item.category.color.copy(alpha = 0.08f)
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(200),
                            label = "AllocationRowBg"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(rowBg)
                                .clickable { onCategorySelect(item.category) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(item.category.color)
                                )
                                Column {
                                    Text(
                                        text = item.category.title,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.SemiBold
                                        },
                                        color = WealthColors.TextPrimary
                                    )
                                    Text(
                                        text = formatCurrency(item.amount, masked = !isBalanceVisible),
                                        style = tabularStyle(11, color = WealthColors.TextMuted)
                                    )
                                }
                            }

                            Text(
                                text = "${String.format(Locale.US, "%.1f", item.percentage)}%",
                                style = tabularStyle(
                                    fontSize = 13,
                                    fontWeight = FontWeight.Bold,
                                    color = WealthColors.TextPrimary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutChartCanvas(
    allocations: List<AssetAllocationItem>,
    selectedCategory: AssetCategory?,
    onCategoryClick: (AssetCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    // 针对每个分类制作平滑宽度动画
    val strokeWidths = allocations.map { item ->
        val target = if (item.category == selectedCategory) 23f else 17f
        animateFloatAsState(
            targetValue = target,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "DonutStroke_${item.category.name}"
        ).value
    }

    val gapAngle = 4f
    val totalGap = gapAngle * allocations.size
    val usableAngle = 360f - totalGap

    Canvas(
        modifier = modifier.pointerInput(allocations) {
            detectTapGestures { offset ->
                val center = Offset(size.width / 2f, size.height / 2f)
                val dx = offset.x - center.x
                val dy = offset.y - center.y
                val dist = sqrt(dx * dx + dy * dy)
                val outerR = size.width / 2f
                val innerR = outerR * 0.45f
                if (dist in innerR..outerR) {
                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                    // 对齐起始角 -90 度（12 点钟方向）
                    angle = (angle + 90f + 360f) % 360f
                    var currentStart = 0f
                    allocations.forEach { item ->
                        val sweep = (item.percentage / 100f) * usableAngle + gapAngle
                        if (angle >= currentStart && angle < currentStart + sweep) {
                            onCategoryClick(item.category)
                            return@detectTapGestures
                        }
                        currentStart += sweep
                    }
                }
            }
        }
    ) {
        var startAngle = -90f
        val basePadding = 14.dp.toPx()
        val arcSize = Size(size.width - basePadding * 2, size.height - basePadding * 2)
        val topLeft = Offset(basePadding, basePadding)

        allocations.forEachIndexed { index, item ->
            val sweepAngle = (item.percentage / 100f) * usableAngle
            val isDimmed = selectedCategory != null && selectedCategory != item.category
            val drawColor = if (isDimmed) {
                item.category.color.copy(alpha = 0.28f)
            } else {
                item.category.color
            }

            drawArc(
                color = drawColor,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(
                    width = strokeWidths[index].dp.toPx(),
                    cap = StrokeCap.Butt
                )
            )
            startAngle += sweepAngle + gapAngle
        }
    }
}

@Composable
private fun HoldingsHeaderBar(
    count: Int,
    activeField: HoldingSortField,
    descending: Boolean,
    onSortClick: (HoldingSortField) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "持仓产品",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = WealthColors.TextPrimary
            )
            Surface(
                color = WealthColors.AccentBlueSoft,
                shape = CircleShape
            ) {
                Text(
                    text = "$count",
                    style = tabularStyle(
                        fontSize = 12,
                        fontWeight = FontWeight.Bold,
                        color = WealthColors.AccentBlue
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            HoldingSortField.entries.forEach { field ->
                val isActive = activeField == field
                val bgColor by animateColorAsState(
                    targetValue = if (isActive) WealthColors.AccentBlueSoft else WealthColors.CardSurface,
                    animationSpec = tween(180),
                    label = "SortChipBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isActive) {
                        WealthColors.AccentBlue.copy(alpha = 0.35f)
                    } else {
                        WealthColors.CardBorder
                    },
                    animationSpec = tween(180),
                    label = "SortChipBorder"
                )

                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSortClick(field) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = field.label,
                            fontSize = 11.sp,
                            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isActive) {
                                WealthColors.AccentBlue
                            } else {
                                WealthColors.TextSecondary
                            }
                        )
                        if (isActive) {
                            SortDirectionIcon(
                                descending = descending,
                                tint = WealthColors.AccentBlue,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingProductCard(
    product: HoldingProduct,
    isBalanceVisible: Boolean,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val isPositive = product.dailyProfit >= 0
    val semanticColor = if (isPositive) WealthColors.GainRed else WealthColors.LossGreen
    val semanticBg = if (isPositive) WealthColors.GainRedSoft else WealthColors.LossGreenSoft

    val (riskBg, riskText) = when (product.riskLevel) {
        1 -> WealthColors.RiskLowBg to WealthColors.RiskLowText
        2, 3 -> WealthColors.RiskMidBg to WealthColors.RiskMidText
        else -> WealthColors.RiskHighBg to WealthColors.RiskHighText
    }

    val borderColor by animateColorAsState(
        targetValue = if (isExpanded) {
            WealthColors.AccentBlue.copy(alpha = 0.45f)
        } else {
            WealthColors.CardBorder
        },
        animationSpec = tween(200),
        label = "ProductCardBorder"
    )
    val cardElevation by animateDpAsState(
        targetValue = if (isExpanded) 4.dp else 0.dp,
        animationSpec = tween(200),
        label = "ProductCardElevation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = WealthColors.CardSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = cardElevation
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 第一行：产品名称 + 风险标签 + 类型色点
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
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = 16.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(product.category.color)
                    )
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
                    color = riskBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = product.riskTag,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = riskText,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 第二行：持有金额 vs 最新日收益 & 收益率
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "持有金额 (元)",
                        fontSize = 11.sp,
                        color = WealthColors.TextMuted
                    )
                    Text(
                        text = formatCurrency(product.holdingAmount, masked = !isBalanceVisible),
                        style = tabularStyle(
                            fontSize = 18,
                            fontWeight = FontWeight.Bold,
                            color = WealthColors.TextPrimary
                        )
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "最新日收益 (${product.updateDate})",
                        fontSize = 11.sp,
                        color = WealthColors.TextMuted
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatSignedCurrency(
                                product.dailyProfit,
                                masked = !isBalanceVisible
                            ),
                            style = tabularStyle(
                                fontSize = 15,
                                fontWeight = FontWeight.Bold,
                                color = semanticColor
                            )
                        )
                        Surface(
                            color = semanticBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = formatSignedPercent(product.dailyReturnRate),
                                style = tabularStyle(
                                    fontSize = 12,
                                    fontWeight = FontWeight.SemiBold,
                                    color = semanticColor
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // 展开详情区（代码、持有份额、累计盈亏）
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(160))
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    HorizontalDivider(color = WealthColors.CardBorder)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProductDetailMetric(label = "产品代码", value = product.code)
                        ProductDetailMetric(
                            label = "持有份额",
                            value = if (isBalanceVisible) product.holdingShares else "**** 份"
                        )
                        ProductDetailMetric(
                            label = "累计盈亏",
                            value = formatSignedCurrency(
                                product.totalProfit,
                                masked = !isBalanceVisible
                            ),
                            valueColor = if (product.totalProfit >= 0) {
                                WealthColors.GainRed
                            } else {
                                WealthColors.LossGreen
                            },
                            alignment = Alignment.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetailMetric(
    label: String,
    value: String,
    valueColor: Color = WealthColors.TextPrimary,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(text = label, fontSize = 11.sp, color = WealthColors.TextMuted)
        Text(
            text = value,
            style = tabularStyle(
                fontSize = 12,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
        )
    }
}

// ==========================================
// 6. 自定义 Canvas 矢量图标（免额外图标库依赖）
// ==========================================
@Composable
private fun EyeToggleIcon(
    isVisible: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        val eyePath = Path().apply {
            moveTo(w * 0.08f, h * 0.50f)
            cubicTo(w * 0.28f, h * 0.16f, w * 0.72f, h * 0.16f, w * 0.92f, h * 0.50f)
            cubicTo(w * 0.72f, h * 0.84f, w * 0.28f, h * 0.84f, w * 0.08f, h * 0.50f)
            close()
        }
        drawPath(path = eyePath, color = tint, style = stroke)
        drawCircle(color = tint, radius = w * 0.13f, center = Offset(w * 0.5f, h * 0.5f))

        if (!isVisible) {
            drawLine(
                color = tint,
                start = Offset(w * 0.16f, h * 0.84f),
                end = Offset(w * 0.84f, h * 0.16f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ChevronIcon(
    expanded: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val yStart = if (expanded) h * 0.68f else h * 0.32f
        val yPeak = if (expanded) h * 0.32f else h * 0.68f
        val path = Path().apply {
            moveTo(w * 0.15f, yStart)
            lineTo(w * 0.50f, yPeak)
            lineTo(w * 0.85f, yStart)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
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
        val strokeWidth = 1.5.dp.toPx()
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.15f),
            end = Offset(w * 0.5f, h * 0.85f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        val arrowPath = Path().apply {
            if (descending) {
                moveTo(w * 0.22f, h * 0.56f)
                lineTo(w * 0.50f, h * 0.86f)
                lineTo(w * 0.78f, h * 0.56f)
            } else {
                moveTo(w * 0.22f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.14f)
                lineTo(w * 0.78f, h * 0.44f)
            }
        }
        drawPath(
            path = arrowPath,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun QuickActionCanvasIcon(
    action: QuickActionType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (action) {
            QuickActionType.DEPOSIT -> {
                // 向下转入箭头 + 托盘
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.14f),
                    end = Offset(w * 0.50f, h * 0.64f),
                    strokeWidth = 1.9.dp.toPx(),
                    cap = StrokeCap.Round
                )
                val arrow = Path().apply {
                    moveTo(w * 0.30f, h * 0.45f)
                    lineTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.70f, h * 0.45f)
                }
                drawPath(arrow, color = tint, style = stroke)
                val tray = Path().apply {
                    moveTo(w * 0.16f, h * 0.66f)
                    lineTo(w * 0.16f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.66f)
                }
                drawPath(tray, color = tint, style = stroke)
            }

            QuickActionType.WITHDRAW -> {
                // 向上转出箭头 + 托盘
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.64f),
                    end = Offset(w * 0.50f, h * 0.14f),
                    strokeWidth = 1.9.dp.toPx(),
                    cap = StrokeCap.Round
                )
                val arrow = Path().apply {
                    moveTo(w * 0.30f, h * 0.34f)
                    lineTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.70f, h * 0.34f)
                }
                drawPath(arrow, color = tint, style = stroke)
                val tray = Path().apply {
                    moveTo(w * 0.16f, h * 0.66f)
                    lineTo(w * 0.16f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.66f)
                }
                drawPath(tray, color = tint, style = stroke)
            }

            QuickActionType.AUTO_INVEST -> {
                // 循环定投圆弧 + 时钟指针
                drawArc(
                    color = tint,
                    startAngle = -55f,
                    sweepAngle = 285f,
                    useCenter = false,
                    topLeft = Offset(w * 0.14f, h * 0.14f),
                    size = Size(w * 0.72f, h * 0.72f),
                    style = stroke
                )
                val headAngle = Math.toRadians(-55.0)
                val cx = w * 0.5f + (w * 0.36f) * cos(headAngle).toFloat()
                val cy = h * 0.5f + (h * 0.36f) * sin(headAngle).toFloat()
                val arrow = Path().apply {
                    moveTo(cx - w * 0.14f, cy - h * 0.04f)
                    lineTo(cx, cy)
                    lineTo(cx - w * 0.02f, cy + h * 0.14f)
                }
                drawPath(arrow, color = tint, style = stroke)
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.32f),
                    end = Offset(w * 0.50f, h * 0.52f),
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.52f),
                    end = Offset(w * 0.64f, h * 0.60f),
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            QuickActionType.PROFIT_BILL -> {
                // 收益账单卡片 + 明细横线
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.64f, h * 0.76f),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.32f, h * 0.36f),
                    end = Offset(w * 0.68f, h * 0.36f),
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.32f, h * 0.54f),
                    end = Offset(w * 0.68f, h * 0.54f),
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.32f, h * 0.70f),
                    end = Offset(w * 0.54f, h * 0.70f),
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

// ==========================================
// 7. 主题包装与 Preview
// ==========================================
@Composable
fun WealthDashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = WealthColors.AccentBlue,
            background = WealthColors.Background,
            surface = WealthColors.CardSurface
        ),
        content = content
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WealthDashboardPreview() {
    WealthDashboardTheme {
        WealthDashboardScreen()
    }
}
```