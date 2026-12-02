```kotlin
package com.example.uireplica

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview

private val BgColor = Color(0xFFFCFAFC)
private val CardColor = Color(0xFFF7F0F5)
private val TrackColor = Color(0xFFE7DEE6)
private val Purple = Color(0xFF7B3F7E)
private val DeepPurple = Color(0xFF5C2E63)
private val PinkBadge = Color(0xFFF3B6E8)
private val TextDark = Color(0xFF1C1B1E)
private val TextGray = Color(0xFF6D6A70)

@Composable
fun EqualizerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        TopBar()
        Spacer(Modifier.height(20.dp))
        PresetChips()
        Spacer(Modifier.height(16.dp))
        EqualizerCard()
        Spacer(Modifier.height(16.dp))
        EffectsRow()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = TextDark,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text("Equalizer", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFFF2EAF1)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = Purple,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Purple),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.PowerSettingsNew,
                contentDescription = "Power",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PresetChips() {
    val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(presets.size) { i ->
            val selected = presets[i] == "POP"
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (selected) Purple else Color.Transparent)
                    .then(
                        if (selected) Modifier
                        else Modifier.border(1.5.dp, Purple, RoundedCornerShape(24.dp))
                    )
                    .padding(horizontal = 18.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    presets[i],
                    color = if (selected) Color.White else TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private data class Band(val gain: String, val fill: Float, val freq: String)

@Composable
private fun EqualizerCard() {
    val bands = listOf(
        Band("-1", 0.50f, "31Hz"),
        Band("+2", 0.58f, "62Hz"),
        Band("+4", 0.68f, "125Hz"),
        Band("+5", 0.74f, "250Hz"),
        Band("+5", 0.78f, "500Hz"),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(CardColor)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(PinkBadge)
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Text("POP", color = Purple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            bands.forEach { band -> BandSlider(band) }
        }
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Purple)
            )
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD9D2D8))
            )
        }
    }
}

@Composable
private fun BandSlider(band: Band) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(PinkBadge)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(band.gain, color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(200.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(19.dp))
                    .background(TrackColor)
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .fillMaxSize(band.fill)
                    .clip(RoundedCornerShape(19.dp))
                    .background(DeepPurple)
            )
            Knob(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = ((1f - band.fill) * 200).dp - 19.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(band.freq, fontSize = 12.sp, color = TextDark, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun Knob(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(38.dp)) {
        val r = size.minDimension / 2f
        // gear / flower knob: circle with bumps
        val bumps = 8
        val bumpR = r * 0.28f
        val bumpDist = r - bumpR * 0.9f
        val paint = Paint().apply {
            color = android.graphics.Color.WHITE
            isAntiAlias = true
        }
        for (i in 0 until bumps) {
            val a = (i.toFloat() / bumps) * (2 * Math.PI).toFloat()
            drawCircle(
                Color.White, bumpR,
                Offset(center.x + bumpDist * kotlin.math.cos(a), center.y + bumpDist * kotlin.math.sin(a))
            )
        }
        drawCircle(Color.White, r * 0.78f)
        // center cutout showing purple
        drawCircle(DeepPurple, r * 0.42f)
        drawContext.canvas.nativeCanvas.drawText("✽", 0f, 1f, paint)
    }
}

private data class Effect(
    val title: String,
    val percent: String,
    val toggleOn: Boolean,
    val squiggle: Boolean
)

@Composable
private fun EffectsRow() {
    val effects = listOf(
        Effect("Bass Boost", "29%", true, true),
        Effect("Virtualizer", "0%", false, false),
        Effect("Loudness", "0%", false, false),
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(effects.size) { i -> EffectCard(effects[i]) }
    }
}

@Composable
private fun EffectCard(effect: Effect) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(CardColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(96.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = Stroke(width = 6f)
                drawArc(
                    color = Color(0xFFE3DAE0),
                    startAngle = 0f, sweepAngle = 360f, useCenter = false,
                    style = stroke,
                    topLeft = Offset(size.width * 0.18f, 0f),
                    size = Size(size.width * 0.82f, size.height * 0.82f)
                )
                if (effect.squiggle) {
                    // squiggle line on the left arc
                    val path = Path()
                    val cx = size.width * 0.18f + size.width * 0.41f
                    val cy = size.height * 0.41f
                    val radius = size.width * 0.41f
                    var started = false
                    var angle = 140f
                    while (angle <= 250f) {
                        val rad = Math.toRadians(angle.toDouble())
                        val wob = if (angle.toInt() % 12 < 6) 5f else -5f
                        val x = (cx + (radius + wob) * kotlin.math.cos(rad)).toFloat()
                        val y = (cy + (radius + wob) * kotlin.math.sin(rad)).toFloat()
                        if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y)
                        angle += 3f
                    }
                    drawPath(path, Purple, style = Stroke(width = 4f))
                }
            }
            Text(
                effect.percent,
                modifier = Modifier.align(Alignment.Center),
                fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextDark
            )
            // dot on ring
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 2.dp, y = (-4).dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Purple)
            )
        }
        Spacer(Modifier.height(14.dp))
        Toggle(effect.toggleOn)
        Spacer(Modifier.height(10.dp))
        Text(effect.title, fontSize = 15.sp, color = TextDark, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Toggle(on: Boolean) {
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (on) DeepPurple else Color(0xFFDDD6DC)),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            Modifier
                .padding(3.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(if (on) Color(0xFFE8C7E6) else Color(0xFF8B868E))
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EqualizerPreview() {
    EqualizerScreen()
}
```

关键还原细节：

1. **五段滑块结构**：每个滑块用圆角胶囊轨道（`TrackColor #E7DEE6`）+ 底部紫色填充（`#5C2E63`）+ 顶部白色齿轮旋钮，填充比例按 -1/+2/+4/+5/+5 递增（0.50–0.78），旋钮位置由 `fill` 反算 offset，确保旋钮贴在填充顶端。
2. **POP 预设选中态**：选中 chip 为实心紫胶囊（`#7B3F7E`）白字，其余为紫描边透明胶囊；滑块增益徽章使用粉色 `#F3B6E8` 圆角标签，与设计图一致。
3. **底部效果卡**：三张卡片用 `LazyRow` 横向可滚动（第三张 Loudness 自然被裁切，还原设计图的溢出效果）；Bass Boost 的 29% 弧线用 Canvas 绘制抖动波浪路径，圆形进度环和旋钮状态点同样用 Canvas/Box 精确绘制。