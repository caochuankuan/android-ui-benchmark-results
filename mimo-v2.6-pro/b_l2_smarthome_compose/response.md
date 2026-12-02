**设计思路**

1. 视觉基调采用暖白（#F5F2EC）作底、深青（#1F6C5E）作主色、琥珀作点缀，靠大圆角（24–28dp）、极细描边与柔和阴影营造质感。
2. 层级自上而下为：标题栏 → 深青渐变环境英雄卡（温度 + 湿度 / PM2.5 / 在线设备）→ 四场景横向卡 → 双列设备卡 → 悬浮全屋总控条，留白节奏统一为 8/12/16/24。
3. 全部交互状态由 `remember { mutableStateOf }` 驱动，场景选择写入灯光亮度、空调、窗帘、净化器预设；颜色、滑块、温度数字、开合比例分别用 `animateColorAsState` / `animateIntAsState` / `animateFloatAsState` 过渡。
4. 图标全部用 Canvas 自绘（灯泡、气流、窗帘、风机、月亮等），窗帘卡内含可动画的窗户开合预览，净化器卡带滤芯寿命条，避开了对扩展图标库的依赖。

```kotlin
package com.mimo.smartliving

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// ---------------------------------------------------------------- palette

object LivingColors {
    val Background = Color(0xFFF5F2EC)
    val BackgroundDeep = Color(0xFFECE6DC)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceTint = Color(0xFFF6FBF8)
    val SurfaceMuted = Color(0xFFF1EDE6)
    val Ink = Color(0xFF1B1F1C)
    val InkSoft = Color(0xFF6C7169)
    val InkFaint = Color(0xFF9BA196)
    val Accent = Color(0xFF1F6C5E)
    val AccentSoft = Color(0xFFE1EFEA)
    val Line = Color(0xFFE5DFD4)
    val Warm = Color(0xFFD9822B)
}

// ---------------------------------------------------------------- models

enum class SceneMode(val label: String, val hint: String) {
    HOME("回家", "全屋明亮，暖光迎接你"),
    MOVIE("观影", "低照度，空调 24°C 制冷"),
    GUEST("会客", "高亮模式，净化器强劲"),
    SLEEP("睡眠", "零打扰，窗帘已闭合")
}

enum class CurtainMode(val label: String) {
    OPEN("开启"),
    PAUSED("暂停"),
    CLOSED("关闭")
}

enum class DeviceKind {
    LIGHT,
    AC,
    CURTAIN,
    PURIFIER
}

data class ScenePreset(
    val lightOn: Boolean,
    val brightness: Float,
    val acOn: Boolean,
    val acTemp: Int,
    val curtain: CurtainMode,
    val purifierOn: Boolean,
    val purifierLevel: Int
)

private val PurifierLevels = listOf("静音", "标准", "强劲")
private val TotalDevices = 6

private fun presetOf(scene: SceneMode): ScenePreset = when (scene) {
    SceneMode.HOME -> ScenePreset(true, 0.8f, false, 26, CurtainMode.OPEN, true, 1)
    SceneMode.MOVIE -> ScenePreset(true, 0.22f, true, 24, CurtainMode.CLOSED, true, 0)
    SceneMode.GUEST -> ScenePreset(true, 1f, true, 23, CurtainMode.OPEN, true, 2)
    SceneMode.SLEEP -> ScenePreset(false, 0.1f, true, 26, CurtainMode.CLOSED, true, 0)
}

// ---------------------------------------------------------------- theme

private val LivingColorScheme = lightColorScheme(
    primary = LivingColors.Accent,
    onPrimary = Color.White,
    secondary = LivingColors.Warm,
    background = LivingColors.Background,
    onBackground = LivingColors.Ink,
    surface = LivingColors.Surface,
    onSurface = LivingColors.Ink,
    surfaceVariant = LivingColors.SurfaceMuted,
    onSurfaceVariant = LivingColors.InkSoft,
    outline = LivingColors.Line
)

@Composable
fun SmartLivingTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LivingColorScheme, content = content)
}

// ---------------------------------------------------------------- screen

@Composable
fun LivingRoomScreen() {
    var scene by remember { mutableStateOf(SceneMode.HOME) }
    var lightOn by remember { mutableStateOf(true) }
    var brightness by remember { mutableStateOf(0.8f) }
    var acOn by remember { mutableStateOf(false) }
    var acTemp by remember { mutableStateOf(26) }
    var curtainMode by remember { mutableStateOf(CurtainMode.OPEN) }
    var curtainTarget by remember { mutableStateOf(1f) }
    var purifierOn by remember { mutableStateOf(true) }
    var purifierLevel by remember { mutableStateOf(1) }

    val runningCount = listOf(
        lightOn,
        acOn,
        purifierOn,
        curtainMode == CurtainMode.OPEN
    ).count { it }

    val anyActive = lightOn || acOn || purifierOn || curtainMode != CurtainMode.CLOSED

    val applyScene: (SceneMode) -> Unit = { target ->
        val preset = presetOf(target)
        scene = target
        lightOn = preset.lightOn
        brightness = preset.brightness
        acOn = preset.acOn
        acTemp = preset.acTemp
        curtainMode = preset.curtain
        curtainTarget = when (preset.curtain) {
            CurtainMode.OPEN -> 1f
            CurtainMode.CLOSED -> 0f
            CurtainMode.PAUSED -> curtainTarget
        }
        purifierOn = preset.purifierOn
        purifierLevel = preset.purifierLevel
    }

    val changeCurtain: (CurtainMode) -> Unit = { mode ->
        curtainMode = mode
        when (mode) {
            CurtainMode.OPEN -> curtainTarget = 1f
            CurtainMode.CLOSED -> curtainTarget = 0f
            CurtainMode.PAUSED -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(LivingColors.Background, LivingColors.BackgroundDeep)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            HeaderBar()
            Spacer(Modifier.height(18.dp))
            EnvironmentHero()
            Spacer(Modifier.height(26.dp))

            SectionHeader(title = "场景模式", trailing = scene.label + "模式")
            Spacer(Modifier.height(12.dp))
            SceneSelector(selected = scene, onSelect = applyScene)
            Spacer(Modifier.height(10.dp))
            SceneHint(scene = scene)
            Spacer(Modifier.height(24.dp))

            SectionHeader(title = "设备控制", trailing = "$runningCount 台运行中")
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LightCard(
                    on = lightOn,
                    brightness = brightness,
                    onToggle = { value -> lightOn = value },
                    onBrightnessChange = { value -> brightness = value },
                    modifier = Modifier.weight(1f).height(196.dp)
                )
                AirConditionerCard(
                    on = acOn,
                    targetTemp = acTemp,
                    onToggle = { value -> acOn = value },
                    onTempChange = { value -> acTemp = value },
                    modifier = Modifier.weight(1f).height(196.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CurtainCard(
                    mode = curtainMode,
                    targetFraction = curtainTarget,
                    onModeChange = changeCurtain,
                    modifier = Modifier.weight(1f).height(196.dp)
                )
                PurifierCard(
                    on = purifierOn,
                    level = purifierLevel,
                    onToggle = { value -> purifierOn = value },
                    onLevelChange = { value -> purifierLevel = value },
                    modifier = Modifier.weight(1f).height(196.dp)
                )
            }
            Spacer(Modifier.height(124.dp))
        }

        MasterBar(
            runningCount = runningCount,
            total = TotalDevices,
            active = anyActive,
            onToggleAll = {
                if (anyActive) {
                    lightOn = false
                    acOn = false
                    purifierOn = false
                    curtainMode = CurtainMode.CLOSED
                    curtainTarget = 0f
                } else {
                    lightOn = true
                    brightness = 0.8f
                    acOn = true
                    acTemp = 24
                    purifierOn = true
                    purifierLevel = 1
                    curtainMode = CurtainMode.OPEN
                    curtainTarget = 1f
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        )
    }
}

// ---------------------------------------------------------------- header

@Composable
private fun HeaderBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "客厅",
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                color = LivingColors.Ink,
                letterSpacing = (-0.6).sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "周三 20:42 · 环境舒适",
                fontSize = 12.sp,
                color = LivingColors.InkSoft
            )
        }
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(LivingColors.Surface)
                .border(1.dp, LivingColors.Line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = "通知",
                tint = LivingColors.InkSoft,
                modifier = Modifier.size(20.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-7).dp, y = 7.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(LivingColors.Warm)
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

// ---------------------------------------------------------------- hero

@Composable
private fun EnvironmentHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF123B34), Color(0xFF1F6C5E), Color(0xFF3B927D))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 56.dp, y = (-64).dp)
                .size(200.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
        Column(modifier = Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF93E3C9))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "客厅环境",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.72f),
                    letterSpacing = 1.4.sp
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "实时",
                        fontSize = 10.sp,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "室内温度",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "24",
                            fontSize = 54.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.White,
                            letterSpacing = (-2).sp
                        )
                        Text(
                            text = "°C",
                            fontSize = 18.sp,
                            color = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier.padding(start = 2.dp, bottom = 12.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "体感",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.55f)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "舒适",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.14f))
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeroStat(label = "相对湿度", value = "52%", modifier = Modifier.weight(1f))
                HeroDivider()
                HeroStat(
                    label = "PM2.5",
                    value = "优",
                    modifier = Modifier.weight(1f).padding(start = 14.dp)
                )
                HeroDivider()
                HeroStat(
                    label = "在线设备",
                    value = "6 台",
                    modifier = Modifier.weight(1f).padding(start = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.55f),
            letterSpacing = 0.4.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun HeroDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(26.dp)
            .background(Color.White.copy(alpha = 0.14f))
    )
}

// ---------------------------------------------------------------- section title

@Composable
private fun SectionHeader(title: String, trailing: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = LivingColors.Ink
        )
        Spacer(Modifier.weight(1f))
        Text(text = trailing, fontSize = 11.sp, color = LivingColors.InkFaint)
    }
}

// ---------------------------------------------------------------- scenes

@Composable
private fun SceneSelector(selected: SceneMode, onSelect: (SceneMode) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SceneMode.values().forEach { mode ->
            SceneChip(
                scene = mode,
                selected = mode == selected,
                onClick = { onSelect(mode) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SceneChip(
    scene: SceneMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val background by animateColorAsState(
        targetValue = if (selected) LivingColors.Accent else LivingColors.Surface,
        animationSpec = tween(240),
        label = "sceneBackground"
    )
    val content by animateColorAsState(
        targetValue = if (selected) Color.White else LivingColors.InkSoft,
        animationSpec = tween(240),
        label = "sceneContent"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) LivingColors.Accent else LivingColors.Line,
        animationSpec = tween(240),
        label = "sceneBorder"
    )
    Column(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(Modifier.size(22.dp)) {
            drawSceneGlyph(scene, content, background)
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = scene.label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = content
        )
    }
}

@Composable
private fun SceneHint(scene: SceneMode) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(LivingColors.Accent)
        )
        Spacer(Modifier.width(8.dp))
        Crossfade(
            targetState = scene,
            animationSpec = tween(220),
            label = "sceneHint"
        ) { current ->
            Text(text = current.hint, fontSize = 11.sp, color = LivingColors.InkSoft)
        }
    }
}

// ---------------------------------------------------------------- device cards

@Composable
private fun DeviceCardShell(
    active: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val background by animateColorAsState(
        targetValue = if (active) LivingColors.SurfaceTint else LivingColors.Surface,
        animationSpec = tween(260),
        label = "cardBackground"
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) LivingColors.AccentSoft else LivingColors.Line,
        animationSpec = tween(260),
        label = "cardBorder"
    )
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun DeviceBadge(kind: DeviceKind, active: Boolean) {
    val background by animateColorAsState(
        targetValue = if (active) LivingColors.AccentSoft else LivingColors.SurfaceMuted,
        animationSpec = tween(260),
        label = "badgeBackground"
    )
    val tint by animateColorAsState(
        targetValue = if (active) LivingColors.Accent else LivingColors.InkFaint,
        animationSpec = tween(260),
        label = "badgeTint"
    )
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(20.dp)) {
            drawDeviceGlyph(kind, tint)
        }
    }
}

@Composable
private fun PowerToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackWidth = 46.dp
    val trackHeight = 27.dp
    val thumbSize = 21.dp
    val padding = 3.dp
    val offsetX by animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - padding else padding,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "toggleOffset"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) LivingColors.Accent else LivingColors.SurfaceMuted,
        animationSpec = tween(220),
        label = "toggleTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color.White else Color(0xFFC6CAC0),
        animationSpec = tween(220),
        label = "toggleThumb"
    )
    Box(
        modifier = modifier
            .size(trackWidth, trackHeight)
            .clip(CircleShape)
            .background(trackColor)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = offsetX)
                .size(thumbSize)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Composable
private fun StepButton(symbol: String, enabled: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(
        targetValue = if (enabled) LivingColors.SurfaceMuted else Color(0xFFF7F5F1),
        animationSpec = tween(200),
        label = "stepBackground"
    )
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) LivingColors.Ink else LivingColors.InkFaint
        )
    }
}

@Composable
private fun LightCard(
    on: Boolean,
    brightness: Float,
    onToggle: (Boolean) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val percent = (brightness * 100).roundToInt()
    DeviceCardShell(active = on, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DeviceBadge(kind = DeviceKind.LIGHT, active = on)
            Spacer(Modifier.weight(1f))
            PowerToggle(checked = on, onCheckedChange = onToggle)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "主灯",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = LivingColors.Ink
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = if (on) "吊灯 · 客厅" else "已关闭",
            fontSize = 11.sp,
            color = LivingColors.InkFaint
        )
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "亮度", fontSize = 11.sp, color = LivingColors.InkSoft)
            Spacer(Modifier.weight(1f))
            Text(
                text = "$percent%",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (on) LivingColors.Accent else LivingColors.InkFaint
            )
        }
        Slider(
            value = brightness,
            onValueChange = onBrightnessChange,
            enabled = on,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = LivingColors.Accent,
                activeTrackColor = LivingColors.Accent,
                inactiveTrackColor = LivingColors.Line,
                disabledThumbColor = LivingColors.InkFaint,
                disabledActiveTrackColor = LivingColors.Line,
                disabledInactiveTrackColor = LivingColors.Line
            )
        )
    }
}

@Composable
private fun AirConditionerCard(
    on: Boolean,
    targetTemp: Int,
    onToggle: (Boolean) -> Unit,
    onTempChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shownTemp by animateIntAsState(
        targetValue = targetTemp,
        animationSpec = tween(220),
        label = "targetTemp"
    )
    DeviceCardShell(active = on, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DeviceBadge(kind = DeviceKind.AC, active = on)
            Spacer(Modifier.weight(1f))
            PowerToggle(checked = on, onCheckedChange = onToggle)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "空调",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = LivingColors.Ink
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = if (on) "制冷 · 自动风量" else "已关闭",
            fontSize = 11.sp,
            color = LivingColors.InkFaint
        )
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepButton(
                symbol = "-",
                enabled = on && targetTemp > 16,
                onClick = { onTempChange(targetTemp - 1) }
            )
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "目标温度",
                        fontSize = 9.sp,
                        color = LivingColors.InkFaint,
                        letterSpacing = 0.5.sp
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$shownTemp",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (on) LivingColors.Ink else LivingColors.InkSoft
                        )
                        Text(
                            text = "°C",
                            fontSize = 11.sp,
                            color = LivingColors.InkFaint,
                            modifier = Modifier.padding(start = 1.dp, bottom = 4.dp)
                        )
                    }
                }
            }
            StepButton(
                symbol = "+",
                enabled = on && targetTemp < 30,
                onClick = { onTempChange(targetTemp + 1) }
            )
        }
    }
}

@Composable
private fun CurtainCard(
    mode: CurtainMode,
    targetFraction: Float,
    onModeChange: (CurtainMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = mode != CurtainMode.CLOSED
    val statusText = when (mode) {
        CurtainMode.OPEN -> "已开启"
        CurtainMode.PAUSED -> "暂停中"
        CurtainMode.CLOSED -> "已关闭"
    }
    DeviceCardShell(active = active, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DeviceBadge(kind = DeviceKind.CURTAIN, active = active)
            Spacer(Modifier.weight(1f))
            Text(
                text = statusText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = if (active) LivingColors.Accent else LivingColors.InkFaint
            )
        }
        Spacer(Modifier.height(10.dp))
        CurtainPreview(targetFraction = targetFraction)
        Spacer(Modifier.weight(1f))
        SegmentedRow(
            options = CurtainMode.values().map { it.label },
            selectedIndex = mode.ordinal,
            onSelect = { index -> onModeChange(CurtainMode.values()[index]) }
        )
    }
}

@Composable
private fun PurifierCard(
    on: Boolean,
    level: Int,
    onToggle: (Boolean) -> Unit,
    onLevelChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val levelLabel = PurifierLevels[level.coerceIn(0, PurifierLevels.lastIndex)]
    DeviceCardShell(active = on, modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DeviceBadge(kind = DeviceKind.PURIFIER, active = on)
            Spacer(Modifier.weight(1f))
            PowerToggle(checked = on, onCheckedChange = onToggle)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "空气净化器",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = LivingColors.Ink
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = if (on) "档位 $levelLabel · PM2.5 优" else "已关闭",
            fontSize = 11.sp,
            color = LivingColors.InkFaint
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "滤芯寿命", fontSize = 10.sp, color = LivingColors.InkFaint)
            Spacer(Modifier.weight(1f))
            Text(text = "86%", fontSize = 10.sp, color = LivingColors.InkSoft)
        }
        Spacer(Modifier.height(5.dp))
        FilterLifeBar(fraction = 0.86f)
        Spacer(Modifier.weight(1f))
        SegmentedRow(
            options = PurifierLevels,
            selectedIndex = level.coerceIn(0, PurifierLevels.lastIndex),
            onSelect = { index -> onLevelChange(index) },
            enabled = on
        )
    }
}

@Composable
private fun FilterLifeBar(fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(LivingColors.Line)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(LivingColors.Accent)
        )
    }
}

@Composable
private fun CurtainPreview(targetFraction: Float) {
    val fraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "curtainFraction"
    )
    val panelWidth = ((1f - fraction) * 0.5f).coerceIn(0.02f, 0.5f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFCFE3EE), Color(0xFFEAF2F4))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-10).dp, y = 8.dp)
                .size(13.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFE9B0))
        )
        CurtainPanel(
            widthFraction = panelWidth,
            alignment = Alignment.CenterStart,
            shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp)
        )
        CurtainPanel(
            widthFraction = panelWidth,
            alignment = Alignment.CenterEnd,
            shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
        )
    }
}

@Composable
private fun BoxScope.CurtainPanel(
    widthFraction: Float,
    alignment: Alignment,
    shape: RoundedCornerShape
) {
    Box(
        modifier = Modifier
            .align(alignment)
            .fillMaxHeight()
            .fillMaxWidth(widthFraction)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFFCEC2AE), Color(0xFFE6DCCB))
                )
            )
    )
}

@Composable
private fun SegmentedRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LivingColors.SurfaceMuted)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val background by animateColorAsState(
                targetValue = if (selected) Color.White else Color.Transparent,
                animationSpec = tween(200),
                label = "segmentBackground"
            )
            val foreground = when {
                !enabled -> LivingColors.InkFaint
                selected -> LivingColors.Ink
                else -> LivingColors.InkSoft
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(background)
                    .clickable(enabled = enabled) { onSelect(index) }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = foreground
                )
            }
        }
    }
}

// ---------------------------------------------------------------- master bar

@Composable
private fun MasterBar(
    runningCount: Int,
    total: Int,
    active: Boolean,
    onToggleAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val circleBackground by animateColorAsState(
        targetValue = if (active) LivingColors.Accent else LivingColors.SurfaceMuted,
        animationSpec = tween(260),
        label = "masterCircle"
    )
    val glyphColor by animateColorAsState(
        targetValue = if (active) Color.White else LivingColors.InkSoft,
        animationSpec = tween(260),
        label = "masterGlyph"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 22.dp,
                shape = RoundedCornerShape(26.dp),
                clip = false,
                ambientColor = Color(0x14000000),
                spotColor = Color(0x1F000000)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(LivingColors.Surface)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(circleBackground)
                .clickable { onToggleAll() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(22.dp)) {
                drawPowerGlyph(glyphColor, 2.2.dp.toPx())
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "全屋总控",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = LivingColors.Ink
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (active) "$runningCount / $total 台设备运行中" else "全部设备已关闭",
                fontSize = 11.sp,
                color = LivingColors.InkSoft
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (active) LivingColors.SurfaceMuted else LivingColors.AccentSoft)
                .clickable { onToggleAll() }
                .padding(horizontal = 14.dp, vertical = 9.dp)
        ) {
            Text(
                text = if (active) "一键全关" else "一键全开",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (active) LivingColors.InkSoft else LivingColors.Accent
            )
        }
    }
}

// ---------------------------------------------------------------- glyphs

private fun DrawScope.drawPowerGlyph(color: Color, strokeWidth: Float) {
    val centerX = size.width / 2f
    val centerY = size.height / 2f
    val radius = minOf(size.width, size.height) * 0.34f
    drawArc(
        color = color,
        startAngle = 300f,
        sweepAngle = 300f,
        useCenter = false,
        topLeft = Offset(centerX - radius, centerY - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
    drawLine(
        color = color,
        start = Offset(centerX, centerY - radius * 1.2f),
        end = Offset(centerX, centerY - radius * 0.15f),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSceneGlyph(scene: SceneMode, color: Color, container: Color) {
    val w = size.width
    val h = size.height
    val strokeWidth = 1.7.dp.toPx()
    when (scene) {
        SceneMode.HOME -> {
            val path = Path().apply {
                moveTo(w * 0.12f, h * 0.48f)
                lineTo(w * 0.5f, h * 0.14f)
                lineTo(w * 0.88f, h * 0.48f)
                lineTo(w * 0.88f, h * 0.88f)
                lineTo(w * 0.12f, h * 0.88f)
                close()
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
        SceneMode.MOVIE -> {
            val path = Path().apply {
                moveTo(w * 0.28f, h * 0.2f)
                lineTo(w * 0.84f, h * 0.5f)
                lineTo(w * 0.28f, h * 0.8f)
                close()
            }
            drawPath(path = path, color = color)
        }
        SceneMode.GUEST -> {
            drawCircle(color, radius = h * 0.15f, center = Offset(w * 0.36f, h * 0.32f))
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.12f, h * 0.46f),
                size = Size(w * 0.48f, h * 0.42f),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawCircle(
                color.copy(alpha = 0.6f),
                radius = h * 0.12f,
                center = Offset(w * 0.7f, h * 0.38f)
            )
            drawArc(
                color = color.copy(alpha = 0.6f),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.52f, h * 0.56f),
                size = Size(w * 0.36f, h * 0.32f),
                style = Stroke(width = strokeWidth * 0.9f, cap = StrokeCap.Round)
            )
        }
        SceneMode.SLEEP -> {
            drawCircle(color, radius = w * 0.34f, center = Offset(w * 0.46f, h * 0.5f))
            drawCircle(container, radius = w * 0.3f, center = Offset(w * 0.62f, h * 0.36f))
        }
    }
}

private fun DrawScope.drawDeviceGlyph(kind: DeviceKind, color: Color) {
    val w = size.width
    val h = size.height
    val strokeWidth = 1.7.dp.toPx()
    when (kind) {
        DeviceKind.LIGHT -> {
            drawCircle(
                color = color,
                radius = w * 0.24f,
                center = Offset(w * 0.5f, h * 0.4f),
                style = Stroke(strokeWidth)
            )
            drawLine(
                color = color,
                start = Offset(w * 0.38f, h * 0.72f),
                end = Offset(w * 0.62f, h * 0.72f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(w * 0.42f, h * 0.86f),
                end = Offset(w * 0.58f, h * 0.86f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
        DeviceKind.AC -> {
            drawLine(
                color = color,
                start = Offset(w * 0.14f, h * 0.32f),
                end = Offset(w * 0.86f, h * 0.32f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(w * 0.14f, h * 0.5f),
                end = Offset(w * 0.68f, h * 0.5f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(w * 0.14f, h * 0.68f),
                end = Offset(w * 0.82f, h * 0.68f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
        DeviceKind.CURTAIN -> {
            drawLine(
                color = color,
                start = Offset(w * 0.08f, h * 0.16f),
                end = Offset(w * 0.92f, h * 0.16f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.16f, h * 0.26f),
                size = Size(w * 0.68f, h * 0.62f),
                cornerRadius = CornerRadius(w * 0.08f, h * 0.08f),
                style = Stroke(strokeWidth)
            )
            drawLine(
                color = color,
                start = Offset(w * 0.36f, h * 0.28f),
                end = Offset(w * 0.36f, h * 0.86f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(w * 0.64f, h * 0.28f),
                end = Offset(w * 0.64f, h * 0.86f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
        DeviceKind.PURIFIER -> {
            drawCircle(
                color = color,
                radius = w * 0.32f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(strokeWidth)
            )
            for (index in 0..2) {
                val angle = Math.toRadians((30 + index * 120).toDouble())
                val dx = cos(angle).toFloat() * w * 0.22f
                val dy = sin(angle).toFloat() * w * 0.22f
                drawLine(
                    color = color,
                    start = Offset(w * 0.5f, h * 0.5f),
                    end = Offset(w * 0.5f + dx, h * 0.5f + dy),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(color, radius = w * 0.05f, center = Offset(w * 0.5f, h * 0.5f))
        }
    }
}

// ---------------------------------------------------------------- preview

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LivingRoomPreview() {
    SmartLivingTheme {
        LivingRoomScreen()
    }
}
```