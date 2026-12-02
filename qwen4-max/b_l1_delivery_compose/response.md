## 设计思路

页面采用「暖橙 + 冷灰蓝」的外卖行业经典配色：主色 `#FF6B35` 传递速度与食欲感，页面底色 `#F5F6FA` 衬托白色圆角卡片（统一 20dp 圆角、16dp 页边距、卡片内 16dp 留白），形成清晰的视觉层级。顶部地图用 Canvas 手绘街道网格、公园水系与三次贝塞尔配送路径，骑手标记沿路径无限循环移动并带呼吸光圈，营造"实时感"；状态卡片以负偏移叠压地图下缘，制造空间纵深。核心交互全部由真实状态驱动：倒计时每秒递减、4 段进度条可点击"演示"按钮流转并带补间动画、打赏金额选择展开/收起、号码保护开关、费用明细展开收起（箭头旋转 + 高度动画），操作均通过 Snackbar 给予即时反馈。

## 完整代码

```kotlin
package com.example.deliverytracking

import android.graphics.Path
import android.graphics.PathMeasure
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/* ========================= 配色规范 ========================= */

private val OrangePrimary = Color(0xFFFF6B35)
private val OrangeDeep = Color(0xFFE8541E)
private val OrangeLight = Color(0xFFFFF1EA)
private val BgPage = Color(0xFFF5F6FA)
private val CardWhite = Color(0xFFFFFFFF)
private val TextPrimary = Color(0xFF1F2430)
private val TextSecondary = Color(0xFF7A8194)
private val TextTertiary = Color(0xFFADB3C2)
private val GreenSuccess = Color(0xFF2BB673)
private val GoldStar = Color(0xFFFFB300)
private val DividerColor = Color(0xFFF0F1F5)
private val ChipBg = Color(0xFFF3F4F8)

private val MapBgTop = Color(0xFFE9F2EA)
private val MapBgBottom = Color(0xFFE2ECF3)
private val MapStreet = Color(0xFFFFFFFF)
private val MapStreetBorder = Color(0xFFD5DEE3)
private val MapPark = Color(0xFFCFE6C8)
private val MapWater = Color(0xFFBFDCEC)
private val MapBuilding = Color(0xFFDCE4EC)
private val RouteGray = Color(0xFFC3CBD6)

/* ========================= Mock 数据 ========================= */

private data class Dish(
    val name: String,
    val spec: String,
    val count: Int,
    val price: Double,
    val emoji: String,
    val thumbBg: Color
)

private data class FeeItem(
    val label: String,
    val amount: Double,
    val isDiscount: Boolean = false
)

private val mockDishes = listOf(
    Dish("招牌辣子鸡", "大份 / 微辣", 1, 38.0, "🍗", Color(0xFFFFE8DC)),
    Dish("麻婆豆腐", "中份 / 标准辣", 1, 18.0, "🍲", Color(0xFFFFF3D6)),
    Dish("干煸四季豆", "标准份 / 少油", 1, 22.0, "🥬", Color(0xFFE3F4E1)),
    Dish("五常米饭", "标准碗", 2, 3.0, "🍚", Color(0xFFE8EEFB))
)

private val mockFees = listOf(
    FeeItem("餐品小计", 84.0),
    FeeItem("包装费", 4.0),
    FeeItem("配送费", 3.0),
    FeeItem("满减优惠", -8.0, isDiscount = true),
    FeeItem("新人红包", -4.0, isDiscount = true)
)

private val stepNames = listOf("已下单", "商家备餐", "配送中", "已送达")
private val stepTimes = listOf("12:02", "12:16", "12:21", "约12:39")
private val tipAmounts = listOf(2, 5, 8, 10)

/* ========================= 主题 ========================= */

@Composable
private fun DeliveryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = OrangePrimary,
            onPrimary = Color.White,
            background = BgPage,
            surface = CardWhite,
            onSurface = TextPrimary
        ),
        content = content
    )
}

/* ========================= 主页面 ========================= */

@Composable
fun DeliveryTrackingScreen() {
    DeliveryTheme {
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val showSnack: (String) -> Unit = { msg ->
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }

        var currentStep by remember { mutableStateOf(2) }
        var remainingSeconds by remember { mutableStateOf(18 * 60 + 42) }

        LaunchedEffect(currentStep) {
            if (currentStep == 2) {
                while (remainingSeconds > 0) {
                    delay(1000L)
                    remainingSeconds -= 1
                }
            }
        }

        Scaffold(
            containerColor = BgPage,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = TextPrimary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            bottomBar = {
                BottomActionBar(
                    onAfterSale = { showSnack("已为您打开售后申请通道") },
                    onUrge = { showSnack("已通知骑手优先配送 🚀") }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                MapSection(
                    onBack = { showSnack("返回订单列表") },
                    onMore = { showSnack("更多操作：分享订单 / 投诉建议") }
                )
                StatusCard(
                    currentStep = currentStep,
                    remainingSeconds = remainingSeconds,
                    onAdvance = {
                        currentStep = (currentStep + 1) % 4
                        showSnack("状态已流转：${stepNames[currentStep]}")
                    },
                    modifier = Modifier
                        .offset(y = (-24).dp)
                        .padding(horizontal = 16.dp)
                )
                RiderCard(
                    showSnack = showSnack,
                    modifier = Modifier
                        .offset(y = (-12).dp)
                        .padding(horizontal = 16.dp)
                )
                OrderCard(modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/* ========================= 地图区域 ========================= */

private fun cubicPoint(p0: Float, p1: Float, p2: Float, p3: Float, t: Float): Float {
    val u = 1f - t
    return u * u * u * p0 + 3f * u * u * t * p1 + 3f * u * t * t * p2 + t * t * t * p3
}

@Composable
private fun MapSection(onBack: () -> Unit, onMore: () -> Unit) {
    val startFx = 0.16f; val startFy = 0.78f
    val c1Fx = 0.28f; val c1Fy = 0.30f
    val c2Fx = 0.55f; val c2Fy = 0.18f
    val endFx = 0.80f; val endFy = 0.30f

    val infinite = rememberInfiniteTransition(label = "map")
    val riderT by infinite.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "riderT"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
    ) {
        val mapW: Dp = maxWidth
        val mapH: Dp = maxHeight

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(listOf(MapBgTop, MapBgBottom)),
                size = size
            )
            drawOval(
                color = MapWater,
                topLeft = Offset(-0.10f * w, -0.16f * h),
                size = Size(0.42f * w, 0.36f * h)
            )
            drawRoundRect(
                color = MapPark,
                topLeft = Offset(0.60f * w, 0.56f * h),
                size = Size(0.34f * w, 0.32f * h),
                cornerRadius = CornerRadius(18.dp.toPx())
            )
            val buildings = listOf(
                Offset(0.05f * w, 0.30f * h) to Size(0.12f * w, 0.12f * h),
                Offset(0.32f * w, 0.58f * h) to Size(0.14f * w, 0.14f * h),
                Offset(0.62f * w, 0.06f * h) to Size(0.12f * w, 0.10f * h),
                Offset(0.08f * w, 0.86f * h) to Size(0.10f * w, 0.08f * h)
            )
            buildings.forEach { (pos, sz) ->
                drawRoundRect(
                    color = MapBuilding,
                    topLeft = pos,
                    size = sz,
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
            }

            val mainStreet = 9.dp.toPx()
            val minorStreet = 4.dp.toPx()
            val hYs = listOf(0.24f, 0.52f, 0.82f)
            val vXs = listOf(0.26f, 0.56f, 0.86f)
            hYs.forEach { fy ->
                drawLine(
                    color = MapStreetBorder,
                    start = Offset(0f, fy * h),
                    end = Offset(w, fy * h),
                    strokeWidth = mainStreet + 3.dp.toPx()
                )
                drawLine(
                    color = MapStreet,
                    start = Offset(0f, fy * h),
                    end = Offset(w, fy * h),
                    strokeWidth = mainStreet
                )
            }
            vXs.forEach { fx ->
                drawLine(
                    color = MapStreetBorder,
                    start = Offset(fx * w, 0f),
                    end = Offset(fx * w, h),
                    strokeWidth = mainStreet + 3.dp.toPx()
                )
                drawLine(
                    color = MapStreet,
                    start = Offset(fx * w, 0f),
                    end = Offset(fx * w, h),
                    strokeWidth = mainStreet
                )
            }
            drawLine(
                color = MapStreet.copy(alpha = 0.8f),
                start = Offset(0f, 0.38f * h),
                end = Offset(w, 0.38f * h),
                strokeWidth = minorStreet
            )
            drawLine(
                color = MapStreet.copy(alpha = 0.8f),
                start = Offset(0.42f * w, 0f),
                end = Offset(0.42f * w, h),
                strokeWidth = minorStreet
            )

            val routePath = Path().apply {
                moveTo(startFx * w, startFy * h)
                cubicTo(
                    c1Fx * w, c1Fy * h,
                    c2Fx * w, c2Fy * h,
                    endFx * w, endFy * h
                )
            }
            drawPath(
                path = routePath.asComposePath(),
                color = RouteGray,
                style = Stroke(
                    width = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(
                        floatArrayOf(12f, 10f), 0f
                    )
                )
            )
            val measure = PathMeasure(routePath, false)
            val traveled = Path()
            measure.getSegment(0f, measure.length * riderT, traveled, true)
            drawPath(
                path = traveled.asComposePath(),
                color = OrangePrimary,
                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = OrangePrimary.copy(alpha = 0.14f),
                radius = 26.dp.toPx(),
                center = Offset(endFx * w, endFy * h)
            )
        }

        MapMarker(
            emoji = "🏪",
            label = "商家",
            badgeBg = CardWhite,
            modifier = Modifier.offset(
                x = mapW * startFx - 18.dp,
                y = mapH * startFy - 18.dp
            )
        )
        MapMarker(
            emoji = "🏠",
            label = "我",
            badgeBg = OrangePrimary,
            modifier = Modifier.offset(
                x = mapW * endFx - 18.dp,
                y = mapH * endFy - 18.dp
            )
        )

        val riderFx = cubicPoint(startFx, c1Fx, c2Fx, endFx, riderT)
        val riderFy = cubicPoint(startFy, c1Fy, c2Fy, endFy, riderT)
        Box(
            modifier = Modifier.offset(
                x = mapW * riderFx - 28.dp,
                y = mapH * riderFy - 28.dp
            ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size((32 + 26 * pulse).dp)
                    .clip(CircleShape)
                    .background(OrangePrimary.copy(alpha = 0.35f * (1f - pulse)))
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(CardWhite),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🛵", fontSize = 17.sp)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MapCircleButton(text = null, onBack = true, onClick = onBack)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "订单实时追踪",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.weight(1f))
            MapCircleButton(text = null, onBack = false, onClick = onMore)
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = CardWhite,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 62.dp, end = 14.dp)
        ) {
            Text(
                text = "🛵 距您 1.2 km · 约18分钟",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun MapCircleButton(text: String?, onBack: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(CardWhite)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (text != null) {
            Text(text = text, fontSize = 14.sp)
        } else {
            Icon(
                imageVector = if (onBack) Icons.Default.ArrowBack else Icons.Default.MoreVert,
                contentDescription = if (onBack) "返回" else "更多",
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MapMarker(emoji: String, label: String, badgeBg: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .shadow(5.dp, CircleShape)
                .clip(CircleShape)
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 17.sp)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Surface(shape = RoundedCornerShape(50), color = CardWhite.copy(alpha = 0.92f)) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
    }
}

/* ========================= 状态卡片 ========================= */

@Composable
private fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

@Composable
private fun StatusCard(
    currentStep: Int,
    remainingSeconds: Int,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusTitle = when (currentStep) {
        0 -> "等待商家接单"
        1 -> "商家备餐中"
        2 -> "骑手配送中"
        else -> "订单已送达"
    }
    val statusSub = when (currentStep) {
        0 -> "已通知商家，请耐心等待接单"
        1 -> "商家正在精心制作您的餐品"
        2 -> "骑手正在飞速赶来，请保持手机畅通"
        else -> "感谢您的耐心等待，祝您用餐愉快"
    }
    val animatedProgress by animateFloatAsState(
        targetValue = currentStep.toFloat(),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "stepProgress"
    )

    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = statusTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OrangeLight,
                        modifier = Modifier.clickable { onAdvance() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "模拟状态流转",
                                tint = OrangePrimary,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "演示",
                                fontSize = 10.sp,
                                color = OrangePrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = statusSub, fontSize = 12.sp, color = TextSecondary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (currentStep == 3) "送达状态" else "预计送达倒计时",
                    fontSize = 11.sp,
                    color = TextTertiary
                )
                Spacer(modifier = Modifier.height(2.dp))
                if (currentStep == 3) {
                    Text(
                        text = "已送达 🎉",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenSuccess
                    )
                } else {
                    val mm = remainingSeconds / 60
                    val ss = remainingSeconds % 60
                    Text(
                        text = String.format("%02d:%02d", mm, ss),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = OrangeDeep
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        ProgressStepper(progress = animatedProgress, currentStep = currentStep)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            stepNames.forEachIndexed { index, name ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = name,
                        fontSize = 11.sp,
                        fontWeight = if (index == currentStep) FontWeight.Bold else FontWeight.Normal,
                        color = when {
                            index == currentStep -> OrangeDeep
                            index < currentStep -> TextPrimary
                            else -> TextTertiary
                        },
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stepTimes[index],
                        fontSize = 9.sp,
                        color = TextTertiary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressStepper(progress: Float, currentStep: Int) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val w = size.width
        val cy = size.height / 2f
        val nodeXs = List(4) { i -> w * (2 * i + 1) / 8f }
        val lineStart = nodeXs.first()
        val lineEnd = nodeXs.last()
        val nodeR = 7.dp.toPx()

        drawLine(
            color = DividerColor,
            start = Offset(lineStart, cy),
            end = Offset(lineEnd, cy),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        val fillEnd = lineStart + (lineEnd - lineStart) * (progress / 3f).coerceIn(0f, 1f)
        if (fillEnd > lineStart) {
            drawLine(
                color = OrangePrimary,
                start = Offset(lineStart, cy),
                end = Offset(fillEnd, cy),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        nodeXs.forEachIndexed { i, x ->
            when {
                i < currentStep -> {
                    drawCircle(color = OrangePrimary, radius = nodeR, center = Offset(x, cy))
                    val s = 2.6.dp.toPx()
                    val check = androidx.compose.ui.graphics.Path().apply {
                        moveTo(x - s, cy)
                        lineTo(x - s * 0.3f, cy + s * 0.8f)
                        lineTo(x + s, cy - s * 0.8f)
                    }
                    drawPath(
                        path = check,
                        color = Color.White,
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                i == currentStep -> {
                    drawCircle(
                        color = OrangePrimary.copy(alpha = 0.18f),
                        radius = nodeR + 4.dp.toPx(),
                        center = Offset(x, cy)
                    )
                    drawCircle(color = OrangePrimary, radius = nodeR, center = Offset(x, cy))
                    drawCircle(color = Color.White, radius = 2.6.dp.toPx(), center = Offset(x, cy))
                }
                else -> {
                    drawCircle(color = CardWhite, radius = nodeR, center = Offset(x, cy))
                    drawCircle(
                        color = RouteGray,
                        radius = nodeR - 1.dp.toPx(),
                        center = Offset(x, cy),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
            }
        }
    }
}

/* ========================= 骑手卡片 ========================= */

@Composable
private fun RiderCard(showSnack: (String) -> Unit, modifier: Modifier = Modifier) {
    var privacyOn by remember { mutableStateOf(true) }
    var tipExpanded by remember { mutableStateOf(false) }
    var selectedTip by remember { mutableStateOf(5) }

    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFFFFB88C), OrangePrimary))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🧑‍✈️", fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "王建国",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFFFFF6E0)) {
                        Text(
                            text = "金牌骑手",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFB8860B),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "评分",
                        tint = GoldStar,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "4.9 分",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "本月配送 2860 单", fontSize = 11.sp, color = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { showSnack("正在通过虚拟号码联系骑手…") },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OrangePrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = "联系骑手",
                    tint = OrangePrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "联系骑手", fontSize = 13.sp, color = OrangePrimary)
            }
            Button(
                onClick = { tipExpanded = !tipExpanded },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangePrimary,
                    contentColor = Color.White
                )
            ) {
                Text(text = "🧧", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (tipExpanded) "收起打赏" else "打赏骑手", fontSize = 13.sp)
            }
        }

        AnimatedVisibility(
            visible = tipExpanded,
            enter = expandVertically(tween(300)) + fadeIn(tween(300)),
            exit = shrinkVertically(tween(250)) + fadeOut(tween(200))
        ) {
            Column {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tipAmounts.forEach { amount ->
                        val selected = selectedTip == amount
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) OrangeLight else ChipBg,
                            border = BorderStroke(
                                1.dp,
                                if (selected) OrangePrimary else Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTip = amount }
                        ) {
                            Text(
                                text = "¥$amount",
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) OrangeDeep else TextSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        showSnack("已打赏 ¥$selectedTip，感谢您的心意 ❤️")
                        tipExpanded = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeDeep,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "确认打赏 ¥$selectedTip", fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Divider(color = DividerColor, thickness = 1.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "号码隐私保护",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text(
                    text = "开启后骑手仅可通过虚拟号码联系您",
                    fontSize = 10.sp,
                    color = TextTertiary
                )
            }
            Switch(
                checked = privacyOn,
                onCheckedChange = {
                    privacyOn = it
                    showSnack(if (it) "已开启号码隐私保护 🔒" else "已关闭号码隐私保护")
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = OrangePrimary,
                    checkedThumbColor = Color.White
                )
            )
        }
    }
}

/* ========================= 餐品与费用卡片 ========================= */

@Composable
private fun OrderCard(modifier: Modifier = Modifier) {
    var feeExpanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (feeExpanded) 180f else 0f,
        animationSpec = tween(300),
        label = "arrow"
    )
    val dishTotal = mockDishes.sumOf { it.price * it.count }
    val feeTotal = mockFees.sumOf { it.amount }

    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "🏪", fontSize = 18.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "老王川湘菜馆（科技园店）",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "进入店铺",
                tint = TextTertiary,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))

        mockDishes.forEachIndexed { index, dish ->
            DishRow(dish)
            if (index != mockDishes.lastIndex) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Divider(color = DividerColor, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "配送费", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "¥3.00", fontSize = 12.sp, color = TextPrimary)
            Spacer(modifier = Modifier.weight(1f))
            Text(text = "实付", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = String.format("¥%.2f", feeTotal),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OrangeDeep
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { feeExpanded = !feeExpanded }
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (feeExpanded) "收起费用明细" else "展开费用明细",
                fontSize = 12.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "展开或收起",
                tint = TextSecondary,
                modifier = Modifier
                    .size(16.dp)
                    .rotate(arrowRotation)
            )
        }

        AnimatedVisibility(
            visible = feeExpanded,
            enter = expandVertically(tween(320)) + fadeIn(tween(320)),
            exit = shrinkVertically(tween(260)) + fadeOut(tween(200))
        ) {
            Column {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BgPage,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        mockFees.forEach { fee ->
                            FeeRow(fee)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        Divider(color = DividerColor, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "实付款",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = String.format("¥%.2f", feeTotal),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = OrangeDeep
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = String.format("餐品共 %d 件，合计 ¥%.2f", mockDishes.sumOf { it.count }, dishTotal),
                            fontSize = 10.sp,
                            color = TextTertiary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(shape = RoundedCornerShape(10.dp), color = OrangeLight) {
            Text(
                text = "📝 备注：不要香菜，放前台即可",
                fontSize = 11.sp,
                color = OrangeDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun DishRow(dish: Dish) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(dish.thumbBg),
            contentAlignment = Alignment.Center
        ) {
            Text(text = dish.emoji, fontSize = 22.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dish.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = dish.spec, fontSize = 11.sp, color = TextTertiary)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = String.format("¥%.2f", dish.price),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = "x${dish.count}", fontSize = 11.sp, color = TextTertiary)
        }
    }
}

@Composable
private fun FeeRow(fee: FeeItem) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = fee.label, fontSize = 12.sp, color = TextSecondary)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = if (fee.isDiscount) String.format("-¥%.2f", -fee.amount)
            else String.format("¥%.2f", fee.amount),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (fee.isDiscount) GreenSuccess else TextPrimary
        )
    }
}

/* ========================= 底部操作栏 ========================= */

@Composable
private fun BottomActionBar(onAfterSale: () -> Unit, onUrge: () -> Unit) {
    Surface(color = CardWhite, shadowElevation = 12.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onAfterSale,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RouteGray)
            ) {
                Text(text = "申请售后", fontSize = 14.sp, color = TextSecondary)
            }
            Button(
                onClick = onUrge,
                modifier = Modifier
                    .weight(1.4f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangePrimary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "⚡ 一键催单",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/* ========================= 预览 ========================= */

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DeliveryTrackingPreview() {
    DeliveryTrackingScreen()
}
```

**实现要点说明**：地图骑手沿三次贝塞尔曲线以 `PathMeasure.getSegment` 实时截取已行驶路径（橙色实线）与剩余路径（灰色虚线），骑手标记坐标用同一贝塞尔公式计算保证与路径严格贴合；倒计时由 `LaunchedEffect + delay` 驱动，点击状态卡「演示」按钮可循环流转 4 段进度并触发 800ms 补间动画；打赏面板、费用明细均使用 `AnimatedVisibility` 高度过渡，箭头旋转、开关、金额选中态全部为真实 `mutableStateOf` 状态响应。