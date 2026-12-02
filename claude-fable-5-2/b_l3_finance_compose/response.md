## 设计思路

采用深色系金融风格，以深蓝灰为背景底色，配合渐变卡片与柔和阴影营造层次感。使用语义化色彩：绿色表示收益上涨、红色表示亏损、金色作为强调色。排版遵循 16/12/8dp 节奏，圆角规范为 20/16/12dp 三级递减。核心交互包括总资产脱敏开关（带淡入淡出动画）、图表周期切换（带滑动指示器过渡）、产品列表排序切换（带重排动画）。图表采用 Canvas 绘制，折线图使用贝塞尔曲线与渐变填充，环形图使用扇形绘制配合图例。整体强调信息密度与操作效率的平衡。

```kotlin
package com.example.wealthdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

object WealthColors {
    val Background = Color(0xFF0A1628)
    val Surface = Color(0xFF152238)
    val CardGradientStart = Color(0xFF1E3A5F)
    val CardGradientEnd = Color(0xFF152849)
    val ProfitGreen = Color(0xFF00D59E)
    val LossRed = Color(0xFFFF5757)
    val AccentGold = Color(0xFFFFB84D)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF8B9DB8)
    val TextTertiary = Color(0xFF5A6B82)
    val DividerColor = Color(0xFF1F3550)
    val ChartLineGreen = Color(0xFF00E5AC)
    val ChartFillStart = Color(0x4000E5AC)
    val ChartFillEnd = Color(0x0000E5AC)
}

data class FinancialProduct(
    val name: String,
    val riskLevel: String,
    val holdingAmount: Double,
    val dailyProfit: Double,
    val profitRate: Double
)

data class ChartDataPoint(val value: Double, val label: String)

object MockData {
    val sevenDayData = listOf(
        ChartDataPoint(125.5, "1/6"),
        ChartDataPoint(238.2, "1/7"),
        ChartDataPoint(-58.3, "1/8"),
        ChartDataPoint(315.8, "1/9"),
        ChartDataPoint(428.6, "1/10"),
        ChartDataPoint(186.4, "1/11"),
        ChartDataPoint(543.2, "1/12")
    )

    val oneMonthData = listOf(
        ChartDataPoint(1250.0, "12/13"),
        ChartDataPoint(1580.0, "12/18"),
        ChartDataPoint(2100.0, "12/23"),
        ChartDataPoint(1820.0, "12/28"),
        ChartDataPoint(2340.0, "1/2"),
        ChartDataPoint(2680.0, "1/7"),
        ChartDataPoint(2543.2, "1/12")
    )

    val products = listOf(
        FinancialProduct("稳健增利债券基金A", "低风险", 125800.00, 68.52, 0.42),
        FinancialProduct("天弘优选成长混合", "中风险", 86300.00, 234.18, 1.86),
        FinancialProduct("招银智选活期+", "极低风险", 234500.00, 18.76, 0.08),
        FinancialProduct("华安科技动力股票", "高风险", 48200.00, -125.44, -2.13)
    )

    data class AssetDistribution(val name: String, val amount: Double, val color: Color)

    val assetDistribution = listOf(
        AssetDistribution("现金理财", 234500.0, Color(0xFF4A90E2)),
        AssetDistribution("固收产品", 125800.0, Color(0xFF7B68EE)),
        AssetDistribution("权益产品", 134500.0, Color(0xFFFFB84D))
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WealthDashboardScreen()
            }
        }
    }
}

@Composable
fun WealthDashboardScreen() {
    var isAmountVisible by remember { mutableStateOf(true) }
    var selectedChartPeriod by remember { mutableStateOf(0) }
    var sortByProfit by remember { mutableStateOf(true) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WealthColors.Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
                .padding(top = 24.dp, bottom = 32.dp)
        ) {
            TotalAssetCard(
                isVisible = isAmountVisible,
                onVisibilityToggle = { isAmountVisible = !isAmountVisible }
            )

            Spacer(modifier = Modifier.height(20.dp))

            ChartSection(
                selectedPeriod = selectedChartPeriod,
                onPeriodChange = { selectedChartPeriod = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            AssetDistributionCard()

            Spacer(modifier = Modifier.height(20.dp))

            QuickActionsRow()

            Spacer(modifier = Modifier.height(24.dp))

            HoldingsSection(
                sortByProfit = sortByProfit,
                onSortChange = { sortByProfit = !sortByProfit }
            )
        }
    }
}

@Composable
fun TotalAssetCard(isVisible: Boolean, onVisibilityToggle: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(0.4f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(WealthColors.CardGradientStart, WealthColors.CardGradientEnd)
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "总资产（元）",
                        color = WealthColors.TextSecondary,
                        fontSize = 14.sp
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = rememberRipple(bounded = false, radius = 18.dp),
                                onClick = onVisibilityToggle
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isVisible) "👁" else "🙈",
                            fontSize = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(animationSpec = tween(300)),
                    exit = fadeOut(animationSpec = tween(300))
                ) {
                    Text(
                        text = "494,800.00",
                        color = WealthColors.TextPrimary,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                AnimatedVisibility(
                    visible = !isVisible,
                    enter = fadeIn(animationSpec = tween(300)),
                    exit = fadeOut(animationSpec = tween(300))
                ) {
                    Text(
                        text = "******",
                        color = WealthColors.TextPrimary,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "昨日收益（元）",
                            color = WealthColors.TextTertiary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isVisible) "+196.02" else "****",
                            color = WealthColors.ProfitGreen,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "累计收益率",
                            color = WealthColors.TextTertiary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isVisible) "+12.86%" else "****",
                            color = WealthColors.ProfitGreen,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChartSection(selectedPeriod: Int, onPeriodChange: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WealthColors.Surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "收益走势",
                    color = WealthColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )

                PeriodSelector(
                    selectedIndex = selectedPeriod,
                    onSelectionChange = onPeriodChange
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val chartData = if (selectedPeriod == 0) MockData.sevenDayData else MockData.oneMonthData
            LineChart(data = chartData)
        }
    }
}

@Composable
fun PeriodSelector(selectedIndex: Int, onSelectionChange: (Int) -> Unit) {
    val options = listOf("近7日", "近1月")
    
    Box(
        modifier = Modifier
            .background(WealthColors.Background, RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        Row {
            options.forEachIndexed { index, label ->
                val isSelected = selectedIndex == index
                val backgroundColor by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                    label = "bgAnim"
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            WealthColors.AccentGold.copy(alpha = backgroundColor * 0.3f)
                        )
                        .clickable { onSelectionChange(index) }
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) WealthColors.AccentGold else WealthColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun LineChart(data: List<ChartDataPoint>) {
    var animationProgress by remember { mutableStateOf(0f) }

    LaunchedEffect(data) {
        animationProgress = 0f
        androidx.compose.animation.core.animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(1200, easing = FastOutSlowInEasing)
        ) { value, _ ->
            animationProgress = value
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val width = size.width
        val height = size.height
        val padding = 40f
        val chartWidth = width - padding * 2
        val chartHeight = height - padding * 2

        val maxValue = data.maxOf { kotlin.math.abs(it.value) } * 1.2
        val minValue = -maxValue
        val range = maxValue - minValue

        val pointSpacing = chartWidth / (data.size - 1)

        val zeroY = padding + chartHeight * (maxValue / range)

        drawLine(
            color = WealthColors.DividerColor,
            start = Offset(padding, zeroY),
            end = Offset(width - padding, zeroY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
        )

        val animatedData = data.take((data.size * animationProgress).toInt().coerceAtLeast(1))

        if (animatedData.size >= 2) {
            val path = Path()
            val fillPath = Path()

            animatedData.forEachIndexed { index, point ->
                val x = padding + index * pointSpacing
                val y = padding + chartHeight * ((maxValue - point.value) / range)

                if (index == 0) {
                    path.moveTo(x, y)
                    fillPath.moveTo(x, zeroY)
                    fillPath.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }

            fillPath.lineTo(padding + (animatedData.size - 1) * pointSpacing, zeroY)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(WealthColors.ChartFillStart, WealthColors.ChartFillEnd),
                    startY = padding,
                    endY = padding + chartHeight
                )
            )

            drawPath(
                path = path,
                color = WealthColors.ChartLineGreen,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            animatedData.forEachIndexed { index, _ ->
                val x = padding + index * pointSpacing
                val y = padding + chartHeight * ((maxValue - animatedData[index].value) / range)

                drawCircle(
                    color = WealthColors.ChartLineGreen,
                    radius = 5.dp.toPx(),
                    center = Offset(x, y)
                )
                drawCircle(
                    color = WealthColors.Background,
                    radius = 3.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }

        data.forEachIndexed { index, point ->
            val x = padding + index * pointSpacing
            drawIntoCanvas { canvas ->
                val paint = android.graphics.Paint().apply {
                    color = WealthColors.TextTertiary.toArgb()
                    textSize = 11.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                canvas.nativeCanvas.drawText(
                    point.label,
                    x,
                    height - 10f,
                    paint
                )
            }
        }
    }
}

@Composable
fun AssetDistributionCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WealthColors.Surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "资产分布",
                color = WealthColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fil