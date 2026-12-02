设计思路：页面采用深海军蓝与青绿色作为主视觉，搭配暖白背景和橙色正收益强调色，形成稳健、专业且具有金融产品质感的视觉语言。信息架构遵循“总览—趋势—操作—持仓”的阅读路径，通过大圆角卡片、轻阴影和清晰的数字层级突出资产核心信息。折线图与环形图均使用 Compose Canvas 绘制，并通过状态切换实现时间周期、资产显隐和持仓排序等真实交互。整体采用响应式布局与组件拆分，便于后续接入真实数据和业务导航。

```kotlin
package com.example.assetdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val Navy = Color(0xFF112A46)
private val NavyLight = Color(0xFF244567)
private val Mint = Color(0xFF2DB9A7)
private val MintLight = Color(0xFFE4F7F3)
private val Coral = Color(0xFFE66E5C)
private val Gold = Color(0xFFF0B45D)
private val Ink = Color(0xFF1D2939)
private val Gray = Color(0xFF718096)
private val Line = Color(0xFFE8EDF2)
private val Page = Color(0xFFF6F8FA)
private val White = Color.White

private data class Holding(
    val name: String,
    val category: String,
    val risk: String,
    val amount: Double,
    val dailyIncome: Double,
    val rate: Double,
    val color: Color
)

private val mockHoldings = listOf(
    Holding("稳享安盈 180 天", "固收+", "中低风险", 86240.50, 18.62, 2.86, Mint),
    Holding("现金宝货币基金", "现金管理", "低风险", 35680.20, 3.18, 1.92, Gold),
    Holding("星耀精选混合", "权益投资", "中风险", 128600.00, -42.35, -1.24, Coral),
    Holding("短债优选 A", "纯债基金", "低风险", 56820.80, 12.46, 2.54, NavyLight)
)

private enum class SortType {
    INCOME,
    AMOUNT
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AssetDashboardTheme {
                AssetDashboardScreen()
            }
        }
    }
}

@Composable
private fun AssetDashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Navy,
            secondary = Mint,
            background = Page,
            surface = White,
            onPrimary = White,
            onBackground = Ink,
            onSurface = Ink
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetDashboardScreen() {
    var showAsset by remember { mutableStateOf(true) }
    var chartTab by remember { mutableStateOf(0) }
    var sortType by remember { mutableStateOf(SortType.INCOME) }

    Scaffold(
        containerColor = Page,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "我的资产",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy
                        )
                        Text(
                            text = "账户总览 · 2024年6月12日",
                            fontSize = 11.sp,
                            color = Gray
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "更多",
                            tint = Navy
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Page)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AssetSummaryCard(
                    showAsset = showAsset,
                    onToggleVisibility = { showAsset = !showAsset }
                )
            }

            item {
                TrendCard(
                    selectedTab = chartTab,
                    onTabSelected = { chartTab = it }
                )
            }

            item {
                DistributionCard()
            }

            item {
                QuickActions()
            }

            item {
                HoldingsHeader(
                    sortType = sortType,
                    onSortChanged = { sortType = it }
                )
            }

            val sortedHoldings = remember(sortType) {
                when (sortType) {
                    SortType.INCOME -> mockHoldings.sortedByDescending { it.dailyIncome }
                    SortType.AMOUNT -> mockHoldings.sortedByDescending { it.amount }
                }
            }

            items(sortedHoldings) { holding ->
                HoldingItem(holding = holding)
            }
        }
    }
}

@Composable
private fun AssetSummaryCard(
    showAsset: Boolean,
    onToggleVisibility: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Navy),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Navy, Color(0xFF1B466B))
                    )
                )
                .padding(22.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "总资产（元）",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (showAsset) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "切换资产显隐",
                        tint = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onToggleVisibility() }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "资产稳健",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                AnimatedContent(
                    targetState = showAsset,
                    transitionSpec = { androidx.compose.animation.fadeIn(tween(220)) togetherWith androidx.compose.animation.fadeOut(tween(150)) },
                    label = "assetVisibility"
                ) { visible ->
                    Text(
                        text = if (visible) "307,341.50" else "••••••••",
                        color = White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    SummaryMetric(
                        title = "昨日收益",
                        value = if (showAsset) "+¥36.82" else "••••",
                        positive = true
                    )
                    SummaryMetric(
                        title = "累计收益",
                        value = if (showAsset) "+¥8,426.30" else "••••",
                        positive = true
                    )
                    SummaryMetric(
                        title = "累计收益率",
                        value = "+5.68%",
                        positive = true
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMetric(
    title: String,
    value: String,
    positive: Boolean
) {
    Column {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (positive) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = null,
                tint = if (positive) Color(0xFF72E0C7) else Color(0xFFFF9B88),
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = value,
                color = if (positive) Color(0xFF72E0C7) else Color(0xFFFF9B88),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TrendCard(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val values = if (selectedTab == 0) {
        listOf(0.30f, 0.42f, 0.37f, 0.55f, 0.50f, 0.72f, 0.68f)
    } else {
        listOf(0.20f, 0.27f, 0.25f, 0.34f, 0.39f, 0.35f, 0.48f, 0.52f, 0.47f, 0.62f)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(top = 18.dp, bottom = 16.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "收益走势",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )
                    Text(
                        text = "近${if (selectedTab == 0) "7日" else "1月"}收益变化",
                        fontSize = 11.sp,
                        color = Gray
                    )
                }
                Text(
                    text = "+¥186.42",
                    color = Mint,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.padding(horizontal = 18.dp),
                containerColor = Color.Transparent,
                contentColor = Mint,
                divider = {}
            ) {
                listOf("近 7 日", "近 1 月").forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { onTabSelected(index) },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LineChart(
                values = values,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .padding(horizontal = 18.dp)
            )
        }
    }
}

@Composable
private fun LineChart(
    values: List<Float>,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "chartProgress"
    )

    Canvas(modifier = modifier) {
        val left = 10.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val top = 12.dp.toPx()
        val bottom = size.height - 22.dp.toPx()
        val chartWidth = right - left
        val chartHeight = bottom - top
        val maxValue = 0.8f
        val points = values.mapIndexed { index, value ->
            Offset(
                x = left + chartWidth * index / (values.size - 1).toFloat(),
                y = bottom - chartHeight * (value / maxValue) * animatedProgress
            )
        }

        for (index in 0..3) {
            val y = top + chartHeight * index / 3f
            drawLine(
                color = Line,
                start = Offset(left, y),
                end = Offset(right, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val fillPath = Path().apply {
            moveTo(points.first().x, bottom)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, bottom)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(Mint.copy(alpha = 0.30f), Mint.copy(alpha = 0.02f))
            )
        )

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }

        drawPath(
            path = linePath,
            color = Mint,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        points.forEachIndexed { index, point ->
            if (index == points.lastIndex) {
                drawCircle(color = White, radius = 6.dp.toPx(), center = point)
                drawCircle(color = Mint, radius = 4.dp.toPx(), center = point)
            }
        }

        val labels = listOf("06/06", "06/07", "06/08", "06/09", "06/10", "06/11", "今日")
        labels.forEachIndexed { index, label ->
            if (index < values.size) {
                drawContext.canvas.nativeCanvas.drawText(
                    label,
                    points[index].x - 12.dp.toPx(),
                    size.height - 3.dp.toPx(),
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.rgb(113, 128, 150)
                        textSize = 10.sp.toPx()
                        isAntiAlias = true
                    }
                )
            }
        }
    }
}

@Composable
private fun DistributionCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "资产分布",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "分散配置，稳中求进",
                    fontSize = 11.sp,
                    color = Gray,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                DistributionLegend("现金管理", "23%", Gold)
                Spacer(modifier = Modifier.height(9.dp))
                DistributionLegend("固收资产", "42%", Mint)
                Spacer(modifier = Modifier.height(9.dp))
                DistributionLegend("权益资产", "35%", Coral)
            }

            DonutChart(
                modifier = Modifier.size(138.dp),
                values = listOf(23f, 42f, 35f),
                colors = listOf(Gold, Mint, Coral)
            )
        }
    }
}

@Composable
private fun DistributionLegend(
    title: String,
    value: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontSize = 12.sp, color = Gray)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Ink)
    }
}

@Composable
private fun DonutChart(
    modifier: Modifier,
    values: List<Float>,
    colors: List<Color>
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 18.dp.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset(
            (size.width - diameter) / 2f,
            (size.height - diameter) / 2f
        )
        var startAngle = -90f

        values.forEachIndexed { index, value ->
            val sweep = value / 100f * 360f - 4f
            drawArc(
                color = colors[index],
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            startAngle += value / 100f * 360f
        }

        drawContext.canvas.nativeCanvas.drawText(
            "¥307,341",
            size.width / 2f - 31.dp.toPx(),
            size.height / 2f + 2.dp.toPx(),
            android.graphics.Paint().apply {
                color = android.graphics.Color.rgb(29, 41, 57)
                textSize = 13.sp.toPx()
                isFakeBoldText = true
                isAntiAlias = true
            }
        )
        drawContext.canvas.nativeCanvas.drawText(
            "总资产",
            size.width / 2f - 17.dp.toPx(),
            size.height / 2f + 19.dp.toPx(),
            android.graphics.Paint().apply {
                color = android.graphics.Color.rgb(113, 128, 150)
                textSize = 9.sp.toPx()
                isAntiAlias = true
            }
        )
    }
}

@Composable
private fun QuickActions() {
    val actions = listOf(
        Triple("转入", Icons.Default.ArrowDownward, Mint),
        Triple("转出", Icons.Default.ArrowUpward, NavyLight),
        Triple("定投计划", Icons.Default.CalendarMonth, Gold),
        Triple("收益账单", Icons.Default.ReceiptLong, Coral)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 17.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            actions.forEach { action ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { }
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(action.third.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = action.second,
                            contentDescription = action.first,
                            tint = action.third,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = action.first,
                        fontSize = 12.sp,
                        color = Ink
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldingsHeader(
    sortType: SortType,
    onSortChanged: (SortType) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "我的持仓",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )
            Text(
                text = "共 4 项产品",
                fontSize = 11.sp,
                color = Gray,
                modifier = Modifier.padding(top = 3.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = White,
            modifier = Modifier.clickable {
                onSortChanged(
                    if (sortType == SortType.INCOME) SortType.AMOUNT else SortType.INCOME
                )
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Sort,
                    contentDescription = "切换排序",
                    tint = Navy,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (sortType == SortType.INCOME) "按收益" else "按金额",
                    color = Navy,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = if (sortType == SortType.INCOME) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    contentDescription = null,
                    tint = Navy,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun HoldingItem(holding: Holding) {
    val incomeColor by animateColorAsState(
        targetValue = if (holding.dailyIncome >= 0) Mint else Coral,
        animationSpec = tween(300),
        label = "incomeColor"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(holding.color.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (holding.category) {
                            "现金管理" -> Icons.Default.AccountBalanceWallet
                            "权益投资" -> Icons.Default.TrendingUp
                            else -> Icons.Default.Savings
                        },
                        contentDescription = null,
                        tint = holding.color,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = holding.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = when (holding.risk) {
                                "低风险" -> MintLight
                                "中风险" -> Color(0xFFFFF1DD)
                                else -> Color(0xFFFFE8E5)
                            },
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = holding.risk,
                                color = when (holding.risk) {
                                    "低风险" -> Color(0xFF168D7F)
                                    "中风险" -> Color(0xFFB77718)
                                    else -> Color(0xFFC94E40)
                                },
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = holding.category,
                            color = Gray,
                            fontSize = 11.sp
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "¥${formatAmount(holding.amount)}",
                        color = Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${if (holding.dailyIncome >= 0) "+" else ""}¥${formatAmount(holding.dailyIncome)}",
                        color = incomeColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = Line)
            Spacer(modifier = Modifier.height(11.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "最新日收益率",
                    fontSize = 11.sp,
                    color = Gray
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${if (holding.rate >= 0) "+" else ""}${holding.rate}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = incomeColor
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (holding.rate >= 0) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = incomeColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

private fun formatAmount(value: Double): String {
    return String.format("%,.2f", value)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AssetDashboardPreview() {
    AssetDashboardTheme {
        AssetDashboardScreen()
    }
}
```