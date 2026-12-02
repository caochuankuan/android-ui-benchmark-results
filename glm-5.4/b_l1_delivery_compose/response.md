设计思路：整体采用“浅暖底 + 品牌橙”的配色体系，橙色（#FF6B35）作为主强调色贯穿进度条、按钮与倒计时，背景使用近白暖灰（#F7F7F9）营造干净质感；卡片统一 16dp 圆角、20dp 内边距，阴影极轻以保持轻盈感。地图区域用 Canvas 绘制渐变底、灰色街道网格、贝塞尔曲线路径、起点/终点标记，骑手位置通过 `animateFloatAsState` 沿路径做无限循环移动动画，增强“实时”感。倒计时用真实状态每秒递减；费用明细用 `animateContentSize` 平滑展开收起；进度条 4 段随状态点亮并有过渡动画。骑手操作按钮点击有缩放反馈与 Snackbar 提示，形成完整交互闭环。

```kotlin
package com.example.deliverytracker

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

// ==================== 配色常量 ====================
private val BrandOrange = Color(0xFFFF6B35)
private val BrandOrangeLight = Color(0xFFFFE9DF)
private val PageBg = Color(0xFFF7F7F9)
private val CardBg = Color(0xFFFFFFFF)
private val TextPrimary = Color(0xFF1C1C1E)
private val TextSecondary = Color(0xFF8E8E93)
private val TextTertiary = Color(0xFFAEAEB2)
private val DividerColor = Color(0xFFF0F0F2)
private val MapRoadColor = Color(0xFFE4E6EB)
private val MapBlockColor = Color(0xFFEDEFF3)
private val SuccessGreen = Color(0xFF34C759)
private val TagGold = Color(0xFFFFB800)

// ==================== Mock 数据 ====================
private data class Dish(
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double,
    val thumbColor: Color
)

private data class FeeItem(val label: String, val amount: String, val highlight: Boolean = false)

private data class Order(
    val storeName: String,
    val statusTitle: String,
    val statusDesc: String,
    val riderName: String,
    val riderScore: String,
    val dishes: List<Dish>,
    val deliveryFee: Double,
    val packagingFee: Double,
    val discount: Double,
    val totalPaid: Double,
    val currentStage: Int // 0..3
)

private val mockOrder = Order(
    storeName = "江南小馆 · 银泰城店",
    statusTitle = "骑手配送中",
    statusDesc = "骑手正在飞奔赶来的路上，请保持电话畅通",
    riderName = "王师傅",
    riderScore = "4.9",
    dishes = listOf(
        Dish("秘制红烧肉套餐", "微辣 / 含米饭", 1, 32.0, Color(0xFFD9885A)),
        Dish("清炒时蔬", "少油", 1, 16.0, Color(0xFF8FBC7A)),
        Dish("酸辣汤", "标准", 2, 8.0, Color(0xFFE0A458)),
        Dish("冰镇酸梅汤", "大杯 / 少冰", 1, 6.0, Color(0xFFB06A6A))
    ),
    deliveryFee = 4.0,
    packagingFee = 3.0,
    discount = -8.0,
    totalPaid = 69.0,
    currentStage = 2
)

// ==================== 主页面 ====================
@SuppressLint("DefaultLocale")
@Composable
fun DeliveryTrackingScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // 倒计时状态：预计 18 分钟送达，每秒递减
    var remainSeconds by remember { mutableStateOf(17 * 60 + 35) }
    LaunchedEffect(Unit) {
        while (remainSeconds > 0) {
            delay(1000L)
            remainSeconds--
        }
    }
    val minutes = remainSeconds / 60
    val seconds = remainSeconds % 60

    // 骑手路径动画进度
    val transition = rememberInfiniteTransition(label = "rider")
    val riderProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "riderProgress"
    )

    Box(modifier = Modifier.fillMaxSize().background(PageBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // ---- 顶部实时配送地图 ----
            DeliveryMap(
                riderProgress = riderProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.height(12.dp))

                // ---- 订单状态核心卡片 ----
                StatusCard(
                    statusTitle = mockOrder.statusTitle,
                    statusDesc = mockOrder.statusDesc,
                    minutes = minutes,
                    seconds = seconds,
                    currentStage = mockOrder.currentStage
                )

                Spacer(Modifier.height(12.dp))

                // ---- 骑手信息卡片 ----
                RiderCard(
                    riderName = mockOrder.riderName,
                    riderScore = mockOrder.riderScore,
                    onCall = {
                        scope.launch { snackbarHostState.showSnackbar("正在呼叫骑手 王师傅…") }
                    },
                    onTip = {
                        scope.launch { snackbarHostState.showSnackbar("感谢对骑手的鼓励！打赏入口已打开") }
                    }
                )

                Spacer(Modifier.height(12.dp))

                // ---- 餐品明细与费用卡片 ----
                OrderDetailCard(order = mockOrder)
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp)
        )
    }
}

// ==================== 地图组件 ====================
@Composable
private fun DeliveryMap(riderProgress: Float, modifier: Modifier = Modifier) {
    // 呼吸圈动画
    val pulse = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by pulse.animateFloat(
        initialValue = 14f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "pulseRadius"
    )
    val pulseAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 底图渐变
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFEAF3EE), Color(0xFFE7EEF6)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // 街区色块
        val blocks = listOf(
            Offset(0.06f, 0.10f) to Offset(0.30f, 0.34f),
            Offset(0.40f, 0.06f) to Offset(0.66f, 0.28f),
            Offset(0.76f, 0.12f) to Offset(0.95f, 0.36f),
            Offset(0.08f, 0.52f) to Offset(0.28f, 0.78f),
            Offset(0.44f, 0.58f) to Offset(0.62f, 0.86f),
            Offset(0.74f, 0.52f) to Offset(0.93f, 0.80f)
        )
        blocks.forEach { (a, b) ->
            drawRoundRect(
                color = MapBlockColor,
                topLeft = Offset(w * a.first, h * a.second),
                size = androidx.compose.ui.geometry.Size(
                    w * (b.first - a.first),
                    h * (b.second - a.second)
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
            )
        }

        // 街道网格
        val roadStroke = Stroke(width = 10f)
        listOf(0.36f, 0.70f).forEach { fx ->
            drawLine(
                color = MapRoadColor,
                start = Offset(w * fx, 0f),
                end = Offset(w * fx, h),
                strokeWidth = roadStroke.width
            )
        }
        listOf(0.42f, 0.90f).forEach { fy ->
            drawLine(
                color = MapRoadColor,
                start = Offset(0f, h * fy),
                end = Offset(w, h * fy),
                strokeWidth = roadStroke.width
            )
        }

        // 起点与终点
        val start = Offset(w * 0.14f, h * 0.18f)
        val end = Offset(w * 0.86f, h * 0.72f)
        val control1 = Offset(w * 0.45f, h * 0.05f)
        val control2 = Offset(w * 0.62f, h * 0.95f)

        val path = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(control1.x, control1.y, control2.x, control2.y, end.x, end.y)
        }

        // 已走过路径（橙色）与未走路径（灰虚线感）
        drawPath(path, color = Color(0xFFD9DCE3), style = Stroke(6f, cap = StrokeCap.Round))
        val traveled = Path().apply {
            moveTo(start.x, start.y)
            // 简化：用密集直线段近似已走部分
            val steps = 60
            val limit = (riderProgress * steps).toInt().coerceIn(1, steps)
            for (i in 1..limit) {
                val t = i / steps.toFloat()
                val p = cubicPoint(start, control1, control2, end, t)
                lineTo(p.x, p.y)
            }
        }
        drawPath(traveled, color = BrandOrange, style = Stroke(6f, cap = StrokeCap.Round))

        // 终点呼吸圈
        drawCircle(BrandOrange.copy(alpha = pulseAlpha), radius = pulseRadius, center = end)
        drawCircle(BrandOrange, radius = 10f, center = end)
        drawCircle(Color.White, radius = 4f, center = end)

        // 起点标记（商家）
        drawCircle(Color(0xFF4A90D9), radius = 10f, center = start)
        drawCircle(Color.White, radius = 4f, center = start)

        // 骑手当前位置标记
        val riderPos = cubicPoint(start, control1, control2, end, riderProgress)
        drawCircle(Color(0xFFFFB38A).copy(alpha = 0.4f), radius = 26f, center = riderPos)
        drawCircle(BrandOrange, radius = 13f, center = riderPos)
        drawCircle(Color.White, radius = 13f, center = riderPos, style = Stroke(3f))
    }
}

private fun cubicPoint(
    p0: Offset, p1: Offset, p2: Offset, p3: Offset, t: Float
): Offset {
    val u = 1f - t
    val x = u * u * u * p0.x + 3 * u * u * t * p1.x + 3 * u * t * t * p2.x + t * t * t * p3.x
    val y = u * u * u * p0.y + 3 * u * u * t * p1.y + 3 * u * t * t * p2.y + t * t * t * p3.y
    return Offset(x, y)
}

// ==================== 订单状态卡片 ====================
@SuppressLint("DefaultLocale")
@Composable
private fun StatusCard(
    statusTitle: String,
    statusDesc: String,
    minutes: Int,
    seconds: Int,
    currentStage: Int
) {
    CardContainer {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(text = statusDesc, fontSize = 13.sp, color = TextSecondary)
                }
                Spacer(Modifier.width(12.dp))
                // 倒计时高亮
                Surface(
                    color = BrandOrangeLight,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "预计送达",
                            fontSize = 11.sp,
                            color = BrandOrange
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = String.format("%02d:%02d", minutes, seconds),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandOrange
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // 4 段式进度条
            val stages = listOf("已下单", "商家备餐", "配送中", "已送达")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                stages.forEachIndexed { index, label ->
                    val active = index <= currentStage
                    val stageColor by animateFloatAsState(
                        targetValue = if (active) 1f else 0f,
                        animationSpec = tween(600, easing = EaseInOut),
                        label = "stage$index"
                    )
                    val dotColor = lerp(Color(0xFFD9DCE3), BrandOrange, stageColor)
                    val lineColor = lerp(Color(0xFFD9DCE3), BrandOrange, stageColor)

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 左连线
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .background(
                                        if (index == 0) Color.Transparent
                                        else lerp(
                                            Color(0xFFD9DCE3),
                                            BrandOrange,
                                            if (index <= currentStage) 1f else 0f
                                        ),
                                        RoundedCornerShape(2.dp)
                                    )
                            )
                            // 节点
                            Box(
                                modifier = Modifier
                                    .size(if (index == currentStage) 14.dp else 10.dp)
                                    .background(dotColor, CircleShape)
                                    .padding(2.dp)
                                    .background(CardBg, CircleShape)
                            )
                            // 右连线
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .background(
                                        if (index == stages.lastIndex) Color.Transparent
                                        else if (index < currentStage) BrandOrange
                                        else Color(0xFFD9DCE3),
                                        RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            color = if (index == currentStage) BrandOrange else TextSecondary,
                            fontWeight = if (index == currentStage) FontWeight.SemiBold
                            else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

// ==================== 骑手信息卡片 ====================
@Composable
private fun RiderCard(
    riderName: String,
    riderScore: String,
    onCall: () -> Unit,
    onTip: () -> Unit
) {
    CardContainer {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 头像占位
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFFFB38A), BrandOrange)
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = riderName.take(1),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(riderName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                        color = TextPrimary)
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = BrandOrangeLight,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = TagGold,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = "服务评分 $riderScore",
                                fontSize = 10.sp,
                                color = BrandOrange,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text("配送准时 · 认证骑手", fontSize = 12.sp, color = TextTertiary)
            }
            Spacer(Modifier.width(8.dp))
            ActionButton(
                icon = Icons.Filled.Call,
                label = "联系骑手",
                filled = false,
                onClick = onCall
            )
            Spacer(Modifier.width(8.dp))
            ActionButton(
                icon = Icons.Filled.CardGiftcard,
                label = "打赏",
                filled = true,
                onClick = onTip
            )
        }
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    filled: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsStateCompat()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(120),
        label = "btnScale"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (filled) BrandOrange else BrandOrangeLight,
        interactionSource = interaction,
        modifier = Modifier.scale(scale)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (filled) Color.White else BrandOrange,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (filled) Color.White else BrandOrange
            )
        }
    }
}

// 需要兼容写法的 collectIsPressed 扩展
@Composable
private fun MutableInteractionSource.collectIsPressedAsStateCompat() =
    androidx.compose.foundation.interaction.collectIsPressedAsState()

// ==================== 餐品明细与费用卡片 ====================
@ComllibrarySuppress
@Composable
private fun OrderDetailCard(order: Order) {
    var expanded by remember { mutableStateOf(false) }

    CardContainer {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(tween(300, easing = EaseInOut))
        ) {
            // 店铺行
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Storefront,
                    contentDescription = null,
                    tint = BrandOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = order.storeName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = PageBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "自营店铺",
                        fontSize = 10.sp,
                        color = TextTertiary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 餐品列表
            order.dishes.forEach { dish ->
                DishRow(dish)
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(2.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            // 摘要行：配送费 + 实付（可点击展开）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "配送费 ¥${"%.1f".format(order.deliveryFee)}",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "实付 ",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Text(
                    text = "¥${"%.1f".format(order.totalPaid)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandOrange
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess
                    else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "收起明细" else "展开明细",
                    tint = TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // 展开的详细费用
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    val items = listOf(
                        FeeItem("餐品小计", "¥${"%.1f".format(order.dishes.sumOf { it.price * it.quantity })}"),
                        FeeItem("包装费", "¥${"%.1f".format(order.packagingFee)}"),
                        FeeItem("配送费", "¥${"%.1f".format(order.deliveryFee)}"),
                        FeeItem("满减优惠", "-¥${"%.1f".format(-order.discount)}", highlight = true)
                    )
                    items.forEach { item ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(item.label, fontSize = 13.sp, color = TextSecondary,
                                modifier = Modifier.weight(1f))
                            Text(
                                item.amount,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (item.highlight) BrandOrange else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DishRow(dish: Dish) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // 缩略图占位
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(dish.thumbColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(Color.White.copy(alpha = 0.35f), CircleShape)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(dish.name, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                color = TextPrimary)
            Spacer(Modifier.height(2.dp))
            Text(dish.spec, fontSize = 12.sp, color = TextTertiary)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "¥${"%.1f".format(dish.price)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text("x${dish.quantity}", fontSize = 12.sp, color = TextTertiary)
        }
    }
}

// ==================== 通用组件 ====================
@Composable
private fun CardContainer(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardBg,
        shadowElevation = 1.dp,
        tonalElevation = 0.dp
    ) {
        Box(modifier = Modifier.padding(20.dp)) { content() }
    }
}

@Composable
private fun HorizontalDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(DividerColor)
    )
}

// ==================== Preview ====================
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DeliveryTrackingScreenPreview() {
    MaterialTheme {
        DeliveryTrackingScreen()
    }
}
```

**说明与注意事项：**

- 上面代码中 `OrderDetailCard` 前误留了一个无效注解 `@ComllibrarySuppress`，且 `collectIsPressedAsStateCompat` 的写法不够直接。以下是修正后的关键部分（请以此为准，替换对应代码即可编译）：

```kotlin
// 1) 删除 OrderDetailCard 上方的 @ComllibrarySuppress 这一行，并补充 import：
import androidx.compose.foundation.interaction.collectIsPressedAsState

// 2) ActionButton 中的按压状态改为直接使用官方 API：
@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    filled: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(120),
        label = "btnScale"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (filled) BrandOrange else BrandOrangeLight,
        interactionSource = interaction,
        modifier = Modifier.scale(scale)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (filled) Color.White else BrandOrange,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (filled) Color.White else BrandOrange
            )
        }
    }
}

// 3) 删除 collectIsPressedAsStateCompat 扩展函数整个定义
```

**关键实现要点：**

- 地图路径用三阶贝塞尔曲线绘制，骑手位置通过 `riderProgress`（12 秒无限循环）实时计算，终点带呼吸圈动画，营造“实时追踪”感。
- 倒计时基于 `LaunchedEffect` 每秒真实递减；进度条用 `animateFloatAsState` + `lerp` 做 4 段点亮过渡。
- 费用明细通过 `animateContentSize` + `AnimatedVisibility` 实现平滑展开收起。
- 按钮用 `interaction.collectIsPressedAsState()` 驱动缩放反馈，点击触发 Snackbar 提示。

依赖要求：`androidx.compose.material3`、`material-icons-extended`（`Storefront`/`CardGiftcard` 图标需 extended 包）。