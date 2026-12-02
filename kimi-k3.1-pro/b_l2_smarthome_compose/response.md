设计采用深夜蓝底色与低饱和卡片，搭配灯光琥珀、空调冰蓝、窗帘紫、净化器薄荷绿，让设备状态一眼可辨。环境信息以渐变概览卡承载，场景使用紧凑的渐变胶囊选中态，设备卡片统一圆角、高度与电源操作位置，形成稳定的双列节奏。场景切换会真实联动四类设备，手动调节后显示微调提示；灯光滑块、空调温度、窗帘开合进度与净化器档位均保留独立状态。色彩、边框、场景说明和窗帘进度加入过渡动画，底部总控可一键关闭设备，或恢复当前场景的默认配置。

```kotlin
package com.example.livingroom

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val AppBackground = Color(0xFF0A0F1E)
private val CardSurface = Color(0xFF151E34)
private val CardSurfaceOff = Color(0xFF11192B)
private val ControlSurface = Color(0xFF222E49)
private val ControlSurfaceOff = Color(0xFF182137)
private val OutlineColor = Color(0xFF293550)
private val PrimaryText = Color(0xFFF4F7FF)
private val SecondaryText = Color(0xFF9AA8C7)
private val MutedText = Color(0xFF667493)
private val LampAmber = Color(0xFFFFC568)
private val AirIceBlue = Color(0xFF6EC9FF)
private val CurtainViolet = Color(0xFF9A8CFF)
private val PurifierMint = Color(0xFF71E6A4)
private val HealthyGreen = Color(0xFF5CE1B9)
private val ScenePurple = Color(0xFF7C6CFF)
private val SceneBlue = Color(0xFF4B8EFF)

private enum class SceneId {
    HOME,
    MOVIE,
    GUEST,
    SLEEP
}

private enum class CurtainMode {
    OPEN,
    PAUSED,
    CLOSED
}

private data class EnvironmentReading(
    val temperature: Int,
    val humidity: Int,
    val pm25: Int,
    val airQuality: String
)

private data class ScenePreset(
    val id: SceneId,
    val title: String,
    val emoji: String,
    val description: String,
    val lampOn: Boolean,
    val lampBrightness: Int,
    val airConditionerOn: Boolean,
    val airConditionerTemperature: Int,
    val curtainOpen: Boolean,
    val purifierOn: Boolean,
    val purifierLevel: Int
)

private data class LivingRoomState(
    val sceneId: SceneId,
    val customized: Boolean,
    val lampOn: Boolean,
    val lampBrightness: Int,
    val airConditionerOn: Boolean,
    val airConditionerTemperature: Int,
    val curtainMode: CurtainMode,
    val curtainTarget: Float,
    val purifierOn: Boolean,
    val purifierLevel: Int
)

private val mockEnvironment = EnvironmentReading(
    temperature = 24,
    humidity = 52,
    pm25 = 12,
    airQuality = "优"
)

private val purifierLevels = listOf("睡眠", "自动", "强劲")

private val mockScenes = listOf(
    ScenePreset(
        id = SceneId.HOME,
        title = "回家",
        emoji = "🏠",
        description = "灯光与空气已就位，欢迎回到舒适客厅",
        lampOn = true,
        lampBrightness = 80,
        airConditionerOn = true,
        airConditionerTemperature = 24,
        curtainOpen = true,
        purifierOn = true,
        purifierLevel = 1
    ),
    ScenePreset(
        id = SceneId.MOVIE,
        title = "观影",
        emoji = "🎬",
        description = "保留微光并闭合窗帘，进入沉浸观影时刻",
        lampOn = true,
        lampBrightness = 12,
        airConditionerOn = true,
        airConditionerTemperature = 25,
        curtainOpen = false,
        purifierOn = true,
        purifierLevel = 0
    ),
    ScenePreset(
        id = SceneId.GUEST,
        title = "会客",
        emoji = "👥",
        description = "全屋明亮通风，为相聚准备清爽环境",
        lampOn = true,
        lampBrightness = 100,
        airConditionerOn = true,
        airConditionerTemperature = 23,
        curtainOpen = true,
        purifierOn = true,
        purifierLevel = 2
    ),
    ScenePreset(
        id = SceneId.SLEEP,
        title = "睡眠",
        emoji = "🌙",
        description = "关闭主灯，仅保留必要设备安静运行",
        lampOn = false,
        lampBrightness = 35,
        airConditionerOn = true,
        airConditionerTemperature = 26,
        curtainOpen = false,
        purifierOn = true,
        purifierLevel = 0
    )
)

private fun ScenePreset.toLivingRoomState(): LivingRoomState {
    return LivingRoomState(
        sceneId = id,
        customized = false,
        lampOn = lampOn,
        lampBrightness = lampBrightness,
        airConditionerOn = airConditionerOn,
        airConditionerTemperature = airConditionerTemperature,
        curtainMode = if (curtainOpen) CurtainMode.OPEN else CurtainMode.CLOSED,
        curtainTarget = if (curtainOpen) 100f else 0f,
        purifierOn = purifierOn,
        purifierLevel = purifierLevel
    )
}

@Composable
fun LivingRoomControlScreen() {
    var state by remember {
        mutableStateOf(mockScenes.first().toLivingRoomState())
    }

    val currentScene = mockScenes.first { it.id == state.sceneId }
    val curtainPosition by animateFloatAsState(
        targetValue = state.curtainTarget,
        animationSpec = tween(
            durationMillis = 1100,
            easing = FastOutSlowInEasing
        )
    )

    val onlineCount = 1 +
        (if (state.lampOn) 1 else 0) +
        (if (state.airConditionerOn) 1 else 0) +
        (if (state.purifierOn) 1 else 0)

    val hasActiveDevices = state.lampOn ||
        state.airConditionerOn ||
        state.purifierOn ||
        state.curtainMode != CurtainMode.CLOSED

    val sceneMessage = if (state.customized) {
        "已按你的偏好手动微调，点击场景可恢复默认状态"
    } else {
        currentScene.description
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 30.dp)
    ) {
        HeaderSection()

        Spacer(modifier = Modifier.height(20.dp))

        EnvironmentOverviewCard(
            reading = mockEnvironment,
            onlineCount = onlineCount
        )

        Spacer(modifier = Modifier.height(26.dp))

        SectionHeader(
            title = "快捷场景",
            trailing = "一键联动"
        )

        Spacer(modifier = Modifier.height(12.dp))

        SceneSelector(
            selectedScene = state.sceneId,
            onSceneSelected = { preset ->
                state = preset.toLivingRoomState()
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Crossfade(targetState = sceneMessage) { message ->
            Text(
                text = message,
                color = SecondaryText,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(
            title = "核心设备",
            trailing = "$onlineCount/4 在线"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MainLightCard(
                    modifier = Modifier.weight(1f),
                    lampOn = state.lampOn,
                    brightness = state.lampBrightness,
                    onPowerClick = {
                        state = state.copy(
                            lampOn = !state.lampOn,
                            customized = true
                        )
                    },
                    onBrightnessChange = { value ->
                        state = state.copy(
                            lampBrightness = value.roundToInt().coerceIn(1, 100),
                            customized = true
                        )
                    }
                )

                AirConditionerCard(
                    modifier = Modifier.weight(1f),
                    isOn = state.airConditionerOn,
                    targetTemperature = state.airConditionerTemperature,
                    onPowerClick = {
                        state = state.copy(
                            airConditionerOn = !state.airConditionerOn,
                            customized = true
                        )
                    },
                    onTemperatureChange = { temperature ->
                        state = state.copy(
                            airConditionerTemperature = temperature.coerceIn(16, 30),
                            customized = true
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
                    mode = state.curtainMode,
                    position = curtainPosition,
                    onModeChange = { mode ->
                        state = when (mode) {
                            CurtainMode.OPEN -> state.copy(
                                curtainMode = CurtainMode.OPEN,
                                curtainTarget = 100f,
                                customized = true
                            )
                            CurtainMode.PAUSED -> state.copy(
                                curtainMode = CurtainMode.PAUSED,
                                curtainTarget = curtainPosition,
                                customized = true
                            )
                            CurtainMode.CLOSED -> state.copy(
                                curtainMode = CurtainMode.CLOSED,
                                curtainTarget = 0f,
                                customized = true
                            )
                        }
                    }
                )

                AirPurifierCard(
                    modifier = Modifier.weight(1f),
                    isOn = state.purifierOn,
                    level = state.purifierLevel,
                    onPowerClick = {
                        state = state.copy(
                            purifierOn = !state.purifierOn,
                            customized = true
                        )
                    },
                    onLevelChange = { level ->
                        state = state.copy(
                            purifierLevel = level,
                            customized = true
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        MasterControlCard(
            hasActiveDevices = hasActiveDevices,
            sceneTitle = currentScene.title,
            onToggle = {
                state = if (hasActiveDevices) {
                    state.copy(
                        lampOn = false,
                        airConditionerOn = false,
                        purifierOn = false,
                        curtainMode = CurtainMode.CLOSED,
                        curtainTarget = 0f,
                        customized = true
                    )
                } else {
                    currentScene.toLivingRoomState()
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "客厅网关在线 · 本地控制已加密 · 数据刚刚更新",
            modifier = Modifier.fillMaxWidth(),
            color = MutedText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HeaderSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "晚上好，欢迎回家",
                color = SecondaryText,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "客厅控制中心",
                color = PrimaryText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(CardSurface)
                .border(1.dp, OutlineColor, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(HealthyGreen)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "网关在线",
                color = SecondaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun EnvironmentOverviewCard(
    reading: EnvironmentReading,
    onlineCount: Int
) {
    val shape = RoundedCornerShape(28.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF29366B),
                        Color(0xFF1B2A52),
                        Color(0xFF14203B)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.07f), shape)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "客厅环境",
                    color = Color(0xFFB9C7EC),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${reading.temperature}",
                        color = PrimaryText,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 54.sp
                    )
                    Text(
                        text = "°C",
                        modifier = Modifier.padding(start = 3.dp, bottom = 6.dp),
                        color = Color(0xFFD8E2FF),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(HealthyGreen.copy(alpha = 0.13f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(HealthyGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "体感舒适",
                        color = HealthyGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "温度适宜",
                    color = Color(0xFF91A2CD),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.14f))
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EnvironmentMetric(
                modifier = Modifier.weight(1f),
                label = "相对湿度",
                value = "${reading.humidity}%",
                valueColor = PrimaryText
            )
            MetricDivider()
            EnvironmentMetric(
                modifier = Modifier.weight(1f),
                label = "PM2.5",
                value = "${reading.airQuality} · ${reading.pm25}",
                valueColor = HealthyGreen
            )
            MetricDivider()
            EnvironmentMetric(
                modifier = Modifier.weight(1f),
                label = "在线设备",
                value = "$onlineCount/4",
                valueColor = PrimaryText
            )
        }
    }
}

@Composable
private fun EnvironmentMetric(
    modifier: Modifier,
    label: String,
    value: String,
    valueColor: Color
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = Color(0xFF91A2CD),
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(Color.White.copy(alpha = 0.09f))
    )
}

@Composable
private fun SectionHeader(
    title: String,
    trailing: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = PrimaryText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = trailing,
            color = MutedText,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun SceneSelector(
    selectedScene: SceneId,
    onSceneSelected: (ScenePreset) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        mockScenes.forEach { preset ->
            SceneChip(
                modifier = Modifier.weight(1f),
                preset = preset,
                selected = preset.id == selectedScene,
                onClick = { onSceneSelected(preset) }
            )
        }
    }
}

@Composable
private fun SceneChip(
    modifier: Modifier,
    preset: ScenePreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.97f,
        animationSpec = tween(220)
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else SecondaryText
    )
    val backgroundModifier = if (selected) {
        Modifier.background(
            Brush.linearGradient(listOf(ScenePurple, SceneBlue))
        )
    } else {
        Modifier.background(CardSurface)
    }

    Column(
        modifier = modifier
            .scale(scale)
            .height(64.dp)
            .clip(shape)
            .then(backgroundModifier)
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else OutlineColor,
                shape = shape
            )
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = preset.emoji,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = preset.title,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun MainLightCard(
    modifier: Modifier,
    lampOn: Boolean,
    brightness: Int,
    onPowerClick: () -> Unit,
    onBrightnessChange: (Float) -> Unit
) {
    DeviceCardFrame(
        modifier = modifier,
        emoji = "💡",
        accent = LampAmber,
        active = lampOn,
        name = "主灯",
        status = if (lampOn) "柔和照明 · 实时调光" else "已关闭 · 点击电源开灯",
        powerOn = lampOn,
        onPowerClick = onPowerClick
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "亮度",
                    color = MutedText,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "$brightness%",
                    color = if (lampOn) LampAmber else SecondaryText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Slider(
                value = brightness.toFloat(),
                onValueChange = onBrightnessChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                enabled = lampOn,
                valueRange = 1f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = LampAmber,
                    inactiveTrackColor = OutlineColor
                )
            )
        }
    }
}

@Composable
private fun AirConditionerCard(
    modifier: Modifier,
    isOn: Boolean,
    targetTemperature: Int,
    onPowerClick: () -> Unit,
    onTemperatureChange: (Int) -> Unit
) {
    DeviceCardFrame(
        modifier = modifier,
        emoji = "❄",
        accent = AirIceBlue,
        active = isOn,
        name = "空调",
        status = if (isOn) "制冷运行 · 室温 24°C" else "待机 · 点击电源启动",
        powerOn = isOn,
        onPowerClick = onPowerClick
    ) {
        Column {
            Text(
                text = "目标温度",
                modifier = Modifier.fillMaxWidth(),
                color = MutedText,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TemperatureButton(
                    symbol = "−",
                    enabled = isOn && targetTemperature > 16,
                    onClick = { onTemperatureChange(targetTemperature - 1) }
                )
                Text(
                    text = "$targetTemperature°",
                    modifier = Modifier.weight(1f),
                    color = if (isOn) PrimaryText else SecondaryText,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                TemperatureButton(
                    symbol = "+",
                    enabled = isOn && targetTemperature < 30,
                    onClick = { onTemperatureChange(targetTemperature + 1) }
                )
            }
        }
    }
}

@Composable
private fun CurtainCard(
    modifier: Modifier,
    mode: CurtainMode,
    position: Float,
    onModeChange: (CurtainMode) -> Unit
) {
    val roundedPosition = position.roundToInt().coerceIn(0, 100)
    val status = when {
        mode == CurtainMode.PAUSED -> "已暂停 · 停在 $roundedPosition%"
        mode == CurtainMode.OPEN && roundedPosition >= 99 -> "已全开 · 自然采光"
        mode == CurtainMode.OPEN -> "正在开启 · $roundedPosition%"
        roundedPosition <= 1 -> "已闭合 · 隐私保护"
        else -> "正在闭合 · $roundedPosition%"
    }

    DeviceCardFrame(
        modifier = modifier,
        emoji = "▤",
        accent = CurtainViolet,
        active = position > 0.5f || mode != CurtainMode.CLOSED,
        name = "电动窗帘",
        status = status,
        powerOn = null,
        onPowerClick = null,
        statusDotColor = when (mode) {
            CurtainMode.OPEN -> CurtainViolet
            CurtainMode.PAUSED -> LampAmber
            CurtainMode.CLOSED -> MutedText
        }
    ) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CurtainModeButton(
                    modifier = Modifier.weight(1f),
                    text = "开",
                    selected = mode == CurtainMode.OPEN,
                    onClick = { onModeChange(CurtainMode.OPEN) }
                )
                CurtainModeButton(
                    modifier = Modifier.weight(1.25f),
                    text = "暂停",
                    selected = mode == CurtainMode.PAUSED,
                    onClick = { onModeChange(CurtainMode.PAUSED) }
                )
                CurtainModeButton(
                    modifier = Modifier.weight(1f),
                    text = "合",
                    selected = mode == CurtainMode.CLOSED,
                    onClick = { onModeChange(CurtainMode.CLOSED) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(OutlineColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((position / 100f).coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(CurtainViolet)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "开合度 $roundedPosition%",
                color = SecondaryText,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun AirPurifierCard(
    modifier: Modifier,
    isOn: Boolean,
    level: Int,
    onPowerClick: () -> Unit,
    onLevelChange: (Int) -> Unit
) {
    DeviceCardFrame(
        modifier = modifier,
        emoji = "🍃",
        accent = PurifierMint,
        active = isOn,
        name = "空气净化器",
        status = if (isOn) {
            "${purifierLevels[level]}档运行 · PM2.5 优"
        } else {
            "设备待机 · 空气质量优"
        },
        powerOn = isOn,
        onPowerClick = onPowerClick
    ) {
        Column(
            modifier = Modifier.alpha(if (isOn) 1f else 0.42f)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                purifierLevels.forEachIndexed { index, title ->
                    PurifierLevelChip(
                        modifier = Modifier.weight(1f),
                        title = title,
                        selected = level == index,
                        enabled = isOn,
                        onClick = { onLevelChange(index) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(9.dp))
            Text(
                text = if (isOn) "滤芯剩余 86%" else "档位调节已锁定",
                color = SecondaryText,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun DeviceCardFrame(
    modifier: Modifier,
    emoji: String,
    accent: Color,
    active: Boolean,
    name: String,
    status: String,
    powerOn: Boolean?,
    onPowerClick: (() -> Unit)?,
    statusDotColor: Color = MutedText,
    controls: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    val backgroundColor by animateColorAsState(
        targetValue = if (active) CardSurface else CardSurfaceOff
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) {
            accent.copy(alpha = 0.30f)
        } else {
            OutlineColor.copy(alpha = 0.75f)
        }
    )
    val iconBackground by animateColorAsState(
        targetValue = if (active) {
            accent.copy(alpha = 0.17f)
        } else {
            accent.copy(alpha = 0.07f)
        }
    )

    Column(
        modifier = modifier
            .height(224.dp)
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emoji,
                    color = if (emoji == "▤") accent else Color.Unspecified,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (powerOn != null && onPowerClick != null) {
                PowerButton(
                    isOn = powerOn,
                    accent = accent,
                    onClick = onPowerClick
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ControlSurfaceOff),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusDotColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = name,
            color = PrimaryText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = status,
            color = if (active) SecondaryText else MutedText,
            fontSize = 10.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.weight(1f))

        controls()
    }
}

@Composable
private fun PowerButton(
    isOn: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isOn) accent else ControlSurfaceOff
    )
    val iconColor by animateColorAsState(
        targetValue = if (isOn) AppBackground else SecondaryText
    )

    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        PowerIcon(
            modifier = Modifier.size(17.dp),
            color = iconColor
        )
    }
}

@Composable
private fun PowerIcon(
    modifier: Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.11f
        val inset = strokeWidth / 2f

        drawArc(
            color = color,
            startAngle = -45f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = androidx.compose.ui.geometry.Size(
                width = size.width - strokeWidth,
                height = size.height - strokeWidth
            ),
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round
            )
        )

        drawLine(
            color = color,
            start = Offset(size.width / 2f, size.height * 0.06f),
            end = Offset(size.width / 2f, size.height * 0.50f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun TemperatureButton(
    symbol: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) ControlSurface else ControlSurfaceOff)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = if (enabled) AirIceBlue else MutedText,
            fontSize = 21.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CurtainModeButton(
    modifier: Modifier,
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) {
            CurtainViolet.copy(alpha = 0.22f)
        } else {
            ControlSurfaceOff
        }
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) CurtainViolet else SecondaryText
    )

    Box(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun PurifierLevelChip(
    modifier: Modifier,
    title: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) {
            PurifierMint.copy(alpha = 0.20f)
        } else {
            ControlSurfaceOff
        }
    )

    Box(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (selected) PurifierMint else SecondaryText,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
private fun MasterControlCard(
    hasActiveDevices: Boolean,
    sceneTitle: String,
    onToggle: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    val borderColor by animateColorAsState(
        targetValue = if (hasActiveDevices) {
            ScenePurple.copy(alpha = 0.42f)
        } else {
            HealthyGreen.copy(alpha = 0.34f)
        }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardSurface)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onToggle)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "客厅一键总控",
                color = PrimaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = if (hasActiveDevices) {
                    "关闭灯光、空调与净化器，并合上窗帘"
                } else {
                    "设备已关闭，轻点恢复${sceneTitle}场景"
                },
                color = SecondaryText,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (hasActiveDevices) {
                        Brush.linearGradient(listOf(ScenePurple, SceneBlue))
                    } else {
                        Brush.linearGradient(
                            listOf(HealthyGreen, PurifierMint)
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            PowerIcon(
                modifier = Modifier.size(23.dp),
                color = AppBackground
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LivingRoomControlPreview() {
    LivingRoomControlScreen()
}
```