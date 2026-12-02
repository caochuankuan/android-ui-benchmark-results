```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val PageBackground = Color(0xFFF8F4F8)
private val TopBarBackground = Color(0xFFF4EEF5)
private val CardBackground = Color(0xFFF1EAF2)
private val Purple = Color(0xFF713C76)
private val PurpleDeep = Color(0xFF5A2E5E)
private val PurpleAccent = Color(0xFF7A457D)
private val TextMain = Color(0xFF1D121E)
private val ValueBubble = Color(0xFFEFDCF1)
private val PillBackground = Color(0xFFE7D6EA)
private val TrackColor = Color(0xFFE2DDE3)
private val RingTrack = Color(0xFFE7E0E8)
private val ToggleOff = Color(0xFFD4CED5)
private val DotInactive = Color(0xFFD8CCD9)
private val White = Color(0xFFFFFFFF)

private data class EqualizerBandData(
    val value: String,
    val fillHeight: Dp,
    val frequency: String
)

private data class EffectData(
    val title: String,
    val percent: Int,
    val enabled: Boolean,
    val showBassDecoration: Boolean
)

private val mockPresets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSICAL")

private val mockBands = listOf(
    EqualizerBandData("-1", 84.dp, "31Hz"),
    EqualizerBandData("+2", 104.dp, "62Hz"),
    EqualizerBandData("+4", 116.dp, "125Hz"),
    EqualizerBandData("+5", 126.dp, "250Hz"),
    EqualizerBandData("+5", 126.dp, "500Hz")
)

private val mockEffects = listOf(
    EffectData("Bass Boost", 29, true, true),
    EffectData("Virtualizer", 0, false, false),
    EffectData("Loudness", 0, false, false)
)

@Composable
fun EqualizerScreen() {
    var selectedPreset by remember { mutableStateOf("POP") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TopBarBackground)
                .statusBarsPadding()
        ) {
            TopBar()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .navigationBarsPadding()
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            PresetRow(
                selectedPreset = selectedPreset,
                onPresetSelected = { selectedPreset = it }
            )

            Spacer(modifier = Modifier.height(4.dp))

            EqualizerCard(selectedPreset = selectedPreset)

            Spacer(modifier = Modifier.height(18.dp))

            EffectsRow()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextMain,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = "Equalizer",
            color = TextMain,
            fontSize = 23.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.2).sp
        )

        Spacer(modifier = Modifier.weight(1f))

        SoundWaveIcon()

        Spacer(modifier = Modifier.width(12.dp))

        PowerButton()
    }
}

@Composable
private fun SoundWaveIcon() {
    Canvas(modifier = Modifier.size(30.dp)) {
        val stroke = 2.2.dp.toPx()
        val heights = listOf(10.dp, 17.dp, 25.dp, 17.dp, 11.dp)
        val xFractions = listOf(0.16f, 0.33f, 0.50f, 0.67f, 0.84f)

        heights.forEachIndexed { index, height ->
            val x = size.width * xFractions[index]
            val h = height.toPx()
            val top = size.height / 2f - h / 2f
            val bottom = size.height / 2f + h / 2f

            drawLine(
                color = TextMain,
                start = Offset(x, top),
                end = Offset(x, bottom),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PowerButton() {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Purple),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(21.dp)) {
            val stroke = 2.dp.toPx()
            val inset = 3.dp.toPx()

            drawArc(
                color = White,
                startAngle = -58f,
                sweepAngle = 296f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            drawLine(
                color = White,
                start = Offset(size.width / 2f, 2.dp.toPx()),
                end = Offset(size.width / 2f, size.height * 0.48f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PresetRow(
    selectedPreset: String,
    onPresetSelected: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(mockPresets) { preset ->
            PresetChip(
                text = preset,
                selected = preset == selectedPreset,
                onClick = { onPresetSelected(preset) }
            )
        }
    }
}

@Composable
private fun PresetChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Purple else White)
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            color = if (selected) White else TextMain,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun EqualizerCard(selectedPreset: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(CardBackground)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(PillBackground)
                .padding(horizontal = 24.dp, vertical = 7.dp)
        ) {
            Text(
                text = selectedPreset,
                color = PurpleDeep,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            mockBands.forEach { band ->
                EqualizerBand(band = band)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PageIndicator()

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun RowScope.EqualizerBand(band: EqualizerBandData) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(ValueBubble),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = band.value,
                color = TextMain,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Canvas(
            modifier = Modifier
                .width(28.dp)
                .height(172.dp)
        ) {
            val trackWidth = size.width
            val trackHeight = size.height
            val radius = trackWidth / 2f

            drawRoundRect(
                color = TrackColor,
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(radius, radius)
            )

            val fillPx = band.fillHeight.toPx()
            val fillTop = trackHeight - fillPx

            drawRoundRect(
                color = PurpleAccent,
                topLeft = Offset(0f, fillTop),
                size = Size(trackWidth, fillPx),
                cornerRadius = CornerRadius(radius, radius)
            )

            val knobCenter = Offset(trackWidth / 2f, fillTop)
            val outerRadius = 13.dp.toPx()
            val innerRadius = 9.dp.toPx()
            val petals = 16
            val flowerPath = Path()

            for (index in 0 until petals) {
                val angle = (Math.PI * 2.0 * index / petals) - Math.PI / 2.0
                val currentRadius = if (index % 2 == 0) outerRadius else innerRadius
                val x = knobCenter.x + cos(angle).toFloat() * currentRadius
                val y = knobCenter.y + sin(angle).toFloat() * currentRadius

                if (index == 0) {
                    flowerPath.moveTo(x, y)
                } else {
                    flowerPath.lineTo(x, y)
                }
            }

            flowerPath.close()

            drawPath(
                path = flowerPath,
                color = White
            )

            drawCircle(
                color = PurpleAccent,
                radius = 3.2.dp.toPx(),
                center = knobCenter
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = band.frequency,
            color = TextMain,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun PageIndicator() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(Purple)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(DotInactive)
        )
    }
}

@Composable
private fun EffectsRow() {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(mockEffects) { effect ->
            EffectCard(effect = effect)
        }
    }
}

@Composable
private fun EffectCard(effect: EffectData) {
    var enabled by remember { mutableStateOf(effect.enabled) }

    Box(
        modifier = Modifier
            .width(136.dp)
            .height(206.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                contentAlignment = Alignment.Center
            ) {
                EffectGauge(
                    percent = effect.percent,
                    enabled = enabled,
                    showBassDecoration = effect.showBassDecoration
                )

                Text(
                    text = "${effect.percent}%",
                    color = TextMain,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            CustomToggle(
                enabled = enabled,
                onToggle = { enabled = !enabled }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = effect.title,
                color = TextMain,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EffectGauge(
    percent: Int,
    enabled: Boolean,
    showBassDecoration: Boolean
) {
    Canvas(modifier = Modifier.size(96.dp)) {
        val stroke = 2.4.dp.toPx()
        val radius = min(size.width, size.height) / 2f - 4.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            color = RingTrack,
            radius = radius,
            center = center,
            style = Stroke(width = stroke)
        )

        val startAngle = 135f
        val safePercent = percent.coerceIn(0, 100)
        val totalSweep = 270f * safePercent / 100f

        if (safePercent > 0) {
            drawArc(
                color = PurpleAccent,
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        val handleAngle = (startAngle + totalSweep) * PI / 180.0
        val handleCenter = Offset(
            x = center.x + cos(handleAngle).toFloat() * radius,
            y = center.y + sin(handleAngle).toFloat() * radius
        )

        drawCircle(
            color = if (enabled) PurpleDeep else Color(0xFF3A2D3B),
            radius = 4.dp.toPx(),
            center = handleCenter
        )

        if (showBassDecoration) {
            val baseX = 9.dp.toPx()
            val topY = center.y - 35.dp.toPx()
            val bottomY = center.y + 32.dp.toPx()
            val wiggle = 10.dp.toPx()

            val bassPath = Path().apply {
                moveTo(baseX, bottomY)
                cubicTo(
                    baseX + wiggle,
                    bottomY - 12.dp.toPx(),
                    baseX - wiggle,
                    bottomY - 24.dp.toPx(),
                    baseX,
                    bottomY - 36.dp.toPx()
                )
                cubicTo(
                    baseX + wiggle,
                    bottomY - 48.dp.toPx(),
                    baseX - wiggle,
                    bottomY - 58.dp.toPx(),
                    baseX,
                    topY
                )
            }

            drawPath(
                path = bassPath,
                color = PurpleAccent,
                style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
            )

            drawCircle(
                color = PurpleAccent,
                radius = 5.dp.toPx(),
                center = Offset(baseX, topY)
            )
        }
    }
}

@Composable
private fun CustomToggle(
    enabled: Boolean,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) PurpleAccent else ToggleOff)
            .clickable { onToggle() }
    ) {
        Box(
            modifier = Modifier
                .align(if (enabled) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(horizontal = 3.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(White)
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852,
    name = "Equalizer Screen"
)
@Composable
private fun EqualizerScreenPreview() {
    MaterialTheme {
        EqualizerScreen()
    }
}
```

关键还原细节：
1. 顶部栏使用独立浅紫背景并接入 `statusBarsPadding()`，内容区使用可滚动容器并接入 `navigationBarsPadding()`，同时顶部预设使用 `LazyRow` 处理横向溢出。
2. 均衡器主体用 Canvas 绘制 5 条圆角轨道、底部紫色填充和白色花形旋钮，并保持数值气泡、轨道、Hz 标签严格居中对齐。
3. 底部效果卡片采用 `LazyRow`，圆形进度、Bass Boost 波浪装饰、自绘开关、圆角卡片和部分露出第三张卡片均按设计图结构还原。