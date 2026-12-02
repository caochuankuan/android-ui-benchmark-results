### 设计思路简述

1. **私行级视觉气质与语义色彩**：整体采用「雅致浅灰底（`#F5F7FA`）+ 曜石深海蓝黑金主卡（`#10192D` + `#E6C280`）」的现代财富管理配色方案，强化核心资产区的视觉锚点；涨跌严格遵循国内金融产品的**红涨（`#E53935`）绿跌（`#05A66A`）**语义规范，并针对深浅背景分别校准对比度。
2. **排版秩序与防抖数字体系**：全局金额与收益率启用等宽数字特性（`fontFeatureSettings = "tnum"`），配合三级字重与呼吸感留白（`16.dp` 页面边距、`20.dp` 大圆角卡片），确保在明文/脱敏切换与列表排序时版面严谨对齐、毫无跳动。
3. **高精度原生 Canvas 数据可视化**：收益走势图采用三次贝塞尔平滑曲线结合线性渐变填充，支持「近 7 日 / 近 1 月」动画过渡及点击节点查看单日收益浮标；资产分布环形图与持仓金额严格联动，支持点击扇区高亮查看单项资产占比与规模。
4. **真实细腻的微交互体验**：通过 `AnimatedContent`、`animateFloatAsState` 与 `animateContentSize` 实现全局金额脱敏联动、周期分段选择器切换、持仓多维升降序排列以及持仓卡片展开详情等完整可感知的交互闭环。

---

### 完整单文件实现代码

```kotlin
package com.example.wealthdashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

// ============================================================================
// 1. 视觉色彩与排版规范常量
// ============================================================================
private object WealthPalette {
    val PageBackground = Color(0xFFF4F6FA)
    val CardSurface = Color(0xFFFFFFFF)
    val CardSubtleSurface = Color(0xFFF8FAFD)
    val BorderLight = Color(0xFFE8EDF5)

    // 总资产黑金深海卡片渐变
    val HeroDarkStart = Color(0xFF0F192E)
    val HeroDarkEnd = Color(0xFF1E2F4F)
    val HeroGoldAccent = Color(0xFFE8C684)
    val HeroGoldSoft = Color(0x33E8C684)
    val HeroGlassOverlay = Color(0x14FFFFFF)

    // 文本层级色彩
    val TextPrimary = Color(0xFF141B29)
    val TextSecondary = Color(0xFF5E6B82)
    val TextMuted = Color(0xFF94A0B4)
    val TextOnHeroPrimary = Color(0xFFFDFEFF)
    val TextOnHeroSecondary = Color(0xFFAAB8D0)

    // 金融涨跌语义色彩（红涨绿跌）
    val GainRed = Color(0xFFE53935)
    val GainRedBg = Color(0xFFFFEBEB)
    val GainOnHero = Color(0xFFFF7676)

    val LossGreen = Color(0xFF05A66A)
    val LossGreenBg = Color(0xFFE6F7F0)
    val LossOnHero = Color(0xFF4ADE9B)

    // 图表与分类强调色
    val BrandBlue = Color(0xFF2B65F6)
    val BrandBlueSoft = Color(0xFFEBF1FF)
    val AssetCash = Color(0xFF3B82F6)        // 现金管理：皇家蓝
    val AssetFixedIncome = Color(0xFFD99B38) // 固收增强：琥珀金
    val AssetEquity = Color(0xFF6366F1)      // 权益投资：靛青紫
}

private val TabularTextStyle = TextStyle(fontFeatureSettings = "tnum")

// ============================================================================
// 2. 数据模型与 Mock 数据
// ============================================================================
enum class TrendPeriod(val label: String) {
    DAYS_7("近7日"),
    MONTH_1("近1月")
}

enum class SortField(val label: String) {
    HOLDING_AMOUNT("按持有金额"),
    DAILY_PROFIT("按最新收益")
}

enum class QuickActionType(
    val title: String,
    val subtitle: String,
    val accentColor: Color,
    val bgTint: Color
) {
    DEPOSIT("转入", "活期即时到账", Color(0xFF2B65F6), Color(0xFFEBF1FF)),
    WITHDRAW("转出", "最快10秒到卡", Color(0xFF05A66A), Color(0xFFE7F7F0)),
    AUTO_INVEST("定投计划", "智能均摊成本", Color(0xFFD98A26), Color(0xFFFFF4E5)),
    STATEMENT("收益账单", "月度收支明细", Color(0xFF6366F1), Color(0xFFEEF0FF))
}

data class YieldPoint(
    val dateLabel: String,
    val cumulativeYield: Float,
    val dailyDelta: Float
)

data class AssetSlice(
    val category: String,
    val amount: Double,
    val color: Color,
    val description: String
)

data class HoldingProduct(
    val id: String,
    val name: String,
    val categoryTag: String,
    val riskTag: String,
    val riskLevel: Int,
    val holdingAmount: Double,
    val dailyProfit: Double,
    val returnRatePercent: Double,
    val holdingDays: Int,
    val lockRule: String
)

private object WealthMockRepository {
    val holdings = listOf(
        HoldingProduct(
            id = "p_cash_01",
            name = "朝朝宝·灵活现金管理A",
            categoryTag = "现金管理",
            riskTag = "R1 低风险",
            riskLevel = 1,
            holdingAmount = 68500.00,
            dailyProfit = 3.62,
            returnRatePercent = 1.94,
            holdingDays = 186,
            lockRule = "支持7×24h快赎 · 每日限额5万"
        ),
        HoldingProduct(
            id = "p_fix_02",
            name = "稳享季季鑫90天持有期债券",
            categoryTag = "固收增强",
            riskTag = "R2 中低风险",
            riskLevel = 2,
            holdingAmount = 152000.00,
            dailyProfit = 24.85,
            returnRatePercent = 3.86,
            holdingDays = 112,
            lockRule = "已满90天持有期 · 可随时免费赎回"
        ),
        HoldingProduct(
            id = "p_eq_03",
            name = "智选全球科技先锋混合(QDII)",
            categoryTag = "偏股混合",
            riskTag = "R4 中高风险",
            riskLevel = 4,
            holdingAmount = 64280.50,
            dailyProfit = 412.30,
            returnRatePercent = 14.62,
            holdingDays = 245,
            lockRule = "T+2确认份额 · 持有满30天免赎回费"
        ),
        HoldingProduct(
            id = "p_eq_04",
            name = "沪深300指数增强LOF(A类)",
            categoryTag = "权益指数",
            riskTag = "R3 中风险",
            riskLevel = 3,
            holdingAmount = 43800.00,
            dailyProfit = -68.40,
            returnRatePercent = -1.85,
            holdingDays = 64,
            lockRule = "T+1确认份额 · 每周四定投扣款中"
        )
    )

    val totalAssets: Double = holdings.sumOf { it.holdingAmount } // 328,580.50
    val yesterdayProfit: Double = holdings.sumOf { it.dailyProfit } // +372.37
    const val cumulativeProfit: Double = 19986.20
    const val cumulativeReturnRate: Double = 6.48

    val assetSlices = listOf(
        AssetSlice(
            category = "固收理财",
            amount = 152000.00,
            color = WealthPalette.AssetFixedIncome,
            description = "纯债与固收+底座，稳健抗波动"
        ),
        AssetSlice(
            category = "权益投资",
            amount = 108080.50,
            color = WealthPalette.AssetEquity,
            description = "宽基指数与科技主题，博取超额收益"
        ),
        AssetSlice(
            category = "现金管理",
            amount = 68500.00,
            color = WealthPalette.AssetCash,
            description = "高流动性备用金，随用随取"
        )
    )

    val trend7Days = listOf(
        YieldPoint("11-25", 19120f, 145.2f),
        YieldPoint("11-26", 19285f, 165.0f),
        YieldPoint("11-27", 19190f, -95.0f),
        YieldPoint("11-28", 19410f, 220.0f),
        YieldPoint("11-29", 19532f, 122.0f),
        YieldPoint("11-30", 19614f, 82.0f),
        YieldPoint("12-01", 19986f, 372.4f)
    )

    val trend1Month = listOf(
        YieldPoint("11-02", 17650f, 118.0f),
        YieldPoint("11-06", 17980f, 330.0f),
        YieldPoint("11-10", 17820f, -160.0f),
        YieldPoint("11-14", 18360f, 540.0f),
        YieldPoint("11-18", 18790f, 430.0f),
        YieldPoint("11-22", 18640f, -150.0f),
        YieldPoint("11-26", 19285f, 645.0f),
        YieldPoint("12-01", 19986f, 701.0f)
    )
}

// ============================================================================
// 3. 格式化工具方法
// ============================================================================
private fun formatCurrency(amount: Double, showSign: Boolean = false): String {
    val absVal = kotlin.math.abs(amount)
    val formatted = String.format(Locale.US, "%,.2f", absVal)
    return when {
        showSign && amount > 0 -> "+¥$formatted"
        showSign && amount < 0 -> "-¥$formatted"
        amount < 0 -> "-¥$formatted"
        else -> "¥$formatted"
    }
}

private fun formatSignedNumber(amount: Double): String {
    val absVal = kotlin.math.abs(amount)
    val formatted = String.format(Locale.US, "%,.2f", absVal)
    return when {
        amount > 0 -> "+$formatted"
        amount < 0 -> "-$formatted"
        else -> formatted
    }
}

private fun formatPercent(rate: Double, showSign: Boolean = true): String {
    val absVal = kotlin.math.abs(rate)
    val formatted = String.format(Locale.US, "%.2f%%", absVal)
    return when {
        showSign && rate > 0 -> "+$formatted"
        showSign && rate < 0 -> "-$formatted"
        rate < 0 -> "-$formatted"
        else -> formatted
    }
}

// ============================================================================
// 4. 主页面 Composable
// ============================================================================
@Composable
fun WealthDashboardScreen() {
    var isAmountVisible by remember { mutableStateOf(true) }
    var selectedPeriod by remember { mutableStateOf(TrendPeriod.DAYS_7) }
    var selectedPointIndex by remember(selectedPeriod) {
        val points = if (selectedPeriod == TrendPeriod.DAYS_7) {
            WealthMockRepository.trend7Days
        } else {
            WealthMockRepository.trend1Month
        }
        mutableIntStateOf(points.lastIndex)
    }
    var selectedSliceIndex by remember { mutableIntStateOf(-1) }
    var sortField by remember { mutableStateOf(SortField.HOLDING_AMOUNT) }
    var sortDescending by remember { mutableStateOf(true) }
    var expandedProductId by remember { mutableStateOf<String?>(WealthMockRepository.holdings.first().id) }
    var activeQuickAction by remember { mutableStateOf<QuickActionType?>(null) }

    val sortedHoldings = remember(sortField, sortDescending) {
        val comparator = when (sortField) {
            SortField.HOLDING_AMOUNT -> compareBy<HoldingProduct> { it.holdingAmount }
            SortField.DAILY_PROFIT -> compareBy<HoldingProduct> { it.dailyProfit }
        }
        if (sortDescending) {
            WealthMockRepository.holdings.sortedWith(comparator.reversed())
        } else {
            WealthMockRepository.holdings.sortedWith(comparator)
        }
    }

    Scaffold(
        containerColor = WealthPalette.PageBackground,
        topBar = {
            DashboardTopBar()
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 模块 1：总资产核心卡片
            item(key = "hero_card") {
                TotalAssetsHeroCard(
                    totalAssets = WealthMockRepository.totalAssets,
                    yesterdayProfit = WealthMockRepository.yesterdayProfit,
                    cumulativeProfit = WealthMockRepository.cumulativeProfit,
                    cumulativeReturnRate = WealthMockRepository.cumulativeReturnRate,
                    isAmountVisible = isAmountVisible,
                    onToggleVisibility = { isAmountVisible = !isAmountVisible }
                )
            }

            // 模块 3（高频操作置中衔接主卡与图表，符合金融 App 动线）：快捷功能入口栏
            item(key = "quick_actions") {
                QuickActionsSection(
                    onActionClick = { action -> activeQuickAction = action }
                )
            }

            // 模块 2A：近7日/近1月收益走势折线图卡片
            item(key = "yield_trend_card") {
                val points = if (selectedPeriod == TrendPeriod.DAYS_7) {
                    WealthMockRepository.trend7Days
                } else {
                    WealthMockRepository.trend1Month
                }
                YieldTrendChartCard(
                    period = selectedPeriod,
                    points = points,
                    selectedIndex = selectedPointIndex.coerceIn(0, points.lastIndex),
                    isAmountVisible = isAmountVisible,
                    onPeriodChange = { selectedPeriod = it },
                    onPointSelect = { selectedPointIndex = it }
                )
            }

            // 模块 2B：资产分布环形比例图卡片
            item(key = "asset_allocation_card") {
                AssetAllocationDonutCard(
                    slices = WealthMockRepository.assetSlices,
                    totalAmount = WealthMockRepository.totalAssets,
                    selectedSliceIndex = selectedSliceIndex,
                    isAmountVisible = isAmountVisible,
                    onSelectSlice = { index ->
                        selectedSliceIndex = if (selectedSliceIndex == index) -1 else index
                    }
                )
            }

            // 模块 4：持仓产品列表标题与排序栏
            item(key = "holdings_header") {
                HoldingsSectionHeader(
                    holdingCount = sortedHoldings.size,
                    sortField = sortField,
                    sortDescending = sortDescending,
                    onSortFieldSelect = { clickedField ->
                        if (sortField == clickedField) {
                            sortDescending = !sortDescending
                        } else {
                            sortField = clickedField
                            sortDescending = true
                        }
                    }
                )
            }

            // 模块 4：持仓产品卡片列表
            items(
                items = sortedHoldings,
                key = { it.id }
            ) { product ->
                HoldingProductCard(
                    product = product,
                    isAmountVisible = isAmountVisible,
                    isExpanded = expandedProductId == product.id,
                    onCardClick = {
                        expandedProductId = if (expandedProductId == product.id) null else product.id
                    }
                )
            }

            // 底部安全提示注脚
            item(key = "security_footer") {
                DashboardFooterNote()
            }
        }
    }

    // 快捷入口真实交互反馈弹窗
    activeQuickAction?.let { action ->
        QuickActionFeedbackDialog(
            action = action,
            isAmountVisible = isAmountVisible,
            onDismiss = { activeQuickAction = null }
        )
    }
}

// ============================================================================
// 5. 顶部导航栏
// ============================================================================
@Composable
private fun DashboardTopBar() {
    Surface(
        color = WealthPalette.PageBackground,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "财富中心",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = WealthPalette.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "资产实时估值 · 数据更新至 14:10",
                    fontSize = 12.sp,
                    color = WealthPalette.TextMuted
                )
            }

            Surface(
                shape = CircleShape,
                color = WealthPalette.CardSurface,
                border = BorderStroke(1.dp, WealthPalette.BorderLight)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(WealthPalette.HeroGoldAccent)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "稳健进取型",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = WealthPalette.TextSecondary
                    )
                }
            }
        }
    }
}

// ============================================================================
// 6. 模块 1：总资产核心卡片（含明文/星号切换与涨跌色彩语义）
// ============================================================================
@Composable
private fun TotalAssetsHeroCard(
    totalAssets: Double,
    yesterdayProfit: Double,
    cumulativeProfit: Double,
    cumulativeReturnRate: Double,
    isAmountVisible: Boolean,
    onToggleVisibility: () -> Unit
) {
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(WealthPalette.HeroDarkStart, WealthPalette.HeroDarkEnd),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 500f)
                )
            )
    ) {
        // 背景装饰性金色微光光晕
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2AE8C684), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.18f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.88f, size.height * 0.18f),
                radius = size.width * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x223B82F6), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.95f),
                    radius = size.width * 0.45f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.95f),
                radius = size.width * 0.45f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            // 第一行：总资产标签 + 眼睛切换按钮 + 账户保障徽标
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggleVisibility
                        )
                        .padding(vertical = 2.dp, horizontal = 2.dp)
                ) {
                    Text(
                        text = "总资产 (元)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = WealthPalette.TextOnHeroSecondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    EyeVisibilityIcon(
                        isVisible = isAmountVisible,
                        tint = WealthPalette.TextOnHeroSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(WealthPalette.HeroGoldSoft)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "银行级存管保障",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = WealthPalette.HeroGoldAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 第二行：总资产大字号金额（AnimatedContent 平滑切换）
            AnimatedContent(
                targetState = isAmountVisible,
                transitionSpec = {
                    (fadeIn(tween(220)) togetherWith fadeOut(tween(160)))
                },
                label = "TotalAssetMaskAnimation"
            ) { visible ->
                Text(
                    text = if (visible) formatCurrency(totalAssets) else "¥ ****.**",
                    style = TabularTextStyle.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = WealthPalette.TextOnHeroPrimary,
                        letterSpacing = (-0.5).sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 第三行：半透明玻璃态收益概览栏（昨日收益 / 累计收益 / 累计收益率）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(WealthPalette.HeroGlassOverlay)
                    .border(1.dp, Color(0x1FFFFFFF), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroMetricItem(
                    label = "昨日收益(元)",
                    valueText = if (isAmountVisible) formatSignedNumber(yesterdayProfit) else "****",
                    isPositive = yesterdayProfit >= 0,
                    emphasizeColor = true,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(Color(0x26FFFFFF))
                )

                HeroMetricItem(
                    label = "累计收益(元)",
                    valueText = if (isAmountVisible) formatSignedNumber(cumulativeProfit) else "****",
                    isPositive = cumulativeProfit >= 0,
                    emphasizeColor = false,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(Color(0x26FFFFFF))
                )

                HeroMetricItem(
                    label = "累计收益率",
                    valueText = if (isAmountVisible) formatPercent(cumulativeReturnRate) else "**.**%",
                    isPositive = cumulativeReturnRate >= 0,
                    emphasizeColor = true,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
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
    emphasizeColor: Boolean,
    modifier: Modifier = Modifier
) {
    val valueColor = when {
        !emphasizeColor -> WealthPalette.TextOnHeroPrimary
        isPositive -> WealthPalette.GainOnHero
        else -> WealthPalette.LossOnHero
    }

    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = WealthPalette.TextOnHeroSecondary
        )
        Spacer(modifier = Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (emphasizeColor && !valueText.contains("*")) {
                TrendTriangleIndicator(
                    isUp = isPositive,
                    color = valueColor,
                    modifier = Modifier
                        .size(8.dp)
                        .padding(end = 2.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
            Text(
                text = valueText,
                style = TabularTextStyle.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = valueColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ============================================================================
// 7. 模块 3：快捷功能入口栏（转入、转出、定投计划、收益账单）
// ============================================================================
@Composable
private fun QuickActionsSection(
    onActionClick: (QuickActionType) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = WealthPalette.CardSurface,
        border = BorderStroke(1.dp, WealthPalette.BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickActionType.entries.forEach { action ->
                Column(
                    horizontalAlignment = Alignment.CenterAlignment,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onActionClick(action) }
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(action.bgTint)
                    ) {
                        QuickActionVectorIcon(
                            type = action,
                            tint = action.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = action.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WealthPalette.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = action.subtitle,
                        fontSize = 10.sp,
                        color = WealthPalette.TextMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private val Alignment.Companion.CenterAlignment: Alignment.Horizontal
    get() = CenterHorizontally

// ============================================================================
// 8. 模块 2A：收益走势折线图（Canvas 平滑曲线 + 渐变填充 + Tab 切换 + 点击检视）
// ============================================================================
@Composable
private fun YieldTrendChartCard(
    period: TrendPeriod,
    points: List<YieldPoint>,
    selectedIndex: Int,
    isAmountVisible: Boolean,
    onPeriodChange: (TrendPeriod) -> Unit,
    onPointSelect: (Int) -> Unit
) {
    val chartProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "ChartReveal"
    )

    val activePoint = points.getOrElse(selectedIndex) { points.last() }
    val periodDelta = points.last().cumulativeYield - points.first().cumulativeYield

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = WealthPalette.CardSurface,
        border = BorderStroke(1.dp, WealthPalette.BorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // 标题与周期分段切换器
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "累计收益走势",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = WealthPalette.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isAmountVisible) {
                            "${period.label}区间净增 +¥${String.format(Locale.US, "%,.2f", periodDelta)}"
                        } else {
                            "${period.label}区间净增 +¥****"
                        },
                        fontSize = 12.sp,
                        color = WealthPalette.GainRed,
                        fontWeight = FontWeight.Medium
                    )
                }

                PeriodSegmentedSwitch(
                    selectedPeriod = period,
                    onPeriodChange = onPeriodChange
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 选中点详情提示条
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WealthPalette.CardSubtleSurface)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(WealthPalette.GainRed)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${activePoint.dateLabel} 累计收益",
                        fontSize = 12.sp,
                        color = WealthPalette.TextSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAmountVisible) {
                            "¥${String.format(Locale.US, "%,.2f", activePoint.cumulativeYield)}"
                        } else {
                            "¥****"
                        },
                        style = TabularTextStyle.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = WealthPalette.TextPrimary
                        )
                    )
                }

                val isPointGain = activePoint.dailyDelta >= 0f
                Text(
                    text = if (isAmountVisible) {
                        "单日 ${formatSignedNumber(activePoint.dailyDelta.toDouble())}"
                    } else {
                        "单日 ****"
                    },
                    style = TabularTextStyle.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPointGain) WealthPalette.GainRed else WealthPalette.LossGreen
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Canvas 曲线折线图区域
            val minVal = (points.minOf { it.cumulativeYield } * 0.992f)
            val maxVal = (points.maxOf { it.cumulativeYield } * 1.006f)
            val range = (maxVal - minVal).coerceAtLeast(1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(points) {
                            detectTapGestures { tapOffset ->
                                if (points.size > 1) {
                                    val horizontalPadding = 12.dp.toPx()
                                    val usableWidth = (size.width - horizontalPadding * 2).coerceAtLeast(1f)
                                    val stepX = usableWidth / (points.size - 1)
                                    val rawIndex = ((tapOffset.x - horizontalPadding) / stepX).roundToInt()
                                    onPointSelect(rawIndex.coerceIn(0, points.lastIndex))
                                }
                            }
                        }
                ) {
                    val horizontalPad = 12.dp.toPx()
                    val topPad = 14.dp.toPx()
                    val bottomPad = 14.dp.toPx()
                    val chartWidth = size.width - horizontalPad * 2
                    val chartHeight = size.height - topPad - bottomPad

                    // 1. 绘制水平虚线参考网格线
                    val gridRows = 3
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    for (i in 0..gridRows) {
                        val y = topPad + chartHeight * (i.toFloat() / gridRows)
                        drawLine(
                            color = WealthPalette.BorderLight,
                            start = Offset(horizontalPad, y),
                            end = Offset(size.width - horizontalPad, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    if (points.size < 2) return@Canvas

                    // 2. 计算坐标节点
                    val stepX = chartWidth / (points.size - 1)
                    val coordinates = points.mapIndexed { index, pt ->
                        val normalizedY = (pt.cumulativeYield - minVal) / range
                        val x = horizontalPad + index * stepX
                        val y = topPad + chartHeight * (1f - normalizedY * chartProgress)
                        Offset(x, y)
                    }

                    // 3. 构建平滑三次贝塞尔曲线路径
                    val strokePath = Path().apply {
                        moveTo(coordinates.first().x, coordinates.first().y)
                        for (i in 0 until coordinates.lastIndex) {
                            val current = coordinates[i]
                            val next = coordinates[i + 1]
                            val controlX1 = current.x + (next.x - current.x) * 0.45f
                            val controlX2 = current.x + (next.x - current.x) * 0.55f
                            cubicTo(
                                controlX1, current.y,
                                controlX2, next.y,
                                next.x, next.y
                            )
                        }
                    }

                    // 4. 构建闭合底部渐变填充路径
                    val fillPath = Path().apply {
                        addPath(strokePath)
                        lineTo(coordinates.last().x, topPad + chartHeight)
                        lineTo(coordinates.first().x, topPad + chartHeight)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                WealthPalette.GainRed.copy(alpha = 0.24f),
                                WealthPalette.GainRed.copy(alpha = 0.05f),
                                Color.Transparent
                            ),
                            startY = topPad,
                            endY = topPad + chartHeight
                        )
                    )

                    // 5. 绘制主折线
                    drawPath(
                        path = strokePath,
                        color = WealthPalette.GainRed,
                        style = Stroke(
                            width = 2.8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // 6. 绘制选中节点的纵向指示线与高亮圆环
                    val clampedIdx = selectedIndex.coerceIn(0, coordinates.lastIndex)
                    val activeOffset = coordinates[clampedIdx]

                    drawLine(
                        color = WealthPalette.GainRed.copy(alpha = 0.35f),
                        start = Offset(activeOffset.x, topPad),
                        end = Offset(activeOffset.x, topPad + chartHeight),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = dashEffect
                    )

                    drawCircle(
                        color = WealthPalette.GainRed.copy(alpha = 0.18f),
                        radius = 10.dp.toPx(),
                        center = activeOffset
                    )
                    drawCircle(
                        color = WealthPalette.CardSurface,
                        radius = 5.5.dp.toPx(),
                        center = activeOffset
                    )
                    drawCircle(
                        color = WealthPalette.GainRed,
                        radius = 4.dp.toPx(),
                        center = activeOffset
                    )
                }
            }

            // 底部 X 轴日期刻度（轻触文字也可切换节点）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEachIndexed { index, pt ->
                    val isSelected = index == selectedIndex
                    Text(
                        text = pt.dateLabel,
                        style = TabularTextStyle.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) WealthPalette.GainRed else WealthPalette.TextMuted
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onPointSelect(index) }
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PeriodSegmentedSwitch(
    selectedPeriod: TrendPeriod,
    onPeriodChange: (TrendPeriod) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(WealthPalette.PageBackground)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrendPeriod.entries.forEach { item ->
            val selected = item == selectedPeriod
            val bgColor by animateColorAsState(
                targetValue = if (selected) WealthPalette.CardSurface else Color.Transparent,
                animationSpec = tween(200),
                label = "SegmentBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) WealthPalette.TextPrimary else WealthPalette.TextSecondary,
                animationSpec = tween(200),
                label = "SegmentText"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor)
                    .clickable { onPeriodChange(item) }
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor
                )
            }
        }
    }
}

// ============================================================================
// 9. 模块 2B：资产分布环形比例图（现金、固收、权益 + 扇区交互选中）
// ============================================================================
@Composable
private fun AssetAllocationDonutCard(
    slices: List<AssetSlice>,
    totalAmount: Double,
    selectedSliceIndex: Int,
    isAmountVisible: Boolean,
    onSelectSlice: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = WealthPalette.CardSurface,
        border = BorderStroke(1.dp, WealthPalette.BorderLight),
        modifier = Modifier.fillMaxWidth()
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
                    text = "资产配置分布",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = WealthPalette.TextPrimary
                )
                Text(
                    text = if (selectedSliceIndex >= 0) "点击扇区或条目取消聚焦" else "点击环形或右侧条目查看详情",
                    fontSize = 11.sp,
                    color = WealthPalette.TextMuted
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧：自定义 Canvas 环形比例图
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(148.dp)
                ) {
                    InteractiveDonutChart(
                        slices = slices,
                        totalAmount = totalAmount,
                        selectedSliceIndex = selectedSliceIndex,
                        onSliceTap = onSelectSlice,
                        modifier = Modifier.size(136.dp)
                    )

                    // 环形中心文字展示
                    val focusedSlice = slices.getOrNull(selectedSliceIndex)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = focusedSlice?.category ?: "稳健配置",
                            fontSize = 11.sp,
                            color = WealthPalette.TextSecondary,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val centerRatio = if (focusedSlice != null) {
                            (focusedSlice.amount / totalAmount) * 100.0
                        } else {
                            100.0
                        }
                        Text(
                            text = if (focusedSlice != null) {
                                String.format(Locale.US, "%.1f%%", centerRatio)
                            } else {
                                "3大类别"
                            },
                            style = TabularTextStyle.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = focusedSlice?.color ?: WealthPalette.TextPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(18.dp))

                // 右侧：资产类别比例图例与金额列表
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    slices.forEachIndexed { index, slice ->
                        val ratio = (slice.amount / totalAmount) * 100.0
                        val isSelected = selectedSliceIndex == index
                        val rowBg by animateColorAsState(
                            targetValue = if (isSelected) slice.color.copy(alpha = 0.10f) else WealthPalette.CardSubtleSurface,
                            animationSpec = tween(180),
                            label = "SliceLegendBg"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(rowBg)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) slice.color.copy(alpha = 0.45f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectSlice(index) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(slice.color)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = slice.category,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = WealthPalette.TextPrimary
                                    )
                                }

                                Text(
                                    text = String.format(Locale.US, "%.1f%%", ratio),
                                    style = TabularTextStyle.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = slice.color
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = if (isAmountVisible) formatCurrency(slice.amount) else "¥ ****.**",
                                style = TabularTextStyle.copy(
                                    fontSize = 12.sp,
                                    color = WealthPalette.TextSecondary
                                ),
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        }
                    }
                }
            }

            // 底部选中项策略解读条
            val selectedSlice = slices.getOrNull(selectedSliceIndex)
            AnimatedVisibility(
                visible = selectedSlice != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                if (selectedSlice != null) {
                    Row(
                        modifier = Modifier
                            .padding(top = 14.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(selectedSlice.color.copy(alpha = 0.08f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(selectedSlice.color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${selectedSlice.category}：${selectedSlice.description}",
                            fontSize = 12.sp,
                            color = WealthPalette.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveDonutChart(
    slices: List<AssetSlice>,
    totalAmount: Double,
    selectedSliceIndex: Int,
    onSliceTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sweepSpaces = remember(slices, totalAmount) {
        val gapDegrees = 4f
        val totalGap = gapDegrees * slices.size
        val availableDegrees = 360f - totalGap
        var currentStart = -90f
        slices.map { slice ->
            val sweep = ((slice.amount / totalAmount).toFloat()) * availableDegrees
            val range = currentStart to sweep
            currentStart += sweep + gapDegrees
            range
        }
    }

    Canvas(
        modifier = modifier.pointerInput(slices) {
            detectTapGestures { offset ->
                val center = Offset(size.width / 2f, size.height / 2f)
                val dx = offset.x - center.x
                val dy = offset.y - center.y
                val dist = hypot(dx, dy)
                val outerRadius = size.minDimension / 2f
                val innerRadius = outerRadius * 0.52f

                if (dist in innerRadius..(outerRadius * 1.12f)) {
                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                    if (angle < -90f) angle += 360f
                    val hitIndex = sweepSpaces.indexOfFirst { (start, sweep) ->
                        angle >= start && angle <= (start + sweep + 4f)
                    }
                    if (hitIndex >= 0) {
                        onSliceTap(hitIndex)
                    }
                }
            }
        }
    ) {
        val baseStroke = 20.dp.toPx()
        val activeStroke = 25.dp.toPx()
        val inset = activeStroke / 2f + 4.dp.toPx()
        val arcDiameter = size.minDimension - inset * 2

        slices.forEachIndexed { index, slice ->
            val (startAngle, sweepAngle) = sweepSpaces[index]
            val isSelected = selectedSliceIndex == index
            val isDimmed = selectedSliceIndex >= 0 && !isSelected

            val strokeWidth = if (isSelected) activeStroke else baseStroke
            val midAngleRad = Math.toRadians((startAngle + sweepAngle / 2f).toDouble())
            val shift = if (isSelected) 3.dp.toPx() else 0f
            val topLeft = Offset(
                x = inset + (cos(midAngleRad) * shift).toFloat(),
                y = inset + (sin(midAngleRad) * shift).toFloat()
            )

            drawArc(
                color = if (isDimmed) slice.color.copy(alpha = 0.35f) else slice.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcDiameter, arcDiameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
        }
    }
}

// ============================================================================
// 10. 模块 4：持仓产品列表（支持按收益/金额排序切换 + 展开详情）
// ============================================================================
@Composable
private fun HoldingsSectionHeader(
    holdingCount: Int,
    sortField: SortField,
    sortDescending: Boolean,
    onSortFieldSelect: (SortField) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "我的持仓",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = WealthPalette.TextPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(WealthPalette.BrandBlueSoft)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "$holdingCount 支",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WealthPalette.BrandBlue
                )
            }
        }

        // 排序切换芯片组
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SortField.entries.forEach { field ->
                val isSelected = sortField == field
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) WealthPalette.TextPrimary else WealthPalette.CardSurface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) WealthPalette.TextPrimary else WealthPalette.BorderLight
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSortFieldSelect(field) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = field.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) Color.White else WealthPalette.TextSecondary
                        )
                        if (isSelected) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (sortDescending) "↓" else "↑",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = WealthPalette.HeroGoldAccent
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
    isAmountVisible: Boolean,
    isExpanded: Boolean,
    onCardClick: () -> Unit
) {
    val isGain = product.dailyProfit >= 0.0
    val profitColor = if (isGain) WealthPalette.GainRed else WealthPalette.LossGreen
    val ratePositive = product.returnRatePercent >= 0.0
    val rateColor = if (ratePositive) WealthPalette.GainRed else WealthPalette.LossGreen

    val (riskTextColor, riskBgColor) = when (product.riskLevel) {
        1 -> Color(0xFF05A66A) to Color(0xFFE6F7F0)
        2 -> Color(0xFF2B65F6) to Color(0xFFEBF1FF)
        3 -> Color(0xFFD98A26) to Color(0xFFFFF4E5)
        else -> Color(0xFFE53935) to Color(0xFFFFEBEB)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = WealthPalette.CardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isExpanded) WealthPalette.BrandBlue.copy(alpha = 0.35f) else WealthPalette.BorderLight
        ),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 第一行：产品名称 + 风险等级标签
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = product.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WealthPalette.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TagBadge(
                        text = product.categoryTag,
                        textColor = WealthPalette.TextSecondary,
                        bgColor = WealthPalette.CardSubtleSurface
                    )
                    TagBadge(
                        text = product.riskTag,
                        textColor = riskTextColor,
                        bgColor = riskBgColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 第二行：三列核心财务指标（持有金额 / 最新日收益 / 持有收益率）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // 持有金额
                Column(modifier = Modifier.weight(1.25f)) {
                    Text(
                        text = "持有金额(元)",
                        fontSize = 11.sp,
                        color = WealthPalette.TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAmountVisible) {
                            String.format(Locale.US, "%,.2f", product.holdingAmount)
                        } else {
                            "****.**"
                        },
                        style = TabularTextStyle.copy(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = WealthPalette.TextPrimary
                        )
                    )
                }

                // 最新日收益
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "最新日收益",
                        fontSize = 11.sp,
                        color = WealthPalette.TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isAmountVisible) formatSignedNumber(product.dailyProfit) else "****",
                        style = TabularTextStyle.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = profitColor
                        )
                    )
                }

                // 持有收益率
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(0.95f)
                ) {
                    Text(
                        text = "持有收益率",
                        fontSize = 11.sp,
                        color = WealthPalette.TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (ratePositive) WealthPalette.GainRedBg else WealthPalette.LossGreenBg)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isAmountVisible) formatPercent(product.returnRatePercent) else "**%",
                            style = TabularTextStyle.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = rateColor
                            )
                        )
                    }
                }
            }

            // 展开态附加信息：持仓天数与交易规则
            if (isExpanded) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(thickness = 1.dp, color = WealthPalette.BorderLight)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "已陪伴 ${product.holdingDays} 天 · ${product.lockRule}",
                        fontSize = 12.sp,
                        color = WealthPalette.TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "收起 ▲",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = WealthPalette.BrandBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun TagBadge(
    text: String,
    textColor: Color,
    bgColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}

// ============================================================================
// 11. 快捷操作弹窗与底部合规提示
// ============================================================================
@Composable
private fun QuickActionFeedbackDialog(
    action: QuickActionType,
    isAmountVisible: Boolean,
    onDismiss: () -> Unit
) {
    val detailText = when (action) {
        QuickActionType.DEPOSIT ->
            "当前可用活期余额充足，支持绑定银行卡大额转入「朝朝宝」或直接申购精选理财产品。"
        QuickActionType.WITHDRAW ->
            if (isAmountVisible) {
                "当前可快速转出额度 ¥68,500.00，实时赎回至尾号 8826 储蓄卡免手续费。"
            } else {
                "当前可快速转出额度 ¥****.**，实时赎回至尾号 8826 储蓄卡免手续费。"
            }
        QuickActionType.AUTO_INVEST ->
            "您当前共有 2 项执行中的智能定投计划，下一期将于本周四 15:00 前自动扣款 ¥1,500.00。"
        QuickActionType.STATEMENT ->
            if (isAmountVisible) {
                "2026年11月已结转理财收益 +¥1,842.60，跑赢 88.6% 同类型稳健投资者。"
            } else {
                "2026年11月收益账单已生成，解除金额隐藏后可查看详细收支金额。"
            }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WealthPalette.CardSurface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(action.bgTint)
                ) {
                    QuickActionVectorIcon(
                        type = action,
                        tint = action.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = action.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = WealthPalette.TextPrimary
                )
            }
        },
        text = {
            Text(
                text = detailText,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = WealthPalette.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "我知道了",
                    fontWeight = FontWeight.SemiBold,
                    color = action.accentColor
                )
            }
        }
    )
}

@Composable
private fun DashboardFooterNote() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = "基金与理财非存款，产品过往业绩不预示其未来表现",
            fontSize = 11.sp,
            color = WealthPalette.TextMuted
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "市场有风险 · 投资需谨慎",
            fontSize = 11.sp,
            color = WealthPalette.TextMuted.copy(alpha = 0.8f)
        )
    }
}

// ============================================================================
// 12. 零外部依赖矢量绘制图标集（Canvas 原生绘制，确保 100% 独立编译与高清质感）
// ============================================================================
@Composable
private fun EyeVisibilityIcon(
    isVisible: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 1.6.dp.toPx()
        val w = size.width
        val h = size.height
        val eyePath = Path().apply {
            moveTo(w * 0.08f, h * 0.5f)
            quadraticTo(w * 0.5f, h * 0.14f, w * 0.92f, h * 0.5f)
            quadraticTo(w * 0.5f, h * 0.86f, w * 0.08f, h * 0.5f)
            close()
        }
        drawPath(
            path = eyePath,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        if (isVisible) {
            drawCircle(
                color = tint,
                radius = w * 0.14f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = stroke)
            )
        } else {
            drawLine(
                color = tint,
                start = Offset(w * 0.18f, h * 0.82f),
                end = Offset(w * 0.82f, h * 0.18f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun TrendTriangleIndicator(
    isUp: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            if (isUp) {
                moveTo(size.width * 0.5f, size.height * 0.15f)
                lineTo(size.width * 0.92f, size.height * 0.85f)
                lineTo(size.width * 0.08f, size.height * 0.85f)
            } else {
                moveTo(size.width * 0.08f, size.height * 0.15f)
                lineTo(size.width * 0.92f, size.height * 0.15f)
                lineTo(size.width * 0.5f, size.height * 0.85f)
            }
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
private fun QuickActionVectorIcon(
    type: QuickActionType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        when (type) {
            QuickActionType.DEPOSIT -> drawDepositIcon(tint, stroke)
            QuickActionType.WITHDRAW -> drawWithdrawIcon(tint, stroke)
            QuickActionType.AUTO_INVEST -> drawAutoInvestIcon(tint, stroke)
            QuickActionType.STATEMENT -> drawStatementIcon(tint, stroke)
        }
    }
}

private fun DrawScope.drawDepositIcon(tint: Color, stroke: Float) {
    val w = size.width
    val h = size.height
    // 底部卡槽托盘
    val tray = Path().apply {
        moveTo(w * 0.16f, h * 0.62f)
        lineTo(w * 0.16f, h * 0.84f)
        lineTo(w * 0.84f, h * 0.84f)
        lineTo(w * 0.84f, h * 0.62f)
    }
    drawPath(tray, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // 向下转入箭头
    drawLine(
        color = tint,
        start = Offset(w * 0.5f, h * 0.14f),
        end = Offset(w * 0.5f, h * 0.64f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    val arrow = Path().apply {
        moveTo(w * 0.32f, h * 0.46f)
        lineTo(w * 0.5f, h * 0.65f)
        lineTo(w * 0.68f, h * 0.46f)
    }
    drawPath(arrow, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawWithdrawIcon(tint: Color, stroke: Float) {
    val w = size.width
    val h = size.height
    val tray = Path().apply {
        moveTo(w * 0.16f, h * 0.62f)
        lineTo(w * 0.16f, h * 0.84f)
        lineTo(w * 0.84f, h * 0.84f)
        lineTo(w * 0.84f, h * 0.62f)
    }
    drawPath(tray, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // 向上转出箭头
    drawLine(
        color = tint,
        start = Offset(w * 0.5f, h * 0.64f),
        end = Offset(w * 0.5f, h * 0.16f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    val arrow = Path().apply {
        moveTo(w * 0.32f, h * 0.34f)
        lineTo(w * 0.5f, h * 0.15f)
        lineTo(w * 0.68f, h * 0.34f)
    }
    drawPath(arrow, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawAutoInvestIcon(tint: Color, stroke: Float) {
    val w = size.width
    val h = size.height
    // 循环定投圆弧与时钟指针
    drawArc(
        color = tint,
        startAngle = -45f,
        sweepAngle = 295f,
        useCenter = false,
        topLeft = Offset(w * 0.14f, h * 0.14f),
        size = Size(w * 0.72f, h * 0.72f),
        style = Stroke(width = stroke, cap = StrokeCap.Round)
    )
    val clockHand = Path().apply {
        moveTo(w * 0.5f, h * 0.30f)
        lineTo(w * 0.5f, h * 0.52f)
        lineTo(w * 0.66f, h * 0.60f)
    }
    drawPath(clockHand, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawStatementIcon(tint: Color, stroke: Float) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        color = tint,
        topLeft = Offset(w * 0.20f, h * 0.12f),
        size = Size(w * 0.60f, h * 0.76f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        style = Stroke(width = stroke)
    )
    drawLine(
        color = tint,
        start = Offset(w * 0.34f, h * 0.36f),
        end = Offset(w * 0.66f, h * 0.36f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = tint,
        start = Offset(w * 0.34f, h * 0.54f),
        end = Offset(w * 0.66f, h * 0.54f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
    drawLine(
        color = tint,
        start = Offset(w * 0.34f, h * 0.70f),
        end = Offset(w * 0.52f, h * 0.70f),
        strokeWidth = stroke,
        cap = StrokeCap.Round
    )
}

// ============================================================================
// 13. Android Studio 完整页面预览
// ============================================================================
@Preview(
    name = "个人资产与理财收益仪表盘",
    showBackground = true,
    showSystemUi = true,
    device = "spec:width=412dp,height=915dp,dpi=420"
)
@Composable
fun WealthDashboardScreenPreview() {
    MaterialTheme {
        WealthDashboardScreen()
    }
}
```