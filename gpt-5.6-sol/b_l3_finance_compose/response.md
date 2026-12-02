设计采用偏中性的暖白背景与深墨色信息层级，并以青绿色作为资产增长与关键操作的主色，降低传统金融页面过度饱和的视觉压力。总资产卡片承担首屏视觉重心，收益走势、资产分布和持仓列表按决策顺序纵向组织，便于快速浏览。折线图使用 Canvas 绘制渐变面积、曲线节点和触摸指示线，环形图同样由 Canvas 实现。金额脱敏、周期切换、图表触摸、持仓排序和产品详情展开均具有真实状态与动画反馈。

```kotlin
package com.example.wealthdashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private val PageBackground = Color(0xFFF6F7F5)
private val SurfaceWhite = Color(0xFFFFFFFF)
private val InkPrimary = Color(0xFF16201D)
private val InkSecondary = Color(0xFF69736F)
private val InkTertiary = Color(0xFF9AA39F)
private val BrandGreen = Color(0xFF147D64)
private val BrandGreenDark = Color(0xFF0D5E4B)
private val BrandMint = Color(0xFFE0F3EC)
private val PositiveRed = Color(0xFFE04F4F)
private val PositiveSoft = Color(0xFFFFECEA)
private val NegativeGreen = Color(0xFF15966F)
private val NegativeSoft = Color(0xFFE6F7F0)
private val Amber = Color(0xFFF2A93B)
private val AmberSoft = Color(0xFFFFF3DC)
private val Blue = Color(0xFF4D78D0)
private val BlueSoft = Color(0xFFEAF0FC)
private val Purple = Color(0xFF8065B6)
private val PurpleSoft = Color(0xFFF1ECFA)
private val BorderColor = Color(0xFFE8ECE9)
private val GridColor = Color(0xFFE9EEEB)

private val WealthColorScheme = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    secondary = Amber,
    background = PageBackground,
    surface = SurfaceWhite,
    onBackground = InkPrimary,
    onSurface = InkPrimary,
    outline = BorderColor
)

private enum class ChartPeriod(val label: String) {
    SevenDays("近7日"),
    OneMonth("近1月")
}

private enum class ProductSort(val label: String) {
    Income("按收益"),
    Amount("按金额")
}

private enum class AssetIconType {
    TransferIn,
    TransferOut,
    Plan,
    Bill,
    EyeOpen,
    EyeClosed,
    ArrowDown,
    Chevron,
    More
}

private data class ChartPoint(
    val label: String,
    val value: Float
)

private data class AssetPart(
    val name: String,
    val amount: String,
    val percent: Float,
    val color: Color
)

private data class WealthProduct(
    val name: String,
    val subtitle: String,
    val riskLabel: String,
    val riskColor: Color,
    val riskBackground: Color,
    val amount: Double,
    val dailyIncome: Double,
    val returnRate: Double,
    val accentColor: Color,
    val detail: String
)

private val SevenDayData = listOf(
    ChartPoint("05/12", 86f),
    ChartPoint("05/13", 102f),
    ChartPoint("05/14", 91f),
    ChartPoint("05/15", 128f),
    ChartPoint("05/16", 117f),
    ChartPoint("05/17", 146f),
    ChartPoint("今天", 158.6f)
)

private val MonthData = listOf(
    ChartPoint("04/19", 72f),
    ChartPoint("04/22", 66f),
    ChartPoint("04/25", 89f),
    ChartPoint("04/28", 81f),
    ChartPoint("05/01", 108f),
    ChartPoint("05/04", 96f),
    ChartPoint("05/07", 124f),
    ChartPoint("05/10", 119f),
    ChartPoint("05/13", 138f),
    ChartPoint("05/16", 146f),
    ChartPoint("今天", 158.6f)
)

private val AssetDistribution = listOf(
    AssetPart("固收", "¥ 328,640.00", 52f, BrandGreen),
    AssetPart("权益", "¥ 196,420.00", 31f, Amber),
    AssetPart("现金", "¥ 107,426.38", 17f, Blue)
)

private val MockProducts = listOf(
    WealthProduct(
        name = "稳盈固收增强 90 天",
        subtitle = "中短债策略 · 每日计息",
        riskLabel = "中低风险",
        riskColor = BrandGreenDark,
        riskBackground = BrandMint,
        amount = 186000.00,
        dailyIncome = 32.48,
        returnRate = 4.26,
        accentColor = BrandGreen,
        detail = "持有 126 天 · 下次可赎回日 05月28日"
    ),
    WealthProduct(
        name = "全球科技精选组合",
        subtitle = "科技主题 · 全球配置",
        riskLabel = "中高风险",
        riskColor = PositiveRed,
        riskBackground = PositiveSoft,
        amount = 128420.00,
        dailyIncome = 86.72,
        returnRate = 12.84,
        accentColor = PositiveRed,
        detail = "持有 286 天 · 最新净值 1.2846"
    ),
    WealthProduct(
        name = "安心现金管理",
        subtitle = "灵活申赎 · 快速到账",
        riskLabel = "低风险",
        riskColor = Blue,
        riskBackground = BlueSoft,
        amount = 107426.38,
        dailyIncome = 7.63,
        returnRate = 1.92,
        accentColor = Blue,
        detail = "持有 68 天 · 可随时转出"
    ),
    WealthProduct(
        name = "价值均衡精选",
        subtitle = "股债均衡 · 动态配置",
        riskLabel = "中风险",
        riskColor = Purple,
        riskBackground = PurpleSoft,
        amount = 110640.00,
        dailyIncome = -18.24,
        returnRate = -1.35,
        accentColor = Purple,
        detail = "持有 42 天 · 最新净值 0.9865"
    )
)

@Composable
fun WealthDashboardPage() {
    var amountVisible by remember { mutableStateOf(true) }
    var chartPeriod by remember { mutableStateOf(ChartPeriod.SevenDays) }
    var productSort by remember { mutableStateOf(ProductSort.Income) }
    var expandedProductIndex by remember { mutableIntStateOf(-1) }

    val sortedProducts = remember(productSort) {
        when (productSort) {
            ProductSort.Income -> MockProducts.sortedByDescending { it.dailyIncome }
            ProductSort.Amount -> MockProducts.sortedByDescending { it.amount }
        }
    }

    MaterialTheme(colorScheme = WealthColorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PageBackground
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item {
                    DashboardHeader()
                }

                item {
                    TotalAssetCard(
                        amountVisible = amountVisible,
                        onVisibilityChange = { amountVisible = !amountVisible }
                    )
                }

                item {
                    QuickActions()
                }

                item {
                    SectionTitle(
                        title = "收益走势",
                        subtitle = "最近收益表现"
                    )
                    EarningsChartCard(
                        period = chartPeriod,
                        onPeriodChange = { chartPeriod = it }
                    )
                }

                item {
                    SectionTitle(
                        title = "资产分布",
                        subtitle = "按当前持仓市值"
                    )
                    AssetDistributionCard()
                }

                item {
                    ProductSectionHeader(
                        sort = productSort,
                        onSortChange = {
                            productSort = when (productSort) {
                                ProductSort.Income -> ProductSort.Amount
                                ProductSort.Amount -> ProductSort.Income
                            }
                            expandedProductIndex = -1
                        }
                    )
                }

                itemsIndexed(
                    items = sortedProducts,
                    key = { _, product -> product.name }
                ) { index, product ->
                    ProductItem(
                        product = product,
                        amountVisible = amountVisible,
                        expanded = expandedProductIndex == index,
                        onClick = {
                            expandedProductIndex =
                                if (expandedProductIndex == index) -1 else index
                        }
                    )
                }

                item {
                    Spacer(
                        modifier = Modifier
                            .height(8.dp)
                            .navigationBarsPadding()
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "我的资产",
                color = InkPrimary,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "财富账户 · 数据更新于 10:24",
                color = InkSecondary,
                fontSize = 12.sp
            )
        }

        Surface(
            modifier = Modifier
                .size(40.dp)
                .clickable(role = Role.Button) {},
            shape = CircleShape,
            color = SurfaceWhite,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
        ) {
            AssetIcon(
                type = AssetIconType.More,
                tint = InkPrimary,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
private fun TotalAssetCard(
    amountVisible: Boolean,
    onVisibilityChange: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(8.dp),
        color = BrandGreenDark
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.035f),
                        radius = size.width * 0.42f,
                        center = Offset(size.width * 0.93f, size.height * 0.03f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.025f),
                        radius = size.width * 0.23f,
                        center = Offset(size.width * 0.77f, size.height * 0.87f)
                    )
                }
                .padding(22.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "总资产（元）",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                interactionSource = remember {
                                    MutableInteractionSource()
                                },
                                indication = null,
                                onClick = onVisibilityChange
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AssetIcon(
                            type = if (amountVisible) {
                                AssetIconType.EyeOpen
                            } else {
                                AssetIconType.EyeClosed
                            },
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (amountVisible) "¥ 632,486.38" else "¥ ••••••••",
                    color = Color.White,
                    fontSize = 33.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(26.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    AssetMetric(
                        modifier = Modifier.weight(1f),
                        label = "昨日收益",
                        value = if (amountVisible) "+¥ 158.60" else "••••••",
                        valueColor = Color(0xFFFFD1C9)
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(Color.White.copy(alpha = 0.14f))
                    )

                    AssetMetric(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 22.dp),
                        label = "累计收益率",
                        value = "+8.64%",
                        valueColor = Color(0xFFFFD1C9)
                    )
                }
            }
        }
    }
}

@Composable
private fun AssetMetric(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: Color
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.62f),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun QuickActions() {
    val actions = listOf(
        Triple("转入", AssetIconType.TransferIn, BrandGreen),
        Triple("转出", AssetIconType.TransferOut, Blue),
        Triple("定投计划", AssetIconType.Plan, Amber),
        Triple("收益账单", AssetIconType.Bill, Purple)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 22.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        actions.forEach { action ->
            QuickActionItem(
                title = action.first,
                icon = action.second,
                color = action.third,
                onClick = {}
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    title: String,
    icon: AssetIconType,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(color.copy(alpha = 0.11f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            AssetIcon(
                type = icon,
                tint = color,
                modifier = Modifier.size(23.dp)
            )
        }
        Spacer(modifier = Modifier.height(9.dp))
        Text(
            text = title,
            color = InkPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = title,
            color = InkPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = subtitle,
            color = InkTertiary,
            fontSize = 11.sp,
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
}

@Composable
private fun EarningsChartCard(
    period: ChartPeriod,
    onPeriodChange: (ChartPeriod) -> Unit
) {
    val points = if (period == ChartPeriod.SevenDays) SevenDayData else MonthData
    var selectedIndex by remember(period) { mutableIntStateOf(points.lastIndex) }
    val chartProgress = remember { Animatable(1f) }

    LaunchedEffect(period) {
        chartProgress.snapTo(0f)
        chartProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 650,
                easing = FastOutSlowInEasing
            )
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(8.dp),
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(top = 18.dp, bottom = 16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "区间累计收益",
                        color = InkSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (period == ChartPeriod.SevenDays) {
                            "+¥ 829.36"
                        } else {
                            "+¥ 2,946.18"
                        },
                        color = PositiveRed,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                PeriodTabs(
                    selected = period,
                    onSelected = onPeriodChange
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            EarningsCanvas(
                points = points,
                selectedIndex = selectedIndex,
                progress = chartProgress.value,
                onIndexSelected = { selectedIndex = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .padding(horizontal = 18.dp)
            )

            ChartAxisLabels(
                points = points,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }
    }
}

@Composable
private fun PeriodTabs(
    selected: ChartPeriod,
    onSelected: (ChartPeriod) -> Unit
) {
    Row(
        modifier = Modifier
            .background(PageBackground, RoundedCornerShape(6.dp))
            .padding(3.dp)
    ) {
        ChartPeriod.entries.forEach { period ->
            val selectedColor by animateColorAsState(
                targetValue = if (selected == period) SurfaceWhite else Color.Transparent,
                animationSpec = tween(220),
                label = "periodBackground"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected == period) InkPrimary else InkSecondary,
                animationSpec = tween(220),
                label = "periodText"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(selectedColor)
                    .clickable(
                        role = Role.Tab,
                        onClick = { onSelected(period) }
                    )
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period.label,
                    color = textColor,
                    fontSize = 12.sp,
                    fontWeight = if (selected == period) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                )
            }
        }
    }
}

@Composable
private fun EarningsCanvas(
    points: List<ChartPoint>,
    selectedIndex: Int,
    progress: Float,
    onIndexSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.pointerInput(points) {
            detectTapGestures { tap ->
                val chartLeft = 4.dp.toPx()
                val chartRight = size.width - 4.dp.toPx()
                val step = (chartRight - chartLeft) / (points.size - 1).coerceAtLeast(1)
                val nearest = ((tap.x - chartLeft) / step)
                    .toInt()
                    .coerceIn(0, points.lastIndex)
                val next = (nearest + 1).coerceAtMost(points.lastIndex)
                val chosen = if (
                    abs(tap.x - (chartLeft + nearest * step)) <=
                    abs(tap.x - (chartLeft + next * step))
                ) {
                    nearest
                } else {
                    next
                }
                onIndexSelected(chosen)
            }
        }
    ) {
        val topPadding = 24.dp.toPx()
        val bottomPadding = 14.dp.toPx()
        val left = 4.dp.toPx()
        val right = size.width - 4.dp.toPx()
        val chartHeight = size.height - topPadding - bottomPadding
        val minimum = points.minOf { it.value }
        val maximum = points.maxOf { it.value }
        val valueRange = (maximum - minimum).coerceAtLeast(1f)
        val horizontalStep = (right - left) / (points.size - 1).coerceAtLeast(1)

        repeat(4) { index ->
            val y = topPadding + chartHeight * index / 3f
            drawLine(
                color = GridColor,
                start = Offset(left, y),
                end = Offset(right, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val offsets = points.mapIndexed { index, point ->
            val normalizedValue = (point.value - minimum) / valueRange
            val x = left + horizontalStep * index
            val targetY = topPadding + chartHeight * (1f - normalizedValue)
            val baselineY = topPadding + chartHeight
            Offset(
                x = x,
                y = baselineY + (targetY - baselineY) * progress
            )
        }

        val linePath = Path().apply {
            offsets.forEachIndexed { index, offset ->
                if (index == 0) {
                    moveTo(offset.x, offset.y)
                } else {
                    val previous = offsets[index - 1]
                    val controlX = (previous.x + offset.x) / 2f
                    cubicTo(
                        controlX,
                        previous.y,
                        controlX,
                        offset.y,
                        offset.x,
                        offset.y
                    )
                }
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(offsets.last().x, topPadding + chartHeight)
            lineTo(offsets.first().x, topPadding + chartHeight)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    BrandGreen.copy(alpha = 0.25f),
                    BrandGreen.copy(alpha = 0.01f)
                ),
                startY = topPadding,
                endY = topPadding + chartHeight
            )
        )

        drawPath(
            path = linePath,
            color = BrandGreen,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        val selected = offsets[selectedIndex.coerceIn(offsets.indices)]

        drawLine(
            color = BrandGreen.copy(alpha = 0.22f),
            start = Offset(selected.x, topPadding),
            end = Offset(selected.x, topPadding + chartHeight),
            strokeWidth = 1.dp.toPx()
        )

        drawCircle(
            color = SurfaceWhite,
            radius = 6.dp.toPx(),
            center = selected
        )
        drawCircle(
            color = BrandGreen,
            radius = 4.dp.toPx(),
            center = selected
        )

        val bubbleWidth = 70.dp.toPx()
        val bubbleHeight = 24.dp.toPx()
        val bubbleLeft = (selected.x - bubbleWidth / 2f)
            .coerceIn(0f, size.width - bubbleWidth)
        val bubbleTop = (selected.y - 36.dp.toPx())
            .coerceAtLeast(0f)

        drawRoundRect(
            color = InkPrimary,
            topLeft = Offset(bubbleLeft, bubbleTop),
            size = Size(bubbleWidth, bubbleHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                6.dp.toPx(),
                6.dp.toPx()
            )
        )

        drawContext.canvas.nativeCanvas.apply {
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = 11.sp.toPx()
                textAlign = android.graphics.Paint.Align.CENTER
                isAntiAlias = true
                typeface = android.graphics.Typeface.create(
                    android.graphics.Typeface.DEFAULT,
                    android.graphics.Typeface.BOLD
                )
            }
            drawText(
                "+¥${points[selectedIndex].value}",
                bubbleLeft + bubbleWidth / 2f,
                bubbleTop + bubbleHeight / 2f -
                    (textPaint.descent() + textPaint.ascent()) / 2f,
                textPaint
            )
        }
    }
}

@Composable
private fun ChartAxisLabels(
    points: List<ChartPoint>,
    modifier: Modifier = Modifier
) {
    val labels = if (points.size <= 7) {
        listOf(points.first(), points[points.size / 2], points.last())
    } else {
        listOf(
            points.first(),
            points[points.size / 3],
            points[points.size * 2 / 3],
            points.last()
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach { point ->
            Text(
                text = point.label,
                color = InkTertiary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun AssetDistributionCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(8.dp),
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center
            ) {
                DonutChart(
                    parts = AssetDistribution,
                    modifier = Modifier.fillMaxSize()
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "总持仓",
                        color = InkTertiary,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "63.25万",
                        color = InkPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(24.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AssetDistribution.forEach { part ->
                    DistributionLegend(part = part)
                }
            }
        }
    }
}

@Composable
private fun DonutChart(
    parts: List<AssetPart>,
    modifier: Modifier = Modifier
) {
    val animation = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        animation.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 900,
                easing = FastOutSlowInEasing
            )
        )
    }

    Canvas(modifier = modifier.aspectRatio(1f)) {
        val strokeWidth = 15.dp.toPx()
        val gapAngle = 3f
        val diameter = size.minDimension - strokeWidth
        val arcSize = Size(diameter, diameter)
        val topLeft = Offset(
            (size.width - diameter) / 2f,
            (size.height - diameter) / 2f
        )

        drawArc(
            color = GridColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(strokeWidth, cap = StrokeCap.Round)
        )

        var startAngle = -90f
        parts.forEach { part ->
            val fullSweep = 360f * part.percent / 100f
            val animatedSweep = (fullSweep - gapAngle) * animation.value
            drawArc(
                color = part.color,
                startAngle = startAngle,
                sweepAngle = animatedSweep.coerceAtLeast(0f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            startAngle += fullSweep
        }
    }
}

@Composable
private fun DistributionLegend(part: AssetPart) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(part.color, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = part.name,
                    color = InkSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${part.percent.toInt()}%",
                    color = part.color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = part.amount,
                color = InkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ProductSectionHeader(
    sort: ProductSort,
    onSortChange: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 16.dp, top = 28.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "我的持仓",
            color = InkPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable(role = Role.Button, onClick = onSortChange)
                .background(SurfaceWhite)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = sort.label,
                color = InkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(5.dp))
            AssetIcon(
                type = AssetIconType.ArrowDown,
                tint = InkSecondary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun ProductItem(
    product: WealthProduct,
    amountVisible: Boolean,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(250),
        label = "chevronRotation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .animateContentSize(animationSpec = tween(280))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = SurfaceWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
    ) {
        Column {
            Row(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(42.dp)
                        .background(product.accentColor, RoundedCornerShape(2.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = product.name,
                            color = InkPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        RiskTag(product = product)
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = product.subtitle,
                        color = InkTertiary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(15.dp)) {
                        rotate(rotation) {
                            val path = Path().apply {
                                moveTo(size.width * 0.2f, size.height * 0.38f)
                                lineTo(size.width * 0.5f, size.height * 0.68f)
                                lineTo(size.width * 0.8f, size.height * 0.38f)
                            }
                            drawPath(
                                path = path,
                                color = InkTertiary,
                                style = Stroke(
                                    width = 1.7.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            )
                        }
                    }
                }
            }

            Divider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = BorderColor,
                thickness = 1.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                ProductMetric(
                    modifier = Modifier.weight(1.25f),
                    label = "持有金额",
                    value = if (amountVisible) {
                        formatCurrency(product.amount)
                    } else {
                        "¥ ••••••"
                    },
                    valueColor = InkPrimary
                )

                ProductMetric(
                    modifier = Modifier.weight(1f),
                    label = "最新日收益",
                    value = if (amountVisible) {
                        formatSignedCurrency(product.dailyIncome)
                    } else {
                        "••••••"
                    },
                    valueColor = incomeColor(product.dailyIncome)
                )

                ProductMetric(
                    modifier = Modifier.weight(0.75f),
                    label = "收益率",
                    value = formatSignedPercent(product.returnRate),
                    valueColor = incomeColor(product.returnRate),
                    alignment = Alignment.End
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(180)) +
                    slideInVertically(tween(220)) { -it / 3 },
                exit = fadeOut(tween(120)) +
                    slideOutVertically(tween(180)) { -it / 3 }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PageBackground.copy(alpha = 0.72f))
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.detail,
                        color = InkSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "查看详情",
                        color = BrandGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RiskTag(product: WealthProduct) {
    Box(
        modifier = Modifier
            .background(
                color = product.riskBackground,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = product.riskLabel,
            color = product.riskColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun ProductMetric(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: Color,
    alignment: Alignment.Horizontal = Alignment.Start
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        Text(
            text = label,
            color = InkTertiary,
            fontSize = 10.sp,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            textAlign = when (alignment) {
                Alignment.End -> TextAlign.End
                Alignment.CenterHorizontally -> TextAlign.Center
                else -> TextAlign.Start
            }
        )
    }
}

@Composable
private fun AssetIcon(
    type: AssetIconType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.aspectRatio(1f)) {
        val stroke = 1.8.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)

        when (type) {
            AssetIconType.TransferIn -> {
                drawCircle(
                    color = tint,
                    radius = size.minDimension * 0.37f,
                    center = center,
                    style = Stroke(stroke)
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.5f, size.height * 0.23f),
                    end = Offset(size.width * 0.5f, size.height * 0.67f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.34f, size.height * 0.51f),
                    end = Offset(size.width * 0.5f, size.height * 0.67f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.66f, size.height * 0.51f),
                    end = Offset(size.width * 0.5f, size.height * 0.67f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }

            AssetIconType.TransferOut -> {
                drawCircle(
                    color = tint,
                    radius = size.minDimension * 0.37f,
                    center = center,
                    style = Stroke(stroke)
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.5f, size.height * 0.77f),
                    end = Offset(size.width * 0.5f, size.height * 0.33f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.34f, size.height * 0.49f),
                    end = Offset(size.width * 0.5f, size.height * 0.33f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.66f, size.height * 0.49f),
                    end = Offset(size.width * 0.5f, size.height * 0.33f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }

            AssetIconType.Plan -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(size.width * 0.18f, size.height * 0.23f),
                    size = Size(size.width * 0.64f, size.height * 0.59f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        size.width * 0.08f
                    ),
                    style = Stroke(stroke)
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.18f, size.height * 0.4f),
                    end = Offset(size.width * 0.82f, size.height * 0.4f),
                    strokeWidth = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.35f, size.height * 0.15f),
                    end = Offset(size.width * 0.35f, size.height * 0.3f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.65f, size.height * 0.15f),
                    end = Offset(size.width * 0.65f, size.height * 0.3f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = tint,
                    radius = size.width * 0.055f,
                    center = Offset(size.width * 0.38f, size.height * 0.59f)
                )
                drawCircle(
                    color = tint,
                    radius = size.width * 0.055f,
                    center = Offset(size.width * 0.62f, size.height * 0.59f)
                )
            }

            AssetIconType.Bill -> {
                val path = Path().apply {
                    moveTo(size.width * 0.25f, size.height * 0.16f)
                    lineTo(size.width * 0.75f, size.height * 0.16f)
                    lineTo(size.width * 0.75f, size.height * 0.84f)
                    lineTo(size.width * 0.64f, size.height * 0.77f)
                    lineTo(size.width * 0.53f, size.height * 0.84f)
                    lineTo(size.width * 0.42f, size.height * 0.77f)
                    lineTo(size.width * 0.31f, size.height * 0.84f)
                    lineTo(size.width * 0.25f, size.height * 0.8f)
                    close()
                }
                drawPath(path, tint, style = Stroke(stroke))
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.36f, size.height * 0.38f),
                    end = Offset(size.width * 0.64f, size.height * 0.38f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.36f, size.height * 0.55f),
                    end = Offset(size.width * 0.64f, size.height * 0.55f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }

            AssetIconType.EyeOpen -> {
                val path = Path().apply {
                    moveTo(size.width * 0.08f, size.height * 0.5f)
                    cubicTo(
                        size.width * 0.27f,
                        size.height * 0.19f,
                        size.width * 0.73f,
                        size.height * 0.19f,
                        size.width * 0.92f,
                        size.height * 0.5f
                    )
                    cubicTo(
                        size.width * 0.73f,
                        size.height * 0.81f,
                        size.width * 0.27f,
                        size.height * 0.81f,
                        size.width * 0.08f,
                        size.height * 0.5f
                    )
                }
                drawPath(path, tint, style = Stroke(stroke, cap = StrokeCap.Round))
                drawCircle(
                    color = tint,
                    radius = size.width * 0.13f,
                    center = center,
                    style = Stroke(stroke)
                )
            }

            AssetIconType.EyeClosed -> {
                val path = Path().apply {
                    moveTo(size.width * 0.1f, size.height * 0.53f)
                    cubicTo(
                        size.width * 0.29f,
                        size.height * 0.76f,
                        size.width * 0.71f,
                        size.height * 0.76f,
                        size.width * 0.9f,
                        size.height * 0.53f
                    )
                }
                drawPath(path, tint, style = Stroke(stroke, cap = StrokeCap.Round))
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.18f, size.height * 0.72f),
                    end = Offset(size.width * 0.1f, size.height * 0.82f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.5f, size.height * 0.78f),
                    end = Offset(size.width * 0.5f, size.height * 0.92f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.82f, size.height * 0.72f),
                    end = Offset(size.width * 0.9f, size.height * 0.82f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }

            AssetIconType.ArrowDown -> {
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.5f, size.height * 0.18f),
                    end = Offset(size.width * 0.5f, size.height * 0.72f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.25f, size.height * 0.5f),
                    end = Offset(size.width * 0.5f, size.height * 0.75f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.75f, size.height * 0.5f),
                    end = Offset(size.width * 0.5f, size.height * 0.75f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }

            AssetIconType.Chevron -> {
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.25f, size.height * 0.4f),
                    end = Offset(size.width * 0.5f, size.height * 0.65f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.75f, size.height * 0.4f),
                    end = Offset(size.width * 0.5f, size.height * 0.65f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }

            AssetIconType.More -> {
                listOf(0.25f, 0.5f, 0.75f).forEach { x ->
                    drawCircle(
                        color = tint,
                        radius = size.width * 0.065f,
                        center = Offset(size.width * x, size.height * 0.5f)
                    )
                }
            }
        }
    }
}

private fun incomeColor(value: Double): Color {
    return when {
        value > 0.0 -> PositiveRed
        value < 0.0 -> NegativeGreen
        else -> InkSecondary
    }
}

private fun formatCurrency(value: Double): String {
    return "¥ " + String.format("%,.2f", value)
}

private fun formatSignedCurrency(value: Double): String {
    val prefix = if (value >= 0.0) "+" else "-"
    return "$prefix¥ " + String.format("%,.2f", abs(value))
}

private fun formatSignedPercent(value: Double): String {
    val prefix = if (value >= 0.0) "+" else "-"
    return "$prefix" + String.format("%.2f", abs(value)) + "%"
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    backgroundColor = 0xFFF6F7F5
)
@Composable
private fun WealthDashboardPreview() {
    WealthDashboardPage()
}
```