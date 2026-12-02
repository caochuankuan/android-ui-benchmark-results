```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// Palette extracted from the design
private val BgScreen = Color(0xFFFAF6FB)
private val CardSurface = Color(0xFFF3EDF5)
private val TopButtonSurface = Color(0xFFEFEAEF)
private val PrimaryPurple = Color(0xFF764389)
private val BadgeLavender = Color(0xFFE6D9EA)
private val ValuePillPink = Color(0xFFF3D5F9)
private val TrackInactive = Color(0xFFE1DCE3)
private val TextPrimary = Color(0xFF1C1B1F)
private val TextSecondary = Color(0xFF3E3A42)
private val KnobDotInactive = Color(0xFF49454F)
private val SwitchBorderInactive = Color(0xFF5A555F)
private val SwitchThumbInactive = Color(0xFF7A757F)

data class EqPreset(
    val name: String,
    val bandsPage1: List<Int>,
    val bandsPage2: List<Int>
)

data class EffectKnobState(
    val id: String,
    val title: String,
    val percent: Int,
    val isEnabled: Boolean
)

private val mockPresets = listOf(
    EqPreset("FLAT", listOf(0, 0, 0, 0, 0), listOf(0, 0, 0, 0, 0)),
    EqPreset("ROCK", listOf(4, 3, -1, 2, 4), listOf(3, 2, 4, 5, 4)),
    EqPreset("POP", listOf(-1, 2, 4, 5, 5), listOf(3, 1, -1, 2, 3)),
    EqPreset("HIP HOP", listOf(5, 4, 1, 3, 2), listOf(1, 2, 3, 4, 3)),
    EqPreset("JAZZ", listOf(3, 2, 1, 2, 4), listOf(3, 2, 2, 3, 4))
)

private val frequenciesPage1 = listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz")
private val frequenciesPage2 = listOf("1kHz", "2kHz", "4kHz", "8kHz", "16kHz")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                EqualizerScreen()
            }
        }
    }
}

@Composable
fun EqualizerScreen() {
    var isPowerOn by remember { mutableStateOf(true) }
    var selectedPresetName by remember { mutableStateOf("POP") }
    var currentBandPage by remember { mutableIntStateOf(0) }

    val page1Values = remember { mutableStateListOf(-1, 2, 4, 5, 5) }
    val page2Values = remember { mutableStateListOf(3, 1, -1, 2, 3) }

    val effects = remember {
        mutableStateListOf(
            EffectKnobState("bass", "Bass Boost", 29, true),
            EffectKnobState("virtualizer", "Virtualizer", 0, false),
            EffectKnobState("loudness", "Loudness", 0, false)
        )
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgScreen)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(scrollState)
            .padding(bottom = 20.dp)
    ) {
        EqualizerTopBar(
            isPowerOn = isPowerOn,
            onBackClick = {},
            onAudioClick = {},
            onPowerToggle = { isPowerOn = !isPowerOn }
        )

        Spacer(modifier = Modifier.height(10.dp))

        PresetChipRow(
            presets = mockPresets,
            selectedPreset = selectedPresetName,
            onSelectPreset = { preset ->
                selectedPresetName = preset.name
                preset.bandsPage1.forEachIndexed { index, v -> page1Values[index] = v }
                preset.bandsPage2.forEachIndexed { index, v -> page2Values[index] = v }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        EqualizerBandsCard(
            presetName = selectedPresetName,
            frequencies = if (currentBandPage == 0) frequenciesPage1 else frequenciesPage2,
            values = if (currentBandPage == 0) page1Values else page2Values,
            currentPage = currentBandPage,
            isEnabled = isPowerOn,
            onValueChange = { index, newVal ->
                if (currentBandPage == 0) {
                    page1Values[index] = newVal
                } else {
                    page2Values[index] = newVal
                }
            },
            onPageSelect = { currentBandPage = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(effects, key = { it.id }) { effect ->
                val index = effects.indexOfFirst { it.id == effect.id }
                EffectKnobCard(
                    state = effect,
                    onToggle = {
                        if (index >= 0) {
                            val newEnabled = !effect.isEnabled
                            val newPercent = if (newEnabled && effect.percent == 0) 25 else effect.percent
                            effects[index] = effect.copy(isEnabled = newEnabled, percent = newPercent)
                        }
                    },
                    onPercentChange = { newPercent ->
                        if (index >= 0) {
                            effects[index] = effect.copy(
                                percent = newPercent,
                                isEnabled = newPercent > 0
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun EqualizerTopBar(
    isPowerOn: Boolean,
    onBackClick: () -> Unit,
    onAudioClick: () -> Unit,
    onPowerToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(TopButtonSurface)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = "Equalizer",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(TopButtonSurface)
                .clickable(onClick = onAudioClick),
            contentAlignment = Alignment.Center
        ) {
            WaveformGlyph(
                modifier = Modifier.size(18.dp),
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        val powerBg by animateColorAsState(
            targetValue = if (isPowerOn) PrimaryPurple else TopButtonSurface,
            label = "powerBg"
        )
        val powerTint by animateColorAsState(
            targetValue = if (isPowerOn) Color.White else TextPrimary,
            label = "powerTint"
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(powerBg)
                .clickable(onClick = onPowerToggle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = "Power",
                tint = powerTint,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun WaveformGlyph(
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val barHeights = listOf(0.32f, 0.65f, 1.0f, 0.55f, 0.28f)
        val barCount = barHeights.size
        val barWidth = size.width / (barCount * 2f - 1f)
        val centerY = size.height / 2f

        barHeights.forEachIndexed { index, ratio ->
            val x = index * barWidth * 2f + barWidth / 2f
            val h = size.height * ratio
            drawLine(
                color = color,
                start = Offset(x, centerY - h / 2f),
                end = Offset(x, centerY + h / 2f),
                strokeWidth = barWidth * 0.9f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PresetChipRow(
    presets: List<EqPreset>,
    selectedPreset: String,
    onSelectPreset: (EqPreset) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(presets, key = { it.name }) { preset ->
            val isSelected = preset.name == selectedPreset
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) PrimaryPurple else Color.White,
                label = "chipBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else TextPrimary,
                label = "chipText"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(bgColor)
                    .clickable { onSelectPreset(preset) }
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset.name,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = textColor,
                    letterSpacing = 0.3.sp
                )
            }
        }
    }
}

@Composable
private fun EqualizerBandsCard(
    presetName: String,
    frequencies: List<String>,
    values: List<Int>,
    currentPage: Int,
    isEnabled: Boolean,
    onValueChange: (Int, Int) -> Unit,
    onPageSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardSurface)
            .padding(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(BadgeLavender)
                .padding(horizontal = 20.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = presetName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                letterSpacing = 0.4.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            frequencies.forEachIndexed { index, freq ->
                val dbValue = values.getOrElse(index) { 0 }
                EqualizerBandColumn(
                    frequency = freq,
                    dbValue = dbValue,
                    isEnabled = isEnabled,
                    onValueChange = { newVal -> onValueChange(index, newVal) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(2) { page ->
                val isSelected = page == currentPage
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) PrimaryPurple else TrackInactive)
                        .clickable { onPageSelect(page) }
                )
            }
        }
    }
}

@Composable
private fun EqualizerBandColumn(
    frequency: String,
    dbValue: Int,
    isEnabled: Boolean,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val minDb = -10
    val maxDb = 10
    val formattedDb = if (dbValue > 0) "+$dbValue" else "$dbValue"

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(ValuePillPink),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = formattedDb,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        VerticalEqualizerSlider(
            value = dbValue,
            minValue = minDb,
            maxValue = maxDb,
            isEnabled = isEnabled,
            onValueChange = onValueChange,
            modifier = Modifier
                .width(34.dp)
                .height(190.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = frequency,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = TextPrimary
        )
    }
}

@Composable
private fun VerticalEqualizerSlider(
    value: Int,
    minValue: Int,
    maxValue: Int,
    isEnabled: Boolean,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var heightPx by remember { mutableIntStateOf(1) }
    val normalized = ((value - minValue).toFloat() / (maxValue - minValue).toFloat()).coerceIn(0f, 1f)
    val activeColor = if (isEnabled) PrimaryPurple else PrimaryPurple.copy(alpha = 0.45f)

    fun updateFromY(y: Float) {
        val fraction = 1f - (y / heightPx.toFloat()).coerceIn(0f, 1f)
        val mapped = (minValue + fraction * (maxValue - minValue)).roundToInt()
        onValueChange(mapped.coerceIn(minValue, maxValue))
    }

    Canvas(
        modifier = modifier
            .onSizeChanged { heightPx = it.height.coerceAtLeast(1) }
            .pointerInput(minValue, maxValue) {
                detectTapGestures { offset ->
                    updateFromY(offset.y)
                }
            }
            .pointerInput(minValue, maxValue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    updateFromY(change.position.y)
                }
            }
    ) {
        val trackWidth = size.width
        val trackHeight = size.height
        val cornerRadius = trackWidth / 2f

        // Background track
        drawRoundRect(
            color = TrackInactive,
            topLeft = Offset.Zero,
            size = Size(trackWidth, trackHeight),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
        )

        // Ensure minimum filled height is at least a full circle at the bottom
        val minFillHeight = trackWidth
        val filledHeight = (minFillHeight + (trackHeight - minFillHeight) * normalized)
            .coerceIn(minFillHeight, trackHeight)
        val fillTop = trackHeight - filledHeight

        drawRoundRect(
            color = activeColor,
            topLeft = Offset(0f, fillTop),
            size = Size(trackWidth, filledHeight),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
        )

        // Scalloped white flower badge centered inside the top cap of the filled bar
        val thumbCenterY = fillTop + trackWidth / 2f
        val thumbCenterX = trackWidth / 2f
        val outerR = trackWidth * 0.25f
        val innerR = trackWidth * 0.19f
        val petals = 8
        val steps = 64

        val flowerPath = Path()
        for (i in 0..steps) {
            val theta = (2.0 * PI * i / steps).toFloat()
            val wave = 0.5f + 0.5f * cos(petals * theta)
            val r = innerR + (outerR - innerR) * wave
            val px = thumbCenterX + r * cos(theta)
            val py = thumbCenterY + r * sin(theta)
            if (i == 0) {
                flowerPath.moveTo(px, py)
            } else {
                flowerPath.lineTo(px, py)
            }
        }
        flowerPath.close()

        drawPath(
            path = flowerPath,
            color = Color.White
        )
    }
}

@Composable
private fun EffectKnobCard(
    state: EffectKnobState,
    onToggle: () -> Unit,
    onPercentChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(CardSurface)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularWavyDial(
            percent = state.percent,
            isEnabled = state.isEnabled,
            onPercentChange = onPercentChange,
            modifier = Modifier.size(94.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        CustomPillSwitch(
            checked = state.isEnabled,
            onCheckedChange = { onToggle() }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = state.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun CircularWavyDial(
    percent: Int,
    isEnabled: Boolean,
    onPercentChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val angleRad = kotlin.math.atan2(offset.y - cy, offset.x - cx)
                    var angleDeg = Math.toDegrees(angleRad.toDouble()).toFloat()
                    if (angleDeg < 0f) angleDeg += 360f
                    val rel = (angleDeg - 135f + 360f) % 360f
                    if (rel <= 270f) {
                        onPercentChange(((rel / 270f) * 100f).roundToInt().coerceIn(0, 100))
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.4.dp.toPx()
            val inset = 8.dp.toPx()
            val radius = (size.minDimension / 2f) - inset
            val cx = size.width / 2f
            val cy = size.height / 2f
            val startAngle = 135f
            val totalSweep = 270f

            // Background arc
            drawArc(
                color = TrackInactive,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = Offset(cx - radius, cy - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            val activeSweep = (totalSweep * (percent.coerceIn(0, 100) / 100f))
            val activeEndAngle = startAngle + activeSweep

            if (isEnabled && percent > 0) {
                // Wavy squiggly arc along the active sweep
                val wavePath = Path()
                val waveAmp = 2.6.dp.toPx()
                val waveFrequency = 0.28f
                val stepDeg = 1.5f
                var deg = 0f
                var first = true

                while (deg <= activeSweep) {
                    val currentAngleRad = Math.toRadians((startAngle + deg).toDouble()).toFloat()
                    val offsetR = sin(deg * waveFrequency) * waveAmp
                    val r = radius + offsetR
                    val px = cx + r * cos(currentAngleRad)
                    val py = cy + r * sin(currentAngleRad)
                    if (first) {
                        wavePath.moveTo(px, py)
                        first = false
                    } else {
                        wavePath.lineTo(px, py)
                    }
                    deg += stepDeg
                }

                drawPath(
                    path = wavePath,
                    color = PrimaryPurple,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )

                val endRad = Math.toRadians(activeEndAngle.toDouble()).toFloat()
                drawCircle(
                    color = PrimaryPurple,
                    radius = 5.2.dp.toPx(),
                    center = Offset(cx + radius * cos(endRad), cy + radius * sin(endRad))
                )
            } else {
                // Inactive start dot
                val startRad = Math.toRadians(startAngle.toDouble()).toFloat()
                drawCircle(
                    color = KnobDotInactive,
                    radius = 5.5.dp.toPx(),
                    center = Offset(cx + radius * cos(startRad), cy + radius * sin(startRad))
                )
            }
        }

        Text(
            text = "${percent}%",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}

@Composable
private fun CustomPillSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackWidth = 44.dp
    val trackHeight = 24.dp
    val thumbSize = 16.dp
    val density = LocalDensity.current
    val maxOffsetPx = with(density) { (trackWidth - thumbSize - 8.dp).toPx().roundToInt() }

    val trackBg by animateColorAsState(
        targetValue = if (checked) PrimaryPurple else TrackInactive,
        label = "switchTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color.White else SwitchThumbInactive,
        label = "switchThumb"
    )

    Box(
        modifier = Modifier
            .size(width = trackWidth, height = trackHeight)
            .clip(RoundedCornerShape(50))
            .background(trackBg)
            .then(
                if (!checked) {
                    Modifier.border(1.2.dp, SwitchBorderInactive, RoundedCornerShape(50))
                } else {
                    Modifier
                }
            )
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(x = if (checked) maxOffsetPx else 0, y = 0) }
                .size(thumbSize)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EqualizerScreenPreview() {
    MaterialTheme {
        Surface(color = BgScreen) {
            EqualizerScreen()
        }
    }
}
```

### 3 点关键还原细节
1. **均衡器滑块与花瓣滑块头（`VerticalEqualizerSlider`）**：使用 `Canvas` 精确绘制 `#E1DCE3` 浅灰紫底轨与 `#764389` 深紫填充条（保证最小高度为一个完整圆角端盖），并在填充条顶部用极坐标余弦函数绘制 8 瓣白色锯齿/花瓣形徽章；上方对应 `#F3D5F9` 粉紫圆形数值气泡，底部对应频段标签与分页指示圆点。
2. **波浪形圆形旋钮（`CircularWavyDial`）**：在 `270°` 弧形轨道上，当 `Bass Boost` 开启且进度大于 `0%` 时，通过 `sin(deg * freq) * amp` 动态扰动半径绘制紫色波浪进度路径，并在当前角度末端绘制实心圆点；关闭或 `0%` 时则在起始 `135°` 位置绘制深灰圆点。
3. **整体材质与控件一致性**：还原 `#FAF6FB` 浅紫白页面背景、`#F3EDF5` 卡片容器圆角（`24.dp` / `22.dp`）、顶部圆形功能按钮（含自定义 `WaveformGlyph` 音轨图标与紫色电源开关）、可横向滚动的预设胶囊芯片栏以及自定义描边/实心切换开关 `CustomPillSwitch`。