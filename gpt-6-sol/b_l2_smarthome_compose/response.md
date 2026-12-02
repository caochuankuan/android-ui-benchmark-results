页面采用深绿色环境概览区与浅色设备区，突出当前状态，同时让常用控制保持清晰易扫读。四个场景会应用各自的设备预设；手动调整设备后，场景高亮会取消，避免误以为预设仍完整生效。设备控制和底部总开关均使用 Compose 状态驱动，并为开关、选中态和数值变化加入过渡动画。

```kotlin
package com.example.livingroom

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val Background = Color(0xFFF4F6F4)
private val CardWhite = Color(0xFFFFFFFF)
private val Ink = Color(0xFF20332F)
private val Muted = Color(0xFF72817B)
private val Forest = Color(0xFF203C35)
private val Teal = Color(0xFF287B68)
private val PaleTeal = Color(0xFFE7F2ED)
private val Border = Color(0xFFE3E9E5)
private val Warm = Color(0xFFF2BE72)
private val OffTrack = Color(0xFFDCE4DF)

private enum class CurtainMode(val label: String) {
    OPEN("打开"), PAUSE("暂停"), CLOSED("关闭")
}

private enum class PurifierMode(val label: String) {
    QUIET("静音"), AUTO("自动"), STRONG("强劲")
}

private data class ScenePreset(
    val name: String,
    val caption: String,
    val lightOn: Boolean,
    val brightness: Float,
    val acOn: Boolean,
    val temperature: Int,
    val curtain: CurtainMode,
    val purifierOn: Boolean,
    val purifierMode: PurifierMode
)

private val scenes = listOf(
    ScenePreset("回家", "舒适明亮", true, 72f, true, 25, CurtainMode.OPEN, true, PurifierMode.AUTO),
    ScenePreset("观影", "柔和沉浸", true, 18f, true, 24, CurtainMode.CLOSED, true, PurifierMode.QUIET),
    ScenePreset("会客", "明亮清新", true, 85f, true, 24, CurtainMode.OPEN, true, PurifierMode.STRONG),
    ScenePreset("睡眠", "安静休息", false, 10f, true, 26, CurtainMode.CLOSED, true, PurifierMode.QUIET)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LivingRoomApp() }
    }
}

@Composable
private fun LivingRoomApp() {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Teal,
            onPrimary = Color.White,
            background = Background,
            surface = CardWhite,
            onSurface = Ink
        )
    ) {
        LivingRoomScreen()
    }
}

@Composable
private fun LivingRoomScreen() {
    var selectedScene by remember { mutableStateOf<ScenePreset?>(scenes.first()) }
    var lightOn by remember { mutableStateOf(true) }
    var brightness by remember { mutableFloatStateOf(72f) }
    var acOn by remember { mutableStateOf(true) }
    var temperature by remember { mutableIntStateOf(25) }
    var curtain by remember { mutableStateOf(CurtainMode.OPEN) }
    var purifierOn by remember { mutableStateOf(true) }
    var purifierMode by remember { mutableStateOf(PurifierMode.AUTO) }

    fun applyScene(scene: ScenePreset) {
        selectedScene = scene
        lightOn = scene.lightOn
        brightness = scene.brightness
        acOn = scene.acOn
        temperature = scene.temperature
        curtain = scene.curtain
        purifierOn = scene.purifierOn
        purifierMode = scene.purifierMode
    }

    val allOff = !lightOn && !acOn && !purifierOn && curtain == CurtainMode.CLOSED

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 22.dp, bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("我的家", color = Muted, fontSize = 13.sp)
                    Text(
                        "客厅控制中心",
                        color = Ink,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PaleTeal
                ) {
                    Text(
                        "●  4 台在线",
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                        color = Teal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            EnvironmentOverview()
            Spacer(Modifier.height(27.dp))

            SectionHeading("快捷场景", "选择一种生活状态")
            Spacer(Modifier.height(13.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(scenes) { scene ->
                    SceneItem(
                        scene = scene,
                        selected = selectedScene == scene,
                        onClick = { applyScene(scene) }
                    )
                }
            }

            Spacer(Modifier.height(29.dp))
            SectionHeading("设备控制", "4 台设备")
            Spacer(Modifier.height(13.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DeviceCard(
                    modifier = Modifier.weight(1f),
                    symbol = "灯",
                    name = "主灯",
                    status = if (lightOn) "已开启" else "已关闭",
                    active = lightOn,
                    onToggle = {
                        lightOn = !lightOn
                        selectedScene = null
                    }
                ) {
                    val animatedBrightness by animateIntAsState(
                        targetValue = brightness.roundToInt(),
                        label = "亮度"
                    )
                    Text(
                        "$animatedBrightness%",
                        color = if (lightOn) Teal else Muted,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("亮度", color = Muted, fontSize = 11.sp)
                    Slider(
                        value = brightness,
                        onValueChange = {
                            brightness = it
                            lightOn = true
                            selectedScene = null
                        },
                        valueRange = 1f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = Teal,
                            activeTrackColor = Teal,
                            inactiveTrackColor = OffTrack
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                DeviceCard(
                    modifier = Modifier.weight(1f),
                    symbol = "温",
                    name = "空调",
                    status = if (acOn) "制冷中" else "已关闭",
                    active = acOn,
                    onToggle = {
                        acOn = !acOn
                        selectedScene = null
                    }
                ) {
                    val animatedTemperature by animateIntAsState(
                        targetValue = temperature,
                        label = "目标温度"
                    )
                    Text(
                        "$animatedTemperature°C",
                        color = if (acOn) Teal else Muted,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("目标温度", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepButton(
                            label = "−",
                            enabled = temperature > 16,
                            modifier = Modifier.weight(1f)
                        ) {
                            temperature--
                            acOn = true
                            selectedScene = null
                        }
                        StepButton(
                            label = "+",
                            enabled = temperature < 30,
                            modifier = Modifier.weight(1f)
                        ) {
                            temperature++
                            acOn = true
                            selectedScene = null
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DeviceCard(
                    modifier = Modifier.weight(1f),
                    symbol = "帘",
                    name = "电动窗帘",
                    status = curtain.label + "中",
                    active = curtain != CurtainMode.CLOSED,
                    onToggle = {
                        curtain = if (curtain == CurtainMode.CLOSED) {
                            CurtainMode.OPEN
                        } else {
                            CurtainMode.CLOSED
                        }
                        selectedScene = null
                    }
                ) {
                    Text(
                        curtain.label,
                        color = Teal,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("运行状态", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(9.dp))
                    ChoiceRow(
                        labels = CurtainMode.entries.map { it.label },
                        selectedIndex = CurtainMode.entries.indexOf(curtain),
                        onSelect = {
                            curtain = CurtainMode.entries[it]
                            selectedScene = null
                        }
                    )
                }

                DeviceCard(
                    modifier = Modifier.weight(1f),
                    symbol = "净",
                    name = "空气净化器",
                    status = if (purifierOn) "运行中" else "已关闭",
                    active = purifierOn,
                    onToggle = {
                        purifierOn = !purifierOn
                        selectedScene = null
                    }
                ) {
                    Text(
                        if (purifierOn) purifierMode.label else "待机",
                        color = if (purifierOn) Teal else Muted,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("运行档位", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(9.dp))
                    ChoiceRow(
                        labels = PurifierMode.entries.map { it.label },
                        selectedIndex = if (purifierOn) {
                            PurifierMode.entries.indexOf(purifierMode)
                        } else {
                            -1
                        },
                        onSelect = {
                            purifierMode = PurifierMode.entries[it]
                            purifierOn = true
                            selectedScene = null
                        }
                    )
                }
            }
        }

        Surface(
            color = CardWhite,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("全屋快捷操作", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (allOff) "设备已关闭" else "客厅设备运行中",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
                Button(
                    onClick = {
                        if (allOff) {
                            applyScene(selectedScene ?: scenes.first())
                        } else {
                            lightOn = false
                            acOn = false
                            purifierOn = false
                            curtain = CurtainMode.CLOSED
                            selectedScene = null
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest)
                ) {
                    Text(if (allOff) "恢复设备" else "一键关闭")
                }
            }
        }
    }
}

@Composable
private fun EnvironmentOverview() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = Forest
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("当前环境  ·  实时同步", color = Color(0xFFB7CCC2), fontSize = 12.sp)
            Spacer(Modifier.height(17.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "24°C",
                        color = Color.White,
                        fontSize = 49.sp,
                        lineHeight = 53.sp,
                        fontWeight = FontWeight.Light
                    )
                    Text("室内温度", color = Color(0xFFB7CCC2), fontSize = 12.sp)
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    EnvironmentMetric("相对湿度", "52%")
                    EnvironmentMetric("PM2.5", "优")
                }
            }
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF49645A))
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(7.dp)
                        .background(Warm, CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "空气清新，适合放松",
                    color = Color(0xFFE4ECE7),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun EnvironmentMetric(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color(0xFFB7CCC2), fontSize = 12.sp)
        Spacer(Modifier.width(12.dp))
        Text(
            value,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SectionHeading(title: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(detail, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SceneItem(scene: ScenePreset, selected: Boolean, onClick: () -> Unit) {
    val background by animateColorAsState(
        if (selected) Teal else CardWhite,
        label = "场景背景"
    )
    val foreground by animateColorAsState(
        if (selected) Color.White else Ink,
        label = "场景文字"
    )
    Surface(
        modifier = Modifier
            .width(112.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = background
    ) {
        Column(
            modifier = Modifier
                .height(77.dp)
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(scene.name, color = foreground, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                scene.caption,
                color = if (selected) Color(0xFFD7EEE4) else Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun DeviceCard(
    modifier: Modifier,
    symbol: String,
    name: String,
    status: String,
    active: Boolean,
    onToggle: () -> Unit,
    controls: @Composable Column.() -> Unit
) {
    val badgeColor by animateColorAsState(
        if (active) PaleTeal else Background,
        label = "设备标记"
    )
    Surface(
        modifier = modifier.height(224.dp),
        shape = RoundedCornerShape(8.dp),
        color = CardWhite,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .animateContentSize()
                .padding(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(badgeColor, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        symbol,
                        color = if (active) Teal else Muted,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                MiniSwitch(checked = active, onClick = onToggle)
            }
            Spacer(Modifier.height(11.dp))
            Text(
                name,
                color = Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(status, color = Muted, fontSize = 11.sp)
            Spacer(Modifier.weight(1f))
            controls()
        }
    }
}

@Composable
private fun MiniSwitch(checked: Boolean, onClick: () -> Unit) {
    val trackColor by animateColorAsState(
        if (checked) Teal else OffTrack,
        label = "开关颜色"
    )
    Box(
        modifier = Modifier
            .width(42.dp)
            .height(25.dp)
            .background(trackColor, CircleShape)
            .clickable(onClick = onClick)
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            Modifier
                .size(19.dp)
                .background(Color.White, CircleShape)
        )
    }
}

@Composable
private fun StepButton(
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(33.dp)
            .background(Background, RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (enabled) Ink else Muted,
            fontSize = 19.sp,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun ChoiceRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(33.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val color by animateColorAsState(
                if (selected) PaleTeal else Background,
                label = "选项颜色"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(33.dp)
                    .background(color, RoundedCornerShape(5.dp))
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (selected) Teal else Muted,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LivingRoomPreview() {
    LivingRoomApp()
}
```