设计采用“暖橙强调、冷灰页面底、白色大圆角卡片”的视觉体系，将实时地图、送达倒计时和订单进度作为第一视觉层级，骑手操作与账单信息依次展开。地图完全通过 Canvas 绘制街区、道路、贝塞尔配送路径、起终点与骑手脉冲标记，并支持展开地图和刷新配送位置。费用明细、打赏金额、联系反馈等交互均由 Compose 状态驱动，配合高度、颜色、旋转与可见性动画，送达倒计时则会真实逐秒递减。整体不依赖网络或图片资源，可直接放入使用 Material 3 的 Compose 工程运行。

```kotlin
package com.example.deliverytracker

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlinx.coroutines.delay

private val PageBackground = Color(0xFFF5F6FA)
private val CardBackground = Color(0xFFFFFFFF)
private val InkPrimary = Color(0xFF182230)
private val InkSecondary = Color(0xFF697586)
private val InkTertiary = Color(0xFF9AA4B2)
private val BrandOrange = Color(0xFFFF6B35)
private val BrandOrangeDark = Color(0xFFF0522D)
private val BrandOrangeSoft = Color(0xFFFFF0E9)
private val SuccessGreen = Color(0xFF18A874)
private val SuccessSoft = Color(0xFFE9F8F1)
private val TrackColor = Color(0xFFE9EDF2)
private val DividerColor = Color(0xFFF0F1F5)
private val SoftPanel = Color(0xFFF8F9FB)
private val MapBackground = Color(0xFFEEF3EF)
private val RiderBlue = Color(0xFF617FCB)

private const val ShopName = "山野川湘·现炒（西湖银泰店）"
private const val DeliveryFee = 3.50
private const val FoodSubtotal = 99.60
private const val PackingFee = 4.00
private const val TotalPaid = 95.10

private val OrderSteps = listOf("已下单", "商家备餐", "配送中", "已送达")

private data class Dish(
    val name: String,
    val specification: String,
    val quantity: Int,
    val unitPrice: Double,
    val thumbnailText: String,
    val accentColor: Color
)

private data class MapBlock(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val color: Color
)

private val MockDishes = listOf(
    Dish(
        name = "小炒黄牛肉",
        specification = "微辣 · 标准份 · 加香菜",
        quantity = 1,
        unitPrice = 42.80,
        thumbnailText = "牛",
        accentColor = Color(0xFFD96745)
    ),
    Dish(
        name = "农家小炒肉",
        specification = "中辣 · 标准份 · 五花肉",
        quantity = 1,
        unitPrice = 32.80,
        thumbnailText = "炒",
        accentColor = Color(0xFFD99032)
    ),
    Dish(
        name = "清炒时蔬",
        specification = "蒜蓉 · 少油 · 当季蔬菜",
        quantity = 1,
        unitPrice = 18.00,
        thumbnailText = "蔬",
        accentColor = Color(0xFF48A078)
    ),
    Dish(
        name = "五常大米饭",
        specification = "东北五常大米 · 单人碗装",
        quantity = 2,
        unitPrice = 3.00,
        thumbnailText = "米",
        accentColor = Color(0xFF8B82C9)
    )
)

@Composable
fun OrderTrackingScreen() {
    var remainingSeconds by remember { mutableStateOf(14 * 60 + 32) }
    var riderProgress by remember { mutableStateOf(0.58f) }
    var mapExpanded by remember { mutableStateOf(false) }
    var feesExpanded by remember { mutableStateOf(false) }
    var tipPanelExpanded by remember { mutableStateOf(false) }
    var tippedAmount by remember { mutableStateOf<Int?>(null) }
    var toastMessage by remember { mutableStateOf("") }
    var toastTick by remember { mutableStateOf(0) }

    val animatedRiderProgress by animateFloatAsState(
        targetValue = riderProgress,
        animationSpec = tween(
            durationMillis = 900,
            easing = FastOutSlowInEasing
        ),
        label = "riderProgress"
    )

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
    }

    LaunchedEffect(toastTick) {
        if (toastTick > 0) {
            delay(2200L)
            toastMessage = ""
        }
    }

    fun notify(message: String) {
        toastMessage = message
        toastTick += 1
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PageBackground
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(BrandOrange, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(9.dp))
                            Text(
                                text = "订单追踪",
                                color = InkPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "订单号 202406180386",
                            color = InkTertiary,
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = "联系客服",
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(CardBackground)
                            .clickable { notify("已为你接入订单专属客服") }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        color = InkSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                DeliveryMapCard(
                    progress = animatedRiderProgress,
                    expanded = mapExpanded,
                    onToggleExpand = { mapExpanded = !mapExpanded },
                    onRefresh = {
                        riderProgress = (riderProgress + 0.055f).coerceAtMost(0.92f)
                        notify("骑手位置已更新，当前路况畅通")
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                OrderStatusCard(
                    remainingSeconds = remainingSeconds,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                RiderCard(
                    tippedAmount = tippedAmount,
                    tipPanelExpanded = tipPanelExpanded,
                    onContact = {
                        notify("正在通过隐私号码呼叫刘师傅")
                    },
                    onTipPanelToggle = {
                        if (tippedAmount == null) {
                            tipPanelExpanded = !tipPanelExpanded
                        } else {
                            notify("你已打赏过本单，感谢对骑手的支持")
                        }
                    },
                    onTipSelected = { amount ->
                        tippedAmount = amount
                        tipPanelExpanded = false
                        notify("打赏 ¥$amount 成功，心意已送达")
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                OrderBillCard(
                    expanded = feesExpanded,
                    onToggleExpanded = { feesExpanded = !feesExpanded },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "配送服务由平台专送提供 · 全程隐私号码保护",
                    modifier = Modifier.fillMaxWidth(),
                    color = InkTertiary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))
            }

            ActionToast(
                message = toastMessage,
                visible = toastMessage.isNotEmpty(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            )
        }
    }
}

@Composable
private fun DeliveryMapCard(
    progress: Float,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mapHeight by animateDpAsState(
        targetValue = if (expanded) 356.dp else 252.dp,
        animationSpec = tween(
            durationMillis = 400,
            easing = FastOutSlowInEasing
        ),
        label = "mapHeight"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "mapPulseTransition")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mapPulse"
    )

    val distance = String.format(
        Locale.CHINA,
        "%.1f",
        ((1f - progress) * 4.6f).coerceAtLeast(0.2f)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(mapHeight),
        shape = RoundedCornerShape(24.dp),
        color = MapBackground,
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(24.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFF2F6F1),
                            Color(0xFFE8F0F2)
                        ),
                        start = Offset.Zero,
                        end = Offset(width, height)
                    )
                )

                val blocks = listOf(
                    MapBlock(0.03f, 0.05f, 0.27f, 0.29f, Color(0xFFE2EAE4)),
                    MapBlock(0.40f, 0.04f, 0.64f, 0.25f, Color(0xFFE1E8EE)),
                    MapBlock(0.68f, 0.06f, 0.95f, 0.16f, Color(0xFFE4E9E3)),
                    MapBlock(0.04f, 0.33f, 0.26f, 0.45f, Color(0xFFE4E9E3)),
                    MapBlock(0.42f, 0.32f, 0.62f, 0.44f, Color(0xFFE1E8EE)),
                    MapBlock(0.69f, 0.29f, 0.95f, 0.45f, Color(0xFFD8E9DA)),
                    MapBlock(0.04f, 0.61f, 0.25f, 0.90f, Color(0xFFE2E8EE)),
                    MapBlock(0.42f, 0.65f, 0.66f, 0.92f, Color(0xFFE2EAE4)),
                    MapBlock(0.73f, 0.62f, 0.96f, 0.91f, Color(0xFFE2E8EE))
                )

                blocks.forEach { block ->
                    drawRoundRect(
                        color = block.color,
                        topLeft = Offset(width * block.left, height * block.top),
                        size = Size(
                            width * (block.right - block.left),
                            height * (block.bottom - block.top)
                        ),
                        cornerRadius = CornerRadius(10.dp.toPx())
                    )
                }

                val roads = listOf(
                    Offset(0f, height * 0.53f) to Offset(width, height * 0.53f),
                    Offset(width * 0.34f, 0f) to Offset(width * 0.34f, height),
                    Offset(width * 0.82f, 0f) to Offset(width * 0.82f, height)
                )

                roads.forEach { road ->
                    drawLine(
                        color = Color(0xFFDDE5E2),
                        start = road.first,
                        end = road.second,
                        strokeWidth = 27.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0xFFFBFCFB),
                        start = road.first,
                        end = road.second,
                        strokeWidth = 23.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                val roadDash = PathEffect.dashPathEffect(
                    intervals = floatArrayOf(7.dp.toPx(), 9.dp.toPx())
                )

                roads.forEach { road ->
                    drawLine(
                        color = Color(0xFFD7DEDC),
                        start = road.first,
                        end = road.second,
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = roadDash
                    )
                }

                drawCircle(
                    color = Color(0xFFC5DDC7),
                    radius = 5.dp.toPx(),
                    center = Offset(width * 0.76f, height * 0.36f)
                )
                drawCircle(
                    color = Color(0xFFB8D5BD),
                    radius = 7.dp.toPx(),
                    center = Offset(width * 0.85f, height * 0.39f)
                )
                drawCircle(
                    color = Color(0xFFC5DDC7),
                    radius = 4.dp.toPx(),
                    center = Offset(width * 0.90f, height * 0.33f)
                )

                val start = Offset(width * 0.14f, height * 0.78f)
                val control = Offset(width * 0.43f, height * 0.10f)
                val end = Offset(width * 0.86f, height * 0.22f)

                val routePath = Path().apply {
                    moveTo(start.x, start.y)
                    quadraticBezierTo(control.x, control.y, end.x, end.y)
                }

                drawPath(
                    path = routePath,
                    color = Color.White.copy(alpha = 0.96f),
                    style = Stroke(
                        width = 9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                drawPath(
                    path = routePath,
                    color = Color(0xFFFFC5AD),
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(7.dp.toPx(), 8.dp.toPx())
                        )
                    )
                )

                val safeProgress = progress.coerceIn(0f, 1f)
                val traveledPath = Path().apply {
                    moveTo(start.x, start.y)
                }
                val segments = 48
                for (index in 1..segments) {
                    val point = quadraticPoint(
                        start = start,
                        control = control,
                        end = end,
                        fraction = safeProgress * index / segments
                    )
                    traveledPath.lineTo(point.x, point.y)
                }

                drawPath(
                    path = traveledPath,
                    color = BrandOrange,
                    style = Stroke(
                        width = 5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                drawCircle(
                    color = Color.Black.copy(alpha = 0.07f),
                    radius = 17.dp.toPx(),
                    center = start + Offset(0f, 2.dp.toPx())
                )
                drawCircle(
                    color = Color.White,
                    radius = 15.dp.toPx(),
                    center = start
                )
                drawCircle(
                    color = InkPrimary,
                    radius = 12.dp.toPx(),
                    center = start
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(
                        start.x - 5.dp.toPx(),
                        start.y - 2.dp.toPx()
                    ),
                    size = Size(10.dp.toPx(), 8.dp.toPx()),
                    cornerRadius = CornerRadius(1.5.dp.toPx())
                )
                drawLine(
                    color = BrandOrange,
                    start = Offset(start.x - 6.dp.toPx(), start.y - 4.dp.toPx()),
                    end = Offset(start.x + 6.dp.toPx(), start.y - 4.dp.toPx()),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                drawCircle(
                    color = Color.Black.copy(alpha = 0.07f),
                    radius = 17.dp.toPx(),
                    center = end + Offset(0f, 2.dp.toPx())
                )
                drawCircle(
                    color = Color.White,
                    radius = 15.dp.toPx(),
                    center = end
                )
                drawCircle(
                    color = SuccessGreen,
                    radius = 12.dp.toPx(),
                    center = end
                )

                val housePath = Path().apply {
                    moveTo(end.x - 5.dp.toPx(), end.y)
                    lineTo(end.x, end.y - 5.dp.toPx())
                    lineTo(end.x + 5.dp.toPx(), end.y)
                    lineTo(end.x + 5.dp.toPx(), end.y + 5.dp.toPx())
                    lineTo(end.x - 5.dp.toPx(), end.y + 5.dp.toPx())
                    close()
                }
                drawPath(path = housePath, color = Color.White)

                val riderPosition = quadraticPoint(
                    start = start,
                    control = control,
                    end = end,
                    fraction = safeProgress
                )

                drawCircle(
                    color = BrandOrange.copy(alpha = (1f - pulse) * 0.24f),
                    radius = 17.dp.toPx() + pulse * 23.dp.toPx(),
                    center = riderPosition
                )
                drawCircle(
                    color = BrandOrange.copy(alpha = 0.13f),
                    radius = 22.dp.toPx(),
                    center = riderPosition
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.10f),
                    radius = 17.dp.toPx(),
                    center = riderPosition + Offset(0f, 3.dp.toPx())
                )
                drawCircle(
                    color = Color.White,
                    radius = 16.dp.toPx(),
                    center = riderPosition
                )
                drawCircle(
                    color = BrandOrange,
                    radius = 12.5.dp.toPx(),
                    center = riderPosition
                )
                drawCircle(
                    color = Color.White,
                    radius = 4.dp.toPx(),
                    center = riderPosition
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.93f))
                    .padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(SuccessGreen, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "实时配送 · 刚刚更新",
                    color = InkSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = if (expanded) "收起地图" else "展开地图",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.93f))
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 11.dp, vertical = 8.dp),
                color = InkPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, bottom = 14.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White.copy(alpha = 0.94f))
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "骑手距你 $distance km",
                    color = InkPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "商家已出餐 · 推荐路线路况畅通",
                    color = InkSecondary,
                    fontSize = 10.sp
                )
            }

            Text(
                text = "刷新位置",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(InkPrimary.copy(alpha = 0.88f))
                    .clickable(onClick = onRefresh)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun quadraticPoint(
    start: Offset,
    control: Offset,
    end: Offset,
    fraction: Float
): Offset {
    val remaining = 1f - fraction
    val x = remaining * remaining * start.x +
        2f * remaining * fraction * control.x +
        fraction * fraction * end.x
    val y = remaining * remaining * start.y +
        2f * remaining * fraction * control.y +
        fraction * fraction * end.y
    return Offset(x, y)
}

@Composable
private fun OrderStatusCard(
    remainingSeconds: Int,
    modifier: Modifier = Modifier
) {
    val currentStep = 2
    val reveal = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        reveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing
            )
        )
    }

    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(BrandOrange, BrandOrangeDark)
                        ),
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "送",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (remainingSeconds == 0) "骑手即将送达" else "骑手配送中",
                    color = InkPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "餐品已放入保温箱，正加速向你赶来",
                    color = InkSecondary,
                    fontSize = 12.sp
                )
            }

            Text(
                text = "已取餐",
                modifier = Modifier
                    .background(SuccessSoft, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                color = SuccessGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFFF0E8),
                            Color(0xFFFFF8F3)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "预计送达时间",
                    color = InkSecondary,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "18:42",
                    color = InkPrimary,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "配送倒计时",
                    color = BrandOrangeDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatCountdown(remainingSeconds),
                    color = BrandOrangeDark,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            OrderSteps.forEachIndexed { index, title ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    StepNode(
                        index = index,
                        currentStep = currentStep
                    )
                    Spacer(modifier = Modifier.height(9.dp))
                    Text(
                        text = title,
                        color = when {
                            index == currentStep -> BrandOrangeDark
                            index < currentStep -> InkPrimary
                            else -> InkTertiary
                        },
                        fontSize = 11.sp,
                        fontWeight = if (index == currentStep) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Medium
                        },
                        maxLines = 1
                    )
                }

                if (index < OrderSteps.lastIndex) {
                    val fillFraction = when {
                        index < currentStep - 1 -> 1f
                        index == currentStep - 1 -> reveal.value
                        else -> 0f
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.72f)
                            .padding(top = 11.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(TrackColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fillFraction.coerceIn(0f, 1f))
                                .height(3.dp)
                                .background(BrandOrange)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(SuccessGreen, CircleShape)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "骑手已取餐，配送轨迹与订单进度实时同步",
                color = InkTertiary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun StepNode(
    index: Int,
    currentStep: Int
) {
    val completed = index < currentStep
    val current = index == currentStep

    val nodeColor by animateColorAsState(
        targetValue = if (completed || current) BrandOrange else TrackColor,
        animationSpec = tween(durationMillis = 450),
        label = "stepNodeColor"
    )

    Box(
        modifier = Modifier
            .size(26.dp)
            .then(
                if (current) {
                    Modifier.border(
                        width = 4.dp,
                        color = BrandOrangeSoft,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .background(nodeColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (completed) "✓" else "${index + 1}",
            color = if (completed || current) Color.White else InkTertiary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RiderCard(
    tippedAmount: Int?,
    tipPanelExpanded: Boolean,
    onContact: () -> Unit,
    onTipPanelToggle: () -> Unit,
    onTipSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tipBackground by animateColorAsState(
        targetValue = if (tippedAmount == null) BrandOrangeSoft else SuccessSoft,
        animationSpec = tween(durationMillis = 350),
        label = "tipBackground"
    )

    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "配送骑手",
                modifier = Modifier.weight(1f),
                color = InkPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "平台专送",
                modifier = Modifier
                    .background(SoftPanel, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = InkTertiary,
                fontSize = 10.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF9CB3ED),
                                RiderBlue
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "刘",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(15.dp)
                        .border(2.dp, Color.White, CircleShape)
                        .background(SuccessGreen, CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "刘师傅",
                        color = InkPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "★ 4.9",
                        modifier = Modifier
                            .background(BrandOrangeSoft, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        color = BrandOrangeDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "已送 2,316 单 · 准时率 99%",
                    color = InkSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "骑行中 · 平均时速 24 km/h",
                    color = SuccessGreen,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(17.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            RiderActionButton(
                text = "☎  联系骑手",
                backgroundColor = SoftPanel,
                contentColor = InkPrimary,
                borderColor = Color(0xFFE8EBF0),
                onClick = onContact,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(11.dp))

            val tipLabel = if (tippedAmount == null) {
                "♡  打赏骑手"
            } else {
                "✓  已打赏 ¥$tippedAmount"
            }

            RiderActionButton(
                text = tipLabel,
                backgroundColor = tipBackground,
                contentColor = if (tippedAmount == null) {
                    BrandOrangeDark
                } else {
                    SuccessGreen
                },
                borderColor = null,
                onClick = onTipPanelToggle,
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedVisibility(
            visible = tipPanelExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column {
                Spacer(modifier = Modifier.height(15.dp))
                Text(
                    text = "感谢骑手风雨无阻，选一份心意",
                    color = InkSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf(2, 5, 8).forEachIndexed { index, amount ->
                        if (index > 0) {
                            Spacer(modifier = Modifier.width(9.dp))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(39.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(
                                    width = 1.dp,
                                    color = BrandOrange.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onTipSelected(amount) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "¥$amount",
                                color = BrandOrangeDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (tippedAmount != null) {
            Spacer(modifier = Modifier.height(11.dp))
            Text(
                text = "感谢你的鼓励，骑手已收到你的心意",
                modifier = Modifier.fillMaxWidth(),
                color = SuccessGreen,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RiderActionButton(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    borderColor: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .then(
                if (borderColor == null) {
                    Modifier
                } else {
                    Modifier.border(
                        width = 1.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OrderBillCard(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "feeChevron"
    )

    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF35465E),
                                InkPrimary
                            )
                        ),
                        shape = RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "山",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ShopName,
                    color = InkPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "放心点 · 准时达 · 食安封签",
                    color = InkTertiary,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "共 5 件",
                color = InkSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(19.dp))

        MockDishes.forEachIndexed { index, dish ->
            if (index > 0) {
                Spacer(modifier = Modifier.height(15.dp))
            }
            DishRow(dish = dish)
        }

        Spacer(modifier = Modifier.height(18.dp))
        DividerLine()
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "配送费",
                modifier = Modifier.weight(1f),
                color = InkSecondary,
                fontSize = 13.sp
            )
            Text(
                text = money(DeliveryFee),
                color = InkPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "实付金额",
                    color = InkPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "已优惠 ¥12.00",
                    color = BrandOrangeDark,
                    fontSize = 10.sp
                )
            }
            Text(
                text = money(TotalPaid),
                color = BrandOrangeDark,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(SoftPanel)
                .clickable(onClick = onToggleExpanded)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (expanded) "收起费用明细" else "查看费用明细",
                color = InkSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "⌄",
                modifier = Modifier.rotate(chevronRotation),
                color = InkSecondary,
                fontSize = 15.sp
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFFFAFBFC),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 13.dp)
            ) {
                FeeDetailRow(
                    label = "餐品小计",
                    value = money(FoodSubtotal)
                )
                FeeDetailRow(
                    label = "包装费",
                    value = money(PackingFee)
                )
                FeeDetailRow(
                    label = "配送费",
                    value = money(DeliveryFee)
                )
                FeeDetailRow(
                    label = "平台满减",
                    value = "-¥8.00",
                    valueColor = SuccessGreen
                )
                FeeDetailRow(
                    label = "商家代金券",
                    value = "-¥4.00",
                    valueColor = SuccessGreen,
                    showBottomSpace = false
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "优惠已在支付时自动抵扣，实付以支付结果为准",
                    color = InkTertiary,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun DishRow(dish: Dish) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            dish.accentColor.copy(alpha = 0.20f),
                            dish.accentColor.copy(alpha = 0.07f)
                        )
                    ),
                    shape = RoundedCornerShape(15.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = dish.thumbnailText,
                color = dish.accentColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dish.name,
                color = InkPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = dish.specification,
                color = InkTertiary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = money(dish.unitPrice),
                color = InkPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "x${dish.quantity}",
                color = InkTertiary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun FeeDetailRow(
    label: String,
    value: String,
    valueColor: Color = InkSecondary,
    showBottomSpace: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = InkSecondary,
            fontSize = 12.sp
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
    if (showBottomSpace) {
        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardBackground,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            content = content
        )
    }
}

@Composable
private fun DividerLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DividerColor)
    )
}

@Composable
private fun ActionToast(
    message: String,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { fullHeight -> fullHeight / 2 },
        exit = fadeOut() + slideOutVertically { fullHeight -> fullHeight / 2 }
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = InkPrimary.copy(alpha = 0.95f),
            shadowElevation = 8.dp
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                color = Color.White,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun formatCountdown(totalSeconds: Int): String {
    val minutes = totalSeconds.coerceAtLeast(0) / 60
    val seconds = totalSeconds.coerceAtLeast(0) % 60
    return String.format(Locale.CHINA, "%02d:%02d", minutes, seconds)
}

private fun money(value: Double): String {
    return String.format(Locale.CHINA, "¥%.2f", value)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OrderTrackingScreenPreview() {
    OrderTrackingScreen()
}
```