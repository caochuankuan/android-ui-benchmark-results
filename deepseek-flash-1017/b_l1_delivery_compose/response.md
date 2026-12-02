## 设计思路

整体采用“暖橙主色 + 奶油底色 + 薄荷点缀”的配色，橙色承载品牌与高亮信息，薄荷绿只留给成功/位置锚点，形成清晰的色彩语义层级。地图区域用渐变底 + 手工绘制的街道网格 + 二次贝塞尔弧线路径来模拟实时配送底图，骑手标记沿曲线做循环位移动画，让占位图也具备“活着”的感觉。信息卡片按“状态 → 骑手 → 餐品”由急到缓排列，统一 24dp 圆角、18dp 内边距与分层柔和阴影，让状态卡与地图边缘产生轻微叠压以制造深度。交互上用 `remember/mutableStateOf` 驱动倒计时、费用展开收起、打赏累积与底部浮层提示，配合 `AnimatedVisibility`、`animateFloatAsState` 和按压缩放反馈，让每一次点击都有即时的视觉回应。

```kotlin
package com.example.foodtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

/* ------------------------------------------------------------------ */
/*  配色常量                                                            */
/* ------------------------------------------------------------------ */

private object AppColors {
    val Orange = Color(0xFFFF7A45)
    val OrangeDeep = Color(0xFFE8582A)
    val Amber = Color(0xFFFFB020)
    val Mint = Color(0xFF25C48C)
    val Ink = Color(0xFF1C1B22)
    val InkSoft = Color(0xFF7A7887)
    val InkFaint = Color(0xFFB4B1BE)
    val Bg = Color(0xFFF7F5F2)
    val Line = Color(0xFFEDE9E3)
    val ChipBg = Color(0xFFFFF1EA)
}

/* ------------------------------------------------------------------ */
/*  Mock 数据                                                           */
/* ------------------------------------------------------------------ */

private data class OrderItem(
    val emoji: String,
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double,
    val gradient: List<Color>
)

private fun money(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format(Locale.CHINA, "%.1f", value)
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val safe = if (totalSeconds < 0) 0 else totalSeconds
    val minutes = safe / 60
    val seconds = safe % 60
    return minutes.toString().padStart(2, '0') + ":" + seconds.toString().padStart(2, '0')
}

private fun quadraticPoint(p0: Offset, p1: Offset, p2: Offset, t: Float): Offset {
    val u = 1f - t
    return Offset(
        u * u * p0.x + 2f * u * t * p1.x + t * t * p2.x,
        u * u * p0.y + 2f * u * t * p1.y + t * t * p2.y
    )
}

private fun DrawScope.drawLabelChip(
    textMeasurer: TextMeasurer,
    text: String,
    anchor: Offset,
    fg: Color
) {
    val layout = textMeasurer.measure(
        text = text,
        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fg)
    )
    val paddingH = 8.dp.toPx()
    val paddingV = 4.dp.toPx()
    val chipWidth = layout.size.width + paddingH * 2
    val chipHeight = layout.size.height + paddingV * 2
    val minLeft = 4.dp.toPx()
    val maxLeft = (size.width - chipWidth - 4.dp.toPx()).coerceAtLeast(minLeft)
    val left = (anchor.x - chipWidth / 2f).coerceIn(minLeft, maxLeft)
    val top = anchor.y - chipHeight
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(left, top),
        size = Size(chipWidth, chipHeight),
        cornerRadius = CornerRadius(chipHeight / 2f, chipHeight / 2f)
    )
    drawRoundRect(
        color = fg.copy(alpha = 0.18f),
        topLeft = Offset(left, top),
        size = Size(chipWidth, chipHeight),
        cornerRadius = CornerRadius(chipHeight / 2f, chipHeight / 2f),
        style = Stroke(width = 1.dp.toPx())
    )
    drawText(
        textLayoutResult = layout,
        topLeft = Offset(left + paddingH, top + paddingV)
    )
}

/* ------------------------------------------------------------------ */
/*  主页面                                                              */
/* ------------------------------------------------------------------ */

@Composable
fun OrderTrackingScreen(modifier: Modifier = Modifier) {
    var remainingSeconds by remember { mutableStateOf(12 * 60 + 34) }
    var expandedFees by remember { mutableStateOf(false) }
    var tipAmount by remember { mutableStateOf(0) }
    var toastText by remember { mutableStateOf<String?>(null) }
    var toastId by remember { mutableStateOf(0) }

    val showToast: (String) -> Unit = { message ->
        toastText = message
        toastId += 1
    }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
        }
    }

    LaunchedEffect(toastId) {
        if (toastText != null) {
            delay(1800)
            toastText = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                DeliveryMap(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                )
                MapTopBar(onBack = { showToast("已返回上一页") })
            }

            Column(
                modifier = Modifier
                    .offset(y = (-28).dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StatusCard(remainingSeconds = remainingSeconds)

                RiderCard(
                    tipAmount = tipAmount,
                    onCall = { showToast("正在呼叫 李师傅 158****6821") },
                    onTip = {
                        tipAmount += 2
                        showToast("已打赏 ¥$tipAmount，感谢骑手辛苦配送")
                    }
                )

                OrderItemsCard(
                    expanded = expandedFees,
                    onToggleExpanded = { expandedFees = !expandedFees }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(72.dp))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = toastText != null,
                enter = fadeIn(animationSpec = tween(180)) +
                    slideInVertically(animationSpec = tween(220)) { fullHeight -> fullHeight },
                exit = fadeOut(animationSpec = tween(150)) +
                    slideOutVertically(animationSpec = tween(180)) { fullHeight -> fullHeight }
            ) {
                Box(
                    modifier = Modifier
                        .shadow(12.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.Ink)
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = toastText ?: "",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/*  地图占位区                                                          */
/* ------------------------------------------------------------------ */

@Composable
private fun MapTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "返回",
                tint = AppColors.Ink,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Row(
            modifier = Modifier
                .shadow(6.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(AppColors.Mint)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "订单追踪 · #8421",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.Ink
            )
        }
    }
}

@Composable
private fun DeliveryMap(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "riderTransition")
    val riderProgress by infiniteTransition.animateFloat(
        initialValue = 0.30f,
        targetValue = 0.74f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "riderProgress"
    )
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFE9F1EC), Color(0xFFF6F1E8), Color(0xFFFBF4EC)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        drawRoundRect(
            color = Color(0xFFDDECDD),
            topLeft = Offset(w * 0.58f, h * 0.05f),
            size = Size(w * 0.3f, h * 0.26f),
            cornerRadius = CornerRadius(20f, 20f)
        )
        drawRoundRect(
            color = Color(0xFFF2ECE2),
            topLeft = Offset(w * 0.06f, h * 0.36f),
            size = Size(w * 0.28f, h * 0.3f),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = Color(0xFFEFE9DE),
            topLeft = Offset(w * 0.62f, h * 0.62f),
            size = Size(w * 0.26f, h * 0.26f),
            cornerRadius = CornerRadius(18f, 18f)
        )

        val mainRoadWidth = 24.dp.toPx()
        val subRoadWidth = 13.dp.toPx()
        val roadBody = Color.White
        val roadEdge = Color(0xFFEDE4D8)

        val horizontalMain = listOf(0.24f, 0.56f, 0.86f)
        horizontalMain.forEach { fraction ->
            drawLine(
                color = roadEdge,
                start = Offset(0f, h * fraction),
                end = Offset(w, h * fraction),
                strokeWidth = mainRoadWidth + 6.dp.toPx(),
                cap = StrokeCap.Butt
            )
            drawLine(
                color = roadBody,
                start = Offset(0f, h * fraction),
                end = Offset(w, h * fraction),
                strokeWidth = mainRoadWidth,
                cap = StrokeCap.Butt
            )
        }

        val verticalMain = listOf(0.22f, 0.55f, 0.88f)
        verticalMain.forEach { fraction ->
            drawLine(
                color = roadEdge,
                start = Offset(w * fraction, 0f),
                end = Offset(w * fraction, h),
                strokeWidth = mainRoadWidth + 6.dp.toPx(),
                cap = StrokeCap.Butt
            )
            drawLine(
                color = roadBody,
                start = Offset(w * fraction, 0f),
                end = Offset(w * fraction, h),
                strokeWidth = mainRoadWidth,
                cap = StrokeCap.Butt
            )
        }

        drawLine(
            color = roadBody,
            start = Offset(0f, h * 0.40f),
            end = Offset(w, h * 0.40f),
            strokeWidth = subRoadWidth,
            cap = StrokeCap.Butt
        )
        drawLine(
            color = roadBody,
            start = Offset(w * 0.40f, 0f),
            end = Offset(w * 0.40f, h),
            strokeWidth = subRoadWidth,
            cap = StrokeCap.Butt
        )

        val startPoint = Offset(w * 0.16f, h * 0.72f)
        val controlPoint = Offset(w * 0.50f, h * 0.02f)
        val endPoint = Offset(w * 0.85f, h * 0.30f)

        val routePath = Path().apply {
            moveTo(startPoint.x, startPoint.y)
            quadraticBezierTo(controlPoint.x, controlPoint.y, endPoint.x, endPoint.y)
        }

        drawPath(
            path = routePath,
            color = AppColors.Orange.copy(alpha = 0.15f),
            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = routePath,
            color = AppColors.Orange.copy(alpha = 0.30f),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = routePath,
            color = AppColors.Orange,
            style = Stroke(
                width = 4.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
            )
        )

        // 商家起点
        val markerRadius = 13.dp.toPx()
        drawCircle(
            color = AppColors.Orange.copy(alpha = 0.18f),
            radius = markerRadius + 8.dp.toPx(),
            center = startPoint
        )
        drawCircle(color = Color.White, radius = markerRadius, center = startPoint)
        drawCircle(
            color = AppColors.Orange,
            radius = markerRadius * 0.52f,
            center = startPoint
        )

        // 用户终点
        drawCircle(
            color = AppColors.Mint.copy(alpha = 0.18f),
            radius = markerRadius + 8.dp.toPx(),
            center = endPoint
        )
        drawCircle(color = Color.White, radius = markerRadius, center = endPoint)
        drawCircle(
            brush = Brush.linearGradient(listOf(AppColors.Mint, Color(0xFF12A874))),
            radius = markerRadius * 0.52f,
            center = endPoint
        )

        // 骑手当前位置
        val riderPoint = quadraticPoint(startPoint, controlPoint, endPoint, riderProgress)
        drawCircle(
            color = AppColors.Orange.copy(alpha = 0.20f),
            radius = 21.dp.toPx(),
            center = riderPoint
        )
        drawCircle(color = Color.White, radius = 13.dp.toPx(), center = riderPoint)
        drawCircle(
            brush = Brush.linearGradient(listOf(AppColors.Orange, AppColors.OrangeDeep)),
            radius = 9.dp.toPx(),
            center = riderPoint
        )

        drawLabelChip(
            textMeasurer = textMeasurer,
            text = "商家出餐",
            anchor = Offset(startPoint.x, startPoint.y - 20.dp.toPx()),
            fg = AppColors.OrangeDeep
        )
        drawLabelChip(
            textMeasurer = textMeasurer,
            text = "我的位置",
            anchor = Offset(endPoint.x, endPoint.y - 20.dp.toPx()),
            fg = Color(0xFF11996A)
        )
    }
}

/* ------------------------------------------------------------------ */
/*  配送状态卡片                                                        */
/* ------------------------------------------------------------------ */

@Composable
private fun StatusCard(remainingSeconds: Int) {
    val steps = remember { listOf("已下单", "商家备餐", "配送中", "已送达") }
    val currentIndex = 2

    val progress by animateFloatAsState(
        targetValue = currentIndex / (steps.size - 1).toFloat(),
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "stepProgress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "pulseTransition")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = AppColors.Orange.copy(alpha = 0.18f)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White)
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val maxRadius = size.minDimension / 2f
                drawCircle(
                    color = AppColors.Orange.copy(alpha = 0.22f * (1f - pulse)),
                    radius = maxRadius * (0.45f + pulse * 0.55f)
                )
                drawCircle(
                    color = AppColors.Orange,
                    radius = maxRadius * 0.34f
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "骑手正在配送中",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.Ink
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(AppColors.Mint.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "准时配送",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.Mint
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Column {
                Text(
                    text = "预计送达倒计时",
                    fontSize = 12.sp,
                    color = AppColors.InkSoft
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatDuration(remainingSeconds),
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AppColors.Orange,
                        letterSpacing = (-1).sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "后送达",
                        fontSize = 12.sp,
                        color = AppColors.InkSoft,
                        modifier = Modifier.padding(bottom = 7.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "预计送达时间",
                    fontSize = 12.sp,
                    color = AppColors.InkSoft
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "18:42",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Ink,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        StepProgressBar(
            progress = progress,
            steps = steps,
            currentIndex = currentIndex,
            textMeasurer = textMeasurer
        )
    }
}

@Composable
private fun StepProgressBar(
    progress: Float,
    steps: List<String>,
    currentIndex: Int,
    textMeasurer: TextMeasurer
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        val nodeRadius = 6.dp.toPx()
        val centerY = nodeRadius + 3.dp.toPx()
        val startX = nodeRadius + 2.dp.toPx()
        val endX = size.width - nodeRadius - 2.dp.toPx()
        val segment = (endX - startX) / (steps.size - 1).toFloat()

        drawLine(
            color = Color(0xFFEDE9E3),
            start = Offset(startX, centerY),
            end = Offset(endX, centerY),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )

        val progressX = startX + (endX - startX) * progress
        drawLine(
            brush = Brush.horizontalGradient(listOf(AppColors.Orange, AppColors.Amber)),
            start = Offset(startX, centerY),
            end = Offset(progressX, centerY),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )

        steps.forEachIndexed { index, label ->
            val x = startX + segment * index
            val reached = progress >= index / (steps.size - 1).toFloat() - 0.001f

            if (index == currentIndex) {
                drawCircle(
                    color = AppColors.Orange.copy(alpha = 0.16f),
                    radius = nodeRadius + 5.dp.toPx(),
                    center = Offset(x, centerY)
                )
            }

            drawCircle(
                color = if (reached) AppColors.Orange else Color(0xFFE4DFD8),
                radius = nodeRadius,
                center = Offset(x, centerY)
            )
            drawCircle(
                color = Color.White,
                radius = nodeRadius * 0.44f,
                center = Offset(x, centerY)
            )

            val layout = textMeasurer.measure(
                text = label,
                style = TextStyle(
                    fontSize = 11.sp,
                    fontWeight = if (index == currentIndex) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (index <= currentIndex) AppColors.Ink else AppColors.InkFaint
                )
            )
            val maxLeft = (size.width - layout.size.width).coerceAtLeast(0f)
            val labelX = (x - layout.size.width / 2f).coerceIn(0f, maxLeft)
            drawText(
                textLayoutResult = layout,
                topLeft = Offset(labelX, centerY + nodeRadius + 8.dp.toPx())
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  骑手信息卡片                                                        */
/* ------------------------------------------------------------------ */

@Composable
private fun RiderCard(
    tipAmount: Int,
    onCall: () -> Unit,
    onTip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.03f),
                spotColor = Color.Black.copy(alpha = 0.07f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AppColors.Amber, AppColors.Orange))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "李",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "李师傅",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Ink
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AppColors.Amber.copy(alpha = 0.14f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = AppColors.Amber,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "4.9",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB8791A)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "专职骑手 · 已送达 2,380 单",
                    fontSize = 12.sp,
                    color = AppColors.InkSoft
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeedbackButton(
                text = "联系骑手",
                filled = false,
                icon = Icons.Filled.Phone,
                modifier = Modifier.weight(1f),
                onClick = onCall
            )
            FeedbackButton(
                text = if (tipAmount > 0) "已打赏 ¥$tipAmount" else "打赏骑手",
                filled = true,
                icon = Icons.Filled.Favorite,
                modifier = Modifier.weight(1f),
                onClick = onTip
            )
        }
    }
}

@Composable
private fun FeedbackButton(
    text: String,
    filled: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "buttonScale"
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .height(46.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (filled) 10.dp else 0.dp,
                shape = shape,
                spotColor = AppColors.Orange.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(
                if (filled) {
                    Brush.horizontalGradient(listOf(AppColors.Orange, AppColors.OrangeDeep))
                } else {
                    Brush.linearGradient(listOf(Color.White, Color.White))
                }
            )
            .then(
                if (filled) {
                    Modifier
                } else {
                    Modifier.border(1.5.dp, AppColors.Orange.copy(alpha = 0.30f), shape)
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (filled) Color.White else AppColors.Orange,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                color = if (filled) Color.White else AppColors.Orange,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/*  餐品明细与费用卡片                                                  */
/* ------------------------------------------------------------------ */

@Composable
private fun OrderItemsCard(
    expanded: Boolean,
    onToggleExpanded: () -> Unit
) {
    val items = remember {
        listOf(
            OrderItem(
                emoji = "🐟",
                name = "老坛酸菜鱼",
                spec = "微辣 · 大份",
                quantity = 1,
                price = 48.0,
                gradient = listOf(Color(0xFFFFE1C2), Color(0xFFFFC48D))
            ),
            OrderItem(
                emoji = "🌶️",
                name = "麻婆豆腐",
                spec = "标准辣 · 例份",
                quantity = 1,
                price = 22.0,
                gradient = listOf(Color(0xFFFFD5CC), Color(0xFFFFA895))
            ),
            OrderItem(
                emoji = "🥦",
                name = "蒜蓉西兰花",
                spec = "少油 · 少盐",
                quantity = 1,
                price = 18.0,
                gradient = listOf(Color(0xFFD7F0DA), Color(0xFFA8DFB4))
            ),
            OrderItem(
                emoji = "🍚",
                name = "茉莉香米饭",
                spec = "标准份",
                quantity = 2,
                price = 3.0,
                gradient = listOf(Color(0xFFF3EDE2), Color(0xFFE0D3BC))
            )
        )
    }

    val subtotal = remember(items) { items.sumOf { it.price * it.quantity } }
    val deliveryFee = 5.0
    val packingFee = 2.0
    val discount = 12.0
    val total = subtotal + deliveryFee + packingFee - discount
    val totalQuantity = remember(items) { items.sumOf { it.quantity } }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "arrowRotation"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.03f),
                spotColor = Color.Black.copy(alpha = 0.07f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Brush.linearGradient(listOf(AppColors.Orange, AppColors.Amber))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "川",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "川味小馆 · 望京店",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.Ink
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "订单 #8421",
                fontSize = 11.sp,
                color = AppColors.InkFaint
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AppColors.Line)
        )
        Spacer(modifier = Modifier.height(14.dp))

        items.forEachIndexed { index, item ->
            if (index > 0) {
                Spacer(modifier = Modifier.height(14.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(item.gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.emoji, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.Ink,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.spec,
                        fontSize = 11.sp,
                        color = AppColors.InkSoft
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "¥" + money(item.price * item.quantity),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Ink
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "×" + item.quantity,
                        fontSize = 11.sp,
                        color = AppColors.InkSoft
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AppColors.Line)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onToggleExpanded)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "共 $totalQuantity 件商品",
                fontSize = 12.sp,
                color = AppColors.InkSoft
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "实付 ",
                fontSize = 12.sp,
                color = AppColors.InkSoft
            )
            Text(
                text = "¥" + money(total),
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppColors.Orange
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(AppColors.ChipBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起费用明细" else "展开费用明细",
                    tint = AppColors.Orange,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = arrowRotation }
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top
            ) + fadeIn(animationSpec = tween(durationMillis = 200)),
            exit = shrinkVertically(
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top
            ) + fadeOut(animationSpec = tween(durationMillis = 150))
        ) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                FeeRow(label = "商品小计", value = "¥" + money(subtotal))
                FeeRow(label = "配送费", value = "¥" + money(deliveryFee))
                FeeRow(label = "打包费", value = "¥" + money(packingFee))
                FeeRow(
                    label = "红包优惠",
                    value = "-¥" + money(discount),
                    valueColor = AppColors.Mint
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(AppColors.Line)
                )
                Spacer(modifier = Modifier.height(4.dp))
                FeeRow(
                    label = "实付金额",
                    value = "¥" + money(total),
                    valueColor = AppColors.Orange,
                    emphasize = true
                )
            }
        }
    }
}

@Composable
private fun FeeRow(
    label: String,
    value: String,
    valueColor: Color = AppColors.Ink,
    emphasize: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal,
            color = if (emphasize) AppColors.Ink else AppColors.InkSoft
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            fontSize = if (emphasize) 15.sp else 13.sp,
            fontWeight = if (emphasize) FontWeight.ExtraBold else FontWeight.Medium,
            color = valueColor
        )
    }
}

/* ------------------------------------------------------------------ */
/*  Activity & Preview                                                  */
/* ------------------------------------------------------------------ */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                OrderTrackingScreen()
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "订单追踪页")
@Composable
private fun OrderTrackingScreenPreview() {
    MaterialTheme {
        OrderTrackingScreen()
    }
}
```