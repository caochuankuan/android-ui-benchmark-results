## 设计思路

页面采用暖橙色作为品牌主色，搭配浅灰蓝背景与白色圆角卡片，建立清晰的配送场景氛围。顶部地图使用 Compose Canvas 绘制模拟街道、街区、商家与用户位置，并通过贝塞尔曲线展示配送路径，骑手位置带呼吸动画并沿路径轻微移动。状态卡、骑手卡和餐品卡采用统一圆角、阴影与间距规范，倒计时、进度条、打赏、明细展开均使用真实状态驱动。整体通过纵向滚动承载完整信息，并以 Snackbar 提供操作反馈。

```kotlin
package com.example.deliverytracking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

object AppColors {
    val Primary = Color(0xFFFF7A18)
    val PrimaryDark = Color(0xFFE85D00)
    val PrimarySoft = Color(0xFFFFF0E3)
    val Success = Color(0xFF22C55E)
    val Info = Color(0xFF3D6BFF)
    val RouteRemaining = Color(0xFFBFD3FF)
    val ScreenBackground = Color(0xFFF5F6FA)
    val CardBackground = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF1F2329)
    val TextSecondary = Color(0xFF6B7280)
    val TextTertiary = Color(0xFF9CA3AF)
    val Track = Color(0xFFE5E7EB)
    val MapStart = Color(0xFFE9F5E7)
    val MapEnd = Color(0xFFF5F7FA)
    val Street = Color(0xFFE3E7EF)
    val StreetMain = Color(0xFFD7DDE8)
    val Park = Color(0xFFDDEFDF)
    val Water = Color(0xFFDCEBFA)
    val Building = Color(0xFFF4EAD8)
}

private data class FoodItem(
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double,
    val thumbTag: String,
    val thumbColor: Color
)

private val mockFoodItems = listOf(
    FoodItem(
        name = "农家小炒肉",
        spec = "微辣 / 大份",
        quantity = 1,
        price = 28.0,
        thumbTag = "农",
        thumbColor = Color(0xFFFF7A18)
    ),
    FoodItem(
        name = "番茄炒蛋",
        spec = "家常 / 中份",
        quantity = 1,
        price = 18.0,
        thumbTag = "番",
        thumbColor = Color(0xFFF59E0B)
    ),
    FoodItem(
        name = "酸辣土豆丝",
        spec = "酸辣 / 中份",
        quantity = 1,
        price = 16.0,
        thumbTag = "酸",
        thumbColor = Color(0xFF22C55E)
    ),
    FoodItem(
        name = "稻香米饭",
        spec = "约 300g",
        quantity = 1,
        price = 4.0,
        thumbTag = "米",
        thumbColor = Color(0xFF8B5CF6)
    )
)

private fun formatPrice(value: Double): String {
    return String.format(Locale.CHINA, "¥%.2f", value)
}

private fun twoDigits(value: Long): String {
    return String.format(Locale.CHINA, "%02d", value)
}

private fun quadraticBezierPoint(
    start: Offset,
    control: Offset,
    end: Offset,
    t: Float
): Offset {
    val inverse = 1f - t
    return Offset(
        x = inverse * inverse * start.x + 2f * inverse * t * control.x + t * t * end.x,
        y = inverse * inverse * start.y + 2f * inverse * t * control.y + t * t * end.y
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = AppColors.ScreenBackground,
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
            ) {
                DeliveryMapSection(
                    onBack = { showMessage("返回订单列表") },
                    onShare = { showMessage("订单链接已准备分享") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                )

                OrderStatusCard(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            RiderInfoCard(
                onContact = { showMessage("正在为你接通骑手") },
                onReward = { tipped ->
                    if (tipped) {
                        showMessage("打赏已送给骑手，感谢鼓励")
                    } else {
                        showMessage("你已经打赏过该骑手")
                    }
                },
                modifier = Modifier.padding(
                    start = 16.dp,
                    top = 4.dp,
                    end = 16.dp
                )
            )

            MealDetailCard(
                onConfirm = { showMessage("请确认餐品完好后再确认收餐") },
                modifier = Modifier.padding(
                    start = 16.dp,
                    top = 12.dp,
                    end = 16.dp
                )
            )

            Spacer(
                modifier = Modifier
                    .height(24.dp)
                    .navigationBarsPadding()
            )
        }
    }
}

@Composable
private fun DeliveryMapSection(
    onBack: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mapTransition")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    val deliveryProgress by infiniteTransition.animateFloat(
        initialValue = 0.66f,
        targetValue = 0.70f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "deliveryProgress"
    )

    BoxWithConstraints(
        modifier = modifier.background(
            Brush.verticalGradient(
                listOf(AppColors.MapStart, AppColors.MapEnd)
            )
        )
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val startPoint = Offset(widthPx * 0.16f, heightPx * 0.66f)
        val endPoint = Offset(widthPx * 0.84f, heightPx * 0.26f)
        val controlPoint = Offset(widthPx * 0.48f, heightPx * 0.93f)
        val currentPoint = quadraticBezierPoint(
            start = startPoint,
            control = controlPoint,
            end = endPoint,
            t = deliveryProgress
        )

        Canvas(modifier = Modifier.matchParentSize()) {
            for (index in 1..5) {
                val lineY = heightPx * index / 6f
                drawLine(
                    color = AppColors.Street,
                    start = Offset(0f, lineY),
                    end = Offset(widthPx, lineY),
                    strokeWidth = 22f,
                    cap = StrokeCap.Round
                )
            }

            for (index in 1..4) {
                val lineX = widthPx * index / 5f
                drawLine(
                    color = AppColors.Street,
                    start = Offset(lineX, 0f),
                    end = Offset(lineX, heightPx),
                    strokeWidth = 20f,
                    cap = StrokeCap.Round
                )
            }

            val curvedRoadOne = Path().apply {
                moveTo(0f, heightPx * 0.30f)
                cubicTo(
                    widthPx * 0.25f, heightPx * 0.18f,
                    widthPx * 0.55f, heightPx * 0.55f,
                    widthPx, heightPx * 0.42f
                )
            }
            drawPath(
                path = curvedRoadOne,
                color = AppColors.StreetMain,
                style = Stroke(width = 26f, cap = StrokeCap.Round)
            )

            val curvedRoadTwo = Path().apply {
                moveTo(0f, heightPx * 0.88f)
                cubicTo(
                    widthPx * 0.30f, heightPx * 0.72f,
                    widthPx * 0.55f, heightPx * 0.98f,
                    widthPx, heightPx * 0.72f
                )
            }
            drawPath(
                path = curvedRoadTwo,
                color = AppColors.Street,
                style = Stroke(width = 22f, cap = StrokeCap.Round)
            )

            drawRoundRect(
                color = AppColors.Park,
                topLeft = Offset(widthPx * 0.05f, heightPx * 0.08f),
                size = Size(widthPx * 0.23f, heightPx * 0.16f),
                cornerRadius = CornerRadius(30f, 30f)
            )

            drawRoundRect(
                color = AppColors.Building,
                topLeft = Offset(widthPx * 0.56f, heightPx * 0.05f),
                size = Size(widthPx * 0.20f, heightPx * 0.14f),
                cornerRadius = CornerRadius(26f, 26f)
            )

            drawRoundRect(
                color = AppColors.Water,
                topLeft = Offset(widthPx * 0.64f, heightPx * 0.58f),
                size = Size(widthPx * 0.29f, heightPx * 0.26f),
                cornerRadius = CornerRadius(34f, 34f)
            )

            val fullRoutePath = Path().apply {
                moveTo(startPoint.x, startPoint.y)
                quadTo(controlPoint.x, controlPoint.y, endPoint.x, endPoint.y)
            }

            drawPath(
                path = fullRoutePath,
                color = Color.White,
                style = Stroke(width = 18f, cap = StrokeCap.Round)
            )

            drawPath(
                path = fullRoutePath,
                color = AppColors.RouteRemaining,
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )

            val traveledControl = Offset(
                x = startPoint.x + deliveryProgress * (controlPoint.x - startPoint.x),
                y = startPoint.y + deliveryProgress * (controlPoint.y - startPoint.y)
            )

            val traveledPath = Path().apply {
                moveTo(startPoint.x, startPoint.y)
                quadTo(
                    traveledControl.x,
                    traveledControl.y,
                    currentPoint.x,
                    currentPoint.y
                )
            }

            drawPath(
                path = traveledPath,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFFFFA257), AppColors.Primary)
                ),
                style = Stroke(width = 10f, cap = StrokeCap.Round)
            )

            drawCircle(
                color = Color.White,
                radius = 17f,
                center = startPoint
            )
            drawCircle(
                color = AppColors.Primary,
                radius = 10f,
                center = startPoint
            )

            drawCircle(
                color = Color.White,
                radius = 17f,
                center = endPoint
            )
            drawCircle(
                color = AppColors.Success,
                radius = 10f,
                center = endPoint
            )
        }

        MapLabelPill(
            centerX = with(density) { startPoint.x.toDp() },
            centerY = with(density) { startPoint.y.toDp() },
            text = "商家",
            color = AppColors.Primary
        )

        MapLabelPill(
            centerX = with(density) { endPoint.x.toDp() },
            centerY = with(density) { endPoint.y.toDp() },
            text = "收货地",
            color = AppColors.Success
        )

        RiderPositionMarker(
            centerX = with(density) { currentPoint.x.toDp() },
            centerY = with(density) { currentPoint.y.toDp() },
            scale = pulseScale,
            alpha = pulseAlpha
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                TopCircleIcon(
                    icon = Icons.Filled.ArrowBack,
                    contentDescription = "返回"
                )
            }

            IconButton(onClick = onShare) {
                TopCircleIcon(
                    icon = Icons.Filled.Share,
                    contentDescription = "分享订单"
                )
            }
        }
    }
}

@Composable
private fun TopCircleIcon(
    icon: ImageVector,
    contentDescription: String
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = AppColors.TextPrimary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun MapLabelPill(
    centerX: Dp,
    centerY: Dp,
    text: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .offset(x = centerX - 24.dp, y = centerY - 36.dp)
            .height(22.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun RiderPositionMarker(
    centerX: Dp,
    centerY: Dp,
    scale: Float,
    alpha: Float
) {
    Box(
        modifier = Modifier
            .offset(x = centerX - 22.dp, y = centerY - 22.dp)
            .size(44.dp)
            .drawBehind {
                drawCircle(
                    color = AppColors.Primary.copy(alpha = alpha),
                    radius = 22.dp.toPx() * scale
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color.White)
                .padding(3.dp)
                .clip(CircleShape)
                .background(AppColors.Primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "骑",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun OrderStatusCard(modifier: Modifier = Modifier) {
    var remainingSeconds by remember {
        mutableLongStateOf(12L * 60L + 45L)
    }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0L) {
            delay(1000L)
            remainingSeconds -= 1L
        }
    }

    val remainingMinutes = remainingSeconds / 60L
    val remainingSecondValue = remainingSeconds % 60L

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppColors.CardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "骑手配送中",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF3B30))
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "骑手已取餐，正快马加鞭赶来",
                        fontSize = 12.sp,
                        color = AppColors.TextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = twoDigits(remainingMinutes),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.Primary
                        )
                        Text(
                            text = ":" + twoDigits(remainingSecondValue),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.Primary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "预计 14:32 送达",
                        fontSize = 11.sp,
                        color = AppColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            OrderProgress(currentStep = 2)
        }
    }
}

@Composable
private fun OrderProgress(currentStep: Int) {
    val steps = listOf("已下单", "商家备餐", "配送中", "已送达")

    Box(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {
            val dotCenters = Array(4) { index ->
                size.width * (2f * index + 1f) / 8f
            }
            val lineY = 14.dp.toPx()

            for (index in 0 until 3) {
                drawLine(
                    color = if (index < currentStep) {
                        AppColors.Success
                    } else {
                        AppColors.Track
                    },
                    start = Offset(dotCenters[index], lineY),
                    end = Offset(dotCenters[index + 1], lineY),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth()) {
                steps.indices.forEach { index ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when {
                            index < currentStep -> {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(AppColors.Success),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "已完成",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            index == currentStep -> {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(AppColors.Primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }

                            else -> {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(
                                            width = 2.dp,
                                            color = AppColors.Track,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                steps.forEachIndexed { index, title ->
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp,
                        fontWeight = if (index <= currentStep) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        },
                        color = when {
                            index < currentStep -> AppColors.TextPrimary
                            index == currentStep -> AppColors.Primary
                            else -> AppColors.TextTertiary
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RiderInfoCard(
    onContact: () -> Unit,
    onReward: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var hasTipped by remember { mutableStateOf(false) }

    val rewardColor by animateColorAsState(
        targetValue = if (hasTipped) AppColors.Success else AppColors.Primary,
        animationSpec = tween(durationMillis = 220),
        label = "rewardColor"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppColors.CardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFA45C), AppColors.Primary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "王",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "王建国",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        RatingBadge(rating = "4.9")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "同城专送 · 准时率 99%",
                        fontSize = 12.sp,
                        color = AppColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onContact,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Primary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "联系骑手",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "联系骑手",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (!hasTipped) {
                            hasTipped = true
                            onReward(true)
                        } else {
                            onReward(false)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = rewardColor
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = rewardColor
                    )
                ) {
                    Text(
                        text = if (hasTipped) "已打赏" else "打赏",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingBadge(rating: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(AppColors.PrimarySoft)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "服务评分",
                tint = AppColors.Primary,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = rating,
                fontSize = 10.sp,
                color = AppColors.Primary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MealDetailCard(
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expenseExpanded by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expenseExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "expenseArrow"
    )

    val subtotal = mockFoodItems.sumOf { it.price }
    val packingFee = 2.0
    val deliveryFee = 5.0
    val discount = 8.0
    val totalPrice = subtotal + packingFee + deliveryFee - discount

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = AppColors.CardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFB06A), AppColors.Primary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "湘",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "湘味小厨（中关村店）",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "商家已出餐 · 打包完成",
                        fontSize = 11.sp,
                        color = AppColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            mockFoodItems.forEach { item ->
                FoodItemRow(item = item)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AppColors.Track)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expenseExpanded = !expenseExpanded }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "配送费",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatPrice(deliveryFee),
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = if (expenseExpanded) "收起明细" else "展开明细",
                    fontSize = 12.sp,
                    color = AppColors.Primary,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "展开费用明细",
                    tint = AppColors.Primary,
                    modifier = Modifier
                        .size(18.dp)
                        .rotate(arrowRotation)
                )
            }

            AnimatedVisibility(
                visible = expenseExpanded,
                enter = expandIn(animationSpec = tween(220)) + fadeIn(animationSpec = tween(220)),
                exit = shrinkOut(animationSpec = tween(220)) + fadeOut(animationSpec = tween(220))
            ) {
                Column {
                    FeeRow(
                        label = "商品小计",
                        value = formatPrice(subtotal)
                    )
                    FeeRow(
                        label = "打包费",
                        value = formatPrice(packingFee)
                    )
                    FeeRow(
                        label = "配送费",
                        value = formatPrice(deliveryFee)
                    )
                    FeeRow(
                        label = "新人立减",
                        value = "-" + formatPrice(discount),
                        valueColor = AppColors.Success
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "实付金额",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "¥",
                        fontSize = 14.sp,
                        color = AppColors.Primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                    Text(
                        text = formatPrice(totalPrice).removePrefix("¥"),
                        fontSize = 26.sp,
                        color = AppColors.Primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.Primary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "确认收餐",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun FoodItemRow(item: FoodItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            item.thumbColor.copy(alpha = 0.82f),
                            item.thumbColor
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.thumbTag,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.spec,
                fontSize = 11.sp,
                color = AppColors.TextTertiary
            )
        }

        Text(
            text = "x${item.quantity}",
            fontSize = 12.sp,
            color = AppColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(28.dp)
        )

        Text(
            text = formatPrice(item.price),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.width(58.dp)
        )
    }
}

@Composable
private fun FeeRow(
    label: String,
    value: String,
    valueColor: Color = AppColors.TextSecondary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = AppColors.TextSecondary
        )
        Text(
            text = value,
            fontSize = 12.sp,
            color = valueColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun TrackingScreenPreview() {
    MaterialTheme {
        TrackingScreen()
    }
}
```