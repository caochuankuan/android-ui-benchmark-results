### 设计思路简述

1. **视觉与色彩体系**：采用高食欲感与行动力的“暖阳橙（`#FF6B2C`）”作为主品牌色，搭配清新低饱和度的浅绿地图底色与云雾灰页面背景（`#F5F7FA`），通过纯白大圆角卡片（`20.dp`）建立通透、轻盈的现代视觉质感。
2. **空间布局与动线层级**：采用“沉浸式实时地图顶栏 + 悬浮层叠式核心状态卡 + 骑手服务卡 + 餐品账单卡”的纵向流式架构，利用卡片向上微叠（`-24.dp` 视觉衔接）强化地图与订单状态的关联性，将用户最关心的预计送达时间置于第一视觉焦点。
3. **矢量地图精细绘制**：基于 Jetpack Compose `Canvas` 与德卡斯特里奥（De Casteljau）贝塞尔曲线分割算法，纯代码绘制街区肌理、水系绿地、起终点锚点，并精确切分“已行驶实线轨迹”与“待行驶虚线弧线”，配合无限循环脉冲动画呈现骑手实时动态。
4. **真实状态交互与微动效**：支持点击订单阶段节点实时预览配送全流程并驱动地图骑手平滑位移，内置“联系骑手快捷留言”、“多档位心意打赏”及“账单明细平滑展开/收起”等完整状态响应与过渡动画，兼顾工程严谨性与交互愉悦度。

```kotlin
package com.example.deliverytracker.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ============================================================================
// 1. 配色方案与设计规范常量 (Design Tokens)
// ============================================================================
private object DeliveryPalette {
    val BrandOrange = Color(0xFFFF6B2C)
    val BrandOrangeDark = Color(0xFFE85517)
    val BrandOrangeSoft = Color(0xFFFFF1EB)
    val BrandOrangeBorder = Color(0xFFFFD5C2)

    val AccentGreen = Color(0xFF18B26B)
    val AccentGreenSoft = Color(0xFFE8F8F0)
    val AccentAmber = Color(0xFFFFA928)
    val AccentAmberSoft = Color(0xFFFFF7E6)
    val AccentBlue = Color(0xFF2B7AFB)

    val PageBackground = Color(0xFFF5F7FA)
    val CardSurface = Color(0xFFFFFFFF)
    val SubtleSurface = Color(0xFFF8F9FB)
    val DividerLine = Color(0xFFEEF1F5)

    val TextPrimary = Color(0xFF1A1D24)
    val TextSecondary = Color(0xFF5E6675)
    val TextTertiary = Color(0xFF949CA9)

    // 地图专属柔和色彩
    val MapLandBase = Color(0xFFEAF1EC)
    val MapParkArea = Color(0xFFD6EBD9)
    val MapWaterRiver = Color(0xFFCFE6F7)
    val MapBuildingBlock = Color(0xFFE1E8E4)
    val MapRoadMinor = Color(0xFFFDFEFE)
    val MapRoadMajor = Color(0xFFFFFFFF)
    val MapRoadOutline = Color(0xFFD8E1DC)
}

private object Dimens {
    val CardCorner = 20.dp
    val InnerCorner = 14.dp
    val PillCorner = 50.dp
    val ScreenHorizontal = 16.dp
    val CardPadding = 18.dp
    val SectionGap = 12.dp
}

// ============================================================================
// 2. 数据模型与 Mock 数据 (Models & Mock Data)
// ============================================================================
enum class OrderStage(
    val index: Int,
    val shortLabel: String,
    val statusTitle: String,
    val statusSubtitle: String,
    val remainingMinutes: Int,
    val mapProgress: Float
) {
    ORDERED(
        index = 0,
        shortLabel = "已下单",
        statusTitle = "商家已接单，准备制作",
        statusSubtitle = "订单已准时推送至后厨，享受准时宝保障",
        remainingMinutes = 32,
        mapProgress = 0.0f
    ),
    PREPARING(
        index = 1,
        shortLabel = "商家备餐",
        statusTitle = "主厨正在精心烹制餐品",
        statusSubtitle = "骑手陈师傅已到达商圈，等待取餐出发",
        remainingMinutes = 24,
        mapProgress = 0.12f
    ),
    DELIVERING(
        index = 2,
        shortLabel = "配送中",
        statusTitle = "骑手正在快马加鞭配送中",
        statusSubtitle = "全程恒温餐箱保温，准时送达率 99.4%",
        remainingMinutes = 12,
        mapProgress = 0.64f
    ),
    ARRIVED(
        index = 3,
        shortLabel = "已送达",
        statusTitle = "餐品已安全送达您的手中",
        statusSubtitle = "感谢您的信任与支持，祝您用餐愉快",
        remainingMinutes = 0,
        mapProgress = 1.0f
    )
}

data class RiderProfile(
    val name: String,
    val badgeTitle: String,
    val rating: String,
    val onTimeRate: String,
    val vehiclePlate: String,
    val maskedPhone: String
)

data class FoodOrderItem(
    val id: Int,
    val name: String,
    val spec: String,
    val quantity: Int,
    val unitPrice: Double,
    val originalPrice: Double?,
    val thumbBgStart: Color,
    val thumbBgEnd: Color,
    val thumbAccent: Color
)

data class FeeBreakdown(
    val packagingFee: Double,
    val deliveryFee: Double,
    val storeDiscount: Double,
    val vipRedPacket: Double
)

private object MockOrderRepository {
    const val storeName = "轻食主义 · 炙烤谷饲牛排碗（科技园旗舰店）"
    const val orderNumber = "NO. 8849 2026 1201"
    const val destinationName = "南山科技生态园 10 栋 B 座 18F"

    val rider = RiderProfile(
        name = "陈泽楷",
        badgeTitle = "五星专送骑士",
        rating = "4.98",
        onTimeRate = "准时率 99.6%",
        vehiclePlate = "粤B·E68291",
        maskedPhone = "138 **** 6721"
    )

    val foodItems = listOf(
        FoodOrderItem(
            id = 1,
            name = "炙烤安格斯谷饲牛排能量碗",
            spec = "五分熟 · 黑椒海盐汁 · 加温泉蛋",
            quantity = 1,
            unitPrice = 46.0,
            originalPrice = 58.0,
            thumbBgStart = Color(0xFFFFEFE8),
            thumbBgEnd = Color(0xFFFFD8C7),
            thumbAccent = Color(0xFFD9532F)
        ),
        FoodOrderItem(
            id = 2,
            name = "牛油果烟熏三文鱼全麦贝果",
            spec = "现烘全麦圈 · 低脂希腊酸奶酱",
            quantity = 1,
            unitPrice = 32.0,
            originalPrice = null,
            thumbBgStart = Color(0xFFE9F8EF),
            thumbBgEnd = Color(0xFFC8EED8),
            thumbAccent = Color(0xFF289E63)
        ),
        FoodOrderItem(
            id = 3,
            name = "迷迭香脆烤南瓜羽衣甘蓝温沙拉",
            spec = "标准份 · 油醋汁分装",
            quantity = 1,
            unitPrice = 22.0,
            originalPrice = 26.0,
            thumbBgStart = Color(0xFFFFF8E5),
            thumbBgEnd = Color(0xFFFFEAB5),
            thumbAccent = Color(0xFFE69317)
        ),
        FoodOrderItem(
            id = 4,
            name = "鲜榨羽衣甘蓝青苹冷压蔬果汁",
            spec = "大杯 500ml · 去冰 · 不额外加糖",
            quantity = 2,
            unitPrice = 16.0,
            originalPrice = 19.0,
            thumbBgStart = Color(0xFFECF9F2),
            thumbBgEnd = Color(0xFFD0F2DF),
            thumbAccent = Color(0xFF1FA668)
        )
    )

    val feeBreakdown = FeeBreakdown(
        packagingFee = 3.5,
        deliveryFee = 4.5,
        storeDiscount = 15.0,
        vipRedPacket = 8.0
    )

    val quickMessages = listOf(
        "放前台外卖架即可，谢谢",
        "到楼下请电话联系我",
        "不着急，骑行注意安全"
    )

    val tipOptions = listOf(2, 5, 8, 15)
}

// ============================================================================
// 3. 主页面 Composable (Main Screen)
// ============================================================================
@Composable
fun FoodDeliveryTrackingScreen() {
    val scrollState = rememberScrollState()

    // 页面核心交互状态
    var currentStage by remember { mutableStateOf(OrderStage.DELIVERING) }
    var refreshCount by remember { mutableIntStateOf(0) }
    var isContactPanelExpanded by remember { mutableStateOf(false) }
    var selectedQuickMessage by remember { mutableStateOf<String?>(null) }
    var isDialFeedbackVisible by remember { mutableStateOf(false) }

    var isTipPanelExpanded by remember { mutableStateOf(false) }
    var selectedTipOption by remember { mutableIntStateOf(5) }
    var confirmedTipAmount by remember { mutableIntStateOf(0) }

    var isFeeDetailExpanded by remember { mutableStateOf(false) }

    // 地图骑手轨迹平滑动画进度
    val animatedMapProgress by animateFloatAsState(
        targetValue = currentStage.mapProgress,
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "RiderMapProgressAnimation"
    )

    // 计算剩余配送距离（随动画进度实时响应）
    val remainingMeters = ((1f - animatedMapProgress) * 1850).toInt().coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeliveryPalette.PageBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding()
        ) {
            // 模块 1：顶部实时配送地图占位区域
            DeliveryLiveMapHeader(
                stage = currentStage,
                animatedProgress = animatedMapProgress,
                remainingMeters = remainingMeters,
                refreshCount = refreshCount,
                onRefreshClick = { refreshCount++ }
            )

            // 下方主体卡片流（向上微叠 26.dp 与地图自然衔接）
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-26).dp)
                    .padding(horizontal = Dimens.ScreenHorizontal),
                verticalArrangement = Arrangement.spacedBy(Dimens.SectionGap)
            ) {
                // 模块 2：订单状态核心卡片（支持点击进度节点切换状态演示）
                OrderStatusHeroCard(
                    currentStage = currentStage,
                    confirmedTipAmount = confirmedTipAmount,
                    onStageSelected = { selectedStage ->
                        currentStage = selectedStage
                    }
                )

                // 模块 3：骑手信息与快捷操作卡片
                RiderServiceCard(
                    rider = MockOrderRepository.rider,
                    currentStage = currentStage,
                    isContactExpanded = isContactPanelExpanded,
                    selectedQuickMsg = selectedQuickMessage,
                    isDialFeedbackVisible = isDialFeedbackVisible,
                    isTipExpanded = isTipPanelExpanded,
                    selectedTipOption = selectedTipOption,
                    confirmedTipAmount = confirmedTipAmount,
                    onToggleContact = {
                        isContactPanelExpanded = !isContactPanelExpanded
                        if (isContactPanelExpanded) isTipPanelExpanded = false
                    },
                    onToggleTip = {
                        isTipPanelExpanded = !isTipPanelExpanded
                        if (isTipPanelExpanded) isContactPanelExpanded = false
                    },
                    onSendQuickMessage = { msg ->
                        selectedQuickMessage = msg
                    },
                    onSimulateDial = {
                        isDialFeedbackVisible = true
                    },
                    onDismissDialFeedback = {
                        isDialFeedbackVisible = false
                    },
                    onSelectTipOption = { amount ->
                        selectedTipOption = amount
                    },
                    onConfirmTip = {
                        confirmedTipAmount += selectedTipOption
                        isTipPanelExpanded = false
                    }
                )

                // 模块 4：餐品明细与费用卡片（支持展开/收起费用明细）
                OrderItemsAndBillingCard(
                    storeName = MockOrderRepository.storeName,
                    orderNumber = MockOrderRepository.orderNumber,
                    destination = MockOrderRepository.destinationName,
                    items = MockOrderRepository.foodItems,
                    feeBreakdown = MockOrderRepository.feeBreakdown,
                    confirmedTipAmount = confirmedTipAmount,
                    isFeeExpanded = isFeeDetailExpanded,
                    onToggleFeeExpand = { isFeeDetailExpanded = !isFeeDetailExpanded }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // 顶部沉浸式悬浮导航栏
        FloatingTopNavigationBar(
            refreshCount = refreshCount,
            onRefresh = { refreshCount++ }
        )
    }
}

// ============================================================================
// 4. 子组件拆分一：顶部实时配送地图区域 (Simulated Vector/Canvas Map)
// ============================================================================
@Composable
private fun FloatingTopNavigationBar(
    refreshCount: Int,
    onRefresh: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 返回按钮
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.92f),
            shadowElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.65f, size.height * 0.18f)
                        lineTo(size.width * 0.28f, size.height * 0.50f)
                        lineTo(size.width * 0.65f, size.height * 0.82f)
                    }
                    drawPath(
                        path = path,
                        color = DeliveryPalette.TextPrimary,
                        style = Stroke(
                            width = 2.2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }

        // 中央实时定位胶囊标签
        Surface(
            shape = RoundedCornerShape(Dimens.PillCorner),
            color = Color.White.copy(alpha = 0.92f),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LivePulseDot(color = DeliveryPalette.AccentGreen)
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = if (refreshCount == 0) "GPS 实时追踪中" else "位置刚刚更新 ($refreshCount)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DeliveryPalette.TextPrimary
                )
            }
        }

        // 刷新定位按钮
        Surface(
            onClick = onRefresh,
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.92f),
            shadowElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "刷新定位",
                    tint = DeliveryPalette.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun DeliveryLiveMapHeader(
    stage: OrderStage,
    animatedProgress: Float,
    remainingMeters: Int,
    refreshCount: Int,
    onRefreshClick: () -> Unit
) {
