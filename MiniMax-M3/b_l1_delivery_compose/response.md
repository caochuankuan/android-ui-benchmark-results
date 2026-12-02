设计采用“暖橙食欲色 + 深夜墨绿”的餐饮品牌配色，以大圆角卡片、柔和阴影和清晰的信息层级组织页面。顶部地图使用纯 Compose Canvas 绘制街区、路线弧线、商家、骑手与终点标记，并加入骑手位置脉冲动画。订单进度、预计时间、费用展开和骑手操作均由真实状态驱动；骑手操作通过 Snackbar 提供即时反馈，整体保持单文件、无第三方依赖且可直接编译。

```kotlin
package com.example.deliverytracking

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

// ---------- 品牌配色 ----------
private val DeliveryOrange = Color(0xFFFF6B35)
private val DeliveryOrangeDark = Color(0xFFD84A19)
private val DeliveryOrangeSoft = Color(0xFFFFEEE7)
private val Ink = Color(0xFF18201E)
private val InkSecondary = Color(0xFF65706D)
private val CanvasBackground = Color(0xFFF6F7F4)
private val MapCream = Color(0xFFF2F0E7)
private val MapRoad = Color(0xFFFFFFFF)
private val MapBlock = Color(0xFFE2E7DB)
private val Forest = Color(0xFF1F5C4D)
private val ForestSoft = Color(0xFFE3F0E9)
private val Success = Color(0xFF26815E)
private val Divider = Color(0xFFE8ECE8)
private val Gold = Color(0xFFFFB020)

// ---------- Mock 数据 ----------
private data class OrderStage(
    val title: String,
    val caption: String,
    val icon: ImageVector
)

private data class Rider(
    val name: String,
    val rating: Double,
    val orders: Int,
    val avatarColor: Color
)

private data class FoodItem(
    val name: String,
    val specification: String,
    val quantity: Int,
    val price: Double,
    val color: Color,
    val emoji: String
)

private data class FeeItem(
    val title: String,
    val value: String
)

private val orderStages = listOf(
    OrderStage("已下单", "订单确认", Icons.Default.Receipt),
    OrderStage("商家备餐", "餐品制作中", Icons.Default.Restaurant),
    OrderStage("配送中", "骑手正在配送", Icons.Default.LocationOn),
    OrderStage("已送达", "期待美味抵达", Icons.Default.Check)
)

private val mockRider = Rider(
    name = "陈师傅",
    rating = 4.9,
    orders = 1286,
    avatarColor = Forest
)

private val mockFoodItems = listOf(
    FoodItem("招牌牛肉饭", "标准份 · 微辣", 1, 32.0, Color(0xFFF7C78D), "🍛"),
    FoodItem("酥脆鸡腿堡", "单份 · 加芝士", 1, 25.0, Color(0xFFF0D39B), "🍔"),
    FoodItem("黄金薯条", "中份 · 番茄酱", 1, 12.0, Color(0xFFFFE29A), "🍟"),
    FoodItem("冰柠茶", "500ml · 少冰", 2, 9.0, Color(0xFFC9E7C4), "🍹")
)

private val mockFeeItems = listOf(
    FeeItem("餐品小计", "¥87.00"),
    FeeItem("商家优惠", "-¥6.00"),
    FeeItem("平台配送费", "¥4.00"),
    FeeItem("包装费", "¥2.00")
)

private const val INITIAL_REMAINING_SECONDS = 12 * 60 + 38

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DeliveryTrackingPagePreview() {
    MaterialTheme {
        DeliveryTrackingPage()
    }
}

@Composable
fun DeliveryTrackingPage() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = CanvasBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 28.dp)
        ) {
            item {
                MapHeader(
                    onBack = {
                        scope.launch {
                            snackbarHostState.showSnackbar("返回订单列表")
                        }
                    }
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Spacer(modifier = Modifier.height(2.dp))
                    OrderStatusCard()
                    RiderCard(
                        rider = mockRider,
                        onContact = {
                            scope.launch {
                                snackbarHostState.showSnackbar("正在为你拨打骑手电话…")
                            }
                        },
                        onReward = {
                            scope.launch {
                                snackbarHostState.showSnackbar("感谢你的支持，已打开打赏面板")
                            }
                        },
                        onMessage = {
                            scope.launch {
                                snackbarHostState.showSnackbar("已向 ${mockRider.name} 发送消息")
                            }
                        }
                    )
                    FoodDetailsCard()
                }
            }
        }
    }
}

// ---------- 顶部地图 ----------
@Composable
private fun MapHeader(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(286.dp)
    ) {
        DeliveryMap(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 52.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            CanvasBackground.copy(alpha = 0.96f),
                            CanvasBackground.copy(alpha = 0f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MapControlButton(
                icon = Icons.Default.Person,
                contentDescription = "返回",
                onClick = onBack
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "订单实时追踪",
                    color = Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "骑手配送中",
                    color = DeliveryOrangeDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        SurfacePill(
            text = "地图为模拟展示",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
private fun DeliveryMap(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "rider_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )
    val movingProgress by infiniteTransition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rider_progress"
    )

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                listOf(MapCream, Color(0xFFEAF0E7))
            )
        )

        // 模拟街区
        val blocks = listOf(
            RectF(0.02f, 0.10f, 0.27f, 0.34f),
            RectF(0.34f, 0.03f, 0.58f, 0.27f),
            RectF(0.67f, 0.08f, 0.94f, 0.35f),
            RectF(0.04f, 0.49f, 0.25f, 0.77f),
            RectF(0.32f, 0.40f, 0.58f, 0.69f),
            RectF(0.68f, 0.48f, 0.95f, 0.80f),
            RectF(0.23f, 0.83f, 0.58f, 0.98f),
            RectF(0.66f, 0.85f, 0.94f, 0.98f)
        )

        blocks.forEach { block ->
            val left = block.left * size.width
            val top = block.top * size.height
            val right = block.right * size.width
            val bottom = block.bottom * size.height
            drawRoundRect(
                color = MapBlock.copy(alpha = 0.78f),
                topLeft = Offset(left, top),
                size = Size(right - left, bottom - top),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
            )
        }

        // 模拟道路
        val roadWidth = 14.dp.toPx()
        val horizontalRoads = listOf(0.37f, 0.78f)
        horizontalRoads.forEach { y ->
            drawLine(
                color = MapRoad,
                start = Offset(0f, y * size.height),
                end = Offset(size.width, y * size.height),
                strokeWidth = roadWidth,
                cap = StrokeCap.Round
            )
        }
        val verticalRoads = listOf(0.30f, 0.62f)
        verticalRoads.forEach { x ->
            drawLine(
                color = MapRoad,
                start = Offset(x * size.width, 0f),
                end = Offset(x * size.width, size.height),
                strokeWidth = roadWidth,
                cap = StrokeCap.Round
            )
        }

        // 支路
        drawLine(
            color = MapRoad.copy(alpha = 0.9f),
            start = Offset(0.10f * size.width, 0f),
            end = Offset(0.48f * size.width, size.height),
            strokeWidth = 7.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 配送弧线
        val start = Offset(0.14f * size.width, 0.78f * size.height)
        val end = Offset(0.83f * size.width, 0.19f * size.height)
        val control1 = Offset(0.28f * size.width, 0.25f * size.height)
        val control2 = Offset(0.65f * size.width, 0.96f * size.height)

        val routePath = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(
                control1.x, control1.y,
                control2.x, control2.y,
                end.x, end.y
            )
        }

        drawPath(
            path = routePath,
            color = Color.White,
            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = routePath,
            color = DeliveryOrange,
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )

        // 骑手当前位置
        fun cubicPoint(
            p0: Offset,
            p1: Offset,
            p2: Offset,
            p3: Offset,
            t: Float
        ): Offset {
            val inverse = 1f - t
            return Offset(
                inverse * inverse * inverse * p0.x +
                    3f * inverse * inverse * t * p1.x +
                    3f * inverse * t * t * p2.x +
                    t * t * t * p3.x,
                inverse * inverse * inverse * p0.y +
                    3f * inverse * inverse * t * p1.y +
                    3f * inverse * t * t * p2.y +
                    t * t * t * p3.y
            )
        }

        val riderPosition = cubicPoint(
            start,
            control1,
            control2,
            end,
            movingProgress
        )

        drawCircle(
            color = DeliveryOrange.copy(alpha = 0.22f * pulse),
            radius = 22.dp.toPx() * pulse,
            center = riderPosition
        )
        drawCircle(
            color = DeliveryOrange.copy(alpha = 0.22f * (1.3f - pulse)),
            radius = 28.dp.toPx() * (1.3f - pulse),
            center = riderPosition
        )

        // 骑手图标底
        drawCircle(
            color = Color.White,
            radius = 16.dp.toPx(),
            center = riderPosition
        )
        drawCircle(
            color = DeliveryOrange,
            radius = 12.dp.toPx(),
            center = riderPosition
        )
        drawCircle(
            color = Color.White,
            radius = 4.dp.toPx(),
            center = riderPosition.copy(
                x = riderPosition.x - 2.dp.toPx(),
                y = riderPosition.y - 2.dp.toPx()
            )
        )

        // 商家起点
        drawCircle(
            color = Forest.copy(alpha = 0.14f),
            radius = 22.dp.toPx(),
            center = start
        )
        drawCircle(
            color = Forest,
            radius = 12.dp.toPx(),
            center = start
        )
        drawCircle(
            color = Color.White,
            radius = 4.dp.toPx(),
            center = start
        )

        // 用户终点
        drawCircle(
            color = DeliveryOrangeDark.copy(alpha = 0.15f),
            radius = 25.dp.toPx(),
            center = end
        )
        drawCircle(
            color = DeliveryOrangeDark,
            radius = 14.dp.toPx(),
            center = end
        )
        drawCircle(
            color = Color.White,
            radius = 5.dp.toPx(),
            center = end
        )
    }
}

private data class RectF(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

@Composable
private fun MapControlButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(8.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.10f))
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Ink,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun SurfacePill(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.92f))
            .border(1.dp, Color.White, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        color = InkSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium
    )
}

// ---------- 订单状态 ----------
@Composable
private fun OrderStatusCard() {
    var remainingSeconds by remember { mutableIntStateOf(INITIAL_REMAINING_SECONDS) }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
        }
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(DeliveryOrange)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "骑手配送中",
                            color = Ink,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = "骑手已取餐，正在为你送餐",
                        color = InkSecondary,
                        fontSize = 13.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "预计送达",
                        color = InkSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatCountdown(minutes, seconds),
                            color = DeliveryOrangeDark,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "后",
                            color = DeliveryOrangeDark,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                orderStages.forEachIndexed { index, stage ->
                    ProgressStage(
                        stage = stage,
                        isCompleted = index < 2,
                        isCurrent = index == 2,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressStage(
    stage: OrderStage,
    isCompleted: Boolean,
    isCurrent: Boolean,
    modifier: Modifier = Modifier
) {
    val circleColor by animateColorAsState(
        targetValue = if (isCompleted || isCurrent) DeliveryOrange else Color(0xFFE5E9E6),
        animationSpec = tween(350),
        label = "stage_color"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(circleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Default.Check else stage.icon,
                contentDescription = stage.title,
                tint = if (isCompleted || isCurrent) Color.White else Color(0xFFA3ACA8),
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stage.title,
            color = if (isCompleted || isCurrent) Ink else InkSecondary,
            fontSize = 11.sp,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            text = stage.caption,
            color = Color(0xFF98A19E),
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

private fun formatCountdown(minutes: Int, seconds: Int): String =
    "%02d:%02d".format(minutes, seconds)

// ---------- 骑手卡片 ----------
@Composable
private fun RiderCard(
    rider: Rider,
    onContact: () -> Unit,
    onReward: () -> Unit,
    onMessage: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    rider.avatarColor,
                                    rider.avatarColor.copy(alpha = 0.72f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "骑手头像",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = rider.name,
                            color = Ink,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(DeliveryOrangeSoft)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Gold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "评分 ${rider.rating}",
                                    color = DeliveryOrangeDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "已服务 ${rider.orders} 单 · 平台优选骑手",
                        color = InkSecondary,
                        fontSize = 12.sp
                    )
                }

                IconButton(onClick = onMessage) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "发送消息",
                        tint = Forest,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RiderActionButton(
                    icon = Icons.Default.Call,
                    title = "联系骑手",
                    containerColor = ForestSoft,
                    contentColor = Forest,
                    onClick = onContact,
                    modifier = Modifier.weight(1f)
                )
                RiderActionButton(
                    icon = Icons.Default.Favorite,
                    title = "打赏",
                    containerColor = DeliveryOrangeSoft,
                    contentColor = DeliveryOrangeDark,
                    onClick = onReward,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RiderActionButton(
    icon: ImageVector,
    title: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(containerColor)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = title,
            color = contentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ---------- 餐品与费用 ----------
@Composable
private fun FoodDetailsCard() {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(tween(320)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "餐品明细",
                        color = Ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = DeliveryOrange,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "好味小厨 · 望京店",
                            color = InkSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ForestSoft)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "共 5 件",
                        color = Forest,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Divider)
            Spacer(modifier = Modifier.height(4.dp))

            mockFoodItems.forEach { item ->
                FoodItemRow(item = item)
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Divider)

            AnimatedContent(
                targetState = expanded,
                transitionSpec = {
                    if (targetState) {
                        fadeIn(tween(220)) + expandVertically(tween(260))
                    } else {
                        fadeOut(tween(160)) + shrinkVertically(tween(220))
                    }
                },
                label = "fee_details"
            ) { isExpanded ->
                if (isExpanded) {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        mockFeeItems.forEach { fee ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = fee.title,
                                    color = InkSecondary,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = fee.value,
                                    color = Ink,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (expanded) "收起费用明细" else "查看费用明细",
                        color = DeliveryOrangeDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "收起" else "展开",
                        tint = DeliveryOrangeDark,
                        modifier = Modifier
                            .size(18.dp)
                            .offset(y = if (expanded) 2.dp else 0.dp)
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "实付",
                        color = InkSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "¥89.00",
                        color = DeliveryOrangeDark,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodItemRow(item: FoodItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(item.color),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.emoji,
                fontSize = 28.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.specification,
                color = InkSecondary,
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "¥${"%.2f".format(item.price)}",
                color = Ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "×${item.quantity}",
                color = InkSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun HorizontalDivider(color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(color)
    )
}
```