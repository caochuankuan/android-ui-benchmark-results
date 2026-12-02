页面采用暖白背景、深森林绿与柔和杏色，营造安静、舒适的客厅氛围，并通过统一圆角和清晰留白建立视觉层级。顶部以大字号温度和环境指标形成信息焦点，中部采用横向场景栏与双列设备卡片，让常用操作直接可达。四种场景会同步调整设备状态，手动操作后自动进入“自定义”模式；设备开关、亮度、空调温度、窗帘和净化档位均具备真实状态响应。底部固定全屋总开关，配合颜色、数值和窗帘位置动画提供即时反馈。

以下为完整单文件代码，可放入启用了 Compose 的 Android 工程中，仅使用常规 `activity-compose`、Compose Foundation 和 Material 3 依赖。

```kotlin
package com.example.smarthome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private object HomeColors {
    val Background = Color(0xFFF5F4EF)
    val Surface = Color(0xFFFFFFFF)
    val Ink = Color(0xFF253A32)
    val Muted = Color(0xFF79857E)
    val Green = Color(0xFF315E4B)
    val GreenSoft = Color(0xFFE8F0E9)
    val GreenBorder = Color(0xFFD5E3D8)
    val Apricot = Color(0xFFF0D7AF)
    val ApricotSoft = Color(0xFFFBF2E4)
    val ApricotInk = Color(0xFF8D642B)
    val Neutral = Color(0xFFF0F2EE)
    val Border = Color(0xFFE6EAE3)
}

private enum class Scene(val title: String, val subtitle: String) {
    Home("回家", "温暖迎接"),
    Cinema("观影", "沉浸时光"),
    Guests("会客", "明亮舒适"),
    Sleep("睡眠", "安静入夜")
}

private enum class CurtainAction(val title: String) {
    Open("打开"),
    Pause("暂停"),
    Close("合上")
}

private enum class FanMode(val title: String) {
    Auto("自动"),
    Gentle("柔风"),
    Strong("强劲")
}

private enum class DeviceKind {
    Light, AirConditioner, Curtain, Purifier
}

private data class Environment(
    val temperature: Int = 24,
    val humidity: Int = 52,
    val airQuality: String = "优",
    val onlineDevices: Int = 4
)

private data class RoomState(
    val lightOn: Boolean = true,
    val brightness: Float = 72f,
    val acOn: Boolean = true,
    val targetTemperature: Int = 24,
    val curtainAction: CurtainAction = CurtainAction.Open,
    val curtainPosition: Float = 1f,
    val purifierOn: Boolean = true,
    val fanMode: FanMode = FanMode.Auto
) {
    val poweredDevices: Int
        get() = listOf(lightOn, acOn, purifierOn).count { it }

    val hasActiveDevices: Boolean
        get() = poweredDevices > 0
}

private object MockHome {
    val environment = Environment()

    fun sceneState(scene: Scene): RoomState = when (scene) {
        Scene.Home -> RoomState()
        Scene.Cinema -> RoomState(
            lightOn = true,
            brightness = 18f,
            acOn = true,
            targetTemperature = 25,
            curtainAction = CurtainAction.Close,
            curtainPosition = 0f,
            purifierOn = true,
            fanMode = FanMode.Gentle
        )
        Scene.Guests -> RoomState(
            lightOn = true,
            brightness = 100f,
            acOn = true,
            targetTemperature = 23,
            curtainAction = CurtainAction.Open,
            curtainPosition = 1f,
            purifierOn = true,
            fanMode = FanMode.Strong
        )
        Scene.Sleep -> RoomState(
            lightOn = false,
            brightness = 10f,
            acOn = true,
            targetTemperature = 26,
            curtainAction = CurtainAction.Close,
            curtainPosition = 0f,
            purifierOn = true,
            fanMode = FanMode.Gentle
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartHomeTheme {
                LivingRoomScreen()
            }
        }
    }
}

@Composable
private fun SmartHomeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = HomeColors.Green,
            onPrimary = Color.White,
            primaryContainer = HomeColors.GreenSoft,
            onPrimaryContainer = HomeColors.Ink,
            background = HomeColors.Background,
            onBackground = HomeColors.Ink,
            surface = HomeColors.Surface,
            onSurface = HomeColors.Ink,
            onSurfaceVariant = HomeColors.Muted,
            outline = HomeColors.Border
        ),
        content = content
    )
}

@Composable
fun LivingRoomScreen() {
    val environment = remember { MockHome.environment }
    var room by remember { mutableStateOf(MockHome.sceneState(Scene.Home)) }
    var selectedScene by remember { mutableStateOf<Scene?>(Scene.Home) }

    // 每次手动调整都保留当前设备状态，同时解除场景选中。
    val updateRoom: (RoomState) -> Unit = {
        room = it
        selectedScene = null
    }

    // 动画值同时作为暂停时的实际窗帘位置。
    val curtainPosition by animateFloatAsState(
        targetValue = room.curtainPosition,
        animationSpec = tween(durationMillis = 1800),
        label = "Curtain position"
    )

    Scaffold(
        containerColor = HomeColors.Background,
        bottomBar = {
            GlobalControlBar(
                activeCount = room.poweredDevices,
                hasActiveDevices = room.hasActiveDevices,
                onToggle = {
                    val turnOn = !room.hasActiveDevices
                    updateRoom(
                        room.copy(
                            lightOn = turnOn,
                            acOn = turnOn,
                            purifierOn = turnOn,
                            curtainAction = if (turnOn) {
                                CurtainAction.Open
                            } else {
                                CurtainAction.Close
                            },
                            curtainPosition = if (turnOn) 1f else 0f
                        )
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            PageHeader()
            EnvironmentCard(environment)

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SectionHeading(
                    title = "随心切换",
                    subtitle = selectedScene?.subtitle ?: "自定义模式"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Scene.values().forEach { scene ->
                        SceneChip(
                            scene = scene,
                            isSelected = selectedScene == scene,
                            onClick = {
                                selectedScene = scene
                                room = MockHome.sceneState(scene)
                            }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SectionHeading(
                    title = "客厅设备",
                    subtitle = "${environment.onlineDevices} 台在线"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LightCard(
                        modifier = Modifier.weight(1f),
                        room = room,
                        onPowerChange = {
                            updateRoom(room.copy(lightOn = it))
                        },
                        onBrightnessChange = {
                            updateRoom(room.copy(brightness = it))
                        }
                    )
                    AirConditionerCard(
                        modifier = Modifier.weight(1f),
                        room = room,
                        onPowerChange = {
                            updateRoom(room.copy(acOn = it))
                        },
                        onTemperatureChange = {
                            updateRoom(
                                room.copy(targetTemperature = it.coerceIn(16, 30))
                            )
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CurtainCard(
                        modifier = Modifier.weight(1f),
                        action = room.curtainAction,
                        position = curtainPosition,
                        onActionChange = { action ->
                            updateRoom(
                                room.copy(
                                    curtainAction = action,
                                    curtainPosition = when (action) {
                                        CurtainAction.Open -> 1f
                                        CurtainAction.Close -> 0f
                                        CurtainAction.Pause -> curtainPosition
                                    }
                                )
                            )
                        }
                    )
                    PurifierCard(
                        modifier = Modifier.weight(1f),
                        room = room,
                        onPowerChange = {
                            updateRoom(room.copy(purifierOn = it))
                        },
                        onModeChange = {
                            updateRoom(room.copy(fanMode = it))
                        }
                    )
                }
            }

            Text(
                text = "演示家庭 · 状态仅在本页面生效",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                style = MaterialTheme.typography.labelSmall,
                color = HomeColors.Muted
            )
        }
    }
}

@Composable
private fun PageHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "MY HOME / 我的家",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                color = HomeColors.Muted
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = "客厅",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = HomeColors.Ink
            )
        }
        Surface(
            shape = CircleShape,
            color = HomeColors.GreenSoft
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "家",
                    color = HomeColors.Green,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}

@Composable
private fun EnvironmentCard(environment: Environment) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = HomeColors.Green,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "此刻，舒适正好",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier
                                .size(5.dp)
                                .background(Color(0xFFB9DDB8), CircleShape)
                        )
                        Text(
                            text = "${environment.onlineDevices} 台在线",
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${environment.temperature}",
                    fontSize = 62.sp,
                    lineHeight = 66.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-3).sp,
                    color = Color.White
                )
                Text(
                    text = "°C",
                    modifier = Modifier.padding(start = 5.dp, bottom = 15.dp),
                    fontSize = 24.sp,
                    color = HomeColors.Apricot
                )
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "室内温度",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = "适宜居家",
                        color = HomeColors.Apricot,
                        fontSize = 14.sp
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

            Row(modifier = Modifier.fillMaxWidth()) {
                EnvironmentMetric(
                    modifier = Modifier.weight(1f),
                    label = "相对湿度",
                    value = "${environment.humidity}%"
                )
                Box(
                    Modifier
                        .height(36.dp)
                        .width(1.dp)
                        .background(Color.White.copy(alpha = 0.16f))
                )
                EnvironmentMetric(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 24.dp),
                    label = "PM2.5 空气质量",
                    value = environment.airQuality
                )
            }
        }
    }
}

@Composable
private fun EnvironmentMetric(
    modifier: Modifier,
    label: String,
    value: String
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 11.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = HomeColors.Ink
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = HomeColors.Muted
        )
    }
}

@Composable
private fun SceneChip(
    scene: Scene,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (isSelected) HomeColors.Green else HomeColors.Surface,
        animationSpec = tween(220),
        label = "Scene background"
    )
    val foreground by animateColorAsState(
        targetValue = if (isSelected) Color.White else HomeColors.Muted,
        animationSpec = tween(220),
        label = "Scene foreground"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = background,
        modifier = Modifier.semantics {
            selected = isSelected
            role = Role.RadioButton
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .background(
                        if (isSelected) HomeColors.Apricot
                        else HomeColors.Border,
                        CircleShape
                    )
            )
            Text(
                text = scene.title,
                color = foreground,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DeviceCard(
    modifier: Modifier,
    active: Boolean,
    warm: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val background by animateColorAsState(
        targetValue = when {
            active && warm -> HomeColors.ApricotSoft
            active -> HomeColors.GreenSoft
            else -> HomeColors.Surface
        },
        animationSpec = tween(300),
        label = "Device background"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun DeviceHeader(
    kind: DeviceKind,
    active: Boolean,
    powerLabel: String? = null,
    onPowerChange: ((Boolean) -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        DeviceGlyph(kind = kind, active = active)
        if (onPowerChange != null) {
            Switch(
                checked = active,
                onCheckedChange = onPowerChange,
                modifier = Modifier.semantics {
                    contentDescription = powerLabel.orEmpty()
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = HomeColors.Green,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = HomeColors.Muted,
                    uncheckedTrackColor = HomeColors.Border,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        } else {
            Text(
                text = "在线",
                fontSize = 10.sp,
                color = HomeColors.Green
            )
        }
    }
}

@Composable
private fun DeviceTitle(title: String, status: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = HomeColors.Ink
        )
        Text(
            text = status,
            fontSize = 11.sp,
            color = HomeColors.Muted
        )
    }
}

@Composable
private fun LightCard(
    modifier: Modifier,
    room: RoomState,
    onPowerChange: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    DeviceCard(modifier = modifier, active = room.lightOn, warm = true) {
        DeviceHeader(
            kind = DeviceKind.Light,
            active = room.lightOn,
            powerLabel = "主灯开关",
            onPowerChange = onPowerChange
        )
        DeviceTitle("主灯", if (room.lightOn) "已开启 · 暖光" else "已关闭")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${room.brightness.roundToInt()}%",
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                color = if (room.lightOn) HomeColors.ApricotInk else HomeColors.Muted
            )
            Text(
                text = "亮度",
                modifier = Modifier.padding(bottom = 5.dp),
                fontSize = 11.sp,
                color = HomeColors.Muted
            )
        }
        Slider(
            value = room.brightness,
            onValueChange = onBrightnessChange,
            enabled = room.lightOn,
            valueRange = 1f..100f,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .semantics { contentDescription = "主灯亮度百分比" },
            colors = SliderDefaults.colors(
                thumbColor = HomeColors.ApricotInk,
                activeTrackColor = HomeColors.ApricotInk,
                inactiveTrackColor = HomeColors.Apricot,
                disabledThumbColor = HomeColors.Muted,
                disabledActiveTrackColor = HomeColors.Border
            )
        )
    }
}

@Composable
private fun AirConditionerCard(
    modifier: Modifier,
    room: RoomState,
    onPowerChange: (Boolean) -> Unit,
    onTemperatureChange: (Int) -> Unit
) {
    DeviceCard(modifier = modifier, active = room.acOn) {
        DeviceHeader(
            kind = DeviceKind.AirConditioner,
            active = room.acOn,
            powerLabel = "空调开关",
            onPowerChange = onPowerChange
        )
        DeviceTitle("空调", if (room.acOn) "已开启 · 制冷" else "已关闭")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${room.targetTemperature}°C",
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                color = if (room.acOn) HomeColors.Green else HomeColors.Muted
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TemperatureButton(
                modifier = Modifier.weight(1f),
                symbol = "−",
                description = "降低目标温度",
                enabled = room.acOn && room.targetTemperature > 16,
                onClick = { onTemperatureChange(room.targetTemperature - 1) }
            )
            TemperatureButton(
                modifier = Modifier.weight(1f),
                symbol = "+",
                description = "提高目标温度",
                enabled = room.acOn && room.targetTemperature < 30,
                onClick = { onTemperatureChange(room.targetTemperature + 1) }
            )
        }
    }
}

@Composable
private fun TemperatureButton(
    modifier: Modifier,
    symbol: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(48.dp)
            .semantics { contentDescription = description },
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = if (enabled) 0.85f else 0.4f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = symbol,
                fontSize = 23.sp,
                color = if (enabled) HomeColors.Green else HomeColors.Muted
            )
        }
    }
}

@Composable
private fun CurtainCard(
    modifier: Modifier,
    action: CurtainAction,
    position: Float,
    onActionChange: (CurtainAction) -> Unit
) {
    val percentage = (position * 100).roundToInt()
    val status = when (action) {
        CurtainAction.Open -> if (percentage == 100) "已完全打开" else "正在打开"
        CurtainAction.Close -> if (percentage == 0) "已完全合上" else "正在合上"
        CurtainAction.Pause -> "已暂停"
    }

    DeviceCard(modifier = modifier, active = true) {
        DeviceHeader(kind = DeviceKind.Curtain, active = true)
        DeviceTitle("电动窗帘", "$status · $percentage%")
        CurtainIllustration(
            position = position,
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CurtainAction.values().forEach { item ->
                ChoiceButton(
                    modifier = Modifier.weight(1f),
                    title = item.title,
                    isSelected = action == item,
                    enabled = true,
                    description = "窗帘${item.title}",
                    onClick = { onActionChange(item) }
                )
            }
        }
    }
}

@Composable
private fun PurifierCard(
    modifier: Modifier,
    room: RoomState,
    onPowerChange: (Boolean) -> Unit,
    onModeChange: (FanMode) -> Unit
) {
    DeviceCard(modifier = modifier, active = room.purifierOn) {
        DeviceHeader(
            kind = DeviceKind.Purifier,
            active = room.purifierOn,
            powerLabel = "空气净化器开关",
            onPowerChange = onPowerChange
        )
        DeviceTitle(
            title = "空气净化器",
            status = if (room.purifierOn) "已开启 · ${room.fanMode.title}" else "已关闭"
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "空气优",
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = if (room.purifierOn) HomeColors.Green else HomeColors.Muted
            )
            Box(
                Modifier
                    .size(8.dp)
                    .background(
                        if (room.purifierOn) HomeColors.Green else HomeColors.Muted,
                        CircleShape
                    )
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FanMode.values().forEach { mode ->
                ChoiceButton(
                    modifier = Modifier.weight(1f),
                    title = mode.title,
                    isSelected = room.fanMode == mode,
                    enabled = room.purifierOn,
                    description = "净化器${mode.title}档位",
                    onClick = { onModeChange(mode) }
                )
            }
        }
    }
}

@Composable
private fun ChoiceButton(
    modifier: Modifier,
    title: String,
    isSelected: Boolean,
    enabled: Boolean,
    description: String,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (isSelected && enabled) {
            HomeColors.Green
        } else {
            Color.White.copy(alpha = 0.7f)
        },
        animationSpec = tween(200),
        label = "Choice background"
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = background,
        modifier = modifier
            .height(48.dp)
            .semantics {
                contentDescription = description
                selected = isSelected
                role = Role.RadioButton
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                color = when {
                    !enabled -> HomeColors.Muted
                    isSelected -> Color.White
                    else -> HomeColors.Green
                }
            )
        }
    }
}

@Composable
private fun CurtainIllustration(position: Float, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val top = 5.dp.toPx()
        val bottom = size.height - 5.dp.toPx()
        val left = size.width * 0.18f
        val right = size.width * 0.82f
        val windowWidth = right - left
        val panelWidth = windowWidth * (0.48f - position * 0.35f)
        val stroke = 1.5.dp.toPx()

        drawRoundRect(
            color = Color.White.copy(alpha = 0.65f),
            topLeft = Offset(left, top),
            size = Size(windowWidth, bottom - top),
            cornerRadius = CornerRadius(3.dp.toPx())
        )
        drawLine(
            color = HomeColors.GreenBorder,
            start = Offset(size.width / 2f, top),
            end = Offset(size.width / 2f, bottom),
            strokeWidth = stroke
        )
        drawRect(
            color = HomeColors.Green.copy(alpha = 0.6f),
            topLeft = Offset(left, top),
            size = Size(panelWidth, bottom - top)
        )
        drawRect(
            color = HomeColors.Green.copy(alpha = 0.6f),
            topLeft = Offset(right - panelWidth, top),
            size = Size(panelWidth, bottom - top)
        )
        drawLine(
            color = HomeColors.Green,
            start = Offset(left - 4.dp.toPx(), top),
            end = Offset(right + 4.dp.toPx(), top),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun DeviceGlyph(kind: DeviceKind, active: Boolean) {
    val color by animateColorAsState(
        targetValue = when {
            !active -> HomeColors.Muted
            kind == DeviceKind.Light -> HomeColors.ApricotInk
            else -> HomeColors.Green
        },
        label = "Device icon color"
    )

    Canvas(modifier = Modifier.size(30.dp)) {
        val width = size.width
        val height = size.height
        val lineWidth = 1.7.dp.toPx()
        val stroke = Stroke(width = lineWidth, cap = StrokeCap.Round)

        when (kind) {
            DeviceKind.Light -> {
                drawCircle(
                    color = color,
                    radius = width * 0.24f,
                    center = Offset(width * 0.5f, height * 0.38f),
                    style = stroke
                )
                drawLine(
                    color = color,
                    start = Offset(width * 0.39f, height * 0.64f),
                    end = Offset(width * 0.61f, height * 0.64f),
                    strokeWidth = lineWidth,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(width * 0.42f, height * 0.78f),
                    end = Offset(width * 0.58f, height * 0.78f),
                    strokeWidth = lineWidth,
                    cap = StrokeCap.Round
                )
            }

            DeviceKind.AirConditioner -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(width * 0.1f, height * 0.2f),
                    size = Size(width * 0.8f, height * 0.4f),
                    cornerRadius = CornerRadius(width * 0.09f),
                    style = stroke
                )
                drawLine(
                    color = color,
                    start = Offset(width * 0.23f, height * 0.46f),
                    end = Offset(width * 0.77f, height * 0.46f),
                    strokeWidth = lineWidth,
                    cap = StrokeCap.Round
                )
                listOf(0.32f, 0.5f, 0.68f).forEach { x ->
                    drawLine(
                        color = color,
                        start = Offset(width * x, height * 0.72f),
                        end = Offset(width * x, height * 0.85f),
                        strokeWidth = lineWidth,
                        cap = StrokeCap.Round
                    )
                }
            }

            DeviceKind.Curtain -> {
                drawLine(
                    color = color,
                    start = Offset(width * 0.1f, height * 0.15f),
                    end = Offset(width * 0.9f, height * 0.15f),
                    strokeWidth = lineWidth,
                    cap = StrokeCap.Round
                )
                listOf(0.18f, 0.58f).forEach { x ->
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(width * x, height * 0.2f),
                        size = Size(width * 0.24f, height * 0.62f),
                        cornerRadius = CornerRadius(width * 0.03f),
                        style = stroke
                    )
                }
            }

            DeviceKind.Purifier -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(width * 0.25f, height * 0.1f),
                    size = Size(width * 0.5f, height * 0.8f),
                    cornerRadius = CornerRadius(width * 0.12f),
                    style = stroke
                )
                drawCircle(
                    color = color,
                    radius = width * 0.035f,
                    center = Offset(width * 0.5f, height * 0.28f)
                )
                listOf(0.51f, 0.64f, 0.77f).forEach { y ->
                    drawLine(
                        color = color,
                        start = Offset(width * 0.37f, height * y),
                        end = Offset(width * 0.63f, height * y),
                        strokeWidth = lineWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
private fun GlobalControlBar(
    activeCount: Int,
    hasActiveDevices: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        color = HomeColors.Surface,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(HomeColors.GreenSoft, CircleShape)
                    .border(1.dp, HomeColors.GreenBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⏻",
                    fontSize = 23.sp,
                    color = HomeColors.Green
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "全屋掌控",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HomeColors.Ink
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (hasActiveDevices) {
                        "$activeCount 台开启 · 联动窗帘"
                    } else {
                        "设备已关闭 · 一键唤醒"
                    },
                    fontSize = 10.sp,
                    color = HomeColors.Muted
                )
            }
            Button(
                onClick = onToggle,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 14.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeColors.Green,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Text(
                    text = if (hasActiveDevices) "全部关闭" else "全部开启",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Preview(
    name = "客厅控制中心",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 900
)
@Composable
private fun LivingRoomScreenPreview() {
    SmartHomeTheme {
        LivingRoomScreen()
    }
}
```