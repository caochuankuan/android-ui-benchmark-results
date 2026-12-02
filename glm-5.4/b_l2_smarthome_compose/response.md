设计思路：

整体采用**深色科技感配色**——以深蓝黑（#0E131A）为底，卡片用略亮的 #18202B，主强调色选用暖青（#45D6C0）与琥珀（#FFB454）双色系统，既贴合智能家居的"夜间客厅"使用场景，又能让开关态、选中态一眼可辨。排版上建立三级字阶：环境温度用超大数字做视觉锚点，设备卡标题次之，状态文字最小且低透明度；统一 20dp 大圆角 + 12~16dp 网格间距，营造柔和的"瓷砖"质感。所有状态（开关、亮度、温度、窗帘进度、档位、场景选中）全部由 `remember/mutableStateOf` 驱动，配合 `animateColorAsState`、`animateFloatAsState` 实现卡片发光边框、窗帘开合进度动画、滑块与温度的平滑过渡；场景切换会联动下发一整套设备默认状态，底部"一键总开关"可瞬时全开/全关。

```kotlin
package com.example.livingroomcontrol

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

// ==================== 配色规范 ====================
object Palette {
    val BgTop = Color(0xFF0E131A)
    val BgBottom = Color(0xFF131B26)
    val Card = Color(0xFF18202B)
    val CardActive = Color(0xFF1E2C38)
    val Accent = Color(0xFF45D6C0)      // 主强调：暖青
    val AccentWarm = Color(0xFFFFB454)  // 次强调：琥珀
    val TextPrimary = Color(0xFFF2F5F8)
    val TextSecondary = Color(0xFF8A97A6)
    val Outline = Color(0xFF2A3644)
    val Danger = Color(0xFF7A8896)
}

private val AppColorScheme = darkColorScheme(
    primary = Palette.Accent,
    background = Palette.BgTop,
    surface = Palette.Card,
    onSurface = Palette.TextPrimary,
)

// ==================== 数据模型与 Mock ====================

enum class CurtainMode { OPEN, PAUSED, CLOSED }

data class Scene(
    val name: String,
    val emoji: String,
    val lightOn: Boolean,
    val brightness: Float,
    val acOn: Boolean,
    val acTemp: Int,
    val curtain: CurtainMode,
    val purifierOn: Boolean,
    val purifierGear: Int,
)

val mockScenes = listOf(
    Scene("回家", "🏠", true, 0.8f, true, 26, CurtainMode.OPEN, true, 0),
    Scene("观影", "🎬", true, 0.2f, true, 24, CurtainMode.CLOSED, false, 0),
    Scene("会客", "☕", true, 1.0f, true, 25, CurtainMode.OPEN, true, 1),
    Scene("睡眠", "🌙", false, 0.5f, true, 27, CurtainMode.CLOSED, true, 0),
)

val purifierGears = listOf("自动", "低速", "中速", "高速")

// ==================== 主页面 ====================

@Composable
fun LivingRoomControlScreen() {
    // ---- 全局设备状态 ----
    var lightOn by remember { mutableStateOf(true) }
    var brightness by remember { mutableStateOf(0.8f) }
    var acOn by remember { mutableStateOf(true) }
    var acTemp by remember { mutableStateOf(26) }
    var curtainMode by remember { mutableStateOf(CurtainMode.OPEN) }
    var curtainTarget by remember { mutableStateOf(1f) }
    val curtainProgress by animateFloatAsState(
        targetValue = curtainTarget,
        animationSpec = tween(durationMillis = 1400),
        label = "curtainProgress"
    )
    var purifierOn by remember { mutableStateOf(true) }
    var purifierGear by remember { mutableStateOf(0) }
    var selectedScene by remember { mutableStateOf(0) }

    // 场景联动：下发整套默认设备状态
    val applyScene: (Int) -> Unit = { index ->
        val s = mockScenes[index]
        selectedScene = index
        lightOn = s.lightOn
        brightness = s.brightness
        acOn = s.acOn
        acTemp = s.acTemp
        curtainMode = s.curtain
        curtainTarget = when (s.curtain) {
            CurtainMode.OPEN -> 1f
            CurtainMode.CLOSED -> 0f
            CurtainMode.PAUSED -> curtainProgress
        }
        purifierOn = s.purifierOn
        purifierGear = s.purifierGear
    }

    // 窗帘三态切换
    val setCurtain: (CurtainMode) -> Unit = { mode ->
        curtainMode = mode
        curtainTarget = when (mode) {
            CurtainMode.OPEN -> 1f
            CurtainMode.CLOSED -> 0f
            CurtainMode.PAUSED -> curtainProgress
        }
    }

    val onlineCount = listOf(lightOn, acOn, curtainProgress > 0.02f, purifierOn).count { it }
    val allOn = lightOn && acOn && curtainProgress > 0.9f && purifierOn

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Palette.BgTop, Palette.BgBottom))
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            TitleBar()
            Spacer(Modifier.height(16.dp))
            EnvironmentOverview(
                temperature = 24,
                humidity = 52,
                pm25 = 12,
                onlineCount = onlineCount
            )
            Spacer(Modifier.height(20.dp))
            SceneBar(selected = selectedScene, onSelect = applyScene)
            Spacer(Modifier.height(20.dp))

            // ---- 设备双列网格 第 1 行 ----
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MainLightCard(
                    modifier = Modifier.weight(1f),
                    isOn = lightOn,
                    brightness = brightness,
                    onToggle = { lightOn = it },
                    onBrightness = { brightness = it }
                )
                AirConditionerCard(
                    modifier = Modifier.weight(1f),
                    isOn = acOn,
                    temp = acTemp,
                    onToggle = { acOn = it },
                    onTempChange = { delta -> acTemp = (acTemp + delta).coerceIn(16, 30) }
                )
            }
            Spacer(Modifier.height(12.dp))

            // ---- 设备双列网格 第 2 行 ----
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CurtainCard(
                    modifier = Modifier.weight(1f),
                    mode = curtainMode,
                    progress = curtainProgress,
                    onModeChange = setCurtain
                )
                PurifierCard(
                    modifier = Modifier.weight(1f),
                    isOn = purifierOn,
                    gear = purifierGear,
                    onToggle = { purifierOn = it },
                    onGear = { purifierGear = it }
                )
            }
            Spacer(Modifier.height(20.dp))
            MasterSwitchBar(
                allOn = allOn,
                onToggle = { turnOn ->
                    if (turnOn) {
                        lightOn = true; brightness = 0.8f
                        acOn = true; acTemp = 26
                        curtainMode = CurtainMode.OPEN; curtainTarget = 1f
                        purifierOn = true; purifierGear = 0
                    } else {
                        lightOn = false
                        acOn = false
                        curtainMode = CurtainMode.CLOSED; curtainTarget = 0f
                        purifierOn = false
                    }
                }
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

// ==================== 顶部标题栏 ====================

@Composable
private fun TitleBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "客厅",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Palette.TextPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "智能家居控制中心",
                fontSize = 13.sp,
                color = Palette.TextSecondary
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Palette.Card)
                .border(1.dp, Palette.Outline, CircleShape)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Text("⋯", fontSize = 18.sp, color = Palette.TextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

// ==================== 环境概览卡片 ====================

@Composable
private fun EnvironmentOverview(
    temperature: Int,
    humidity: Int,
    pm25: Int,
    onlineCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF1C2A38), Color(0xFF18202B))
                )
            )
            .border(1.dp, Palette.Outline, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧温度锚点
        Column(Modifier.weight(1.1f)) {
            Text("当前温度", fontSize = 12.sp, color = Palette.TextSecondary)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$temperature",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Palette.TextPrimary
                )
                Text(
                    text = "°C",
                    fontSize = 18.sp,
                    color = Palette.Accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
                )
            }
        }
        // 右侧三小项
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EnvItem(label = "湿度", value = "$humidity%", valueColor = Palette.Accent)
            EnvItem(label = "空气质量", value = "优 · PM2.5 $pm25", valueColor = Color(0xFF8FD694))
            EnvItem(label = "在线设备", value = "$onlineCount 台", valueColor = Palette.AccentWarm)
        }
    }
}

@Composable
private fun EnvItem(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = Palette.TextSecondary)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

// ==================== 场景切换栏 ====================

@Composable
private fun SceneBar(selected: Int, onSelect: (Int) -> Unit) {
    Column {
        Text(
            text = "快捷场景",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Palette.TextPrimary
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            mockScenes.forEachIndexed { index, scene ->
                SceneChip(
                    scene = scene,
                    isSelected = selected == index,
                    onClick = { onSelect(index) }
                )
            }
        }
    }
}

@Composable
private fun SceneChip(scene: Scene, isSelected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (isSelected) Palette.Accent else Palette.Card,
        animationSpec = tween(300),
        label = "sceneBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF0B2A26) else Palette.TextPrimary,
        animationSpec = tween(300),
        label = "sceneFg"
    )
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(
                1.dp,
                if (isSelected) Palette.Accent else Palette.Outline,
                RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(scene.emoji, fontSize = 20.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            scene.name,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor
        )
    }
}

// ==================== 设备卡片外壳 ====================

@Composable
private fun DeviceCardShell(
    modifier: Modifier = Modifier,
    title: String,
    emoji: String,
    isActive: Boolean,
    onToggle: (Boolean) -> Unit,
    content: @Composable () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isActive) Palette.Accent.copy(alpha = 0.7f) else Palette.Outline,
        animationSpec = tween(300),
        label = "cardBorder"
    )
    val cardBg by animateColorAsState(
        targetValue = if (isActive) Palette.CardActive else Palette.Card,
        animationSpec = tween(300),
        label = "cardBg"
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(cardBg)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Palette.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = isActive,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Palette.Accent,
                    checkedThumbColor = Color(0xFF0B2A26),
                    uncheckedTrackColor = Palette.Outline,
                    uncheckedThumbColor = Palette.TextSecondary
                )
            )
        }
        Spacer(Modifier.height(12.dp))
        content()
    }
}

// ==================== 主灯卡片 ====================

@Composable
private fun MainLightCard(
    modifier: Modifier = Modifier,
    isOn: Boolean,
    brightness: Float,
    onToggle: (Boolean) -> Unit,
    onBrightness: (Float) -> Unit
) {
    DeviceCardShell(
        modifier = modifier,
        title = "主灯",
        emoji = "💡",
        isActive = isOn,
        onToggle = onToggle
    ) {
        Text(
            text = "亮度 ${(brightness * 100).toInt()}%",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = if (isOn) Palette.AccentWarm else Palette.Danger
        )
        Spacer(Modifier.height(8.dp))
        Slider(
            value = brightness,
            onValueChange = onBrightness,
            valueRange = 0f..1f,
            enabled = isOn,
            colors = SliderDefaults.colors(
                activeTrackColor = Palette.AccentWarm,
                inactiveTrackColor = Palette.Outline,
                thumbColor = Palette.AccentWarm
            )
        )
        Text(
            text = if (isOn) "滑动实时调节亮度" else "已关闭",
            fontSize = 11.sp,
            color = Palette.TextSecondary
        )
    }
}

// ==================== 空调卡片 ====================

@Composable
private fun AirConditionerCard(
    modifier: Modifier = Modifier,
    isOn: Boolean,
    temp: Int,
    onToggle: (Boolean) -> Unit,
    onTempChange: (Int) -> Unit
) {
    DeviceCardShell(
        modifier = modifier,
        title = "空调",
        emoji = "❄️",
        isActive = isOn,
        onToggle = onToggle
    ) {
        Text(
            text = "目标温度",
            fontSize = 11.sp,
            color = Palette.TextSecondary
        )
        Spacer(Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoundStepButton(
                label = "−",
                enabled = isOn && temp > 16,
                onClick = { onTempChange(-1) }
            )
            Text(
                text = "$temp°",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isOn) Palette.Accent else Palette.Danger
            )
            RoundStepButton(
                label = "+",
                enabled = isOn && temp < 30,
                onClick = { onTempChange(1) }
            )
        }
        Text(
            text = if (isOn) "制冷 · 自动风" else "已关闭",
            fontSize = 11.sp,
            color = Palette.TextSecondary
        )
    }
}

@Composable
private fun RoundStepButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (enabled) Palette.Accent.copy(alpha = 0.18f) else Palette.Outline)
            .border(
                1.dp,
                if (enabled) Palette.Accent else Palette.Outline,
                CircleShape
            )
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) Palette.Accent else Palette.Danger
        )
    }
}

// ==================== 电动窗帘卡片 ====================

@Composable
private fun CurtainCard(
    modifier: Modifier = Modifier,
    mode: CurtainMode,
    progress: Float,
    onModeChange: (CurtainMode) -> Unit
) {
    val isActive = progress > 0.02f
    DeviceCardShell(
        modifier = modifier,
        title = "电动窗帘",
        emoji = "🪟",
        isActive = isActive,
        onToggle = { on -> onModeChange(if (on) CurtainMode.OPEN else CurtainMode.CLOSED) }
    ) {
        val statusText = when (mode) {
            CurtainMode.OPEN -> "展开中 ${(progress * 100).toInt()}%"
            CurtainMode.CLOSED -> "闭合中 ${(progress * 100).toInt()}%"
            CurtainMode.PAUSED -> "已暂停 ${(progress * 100).toInt()}%"
        }
        Text(statusText, fontSize = 12.sp, color = Palette.TextSecondary)
        Spacer(Modifier.height(8.dp))
        // 窗帘开合进度条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Palette.Outline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Palette.Accent)
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                "展开" to CurtainMode.OPEN,
                "暂停" to CurtainMode.PAUSED,
                "闭合" to CurtainMode.CLOSED
            ).forEach { (label, m) ->
                val selected = mode == m
                val btnBg by animateColorAsState(
                    targetValue = if (selected) Palette.Accent else Palette.Outline,
                    animationSpec = tween(250),
                    label = "curtainBtn"
                )
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) Color(0xFF0B2A26) else Palette.TextPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(btnBg)
                        .clickable { onModeChange(m) }
                        .padding(vertical = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

// ==================== 空气净化器卡片 ====================

@Composable
private fun PurifierCard(
    modifier: Modifier = Modifier,
    isOn: Boolean,
    gear: Int,
    onToggle: (Boolean) -> Unit,
    onGear: (Int) -> Unit
) {
    DeviceCardShell(
        modifier = modifier,
        title = "空气净化器",
        emoji = "🌀",
        isActive = isOn,
        onToggle = onToggle
    ) {
        Text(
            text = if (isOn) "运行中 · ${purifierGears[gear]}" else "待机中",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isOn) Palette.Accent else Palette.Danger
        )
        Spacer(Modifier.height(10.dp))
        // 2x2 档位选择
        for (row in 0..1) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (col in 0..1) {
                    val index = row * 2 + col
                    val selected = gear == index
                    val bg by animateColorAsState(
                        targetValue = if (selected && isOn) Palette.Accent.copy(alpha = 0.25f)
                        else Palette.Outline.copy(alpha = 0.5f),
                        animationSpec = tween(250),
                        label = "gearBg"
                    )
                    Text(
                        text = purifierGears[index],
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected && isOn) Palette.Accent else Palette.TextSecondary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .border(
                                1.dp,
                                if (selected && isOn) Palette.Accent else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .alpha(if (isOn) 1f else 0.45f)
                            .clickable(enabled = isOn) { onGear(index) }
                            .padding(vertical = 8.dp)
                    )
                }
            }
            if (row == 0) Spacer(Modifier.height(8.dp))
        }
    }
}

// ==================== 底部一键总开关 ====================

@Composable
private fun MasterSwitchBar(allOn: Boolean, onToggle: (Boolean) -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (allOn