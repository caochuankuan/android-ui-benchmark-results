### 设计思路

1. **视觉体系与空间层次**：采用「活力暖橙 `#FF6B2B` + 浅灰画布 `#F5F6F8` + 纯白浮层卡片」的现代外卖视觉语言，通过顶部实时地图与订单状态卡片 `-24.dp` 的错层叠压设计，建立清晰的前后景纵深感与信息主次。
2. **自定义矢量实时地图**：使用 Compose `Canvas` 绘制包含街区色块、水系、绿地与主次干道的轻量矢量底图，结合二次贝塞尔曲线渲染完整规划虚线与已配送实线，并通过 `rememberInfiniteTransition` 为骑手位置叠加呼吸脉冲光环及动态距离气泡。
3. **全链路状态联动与动效**：通过 `remember` / `mutableStateOf` 管理配送阶段、倒计时、打赏面板与费用明细状态；点击 4 段式进度条任意节点可联动切换订单状态文案与地图上骑手沿贝塞尔路径的平滑位移（`animateFloatAsState`），同时搭配 `LaunchedEffect` 驱动等宽数字（`tnum`）实时倒计时。
4. **细腻交互反馈与细节打磨**：骑手卡片内置可平滑展开的快捷打赏金额选择条与联系骑手弹窗，餐品卡片为 4 道菜品绘制差异化矢量插画缩略图，并支持带箭头旋转与高度过渡动画（`AnimatedVisibility`）的费用明细展开/收起及全局 `Snackbar` 操作反馈。

```kotlin
package com.example.fooddelivery.tracking

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

// ============================================================================
// 1. 设计规范与配色常量
// ============================================================================

private object DeliveryColors {
    val Background = Color(0xFFF5F6F8)
    val Surface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFEDF0F4)

    val Primary = Color(0xFFFF6B2B)
    val PrimaryDark = Color(0xFFE55317)
    val PrimarySoft = Color(0xFFFFF1EA)
    val PrimaryTrack = Color(0xFFFFD6C2)

    val Emerald = Color(0xFF10B981)
    val EmeraldSoft = Color(0xFFECFDF5)

    val Amber = Color(0xFFF59E0B)
    val AmberSoft = Color(0xFFFFFBEB)

    val TextPrimary = Color(0xFF181C24)
    val TextSecondary = Color(0xFF5E6675)
    val TextTertiary = Color(0xFF949CA9)
    val Divider = Color(0xFFECEFF3)

    // 地图专用色板
    val MapBase = Color(0xFFEEF2F6)
    val MapBlock = Color(0xFFE4EAF1)
    val MapPark = Color(0xFFD6F0E2)
    val MapWater = Color(0xFFD2E8FA)
    val MapRoadMajor = Color(0xFFFFFFFF)
    val MapRoadMinor = Color(0xFFF7F9FC)
    val MapRoadOutline = Color(0xFFDDE3EC)
    val MerchantBlue = Color(0xFF2563EB)
}

// ============================================================================
// 2. 数据模型与 Mock 数据
// ============================================================================

private enum class DishArtType {
    SALAD_BOWL,
    POKE_BOWL,
    MUSHROOM_SOUP,
    SPARKLING_TEA
}

private data class DeliveryStage(
    val label: String,
    val headline: String,
    val subtitle: String,
    val mapBubbleText: String,
    val routeProgress: Float,
    val etaClock: String,
    val remainingSeconds: Int
)

private data class RiderProfile(
    val name: String,
    val badge: String,
    val rating: Double,
    val onTimeRate: String,
    val totalOrders: String,
    val maskedPhone: String
)

private data class DishItem(
    val id: String,
    val name: String,
    val spec: String,
    val quantity: Int,
    val unitPrice: Double,
    val artType: DishArtType
)

private data class OrderFeeSummary(
    val itemsSubtotal: Double,
    val packagingFee: Double,
    val deliveryFee: Double,
    val originalDeliveryFee: Double,
    val promoDiscount: Double,
    val couponDiscount: Double
) {
    val totalPaid: Double
        get() = itemsSubtotal + packagingFee + deliveryFee - promoDiscount - couponDiscount
}

private data class DeliveryOrderMock(
    val orderNumber: String,
    val orderShortCode: String,
    val orderTime: String,
    val paymentMethod: String,
    val storeName: String,
    val storeShortName: String,
    val destinationShortName: String,
    val rider: RiderProfile,
    val stages: List<DeliveryStage>,
    val dishes: List<DishItem>,
    val fees: OrderFeeSummary
)

private val MockDeliveryOrder = DeliveryOrderMock(
    orderNumber = "202612018492031",
    orderShortCode = "#8492",
    orderTime = "13:12:08",
    paymentMethod = "微信支付",
    storeName = "云味轻食坊 · 科技园旗舰店",
    storeShortName = "云味轻食坊",
    destinationShortName = "星河湾 3 栋",
    rider = RiderProfile(
        name = "林志远",
        badge = "专送骑士",
        rating = 4.9,
        onTimeRate = "99.2%",
        totalOrders = "3,280单",
        maskedPhone = "138 **** 6419"
    ),
    stages = listOf(
        DeliveryStage(
            label = "已下单",
            headline = "订单已提交",
            subtitle = "商家已自动接单，正在安排后厨制作",
            mapBubbleText = "等待商家备餐",
            routeProgress = 0.04f,
            etaClock = "13:50",
            remainingSeconds = 22 * 60 + 15
        ),
        DeliveryStage(
            label = "商家备餐",
            headline = "商家备餐中",
            subtitle = "新鲜食材现做中，骑手已到达门店等待取餐",
            mapBubbleText = "骑手已到店取餐",
            routeProgress = 0.14f,
            etaClock = "13:45",
            remainingSeconds = 17 * 60 + 40
        ),
        DeliveryStage(
            label = "配送中",
            headline = "骑手配送中",
            subtitle = "距您约 1.2 公里，骑手正加速赶往您的地址",
            mapBubbleText = "距您 1.2km · 约14分钟",
            routeProgress = 0.64f,
            etaClock = "13:42",
            remainingSeconds = 14 * 60 + 28
        ),
        DeliveryStage(
            label = "已送达",
            headline = "餐品已送达",
            subtitle = "已按要求放置于门外置物架，祝您用餐愉快",
            mapBubbleText = "已安全送达",
            routeProgress = 1.0f,
            etaClock = "13:40",
            remainingSeconds = 0
        )
    ),
    dishes = listOf(
        DishItem(
            id = "d1",
            name = "慢煮嫩鸡胸藜麦能量碗",
            spec = "油醋汁 / 加半颗牛油果 / 少盐",
            quantity = 1,
            unitPrice = 36.0,
            artType = DishArtType.SALAD_BOWL
        ),
        DishItem(
            id = "d2",
            name = "炙烤三文鱼牛油果波奇饭",
            spec = "五谷糙米底 / 微辣蛋黄酱",
            quantity = 1,
            unitPrice = 48.0,
            artType = DishArtType.POKE_BOWL
        ),
        DishItem(
            id = "d3",
            name = "黑松露奶油菌菇浓汤",
            spec = "热饮 / 附赠全麦法棍片",
            quantity = 1,
            unitPrice = 22.0,
            artType = DishArtType.MUSHROOM_SOUP
        ),
        DishItem(
            id = "d4",
            name = "冷萃青提茉莉气泡茶",
            spec = "少冰 / 三分糖 / 大杯 500ml",
            quantity = 1,
            unitPrice = 18.0,
            artType = DishArtType.SPARKLING_TEA
        )
    ),
    fees = OrderFeeSummary(
        itemsSubtotal = 124.0,
        packagingFee = 3.0,
        deliveryFee = 4.0,
        originalDeliveryFee = 6.0,
        promoDiscount = 15.0,
        couponDiscount = 6.0
    )
)

// ============================================================================
// 3. 主页面 Composable
// ============================================================================

@Composable
fun DeliveryOrderTrackingScreen(
    modifier: Modifier = Modifier
) {
    val order = MockDeliveryOrder
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var currentStageIndex by remember { mutableIntStateOf(2) }
    val currentStage = order.stages[currentStageIndex]

    var remainingSeconds by remember(currentStageIndex) {
        mutableIntStateOf(currentStage.remainingSeconds)
    }

    var isFeeExpanded by remember { mutableStateOf(false) }
    var isTipPanelVisible by remember { mutableStateOf(false) }
    var selectedTipAmount by remember { mutableIntStateOf(5) }
    var confirmedTipAmount by remember { mutableIntStateOf(0) }
    var showContactDialog by remember { mutableStateOf(false) }
    var refreshTriggerCount by remember { mutableIntStateOf(0) }

    // 实时倒计时逻辑
    LaunchedEffect(currentStageIndex) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
    }

    fun showToast(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeliveryColors.Background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    containerColor = DeliveryColors.TextPrimary,
                    contentColor = Color.White
                ) {
                    Text(
                        text = data.visuals.message,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = innerPadding.calculateBottomPadding() + 28.dp)
        ) {
            // 模块 1：顶部实时配送地图区域
            DeliveryMapSection(
                orderShortCode = order.orderShortCode,
                storeShortName = order.storeShortName,
                destinationShortName = order.destinationShortName,
                stage = currentStage,
                refreshTriggerCount = refreshTriggerCount,
                onBackClick = { showToast("已返回订单列表") },
                onRefreshClick = {
                    refreshTriggerCount += 1
                    showToast("已刷新骑手实时定位")
                }
            )

            // 主内容卡片流（向上叠压 24.dp 增强视觉层次）
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 模块 2：订单状态核心卡片
                OrderStatusCard(
                    stages = order.stages,
                    currentStageIndex = currentStageIndex,
                    remainingSeconds = remainingSeconds,
                    onStageSelected = { index ->
                        currentStageIndex = index
                    }
                )

                // 模块 3：骑手信息卡片
                RiderInfoCard(
                    rider = order.rider,
                    isTipPanelVisible = isTipPanelVisible,
                    selectedTipAmount = selectedTipAmount,
                    confirmedTipAmount = confirmedTipAmount,
                    onContactClick = { showContactDialog = true },
                    onToggleTipPanel = { isTipPanelVisible = !isTipPanelVisible },
                    onSelectTipAmount = { amount -> selectedTipAmount = amount },
                    onConfirmTip = {
                        confirmedTipAmount = selectedTipAmount
                        isTipPanelVisible = false
                        showToast("已成功打赏骑手 ¥$selectedTipAmount，感谢您的暖心鼓励")
                    }
                )

                // 模块 4：餐品明细与费用卡片
                OrderDetailsCard(
                    order = order,
                    isFeeExpanded = isFeeExpanded,
                    confirmedTipAmount = confirmedTipAmount,
                    onToggleFeeExpanded = { isFeeExpanded = !isFeeExpanded },
                    onCopyOrderNumber = { showToast("订单号 ${order.orderNumber} 已复制") }
                )
            }
        }
    }

    if (showContactDialog) {
        ContactRiderDialog(
            rider = order.rider,
            onDismiss = { showContactDialog = false },
            onCallClick = {
                showContactDialog = false
                showToast("正在使用隐私号码呼叫骑手 ${order.rider.name}...")
            },
            onQuickMessageClick = { quickMsg ->
                showContactDialog = false
                showToast("已向骑手发送：「$quickMsg」")
            }
        )
    }
}

// ============================================================================
// 4. 模块一：顶部实时配送地图区域
// ============================================================================

@Composable
private fun DeliveryMapSection(
    orderShortCode: String,
    storeShortName: String,
    destinationShortName: String,
    stage: DeliveryStage,
    refreshTriggerCount: Int,
    onBackClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = stage.routeProgress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "riderRouteProgress"
    )

    val refreshRotation by animateFloatAsState(
        targetValue = refreshTriggerCount * 360f,
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "refreshIconRotation"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "riderPulseTransition")
    val pulseRadiusFactor by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 2.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadiusFactor"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(326.dp)
            .background(DeliveryColors.MapBase)
    ) {
        // 矢量模拟街道底图 + 贝塞尔配送路径 + 起点/终点/骑手标记
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawStylizedCityMap()

            val merchantPoint = Offset(size.width * 0.18f, size.height * 0.70f)
            val controlPoint = Offset(size.width * 0.46f, size.height * 0.20f)
            val userPoint = Offset(size.width * 0.83f, size.height * 0.36f)

            // 1. 绘制完整规划路线（柔和虚线）
            val fullPath = buildQuadraticPath(merchantPoint, controlPoint, userPoint, 1.0f)
            drawPath(
                path = fullPath,
                color = DeliveryColors.PrimaryTrack,
                style = Stroke(
                    width = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                )
            )

            // 2. 绘制已配送路径（活力橙渐变实线 + 外发光）
            if (animatedProgress > 0.01f) {
                val activePath = buildQuadraticPath(
                    merchantPoint,
                    controlPoint,
                    userPoint,
                    animatedProgress
                )
                drawPath(
                    path = activePath,
                    color = DeliveryColors.Primary.copy(alpha = 0.22f),
                    style = Stroke(
                        width = 11.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    path = activePath,
                    brush = Brush.linearGradient(
                        colors = listOf(DeliveryColors.PrimaryDark, DeliveryColors.Primary),
                        start = merchantPoint,
                        end = userPoint
                    ),
                    style = Stroke(
                        width = 4.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // 3. 商家起点标记
            drawMapPin(
                center = merchantPoint,
                coreColor = DeliveryColors.MerchantBlue,
                ringColor = DeliveryColors.MerchantBlue.copy(alpha = 0.18f)
            )

            // 4. 用户终点标记
            drawMapPin(
                center = userPoint,
                coreColor = DeliveryColors.Emerald,
                ringColor = DeliveryColors.Emerald.copy(alpha = 0.20f)
            )

            // 5. 骑手当前位置标记 + 动态雷达脉冲
            val riderPoint = evalQuadraticBezier(
                merchantPoint,
                controlPoint,
                userPoint,
                animatedProgress
            )
            drawCircle(
                color = DeliveryColors.Primary.copy(alpha = pulseAlpha),
                radius = 15.dp.toPx() * pulseRadiusFactor,
                center = riderPoint
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.12f),
                radius = 16.dp.toPx(),
                center = riderPoint + Offset(0f, 3.dp.toPx())
            )
            drawCircle(
                color = Color.White,
                radius = 15.dp.toPx(),
                center = riderPoint
            )
            drawCircle(
                color = DeliveryColors.Primary,
                radius = 11.dp.toPx(),
                center = riderPoint
            )
            // 骑手中心简约方向头盔图标
            drawCircle(
                color = Color.White,
                radius = 4.2.dp.toPx(),
                center = riderPoint + Offset(0f, -1.dp.toPx())
            )
            drawRoundRect(
                color = Color.White,
                topLeft = riderPoint + Offset(-5.dp.toPx(), 3.dp.toPx()),
                size = Size(10.dp.toPx(), 3.2.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }

        // 商家起点悬浮标签
        MapLocationLabel(
            text = storeShortName,
            dotColor = DeliveryColors.MerchantBlue,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, top = 240.dp)
        )

        // 用户终点悬浮标签
        MapLocationLabel(
            text = destinationShortName,
            dotColor = DeliveryColors.Emerald,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 18.dp, top = 132.dp)
        )

        // 骑手实时气泡标签（跟随进度平滑移动）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            val bubbleOffsetX = (animatedProgress * 150f + 16f).roundToInt()
            val bubbleOffsetY = (165f - animatedProgress * 64f).roundToInt()
            Surface(
                modifier = Modifier
                    .offset { IntOffset(bubbleOffsetX.dp.roundToPx(), bubbleOffsetY.dp.roundToPx()) }
                    .shadow(8.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(alpha = 0.14f)),
                shape = RoundedCornerShape(20.dp),
                color = DeliveryColors.TextPrimary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(DeliveryColors.Primary)
                    )
                    Text(
                        text = stage.mapBubbleText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 底部柔和过渡渐变，自然衔接下方卡片
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(48.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, DeliveryColors.Background)
                    )
                )
        )

        // 顶部透明导航操作栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MapFloatingIconButton(
                onClick = onBackClick,
                contentDescription = "返回"
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回",
                    tint = DeliveryColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, DeliveryColors.CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = DeliveryColors.Primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "实时配送追踪 $orderShortCode",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeliveryColors.TextPrimary
                    )
                }
            }

            MapFloatingIconButton(
                onClick = onRefreshClick,
                contentDescription = "刷新定位"
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "刷新定位",
                    tint = DeliveryColors.TextPrimary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(refreshRotation)
                )
            }
        }
    }
}

@Composable
private fun MapFloatingIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, DeliveryColors.CardBorder),
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun MapLocationLabel(
    text: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.95f),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, DeliveryColors.CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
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

private fun DrawScope.drawStylizedCityMap() {
    val w = size.width
    val h = size.height

    // 绿地公园区域
    drawRoundRect(
        color = DeliveryColors.MapPark,
        topLeft = Offset(w * 0.05f, h * 0.14f),
        size = Size(w * 0.24f, h * 0.25f),
        cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
    )
    drawRoundRect(
        color = DeliveryColors.MapPark,
        topLeft = Offset(w * 0.62f, h * 0.58f),
        size = Size(w * 0.30f, h * 0.24f),
        cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx())
    )

    // 城市建筑街区色块
    val blocks = listOf(
        Pair(Offset(w * 0.34f, h * 0.16f), Size(w * 0.18f, h * 0.18f)),
        Pair(Offset(w * 0.56f, h * 0.12f), Size(w * 0.20f, h * 0.16f)),
        Pair(Offset(w * 0.10f, h * 0.48f), Size(w * 0.22f, h * 0.16f)),
        Pair(Offset(w * 0.38f, h * 0.44f), Size(w * 0.18f, h * 0.22f)),
        Pair(Offset(w * 0.32f, h * 0.72f), Size(w * 0.24f, h * 0.16f))
    )
    blocks.forEach { (topLeft, blockSize) ->
        drawRoundRect(
            color = DeliveryColors.MapBlock,
            topLeft = topLeft,
            size = blockSize,
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
    }

    // 柔和弯曲水系
    val riverPath = Path().apply {
        moveTo(-20f, h * 0.88f)
        cubicTo(
            w * 0.28f, h * 0.82f,
            w * 0.58f, h * 0.50f,
            w + 30f, h * 0.46f
        )
    }
    drawPath(
        path = riverPath,
        color = DeliveryColors.MapWater,
        style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Round)
    )

    // 次干道网格
    val minorRoads = listOf(
        Pair(Offset(0f, h * 0.26f), Offset(w, h * 0.22f)),
        Pair(Offset(0f, h * 0.62f), Offset(w, h * 0.68f)),
        Pair(Offset(w * 0.31f, 0f), Offset(w * 0.28f, h)),
        Pair(Offset(w * 0.76f, 0f), Offset(w * 0.80f, h))
    )
    minorRoads.forEach { (start, end) ->
        drawLine(
            color = DeliveryColors.MapRoadMinor,
            start = start,
            end = end,
            strokeWidth = 6.dp.toPx()
        )
    }

    // 主干道（带描边增强清晰度）
    val majorRoads = listOf(
        Pair(Offset(0f, h * 0.42f), Offset(w, h * 0.36f)),
        Pair(Offset(w * 0.54f, 0f), Offset(w * 0.48f, h))
    )
    majorRoads.forEach { (start, end) ->
        drawLine(
            color = DeliveryColors.MapRoadOutline,
            start = start,
            end = end,
            strokeWidth = 14.dp.toPx()
        )
        drawLine(
            color = DeliveryColors.MapRoadMajor,
            start = start,
            end = end,
            strokeWidth = 11.dp.toPx()
        )
    }
}

private fun DrawScope.drawMapPin(
    center: Offset,
    coreColor: Color,
    ringColor: Color
) {
    drawCircle(
        color = ringColor,
        radius = 15.dp.toPx(),
        center = center
    )
    drawCircle(
        color = Color.White,
        radius = 9.5.dp.toPx(),
        center = center
    )
    drawCircle(
        color = coreColor,
        radius = 6.dp.toPx(),
        center = center
    )
}

private fun evalQuadraticBezier(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    t: Float
): Offset {
    val inv = 1f - t
    val x = inv * inv * p0.x + 2f * inv * t * p1.x + t * t * p2.x
    val y = inv * inv * p0.y + 2f * inv * t * p1.y + t * t * p2.y
    return Offset(x, y)
}

private fun buildQuadraticPath(
    p0: Offset,
    p1: Offset,
    p2: Offset,
    maxT: Float,
    segments: Int = 36
): Path {
    val path = Path()
    path.moveTo(p0.x, p0.y)
    val clampedMax = maxT.coerceIn(0f, 1f)
    for (i in 1..segments) {
        val t = clampedMax * (i.toFloat() / segments)
        val pt = evalQuadraticBezier(p0, p1, p2, t)
        path.lineTo(pt.x, pt.y)
    }
    return path
}

// ============================================================================
// 5. 模块二：订单状态核心卡片（倒计时 + 4 段式交互进度条）
// ============================================================================

@Composable
private fun OrderStatusCard(
    stages: List<DeliveryStage>,
    currentStageIndex: Int,
    remainingSeconds: Int,
    onStageSelected: (Int) -> Unit
) {
    val currentStage = stages[currentStageIndex]
    val isDelivered = currentStageIndex == stages.lastIndex

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(24.dp),
        color = DeliveryColors.Surface,
        border = BorderStroke(1.dp, DeliveryColors.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // 顶部状态与准时保障标签
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimatedContent(
                    targetState = currentStage.headline,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                    label = "statusHeadline"
                ) { title ->
                    Text(
                        text = title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeliveryColors.TextPrimary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DeliveryColors.EmeraldSoft
                ) {
                    Text(
                        text = if (isDelivered) "准时送达" else "准时达保障",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeliveryColors.Emerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = currentStage.subtitle,
                fontSize = 13.sp,
                color = DeliveryColors.TextSecondary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 预计送达时间高亮倒计时横幅
            val bannerBg = if (isDelivered) DeliveryColors.EmeraldSoft else DeliveryColors.PrimarySoft
            val bannerAccent = if (isDelivered) DeliveryColors.Emerald else DeliveryColors.Primary

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = bannerBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isDelivered) "实际送达时间" else "预计送达时间",
                            fontSize = 11.sp,
                            color = DeliveryColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isDelivered) {
                                "今日 ${currentStage.etaClock}"
                            } else {
                                "${currentStage.etaClock} 前送达"
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeliveryColors.TextPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = bannerAccent
                    ) {
                        val minutes = remainingSeconds / 60
                        val seconds = remainingSeconds % 60
                        val badgeText = if (isDelivered) {
                            "已完成"
                        } else {
                            String.format(Locale.US, "剩余 %02d:%02d", minutes, seconds)
                        }
                        Text(
                            text = badgeText,
                            style = TextStyle(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontFeatureSettings = "tnum"
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4 段式订单进度条（支持点击切换预览状态）
            OrderProgressStepper(
                stages = stages,
                currentStageIndex = currentStageIndex,
                onStageSelected = onStageSelected
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "点击进度节点可实时预览不同配送阶段与地图路径",
                fontSize = 11.sp,
                color = DeliveryColors.TextTertiary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun OrderProgressStepper(
    stages: List<DeliveryStage>,
    currentStageIndex: Int,
    onStageSelected: (Int) -> Unit
) {
    val targetFraction = if (stages.size > 1) {
        currentStageIndex.toFloat() / (stages.size - 1)
    } else {
        1f
    }
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "stepperTrackFraction"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp),
            contentAlignment = Alignment.Center
        ) {
            // 底层连接轨道与高亮填充轨道
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(4.dp)
            ) {
                val trackY = size.height / 2f
                drawLine(
                    color = DeliveryColors.Divider,
                    start = Offset(0f, trackY),
                    end = Offset(size.width, trackY),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = DeliveryColors.Primary,
                    start = Offset(0f, trackY),
                    end = Offset(size.width * animatedFraction, trackY),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 4 个状态节点
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                stages.forEachIndexed { index, _ ->
                    val isCompleted = index < currentStageIndex
                    val isCurrent = index == currentStageIndex

                    val nodeSize by animateDpAsState(
                        targetValue = if (isCurrent) 24.dp else 18.dp,
                        animationSpec = tween(250),
                        label = "nodeSize_$index"
                    )
                    val nodeBg by animateColorAsState(
                        targetValue = when {
                            isCompleted || isCurrent -> DeliveryColors.Primary
                            else -> Color.White
                        },
                        animationSpec = tween(250),
                        label = "nodeBg_$index"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isCurrent -> DeliveryColors.PrimaryTrack
                            isCompleted -> DeliveryColors.Primary
                            else -> DeliveryColors.Divider
                        },
                        animationSpec = tween(250),
                        label = "nodeBorder_$index"
                    )

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onStageSelected(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(nodeSize)
                                .clip(CircleShape)
                                .background(nodeBg)
                                .border(
                                    width = if (isCurrent) 3.dp else 2.dp,
                                    color = borderColor,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            } else if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 节点文案标签
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stages.forEachIndexed { index, stage ->
                val isActive = index <= currentStageIndex
                val isCurrent = index == currentStageIndex
                Text(
                    text = stage.label,
                    fontSize = 12.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isCurrent -> DeliveryColors.Primary
                        isActive -> DeliveryColors.TextPrimary
                        else -> DeliveryColors.TextTertiary
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onStageSelected(index) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// ============================================================================
// 6. 模块三：骑手信息卡片（含联系与交互式打赏面板）
// ============================================================================

@Composable
private fun RiderInfoCard(
    rider: RiderProfile,
    isTipPanelVisible: Boolean,
    selectedTipAmount: Int,
    confirmedTipAmount: Int,
    onContactClick: () -> Unit,
    onToggleTipPanel: () -> Unit,
    onSelectTipAmount: (Int) -> Unit,
    onConfirmTip: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.05f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = DeliveryColors.Surface,
        border = BorderStroke(1.dp, DeliveryColors.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 骑手矢量头像占位
                RiderAvatarPlaceholder(modifier = Modifier.size(52.dp))

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = rider.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeliveryColors.TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DeliveryColors.PrimarySoft
                        ) {
                            Text(
                                text = rider.badge,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeliveryColors.Primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 服务评分与准时率标签
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DeliveryColors.AmberSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = DeliveryColors.Amber,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${rider.rating}分",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }

                        Text(
                            text = "准时率 ${rider.onTimeRate} · ${rider.totalOrders}",
                            fontSize = 12.sp,
                            color = DeliveryColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 快捷操作按钮行：联系骑手 & 打赏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onContactClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DeliveryColors.Divider),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DeliveryColors.TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = DeliveryColors.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "联系骑手",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                val isTipped = confirmedTipAmount > 0
                Button(
                    onClick = onToggleTipPanel,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTipped) DeliveryColors.EmeraldSoft else DeliveryColors.PrimarySoft,
                        contentColor = if (isTipped) DeliveryColors.Emerald else DeliveryColors.Primary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = if (isTipped) Icons.Rounded.ThumbUp else Icons.Rounded.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTipped) "已打赏 ¥$confirmedTipAmount" else "打赏骑手",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 可展开的打赏金额选择面板
            AnimatedVisibility(
                visible = isTipPanelVisible,
                enter = expandVertically(tween(260)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(220)) + fadeOut(tween(180))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DeliveryColors.Background)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "选择打赏金额，100% 归骑手所有",
                        fontSize = 12.sp,
                        color = DeliveryColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val tipOptions = listOf(2, 5, 8, 10)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tipOptions.forEach { amount ->
                            val selected = selectedTipAmount == amount
                            Surface(
                                onClick = { onSelectTipAmount(amount) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) DeliveryColors.Primary else Color.White,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) DeliveryColors.Primary else DeliveryColors.Divider
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "¥$amount",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else DeliveryColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onConfirmTip,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeliveryColors.Primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "确认打赏 ¥$selectedTipAmount",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RiderAvatarPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFFE4D6), Color(0xFFFFC5A8))
                )
            )
            .border(2.dp, DeliveryColors.PrimarySoft, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // 骑手制服肩部
            drawCircle(
                color = DeliveryColors.Primary,
                radius = w * 0.36f,
                center = Offset(w * 0.50f, h * 0.92f)
            )
            // 头部
            drawCircle(
                color = Color(0xFFFFD8B8),
                radius = w * 0.21f,
                center = Offset(w * 0.50f, h * 0.44f)
            )
            // 安全头盔
            drawArc(
                color = DeliveryColors.TextPrimary,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.26f, h * 0.18f),
                size = Size(w * 0.48f, h * 0.44f)
            )
            // 头盔护目镜高光
            drawRoundRect(
                color = DeliveryColors.Primary,
                topLeft = Offset(w * 0.34f, h * 0.34f),
                size = Size(w * 0.32f, h * 0.08f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
    }
}

// ============================================================================
// 7. 模块四：餐品明细与费用卡片（支持展开/收起详细费用）
// ============================================================================

@Composable
private fun OrderDetailsCard(
    order: DeliveryOrderMock,
    isFeeExpanded: Boolean,
    confirmedTipAmount: Int,
    onToggleFeeExpanded: () -> Unit,
    onCopyOrderNumber: () -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (isFeeExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "feeExpandArrow"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.05f)
            ),
        shape = RoundedCornerShape(20.dp),
        color = DeliveryColors.Surface,
        border = BorderStroke(1.dp, DeliveryColors.CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // 店铺标题栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DeliveryColors.PrimarySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = DeliveryColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = order.storeName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeliveryColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "共 ${order.dishes.sumOf { it.quantity }} 件",
                    fontSize = 12.sp,
                    color = DeliveryColors.TextTertiary,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = DeliveryColors.Divider)
            Spacer(modifier = Modifier.height(14.dp))

            // 4 道餐品列表
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                order.dishes.forEach { dish ->
                    DishItemRow(dish = dish)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = DeliveryColors.Divider)
            Spacer(modifier = Modifier.height(12.dp))

            // 配送费摘要与展开/收起按钮
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToggleFeeExpanded() }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "专送配送费",
                        fontSize = 13.sp,
                        color = DeliveryColors.TextSecondary
                    )
                    Text(
                        text = formatCurrency(order.fees.originalDeliveryFee),
                        fontSize = 12.sp,
                        color = DeliveryColors.TextTertiary,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Text(
                        text = formatCurrency(order.fees.deliveryFee),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeliveryColors.TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isFeeExpanded) "收起明细" else "费用明细",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeliveryColors.Primary
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = DeliveryColors.Primary,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(arrowRotation)
                    )
                }
            }

            // 可折叠详细费用明细
            AnimatedVisibility(
                visible = isFeeExpanded,
                enter = expandVertically(tween(260)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(220)) + fadeOut(tween(160))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DeliveryColors.Background)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeeBreakdownRow(
                        label = "餐品小计",
                        value = formatCurrency(order.fees.itemsSubtotal)
                    )
                    FeeBreakdownRow(
                        label = "环保打包费",
                        value = formatCurrency(order.fees.packagingFee)
                    )
                    FeeBreakdownRow(
                        label = "专送配送费",
                        value = formatCurrency(order.fees.deliveryFee)
                    )
                    FeeBreakdownRow(
                        label = "满减优惠",
                        value = "-${formatCurrency(order.fees.promoDiscount)}",
                        valueColor = DeliveryColors.Primary
                    )
                    FeeBreakdownRow(
                        label = "会员神券抵扣",
                        value = "-${formatCurrency(order.fees.couponDiscount)}",
                        valueColor = DeliveryColors.Primary
                    )
                    if (confirmedTipAmount > 0) {
                        FeeBreakdownRow(
                            label = "骑手打赏（另付）",
                            value = "+¥$confirmedTipAmount.00",
                            valueColor = DeliveryColors.Emerald
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 实付总价行
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val totalSaved = order.fees.promoDiscount + order.fees.couponDiscount +
                    (order.fees.originalDeliveryFee - order.fees.deliveryFee)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = DeliveryColors.PrimarySoft
                ) {
                    Text(
                        text = "已优惠 ${formatCurrency(totalSaved)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeliveryColors.Primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "实付合计 ",
                        fontSize = 13.sp,
                        color = DeliveryColors.TextSecondary,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = formatCurrency(order.fees.totalPaid),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeliveryColors.TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 1.dp, color = DeliveryColors.Divider)
            Spacer(modifier = Modifier.height(12.dp))

            // 订单元数据信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "订单编号：${order.orderNumber}",
                        fontSize = 11.sp,
                        color = DeliveryColors.TextTertiary
                    )
                    Text(
                        text = "下单时间：${order.orderTime} · ${order.paymentMethod}",
                        fontSize = 11.sp,
                        color = DeliveryColors.TextTertiary
                    )
                }

                Surface(
                    onClick = onCopyOrderNumber,
                    shape = RoundedCornerShape(8.dp),
                    color = DeliveryColors.Background,
                    border = BorderStroke(1.dp, DeliveryColors.Divider)
                ) {
                    Text(
                        text = "复制",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeliveryColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DishItemRow(dish: DishItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DishThumbnailPlaceholder(
            artType = dish.artType,
            modifier = Modifier.size(56.dp)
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
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dish.spec,
                fontSize = 12.sp,
                color = DeliveryColors.TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "x${dish.quantity}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = DeliveryColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = formatCurrency(dish.unitPrice * dish.quantity),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = DeliveryColors.TextPrimary
        )
    }
}

@Composable
private fun DishThumbnailPlaceholder(
    artType: DishArtType,
    modifier: Modifier = Modifier
) {
    val bgBrush = when (artType) {
        DishArtType.SALAD_BOWL -> Brush.linearGradient(listOf(Color(0xFFE8FAF0), Color(0xFFC8F2DB)))
        DishArtType.POKE_BOWL -> Brush.linearGradient(listOf(Color(0xFFFFEFE6), Color(0xFFFFD8C4)))
        DishArtType.MUSHROOM_SOUP -> Brush.linearGradient(listOf(Color(0xFFFFF6E5), Color(0xFFFBE4BC)))
        DishArtType.SPARKLING_TEA -> Brush.linearGradient(listOf(Color(0xFFE6F8F5), Color(0xFFC2EFE7)))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.dp, Color.Black.copy(alpha = 0.04f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (artType) {
                DishArtType.SALAD_BOWL -> {
                    // 碗体与健康沙拉配料
                    drawCircle(Color.White, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.54f))
                    drawCircle(Color(0xFF34D399), radius = w * 0.14f, center = Offset(w * 0.42f, h * 0.48f))
                    drawCircle(Color(0xFFF59E0B), radius = w * 0.12f, center = Offset(w * 0.59f, h * 0.52f))
                    drawCircle(Color(0xFFFB7185), radius = w * 0.08f, center = Offset(w * 0.48f, h * 0.62f))
                }
                DishArtType.POKE_BOWL -> {
                    // 波奇饭与三文鱼块
                    drawCircle(Color.White, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.52f))
                    drawRoundRect(
                        color = Color(0xFFFF7A45),
                        topLeft = Offset(w * 0.32f, h * 0.38f),
                        size = Size(w * 0.18f, h * 0.14f),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFF10B981),
                        topLeft = Offset(w * 0.52f, h * 0.44f),
                        size = Size(w * 0.16f, h * 0.16f),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawCircle(Color(0xFFFBBF24), radius = w * 0.08f, center = Offset(w * 0.44f, h * 0.60f))
                }
                DishArtType.MUSHROOM_SOUP -> {
                    // 奶油浓汤碗与点缀
                    drawCircle(Color.White, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.52f))
                    drawCircle(Color(0xFFE8C589), radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.52f))
                    drawCircle(Color(0xFFFFFBF2), radius = w * 0.10f, center = Offset(w * 0.48f, h * 0.50f))
                    drawCircle(Color(0xFF10B981), radius = w * 0.04f, center = Offset(w * 0.56f, h * 0.56f))
                }
                DishArtType.SPARKLING_TEA -> {
                    // 冷萃气泡茶杯与吸管
                    drawLine(
                        color = Color(0xFF059669),
                        start = Offset(w * 0.58f, h * 0.16f),
                        end = Offset(w * 0.50f, h * 0.42f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.92f),
                        topLeft = Offset(w * 0.32f, h * 0.32f),
                        size = Size(w * 0.36f, h * 0.48f),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFF34D399).copy(alpha = 0.72f),
                        topLeft = Offset(w * 0.36f, h * 0.46f),
                        size = Size(w * 0.28f, h * 0.30f),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
private fun FeeBreakdownRow(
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
            fontSize = 12.sp,
            color = DeliveryColors.TextSecondary
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}

// ============================================================================
// 8. 联系骑手交互弹窗与工具函数
// ============================================================================

@Composable
private fun ContactRiderDialog(
    rider: RiderProfile,
    onDismiss: () -> Unit,
    onCallClick: () -> Unit,
    onQuickMessageClick: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        containerColor = Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    tint = DeliveryColors.Primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "联系骑手 ${rider.name}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeliveryColors.TextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "隐私保护已开启，将通过虚拟号 ${rider.maskedPhone} 联系骑手。",
                    fontSize = 13.sp,
                    color = DeliveryColors.TextSecondary,
                    lineHeight = 19.sp
                )
                val quickReplies = listOf(
                    "请放门口置物架，不用敲门",
                    "到达楼下后请给我打个电话"
                )
                quickReplies.forEach { reply ->
                    Surface(
                        onClick = { onQuickMessageClick(reply) },
                        shape = RoundedCornerShape(10.dp),
                        color = DeliveryColors.Background,
                        border = BorderStroke(1.dp, DeliveryColors.Divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "快捷留言：$reply",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = DeliveryColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCallClick,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeliveryColors.Primary)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "拨打电话", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消", color = DeliveryColors.TextSecondary)
            }
        }
    )
}

private fun formatCurrency(amount: Double): String {
    return String.format(Locale.US, "¥%.2f", amount)
}

// ============================================================================
// 9. Preview 预览
// ============================================================================

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DeliveryOrderTrackingScreenPreview() {
    MaterialTheme {
        DeliveryOrderTrackingScreen()
    }
}
```