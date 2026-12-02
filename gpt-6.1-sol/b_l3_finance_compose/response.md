设计上采用深海蓝作为资产核心卡片的主色，搭配暖白背景与青绿色收益强调色，建立清晰、克制的视觉层级。资产卡片优先呈现总资产、昨日收益和累计收益率；隐私切换、周期切换与排序均为真实可交互状态。走势区域用 Canvas 绘制带渐变填充的折线图，资产分布用环形图表达，快捷操作和持仓列表则兼顾信息密度与易读性。以下为可直接放入单个 Kotlin 文件的实现，使用 Jetpack Compose 与 Material 3。

```kotlin
package com.example.assetdashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

private val PageBackground = Color(0xFFF5F7FA)
private val Ink = Color(0xFF172536)
private val MutedInk = Color(0xFF8693A1)
private val CardWhite = Color(0xFFFFFFFF)
private val Navy = Color(0xFF173B58)
private val NavyLight = Color(0xFF285879)
private val AccentMint = Color(0xFF45D6B0)
private val Positive = Color(0xFFE65D58)
private val Negative = Color(0xFF21A67A)
private val SoftLine = Color(0xFFE9EEF2)
private val CashColor = Color(0xFF55C9A8)
private val FixedColor = Color(0xFF6B9DE8)
private val EquityColor = Color(0xFFFFB65E)

private data class Holding(
    val name: String,
    val category: String,
    val risk: String,
    val amount: Double,
    val dailyIncome: Double,
    val rate: Double,
    val color: Color
)

private enum class ChartPeriod(val label: String) {
    WEEK("近 7 日"),
    MONTH("近 1 月")
}

private enum class SortMode(val label: String) {
    INCOME("按收益"),
    AMOUNT("按金额")
}

private val mockHoldings = listOf(
    Holding("安盈稳健 30 天", "固收理财", "低风险", 85620.50, 18.32, 3.82, FixedColor),
    Holding("星河成长精选", "混合基金", "中风险", 42680.00, -8.45, 2.16, EquityColor),
    Holding("日日添利现金+", "现金管理", "低风险", 28500.00, 2.16, 2.71, CashColor),
    Holding("远航指数增强", "权益基金", "中高风险", 18750.80, 12.68, 5.24, Color(0xFF9B83D8))
)

@Composable
fun AssetDashboardScreen() {
    var amountVisible by remember { mutableStateOf(true) }
    var selectedPeriod by remember { mutableStateOf(ChartPeriod.WEEK) }
    var sortMode by remember { mutableStateOf(SortMode.INCOME) }
    var selectedAction by remember { mutableStateOf<String?>(null) }

    val sortedHoldings = remember(sortMode) {
        when (sortMode) {
            SortMode.INCOME -> mockHoldings.sortedByDescending { it.dailyIncome }
            SortMode.AMOUNT -> mockHoldings.sortedByDescending { it.amount }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 18.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeaderSection()
        }
        item {
            TotalAssetCard(
                visible = amountVisible,
                onToggleVisibility = { amountVisible = !amountVisible }
            )
        }
        item {
            TrendCard(
                selectedPeriod = selectedPeriod,
                onPeriodSelected = { selectedPeriod = it }
            )
        }
        item {
            QuickActions(
                selectedAction = selectedAction,
                onActionClick = { selectedAction = it }
            )
        }
        item {
            DistributionCard()
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "我的持仓",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Ink
                    )
                    Text(
                        text = "共 ${mockHoldings.size} 只产品",
                        fontSize = 12.sp,
                        color = MutedInk,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE9EEF3))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SortMode.values().forEach { mode ->
                        val selected = sortMode == mode
                        Text(
                            text = mode.label,
                            color = if (selected) Navy else MutedInk,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) CardWhite else Color.Transparent)
                                .clickable { sortMode = mode }
                                .padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
        items(sortedHoldings, key = { it.name }) { holding ->
            HoldingRow(holding = holding, visible = amountVisible)
        }
        item {
            Text(
                text = "理财有风险，投资需谨慎",
                color = MutedInk,
                fontSize = 11.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun HeaderSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "财富",
                color = Ink,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "让每一份积累，都看得见",
                color = MutedInk,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(CardWhite),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "↗", color = Navy, fontSize = 21.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun TotalAssetCard(
    visible: Boolean,
    onToggleVisibility: () -> Unit
) {
    val animatedMint by animateColorAsState(
        targetValue = if (visible) AccentMint else Color(0xFF83CDBB),
        animationSpec = tween(350),
        label = "assetAccent"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(Navy, NavyLight)))
            .padding(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("总资产", fontSize = 14.sp, color = Color(0xFFC1D1DE))
                Spacer(Modifier.width(9.dp))
                Text(
                    text = if (visible) "◉" else "◎",
                    color = Color(0xFFC1D1DE),
                    fontSize = 16.sp,
                    modifier = Modifier.clickable(onClick = onToggleVisibility)
                )
            }
            Text(
                text = "资产明细  ›",
                color = Color(0xFFC1D1DE),
                fontSize = 12.sp
            )
        }

        AnimatedContent(
            targetState = visible,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "assetVisibility"
        ) { isVisible ->
            Text(
                text = if (isVisible) "¥ 175,551.30" else "¥ ******.**",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
                modifier = Modifier.padding(top = 10.dp, bottom = 18.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(17.dp))
                .background(Color(0x1FFFFFFF))
                .padding(horizontal = 15.dp, vertical = 13.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("昨日收益", color = Color(0xFFC1D1DE), fontSize = 11.sp)
                Text(
                    text = if (visible) "+¥ 24.71" else "+¥ ****",
                    color = animatedMint,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
            Box(
                Modifier
                    .width(1.dp)
                    .height(35.dp)
                    .background(Color(0x40FFFFFF))
                    .align(Alignment.CenterVertically)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text("累计收益率", color = Color(0xFFC1D1DE), fontSize = 11.sp)
                Text(
                    text = "+3.68%",
                    color = animatedMint,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun TrendCard(
    selectedPeriod: ChartPeriod,
    onPeriodSelected: (ChartPeriod) -> Unit
) {
    val values = if (selectedPeriod == ChartPeriod.WEEK) {
        listOf(0.38f, 0.46f, 0.41f, 0.59f, 0.53f, 0.72f, 0.68f, 0.88f)
    } else {
        listOf(0.24f, 0.37f, 0.32f, 0.48f, 0.43f, 0.56f, 0.51f, 0.68f, 0.63f, 0.78f, 0.72f, 0.91f)
    }
    val progress by animateFloatAsState(
        targetValue = if (selectedPeriod == ChartPeriod.WEEK) 1f else 0.86f,
        animationSpec = tween(450),
        label = "chartProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardWhite)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text("收益走势", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (selectedPeriod == ChartPeriod.WEEK) "近 7 日累计收益" else "近 1 月累计收益",
                    color = MutedInk,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(PageBackground)
                    .padding(3.dp)
            ) {
                ChartPeriod.values().forEach { period ->
                    val selected = period == selectedPeriod
                    Text(
                        text = period.label,
                        color = if (selected) Navy else MutedInk,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CardWhite else Color.Transparent)
                            .clickable { onPeriodSelected(period) }
                            .padding(horizontal = 9.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.padding(top = 13.dp)
        ) {
            Text("+¥ 286.42", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "  +2.8%",
                color = Negative,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .padding(top = 10.dp)
        ) {
            val left = 5.dp.toPx()
            val right = size.width - 5.dp.toPx()
            val top = 8.dp.toPx()
            val bottom = size.height - 18.dp.toPx()
            val chartHeight = bottom - top
            val chartWidth = right - left

            for (index in 0..2) {
                val y = top + chartHeight * index / 2f
                drawLine(
                    color = SoftLine,
                    start = Offset(left, y),
                    end = Offset(right, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val points = values.mapIndexed { index, value ->
                Offset(
                    x = left + chartWidth * index / (values.size - 1).toFloat(),
                    y = bottom - chartHeight * value
                )
            }

            val linePath = Path().apply {
                points.forEachIndexed { index, point ->
                    if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                }
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, bottom)
                lineTo(points.first().x, bottom)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x6645C9A7), Color(0x0845C9A7)),
                    startY = top,
                    endY = bottom
                )
            )
            drawPath(
                path = linePath,
                color = Color(0xFF3BB99A),
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )
            val lastPoint = points.last()
            drawCircle(Color.White, radius = 5.dp.toPx(), center = lastPoint)
            drawCircle(Color(0xFF3BB99A), radius = 3.dp.toPx(), center = lastPoint)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("06/12", "06/14", "06/16", "06/18").forEach {
                Text(it, color = MutedInk, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun QuickActions(
    selectedAction: String?,
    onActionClick: (String) -> Unit
) {
    val actions = listOf(
        "转入" to "↓",
        "转出" to "↑",
        "定投计划" to "↻",
        "收益账单" to "▤"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardWhite)
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        actions.forEach { (label, symbol) ->
            val isSelected = selectedAction == label
            val iconColor = if (isSelected) Color.White else Navy
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onActionClick(label) }
                    .padding(horizontal = 9.dp, vertical = 1.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) Navy else Color(0xFFEEF5F7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = symbol,
                        color = iconColor,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = label,
                    color = if (isSelected) Navy else Color(0xFF536170),
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(top = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun DistributionCard() {
    val segments = listOf(
        Triple("现金管理", 25f, CashColor),
        Triple("固收理财", 49f, FixedColor),
        Triple("权益投资", 26f, EquityColor)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardWhite)
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("资产分布", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("配置更均衡，收益更从容", color = MutedInk, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(13.dp))
            segments.forEach { (label, percent, color) ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Text(
                        text = label,
                        color = Color(0xFF667481),
                        fontSize = 11.sp,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 7.dp)
                    )
                    Text(
                        text = "${percent.toInt()}%",
                        color = Ink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(126.dp)
                .padding(start = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val diameter = max(0f, size.minDimension - stroke)
                var startAngle = -90f
                segments.forEach { (_, percent, color) ->
                    val sweep = 360f * percent / 100f
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweep - 3f,
                        useCenter = false,
                        topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2),
                        size = Size(diameter, diameter),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("配置", color = MutedInk, fontSize = 10.sp)
                Text("均衡", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HoldingRow(holding: Holding, visible: Boolean) {
    val incomeColor = if (holding.dailyIncome >= 0) Negative else Negative
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CardWhite)
            .padding(horizontal = 15.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(39.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(holding.color.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = holding.name.take(1),
                    color = holding.color,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 11.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = holding.name,
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = holding.risk,
                        color = holding.color,
                        fontSize = 9.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(holding.color.copy(alpha = 0.11f))
                            .padding(horizontal = 5.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = holding.category,
                    color = MutedInk,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (visible) "¥ ${String.format("%,.2f", holding.amount)}" else "¥ ******",
                    color = Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (visible) {
                        "${if (holding.dailyIncome >= 0) "+" else ""}¥ ${String.format("%.2f", holding.dailyIncome)}"
                    } else {
                        "¥ ****"
                    },
                    color = incomeColor,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 50.dp, top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("持仓收益率", color = MutedInk, fontSize = 10.sp)
            Text(
                text = "${if (holding.rate >= 0) "+" else ""}${String.format("%.2f", holding.rate)}%",
                color = if (holding.rate >= 0) Negative else Negative,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AssetDashboardPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PageBackground
        ) {
            AssetDashboardScreen()
        }
    }
}
```