```kotlin
package com.example.uireplica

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private object EqColors {
    val ScreenBackground = Color(0xFFFAF6FC)
    val CardBackground = Color(0xFFF4ECF7)
    val IconButtonBg = Color(0xFFF1EBF5)
    val PrimaryPurple = Color(0xFF7A4284)
    val SoftPurplePill = Color(0xFFE6DAE9)
    val PinkBadgeBg = Color(0xFFF6D5FB)
    val TrackInactive = Color(0xFFE4DEE9)
    val DialTrackInactive = Color(0xFFDCD5E2)
    val DialDotInactive = Color(0xFF47414C)
    val SwitchOffBg = Color(0xFFEAE3EE)
    val SwitchOffBorder = Color(0xFF6B6470)
    val SwitchOffThumb = Color(0xFF7D7683)
    val DotInactive = Color(0xFFDAD2E0)
    val TextPrimary = Color(0xFF1C191F)
    val TextSecondary = Color(0xFF2B2530)
}

private data class EqBand(
    val frequency: String,
    val dbValue: Int
)

private data class SoundEffectState(
    val id: String,
    val title: String,
    val percentage: Int,
    val enabled: Boolean
)

private val presetBandsMap = mapOf(
    "FLAT" to listOf(0, 0, 0, 0, 0),
    "ROCK" to listOf(4, 2, -1, 3, 5),
    "POP" to listOf(-1, 2, 4, 5, 5),
    "HIP HOP" to listOf(5, 4, 1, 3, 2),
    "JAZZ" to listOf(3, 1, -2, 2, 4),
    "CLASSICAL" to listOf(4, 3, -1, 2, 3)
)

@Composable
fun EqualizerScreen(
    onBackClick: () -> Unit = {}
) {
    val presets = remember { listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSICAL") }
    var selectedPreset by remember { mutableStateOf("POP") }
    var isPowerOn by remember { mutableStateOf(true) }
    var activePage by remember { mutableIntStateOf(0) }

    val frequencies = remember { listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz") }
    val bandValues = remember {
        mutableStateListOf(-1, 2, 4, 5, 5)
    }

    val effects = remember {
        mutableStateListOf(
            SoundEffectState("bass", "Bass Boost", 29, true),
            SoundEffectState("virtualizer", "Virtualizer", 0, false),
            SoundEffectState("loudness", "Loudness", 0, false)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EqColors.ScreenBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        EqualizerTopBar(
            isPowerOn = isPowerOn,
            onBackClick = onBackClick,
            onPowerToggle = { isPowerOn = !isPowerOn }
        )

        Spacer(modifier = Modifier.height(16.dp))

        PresetChipsRow(
            presets = presets,
            selectedPreset = selectedPreset,
            onPresetSelected = { preset ->
                selectedPreset = preset
                presetBandsMap[preset]?.forEachIndexed { index, value ->
                    if (index < bandValues.size) {
                        bandValues[index] = value
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        EqualizerBandsCard(
            presetLabel = selectedPreset,
            bands = frequencies.mapIndexed { index, freq ->
                EqBand(frequency = freq, dbValue = bandValues[index])
            },
            activePage = activePage,
            onBandChange = { index, newValue ->
                bandValues[index] = newValue
            },
            onPageChange = { activePage = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        EffectsCarousel(
            effects = effects,
            onToggleEffect = { index ->
                val current = effects[index]
                val nextEnabled = !current.enabled
                val nextPercent = if (nextEnabled && current.percentage == 0) 35 else current.percentage
                effects[index] = current.copy(enabled = nextEnabled, percentage = nextPercent)
            }
        )
    }
}

@Composable
private fun EqualizerTopBar(
    isPowerOn: Boolean,
    onBackClick: () -> Unit,
    onPowerToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(EqColors.IconButtonBg)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = EqColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = "Equalizer",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = EqColors.TextPrimary,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(EqColors.IconButtonBg)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            WaveformGlyph(
                color = EqColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isPowerOn) EqColors.PrimaryPurple else EqColors.IconButtonBg)
                .clickable(onClick = onPowerToggle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = "Power",
                tint = if (isPowerOn) Color.White else EqColors.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun WaveformGlyph(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barHeights = listOf(0.28f, 0.56f, 0.90f, 0.52f, 0.28f)
        val barCount = barHeights.size
        val strokeWidth = size.width * 0.11f
        val totalWidth = size.width * 0.78f
        val startX = (size.width - totalWidth) / 2f + strokeWidth / 2f
        val stepX = (totalWidth - strokeWidth) / (barCount - 1)
        val centerY = size.height / 2f

        barHeights.forEachIndexed { index, ratio ->
            val x = startX + index * stepX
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
private fun PresetChipsRow(
    presets: List<String>,
    selectedPreset: String,
    onPresetSelected: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(presets) { preset ->
            val isSelected = preset == selectedPreset
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) EqColors.PrimaryPurple else Color.White)
                    .clickable { onPresetSelected(preset) }
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else EqColors.TextPrimary
                )
            }
        }
    }
}

@Composable
private fun EqualizerBandsCard(
    presetLabel: String,
    bands: List<EqBand>,
    activePage: Int,
    onBandChange: (Int, Int) -> Unit,
    onPageChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(EqColors.CardBackground)
            .padding(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(EqColors.SoftPurplePill)
                .padding(horizontal = 18.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = presetLabel,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = EqColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bands.forEachIndexed { index, band ->
                EqualizerBandColumn(
                    band = band,
                    onValueChange = { newVal -> onBandChange(index, newVal) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(2) { page ->
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (page == activePage) EqColors.PrimaryPurple else EqColors.DotInactive
                        )
                        .clickable { onPageChange(page) }
                )
            }
        }
    }
}

@Composable
private fun EqualizerBandColumn(
    band: EqBand,
    onValueChange: (Int) -> Unit
) {
    val minDb = -10
    val maxDb = 10
    val formattedDb = if (band.dbValue > 0) "+${band.dbValue}" else "${band.dbValue}"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(EqColors.PinkBadgeBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = formattedDb,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = EqColors.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        VerticalCapsuleSlider(
            value = band.dbValue,
            minValue = minDb,
            maxValue = maxDb,
            onValueChange = onValueChange,
            modifier = Modifier
                .width(36.dp)
                .height(196.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = band.frequency,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = EqColors.TextSecondary
        )
    }
}

@Composable
private fun VerticalCapsuleSlider(
    value: Int,
    minValue: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val fraction = ((value - minValue).toFloat() / (maxValue - minValue).toFloat()).coerceIn(0f, 1f)

    fun updateFromY(y: Float, height: Float) {
        if (height <= 0f) return
        val clamped = (1f - (y / height)).coerceIn(0f, 1f)
        val mapped = (minValue + clamped * (maxValue - minValue)).roundToInt()
        onValueChange(mapped.coerceIn(minValue, maxValue))
    }

    Canvas(
        modifier = modifier
            .pointerInput(minValue, maxValue) {
                detectTapGestures { offset ->
                    updateFromY(offset.y, size.height.toFloat())
                }
            }
            .pointerInput(minValue, maxValue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    updateFromY(change.position.y, size.height.toFloat())
                }
            }
    ) {
        val corner = CornerRadius(size.width / 2f, size.width / 2f)

        drawRoundRect(
            color = EqColors.TrackInactive,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = corner
        )

        val minFillHeight = size.width
        val fillHeight = minFillHeight + (size.height - minFillHeight) * fraction
        val fillTop = size.height - fillHeight

        drawRoundRect(
            color = EqColors.PrimaryPurple,
            topLeft = Offset(0f, fillTop),
            size = Size(size.width, fillHeight),
            cornerRadius = corner
        )

        val thumbCenterX = size.width / 2f
        val thumbCenterY = fillTop + size.width / 2f
        val baseRadius = size.width * 0.24f
        val amplitude = size.width * 0.045f
        val lobes = 10
        val steps = 120
        val scallopPath = Path()

        for (i in 0..steps) {
            val theta = (2.0 * PI * i) / steps
            val r = baseRadius + amplitude * cos(lobes * theta).toFloat()
            val x = thumbCenterX + r * cos(theta).toFloat()
            val y = thumbCenterY + r * sin(theta).toFloat()
            if (i == 0) {
                scallopPath.moveTo(x, y)
            } else {
                scallopPath.lineTo(x, y)
            }
        }
        scallopPath.close()

        drawPath(
            path = scallopPath,
            color = Color.White
        )
    }
}

@Composable
private fun EffectsCarousel(
    effects: List<SoundEffectState>,
    onToggleEffect: (Int) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(effects.indices.toList()) { index ->
            val effect = effects[index]
            EffectCard(
                effect = effect,
                onToggle = { onToggleEffect(index) }
            )
        }
    }
}

@Composable
private fun EffectCard(
    effect: SoundEffectState,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(EqColors.CardBackground)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(96.dp),
            contentAlignment = Alignment.Center
        ) {
            WavyDialIndicator(
                percentage = effect.percentage,
                enabled = effect.enabled,
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = "${effect.percentage}%",
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = EqColors.TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        CustomEffectSwitch(
            checked = effect.enabled,
            onCheckedChange = { onToggle() }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = effect.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = EqColors.TextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun WavyDialIndicator(
    percentage: Int,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val startAngle = 135f
        val totalSweep = 270f
        val strokePx = 2.4.dp.toPx()
        val inset = 9.dp.toPx()
        val diameter = size.minDimension - inset * 2f
        val radius = diameter / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawArc(
            color = EqColors.DialTrackInactive,
            startAngle = startAngle,
            sweepAngle = totalSweep,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(diameter, diameter),
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        if (enabled && percentage > 0) {
            val activeSweep = totalSweep * (percentage.coerceIn(0, 100) / 100f)
            val waveAmplitude = 2.6.dp.toPx()
            val wavePath = Path()
            val steps = (activeSweep * 2f).toInt().coerceAtLeast(16)

            for (i in 0..steps) {
                val deg = startAngle + (activeSweep * i) / steps
                val rad = Math.toRadians(deg.toDouble())
                val waveOffset = sin((deg - startAngle) * 0.30).toFloat() * waveAmplitude
                val r = radius + waveOffset
                val x = center.x + r * cos(rad).toFloat()
                val y = center.y + r * sin(rad).toFloat()
                if (i == 0) {
                    wavePath.moveTo(x, y)
                } else {
                    wavePath.lineTo(x, y)
                }
            }

            drawPath(
                path = wavePath,
                color = EqColors.PrimaryPurple,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            val endDeg = startAngle + activeSweep
            val endRad = Math.toRadians(endDeg.toDouble())
            val endWaveOffset = sin((endDeg - startAngle) * 0.30).toFloat() * waveAmplitude
            val endR = radius + endWaveOffset
            drawCircle(
                color = EqColors.PrimaryPurple,
                radius = 5.5.dp.toPx(),
                center = Offset(
                    x = center.x + endR * cos(endRad).toFloat(),
                    y = center.y + endR * sin(endRad).toFloat()
                )
            )
        } else {
            val zeroRad = Math.toRadians(startAngle.toDouble())
            drawCircle(
                color = EqColors.DialDotInactive,
                radius = 5.5.dp.toPx(),
                center = Offset(
                    x = center.x + radius * cos(zeroRad).toFloat(),
                    y = center.y + radius * sin(zeroRad).toFloat()
                )
            )
        }
    }
}

@Composable
private fun CustomEffectSwitch(
    checked: Boolean,
    onCheckedChange: () -> Unit
) {
    val trackWidth = 44.dp
    val trackHeight = 24.dp

    Box(
        modifier = Modifier
            .size(width = trackWidth, height = trackHeight)
            .clip(RoundedCornerShape(50))
            .background(if (checked) EqColors.PrimaryPurple else EqColors.SwitchOffBg)
            .then(
                if (checked) {
                    Modifier
                } else {
                    Modifier.border(1.4.dp, EqColors.SwitchOffBorder, RoundedCornerShape(50))
                }
            )
            .clickable(onClick = onCheckedChange)
            .padding(horizontal = 3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(if (checked) 18.dp else 14.dp)
                .clip(CircleShape)
                .background(if (checked) Color.White else EqColors.SwitchOffThumb)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EqualizerScreenPreview() {
    MaterialTheme {
        Surface(color = EqColors.ScreenBackground) {
            EqualizerScreen()
        }
    }
}
```

### 3 点关键还原细节
1. **定制均衡器胶囊滑块（`VerticalCapsuleSlider`）**：使用 `Canvas` 绘制 `#E4DEE9` 圆角轨道与 `#7A4284` 紫色填充条，并在滑块顶部通过极坐标公式绘制 10 瓣白色扇贝/花瓣形滑块拇指，同时支持点击与拖拽实时调节 dB 数值。
2. **波浪形环形旋钮（`WavyDialIndicator`）**：在底部音效卡片中，`Canvas` 先绘制 270° 浅灰底弧；开启状态下（如 `Bass Boost 29%`）沿圆周叠加正弦波路径绘制紫色波浪进度弧并在末端放置实心圆点，关闭状态下则在起点显示深灰圆点。
3. **色彩体系与组件层级**：精准提取浅薰衣草白底色（`#FAF6FC`）、卡片柔紫背景（`#F4ECF7`）、浅粉紫数值徽章（`#F6D5FB`）与深梅紫主色（`#7A4284`），并自定义顶部声波图标（`WaveformGlyph`）及底部双态胶囊开关（`CustomEffectSwitch`），完整还原设计图视觉细节。