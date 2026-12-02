## 设计思路

配色上以「雾白底 + 纯白卡片 + 靛蓝渐变主视觉」为骨架，正收益固定用翡翠绿 `#12B76A`、负收益固定用珊瑚红 `#EF5350`，形成一望即知的正负语义；所有卡片统一 24dp 圆角、18dp 内边距，以「大圆角 + 大留白 + 轻阴影」营造轻盈的呼吸感。总资产卡用深靛蓝→紫罗兰对角渐变 + Canvas 装饰光斑，成为视觉锚点，眼睛图标用 Canvas 手绘路径 + 斜线进度动画，避免依赖扩展图标库。图表全部基于 Canvas 自绘：折线用三次贝塞尔平滑并配垂直渐变填充，配合 `Animatable` 做「从左向右展开」的入场动画；环形图用 `drawArc` 描边并按周期 Tab 联动扫掠动画，紧凑排布信息。持仓排序用 `animateColorAsState` 做胶囊选中态渐变切换，风险标签按等级映射三套柔和色板，让高密度金融数据依然有呼吸感与秩序感。

```kotlin
package com.example.assetdashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

// ----------------------------------------------------------------------------
// 配色常量
// ----------------------------------------------------------------------------

object AppColors {
    val Background = Color(0xFFF4F5FA)
    val Surface = Color(0xFFFFFFFF)

    val Primary = Color(0xFF4F46E5)
    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF6B7280)
    val TextTertiary = Color(0xFF9CA3AF)
    val Divider = Color(0xFFF0F1F6)
    val Track = Color(0xFFF2F3F9)

    val Positive = Color(0xFF12B76A)
    val Negative = Color(0xFFEF5350)

    val Cash = Color(0xFF4C6FFF)
    val Fixed = Color(0xFF8B5CF6)
    val Equity = Color(0xFFF59E0B)
}

// ----------------------------------------------------------------------------
// 数据模型
// ----------------------------------------------------------------------------

enum class RiskLevel { LOW, MID_HIGH, HIGH }

enum class SortMode(val label: String) {
    BY_PROFIT("按收益"),
    BY_AMOUNT("按金额")
}

enum class ChartPeriod(val label: String) {
    WEEK("近 7 日"),
    MONTH("近 1 月")
}

@Immutable
data class Holding(
    val id: String,
    val name: String,
    val category: String,
    val riskLabel: String,
    val riskLevel: RiskLevel,
    val amount: Double,
    val dailyProfit: Double,
    val rate: Double,
    val accent: Color
)

@Immutable
data class DistributionItem(
    val label: String,
    val amount: Double,
    val color: Color
)

@Immutable
data class PeriodData(
    val points: List<Float>,
    val labels: List<String>,
    val totalProfit: Double,
    val totalRate: Double
)

object MockData {
    const val TOTAL_ASSET: Double = 202750.00
    const val YESTERDAY_PROFIT: Double = 46.95
    const val TOTAL_PROFIT_RATE: Double = 6.82

    val distribution: List<DistributionItem> = listOf(
        DistributionItem("现金", 52350.00, AppColors.Cash),
        DistributionItem("固收", 82000.00, AppColors.Fixed),
        DistributionItem("权益", 68400.00, AppColors.Equity)
    )

    val holdings: List<Holding> = listOf(
        Holding(
            id = "h1",
            name = "稳健增利 90 天",
            category = "固收",
            riskLabel = "低风险",
            riskLevel = RiskLevel.LOW,
            amount = 82000.00,
            dailyProfit = 12.40,
            rate = 3.62,
            accent = AppColors.Fixed
        ),
        Holding(
            id = "h2",
            name = "货币宝现金管理",
            category = "现金",
            riskLabel = "低风险",
            riskLevel = RiskLevel.LOW,
            amount = 35500.00,
            dailyProfit = 2.15,
            rate = 1.85,
            accent = AppColors.Cash
        ),
        Holding(
            id = "h3",
            name = "沪深 300 指数增强",
            category = "权益",
            riskLabel = "中高风险",
            riskLevel = RiskLevel.MID_HIGH,
            amount = 46800.00,
            dailyProfit = -26.30,
            rate = -4.28,
            accent = AppColors.Equity
        ),
        Holding(
            id = "h4",
            name = "全球科技精选 QDII",
            category = "权益",
            riskLabel = "高风险",
            riskLevel = RiskLevel.HIGH,
            amount = 21600.00,
            dailyProfit = 58.70,
            rate = 12.15,
            accent = Color(0xFFEF5B7B)
        )
    )

    val weekData: PeriodData = PeriodData(
        points = listOf(62f, 88f, -21f, 145f, 92f, -18f, 176f),
        labels = listOf("6/24", "6/25", "6/26", "6/27", "6/28", "6/29", "今天"),
        totalProfit = 524.37,
        totalRate = 0.26
    )

    val monthData: PeriodData = PeriodData(
        points = listOf(
            42f, 68f, 55f, 96f, 120f, 88f, 132f, 165f, 140f, 188f,
            205f, 172f, 220f, 246f, 210f, 265f, 288f, 252f, 298f, 330f,
            305f, 348f, 372f, 340f, 386f, 402f, 378f, 420f, 445f, 468f
        ),
        labels = listOf("6/1", "6/8", "6/15", "6/22", "今天"),
        totalProfit = 2318.40,
        totalRate = 1.16
    )
}

// ----------------------------------------------------------------------------
// 格式化工具
// ----------------------------------------------------------------------------

private fun formatMoney(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    formatter.minimumFractionDigits = 2
    formatter.maximumFractionDigits = 2
    return formatter.format(value)
}

private fun signedMoney(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    return sign + formatMoney(abs(value))
}

private fun signedPercent(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    return sign + String.format(Locale.US, "%.2f", abs(value)) + "%"
}

// ----------------------------------------------------------------------------
// 主页面
// ----------------------------------------------------------------------------

@Composable
fun AssetDashboardScreen() {
    var amountVisible by remember { mutableStateOf(true) }
    var period by remember { mutableStateOf(ChartPeriod.WEEK) }
    var sortMode by remember { mutableStateOf(SortMode.BY_PROFIT) }

    val sortedHoldings = remember(sortMode) {
        when (sortMode) {
            SortMode.BY_PROFIT -> MockData.holdings.sortedByDescending { it.dailyProfit }
            SortMode.BY_AMOUNT -> MockData.holdings.sortedByDescending { it.amount }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        DashboardTopBar()
        Spacer(Modifier.height(18.dp))
        TotalAssetCard(
            visible = amountVisible,
            onToggleVisible = { amountVisible = !amountVisible }
        )
        Spacer(Modifier.height(16.dp))
        TrendCard(period = period, onPeriodChange = { period = it })
        Spacer(Modifier.height(16.dp))
        DistributionCard()
        Spacer(Modifier.height(16.dp))
        QuickActionsCard()
        Spacer(Modifier.height(16.dp))
        HoldingsCard(
            holdings = sortedHoldings,
            sortMode = sortMode,
            onSortChange = { sortMode = it }
        )
        Spacer(Modifier.height(30.dp))
    }
}

// ----------------------------------------------------------------------------
// 顶部栏
// ----------------------------------------------------------------------------

@Composable
private fun DashboardTopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "下午好，Alex",
                fontSize = 13.sp,
                color = AppColors.TextSecondary
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "我的资产",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(AppColors.Surface)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "通知",
                tint = AppColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 9.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(AppColors.Negative)
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 通用卡片容器
// ----------------------------------------------------------------------------

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                clip = false,
                ambientColor = Color(0x0A2A3A76),
                spotColor = Color(0x142A3A76)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(AppColors.Surface)
            .padding(horizontal = 18.dp, vertical = 18.dp),
        content = content
    )
}

// ----------------------------------------------------------------------------
// 1. 总资产核心卡片
// ----------------------------------------------------------------------------

@Composable
private fun TotalAssetCard(
    visible: Boolean,
    onToggleVisible: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2E3A8C), Color(0xFF5B4BE8))
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.94f, -size.height * 0.12f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.04f, size.height * 1.08f)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "总资产（元）",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 13.sp
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable { onToggleVisible() },
                    contentAlignment = Alignment.Center
                ) {
                    EyeIcon(
                        visible = visible,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = visible,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(220)) +
                        slideInVertically(animationSpec = tween(220)) { it / 4 })
                        .togetherWith(
                            fadeOut(animationSpec = tween(140)) +
                                slideOutVertically(animationSpec = tween(140)) { -it / 4 }
                        )
                },
                label = "assetAmount"
            ) { isVisible ->
                Text(
                    text = if (isVisible) formatMoney(MockData.TOTAL_ASSET) else "******",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                ProfitMetric(
                    label = "昨日收益",
                    value = signedMoney(MockData.YESTERDAY_PROFIT),
                    positive = MockData.YESTERDAY_PROFIT >= 0,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(Color.White.copy(alpha = 0.18f))
                )
                Spacer(Modifier.width(18.dp))
                ProfitMetric(
                    label = "累计收益率",
                    value = signedPercent(MockData.TOTAL_PROFIT_RATE),
                    positive = MockData.TOTAL_PROFIT_RATE >= 0,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfitMetric(
    label: String,
    value: String,
    positive: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (positive) Color(0xFF4ADE80) else Color(0xFFFF8A8A)
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 11.5.sp
        )
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = value,
                color = accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun EyeIcon(
    visible: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val slashProgress by animateFloatAsState(
        targetValue = if (visible) 0f else 1f,
        animationSpec = tween(durationMillis = 220),
        label = "eyeSlash"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val bulge = h * 0.55f
        val strokeWidth = 1.6.dp.toPx()

        val eyePath = Path().apply {
            moveTo(w * 0.06f, cy)
            quadraticBezierTo(w / 2f, cy - bulge, w * 0.94f, cy)
            quadraticBezierTo(w / 2f, cy + bulge, w * 0.06f, cy)
            close()
        }
        drawPath(
            path = eyePath,
            color = tint,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        drawCircle(
            color = tint,
            radius = h * 0.15f,
            center = Offset(w / 2f, cy)
        )

        if (slashProgress > 0.01f) {
            val startX = w * 0.08f
            val startY = h * 0.10f
            val endX = startX + (w * 0.84f) * slashProgress
            val endY = startY + (h * 0.80f) * slashProgress
            drawLine(
                color = tint,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 2-A. 收益走势折线图
// ----------------------------------------------------------------------------

@Composable
private fun TrendCard(
    period: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit
) {
    val data = remember(period) {
        if (period == ChartPeriod.WEEK) MockData.weekData else MockData.monthData
    }
    val accent = if (data.totalProfit >= 0) AppColors.Positive else AppColors.Negative

    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "收益走势",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Spacer(Modifier.weight(1f))
            PeriodTabs(
                period = period,
                onPeriodChange = onPeriodChange,
                modifier = Modifier
                    .width(150.dp)
                    .height(32.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = signedMoney(data.totalProfit),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = signedPercent(data.totalRate),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = accent,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }

        Spacer(Modifier.height(14.dp))

        TrendChart(
            values = data.points,
            lineColor = accent,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            data.labels.forEach { label ->
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = AppColors.TextTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PeriodTabs(
    period: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    val options = ChartPeriod.values().toList()
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Track)
            .padding(3.dp)
    ) {
        val itemWidth = maxWidth / options.size
        val indicatorOffset by animateDpAsState(
            targetValue = itemWidth * options.indexOf(period),
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 520f),
            label = "tabIndicator"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(itemWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(13.dp),
                    clip = false,
                    ambientColor = Color(0x0F1B2559),
                    spotColor = Color(0x1A1B2559)
                )
                .clip(RoundedCornerShape(13.dp))
                .background(Color.White)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEach { option ->
                val selected = option == period
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(13.dp))
                        .clickable { onPeriodChange(option) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.label,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) AppColors.TextPrimary else AppColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendChart(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 760, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas

        val w = size.width
        val h = size.height
        val minValue = values.min()
        val maxValue = values.max()
        val range = if (maxValue - minValue < 0.001f) 1f else maxValue - minValue
        val topPadding = 14.dp.toPx()
        val bottomPadding = 10.dp.toPx()
        val usableHeight = h - topPadding - bottomPadding

        fun xAt(index: Int): Float = w * index / (values.size - 1)
        fun yAt(value: Float): Float =
            topPadding + usableHeight * (1f - (value - minValue) / range)

        // 零轴基准线（含负值时展示）
        if (minValue < 0f && maxValue > 0f) {
            val zeroY = yAt(0f)
            drawLine(
                color = Color(0xFFE3E6EF),
                start = Offset(0f, zeroY),
                end = Offset(w, zeroY),
                strokeWidth = 1.dp.toPx()
            )
        }

        val linePath = Path()
        linePath.moveTo(xAt(0), yAt(values[0]))
        for (index in 1 until values.size) {
            val prevX = xAt(index - 1)
            val prevY = yAt(values[index - 1])
            val curX = xAt(index)
            val curY = yAt(values[index])
            val midX = (prevX + curX) / 2f
            linePath.cubicTo(midX, prevY, midX, curY, curX, curY)
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(xAt(values.size - 1), h)
            lineTo(xAt(0), h)
            close()
        }

        clipRect(right = w * progress.value) {
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.26f),
                        lineColor.copy(alpha = 0.0f)
                    ),
                    startY = topPadding,
                    endY = h
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(
                    width = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        // 末端数据点高亮
        val dotAlpha = ((progress.value - 0.82f) / 0.18f).coerceIn(0f, 1f)
        if (dotAlpha > 0f) {
            val lastIndex = values.size - 1
            val dotCenter = Offset(xAt(lastIndex), yAt(values[lastIndex]))
            drawCircle(
                color = lineColor.copy(alpha = 0.20f * dotAlpha),
                radius = 9.dp.toPx(),
                center = dotCenter
            )
            drawCircle(
                color = Color.White.copy(alpha = dotAlpha),
                radius = 4.6.dp.toPx(),
                center = dotCenter
            )
            drawCircle(
                color = lineColor.copy(alpha = dotAlpha),
                radius = 3.0.dp.toPx(),
                center = dotCenter
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 2-B. 资产分布环形图
// ----------------------------------------------------------------------------

@Composable
private fun DistributionCard() {
    val segments = MockData.distribution
    val total = segments.sumOf { it.amount }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing)
        )
    }

    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "资产分布",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "共 ${segments.size} 类资产",
                fontSize = 12.sp,
                color = AppColors.TextTertiary
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                DonutChart(
                    segments = segments,
                    total = total,
                    progress = progress.value,
                    modifier = Modifier.size(136.dp)
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "总资产",
                        fontSize = 11.sp,
                        color = AppColors.TextTertiary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "¥" + formatMoney(total).substringBefore("."),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                }
            }

            Spacer(Modifier.width(20.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                segments.forEach { item ->
                    LegendItem(
                        item = item,
                        fraction = if (total <= 0.0) 0.0 else item.amount / total
                    )
                }
            }
        }
    }
}

@Composable
private fun DonutChart(
    segments: List<DistributionItem>,
    total: Double,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (total <= 0.0) return@Canvas
        val strokeWidth = 16.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2f
        val topLeft = Offset(center.x - radius, center.y - radius)
        val arcSize = Size(radius * 2f, radius * 2f)
        val gapDegrees = 4f
        var startAngle = -90f

        segments.forEach { segment ->
            val fullSweep = 360f * (segment.amount / total).toFloat()
            val visibleSweep = (fullSweep - gapDegrees) * progress
            drawArc(
                color = segment.color,
                startAngle = startAngle + gapDegrees / 2f,
                sweepAngle = visibleSweep.coerceAtLeast(0f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            )
            startAngle += fullSweep * progress
        }
    }
}

@Composable
private fun LegendItem(
    item: DistributionItem,
    fraction: Double
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(item.color)
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = item.label,
            fontSize = 12.5.sp,
            color = AppColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${(fraction * 100).roundToInt()}%",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
    }
}

// ----------------------------------------------------------------------------
// 3. 快捷功能入口栏
// ----------------------------------------------------------------------------

@Composable
private fun QuickActionsCard() {
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickAction(
                icon = Icons.Filled.KeyboardArrowDown,
                label = "转入",
                tint = AppColors.Cash
            )
            QuickAction(
                icon = Icons.Filled.KeyboardArrowUp,
                label = "转出",
                tint = AppColors.Fixed
            )
            QuickAction(
                icon = Icons.Filled.DateRange,
                label = "定投计划",
                tint = AppColors.Equity
            )
            QuickAction(
                icon = Icons.Filled.List,
                label = "收益账单",
                tint = AppColors.Positive
            )
        }
    }
}

@Composable
private fun RowScope.QuickAction(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable { }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = AppColors.TextPrimary
        )
    }
}

// ----------------------------------------------------------------------------
// 4. 持仓产品列表
// ----------------------------------------------------------------------------

@Composable
private fun HoldingsCard(
    holdings: List<Holding>,
    sortMode: SortMode,
    onSortChange: (SortMode) -> Unit
) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "持仓产品",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Spacer(