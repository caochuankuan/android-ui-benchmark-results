设计采用暖白底色、深墨绿主色与橘色强调，营造清晰、可信的配送服务感。页面以地图作为首屏视觉焦点，随后依次呈现配送进度、骑手信息和餐品费用，便于用户快速确认订单状态。地图使用 Compose Canvas 绘制街道、路线及配送标记，不依赖外部图片资源。联系骑手、打赏和费用展开均有真实状态反馈，并为关键状态变化加入动画。

```kotlin
package com.example.deliverytracking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF20332E)
private val Green = Color(0xFF287A5B)
private val GreenLight = Color(0xFFE4F1EA)
private val Orange = Color(0xFFF07843)
private val CanvasBg = Color(0xFFE8EFE8)
private val SurfaceWhite = Color(0xFFFFFFFF)
private val Muted = Color(0xFF7D8983)
private val Line = Color(0xFFE8ECE9)
private val PageBg = Color(0xFFF5F7F5)

private data class FoodItem(
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: String,
    val tint: Color
)

private val mockFoodItems = listOf(
    FoodItem("招牌照烧鸡腿饭", "加蛋 · 少饭", 1, "¥32", Color(0xFFFFD8A8)),
    FoodItem("香煎挪威三文鱼", "标准份", 1, "¥36", Color(0xFFFFC8B8)),
    FoodItem("手作柠檬气泡水", "少冰 · 半糖", 2, "¥18", Color(0xFFCDE9C9)),
    FoodItem("日式溏心蛋", "单份", 1, "¥6", Color(0xFFFFE6AA))
)

@Composable
fun DeliveryTrackingScreen() {
    var expandedFees by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .verticalScroll(scrollState)
    ) {
        DeliveryMap(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.38f)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OrderProgressCard()
            CourierCard(
                feedback = feedback,
                onContact = { feedback = "正在为你联系骑手…" },
                onTip = { feedback = "已打开打赏选项" }
            )
            FoodAndFeesCard(
                expanded = expandedFees,
                onToggleFees = { expandedFees = !expandedFees }
            )
        }
    }
}

@Composable
private fun DeliveryMap(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(CanvasBg)

            val streetColor = Color(0xFFF8FAF6)
            val thinStreetColor = Color(0xFFDCE5DC)

            drawLine(streetColor, Offset(size.width * 0.05f, size.height * 0.26f), Offset(size.width * 0.98f, size.height * 0.39f), 34f)
            drawLine(streetColor, Offset(size.width * 0.16f, size.height * 0.93f), Offset(size.width * 0.74f, size.height * 0.04f), 28f)
            drawLine(streetColor, Offset(size.width * 0.48f, size.height * 0.98f), Offset(size.width * 0.98f, size.height * 0.52f), 22f)
            drawLine(streetColor, Offset(size.width * 0.02f, size.height * 0.68f), Offset(size.width * 0.92f, size.height * 0.76f), 20f)
            drawLine(thinStreetColor, Offset(size.width * 0.02f, size.height * 0.52f), Offset(size.width * 0.98f, size.height * 0.58f), 2f)
            drawLine(thinStreetColor, Offset(size.width * 0.35f, size.height * 0.04f), Offset(size.width * 0.85f, size.height * 0.96f), 2f)

            drawRect(
                color = Color(0xFFD8E7D5),
                topLeft = Offset(size.width * 0.69f, size.height * 0.10f),
                size = Size(size.width * 0.21f, size.height * 0.18f)
            )
            drawRect(
                color = Color(0xFFDCE9D7),
                topLeft = Offset(size.width * 0.08f, size.height * 0.78f),
                size = Size(size.width * 0.20f, size.height * 0.15f)
            )

            val route = Path().apply {
                moveTo(size.width * 0.24f, size.height * 0.32f)
                cubicTo(
                    size.width * 0.36f, size.height * 0.22f,
                    size.width * 0.50f, size.height * 0.66f,
                    size.width * 0.75f, size.height * 0.57f
                )
            }
            drawPath(
                path = route,
                color = Green.copy(alpha = 0.20f),
                style = Stroke(width = 13f, cap = StrokeCap.Round)
            )
            drawPath(
                path = route,
                color = Green,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            val shop = Offset(size.width * 0.24f, size.height * 0.32f)
            drawCircle(Color.White, radius = 18f, center = shop)
            drawCircle(Orange, radius = 12f, center = shop)
            drawCircle(Color.White, radius = 4f, center = shop)

            val destination = Offset(size.width * 0.75f, size.height * 0.57f)
            drawCircle(Color.White, radius = 19f, center = destination)
            drawCircle(Green, radius = 13f, center = destination)
            drawCircle(Color.White, radius = 5f, center = destination)

            val rider = Offset(size.width * 0.53f, size.height * 0.48f)
            drawCircle(Color.White.copy(alpha = 0.9f), radius = 22f, center = rider)
            drawCircle(Orange, radius = 16f, center = rider)
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 18.dp),
            shape = RoundedCornerShape(20.dp),
            color = SurfaceWhite.copy(alpha = 0.94f),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Green)
                )
                Spacer(Modifier.width(7.dp))
                Text("骑手实时位置", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 18.dp),
            shape = RoundedCornerShape(10.dp),
            color = SurfaceWhite.copy(alpha = 0.94f)
        ) {
            Column(Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) {
                Text("店铺", color = Muted, fontSize = 10.sp)
                Text("禾日食堂", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp),
            shape = RoundedCornerShape(10.dp),
            color = SurfaceWhite.copy(alpha = 0.94f)
        ) {
            Column(Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) {
                Text("送达地址", color = Muted, fontSize = 10.sp)
                Text("锦绣花园 3 栋", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun OrderProgressCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 17.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("骑手配送中", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("餐品已取到，正前往你的地址", color = Muted, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("预计送达", color = Muted, fontSize = 11.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("18", color = Orange, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                        Text(" 分钟", color = Orange, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            ProgressSteps()
        }
    }
}

@Composable
private fun ProgressSteps() {
    val labels = listOf("已下单", "商家备餐", "配送中", "已送达")
    val activeProgress by animateFloatAsState(
        targetValue = 0.67f,
        animationSpec = tween(durationMillis = 650),
        label = "deliveryProgress"
    )

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Line)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(activeProgress)
                    .height(3.dp)
                    .align(Alignment.CenterStart)
                    .clip(CircleShape)
                    .background(Green)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                labels.indices.forEach { index ->
                    val done = index < 3
                    Box(
                        modifier = Modifier
                            .size(if (index == 2) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (done) Green else Color(0xFFD5DDD7))
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEachIndexed { index, label ->
                Text(
                    text = label,
                    color = if (index == 2) Green else Muted,
                    fontSize = 11.sp,
                    fontWeight = if (index == 2) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun CourierCard(
    feedback: String,
    onContact: () -> Unit,
    onTip: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFE6D7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("林", color = Color(0xFF9B5636), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("林师傅", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Surface(shape = RoundedCornerShape(6.dp), color = GreenLight) {
                            Text(
                                "★ 4.9",
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                color = Green,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("已为 286 位顾客送达", color = Muted, fontSize = 12.sp)
                }
                RoundActionButton(label = "联系", onClick = onContact)
                Spacer(Modifier.width(8.dp))
                RoundActionButton(label = "打赏", onClick = onTip, emphasized = true)
            }

            AnimatedVisibility(visible = feedback.isNotEmpty()) {
                Text(
                    text = feedback,
                    modifier = Modifier.padding(top = 12.dp),
                    color = Green,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun RoundActionButton(
    label: String,
    onClick: () -> Unit,
    emphasized: Boolean = false
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.height(36.dp),
        shape = RoundedCornerShape(9.dp),
        colors = ButtonDefaults.textButtonColors(
            containerColor = if (emphasized) Green else Color(0xFFF1F4F1),
            contentColor = if (emphasized) Color.White else Ink
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FoodAndFeesCard(
    expanded: Boolean,
    onToggleFees: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("禾日食堂", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(6.dp))
                Text("›", color = Muted, fontSize = 19.sp)
                Spacer(Modifier.weight(1f))
                Text("4 件餐品", color = Muted, fontSize = 12.sp)
            }

            Spacer(Modifier.height(14.dp))
            mockFoodItems.forEachIndexed { index, item ->
                FoodRow(item)
                if (index != mockFoodItems.lastIndex) Spacer(Modifier.height(12.dp))
            }

            Divider(
                modifier = Modifier.padding(vertical = 15.dp),
                color = Line,
                thickness = 1.dp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleFees)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("费用明细", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(if (expanded) "  收起" else "  展开", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text(if (expanded) "⌃" else "⌄", color = Muted, fontSize = 15.sp)
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    FeeRow("餐品小计", "¥92")
                    Spacer(Modifier.height(8.dp))
                    FeeRow("配送费", "¥4")
                    Spacer(Modifier.height(8.dp))
                    FeeRow("优惠折扣", "−¥10", valueColor = Green)
                }
            }

            Spacer(Modifier.height(12.dp))
            Divider(color = Line, thickness = 1.dp)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("实付款", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                Text("¥86", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FoodRow(item: FoodItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(item.tint),
            contentAlignment = Alignment.Center
        ) {
            Text("食", color = Ink.copy(alpha = 0.56f), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.name,
                color = Ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text("${item.spec}  ×${item.quantity}", color = Muted, fontSize = 11.sp)
        }
        Text(item.price, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FeeRow(
    label: String,
    value: String,
    valueColor: Color = Ink
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 12.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DeliveryTrackingPreview() {
    MaterialTheme {
        DeliveryTrackingScreen()
    }
}
```