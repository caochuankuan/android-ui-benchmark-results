### 设计思路

本页面采用**“顶部沉浸式地图 + 悬浮圆角信息流”**的现代外卖追踪架构，以高饱和度的活力橙（`#FF5A26`）作为主视觉锚点，搭配冷灰底色（`#F5F6F8`）与纯白卡片形成清晰的层级对比。顶部通过 `Canvas` 绘制矢量城市路网、水系绿地及二阶贝塞尔配送路径，结合呼吸脉冲动效实时呈现骑手动态与预计送达信息；下方依次承接**4 段式进度状态卡**、**骑手互动卡**与**可展开餐品费用卡**，在信息密度与视觉留白之间保持平衡。交互层面通过 `remember` 与 `mutableStateOf` 驱动地图位置刷新、打赏金额选择、联系骑手弹窗以及费用明细的平滑展开/收起，确保页面既具备产品级质感，又拥有真实的交互响应。

---

### 完整 Kotlin 代码

```kotlin
package com.example.deliverytracking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.pow

// ==========================================
// 1. 视觉规范与配色常量
// ==========================================
object TrackingColors {
    val Background = Color(0xFFF5F6F8)
    val CardSurface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFECEEF2)
    val Divider = Color(0xFFF0F2F5)

    val Primary = Color(0xFFFF5A26)
    val PrimaryLight = Color(0xFFFFF1EC)
    val PrimaryDark = Color(0xFFE04312)

    val Success = Color(0xFF10B981)
    val SuccessLight = Color(0xFFECFDF5)

    val Warning = Color(0xFFF59E0B)
    val WarningLight = Color(0xFFFEF3C7)

    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF4B5563)
    val TextMuted = Color(0xFF9CA3AF)

    // 地图专用色板
    val MapBase = Color(0xFFEBF0F5)
    val MapBlock = Color(0xFFE1E8F0)
    val MapPark = Color(0xFFD6EBD8)
    val MapWater = Color(0xFFCDE2F5)
    val MapRoadMajor = Color(0xFFFFFFFF)
    val MapRoadMinor = Color(0xFFF6F8FA)
    val MapMerchantPin = Color(0xFF2563EB)
    val MapUserPin = Color(0xFF10B981)
}

// ==========================================
// 2. 数据模型与 Mock 数据
// ==========================================
data class OrderStage(
    val title: String,
    val time: String
)

data class RiderInfo(
    val name: String,
    val avatarInitial: String,
    val rating: Double,
    val positiveRate: String,
    val badge: String,
    val phoneMasked: String,
    val vehicleInfo: String
)

data class OrderItem(
    val id: Int,
    val name: String,
    val spec: String,
    val quantity: Int,
    val unitPrice: Double,
    val emoji: String,
    val thumbBgStart: Color,
    val thumbBgEnd: Color
)

data class OrderFeeSummary(
    val itemsSubtotal: Double,
    val packagingFee: Double,
    val deliveryFee: Double,
    val originalDeliveryFee: Double,
    val shopDiscount: Double,
    val couponDiscount: Double,
    val totalPaid: Double
)

data class OrderTrackingData(
    val orderNumber: String,
    val shopName: String,
    val estimatedArrivalTime: String,
    val remainingMinutes: Int,
    val distanceKm: Double,
    val stages: List<OrderStage>,
    val rider: RiderInfo,
    val items: List<OrderItem>,
    val feeSummary: OrderFeeSummary
)

private val mockOrderTrackingData = OrderTrackingData(
    orderNumber = "202612018849201",
    shopName = "山海小馆 · 精品川湘菜(科技园店)",
    estimatedArrivalTime = "12:18",
    remainingMinutes = 12,
    distanceKm = 1.2,
    stages = listOf(
        OrderStage("已下单", "11:46"),
        OrderStage("商家备餐", "11:51"),
        OrderStage("配送中", "12:04"),
        OrderStage("已送达", "预计12:18")
    ),
    rider = RiderInfo(
        name = "陈志远",
        avatarInitial = "陈",
        rating = 4.9,
        positiveRate = "99.4%",
        badge = "准时达 · 五星骑手",
        phoneMasked = "138****6291",
        vehicleInfo = "沪A·D8291 · 专送电动车"
    ),
    items = listOf(
        OrderItem(
            id = 1,
            name = "招牌青花椒烤鱼",
            spec = "微辣 · 2斤装 · 配藕片豆芽",
            quantity = 1,
            unitPrice = 48.00,
            emoji = "🐟",
            thumbBgStart = Color(0xFFFFEFE6),
            thumbBgEnd = Color(0xFFFFD8C2)
        ),
        OrderItem(
            id = 2,
            name = "鲜椒爆炒小郡肝",
            spec = "中辣 · 常规份",
            quantity = 1,
            unitPrice = 22.00,
            emoji = "🥘",
            thumbBgStart = Color(0xFFFFF3E0),
            thumbBgEnd = Color(0xFFFFE0B2)
        ),
        OrderItem(
            id = 3,
            name = "冰镇手搓杨梅冰粉",
            spec = "标准糖 · 少冰",
            quantity = 2,
            unitPrice = 8.00,
            emoji = "🍧",
            thumbBgStart = Color(0xFFFCE4EC),
            thumbBgEnd = Color(0xFFF8BBD0)
        ),
        OrderItem(
            id = 4,
            name = "东北五常香米饭",
            spec = "单人份 · 独立盒装",
            quantity = 2,
            unitPrice = 3.00,
            emoji = "🍚",
            thumbBgStart = Color(0xFFF3F4F6),
            thumbBgEnd = Color(0xFFE5E7EB)
        )
    ),
    feeSummary = OrderFeeSummary(
        itemsSubtotal = 92.00,
        packagingFee = 3.00,
        deliveryFee = 4.00,
        originalDeliveryFee = 6.00,
        shopDiscount = 15.00,
        couponDiscount = 5.50,
        totalPaid = 78.50
    )
)

// ==========================================
// 3. 主页面 Composable
// ==========================================
@Composable
fun OrderTrackingScreen(
    data: OrderTrackingData = mockOrderTrackingData,
    onBackClick: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // 交互状态管理
    var currentStageIndex by remember { mutableIntStateOf(2) } // 默认处于“配送中”
    var targetRiderProgress by remember { mutableFloatStateOf(0.66f) }
    var isFeeExpanded by remember { mutableStateOf(false) }
    var tipAmount by remember { mutableIntStateOf(0) }
    var showTipDialog by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }

    val animatedRiderProgress by animateFloatAsState(
        targetValue = targetRiderProgress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "riderProgress"
    )

    val remainingMin = when {
        currentStageIndex >= 3 -> 0
        else -> ((1f - animatedRiderProgress) * 35).toInt().coerceAtLeast(1)
    }
    val distanceText = when {
        currentStageIndex >= 3 -> "已送达目的地"
        else -> String.format("%.1f km", (1f - animatedRiderProgress) * 3.5f)
    }

    Scaffold(
        containerColor = TrackingColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(scrollState)
        ) {
            // 1. 顶部实时配送地图占位区域
            DeliveryMapSection(
                riderProgress = animatedRiderProgress,
                distanceText = distanceText,
                remainingMinutes = remainingMin,
                isDelivered = currentStageIndex >= 3,
                onBackClick = onBackClick,
                onRefreshClick = {
                    if (currentStageIndex < 3) {
                        val nextProgress = (targetRiderProgress + 0.17f).coerceAtMost(1f)
                        targetRiderProgress = nextProgress
                        if (nextProgress >= 0.99f) {
                            currentStageIndex = 3
                        }
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                if (nextProgress >= 0.99f) "骑手已送达，祝您用餐愉快！"
                                else "已更新骑手实时位置"
                            )
                        }
                    } else {
                        targetRiderProgress = 0.66f
                        currentStageIndex = 2
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("已重置为配送中演示状态")
                        }
                    }
                }
            )

            // 主体内容卡片区（向上微叠营造悬浮层级）
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-20).dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 2. 订单状态核心卡片
                OrderStatusCard(
                    stages = data.stages,
                    currentStageIndex = currentStageIndex,
                    estimatedArrivalTime = data.estimatedArrivalTime,
                    remainingMinutes = remainingMin,
                    onStageClick = { index ->
                        currentStageIndex = index
                        targetRiderProgress = when (index) {
                            0 -> 0.0f
                            1 -> 0.12f
                            2 -> 0.66f
                            else -> 1.0f
                        }
                    }
                )

                // 3. 骑手信息卡片
                RiderInfoCard(
                    rider = data.rider,
                    tipAmount = tipAmount,
                    onContactClick = { showContactDialog = true },
                    onTipClick = { showTipDialog = true }
                )

                // 4. 餐品明细与费用卡片
                OrderDetailsCard(
                    shopName = data.shopName,
                    orderNumber = data.orderNumber,
                    items = data.items,
                    feeSummary = data.feeSummary,
                    isFeeExpanded = isFeeExpanded,
                    onToggleFeeExpand = { isFeeExpanded = !isFeeExpanded },
                    onShopClick = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("商家备餐电话：400-820-9988")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // 联系骑手弹窗
    if (showContactDialog) {
        ContactRiderDialog(
            rider = data.rider,
            onDismiss = { showContactDialog = false },
            onCallConfirm = {
                showContactDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("正在为您加密拨打骑手 ${data.rider.name} (${data.rider.phoneMasked})")
                }
            }
        )
    }

    // 打赏骑手弹窗
    if (showTipDialog) {
        TipRiderDialog(
            riderName = data.rider.name,
            currentTip = tipAmount,
            onDismiss = { showTipDialog = false },
            onConfirmTip = { selected ->
                tipAmount = selected
                showTipDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("感谢您的鼓励！已成功打赏骑手 ¥$selected")
                }
            }
        )
    }
}

// ==========================================
// 4. 子组件拆分
// ==========================================

/**
 * 模块一：顶部实时配送地图占位区域
 */
@Composable
private fun DeliveryMapSection(
    riderProgress: Float,
    distanceText: String,
    remainingMinutes: Int,
    isDelivered: Boolean,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "riderPulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 16f,
        targetValue = 38f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
            .background(TrackingColors.MapBase)
    ) {
        // 矢量模拟地图 Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. 街区色块
            drawRoundRect(
                color = TrackingColors.MapPark,
                topLeft = Offset(w * 0.06f, h * 0.24f),
                size = Size(w * 0.24f, h * 0.26f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = TrackingColors.MapBlock,
                topLeft = Offset(w * 0.36f, h * 0.18f),
                size = Size(w * 0.26f, h * 0.20f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = TrackingColors.MapBlock,
                topLeft = Offset(w * 0.68f, h * 0.56f),
                size = Size(w * 0.24f, h * 0.24f),
                cornerRadius = CornerRadius(14f, 14f)
            )

            // 2. 模拟城市水系
            val riverPath = Path().apply {
                moveTo(0f, h * 0.82f)
                cubicTo(w * 0.3f, h * 0.72f, w * 0.6f, h * 0.94f, w, h * 0.78f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(riverPath, color = TrackingColors.MapWater)

            // 3. 次干道网格
            val minorRoads = listOf(
                Offset(0f, h * 0.34f) to Offset(w, h * 0.34f),
                Offset(0f, h * 0.64f) to Offset(w, h * 0.58f),
                Offset(w * 0.32f, 0f) to Offset(w * 0.32f, h),
                Offset(w * 0.65f, 0f) to Offset(w * 0.65f, h)
            )
            minorRoads.forEach { (start, end) ->
                drawLine(
                    color = TrackingColors.MapRoadMinor,
                    start = start,
                    end = end,
                    strokeWidth = 10f
                )
            }

            // 4. 主干道
            drawLine(
                color = TrackingColors.MapRoadMajor,
                start = Offset(0f, h * 0.48f),
                end = Offset(w, h * 0.44f),
                strokeWidth = 20f
            )
            drawLine(
                color = TrackingColors.MapRoadMajor,
                start = Offset(w * 0.48f, 0f),
                end = Offset(w * 0.52f, h),
                strokeWidth = 18f
            )

            // 5. 配送路径（二阶贝塞尔曲线：商家 -> 用户）
            val merchantPt = Offset(w * 0.18f, h * 0.66f)
            val controlPt = Offset(w * 0.44f, h * 0.20f)
            val userPt = Offset(w * 0.82f, h * 0.42f)

            val fullRoute = Path().apply {
                moveTo(merchantPt.x, merchantPt.y)
                quadraticBezierTo(controlPt.x, controlPt.y, userPt.x, userPt.y)
            }

            // 剩余虚线路径
            drawPath(
                path = fullRoute,
                color = TrackingColors.Primary.copy(alpha = 0.35f),
                style = Stroke(
                    width = 9f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                )
            )

            // 已完成实线路径（分段采样绘制）
            if (riderProgress > 0.01f) {
                val completedRoute = Path().apply {
                    moveTo(merchantPt.x, merchantPt.y)
                    val steps = 32
                    for (i in 1..steps) {
                        val t = (i / steps.toFloat()) * riderProgress
                        val pt = quadBezierPoint(t, merchantPt, controlPt, userPt)
                        lineTo(pt.x, pt.y)
                    }
                }
                drawPath(
                    path = completedRoute,
                    color = TrackingColors.Primary,
                    style = Stroke(width = 10f, cap = StrokeCap.Round)
                )
            }

            // 6. 商家起点标记
            drawCircle(
                color = Color.White,
                radius = 18f,
                center = merchantPt
            )
            drawCircle(
                color = TrackingColors.MapMerchantPin,
                radius = 12f,
                center = merchantPt
            )

            // 7. 用户终点标记
            drawCircle(
                color = Color.White,
                radius = 18f,
                center = userPt
            )
            drawCircle(
                color = TrackingColors.MapUserPin,
                radius = 12f,
                center = userPt
            )

            // 8. 骑手当前位置标记 + 呼吸脉冲
            val riderPt = quadBezierPoint(riderProgress, merchantPt, controlPt, userPt)
            if (!isDelivered) {
                drawCircle(
                    color = TrackingColors.Primary.copy(alpha = pulseAlpha),
                    radius = pulseRadius,
                    center = riderPt
                )
            }
            drawCircle(
                color = Color.White,
                radius = 22f,
                center = riderPt
            )
            drawCircle(
                color = TrackingColors.Primary,
                radius = 16f,
                center = riderPt
            )
            drawCircle(
                color = Color.White,
                radius = 5f,
                center = riderPt
            )
        }

        // 顶部悬浮导航栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBackClick,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = TrackingColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isDelivered) TrackingColors.Success else TrackingColors.Primary)
                    )
                    Text(
                        text = if (isDelivered) "订单已送达" else "距您 $distanceText · 约${remainingMinutes}分钟",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TrackingColors.TextPrimary
                    )
                }
            }

            Surface(
                onClick = onRefreshClick,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新定位",
                        tint = TrackingColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 地图底部图例标签
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 30.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MapLegendChip(color = TrackingColors.MapMerchantPin, label = "商家")
            MapLegendChip(color = TrackingColors.Primary, label = "骑手")
            MapLegendChip(color = TrackingColors.MapUserPin, label = "收货地")
        }
    }
}

@Composable
private fun MapLegendChip(color: Color, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.9f),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TrackingColors.TextSecondary
            )
        }
    }
}

private fun quadBezierPoint(t: Float, p0: Offset, p1: Offset, p2: Offset): Offset {
    val oneMinusT = 1f - t
    val x = oneMinusT.pow(2) * p0.x + 2 * oneMinusT * t * p1.x + t.pow(2) * p2.x
    val y = oneMinusT.pow(2) * p0.y + 2 * oneMinusT * t * p1.y + t.pow(2) * p2.y
    return Offset(x, y)
}

/**
 * 模块二：订单状态核心卡片
 */
@Composable
private fun OrderStatusCard(
    stages: List<OrderStage>,
    currentStageIndex: Int,
    estimatedArrivalTime: String,
    remainingMinutes: Int,
    onStageClick: (Int) -> Unit
) {
    val statusHeadline = when (currentStageIndex) {
        0 -> "订单已提交"
        1 -> "商家正在备餐"
        2 -> "骑手配送中"
        else -> "订单已送达"
    }
    val statusSubtext = when (currentStageIndex) {
        0 -> "等待商家接单确认"
        1 -> "后厨正加紧制作您的美食"
        2 -> "骑手已取餐，正全力向您奔赴"
        else -> "餐品已安全送达，祝您用餐愉快"
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TrackingColors.CardSurface,
        border = BorderStroke(1.dp, TrackingColors.CardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = statusHeadline,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TrackingColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = statusSubtext,
                        fontSize = 13.sp,
                        color = TrackingColors.TextSecondary
                    )
                }

                // 预计送达时间高亮倒计时胶囊
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentStageIndex >= 3) TrackingColors.SuccessLight else TrackingColors.PrimaryLight
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = if (currentStageIndex >= 3) "已按时送达" else "预计 $estimatedArrivalTime 送达",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (currentStageIndex >= 3) TrackingColors.Success else TrackingColors.Primary
                        )
                        if (currentStageIndex < 3) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "倒计时 $remainingMinutes 分钟",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = TrackingColors.PrimaryDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 4段式订单进度条
            OrderFourStageStepper(
                stages = stages,
                currentStageIndex = currentStageIndex,
                onStageClick = onStageClick
            )
        }
    }
}

@Composable
private fun OrderFourStageStepper(
    stages: List<OrderStage>,
    currentStageIndex: Int,
    onStageClick: (Int) -> Unit
) {
    val progressFraction by animateFloatAsState(
        targetValue = currentStageIndex / (stages.size - 1).coerceAtLeast(1).toFloat(),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "stepperProgress"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // 进度条轨道与节点
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            // 背景灰轨
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(TrackingColors.Divider)
            )
            // 激活高亮轨
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(TrackingColors.Primary.copy(alpha = 0.7f), TrackingColors.Primary)
                        )
                    )
            )

            // 4个节点圆点
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                stages.forEachIndexed { index, _ ->
                    val isCompleted = index < currentStageIndex
                    val isCurrent = index == currentStageIndex
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            isCompleted || isCurrent -> TrackingColors.Primary
                            else -> Color(0xFFD1D5DB)
                        },
                        label = "dotColor"
                    )

                    Box(
                        modifier = Modifier
                            .size(if (isCurrent) 22.dp else 16.dp)
                            .clip(CircleShape)
                            .background(if (isCurrent) TrackingColors.PrimaryLight else Color.Transparent)
                            .clickable { onStageClick(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 14.dp else 10.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 节点文案与时间
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stages.forEachIndexed { index, stage ->
                val isActive = index <= currentStageIndex
                val isCurrent = index == currentStageIndex
                Column(
                    horizontalAlignment = when (index) {
                        0 -> Alignment.Start
                        stages.lastIndex -> Alignment.End
                        else -> Alignment.CenterHorizontally
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onStageClick(index) }
                ) {
                    Text(
                        text = stage.title,
                        fontSize = 12.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isCurrent) TrackingColors.Primary else if (isActive) TrackingColors.TextPrimary else TrackingColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stage.time,
                        fontSize = 10.sp,
                        color = TrackingColors.TextMuted
                    )
                }
            }
        }
    }
}

/**
 * 模块三：骑手信息卡片
 */
@Composable
private fun RiderInfoCard(
    rider: RiderInfo,
    tipAmount: Int,
    onContactClick: () -> Unit,
    onTipClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TrackingColors.CardSurface,
        border = BorderStroke(1.dp, TrackingColors.CardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 骑手头像占位
                Box(modifier = Modifier.size(50.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFF8A65), TrackingColors.Primary)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = rider.avatarInitial,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    // 在线认证小角标
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(TrackingColors.Success)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // 骑手姓名与评分标签
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = rider.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrackingColors.TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = TrackingColors.WarningLight
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = TrackingColors.Warning,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${rider.rating}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = TrackingColors.PrimaryLight
                        ) {
                            Text(
                                text = rider.badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = TrackingColors.Primary,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "好评率 ${rider.positiveRate}",
                            fontSize = 12.sp,
                            color = TrackingColors.TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrackingColors.Divider)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 快捷操作按钮行
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onTipClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (tipAmount > 0) TrackingColors.Primary else TrackingColors.CardBorder
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (tipAmount > 0) TrackingColors.PrimaryLight else Color.White,
                        contentColor = if (tipAmount > 0) TrackingColors.Primary else TrackingColors.TextPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = if (tipAmount > 0) TrackingColors.Primary else TrackingColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (tipAmount > 0) "已打赏 ¥$tipAmount" else "打赏骑手",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onContactClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TrackingColors.Primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "联系骑手",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * 模块四：餐品明细与费用卡片
 */
@Composable
private fun OrderDetailsCard(
    shopName: String,
    orderNumber: String,
    items: List<OrderItem>,
    feeSummary: OrderFeeSummary,
    isFeeExpanded: Boolean,
    onToggleFeeExpand: () -> Unit,
    onShopClick: () -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isFeeExpanded) 180f else 0f,
        animationSpec = tween(250),
        label = "chevronRotation"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = TrackingColors.CardSurface,
        border = BorderStroke(1.dp, TrackingColors.CardBorder),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 店铺标题栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onShopClick() }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(TrackingColors.PrimaryLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🍲", fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = shopName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TrackingColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowRight,
                    contentDescription = "联系商家",
                    tint = TrackingColors.TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrackingColors.Divider)
            )
            Spacer(modifier = Modifier.height(14.dp))

            // 4道餐品列表
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items.forEach { item ->
                    OrderFoodItemRow(item = item)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(TrackingColors.Divider)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 可展开/收起的详细费用明细
            AnimatedVisibility(
                visible = isFeeExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeeDetailRow(label = "餐品小计", value = "¥${formatPrice(feeSummary.itemsSubtotal)}")
                    FeeDetailRow(label = "包装费", value = "¥${formatPrice(feeSummary.packagingFee)}")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "配送费",
                            fontSize = 13.sp,
                            color = TrackingColors.TextSecondary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "¥${formatPrice(feeSummary.originalDeliveryFee)}",
                                fontSize = 12.sp,
                                color = TrackingColors.TextMuted,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Text(
                                text = "¥${formatPrice(feeSummary.deliveryFee)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TrackingColors.TextPrimary
                            )
                        }
                    }
                    FeeDetailRow(
                        label = "店铺满减优惠",
                        value = "-¥${formatPrice(feeSummary.shopDiscount)}",
                        valueColor = TrackingColors.Primary
                    )
                    FeeDetailRow(
                        label = "平台专享红包",
                        value = "-¥${formatPrice(feeSummary.couponDiscount)}",
                        valueColor = TrackingColors.Primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(TrackingColors.Divider)
                    )
                }
            }

            // 实付总价与展开开关行
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleFeeExpand() }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isFeeExpanded) "收起费用明细" else "展开费用明细",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TrackingColors.TextSecondary
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = TrackingColors.TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(chevronRotation)
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "实付 ",
                        fontSize = 13.sp,
                        color = TrackingColors.TextSecondary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = "¥",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TrackingColors.TextPrimary,
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                    Text(
                        text = formatPrice(feeSummary.totalPaid),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TrackingColors.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "订单编号：$orderNumber",
                fontSize = 11.sp,
                color = TrackingColors.TextMuted
            )
        }
    }
}

@Composable
private fun OrderFoodItemRow(item: OrderItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 餐品缩略图占位
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(item.thumbBgStart, item.thumbBgEnd)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(text = item.emoji, fontSize = 24.sp)
        }

        Spacer(modifier = Modifier.width(12.dp))

        // 名称与规格
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TrackingColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = item.spec,
                fontSize = 12.sp,
                color = TrackingColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 数量与单价
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "¥${formatPrice(item.unitPrice * item.quantity)}",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TrackingColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "x${item.quantity}",
                fontSize = 12.sp,
                color = TrackingColors.TextMuted
            )
        }
    }
}

@Composable
private fun FeeDetailRow(
    label: String,
    value: String,
    valueColor: Color = TrackingColors.TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = TrackingColors.TextSecondary
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}

// ==========================================
// 5. 交互弹窗组件
// ==========================================
@Composable
private fun ContactRiderDialog(
    rider: RiderInfo,
    onDismiss: () -> Unit,
    onCallConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "联系骑手 ${rider.name}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TrackingColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "为保护您的隐私，系统将使用虚拟号码加密呼出：",
                    fontSize = 13.sp,
                    color = TrackingColors.TextSecondary
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = TrackingColors.Background,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = TrackingColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = rider.phoneMasked,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TrackingColors.TextPrimary
                            )
                            Text(
                                text = rider.vehicleInfo,
                                fontSize = 11.sp,
                                color = TrackingColors.TextMuted
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCallConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = TrackingColors.Primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("立即拨打", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = TrackingColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun TipRiderDialog(
    riderName: String,
    currentTip: Int,
    onDismiss: () -> Unit,
    onConfirmTip: (Int) -> Unit
) {
    val tipOptions = listOf(2, 5, 8, 12)
    var selectedAmount by remember { mutableIntStateOf(if (currentTip > 0) currentTip else 5) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "打赏骑手",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TrackingColors.TextPrimary
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "关闭",
                        tint = TrackingColors.TextMuted
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "骑手「$riderName」正顶着风速为您配送，一点心意是对他最大的鼓励：",
                    fontSize = 13.sp,
                    color = TrackingColors.TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tipOptions.forEach { amount ->
                        val isSelected = selectedAmount == amount
                        Surface(
                            onClick = { selectedAmount = amount },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) TrackingColors.PrimaryLight else TrackingColors.Background,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) TrackingColors.Primary else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "¥$amount",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) TrackingColors.Primary else TrackingColors.TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmTip(selectedAmount) },
                colors = ButtonDefaults.buttonColors(containerColor = TrackingColors.Primary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("确认打赏 ¥$selectedAmount", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

private fun formatPrice(value: Double): String {
    return String.format("%.2f", value)
}

// ==========================================
// 6. Preview 预览
// ==========================================
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun OrderTrackingScreenPreview() {
    MaterialTheme {
        OrderTrackingScreen()
    }
}
```