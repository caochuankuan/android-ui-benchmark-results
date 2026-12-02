### 设计思路
页面采用金融仪表盘常见的深蓝渐变头图与白色圆角内容卡片组合，通过层级清晰的数字排版突出总资产、收益与持仓风险信息。走势图表使用平滑折线、渐变填充和浮动指标强化趋势感，环形资产配置图以低饱和度高辨识颜色区分现金、固收与权益。交互上使用 Compose 状态驱动明文脱敏、周期切换、排序切换，并通过动画颜色、滑动指示器和卡片入场提升精致度。整体遵循 16dp 页面边距、18~24dp 卡片圆角、统一灰度文本与语义化涨跌色规范。

```kotlin
package com.example.assetdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import kotlin.math.abs

private val DeepNavy = Color(0xFF0B1B3A)
private val Navy = Color(0xFF122A5C)
private val Blue = Color(0xFF3E7BFA)
private val SoftBlue = Color(0xFFEAF1FF)
private val Cyan = Color(0xFF39C6D1)
private val Gold = Color(0xFFFFB545)
private val UpRed = Color(0xFFF0525A)
private val DownGreen = Color(0xFF18A058)
private val TextPrimary = Color(0xFF141C2F)
private val TextSecondary = Color(0xFF667085)
private val TextTertiary = Color(0xFF98A2B3)
private val DividerColor = Color(0xFFEEF1F6)
private val SurfaceWhite = Color(0xFFFFFFFF)
private val PageBackground = Color(0xFFF5F7FB)
private val CashColor = Color(0xFF39C6D1)
private val FixedColor = Color(0xFF5B8CFF)
private val EquityColor = Color(0xFFFFB545)
private val ChartGrid = Color(0x140B1B3A)

private enum class TrendPeriod(val label: String) {
    SEVEN_DAYS("近7日"),
    ONE_MONTH("近1月")
}

private enum class SortType(val label: String) {
    PROFIT("收益"),
    AMOUNT("金额")
}

private data class TrendPoint(
    val label: String,
    val value: Float
)

private data class AssetAllocation(
    val name: String,
    val amount: Double,
    val ratio: Float,
    val color: Color
)

private data class HoldingProduct(
    val id: String,
    val name: String,
    val type: String,
    val riskTag: String,
    val riskColor: Color,
    val riskBackground: Color,
    val amount: Double,
    val dailyProfit: Double,
    val dailyRate: Double
)

private data class QuickAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val background: Color
)

private val sevenDayTrend = listOf(
    TrendPoint("一", 128f),
    TrendPoint("二", 96f),
    TrendPoint("三", 156f),
    TrendPoint("四", 132f),
    TrendPoint("五", 188f),
    TrendPoint("六", 216f),
    TrendPoint("日", 236.52f)
)

private val oneMonthTrend = listOf(
    TrendPoint("1", 42f),
    TrendPoint("2", 58f),
    TrendPoint("3", 36f),
    TrendPoint("4", 66f),
    TrendPoint("5", 82f),
    TrendPoint("6", 74f),
    TrendPoint("7", 96f),
    TrendPoint("8", 112f),
    TrendPoint("9", 88f),
    TrendPoint("10", 104f),
    TrendPoint("11", 126f),
    TrendPoint("12", 118f),
    TrendPoint("13", 142f),
    TrendPoint("14", 136f),
    TrendPoint("15", 158f),
    TrendPoint("16", 146f),
    TrendPoint("17", 172f),
    TrendPoint("18", 166f),
    TrendPoint("19", 184f),
    TrendPoint("20", 176f),
    TrendPoint("21", 198f),
    TrendPoint("22", 214f),
    TrendPoint("23", 192f),
    TrendPoint("24", 206f),
    TrendPoint("25", 226f),
    TrendPoint("26", 218f),
    TrendPoint("27", 238f),
    TrendPoint("28", 229f),
    TrendPoint("29", 232f),
    TrendPoint("30", 236.52f)
)

private val allocations = listOf(
    AssetAllocation("现金", 12860.00, 0.18f, CashColor),
    AssetAllocation("固收", 39420.80, 0.55f, FixedColor),
    AssetAllocation("权益", 19325.46, 0.27f, EquityColor)
)

private val holdingProducts = listOf(
    HoldingProduct(
        id = "cash",
        name = "稳享现金管理组合",
        type = "现金管理",
        riskTag = "R1 低风险",
        riskColor = Color(0xFF087443),
        riskBackground = Color(0xFFE8F7EF),
        amount = 12860.00,
        dailyProfit = 3.86,
        dailyRate = 1.72
    ),
    HoldingProduct(
        id = "fixed",
        name = "安盈纯债一年持有",
        type = "固定收益",
        riskTag = "R2 中低风险",
        riskColor = Color(0xFF175CD3),
        riskBackground = Color(0xFFEAF1FF),
        amount = 39420.80,
        dailyProfit = 28.42,
        dailyRate = 3.85
    ),
    HoldingProduct(
        id = "index",
        name = "沪深300指数增强",
        type = "权益基金",
        riskTag = "R4 中高风险",
        riskColor = Color(0xFFB54708),
        riskBackground = Color(0xFFFFF4E8),
        amount = 12642.33,
        dailyProfit = -12.75,
        dailyRate = -0.86
    ),
    HoldingProduct(
        id = "pension",
        name = "悦享养老目标日期2045",
        type = "养老目标",
        riskTag = "R3 中风险",
        riskColor = Color(0xFF444CE7),
        riskBackground = Color(0xFFEEF0FF),
        amount = 6683.13,
        dailyProfit = 17.25,
        dailyRate = 1.24
    )
)

private val quickActions = listOf(
    QuickAction("转入", "充值加仓", Icons.Filled.Add, Blue, SoftBlue),
    QuickAction("转出", "快速到账", Icons.Filled.ArrowUpward, Cyan, Color(0xFFE7FAFB)),
    QuickAction("定投计划", "自动投资", Icons.Filled.CalendarMonth, Gold, Color(0xFFFFF6E8)),
    QuickAction("收益账单", "明细复盘", Icons.Filled.ReceiptLong, Color(0xFF8B7CF6), Color(0xFFF1EEFF))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AssetDashboardPage()
        }
    }
}

@Composable
fun AssetDashboardPage() {
    var amountVisible by remember { mutableStateOf(true) }
    var selectedPeriod by remember { mutableStateOf(TrendPeriod.SEVEN_DAYS) }
    var sortType by remember { mutableStateOf(SortType.PROFIT) }
    var sortAscending by remember { mutableStateOf(false) }

    val trendData = when (selectedPeriod) {
        TrendPeriod.SEVEN_DAYS -> sevenDayTrend
        TrendPeriod.ONE_MONTH -> oneMonthTrend
    }

    val sortedProducts = remember(sortType, sortAscending) {
        when (sortType) {
            SortType.PROFIT -> {
                if (sortAscending) {
                    holdingProducts.sortedBy { it.dailyProfit }
                } else {
                    holdingProducts.sortedByDescending { it.dailyProfit }
                }
            }
            SortType.AMOUNT -> {
                if (sortAscending) {
                    holdingProducts.sortedBy { it.amount }
                } else {
                    holdingProducts.sortedByDescending { it.amount }
                }
            }
        }
    }

    val totalAssets = 71606.26
    val yesterdayProfit = 236.52
    val accumulatedRate = 8.62

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(DeepNavy, Navy, Color(0xFF1C3F7F))
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = WindowInsets.statusBars.asPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                DashboardTopBar()
            }
            item {
                TotalAssetCard(
                    totalAssets = totalAssets,
                    yesterdayProfit = yesterdayProfit,
                    accumulatedRate = accumulatedRate,
                    amountVisible = amountVisible,
                    onVisibilityClick = { amountVisible = !amountVisible }
                )
            }
            item {
                QuickActionBar(actions = quickActions)
            }
            item {
                TrendChartCard(
                    selectedPeriod = selectedPeriod,
                    periodData = trendData,
                    onPeriodSelected = { selectedPeriod = it }
                )
            }
            item {
                AssetAllocationCard(allocations = allocations)
            }
            item {
                HoldingHeader(
                    sortType = sortType,
                    sortAscending = sortAscending,
                    onSortTypeClick = { type ->
                        if (sortType == type) {
                            sortAscending = !sortAscending
                        } else {
                            sortType = type
                            sortAscending = false
                        }
                    }
                )
            }
            items(sortedProducts, key = { it.id }) { product ->
                HoldingProductCard(product = product)
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DashboardTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "早上好，林先生",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "资产概览 · 2025年10月18日",
                color = Color(0xCCFFFFFF),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0x1FFFFFFF))
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MoreHoriz,
                contentDescription = "更多",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun TotalAssetCard(
    totalAssets: Double,
    yesterdayProfit: Double,
    accumulatedRate: Double,
    amountVisible: Boolean,
    onVisibilityClick: () -> Unit
) {
    val amountFormat = DecimalFormat("#,##0.00")
    val rateFormat = DecimalFormat("0.00")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "总资产(元)",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (amountVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = if (amountVisible) "隐藏金额" else "显示金额",
                    tint = TextTertiary,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onVisibilityClick)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (amount