```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// ---------- 设计图提取色值 ----------
private val ScreenBg = Color(0xFFF2EBF3)
private val CardBg = Color(0xFFFAF6FB)
private val EffectCardBg = Color(0xFFF8F2F9)
private val DeepPurple = Color(0xFF7E4083)
private val SelectedPurple = Color(0xFF884D8E)
private val TitleBlack = Color(0xFF171219)
private val BodyBlack = Color(0xFF2B2230)
private val TrackGrey = Color(0xFFE4DAE6)
private val ArcTrack = Color(0xFFE9DFEB)
private val ValuePillBg = Color(0xFFF0DDF1)
private val PopPillBg = Color(0xFFEAE0ED)
private val SubText = Color(0xFF6E626F)
private val DotInactive = Color(0xFFD9CBDD)
private val WavePurple = Color(0xFF8A4A90)
private val ToggleOffTrack = Color(0xFFD8CCD9)
private val ToggleOffThumb = Color(0xFF6E626F)

private data class EqBand(val freq: String, val value: String, val fraction: Float)
private data class EffectState(val name: String, val percent: Int, val enabled: Boolean, val wave: Boolean)

private val bands = listOf(
    EqBand("31Hz", "-1", 0.64f),
    EqBand("62Hz", "+2", 0.64f),
    EqBand("125Hz", "+4", 0.75f),
    EqBand("250Hz", "+5", 0.75f),
    EqBand("500Hz", "+5", 0.75f)
)

private val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ")

private val effects = listOf(
    EffectState("Bass Boost", 29, true, true),
    EffectState("Virtualizer", 0, false, false),
    EffectState("Loudness", 0, false, false)
)

@Composable
fun EqualizerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        TopBar()
        PresetRow()
        Spacer(Modifier.height(14.dp))
        EqualizerCard()
        Spacer(Modifier.height(14.dp))
        EffectRow()
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = TitleBlack,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(18.dp))
        Text(
            text = "Equalizer",
            color = TitleBlack,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFE9E0EC)),
            contentAlignment = Alignment.Center
        ) {
            SoundWaveIcon()
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(DeepPurple),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PowerSettingsNew,
                contentDescription = "Power",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SoundWaveIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val bars = listOf(0.35f, 0.62f, 1f, 0.62f, 0.35f)
        val step = size.width / bars.size
        bars.forEachIndexed { index, h ->
            val x = step * index + step / 2f
            val barH = size.height * h
            drawLine(
                color = DeepPurple,
                start = Offset(x, (size.height - barH) / 2f),
                end = Offset(x, (size.height + barH) / 2f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PresetRow() {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(presets) { preset ->
            val selected = preset == "POP"
            if (selected) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(SelectedPurple)
                        .padding(horizontal = 22.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = preset,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = preset,
                    color = Color(0xFF4A3F4C),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 11.dp)
                )
            }
        }
    }
}

@Composable
private fun EqualizerCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CardBg)
            .padding(top = 16.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(PopPillBg)
                .padding(horizontal = 20.dp, vertical = 7.dp)
        ) {
            Text(
                text = "POP",
                color = Color(0xFF3C2D40),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bands.forEach { band ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(ValuePillBg)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = band.value,
                            color = DeepPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    VerticalEqSlider(fraction = band.fraction)
                    Spacer(Modifier.height(8.dp))
                    Text(text = band.freq, color = SubText, fontSize = 10.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(DeepPurple)
            )
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(DotInactive)
            )
        }
    }
}

@Composable
private fun VerticalEqSlider(fraction: Float) {
    val trackWidth = 32.dp
    val trackHeight = 152.dp
    BoxWithConstraints(modifier = Modifier.size(trackWidth, trackHeight)) {
        val fillHeight = trackHeight * fraction
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(TrackGrey)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .width(trackWidth)
                .height(fillHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(DeepPurple)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = fillHeight - 16.dp)
                .size(trackWidth)
                .clip(CircleShape)
                .background(DeepPurple),
            contentAlignment = Alignment.Center
        ) {
            GearFlower(modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun GearFlower(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outer = size.minDimension / 2f
        val teeth = 8
        for (i in 0 until teeth) {
            val angle = Math.toRadians((360.0 / teeth) * i)
            val x = center.x + (outer * 0.62f) * cos(angle).toFloat()
            val y = center.y + (outer * 0.62f) * sin(angle).toFloat()
            drawCircle(
                color = Color.White,
                radius = outer * 0.26f,
                center = Offset(x, y)
            )
        }
        drawCircle(color = Color.White, radius = outer * 0.52f, center = center)
    }
}

@Composable
private fun EffectRow() {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(effects) { effect ->
            EffectCard(effect)
        }
    }
}

@Composable
private fun EffectCard(effect: EffectState) {
    Box(
        modifier = Modifier
            .width(118.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(EffectCardBg)
            .padding(horizontal = 8.dp, vertical = 12.dp)
    ) {
        if (effect.wave) {
            BassWave(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(y = (-14).dp)
                    .width(14.dp)
                    .height(58.dp)
            )
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                ProgressArc(percent = effect.percent, enabled = effect.enabled)
                Text(
                    text = "${effect.percent}%",
                    color = BodyBlack,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(Modifier.height(6.dp))
            MiniToggle(checked = effect.enabled)
            Spacer(Modifier.height(10.dp))
            Text(
                text = effect.name,
                color = BodyBlack,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ProgressArc(percent: Int, enabled: Boolean) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = 3.5.dp.toPx()
        val diameter = size.minDimension - stroke * 2
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)
        val startAngle = 135f
        val sweep = 270f
        drawArc(
            color = ArcTrack,
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        val dotAngle = Math.toRadians((startAngle + sweep * (percent / 100f)).toDouble())
        val radius = diameter / 2f
        val cx = size.width / 2f + radius * cos(dotAngle).toFloat()
        val cy = size.height / 2f + radius * sin(dotAngle).toFloat()
        drawCircle(
            color = if (enabled) DeepPurple else Color(0xFF4A4148),
            radius = 5.dp.toPx(),
            center = Offset(cx, cy)
        )
    }
}

@Composable
private fun BassWave(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val path = Path()
        val amplitude = size.width * 0.32f
        val centerX = size.width / 2f
        val cycles = 4.5
        val steps = 90
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val y = size.height * t
            val x = centerX + amplitude * sin(t * cycles * 2.0 * Math.PI).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = WavePurple,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun MiniToggle(checked: Boolean) {
    val trackColor = if (checked) DeepPurple else ToggleOffTrack
    val thumbColor = if (checked) Color.White else ToggleOffThumb
    val trackWidth: Dp = 34.dp
    Box(
        modifier = Modifier
            .size(trackWidth, 20.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(trackColor)
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .size(14.dp)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EqualizerPreview() {
    EqualizerScreen()
}
```

关键还原细节：
1. **五段均衡器滑块**：轨道为 32×152dp、16dp 圆角的浅灰紫长条，深紫 `#7E4083` 从底部填充，手柄与填充顶对齐；手柄内白色齿轮花用 Canvas 以 8 个花瓣圆 + 中心圆绘制，数值胶囊（-1/+2/+4/+5/+5）与 31–500Hz 标签逐一对应。
2. **底部效果卡圆弧**：按设计图推算采用 135° 起、270° 扫角的圆弧轨道，圆点角度 = 起点 + 270°×百分比，因此 Bass Boost 29% 的点落在左上、0% 的点落在左下，与设计图一致；Bass Boost 左侧紫色正弦波浪线由 Path 绘制。
3. **色彩与横滑结构**：背景 `#F2EBF3`、卡片 `#FAF6FB`、轨道 `#E4DAE6`、选中 POP 胶囊 `#884D8E` 等均按图取色；预设行用 LazyRow（JAZZ 被截断）、效果卡行用固定 118dp 宽 LazyRow 还原第三张卡被裁切的效果，并处理状态栏/导航栏安全区。