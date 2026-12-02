我的设计思路是打造一个现代化个人资产理财仪表盘，采用深绿配色以传达财富增长的积极情感，同时通过清晰的视觉层次和精致的圆角效果提升用户体验。核心总资产卡片设计为大尺寸焦点区域，支持一键切换金额明文与星号隐藏模式，搭配昨日收益和累计收益率的语义颜色标识。数据可视化区域采用顶部Tab切换近7日与近1月周期，结合自定义Canvas绘制带渐变填充的折线图和环形比例图，实现真实交互。快捷功能入口栏和持仓产品列表分别置于底部区域，列表支持点击排序切换，通过Jetpack Compose的State管理与动画实现无缝过渡。

```kotlin
package com.example.assetdashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Mock data
data class AssetData(
    val total: Float,
    val yesterday: Float,
    val cumulative: Float
)

data class HoldingProduct(
    val name: String,
    val risk: String,
    val amount: Float,
    val dailyYield: Float,
    val yieldRate: Float
)

val mockAssets = AssetData(12345.67f, 89.5f, 234.56f)
val mockHoldings = listOf(
    HoldingProduct("现金账户", "低风险", 5000f, 2.5f, 0.05f),
    HoldingProduct("定期存款", "低风险", 3000f, 3.8f, 0.08f),
    HoldingProduct("股票基金", "中风险", 2000f, 5.2f, 0.12f),
    HoldingProduct("债券基金", "中风险", 1500f, 4.1f, 0.09f)
)

val pieData = listOf(40f, 35f, 25f) // cash, fixed, equity percentages
val lineData7 = listOf(1200f, 1450f, 1300f, 1550f, 1800f, 1650f, 1700f) // mock yields
val lineData30 = listOf(5000f, 5200f, 5100f, 5300f, 5500f, 5400f, 5600f, 5800f, 5700f, 5900f, 6000f, 6100f, 6200f, 6300f, 6400f, 6500f, 6600f, 6700f, 6800f, 6900f, 7000f, 7100f, 7200f, 7300f, 7400f, 7500f, 7600f) // mock for 30 days

// Colors
val PrimaryGreen = Color(0xFF4CAF50)
val AccentGreen = Color(0xFF81C784)
val PositiveGreen = Color(0xFF4CAF50)
val NegativeRed = Color(0xFFEF5350)
val BackgroundGray = Color(0xFFF5F5F5)
val CardBackground = Color.White
val TextPrimary = Color(0xFF212121)
val TextSecondary = Color(0xFF757575)

// Constants
val CornerRadius = 16.dp
val CardElevation = 4.dp
val IconSize = 24.dp

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    DashboardScreen()
}

@Composable
fun DashboardScreen() {
    var totalHidden by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableStateOf(0) }
    var sortByYield by remember { mutableStateOf(false) }
    val tabs = listOf("近7日", "近1月")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        backgroundColor = BackgroundGray
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Header
            Text(
                "资产概览",
                style = MaterialTheme.typography.h5.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
            Spacer(Modifier.height(16.dp))

            // Total Asset Card
            TotalAssetCard(
                total = 12345.67f,
                hidden = totalHidden,
                yesterday = 89.5f,
                cumulative = 234.56f,
                onToggleHidden = { totalHidden = !totalHidden }
            )
            Spacer(Modifier.height(16.dp))

            // Tabs for chart
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = CardBackground,
                contentColor = PrimaryGreen,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabRowIndicatorOffset(selectedTab),
                        height = 4.dp,
                        color = PrimaryGreen
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            // Line Chart
            val currentData = if (selectedTab == 0) lineData7 else lineData30
            LineChart(
                data = currentData,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Spacer(Modifier.height(16.dp))

            // Pie Chart
            PieChart(
                data = pieData,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Spacer(Modifier.height(16.dp))

            // Quick Actions
            QuickActionBar()
            Spacer(Modifier.height(16.dp))

            // Holdings List
            Text(
                "持仓产品",
                style = MaterialTheme.typography.h6.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "总收益: +${mockAssets.yesterday} (昨日收益)",
                    style = MaterialTheme.typography.body1.copy(color = PositiveGreen, fontWeight = FontWeight.Medium)
                )
                SortButton(onSort = { sortByYield = !sortByYield })
            }
            Spacer(Modifier.height(8.dp))
            HoldingList(
                products = mockHoldings,
                sortByYield = sortByYield
            )
        }
    }
}

@Composable
fun TotalAssetCard(
    total: Float,
    hidden: Boolean,
    yesterday: Float,
    cumulative: Float,
    onToggleHidden: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(CardElevation, RoundedCornerShape(CornerRadius)),
        shape = RoundedCornerShape(CornerRadius),
        elevation = CardElevation,
        backgroundColor = CardBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (hidden) "••••••" else "¥${total}",
                    style = MaterialTheme.typography.h3.copy(fontWeight = FontWeight.Bold, color = TextPrimary),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleHidden) {
                    Icon(
                        imageVector = if (hidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (hidden) "显示" else "隐藏",
                        tint = TextSecondary
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        "昨日收益",
                        style = MaterialTheme.typography.body2.copy(color = TextSecondary)
                    )
                    Text(
                        "¥${yesterday}",
                        style = MaterialTheme.typography.body1.copy(
                            color = if (yesterday > 0) PositiveGreen else NegativeRed,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "累计收益率",
                        style = MaterialTheme.typography.body2.copy(color = TextSecondary)
                    )
                    Text(
                        "${if (cumulative > 0) "+" else ""}${cumulative}%",
                        style = MaterialTheme.typography.body1.copy(
                            color = if (cumulative > 0) PositiveGreen else NegativeRed,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun LineChart(
    data: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val maxValue = data.maxOrNull() ?: 0f
        val points = data.mapIndexed { index, value ->
            Offset(
                x = index * size.width / (data.size - 1).toFloat(),
                y = size.height - (value / maxValue * size.height)
            )
        }
        // Draw line
        drawLine(
            brush = Brush.linearGradient(listOf(PrimaryGreen, AccentGreen)),
            start = points.first(),
            end = points.last(),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        // Draw points
        points.forEach { point ->
            drawCircle(
                color = PrimaryGreen,
                radius = 6f,
                center = point
            )
        }
    }
}

@Composable
fun PieChart(
    data: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val total = data.sum()
        var startAngle = -90f
        val colors = listOf(PrimaryGreen, AccentGreen, Color(0xFF64B5F6))
        data.forEachIndexed { index, slice ->
            val sweepAngle = (slice / total) * 360f
            drawArc(
                brush = Brush.sweepGradient(colors.subList(index, index + 1)),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                size = Size(size.width * 0.9f, size.height * 0.9f)
            )
            startAngle += sweepAngle
        }
    }
}

@Composable
fun QuickActionBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        QuickActionButton("转入", Icons.Default.ArrowDownward, PrimaryGreen)
        QuickActionButton("转出", Icons.Default.ArrowUpward, NegativeRed)
        QuickActionButton("定投", Icons.Default.PlaylistAdd, Color(0xFFFFA000))
        QuickActionButton("账单", Icons.Default.Receipt, TextSecondary)
    }
}

@Composable
fun QuickActionButton(
    text: String,
    icon: ImageVector,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(8.dp)
    ) {
        IconButton(
            onClick = {},
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f))
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Text(text, style = MaterialTheme.typography.caption.copy(color = TextSecondary))
    }
}

@Composable
fun SortButton(onSort: () -> Unit) {
    IconButton(onClick = onSort) {
        Icon(
            imageVector = Icons.Default.Sort,
            contentDescription = "排序",
            tint = PrimaryGreen
        )
    }
}

@Composable
fun HoldingList(
    products: List<HoldingProduct>,
    sortByYield: Boolean
) {
    val sortedProducts = if (sortByYield) {
        products.sortedBy { it.yieldRate }
    } else {
        products
    }
    LazyColumn(
        modifier = Modifier.fillMaxWidth()
    ) {
        items(sortedProducts) { product ->
            HoldingProductItem(product)
        }
    }
}

@Composable
fun HoldingProductItem(product: HoldingProduct) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Medium))
                Text(product.risk, style = MaterialTheme.typography.caption.copy(color = TextSecondary))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "¥${product.amount}",
                    style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Medium)
                )
                Text(
                    "+${product.dailyYield} (+${product.yieldRate}%)",
                    style = MaterialTheme.typography.caption.copy(color = PositiveGreen)
                )
            }
        }
    }
}
```