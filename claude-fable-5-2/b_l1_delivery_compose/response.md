**设计思路**

配色采用外卖场景的暖橙主色（#FF6B35）搭配绿色骑手状态（#4CAF50）与深浅灰文本层级，营造活力与可靠感。顶部地图区域使用 Canvas 绘制渐变底色、网格街道、贝塞尔曲线配送路径及动态骑手标记点。订单状态卡片采用 4 段横向进度条，当前节点高亮放大，配合倒计时数字强化紧迫感。骑手与餐品信息使用卡片分层，餐品列表支持展开/收起动画切换，所有按钮交互带涟漪与缩放反馈。整体 16dp 间距、12-16dp 圆角、适度阴影保证视觉呼吸感与现代质感。

---

```kotlin
package com.example.deliverytracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DeliveryTrackerScreen()
            }
        }
    }
}

object AppColors {
    val Primary = Color(0xFFFF6B35)
    val PrimaryLight = Color(0xFFFFAA88)
    val Secondary = Color(0xFF4CAF50)
    val Background = Color(0xFFF5F5F5)
    val Surface = Color.White
    val TextPrimary = Color(0xFF212121)
    val TextSecondary = Color(0xFF757575)
    val TextTertiary = Color(0xFF9E9E9E)
    val Divider = Color(0xFFE0E0E0)
    val MapBg = Color(0xFFFFF8F0)
    val MapRoad = Color(0xFFE8E8E8)
}

data class MenuItem(
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double
)

data class RiderInfo(
    val name: String,
    val rating: Double,
    val deliveryCount: Int
)

data class OrderData(
    val status: String,
    val estimatedMinutes: Int,
    val currentStep: Int,
    val storeName: String,
    val items: List<MenuItem>,
    val deliveryFee: Double,
    val totalAmount: Double,
    val rider: RiderInfo
)

val mockOrder = OrderData(
    status = "骑手配送中",
    estimatedMinutes = 18,
    currentStep = 2,
    storeName = "川味小厨·人民路店",
    items = listOf(
        MenuItem("宫保鸡丁", "小辣·大份", 1, 38.0),
        MenuItem("麻婆豆腐", "中辣·标准", 1, 28.0),
        MenuItem("酸辣土豆丝", "微辣·标准", 1, 18.0),
        MenuItem("米饭", "标准·2份", 2, 2.0)
    ),
    deliveryFee = 5.0,
    totalAmount = 91.0,
    rider = RiderInfo("张师傅", 4.9, 1823)
)

@Composable
fun DeliveryTrackerScreen() {
    var detailExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppColors.Background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                MapSection()
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                OrderStatusCard(mockOrder)
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                RiderInfoCard(mockOrder.rider)
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                MealDetailCard(
                    order = mockOrder,
                    expanded = detailExpanded,
                    onToggleExpand = { detailExpanded = !detailExpanded }
                )
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun MapSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(AppColors.MapBg)
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val width = size.width
            val height = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        AppColors.MapBg,
                        Color(0xFFFFF4E6)
                    )
                )
            )

            for (i in 0..8) {
                val x = width * i / 8
                drawLine(
                    color = AppColors.MapRoad,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 2f
                )
            }

            for (i in 0..6) {
                val y = height * i / 6
                drawLine(
                    color = AppColors.MapRoad,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 2f
                )
            }

            val startPoint = Offset(width * 0.25f, height * 0.7f)
            val endPoint = Offset(width * 0.75f, height * 0.3f)
            val controlPoint1 = Offset(width * 0.4f, height * 0.2f)
            val controlPoint2 = Offset(width * 0.6f, height * 0.5f)

            val path = Path().apply {
                moveTo(startPoint.x, startPoint.y)
                cubicTo(
                    controlPoint1.x, controlPoint1.y,
                    controlPoint2.x, controlPoint2.y,
                    endPoint.x, endPoint.y
                )
            }

            drawPath(
                path = path,
                color = AppColors.Primary.copy(alpha = 0.4f),
                style = Stroke(width = 6f)
            )

            drawCircle(
                color = AppColors.Primary,
                radius = 16f,
                center = startPoint
            )
            drawCircle(
                color = Color.White,
                radius = 10f,
                center = startPoint
            )

            drawCircle(
                color = AppColors.Secondary,
                radius = 16f,
                center = endPoint
            )
            drawCircle(
                color = Color.White,
                radius = 10f,
                center = endPoint
            )

            val riderPos = Offset(width * 0.52f, height * 0.4f)
            drawCircle(
                color = AppColors.Secondary.copy(alpha = 0.3f),
                radius = 32f,
                center = riderPos
            )
            drawCircle(
                color = AppColors.Secondary,
                radius = 20f,
                center = riderPos
            )
            drawCircle(
                color = Color.White,
                radius = 12f,
                center = riderPos
            )
        }
    }
}

@Composable
fun OrderStatusCard(order: OrderData) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.status,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "预计",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${order.estimatedMinutes}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Primary
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "分钟送达",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OrderProgressBar(currentStep = order.currentStep)
        }
    }
}

@Composable
fun OrderProgressBar(currentStep: Int) {
    val steps = listOf("已下单", "商家备餐", "配送中", "已送达")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, step ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                val isActive = index <= currentStep
                val isCurrent = index == currentStep

                val dotSize by animateFloatAsState(
                    targetValue = if (isCurrent) 1.3f else 1f,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    label = "dotScale"
                )

                Box(
                    modifier = Modifier
                        .size((16 * dotSize).dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) AppColors.Primary else AppColors.Divider
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (index < currentStep) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = step,
                    fontSize = 12.sp,
                    color = if (isActive) AppColors.TextPrimary else AppColors.TextTertiary,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                )
            }

            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .weight(0.8f)
                        .padding(bottom = 24.dp)
                ) {
                    Divider(
                        color = if (index < currentStep) AppColors.Primary else AppColors.Divider,
                        thickness = 2.dp
                    )
                }
            }
        }
    }
}

@Composable
fun RiderInfoCard(rider: RiderInfo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AppColors.PrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = rider.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = AppColors.Secondary.copy(alpha = 0.1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = AppColors.Secondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = rider.rating.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Secondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "已配送 ${rider.deliveryCount} 单",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            ActionButton(
                text = "联系骑手",
                icon = Icons.Default.Phone,
                onClick = {}
            )

            Spacer(modifier = Modifier.width(8.dp))

            ActionButton(
                text = "打赏",
                icon = Icons.Default.Favorite,
                onClick = {}
            )
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "buttonScale"
    )

    Surface(
        modifier = Modifier
            .scale(scale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = rememberRipple(bounded = true, radius = 40.dp),
                onClick = {
                    pressed = true
                    onClick()
                }
            ),
        shape = RoundedCornerShape(12.dp),
        color = AppColors.Primary.copy(alpha = 0.1f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppColors.Primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                color = AppColors.Primary,
                fontWeight = FontWeight.Medium
            )
        }
    }

    LaunchedEffect(pressed) {
        if (pressed) {
            kotlinx.coroutines.delay(100)
            pressed = false
        }
    }
}

@Composable
fun MealDetailCard(
    order: OrderData,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.storeName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = AppColors.TextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            order.items.take(2).forEach { item ->
                MealItem(item)
                Spacer(modifier = Modifier.height(12.dp))
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                ),
                exit = shrinkVertically(
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                )
            ) {
                Column {
                    order.items.drop(2).forEach { item ->
                        MealItem(item)
                     