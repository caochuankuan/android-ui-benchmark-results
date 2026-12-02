### 设计思路
本页面采用深色质感设计语言，以深靛蓝为基底搭配琥珀橙作为主强调色，通过渐变卡片、柔和阴影与玻璃拟态效果营造温馨的智能家居氛围。顶部环境区域使用四宫格数据卡片直观展示温湿度与设备状态，场景切换栏采用横向滚动 Chips 并配选中态描边动画。设备网格采用双列卡片布局，每个卡片根据设备特性定制交互控件（滑块、步进器、三段开关等），底部使用浮动操作栏承载全局总控。所有状态变化均通过 `animateColorAsState` 和 `AnimatedVisibility` 实现平滑过渡，整体遵循 4dp 间距网格与统一的 20dp 圆角规范。

```kotlin
package com.example.smarthome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Blinds
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 配色常量
val BackgroundDark = Color(0xFF0F1419)
val SurfaceDark = Color(0xFF1A2028)
val SurfaceVariant = Color(0xFF232B36)
val PrimaryAmber = Color(0xFFFFB547)
val SecondaryBlue = Color(0xFF5EB1FF)
val AccentGreen = Color(0xFF4CD97B)
val AccentPurple = Color(0xFFB088FF)
val TextPrimary = Color(0xFFF5F7FA)
val TextSecondary = Color(0xFF9AA5B1)
val DividerColor = Color(0xFF2A323D)
val InactiveGray = Color(0xFF4A5563)

data class Scene(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val activeColor: Color
)

data class EnvironmentInfo(
    val temperature: Int,
    val humidity: Int,
    val pm25: String,
    val onlineDevices: Int
)

sealed class DeviceType {
    data class Light(var isOn: Boolean, var brightness: Float) : DeviceType()
    data class AirConditioner(var isOn: Boolean, var targetTemp: Int) : DeviceType()
    data class Curtain(var state: CurtainState) : DeviceType()
    data class Purifier(var isOn: Boolean, var speed: Int) : DeviceType()
}

enum class CurtainState(val label: String) {
    OPEN("打开"), CLOSED("闭合"), PAUSED("暂停")
}

data class Device(
    val id: String,
    val name: String,
    val room: String,
    val icon: ImageVector,
    val activeColor: Color,
    val type: DeviceType
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartHomeTheme {
                LivingRoomControlScreen()
            }
        }
    }
}

@Composable
fun SmartHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = BackgroundDark,
            surface = SurfaceDark,
            primary = PrimaryAmber
        ),
        content = content
    )
}

@Composable
fun LivingRoomControlScreen() {
    val scenes = listOf(
        Scene("home", "回家", Icons.Filled.Home, PrimaryAmber),
        Scene("movie", "观影", Icons.Filled.Movie, AccentPurple),
        Scene("guest", "会客", Icons.Filled.MeetingRoom, SecondaryBlue),
        Scene("sleep", "睡眠", Icons.Filled.Bedtime, AccentGreen)
    )

    var selectedScene by remember { mutableStateOf("home") }
    var isGlobalOn by remember { mutableStateOf(true) }
    var devices by remember {
        mutableStateOf(
            listOf(
                Device(
                    "main_light", "主灯", "客厅", Icons.Filled.WbSunny, PrimaryAmber,
                    DeviceType.Light(isOn = true, brightness = 0.75f)
                ),
                Device(
                    "ac", "空调", "客厅", Icons.Filled.AcUnit, SecondaryBlue,
                    DeviceType.AirConditioner(isOn = true, targetTemp = 26)
                ),
                Device(
                    "curtain", "电动窗帘", "客厅", Icons.Filled.Blinds, AccentPurple,
                    DeviceType.Curtain(CurtainState.OPEN)
                ),
                Device(
                    "purifier", "净化器", "客厅", Icons.Filled.Air, AccentGreen,
                    DeviceType.Purifier(isOn = false, speed = 2)
                )
            )
        )
    }

    val environment = EnvironmentInfo(24, 52, "优", 8)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF151B24), BackgroundDark)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                )
        ) {
            // 顶部标题栏
            TopBar()

            // 环境概览
            EnvironmentOverview(environment = environment)

            Spacer(modifier = Modifier.height(20.dp))

            // 场景模式
            SectionHeader(title = "快捷场景", subtitle = "一键切换空间氛围")
            Spacer(modifier = Modifier.height(12.dp))
            SceneSelector(
                scenes = scenes,
                selectedId = selectedScene,
                onSceneSelected = { sceneId ->
                    selectedScene = sceneId
                    devices = applyScenePreset(sceneId, devices)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 设备列表
            SectionHeader(title = "设备控制", subtitle = "${devices.size} 台设备在线")
            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
            ) {
                items(devices, key = { it.id }) { device ->
                    DeviceCard(
                        device = device,
                        onDeviceUpdate = { updated ->
                            devices = devices.map { if (it.id == updated.id) updated else it }
                        }
                    )
                }
            }
        }

        // 底部总控栏
        BottomControlBar(
            isGlobalOn = isGlobalOn,
            onToggleGlobal = { isGlobalOn = !isGlobalOn },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "晚上好，欢迎回家",
                color = TextSecondary,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "客厅控制中心",
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SurfaceVariant)
                .border(1.dp, DividerColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Whatshot,
                contentDescription = "通知",
                tint = PrimaryAmber,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun EnvironmentOverview(environment: EnvironmentInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceDark,
            shadowElevation = 8.dp,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF1E2A35),
                                SurfaceDark
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "环境概览",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(AccentGreen.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "实时更新",
                            color = AccentGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    EnvMetric(
                        icon = Icons.Filled.Thermostat,
                        value = "${environment.temperature}°",
                        label = "温度",
                        tint = PrimaryAmber
                    )
                    EnvVerticalDivider()
                    EnvMetric(
                        icon = Icons.Filled.LocalDrink,
                        value = "${environment.humidity}%",
                        label = "湿度",
                        tint = SecondaryBlue
                    )
                    EnvVerticalDivider()
                    EnvMetric(
                        icon = Icons.Filled.Air,
                        value = environment.pm25,
                        label = "PM2.5",
                        tint = AccentGreen
                    )
                    EnvVerticalDivider()
                    EnvMetric(
                        icon = Icons.Filled.PowerSettingsNew,
                        value = "${environment.onlineDevices}",
                        label = "在线设备",
                        tint = AccentPurple
                    )
                }
            }
        }
    }
}

@Composable
private fun EnvMetric(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun EnvVerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(DividerColor)
    )
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun SceneSelector(
    scenes: List<Scene>,
    selectedId: String,
    onSceneSelected: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)
    ) {
        items(scans = scenes, key = { it.id }) { scene ->
            val isSelected = scene.id == selectedId
            val backgroundColor by animateColorAsState(
                targetValue = if (isSelected) scene.activeColor.copy(alpha = 0.18f) else SurfaceDark,
                animationSpec = tween(300),
                label = "scene_bg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) scene.activeColor else DividerColor,
                animationSpec = tween(300),
                label = "scene_border"
            )
            val iconTint by animateColorAsState(
                targetValue = if (isSelected) scene.activeColor else TextSecondary,
                animationSpec = tween(300),
                label = "scene_icon"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) TextPrimary else TextSecondary,
                animationSpec = tween(300),
                label = "scene_text"
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(backgroundColor)
                    .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                    .clickable { onSceneSelected(scene.id) }
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = scene.icon,
                    contentDescription = scene.name,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = scene.name,
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
                AnimatedVisibility(visible = isSelected) {
                    Row {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = scene.activeColor,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceCard(
    device: Device,
    onDeviceUpdate: (Device) -> Unit
) {
    val isActive = when (val t = device.type) {
        is DeviceType.Light -> t.isOn
        is DeviceType.AirConditioner -> t.isOn
        is DeviceType.Curtain -> t.state != CurtainState.CLOSED
        is DeviceType.Purifier -> t.isOn
    }

    val cardBg by animateColorAsState(
        targetValue = if (isActive) device.activeColor.copy(alpha = 0.08f) else SurfaceDark,
        animationSpec = tween(350),
        label = "card_bg"
    )
    val borderCol by animateColorAsState(
        targetValue = if (isActive) device.activeColor.copy(alpha = 0.4f) else DividerColor,
        animationSpec = tween(350),
        label = "card_border"
    )
    val iconBg by animateColorAsState(
        targetValue = if (isActive) device.activeColor.copy(alpha = 0.2f) else SurfaceVariant,
        animationSpec = tween(350),
        label = "icon_bg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) device.activeColor else TextSecondary,
        animationSpec = tween(350),
        label = "icon_tint"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderCol, RoundedCornerShape(20.dp)),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = device.icon,
                        contentDescription = device.name,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                DeviceSwitch(
                    isOn = isActive,
                    activeColor = device.activeColor,
                    onToggle = {
                        val newType = when (val t = device.type) {
                            is DeviceType.Light -> t.copy(isOn = !t.isOn)
                            is DeviceType.AirConditioner -> t.copy(isOn = !t.isOn)
                            is DeviceType.Curtain -> t
                            is DeviceType.Purifier -> t.copy(isOn = !t.isOn)
                        }
                        onDeviceUpdate(device.copy(type = newType))
                    }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = device.name,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = device.room,
                color = TextSecondary,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            DeviceControlContent(device, isActive, onDeviceUpdate)
        }
    }
}

@Composable
private fun DeviceSwitch(
    isOn: Boolean,
    activeColor: Color,
    onToggle: () -> Unit
) {
    val trackColor by animateColorAsState(
        targetValue = if (isOn) activeColor else InactiveGray,
        animationSpec = tween(250),
        label = "switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (isOn) 20.dp else 0.dp,
        animationSpec = tween(250),
        label = "switch_thumb"
    )

    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(trackColor)
            .clickable(onClick = onToggle)
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(start = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
private fun DeviceControlContent(
    device: Device,
    isActive: Boolean,
    onDeviceUpdate: (Device) -> Unit
) {
    when (val type = device.type) {
        is DeviceType.Light -> LightControl(type, isActive) { newType ->
            onDeviceUpdate(device.copy(type = newType))
        }
        is DeviceType.AirConditioner -> AcControl(type, isActive) { newType ->
            onDeviceUpdate(device.copy(type = newType))
        }
        is DeviceType.Curtain -> CurtainControl(type) { newType ->
            onDeviceUpdate(device.copy(type = newType))
        }
        is DeviceType.Purifier -> PurifierControl(type, isActive) { newType ->
            onDeviceUpdate(device.copy(type = newType))
        }
    }
}

@Composable
private fun LightControl(
    type: DeviceType.Light,
    isActive: Boolean,
    onUpdate: (DeviceType.Light) -> Unit
) {
    Column {
        Text(
            text = if (isActive) "${(type.brightness * 100).toInt()}%" else "已关闭",
            color = if (isActive) PrimaryAmber else TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Slider(
            value = type.brightness,
            onValueChange = { onUpdate(type.copy(brightness = it)) },
            enabled = isActive,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryAmber,
                activeTrackColor = PrimaryAmber,
                inactiveTrackColor = SurfaceVariant,
                disabledThumbColor = InactiveGray,
                disabledActiveTrackColor = InactiveGray
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AcControl(
    type: DeviceType.AirConditioner,
    isActive: Boolean,
    onUpdate: (DeviceType.AirConditioner) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleStepButton(
            icon = Icons.Filled.Remove,
            enabled = isActive && type.targetTemp > 16,
            onClick = { onUpdate(type.copy(targetTemp = type.targetTemp - 1)) }
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${type.targetTemp}°",
                color = if (isActive) SecondaryBlue else TextSecondary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "目标温度",
                color = TextSecondary,
                fontSize = 10.sp
            )
        }
        CircleStepButton(
            icon = Icons.Filled.Add,
            enabled = isActive && type.targetTemp < 30,
            onClick = { onUpdate(type.copy(targetTemp = type.targetTemp + 1)) }
        )
    }
}

@Composable
private fun CircleStepButton(
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (enabled) SecondaryBlue.copy(alpha = 0.15f) else SurfaceVariant,
        label = "step_bg"
    )
    val tint by animateColorAsState(
        targetValue = if (enabled) SecondaryBlue else InactiveGray,
        label = "step_tint"
    )
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun CurtainControl(
    type: DeviceType.Curtain,
    onUpdate: (DeviceType.Curtain) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CurtainState.entries.forEach { state ->
            val selected = type.state == state
            val bg by animateColorAsState(
                targetValue = if (selected) AccentPurple else SurfaceVariant,
                animationSpec = tween(250),
                label = "curtain_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (selected) Color.White else TextSecondary,
                animationSpec = tween(250),
                label = "curtain_text"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable {
                        onUpdate(type.copy(state = state))
                    }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.label,
                    color = textColor,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun PurifierControl(
    type: DeviceType.Purifier,
    isActive: Boolean,
    onUpdate: (DeviceType.Purifier) -> Unit
) {
    val speeds = listOf("自动", "低", "中", "高")
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            speeds.forEachIndexed { index, label ->
                val selected = type.speed == index
                val bg by animateColorAsState(
                    targetValue = if (selected && isActive) AccentGreen else SurfaceVariant,
                    label = "speed_bg"
                )
                val color by animateColorAsState(
                    targetValue = when {
                        selected && isActive -> Color.White
                        isActive -> TextPrimary
                        else -> TextSecondary
                    },
                    label = "speed_text"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg)
                        .clickable(enabled = isActive) {
                            onUpdate(type.copy(speed = index))
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = color,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Air,
                contentDescription = null,
                tint = if (isActive) AccentGreen else InactiveGray,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isActive) "净化中 · ${speeds[type.speed]}档" else "待机",
                color = if (isActive) AccentGreen else TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun BottomControlBar(
    isGlobalOn: Boolean,
    onToggleGlobal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barColor by animateColorAsState(
        targetValue = if (isGlobalOn) SurfaceDark else SurfaceVariant,
        label = "bottom_bar"
    )
    val buttonColor by animateColorAsState(
        targetValue = if (isGlobalOn) PrimaryAmber else InactiveGray,
        label = "power_btn"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = barColor,
        shadowElevation = 12.dp,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isGlobalOn) "全屋设备运行中" else "全屋设备已关闭",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isGlobalOn) "8 台设备 · 预计功耗 1.2 kW" else "点击右侧按钮一键开启",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(buttonColor.copy(alpha = 0.15f))
                    .clickable(onClick = onToggleGlobal)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.PowerSettingsNew,
                    contentDescription = "总开关",
                    tint = buttonColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isGlobalOn) "全部关闭" else "全部开启",
                    color = buttonColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun applyScenePreset(sceneId: String, devices: List<Device>): List<Device> {
    return devices.map { device ->
        when (sceneId) {
            "home" -> when (device.id) {
                "main_light" -> device.copy(type = DeviceType.Light(true, 0.8f))
                "ac" -> device.copy(type = DeviceType.AirConditioner(true, 25))
                "curtain" -> device.copy(type = DeviceType.Curtain(CurtainState.OPEN))
                "purifier" -> device.copy(type = DeviceType.Purifier(true, 1))
                else -> device
            }
            "movie" -> when (device.id) {
                "main_light" -> device.copy(type = DeviceType.Light(true, 0.2f))
                "ac" -> device.copy(type = DeviceType.AirConditioner(true, 24))
                "curtain" -> device.copy(type = DeviceType.Curtain(CurtainState.CLOSED))
                "purifier" -> device.copy(type = DeviceType.Purifier(true, 2))
                else -> device
            }
            "guest" -> when (device.id) {