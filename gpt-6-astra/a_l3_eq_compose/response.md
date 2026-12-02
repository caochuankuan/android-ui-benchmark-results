```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private object EqualizerColors {
    val Background = Color(0xFFFCF8FC)
    val Header = Color(0xFFEDE4EE)
    val Card = Color(0xFFF6EFF8)
    val Purple = Color(0xFF794382)
    val SelectedLabel = Color(0xFFE8DAED)
    val Track = Color(0xFFE7DEE9)
    val ValueBubble = Color(0xFFF6D6FB)
    val GaugeTrack = Color(0xFFE9E1EC)
    val Text = Color(0xFF211B23)
    val SecondaryText = Color(0xFF49414B)
    val SwitchOff = Color(0xFFE6DFE8)
    val SwitchBorder = Color(0xFF8A828D)
    val White = Color(0xFFFFFBFF)
}

private data class EqualizerBand(
    val frequency: String,
    val displayedGain: Int,
    val initialPosition: Float
)

private data class EffectMock(
    val title: String,
    val percentage: Int,
    val enabled: Boolean,
    val decorativeWave: Boolean = false
)

private val mockBands = listOf(
    EqualizerBand("31Hz", -1, 0.57f),
    EqualizerBand("62Hz", 2, 0.66f),
    EqualizerBand("125Hz", 4, 0.72f),
    EqualizerBand("250Hz", 5, 0.75f),
    EqualizerBand("500Hz", 5, 0.75f)
)

private val mockEffects = listOf(
    EffectMock("Bass Boost", 29, true, decorativeWave = true),
    EffectMock("Virtualizer", 0, false),
    EffectMock("Loudness", 0, false)
)

@Composable
fun EqualizerScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    var selectedPreset by remember { mutableStateOf("POP") }
    var powerEnabled by remember { mutableStateOf(true) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = EqualizerColors.Purple,
            background = EqualizerColors.Background,
            surface = EqualizerColors.Card,
            onBackground = EqualizerColors.Text,
            onSurface = EqualizerColors.Text
        ),
        typography = Typography()
    ) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = EqualizerColors.Background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
            ) {
                EqualizerToolbar(
                    enabled = powerEnabled,
                    onPowerChange = { powerEnabled = it },
                    onBack = onBack
                )

                PresetTabs(
                    selected = selectedPreset,
                    onSelected = { selectedPreset = it }
                )

                EqualizerPanel(
                    preset = selectedPreset,
                    enabled = powerEnabled,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    mockEffects.forEach { effect ->
                        EffectCard(effect)
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun EqualizerToolbar(
    enabled: Boolean,
    onPowerChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(EqualizerColors.Header)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(EqualizerColors.Background, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = EqualizerColors.Text,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = "Equalizer",
            color = EqualizerColors.Text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .size(32.dp)
                .background(EqualizerColors.Background, CircleShape)
                .semantics { contentDescription = "均衡器波形" },
            contentAlignment = Alignment.Center
        ) {
            WaveformIcon(Modifier.size(18.dp))
        }

        Spacer(Modifier.width(16.dp))

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (enabled) EqualizerColors.Purple
                    else EqualizerColors.SwitchBorder
                )
                .toggleable(
                    value = enabled,
                    role = Role.Switch,
                    onValueChange = onPowerChange
                )
                .semantics { contentDescription = "均衡器电源" },
            contentAlignment = Alignment.Center
        ) {
            PowerIcon(Modifier.size(19.dp))
        }
    }
}

@Composable
private fun WaveformIcon(modifier: Modifier) {
    Canvas(modifier) {
        val heights = listOf(0.20f, 0.52f, 0.88f, 0.66f, 0.25f)
        heights.forEachIndexed { index, fraction ->
            val x = size.width * (0.12f + index * 0.19f)
            drawLine(
                color = EqualizerColors.SecondaryText,
                start = Offset(x, size.height * (1f - fraction) / 2f),
                end = Offset(x, size.height * (1f + fraction) / 2f),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PowerIcon(modifier: Modifier) {
    Canvas(modifier) {
        drawArc(
            color = EqualizerColors.White,
            startAngle = -48f,
            sweepAngle = 276f,
            useCenter = false,
            topLeft = Offset(size.width * 0.18f, size.height * 0.18f),
            size = Size(size.width * 0.64f, size.height * 0.64f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )
        drawLine(
            color = EqualizerColors.White,
            start = Offset(size.width * 0.5f, size.height * 0.10f),
            end = Offset(size.width * 0.5f, size.height * 0.48f),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PresetTabs(
    selected: String,
    onSelected: (String) -> Unit
) {
    val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        presets.forEach { preset ->
            val active = preset == selected
            Box(
                modifier = Modifier
                    .height(37.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        if (active) EqualizerColors.Purple
                        else EqualizerColors.White
                    )
                    .selectable(
                        selected = active,
                        role = Role.Tab,
                        onClick = { onSelected(preset) }
                    )
                    .padding(horizontal = if (preset == "HIP HOP") 14.dp else 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset,
                    color = if (active) EqualizerColors.White else EqualizerColors.Text,
                    fontSize = 14.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EqualizerPanel(
    preset: String,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(304.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(EqualizerColors.Card)
            .padding(top = 16.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(31.dp)
                .background(
                    EqualizerColors.SelectedLabel,
                    RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = preset,
                color = EqualizerColors.Text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(11.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            mockBands.forEach { band ->
                FrequencyBand(
                    band = band,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(EqualizerColors.Purple, CircleShape)
            )
            Box(
                Modifier
                    .size(6.dp)
                    .background(EqualizerColors.Track, CircleShape)
            )
        }
    }
}

@Composable
private fun FrequencyBand(
    band: EqualizerBand,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    var position by remember { mutableFloatStateOf(band.initialPosition) }
    var changed by remember { mutableStateOf(false) }

    val gain = if (changed) {
        ((position - 0.5f) * 20f).roundToInt()
    } else {
        band.displayedGain
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(EqualizerColors.ValueBubble, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (gain > 0) "+$gain" else gain.toString(),
                color = EqualizerColors.Text,
                fontSize = 10.sp
            )
        }

        Spacer(Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .width(31.dp)
                .height(154.dp)
                .semantics {
                    contentDescription = "${band.frequency}，增益 $gain"
                }
                .pointerInput(enabled) {
                    if (enabled) {
                        detectVerticalDragGestures { change, dragAmount ->
                            change.consume()
                            position = (position - dragAmount / size.height)
                                .coerceIn(0.20f, 1f)
                            changed = true
                        }
                    }
                }
        ) {
            val radius = size.width / 2f
            val fillHeight = size.height * position
            val fillTop = size.height - fillHeight

            drawRoundRect(
                color = EqualizerColors.Track,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
            )
            drawRoundRect(
                color = if (enabled) EqualizerColors.Purple
                else EqualizerColors.SwitchBorder,
                topLeft = Offset(0f, fillTop),
                size = Size(size.width, fillHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
            )

            val center = Offset(size.width / 2f, fillTop + radius)
            val flowerRadius = 7.5.dp.toPx()
            val flower = Path()

            repeat(80) { index ->
                val angle = index * 2.0 * PI / 80.0
                val radiusAtAngle = flowerRadius *
                    (0.86f + 0.14f * cos(angle * 10.0).toFloat())
                val x = center.x + cos(angle).toFloat() * radiusAtAngle
                val y = center.y + sin(angle).toFloat() * radiusAtAngle
                if (index == 0) flower.moveTo(x, y) else flower.lineTo(x, y)
            }
            flower.close()
            drawPath(flower, EqualizerColors.White)
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = band.frequency,
            color = EqualizerColors.SecondaryText,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun EffectCard(effect: EffectMock) {
    var enabled by remember { mutableStateOf(effect.enabled) }

    Column(
        modifier = Modifier
            .width(115.dp)
            .height(164.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(EqualizerColors.Card),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(103.dp)
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val diameter = 88.dp.toPx()
                val left = (size.width - diameter) / 2f
                val top = 12.dp.toPx()
                val radius = diameter / 2f

                drawArc(
                    color = EqualizerColors.GaugeTrack,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = Offset(left, top),
                    size = Size(diameter, diameter),
                    style = Stroke(2.7.dp.toPx(), cap = StrokeCap.Round)
                )

                if (effect.decorativeWave) {
                    val wave = Path()
                    val points = 90
                    repeat(points + 1) { index ->
                        val fraction = index.toFloat() / points
                        val y = 31.dp.toPx() + fraction * 55.dp.toPx()
                        val x = 17.dp.toPx() +
                            sin(fraction * PI * 6.0).toFloat() * 3.dp.toPx() +
                            fraction * fraction * 7.dp.toPx()
                        if (index == 0) wave.moveTo(x, y) else wave.lineTo(x, y)
                    }
                    drawPath(
                        path = wave,
                        color = EqualizerColors.Purple,
                        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = EqualizerColors.Purple,
                        radius = 6.dp.toPx(),
                        center = Offset(21.dp.toPx(), 31.dp.toPx())
                    )
                } else {
                    val angle = 135.0 * PI / 180.0
                    drawCircle(
                        color = EqualizerColors.SecondaryText,
                        radius = 6.3.dp.toPx(),
                        center = Offset(
                            left + radius + cos(angle).toFloat() * radius,
                            top + radius + sin(angle).toFloat() * radius
                        )
                    )
                }
            }

            Text(
                text = "${effect.percentage}%",
                color = EqualizerColors.Text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 44.dp)
            )
        }

        CompactSwitch(
            checked = enabled,
            label = effect.title,
            onCheckedChange = { enabled = it }
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = effect.title,
            color = EqualizerColors.Text,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun CompactSwitch(
    checked: Boolean,
    label: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .width(34.dp)
            .height(24.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(32.dp)
                .height(19.dp)
                .clip(CircleShape)
                .background(
                    if (checked) EqualizerColors.Purple
                    else EqualizerColors.SwitchOff
                )
                .border(
                    width = 1.dp,
                    color = if (checked) EqualizerColors.Purple
                    else EqualizerColors.SwitchBorder,
                    shape = CircleShape
                )
                .padding(horizontal = 3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(if (checked) 13.dp else 10.dp)
                    .background(
                        color = if (checked) EqualizerColors.White
                        else EqualizerColors.SwitchBorder,
                        shape = CircleShape
                    )
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 341,
    heightDp = 640
)
@Composable
fun EqualizerScreenPreview() {
    EqualizerScreen()
}
```

1. **布局与安全区**：以原图约 341 的宽度为参考，采用 48dp 顶栏、304dp 均衡器面板和 115 × 164dp 效果卡片；页面纵向滚动，分类与底部卡片横向滚动，通过 `safeDrawing` 避让系统栏。截图外侧设备黑边不作为页面内容绘制。
2. **颜色与形状**：按截图视觉采样近似采用主紫色 `#794382`、卡片色 `#F6EFF8`、轨道色 `#E7DEE9`，配合 21dp 面板圆角及 31dp 宽的胶囊轨道。截图存在压缩和抗锯齿，无法仅凭展示图保证原始设计色值完全一致。
3. **自定义图形**：花瓣滑块、顶部波形、电源符号、270° 仪表弧线及低音波浪均由 Canvas 绘制；滑杆支持拖动，电源与效果开关支持本地状态切换，预设标签仅切换选中显示，未接入音频处理。