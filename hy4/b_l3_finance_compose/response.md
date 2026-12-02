**设计思路**
1. **视觉基调**：采用「深空蓝」暗色系搭配香槟金与霓虹蓝紫渐变，营造专业沉稳的高端理财氛围，核心卡片通过微渐变与 20dp 统一圆角建立清晰的层级与质感。
2. **信息架构**：以总资产为视觉锚点，图表区与快捷操作紧凑承接，持仓列表增加呼吸留白；全页基于 `LazyColumn` 组织，兼顾滚动性能与列表重排动画。
3. **自绘与动效**：折线图与环形图、乃至眼睛/快捷图标均基于 `Canvas` 纯手绘零图标依赖，周期 Tab 驱动路径「自底升起」插值，脱敏、排序均接入 `AnimatedContent` 与 `animateItemPlacement` 实现丝滑状态过渡。
4. **语义细节**：遵循国内理财习惯以柔红标识正收益、青绿标识负收益，风险标签、涨跌三角与图例均做轻量化处理，降低认知负荷的同时保留数据敏感度。

```kotlin
package com.example.wealthdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.Canvas
import kotlin.math.roundToInt

/* ---------------------------- 配色常量 ---------------------------- */
private val BgDeep = Color(0xFF0A0E1A)
private val CardTop = Color(0xFF1C2340)
private val CardBottom = Color(0xFF141A2E)
private val ChipBg = Color(0xFF222A45)
private val GoldStart = Color(0xFFF5D89C)
private val GoldEnd = Color(0xFFD9A441)
private val UpRed = Color(0xFFFF6B7A)
private val DownGreen = Color(0xFF3DDC97)
private val LineBlue = Color(0xFF5B9DFF)
private val CashBlue = Color(0xFF5B9DFF)
private val BondGold = Color(0xFFE8C87A)
private val EquityPurple = Color(0xFFA98BFF)
private val TextPrimary = Color(0xFFF0F2F8)
private val TextSecondary = Color(0xFF8892AB)
private val GridLine = Color(0x1AFFFFFF)
private val CardShape = RoundedCornerShape(20.dp)
private val TagShape = RoundedCornerShape(6.dp)

/* ---------------------------- Mock 数据 ---------------------------- */
data class TrendPoint(val label: String, val ratio: Float)

private val WeekTrend = listOf(
    TrendPoint("周一", 0.22f), TrendPoint("周二", 0.46f), TrendPoint("周三", 0.34f),
    TrendPoint("周四", 0.68f), TrendPoint("周五", 0.58f), TrendPoint("周六", 0.82f),
    TrendPoint("周日", 0.95f)
)
private val MonthTrend = listOf(
    TrendPoint("1日", 0.12f), TrendPoint("5日", 0.30f), TrendPoint("10日", 0.26f),
    TrendPoint("15日", 0.56f), TrendPoint("20日", 0.49f), TrendPoint("25日", 0.78f),
    TrendPoint("30日", 0.92f)
)

data class AssetSlice(val name: String, val percent: Float, val color: Color)
private val AssetSlices = listOf(
    AssetSlice("现金", 0.15f, CashBlue),
    AssetSlice("固收", 0.45f, BondGold),
    AssetSlice("权益", 0.40f, EquityPurple)
)

enum class SortType { BY_YIELD, BY_AMOUNT }

data class Holding(
    val id: Int,
    val name: String,
    val risk: String,
    val amount: Double,
    val dailyYield: Double,
    val yieldRate: Double
)

private val MockHoldings = listOf(
    Holding(1, "稳健增利 90 天", "中低风险", 320000.00, 86.40, 0.027),
    Holding(2, "沪深 300 指数增强", "中高风险", 458200.50, -1240.30, -0.271),
    Holding(3, "现金宝 · 活期+", "低风险", 158050.38, 12.86, 0.008),
    Holding(4, "全球科技精选 QDII", "高风险", 350200.00, 2421.54, 0.691)
)

private fun fmtMoney(v: Double): String = "%,.2f".format(v)

/* ---------------------------- 纯 Canvas 图标集 ---------------------------- */
private object DashIcons {
    fun DrawScope.eye(maskedProgress: Float, color: Color) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rx = size.width * 0.40f
        val ry = size.height * 0.25f
        val sw = 1.6.dp.toPx()
        drawOval(
            color = color,
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2, ry * 2),
            style = Stroke(sw)
        )
        val pupilAlpha = (1f - maskedProgress * 2f).coerceIn(0f, 1f)
        if (pupilAlpha > 0f) {
            drawCircle(color.copy(alpha = pupilAlpha), 2.6.dp.toPx(), Offset(cx, cy))
        }
        val slashAlpha = ((maskedProgress - 0.5f) * 2f).coerceIn(0f, 1f)
        if (slashAlpha > 0f) {
            drawLine(
                color.copy(alpha = slashAlpha),
                Offset(cx - rx, cy + ry),
                Offset(cx + rx, cy - ry),
                sw, StrokeCap.Round
            )
        }
    }

    fun DrawScope.arrowIn(c: Color) = arrow(c, down = true)
    fun DrawScope.arrowOut(c: Color) = arrow(c, down = false)

    private fun DrawScope.arrow(c: Color, down: Boolean) {
        val sw = 1.8.dp.toPx()
        val cx = size.width / 2f
        val top = 5.dp.toPx()
        val bottom = 17.dp.toPx()
        val tipY = if (down) bottom else top
        val tailY = if (down) top else bottom
        val wingY = if (down) bottom - 5.dp.toPx() else top + 5.dp.toPx()
        drawLine(c, Offset(cx, tailY), Offset(cx, tipY), sw, StrokeCap.Round)
        drawLine(c, Offset(cx - 5.dp.toPx(), wingY), Offset(cx, tipY), sw, StrokeCap.Round)
        drawLine(c, Offset(cx + 5.dp.toPx(), wingY), Offset(cx, tipY), sw, StrokeCap.Round)
        val baseY = if (down) 20.dp.toPx() else 4.dp.toPx()
        drawLine(c, Offset(5.dp.toPx(), baseY), Offset(size.width - 5.dp.toPx(), baseY), sw, StrokeCap.Round)
    }

    fun DrawScope.plan(c: Color) {
        val sw = 1.6.dp.toPx()
        val l = 4.dp.toPx()
        val r = size.width - 4.dp.toPx()
        val t = 5.dp.toPx()
        val b = size.height - 4.dp.toPx()
        drawRoundRect(
            color = c, topLeft = Offset(l, t), size = Size(r - l, b - t),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
            style = Stroke(sw)
        )
        drawLine(c, Offset(l, t + 5.dp.toPx()), Offset(r, t + 5.dp.toPx()), sw)
        listOf(8.dp.toPx(), 13.dp.toPx(), 18.dp.toPx()).forEachIndexed { i, x ->
            drawCircle(c, 1.2.dp.toPx(), Offset(x, t + 11.dp.toPx() + (i % 2) * 4.dp.toPx()))
        }
    }

    fun DrawScope.bill(c: Color) {
        val sw = 1.6.dp.toPx()
        val xs = 5.dp.toPx()
        listOf(7.dp.toPx(), 12.dp.toPx(), 17.dp.toPx(), 22.dp.toPx()).forEachIndexed { i, y ->
            val end = if (i == 1 || i == 3) size.width - 8.dp.toPx() else size.width - 5.dp.toPx()
            drawLine(c, Offset(xs, y), Offset(end, y), sw, StrokeCap.Round)
        }
    }

    fun DrawScope.sort(c: Color) {
        val sw = 1.5.dp.toPx()
        val cx1 = 5.dp.toPx()
        val cx2 = size.width - 5.dp.toPx()
        drawLine(c, Offset(cx1, 5.dp.toPx()), Offset(cx1, 15.dp.toPx()), sw, StrokeCap.Round)
        drawLine(c, Offset(cx1 - 2.dp.toPx(), 7.dp.toPx()), Offset(cx1, 5.dp.toPx()), sw, StrokeCap.Round)
        drawLine(c, Offset(cx1 + 2.dp.toPx(), 7.dp.toPx()), Offset(cx1, 5.dp.toPx()), sw, StrokeCap.Round)
        drawLine(c, Offset(cx2, 15.dp.toPx()), Offset(cx2, 5.dp.toPx()), sw, StrokeCap.Round)
        drawLine(c, Offset(cx2 - 2.dp.toPx(), 13.dp.toPx()), Offset(cx2, 15.dp.toPx()), sw, StrokeCap.Round)
        drawLine(c, Offset(cx2 + 2.dp.toPx(), 13.dp.toPx()), Offset(cx2, 15.dp.toPx()), sw, StrokeCap.Round)
    }

    fun DrawScope.triangle(up: Boolean, c: Color) {
        val p = Path().apply {
            if (up) {
                moveTo(size.width / 2f, 2.dp.toPx())
                lineTo(size.width - 2.dp.toPx(), size.height - 2.dp.toPx())
                lineTo(2.dp.toPx(), size.height - 2.dp.toPx())
            } else {
                moveTo(2.dp.toPx(), 2.dp.toPx())
                lineTo(size.width - 2.dp.toPx(), 2.dp.toPx())
                lineTo(size.width / 2f, size.height - 2.dp.toPx())
            }
            close()
        }
        drawPath(p, c)
    }
}

/* ---------------------------- 主页面 ---------------------------- */
@OptIn(ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)
@Composable
fun WealthDashboardScreen() {
    var isMasked by remember { mutableStateOf(false) }
    var period by remember { mutableStateOf(0) }
    var sortType by remember { mutableStateOf(SortType.BY_YIELD) }

    val sortedHoldings = remember(sortType) {
        when (sortType) {
            SortType.BY_YIELD -> MockHoldings.sortedByDescending { it.dailyYield }
            SortType.BY_AMOUNT -> MockHoldings.sortedByDescending { it.amount }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDeep)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item { TopBar() }
        item { TotalAssetCard(isMasked) { isMasked = !isMasked } }
        item { QuickActionRow() }
        item { TrendChartCard(period) { period = it } }
        item { DonutChartCard() }
        item {
            HoldingsHeader(sortType) {
                sortType = if (sortType == SortType.BY_YIELD) SortType.BY_AMOUNT else SortType.BY_YIELD
            }
        }
        itemsIndexed(sortedHoldings, key = { _, h -> h.id }) { _, holding ->
            HoldingItem(
                holding = holding,
                modifier = Modifier.animateItemPlacement(tween(380, easing = FastOutSlowInEasing))
            )
        }
    }
}

/* ---------------------------- 子组件 ---------------------------- */
@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("晚上好，陈先生", color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Text("资产总览", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ChipBg)
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(18.dp)) {
                DashIcons.bill(TextPrimary)
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun TotalAssetCard(isMasked: Boolean, onToggle: () -> Unit) {
    val eyeProgress by animateFloatAsState(
        targetValue = if (isMasked) 1f else 0f,
        animationSpec = tween(300), label = "eye"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
            .border(1.dp, Color(0x14FFFFFF), CardShape)
            .padding(22.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("总资产 (元)", color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggle
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(20.dp)) {
                        DashIcons.eye(eyeProgress, TextSecondary)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            AnimatedContent(
                targetState = isMasked,
                transitionSpec = {
                    fadeIn(tween(240)) togetherWith fadeOut(tween(240)) using SizeTransform(clip = false)
                },
                label = "amount"
            ) { masked ->
                Text(
                    text = if (masked) "¥ ********" else "¥ 1,286,450.88",
                    style = TextStyle(
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        brush = Brush.linearGradient(listOf(GoldStart, GoldEnd))
                    )
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x0AFFFFFF))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricCell("昨日收益", "+1,280.50", UpRed, up = true)
                Box(Modifier.width(1.dp).height(28.dp).background(Color(0x14FFFFFF)))
                MetricCell("累计收益率", "+12.86%", UpRed, up = true)
            }
        }
    }
}

@Composable
private fun MetricCell(label: String, value: String, tint: Color, up: Boolean) {
    Column {
        Text(label, color = TextSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(10.dp)) { DashIcons.triangle(up, tint) }
            Spacer(Modifier.width(5.dp))
            Text(value, color = tint, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun QuickActionRow() {
    val actions = listOf("转入", "转出", "定投计划", "收益账单")
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        actions.forEachIndexed { index, title ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(ChipBg)
                        .border(1.dp, Color(0x18FFFFFF), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(24.dp)) {
                        when (index) {
                            0 -> DashIcons.arrowIn(GoldStart)
                            1 -> DashIcons.arrowOut(LineBlue)
                            2 -> DashIcons.plan(EquityPurple)
                            3 -> DashIcons.bill(DownGreen)
                        }
                    }
                }
                Spacer(Modifier.height(9.dp))
                Text(title, color = TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun TrendChartCard(period: Int, onPeriodChange: (Int) -> Unit) {
    val points = if (period == 0) WeekTrend else MonthTrend
    val trendAnim = remember { Animatable(0f) }

    LaunchedEffect(period) {
        trendAnim.snapTo(0f)
        trendAnim.animateTo(1f, tween(720, easing = FastOutSlowInEasing))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
            .border(1.dp, Color(0x14FFFFFF), CardShape)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("收益走势", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            PeriodTab(period, onPeriodChange)
        }

        Spacer(Modifier.height(18.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
        ) {
            val w = size.width
            val h = size.height
            val baseY = h - 6.dp.toPx()
            val topPad = 10.dp.toPx()
            val usableH = baseY - topPad
            val p = trendAnim.value

            // 横向虚线网格
            val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()), 0f)
            for (i in 0..2) {
                val y = topPad + usableH * i / 2f
                drawLine(GridLine, Offset(0f, y), Offset(w, y), 1.dp.toPx(), pathEffect = dash)
            }

            val stepX = w / (points.size - 1)
            val animated = points.mapIndexed { i, pt ->
                val targetY = baseY - usableH * pt.ratio
                Offset(i * stepX, baseY - (baseY - targetY) * p)
            }

            val linePath = Path().apply {
                moveTo(animated[0].x, animated[0].y)
                for (i in 0 until animated.size - 1) {
                    val a = animated[i]
                    val b = animated[i + 1]
                    val midX = (a.x + b.x) / 2f
                    cubicTo(midX, a.y, midX, b.y, b.x, b.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(animated.last().x, baseY)
                lineTo(animated.first().x, baseY)
                close()
            }

            drawPath(
                fillPath,
                Brush.verticalGradient(
                    listOf(LineBlue.copy(alpha = 0.38f * p), LineBlue.copy(alpha = 0f)),
                    startY = topPad, endY = baseY
                )
            )
            drawPath(
                linePath,
                LineBlue,
                style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round)
            )

            // 末端高亮点
            val last = animated.last()
            drawCircle(LineBlue.copy(alpha = 0.22f * p), 7.dp.toPx(), last)
            drawCircle(Color(0xFFEAF2FF), 3.2.dp.toPx(), last)
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { pt ->
                Text(
                    pt.label,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(38.dp)
                )
            }
        }
    }
}

@Composable
private fun PeriodTab(period: Int, onChange: (Int) -> Unit) {
    val tabW = 68.dp
    val offsetX by animateDpAsState(
        targetValue = if (period == 0) 0.dp else tabW,
        animationSpec = tween(300, easing = FastOutSlowInEasing), label = "tab"
    )
    Box(
        modifier = Modifier
            .width(tabW * 2)
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ChipBg)
    ) {
        Box(
            modifier = Modifier
                .offset(x = offsetX)
                .size(tabW, 32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(GoldEnd.copy(alpha = 0.16f))
                .border(1.dp, GoldEnd.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        )
        Row(Modifier.fillMaxSize()) {
            listOf("近 7 日", "近 1 月").forEachIndexed { i, t ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        t,
                        color = if (period == i) GoldStart else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (period == i) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).clickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null
            ) { onChange(0) })
            Box(Modifier.weight(1f).clickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null
            ) { onChange(1) })
        }
    }
}

@Composable
private fun DonutChartCard() {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(950, easing = FastOutSlowInEasing), label = "donut"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
            .border(1.dp, Color(0x14FFFFFF), CardShape)
            .padding(20.dp)
    ) {
        Text("资产分布", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(116.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 20.dp.toPx()
                    val inset = stroke / 2f + 2.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    val gap = 8f
                    var start = -90f
                    AssetSlices.forEach { s ->
                        val full = s.percent * 360f * progress
                        val sweep = (full - gap).coerceAtLeast(0f)
                        if (sweep > 0f) {
                            drawArc(
                                color = s.color,
                                startAngle = start + gap / 2f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(stroke, cap = StrokeCap.Round)
                            )
                        }
                        start += full
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("总配比", color = TextSecondary, fontSize = 11.sp)
                    Text("100%", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.width(24.dp))

            Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.weight(1f)) {
                AssetSlices.forEach { s ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(s.color)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(s.name, color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text(
                            "${(s.percent * 100).roundToInt()}%",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun HoldingsHeader(sortType: SortType, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("我的持仓", color = TextPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedContent(
                targetState = sortType,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                label = "sortLabel"
            ) { t ->
                Text(
                    if (t == SortType.BY_YIELD) "按收益" else "按金额",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.width(6.dp))
            Canvas(Modifier.size(16.dp)) { DashIcons.sort(TextSecondary) }
        }
    }
}

@Composable
private fun HoldingItem(holding: Holding, modifier: Modifier = Modifier) {
    val isUp = holding.dailyYield >= 0
    val tint = if (isUp) UpRed else DownGreen
    val sign = if (isUp) "+" else ""

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
            .border(1.dp, Color(0x10FFFFFF), CardShape)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(holding.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(TagShape)
                    .background(ChipBg)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(holding.risk, color = TextSecondary, fontSize = 10.sp)
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                "¥ ${fmtMoney(holding.amount)}",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(9.dp)) { DashIcons.triangle(isUp, tint) }
                Spacer(Modifier.width(4.dp))
                Text(
                    "$sign${fmtMoney(holding.dailyYield)}",
                    color = tint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "$sign${"%.2f".format(holding.yieldRate * 100)}%",
                    color = tint.copy(alpha = 0.75f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

/* ---------------------------- 入口 & Preview ---------------------------- */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                WealthDashboardScreen()
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WealthDashboardPreview() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        WealthDashboardScreen()
    }
}
```