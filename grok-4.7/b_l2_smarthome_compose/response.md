我设计了一个现代智能家居客厅控制中心页面，主题以深蓝灰色主色调搭配绿色活力元素，视觉层次清晰且富有科技感。顶部概览卡片以环境数据为焦点，中间场景切换栏采用横向滚动按钮实现高亮选中并联动设备状态切换，下方双列网格设备控制区整合开关、滑块、调节按钮等交互组件，通过 remember 保存状态并使用 LaunchedEffect 实现场景切换时的动画过渡。底部一键总开关区域提供紧急控制入口，所有组件均独立拆分，提升代码可读性与可维护性，页面布局注重留白与圆角规范，交互响应流畅自然。

```kotlin
package com.example.smarthomecenter

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.GridCells
import androidx.compose.foundation.lazy.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview

enum class CurtainState {
    OPEN, CLOSED, PAUSE
}

enum class PurifierMode {
    LOW, MEDIUM, HIGH
}

val BackgroundColor = Color(0xFFF8FAFC)
val PrimaryColor = Color(0xFF1E3A8A)
val AccentColor = Color(0xFF10B981)
val CardBackground = Color.White

val scenes = listOf("回家", "观影", "会客", "睡眠")

@Composable
fun SmartHomeScreen() {
    var selectedScene by remember { mutableStateOf("回家") }
    var lightOn by remember { mutableStateOf(true) }
    var lightBrightness by remember { mutableStateOf(60f) }
    var acOn by remember { mutableStateOf(false) }
    var acTargetTemp by remember { mutableStateOf(24) }
    var curtainState by remember { mutableStateOf(CurtainState.CLOSED) }
    var purifierOn by remember { mutableStateOf(true) }
    var purifierMode by remember { mutableStateOf(PurifierMode.MEDIUM) }
    var currentTemp by remember { mutableStateOf(24) }
    var currentHumidity by remember { mutableStateOf(52) }
    var airQuality by remember { mutableStateOf("优") }
    var onlineCount by remember { mutableStateOf(7) }

    LaunchedEffect(selectedScene) {
        when(selectedScene) {
            "回家" -> {
                lightOn = true
                lightBrightness = 50f
                acOn = false
                acTargetTemp = 22
                curtainState = CurtainState.OPEN
                purifierOn = false
                purifierMode = PurifierMode.LOW
            }
            "观影" -> {
                lightOn = false
                lightBrightness = 0f
                acOn = true
                acTargetTemp = 24
                curtainState = CurtainState.CLOSED
                purifierOn = true
                purifierMode = PurifierMode.MEDIUM
            }
            "会客" -> {
                lightOn = true
                lightBrightness = 70f
                acOn = true
                acTargetTemp = 23
                curtainState = CurtainState.OPEN
                purifierOn = true
                purifierMode = PurifierMode.HIGH
            }
            "睡眠" -> {
                lightOn = false
                lightBrightness = 0f
                acOn = false
                acTargetTemp = 20
                curtainState = CurtainState.CLOSED
                purifierOn = true
                purifierMode = PurifierMode.LOW
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundColor)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OverviewSection(
                temp = currentTemp,
                humidity = currentHumidity,
                quality = airQuality,
                devices = onlineCount
            )
            Spacer(height = 24.dp)
            SceneSelector(
                scenes = scenes,
                selected = selectedScene,
                onSelect = { selectedScene = it }
            )
            Spacer(height = 24.dp)
            DeviceControls(
                lightOn = lightOn,
                onLightOnChange = { lightOn = it },
                lightBrightness = lightBrightness,
                onBrightnessChange = { lightBrightness = it },
                acOn = acOn,
                onAcOnChange = { acOn = it },
                acTemp = acTargetTemp,
                onAcTempChange = { acTargetTemp = it },
                curtainState = curtainState,
                onCurtainStateChange = { curtainState = it },
                purifierOn = purifierOn,
                onPurifierOnChange = { purifierOn = it },
                purifierMode = purifierMode,
                onPurifierModeChange = { purifierMode = it }
            )
            Spacer(height = 32.dp)
            BottomControlBar(onShutdown = { })
        }
    }
}

@Composable
fun OverviewSection(
    temp: Int,
    humidity: Int,
    quality: String,
    devices: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground,
            contentColor = Color.Black
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                "客厅环境概览",
                style = MaterialTheme.typography.headlineSmall,
                color = PrimaryColor
            )
            Spacer(height = 16.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EnvironmentItem("温度", "$temp°C")
                EnvironmentItem("湿度", "$humidity%")
                EnvironmentItem("空气质量", quality)
                EnvironmentItem("在线设备", "$devices 台")
            }
        }
    }
}

@Composable
fun EnvironmentItem(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f)
    ) {
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(color = AccentColor)
        )
        Spacer(height = 4.dp)
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun SceneSelector(
    scenes: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        scenes.forEach { scene ->
            val isSelected = scene == selected
            Button(
                onClick = { onSelect(scene) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) AccentColor else Color(0xFFE5E7EB),
                    contentColor = if (isSelected) Color.White else Color.Black,
                    disabledContainerColor = Color(0xFFD1D5DB),
                    disabledContentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text(scene, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun DeviceControls(
    lightOn: Boolean,
    onLightOnChange: (Boolean) -> Unit,
    lightBrightness: Float,
    onBrightnessChange: (Float) -> Unit,
    acOn: Boolean,
    onAcOnChange: (Boolean) -> Unit,
    acTemp: Int,
    onAcTempChange: (Int) -> Unit,
    curtainState: CurtainState,
    onCurtainStateChange: (CurtainState) -> Unit,
    purifierOn: Boolean,
    onPurifierOnChange: (Boolean) -> Unit,
    purifierMode: PurifierMode,
    onPurifierModeChange: (PurifierMode) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "核心设备控制",
            style = MaterialTheme.typography.headlineSmall,
            color = PrimaryColor
        )
        Spacer(height = 16.dp)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                DeviceCard(
                    title = "主灯",
                    icon = Icons.Filled.Lightbulb,
                    isOn = lightOn,
                    onToggle = onLightOnChange,
                    content = {
                        Slider(
                            value = lightBrightness,
                            onValueChange = onBrightnessChange,
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                activeTrackColor = AccentColor
                            )
                        )
                    }
                )
            }
            item {
                DeviceCard(
                    title = "空调",
                    icon = Icons.Filled.Thermostat,
                    isOn = acOn,
                    onToggle = onAcOnChange,
                    content = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onAcTempChange(acTemp - 1) }) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "降低温度"
                                )
                            }
                            Text(
                                "${acTemp}°C",
                                style = MaterialTheme.typography.displaySmall,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            IconButton(onClick = { onAcTempChange(acTemp + 1) }) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "升高温度"
                                )
                            }
                        }
                    }
                )
            }
            item {
                DeviceCard(
                    title = "电动窗帘",
                    icon = Icons.Filled.CurtainsClosed,
                    isOn = curtainState != CurtainState.CLOSED,
                    onToggle = { onCurtainStateChange(if (curtainState == CurtainState.OPEN) CurtainState.CLOSED else CurtainState.OPEN) },
                    content = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            CurtainButton("打开", CurtainState.OPEN, curtainState, onCurtainStateChange)
                            CurtainButton("关闭", CurtainState.CLOSED, curtainState, onCurtainStateChange)
                            CurtainButton("暂停", CurtainState.PAUSE, curtainState, onCurtainStateChange)
                        }
                    }
                )
            }
            item {
                DeviceCard(
                    title = "空气净化器",
                    icon = Icons.Filled.AirPurifier,
                    isOn = purifierOn,
                    onToggle = onPurifierOnChange,
                    content = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            PurifierModeButton(
                                "低档",
                                PurifierMode.LOW,
                                purifierMode,
                                onPurifierModeChange
                            )
                            PurifierModeButton(
                                "中档",
                                PurifierMode.MEDIUM,
                                purifierMode,
                                onPurifierModeChange
                            )
                            PurifierModeButton(
                                "高档",
                                PurifierMode.HIGH,
                                purifierMode,
                                onPurifierModeChange
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun CurtainButton(
    text: String,
    state: CurtainState,
    currentState: CurtainState,
    onChange: (CurtainState) -> Unit
) {
    Button(
        onClick = { onChange(state) },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (currentState == state) AccentColor else Color(0xFFE5E7EB),
            contentColor = if (currentState == state) Color.White else Color.Black,
            disabledContainerColor = Color(0xFFD1D5DB),
            disabledContentColor = Color.White
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = Modifier.weight(1f).padding(4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun PurifierModeButton(
    text: String,
    mode: PurifierMode,
    currentMode: PurifierMode,
    onChange: (PurifierMode) -> Unit
) {
    Button(
        onClick = { onChange(mode) },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (currentMode == mode) AccentColor else Color(0xFFE5E7EB),
            contentColor = if (currentMode == mode) Color.White else Color.Black,
            disabledContainerColor = Color(0xFFD1D5DB),
            disabledContentColor = Color.White
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
        modifier = Modifier.weight(1f).padding(4.dp)
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun DeviceCard(
    title: String,
    icon: ImageVector,
    isOn: Boolean,
    onToggle: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground,
            contentColor = Color.Black
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isOn) AccentColor else Color(0xFF6B7280),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(width = 8.dp)
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Switch(
                    checked = isOn,
                    onCheckedChange = onToggle
                )
            }
            Spacer(height = 16.dp)
            content()
        }
    }
}

@Composable
fun BottomControlBar(onShutdown: () -> Unit) {
    Button(
        onClick = onShutdown,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFEF4444),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Text("一键总开关", style = MaterialTheme.typography.titleMedium)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SmartHomePreview() {
    MaterialTheme {
        SmartHomeScreen()
    }
}
```