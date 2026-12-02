页面采用清爽的暖白底色，以深绿色突出配送状态和路线，橙色强调预计送达时间。地图用 Compose Canvas 绘制街道、配送路径和站点，骑手位置可点击刷新并平滑移动。订单信息按状态、骑手、餐品分组；倒计时、费用展开、联系与打赏均有实际状态反馈。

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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Background = Color(0xFFF6F7F4)
private val Paper = Color.White
private val Ink = Color(0xFF202B27)
private val Muted = Color(0xFF78837D)
private val Green = Color(0xFF18725B)
private val PaleGreen = Color(0xFFE7F3ED)
private val Orange = Color(0xFFE96843)
private val Line = Color(0xFFE9EDE8)
private val MapGround = Color(0xFFE8EFEA)

private data class Dish(
    val name: String,
    val specification: String,
    val quantity: Int,
    val price: String,
    val color: Color
)

private val mockDishes = listOf(
    Dish("招牌照烧鸡腿饭", "大份 · 微辣", 1, "¥32.00", Color(0xFFE5AD68)),
    Dish("温泉蛋", "单份", 1, "¥5.00", Color(0xFFF2D781)),
    Dish("海盐芝士薯条", "中份", 1, "¥16.00", Color(0xFFE8BE75)),
    Dish("冰柠檬茶", "少冰 · 半糖", 2, "¥18.00", Color(0xFFB7CF93))
)

@Composable
fun DeliveryTrackingPage() {
    var remainingMinutes by remember { mutableIntStateOf(22) }
    var locationUpdated by remember { mutableStateOf(false) }
    var feesExpanded by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }
    var showTipDialog by remember { mutableStateOf(false) }
    var selectedTip by remember { mutableIntStateOf(5) }
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (remainingMinutes > 0) {
            delay(60_000L)
            remainingMinutes--
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Green,
            background = Background,
            surface = Paper,
            onSurface = Ink
        )
    ) {
        Scaffold(
            containerColor = Background,
            snackbarHost = { SnackbarHost(snackbarHost) }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    DeliveryMap(
                        locationUpdated = locationUpdated,
                        onRefreshLocation = {
                            locationUpdated = !locationUpdated
                            scope.launch {
                                snackbarHost.showSnackbar("骑手位置已更新")
                            }
                        }
                    )
                }
                item {
                    StatusCard(remainingMinutes)
                }
                item {
                    RiderCard(
                        onContact = { showContactDialog = true },
                        onTip = { showTipDialog = true }
                    )
                }
                item {
                    OrderCard(
                        feesExpanded = feesExpanded,
                        onToggleFees = { feesExpanded = !feesExpanded }
                    )
                }
            }
        }

        if (showContactDialog) {
            AlertDialog(
                onDismissRequest = { showContactDialog = false },
                title = { Text("联系骑手") },
                text = {
                    Text("骑手陈师傅正在配送中。\n虚拟号码：130 **** 2864")
                },
                confirmButton = {
                    TextButton(onClick = {
                        showContactDialog = false
                        scope.launch {
                            snackbarHost.showSnackbar("已发起联系骑手请求")
                        }
                    }) {
                        Text("拨打虚拟号码")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showContactDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }

        if (showTipDialog) {
            AlertDialog(
                onDismissRequest = { showTipDialog = false },
                title = { Text("打赏骑手") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("选择打赏金额", color = Muted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 5, 10).forEach { amount ->
                                val selected = selectedTip == amount
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedTip = amount },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) PaleGreen else Background
                                ) {
                                    Text(
                                        text = "¥$amount",
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        color = if (selected) Green else Ink,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        showTipDialog = false
                        scope.launch {
                            snackbarHost.showSnackbar("已提交 ¥$selectedTip 打赏")
                        }
                    }) {
                        Text("确认打赏")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTipDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
    }
}

@Composable
private fun DeliveryMap(
    locationUpdated: Boolean,
    onRefreshLocation: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = if (locationUpdated) 0.78f else 0.58f,
        animationSpec = tween(durationMillis = 850),
        label = "riderPosition"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(258.dp)
            .background(MapGround)
    ) {
        val mapWidth = maxWidth
        val mapHeight = maxHeight

        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val street = Color(0xFFF9FBF8)
            val streetEdge = Color(0xFFDCE6DF)

            for (fraction in listOf(0.13f, 0.36f, 0.62f, 0.86f)) {
                val x = w * fraction
                drawLine(streetEdge, Offset(x, 0f), Offset(x + w * 0.12f, h), 29.dp.toPx())
                drawLine(street, Offset(x, 0f), Offset(x + w * 0.12f, h), 25.dp.toPx())
            }
            for (fraction in listOf(0.19f, 0.49f, 0.81f)) {
                val y = h * fraction
                drawLine(streetEdge, Offset(0f, y), Offset(w, y - h * 0.08f), 29.dp.toPx())
                drawLine(street, Offset(0f, y), Offset(w, y - h * 0.08f), 25.dp.toPx())
            }

            drawRoundRect(
                color = Color(0xFFD5E7D7),
                topLeft = Offset(w * 0.49f, h * 0.62f),
                size = Size(w * 0.17f, h * 0.13f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
            )

            val route = Path().apply {
                moveTo(w * 0.18f, h * 0.69f)
                cubicTo(
                    w * 0.36f, h * 0.76f,
                    w * 0.45f, h * 0.32f,
                    w * 0.79f, h * 0.34f
                )
            }
            drawPath(route, Paper, style = Stroke(width = 11.dp.toPx()))
            drawPath(route, Green, style = Stroke(width = 5.dp.toPx()))

            drawCircle(Paper, radius = 11.dp.toPx(), center = Offset(w * 0.18f, h * 0.69f))
            drawCircle(Orange, radius = 7.dp.toPx(), center = Offset(w * 0.18f, h * 0.69f))
            drawCircle(Paper, radius = 11.dp.toPx(), center = Offset(w * 0.79f, h * 0.34f))
            drawCircle(Green, radius = 7.dp.toPx(), center = Offset(w * 0.79f, h * 0.34f))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(8.dp), color = Paper) {
                Text(
                    "订单追踪",
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
            }
            Surface(
                modifier = Modifier.clickable(onClick = onRefreshLocation),
                shape = RoundedCornerShape(8.dp),
                color = Paper
            ) {
                Text(
                    "◎  定位骑手",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    color = Green,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        MapLabel(
            text = "商家",
            modifier = Modifier.offset(
                x = mapWidth * 0.07f,
                y = mapHeight * 0.75f
            )
        )
        MapLabel(
            text = "收货地址",
            modifier = Modifier.offset(
                x = mapWidth * 0.69f,
                y = mapHeight * 0.41f
            )
        )

        val t = progress
        val inverse = 1f - t
        val riderX = inverse * inverse * inverse * 0.18f +
            3f * inverse * inverse * t * 0.36f +
            3f * inverse * t * t * 0.45f +
            t * t * t * 0.79f
        val riderY = inverse * inverse * inverse * 0.69f +
            3f * inverse * inverse * t * 0.76f +
            3f * inverse * t * t * 0.32f +
            t * t * t * 0.34f

        Surface(
            modifier = Modifier.offset(
                x = mapWidth * riderX - 18.dp,
                y = mapHeight * riderY - 18.dp
            ),
            shape = CircleShape,
            color = Green,
            shadowElevation = 5.dp
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("骑", color = Paper, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MapLabel(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = Paper,
        shadowElevation = 2.dp
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            color = Ink,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun StatusCard(remainingMinutes: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Paper)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "骑手配送中",
                        color = Ink,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(5.dp))
                    Text("美味正在路上，请耐心等候", color = Muted, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("预计送达", color = Muted, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "$remainingMinutes",
                            color = Orange,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            " 分钟",
                            modifier = Modifier.padding(bottom = 5.dp),
                            color = Orange,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(23.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(4) { index ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (index < 3) Green else Line)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row {
                listOf("已下单", "商家备餐", "配送中", "已送达").forEachIndexed { index, label ->
                    Text(
                        label,
                        modifier = Modifier.weight(1f),
                        color = if (index == 2) Green else Muted,
                        fontSize = 11.sp,
                        fontWeight = if (index == 2) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun RiderCard(onContact: () -> Unit, onTip: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Paper)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PaleGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text("陈", color = Green, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("陈师傅", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    Text("配送骑手 · 服务评分 4.9", color = Muted, fontSize = 12.sp)
                }
                Text("★ 4.9", color = Orange, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(17.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onContact,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Green)
                ) {
                    Text("联系骑手")
                }
                Button(
                    onClick = onTip,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PaleGreen,
                        contentColor = Green
                    )
                ) {
                    Text("打赏骑手")
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    feesExpanded: Boolean,
    onToggleFees: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Paper)
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .animateContentSize()
        ) {
            Text("巷口食堂", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("订单号  2025081814260835", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(18.dp))

            mockDishes.forEachIndexed { index, dish ->
                DishRow(dish)
                if (index != mockDishes.lastIndex) {
                    Spacer(Modifier.height(14.dp))
                }
            }

            Spacer(Modifier.height(18.dp))
            HorizontalDivider(color = Line)
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleFees)
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "费用明细",
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    if (feesExpanded) "收起  ⌃" else "展开  ⌄",
                    color = Green,
                    fontSize = 12.sp
                )
            }

            AnimatedVisibility(visible = feesExpanded) {
                Column {
                    Spacer(Modifier.height(13.dp))
                    FeeRow("餐品小计", "¥71.00")
                    Spacer(Modifier.height(9.dp))
                    FeeRow("配送费", "¥4.00")
                    Spacer(Modifier.height(9.dp))
                    FeeRow("包装费", "¥2.00")
                    Spacer(Modifier.height(9.dp))
                    FeeRow("优惠减免", "-¥8.00", Green)
                }
            }

            Spacer(Modifier.height(15.dp))
            HorizontalDivider(color = Line)
            Spacer(Modifier.height(15.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "实付总价",
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text("¥69.00", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DishRow(dish: Dish) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(dish.color.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(42.dp)) {
                drawCircle(Paper, radius = size.minDimension * 0.49f)
                drawCircle(dish.color, radius = size.minDimension * 0.35f)
                drawCircle(
                    Paper.copy(alpha = 0.55f),
                    radius = size.minDimension * 0.12f,
                    center = Offset(size.width * 0.41f, size.height * 0.39f)
                )
            }
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                dish.name,
                color = Ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(dish.specification, color = Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(dish.price, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text("×${dish.quantity}", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun FeeRow(label: String, value: String, valueColor: Color = Ink) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, modifier = Modifier.weight(1f), color = Muted, fontSize = 12.sp)
        Text(value, color = valueColor, fontSize = 12.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DeliveryTrackingPreview() {
    DeliveryTrackingPage()
}
```