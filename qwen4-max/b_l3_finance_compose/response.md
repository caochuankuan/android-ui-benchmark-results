## 设计思路

整体走「浅色金融仪表盘」路线：`#F3F5FA` 冷灰底 + 纯白卡片 + 深靛蓝渐变主卡，形成"一重一轻"的视觉锚点；涨跌沿用国内金融语义（红涨绿跌），并在深色主卡上切换为高明度变体保证对比度。排版建立 36/24/17/14/11sp 五级层级，间距用 4 的倍数（8/14/16/22），圆角规范为卡片 24dp、内嵌容器 12–16dp、胶囊 999。所有图表均用 Canvas 手绘：折线图带 Catmull 平滑、渐变填充、绘制进度动画与按压/拖动取值浮标；环形图分段可点选，联动圆心文案与图例高亮。交互全部由 `remember/mutableStateOf` 驱动——脱敏眼睛（Crossfade + 瞳孔半径动画）、周期滑动 Tab、快捷入口展开面板（定投滑块/频率/开关）、持仓排序与逐行展开，均有真实状态与过渡动画。

```kotlin
package com.example.finance.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/* ------------------------------------------------------------------ */
/*  配色 / 规范常量                                                     */
/* ------------------------------------------------------------------ */

private val PageBg = Color(0xFFF3F5FA)
private val CardWhite = Color(0xFFFFFFFF)
private val InkPrimary = Color(0xFF15182A)
private val InkSecondary = Color(0xFF6A7185)
private val InkTertiary = Color(0xFF9AA2B4)
private val HairLine = Color(0xFFEDEFF5)
private val TrackBg = Color(0xFFF1F3F9)

private val BrandDeep = Color(0xFF232A63)
private val BrandMid = Color(0xFF4149B8)
private val BrandLight = Color(0xFF6E63E8)
private val Brand = Color(0xFF4B54C8)

private val UpRed = Color(0xFFE1483F)
private val DownGreen = Color(0xFF0FA47F)
private val UpRedOnDark = Color(0xFFFF9A93)
private val DownGreenOnDark = Color(0xFF6FE3BE)

private val CashColor = Color(0xFF4C6FFF)
private val FixedColor = Color(0xFF17B8A6)
private val EquityColor = Color(0xFFFF8A4C)

private val CardRadius = 24.dp
private val InnerRadius = 14.dp
private val PagePadding = 16.dp

/* ------------------------------------------------------------------ */
/*  数据模型与 Mock                                                     */
/* ------------------------------------------------------------------ */

private data class ChartPoint(val label: String, val value: Double)

private data class AssetSlice(val name: String, val amount: Double, val color: Color)

private data class Holding(
    val id: String,
    val name: String,
    val categoryLabel: String,
    val risk: String,
    val amount: Double,
    val dayProfit: Double,
    val rate: Double,
    val holdDays: Int,
    val annualYield: Double,
    val color: Color
)

private data class QuickAction(val title: String, val icon: ImageVector, val tint: Color)

private object Mock {

    const val TOTAL_ASSET = 486320.58
    const val YESTERDAY_PROFIT = 1286.42
    const val TOTAL_PROFIT = 55430.22
    const val TOTAL_RATE = 12.86
    const val HOLD_DAYS = 128

    val weekSeries: List<ChartPoint> = listOf(
        ChartPoint("6/24", 326.50),
        ChartPoint("6/25", -142.30),
        ChartPoint("6/26", 488.20),
        ChartPoint("6/27", 615.80),
        ChartPoint("6/28", -86.40),
        ChartPoint("6/29", 902.35),
        ChartPoint("6/30", 1286.42)
    )

    val monthSeries: List<ChartPoint> = buildMonthSeries()

    private fun buildMonthSeries(): List<ChartPoint> {
        val list = ArrayList<ChartPoint>()
        for (i in 0 until 30) {
            val base = 180.0 + i * 26.0
            val wave = 320.0 * sin(i * 0.62)
            val noise = (((i * 53) % 17) - 8) * 22.0
            val v = if (i == 29) 1286.42 else base + wave + noise
            list.add(ChartPoint("6/${i + 1}", v))
        }
        return list
    }

    val slices: List<AssetSlice> = listOf(
        AssetSlice("现金管理", 68420.35, CashColor),
        AssetSlice("固定收益", 152000.00, FixedColor),
        AssetSlice("权益投资", 265900.23, EquityColor)
    )

    val holdings: List<Holding> = listOf(
        Holding(
            id = "h1",
            name = "活期宝 · 货币A",
            categoryLabel = "现金管理",
            risk = "低风险",
            amount = 68420.35,
            dayProfit = 5.62,
            rate = 1.82,
            holdDays = 210,
            annualYield = 1.86,
            color = CashColor
        ),
        Holding(
            id = "h2",
            name = "稳健增利90天",
            categoryLabel = "固定收益",
            risk = "中低风险",
            amount = 152000.00,
            dayProfit = 42.18,
            rate = 4.36,
            holdDays = 96,
            annualYield = 4.15,
            color = FixedColor
        ),
        Holding(
            id = "h3",
            name = "沪深300指数增强",
            categoryLabel = "权益投资",
            risk = "中高风险",
            amount = 128600.23,
            dayProfit = 1486.30,
            rate = 15.28,
            holdDays = 320,
            annualYield = 18.62,
            color = EquityColor
        ),
        Holding(
            id = "h4",
            name = "全球科技精选QDII",
            categoryLabel = "权益投资",
            risk = "高风险",
            amount = 137300.00,
            dayProfit = -247.68,
            rate = -3.42,
            holdDays = 64,
            annualYield = -6.18,
            color = BrandLight
        )
    )

    val quickActions: List<QuickAction> = listOf(
        QuickAction("转入", Icons.Filled.Add, CashColor),
        QuickAction("转出", Icons.Filled.ArrowForward, EquityColor),
        QuickAction("定投计划", Icons.Filled.Refresh, Brand),
        QuickAction("收益账单", Icons.Filled.List, FixedColor)
    )
}

/* ------------------------------------------------------------------ */
/*  工具函数                                                            */
/* ------------------------------------------------------------------ */

private fun money(value: Double): String = String.format(Locale.CHINA, "%,.2f", value)

private fun signedMoney(value: Double): String =
    (if (value >= 0) "+" else "-") + money(abs(value))

private fun percent(value: Double): String =
    (if (value >= 0) "+" else "-") + String.format(Locale.CHINA, "%.2f", abs(value)) + "%"

private fun plainPercent(value: Double): String =
    String.format(Locale.CHINA, "%.1f", value) + "%"

private fun profitColor(value: Double): Color = when {
    value > 0 -> UpRed
    value < 0 -> DownGreen
    else -> InkSecondary
}

private fun profitColorOnDark(value: Double): Color = when {
    value > 0 -> UpRedOnDark
    value < 0 -> DownGreenOnDark
    else -> Color.White.copy(alpha = 0.75f)
}

private fun masked(hidden: Boolean, text: String): String = if (hidden) "＊ ＊ ＊ ＊" else text

private fun riskColors(risk: String): Pair<Color, Color> = when (risk) {
    "低风险" -> Pair(Color(0xFFE8F7F2), Color(0xFF0FA47F))
    "中低风险" -> Pair(Color(0xFFEAF0FF), Color(0xFF3C63D6))
    "中高风险" -> Pair(Color(0xFFFFF2E6), Color(0xFFD97A28))
    else -> Pair(Color(0xFFFDECEA), Color(0xFFD6453C))
}

private fun Modifier.dashboardCard(radius: Dp = CardRadius): Modifier =
    this.shadow(10.dp, RoundedCornerShape(radius), clip = false)
        .clip(RoundedCornerShape(radius))
        .background(CardWhite)

private fun smoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points[0].x, points[0].y)
    for (i in 1 until points.size) {
        val prev = points[i - 1]
        val cur = points[i]
        val cx = (prev.x + cur.x) / 2f
        path.cubicTo(cx, prev.y, cx, cur.y, cur.x, cur.y)
    }
    return path
}

/* ------------------------------------------------------------------ */
/*  入口                                                               */
/* ------------------------------------------------------------------ */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent { AssetDashboardScreen() }
    }
}

@Composable
fun AssetDashboardScreen() {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Brand,
            onPrimary = Color.White,
            background = PageBg,
            onBackground = InkPrimary,
            surface = CardWhite,
            onSurface = InkPrimary,
            secondary = BrandLight
        )
    ) {
        var hidden by remember { mutableStateOf(false) }
        var banner by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(banner) {
            if (banner != null) {
                delay(2600)
                banner = null
            }
        }

        Box(modifier = Modifier.fillMaxSize().background(PageBg)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = PagePadding)
                    .padding(top = 8.dp, bottom = 28.dp)
            ) {
                DashboardHeader()
                Spacer(modifier = Modifier.height(16.dp))
                TotalAssetCard(hidden = hidden, onToggleHidden = { hidden = !hidden })
                Spacer(modifier = Modifier.height(14.dp))
                QuickActionBar(onMessage = { banner = it })
                Spacer(modifier = Modifier.height(14.dp))
                ProfitTrendCard(hidden = hidden)
                Spacer(modifier = Modifier.height(14.dp))
                AllocationCard(hidden = hidden)
                Spacer(modifier = Modifier.height(20.dp))
                HoldingsSection(hidden = hidden)
                Spacer(modifier = Modifier.height(18.dp))
                SecurityFooter()
            }

            AnimatedVisibility(
                visible = banner != null,
                enter = fadeIn(tween(200)) + expandVertically(tween(240)),
                exit = fadeOut(tween(200)) + shrinkVertically(tween(240)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .shadow(12.dp, RoundedCornerShape(16.dp), clip = false)
                        .clip(RoundedCornerShape(16.dp))
                        .background(InkPrimary.copy(alpha = 0.94f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = DownGreenOnDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = banner ?: "",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  顶部问候                                                            */
/* ------------------------------------------------------------------ */

@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "早上好，Lin",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary,
                letterSpacing = (-0.2).sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "6月30日 · 资产稳健增长中",
                fontSize = 12.sp,
                color = InkSecondary
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(6.dp, CircleShape, clip = false)
                .clip(CircleShape)
                .background(CardWhite)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "通知",
                tint = InkSecondary,
                modifier = Modifier.size(19.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 9.dp, end = 10.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(UpRed)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(BrandMid, BrandLight))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "L",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  自定义眼睛图标                                                       */
/* ------------------------------------------------------------------ */

@Composable
private fun EyeToggle(open: Boolean, tint: Color, onClick: () -> Unit) {
    val openness by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(280, easing = FastOutSlowInEasing)
    )
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val w = size.width
            val h = size.height
            val stroke = 1.6.dp.toPx()
            val outline = Path().apply {
                moveTo(w * 0.06f, h * 0.5f)
                quadraticBezierTo(w * 0.5f, h * 0.02f, w * 0.94f, h * 0.5f)
                quadraticBezierTo(w * 0.5f, h * 0.98f, w * 0.06f, h * 0.5f)
                close()
            }
            drawPath(
                path = outline,
                color = tint,
                style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            if (openness > 0.02f) {
                drawCircle(
                    color = tint.copy(alpha = openness),
                    radius = h * 0.17f * openness,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
            }
            if (openness < 0.98f) {
                drawLine(
                    color = tint.copy(alpha = 1f - openness),
                    start = Offset(w * 0.14f, h * 0.88f),
                    end = Offset(w * 0.86f, h * 0.12f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  总资产核心卡片                                                       */
/* ------------------------------------------------------------------ */

@Composable
private fun TotalAssetCard(hidden: Boolean, onToggleHidden: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(28.dp), clip = false)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(BrandDeep, BrandMid, BrandLight),
                    start = Offset(0f, 0f),
                    end = Offset(1200f, 900f)
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.34f,
                center = Offset(size.width * 0.94f, size.height * 0.02f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.22f,
                center = Offset(size.width * 0.12f, size.height * 1.02f)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "总资产 (元)",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.5.sp,
                    letterSpacing = 0.4.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                EyeToggle(open = !hidden, tint = Color.White.copy(alpha = 0.9f), onClick = onToggleHidden)
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "稳健型组合",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Crossfade(targetState = hidden, animationSpec = tween(240)) { isHidden ->
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "¥",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isHidden) "＊ ＊ ＊ ＊ ＊ ＊" else money(Mock.TOTAL_ASSET),
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "昨日收益",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 11.5.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = masked(hidden, signedMoney(Mock.YESTERDAY_PROFIT)),
                        color = profitColorOnDark(Mock.YESTERDAY_PROFIT),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(32.dp)
                        .background(Color.White.copy(alpha = 0.18f))
                )
                Spacer(modifier = Modifier.width(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "累计收益率",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 11.5.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val up = Mock.TOTAL_RATE >= 0
                        Canvas(modifier = Modifier.size(9.dp)) {
                            val p = Path().apply {
                                if (up) {
                                    moveTo(size.width / 2f, 0f)
                                    lineTo(size.width, size.height)
                                    lineTo(0f, size.height)
                                } else {
                                    moveTo(0f, 0f)
                                    lineTo(size.width, 0f)
                                    lineTo(size.width / 2f, size.height)
                                }
                                close()
                            }
                            drawPath(p, if (up) UpRedOnDark else DownGreenOnDark)
                        }
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = percent(Mock.TOTAL_RATE),
                            color = profitColorOnDark(Mock.TOTAL_RATE),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.12f))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "累计收益 " + masked(hidden, "¥" + money(Mock.TOTAL_PROFIT)),
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "持有 ${Mock.HOLD_DAYS} 天",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  快捷功能入口 + 展开面板                                              */
/* ------------------------------------------------------------------ */

@Composable
private fun QuickActionBar(onMessage: (String) -> Unit) {
    var selected by remember { mutableStateOf<Int?>(null) }
    var lastPanel by remember { mutableStateOf(0) }
    var amountChip by remember { mutableStateOf(1) }
    var investAmount by remember { mutableStateOf(1000f) }
    var freqIndex by remember { mutableStateOf(1) }
    var autoDebit by remember { mutableStateOf(true) }

    val amountOptions = listOf(1000, 5000, 10000, 50000)
    val freqOptions = listOf("每周", "每两周", "每月")
    val freqPerYear = listOf(52, 26, 12)

    Column(modifier = Modifier.fillMaxWidth().dashboardCard()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Mock.quickActions.forEachIndexed { index, action ->
                val active = selected == index
                val scale by animateFloatAsState(
                    targetValue = if (active) 1.08f else 1f,
                    animationSpec = tween(220, easing = FastOutSlowInEasing)
                )
                val bgAlpha by animateFloatAsState(
                    targetValue = if (active) 0.20f else 0.10f,
                    animationSpec = tween(220)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(InnerRadius))
                        .clickable {
                            selected = if (selected == index) null else index
                            lastPanel = index
                        }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clip(RoundedCornerShape(16.dp))
                            .background(action.tint.copy(alpha = bgAlpha)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = action.icon,
                            contentDescription = action.title,
                            tint = action.tint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = action.title,
                        fontSize = 12.sp,
                        color = if (active) InkPrimary else InkSecondary,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = selected != null,
            enter = fadeIn(tween(200)) + expandVertically(tween(280, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(160)) + shrinkVertically(tween(220))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(HairLine))
                Column(modifier = Modifier.padding(16.dp)) {
                    when (lastPanel) {
                        0, 1 -> {
                            val isTransferIn = lastPanel == 0
                            Text(
                                text = if (isTransferIn) "选择转入金额" else "选择转出金额",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                amountOptions.forEachIndexed { i, value ->
                                    SelectableChip(
                                        text = "¥" + String.format(Locale.CHINA, "%,d", value),
                                        selected = amountChip == i,
                                        modifier = Modifier.weight(1f),
                                        onClick = { amountChip = i }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isTransferIn) "预计 T+1 起息" else "普通转出 T+1 到账",
                                    fontSize = 11.5.sp,
                                    color = InkTertiary
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                PrimaryPill(
                                    text = if (isTransferIn) "确认转入" else "确认转出"
                                ) {
                                    val verb = if (isTransferIn) "转入" else "转出"
                                    onMessage(
                                        "已提交$verb申请 ¥" +
                                            String.format(Locale.CHINA, "%,d", amountOptions[amountChip]) + ".00"
                                    )
                                    selected = null
                                }
                            }
                        }

                        2 -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "定投计划",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = "自动扣款",
                                    fontSize = 11.5.sp,
                                    color = InkSecondary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = autoDebit,
                                    onCheckedChange = { autoDebit = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Brand,
                                        checkedBorderColor = Color.Transparent,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = Color(0xFFD9DEEA),
                                        uncheckedBorderColor = Color.Transparent
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "每期投入",
                                    fontSize = 12.sp,
                                    color = InkSecondary,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "¥" + String.format(Locale.CHINA, "%,d", investAmount.roundToInt()),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Brand
                                )
                            }
                            Slider(
                                value = investAmount,
                                onValueChange = { investAmount = it },
                                valueRange = 100f..5000f,
                                steps = 48,
                                colors = SliderDefaults.colors(
                                    thumbColor = Brand,
                                    activeTrackColor = Brand,
                                    inactiveTrackColor = Color(0xFFE4E8F2)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                freqOptions.forEachIndexed { i, label ->
                                    SelectableChip(
                                        text = label,
                                        selected = freqIndex == i,
                                        modifier = Modifier.weight(1f),
                                        onClick = { freqIndex = i }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "预计年投入 ¥" + money(investAmount.toDouble() * freqPerYear[freqIndex]),
                                    fontSize = 11.5.sp,
                                    color = InkTertiary
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                PrimaryPill(text = "保存计划") {
                                    onMessage(
                                        "定投已${if (autoDebit) "开启" else "保存"}：" +
                                            freqOptions[freqIndex] + " ¥" +
                                            String.format(Locale.CHINA, "%,d", investAmount.roundToInt())
                                    )
                                    selected = null
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = "近 3 日收益账单",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Mock.weekSeries.takeLast(3).reversed().forEachIndexed { i, p ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(profitColor(p.value))
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = p.label, fontSize = 12.5.sp, color = InkSecondary)
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = signedMoney(p.value),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = profitColor(p.value)
                                    )
                                }
                                if (i < 2) {
                                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(HairLine))
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    tint = InkTertiary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "账单每日 08:00 更新",
                                    fontSize = 11.sp,
                                    color = InkTertiary
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                PrimaryPill(text = "完整账单") {
                                    onMessage("已为你生成 6 月完整收益账单")
                                    selected = null
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableChip(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (selected) Brand else TrackBg,
        animationSpec = tween(200)
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else InkSecondary,
        animationSpec = tween(200)
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = fg,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun PrimaryPill(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Brush.horizontalGradient(listOf(BrandMid, BrandLight)))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/* ------------------------------------------------------------------ */
/*  收益走势折线图                                                       */
/* ------------------------------------------------------------------ */

@Composable
private fun ProfitTrendCard(hidden: Boolean) {
    var period by remember { mutableStateOf(0) }
    var selectedPoint by remember { mutableStateOf<Int?>(null) }
    val points = if (period == 0) Mock.weekSeries else Mock.monthSeries
    val values = points.map { it.value }

    val reveal = remember { Animatable(0f) }
    LaunchedEffect(period) {
        selectedPoint = null
        reveal.snapTo(0f)
        reveal.animateTo(1f, tween(850, easing = FastOutSlowInEasing))
    }

    val maxV = values.maxOrNull() ?: 0.0
    val minV = values.minOrNull() ?: 0.0
    val rawSpan = max(maxV - minV, 1.0)
    val topV = maxV + rawSpan * 0.20
    val bottomV = minV - rawSpan * 0.20
    val rangeV = topV - bottomV
    val sum = values.sum()
    val avg = sum / values.size

    val density = LocalDensity.current
    val hPadPx = with(density) { 8.dp.toPx() }
    val vPadPx = with(density) { 12.dp.toPx() }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dashboardCard()
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "收益走势",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (period == 0) "近 7 日累计收益" else "近 1 月累计收益",
                    fontSize = 11.5.sp,
                    color = InkTertiary
                )
            }
            PeriodTabs(period = period, onSelect = { period = it })
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = masked(hidden, signedMoney(sum)),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = profitColor(sum),
                letterSpacing = (-0.4).sp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .padding(bottom = 3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(TrackBg)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "日均 " + masked(hidden, money(avg)),
                    fontSize = 11.sp,
                    color = InkSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth().height(172.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(points.size) {
                        val usable = size.width.toFloat() - hPadPx * 2f
                        if (usable > 0f) {
                            detectTapGestures { off ->
                                val ratio = (off.x - hPadPx) / usable
                                selectedPoint = (ratio * (points.size - 1)).roundToInt()
                                    .coerceIn(0, points.size - 1)
                            }
                        }
                    }
                    .pointerInput(points.size) {
                        val usable = size.width.toFloat() - hPadPx * 2f
                        if (usable > 0f) {
                            detectDragGestures(
                                onDragEnd = { },
                                onDragCancel = { }
                            ) { change, _ ->
                                change.consume()
                                val ratio = (change.position.x - hPadPx) / usable
                                selectedPoint = (ratio * (points.size - 1)).roundToInt()
                                    .coerceIn(0, points.size - 1)
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height
                val usableW = w - hPadPx * 2f
                val usableH = h - vPadPx * 2f
                val dash = PathEffect.dashPathEffect(floatArrayOf(5f, 8f), 0f)

                for (i in 0 until 4) {
                    val y = vPadPx + usableH * i / 3f
                    drawLine(
                        color = HairLine,
                        start = Offset(hPadPx, y),
                        end = Offset(w - hPadPx, y),
                        strokeWidth = 1f,
                        pathEffect = dash
                    )
                }

                if (bottomV < 0.0 && topV > 0.0) {
                    val zeroY = vPadPx + (1f - ((0.0 - bottomV) / rangeV).toFloat()) * usableH
                    drawLine(
                        color = InkTertiary.copy(alpha = 0.45f),
                        start = Offset(hPadPx, zeroY),
                        end = Offset(w - hPadPx, zeroY),
                        strokeWidth = 1f,
                        pathEffect = dash
                    )
                }

                val offsets = values.mapIndexed { i, v ->
                    val x = hPadPx + usableW * i / (values.size - 1).coerceAtLeast(1)
                    val y = vPadPx + (1f - ((v - bottomV) / rangeV).toFloat()) * usableH
                    Offset(x, y)
                }

                val line = smoothPath(offsets)
                val fill = Path().apply {
                    addPath(line)
                    lineTo(offsets.last().x, h)
                    lineTo(offsets.first().x, h)
                    close()
                }

                clipRect(left = 0f, top = 0f, right = w * reveal.value, bottom = h) {
                    drawPath(
                        path = fill,
                        brush = Brush.verticalGradient(
                            colors = listOf(Brand.copy(alpha = 0.26f), Brand.copy(alpha = 0.02f)),
                            startY = 0f,
                            endY = h
                        )
                    )
                    drawPath(
                        path = line,
                        brush = Brush.horizontalGradient(listOf(BrandLight, Brand)),
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                if (reveal.value > 0.96f) {
                    val last = offsets.last()
                    drawCircle(Brand.copy(alpha = 0.16f), radius = 8.dp.toPx(), center = last)
                    drawCircle(Color.White, radius = 4.6.dp.toPx(), center = last)
                    drawCircle(
                        color = Brand,
                        radius = 4.6.dp.toPx(),
                        center = last,
                        style = Stroke(width = 2.2.dp.toPx())
                    )
                }

                val sel = selectedPoint
                if (sel != null && sel in offsets.indices) {
                    val p = offsets[sel]
                    drawLine(
                        color = Brand.copy(alpha = 0.45f),
                        start = Offset(p.x, vPadPx * 0.4f),
                        end = Offset(p.x, h),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f)
                    )
                    drawCircle(Color.White, radius = 5.4.dp.toPx(), center = p)
                    drawCircle(
                        color = if (values[sel] >= 0) UpRed else DownGreen,
                        radius = 5.4.dp.toPx(),
                        center = p,
                        style = Stroke(width = 2.4.dp.toPx())
                    )
                }
            }

            val sel = selectedPoint
            if (sel != null && canvasSize.width > 0 && sel in values.indices) {
                val usableW = canvasSize.width - hPadPx * 2f
                val usableH = canvasSize.height - vPadPx * 2f
                val px = hPadPx + usableW * sel / (values.size - 1).coerceAtLeast(1)
                val py = vPadPx + (1f - ((values[sel] - bottomV) / rangeV).toFloat()) * usableH
                val tipWidthPx = with(density) { 112.dp.toPx() }
                val tipX = min(max(px - tipWidthPx / 2f, 0f), canvasSize.width - tipWidthPx).roundToInt()
                val tipY = max(py - with(density) { 60.dp.toPx() }, 0f).roundToInt()
                Column(
                    modifier = Modifier
                        .offset { IntOffset(tipX, tipY) }
                        .width(112.dp)
                        .shadow(8.dp, RoundedCornerShape(12.dp), clip = false)
                        .clip(RoundedCornerShape(12.dp))
                        .background(InkPrimary.copy(alpha = 0.94f))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = points[sel].label + " 收益",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = masked(hidden, signedMoney(values[sel])),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = profitColorOnDark(values[sel])
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = points.first().label, fontSize = 10.5.sp, color = InkTertiary)
            Text(text = points[points.size / 2].label, fontSize = 10.5.sp, color = InkTertiary)
            Text(text = points.last().label, fontSize = 10.5.sp, color = InkTertiary)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "轻触或拖动图表，查看每日收益明细",
            fontSize = 10.5.sp,
            color = InkTertiary
        )
    }
}

@Composable
private fun PeriodTabs(period: Int, onSelect: (Int) -> Unit) {
    val indicatorX by animateDpAsState(
        targetValue = if (period == 0) 0.dp else 74.dp,
        animationSpec = tween(280, easing = FastOutSlowInEasing)
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(TrackBg)
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = indicatorX)
                .width(74.dp)
                .height(28.dp)
                .shadow(3.dp, RoundedCornerShape(999.dp), clip = false)
                .clip(RoundedCornerShape(999.dp))
                .background(CardWhite)
        )
        Row {
            listOf("近 7 日", "近 1 月").forEachIndexed { i, label ->
                val color by animateColorAsState(
                    targetValue = if (period == i) InkPrimary else InkTertiary,
                    animationSpec = tween(200)
                )
                Box(
                    modifier = Modifier
                        .width(74.dp)
                        .height(28.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onSelect(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        color = color,
                        fontWeight = if (period == i) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  资产分布环形图                                                       */
/* ------------------------------------------------------------------ */

@Composable
private fun AllocationCard(hidden: Boolean) {
    val slices = Mock.slices
    val total = slices.sumOf { it.amount }
    var selectedSlice by remember { mutableStateOf<Int?>(null) }

    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        appear.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
    }

    val emphasis = List(slices.size) { i ->
        animateFloatAsState(
            targetValue = if (selectedSlice == i) 1f else 0f,
            animationSpec = tween(260)
        ).value
    }
    val dim by animateFloatAsState(
        targetValue = if (selectedSlice == null) 0f else 1f,
        animationSpec = tween(260)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dashboardCard()
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "资产分布",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = if (selectedSlice == null) "点击查看详情" else "再次点击取消",
                fontSize = 11.sp,
                color = InkTertiary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(148.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val baseStroke = 17.dp.toPx()
                    val inset = baseStroke * 0.75f + 4.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)

                    drawArc(
                        color = TrackBg,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = baseStroke, cap = StrokeCap.Butt)
                    )

                    var start = -90f
                    slices.forEachIndexed { i, slice ->
                        val sweep = (slice.amount / total * 360.0).toFloat()
                        val active = emphasis[i]
                        val alpha = if (selectedSlice == null || selectedSlice == i) 1f else 1f - 0.62f * dim
                        drawArc(
                            color = slice.color.copy(alpha = alpha),
                            startAngle = start + 1.6f,
                            sweepAngle = (sweep - 3.2f).coerceAtLeast(0f) * appear.value,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(
                                width = baseStroke * (1f + 0.30f * active),
                                cap = StrokeCap.Butt
                            )
                        )
                        start += sweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val idx = selectedSlice
                    if (idx == null) {
                        Text(text = "总资产", fontSize = 11.sp, color = InkTertiary)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (hidden) "＊＊＊＊" else "¥" + String.format(Locale.CHINA, "%,.0f", total),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                    } else {
                        Text(text = slices[idx].name, fontSize = 11.sp, color = InkTertiary)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = plainPercent(slices[idx].amount / total * 100.0),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = slices[idx].color
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                slices.forEachIndexed { i, slice ->
                    val active = selectedSlice == i
                    val rowBg by animateColorAsState(
                        targetValue = if (active) TrackBg else Color.Transparent,
                        animationSpec = tween(200)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(rowBg)
                            .clickable { selectedSlice = if (active) null else i }
                            .padding(horizontal = 8.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(slice.color)
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = slice.name,
                                fontSize = 12.5.sp,
                                color = InkPrimary,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = masked(hidden, "¥" + money(slice.amount)),
                                fontSize = 11.sp,
                                color = InkTertiary,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = plainPercent(slice.amount / total * 100.0),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) slice.color else InkSecondary
                        )
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  持仓列表                                                            */
/* ------------------------------------------------------------------ */

@Composable
private fun HoldingsSection(hidden: Boolean) {
    var sortKey by remember { mutableStateOf(0) }
    var descending by remember { mutableStateOf(true) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val sorted = remember(sortKey, descending) {
        val base = if (sortKey == 0) {
            Mock.holdings.sortedBy { it.dayProfit }
        } else {
            Mock.holdings.sortedBy { it.amount }
        }
        if (descending) base.reversed() else base
    }

    val rotation by animateFloatAsState(
        targetValue = if (descending) 0f else 180f,
        animationSpec = tween(280, easing = FastOutSlowInEasing)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "我的持仓",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${Mock.holdings.size} 只",
                fontSize = 12.sp,
                color = InkTertiary
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(TrackBg)
                    .padding(3.dp)
            ) {
                listOf("按收益", "按金额").forEachIndexed { i, label ->
                    val bg by animateColorAsState(
                        targetValue = if (sortKey == i) CardWhite else Color.Transparent,
                        animationSpec = tween(200)
                    )
                    val fg by animateColorAsState(
                        targetValue = if (sortKey == i) InkPrimary else InkTertiary,
                        animationSpec = tween(200)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(bg)
                            .clickable { sortKey = i }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            color = fg,
                            fontWeight = if (sortKey == i) FontWeight.SemiBold else FontWeight.Medium
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(TrackBg)
                    .clickable { descending = !descending },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "切换升降序",
                    tint = InkSecondary,
                    modifier = Modifier.size(20.dp).rotate(rotation)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        sorted.forEachIndexed { index, holding ->
            key(holding.id) {
                HoldingRow(
                    holding = holding,
                    hidden = hidden,
                    expanded = expandedId == holding.id,
                    onToggle = { expandedId = if (expandedId == holding.id) null else holding.id }
                )
            }
            if (index < sorted.lastIndex) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun HoldingRow(
    holding: Holding,
    hidden: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val chevron by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(260, easing = FastOutSlowInEasing)
    )
    val share = (holding.amount / Mock.TOTAL_ASSET).toFloat()
    val barFraction by animateFloatAsState(
        targetValue = if (expanded) share else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing)
    )
    val riskPair = riskColors(holding.risk)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .dashboardCard(20.dp)
            .clickable(onClick = onToggle)
            .animateContentSize(animationSpec = tween(300, easing = FastOutSlowInEasing))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(holding.color.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = holding.name.take(1),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = holding.color
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = holding.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(riskPair.first)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = holding.risk,
                            fontSize = 9.5.sp,
                            color = riskPair.second,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = holding.categoryLabel,
                        fontSize = 10.5.sp,
                        color = InkTertiary,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = masked(hidden, money(holding.amount)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = masked(hidden, signedMoney(holding.dayProfit)),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = profitColor(holding.dayProfit),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = percent(holding.rate),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = profitColor(holding.rate),
                        maxLines = 1
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "收起" else "展开",
                tint = InkTertiary,
                modifier = Modifier.padding(start = 4.dp).size(18.dp).rotate(chevron)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(220)) + expandVertically(tween(300)),
            exit = fadeOut(tween(160)) + shrinkVertically(tween(220))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(HairLine))
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    HoldingMetric(
                        label = "持有天数",
                        value = "${holding.holdDays} 天",
                        valueColor = InkPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    HoldingMetric(
                        label = "年化收益",
                        value = percent(holding.annualYield),
                        valueColor = profitColor(holding.annualYield),
                        modifier = Modifier.weight(1f)
                    )
                    HoldingMetric(
                        label = "累计收益",
                        value = masked(hidden, signedMoney(holding.amount * holding.rate / 100.0)),
                        valueColor = profitColor(holding.rate),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "仓位占比", fontSize = 11.sp, color = InkTertiary)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = plainPercent(share * 100.0),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = holding.color
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(TrackBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barFraction.coerceIn(0f, 1f))
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(holding.color.copy(alpha = 0.65f), holding.color)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun HoldingMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = label, fontSize = 10.5.sp, color = InkTertiary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            maxLines = 1
        )
    }
}

/* ------------------------------------------------------------------ */
/*  底部安全说明                                                        */
/* ------------------------------------------------------------------ */

@Composable
private fun SecurityFooter() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = InkTertiary,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "资金银行存管 · 数据每日 08:00 更新 · 理财非存款",
            fontSize = 10.5.sp,
            color = InkTertiary
        )
    }
}

/* ------------------------------------------------------------------ */
/*  预览                                                               */
/* ------------------------------------------------------------------ */

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewAssetDashboard() {
    AssetDashboardScreen()
}
```