我的设计思路：采用「深空蓝 + 香槟金 + 涨跌红绿」的三层配色，让总资产卡片以深色高对比作为视觉锚点，图表与列表用浅色卡片承接，保证层级清晰。整页以 16dp 栅格间距、20dp 卡片圆角、12dp 控件圆角构建统一规范，配合细腻阴影和分割线营造质感。折线图用 Canvas 绘制渐变填充与平滑贝塞尔曲线，环形图用 drawArc 实现动画入场，两者都支持周期 Tab 切换与状态响应。核心交互（脱敏切换、Tab 切换、排序、展开收起）全部用 remember / mutableStateOf 驱动，并辅以 animateFloatAsState、Crossfade、animateContentSize 等过渡动画。

```kotlin
package com.example.wealthdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/* ============================== 设计规范常量 ============================== */

private object Dimens {
    val ScreenPadding = 20.dp
    val CardSpacing = 16.dp
    val CardCornerRadius = 22.dp
    val InnerCornerRadius = 14.dp
    val ChipCornerRadius = 8.dp
    val SectionSpacing = 22.dp
}

private object AppColors {
    val DeepInk = Color(0xFF0E1726)
    val DeepInkSoft = Color(0xFF1B2A40)
    val AccentGold = Color(0xFFF0C46B)
    val AccentGoldSoft = Color(0xFFF6E2B6)
    val PageBackground = Color(0xFFF4F6FB)
    val CardSurface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF141B27)
    val TextSecondary = Color(0xFF6E7889)
    val TextTertiary = Color(0xFFA2AABA)
    val TextOnDark = Color(0xFFF3F6FC)
    val TextOnDarkSecondary = Color(0xFFA7B3C6)
    val RiseRed = Color(0xFFE45A4F)
    val FallGreen = Color(0xFF2FA87C)
    val NeutralGray = Color(0xFF98A2B3)
    val Divider = Color(0xFFE7EBF2)
    val ChartBlue = Color(0xFF4A73E8)
    val ChartOrange = Color(0xFFF2A03D)
    val ChartGreen = Color(0xFF3BB273)
    val RingCash = Color(0xFF5B8DEF)
    val RingFixed = Color(0xFFF2B14C)
    val RingEquity = Color(0xFF3FBF8F)
    val QuickActionBg = Color(0xFFEFF3FB)
    val QuickActionIcon = Color(0xFF3757C6)
}

/* ============================== Mock 数据 ============================== */

private enum class Period(val label: String, val points: List<Double>) {
    WEEK(
        label = "近 7 日",
        points = listOf(0.0, 32.5, -18.2, 46.8, 21.4, 78.6, 105.3)
    ),
    MONTH(
        label = "近 1 月",
        points = listOf(
            0.0, 12.4, -8.6, 26.2, 41.8, 33.1, 58.6,
            72.3, 64.8, 88.2, 101.6, 94.3, 128.4, 142.6
        )
    )
}

private data class DistributionItem(val name: String, val percent: Float, val color: Color)

private val distributionItems = listOf(
    DistributionItem("现金", 22f, AppColors.RingCash),
    DistributionItem("固收", 53f, AppColors.RingFixed),
    DistributionItem("权益", 25f, AppColors.RingEquity)
)

private enum class RiskLevel(val label: String, val color: Color, val bg: Color) {
    LOW("低风险", Color(0xFF2E8F6B), Color(0xFFE4F4EC)),
    MEDIUM("中风险", Color(0xFFB47B1E), Color(0xFFFDF1DC)),
    HIGH("高风险", Color(0xFFC94F44), Color(0xFFFCE9E6))
}

private data class HoldingProduct(
    val name: String,
    val category: String,
    val risk: RiskLevel,
    val amount: Double,
    val dayProfit: Double,
    val dayRate: Double
)

private val holdingProducts = listOf(
    HoldingProduct("稳鑫 90 天持有", "固收类", RiskLevel.LOW, 26540.00, 8.62, 0.03),
    HoldingProduct("沪深 300 指数增强", "权益类", RiskLevel.HIGH, 18932.15, -126.48, -0.66),
    HoldingProduct("现金增利货币 A", "现金类", RiskLevel.LOW, 9876.50, 0.54, 0.01),
    HoldingProduct("价值精选混合", "权益类", RiskLevel.MEDIUM, 14320.80, 42.17, 0.29)
)

private data class QuickAction(val title: String, val icon: ImageVector, val tint: Color)

private val quickActions = listOf(
    QuickAction("转入", Icons.Filled.KeyboardArrowUp, AppColors.QuickActionIcon),
    QuickAction("转出", Icons.Filled.KeyboardArrowDown, Color(0xFFB3544B)),
    QuickAction("定投计划", Icons.Filled.Star, Color(0xFF3C8F72)),
    QuickAction("收益账单", Icons.Filled.ShoppingCart, Color(0xFFA87227))
)

/* ============================== 格式化工具 ============================== */

private fun Double.toMoneyString(withSign: Boolean = false): String {
    val abs = kotlin.math.abs(this)
    val body = String.format(Locale.CHINA, "%,.2f", abs)
    return when {
        withSign && this > 0 -> "+$body"
        withSign && this < 0 -> "-$body"
        else -> body
    }
}

private fun Double.toRateString(): String {
    val body = String.format(Locale.CHINA, "%.2f", kotlin.math.abs(this))
    val sign = if (this >= 0) "+" else "-"
    return "$sign$body%"
}

/* ============================== 入口 Activity ============================== */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WealthDashboardScreen()
        }
    }
}

/* ============================== 主页面 ============================== */

@Composable
fun WealthDashboardScreen() {
    var isBalanceVisible by remember { mutableStateOf(true) }
    var selectedPeriod by remember { mutableStateOf(Period.WEEK) }
    var sortMode by remember { mutableStateOf(SortMode.AMOUNT) }
    var isListExpanded by remember { mutableStateOf(true) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppColors.PageBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenPadding)
        ) {
            Spacer(Modifier.height(18.dp))
            TopBar()
            Spacer(Modifier.height(20.dp))
            TotalAssetCard(
                isBalanceVisible = isBalanceVisible,
                onToggleVisibility = { isBalanceVisible = !isBalanceVisible }
            )
            Spacer(Modifier.height(Dimens.SectionSpacing))
            SectionTitle("收益走势")
            Spacer(Modifier.height(12.dp))
            TrendCard(selectedPeriod = selectedPeriod, onPeriodChange = { selectedPeriod = it })
            Spacer(Modifier.height(Dimens.SectionSpacing))
            SectionTitle("资产分布")
            Spacer(Modifier.height(12.dp))
            AssetDistributionCard()
            Spacer(Modifier.height(Dimens.SectionSpacing))
            SectionTitle("快捷功能")
            Spacer(Modifier.height(12.dp))
            QuickActionsBar()
            Spacer(Modifier.height(Dimens.SectionSpacing))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle("持仓产品")
                Spacer(Modifier.weight(1f))
                SortToggle(current = sortMode, onChange = { sortMode = it })
            }
            Spacer(Modifier.height(12.dp))
            HoldingsCard(
                isExpanded = isListExpanded,
                onToggleExpand = { isListExpanded = !isListExpanded },
                sortMode = sortMode
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

/* ============================== 顶部栏 ============================== */

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AppColors.DeepInk, AppColors.DeepInkSoft)))
        ) {
            Text(
                text = "财",
                color = AppColors.AccentGold,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "资产总览",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Text(
                text = "稳中求进，长期主义",
                fontSize = 12.sp,
                color = AppColors.TextSecondary,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, AppColors.Divider, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "消息",
                tint = AppColors.TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 17.sp,
        fontWeight = FontWeight.Bold,
        color = AppColors.TextPrimary
    )
}

/* ============================== 总资产卡片 ============================== */

@Composable
private fun TotalAssetCard(
    isBalanceVisible: Boolean,
    onToggleVisibility: () -> Unit
) {
    var hasAppeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { hasAppeared = true }
    val enterAlpha by animateFloatAsState(
        targetValue = if (hasAppeared) 1f else 0f,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "assetCardEnter"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayerAlpha(enterAlpha)
            .shadow(
                elevation = 18.dp,
                shape = RoundedCornerShape(Dimens.CardCornerRadius),
                ambientColor = Color(0x5520324F),
                spotColor = Color(0x5520324F)
            )
            .clip(RoundedCornerShape(Dimens.CardCornerRadius))
            .background(
                Brush.linearGradient(
                    listOf(AppColors.DeepInk, AppColors.DeepInkSoft),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x22FFFFFF), Color(0x00FFFFFF)),
                    center = Offset(size.width * 0.92f, size.height * 0.08f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.92f, size.height * 0.08f)
            )
        }

        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "总资产 (元)",
                    fontSize = 13.sp,
                    color = AppColors.TextOnDarkSecondary
                )
                Spacer(Modifier.width(8.dp))
                EyeToggle(isVisible = isBalanceVisible, onToggle = onToggleVisibility)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "更新于 09:30",
                    fontSize = 11.sp,
                    color = AppColors.TextOnDarkSecondary
                )
            }

            Spacer(Modifier.height(14.dp))

            Crossfade(
                targetState = isBalanceVisible,
                animationSpec = tween(280, easing = FastOutSlowInEasing),
                label = "balanceCrossfade"
            ) { visible ->
                Text(
                    text = if (visible) "¥ 128,650.45" else "¥ ********",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = AppColors.TextOnDark,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetricBlock(
                    label = "昨日收益",
                    value = if (isBalanceVisible) "+¥ 268.32" else "+¥ ****",
                    valueColor = AppColors.RiseRed
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 18.dp)
                        .width(1.dp)
                        .height(34.dp)
                        .background(Color(0x33FFFFFF))
                )
                MetricBlock(
                    label = "累计收益率",
                    value = if (isBalanceVisible) "+12.68%" else "+**.**%",
                    valueColor = AppColors.RiseRed
                )
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "风险等级",
                        fontSize = 11.sp,
                        color = AppColors.TextOnDarkSecondary
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x22F0C46B))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "稳健型",
                            fontSize = 11.sp,
                            color = AppColors.AccentGold,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBlock(label: String, value: String, valueColor: Color) {
    Column {
        Text(text = label, fontSize = 11.sp, color = AppColors.TextOnDarkSecondary)
        Spacer(Modifier.height(5.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

@Composable
private fun EyeToggle(isVisible: Boolean, onToggle: () -> Unit) {
    val animatedAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(220),
        label = "eyeAlpha"
    )
    val color by animateColorAsState(
        targetValue = if (isVisible) AppColors.AccentGold else AppColors.TextOnDarkSecondary,
        animationSpec = tween(220),
        label = "eyeColor"
    )
    Box(
        modifier = Modifier
            .size(24.dp)
            .graphicsLayerAlpha(animatedAlpha)
            .clip(CircleShape)
            .background(Color(0x22FFFFFF))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        val irisRadius = if (isVisible) 4.2f else 1.6f
        Canvas(modifier = Modifier.size(16.dp)) {
            val w = size.width
            val h = size.height
            val eyePath = Path().apply {
                moveTo(w * 0.12f, h * 0.5f)
                quadraticBezierTo(w * 0.5f, h * 0.12f, w * 0.88f, h * 0.5f)
                quadraticBezierTo(w * 0.5f, h * 0.88f, w * 0.12f, h * 0.5f)
                close()
            }
            drawPath(
                path = eyePath,
                color = color,
                style = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawCircle(
                color = color,
                radius = irisRadius * (w / 16f),
                center = Offset(w * 0.5f, h * 0.5f)
            )
        }
    }
}

/* ============================== 收益走势图表 ============================== */

private enum class SortMode(val label: String) {
    AMOUNT("按金额"),
    PROFIT("按收益")
}

@Composable
private fun TrendCard(
    selectedPeriod: Period,
    onPeriodChange: (Period) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        text = "累计收益",
                        fontSize = 12.sp,
                        color = AppColors.TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Crossfade(targetState = selectedPeriod, label = "periodProfit") { period ->
                        Text(
                            text = "+¥ " + period.points.last().toMoneyString(),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.RiseRed
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                PeriodTabs(selected = selectedPeriod, onSelect = onPeriodChange)
            }

            Spacer(Modifier.height(18.dp))

            LineChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                values = selectedPeriod.points,
                lineColor = AppColors.ChartBlue
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val labels = if (selectedPeriod == Period.WEEK) {
                    listOf("07-12", "07-13", "07-14", "07-15", "07-16", "07-17", "07-18")
                } else {
                    listOf("06-19", "06-24", "06-29", "07-04", "07-09", "07-14", "07-18")
                }
                labels.forEach {
                    Text(text = it, fontSize = 10.sp, color = AppColors.TextTertiary)
                }
            }
        }
    }
}

@Composable
private fun PeriodTabs(selected: Period, onSelect: (Period) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.PageBackground)
            .padding(4.dp)
    ) {
        Period.entries.forEach { period ->
            val isSelected = period == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) AppColors.DeepInk else Color.Transparent,
                animationSpec = tween(240),
                label = "periodTabBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else AppColors.TextSecondary,
                animationSpec = tween(240),
                label = "periodTabText"
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelect(period) }
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = period.label,
                    fontSize = 12.sp,
                    color = textColor,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun LineChart(
    modifier: Modifier,
    values: List<Double>,
    lineColor: Color
) {
    val animatableProgress = remember(values) { Animatable(0f) }
    LaunchedEffect(values) {
        animatableProgress.snapTo(0f)
        animatableProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }
    val progress = animatableProgress.value

    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas

        val minValue = values.minOrNull() ?: 0.0
        val maxValue = values.maxOrNull() ?: 0.0
        val range = (maxValue - minValue).takeIf { it != 0.0 } ?: 1.0

        val chartLeft = 4f
        val chartRight = size.width - 4f
        val chartTop = 8f
        val chartBottom = size.height - 8f

        val gridColor = AppColors.Divider.copy(alpha = 0.8f)
        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 10f))
        for (i in 0..3) {
            val y = chartTop + (chartBottom - chartTop) * i / 3f
            drawLine(
                color = gridColor,
                start = Offset(chartLeft, y),
                end = Offset(chartRight, y),
                strokeWidth = 1f,
                pathEffect = dash
            )
        }

        val points = values.mapIndexed { index, value ->
            val x = chartLeft + (chartRight - chartLeft) * index / (values.size - 1).toFloat()
            val normalized = ((value - minValue) / range).toFloat()
            val y = chartBottom - (chartBottom - chartTop) * normalized
            Offset(x, y)
        }

        val visibleCount = (points.size * progress).toInt().coerceAtLeast(2)
        val visiblePoints = points.take(visibleCount)

        val linePath = Path().apply {
            moveTo(visiblePoints.first().x, visiblePoints.first().y)
            for (i in 1 until visiblePoints.size) {
                val prev = visiblePoints[i - 1]
                val current = visiblePoints[i]
                val controlX = (prev.x + current.x) / 2f
                cubicTo(controlX, prev.y, controlX, current.y, current.x, current.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(visiblePoints.last().x, chartBottom)
            lineTo(visiblePoints.first().x, chartBottom)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent),
                startY = chartTop,
                endY = chartBottom
            )
        )

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        visiblePoints.forEachIndexed { index, point ->
            if (index == visiblePoints.lastIndex || index % 3 == 0) {
                drawCircle(color = Color.White, radius = 5f, center = point)
                drawCircle(color = lineColor, radius = 3f, center = point)
            }
        }
    }
}

/* ============================== 资产分布环形图 ============================== */

@Composable
private fun AssetDistributionCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DonutChart(
                items = distributionItems,
                modifier = Modifier.size(138.dp)
            )
            Spacer(Modifier.width(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                distributionItems.forEachIndexed { index, item ->
                    DistributionRow(item = item)
                    if (index != distributionItems.lastIndex) {
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DistributionRow(item: DistributionItem) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(item.color)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = item.name,
            fontSize = 13.sp,
            color = AppColors.TextSecondary
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = "${item.percent.toInt()}%",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
    }
}

@Composable
private fun DonutChart(items: List<DistributionItem>, modifier: Modifier) {
    val sweep = remember(items) { Animatable(0f) }
    LaunchedEffect(items) {
        sweep.snapTo(0f)
        sweep.animateTo(
            targetValue = 1f,
            animationSpec = tween(700, easing = FastOutSlowInEasing)
        )
    }
    val progress = sweep.value

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 18.dp.toPx()
            val inset = strokeWidth / 2f + 2f
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val gapAngle = 3f

            var startAngle = -90f
            items.forEach { item ->
                val fullSweep = 360f * item.percent / 100f
                val animatedSweep = (fullSweep * progress) - gapAngle
                if (animatedSweep > 0f) {
                    drawArc(
                        color = item.color,
                        startAngle = startAngle + gapAngle / 2f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                }
                startAngle += fullSweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "资产",
                fontSize = 11.sp,
                color = AppColors.TextTertiary
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "¥ 12.9 万",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
        }
    }
}

/* ============================== 快捷功能入口 ============================== */

@Composable
private fun QuickActionsBar() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            quickActions.forEach { action ->
                QuickActionItem(action = action)
            }
        }
    }
}

@Composable
private fun QuickActionItem(action: QuickAction) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "quickActionScale"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayerScale(scale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onPress = {
                    pressed = true
                    tryAwaitRelease()
                    pressed = false
                },
                onClick = {}
            )
            .padding(horizontal = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(Dimens.InnerCornerRadius))
                .background(AppColors.QuickActionBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = action.title,
                tint = action.tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = action.title,
            fontSize = 12.sp,
            color = AppColors.TextPrimary
        )
    }
}

/* ============================== 持仓产品列表 ============================== */

@Composable
private fun SortToggle(current: SortMode, onChange: (SortMode) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(AppColors.PageBackground)
            .padding(3.dp)
    ) {
        SortMode.entries.forEach { mode ->
            val isSelected = mode == current
            val bg by animateColorAsState(
                targetValue = if (isSelected) Color.White else Color.Transparent,
                animationSpec = tween(220),
                label = "sortBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) AppColors.TextPrimary else AppColors.TextSecondary,
                animationSpec = tween(220),
                label = "sortText"
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onChange(mode) }
                    )
                    .padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Text(
                    text = mode.label,
                    fontSize = 11.sp,
                    color = textColor,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun HoldingsCard(
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    sortMode: SortMode
) {
    val sortedProducts = remember(sortMode) {
        when (sortMode) {
            SortMode.AMOUNT -> holdingProducts.sortedByDescending { it.amount }
            SortMode.PROFIT -> holdingProducts.sortedByDescending { it.dayProfit }
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
            sortedProducts.forEachIndexed { index, product ->
                HoldingRow(product = product)
                if (index != sortedProducts.lastIndex) {
                    Divider(color = AppColors.Divider, thickness = 1.dp)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleExpand
                    )
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isExpanded) "收起明细" else "展开全部 4 个产品",
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "收起" else "展开",
                    tint = AppColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                exit = shrinkVertically(animationSpec = tween(240)) + fadeOut(animationSpec = tween(200))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                ) {
                    Divider(color = AppColors.Divider, thickness = 1.dp)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AppColors.RiseRed)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "今日 2 只产品上涨，1 只产品回调，整体风险可控",
                            fontSize = 11.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "数据仅供展示，不构成投资建议。",
                        fontSize = 10.sp,
                        color = AppColors.TextTertiary
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldingRow(product: HoldingProduct) {
    val profitColor = when {
        product.dayProfit > 0 -> AppColors.RiseRed
        product.dayProfit < 0 -> AppColors.FallGreen
        else -> AppColors.NeutralGray
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier =