```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private object EqualizerColors {
    val Background = Color(0xFFFCF8FC)
    val Header = Color(0xFFEDE3ED)
    val Panel = Color(0xFFF5EEF7)
    val Purple = Color(0xFF7D4385)
    val Text = Color(0xFF201B21)
    val Track = Color(0xFFE7DEE8)
    val GainBubble = Color(0xFFF5D5FA)
    val PresetBadge = Color(0xFFE7D9EB)
    val DialTrack = Color(0xFFE9E1EB)
    val Disabled = Color(0xFF89838C)
    val DialDot = Color(0xFF4E4851)
    val White = Color(0xFFFFFCFF)
}

private data class EqualizerBand(
    val frequency: String,
    val gain: Int,
    val fillHeight: Dp
)

private data class EqualizerPreset(
    val name: String,
    val bands: List<EqualizerBand>
)

private data class AudioEffect(
    val name: String,
    val percentage: Int,
    val enabled: Boolean
)

private val mockPresets = listOf(
    EqualizerPreset(
        name = "FLAT",
        bands = listOf(
            EqualizerBand("31Hz", 0, 92.dp),
            EqualizerBand("62Hz", 0, 92.dp),
            EqualizerBand("125Hz", 0, 92.dp),
            EqualizerBand("250Hz", 0, 92.dp),
            EqualizerBand("500Hz", 0, 92.dp)
        )
    ),
    EqualizerPreset(
        name = "ROCK",
        bands = listOf(
            EqualizerBand("31Hz", 5, 115.dp),
            EqualizerBand("62Hz", 3, 105.dp),
            EqualizerBand("125Hz", -2, 82.dp),
            EqualizerBand("250Hz", 2, 101.dp),
            EqualizerBand("500Hz", 4, 110.dp)
        )
    ),
    EqualizerPreset(
        name = "POP",
        bands = listOf(
            EqualizerBand("31Hz", -1, 88.dp),
            EqualizerBand("62Hz", 2, 101.dp),
            EqualizerBand("125Hz", 4, 110.dp),
            EqualizerBand("250Hz", 5, 114.dp),
            EqualizerBand("500Hz", 5, 114.dp)
        )
    ),
    EqualizerPreset(
        name = "HIP HOP",
        bands = listOf(
            EqualizerBand("31Hz", 6, 120.dp),
            EqualizerBand("62Hz", 5, 114.dp),
            EqualizerBand("125Hz", 2, 101.dp),
            EqualizerBand("250Hz", 0, 92.dp),
            EqualizerBand("500Hz", 2, 101.dp)
        )
    ),
    EqualizerPreset(
        name = "JAZZ",
        bands = listOf(
            EqualizerBand("31Hz", 2, 101.dp),
            EqualizerBand("62Hz", 1, 97.dp),
            EqualizerBand("125Hz", 3, 105.dp),
            EqualizerBand("250Hz", 4, 110.dp),
            EqualizerBand("500Hz", 3, 105.dp)
        )
    )
)

private val mockEffects = listOf(
    AudioEffect("Bass Boost", 29, true),
    AudioEffect("Virtualizer", 0, false),
    AudioEffect("Loudness", 0, false)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EqualizerTheme {
                EqualizerScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
private fun EqualizerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = EqualizerColors.Purple,
            background = EqualizerColors.Background,
            surface = EqualizerColors.Background,
            onPrimary = EqualizerColors.White,
            onBackground = EqualizerColors.Text,
            onSurface = EqualizerColors.Text
        ),
        content = content
    )
}

@Composable
fun EqualizerScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    var selectedPreset by remember { mutableStateOf("POP") }
    var powerEnabled by remember { mutableStateOf(true) }
    val preset = mockPresets.first { it.name == selectedPreset }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = EqualizerColors.Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            EqualizerHeader(
                enabled = powerEnabled,
                onBack = onBack,
                onPowerClick = { powerEnabled = !powerEnabled }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                PresetSelector(
                    selectedPreset = selectedPreset,
                    onPresetSelected = { selectedPreset = it }
                )

                EqualizerPanel(
                    preset = preset,
                    enabled = powerEnabled,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth()
                )

                Spacer(Modifier.height(11.dp))

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp),
                    contentPadding = PaddingValues(horizontal = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(
                        items = mockEffects,
                        key = { _, effect -> effect.name }
                    ) { index, effect ->
                        AudioEffectCard(
                            effect = effect,
                            showActiveArc = index == 0,
                            masterEnabled = powerEnabled
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun EqualizerHeader(
    enabled: Boolean,
    onBack: () -> Unit,
    onPowerClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(47.dp)
            .background(EqualizerColors.Header)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(34.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFFBFF), Color(0xFFF4EDF4))
                    ),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "返回",
                tint = EqualizerColors.Text,
                modifier = Modifier.size(19.dp)
            )
        }

        Text(
            text = "Equalizer",
            color = EqualizerColors.Text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 12.dp)
        )

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(33.dp)
                .background(Color(0xFFF8F1F8), CircleShape)
                .semantics { contentDescription = "音频均衡器" },
            contentAlignment = Alignment.Center
        ) {
            WaveformIcon(Modifier.size(19.dp))
        }

        Spacer(Modifier.width(14.dp))

        IconButton(
            onClick = onPowerClick,
            modifier = Modifier
                .size(33.dp)
                .background(
                    if (enabled) EqualizerColors.Purple else EqualizerColors.Disabled,
                    CircleShape
                )
        ) {
            PowerIcon(
                modifier = Modifier.size(19.dp),
                enabled = enabled
            )
        }
    }
}

@Composable
private fun WaveformIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val heights = listOf(0.22f, 0.50f, 0.82f, 0.48f, 0.24f)
        heights.forEachIndexed { index, fraction ->
            val x = size.width * (0.14f + index * 0.18f)
            drawLine(
                color = EqualizerColors.Text,
                start = Offset(x, size.height * (1f - fraction) / 2f),
                end = Offset(x, size.height * (1f + fraction) / 2f),
                strokeWidth = 1.3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PowerIcon(
    modifier: Modifier = Modifier,
    enabled: Boolean
) {
    Canvas(
        modifier.semantics {
            contentDescription = if (enabled) "关闭均衡器" else "开启均衡器"
        }
    ) {
        drawArc(
            color = EqualizerColors.White,
            startAngle = -48f,
            sweepAngle = 276f,
            useCenter = false,
            topLeft = Offset(size.width * 0.17f, size.height * 0.17f),
            size = Size(size.width * 0.66f, size.height * 0.66f),
            style = Stroke(1.4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawLine(
            color = EqualizerColors.White,
            start = Offset(size.width / 2f, size.height * 0.08f),
            end = Offset(size.width / 2f, size.height * 0.48f),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PresetSelector(
    selectedPreset: String,
    onPresetSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(53.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        mockPresets.forEach { preset ->
            val selected = preset.name == selectedPreset

            Box(
                modifier = Modifier
                    .height(37.dp)
                    .widthIn(min = 57.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(
                        if (selected) EqualizerColors.Purple
                        else Color(0xFFFFFDFF)
                    )
                    .clickable(
                        role = Role.Tab,
                        onClick = { onPresetSelected(preset.name) }
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset.name,
                    color = if (selected) EqualizerColors.White
                    else EqualizerColors.Text,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold
                    else FontWeight.Normal,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EqualizerPanel(
    preset: EqualizerPreset,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(305.dp)
            .clip(RoundedCornerShape(21.dp))
            .background(EqualizerColors.Panel),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .height(31.dp)
                .background(
                    EqualizerColors.PresetBadge,
                    RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = preset.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = EqualizerColors.Text
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            preset.bands.forEach { band ->
                EqualizerBandColumn(band = band, enabled = enabled)
            }
        }

        Spacer(Modifier.height(15.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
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
private fun EqualizerBandColumn(
    band: EqualizerBand,
    enabled: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(42.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFF3D5FA),
                            EqualizerColors.GainBubble
                        )
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (band.gain > 0) "+${band.gain}" else band.gain.toString(),
                fontSize = 10.sp,
                color = EqualizerColors.Text
            )
        }

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .width(31.dp)
                .height(155.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(EqualizerColors.Track),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(band.fillHeight)
                    .clip(RoundedCornerShape(17.dp))
                    .background(
                        if (enabled) EqualizerColors.Purple
                        else EqualizerColors.Disabled
                    ),
                contentAlignment = Alignment.TopCenter
            ) {
                FlowerThumb(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = band.frequency,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            color = Color(0xFF403642),
            maxLines = 1
        )
    }
}

@Composable
private fun FlowerThumb(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val radius = size.minDimension * 0.47f
        val path = Path()
        val points = 64

        repeat(points) { index ->
            val angle = index.toDouble() / points * Math.PI * 2.0
            val localRadius =
                radius * (0.86f + 0.14f * cos(angle * 8.0).toFloat())
            val x = center.x + cos(angle).toFloat() * localRadius
            val y = center.y + sin(angle).toFloat() * localRadius

            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        path.close()
        drawPath(path, EqualizerColors.White)
    }
}

@Composable
private fun AudioEffectCard(
    effect: AudioEffect,
    showActiveArc: Boolean,
    masterEnabled: Boolean
) {
    var enabled by remember(effect.name) { mutableStateOf(effect.enabled) }

    Column(
        modifier = Modifier
            .width(115.dp)
            .heightIn(min = 165.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(EqualizerColors.Panel),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(8.dp))

        EffectDial(
            percentage = effect.percentage,
            active = showActiveArc && enabled && masterEnabled,
            modifier = Modifier.size(99.dp)
        )

        Spacer(Modifier.height(0.dp))

        CompactSwitch(
            checked = enabled,
            onCheckedChange = { enabled = it },
            modifier = Modifier.semantics {
                contentDescription = effect.name
            }
        )

        Spacer(Modifier.height(9.dp))

        Text(
            text = effect.name,
            color = EqualizerColors.Text,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun EffectDial(
    percentage: Int,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val diameter = size.minDimension - 12.dp.toPx()
            val origin = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )

            drawArc(
                color = EqualizerColors.DialTrack,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = origin,
                size = Size(diameter, diameter),
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            if (active) {
                val path = Path()
                val start = Offset(18.dp.toPx(), 22.dp.toPx())

                path.moveTo(start.x, start.y)
                path.cubicTo(
                    2.dp.toPx(), 21.dp.toPx(),
                    20.dp.toPx(), 29.dp.toPx(),
                    9.dp.toPx(), 35.dp.toPx()
                )
                path.cubicTo(
                    (-1).dp.toPx(), 40.dp.toPx(),
                    18.dp.toPx(), 44.dp.toPx(),
                    8.dp.toPx(), 50.dp.toPx()
                )
                path.cubicTo(
                    (-1).dp.toPx(), 57.dp.toPx(),
                    16.dp.toPx(), 59.dp.toPx(),
                    9.dp.toPx(), 66.dp.toPx()
                )
                path.cubicTo(
                    3.dp.toPx(), 74.dp.toPx(),
                    20.dp.toPx(), 71.dp.toPx(),
                    15.dp.toPx(), 80.dp.toPx()
                )
                path.cubicTo(
                    12.dp.toPx(), 85.dp.toPx(),
                    16.dp.toPx(), 86.dp.toPx(),
                    20.dp.toPx(), 86.dp.toPx()
                )

                drawPath(
                    path = path,
                    color = EqualizerColors.Purple,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                drawCircle(
                    color = EqualizerColors.Purple,
                    radius = 6.3.dp.toPx(),
                    center = Offset(17.dp.toPx(), 23.dp.toPx())
                )
            } else {
                val angle = Math.toRadians(135.0)
                val radius = diameter / 2f
                drawCircle(
                    color = EqualizerColors.DialDot,
                    radius = 6.3.dp.toPx(),
                    center = Offset(
                        center.x + cos(angle).toFloat() * radius,
                        center.y + sin(angle).toFloat() * radius
                    )
                )
            }
        }

        Text(
            text = "$percentage%",
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = EqualizerColors.Text,
            modifier = Modifier.padding(top = 1.dp)
        )
    }
}

@Composable
private fun CompactSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val switchColor = if (checked) {
        EqualizerColors.Purple
    } else {
        EqualizerColors.Disabled
    }

    Box(
        modifier = modifier
            .size(width = 34.dp, height = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 32.dp, height = 19.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (checked) EqualizerColors.Purple
                    else Color(0xFFECE5EE)
                )
                .border(
                    width = 1.dp,
                    color = switchColor,
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 3.dp),
            contentAlignment = if (checked) {
                Alignment.CenterEnd
            } else {
                Alignment.CenterStart
            }
        ) {
            Box(
                modifier = Modifier
                    .size(if (checked) 13.dp else 10.dp)
                    .background(
                        if (checked) EqualizerColors.White
                        else EqualizerColors.Disabled,
                        CircleShape
                    )
            )
        }
    }
}

@Preview(
    name = "Equalizer",
    showBackground = true,
    showSystemUi = true,
    widthDp = 341,
    heightDp = 581
)
@Composable
private fun EqualizerScreenPreview() {
    EqualizerTheme {
        EqualizerScreen()
    }
}
```

1. **布局与尺寸**：采用 47dp 顶栏、53dp 预设选择区、305dp 均衡器面板；五根轨道均为 31 × 155dp，底部效果卡片宽 115dp，保留原图横向露出下一张卡片的结构。
2. **颜色与图形**：使用接近设计图的主紫色 `#7D4385`、面板色 `#F5EEF7`、轨道色 `#E7DEE8`；花形滑块、波浪旋钮、音频波形和电源图标均通过 Canvas 绘制。
3. **适配与交互**：使用 `safeDrawing` 处理系统安全区，页面支持纵向滚动，预设与效果卡片支持横向滚动；预设切换、电源及效果开关均包含本地状态，可直接在预览或 Activity 中展示。