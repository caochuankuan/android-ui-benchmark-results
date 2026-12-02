采用暖灰浅底与深靛蓝渐变主卡建立视觉重心，配合品牌蓝、青绿与柔金区分数据及资产类别，并遵循国内理财场景“红涨绿跌”的色彩语义。卡片统一使用大圆角、细描边和轻投影，通过金额大字号、辅助信息小字号及充足留白形成清晰层级。折线图与环形图均由 Canvas 自绘，图标也采用矢量绘制，避免额外图标库依赖。金额脱敏、周期切换、快捷入口、分布选中、持仓排序及展开详情均具备真实状态和过渡动画。

```kotlin
package com.example.wealthdashboard

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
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

// ------------------------------
// 配色与基础规范
// ------------------------------

private val AppBackground = Color(0xFFF5F6F8)
private val CardWhite = Color(0xFFFFFFFF)
private val CardBorder = Color(0xFFEBEDF2)
private val CardShadow = Color(0x10182438)
private val SoftFill = Color(0xFFF2F3F7)
private val GridLine = Color(0xFFF0F1F5)

private val InkPrimary = Color(0xFF171B26)
private val InkSecondary = Color(0xFF7C8496)
private val InkTertiary = Color(0xFFA5ACBA)

private val Brand = Color(0xFF596BEF)
private val BrandSoft = Color(0xFFF0F2FF)
private val ChartLine = Color(0xFF6377F2)

private val HeroStart = Color(0xFF171E38)
private val HeroEnd = Color(0xFF2C3C66)
private val HeroSecondary = Color(0xFFAEB9D3)

private val Positive = Color(0xFFD94F57)
private val PositiveSoft = Color(0xFFFFEFF0)
private val PositiveOnDark = Color(0xFFFFA39B)
private val Negative = Color(0xFF159A80)
private val NegativeSoft = Color(0xFFEAF8F4)

private val CashColor = Color(0xFF667BEA)
private val FixedIncomeColor = Color(0xFF45B8A7)
private val EquityColor = Color(0xFFE3AE63)
private val PurpleAccent = Color(0xFF9874DC)

private val TabularNumbers = TextStyle(fontFeatureSettings = "tnum")

private const val TotalAssets = 286540.82
private const val YesterdayProfit = 326.48
private const val AccumulatedRate = 8.64

// ------------------------------
// 数据模型与 Mock 数据
// ------------------------------

private enum class ChartPeriod(val label: String) {
    WEEK("近7日"),
    MONTH("近1月")
}

private enum class SortOption(val label: String) {
    PROFIT("按收益"),
    AMOUNT("按金额")
}

private enum class QuickAction(val label: String) {
    TRANSFER_IN("转入"),
    TRANSFER_OUT("转出"),
    AUTO_INVEST("定投计划"),
    BILL("收益账单")
}

private enum class AssetKind {
    CASH,
    FIXED_INCOME,
    EQUITY
}

private data class AssetSlice(
    val kind: AssetKind,
    val name: String,
    val subtitle: String,
    val ratio: Float,
    val amount: Double,
    val color: Color
)

private data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val riskLevel: Int,
    val riskText: String,
    val amount: Double,
    val dailyProfit: Double,
    val dailyRate: Double,
    val weekProfit: Double,
    val holdingRatio: Float,
    val term: String,
    val iconText: String,
    val color: Color
)

private val mockAssetSlices = listOf(
    AssetSlice(
        kind = AssetKind.CASH,
        name = "现金",
        subtitle = "灵活取用",
        ratio = 0.32f,
        amount = 91693.06,
        color = CashColor
    ),
    AssetSlice(
        kind = AssetKind.FIXED_INCOME,
        name = "固收",
        subtitle = "稳健打底",
        ratio = 0.45f,
        amount = 128943.37,
        color = FixedIncomeColor
    ),
    AssetSlice(
        kind = AssetKind.EQUITY,
        name = "权益",
        subtitle = "长期增值",
        ratio = 0.23f,
        amount = 65904.39,
        color = EquityColor
    )
)

private val mockProducts = listOf(
    Product(
        id = 1,
        name = "安鑫现金宝",
        category = "货币基金",
        riskLevel = 1,
        riskText = "R1 低风险",
        amount = 62400.00,
        dailyProfit = 6.24,
        dailyRate = 0.0100,
        weekProfit = 42.86,
        holdingRatio = 21.8f,
        term = "灵活申赎",
        iconText = "现",
        color = CashColor
    ),
    Product(
        id = 2,
        name = "稳健增利债券",
        category = "债券基金",
        riskLevel = 2,
        riskText = "R2 中低风险",
        amount = 88000.00,
        dailyProfit = 42.16,
        dailyRate = 0.0479,
        weekProfit = 238.70,
        holdingRatio = 30.7f,
        term = "180天持有期",
        iconText = "债",
        color = FixedIncomeColor
    ),
    Product(
        id = 3,
        name = "沪深300指数增强",
        category = "指数增强",
        riskLevel = 3,
        riskText = "R3 中风险",
        amount = 56800.00,
        dailyProfit = -128.40,
        dailyRate = -0.2261,
        weekProfit = 416.30,
        holdingRatio = 19.8f,
        term = "开放式",
        iconText = "指",
        color = EquityColor
    ),
    Product(
        id = 4,
        name = "黄金ETF联接",
        category = "商品基金",
        riskLevel = 3,
        riskText = "R3 中风险",
        amount = 26540.82,
        dailyProfit = 85.72,
        dailyRate = 0.3230,
        weekProfit = 302.18,
        holdingRatio = 9.3f,
        term = "开放式",
        iconText = "金",
        color = PurpleAccent
    )
)

private val weekValues = listOf(0f, 86f, 42f, 218f, 356f, 298f, 642f)
private val weekLabels = listOf(
    "05/13",
    "05/14",
    "05/15",
    "05/16",
    "05/17",
    "05/18",
    "05/19"
)

private val monthValues = listOf(
    0f, 80f, 60f, 140f, 110f, 230f, 300f, 260f, 380f, 450f,
    430f, 520f, 610f, 580f, 700f, 760f, 720f, 860f, 930f, 900f,
    1040f, 990f, 1120f, 1200f, 1160f, 1290f, 1380f, 1320f, 1480f, 1620f
)
private val monthLabels = listOf("05/01", "05/10", "05/20", "05/30")

// ------------------------------
// 格式化工具
// ------------------------------

private fun formatMoney(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale.CHINA).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
        isGroupingUsed = true
    }
    return formatter.format(abs(value))
}

private fun formatSignedMoney(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    return "$sign¥${formatMoney(value)}"
}

private fun formatSignedNumber(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    return "$sign${formatMoney(value)}"
}

private fun formatRate(value: Double): String {
    val sign = if (value >= 0) "+" else "-"
    return "$sign${String.format(Locale.CHINA, "%.2f", abs(value))}%"
}

private fun formatTotalWan(): String {
    return "${String.format(Locale.CHINA, "%.2f", TotalAssets / 10000.0)}万"
}

private fun profitColor(value: Double): Color {
    return if (value >= 0) Positive else Negative
}

// ------------------------------
// 主页面
// ------------------------------

@Composable
fun WealthDashboardScreen() {
    var amountVisible by remember { mutableStateOf(true) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            DashboardHeader()
            Spacer(modifier = Modifier.height(22.dp))

            AssetHeroCard(
                amountVisible = amountVisible,
                onToggleVisibility = { amountVisible = !amountVisible }
            )

            Spacer(modifier = Modifier.height(18.dp))
            QuickActionBar()

            Spacer(modifier = Modifier.height(24.dp))
            YieldChartCard()

            Spacer(modifier = Modifier.height(16.dp))
            AssetAllocationCard()

            Spacer(modifier = Modifier.height(26.dp))
            HoldingsSection()

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "页面数据为 Mock 演示，不构成任何投资建议",
                modifier = Modifier.fillMaxWidth(),
                color = InkTertiary,
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "资产总览",
                color = InkPrimary,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "从容管理，让长期价值生长",
                color = InkSecondary,
                fontSize = 12.sp
            )
        }

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(CardWhite)
                .border(1.dp, CardBorder, CircleShape)
                .padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(FixedIncomeColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "09:30 已更新",
                color = InkSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ------------------------------
// 总资产核心卡片
// ------------------------------

@Composable
private fun AssetHeroCard(
    amountVisible: Boolean,
    onToggleVisibility: () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                clip = false,
                ambientColor = HeroStart.copy(alpha = 0.18f),
                spotColor = HeroStart.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(HeroStart, HeroEnd),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.035f),
                radius = size.width * 0.52f,
                center = Offset(size.width * 1.02f, -size.height * 0.08f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.025f),
                radius = size.width * 0.36f,
                center = Offset(size.width * 0.94f, size.height * 0.15f)
            )
            drawCircle(
                color = Brand.copy(alpha = 0.08f),
                radius = size.width * 0.34f,
                center = Offset(-size.width * 0.08f, size.height * 1.06f)
            )
        }

        Column(modifier = Modifier.padding(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "总资产（元）",
                    modifier = Modifier.weight(1f),
                    color = HeroSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onToggleVisibility),
                    contentAlignment = Alignment.Center
                ) {
                    EyeIcon(
                        visible = amountVisible,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Crossfade(
                targetState = amountVisible,
                animationSpec = tween(durationMillis = 240)
            ) { visible ->
                Text(
                    text = if (visible) "¥ ${formatMoney(TotalAssets)}" else "¥ ******",
                    color = Color.White,
                    fontSize = 35.sp,
                    lineHeight = 43.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = if (visible) 0.2.sp else 2.sp,
                    style = TabularNumbers,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.09f))
            )
            Spacer(modifier = Modifier.height(17.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                HeroMetric(
                    label = "昨日收益",
                    value = formatSignedMoney(YesterdayProfit),
                    valueColor = PositiveOnDark,
                    alignment = Alignment.Start,
                    modifier = Modifier.weight(1f)
                )
                HeroMetric(
                    label = "累计收益率",
                    value = formatRate(AccumulatedRate),
                    valueColor = PositiveOnDark,
                    alignment = Alignment.End,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(FixedIncomeColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "收益每日更新，在途资金不计入昨日收益",
                    color = HeroSecondary.copy(alpha = 0.80f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun HeroMetric(
    label: String,
    value: String,
    valueColor: Color,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = label,
            color = HeroSecondary,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            style = TabularNumbers
        )
    }
}

@Composable
private fun EyeIcon(
    visible: Boolean,
    color: Color
) {
    Canvas(modifier = Modifier.size(19.dp)) {
        val width = size.width
        val height = size.height
        val stroke = Stroke(
            width = 1.45.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val eyePath = Path().apply {
            moveTo(width * 0.07f, height * 0.50f)
            cubicTo(
                width * 0.25f, height * 0.20f,
                width * 0.75f, height * 0.20f,
                width * 0.93f, height * 0.50f
            )
            cubicTo(
                width * 0.75f, height * 0.80f,
                width * 0.25f, height * 0.80f,
                width * 0.07f, height * 0.50f
            )
        }
        drawPath(path = eyePath, color = color, style = stroke)
        drawCircle(
            color = color,
            radius = width * 0.12f,
            center = Offset(width * 0.50f, height * 0.50f),
            style = stroke
        )
        if (!visible) {
            drawLine(
                color = color,
                start = Offset(width * 0.18f, height * 0.84f),
                end = Offset(width * 0.82f, height * 0.16f),
                strokeWidth = 1.6.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

// ------------------------------
// 快捷功能入口
// ------------------------------

@Composable
private fun QuickActionBar() {
    var selectedAction by remember { mutableStateOf<QuickAction?>(null) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        QuickAction.values().forEach { action ->
            QuickActionItem(
                action = action,
                selected = selectedAction == action,
                onClick = {
                    selectedAction = if (selectedAction == action) null else action
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    action: QuickAction,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = quickActionColor(action)
    val iconBackground by animateColorAsState(
        targetValue = if (selected) baseColor else baseColor.copy(alpha = 0.11f),
        animationSpec = tween(220)
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) Color.White else baseColor,
        animationSpec = tween(220)
    )
    val itemBackground by animateColorAsState(
        targetValue = if (selected) BrandSoft else Color.Transparent,
        animationSpec = tween(220)
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.035f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium)
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(itemBackground)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(47.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            QuickActionIcon(action = action, color = iconTint)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = action.label,
            color = if (selected) InkPrimary else InkSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private fun quickActionColor(action: QuickAction): Color {
    return when (action) {
        QuickAction.TRANSFER_IN -> Brand
        QuickAction.TRANSFER_OUT -> PurpleAccent
        QuickAction.AUTO_INVEST -> FixedIncomeColor
        QuickAction.BILL -> EquityColor
    }
}

@Composable
private fun QuickActionIcon(
    action: QuickAction,
    color: Color
) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.65.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (action) {
            QuickAction.TRANSFER_IN -> {
                val tray = Path().apply {
                    moveTo(w * 0.18f, h * 0.58f)
                    lineTo(w * 0.18f, h * 0.79f)
                    lineTo(w * 0.82f, h * 0.79f)
                    lineTo(w * 0.82f, h * 0.58f)
                }
                drawPath(tray, color, style = stroke)
                drawLine(
                    color = color,
                    start = Offset(w * 0.50f, h * 0.17f),
                    end = Offset(w * 0.50f, h * 0.60f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
                val arrow = Path().apply {
                    moveTo(w * 0.34f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.62f)
                    lineTo(w * 0.66f, h * 0.46f)
                }
                drawPath(arrow, color, style = stroke)
            }

            QuickAction.TRANSFER_OUT -> {
                val tray = Path().apply {
                    moveTo(w * 0.18f, h * 0.58f)
                    lineTo(w * 0.18f, h * 0.79f)
                    lineTo(w * 0.82f, h * 0.79f)
                    lineTo(w * 0.82f, h * 0.58f)
                }
                drawPath(tray, color, style = stroke)
                drawLine(
                    color = color,
                    start = Offset(w * 0.50f, h * 0.62f),
                    end = Offset(w * 0.50f, h * 0.17f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
                val arrow = Path().apply {
                    moveTo(w * 0.34f, h * 0.33f)
                    lineTo(w * 0.50f, h * 0.17f)
                    lineTo(w * 0.66f, h * 0.33f)
                }
                drawPath(arrow, color, style = stroke)
            }

            QuickAction.AUTO_INVEST -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.17f, h * 0.23f),
                    size = Size(w * 0.66f, h * 0.61f),
                    cornerRadius = CornerRadius(w * 0.09f),
                    style = stroke
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.18f, h * 0.40f),
                    end = Offset(w * 0.82f, h * 0.40f),
                    strokeWidth = stroke.width
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.34f, h * 0.16f),
                    end = Offset(w * 0.34f, h * 0.30f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.66f, h * 0.16f),
                    end = Offset(w * 0.66f, h * 0.30f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
                val check = Path().apply {
                    moveTo(w * 0.34f, h * 0.61f)
                    lineTo(w * 0.46f, h * 0.71f)
                    lineTo(w * 0.68f, h * 0.51f)
                }
                drawPath(check, color, style = stroke)
            }

            QuickAction.BILL -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.22f, h * 0.15f),
                    size = Size(w * 0.56f, h * 0.70f),
                    cornerRadius = CornerRadius(w * 0.08f),
                    style = stroke
                )
                listOf(0.36f, 0.51f, 0.66f).forEach { y ->
                    drawLine(
                        color = color,
                        start = Offset(w * 0.35f, h * y),
                        end = Offset(w * 0.65f, h * y),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

// ------------------------------
// 通用白色卡片
// ------------------------------

@Composable
private fun DashboardCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = shape,
                clip = false,
                ambientColor = CardShadow,
                spotColor = CardShadow
            )
            .clip(shape)
            .background(CardWhite)
            .border(1.dp, CardBorder, shape)
            .padding(20.dp),
        content = content
    )
}

// ------------------------------
// 收益走势卡片与 Canvas 折线图
// ------------------------------

@Composable
private fun YieldChartCard() {
    var period by remember { mutableStateOf(ChartPeriod.WEEK) }

    DashboardCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "收益走势",
                    color = InkPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "累计收益，单位为元",
                    color = InkTertiary,
                    fontSize = 10.sp
                )
            }
            PeriodTabs(
                selected = period,
                onSelected = { period = it }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "区间收益",
            color = InkSecondary,
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Crossfade(
            targetState = period,
            animationSpec = tween(220)
        ) { currentPeriod ->
            val value = if (currentPeriod == ChartPeriod.WEEK) 642.0 else 1620.0
            Text(
                text = "+${formatMoney(value)}",
                color = Positive,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                style = TabularNumbers
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        AnimatedLineChart(period = period)
    }
}

@Composable
private fun PeriodTabs(
    selected: ChartPeriod,
    onSelected: (ChartPeriod) -> Unit
) {
    val shape = RoundedCornerShape(11.dp)

    BoxWithConstraints(
        modifier = Modifier
            .width(148.dp)
            .height(35.dp)
            .clip(shape)
            .background(SoftFill)
    ) {
        val tabWidth = maxWidth * 0.5f
        val indicatorX by animateDpAsState(
            targetValue = if (selected == ChartPeriod.WEEK) 0.dp else tabWidth,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorX)
                .width(tabWidth)
                .fillMaxHeight()
                .padding(3.dp)
                .shadow(2.dp, RoundedCornerShape(8.dp), clip = false)
                .background(CardWhite, RoundedCornerShape(8.dp))
        )

        Row(modifier = Modifier.fillMaxSize()) {
            ChartPeriod.values().forEach { item ->
                val isSelected = selected == item
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelected(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.label,
                        color = if (isSelected) InkPrimary else InkSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedLineChart(period: ChartPeriod) {
    val values = if (period == ChartPeriod.WEEK) weekValues else monthValues
    val labels = if (period == ChartPeriod.WEEK) weekLabels else monthLabels
    val progress = remember { Animatable(0f) }

    LaunchedEffect(period) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 760)
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
            val top = 10.dp.toPx()
            val bottom = size.height - 9.dp.toPx()
            val drawableHeight = bottom - top
            val rawMaximum = values.maxOrNull() ?: 1f
            val maximum = (rawMaximum * 1.10f).coerceAtLeast(1f)
            val minimum = minOf(0f, values.minOrNull() ?: 0f)
            val range = (maximum - minimum).coerceAtLeast(1f)

            repeat(4) { index ->
                val y = top + drawableHeight * index / 3f
                drawLine(
                    color = GridLine,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 0.8.dp.toPx()
                )
            }

            val coordinates = values.mapIndexed { index, value ->
                val x = if (values.size == 1) {
                    0f
                } else {
                    size.width * index / (values.size - 1).toFloat()
                }
                val y = bottom - ((value - minimum) / range) * drawableHeight
                Offset(x, y)
            }

            val linePath = buildSmoothPath(coordinates)
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coordinates.last().x, bottom)
                lineTo(coordinates.first().x, bottom)
                close()
            }

            clipRect(right = size.width * progress.value) {
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ChartLine.copy(alpha = 0.27f),
                            ChartLine.copy(alpha = 0.08f),
                            ChartLine.copy(alpha = 0.005f)
                        ),
                        startY = top,
                        endY = bottom
                    )
                )
                drawPath(
                    path = linePath,
                    color = ChartLine,
                    style = Stroke(
                        width = 2.6.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            if (progress.value > 0.96f) {
                val endPoint = coordinates.last()
                drawCircle(
                    color = ChartLine.copy(alpha = 0.14f),
                    radius = 8.dp.toPx(),
                    center = endPoint
                )
                drawCircle(
                    color = CardWhite,
                    radius = 5.dp.toPx(),
                    center = endPoint
                )
                drawCircle(
                    color = ChartLine,
                    radius = 3.2.dp.toPx(),
                    center = endPoint
                )
            }
        }

        Spacer(modifier = Modifier.height(9.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    color = InkTertiary,
                    fontSize = if (period == ChartPeriod.WEEK) 9.sp else 10.sp,
                    style = TabularNumbers
                )
            }
        }
    }
}

private fun buildSmoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) {
        return path
    }

    path.moveTo(points.first().x, points.first().y)
    for (index in 0 until points.lastIndex) {
        val current = points[index]
        val next = points[index + 1]
        val controlX = (current.x + next.x) / 2f
        path.cubicTo(
            controlX,
            current.y,
            controlX,
            next.y,
            next.x,
            next.y
        )
    }
    return path
}

// ------------------------------
// 资产分布环形图
// ------------------------------

@Composable
private fun AssetAllocationCard() {
    var selectedKind by remember { mutableStateOf<AssetKind?>(null) }
    val selectedSlice = mockAssetSlices.firstOrNull { it.kind == selectedKind }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900)
        )
    }

    DashboardCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "资产分布",
                    color = InkPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "现金、固收与权益的配置比例",
                    color = InkTertiary,
                    fontSize = 10.sp
                )
            }
            Text(
                text = "点击分类查看",
                color = InkTertiary,
                fontSize = 10.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(128.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val inset = 14.dp.toPx()
                    val arcSize = Size(
                        width = size.width - inset * 2,
                        height = size.height - inset * 2
                    )
                    val topLeft = Offset(inset, inset)
                    val baseStroke = 14.dp.toPx()

                    drawCircle(
                        color = SoftFill,
                        radius = (size.width - inset * 2) / 2f,
                        center = center,
                        style = Stroke(width = baseStroke)
                    )

                    var startAngle = -90f
                    mockAssetSlices.forEach { slice ->
                        val segmentSweep = 360f * slice.ratio * progress.value
                        val visibleSweep = (segmentSweep - 4f).coerceAtLeast(0f)
                        val isSelected = selectedKind == slice.kind
                        val isDimmed = selectedKind != null && !isSelected

                        if (visibleSweep > 0f) {
                            drawArc(
                                color = slice.color.copy(
                                    alpha = if (isDimmed) 0.22f else 1f
                                ),
                                startAngle = startAngle + 2f,
                                sweepAngle = visibleSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (isSelected) 18.dp.toPx() else baseStroke,
                                    cap = StrokeCap.Round
                                )
                            )
                        }
                        startAngle += segmentSweep
                    }
                }

                Crossfade(
                    targetState = selectedSlice,
                    animationSpec = tween(200)
                ) { slice ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = slice?.name ?: "总资产",
                            color = InkSecondary,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (slice == null) {
                                formatTotalWan()
                            } else {
                                "${(slice.ratio * 100).roundToInt()}%"
                            },
                            color = InkPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            style = TabularNumbers
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                mockAssetSlices.forEach { slice ->
                    AllocationLegendRow(
                        slice = slice,
                        selected = selectedKind == slice.kind,
                        dimmed = selectedKind != null && selectedKind != slice.kind,
                        onClick = {
                            selectedKind = if (selectedKind == slice.kind) {
                                null
                            } else {
                                slice.kind
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AllocationLegendRow(
    slice: AssetSlice,
    selected: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (selected) slice.color.copy(alpha = 0.09f) else Color.Transparent,
        animationSpec = tween(200)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(
                    slice.color.copy(alpha = if (dimmed) 0.35f else 1f),
                    CircleShape
                )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${slice.name} · ${slice.subtitle}",
                color = if (dimmed) InkTertiary else InkPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "¥${formatMoney(slice.amount)}",
                color = InkTertiary,
                fontSize = 9.sp,
                style = TabularNumbers,
                maxLines = 1
            )
        }
        Text(
            text = "${(slice.ratio * 100).roundToInt()}%",
            color = if (dimmed) InkTertiary else InkSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            style = TabularNumbers
        )
    }
}

// ------------------------------
// 持仓产品与排序
// ------------------------------

@Composable
private fun HoldingsSection() {
    var sortOption by remember { mutableStateOf(SortOption.PROFIT) }
    var expandedProductId by remember { mutableStateOf<Int?>(null) }

    val sortedProducts = remember(sortOption) {
        when (sortOption) {
            SortOption.PROFIT -> mockProducts.sortedByDescending { it.dailyProfit }
            SortOption.AMOUNT -> mockProducts.sortedByDescending { it.amount }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "持仓产品",
                    color = InkPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "共 4 只产品 · 点击可展开详情",
                    color = InkTertiary,
                    fontSize = 10.sp
                )
            }
            SortSwitcher(
                selected = sortOption,
                onSelected = { sortOption = it }
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            sortedProducts.forEach { product ->
                ProductCard(
                    product = product,
                    expanded = expandedProductId == product.id,
                    onClick = {
                        expandedProductId = if (expandedProductId == product.id) {
                            null
                        } else {
                            product.id
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SortSwitcher(
    selected: SortOption,
    onSelected: (SortOption) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(SoftFill)
            .padding(3.dp)
    ) {
        SortOption.values().forEach { option ->
            val isSelected = option == selected
            val background by animateColorAsState(
                targetValue = if (isSelected) CardWhite else Color.Transparent,
                animationSpec = tween(180)
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Brand else InkSecondary,
                animationSpec = tween(180)
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(background)
                    .clickable { onSelected(option) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.label,
                    color = textColor,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(21.dp)
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(240)
    )
    val dailyColor = profitColor(product.dailyProfit)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 3.dp,
                shape = shape,
                clip = false,
                ambientColor = CardShadow,
                spotColor = CardShadow
            )
            .clip(shape)
            .background(CardWhite)
            .border(1.dp, CardBorder, shape)
            .clickable(onClick = onClick)
            .animateContentSize(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            )
            .padding(17.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(product.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.iconText,
                    color = product.color,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    color = InkPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RiskBadge(
                        riskLevel = product.riskLevel,
                        riskText = product.riskText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = product.category,
                        color = InkTertiary,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "¥${formatMoney(product.amount)}",
                    color = InkPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    style = TabularNumbers,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${formatSignedNumber(product.dailyProfit)}  ${formatRate(product.dailyRate)}",
                    color = dailyColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    style = TabularNumbers,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            ChevronDownIcon(
                color = InkTertiary,
                rotation = rotation
            )
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(GridLine)
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                ExpandedMetric(
                    label = "近7日收益",
                    value = formatSignedMoney(product.weekProfit),
                    valueColor = profitColor(product.weekProfit),
                    modifier = Modifier.weight(1f)
                )
                ExpandedMetric(
                    label = "持仓占比",
                    value = "${product.holdingRatio}%",
                    valueColor = InkPrimary,
                    modifier = Modifier.weight(1f)
                )
                ExpandedMetric(
                    label = "产品期限",
                    value = product.term,
                    valueColor = InkPrimary,
                    modifier = Modifier.weight(1.2f)
                )
            }

            Spacer(modifier = Modifier.height(15.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "持仓占总资产",
                    color = InkSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${product.holdingRatio}%",
                    color = product.color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(SoftFill)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(product.holdingRatio / 100f)
                        .background(product.color, CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(13.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "收益按日更新，以产品确认为准",
                    color = InkTertiary,
                    fontSize = 9.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "查看产品详情  ›",
                    color = Brand,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun RiskBadge(
    riskLevel: Int,
    riskText: String
) {
    val colors = when (riskLevel) {
        1 -> NegativeSoft to Negative
        2 -> BrandSoft to Brand
        else -> Color(0xFFFFF5E9) to Color(0xFFB77B27)
    }

    Text(
        text = riskText,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.first)
            .padding(horizontal = 5.dp, vertical = 2.dp),
        color = colors.second,
        fontSize = 8.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1
    )
}

@Composable
private fun ExpandedMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = InkTertiary,
            fontSize = 9.sp
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            style = TabularNumbers,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChevronDownIcon(
    color: Color,
    rotation: Float
) {
    Canvas(
        modifier = Modifier
            .size(16.dp)
            .graphicsLayer { rotationZ = rotation }
    ) {
        val path = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.38f)
            lineTo(size.width * 0.50f, size.height * 0.63f)
            lineTo(size.width * 0.75f, size.height * 0.38f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

// ------------------------------
// 主题与预览
// ------------------------------

@Composable
private fun WealthDashboardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Brand,
            onPrimary = Color.White,
            background = AppBackground,
            onBackground = InkPrimary,
            surface = CardWhite,
            onSurface = InkPrimary,
            surfaceVariant = SoftFill,
            onSurfaceVariant = InkSecondary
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