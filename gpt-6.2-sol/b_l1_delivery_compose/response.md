设计采用清爽的暖白底色与珊瑚橙强调色，让配送状态、预计送达时间和骑手位置成为视觉重点。地图区域使用 Canvas 绘制简化街道、配送路线和位置标记，并以静态 mock 数据营造实时追踪感。页面从状态进度、骑手操作到餐品与费用明细依次展开，便于用户快速查看订单信息。联系骑手、打赏和费用展开均提供真实点击反馈，卡片状态变化带有轻量动画。

```kotlin
package com.example.deliverytracking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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

private val PageBackground = Color(0xFFF5F6F3)
private val SurfaceColor = Color(0xFFFFFFFF)
private val Ink = Color(0xFF252923)
private val MutedInk = Color(0xFF858B83)
private val Accent = Color(0xFFEF704C)
private val AccentPale = Color(0xFFFFEEE8)
private val Green = Color(0xFF4E9B74)
private val LineColor = Color(0xFFE8EBE5)
private val MapBase = Color(0xFFE9EEE6)

private data class FoodItem(
    val name: String,
    val specification: String,
    val quantity: Int,
    val price: String,
    val color: Color
)

private val mockFood = listOf(
    FoodItem("招牌照烧鸡腿饭", "加溏心蛋", 1, "¥32", Color(0xFFE9B77C)),
    FoodItem("日式炸虾天妇罗", "3只 / 蘸酱另放", 1, "¥18", Color(0xFFE9A16E)),
    FoodItem("溏心蛋", "单点", 1, "¥4", Color(0xFFF0D078)),
    FoodItem("冰柠檬茶", "少冰 / 500ml", 1, "¥8", Color(0xFF9BC9A5))
)

@Composable
fun DeliveryTrackingScreen() {
    var expanded by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TrackingMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp),
                onBack = { feedback = "已返回订单列表" }
            )
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusCard()
                RiderCard(
                    feedback = feedback,
                    onCall = { feedback = "正在联系骑手 陈师傅" },
                    onTip = { feedback = "已为陈师傅送上一份感谢" }
                )
                OrderCard(
                    expanded = expanded,
                    onToggle = { expanded = !expanded }
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun TrackingMap(modifier: Modifier = Modifier, onBack: () -> Unit) {
    Box(modifier = modifier.clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(MapBase)
            val roads = listOf(
                Path().apply {
                    moveTo(-20f, size.height * .28f)
                    lineTo(size.width * .38f, size.height * .36f)
                    lineTo(size.width + 20f, size.height * .21f)
                },
                Path().apply {
                    moveTo(size.width * .12f, -10f)
                    lineTo(size.width * .28f, size.height * .48f)
                    lineTo(size.width * .16f, size.height + 10f)
                },
                Path().apply {
                    moveTo(size.width * .67f, -10f)
                    lineTo(size.width * .59f, size.height * .39f)
                    lineTo(size.width * .86f, size.height + 10f)
                },
                Path().apply {
                    moveTo(-10f, size.height * .76f)
                    lineTo(size.width * .45f, size.height * .67f)
                    lineTo(size.width + 10f, size.height * .82f)
                }
            )
            roads.forEachIndexed { index, path ->
                drawPath(
                    path,
                    color = if (index % 2 == 0) Color(0xFFDCE4D9) else Color(0xFFF8FAF5),
                    style = Stroke(width = if (index % 2 == 0) 18f else 11f, cap = StrokeCap.Round)
                )
            }
            drawRoundRect(
                Color(0xFFD8E7D5),
                topLeft = Offset(size.width * .69f, size.height * .43f),
                size = Size(size.width * .22f, size.height * .14f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f)
            )
            val route = Path().apply {
                moveTo(size.width * .22f, size.height * .40f)
                cubicTo(
                    size.width * .40f, size.height * .18f,
                    size.width * .55f, size.height * .78f,
                    size.width * .78f, size.height * .55f
                )
            }
            drawPath(
                route,
                color = Color.White,
                style = Stroke(width = 13f, cap = StrokeCap.Round)
            )
            drawPath(
                route,
                color = Accent,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )
            drawCircle(Color.White, radius = 17f, center = Offset(size.width * .22f, size.height * .40f))
            drawCircle(Accent, radius = 11f, center = Offset(size.width * .22f, size.height * .40f))
            drawCircle(Color.White, radius = 18f, center = Offset(size.width * .78f, size.height * .55f))
            drawCircle(Green, radius = 11f, center = Offset(size.width * .78f, size.height * .55f))
            drawCircle(Color.White, radius = 22f, center = Offset(size.width * .58f, size.height * .53f))
            drawCircle(Accent, radius = 16f, center = Offset(size.width * .58f, size.height * .53f))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = .94f))
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "返回", tint = Ink)
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = .95f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Navigation, null, tint = Accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("骑手距你 1.2 km", fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium)
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 16.dp),
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = .95f)
        ) {
            Column(Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) {
                Text("拾味小馆", fontSize = 11.sp, color = MutedInk)
                Text("你的位置", fontSize = 11.sp, color = MutedInk)
            }
        }
    }
}

@Composable
private fun StatusCard() {
    Surface(shape = RoundedCornerShape(12.dp), color = SurfaceColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text("骑手配送中", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(5.dp))
                    Text("陈师傅正从店铺赶来", fontSize = 13.sp, color = MutedInk)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("预计送达", fontSize = 11.sp, color = MutedInk)
                    Text("12:35", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Accent)
                    Text("约 18 分钟", fontSize = 11.sp, color = Accent)
                }
            }
            Spacer(Modifier.height(21.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val stages = listOf("已下单", "商家备餐", "配送中", "已送达")
                stages.forEachIndexed { index, stage ->
                    Column(
                        modifier = Modifier.width(56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (index < 2) Green else if (index == 2) Accent else LineColor),
                            contentAlignment = Alignment.Center
                        ) {
                            if (index < 2) {
                                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            } else {
                                Box(Modifier.size(if (index == 2) 7.dp else 6.dp).clip(CircleShape).background(Color.White))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            stage,
                            fontSize = 10.sp,
                            color = if (index == 2) Ink else MutedInk,
                            fontWeight = if (index == 2) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                    if (index < stages.lastIndex) {
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(bottom = 16.dp)
                                .height(2.dp)
                                .clip(CircleShape)
                                .background(if (index < 2) Green else LineColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RiderCard(
    feedback: String,
    onCall: () -> Unit,
    onTip: () -> Unit
) {
    Surface(shape = RoundedCornerShape(12.dp), color = SurfaceColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFE4D7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("陈", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB65E40))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("陈师傅", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Spacer(Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, null, tint = Color(0xFFE8A83C), modifier = Modifier.size(14.dp))
                        Text(" 4.9", fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "准时率 98%",
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFF1F6F0))
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            fontSize = 10.sp,
                            color = Green
                        )
                    }
                }
                Text("骑手", fontSize = 11.sp, color = MutedInk)
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Button(
                    onClick = onCall,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.White)
                ) {
                    Icon(Icons.Rounded.Call, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("联系骑手", fontSize = 13.sp)
                }
                Button(
                    onClick = onTip,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPale, contentColor = Accent)
                ) {
                    Icon(Icons.Rounded.Favorite, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("打赏", fontSize = 13.sp)
                }
            }
            AnimatedVisibility(visible = feedback.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                Text(
                    feedback,
                    modifier = Modifier.padding(top = 10.dp),
                    fontSize = 12.sp,
                    color = Green
                )
            }
        }
    }
}

@Composable
private fun OrderCard(expanded: Boolean, onToggle: () -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = SurfaceColor) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(tween(220))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(AccentPale),
                    contentAlignment = Alignment.Center
                ) {
                    Text("食", fontSize = 16.sp, color = Accent, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Text("拾味小馆", modifier = Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Text("订单详情", fontSize = 11.sp, color = MutedInk)
                Icon(Icons.Rounded.ChevronRight, null, tint = MutedInk, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(14.dp))
            mockFood.forEachIndexed { index, item ->
                FoodRow(item)
                if (index < mockFood.lastIndex) Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(15.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(LineColor))
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("商品金额", modifier = Modifier.weight(1f), fontSize = 12.sp, color = MutedInk)
                Text("¥62.00", fontSize = 12.sp, color = Ink)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("配送费", modifier = Modifier.weight(1f), fontSize = 12.sp, color = MutedInk)
                Text("¥3.00", fontSize = 12.sp, color = Ink)
            }
            AnimatedVisibility(visible = expanded, enter = fadeIn(), exit = fadeOut()) {
                Column {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("包装费", modifier = Modifier.weight(1f), fontSize = 12.sp, color = MutedInk)
                        Text("¥2.00", fontSize = 12.sp, color = Ink)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("店铺优惠", modifier = Modifier.weight(1f), fontSize = 12.sp, color = MutedInk)
                        Text("-¥5.00", fontSize = 12.sp, color = Green)
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("实付", modifier = Modifier.weight(1f), fontSize = 13.sp, color = Ink, fontWeight = FontWeight.Medium)
                Text("¥62.00", fontSize = 19.sp, color = Ink, fontWeight = FontWeight.Bold)
            }
            TextButton(
                onClick = onToggle,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (expanded) "收起费用明细" else "展开费用明细", fontSize = 12.sp, color = MutedInk)
                Icon(
                    if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = MutedInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FoodRow(item: FoodItem) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(item.color.copy(alpha = .3f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize().padding(7.dp)) {
                drawCircle(item.color, radius = size.minDimension * .40f, center = Offset(size.width * .5f, size.height * .5f))
                drawCircle(Color.White.copy(alpha = .55f), radius = size.minDimension * .13f, center = Offset(size.width * .36f, size.height * .34f))
            }
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(item.name, fontSize = 13.sp, color = Ink, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(item.specification, fontSize = 11.sp, color = MutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(item.price, fontSize = 13.sp, color = Ink, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text("×${item.quantity}", fontSize = 11.sp, color = MutedInk)
        }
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