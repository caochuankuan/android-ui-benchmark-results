```kotlin
package com.example.uireplica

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Palette extracted from the design
// ---------------------------------------------------------------------------
private val Ink = Color(0xFF1E1B22)
private val Accent = Color(0xFF7B3F98)
private val AccentSoft = Color(0xFF8145A5)
private val CardBg = Color(0xFFF6F2F9)
private val TrackColor = Color(0xFFE7E2EC)
private val BadgeBg = Color(0xFFF2DCEE)
private val BadgeText = Color(0xFFA8459B)
private val RingTrack = Color(0xFFE9E4EE)
private val OffTrack = Color(0xFFD5CFDB)
private val OffThumb = Color(0xFF9C95A8)
private val ChipBorder = Color(0xFFEDE7F1)
private val DotDark = Color(0xFF4A4350)
private val PageDot = Color(0xFFD8D2DE)

// ---------------------------------------------------------------------------
// Mock data
// ---------------------------------------------------------------------------
private data class FrequencyBand(
    val label: String,
    val value: Int,
    val fraction: Float
)

private data class EffectItem(
    val title: String,
    val percent: Float,
    val enabled: Boolean,
    val showWave: Boolean
)

private val mockBands = listOf(
    FrequencyBand(label = "31Hz", value = -1, fraction = 0.64f),
    FrequencyBand(label = "62Hz", value = 2, fraction = 0.77f),
    FrequencyBand(label = "125Hz", value = 4, fraction = 0.85f),
    FrequencyBand(label = "250Hz", value = 5, fraction = 0.90f),
    FrequencyBand(label = "500Hz", value = 5, fraction = 0.90f)
)

private val mockEffects = listOf(
    EffectItem(title = "Bass Boost", percent = 0.29f, enabled = true, showWave = true),
    EffectItem(title = "Virtualizer", percent = 0f, enabled = false, showWave = false),
    EffectItem(title = "Loudness", percent = 0f, enabled = false, showWave = false)
)

private val presetNames = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ")

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------
@Composable
fun EqualizerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        EqualizerTopBar()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))
            PresetChipRow()
            Spacer(Modifier.height(16.dp))
            EqualizerCard()
            Spacer(Modifier.height(16.dp))
            EffectsRow()
            Spacer(Modifier.height(20.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// Top bar
// ---------------------------------------------------------------------------
@Composable
private fun EqualizerTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = Ink,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(14.dp))

        Text(
            text = "Equalizer",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
            color = Ink
        )

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .width(46.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CardBg),
            contentAlignment = Alignment.Center
        ) {
            WaveformIcon(
                modifier = Modifier.size(width = 22.dp, height = 16.dp),
                color = Ink
            )
        }

        Spacer(Modifier.width(10.dp))

        PowerButton()
    }
}

@Composable
private fun WaveformIcon(modifier: Modifier = Modifier, color: Color = Ink) {
    Canvas(modifier) {
        val heights = floatArrayOf(0.38f, 0.74f, 1f, 0.58f, 0.32f)
        val barWidth = size.width * 0.10f
        val gap = size.width * 0.125f
        val totalWidth = heights.size * barWidth + (heights.size - 1) * gap
        var x = (size.width - totalWidth) / 2f
        heights.forEach { ratio ->
            val barHeight = size.height * ratio
            drawRoundRect(
                color = color,
                topLeft = Offset(x, (size.height - barHeight) / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
            x += barWidth + gap
        }
    }
}

@Composable
private fun PowerButton() {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(AccentSoft)
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(17.dp)) {
            val strokeWidth = 1.9.dp.toPx()
            val radius = size.minDimension / 2f - strokeWidth / 2f
            drawArc(
                color = Color.White,
                startAngle = -60f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(size.width / 2f - radius, size.height / 2f - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawLine(
                color = Color.White,
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width / 2f, size.height * 0.52f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Preset chips
// ---------------------------------------------------------------------------
@Composable
private fun PresetChipRow() {
    var selectedIndex by remember { mutableStateOf(2) }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(presetNames) { index, name ->
            PresetChip(
                text = name,
                selected = index == selectedIndex,
                onClick = { selectedIndex = index }
            )
        }
    }
}

@Composable
private fun PresetChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(42.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) Accent else Color.White)
            .border(
                width = 1.dp,
                color = if (selected) Color.Transparent else ChipBorder,
                shape = RoundedCornerShape(50)
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
            color = if (selected) Color.White else Ink
        )
    }
}

// ---------------------------------------------------------------------------
// Equalizer card
// ---------------------------------------------------------------------------
@Composable
private fun EqualizerCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardBg)
            .padding(top = 16.dp, bottom = 14.dp, start = 6.dp, end = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White)
                .padding(horizontal = 26.dp, vertical = 8.dp)
        ) {
            Text(
                text = "POP",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = Ink
            )
        }

        Spacer(Modifier.height(18.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            mockBands.forEach { band ->
                BandColumn(band = band, modifier = Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Accent)
            )
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(PageDot)
            )
        }
    }
}

@Composable
private fun BandColumn(band: FrequencyBand, modifier: Modifier = Modifier) {
    val trackHeight = 170.dp
    val knobSize = 26.dp
    val knobShift = (170f * band.fraction - 13f).dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(BadgeBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (band.value > 0) "+${band.value}" else "${band.value}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = BadgeText
            )
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .width(26.dp)
                .height(trackHeight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(13.dp))
                    .background(TrackColor)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(band.fraction)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Accent)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = -knobShift)
                    .size(knobSize)
            ) {
                FlowerKnob()
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = band.label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Ink.copy(alpha = 0.88f)
        )
    }
}

@Composable
private fun FlowerKnob() {
    Canvas(Modifier.fillMaxSize()) {
        val centerPoint = center
        val petalRadius = size.minDimension * 0.19f
        val distance = size.minDimension * 0.25f
        for (i in 0 until 8) {
            val angle = Math.toRadians((i * 45).toDouble())
            val px = centerPoint.x + (cos(angle) * distance).toFloat()
            val py = centerPoint.y + (sin(angle) * distance).toFloat()
            drawCircle(
                color = Color.White,
                radius = petalRadius,
                center = Offset(px, py)
            )
        }
        drawCircle(
            color = Color.White,
            radius = size.minDimension * 0.25f,
            center = centerPoint
        )
        drawCircle(
            color = Color(0xFF3B2347),
            radius = size.minDimension * 0.125f,
            center = centerPoint
        )
    }
}

// ---------------------------------------------------------------------------
// Effects row
// ---------------------------------------------------------------------------
@Composable
private fun EffectsRow() {
    val switchStates = remember { mutableStateListOf(true, false, false) }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(mockEffects.size) { index ->
            EffectCard(
                item = mockEffects[index],
                checked = switchStates[index],
                onCheckedChange = { switchStates[index] = it }
            )
        }
    }
}

@Composable
private fun EffectCard(
    item: EffectItem,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(CardBg)
            .padding(top = 14.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(88.dp),
            contentAlignment = Alignment.Center
        ) {
            EffectRing(
                progress = item.percent,
                showWave = item.showWave
            )
            Text(
                text = "${(item.percent * 100).toInt()}%",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = Ink
            )
        }

        Spacer(Modifier.height(10.dp))

        MiniSwitch(checked = checked, onCheckedChange = onCheckedChange)

        Spacer(Modifier.height(10.dp))

        Text(
            text = item.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Ink,
            maxLines = 1
        )
    }
}

@Composable
private fun EffectRing(progress: Float, showWave: Boolean) {
    Canvas(Modifier.fillMaxSize()) {
        val strokeWidth = 3.dp.toPx()
        val dotRadius = 4.dp.toPx()
        val centerPoint = Offset(size.width / 2f - 6.dp.toPx(), size.height / 2f)
        val radius = 28.dp.toPx()
        val startAngle = 150f

        drawCircle(
            color = RingTrack,
            radius = radius,
            center = centerPoint,
            style = Stroke(width = strokeWidth)
        )

        if (progress > 0f) {
            val sweep = 360f * progress
            drawArc(
                color = Accent,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(centerPoint.x - radius, centerPoint.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            val angle = Math.toRadians((startAngle + sweep).toDouble())
            drawCircle(
                color = Accent,
                radius = dotRadius,
                center = Offset(
                    centerPoint.x + (cos(angle) * radius).toFloat(),
                    centerPoint.y + (sin(angle) * radius).toFloat()
                )
            )
        } else {
            val angle = Math.toRadians(startAngle.toDouble())
            drawCircle(
                color = DotDark,
                radius = dotRadius,
                center = Offset(
                    centerPoint.x + (cos(angle) * radius).toFloat(),
                    centerPoint.y + (sin(angle) * radius).toFloat()
                )
            )
        }

        if (showWave) {
            val waveX = 9.dp.toPx()
            val top = size.height * 0.20f
            val bottom = size.height * 0.80f
            val amplitude = 4.5.dp.toPx()
            val path = Path().apply {
                moveTo(waveX, top)
                val segmentHeight = (bottom - top) / 3f
                var currentY = top
                var direction = 1f
                repeat(3) {
                    cubicTo(
                        waveX + amplitude * direction, currentY + segmentHeight * 0.35f,
                        waveX - amplitude * direction, currentY + segmentHeight * 0.65f,
                        waveX, currentY + segmentHeight
                    )
                    currentY += segmentHeight
                    direction = -direction
                }
            }
            drawPath(
                path = path,
                color = Accent,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(
                color = Accent,
                radius = 3.5.dp.toPx(),
                center = Offset(waveX, top - 4.dp.toPx())
            )
        }
    }
}

@Composable
private fun MiniSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(50))
            .background(if (checked) Accent else OffTrack)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(if (checked) Color.White else OffThumb)
        )
    }
}

// ---------------------------------------------------------------------------
// Preview
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EqualizerScreenPreview() {
    EqualizerScreen()
}
```

3 点关键还原细节：

1. **花朵形滑块的定位算法**：滑块不是简单的圆点，而是 8 片白色花瓣加中心深紫圆点（Canvas 逐角度绘制）。为了让它正好骑在紫色填充条的顶端，用 `bottom 对齐 + offset(-(170×fraction - 13))dp` 计算偏移，避免使用 `clip` 的填充条把花瓣裁掉。

2. **环形进度与装饰波浪线**：百分比环用 `drawArc(startAngle = 150f, sweep = 360×progress)` 绘制，圆点端点随弧线角度用 `cos/sin` 求出坐标；0% 时圆点自动落在起点（左下），与设计图一致。左侧的紫色抖动波浪用 `Path.cubicTo` 三段贝塞尔拟合，并在顶端补一个小圆点，与圆环同色叠加。

3. **色值与间距体系**：主紫 `#7B3F98`（滑块/选中 chip/开关）、右上角按钮略浅的 `#8145A5`、卡片底 `#F6F2F9`、轨道灰 `#E7E2EC`、数值徽章粉 `#F2DCEE` 配文字 `#A8459B`；卡片圆角 24dp、chip 全圆角 42dp 高、滑块轨道 26dp 宽 170dp 高、效果卡 156dp 宽，均按设计图比例落位。整页用 `WindowInsets.systemBars` 处理安全区，内容区包在 `verticalScroll` 中，横向两组用 `LazyRow`。