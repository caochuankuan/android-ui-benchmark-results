设计采用清爽的暖橙色作为配送状态主色，搭配低饱和绿色地图与中性色背景，突出实时进度，同时保持餐品信息易于浏览。顶部地图通过 Canvas 绘制街区、道路、配送路径和骑手位置，并提供地图模式切换；核心状态卡片使用动态倒计时和四段式进度表达配送阶段。骑手卡片包含即时联系反馈与可选择金额的打赏交互，费用区域则通过动画展开完整明细。整体遵循 8pt 间距体系、统一圆角和明确的文字层级，可直接作为 Jetpack Compose 单文件页面使用。

```kotlin
package com.example.deliverytracking

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private val DeliveryOrange = Color(0xFFFF6B2C)
private val DeliveryOrangeDark = Color(0xFFE84F12)
private val DeliveryOrangeSoft = Color(0xFFFFEEE6)
private val FreshGreen = Color(0xFF2E9D68)
private val FreshGreenSoft = Color(0xFFE7F5EE)
private val Ink = Color(0xFF202124)
private val SecondaryInk = Color(0xFF6D7178)
private val MutedInk = Color(0xFF9A9EA5)
private val PageBackground = Color(0xFFF5F6F7)
private val CardBackground = Color(0xFFFFFFFF)
private val DividerColor = Color(0xFFECEEF0)
private val MapLand = Color(0xFFE8EFEA)
private val MapLandTraffic = Color(0xFFE9ECEF)
private val RoadColor = Color(0xFFFAFAF8)
private val RoadEdge = Color(0xFFDCE2DE)
private val PriceRed = Color(0xFFD94B36)
private val RatingGold = Color(0xFFFFB648)

private val TrackingColorScheme = lightColorScheme(
    primary = DeliveryOrange,
    onPrimary = Color.White,
    secondary = FreshGreen,
    background = PageBackground,
    surface = CardBackground,
    onSurface = Ink,
    outline = DividerColor
)

private data class FoodItem(
    val name: String,
    val specification: String,
    val quantity: Int,
    val price: Double,
    val palette: List<Color>
)

private val mockFoodItems = listOf(
    FoodItem(
        name = "招牌炙烤牛肉饭",
        specification = "大份 / 微辣",
        quantity = 1,
        price = 32.80,
        palette = listOf(Color(0xFFB85A32), Color(0xFFF1B65B), Color(0xFF6E9A52))
    ),
    FoodItem(
        name = "溏心蛋",
        specification = "单份",
        quantity = 1,
        price = 4.00,
        palette = listOf(Color(0xFFF3C758), Color(0xFFFFE7A8), Color(0xFFD88E32))
    ),
    FoodItem(
        name = "海盐薯角",
        specification = "中份",
        quantity = 1,
        price = 9.90,
        palette = listOf(Color(0xFFD9A73E), Color(0xFFF5D77B), Color(0xFFB67A28))
    ),
    FoodItem(
        name = "冰柠檬茶",
        specification = "少冰 / 七分糖",
        quantity = 2,
        price = 7.50,
        palette = listOf(Color(0xFFF1D64D), Color(0xFF8FBC4A), Color(0xFFFFF1A3))
    )
)

@Composable
fun DeliveryTrackingApp() {
    MaterialTheme(colorScheme = TrackingColorScheme) {
        DeliveryTrackingScreen()
    }
}

@Composable
fun DeliveryTrackingScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var secondsLeft by remember { mutableStateOf(23 * 60 + 18) }
    var selectedTip by remember { mutableStateOf(5) }
    var showTipOptions by remember { mutableStateOf(false) }
    var detailsExpanded by remember { mutableStateOf(false) }
    var trafficMode by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1_000)
            secondsLeft -= 1
        }
    }

    Scaffold(
        containerColor = PageBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { scaffoldPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DeliveryMap(
                    trafficMode = trafficMode,
                    onTrafficModeChange = { trafficMode = it }
                )
            }

            item {
                OrderStatusCard(
                    secondsLeft = secondsLeft,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                CourierCard(
                    showTipOptions = showTipOptions,
                    selectedTip = selectedTip,
                    onToggleTipOptions = { showTipOptions = !showTipOptions },
                    onTipSelected = { selectedTip = it },
                    onContact = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("正在为你呼叫骑手周师傅")
                        }
                    },
                    onSendTip = {
                        showTipOptions = false
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("已打赏骑手 ¥$selectedTip，感谢你的认可")
                        }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                OrderDetailsCard(
                    foodItems = mockFoodItems,
                    expanded = detailsExpanded,
                    onExpandedChange = { detailsExpanded = !detailsExpanded },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                Text(
                    text = "订单由平台提供配送保障",
                    color = MutedInk,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DeliveryMap(
    trafficMode: Boolean,
    onTrafficModeChange: (Boolean) -> Unit
) {
    val mapBackground by animateColorAsState(
        targetValue = if (trafficMode) MapLandTraffic else MapLand,
        animationSpec = tween(350),
        label = "mapBackground"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(286.dp)
            .background(mapBackground)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val roadWidth = 19.dp.toPx()
            val roadBorderWidth = 23.dp.toPx()

            fun drawRoad(start: Offset, end: Offset) {
                drawLine(
                    color = RoadEdge,
                    start = start,
                    end = end,
                    strokeWidth = roadBorderWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = RoadColor,
                    start = start,
                    end = end,
                    strokeWidth = roadWidth,
                    cap = StrokeCap.Round
                )
            }

            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        mapBackground,
                        if (trafficMode) Color(0xFFF0E8DE) else Color(0xFFE5EEE8)
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                )
            )

            drawRoundRect(
                color = Color(0xFFD8E8D8),
                topLeft = Offset(size.width * 0.06f, size.height * 0.10f),
                size = Size(size.width * 0.25f, size.height * 0.19f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx())
            )
            drawRoundRect(
                color = Color(0xFFDDE7DA),
                topLeft = Offset(size.width * 0.67f, size.height * 0.50f),
                size = Size(size.width * 0.24f, size.height * 0.22f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx())
            )

            drawRoad(
                Offset(-20.dp.toPx(), size.height * 0.30f),
                Offset(size.width + 20.dp.toPx(), size.height * 0.78f)
            )
            drawRoad(
                Offset(size.width * 0.16f, -10.dp.toPx()),
                Offset(size.width * 0.36f, size.height + 10.dp.toPx())
            )
            drawRoad(
                Offset(size.width * 0.78f, -10.dp.toPx()),
                Offset(size.width * 0.58f, size.height + 10.dp.toPx())
            )
            drawRoad(
                Offset(-10.dp.toPx(), size.height * 0.73f),
                Offset(size.width + 10.dp.toPx(), size.height * 0.22f)
            )

            val smallRoadColor = Color.White.copy(alpha = 0.75f)
            drawLine(
                color = smallRoadColor,
                start = Offset(0f, size.height * 0.12f),
                end = Offset(size.width, size.height * 0.46f),
                strokeWidth = 7.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = smallRoadColor,
                start = Offset(size.width * 0.48f, 0f),
                end = Offset(size.width * 0.94f, size.height),
                strokeWidth = 7.dp.toPx(),
                cap = StrokeCap.Round
            )

            if (trafficMode) {
                drawLine(
                    color = Color(0xFFF0A43A),
                    start = Offset(size.width * 0.54f, size.height * 0.46f),
                    end = Offset(size.width * 0.72f, size.height * 0.55f),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFE65A4F),
                    start = Offset(size.width * 0.72f, size.height * 0.55f),
                    end = Offset(size.width * 0.84f, size.height * 0.62f),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            val route = Path().apply {
                moveTo(size.width * 0.18f, size.height * 0.64f)
                cubicTo(
                    size.width * 0.32f,
                    size.height * 0.35f,
                    size.width * 0.58f,
                    size.height * 0.78f,
                    size.width * 0.84f,
                    size.height * 0.31f
                )
            }

            drawPath(
                path = route,
                color = Color.White,
                style = Stroke(
                    width = 10.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
            drawPath(
                path = route,
                color = DeliveryOrange,
                style = Stroke(
                    width = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            val courier = Offset(size.width * 0.56f, size.height * 0.55f)
            drawCircle(
                color = DeliveryOrange.copy(alpha = 0.18f),
                radius = 23.dp.toPx(),
                center = courier
            )
            drawCircle(
                color = Color.White,
                radius = 15.dp.toPx(),
                center = courier
            )
            drawCircle(
                color = DeliveryOrange,
                radius = 11.dp.toPx(),
                center = courier
            )
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = courier
            )

            val merchant = Offset(size.width * 0.18f, size.height * 0.64f)
            drawCircle(Color.White, 14.dp.toPx(), merchant)
            drawCircle(FreshGreen, 10.dp.toPx(), merchant)
            drawRect(
                color = Color.White,
                topLeft = Offset(
                    merchant.x - 4.dp.toPx(),
                    merchant.y - 3.dp.toPx()
                ),
                size = Size(8.dp.toPx(), 7.dp.toPx())
            )

            val destination = Offset(size.width * 0.84f, size.height * 0.31f)
            drawCircle(Color.White, 15.dp.toPx(), destination)
            drawCircle(Ink, 11.dp.toPx(), destination)

            val homePath = Path().apply {
                moveTo(destination.x - 5.dp.toPx(), destination.y)
                lineTo(destination.x, destination.y - 5.dp.toPx())
                lineTo(destination.x + 5.dp.toPx(), destination.y)
                lineTo(destination.x + 5.dp.toPx(), destination.y + 5.dp.toPx())
                lineTo(destination.x - 5.dp.toPx(), destination.y + 5.dp.toPx())
                close()
            }
            drawPath(homePath, Color.White)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(42.dp)
                    .clickable { }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "‹",
                        color = Ink,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            MapModeControl(
                trafficMode = trafficMode,
                onTrafficModeChange = onTrafficModeChange
            )
        }

        Surface(
            color = Color.White.copy(alpha = 0.94f),
            shape = RoundedCornerShape(8.dp),
            shadowElevation = 3.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(DeliveryOrange, CircleShape)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "骑手距你 2.1 km",
                    color = Ink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MapModeControl(
    trafficMode: Boolean,
    onTrafficModeChange: (Boolean) -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.94f),
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 4.dp
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            MapModeItem(
                text = "路线",
                selected = !trafficMode,
                onClick = { onTrafficModeChange(false) }
            )
            MapModeItem(
                text = "路况",
                selected = trafficMode,
                onClick = { onTrafficModeChange(true) }
            )
        }
    }
}

@Composable
private fun MapModeItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (selected) Ink else Color.Transparent,
        label = "modeBackground"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else SecondaryInk,
        label = "modeContent"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun OrderStatusCard(
    secondsLeft: Int,
    modifier: Modifier = Modifier
) {
    ElevatedTrackingCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(DeliveryOrange, CircleShape)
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
                    text = "骑手正在全力赶来，请保持电话畅通",
                    color = SecondaryInk,
                    fontSize = 13.sp
                )
            }

            Surface(
                color = DeliveryOrangeSoft,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "准时保障",
                    color = DeliveryOrangeDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            AnimatedContent(
                targetState = formatCountdown(secondsLeft),
                label = "countdown"
            ) { countdown ->
                Text(
                    text = countdown,
                    color = DeliveryOrangeDark,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "后预计送达",
                color = SecondaryInk,
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(23.dp))

        OrderProgress(currentStep = 2)
    }
}

@Composable
private fun OrderProgress(currentStep: Int) {
    val steps = listOf("已下单", "商家备餐", "配送中", "已送达")
    val progress by animateFloatAsState(
        targetValue = currentStep / (steps.lastIndex.toFloat()),
        animationSpec = tween(800),
        label = "orderProgress"
    )

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startX = 8.dp.toPx()
                val endX = size.width - 8.dp.toPx()
                val centerY = size.height / 2f
                val trackWidth = 3.dp.toPx()

                drawLine(
                    color = DividerColor,
                    start = Offset(startX, centerY),
                    end = Offset(endX, centerY),
                    strokeWidth = trackWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = DeliveryOrange,
                    start = Offset(startX, centerY),
                    end = Offset(startX + (endX - startX) * progress, centerY),
                    strokeWidth = trackWidth,
                    cap = StrokeCap.Round
                )

                steps.indices.forEach { index ->
                    val x = startX + (endX - startX) * index / steps.lastIndex
                    val completed = index <= currentStep

                    drawCircle(
                        color = if (completed) DeliveryOrange else DividerColor,
                        radius = if (index == currentStep) 8.dp.toPx() else 6.dp.toPx(),
                        center = Offset(x, centerY)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = if (index == currentStep) 3.dp.toPx() else 2.dp.toPx(),
                        center = Offset(x, centerY)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            steps.forEachIndexed { index, label ->
                Text(
                    text = label,
                    color = if (index <= currentStep) Ink else MutedInk,
                    fontSize = 11.sp,
                    fontWeight = if (index == currentStep) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Normal
                    },
                    textAlign = when (index) {
                        0 -> TextAlign.Start
                        steps.lastIndex -> TextAlign.End
                        else -> TextAlign.Center
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CourierCard(
    showTipOptions: Boolean,
    selectedTip: Int,
    onToggleTipOptions: () -> Unit,
    onTipSelected: (Int) -> Unit,
    onContact: () -> Unit,
    onSendTip: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedTrackingCard(
        modifier = modifier.animateContentSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CourierAvatar()

            Spacer(modifier = Modifier.width(13.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "周师傅",
                        color = Ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Surface(
                        color = FreshGreenSoft,
                        shape = RoundedCornerShape(5.dp)
                    ) {
                        Text(
                            text = "专送骑手",
                            color = FreshGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "★",
                        color = RatingGold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "4.9",
                        color = Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "  ·  已完成 2863 单",
                        color = MutedInk,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(17.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onContact,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PageBackground,
                    contentColor = Ink
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Text(
                    text = "☎",
                    fontSize = 15.sp,
                    modifier = Modifier.padding(end = 7.dp)
                )
                Text(
                    text = "联系骑手",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = onToggleTipOptions,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeliveryOrangeSoft,
                    contentColor = DeliveryOrangeDark
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
            ) {
                Text(
                    text = "♡",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(end = 7.dp)
                )
                Text(
                    text = if (showTipOptions) "收起打赏" else "打赏骑手",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        AnimatedVisibility(
            visible = showTipOptions,
            enter = fadeIn() + slideInVertically { -it / 3 },
            exit = fadeOut() + slideOutVertically { -it / 3 }
        ) {
            Column {
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = DividerColor)
                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = "选择打赏金额",
                    color = Ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2, 5, 10, 20).forEach { amount ->
                        TipAmountChip(
                            amount = amount,
                            selected = amount == selectedTip,
                            onClick = { onTipSelected(amount) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onSendTip,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeliveryOrange,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text(
                        text = "确认打赏 ¥$selectedTip",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CourierAvatar() {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFFD06C), DeliveryOrange)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFFFFE0BD),
                radius = size.minDimension * 0.17f,
                center = Offset(size.width / 2f, size.height * 0.37f)
            )
            drawArc(
                color = Color(0xFF2D3439),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(size.width * 0.31f, size.height * 0.18f),
                size = Size(size.width * 0.38f, size.height * 0.29f)
            )
            drawOval(
                color = Color(0xFF3C474E),
                topLeft = Offset(size.width * 0.24f, size.height * 0.58f),
                size = Size(size.width * 0.52f, size.height * 0.38f)
            )
            drawRect(
                color = DeliveryOrangeSoft,
                topLeft = Offset(size.width * 0.45f, size.height * 0.58f),
                size = Size(size.width * 0.10f, size.height * 0.23f)
            )
        }
    }
}

@Composable
private fun TipAmountChip(
    amount: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background by animateColorAsState(
        targetValue = if (selected) DeliveryOrangeSoft else Color.White,
        label = "tipBackground"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) DeliveryOrange else DividerColor,
        label = "tipBorder"
    )

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "¥$amount",
            color = if (selected) DeliveryOrangeDark else Ink,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun OrderDetailsCard(
    foodItems: List<FoodItem>,
    expanded: Boolean,
    onExpandedChange: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedTrackingCard(
        modifier = modifier.animateContentSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = DeliveryOrangeSoft,
                shape = RoundedCornerShape(7.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "店",
                        color = DeliveryOrangeDark,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(11.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "炙味食堂 · 城市广场店",
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "订单号 20240518180326",
                    color = MutedInk,
                    fontSize = 11.sp
                )
            }

            Text(
                text = "共 5 件",
                color = SecondaryInk,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Divider(color = DividerColor)
        Spacer(modifier = Modifier.height(4.dp))

        foodItems.forEachIndexed { index, item ->
            FoodItemRow(item = item)
            if (index != foodItems.lastIndex) {
                Spacer(modifier = Modifier.height(2.dp))
            }
        }

        Spacer(modifier = Modifier.height(13.dp))
        Divider(color = DividerColor)

        AnimatedVisibility(visible = expanded) {
            Column {
                Spacer(modifier = Modifier.height(14.dp))
                FeeRow(label = "商品小计", value = "¥61.70")
                Spacer(modifier = Modifier.height(10.dp))
                FeeRow(label = "包装费", value = "¥3.00")
                Spacer(modifier = Modifier.height(10.dp))
                FeeRow(label = "配送费", value = "¥4.00")
                Spacer(modifier = Modifier.height(10.dp))
                FeeRow(
                    label = "平台红包",
                    value = "-¥8.00",
                    valueColor = PriceRed
                )
                Spacer(modifier = Modifier.height(10.dp))
                FeeRow(
                    label = "商家优惠",
                    value = "-¥5.00",
                    valueColor = PriceRed
                )
                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = DividerColor)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExpandedChange)
                .padding(top = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (expanded) "收起费用明细 ︿" else "展开费用明细 ﹀",
                color = SecondaryInk,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "实付",
                color = SecondaryInk,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "¥55.70",
                color = PriceRed,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FoodItemRow(item: FoodItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FoodThumbnail(palette = item.palette)

        Spacer(modifier = Modifier.width(11.dp))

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
                color = MutedInk,
                fontSize = 11.sp
            )
        }

        Text(
            text = "×${item.quantity}",
            color = SecondaryInk,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 14.dp)
        )

        Text(
            text = String.format(Locale.CHINA, "¥%.2f", item.price),
            color = Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun FoodThumbnail(palette: List<Color>) {
    Canvas(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xFFF2F0EA))
    ) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(palette[2].copy(alpha = 0.35f), Color(0xFFFFF8E8)),
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )

        drawOval(
            color = Color.White.copy(alpha = 0.95f),
            topLeft = Offset(size.width * 0.10f, size.height * 0.28f),
            size = Size(size.width * 0.80f, size.height * 0.54f)
        )
        drawOval(
            color = palette[1],
            topLeft = Offset(size.width * 0.19f, size.height * 0.36f),
            size = Size(size.width * 0.62f, size.height * 0.35f)
        )
        drawCircle(
            color = palette[0],
            radius = size.minDimension * 0.13f,
            center = Offset(size.width * 0.42f, size.height * 0.48f)
        )
        drawCircle(
            color = palette[2],
            radius = size.minDimension * 0.09f,
            center = Offset(size.width * 0.62f, size.height * 0.57f)
        )
        drawLine(
            color = Color.White.copy(alpha = 0.65f),
            start = Offset(size.width * 0.29f, size.height * 0.41f),
            end = Offset(size.width * 0.68f, size.height * 0.64f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun FeeRow(
    label: String,
    value: String,
    valueColor: Color = Ink
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = SecondaryInk,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ElevatedTrackingCard(
    modifier: Modifier = Modifier,
    content: @Composable Column.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(12.dp),
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.06f)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

private fun formatCountdown(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    return String.format(Locale.CHINA, "%02d:%02d", minutes, seconds)
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    backgroundColor = 0xFFF5F6F7
)
@Composable
private fun DeliveryTrackingPreview() {
    DeliveryTrackingApp()
}
```