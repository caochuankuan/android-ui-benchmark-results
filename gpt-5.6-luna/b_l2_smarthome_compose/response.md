设计思路：页面采用“深色夜幕蓝 + 青绿色强调色”的智能家居视觉体系，通过大面积圆角卡片、柔和阴影和清晰的层级排版，营造沉浸式客厅控制中心。顶部以环境概览建立信息优先级，中部通过横向场景栏快速切换整屋状态，下方使用双列设备卡片承载高频控制。所有开关、滑块、温度、窗帘状态、净化器档位及总开关均使用 Compose 状态驱动，并加入颜色、尺寸和内容过渡动画。

```kotlin
package com.example.smarthome

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Window
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity

private val NightBackground = Color(0xFFF4F7FA)
private val Ink = Color(0xFF17212B)
private val MutedInk = Color(0xFF7A8996)
private val CardWhite = Color(0xFFFFFFFF)
private val PrimaryTeal = Color(0xFF10A99A)
private val DeepTeal = Color(0xFF087A78)
private val SoftTeal = Color(0xFFE0F5F1)
private val Orange = Color(0xFFF09B52)
private val SoftOrange = Color(0xFFFFF0E2)
private val Border = Color(0xFFE5EBEF)
private val Red = Color(0xFFE76F68)

private data class Scene(
    val title: String,
    val icon: ImageVector
)

private val mockScenes = listOf(
    Scene("回家", Icons.Default.Home),
    Scene("观影", Icons.Default.Movie),
    Scene("会客", Icons.Default.Group),
    Scene("睡眠", Icons.Default.Bedtime)
)

@Composable
fun SmartHomeApp() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = NightBackground
        ) {
            LivingRoomDashboard()
        }
    }
}

@Composable
fun LivingRoomDashboard() {
    var selectedScene by remember { mutableIntStateOf(0) }
    var masterPower by remember { mutableStateOf(true) }

    var lightOn by remember { mutableStateOf(true) }
    var lightBrightness by remember { mutableStateOf(0.72f) }
    var acOn by remember { mutableStateOf(true) }
    var acTemperature by remember { mutableIntStateOf(24) }
    var curtainState by remember { mutableStateOf("暂停") }
    var purifierOn by remember { mutableStateOf(true) }
    var purifierLevel by remember { mutableIntStateOf(2) }

    fun applyScene(index: Int) {
        selectedScene = index
        when (index) {
            0 -> {
                lightOn = true
                lightBrightness = 0.72f
                acOn = true
                acTemperature = 24
                curtainState = "开"
                purifierOn = true
                purifierLevel = 2
            }

            1 -> {
                lightOn = true
                lightBrightness = 0.18f
                acOn = true
                acTemperature = 23
                curtainState = "合"
                purifierOn = true
                purifierLevel = 1
            }

            2 -> {
                lightOn = true
                lightBrightness = 0.88f
                acOn = true
                acTemperature = 24
                curtainState = "开"
                purifierOn = true
                purifierLevel = 2
            }

            3 -> {
                lightOn = true
                lightBrightness = 0.12f
                acOn = true
                acTemperature = 26
                curtainState = "合"
                purifierOn = true
                purifierLevel = 1
            }
        }
    }

    Scaffold(
        containerColor = NightBackground,
        bottomBar = {
            BottomControlBar(
                masterPower = masterPower,
                onMasterPowerChange = {
                    masterPower = it
                    lightOn = it
                    acOn = it
                    purifierOn = it
                    if (!it) curtainState = "暂停"
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                HeaderSection()
            }

            item {
                EnvironmentOverview()
            }

            item {
                SectionTitle(
                    title = "快捷场景",
                    action = "编辑"
                )
            }

            item {
                SceneSelector(
                    scenes = mockScenes,
                    selectedIndex = selectedScene,
                    onSceneSelected = ::applyScene
                )
            }

            item {
                SectionTitle(
                    title = "客厅设备",
                    action = "8 台在线"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LightCard(
                            modifier = Modifier.weight(1f),
                            isOn = lightOn,
                            brightness = lightBrightness,
                            onPowerChange = { lightOn = it },
                            onBrightnessChange = { lightBrightness = it }
                        )

                        AirConditionerCard(
                            modifier = Modifier.weight(1f),
                            isOn = acOn,
                            temperature = acTemperature,
                            onPowerChange = { acOn = it },
                            onTemperatureChange = { acTemperature = it }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CurtainCard(
                            modifier = Modifier.weight(1f),
                            state = curtainState,
                            onStateChange = { curtainState = it }
                        )

                        PurifierCard(
                            modifier = Modifier.weight(1f),
                            isOn = purifierOn,
                            level = purifierLevel,
                            onPowerChange = { purifierOn = it },
                            onLevelChange = { purifierLevel = it }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun HeaderSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "下午好，Alex",
                color = MutedInk,
                fontSize = 14.sp
            )
            Text(
                text = "客厅控制中心",
                color = Ink,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(CardWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = "网络状态",
                tint = PrimaryTeal,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun EnvironmentOverview() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = DeepTeal),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "客厅环境舒适",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 13.sp
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "24",
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "°C",
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 18.sp,
                            modifier = Modifier.padding(bottom = 8.dp, start = 3.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Thermostat,
                        contentDescription = "温度",
                        tint = Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnvironmentItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.WaterDrop,
                    value = "52%",
                    label = "相对湿度"
                )
                EnvironmentItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Air,
                    value = "优",
                    label = "空气质量"
                )
                EnvironmentItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CheckCircle,
                    value = "8",
                    label = "在线设备"
                )
            }
        }
    }
}

@Composable
private fun EnvironmentItem(
    modifier: Modifier,
    icon: ImageVector,
    value: String,
    label: String
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.11f))
            .padding(vertical = 11.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White.copy(alpha = 0.82f),
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.64f),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun SectionTitle(
    title: String,
    action: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = Ink,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = action,
            color = PrimaryTeal,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SceneSelector(
    scenes: List<Scene>,
    selectedIndex: Int,
    onSceneSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        scenes.forEachIndexed { index, scene ->
            val selected = selectedIndex == index
            val background by animateColorAsState(
                targetValue = if (selected) PrimaryTeal else CardWhite,
                label = "scene_background"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) Color.White else MutedInk,
                label = "scene_content"
            )

            Surface(
                onClick = { onSceneSelected(index) },
                modifier = Modifier.width(86.dp),
                shape = RoundedCornerShape(18.dp),
                color = background,
                shadowElevation = if (selected) 5.dp else 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 13.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = scene.icon,
                        contentDescription = scene.title,
                        tint = contentColor,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = scene.title,
                        color = contentColor,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceCardContainer(
    modifier: Modifier,
    icon: ImageVector,
    iconBackground: Color,
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.animateContentSize(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(37.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = DeepTeal,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = MutedInk,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LightCard(
    modifier: Modifier,
    isOn: Boolean,
    brightness: Float,
    onPowerChange: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    DeviceCardContainer(
        modifier = modifier,
        icon = Icons.Default.Lightbulb,
        iconBackground = SoftOrange,
        title = "主灯",
        subtitle = if (isOn) "已开启" else "已关闭"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${(brightness * 100).toInt()}%",
                color = if (isOn) Orange else MutedInk,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Switch(
                checked = isOn,
                onCheckedChange = onPowerChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = PrimaryTeal,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Border
                )
            )
        }

        Slider(
            value = brightness,
            onValueChange = onBrightnessChange,
            enabled = isOn,
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = PrimaryTeal,
                activeTrackColor = PrimaryTeal,
                inactiveTrackColor = Border,
                disabledThumbColor = MutedInk,
                disabledActiveTrackColor = Border
            )
        )
    }
}

@Composable
private fun AirConditionerCard(
    modifier: Modifier,
    isOn: Boolean,
    temperature: Int,
    onPowerChange: (Boolean) -> Unit,
    onTemperatureChange: (Int) -> Unit
) {
    DeviceCardContainer(
        modifier = modifier,
        icon = Icons.Default.AcUnit,
        iconBackground = SoftTeal,
        title = "空调",
        subtitle = if (isOn) "制冷 · 自动风" else "已关闭"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (temperature > 16) onTemperatureChange(temperature - 1)
                    },
                    modifier = Modifier.size(27.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "降低温度",
                        tint = MutedInk,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Text(
                    text = "$temperature°",
                    color = if (isOn) DeepTeal else MutedInk,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = {
                        if (temperature < 30) onTemperatureChange(temperature + 1)
                    },
                    modifier = Modifier.size(27.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "升高温度",
                        tint = MutedInk,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Switch(
                checked = isOn,
                onCheckedChange = onPowerChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = PrimaryTeal,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Border
                )
            )
        }

        Text(
            text = "目标温度",
            color = MutedInk,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun CurtainCard(
    modifier: Modifier,
    state: String,
    onStateChange: (String) -> Unit
) {
    DeviceCardContainer(
        modifier = modifier,
        icon = Icons.Default.Window,
        iconBackground = Color(0xFFE8EAFB),
        title = "电动窗帘",
        subtitle = "客厅 · 双层"
    ) {
        AnimatedContent(
            targetState = state,
            label = "curtain_state"
        ) { currentState ->
            Text(
                text = currentState,
                color = if (currentState == "暂停") Orange else DeepTeal,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf("开", "合", "暂停").forEach { option ->
                val selected = state == option
                Surface(
                    onClick = { onStateChange(option) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected) SoftTeal else Color(0xFFF5F7F8)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            color = if (selected) DeepTeal else MutedInk,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PurifierCard(
    modifier: Modifier,
    isOn: Boolean,
    level: Int,
    onPowerChange: (Boolean) -> Unit,
    onLevelChange: (Int) -> Unit
) {
    DeviceCardContainer(
        modifier = modifier,
        icon = Icons.Default.Air,
        iconBackground = Color(0xFFE0F2F3),
        title = "空气净化器",
        subtitle = if (isOn) "PM2.5 优" else "已关闭"
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "风速 $level",
                color = if (isOn) DeepTeal else MutedInk,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Switch(
                checked = isOn,
                onCheckedChange = onPowerChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = PrimaryTeal,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Border
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf(1, 2, 3).forEach { option ->
                val selected = level == option
                Surface(
                    onClick = { onLevelChange(option) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = if (selected) SoftTeal else Color(0xFFF5F7F8)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "档 $option",
                            color = if (selected) DeepTeal else MutedInk,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomControlBar(
    masterPower: Boolean,
    onMasterPowerChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = CardWhite,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(43.dp)
                        .clip(CircleShape)
                        .background(if (masterPower) SoftTeal else Color(0xFFF3E6E5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "总开关",
                        tint = if (masterPower) PrimaryTeal else Red,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "全屋设备",
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (masterPower) "已开启 · 8 台在线" else "已关闭",
                        color = MutedInk,
                        fontSize = 11.sp
                    )
                }
            }

            Switch(
                checked = masterPower,
                onCheckedChange = onMasterPowerChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = PrimaryTeal,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Border
                )
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "智能家居客厅控制中心"
)
@Composable
private fun SmartHomePreview() {
    SmartHomeApp()
}
```