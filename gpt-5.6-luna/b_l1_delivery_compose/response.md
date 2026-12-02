设计思路：页面采用暖白背景搭配珊瑚橙主色，突出外卖场景的活力与状态反馈，并用深蓝灰文字建立清晰的信息层级。顶部地图使用渐变、道路纹理与 Canvas 路径绘制模拟配送轨迹，通过商家、骑手和用户三个节点表达实时位置关系。内容区域以圆角卡片分组，状态卡片优先展示预计送达时间，骑手信息和订单费用则通过紧凑布局降低阅读成本。页面中的联系、打赏和费用展开均使用真实状态响应，并加入 Snackbar 与动画反馈。

```kotlin
package com.example.deliverytracking

import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Coral = Color(0xFFFF6B4A)
private val CoralLight = Color(0xFFFFF0EC)
private val Navy = Color(0xFF1D2A3A)
private val TextGray = Color(0xFF6E7782)
private val Background = Color(0xFFF7F8FA)
private val BorderGray = Color(0xFFE8EBEF)
private val Green = Color(0xFF32B679)
private val MapBlue = Color(0xFFDCEEF2)
private val MapRoad = Color(0xFFF8FCFA)

private data class FoodItem(
    val name: String,
    val specification: String,
    val quantity: Int,
    val price: String,
    val color: Color
)

private val mockFoods = listOf(
    FoodItem("招牌藤椒鸡饭", "大份｜微辣", 1, "¥28", Color(0xFFFFC56E)),
    FoodItem("香煎鸡翅", "经典原味｜6只", 1, "¥19", Color(0xFFE9A66A)),
    FoodItem("鲜榨橙汁", "冰度正常｜500ml", 2, "¥12", Color(0xFFFFA45B)),
    FoodItem("海带豆腐汤", "一份", 1, "¥8", Color(0xFFA8D8C8))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DeliveryTheme {
                DeliveryTrackingPage()
            }
        }
    }
}

@Composable
private fun DeliveryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Coral,
            onPrimary = Color.White,
            background = Background,
            surface = Color.White,
            onSurface = Navy,
            onSurfaceVariant = TextGray
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryTrackingPage() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var expanded by remember { mutableStateOf(false) }
    var actionMessage by remember { mutableStateOf("") }

    fun showMessage(message: String) {
        actionMessage = message
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("订单追踪", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("订单号：202405180928", fontSize = 11.sp, color = TextGray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { showMessage("返回订单列表") }) {
                        Icon(Icons.Default.ChevronRight, null, modifier = Modifier.size(22.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { showMessage("订单已收藏") }) {
                        Icon(Icons.Default.Favorite, null, tint = Coral)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DeliveryMap()
            }
            item {
                StatusCard()
            }
            item {
                RiderCard(
                    onContact = { showMessage("正在为你联系骑手小林") },
                    onTip = { showMessage("打赏入口已打开") }
                )
            }
            item {
                OrderCard(
                    expanded = expanded,
                    onExpand = { expanded = !expanded }
                )
            }
            item {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DeliveryMap() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFDFF1F1), Color(0xFFF7F4E9))
                    )
                )
        ) {
            val w = size.width
            val h = size.height

            for (i in 0..7) {
                val y = h * (i + 1) / 9f
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(0f, y),
                    end = Offset(w, y + 22f),
                    strokeWidth = 20f,
                    cap = StrokeCap.Round
                )
            }
            for (i in 0..5) {
                val x = w * (i + 1) / 7f
                drawLine(
                    color = Color.White.copy(alpha = 0.75f),
                    start = Offset(x, 0f),
                    end = Offset(x - 30f, h),
                    strokeWidth = 14f,
                    cap = StrokeCap.Round
                )
            }

            drawRoundRect(
                color = MapRoad,
                topLeft = Offset(w * 0.08f, h * 0.25f),
                size = Size(w * 0.34f, h * 0.25f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f)
            )
            drawRoundRect(
                color = MapRoad,
                topLeft = Offset(w * 0.63f, h * 0.55f),
                size = Size(w * 0.26f, h * 0.22f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f)
            )

            val route = Path().apply {
                moveTo(w * 0.22f, h * 0.35f)
                cubicTo(
                    w * 0.34f, h * 0.18f,
                    w * 0.45f, h * 0.73f,
                    w * 0.60f, h * 0.54f
                )
                cubicTo(
                    w * 0.68f, h * 0.44f,
                    w * 0.78f, h * 0.68f,
                    w * 0.84f, h * 0.73f
                )
            }
            drawPath(
                path = route,
                color = Coral.copy(alpha = 0.22f),
                style = Stroke(width = 14f, cap = StrokeCap.Round)
            )
            drawPath(
                path = route,
                color = Coral,
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            drawCircle(Color.White, radius = 17f, center = Offset(w * 0.22f, h * 0.35f))
            drawCircle(Coral, radius = 10f, center = Offset(w * 0.22f, h * 0.35f))

            drawCircle(Color.White, radius = 18f, center = Offset(w * 0.60f, h * 0.54f))
            drawCircle(Navy, radius = 11f, center = Offset(w * 0.60f, h * 0.54f))
            drawCircle(Color.White, radius = 4f, center = Offset(w * 0.60f, h * 0.54f))

            drawCircle(Color.White, radius = 17f, center = Offset(w * 0.84f, h * 0.73f))
            drawCircle(Green, radius = 10f, center = Offset(w * 0.84f, h * 0.73f))
        }

        MapLabel(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 50.dp, top = 64.dp),
            icon = Icons.Default.Storefront,
            title = "有间餐厅",
            color = Coral
        )
        MapLabel(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 30.dp, y = (-2).dp),
            icon = Icons.Default.Navigation,
            title = "骑手小林",
            color = Navy
        )
        MapLabel(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 28.dp, bottom = 46.dp),
            icon = Icons.Default.LocationOn,
            title = "我的位置",
            color = Green
        )
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.92f),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Green)
                )
                Spacer(Modifier.width(6.dp))
                Text("实时更新中", fontSize = 11.sp, color = Navy)
            }
        }
    }
}

@Composable
private fun MapLabel(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(title, fontSize = 11.sp, color = Navy, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun StatusCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("骑手配送中", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Navy)
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = CoralLight
                        ) {
                            Text(
                                "进行中",
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                color = Coral,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("骑手正在赶往你的地址，请保持电话畅通", color = TextGray, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("预计送达", color = TextGray, fontSize = 11.sp)
                    Text("28 分钟", color = Coral, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(22.dp))
            ProgressSteps()
        }
    }
}

@Composable
private fun ProgressSteps() {
    val steps = listOf("已下单", "商家备餐", "配送中", "已送达")
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        steps.forEachIndexed { index, step ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (index <= 2) Coral else Color(0xFFE6E9ED)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < 2) {
                            Icon(
                                Icons.Default.Check,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        } else if (index == 2) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                    if (index < steps.lastIndex) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(2.dp)
                                .background(if (index < 2) Coral else Color(0xFFE6E9ED))
                        )
                    }
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    step,
                    fontSize = 11.sp,
                    color = if (index <= 2) Navy else TextGray,
                    fontWeight = if (index == 2) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun RiderCard(
    onContact: () -> Unit,
    onTip: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("配送员信息", fontSize = 14.sp, color = TextGray)
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFFD4B8), Color(0xFFE8906C))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("小林", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("林师傅", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Navy)
                    Spacer(Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = Color(0xFFFFB43B), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("4.98", color = Navy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(7.dp))
                        Text("服务 500+ 单", color = TextGray, fontSize = 12.sp)
                    }
                }
                SmallActionButton(
                    icon = Icons.Default.Call,
                    label = "联系骑手",
                    onClick = onContact
                )
                Spacer(Modifier.width(8.dp))
                SmallActionButton(
                    icon = Icons.Default.Favorite,
                    label = "打赏",
                    onClick = onTip
                )
            }
        }
    }
}

@Composable
private fun SmallActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(54.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(CoralLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Coral, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, color = TextGray)
    }
}

@Composable
private fun OrderCard(
    expanded: Boolean,
    onExpand: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFF2D9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Storefront, null, tint = Color(0xFFE99A25))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("有间餐厅", fontWeight = FontWeight.Bold, color = Navy, fontSize = 16.sp)
                    Text("4 件商品", color = TextGray, fontSize = 11.sp)
                }
                Text("订单详情", color = Coral, fontSize = 12.sp)
                IconButton(onClick = onExpand) {
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "展开或收起",
                        tint = TextGray
                    )
                }
            }

            Spacer(Modifier.height(7.dp))

            mockFoods.forEach { food ->
                FoodRow(food)
            }

            Spacer(Modifier.height(8.dp))
            androidx.compose.foundation.layout.HorizontalDivider(color = BorderGray)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onExpand),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Timelapse, null, tint = TextGray, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("费用明细", color = TextGray, fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Text(if (expanded) "收起" else "展开", color = Coral, fontSize = 12.sp)
                Icon(
                    if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    null,
                    tint = Coral,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    CostLine("商品小计", "¥91")
                    CostLine("配送费", "¥3")
                    CostLine("包装费", "¥2")
                    CostLine("平台优惠", "-¥5", valueColor = Green)
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Text("实付总价", color = TextGray, fontSize = 13.sp)
                Spacer(Modifier.weight(1f))
                Text("¥91", color = Coral, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FoodRow(food: FoodItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(food.color),
            contentAlignment = Alignment.Center
        ) {
            Text("美味", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(food.name, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(food.specification, color = TextGray, fontSize = 11.sp)
        }
        Text("x${food.quantity}", color = TextGray, fontSize = 12.sp)
        Spacer(Modifier.width(14.dp))
        Text(food.price, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun CostLine(
    title: String,
    value: String,
    valueColor: Color = Navy
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(title, color = TextGray, fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 12.sp)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DeliveryTrackingPreview() {
    DeliveryTheme {
        DeliveryTrackingPage()
    }
}
```