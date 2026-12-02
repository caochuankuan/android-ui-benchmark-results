```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// 精确色值定义
private val ColorPageBackground = Color(0xFFFAF6FA)
private val ColorTopBarBackground = Color(0xFFECE4ED)
private val ColorTopBarIconSurface = Color(0xFFF6F1F7)
private val ColorCardSurface = Color(0xFFF3EEF4)
private val ColorPrimaryPurple = Color(0xFF784388)
private val ColorPresetBadgeBg = Color(0xFFE5DBE7)
private val ColorDbBadgeBg = Color(0xFFF1D4F4)
private val ColorSliderTrackBg = Color(0xFFE3DBE4)
private val ColorTextPrimary = Color(0xFF1C1B1F)
private val ColorTextSecondary = Color(0xFF332E36)
private val ColorSwitchOffTrack = Color(0xFFE7E1E9)
private val ColorSwitchOffThumb = Color(0xFF6B6570)
private val ColorGaugeInactiveArc = Color(0xFFDFD8E1)
private val ColorGaugeInactiveThumb = Color(0xFF49454F)

data class EqualizerBand(
    val frequencyLabel: String,
    val gainDb: Int
)

data class EqualizerPreset(
    val name: String,
    val page1Bands: List<EqualizerBand>,
    val page2Bands: List<EqualizerBand>
)

data class AudioEffectItem(
    val id: String,
    val title: String,
    val percent: Int,
    val enabled: Boolean
)

private val MockPresets = listOf(
    EqualizerPreset(
        name = "FLAT",
        page1Bands = listOf(
            EqualizerBand("31Hz", 0),
            EqualizerBand("62Hz", 0),
            EqualizerBand("125Hz", 0),
            EqualizerBand("250Hz", 0),
            EqualizerBand("500Hz", 0)
        ),
        page2Bands = listOf(
            EqualizerBand("1kHz", 0),
            EqualizerBand("2kHz", 0),
            EqualizerBand("4kHz", 0),
            EqualizerBand("8kHz", 0),
            EqualizerBand("16kHz", 0)
        )
    ),
    EqualizerPreset(
        name = "ROCK",
        page1Bands = listOf(
            EqualizerBand("31Hz", 4),
            EqualizerBand("62Hz", 3),
            EqualizerBand("125Hz", -1),
            EqualizerBand("250Hz", -2),
            EqualizerBand("500Hz", 1)
        ),
        page2Bands = listOf(
            EqualizerBand("1kHz", 2),
            EqualizerBand("2kHz", 3),
            EqualizerBand("4kHz", 4),
            EqualizerBand("8kHz", 5),
            EqualizerBand("16kHz", 4)
        )
    ),
    EqualizerPreset(
        name = "POP",
        page1Bands = listOf(
            EqualizerBand("31Hz", -1),
            EqualizerBand("62Hz", 2),
            EqualizerBand("125Hz", 4),
            EqualizerBand("250Hz", 5),
            EqualizerBand("500Hz", 5)
        ),
        page2Bands = listOf(
            EqualizerBand("1kHz", 3),
            EqualizerBand("2kHz", 1),
            EqualizerBand("4kHz", -1),
            EqualizerBand("8kHz", -2),
            EqualizerBand("16kHz", -2)
        )
    ),
    EqualizerPreset(
        name = "HIP HOP",
        page1Bands = listOf(
            EqualizerBand("31Hz", 5),
            EqualizerBand("62Hz", 4),
            EqualizerBand("125Hz", 1),
            EqualizerBand("250Hz", 3),
            EqualizerBand("500Hz", -1)
        ),
        page2Bands = listOf(
            EqualizerBand("1kHz", -1),
            EqualizerBand("2kHz", 1),
            EqualizerBand("4kHz", 2),
            EqualizerBand("8kHz", 3),
            EqualizerBand("16kHz", 4)
        )
    ),
    EqualizerPreset(
        name = "JAZZ",
        page1Bands = listOf(
            EqualizerBand("31Hz", 3),
            EqualizerBand("62Hz", 2),
            EqualizerBand("125Hz", 1),
            EqualizerBand("250Hz", 2),
            EqualizerBand("500Hz", -1)
        ),
        page2Bands = listOf(
            EqualizerBand("1kHz", -1),
            EqualizerBand("2kHz", 0),
            EqualizerBand("4kHz", 2),
            EqualizerBand("8kHz", 3),
            EqualizerBand("16kHz", 4)
        )
    )
)

@Composable
fun EqualizerScreen(
    onBackClick: () -> Unit = {}
) {
    var isPowerOn by remember { mutableStateOf(true) }
    var selectedPresetName by remember { mutableStateOf("POP") }
    var currentPage by remember { mutableIntStateOf(0) }

    val initialPreset = remember { MockPresets.first { it.name == "POP" } }
    val page1Bands = remember { mutableStateListOf<EqualizerBand>().apply { addAll(initialPreset.page1Bands) } }
    val page2Bands = remember { mutableStateListOf<EqualizerBand>().apply { addAll(initialPreset.page2Bands) } }

    val audioEffects = remember {
        mutableStateListOf(
            AudioEffectItem(id = "bass", title = "Bass Boost", percent = 29, enabled = true),
            AudioEffectItem(id = "virtualizer", title = "Virtualizer", percent = 0, enabled = false),
            AudioEffectItem(id = "loudness", title = "Loudness", percent = 0, enabled = false)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorPageBackground)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        EqualizerTopBar(
            isPowerOn = isPowerOn,
            onBackClick = onBackClick,
            onWaveformClick = {
                currentPage = if (currentPage == 0) 1 else 0
            },
            onPowerClick = { isPowerOn = !isPowerOn }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // 预设标签横向滚动栏
            PresetChipRow(
                presets = MockPresets,
                selectedPresetName = selectedPresetName,
                onPresetSelected = { preset ->
                    selectedPresetName = preset.name
                    page1Bands.clear()
                    page1Bands.addAll(preset.page1Bands)
                    page2Bands.clear()
                    page2Bands.addAll(preset.page2Bands)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 五段均衡器主卡片
            val activeBands = if (currentPage == 0) page1Bands else page2Bands
            EqualizerMainCard(
                presetTitle = selectedPresetName,
                bands = activeBands,
                currentPage = currentPage,
                isEnabled = isPowerOn,
                onBandChange = { index, newDb ->
                    val targetList = if (currentPage == 0) page1Bands else page2Bands
                    targetList[index] = targetList[index].copy(gainDb = newDb)
                },
                onPageSelect = { page -> currentPage = page },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 底部音频增强效果横向卡片
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(audioEffects, key = { it.id }) { effect ->
                    AudioEffectCard(
                        item = effect,
                        onToggle = {
                            val idx = audioEffects.indexOfFirst { it.id == effect.id }
                            if (idx != -1) {
                                val nextEnabled = !effect.enabled
                                val nextPercent = if (nextEnabled && effect.percent == 0) 29 else if (!nextEnabled) 0 else effect.percent
                                audioEffects[idx] = effect.copy(
                                    enabled = nextEnabled,
                                    percent = nextPercent
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EqualizerTopBar(
    isPowerOn: Boolean,
    onBackClick: () -> Unit,
    onWaveformClick: () -> Unit,
    onPowerClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ColorTopBarBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ColorTopBarIconSurface)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = ColorTextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = "Equalizer",
            color = ColorTextPrimary,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ColorTopBarIconSurface)
                .clickable(onClick = onWaveformClick),
            contentAlignment = Alignment.Center
        ) {
            AudioWaveformIcon(
                color = ColorTextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isPowerOn) ColorPrimaryPurple else ColorTopBarIconSurface)
                .clickable(onClick = onPowerClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = "Power",
                tint = if (isPowerOn) Color.White else ColorTextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AudioWaveformIcon(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barHeights = listOf(0.26f, 0.56f, 0.92f, 0.52f, 0.24f)
        val strokeWidth = 2.dp.toPx()
        val totalWidth = size.width * 0.78f
        val startX = (size.width - totalWidth) / 2f
        val step = totalWidth / (barHeights.size - 1)
        val centerY = size.height / 2f

        barHeights.forEachIndexed { index, ratio ->
            val x = startX + step * index
            val halfH = (size.height * ratio) / 2f
            drawLine(
                color = color,
                start = Offset(x, centerY - halfH),
                end = Offset(x, centerY + halfH),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PresetChipRow(
    presets: List<EqualizerPreset>,
    selectedPresetName: String,
    onPresetSelected: (EqualizerPreset) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(presets, key = { it.name }) { preset ->
            val isSelected = preset.name == selectedPresetName
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) ColorPrimaryPurple else Color.White)
                    .clickable { onPresetSelected(preset) }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset.name,
                    color = if (isSelected) Color.White else ColorTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = 0.2.sp
                )
            }
        }
    }
}

@Composable
private fun EqualizerMainCard(
    presetTitle: String,
    bands: List<EqualizerBand>,
    currentPage: Int,
    isEnabled: Boolean,
    onBandChange: (Int, Int) -> Unit,
    onPageSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(ColorCardSurface)
            .padding(horizontal = 14.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 顶部预设徽章
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(ColorPresetBadgeBg)
                .padding(horizontal = 22.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = presetTitle,
                color = ColorTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 五段滑块
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bands.forEachIndexed { index, band ->
                EqualizerBandColumn(
                    band = band,
                    isEnabled = isEnabled,
                    onValueChange = { newDb -> onBandChange(index, newDb) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 分页指示点
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(2) { pageIndex ->
                val active = pageIndex == currentPage
                Box(
                    modifier = Modifier
                        .size(if (active) 9.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (active) ColorPrimaryPurple else ColorGaugeInactiveArc)
                        .clickable { onPageSelect(pageIndex) }
                )
            }
        }
    }
}

@Composable
private fun EqualizerBandColumn(
    band: EqualizerBand,
    isEnabled: Boolean,
    onValueChange: (Int) -> Unit
) {
    val dbText = if (band.gainDb > 0) "+${band.gainDb}" else "${band.gainDb}"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(56.dp)
    ) {
        // 顶部 dB 圆形徽章
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(ColorDbBadgeBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = dbText,
                color = ColorTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 垂直胶囊滑块
        VerticalCapsuleSlider(
            gainDb = band.gainDb,
            isEnabled = isEnabled,
            onValueChange = onValueChange,
            modifier = Modifier
                .width(38.dp)
                .height(210.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 底部频率标签
        Text(
            text = band.frequencyLabel,
            color = ColorTextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun VerticalCapsuleSlider(
    gainDb: Int,
    isEnabled: Boolean,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val minDb = -10
    val maxDb = 10

    fun yToDb(y: Float, height: Float): Int {
        val fraction = (1f - (y / height).coerceIn(0f, 1f))
        return (minDb + fraction * (maxDb - minDb)).roundToInt().coerceIn(minDb, maxDb)
    }

    Canvas(
        modifier = modifier
            .pointerInput(isEnabled) {
                if (!isEnabled) return@pointerInput
                detectTapGestures { offset ->
                    onValueChange(yToDb(offset.y, size.height.toFloat()))
                }
            }
            .pointerInput(isEnabled) {
                if (!isEnabled) return@pointerInput
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    onValueChange(yToDb(change.position.y, size.height.toFloat()))
                }
            }
    ) {
        val trackW = size.width
        val trackH = size.height
        val cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)

        // 背景轨道
        drawRoundRect(
            color = ColorSliderTrackBg,
            topLeft = Offset.Zero,
            size = Size(trackW, trackH),
            cornerRadius = cornerRadius
        )

        // 计算填充高度（保证最小高度为一个直径以完整容纳顶部圆角和徽章）
        val normalized = ((gainDb - minDb).toFloat() / (maxDb - minDb).toFloat()).coerceIn(0f, 1f)
        val minFillHeight = trackW
        val fillHeight = minFillHeight + normalized * (trackH - minFillHeight)
        val fillTopY = trackH - fillHeight

        val activeColor = if (isEnabled) ColorPrimaryPurple else ColorSwitchOffThumb.copy(alpha = 0.5f)
        drawRoundRect(
            color = activeColor,
            topLeft = Offset(0f, fillTopY),
            size = Size(trackW, fillHeight),
            cornerRadius = cornerRadius
        )

        // 顶部 8 瓣波浪形白色旋钮图标
        val thumbCenter = Offset(trackW / 2f, fillTopY + trackW / 2f)
        val baseRadius = 8.2.dp.toPx()
        val lobeAmplitude = 1.4.dp.toPx()
        val scallopedPath = Path()
        val steps = 120
        for (i in 0..steps) {
            val theta = 2.0 * PI * i / steps
            val r = baseRadius + lobeAmplitude * cos(8.0 * theta)
            val x = thumbCenter.x + (r * cos(theta)).toFloat()
            val y = thumbCenter.y + (r * sin(theta)).toFloat()
            if (i == 0) scallopedPath.moveTo(x, y) else scallopedPath.lineTo(x, y)
        }
        scallopedPath.close()
        drawPath(path = scallopedPath, color = Color.White)
    }
}

@Composable
private fun AudioEffectCard(
    item: AudioEffectItem,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(134.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(ColorCardSurface)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WavyCircularGauge(
            percent = item.percent,
            enabled = item.enabled,
            modifier = Modifier.size(104.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        CompactEffectSwitch(
            checked = item.enabled,
            onCheckedChange = { onToggle() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = item.title,
            color = ColorTextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WavyCircularGauge(
    percent: Int,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val startAngleDeg = 135f
            val totalSweepDeg = 270f
            val progress = (percent / 100f).coerceIn(0f, 1f)
            val activeSweepDeg = totalSweepDeg * progress

            val padding = 10.dp.toPx()
            val radius = (size.minDimension / 2f) - padding
            val center = Offset(size.width / 2f, size.height / 2f)
            val arcTopLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            // 未激活弧线（从当前进度末端延续至终点）
            val remainingSweep = (totalSweepDeg - activeSweepDeg).coerceAtLeast(0f)
            if (remainingSweep > 0f) {
                drawArc(
                    color = ColorGaugeInactiveArc,
                    startAngle = startAngleDeg + activeSweepDeg,
                    sweepAngle = remainingSweep,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 激活态波浪弧线
            if (enabled && activeSweepDeg > 1f) {
                val wavyPath = Path()
                val amplitude = 3.2.dp.toPx()
                val waveFrequency = 15.0
                val segments = (activeSweepDeg * 2).toInt().coerceAtLeast(24)

                for (i in 0..segments) {
                    val t = i.toFloat() / segments.toFloat()
                    val deg = startAngleDeg + activeSweepDeg * t
                    val rad = Math.toRadians(deg.toDouble())
                    // 靠近末端圆点时平滑收敛波幅
                    val endFade = if (t > 0.85f) ((1f - t) / 0.15f) else 1f
                    val waveOffset = amplitude * endFade * sin(waveFrequency * Math.toRadians((deg - startAngleDeg).toDouble()))
                    val r = radius + waveOffset.toFloat()
                    val x = center.x + r * cos(rad).toFloat()
                    val y = center.y + r * sin(rad).toFloat()
                    if (i == 0) wavyPath.moveTo(x, y) else wavyPath.lineTo(x, y)
                }

                drawPath(
                    path = wavyPath,
                    color = ColorPrimaryPurple,
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // 进度圆点
            val thumbAngleRad = Math.toRadians((startAngleDeg + activeSweepDeg).toDouble())
            val thumbCenter = Offset(
                x = center.x + radius * cos(thumbAngleRad).toFloat(),
                y = center.y + radius * sin(thumbAngleRad).toFloat()
            )
            drawCircle(
                color = if (enabled) ColorPrimaryPurple else ColorGaugeInactiveThumb,
                radius = 6.dp.toPx(),
                center = thumbCenter
            )
        }

        Text(
            text = "$percent%",
            color = ColorTextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CompactEffectSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val trackWidth = 42.dp
    val trackHeight = 24.dp

    Box(
        modifier = Modifier
            .width(trackWidth)
            .height(trackHeight)
            .clip(CircleShape)
            .background(if (checked) ColorPrimaryPurple else ColorSwitchOffTrack)
            .then(
                if (!checked) {
                    Modifier.border(1.4.dp, ColorSwitchOffThumb, CircleShape)
                } else {
                    Modifier
                }
            )
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(if (checked) 16.dp else 12.dp)
                .clip(CircleShape)
                .background(if (checked) Color.White else ColorSwitchOffThumb)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, device = "spec:width=390dp,height=844dp,dpi=440")
@Composable
fun EqualizerScreenPreview() {
    MaterialTheme {
        Surface(color = ColorPageBackground) {
            EqualizerScreen()
        }
    }
}
```

### 3 点关键还原细节
1. **Material 3 Expressive 垂直胶囊均衡器滑块**：精确还原 38dp 宽胶囊轨道与 `#784388` 紫色填充层，并通过 `Canvas` 参数方程在填充顶端绘制白色 8 瓣波浪形（Scalloped）旋钮图标，同时支持点击与垂直拖拽实时调节 dB 值。
2. **波浪形环形音效仪表盘（Wavy Circular Gauge）**：使用 `Canvas` 沿 135°–45°（270° 跨度）圆弧绘制未激活浅灰轨道，激活态（如 Bass Boost 29%）采用正弦波扰动路径绘制紫色波浪弧线，并在末端平滑收敛至进度圆点；0% 状态则精确还原左下角深灰色静止圆点。
3. **色彩层次与安全区/滚动适配**：提取了浅薰衣草背景（`#FAF6FA`）、顶部栏底色（`#ECE4ED`）、主卡片表面（`#F3EEF4`）与顶部 dB 粉紫圆徽章（`#F1D4F4`）；顶部栏和底部区域通过 `WindowInsets.statusBars` 与 `navigationBars` 处理安全区，预设标签与底部音效卡片采用 `LazyRow` 实现与原图一致的边缘截断横向滚动效果。