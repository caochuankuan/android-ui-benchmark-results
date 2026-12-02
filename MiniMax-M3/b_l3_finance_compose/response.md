**设计思路简述**

1. 采用深色金融风「墨黑底 + 金色强调」方案，营造专业理财质感；正收益用薄荷绿、负收益用珊瑚红，形成清晰的涨跌语义。
2. 总资产卡片作为视觉锚点，大字号等宽数字排版，眼睛图标切换脱敏时数字带位移动画过渡。
3. 走势折线图用 Canvas 手绘，带路径插值动画与渐变填充；周期 Tab 切换用胶囊指示器平移动画。
4. 环形资产分布图用 `drawArc` 三段圆环 + 中心文字，入场时扫角动画。
5. 持仓列表排序切换使用 `AnimatedContent` + 卡片圆角统一 16dp，间距采用 4/8/12/16 的 4dp 网格体系。

```kotlin
package com.example.wealthdashboard

import android.graphics.Paint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import kotlin.random.Random

// ==================== 配色常量 ====================
object Palette {
    val Bg = Color(0xFF0E1117)
    val Card = Color(0xFF171C26)
    val CardAlt = Color(0xFF1E2532)
    val Gold = Color(0xFFE8C36A)
    val GoldDeep = Color(0xFFB98F3E)
    val Green = Color(0xFF4CD9A0)
    val Red = Color(0xFFFF6B6B)
    val TextMain = Color(0xFFF2F4F8)
    val TextSub = Color(0xFF8B93A3)
    val TextFaint = Color(0xFF5A6272)
    val Divider = Color(0xFF252C3A)
    val CashColor = Color(0xFFE8C36A)   // 现金 - 金
    val BondColor = Color(0xFF6FA8F5)   // 固收 - 蓝
    val EquityColor = Color(0xFFB985F0) // 权益 - 紫
}

// ==================== Mock 数据 ====================
data class TrendPoint(val label: String, val value: Float)

data class Holding(
    val name: String,
    val type: String,
    val risk: String,
    val riskColor: Color,
    val amount: Double,
    val dailyProfit: Double,
    val profitRate: Double
)

val weekTrend = listOf(
    TrendPoint("周一", 104520f), TrendPoint("周二", 105230f), TrendPoint("周三", 104870f),
    TrendPoint("周四", 106110f), TrendPoint("周五", 107340f), TrendPoint("周六", 107020f),
    TrendPoint("周日", 108265f)
)
val monthTrend = listOf(
    TrendPoint("1周", 98200f), TrendPoint("2周", 100450f), TrendPoint("3周", 99300f),
    TrendPoint("4周", 103100f), TrendPoint("5周", 104800f), TrendPoint("6周", 103200f),
    TrendPoint("7周", 105900f), TrendPoint("8周", 108265f)
)

val holdings = listOf(
    Holding("稳赢季季宝", "固收", "R2 中低", Palette.BondColor, 58200.00, 6.42, 0.011),
    Holding("沪深300指数增强", "权益", "R4 中高", Palette.EquityColor, 32450.80, -128.55, -0.394),
    Holding("活期现金管家", "现金", "R1 低", Palette.CashColor, 12200.00, 1.08, 0.009),
    Holding("全球精选FOF", "权益", "R3 中", Palette.Green, 5415.20, 22.36, 0.413)
)

val assets = listOf(
    Triple("现金", 12200.0, Palette.CashColor),
    Triple("固收", 58200.0, Palette.BondColor),
    Triple("权益", 37866.0, Palette.EquityColor)
)

// ==================== 工具函数 ====================
fun formatMoney(v: Double): String = "%,.2f".format(v)
fun formatSigned(v: Double): String = (if (v >= 0) "+" else "") + "%,.2f".format(v)

// ==================== 主页面 ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WealthDashboardScreen() {
    var hidden by remember { mutableStateOf(false) }
    var sortByProfit by remember { mutableStateOf(true) }

    Surface(color = Palette.Bg, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            TopBar()
            Spacer(Modifier.height(20.dp))
            AssetCard(total = 108265.0, yesterday = 152.36, cumRate = 8.62, hidden = hidden,
                onToggle = { hidden = !hidden })
            Spacer(Modifier.height(16.dp))
            TrendSection()
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DistributionChart(Modifier.weight(1.1f))
                QuickActions(Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            HoldingSection(sortByProfit, onToggleSort = { sortByProfit = !sortByProfit })
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ==================== 顶栏 ====================
@Composable
fun TopBar() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(40.dp)
                .background(Brush.linearGradient(listOf(Palette.Gold, Palette.GoldDeep)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("L", color = Color(0xFF1A1408), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text("我的资产", color = Palette.TextMain, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Text("财富小管家 · 每日 08:00 更新", color = Palette.TextFaint, fontSize = 11.sp)
        }
        Spacer(Modifier.weight(1f))
        Icon(Icons.Default.Notifications, null, tint = Palette.TextSub)
    }
}

// ==================== 总资产卡片 ====================
@Composable
fun AssetCard(total: Double, yesterday: Double, cumRate: Double, hidden: Boolean, onToggle: () -> Unit) {
    val transition by animateFloatAsState(if (hidden) 1f else 0f, tween(300), label = "eye")
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Palette.CardAlt, Palette.Card)), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("总资产 (元)", color = Palette.TextSub, fontSize = 13.sp)
            Spacer(Modifier.width(8.dp))
            Icon(
                if (hidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                null, tint = Palette.Gold, modifier = Modifier
                    .size(18.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null, onClick = onToggle
                    )
            )
        }
        Spacer(Modifier.height(10.dp))
        val display = if (hidden) "＊＊＊＊＊＊" else formatMoney(total)
        AnimatedContent(
            targetState = display,
            transitionSpec = {
                (slideInVertically { it / 2 } + fadeIn()).togetherWith(
                    slideOutVertically { -it / 2 } + fadeOut())
            }, label = "total"
        ) { text ->
            Text(
                text, color = Palette.TextMain, fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = if (hidden) 4.sp else 0.sp
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatChip("昨日收益", formatSigned(yesterday), yesterday >= 0)
            Spacer(Modifier.width(24.dp))
            StatChip("累计收益率", (if (cumRate >= 0) "+" else "") + "%.2f%%".format(cumRate), cumRate >= 0)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = Palette.TextFaint, modifier = Modifier.alpha(transition.coerceIn(0.4f, 1f)).size(18.dp))
        }
    }
}

@Composable
fun StatChip(label: String, value: String, positive: Boolean) {
    Column {
        Text(label, color = Palette.TextFaint, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = if (positive) Palette.Green else Palette.Red,
            fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ==================== 收益走势折线图 ====================
@Composable
fun TrendSection() {
    var tab by remember { mutableStateOf(0) }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Palette.Card, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("收益走势", color = Palette.TextMain, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .background(Palette.CardAlt, RoundedCornerShape(50))
                    .padding(3.dp)
            ) {
                val indicatorOffset by animateDpAsState(
                    if (tab == 0) 0.dp else 64.dp, tween(250, easing = FastOutSlowInEasing), label = "tab"
                )
                Box(
                    Modifier
                        .offset(x = indicatorOffset)
                        .width(64.dp)
                        .height(26.dp)
                        .background(Palette.Gold.copy(alpha = 0.25f), RoundedCornerShape(50))
                )
                Row {
                    listOf("近7日", "近1月").forEachIndexed { i, t ->
                        Box(
                            Modifier
                                .width(64.dp)
                                .height(26.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { tab = i },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(t, color = if (tab == i) Palette.Gold else Palette.TextSub, fontSize = 12.sp,
                                fontWeight = if (tab == i) FontWeight.SemiBold else FontWeight.Normal)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        val data = if (tab == 0) weekTrend else monthTrend
        LineChart(data = data, modifier = Modifier.fillMaxWidth().height(180.dp))
    }
}

@Composable
fun LineChart(data: List<TrendPoint>, modifier: Modifier = Modifier) {
    val progress = remember(data) { Animatable(0f) }
    LaunchedEffect(data) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    val minV = data.minOf { it.value } * 0.995f
    val maxV = data.maxOf { it.value } * 1.005f
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val bottomPad = 26f
        val chartH = h - bottomPad
        val stepX = w / (data.size - 1)
        fun px(i: Int, v: Float): Offset =
            Offset(i * stepX, chartH * (1f - (v - minV) / (maxV - minV)))

        // 网格虚线
        for (g in 0..2) {
            val y = chartH * g / 2f
            drawLine(
                Palette.Divider, Offset(0f, y), Offset(w, y),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)), strokeWidth = 1f
            )
        }
        // 折线（按进度截断）
        val p = Path()
        val fill = Path()
        val count = ((data.size - 1) * progress.value).coerceIn(0f, (data.size - 1).toFloat())
        val full = count.toInt()
        for (i in 0..full) {
            val pt = px(i, data[i].value)
            if (i == 0) { p.moveTo(pt.x, pt.y); fill.moveTo(pt.x, chartH) } else p.lineTo(pt.x, pt.y)
            fill.lineTo(pt.x, pt.y)
        }
        if (full < data.size - 1) {
            val frac = count - full
            val a = px(full, data[full].value)
            val b = px(full + 1, data[full + 1].value)
            val interp = Offset(a.x + (b.x - a.x) * frac, a.y + (b.y - a.y) * frac)
            p.lineTo(interp.x, interp.y)
            fill.lineTo(interp.x, interp.y)
            drawCircle(Palette.Gold, 5f, interp)
        }
        fill.lineTo(count * stepX, chartH); fill.close()
        drawPath(fill, Brush.verticalGradient(
            listOf(Palette.Gold.copy(alpha = 0.35f), Color.Transparent), 0f, chartH))
        drawPath(p, Palette.Gold, style = Stroke(3f, cap = StrokeCap.Round))
        // X 轴标签
        val paint = Paint().apply {
            color = android.graphics.Color.parseColor("#5A6272")
            textSize = 22f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        data.forEachIndexed { i, d ->
            if (data.size <= 8 || i % 2 == 0) {
                drawContext.canvas.nativeCanvas.drawText(
                    d.label, i * stepX, h - 6f, paint
                )
            }
        }
    }
}

// ==================== 资产分布环形图 ====================
@Composable
fun DistributionChart(modifier: Modifier = Modifier) {
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(Unit) { sweep.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    val total = assets.sumOf { it.second }.toFloat()
    Column(
        modifier
            .background(Palette.Card, RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("资产分布", color = Palette.TextMain, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
            Canvas(Modifier.size(120.dp)) {
                val stroke = 16f
                var start = -90f
                assets.forEach { (_, v, c) ->
                    val s = (v / total * 360f) * sweep.value
                    drawArc(
                        color = c, startAngle = start, sweepAngle = s - 3f, useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    start += s
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("总资产", color = Palette.TextFaint, fontSize = 10.sp)
                Text("10.8万", color = Palette.TextMain, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        assets.forEach { (name, v, c) ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(c, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(name, color = Palette.TextSub, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text("%.0f%%".format(v / total * 100), color = Palette.TextMain, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

// ==================== 快捷功能入口 ====================
@Composable
fun QuickActions(modifier: Modifier = Modifier) {
    val items = listOf(
        Triple("转入", Icons.Default.ArrowDownward, Palette.Gold),
        Triple("转出", Icons.Default.ArrowUpward, Palette.BondColor),
        Triple("定投", Icons.Default.Loop, Palette.EquityColor),
        Triple("账单", Icons.Default.Receipt, Palette.Green)
    )
    Column(
        modifier
            .background(Palette.Card, RoundedCornerShape(20.dp))
            .padding(12.dp)
    ) {
        Text("快捷操作", color = Palette.TextMain, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Spacer(Modifier.height(12.dp))
        items.forEach { (label, icon, color) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clipClick()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(34.dp).background(color.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) { Icon(icon, null, tint = color, modifier = Modifier.size(17.dp)) }
                Spacer(Modifier.width(10.dp))
                Text(label, color = Palette.TextMain, fontSize = 13.sp)
            }
        }
    }
}

fun Modifier.clipClick(onClick: () -> Unit = {}): Modifier = composed {
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null, onClick = onClick
    )
}

// ==================== 持仓列表 ====================
@Composable
fun HoldingSection(sortByProfit: Boolean, onToggleSort: () -> Unit) {
    var expandedIndex by remember { mutableStateOf<Int?>(null) }
    val sorted = if (sortByProfit) holdings.sortedByDescending { it.profitRate }
    else holdings.sortedByDescending { it.amount }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("持仓产品", color = Palette.TextMain, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text("（${holdings.size}）", color = Palette.TextFaint, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            Row(
                Modifier
                    .clipClick(onToggleSort)
                    .background(Palette.CardAlt, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.SwapVert, null, tint = Palette.Gold, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                AnimatedContent(targetState = sortByProfit, label = "sort") { byP ->
                    Text(if (byP) "按收益" else "按金额", color = Palette.TextSub, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        AnimatedContent(targetState = sortByProfit, label = "list") { _ ->
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                sorted.forEachIndexed { i, h ->
                    HoldingCard(h, expandedIndex == i, i) {
                        expandedIndex = if (expandedIndex == i) null else i
                    }
                }
            }
        }
    }
}

@Composable
fun HoldingCard(h: Holding, expanded: Boolean, index: Int, onToggle: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Palette.Card, RoundedCornerShape(16.dp))
            .clipClick(onToggle)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(h.name, color = Palette.TextMain, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                h.risk, color = h.riskColor, fontSize = 10.sp,
                modifier = Modifier
                    .background(h.riskColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Default.ExpandMore, null, tint = Palette.TextFaint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("持有金额 (元)", color = Palette.TextFaint, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                Text(formatMoney(h.amount), color = Palette.TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("最新日收益", color = Palette.TextFaint, fontSize = 11.sp)
                Spacer(Modifier.height(4.dp))
                val pos = h.dailyProfit >= 0
                Text(
                    formatSigned(h.dailyProfit) + "  " + (if (pos) "+" else "") + "%.3f%%".format(h.profitRate),
                    color = if (pos) Palette.Green else Palette.Red,
                    fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
        androidx.compose.animation.AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Palette.Divider, thickness = 1.dp)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth()) {
                    DetailItem("产品类型", h.type, Modifier.weight(1f))
                    DetailItem("风险等级", h.risk.substringBefore(' '), Modifier.weight(1f))
                    DetailItem("年化参考", "%.2f%%".format(h.profitRate * 365 / 10), Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Palette.TextFaint, fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = Palette.TextSub, fontSize = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
    }
}

// ==================== Preview ====================
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WealthDashboardPreview() {
    MaterialTheme {
        WealthDashboardScreen()
    }
}
```