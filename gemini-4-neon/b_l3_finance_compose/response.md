### 设计思路

1. **视觉与色彩体系**：采用“现代私人银行”美学风格，以低饱和度冰灰画布（`#F4F6F9`）衬托纯白微描边卡片，核心总资产卡片选用深海黛蓝渐变搭配香槟金微光点缀，建立清晰的视觉焦点；涨跌语义遵循国内理财习惯（暖朱红表正收益、翡翠绿表负收益），并配合浅色胶囊底色降低高饱和色彩的阅读压迫感。
2. **排版与空间层级**：全页遵循 8dp 栅格与 20dp 大圆角规范，所有金额、百分比及收益数据均启用等宽数字（`fontFeatureSettings = "tnum"`）并构建清晰的字号阶梯，确保数据扫视效率与纵列对齐质感。
3. **自定义数据可视化**：使用 `Canvas` 手绘带平滑贝塞尔曲线与纵向渐变填充的收益走势折线图（支持近 7 日 / 近 1 月切换、曲线绘制过渡动画及点击任意节点查看明细），以及支持点击扇区与图例双向联动的资产分布环形图。
4. **真实交互与状态闭环**：通过 `remember` 与 `mutableStateOf` 实现金额全局脱敏切换、走势周期切换、资产扇区高亮、持仓列表按金额/收益双向排序及卡片点击展开详情，并在快捷操作栏接入 `Snackbar` 即时反馈。

---

### 完整单文件 Kotlin 代码

```kotlin
package com.wealth.dashboard.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import kotlin.math.hypot
import kotlin.math.roundToInt

// ============================================================================
// 配色与视觉规范常量
// ============================================================================

private object WealthColors {
    val PageBackground = Color(0xFFF4F6F9)
    val CardSurface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE8EEF5)
    val SubtleSurface = Color(0xFFF1F4F9)

    // 深海黛蓝核心资产卡片渐变
    val HeroGradientStart = Color(0xFF0E1B2E)
    val HeroGradientMid = Color(0xFF172C47)
    val HeroGradientEnd = Color(0xFF122339)
    val HeroAccentGold = Color(0xFFE5C07B)
    val HeroAccentBlue = Color(0xFF3B82F6)
    val HeroTextPrimary = Color(0xFFFFFFFF)
    val HeroTextSecondary = Color(0xFFB6C4D8)
    val HeroDivider = Color(0x1FFFFFFF)

    // 文本层级
    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF6B7280)
    val TextTertiary = Color(0xFF9CA3AF)

    // 涨跌语义（国内理财规范：红涨绿跌）
    val GainText = Color(0xFFD9383A)
    val GainSoftBg = Color(0xFFFDECEC)
    val GainOnDark = Color(0xFFFF7B7B)
    val GainOnDarkBg = Color(0x29FF7B7B)

    val LossText = Color(0xFF0E9F6E)
    val LossSoftBg = Color(0xFFE8F8F2)
    val LossOnDark = Color(0xFF4ADE80)
    val LossOnDarkBg = Color(0x294ADE80)

    // 资产分布三色
    val CategoryCash = Color(0xFF3B82F6)
    val CategoryFixedIncome = Color(0xFFD4A048)
    val CategoryEquity = Color(0xFFE05252)

    // 快捷入口图标配色
    val ActionDepositBg = Color(0xFFEBF3FF)
    val ActionDepositFg = Color(0xFF2563EB)
    val ActionWithdrawBg = Color(0xFFEEF2F8)
    val ActionWithdrawFg = Color(0xFF334155)
    val ActionAutoInvestBg = Color(0xFFFEF5E7)
    val ActionAutoInvestFg = Color(0xFFD97706)
    val ActionBillBg = Color(0xFFFDEEEF)
    val ActionBillFg = Color(0xFFDC2626)

    // 风险等级标签配色
    val RiskLowBg = Color(0xFFEBF5FF)
    val RiskLowText = Color(0xFF2563EB)
    val RiskMidLowBg = Color(0xFFECFDF5)
    val RiskMidLowText = Color(0xFF059669)
    val RiskMidBg = Color(0xFFFEF3C7)
    val RiskMidText = Color(0xFFB45309)
    val RiskMidHighBg = Color(0xFFFEE2E2)
    val RiskMidHighText = Color(0xFFB91C1C)
}

private val TabularStyle = TextStyle(fontFeatureSettings = "tnum")

// ============================================================================
// 数据模型与 Mock 数据
// ============================================================================

private enum class ChartPeriod(val label: String) {
    SEVEN_DAYS("近 7 日"),
    ONE_MONTH("近 1 月")
}

private enum class QuickActionType(val label: String, val badge: String? = null) {
    DEPOSIT("转入"),
    WITHDRAW("转出"),
    AUTO_INVEST("定投计划", "运行中"),
    EARNINGS_BILL("收益账单")
}

private enum class SortField(val label: String) {
    AMOUNT("按金额"),
    RETURN("按收益")
}

private enum class RiskLevel(
    val tag: String,
    val bgColor: Color,
    val textColor: Color
) {
    R1("R1 低风险", WealthColors.RiskLowBg, WealthColors.RiskLowText),
    R2("R2 中低风险", WealthColors.RiskMidLowBg, WealthColors.RiskMidLowText),
    R3("R3 中风险", WealthColors.RiskMidBg, WealthColors.RiskMidText),
    R4("R4 中高风险", WealthColors.RiskMidHighBg, WealthColors.RiskMidHighText)
}

private data class AssetSummary(
    val totalAmount: Double,
    val yesterdayReturn: Double,
    val yesterdayReturnRate: Double,
    val cumulativeReturnAmount: Double,
    val cumulativeReturnRate: Double,
    val updateTime: String
)

private data class ReturnPoint(
    val dateLabel: String,
    val cumulativeProfit: Double,
    val dailyChange: Double
)

private data class AssetAllocationItem(
    val id: String,
    val name: String,
    val amount: Double,
    val ratio: Float,
    val color: Color,
    val description: String
)

private data class HoldingProduct(
    val id: String,
    val name: String,
    val categoryName: String,
    val riskLevel: RiskLevel,
    val holdingAmount: Double,
    val latestDailyReturn: Double,
    val returnRate: Double,
    val benchmarkNote: String,
    val statusNote: String
)

private object WealthMockData {
    val summary = AssetSummary(
        totalAmount = 684520.85,
        yesterdayReturn = 1286.40,
        yesterdayReturnRate = 0.19,
        cumulativeReturnAmount = 88360.20,
        cumulativeReturnRate = 14.82,
        updateTime = "12-01 15:00 更新"
    )

    val sevenDayPoints = listOf(
        ReturnPoint("11-25", 1240.0, 310.5),
        ReturnPoint("11-26", 1980.5, 740.5),
        ReturnPoint("11-27", 1720.0, -260.5),
        ReturnPoint("11-28", 2860.4, 1140.4),
        ReturnPoint("11-29", 3610.2, 749.8),
        ReturnPoint("11-30", 4134.2, 524.0),
        ReturnPoint("12-01", 5420.6, 1286.4)
    )

    val oneMonthPoints = listOf(
        ReturnPoint("11-01", 2150.0, 420.0),
        ReturnPoint("11-05", 4820.0, 890.0),
        ReturnPoint("11-09", 4120.5, -699.5),
        ReturnPoint("11-13", 7640.0, 1420.0),
        ReturnPoint("11-17", 10290.8, 1180.5),
        ReturnPoint("11-21", 9650.2, -640.6),
        ReturnPoint("11-25", 13180.4, 1540.2),
        ReturnPoint("11-28", 15920.0, 1140.4),
        ReturnPoint("12-01", 18740.6, 1286.4)
    )

    val allocations = listOf(
        AssetAllocationItem(
            id = "cash",
            name = "现金管理",
            amount = 126636.36,
            ratio = 0.185f,
            color = WealthColors.CategoryCash,
            description = "高流动性 · 随存随取"
        ),
        AssetAllocationItem(
            id = "fixed",
            name = "稳健固收",
            amount = 318574.49,
            ratio = 0.465f,
            color = WealthColors.CategoryFixedIncome,
            description = "纯债与固收+ · 压舱石"
        ),
        AssetAllocationItem(
            id = "equity",
            name = "权益投资",
            amount = 239310.00,
            ratio = 0.350f,
            color = WealthColors.CategoryEquity,
            description = "指数增强 · 长期成长"
        )
    )

    val holdings = listOf(
        HoldingProduct(
            id = "p1",
            name = "招银朝朝宝·现金添利",
            categoryName = "现金",
            riskLevel = RiskLevel.R1,
            holdingAmount = 126636.36,
            latestDailyReturn = 8.42,
            returnRate = 2.42,
            benchmarkNote = "七日年化收益率 2.42%，支持 7×24h 快速赎回",
            statusNote = "持有满 186 天 · 自动滚存"
        ),
        HoldingProduct(
            id = "p2",
            name = "易方达稳健增利纯债 A",
            categoryName = "固收",
            riskLevel = RiskLevel.R2,
            holdingAmount = 218450.00,
            latestDailyReturn = 142.80,
            returnRate = 5.68,
            benchmarkNote = "近 1 年最大回撤仅 0.41%，主投高等级信用债",
            statusNote = "已开启每月 15 日定投 ¥3,000"
        ),
        HoldingProduct(
            id = "p3",
            name = "兴全安泰稳健固收+混合",
            categoryName = "固收",
            riskLevel = RiskLevel.R3,
            holdingAmount = 100124.49,
            latestDailyReturn = -68.30,
            returnRate = -0.84,
            benchmarkNote = "80% 债券打底 + 20% 权益增强，短期随市场小幅回调",
            statusNote = "持有 42 天 · 建议持有 1 年以上"
        ),
        HoldingProduct(
            id = "p4",
            name = "沪深 300 增强指数优选",
            categoryName = "权益",
            riskLevel = RiskLevel.R4,
            holdingAmount = 239310.00,
            latestDailyReturn = 1203.48,
            returnRate = 18.45,
            benchmarkNote = "量化多因子增强策略，近 1 年跑赢基准 +4.12%",
            statusNote = "定投计划运行中 · 累计 14 期"
        )
    )
}

// ============================================================================
// 格式化工具函数
// ============================================================================

private fun formatCurrency(amount: Double, showSign: Boolean = false): String {
    val formatted = String.format(Locale.US, "%,.2f", abs(amount))
    return when {
        amount < 0 -> "-$formatted"
        showSign && amount > 0 -> "+$formatted"
        else -> formatted
    }
}

private fun formatPercent(rate: Double, showSign: Boolean = true): String {
    val formatted = String.format(Locale.US, "%.2f%%", abs(rate))
    return when {
        rate < 0 -> "-$formatted"
        showSign && rate > 0 -> "+$formatted"
        else -> formatted
    }
}

// ============================================================================
// 主页面入口 Composable
// ============================================================================

@Composable
fun WealthDashboardScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var isAmountVisible by remember { mutableStateOf(true) }
    var hasUnreadNotice by remember { mutableStateOf(true) }
    var selectedPeriod by remember { mutableStateOf(ChartPeriod.SEVEN_DAYS) }
    var selectedAllocationId by remember { mutableStateOf<String?>(null) }
    var sortField by remember { mutableStateOf(SortField.AMOUNT) }
    var sortDescending by remember { mutableStateOf(true) }
    var expandedProductId by remember { mutableStateOf<String?>(null) }

    val sortedHoldings = remember(sortField, sortDescending) {
        val list = WealthMockData.holdings
        when (sortField) {
            SortField.AMOUNT -> if (sortDescending) {
                list.sortedByDescending { it.holdingAmount }
            } else {
                list.sortedBy { it.holdingAmount }
            }

            SortField.RETURN -> if (sortDescending) {
                list.sortedByDescending { it.latestDailyReturn }
            } else {
                list.sortedBy { it.latestDailyReturn }
            }
        }
    }

    fun showMessage(msg: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = WealthColors.HeroGradientStart,
            background = WealthColors.PageBackground,
            surface = WealthColors.CardSurface
        )
    ) {
        Scaffold(
            containerColor = WealthColors.PageBackground,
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
                    top = 14.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 顶部标题栏
                item(key = "header") {
                    DashboardTopBar(
                        updateTime = WealthMockData.summary.updateTime,
                        hasUnreadNotice = hasUnreadNotice,
                        onNotificationClick = {
                            hasUnreadNotice = false
                            showMessage("昨日收益已结算，所有产品净值均已更新")
                        }
                    )
                }

                // 1. 总资产核心卡片
                item(key = "hero_card") {
                    TotalAssetHeroCard(
                        summary = WealthMockData.summary,
                        isAmountVisible = isAmountVisible,
                        onToggleVisibility = { isAmountVisible = !isAmountVisible }
                    )
                }

                // 2. 快捷功能入口栏
                item(key = "quick_actions") {
                    QuickActionBar(
                        onActionClick = { action ->
                            val tip = when (action) {
                                QuickActionType.DEPOSIT -> "已进入「转入」页面，支持 0 费率快捷充值"
                                QuickActionType.WITHDRAW -> "已进入「转出」页面，现金类资产支持快速到账"
                                QuickActionType.AUTO_INVEST -> "当前有 2 笔「定投计划」正在稳健运行"
                                QuickActionType.EARNINGS_BILL -> "已打开 11 月「收益账单」明细报表"
                            }
                            showMessage(tip)
                        }
                    )
                }

                // 3. 收益走势折线图卡片
                item(key = "trend_chart") {
                    ReturnTrendCard(
                        selectedPeriod = selectedPeriod,
                        onPeriodChange = { selectedPeriod = it },
                        isAmountVisible = isAmountVisible
                    )
                }

                // 4. 资产分布环形比例图卡片
                item(key = "allocation_chart") {
                    AssetAllocationCard(
                        allocations = WealthMockData.allocations,
                        selectedId = selectedAllocationId,
                        isAmountVisible = isAmountVisible,
                        onSelectAllocation = { id ->
                            selectedAllocationId = if (selectedAllocationId == id) null else id
                        }
                    )
                }

                // 5. 持仓产品列表标题与排序切换
                item(key = "holdings_header") {
                    HoldingsSectionHeader(
                        count = sortedHoldings.size,
                        sortField = sortField,
                        sortDescending = sortDescending,
                        onSortClick = { clickedField ->
                            if (sortField == clickedField) {
                                sortDescending = !sortDescending
                            } else {
                                sortField = clickedField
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
                        totalAsset = WealthMockData.summary.totalAmount,
                        isAmountVisible = isAmountVisible,
                        isExpanded = expandedProductId == product.id,
                        onToggleExpand = {
                            expandedProductId =
                                if (expandedProductId == product.id) null else product.id
                        }
                    )
                }
            }
        }
    }
}

// ============================================================================
// 顶部标题栏
// ============================================================================

@Composable
private fun DashboardTopBar(
    updateTime: String,
    hasUnreadNotice: Boolean,
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "个人资产",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = WealthColors.TextPrimary,
                letterSpacing = (-0.3).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = updateTime,
                fontSize = 12.sp,
                color = WealthColors.TextTertiary
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(WealthColors.CardSurface)
                .border(1.dp, WealthColors.CardBorder, CircleShape)
                .clickable(onClick = onNotificationClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Notifications,
                contentDescription = "消息通知",
                tint = WealthColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
            if (hasUnreadNotice) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 9.dp, end = 9.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(WealthColors.GainText)
                )
            }
        }
    }
}

// ============================================================================
// 模块 1：总资产核心卡片
// ============================================================================

@Composable
private fun TotalAssetHeroCard(
    summary: AssetSummary,
    isAmountVisible: Boolean,
    onToggleVisibility: () -> Unit
) {
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        WealthColors.HeroGradientStart,
                        WealthColors.HeroGradientMid,
                        WealthColors.HeroGradientEnd
                    )
                )
            )
    ) {
        // 细腻的环境微光装饰层
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WealthColors.HeroAccentGold.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.12f),
                    radius = size.width * 0.45f
                ),
                radius = size.width * 0.45f,
                center = Offset(size.width * 0.92f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        WealthColors.HeroAccentBlue.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.10f, size.height * 0.95f),
                    radius = size.width * 0.40f
                ),
                radius = size.width * 0.40f,
                center = Offset(size.width * 0.10f, size.height * 0.95f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            // 标题与眼睛脱敏开关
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
                        color = WealthColors.HeroTextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onToggleVisibility),
                        contentAlignment = Alignment.Center
                    ) {
                        EyeToggleIcon(
                            isVisible = isAmountVisible,
                            tint = WealthColors.HeroTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(WealthColors.HeroAccentGold.copy(alpha = 0.14f))
                        .border(
                            width = 0.5.dp,
                            color = WealthColors.HeroAccentGold.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "稳健进取型",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = WealthColors.HeroAccentGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 总资产金额（带明文/星号切换动画）
            AnimatedContent(
                targetState = isAmountVisible,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                },
                label = "total_asset_mask"
            ) { visible ->
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "¥",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WealthColors.HeroTextPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.padding(bottom = 4.dp, end = 4.dp)
                    )
                    Text(
                        text = if (visible) formatCurrency(summary.totalAmount) else "****.**",
                        style = TabularStyle,
                        fontSize = 33.sp,
                        fontWeight = FontWeight.Bold,
                        color = WealthColors.HeroTextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(WealthColors.HeroDivider)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 昨日收益 & 累计收益率
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HeroMetricItem(
                    label = "昨日收益 (元)",
                    primaryValue = if (isAmountVisible) {
                        formatCurrency(summary.yesterdayReturn, showSign = true)
                    } else {
                        "****"
                    },
                    badgeText = formatPercent(summary.yesterdayReturnRate),
                    isPositive = summary.yesterdayReturn >= 0,
                    modifier = Modifier.weight(1f)
                )

                HeroMetricItem(
                    label = "累计收益率",
                    primaryValue = formatPercent(summary.cumulativeReturnRate),
                    badgeText = if (isAmountVisible) {
                        "累计 ${formatCurrency(summary.cumulativeReturnAmount, showSign = true)}"
                    } else {
                        "累计 ****"
                    },
                    isPositive = summary.cumulativeReturnRate >= 0,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeroMetricItem(
    label: String,
    primaryValue: String,
    badgeText: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val semanticColor = if (isPositive) WealthColors.GainOnDark else WealthColors.LossOnDark
    val semanticBg = if (isPositive) WealthColors.GainOnDarkBg else WealthColors.LossOnDarkBg

    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = WealthColors.HeroTextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = primaryValue,
            style = TabularStyle,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = semanticColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(semanticBg)
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = badgeText,
                style = TabularStyle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = semanticColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ============================================================================
// 模块 2：快捷功能入口栏
// ============================================================================

@Composable
private fun QuickActionBar(
    onActionClick: (QuickActionType) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = WealthColors.CardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, WealthColors.CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionType.entries.forEach { action ->
                val (bgColor, fgColor) = when (action) {
                    QuickActionType.DEPOSIT -> WealthColors.ActionDepositBg to WealthColors.ActionDepositFg
                    QuickActionType.WITHDRAW -> WealthColors.ActionWithdrawBg to WealthColors.ActionWithdrawFg
                    QuickActionType.AUTO_INVEST -> WealthColors.ActionAutoInvestBg to WealthColors.ActionAutoInvestFg
                    QuickActionType.EARNINGS_BILL -> WealthColors.ActionBillBg to WealthColors.ActionBillFg
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onActionClick(action) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.TopEnd) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(bgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            QuickActionGlyph(
                                action = action,
                                tint = fgColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (action.badge != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(WealthColors.GainText)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "2",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    lineHeight = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = action.label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = WealthColors.TextPrimary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// ============================================================================
// 模块 3：收益走势折线图（Canvas + 渐变填充 + 时间周期切换 + 点击交互）
// ============================================================================

@Composable
private fun ReturnTrendCard(
    selectedPeriod: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit,
    isAmountVisible: Boolean
) {
    val points = remember(selectedPeriod) {
        when (selectedPeriod) {
            ChartPeriod.SEVEN_DAYS -> WealthMockData.sevenDayPoints
            ChartPeriod.ONE_MONTH -> WealthMockData.oneMonthPoints
        }
    }

    var selectedIndex by remember(selectedPeriod) { mutableIntStateOf(points.lastIndex) }
    var animateTrigger by remember(selectedPeriod) { mutableStateOf(false) }

    LaunchedEffect(selectedPeriod) {
        animateTrigger = false
        animateTrigger = true
    }

    val drawProgress by animateFloatAsState(
        targetValue = if (animateTrigger) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "line_chart_progress"
    )

    val activePoint = points.getOrElse(selectedIndex) { points.last() }
    val isGain = activePoint.dailyChange >= 0
    val lineColor = if (points.last().cumulativeProfit >= points.first().cumulativeProfit) {
        WealthColors.GainText
    } else {
        WealthColors.LossText
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = WealthColors.CardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, WealthColors.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // 标题与 7日/1月 Tab 切换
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
                    Text(
                        text = "点击曲线查看每日累计收益",
                        fontSize = 11.sp,
                        color = WealthColors.TextTertiary
                    )
                }

                PeriodSegmentedTabs(
                    selectedPeriod = selectedPeriod,
                    onPeriodChange = onPeriodChange
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 选中点位指标摘要栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WealthColors.SubtleSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${activePoint.dateLabel} 区间累计",
                        fontSize = 11.sp,
                        color = WealthColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isAmountVisible) {
                            "¥${formatCurrency(activePoint.cumulativeProfit, showSign = true)}"
                        } else {
                            "¥****"
                        },
                        style = TabularStyle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = WealthColors.TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isGain) WealthColors.GainSoftBg else WealthColors.LossSoftBg)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isAmountVisible) {
                            "当日 ${formatCurrency(activePoint.dailyChange, showSign = true)}"
                        } else {
                            "当日 ****"
                        },
                        style = TabularStyle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isGain) WealthColors.GainText else WealthColors.LossText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Canvas 折线图
            val minVal = remember(points) { points.minOf { it.cumulativeProfit } }
            val maxVal = remember(points) { points.maxOf { it.cumulativeProfit } }
            val valueRange = (maxVal - minVal).coerceAtLeast(1.0)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                if (points.size > 1) {
                                    val horizontalPadding = 12.dp.toPx()
                                    val usableWidth =
                                        (size.width - horizontalPadding * 2).coerceAtLeast(1f)
                                    val fraction =
                                        ((offset.x - horizontalPadding) / usableWidth).coerceIn(
                                            0f,
                                            1f
                                        )
                                    selectedIndex = (fraction * (points.lastIndex)).roundToInt()
                                        .coerceIn(0, points.lastIndex)
                                }
                            }
                        }
                ) {
                    val horizontalPadding = 12.dp.toPx()
                    val topPadding = 12.dp.toPx()
                    val bottomPadding = 12.dp.toPx()
                    val chartWidth = (size.width - horizontalPadding * 2).coerceAtLeast(1f)
                    val chartHeight = (size.height - topPadding - bottomPadding).coerceAtLeast(1f)

                    // 绘制 3 条柔和虚线参考网格
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    for (i in 0..2) {
                        val y = topPadding + chartHeight * (i / 2f)
                        drawLine(
                            color = WealthColors.CardBorder,
                            start = Offset(horizontalPadding, y),
                            end = Offset(size.width - horizontalPadding, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    // 计算各数据点坐标
                    val coords = points.mapIndexed { idx, point ->
                        val x = if (points.size == 1) {
                            horizontalPadding + chartWidth / 2f
                        } else {
                            horizontalPadding + chartWidth * (idx.toFloat() / points.lastIndex)
                        }
                        val normalized = ((point.cumulativeProfit - minVal) / valueRange).toFloat()
                        val animatedY = topPadding + chartHeight * (1f - normalized * drawProgress)
                        Offset(x, animatedY)
                    }

                    // 构建平滑贝塞尔曲线路径
                    val linePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 0 until coords.lastIndex) {
                            val current = coords[i]
                            val next = coords[i + 1]
                            val controlX = (current.x + next.x) / 2f
                            cubicTo(
                                controlX, current.y,
                                controlX, next.y,
                                next.x, next.y
                            )
                        }
                    }

                    // 构建下方渐变填充路径
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, size.height - bottomPadding)
                        lineTo(coords.first().x, size.height - bottomPadding)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.24f),
                                lineColor.copy(alpha = 0.04f),
                                Color.Transparent
                            ),
                            startY = topPadding,
                            endY = size.height - bottomPadding
                        )
                    )

                    // 绘制折线
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // 绘制当前选中节点指示线与高光圆点
                    val activeCoord = coords.getOrElse(selectedIndex) { coords.last() }
                    drawLine(
                        color = lineColor.copy(alpha = 0.35f),
                        start = Offset(activeCoord.x, topPadding),
                        end = Offset(activeCoord.x, size.height - bottomPadding),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                    drawCircle(
                        color = lineColor.copy(alpha = 0.18f),
                        radius = 10.dp.toPx(),
                        center = activeCoord
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 5.5.dp.toPx(),
                        center = activeCoord
                    )
                    drawCircle(
                        color = lineColor,
                        radius = 3.5.dp.toPx(),
                        center = activeCoord
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // X 轴日期标签（取首、中、尾保持简洁不拥挤）
            val midIndex = points.size / 2
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = points.first().dateLabel,
                    style = TabularStyle,
                    fontSize = 11.sp,
                    color = WealthColors.TextTertiary
                )
                Text(
                    text = points[midIndex].dateLabel,
                    style = TabularStyle,
                    fontSize = 11.sp,
                    color = WealthColors.TextTertiary
                )
                Text(
                    text = points.last().dateLabel,
                    style = TabularStyle,
                    fontSize = 11.sp,
                    color = WealthColors.TextTertiary
                )
            }
        }
    }
}

@Composable
private fun PeriodSegmentedTabs(
    selectedPeriod: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WealthColors.SubtleSurface)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        ChartPeriod.entries.forEach { period ->
            val selected = period == selectedPeriod
            val bgColor by animateColorAsState(
                targetValue = if (selected) WealthColors.CardSurface else Color.Transparent,
                animationSpec = tween(200),
                label = "tab_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) WealthColors.TextPrimary else WealthColors.TextSecondary,
                animationSpec = tween(200),
                label = "tab_text"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .clickable { onPeriodChange(period) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period.label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor
                )
            }
        }
    }
}

// ============================================================================
// 模块 4：资产分布环形比例图（现金、固收、权益）
// ============================================================================

@Composable
private fun AssetAllocationCard(
    allocations: List<AssetAllocationItem>,
    selectedId: String?,
    isAmountVisible: Boolean,
    onSelectAllocation: (String) -> Unit
) {
    val selectedItem = allocations.find { it.id == selectedId }
    var animateReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateReady = true
    }

    val sweepProgress by animateFloatAsState(
        targetValue = if (animateReady) 1f else 0f,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "donut_sweep"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = WealthColors.CardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, WealthColors.CardBorder)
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
                    text = if (selectedItem != null) selectedItem.description else "点击扇区或图例查看占比",
                    fontSize = 11.sp,
                    color = WealthColors.TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // 左侧环形图
                Box(
                    modifier = Modifier.size(142.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(allocations) {
                                detectTapGestures { tapOffset ->
                                    val center = Offset(size.width / 2f, size.height / 2f)
                                    val dx = tapOffset.x - center.x
                                    val dy = tapOffset.y - center.y
                                    val distance = hypot(dx, dy)
                                    val radius = size.minDimension / 2f

                                    if (distance in (radius * 0.42f)..(radius * 1.05f)) {
                                        var angle = Math.toDegrees(
                                            atan2(dy.toDouble(), dx.toDouble())
                                        ).toFloat() + 90f
                                        if (angle < 0f) angle += 360f

                                        var cursor = 0f
                                        for (item in allocations) {
                                            val sweep = item.ratio * 360f
                                            if (angle in cursor..(cursor + sweep)) {
                                                onSelectAllocation(item.id)
                                                break
                                            }
                                            cursor += sweep
                                        }
                                    }
                                }
                            }
                    ) {
                        val baseStroke = 18.dp.toPx()
                        val selectedStroke = 23.dp.toPx()
                        val gapAngle = 3.5f
                        var currentStart = -90f

                        allocations.forEach { item ->
                            val isSelected = item.id == selectedId
                            val strokePx = if (isSelected) selectedStroke else baseStroke
                            val inset = selectedStroke / 2f + 2.dp.toPx()
                            val arcSize = Size(
                                width = size.width - inset * 2,
                                height = size.height - inset * 2
                            )
                            val rawSweep = item.ratio * 360f * sweepProgress
                            val drawSweep = (rawSweep - gapAngle).coerceAtLeast(1f)
                            val sliceAlpha = if (selectedId == null || isSelected) 1f else 0.35f

                            drawArc(
                                color = item.color.copy(alpha = sliceAlpha),
                                startAngle = currentStart + gapAngle / 2f,
                                sweepAngle = drawSweep,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                            )
                            currentStart += rawSweep
                        }
                    }

                    // 环形图中心信息
                    AnimatedContent(
                        targetState = selectedItem,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                        label = "donut_center"
                    ) { item ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = item?.name ?: "三大类",
                                fontSize = 11.sp,
                                color = WealthColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (item != null) {
                                    String.format(Locale.US, "%.1f%%", item.ratio * 100f)
                                } else {
                                    "均衡配置"
                                },
                                style = TabularStyle,
                                fontSize = if (item != null) 18.sp else 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = item?.color ?: WealthColors.TextPrimary
                            )
                        }
                    }
                }

                // 右侧图例列表
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    allocations.forEach { item ->
                        val isSelected = item.id == selectedId
                        val rowBg by animateColorAsState(
                            targetValue = if (isSelected) {
                                item.color.copy(alpha = 0.10f)
                            } else {
                                Color.Transparent
                            },
                            animationSpec = tween(200),
                            label = "legend_bg"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(rowBg)
                                .clickable { onSelectAllocation(item.id) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(item.color)
                                )
                                Column {
                                    Text(
                                        text = item.name,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = WealthColors.TextPrimary
                                    )
                                    Text(
                                        text = if (isAmountVisible) {
                                            "¥${formatCurrency(item.amount)}"
                                        } else {
                                            "¥****"
                                        },
                                        style = TabularStyle,
                                        fontSize = 11.sp,
                                        color = WealthColors.TextSecondary
                                    )
                                }
                            }

                            Text(
                                text = String.format(Locale.US, "%.1f%%", item.ratio * 100f),
                                style = TabularStyle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) item.color else WealthColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 模块 5：持仓产品列表（标题、排序切换、可展开持仓卡片）
// ============================================================================

@Composable
private fun HoldingsSectionHeader(
    count: Int,
    sortField: SortField,
    sortDescending: Boolean,
    onSortClick: (SortField) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, start = 2.dp, end = 2.dp),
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
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(WealthColors.CardBorder)
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "$count",
                    style = TabularStyle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WealthColors.TextSecondary
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(WealthColors.CardSurface)
                .border(1.dp, WealthColors.CardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SortField.entries.forEach { field ->
                val selected = field == sortField
                val chipBg by animateColorAsState(
                    targetValue = if (selected) WealthColors.HeroGradientStart else Color.Transparent,
                    animationSpec = tween(200),
                    label = "sort_chip_bg"
                )
                val chipText by animateColorAsState(
                    targetValue = if (selected) Color.White else WealthColors.TextSecondary,
                    animationSpec = tween(200),
                    label = "sort_chip_text"
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(chipBg)
                        .clickable { onSortClick(field) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = field.label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = chipText
                    )
                    if (selected) {
                        Icon(
                            imageVector = if (sortDescending) {
                                Icons.Rounded.KeyboardArrowDown
                            } else {
                                Icons.Rounded.KeyboardArrowUp
                            },
                            contentDescription = if (sortDescending) "降序" else "升序",
                            tint = chipText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingProductCard(
    product: HoldingProduct,
    totalAsset: Double,
    isAmountVisible: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val isDailyPositive = product.latestDailyReturn >= 0
    val isRatePositive = product.returnRate >= 0
    val dailyColor = if (isDailyPositive) WealthColors.GainText else WealthColors.LossText
    val rateColor = if (isRatePositive) WealthColors.GainText else WealthColors.LossText
    val rateBg = if (isRatePositive) WealthColors.GainSoftBg else WealthColors.LossSoftBg
    val sharePercent = (product.holdingAmount / totalAsset * 100.0).coerceIn(0.0, 100.0)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(18.dp),
        color = WealthColors.CardSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, WealthColors.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 第一行：产品名称 + 风险标签 + 收益率胶囊
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WealthColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(product.riskLevel.bgColor)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = product.riskLevel.tag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = product.riskLevel.textColor
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(WealthColors.SubtleSurface)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = product.categoryName,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = WealthColors.TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(rateBg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = formatPercent(product.returnRate),
                        style = TabularStyle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = rateColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 第二行：持有金额 & 最新日收益
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "持有金额 (元)",
                        fontSize = 11.sp,
                        color = WealthColors.TextTertiary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isAmountVisible) formatCurrency(product.holdingAmount) else "****.**",
                        style = TabularStyle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = WealthColors.TextPrimary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "最新日收益 (元)",
                        fontSize = 11.sp,
                        color = WealthColors.TextTertiary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isAmountVisible) {
                            formatCurrency(product.latestDailyReturn, showSign = true)
                        } else {
                            "****"
                        },
                        style = TabularStyle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = dailyColor
                    )
                }
            }

            // 点击展开更多持仓信息
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(WealthColors.CardBorder)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = product.statusNote,
                            fontSize = 11.sp,
                            color = WealthColors.TextSecondary
                        )
                        Text(
                            text = String.format(Locale.US, "占总资产 %.1f%%", sharePercent),
                            style = TabularStyle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = WealthColors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = product.benchmarkNote,
                        fontSize = 11.sp,
                        color = WealthColors.TextTertiary,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// ============================================================================
// 自定义轻量矢量图标（零额外图标库依赖，风格统一）
// ============================================================================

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
            quadraticTo(w * 0.50f, h * 0.08f, w * 0.92f, h * 0.50f)
            quadraticTo(w * 0.50f, h * 0.92f, w * 0.08f, h * 0.50f)
            close()
        }
        drawPath(path = eyePath, color = tint, style = stroke)

        if (isVisible) {
            drawCircle(
                color = tint,
                radius = w * 0.14f,
                center = Offset(w * 0.50f, h * 0.50f)
            )
        } else {
            drawLine(
                color = tint,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = 1.7.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun QuickActionGlyph(
    action: QuickActionType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.9.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (action) {
            QuickActionType.DEPOSIT -> {
                // 向下箭头 + 底部托盘
                drawLine(tint, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.64f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.30f, h * 0.46f), Offset(w * 0.50f, h * 0.66f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.70f, h * 0.46f), Offset(w * 0.50f, h * 0.66f), strokeWidth, StrokeCap.Round)
                val tray = Path().apply {
                    moveTo(w * 0.16f, h * 0.64f)
                    lineTo(w * 0.16f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.64f)
                }
                drawPath(tray, tint, style = stroke)
            }

            QuickActionType.WITHDRAW -> {
                // 向上箭头 + 底部托盘
                drawLine(tint, Offset(w * 0.50f, h * 0.66f), Offset(w * 0.50f, h * 0.16f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.30f, h * 0.34f), Offset(w * 0.50f, h * 0.14f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.70f, h * 0.34f), Offset(w * 0.50f, h * 0.14f), strokeWidth, StrokeCap.Round)
                val tray = Path().apply {
                    moveTo(w * 0.16f, h * 0.64f)
                    lineTo(w * 0.16f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.84f)
                    lineTo(w * 0.84f, h * 0.64f)
                }
                drawPath(tray, tint, style = stroke)
            }

            QuickActionType.AUTO_INVEST -> {
                // 日历/定投周期图标
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.22f),
                    size = Size(w * 0.72f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.32f, h * 0.12f), Offset(w * 0.32f, h * 0.28f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.68f, h * 0.12f), Offset(w * 0.68f, h * 0.28f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.16f, h * 0.42f), Offset(w * 0.84f, h * 0.42f), strokeWidth, StrokeCap.Round)
                val check = Path().apply {
                    moveTo(w * 0.34f, h * 0.64f)
                    lineTo(w * 0.46f, h * 0.74f)
                    lineTo(w * 0.68f, h * 0.54f)
                }
                drawPath(check, tint, style = stroke)
            }

            QuickActionType.EARNINGS_BILL -> {
                // 收益账单柱状/文档图标
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.18f, h * 0.12f),
                    size = Size(w * 0.64f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                    style = stroke
                )
                drawLine(tint, Offset(w * 0.34f, h * 0.36f), Offset(w * 0.66f, h * 0.36f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.54f), Offset(w * 0.66f, h * 0.54f), strokeWidth, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.70f), Offset(w * 0.54f, h * 0.70f), strokeWidth, StrokeCap.Round)
            }
        }
    }
}

// ============================================================================
// Android Studio 实时预览
// ============================================================================

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WealthDashboardScreenPreview() {
    WealthDashboardScreen()
}
```