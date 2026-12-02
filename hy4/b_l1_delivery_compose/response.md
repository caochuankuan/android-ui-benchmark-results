本页采用「暖橙主色 + 冷调浅灰背景」的对比配色，配合 20dp 大圆角卡片与柔和阴影，营造高效且具温度的外卖追踪氛围。顶部地图完全基于 Compose Canvas 绘制，通过二次贝塞尔曲线、街区色块与无限呼吸光晕，以纯代码还原轻量级的空间轨迹感。交互上，利用 `mutableStateOf` 驱动费用明细的平滑高度过渡与箭头旋转，并结合 `InteractionSource` 为骑手操作按钮定制了按压缩放与全局 Toast 反馈。整体结构按「地图 -> 状态 -> 骑手 -> 订单」拆分为独立 Composable，卡片组上移 24dp 叠压地图底部渐变，强化视觉层级与工程可维护性。

```kotlin
package com.example.foodtracking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------------- 设计规范与配色常量 ----------------
object TrackColors {
    val Primary = Color(0xFFFF6B35)
    val PrimaryLight = Color(0xFFFFF1EA)
    val Background = Color(0xFFF5F7F9)
    val Surface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF1A1C1E)
    val TextSecondary = Color(0xFF909499)
    val Divider = Color(0xFFEFF1F3)
    val MapBg = Color(0xFFE6EFF3)
    val MapBlock = Color(0xFFD6E4EB)
    val Star = Color(0xFFFFB300)
    val DiscountBg = Color(0xFFFFF8E1)
    val DiscountText = Color(0xFFE65100)
}

val CardShape = RoundedCornerShape(20.dp)

// ---------------- Mock 数据 ----------------
data class FoodItem(
    val name: String,
    val spec: String,
    val count: Int,
    val price: Double,
    val thumbColor: Color
)

val mockFoods = listOf(
    FoodItem("秘制蒜香小龙虾", "大份 / 微辣", 1, 68.00, Color(0xFFFFCC80)),
    FoodItem("炭烤五花肉串", "5串 / 孜然", 2, 12.00, Color(0xFFDCE775)),
    FoodItem("锡纸金针菇", "标准份 / 蒜香", 1, 8.00, Color(0xFFA5D6A7)),
    FoodItem("冰镇酸梅汤", "500ml / 少冰", 2, 6.00, Color(0xFF90CAF9))
)

// ---------------- 入口 ----------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FoodTrackingScreen()
        }
    }
}

// ---------------- 主页面 ----------------
@Composable
fun FoodTrackingScreen() {
    var toastMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2000)
            toastMsg = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(TrackColors.Background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 顶部导航
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.ArrowBack, "返回", tint = TrackColors.TextPrimary)
                Spacer(modifier = Modifier.width(16.dp))
                Text("订单追踪", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TrackColors.TextPrimary)
            }

            MapSection()

            // 卡片组上移，叠压地图底部渐变形成层次
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .offset(y = (-24).dp)
            ) {
                StatusCard()
                Spacer(modifier = Modifier.height(16.dp))
                RiderCard(onAction = { toastMsg = it })
                Spacer(modifier = Modifier.height(16.dp))
                OrderDetailCard()
                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // 全局轻提示
        AnimatedVisibility(
            visible = toastMsg != null,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(TrackColors.TextPrimary.copy(alpha = 0.88f))
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(toastMsg ?: "", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}

// ---------------- 1. 实时配送地图 ----------------
@Composable
fun MapSection() {
    val infiniteTransition = rememberInfiniteTransition(label = "mapPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // 底图
            drawRect(color = TrackColors.MapBg)

            // 模拟街区色块
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.05f, h * 0.08f), Size(w * 0.18f, h * 0.18f), CornerRadius(12.dp.toPx()))
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.32f, h * 0.05f), Size(w * 0.35f, h * 0.20f), CornerRadius(12.dp.toPx()))
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.78f, h * 0.10f), Size(w * 0.16f, h * 0.15f), CornerRadius(12.dp.toPx()))
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.08f, h * 0.38f), Size(w * 0.14f, h * 0.25f), CornerRadius(12.dp.toPx()))
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.30f, h * 0.38f), Size(w * 0.38f, h * 0.25f), CornerRadius(12.dp.toPx()))
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.80f, h * 0.38f), Size(w * 0.14f, h * 0.25f), CornerRadius(12.dp.toPx()))
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.05f, h * 0.78f), Size(w * 0.25f, h * 0.16f), CornerRadius(12.dp.toPx()))
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.40f, h * 0.78f), Size(w * 0.20f, h * 0.16f), CornerRadius(12.dp.toPx()))
            drawRoundRect(TrackColors.MapBlock, Offset(w * 0.72f, h * 0.78f), Size(w * 0.22f, h * 0.16f), CornerRadius(12.dp.toPx()))

            // 模拟街道
            val roadColor = Color.White
            drawLine(roadColor, Offset(0f, h * 0.30f), Offset(w, h * 0.30f), strokeWidth = 22.dp.toPx())
            drawLine(roadColor, Offset(0f, h * 0.70f), Offset(w, h * 0.70f), strokeWidth = 22.dp.toPx())
            drawLine(roadColor, Offset(w * 0.27f, 0f), Offset(w * 0.27f, h), strokeWidth = 18.dp.toPx())
            drawLine(roadColor, Offset(w * 0.73f, 0f), Offset(w * 0.73f, h), strokeWidth = 18.dp.toPx())

            // 配送弧线路径
            val start = Offset(w * 0.15f, h * 0.70f)
            val end = Offset(w * 0.85f, h * 0.30f)
            val ctrl = Offset(w * 0.45f, h * 0.95f)
            val path = Path().apply {
                moveTo(start.x, start.y)
                quadraticBezierTo(ctrl.x, ctrl.y, end.x, end.y)
            }

            // 轨迹发光底线
            drawPath(
                path = path,
                color = TrackColors.Primary.copy(alpha = 0.15f),
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )
            // 轨迹渐变主线
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(TrackColors.Primary, Color(0xFFFF9A56)),
                    start = start,
                    end = end
                ),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )

            // 商家起点
            drawCircle(Color.White, radius = 14.dp.toPx(), center = start)
            drawCircle(TrackColors.Primary, radius = 10.dp.toPx(), center = start)
            drawCircle(Color.White, radius = 3.dp.toPx(), center = start)

            // 用户终点
            drawCircle(Color.White, radius = 16.dp.toPx(), center = end)
            drawCircle(TrackColors.TextPrimary, radius = 12.dp.toPx(), center = end)
            drawCircle(Color.White, radius = 4.dp.toPx(), center = end)

            // 骑手当前位置 (贝塞尔曲线 t = 0.55)
            val t = 0.55f
            val rx = (1 - t) * (1 - t) * start.x + 2 * (1 - t) * t * ctrl.x + t * t * end.x
            val ry = (1 - t) * (1 - t) * start.y + 2 * (1 - t) * t * ctrl.y + t * t * end.y
            val riderPos = Offset(rx, ry)

            // 呼吸光晕
            drawCircle(
                color = TrackColors.Primary.copy(alpha = 0.25f / pulse),
                radius = 22.dp.toPx() * pulse,
                center = riderPos
            )
            // 骑手标记底盘
            drawCircle(Color.White, radius = 18.dp.toPx(), center = riderPos)
            drawCircle(TrackColors.Primary, radius = 14.dp.toPx(), center = riderPos)
            // 方向指示三角
            val triPath = Path().apply {
                moveTo(riderPos.x, riderPos.y - 5.dp.toPx())
                lineTo(riderPos.x - 4.dp.toPx(), riderPos.y + 4.dp.toPx())
                lineTo(riderPos.x + 4.dp.toPx(), riderPos.y + 4.dp.toPx())
                close()
            }
            drawPath(triPath, Color.White)
        }

        // 底部渐变，与卡片自然衔接
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, TrackColors.Background)
                    )
                )
        )
    }
}

// ---------------- 2. 订单状态核心卡片 ----------------
@Composable
fun StatusCard() {
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = TrackColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TrackColors.Primary))
                Spacer(modifier = Modifier.width(8.dp))
                Text("骑手配送中", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TrackColors.TextPrimary)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text("预计送达 ", fontSize = 14.sp, color = TrackColors.TextSecondary)
                Text("12:45", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TrackColors.Primary)
                Text(
                    " (剩余 15 分钟)",
                    fontSize = 13.sp,
                    color = TrackColors.TextSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            OrderProgress(currentStep = 2)
        }
    }
}

@Composable
fun OrderProgress(currentStep: Int) {
    val steps = listOf("已下单", "商家备餐", "配送中", "已送达")
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        steps.forEachIndexed { i, step ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                    when {
                        i < currentStep -> {
                            Box(modifier = Modifier.matchParentSize().clip(CircleShape).background(TrackColors.Primary))
                            Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        i == currentStep -> {
                            Box(modifier = Modifier.matchParentSize().clip(CircleShape).border(2.dp, TrackColors.Primary, CircleShape))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(TrackColors.Primary))
                        }
                        else -> {
                            Box(modifier = Modifier.matchParentSize().clip(CircleShape).border(2.dp, TrackColors.Divider, CircleShape))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = step,
                    fontSize = 12.sp,
                    color = if (i <= currentStep) TrackColors.TextPrimary else TrackColors.TextSecondary,
                    fontWeight = if (i == currentStep) FontWeight.Bold else FontWeight.Normal
                )
            }

            if (i < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .offset(y = 11.dp)
                        .height(2.dp)
                        .background(if (i < currentStep) TrackColors.Primary else TrackColors.Divider)
                )
            }
        }
    }
}

// ---------------- 3. 骑手信息卡片 ----------------
@Composable
fun RiderCard(onAction: (String) -> Unit) {
    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = TrackColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(TrackColors.PrimaryLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, null, tint = TrackColors.Primary, modifier = Modifier.size(28.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("王师傅", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TrackColors.TextPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TrackColors.DiscountBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, null, tint = TrackColors.Star, modifier = Modifier.size(12.dp))
                            Text(" 4.9", fontSize = 11.sp, color = TrackColors.DiscountText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("已为本区域配送 1,204 单", fontSize = 12.sp, color = TrackColors.TextSecondary)
            }
        }

        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(TrackColors.Divider))

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionButton("联系骑手", Icons.Default.Phone, Modifier.weight(1f)) {
                onAction("正在呼叫 王师傅...")
            }
            ActionButton("打赏骑手", Icons.Default.MonetizationOn, Modifier.weight(1f)) {
                onAction("感谢您的打赏！🎉")
            }
        }
    }
}

@Composable
fun ActionButton(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.94f else 1f, label = "btnScale")
    val bgColor by animateColorAsState(
        if (isPressed) TrackColors.PrimaryLight else Color(0xFFF5F5F7),
        label = "btnBg"
    )

    Row(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = TrackColors.Primary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 14.sp, color = TrackColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}

// ---------------- 4. 餐品明细与费用卡片 ----------------
@Composable
fun OrderDetailCard() {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "arrowRotation")

    Card(
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = TrackColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = TrackColors.TextPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("深夜食堂 · 烧烤小龙虾", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TrackColors.TextPrimary)
                Icon(Icons.Default.KeyboardArrowRight, null, tint = TrackColors.TextSecondary, modifier = Modifier.size(16.dp))
            }

            Spacer(modifier = Modifier.height(18.dp))

            mockFoods.forEach { food ->
                FoodItemRow(food)
                Spacer(modifier = Modifier.height(14.dp))
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(TrackColors.Divider))

            // 展开 / 收起触发区
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (expanded) "收起明细" else "费用明细", fontSize = 13.sp, color = TrackColors.TextSecondary)
                Icon(
                    Icons.Default.KeyboardArrowDown, null,
                    tint = TrackColors.TextSecondary,
                    modifier = Modifier.size(16.dp).rotate(rotation)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text("实付 ", fontSize = 13.sp, color = TrackColors.TextPrimary)
                Text("¥88.50", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TrackColors.Primary)
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = tween(300)) + fadeIn(),
                exit = shrinkVertically(animationSpec = tween(300)) + fadeOut()
            ) {
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    FeeRow("餐品总价", "¥92.00")
                    FeeRow("包装费", "¥4.00")
                    FeeRow("配送费", "¥2.50")
                    FeeRow("满减优惠", "-¥10.00", isDiscount = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(TrackColors.Divider.copy(alpha = 0.6f)))
                    Spacer(modifier = Modifier.height(8.dp))
                    FeeRow("实付金额", "¥88.50", isTotal = true)
                }
            }
        }
    }
}

@Composable
fun FoodItemRow(food: FoodItem) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(food.thumbColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Star, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(22.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(food.name, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TrackColors.TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(food.spec, fontSize = 12.sp, color = TrackColors.TextSecondary)
        }

        Text(
            "x${food.count}",
            fontSize = 13.sp,
            color = TrackColors.TextSecondary,
            modifier = Modifier.padding(end = 16.dp)
        )
        Text(
            "¥%.2f".format(food.price * food.count),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TrackColors.TextPrimary
        )
    }
}

@Composable
fun FeeRow(label: String, value: String, isDiscount: Boolean = false, isTotal: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            label,
            fontSize = 13.sp,
            color = if (isTotal) TrackColors.TextPrimary else TrackColors.TextSecondary,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            value,
            fontSize = if (isTotal) 15.sp else 13.sp,
            color = when {
                isDiscount -> TrackColors.Primary
                isTotal -> TrackColors.Primary
                else -> TrackColors.TextPrimary
            },
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal
        )
    }
}

// ---------------- 预览 ----------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun FoodTrackingPreview() {
    FoodTrackingScreen()
}
```