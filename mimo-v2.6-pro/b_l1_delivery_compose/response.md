## 设计思路

整体采用暖橙主色搭配中性灰白底，营造轻快且可信赖的配送氛围，层级完全依靠字号、字重与留白拉开来区分。顶部地图用 Canvas 手绘街区、道路与双色贝塞尔弧线，骑手位置通过无限循环的脉冲光环传递“实时感”。状态卡以橙色高亮倒计时为视觉焦点，4 段进度条用连线和圆点准确表达所处阶段。骑手卡与餐品卡统一使用 22dp 大圆角白卡，所有按钮都带有按压缩放反馈，费用明细用高度加透明度组合动画做展开收起。全部交互状态由 remember + mutableStateOf 驱动，倒计时按真实秒级递减。

```kotlin
package com.mimo.foodtracking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/* ----------------------------- 配色令牌 ----------------------------- */

private val Orange = Color(0xFFFF6B35)
private val OrangeDeep = Color(0xFFE9541F)
private val OrangeSoft = Color(0xFFFFF0E9)
private val Teal = Color(0xFF17BFA5)
private val Green = Color(0xFF14A06E)
private val Ink = Color(0xFF15171C)
private val InkSub = Color(0xFF6E7681)
private val Line = Color(0xFFECEFF4)
private val PageBg = Color(0xFFF4F5F7)
private val CardWhite = Color(0xFFFFFFFF)
private val StarGold = Color(0xFFF0A73F)
private val StarGoldDeep = Color(0xFFD98E1B)

/* ----------------------------- 数据模型 ----------------------------- */

private data class Dish(
    val name: String,
    val spec: String,
    val count: Int,
    val price: Double,
    val colors: List<Color>
) {
    val priceText: String get() = "¥" + "%.2f".format(price)
}

private data class Step(val title: String, val time: String)

private enum class ContactState { Idle, Calling }

private val orderSteps = listOf(
    Step("已下单", "18:02"),
    Step("商家备餐", "18:12"),
    Step("配送中", "18:26"),
    Step("已送达", "18:45")
)

private val dishes = listOf(
    Dish("黑椒牛柳饭", "大份 · 微辣 · 加饭", 1, 26.0, listOf(Color(0xFFFFBE93), Color(0xFFFF6B35))),
    Dish("蒜香烤翅", "4 只装 · 原味", 1, 18.0, listOf(Color(0xFFFFE3AE), Color(0xFFF0A73F))),
    Dish("清炒时蔬", "少油 · 不要蒜", 1, 12.0, listOf(Color(0xFFB9E7B7), Color(0xFF3F9E58))),
    Dish("柠檬蜂蜜茶", "去冰 · 三分糖", 1, 9.0, listOf(Color(0xFFC3E6F7), Color(0xFF3FA0D8)))
)

private const val SUBTOTAL = 65.00
private const val DELIVERY_FEE = 4.50
private const val PACKING_FEE = 3.00
private const val DISCOUNT = 9.00
private const val TOTAL = SUBTOTAL + DELIVERY_FEE + PACKING_FEE - DISCOUNT

/* ----------------------------- 主页面 ----------------------------- */

@Composable
private fun OrderTrackingScreen() {
    var feeExpanded by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableStateOf(12 * 60 + 40) }
    var tipped by remember { mutableStateOf(false) }
    var contactState by remember { mutableStateOf(ContactState.Idle) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
    }

    LaunchedEffect(contactState) {
        if (contactState == ContactState.Calling) {
            delay(1800)
            contactState = ContactState.Idle
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
        ) {
            DeliveryMap(modifier = Modifier.fillMaxSize())
            MapTopBar(modifier = Modifier.align(Alignment.TopCenter))
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, PageBg)))
            )
            DistancePill(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 42.dp)
            )
        }

        Column(
            modifier = Modifier
                .offset(y = (-32).dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            StatusCard(secondsLeft = secondsLeft)

            Spacer(Modifier.height(12.dp))

            RiderCard(
                contactState = contactState,
                tipped = tipped,
                onContact = {
                    if (contactState != ContactState.Calling) {
                        contactState = ContactState.Calling
                    }
                },
                onTip = { tipped = !tipped }
            )

            Spacer(Modifier.height(12.dp))

            OrderCard(
                expanded = feeExpanded,
                onToggle = { feeExpanded = !feeExpanded }
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "配送服务由「闪送」提供 · 客服 400-820-1234",
                fontSize = 10.sp,
                color = InkSub.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/* ----------------------------- 地图区域 ----------------------------- */

@Composable
private fun DeliveryMap(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "map")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFEDF2EC), Color(0xFFF7F8F4)),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )

        // 模拟街区
        val blockColor = Color(0xFFE1E9DD)
        val blocks = listOf(
            Offset(w * 0.03f, h * 0.08f) to Size(w * 0.22f, h * 0.18f),
            Offset(w * 0.36f, h * 0.05f) to Size(w * 0.24f, h * 0.17f),
            Offset(w * 0.74f, h * 0.10f) to Size(w * 0.21f, h * 0.15f),
            Offset(w * 0.05f, h * 0.42f) to Size(w * 0.18f, h * 0.16f),
            Offset(w * 0.38f, h * 0.44f) to Size(w * 0.23f, h * 0.18f),
            Offset(w * 0.73f, h * 0.47f) to Size(w * 0.23f, h * 0.17f),
            Offset(w * 0.09f, h * 0.76f) to Size(w * 0.22f, h * 0.15f),
            Offset(w * 0.47f, h * 0.79f) to Size(w * 0.29f, h * 0.13f)
        )
        blocks.forEach { (topLeft, blockSize) ->
            drawRoundRect(
                color = blockColor,
                topLeft = topLeft,
                size = blockSize,
                cornerRadius = CornerRadius(12f, 12f)
            )
        }

        // 道路
        val road = Color.White.copy(alpha = 0.92f)
        drawLine(road, Offset(0f, h * 0.32f), Offset(w, h * 0.32f), strokeWidth = 16.dp.toPx(), cap = StrokeCap.Round)
        drawLine(road, Offset(0f, h * 0.70f), Offset(w, h * 0.70f), strokeWidth = 20.dp.toPx(), cap = StrokeCap.Round)
        drawLine(road, Offset(w * 0.31f, 0f), Offset(w * 0.31f, h), strokeWidth = 14.dp.toPx(), cap = StrokeCap.Round)
        drawLine(road, Offset(w * 0.69f, 0f), Offset(w * 0.69f, h), strokeWidth = 14.dp.toPx(), cap = StrokeCap.Round)

        // 配送路径
        val start = Offset(w * 0.16f, h * 0.76f)
        val end = Offset(w * 0.84f, h * 0.22f)
        val control = Offset(w * 0.32f, h * 0.08f)
        val progress = 0.58f

        fun pointAt(t: Float): Offset {
            val u = 1f - t
            return Offset(
                u * u * start.x + 2f * u * t * control.x + t * t * end.x,
                u * u * start.y + 2f * u * t * control.y + t * t * end.y
            )
        }

        val segments = 64

        val donePath = Path()
        for (i in 0..segments) {
            val p = pointAt(progress * i / segments)
            if (i == 0) donePath.moveTo(p.x, p.y) else donePath.lineTo(p.x, p.y)
        }
        drawPath(
            path = donePath,
            color = Teal.copy(alpha = 0.16f),
            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = donePath,
            color = Teal,
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        )

        val remainPath = Path()
        for (i in 0..segments) {
            val t = progress + (1f - progress) * i / segments
            val p = pointAt(t)
            if (i == 0) remainPath.moveTo(p.x, p.y) else remainPath.lineTo(p.x, p.y)
        }
        drawPath(
            path = remainPath,
            color = Orange.copy(alpha = 0.55f),
            style = Stroke(
                width = 5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 13f), 0f)
            )
        )

        // 商家起点
        val markBox = 30.dp.toPx()
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(start.x - markBox / 2f, start.y - markBox / 2f),
            size = Size(markBox, markBox),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
        drawRoundRect(
            color = Orange,
            topLeft = Offset(start.x - markBox / 2f, start.y - markBox / 2f),
            size = Size(markBox, markBox),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(OrangeDeep, radius = 4.5.dp.toPx(), center = start)

        // 用户终点
        drawCircle(Color.White.copy(alpha = 0.96f), radius = 16.dp.toPx(), center = end)
        drawCircle(Ink, radius = 7.5.dp.toPx(), center = end)
        drawCircle(Color.White, radius = 3.dp.toPx(), center = end)

        // 骑手当前位置
        val riderPos = pointAt(progress)
        val core = 9.dp.toPx()
        drawCircle(
            color = Orange.copy(alpha = 0.22f * (1f - pulse)),
            radius = core + 26.dp.toPx() * pulse,
            center = riderPos
        )
        drawCircle(Color.White, radius = core + 4.dp.toPx(), center = riderPos)
        drawCircle(Orange, radius = core, center = riderPos)
    }
}

@Composable
private fun MapTopBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleIconButton { BackArrow() }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.94f))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "订单追踪",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
        }
        Spacer(Modifier.weight(1f))
        CircleIconButton { MoreDots() }
    }
}

@Composable
private fun CircleIconButton(onClick: () -> Unit = {}, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.94f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun BackArrow() {
    Canvas(Modifier.size(18.dp)) {
        val s = size.minDimension
        val sw = 2.dp.toPx()
        drawLine(Ink, Offset(s * 0.62f, s * 0.22f), Offset(s * 0.32f, s * 0.5f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(Ink, Offset(s * 0.32f, s * 0.5f), Offset(s * 0.62f, s * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
private fun MoreDots() {
    Canvas(Modifier.size(18.dp)) {
        val r = 1.8.dp.toPx()
        val cy = size.height / 2f
        listOf(0.28f, 0.5f, 0.72f).forEach { f ->
            drawCircle(Ink, radius = r, center = Offset(size.width * f, cy))
        }
    }
}

@Composable
private fun DistancePill(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.94f))
            .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(7.dp)
                .background(Teal, CircleShape)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = "骑手距离您 1.2 km",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Ink
        )
    }
}

/* ----------------------------- 状态卡片 ----------------------------- */

@Composable
private fun StatusCard(secondsLeft: Int) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "骑手正在配送中",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "预计 18:45 送达，请保持电话畅通",
                    fontSize = 12.sp,
                    color = InkSub
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCountdown(secondsLeft),
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Orange,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "剩余时间",
                    fontSize = 10.sp,
                    color = InkSub
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        ProgressSteps(currentIndex = 2)
    }
}

private fun formatCountdown(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}

@Composable
private fun ProgressSteps(currentIndex: Int) {
    Row(Modifier.fillMaxWidth()) {
        orderSteps.forEachIndexed { index, step ->
            val done = index < currentIndex
            val active = index == currentIndex

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                color = if (index == 0) Color.Transparent
                                else if (done || active) Orange else Line,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )

                    Box(
                        modifier = Modifier.size(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (active) {
                            Box(
                                Modifier
                                    .size(16.dp)
                                    .background(Orange.copy(alpha = 0.16f), CircleShape)
                            )
                        }
                        Box(
                            Modifier
                                .size(if (done || active) 9.dp else 7.dp)
                                .background(
                                    color = when {
                                        active -> Orange
                                        done -> Orange.copy(alpha = 0.55f)
                                        else -> Line
                                    },
                                    shape = CircleShape
                                )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                color = if (index == orderSteps.lastIndex) Color.Transparent
                                else if (done) Orange else Line,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                }

                Spacer(Modifier.height(9.dp))

                Text(
                    text = step.title,
                    fontSize = 10.sp,
                    maxLines = 1,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) Ink else InkSub
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = step.time,
                    fontSize = 9.sp,
                    maxLines = 1,
                    color = InkSub.copy(alpha = 0.8f)
                )
            }
        }
    }
}

/* ----------------------------- 骑手卡片 ----------------------------- */

@Composable
private fun RiderCard(
    contactState: ContactState,
    tipped: Boolean,
    onContact: () -> Unit,
    onTip: () -> Unit
) {
    val tipBg by animateColorAsState(
        targetValue = if (tipped) OrangeSoft else Orange,
        label = "tipBg"
    )
    val tipFg by animateColorAsState(
        targetValue = if (tipped) OrangeDeep else Color.White,
        label = "tipFg"
    )

    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFFFFC98F), Orange))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "王",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .background(Color.White, CircleShape)
                        .padding(3.dp)
                        .background(Green, CircleShape)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "王建国",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Ink
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFF6E5))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "★", fontSize = 9.sp, color = StarGold)
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "4.9",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StarGoldDeep
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "专送骑士 · 已安全配送 1280 单",
                    fontSize = 11.sp,
                    color = InkSub
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PressableButton(
                modifier = Modifier.weight(1f),
                background = Color(0xFFF4F6F8),
                onClick = onContact
            ) {
                Text(
                    text = if (contactState == ContactState.Calling) "正在接通..." else "联系骑手",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (contactState == ContactState.Calling) Orange else Ink
                )
            }

            PressableButton(
                modifier = Modifier.weight(1f),
                background = tipBg,
                onClick = onTip
            ) {
                Text(
                    text = if (tipped) "已打赏 ¥5" else "打赏骑手",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tipFg
                )
            }
        }
    }
}

@Composable
private fun PressableButton(
    modifier: Modifier = Modifier,
    background: Color,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        label = "buttonScale"
    )

    Box(
        modifier = modifier
            .height(44.dp)
            .scale(scale)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/* ----------------------------- 餐品与费用卡片 ----------------------------- */

@Composable
private fun OrderCard(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Orange, OrangeDeep))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "川",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "川味小馆 · 家常菜",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "共 4 件商品 · 订单号 #8293",
                    fontSize = 11.sp,
                    color = InkSub
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        dishes.forEachIndexed { index, dish ->
            DishRow(dish = dish)
            if (index != dishes.lastIndex) {
                Spacer(Modifier.height(13.dp))
            }
        }

        Spacer(Modifier.height(16.dp))
        HorizontalLine()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { onToggle() }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "费用明细",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Ink
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "含配送费 ¥4.50",
                fontSize = 11.sp,
                color = InkSub
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "¥" + "%.2f".format(TOTAL),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
            Spacer(Modifier.width(6.dp))
            Chevron(rotation = if (expanded) 180f else 0f)
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(animationSpec = tween(200)) +
                    expandVertically(animationSpec = tween(230)),
            exit = fadeOut(animationSpec = tween(140)) +
                    shrinkVertically(animationSpec = tween(200))
        ) {
            Column(Modifier.padding(top = 6.dp)) {
                FeeRow("商品小计", "¥" + "%.2f".format(SUBTOTAL))
                FeeRow("配送费", "¥" + "%.2f".format(DELIVERY_FEE))
                FeeRow("包装费", "¥" + "%.2f".format(PACKING_FEE))
                FeeRow("满减优惠", "-¥" + "%.2f".format(DISCOUNT), valueColor = Green)
            }
        }

        Spacer(Modifier.height(12.dp))
        HorizontalLine()
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "实付金额",
                fontSize = 13.sp,
                color = InkSub
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "¥",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Orange
            )
            Text(
                text = "%.2f".format(TOTAL),
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Orange
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "餐品如有问题，可在送达后 24 小时内申请售后",
            fontSize = 10.sp,
            color = InkSub.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun DishRow(dish: Dish) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(dish.colors)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = dish.name.take(1),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.92f)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                text = dish.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = dish.spec,
                fontSize = 11.sp,
                color = InkSub,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = dish.priceText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "x${dish.count}",
                fontSize = 11.sp,
                color = InkSub
            )
        }
    }
}

@Composable
private fun FeeRow(label: String, value: String, valueColor: Color = InkSub) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, color = InkSub)
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}

@Composable
private fun Chevron(rotation: Float) {
    Canvas(
        Modifier
            .size(14.dp)
            .rotate(rotation)
    ) {
        val s = size.minDimension
        val sw = 1.8.dp.toPx()
        drawLine(InkSub, Offset(s * 0.22f, s * 0.38f), Offset(s * 0.5f, s * 0.66f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(InkSub, Offset(s * 0.5f, s * 0.66f), Offset(s * 0.78f, s * 0.38f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

/* ----------------------------- 通用容器 ----------------------------- */

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardWhite)
            .padding(18.dp),
        content = content
    )
}

@Composable
private fun HorizontalLine() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Line)
    )
}

/* ----------------------------- 预览 ----------------------------- */

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OrderTrackingPreview() {
    MaterialTheme {
        OrderTrackingScreen()
    }
}
```