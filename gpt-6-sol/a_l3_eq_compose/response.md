```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Purple = Color(0xFF794488)
private val Ink = Color(0xFF211B25)
private val Page = Color(0xFFFCF9FC)
private val Header = Color(0xFFEEE5EF)
private val Panel = Color(0xFFF7F1F8)
private val Track = Color(0xFFE8DFE9)
private val Pink = Color(0xFFF2D5F5)

private data class Band(val frequency: String, val gain: String, val level: Float)
private data class Effect(val name: String, val percent: Int, val enabled: Boolean)

private val bands = listOf(
    Band("31Hz", "-1", 0.58f),
    Band("62Hz", "+2", 0.67f),
    Band("125Hz", "+4", 0.73f),
    Band("250Hz", "+5", 0.75f),
    Band("500Hz", "+5", 0.75f)
)

private val effects = listOf(
    Effect("Bass Boost", 29, true),
    Effect("Virtualizer", 0, false),
    Effect("Loudness", 0, false)
)

@Composable
fun EqualizerPage() {
    var selectedPreset by remember { mutableStateOf("POP") }
    val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC")

    Surface(color = Page, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .background(Header)
                    .padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Page)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Ink,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Text(
                    text = "Equalizer",
                    color = Ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                )
                WaveformIcon()
                Spacer(Modifier.width(15.dp))
                PowerIcon()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(49.dp)
                    .horizontalScroll(rememberScrollState())
                    .background(Page)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                presets.forEach { preset ->
                    val selected = preset == selectedPreset
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(if (selected) Purple else Color.White)
                            .clickable { selectedPreset = preset }
                            .padding(horizontal = if (preset == "HIP HOP") 15.dp else 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset,
                            color = if (selected) Color.White else Ink,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                EqualizerPanel(selectedPreset)

                Spacer(Modifier.height(10.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(effects) { effect ->
                        EffectCard(effect)
                    }
                }
            }
        }
    }
}

@Composable
private fun EqualizerPanel(preset: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .height(305.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Panel),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .height(30.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFEBDFF0))
                .padding(horizontal = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(preset, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(11.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            bands.forEach { band ->
                BandControl(band, Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(Purple))
            Box(Modifier.size(7.dp).clip(CircleShape).background(Track))
        }
    }
}

@Composable
private fun BandControl(band: Band, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Pink),
            contentAlignment = Alignment.Center
        ) {
            Text(band.gain, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(5.dp))

        Box(
            modifier = Modifier
                .width(31.dp)
                .height(154.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Track),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((154f * band.level).dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Purple)
            ) {
                GearMark(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 7.dp)
                        .size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            band.frequency,
            color = Ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
private fun GearMark(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outer = size.minDimension * 0.46f
        val inner = size.minDimension * 0.36f
        val path = Path()
        repeat(24) { point ->
            val angle = 2.0 * PI * point / 24.0
            val radius = if (point % 3 == 0) outer else inner
            val x = center.x + cos(angle).toFloat() * radius
            val y = center.y + sin(angle).toFloat() * radius
            if (point == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, Color(0xFFFFF8FF))
    }
}

@Composable
private fun EffectCard(effect: Effect) {
    var enabled by remember(effect.name) { mutableStateOf(effect.enabled) }

    Column(
        modifier = Modifier
            .width(114.dp)
            .height(168.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Panel),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(top = 10.dp)
                .size(94.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 2.4.dp.toPx()
                drawArc(
                    color = Track,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                val angle = Math.toRadians((135f - effect.percent * 2.7f).toDouble())
                val radius = (size.minDimension - stroke) / 2f
                drawCircle(
                    color = if (enabled) Purple else Color(0xFF4A454F),
                    radius = 6.dp.toPx(),
                    center = Offset(
                        size.width / 2f + cos(angle).toFloat() * radius,
                        size.height / 2f + sin(angle).toFloat() * radius
                    )
                )
            }
            Text(
                text = "${effect.percent}%",
                fontSize = 15.sp,
                color = Ink,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(2.dp))

        Box(
            modifier = Modifier
                .width(32.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (enabled) Purple else Color(0xFFE9E2EA))
                .clickable { enabled = !enabled }
                .padding(2.dp),
            contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (enabled) Color.White else Color(0xFF77717A))
            )
        }

        Spacer(Modifier.height(11.dp))
        Text(
            text = effect.name,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = Ink,
            fontSize = 14.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun WaveformIcon() {
    Box(
        modifier = Modifier
            .size(31.dp)
            .clip(CircleShape)
            .background(Page),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(18.dp)) {
            val heights = listOf(5f, 11f, 17f, 9f, 14f, 5f)
            heights.forEachIndexed { index, height ->
                val x = (2 + index * 3).dp.toPx()
                val half = height.dp.toPx() / 2f
                drawLine(
                    color = Ink,
                    start = Offset(x, size.height / 2f - half),
                    end = Offset(x, size.height / 2f + half),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun PowerIcon() {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Purple),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(19.dp)) {
            drawArc(
                color = Color.White,
                startAngle = -55f,
                sweepAngle = 290f,
                useCenter = false,
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
            drawLine(
                color = Color.White,
                start = Offset(size.width / 2f, 1.dp.toPx()),
                end = Offset(size.width / 2f, size.height * 0.51f),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EqualizerPagePreview() {
    MaterialTheme {
        EqualizerPage()
    }
}
```

关键还原细节：
1. 使用浅紫色面板、深紫色滑块和粉色增益圆标，保持设计图的颜色层次。
2. 五段均衡器采用等宽排列；滑轨、填充高度和频率标签分别控制，避免内容变化造成错位。
3. 预设栏和效果卡片可横向滚动，主内容可纵向滚动，并为系统状态栏和导航栏留出安全区。