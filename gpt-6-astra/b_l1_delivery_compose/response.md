页面以「奶油白 + 深松绿」为主色，搭配少量橙色强调配送进度和预计送达时间，营造温暖、清晰的外卖服务体验。顶部通过 Canvas 绘制街道、公园、配送路线与骑手位置，并让地图上的信息标签与订单卡片形成连贯的视觉层级。下方采用统一圆角卡片组织配送进度、骑手服务和餐品费用，突出当前最需要关注的信息。倒计时、地图视图切换、费用展开、联系骑手和打赏均具有真实状态反馈与动画；示例使用本地 Mock 数据，可直接放入启用 Material 3 的 Jetpack Compose 工程运行。

```kotlin
package com.example.deliverytracking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private object DeliveryColors {
    val Background = Color(0xFFF6F5EF)
    val Paper = Color(0xFFFFFFFF)
    val Ink = Color(0xFF213C32)
    val Green = Color(0xFF287255)
    val SoftGreen = Color(0xFFEAF2EA)
    val Muted = Color(0xFF859087)
    val Line = Color(0xFFECEF E8.toInt())
    val Orange = Color(0xFFD97438)
    val SoftOrange = Color(0xFFFFF0E4)
    val Map = Color(0xFFECEFE3)
    val Park = Color(0xFFD8E5CD)
}

private data class Meal(
    val id: Int,
    val name: String,
    val specification: String,
    val quantity: Int,
    val priceInCents: Int,
    val color: Color
)

private val mockMeals = listOf(
    Meal(
        id = 1,
        name = "照烧鸡腿能量碗",
        specification = "标准份 · 糙米饭 · 少酱",
        quantity = 1,
        priceInCents = 3200,
        color = Color(0xFFBB793F)
    ),
    Meal(
        id = 2,
        name = "牛油果鲜蔬沙拉",
        specification = "标准份 · 油醋汁",
        quantity = 1,
        priceInCents = 2200,
        color = Color(0xFF91AD56)
    ),
    Meal(
        id = 3,
        name = "南瓜浓汤",
        specification = "250ml · 温热",
        quantity = 1,
        priceInCents = 1200,
        color = Color(0xFFE4AA4D)
    ),
    Meal(
        id = 4,
        name = "青柠气泡水",
        specification = "350ml · 少冰",
        quantity = 1,
        priceInCents = 1000,
        color = Color(0xFF9DBB6A)
    )
)

private const val DeliveryFee = 400
private const val PackagingFee = 200
private const val Discount = 1000

private fun money(cents: Int): String =
    String.format(Locale.CHINA, "¥%.2f", cents / 100.0)

private fun countdown(seconds: Int): String =
    String.format(Locale.CHINA, "%02d:%02d", seconds / 60, seconds % 60)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DeliveryTrackingTheme {
                DeliveryTrackingPage()
            }
        }
    }
}

@Composable
private fun DeliveryTrackingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = DeliveryColors.Green,
            onPrimary = Color.White,
            background = DeliveryColors.Background,
            onBackground = DeliveryColors.Ink,
            surface = DeliveryColors.Paper,
            onSurface = DeliveryColors.Ink,
            secondary = DeliveryColors.Orange,
            outline = DeliveryColors.Muted
        ),
        content = content
    )
}

@Composable
fun DeliveryTrackingPage() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var remainingSeconds by remember { mutableIntStateOf(18 * 60 + 32) }
    var followRider by remember { mutableStateOf(false) }
    var showContact by remember { mutableStateOf(false) }
    var showTip by remember { mutableStateOf(false) }
    var selectedTip by remember { mutableIntStateOf(3) }
    var tippedAmount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
        }
    }

    fun notifyUser(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = DeliveryColors.Background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeliveryColors.Background)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "订单追踪",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeliveryColors.Ink
                    )
                    Text(
                        text = "ORDER #202506180826",
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        color = DeliveryColors.Muted,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = DeliveryColors.SoftGreen
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier
                                .size(6.dp)
                                .background(DeliveryColors.Green, CircleShape)
                        )
                        Text(
                            text = "配送进行中",
                            fontSize = 11.sp,
                            color = DeliveryColors.Green,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            DeliveryMap(
                followRider = followRider,
                onToggleFollow = { followRider = !followRider }
            )

            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StatusCard(remainingSeconds = remainingSeconds)

                RiderCard(
                    tippedAmount = tippedAmount,
                    onContact = { showContact = true },
                    onTip = { showTip = true }
                )

                OrderDetailsCard()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "用心送好每一餐",
                        fontSize = 12.sp,
                        letterSpacing = 3.sp,
                        color = DeliveryColors.Muted
                    )
                }

                Text(
                    text = "演示订单 · 地图、位置与配送状态均为模拟数据",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    fontSize = 10.sp,
                    color = DeliveryColors.Muted
                )
            }
        }
    }

    if (showContact) {
        AlertDialog(
            onDismissRequest = { showContact = false },
            containerColor = DeliveryColors.Paper,
            title = {
                Text(
                    text = "联系骑手",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("张师傅正在为你配送，请优先发送快捷消息。")
                    Text(
                        text = "演示模式不会拨打电话或向骑手发送真实消息。",
                        fontSize = 12.sp,
                        color = DeliveryColors.Muted
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showContact = false
                        notifyUser("模拟消息已发送：路上注意安全，辛苦啦！")
                    }
                ) {
                    Text("发送暖心提醒")
                }
            },
            dismissButton = {
                TextButton(onClick = { showContact = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showTip) {
        AlertDialog(
            onDismissRequest = { showTip = false },
            containerColor = DeliveryColors.Paper,
            title = {
                Text(
                    text = "给这份用心一点鼓励",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "选择心意金额。演示模式仅展示反馈，不会产生扣款。",
                        fontSize = 13.sp,
                        color = DeliveryColors.Muted
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(3, 5, 8).forEach { amount ->
                            val background by animateColorAsState(
                                targetValue = if (selectedTip == amount) {
                                    DeliveryColors.Green
                                } else {
                                    DeliveryColors.SoftGreen
                                },
                                label = "tipBackground"
                            )
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedTip = amount },
                                shape = RoundedCornerShape(14.dp),
                                color = background
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "¥$amount",
                                        color = if (selectedTip == amount) {
                                            Color.White
                                        } else {
                                            DeliveryColors.Green
                                        },
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        tippedAmount += selectedTip
                        showTip = false
                        notifyUser("已模拟送出 ¥$selectedTip 心意，感谢你的鼓励")
                    }
                ) {
                    Text("确认鼓励 ¥$selectedTip")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTip = false }) {
                    Text("暂时不用")
                }
            }
        )
    }
}

@Composable
private fun DeliveryMap(
    followRider: Boolean,
    onToggleFollow: () -> Unit
) {
    val mapScale by animateFloatAsState(
        targetValue = if (followRider) 1.18f else 1f,
        animationSpec = tween(650, easing = FastOutSlowInEasing),
        label = "mapScale"
    )
    val transition = rememberInfiniteTransition(label = "riderPulse")
    val pulse by transition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .padding(horizontal = 18.dp)
            .padding(bottom = 14.dp)
            .fillMaxWidth()
            .height(290.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(DeliveryColors.Map)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .scale(mapScale)
        ) {
            val mapWidth = maxWidth
            val mapHeight = maxHeight

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics {
                        contentDescription =
                            "模拟配送地图：骑手从青禾食堂出发，正在前往你的收货地址"
                    }
            ) {
                val w = size.width
                val h = size.height

                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            DeliveryColors.Map,
                            Color(0xFFF2F0E5)
                        )
                    )
                )

                drawRoundRect(
                    color = DeliveryColors.Park,
                    topLeft = Offset(w * 0.02f, h * 0.08f),
                    size = Size(w * 0.25f, h * 0.27f),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
                drawRoundRect(
                    color = DeliveryColors.Park,
                    topLeft = Offset(w * 0.68f, h * 0.60f),
                    size = Size(w * 0.30f, h * 0.24f),
                    cornerRadius = CornerRadius(22.dp.toPx())
                )

                val buildings = listOf(
                    Offset(0.35f, 0.10f) to Size(0.14f, 0.13f),
                    Offset(0.55f, 0.10f) to Size(0.19f, 0.13f),
                    Offset(0.36f, 0.34f) to Size(0.16f, 0.13f),
                    Offset(0.75f, 0.33f) to Size(0.17f, 0.15f),
                    Offset(0.08f, 0.62f) to Size(0.18f, 0.15f),
                    Offset(0.36f, 0.68f) to Size(0.18f, 0.14f)
                )
                buildings.forEach { (position, dimensions) ->
                    drawRoundRect(
                        color = Color(0xFFE0E4D9),
                        topLeft = Offset(w * position.x, h * position.y),
                        size = Size(
                            w * dimensions.width,
                            h * dimensions.height
                        ),
                        cornerRadius = CornerRadius(8.dp.toPx())
                    )
                }

                val roads = listOf(
                    Offset(-0.1f, 0.48f) to Offset(1.1f, 0.23f),
                    Offset(-0.1f, 0.86f) to Offset(1.1f, 0.49f),
                    Offset(0.27f, -0.1f) to Offset(0.38f, 1.1f),
                    Offset(0.73f, -0.1f) to Offset(0.60f, 1.1f)
                )
                roads.forEach { (start, end) ->
                    val from = Offset(start.x * w, start.y * h)
                    val to = Offset(end.x * w, end.y * h)
                    drawLine(
                        color = Color(0xFFDDE1D5),
                        start = from,
                        end = to,
                        strokeWidth = 19.dp.toPx()
                    )
                    drawLine(
                        color = Color(0xFFFCFCF7),
                        start = from,
                        end = to,
                        strokeWidth = 14.dp.toPx()
                    )
                }

                val entireRoute = Path().apply {
                    moveTo(w * 0.18f, h * 0.40f)
                    cubicTo(
                        w * 0.36f, h * 0.31f,
                        w * 0.35f, h * 0.57f,
                        w * 0.55f, h * 0.52f
                    )
                    cubicTo(
                        w * 0.69f, h * 0.49f,
                        w * 0.66f, h * 0.30f,
                        w * 0.82f, h * 0.32f
                    )
                }

                drawPath(
                    path = entireRoute,
                    color = Color.White,
                    style = Stroke(
                        width = 9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
                drawPath(
                    path = entireRoute,
                    color = DeliveryColors.Green.copy(alpha = 0.45f),
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(7.dp.toPx(), 7.dp.toPx())
                        )
                    )
                )

                val traveledRoute = Path().apply {
                    moveTo(w * 0.18f, h * 0.40f)
                    cubicTo(
                        w * 0.36f, h * 0.31f,
                        w * 0.35f, h * 0.57f,
                        w * 0.55f, h * 0.52f
                    )
                }
                drawPath(
                    path = traveledRoute,
                    color = DeliveryColors.Green,
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
                drawCircle(
                    color = DeliveryColors.Green.copy(alpha = 0.10f),
                    radius = 37.dp.toPx() * pulse,
                    center = Offset(w * 0.55f, h * 0.52f)
                )
                drawCircle(
                    color = DeliveryColors.Green.copy(alpha = 0.12f),
                    radius = 27.dp.toPx() * pulse,
                    center = Offset(w * 0.55f, h * 0.52f)
                )
            }

            MapLabel(
                text = "青禾食堂",
                modifier = Modifier.offset(
                    x = mapWidth * 0.18f - 35.dp,
                    y = mapHeight * 0.40f - 53.dp
                )
            )
            MapMarker(
                text = "店",
                color = DeliveryColors.Green,
                modifier = Modifier.offset(
                    x = mapWidth * 0.18f - 17.dp,
                    y = mapHeight * 0.40f - 17.dp
                )
            )
            MapLabel(
                text = "你的地址",
                modifier = Modifier.offset(
                    x = mapWidth * 0.82f - 35.dp,
                    y = mapHeight * 0.32f - 53.dp
                )
            )
            MapMarker(
                text = "家",
                color = DeliveryColors.Orange,
                modifier = Modifier.offset(
                    x = mapWidth * 0.82f - 17.dp,
                    y = mapHeight * 0.32f - 17.dp
                )
            )
            Surface(
                modifier = Modifier
                    .offset(
                        x = mapWidth * 0.55f - 23.dp,
                        y = mapHeight * 0.52f - 23.dp
                    )
                    .size(46.dp),
                shape = CircleShape,
                color = DeliveryColors.Green,
                shadowElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(
                    3.dp,
                    Color.White
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BicycleGlyph(
                        modifier = Modifier.size(28.dp),
                        color = Color.White
                    )
                }
            }

            Text(
                text = "梧桐公园",
                fontSize = 10.sp,
                color = Color(0xFF8DA17F),
                modifier = Modifier.offset(
                    x = mapWidth * 0.07f,
                    y = mapHeight * 0.15f
                )
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            color = Color.White.copy(alpha = 0.94f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "模拟路线",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                fontSize = 10.sp,
                color = DeliveryColors.Muted
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.95f),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(DeliveryColors.Green, CircleShape)
                    )
                    Column {
                        Text(
                            text = "骑手正向你靠近",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "距你约 1.2 km · 路况畅通",
                            fontSize = 10.sp,
                            color = DeliveryColors.Muted
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onToggleFollow),
                shape = RoundedCornerShape(16.dp),
                color = if (followRider) {
                    DeliveryColors.Green
                } else {
                    Color.White
                },
                shadowElevation = 2.dp
            ) {
                Text(
                    text = if (followRider) "查看全程" else "聚焦骑手",
                    modifier = Modifier.padding(
                        horizontal = 13.dp,
                        vertical = 19.dp
                    ),
                    fontSize = 11.sp,
                    color = if (followRider) {
                        Color.White
                    } else {
                        DeliveryColors.Green
                    },
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun MapLabel(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 1.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = DeliveryColors.Ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun MapMarker(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .background(color, CircleShape)
            .border(3.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BicycleGlyph(
    modifier: Modifier = Modifier,
    color: Color = DeliveryColors.Green
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        val rear = Offset(w * 0.23f, h * 0.70f)
        val front = Offset(w * 0.79f, h * 0.70f)

        drawCircle(color, w * 0.17f, rear, style = stroke)
        drawCircle(color, w * 0.17f, front, style = stroke)

        val frame = Path().apply {
            moveTo(rear.x, rear.y)
            lineTo(w * 0.43f, h * 0.38f)
            lineTo(w * 0.60f, h * 0.70f)
            close()
            moveTo(w * 0.43f, h * 0.38f)
            lineTo(w * 0.69f, h * 0.38f)
            lineTo(w * 0.60f, h * 0.70f)
            moveTo(w * 0.79f, h * 0.70f)
            lineTo(w * 0.66f, h * 0.24f)
            lineTo(w * 0.79f, h * 0.24f)
            moveTo(w * 0.36f, h * 0.31f)
            lineTo(w * 0.49f, h * 0.31f)
        }
        drawPath(frame, color, style = stroke)
    }
}

@Composable
private fun DeliveryCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DeliveryColors.Paper),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        content()
    }
}

@Composable
private fun StatusCard(remainingSeconds: Int) {
    DeliveryCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "骑手配送中",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeliveryColors.Ink
                    )
                    Text(
                        text = "美味正在路上，请再等一小会",
                        modifier = Modifier.padding(top = 6.dp),
                        fontSize = 11.sp,
                        color = DeliveryColors.Muted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = DeliveryColors.SoftOrange
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 10.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (remainingSeconds > 0) {
                                "预计还需"
                            } else {
                                "正在确认"
                            },
                            fontSize = 10.sp,
                            color = DeliveryColors.Orange
                        )
                        Text(
                            text = if (remainingSeconds > 0) {
                                countdown(remainingSeconds)
                            } else {
                                "即将送达"
                            },
                            fontSize = if (remainingSeconds > 0) 27.sp else 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeliveryColors.Orange,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            OrderProgress()
            Spacer(Modifier.height(20.dp))

            HorizontalDivider(color = Color(0xFFECEFE8))

            Row(
                modifier = Modifier.padding(top = 16.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = DeliveryColors.SoftGreen,
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Text(
                        text = "家",
                        modifier = Modifier.padding(
                            horizontal = 7.dp,
                            vertical = 5.dp
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeliveryColors.Green
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "梧桐里小区 · 3 栋 1202",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "林女士  138****6028 · 请放门口",
                        modifier = Modifier.padding(top = 4.dp),
                        fontSize = 11.sp,
                        color = DeliveryColors.Muted
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderProgress() {
    val stages = listOf("已下单", "商家备餐", "配送中", "已送达")
    val times = listOf("11:32", "11:35", "11:48", "等待送达")
    val currentStage = 2

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        stages.forEachIndexed { index, stage ->
            val isCurrent = index == currentStage
            val isComplete = index < currentStage

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> DeliveryColors.Orange
                                isComplete -> DeliveryColors.Green
                                else -> Color(0xFFEBEEE8)
                            }
                        )
                )
                Text(
                    text = stage,
                    modifier = Modifier.padding(top = 10.dp),
                    fontSize = 11.sp,
                    fontWeight = if (isCurrent) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },
                    color = when {
                        isCurrent -> DeliveryColors.Orange
                        isComplete -> DeliveryColors.Ink
                        else -> DeliveryColors.Muted
                    }
                )
                Text(
                    text = times[index],
                    modifier = Modifier.padding(top = 4.dp),
                    fontSize = 9.sp,
                    color = DeliveryColors.Muted
                )
            }
        }
    }
}

@Composable
private fun RiderCard(
    tippedAmount: Int,
    onContact: () -> Unit,
    onTip: () -> Unit
) {
    DeliveryCard {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .animateContentSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RiderAvatar()
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "张师傅",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = DeliveryColors.SoftOrange,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "★ 4.9",
                                modifier = Modifier.padding(
                                    horizontal = 6.dp,
                                    vertical = 3.dp
                                ),
                                fontSize = 10.sp,
                                color = DeliveryColors.Orange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "专送骑手 · 已守护 2,386 份美味",
                        modifier = Modifier.padding(top = 5.dp),
                        fontSize = 11.sp,
                        color = DeliveryColors.Muted
                    )
                }
            }

            Row(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onContact,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeliveryColors.Green
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 12.dp
                    )
                ) {
                    Text(
                        text = "联系骑手",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(
                    onClick = onTip,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color(0xFFDDE6DC)
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 12.dp
                    )
                ) {
                    Text(
                        text = "♡  打赏骑手",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            AnimatedVisibility(visible = tippedAmount > 0) {
                Text(
                    text = "已模拟送出 ¥$tippedAmount 心意，谢谢你的温暖",
                    modifier = Modifier.padding(top = 12.dp),
                    color = DeliveryColors.Orange,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun RiderAvatar() {
    Canvas(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(DeliveryColors.SoftGreen)
            .semantics { contentDescription = "骑手头像插画" }
    ) {
        val w = size.width
        val h = size.height
        drawOval(
            color = DeliveryColors.Green,
            topLeft = Offset(w * 0.18f, h * 0.65f),
            size = Size(w * 0.64f, h * 0.57f)
        )
        drawCircle(
            color = Color(0xFFF1C7A1),
            radius = w * 0.22f,
            center = Offset(w * 0.50f, h * 0.46f)
        )
        drawArc(
            color = DeliveryColors.Orange,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.23f, h * 0.16f),
            size = Size(w * 0.54f, h * 0.48f)
        )
        drawLine(
            color = DeliveryColors.Orange,
            start = Offset(w * 0.25f, h * 0.40f),
            end = Offset(w * 0.82f, h * 0.40f),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = DeliveryColors.Ink,
            radius = 1.2.dp.toPx(),
            center = Offset(w * 0.44f, h * 0.48f)
        )
        drawCircle(
            color = DeliveryColors.Ink,
            radius = 1.2.dp.toPx(),
            center = Offset(w * 0.60f, h * 0.48f)
        )
        drawArc(
            color = DeliveryColors.Orange,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.53f),
            size = Size(w * 0.15f, h * 0.08f),
            style = Stroke(width = 1.2.dp.toPx())
        )
    }
}

@Composable
private fun OrderDetailsCard() {
    var expanded by remember { mutableStateOf(false) }
    val subtotal = mockMeals.sumOf { it.priceInCents * it.quantity }
    val total = subtotal + DeliveryFee + PackagingFee - Discount

    DeliveryCard {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .animateContentSize(animationSpec = tween(280))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            DeliveryColors.SoftGreen,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "禾",
                        color = DeliveryColors.Green,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "青禾食堂",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "新鲜现做 · 轻食好滋味",
                        fontSize = 10.sp,
                        color = DeliveryColors.Muted,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }

                Text(
                    text = "共 ${mockMeals.sumOf { it.quantity }} 件",
                    fontSize = 11.sp,
                    color = DeliveryColors.Muted
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                color = Color(0xFFECEFE8)
            )

            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                mockMeals.forEach { meal ->
                    MealRow(meal)
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 18.dp, bottom = 14.dp),
                color = Color(0xFFECEFE8)
            )

            FeeRow(label = "配送费", value = money(DeliveryFee))

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(250)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(250)) + fadeOut(tween(180))
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FeeRow(label = "餐品小计", value = money(subtotal))
                    FeeRow(label = "包装费", value = money(PackagingFee))
                    FeeRow(
                        label = "店铺优惠",
                        value = "−${money(Discount)}",
                        valueColor = DeliveryColors.Orange
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(
                        horizontal = 0.dp,
                        vertical = 10.dp
                    )
                ) {
                    Text(
                        text = if (expanded) "收起明细  ⌃" else "费用明细  ⌄",
                        fontSize = 11.sp,
                        color = DeliveryColors.Muted
                    )
                }

                Spacer(Modifier.weight(1f))

                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "实付",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = money(total),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeliveryColors.Ink
                        )
                    }
                    Text(
                        text = "已优惠 ${money(Discount)}",
                        color = DeliveryColors.Orange,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun MealRow(meal: Meal) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        FoodThumbnail(meal)

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = meal.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = meal.specification,
                modifier = Modifier.padding(top = 5.dp),
                fontSize = 10.sp,
                color = DeliveryColors.Muted
            )
            Text(
                text = "×${meal.quantity}",
                modifier = Modifier.padding(top = 4.dp),
                fontSize = 10.sp,
                color = DeliveryColors.Muted
            )
        }

        Text(
            text = money(meal.priceInCents),
            modifier = Modifier.widthIn(min = 48.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun FoodThumbnail(meal: Meal) {
    Canvas(
        modifier = Modifier
            .size(62.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        meal.color.copy(alpha = 0.13f),
                        meal.color.copy(alpha = 0.27f)
                    )
                )
            )
            .semantics { contentDescription = "${meal.name}餐品插画" }
    ) {
        val w = size.width
        val h = size.height

        if (meal.id == 4) {
            val glass = Path().apply {
                moveTo(w * 0.29f, h * 0.24f)
                lineTo(w * 0.72f, h * 0.24f)
                lineTo(w * 0.66f, h * 0.83f)
                lineTo(w * 0.35f, h * 0.83f)
                close()
            }
            drawPath(glass, Color.White.copy(alpha = 0.92f))

            val drink = Path().apply {
                moveTo(w * 0.33f, h * 0.40f)
                lineTo(w * 0.68f, h * 0.40f)
                lineTo(w * 0.63f, h * 0.78f)
                lineTo(w * 0.38f, h * 0.78f)
                close()
            }
            drawPath(drink, meal.color.copy(alpha = 0.60f))
            drawLine(
                color = DeliveryColors.Green,
                start = Offset(w * 0.55f, h * 0.64f),
                end = Offset(w * 0.65f, h * 0.13f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFF78A34D),
                radius = w * 0.13f,
                center = Offset(w * 0.34f, h * 0.35f)
            )
            drawCircle(
                color = Color(0xFFD8E7A8),
                radius = w * 0.09f,
                center = Offset(w * 0.34f, h * 0.35f)
            )
        } else {
            drawCircle(
                color = Color.Black.copy(alpha = 0.07f),
                radius = w * 0.37f,
                center = Offset(w * 0.52f, h * 0.55f)
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.37f,
                center = Offset(w * 0.50f, h * 0.49f)
            )
            drawCircle(
                color = if (meal.id == 3) meal.color else Color(0xFFEDE3C7),
                radius = w * 0.30f,
                center = Offset(w * 0.50f, h * 0.49f)
            )

            if (meal.id == 3) {
                drawArc(
                    color = Color(0xFFFFE6B7),
                    startAngle = 20f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(w * 0.34f, h * 0.33f),
                    size = Size(w * 0.32f, h * 0.28f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
                drawCircle(
                    color = DeliveryColors.Green,
                    radius = w * 0.035f,
                    center = Offset(w * 0.51f, h * 0.46f)
                )
            } else {
                val leaves = listOf(
                    Offset(0.34f, 0.33f),
                    Offset(0.46f, 0.29f),
                    Offset(0.31f, 0.47f),
                    Offset(0.37f, 0.61f),
                    Offset(0.57f, 0.64f)
                )
                leaves.forEachIndexed { index, position ->
                    drawOval(
                        color = if (index % 2 == 0) {
                            Color(0xFF63984D)
                        } else {
                            Color(0xFF9CBC60)
                        },
                        topLeft = Offset(w * position.x, h * position.y),
                        size = Size(w * 0.16f, h * 0.12f)
                    )
                }
                repeat(3) { index ->
                    drawRoundRect(
                        color = meal.color,
                        topLeft = Offset(
                            w * (0.46f + index * 0.065f),
                            h * (0.35f + index * 0.07f)
                        ),
                        size = Size(w * 0.17f, h * 0.12f),
                        cornerRadius = CornerRadius(3.dp.toPx())
                    )
                }
                drawCircle(
                    color = Color(0xFFCF6650),
                    radius = w * 0.065f,
                    center = Offset(w * 0.36f, h * 0.57f)
                )
                drawCircle(
                    color = Color(0xFFE3AE4B),
                    radius = w * 0.045f,
                    center = Offset(w * 0.59f, h * 0.30f)
                )
            }
        }
    }
}

@Composable
private fun FeeRow(
    label: String,
    value: String,
    valueColor: Color = DeliveryColors.Ink
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontSize = 12.sp,
            color = DeliveryColors.Muted
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun DeliveryTrackingPreview() {
    DeliveryTrackingTheme {
        DeliveryTrackingPage()
    }
}
```