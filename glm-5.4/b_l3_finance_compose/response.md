**设计思路：** 整体采用「浅灰底 + 深蓝渐变主卡」的现代金融风格：背景使用低饱和冷灰（#F4F6FA）衬托白色卡片，总资产卡以深海蓝渐变（#1E3A6E → #3D64A8）建立视觉焦点，配合装饰性半透明圆环营造层次。涨跌色遵循 A 股语义——红涨（#E8554D）绿跌（#1FA971），主色金橙（#F5A623）仅用于强调操作入口，避免语义混淆。排版采用 8pt 网格、16dp 卡片圆角、统一的字号层级（大数字 32sp SpacedOut，辅助文字 12sp 灰蓝）。交互上，脱敏切换、周期 Tab、排序切换均通过 `mutableStateOf` + `animateFloatAsState` / `animateDpAsState` / `animateContentSize` 实现图表绘制进度动画、指示条滑动与列表重排动画，所有图表（折线渐变填充、环形分布）均用 Canvas 手绘。

```kotlin
package com.example.wealthdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

// ===================== 配色常量 =====================
object AppColors {
    val Bg = Color(0xFFF4F6FA)              // 页面背景：低饱和冷灰
    val CardWhite = Color(0xFFFFFFFF)       // 卡片底色
    val Primary = Color(0xFF1E3A6E)         // 主色：深海蓝
    val PrimaryLight = Color(0xFF3D64A8)    // 主色渐变端
    val Accent = Color(0xFFF5A623)          // 强调色：金橙（仅用于操作入口）
    val TextPrimary = Color(0xFF1C2433)     // 主文字
    val TextSecondary = Color(0xFF7A8699)   // 辅助文字
    val TextOnDark = Color(0xFFEAF0FA)      // 深色底上的文字
    val TextOnDarkSub = Color(0xFFA9BAD6)   // 深色底上的辅助文字
    val Rise = Color(0xFFE8554D)            // 涨：红（A股语义）
    val Fall = Color(0xFF1FA971)            // 跌：绿
    val Divider = Color(0xFFEDF0F5)         // 分割线
    val Cash = Color(0xFF4A7DE0)            // 资产分布：现金
    val Fixed = Color(0xFFF5A623)           // 资产分布：固收
    val Equity = Color(0xFF7B61C9)          // 资产分布：权益
}

// ===================== Mock 数据 =====================
data class HoldingItem(
    val id: Int,
    val name: String,
    val type: String,
    val riskLabel: String,
    val riskColor: Color,
    val amount: Double,
    val dayProfit: Double,
    val dayRate: Double
)

enum class SortMode(val label: String) { BY_PROFIT("按收益"), BY_AMOUNT("按金额") }

val mockHoldings = listOf(
    HoldingItem(1, "稳健添利30天", "现金管理", "低风险", Color(0xFF1FA971), 52000.00, 4.52, 0.01),
    HoldingItem(2, "安心增益债券A", "固收类", "中低风险", Color(0xFFF5A623), 128000.00, 35.86, 0.03),
    HoldingItem(3, "科技先锋混合", "权益类", "中高风险", Color(0xFFE88A3D), 86500.00, 312.44, 0.36),
    HoldingItem(4, "沪深300指数增强", "权益类", "高风险", Color(0xFFE8554D), 45200.00, -86.31, -0.19)
)

val weekTrend = listOf(1200f, 1850f, 1520f, 2400f, 2100f, 3050f, 3420f)
val monthTrend = listOf(
    980f, 1120f, 1040f, 1350f, 1280f, 1520f, 1440f, 1710f, 1650f, 1890f,
    1780f, 2050f, 2120f, 1980f, 2260f, 2410f, 2330f, 2580f, 2690f, 2550f,
    2810f, 2960f, 2880f, 3120f, 3240f, 3160f, 3350f, 3290f, 3460f, 3420f
)

val mockTotalAsset = 311700.00
val mockDayProfit = 266.51
val mockDayRate = 0.09
val mockCumRate = 5.82

// ===================== 工具函数 =====================
fun Double.money(): String = String.format(Locale.CHINA, "%,.2f", this)
fun Double.percent(): String = String.format(Locale.CHINA, "%+.2f%%", this)

@Composable
fun profitColor(value: Double): Color =
    if (value >= 0) AppColors.Rise else AppColors.Fall

// ===================== 入口 =====================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = AppColors.Bg) { WealthDashboardScreen() }
            }
        }
    }
}

// ===================== 主页面 =====================
@Composable
fun WealthDashboardScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { TopGreetingBar() }
        item { TotalAssetCard() }
        item { QuickActionsBar() }
        item { TrendChartCard() }
        item { AllocationDonutCard() }
        item { HoldingsHeader() }
        items(mockHoldingsSorted(), key = { it.id }) { item ->
            HoldingRow(item)
        }
    }
}

// 持仓排序状态（提升到文件级由 StateHolder 管理）
private val sortModeState = mutableStateOf(SortMode.BY_AMOUNT)

@Composable
fun mockHoldingsSorted(): List<HoldingItem> {
    val mode by sortModeState
    return remember(mode) {
        when (mode) {
            SortMode.BY_PROFIT -> mockHoldings.sortedByDescending { it.dayProfit }
            SortMode.BY_AMOUNT -> mockHoldings.sortedByDescending { it.amount }
        }
    }
}

// ===================== 顶部问候栏 =====================
@Composable
fun TopGreetingBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("早上好，投资者", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
            Spacer(Modifier.height(2.dp))
            Text("今日市场平稳，关注定投机会", fontSize = 12.sp, color = AppColors.TextSecondary)
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(AppColors.Primary, AppColors.PrimaryLight))),
            contentAlignment = Alignment.Center
        ) {
            Text("L", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

// ===================== 总资产卡片 =====================
@Composable
fun TotalAssetCard() {
    var masked by remember { mutableStateOf(false) }
    val amountAlpha by animateFloatAsState(
        targetValue = if (masked) 0f else 1f,
        animationSpec = tween(300), label = "amountAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(AppColors.Primary, AppColors.PrimaryLight)
                )
            )
    ) {
        // 装饰圆环
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 1.05f, size.height * 0.1f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.width * 0.22f,
                center = Offset(size.width * 0.92f, size.height * 1.15f),
                style = Stroke(width = 18f)
            )
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("总资产 (元)", fontSize = 13.sp, color = AppColors.TextOnDarkSub)
                Spacer(Modifier.width(8.dp))
                EyeToggle(masked = masked) { masked = !masked }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if (masked) "****,***.**" else mockTotalAsset.money(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = AppColors.TextOnDark.copy(alpha = max(0.35f, amountAlpha)),
                    modifier = Modifier.animateContentSize()
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = mockCumRate.percent(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.Rise.copy(alpha = 0.9f),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("昨日收益", fontSize = 11.sp, color = AppColors.TextOnDarkSub)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (masked) "****" else "+${mockDayProfit.money()}",
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        color = AppColors.Rise
                    )
                }
                Box(
                    Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(Color.White.copy(alpha = 0.15f))
                )
                Column {
                    Text("昨日收益率", fontSize = 11.sp, color = AppColors.TextOnDarkSub)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (masked) "****" else mockDayRate.percent(),
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        color = AppColors.Rise
                    )
                }
                Box(
                    Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(Color.White.copy(alpha = 0.15f))
                )
                Column {
                    Text("累计收益率", fontSize = 11.sp, color = AppColors.TextOnDarkSub)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (masked) "****" else mockCumRate.percent(),
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        color = AppColors.Rise
                    )
                }
            }
        }
    }
}

// 眼睛图标（Canvas 手绘，明文=睁眼 / 脱敏=闭眼划线）
@Composable
fun EyeToggle(masked: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .clickable { onToggle() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val w = size.width
            val h = size.height
            val eyeColor = AppColors.TextOnDarkSub
            if (!masked) {
                val eye = Path().apply {
                    moveTo(0f, h / 2f)
                    cubicTo(w * 0.25f, -h * 0.15f, w * 0.75f, -h * 0.15f, w, h / 2f)
                    cubicTo(w * 0.75f, h * 1.15f, w * 0.25f, h * 1.15f, 0f, h / 2f)
                    close()
                }
                drawPath(eye, eyeColor, style = Stroke(width = 2f))
                drawCircle(eyeColor, radius = h * 0.22f, center = Offset(w / 2f, h / 2f))
            } else {
                val line = Path().apply {
                    moveTo(0f, h / 2f)
                    cubicTo(w * 0.25f, h * 0.85f, w * 0.75f, h * 0.85f, w, h / 2f)
                }
                drawPath(line, eyeColor, style = Stroke(width = 2f, cap = StrokeCap.Round))
            }
        }
    }
}

// ===================== 快捷操作入口 =====================
@Composable
fun QuickActionsBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppColors.CardWhite)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        QuickAction("转入") { drawTransferIn(it) }
        QuickAction("转出") { drawTransferOut(it) }
        QuickAction("定投计划") { drawPlanIcon(it) }
        QuickAction("收益账单") { drawBillIcon(it) }
    }
}

@Composable
fun QuickAction(label: String, iconDraw: (DrawScope.() -> Unit)) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { }
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(AppColors.Accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(22.dp)) { iconDraw() }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, color = AppColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}

private fun drawTransferIn(scope: DrawScope) = with(scope) {
    val w = size.width; val h = size.height
    val c = AppColors.Accent
    val arrow = Path().apply {
        moveTo(w / 2f, 0f); lineTo(w / 2f, h * 0.62f)
        moveTo(w * 0.28f, h * 0.38f); lineTo(w / 2f, h * 0.62f); lineTo(w * 0.72f, h * 0.38f)
    }
    drawPath(arrow, c, style = Stroke(width = 3f, cap = StrokeCap.Round))
    drawLine(c, Offset(w * 0.1f, h * 0.9f), Offset(w * 0.9f, h * 0.9f), strokeWidth = 3f, cap = StrokeCap.Round)
}

private fun drawTransferOut(scope: DrawScope) = with(scope) {
    val w = size.width; val h = size.height
    val c = AppColors.Accent
    val arrow = Path().apply {
        moveTo(w / 2f, h * 0.62f); lineTo(w / 2f, 0f)
        moveTo(w * 0.28f, h * 0.24f); lineTo(w / 2f, 0f); lineTo(w * 0.72f, h * 0.24f)
    }
    drawPath(arrow, c, style = Stroke(width = 3f, cap = StrokeCap.Round))
    drawLine(c, Offset(w * 0.1f, h * 0.9f), Offset(w * 0.9f, h * 0.9f), strokeWidth = 3f, cap = StrokeCap.Round)
}

private fun drawPlanIcon(scope: DrawScope) = with(scope) {
    val w = size.width; val h = size.height
    val c = AppColors.Accent
    drawArc(
        color = c, startAngle = -30f, sweepAngle = 300f, useCenter = false,
        topLeft = Offset(w * 0.08f, h * 0.08f),
        size = Size(w * 0.84f, h * 0.84f),
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )
    val hands = Path().apply {
        moveTo(w / 2f, h * 0.28f); lineTo(w / 2f, h / 2f); lineTo(w * 0.7f, h * 0.62f)
    }
    drawPath(hands, c, style = Stroke(width = 3f, cap = StrokeCap.Round))
}

private fun drawBillIcon(scope: DrawScope) = with(scope) {
    val w = size.width; val h = size.height
    val c = AppColors.Accent
    drawRoundRect(
        color = c,
        topLeft = Offset(w * 0.12f, 0f),
        size = Size(w * 0.76f, h),
        cornerSize = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
        style = Stroke(width = 3f)
    )
    drawLine(c, Offset(w * 0.3f, h * 0.32f), Offset(w * 0.7f, h * 0.32f), 2.5f, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.3f, h * 0.54f), Offset(w * 0.7f, h * 0.54f), 2.5f, cap = StrokeCap.Round)
    drawLine(c, Offset(w * 0.3f, h * 0.76f), Offset(w * 0.52f, h * 0.76f), 2.5f, cap = StrokeCap.Round)
}

// ===================== 收益走势折线图卡片 =====================
@Composable
fun TrendChartCard() {
    var period by remember { mutableStateOf(0) } // 0=近7日 1=近1月
    val data = if (period == 0) weekTrend else monthTrend
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(900, easing = LinearEasing), label = "chartProgress"
    )
    // 切换周期时重置进度动画
    val drawProgress = remember(period) { androidx.compose.runtime.mutableFloatStateOf(0f) }
    androidx.compose.runtime.LaunchedEffect(period) {
        drawProgress.floatValue = 0f
        val start = System.currentTimeMillis()
        while (drawProgress.floatValue < 1f) {
            val t = min(1f, (System.currentTimeMillis() - start) / 900f)
            drawProgress.floatValue = t
            kotlinx.coroutines.delay(8)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppColors.CardWhite)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("收益走势", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
            PeriodTabSwitch(period = period, onSwitch = { period = it })
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "区间累计收益",
            fontSize = 11.sp, color = AppColors.TextSecondary
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "+${"%.2f".format(data.last() - data.first())}",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AppColors.Rise
            )
            Spacer(Modifier.width(4.dp))
            Text("元", fontSize = 12.sp, color = AppColors.TextSecondary, modifier = Modifier.padding(bottom = 2.dp))
        }
        Spacer(Modifier.height(12.dp))
        TrendLineChart(data = data, progress = drawProgress.floatValue)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val labels = if (period == 0) listOf("05-01", "05-04", "05-07") else listOf("第1周", "第3周", "第4周")
            labels.forEach {
                Text(it, fontSize = 10.sp, color = AppColors.TextSecondary)
            }
        }
    }
}

@Composable
fun PeriodTabSwitch(period: Int, onSwitch: (Int) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .width(120.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF0F2F7))
    ) {
        val halfW = maxWidth / 2
        val offset by animateDpAsState(
            targetValue = if (period == 0) 0.dp else halfW,
            animationSpec = tween(280, easing = FastOutSlowInEasing), label = "tabOffset"
        )
        Box(
            modifier = Modifier
                .width(halfW)
                .height(24.dp)
                .padding(horizontal = 2.dp)
                .offset(x = offset)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .align(Alignment.CenterStart),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            listOf("近7日", "近1月").forEachIndexed { i, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable { onSwitch(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label, fontSize = 12.sp,
                        fontWeight = if (period == i) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (period == i) AppColors.TextPrimary else AppColors.TextSecondary
                    )
                }
            }
        }
    }
}

private fun Modifier.offset(x: Dp): Modifier =
    this.then(androidx.compose.foundation.layout.offset(x = x))

@Composable
fun TrendLineChart(data: List<Float>, progress: Float) {
    Canvas(modifier = Modifier
        .fillMaxWidth()
        .height(160.dp)) {

        val chartH = size.height - 20f
        val w = size.width
        val minV = data.min()
        val maxV = data.max()
        val range = max(1f, maxV - minV)
        val stepX = w / (data.size - 1)

        fun yOf(v: Float): Float = chartH * 0.08f + (1f - (v - minV) / range) * chartH * 0.78f

        // 网格虚线
        for (i in 1..3) {
            val gy = chartH * 0.08f + chartH * 0.78f * i / 4f
            drawLine(
                color = AppColors.Divider,
                start = Offset(0f, gy), end = Offset(w, gy),
                strokeWidth = 1f,
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )
        }

        // 进度裁剪：绘制前 progress 比例的点，末点插值
        val drawCount = max(2, (data.size * progress).toInt() + 1)
        val pts = ArrayList<Offset>(drawCount)
        for (i in 0 until min(drawCount, data.size)) {
            pts.add(Offset(i * stepX, yOf(data[i])))
        }

        val linePath = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) {
                val prev = pts[i - 1]
                val cur = pts[i]
                val midX = (prev.x + cur.x) / 2f
                cubicTo(midX, prev.y, midX, cur.y, cur.x, cur.y)
            }
        }

        // 渐变填充
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(pts.last().x, chartH)
            lineTo(pts[0].x, chartH)
            close()
        }
        clipRect(left = 0f, top = 0f, right = w * progress, bottom = size.height) {
            drawPath(
                fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(AppColors.Rise.copy(alpha = 0.22f), AppColors.Rise.copy(alpha = 0.01f)),
                    startY = 0f, endY = chartH
                )
            )
            drawPath(linePath, AppColors.Rise, style = Stroke(width = 4f, cap = StrokeCap.Round))
        }

        // 末端点标记
        if (progress > 0.98f) {
            val last