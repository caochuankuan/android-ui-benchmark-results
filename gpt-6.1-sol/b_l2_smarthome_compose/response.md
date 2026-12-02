设计采用「暖白底色 + 松绿色强调色」，通过柔和的卡片层次、统一圆角和充足留白，营造安静、舒适的客厅氛围。顶部以大字号温度作为视觉焦点，搭配湿度、空气质量和在线设备信息；下方依次呈现场景切换与双列设备控制。四种场景会联动灯光、空调、窗帘与净化器，手动调节后自动切换为“自定义”状态，并通过颜色、数值与展开动画提供反馈。底部固定总控栏支持一键开启或关闭设备，代码基于标准 Compose Material 3，不依赖额外图标库或图片资源。

以下代码可放入启用了 **Jetpack Compose 和 Material 3** 的 Android 项目中，作为 `MainActivity.kt` 使用；请按项目实际情况调整 `package`。

```kotlin
package com.example.smarthome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private object HomeColors {
    val Background = Color(0xFFF5F5EF)
    val Surface = Color(0xFFFFFFFF)
    val Forest = Color(0xFF315D4B)
    val ForestDark = Color(0xFF224536)
    val Sage = Color(0xFFEAF0E6)
    val ActiveCard = Color(0xFFF0F4EB)
    val Ink = Color(0xFF25372E)
    val Muted = Color(0xFF7C877F)
    val Line = Color(0xFFE4E8DE)
    val Inactive = Color(0xFFF1F2ED)
    val Amber = Color(0xFFBF9250)
}

private enum class HomeIcon {
    HOME,
    MOVIE,
    GUEST,
    MOON,
    LIGHT,
    AIR,
    CURTAIN,
    PURIFIER,
    POWER,
    CHEVRON
}

private enum class Scene(
    val title: String,
    val icon: HomeIcon,
    val description: String
) {
    HOME("回家", HomeIcon.HOME, "灯光亮起，舒适即刻到位"),
    MOVIE("观影", HomeIcon.MOVIE, "调暗灯光，留一段沉浸时光"),
    GUEST("会客", HomeIcon.GUEST, "明亮清新，让相聚更自在"),
    SLEEP("睡眠", HomeIcon.MOON, "柔和安静，准备进入好梦")
}

private enum class CurtainMode(val title: String) {
    OPEN("开"),
    CLOSE("合"),
    PAUSE("暂停")
}

private data class LivingRoomState(
    val lightOn: Boolean = true,
    val brightness: Float = 72f,
    val airOn: Boolean = true,
    val temperature: Int = 24,
    val curtainMode: CurtainMode = CurtainMode.OPEN,
    val purifierOn: Boolean = true,
    val fanLevel: Int = 1
) {
    val allOn: Boolean
        get() = lightOn &&
            airOn &&
            purifierOn &&
            curtainMode == CurtainMode.OPEN

    val runningCount: Int
        get() = listOf(
            lightOn,
            airOn,
            purifierOn,
            curtainMode != CurtainMode.PAUSE
        ).count { it }
}

private object LivingRoomMock {
    const val CURRENT_TEMPERATURE = 24
    const val HUMIDITY = 52
    const val ONLINE_DEVICES = 4
    const val PM25 = 12

    val initialState = stateFor(Scene.HOME)

    fun stateFor(scene: Scene): LivingRoomState {
        return when (scene) {
            Scene.HOME -> LivingRoomState(
                lightOn = true,
                brightness = 72f,
                airOn = true,
                temperature = 24,
                curtainMode = CurtainMode.OPEN,
                purifierOn = true,
                fanLevel = 1
            )

            Scene.MOVIE -> LivingRoomState(
                lightOn = true,
                brightness = 18f,
                airOn = true,
                temperature = 24,
                curtainMode = CurtainMode.CLOSE,
                purifierOn = true,
                fanLevel = 0
            )

            Scene.GUEST -> LivingRoomState(
                lightOn = true,
                brightness = 100f,
                airOn = true,
                temperature = 23,
                curtainMode = CurtainMode.OPEN,
                purifierOn = true,
                fanLevel = 2
            )

            Scene.SLEEP -> LivingRoomState(
                lightOn = false,
                brightness = 10f,
                airOn = true,
                temperature = 26,
                curtainMode = CurtainMode.CLOSE,
                purifierOn = true,
                fanLevel = 0
            )
        }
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
            primary = HomeColors.Forest,
            onPrimary = Color.White,
            primaryContainer = HomeColors.Sage,
            onPrimaryContainer = HomeColors.Ink,
            background = HomeColors.Background,
            onBackground = HomeColors.Ink,
            surface = HomeColors.Surface,
            onSurface = HomeColors.Ink,
            outline = HomeColors.Line
        ),
        typography = Typography(
            headlineLarge = androidx.compose.ui.text.TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp
            ),
            bodyMedium = androidx.compose.ui.text.TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        ),
        content = content
    )
}

@Composable
fun LivingRoomScreen() {
    var devices by remember { mutableStateOf(LivingRoomMock.initialState) }
    var selectedScene by remember { mutableStateOf<Scene?>(Scene.HOME) }
    var showAirDetails by remember { mutableStateOf(false) }

    fun updateDevices(next: LivingRoomState) {
        devices = next
        selectedScene = null
    }

    Scaffold(
        containerColor = HomeColors.Background,
        bottomBar = {
            MasterControlBar(
                allOn = devices.allOn,
                onToggle = {
                    val turnOn = !devices.allOn
                    updateDevices(
                        devices.copy(
                            lightOn = turnOn,
                            airOn = turnOn,
                            purifierOn = turnOn,
                            curtainMode = if (turnOn) {
                                CurtainMode.OPEN
                            } else {
                                CurtainMode.CLOSE
                            }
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

            EnvironmentOverview(
                expanded = showAirDetails,
                onExpand = { showAirDetails = !showAirDetails }
            )

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SectionHeading(
                    title = "生活场景",
                    trailing = if (selectedScene == null) "自定义" else "一触即达"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Scene.entries.forEach { scene ->
                        SceneButton(
                            scene = scene,
                            selected = selectedScene == scene,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedScene = scene
                                devices = LivingRoomMock.stateFor(scene)
                            }
                        )
                    }
                }

                Text(
                    text = selectedScene?.description ?: "已按你的偏好调整设备",
                    color = HomeColors.Muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeading(
                    title = "我的设备",
                    trailing = "${LivingRoomMock.ONLINE_DEVICES} 台在线"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LightCard(
                        state = devices,
                        modifier = Modifier.weight(1f),
                        onPowerChange = {
                            updateDevices(devices.copy(lightOn = it))
                        },
                        onBrightnessChange = {
                            updateDevices(devices.copy(brightness = it))
                        }
                    )

                    AirConditionerCard(
                        state = devices,
                        modifier = Modifier.weight(1f),
                        onPowerChange = {
                            updateDevices(devices.copy(airOn = it))
                        },
                        onTemperatureChange = {
                            updateDevices(devices.copy(temperature = it))
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CurtainCard(
                        mode = devices.curtainMode,
                        modifier = Modifier.weight(1f),
                        onModeChange = {
                            updateDevices(devices.copy(curtainMode = it))
                        }
                    )

                    PurifierCard(
                        state = devices,
                        modifier = Modifier.weight(1f),
                        onPowerChange = {
                            updateDevices(devices.copy(purifierOn = it))
                        },
                        onFanChange = {
                            updateDevices(devices.copy(fanLevel = it))
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(HomeColors.Forest, CircleShape)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "家中一切安好 · 控制状态已同步",
                    fontSize = 11.sp,
                    color = HomeColors.Muted
                )
            }
        }
    }
}

@Composable
private fun PageHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = "MY SMART HOME",
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Medium,
                color = HomeColors.Muted
            )
            Text(
                text = "客厅",
                style = MaterialTheme.typography.headlineLarge,
                color = HomeColors.Ink
            )
            Text(
                text = "让舒适，刚刚好。",
                fontSize = 13.sp,
                color = HomeColors.Muted
            )
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .background(HomeColors.Sage, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            HomeGlyph(
                icon = HomeIcon.HOME,
                tint = HomeColors.Forest,
                modifier = Modifier.size(25.dp)
            )
        }
    }
}

@Composable
private fun EnvironmentOverview(
    expanded: Boolean,
    onExpand: () -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "environmentArrow"
    )

    Surface(
        color = HomeColors.Forest,
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .animateContentSize()
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "室内环境",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 13.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(Color(0xFFC6DCAA), CircleShape)
                    )
                    Text(
                        text = "${LivingRoomMock.ONLINE_DEVICES} 台设备在线",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }

            Row(
                modifier = Modifier.padding(top = 12.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LivingRoomMock.CURRENT_TEMPERATURE.toString(),
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-3).sp,
                    color = Color.White,
                    lineHeight = 68.sp
                )
                Text(
                    text = "°C",
                    modifier = Modifier.padding(start = 5.dp, bottom = 22.dp),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "舒适温度\n自在呼吸",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    lineHeight = 21.sp
                )
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.15f))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EnvironmentMetric(
                    label = "相对湿度",
                    value = "${LivingRoomMock.HUMIDITY}%",
                    modifier = Modifier.weight(1f)
                )
                EnvironmentMetric(
                    label = "PM2.5",
                    value = "优",
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = if (expanded) "收起空气详情" else "展开空气详情",
                            onClick = onExpand
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    HomeGlyph(
                        icon = HomeIcon.CHEVRON,
                        tint = Color.White,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(arrowRotation)
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Text(
                    text = "PM2.5 浓度 ${LivingRoomMock.PM25} μg/m³\n空气清新，当前无需加强净化",
                    modifier = Modifier.padding(top = 18.dp),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun EnvironmentMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 11.sp
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SectionHeading(title: String, trailing: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = HomeColors.Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = trailing,
            color = HomeColors.Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun SceneButton(
    scene: Scene,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (selected) HomeColors.Forest else HomeColors.Surface,
        animationSpec = tween(220),
        label = "sceneBackground"
    )
    val foreground by animateColorAsState(
        targetValue = if (selected) Color.White else HomeColors.Muted,
        animationSpec = tween(220),
        label = "sceneForeground"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .clickable(
                role = Role.RadioButton,
                onClick = onClick
            )
            .semantics {
                contentDescription =
                    "${scene.title}场景，${if (selected) "已选中" else "未选中"}"
            }
            .padding(vertical = 17.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HomeGlyph(
            icon = scene.icon,
            tint = foreground,
            modifier = Modifier.size(23.dp)
        )
        Text(
            text = scene.title,
            color = foreground,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun DeviceCard(
    title: String,
    subtitle: String,
    icon: HomeIcon,
    active: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (active) HomeColors.ActiveCard else HomeColors.Surface,
        animationSpec = tween(250),
        label = "deviceBackground"
    )

    Surface(
        modifier = modifier.heightIn(min = 260.dp),
        shape = RoundedCornerShape(24.dp),
        color = background
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        if (active) Color.White.copy(alpha = 0.85f)
                        else HomeColors.Inactive,
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                HomeGlyph(
                    icon = icon,
                    tint = if (active) HomeColors.Forest else HomeColors.Muted,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HomeColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = HomeColors.Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            content()
        }
    }
}

@Composable
private fun LightCard(
    state: LivingRoomState,
    modifier: Modifier,
    onPowerChange: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    DeviceCard(
        title = "客厅主灯",
        subtitle = if (state.lightOn) "暖白光 · 4000K" else "已关闭",
        icon = HomeIcon.LIGHT,
        active = state.lightOn,
        modifier = modifier
    ) {
        PowerRow(
            checked = state.lightOn,
            description = "主灯开关",
            onCheckedChange = onPowerChange
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("亮度", fontSize = 11.sp, color = HomeColors.Muted)
            Text(
                "${state.brightness.roundToInt()}%",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (state.lightOn) HomeColors.Forest else HomeColors.Muted
            )
        }

        Slider(
            value = state.brightness,
            onValueChange = onBrightnessChange,
            valueRange = 1f..100f,
            enabled = state.lightOn,
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .semantics { contentDescription = "主灯亮度" },
            colors = SliderDefaults.colors(
                thumbColor = HomeColors.Forest,
                activeTrackColor = HomeColors.Forest,
                inactiveTrackColor = HomeColors.Line
            )
        )
    }
}

@Composable
private fun AirConditionerCard(
    state: LivingRoomState,
    modifier: Modifier,
    onPowerChange: (Boolean) -> Unit,
    onTemperatureChange: (Int) -> Unit
) {
    DeviceCard(
        title = "空调",
        subtitle = if (state.airOn) "制冷 · 自动风" else "已关闭",
        icon = HomeIcon.AIR,
        active = state.airOn,
        modifier = modifier
    ) {
        PowerRow(
            checked = state.airOn,
            description = "空调开关",
            onCheckedChange = onPowerChange
        )

        Text(
            text = "目标温度",
            color = HomeColors.Muted,
            fontSize = 11.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TemperatureButton(
                text = "−",
                description = "降低温度",
                enabled = state.airOn && state.temperature > 16,
                onClick = {
                    onTemperatureChange((state.temperature - 1).coerceAtLeast(16))
                }
            )
            Text(
                text = "${state.temperature}°",
                fontSize = 28.sp,
                fontWeight = FontWeight.Medium,
                color = if (state.airOn) HomeColors.Ink else HomeColors.Muted
            )
            TemperatureButton(
                text = "+",
                description = "升高温度",
                enabled = state.airOn && state.temperature < 30,
                onClick = {
                    onTemperatureChange((state.temperature + 1).coerceAtMost(30))
                }
            )
        }
    }
}

@Composable
private fun CurtainCard(
    mode: CurtainMode,
    modifier: Modifier,
    onModeChange: (CurtainMode) -> Unit
) {
    DeviceCard(
        title = "电动窗帘",
        subtitle = when (mode) {
            CurtainMode.OPEN -> "正在执行打开"
            CurtainMode.CLOSE -> "正在执行关闭"
            CurtainMode.PAUSE -> "已暂停"
        },
        icon = HomeIcon.CURTAIN,
        active = mode != CurtainMode.PAUSE,
        modifier = modifier
    ) {
        Spacer(Modifier.height(6.dp))

        Text(
            text = when (mode) {
                CurtainMode.OPEN -> "迎接自然光"
                CurtainMode.CLOSE -> "留一份私密"
                CurtainMode.PAUSE -> "停在喜欢的位置"
            },
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = HomeColors.Forest
        )

        Text(
            text = "运行控制",
            color = HomeColors.Muted,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 6.dp)
        )

        SegmentedControl(
            options = CurtainMode.entries.map { it.title },
            selectedIndex = mode.ordinal,
            onSelect = { onModeChange(CurtainMode.entries[it]) },
            description = "窗帘"
        )
    }
}

@Composable
private fun PurifierCard(
    state: LivingRoomState,
    modifier: Modifier,
    onPowerChange: (Boolean) -> Unit,
    onFanChange: (Int) -> Unit
) {
    DeviceCard(
        title = "空气净化器",
        subtitle = if (state.purifierOn) "空气清新 · 滤芯 86%" else "已关闭",
        icon = HomeIcon.PURIFIER,
        active = state.purifierOn,
        modifier = modifier
    ) {
        PowerRow(
            checked = state.purifierOn,
            description = "空气净化器开关",
            onCheckedChange = onPowerChange
        )

        Text(
            text = "风速档位",
            color = HomeColors.Muted,
            fontSize = 11.sp
        )

        SegmentedControl(
            options = listOf("低", "中", "高"),
            selectedIndex = state.fanLevel,
            enabled = state.purifierOn,
            onSelect = onFanChange,
            description = "净化器风速"
        )
    }
}

@Composable
private fun PowerRow(
    checked: Boolean,
    description: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (checked) "已开启" else "已关闭",
            color = if (checked) HomeColors.Forest else HomeColors.Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.semantics {
                contentDescription = description
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = HomeColors.Forest,
                checkedBorderColor = HomeColors.Forest,
                uncheckedThumbColor = HomeColors.Muted,
                uncheckedTrackColor = HomeColors.Line,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun TemperatureButton(
    text: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
                if (enabled) Color.White else HomeColors.Line.copy(alpha = 0.5f)
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 22.sp,
            color = if (enabled) HomeColors.Forest
            else HomeColors.Muted.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    description: String,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.7f))
            .border(
                width = 1.dp,
                color = HomeColors.Line,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { index, text ->
            val selected = selectedIndex == index
            val background by animateColorAsState(
                targetValue = if (selected && enabled) {
                    HomeColors.Forest
                } else {
                    Color.Transparent
                },
                label = "segmentBackground"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(background)
                    .clickable(
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelect(index) }
                    )
                    .semantics {
                        contentDescription =
                            "$description$text，${if (selected) "已选中" else "未选中"}"
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    fontSize = 11.sp,
                    maxLines = 1,
                    color = when {
                        !enabled -> HomeColors.Muted.copy(alpha = 0.5f)
                        selected -> Color.White
                        else -> HomeColors.Muted
                    },
                    fontWeight = if (selected) {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                )
            }
        }
    }
}

@Composable
private fun MasterControlBar(
    allOn: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        color = HomeColors.Surface,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "全屋随心掌控",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HomeColors.Ink
                )
                Text(
                    text = "客厅设备 · 一键联动",
                    fontSize = 11.sp,
                    color = HomeColors.Muted
                )
            }

            Button(
                onClick = onToggle,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HomeColors.Forest,
                    contentColor = Color.White
                )
            ) {
                HomeGlyph(
                    icon = HomeIcon.POWER,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (allOn) "一键关闭" else "全部开启",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun HomeGlyph(
    icon: HomeIcon,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = size.minDimension * 0.065f
        val outline = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round
        )

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(
                color = tint,
                start = Offset(w * x1, h * y1),
                end = Offset(w * x2, h * y2),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        fun rectangle(
            left: Float,
            top: Float,
            right: Float,
            bottom: Float,
            radius: Float = 0.08f
        ) {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * left, h * top),
                size = Size(w * (right - left), h * (bottom - top)),
                cornerRadius = CornerRadius(w * radius, h * radius),
                style = outline
            )
        }

        when (icon) {
            HomeIcon.HOME -> {
                val roof = Path().apply {
                    moveTo(w * 0.12f, h * 0.45f)
                    lineTo(w * 0.5f, h * 0.12f)
                    lineTo(w * 0.88f, h * 0.45f)
                }
                drawPath(roof, tint, style = outline)
                line(0.23f, 0.4f, 0.23f, 0.86f)
                line(0.77f, 0.4f, 0.77f, 0.86f)
                line(0.23f, 0.86f, 0.77f, 0.86f)
                rectangle(0.43f, 0.6f, 0.58f, 0.86f, 0.02f)
            }

            HomeIcon.MOVIE -> {
                rectangle(0.12f, 0.2f, 0.88f, 0.8f)
                line(0.12f, 0.38f, 0.88f, 0.38f)
                line(0.3f, 0.2f, 0.4f, 0.38f)
                line(0.57f, 0.2f, 0.67f, 0.38f)
                val play = Path().apply {
                    moveTo(w * 0.43f, h * 0.48f)
                    lineTo(w * 0.63f, h * 0.59f)
                    lineTo(w * 0.43f, h * 0.7f)
                    close()
                }
                drawPath(play, tint)
            }

            HomeIcon.GUEST -> {
                drawCircle(
                    color = tint,
                    radius = w * 0.14f,
                    center = Offset(w * 0.5f, h * 0.3f),
                    style = outline
                )
                drawArc(
                    color = tint,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.24f, h * 0.56f),
                    size = Size(w * 0.52f, h * 0.45f),
                    style = outline
                )
                line(0.14f, 0.4f, 0.14f, 0.64f)
                line(0.86f, 0.4f, 0.86f, 0.64f)
            }

            HomeIcon.MOON -> {
                val moon = Path().apply {
                    moveTo(w * 0.66f, h * 0.12f)
                    cubicTo(
                        w * 0.08f, h * 0.12f,
                        w * 0.08f, h * 0.88f,
                        w * 0.62f, h * 0.88f
                    )
                    cubicTo(
                        w * 0.83f, h * 0.88f,
                        w * 0.9f, h * 0.72f,
                        w * 0.9f, h * 0.62f
                    )
                    cubicTo(
                        w * 0.49f, h * 0.72f,
                        w * 0.36f, h * 0.35f,
                        w * 0.66f, h * 0.12f
                    )
                    close()
                }
                drawPath(moon, tint, style = outline)
            }

            HomeIcon.LIGHT -> {
                drawArc(
                    color = tint,
                    startAngle = 145f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(w * 0.25f, h * 0.1f),
                    size = Size(w * 0.5f, h * 0.55f),
                    style = outline
                )
                line(0.3f, 0.52f, 0.39f, 0.72f)
                line(0.7f, 0.52f, 0.61f, 0.72f)
                line(0.39f, 0.72f, 0.61f, 0.72f)
                line(0.4f, 0.84f, 0.6f, 0.84f)
                line(0.46f, 0.92f, 0.54f, 0.92f)
            }

            HomeIcon.AIR -> {
                rectangle(0.08f, 0.18f, 0.92f, 0.6f)
                line(0.18f, 0.47f, 0.82f, 0.47f)
                line(0.25f, 0.74f, 0.25f, 0.88f)
                line(0.5f, 0.74f, 0.5f, 0.94f)
                line(0.75f, 0.74f, 0.75f, 0.88f)
                drawCircle(
                    color = tint,
                    radius = w * 0.025f,
                    center = Offset(w * 0.78f, h * 0.32f)
                )
            }

            HomeIcon.CURTAIN -> {
                line(0.08f, 0.16f, 0.92f, 0.16f)
                rectangle(0.14f, 0.2f, 0.86f, 0.88f, 0.02f)
                line(0.5f, 0.2f, 0.5f, 0.88f)
                line(0.3f, 0.25f, 0.3f, 0.8f)
                line(0.7f, 0.25f, 0.7f, 0.8f)
            }

            HomeIcon.PURIFIER -> {
                rectangle(0.22f, 0.08f, 0.78f, 0.92f, 0.13f)
                line(0.34f, 0.28f, 0.66f, 0.28f)
                line(0.34f, 0.62f, 0.66f, 0.62f)
                line(0.34f, 0.73f, 0.66f, 0.73f)
                drawCircle(
                    color = tint,
                    radius = w * 0.035f,
                    center = Offset(w * 0.5f, h * 0.44f)
                )
            }

            HomeIcon.POWER -> {
                drawArc(
                    color = tint,
                    startAngle = -45f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(w * 0.15f, h * 0.18f),
                    size = Size(w * 0.7f, h * 0.7f),
                    style = outline
                )
                line(0.5f, 0.08f, 0.5f, 0.5f)
            }

            HomeIcon.CHEVRON -> {
                line(0.22f, 0.38f, 0.5f, 0.66f)
                line(0.5f, 0.66f, 0.78f, 0.38f)
            }
        }
    }
}

@Preview(
    name = "客厅控制中心",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun LivingRoomScreenPreview() {
    SmartHomeTheme {
        LivingRoomScreen()
    }
}
```