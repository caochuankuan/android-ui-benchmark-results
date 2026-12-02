本页面采用**“顶部实时地图 + 浮动状态核心卡片 + 模块化信息流”**的现代外卖追踪架构，以高对比度的暖橙色（`#FF6B2C`）作为品牌与进度主视觉，辅以清新的薄荷绿（`#00B578`）标识准时与服务正向反馈，搭配 `#F5F6F8` 浅灰底色与 `20.dp` 大圆角白色卡片营造轻盈的层次感。顶部通过 `Canvas` 绘制包含公园、河道、主次干道的矢量模拟地图，结合二次贝塞尔曲线与呼吸光环动画精准呈现商家、用户及骑手的实时位置。核心交互上，实现了实时倒计时与 4 段式订单进度动态切换、骑手联系弹窗与内联打赏面板，以及餐品费用明细的平滑展开/收起过渡动画，确保视觉质感与交互响应兼具。

```kotlin
package com.example.deliverytracking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

// ==========================================
// 配色常量定义
// ==========================================
private object DeliveryColors {
    val Background = Color(0xFFF5F6F8)
    val CardSurface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFECEEF2)

    val PrimaryOrange = Color(0xFFFF6B2C)
    val PrimaryOrangeLight = Color(0xFFFFF2EC)
    val PrimaryOrangeDark = Color(0xFFE05216)

    val AccentGreen = Color(0xFF00B578)
    val AccentGreenLight = Color(0xFFE8F8F2)

    val TextPrimary = Color(0xFF1A2130)
    val TextSecondary = Color(0xFF667085)
    val TextTertiary = Color(0xFF98A2B3)

    val Divider = Color(0xFFF0F2F5)

    // 地图专用配色
    val MapBase = Color(0xFFEEF2F6)
    val MapBlock = Color(0xFFE5EAF0)
    val MapPark = Color(0xFFDCEEE2)
    val MapWater = Color(0xFFD5E9FA)
    val MapRoadMajor = Color(0xFFFFFFFF)
    val MapRoadMinor = Color(0xFFF7F9FC)
    val MapRouteRemaining = Color(0xFFB8C4D4)
}

// ==========================================
// 数据模型与 Mock 数据
// ==========================================
enum class OrderStage(val title: String, val subtitle: String, val progressFraction: Float) {
    PLACED("已下单", "订单已提交，等待商家接单", 0.12f),
    PREPARING("商家备餐", "大厨正在精心烹饪您的餐品", 0.38f),
    DELIVERING("骑手配送中", "距您仅 650m · 正在火速赶往您的位置", 0.72f),
    DELIVERED("已送达", "餐品已安全送达，祝您用餐愉快", 1.0f)
}

enum class DishVisualType {
    BOWL, DRINK, CHICKEN, RICE
}

data class OrderDish(
    val id: String,
    val name: String,
    val spec: String,
    val quantity: Int,
    val price: Double,
    val visualType: DishVisualType,
    val accentColor: Color
)

data class RiderInfo(
    val name: String,
    val rating: String,
    val badge: String,
    val vehiclePlate: String,
    val deliveredCount: Int
)

data class FeeBreakdown(
    val subtotal: Double,
    val packagingFee: Double,
    val deliveryFee: Double,
    val originalDeliveryFee: Double,
    val merchantDiscount: Double,
    val couponDiscount: Double
) {
    val totalPaid: Double
        get() = subtotal + packagingFee + deliveryFee - merchantDiscount - couponDiscount
}

data class OrderTrackingData(
    val orderId: String,
    val shopName: String,
    val estimatedArrivalTime: String,
    val initialCountdownSeconds: Int,
    val rider: RiderInfo,
    val dishes: List<OrderDish>,
    val fees: FeeBreakdown
)

private val mockOrderData = OrderTrackingData(
    orderId = "WM202612010351",
    shopName = "山城炭火江湖菜（科技园店）",
    estimatedArrivalTime = "12:18",
    initialCountdownSeconds = 7 * 60 + 42,
    rider = RiderInfo(
        name = "陈志远",
        rating = "4.98",
        badge = "准时达标兵",
        vehiclePlate = "粤B·8829X",
        deliveredCount = 1842
    ),
    dishes = listOf(
        OrderDish(
            id = "d1",
            name = "招牌秘制蒜蓉小龙虾拌面",
            spec = "微辣 · 加一份手擀面",
            quantity = 1,
            price = 38.0,
            visualType = DishVisualType.BOWL,
            accentColor = Color(0xFFFF7A45)
        ),
        OrderDish(
            id = "d2",
            name = "脆皮椒盐黄金小酥肉",
            spec = "大份 · 配干碟辣椒面",
            quantity = 1,
            price = 22.0,
            visualType = DishVisualType.CHICKEN,
            accentColor = Color(0xFFF5A623)
        ),
        OrderDish(
            id = "d3",
            name = "手打暴打柠檬鸭屎香茶",
            spec = "少冰 · 五分糖（700ml）",
            quantity = 2,
            price = 14.0,
            visualType = DishVisualType.DRINK,
            accentColor = Color(0xFF2EC4B6)
        ),
        OrderDish(
            id = "d4",
            name = "五常现蒸原香白米饭",
            spec = "标准碗 · 粒粒分明",
            quantity = 1,
            price = 3.0,
            visualType = DishVisualType.RICE,
            accentColor = Color(0xFF8D99AE)
        )
    ),
    fees = FeeBreakdown(
        subtotal = 91.0,
        packagingFee = 3.5,
        deliveryFee = 2.5,
        originalDeliveryFee = 6.0,
        merchantDiscount = 12.0,
        couponDiscount = 5.0
    )
)

// ==========================================
// 主页面 Composable
// ==========================================
@Composable
fun DeliveryOrderTrackingScreen(
    orderData: OrderTrackingData = mockOrderData
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // 页面核心交互状态
    var currentStage by remember { mutableStateOf(OrderStage.DELIVERING) }
    var remainingSeconds by remember { mutableIntStateOf(orderData.initialCountdownSeconds) }
    var isFeeExpanded by remember { mutableStateOf(false) }
    var showTipPanel by remember { mutableStateOf(false) }
    var selectedTipAmount by remember { mutableIntStateOf(0) }
    var showContactDialog by remember { mutableStateOf(false) }
    var mapRefreshTrigger by remember { mutableIntStateOf(0) }

    // 实时倒计时 Ticker
    LaunchedEffect(currentStage) {
        while (currentStage == OrderStage.DELIVERING && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
    }

    val riderProgress by animateFloatAsState(
        targetValue = currentStage.progressFraction,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "riderProgress"
    )

    Scaffold(
        containerColor = DeliveryColors.Background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // 1. 顶部实时配送地图区域
                DeliveryMapHeader(
                    riderProgress = riderProgress,
                    refreshTrigger = mapRefreshTrigger,
                    onBackClick = {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("已返回订单列表")
                        }
                    },
                    onRefreshClick = {
                        mapRefreshTrigger++
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("已同步骑手最新 GPS 位置")
                        }
                    }
                )

                // 主内容区域（轻微上移覆盖地图底部，营造层次感）
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-24).dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 2. 订单状态核心卡片
                    OrderStatusCoreCard(
                        currentStage = currentStage,
                        estimatedArrival = orderData.estimatedArrivalTime,
                        remainingSeconds = remainingSeconds,
                        onStageSelected = { newStage ->
                            currentStage = newStage
                            if (newStage == OrderStage.DELIVERED) {
                                remainingSeconds = 0
                            } else if (remainingSeconds == 0) {
                                remainingSeconds = orderData.initialCountdownSeconds
                            }
                        }
                    )

                    // 3. 骑手信息卡片
                    RiderInfoCard(
                        rider = orderData.rider,
                        showTipPanel = showTipPanel,
                        selectedTipAmount = selectedTipAmount,
                        onContactClick = { showContactDialog = true },
                        onToggleTipPanel = { showTipPanel = !showTipPanel },
                        onSelectTip = { amount ->
                            selectedTipAmount = amount
                            showTipPanel = false
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("已向骑手 ${orderData.rider.name} 打赏 ¥$amount，感谢您的善意！")
                            }
                        }
                    )

                    // 4. 餐品明细与费用卡片
                    OrderItemsAndFeeCard(
                        shopName = orderData.shopName,
                        orderId = orderData.orderId,
                        dishes = orderData.dishes,
                        fees = orderData.fees,
                        isExpanded = isFeeExpanded,
                        onToggleExpand = { isFeeExpanded = !isFeeExpanded },
                        onShopClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("正在前往「${orderData.shopName}」")
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    // 联系骑手弹窗
    if (showContactDialog) {
        ContactRiderDialog(
            rider = orderData.rider,
            onDismiss = { showContactDialog = false },
            onCallClick = {
                showContactDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("正在通过隐私虚拟号呼叫 ${orderData.rider.name}...")
                }
            },
            onQuickMessageClick = { message ->
                showContactDialog = false
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("已发送快捷留言：「$message」")
                }
            }
        )
    }
}

// ==========================================
// 模块 1：顶部实时配送地图占位区域
// ==========================================
@Composable
private fun DeliveryMapHeader(
    riderProgress: Float,
    refreshTrigger: Int,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mapPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(276.dp)
            .background(DeliveryColors.MapBase)
    ) {
        // 模拟街道底图、起终点、路径弧线及骑手位置标记
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. 城市街区与绿地、水系底图
            drawRoundRect(
                color = DeliveryColors.MapBlock,
                topLeft = Offset(w * 0.05f, h * 0.12f),
                size = Size(w * 0.28f, h * 0.34f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = DeliveryColors.MapPark,
                topLeft = Offset(w * 0.38f, h * 0.08f),
                size = Size(w * 0.25f, h * 0.26f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            drawRoundRect(
                color = DeliveryColors.MapBlock,
                topLeft = Offset(w * 0.68f, h * 0.14f),
                size = Size(w * 0.26f, h * 0.30f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = DeliveryColors.MapBlock,
                topLeft = Offset(w * 0.10f, h * 0.56f),
                size = Size(w * 0.34f, h * 0.28f),
                cornerRadius = CornerRadius(18f, 18f)
            )

            // 模拟河道
            val riverPath = Path().apply {
                moveTo(w * 0.55f, h * 1.05f)
                quadraticTo(w * 0.68f, h * 0.68f, w * 1.05f, h * 0.58f)
            }
            drawPath(
                path = riverPath,
                color = DeliveryColors.MapWater,
                style = Stroke(width = 34f, cap = StrokeCap.Round)
            )

            // 2. 次干道网格
            val minorRoadStroke = Stroke(width = 10f, cap = StrokeCap.Round)
            drawLine(
                color = DeliveryColors.MapRoadMinor,
                start = Offset(0f, h * 0.48f),
                end = Offset(w, h * 0.42f),
                strokeWidth = 10f
            )
            drawLine(
                color = DeliveryColors.MapRoadMinor,
                start = Offset(w * 0.35f, 0f),
                end = Offset(w * 0.44f, h),
                strokeWidth = 10f
            )
            drawLine(
                color = DeliveryColors.MapRoadMinor,
                start = Offset(w * 0.65f, 0f),
                end = Offset(w * 0.60f, h * 0.72f),
                strokeWidth = 10f
            )

            // 3. 主干道
            val majorRoad = Path().apply {
                moveTo(0f, h * 0.22f)
                lineTo(w * 0.46f, h * 0.36f)
                lineTo(w, h * 0.26f)
            }
            drawPath(
                path = majorRoad,
                color = DeliveryColors.MapRoadMajor,
                style = Stroke(width = 20f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            val crossMajorRoad = Path().apply {
                moveTo(w * 0.14f, 0f)
                lineTo(w * 0.26f, h * 0.65f)
                lineTo(w * 0.85f, h * 0.82f)
            }
            drawPath(
                path = crossMajorRoad,
                color = DeliveryColors.MapRoadMajor,
                style = Stroke(width = 18f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // 4. 配送路径贝塞尔曲线计算
            val p0 = Offset(w * 0.19f, h * 0.58f) // 商家起点
            val p1 = Offset(w * 0.48f, h * 0.20f) // 弧线控制点
            val p2 = Offset(w * 0.82f, h * 0.52f) // 用户终点

            // 完整路径虚线（未走部分）
            val fullRoute = Path().apply {
                moveTo(p0.x, p0.y)
                quadraticTo(p1.x, p1.y, p2.x, p2.y)
            }
            drawPath(
                path = fullRoute,
                color = DeliveryColors.MapRouteRemaining,
                style = Stroke(
                    width = 8f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                )
            )

            // 已完成路径实线（渐变橙色）
            val completedRoute = Path().apply {
                moveTo(p0.x, p0.y)
                val steps = 24
                for (i in 1..steps) {
                    val t = (i / steps.toFloat()) * riderProgress
                    val x = (1 - t) * (1 - t) * p0.x + 2 * (1 - t) * t * p1.x + t * t * p2.x
                    val y = (1 - t) * (1 - t) * p0.y + 2 * (1 - t) * t * p1.y + t * t * p2.y
                    lineTo(x, y)
                }
            }
            drawPath(
                path = completedRoute,
                brush = Brush.horizontalGradient(
                    colors = listOf(DeliveryColors.AccentGreen, DeliveryColors.PrimaryOrange)
                ),
                style = Stroke(width = 9f, cap = StrokeCap.Round)
            )

            // 5. 商家起点标记
            drawCircle(
                color = Color.White,
                radius = 18f,
                center = p0
            )
            drawCircle(
                color = DeliveryColors.AccentGreen,
                radius = 12f,
                center = p0
            )

            // 6. 用户终点标记
            drawCircle(
                color = Color.White,
                radius = 20f,
                center = p2
            )
            drawCircle(
                color = DeliveryColors.TextPrimary,
                radius = 13f,
                center = p2
            )

            // 7. 骑手当前位置（曲线上精准插值）
            val t = riderProgress.coerceIn(0f, 1f)
            val riderX = (1 - t) * (1 - t) * p0.x + 2 * (1 - t) * t * p1.x + t * t * p2.x
            val riderY = (1 - t) * (1 - t) * p0.y + 2 * (1 - t) * t * p1.y + t * t * p2.y
            val riderCenter = Offset(riderX, riderY)

            // 呼吸光环
            drawCircle(
                color = DeliveryColors.PrimaryOrange.copy(alpha = pulseAlpha),
                radius = 28f * pulseScale,
                center = riderCenter
            )
            // 骑手外白圈与橙色核心
            drawCircle(
                color = Color.White,
                radius = 24f,
                center = riderCenter
            )
            drawCircle(
                color = DeliveryColors.PrimaryOrange,
                radius = 17f,
                center = riderCenter
            )
            // 骑手方向小三角点缀
            drawCircle(
                color = Color.White,
                radius = 5f,
                center = riderCenter
            )
        }

        // 地图标注气泡：商家与终点标签
        MapMarkerLabel(
            text = "商家已出餐",
            dotColor = DeliveryColors.AccentGreen,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 118.dp)
        )

        MapMarkerLabel(
            text = "我的位置",
            dotColor = DeliveryColors.TextPrimary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 18.dp, top = 104.dp)
        )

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
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = DeliveryColors.TextPrimary
                    )
                }
            }

            // 实时定位状态胶囊
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(DeliveryColors.AccentGreen)
                    )
                    Text(
                        text = if (refreshTrigger == 0) "实时位置追踪中" else "位置已更新 #$refreshTrigger",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeliveryColors.TextPrimary
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp
            ) {
                IconButton(
                    onClick = onRefreshClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新位置",
                        tint = DeliveryColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun MapMarkerLabel(
    text: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.95f),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeliveryColors.TextPrimary
            )
        }
    }
}

// ==========================================
// 模块 2：订单状态核心卡片
// ==========================================
@Composable
private fun OrderStatusCoreCard(
    currentStage: OrderStage,
    estimatedArrival: String,
    remainingSeconds: Int,
    onStageSelected: (OrderStage) -> Unit
) {
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val countdownText = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = DeliveryColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // 顶部状态标题与预计送达时间
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currentStage.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeliveryColors.TextPrimary
                        )
                        if (currentStage == OrderStage.DELIVERING) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = DeliveryColors.AccentGreenLight
                            ) {
                                Text(
                                    text = "准时保障中",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeliveryColors.AccentGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = currentStage.subtitle,
                        fontSize = 13.sp,
                        color = DeliveryColors.TextSecondary
                    )
                }

                // 高亮倒计时胶囊
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentStage == OrderStage.DELIVERED) {
                        DeliveryColors.AccentGreenLight
                    } else {
                        DeliveryColors.PrimaryOrangeLight
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = if (currentStage == OrderStage.DELIVERED) "已于 $estimatedArrival 送达" else "预计 $estimatedArrival 送达",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (currentStage == OrderStage.DELIVERED) {
                                DeliveryColors.AccentGreen
                            } else {
                                DeliveryColors.PrimaryOrangeDark
                            }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (currentStage == OrderStage.DELIVERED) "已完成" else "剩 $countdownText",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (currentStage == OrderStage.DELIVERED) {
                                DeliveryColors.AccentGreen
                            } else {
                                DeliveryColors.PrimaryOrange
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4 段式订单进度条（可点击切换体验状态过渡动画）
            FourStageOrderProgressBar(
                currentStage = currentStage,
                onStageClick = onStageSelected
            )
        }
    }
}

@Composable
private fun FourStageOrderProgressBar(
    currentStage: OrderStage,
    onStageClick: (OrderStage) -> Unit
) {
    val stages = OrderStage.entries
    val currentIndex = stages.indexOf(currentStage)

    Column(modifier = Modifier.fillMaxWidth()) {
        // 进度条轨道
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stages.forEachIndexed { index, stage ->
                val isCompletedOrActive = index <= currentIndex
                val isActive = index == currentIndex

                val dotColor by animateColorAsState(
                    targetValue = if (isCompletedOrActive) DeliveryColors.PrimaryOrange else Color(0xFFDDE2E9),
                    animationSpec = tween(300),
                    label = "dotColor"
                )

                // 节点圆点
                Box(
                    modifier = Modifier
                        .size(if (isActive) 20.dp else 14.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) DeliveryColors.PrimaryOrangeLight else Color.Transparent
                        )
                        .clickable { onStageClick(stage) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isActive) 12.dp else 10.dp)
                            .clip(CircleShape)
                            .background(dotColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < currentIndex) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(8.dp)
                            )
                        }
                    }
                }

                // 节点连接线
                if (index < stages.lastIndex) {
                    val lineActive = index < currentIndex
                    val lineColor by animateColorAsState(
                        targetValue = if (lineActive) DeliveryColors.PrimaryOrange else Color(0xFFE6EAF0),
                        animationSpec = tween(350),
                        label = "lineColor"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(lineColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 阶段文字标签
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stages.forEachIndexed { index, stage ->
                val isActive = index == currentIndex
                val isPassed = index < currentIndex
                val labelColor = when {
                    isActive -> DeliveryColors.PrimaryOrange
                    isPassed -> DeliveryColors.TextPrimary
                    else -> DeliveryColors.TextTertiary
                }
                Text(
                    text = when (stage) {
                        OrderStage.PLACED -> "已下单"
                        OrderStage.PREPARING -> "商家备餐"
                        OrderStage.DELIVERING -> "配送中"
                        OrderStage.DELIVERED -> "已送达"
                    },
                    fontSize = 12.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = labelColor,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onStageClick(stage) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// ==========================================
// 模块 3：骑手信息卡片
// ==========================================
@Composable
private fun RiderInfoCard(
    rider: RiderInfo,
    showTipPanel: Boolean,
    selectedTipAmount: Int,
    onContactClick: () -> Unit,
    onToggleTipPanel: () -> Unit,
    onSelectTip: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DeliveryColors.CardBorder, RoundedCornerShape(20.dp))
            .animateContentSize(animationSpec = tween(300)),
        shape = RoundedCornerShape(20.dp),
        color = DeliveryColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 骑手头像占位（矢量头盔插画风）
                RiderAvatarPlaceholder(name = rider.name)

                Spacer(modifier = Modifier.width(12.dp))

                // 骑手姓名与评分标签
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = rider.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeliveryColors.TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFFF8E6)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFA800),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = rider.rating,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB26A00)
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
                            color = DeliveryColors.Background
                        ) {
                            Text(
                                text = rider.badge,
                                fontSize = 11.sp,
                                color = DeliveryColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "${rider.vehiclePlate} · 累计 ${rider.deliveredCount} 单",
                            fontSize = 11.sp,
                            color = DeliveryColors.TextTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 快捷操作按钮行
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onContactClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DeliveryColors.CardBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = DeliveryColors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "联系骑手",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeliveryColors.TextPrimary
                    )
                }

                Button(
                    onClick = onToggleTipPanel,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedTipAmount > 0) {
                            DeliveryColors.AccentGreenLight
                        } else {
                            DeliveryColors.PrimaryOrangeLight
                        },
                        contentColor = if (selectedTipAmount > 0) {
                            DeliveryColors.AccentGreen
                        } else {
                            DeliveryColors.PrimaryOrange
                        }
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTipAmount > 0) Icons.Rounded.ThumbUp else Icons.Rounded.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (selectedTipAmount > 0) "已打赏 ¥$selectedTipAmount" else "打赏骑手",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 可展开的打赏金额选择面板
            AnimatedVisibility(
                visible = showTipPanel,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DeliveryColors.Background)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "风雨无阻，给辛苦奔波的骑手一点鼓励",
                        fontSize = 12.sp,
                        color = DeliveryColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2, 5, 8, 10).forEach { amount ->
                            val isSelected = selectedTipAmount == amount
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectTip(amount) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) DeliveryColors.PrimaryOrange else Color.White,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) DeliveryColors.PrimaryOrange else DeliveryColors.CardBorder
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "¥$amount",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else DeliveryColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RiderAvatarPlaceholder(name: String) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFF8F5A), DeliveryColors.PrimaryOrange)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // 矢量骑手头盔轮廓点缀
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = Color.White.copy(alpha = 0.25f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(size.width * 0.14f, size.height * 0.12f),
                size = Size(size.width * 0.72f, size.height * 0.68f)
            )
        }
        Text(
            text = name.take(1),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

// ==========================================
// 模块 4：餐品明细与费用卡片
// ==========================================
@Composable
private fun OrderItemsAndFeeCard(
    shopName: String,
    orderId: String,
    dishes: List<OrderDish>,
    fees: FeeBreakdown,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onShopClick: () -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(250),
        label = "arrowRotation"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DeliveryColors.CardBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = DeliveryColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 店铺名称头部
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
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
                            .background(DeliveryColors.PrimaryOrangeLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = DeliveryColors.PrimaryOrange,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = shopName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeliveryColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "共 ${dishes.sumOf { it.quantity }} 件",
                    fontSize = 12.sp,
                    color = DeliveryColors.TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = DeliveryColors.Divider, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // 4 道餐品列表
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                dishes.forEach { dish ->
                    DishItemRow(dish = dish)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = DeliveryColors.Divider, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // 配送费摘要行
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "配送费",
                    fontSize = 14.sp,
                    color = DeliveryColors.TextSecondary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatPrice(fees.originalDeliveryFee),
                        fontSize = 12.sp,
                        color = DeliveryColors.TextTertiary,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Text(
                        text = formatPrice(fees.deliveryFee),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeliveryColors.TextPrimary
                    )
                }
            }

            // 可点击展开/收起的详细费用明细
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeeDetailRow(label = "餐品小计", value = formatPrice(fees.subtotal))
                    FeeDetailRow(label = "餐盒包装费", value = formatPrice(fees.packagingFee))
                    FeeDetailRow(
                        label = "店铺满减优惠",
                        value = "-${formatPrice(fees.merchantDiscount)}",
                        valueColor = DeliveryColors.PrimaryOrange
                    )
                    FeeDetailRow(
                        label = "平台会员红包",
                        value = "-${formatPrice(fees.couponDiscount)}",
                        valueColor = DeliveryColors.PrimaryOrange
                    )
                    FeeDetailRow(
                        label = "订单编号",
                        value = orderId,
                        valueColor = DeliveryColors.TextTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = DeliveryColors.Divider, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // 实付总价与展开/收起触发器
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleExpand() }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isExpanded) "收起费用明细" else "查看详细费用明细",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeliveryColors.TextSecondary
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = DeliveryColors.TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(arrowRotation)
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "实付 ",
                        fontSize = 13.sp,
                        color = DeliveryColors.TextSecondary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = formatPrice(fees.totalPaid),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeliveryColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun DishItemRow(dish: OrderDish) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 餐品缩略图矢量占位
        DishThumbnailPlaceholder(
            visualType = dish.visualType,
            accentColor = dish.accentColor
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dish.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeliveryColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = dish.spec,
                fontSize = 12.sp,
                color = DeliveryColors.TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatPrice(dish.price * dish.quantity),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DeliveryColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "x${dish.quantity}",
                fontSize = 12.sp,
                color = DeliveryColors.TextTertiary
            )
        }
    }
}

@Composable
private fun DishThumbnailPlaceholder(
    visualType: DishVisualType,
    accentColor: Color
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(32.dp)) {
            val w = size.width
            val h = size.height
            when (visualType) {
                DishVisualType.BOWL -> {
                    // 碗面插画
                    drawArc(
                        color = accentColor,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.1f, h * 0.25f),
                        size = Size(w * 0.8f, h * 0.65f)
                    )
                    drawLine(
                        color = accentColor.copy(alpha = 0.7f),
                        start = Offset(w * 0.25f, h * 0.2f),
                        end = Offset(w * 0.78f, h * 0.08f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
                DishVisualType.DRINK -> {
                    // 饮品杯插画
                    drawRoundRect(
                        color = accentColor,
                        topLeft = Offset(w * 0.25f, h * 0.25f),
                        size = Size(w * 0.5f, h * 0.65f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawLine(
                        color = accentColor.copy(alpha = 0.7f),
                        start = Offset(w * 0.55f, h * 0.25f),
                        end = Offset(w * 0.68f, h * 0.06f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
                DishVisualType.CHICKEN -> {
                    // 小吃金黄块插画
                    drawCircle(
                        color = accentColor,
                        radius = w * 0.26f,
                        center = Offset(w * 0.40f, h * 0.56f)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.75f),
                        radius = w * 0.22f,
                        center = Offset(w * 0.64f, h * 0.42f)
                    )
                }
                DishVisualType.RICE -> {
                    // 米饭碗插画
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.30f,
                        center = Offset(w * 0.5f, h * 0.44f)
                    )
                    drawArc(
                        color = accentColor,
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(w * 0.14f, h * 0.34f),
                        size = Size(w * 0.72f, h * 0.52f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeeDetailRow(
    label: String,
    value: String,
    valueColor: Color = DeliveryColors.TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = DeliveryColors.TextSecondary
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
// 联系骑手弹窗组件
// ==========================================
@Composable
private fun ContactRiderDialog(
    rider: RiderInfo,
    onDismiss: () -> Unit,
    onCallClick: () -> Unit,
    onQuickMessageClick: (String) -> Unit
) {
    val quickMessages = listOf(
        "请放门口即可，谢谢",
        "到了麻烦电话联系我",
        "辛苦了，注意骑行安全"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeliveryColors.CardSurface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "联系骑手 · ${rider.name}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeliveryColors.TextPrimary
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "关闭",
                        tint = DeliveryColors.TextTertiary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "为保护您的隐私，平台将使用虚拟号码转接通话，或发送一键快捷留言：",
                    fontSize = 13.sp,
                    color = DeliveryColors.TextSecondary
                )
                quickMessages.forEach { msg ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onQuickMessageClick(msg) },
                        shape = RoundedCornerShape(12.dp),
                        color = DeliveryColors.Background
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = null,
                                tint = DeliveryColors.PrimaryOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = msg,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = DeliveryColors.TextPrimary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCallClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeliveryColors.PrimaryOrange)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Phone,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "拨打虚拟号", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消", color = DeliveryColors.TextSecondary)
            }
        }
    )
}

private fun formatPrice(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        "¥${amount.toInt()}"
    } else {
        String.format(Locale.getDefault(), "¥%.2f", amount)
    }
}

// ==========================================
// Preview 预览
// ==========================================
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DeliveryOrderTrackingScreenPreview() {
    DeliveryOrderTrackingScreen()
}
```