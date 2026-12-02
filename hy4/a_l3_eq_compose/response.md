```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// 从设计图提取的精确色值
private val PageBg = Color(0xFFF8F3FA)
private val CardBg = Color(0xFFFDFBFE)
private val PureWhite = Color(0xFFFFFFFF)
private val PrimaryPurple = Color(0xFF812B94)
private val DarkPurpleDot = Color(0xFF4A1555)
private val LightPurple = Color(0xFFF3D9F8)
private val SliderTrack = Color(0xFFEBE0EF)
private val TextDark = Color(0xFF2C1A30)
private val TextGray = Color(0xFF8A7E8D)
private val TabBorder = Color(0xFFEADFED)
private val CardBorder = Color(0xFFF2ECF4)
private val ToggleOffBg = Color(0xFFF7F7F7)
private val ToggleOffBorder = Color(0xFFE2E2E2)
private val ToggleOffThumb = Color(0xFFB5B5B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EqualizerScreen()
        }
    }
}

@Composable
fun EqualizerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        EqTopBar()
        PresetTabs()

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            EqualizerCard()
            Spacer(modifier = Modifier.height(20.dp))
            EffectsRow()
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun EqTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = TextDark,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = "Equalizer",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(Modifier.weight(1f))
        WaveIcon()
        Spacer(Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(PrimaryPurple),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PowerSettingsNew,
                contentDescription = "Power",
                tint = PureWhite,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun WaveIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val barW = 2.2.dp.toPx()
        val gap = 1.8.dp.toPx()
        val heights = listOf(0.35f, 0.65f, 1.0f, 0.75f, 0.45f)
        val totalW = heights.size * barW + (heights.size - 1) * gap
        val startX = (size.width - totalW) / 2

        heights.forEachIndexed { i, h ->
            val barH = size.height * h
            drawRoundRect(
                color = TextDark,
                topLeft = Offset(startX + i * (barW + gap), (size.height - barH) / 2),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2)
            )
        }
    }
}

@Composable
fun PresetTabs() {
    val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC", "VOCAL")
    var selected by remember { mutableStateOf("POP") }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(presets) { preset ->
            val isSel = preset == selected
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(if (isSel) PrimaryPurple else PureWhite)
                    .border(
                        width = 1.dp,
                        color = if (isSel) Color.Transparent else TabBorder,
                        shape = RoundedCornerShape(19.dp)
                    )
                    .clickable { selected = preset }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset,
                    fontSize = 13.sp,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSel) PureWhite else TextDark,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
fun EqualizerCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = PrimaryPurple.copy(alpha = 0.08f),
                spotColor = PrimaryPurple.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(CardBg)
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(LightPurple)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("POP", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
        }

        Spacer(Modifier.height(24.dp))

        val sliders = listOf(
            Triple("-1", 0.38f, "31Hz"),
            Triple("+2", 0.56f, "62Hz"),
            Triple("+4", 0.70f, "125Hz"),
            Triple("+5", 0.73f, "250Hz"),
            Triple("+5", 0.73f, "500Hz")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            sliders.forEach { (label, progress, freq) ->
                EqSlider(label, progress, freq)
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(PrimaryPurple))
            Box(Modifier.size(6.dp).clip(CircleShape).background(LightPurple))
        }
    }
}

@Composable
fun EqSlider(label: String, progress: Float, freq: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(LightPurple),
            contentAlignment = Alignment.Center
        ) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryPurple)
        }

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .width(26.dp)
                .height(170.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(SliderTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(progress)
                    .align(Alignment.BottomStart)
                    .background(PrimaryPurple)
            )

            Canvas(
                modifier = Modifier
                    .size(26.dp)
                    .align(Alignment.BottomCenter)
                    .offset(y = -((progress * 170f) - 13f).dp)
            ) {
                drawFlowerThumb()
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(freq, fontSize = 10.sp, color = TextGray, fontWeight = FontWeight.Medium)
    }
}

fun DrawScope.drawFlowerThumb() {
    val cx = size.width / 2
    val cy = size.height / 2
    val r = 9.dp.toPx()
    val petalR = 3.5.dp.toPx()
    val dist = 8.dp.toPx()

    for (i in 0..7) {
        val angle = i * PI / 4
        val px = cx + dist * cos(angle).toFloat()
        val py = cy + dist * sin(angle).toFloat()
        drawCircle(PureWhite, petalR, Offset(px, py))
    }
    drawCircle(PureWhite, r, Offset(cx, cy))
    drawCircle(PrimaryPurple, 1.5.dp.toPx(), Offset(cx, cy))
}

@Composable
fun EffectsRow() {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { EffectCard("Bass Boost", 29, true, true) }
        item { EffectCard("Virtualizer", 0, false, false) }
        item { EffectCard("Loudness", 0, false, false) }
        item { EffectCard("Reverb", 0, false, false) }
    }
}

@Composable
fun EffectCard(title: String, progress: Int, isOn: Boolean, hasWave: Boolean) {
    Column(
        modifier = Modifier
            .width(108.dp)
            .height(168.dp)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = PrimaryPurple.copy(alpha = 0.05f),
                spotColor = PrimaryPurple.copy(alpha = 0.05f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(PureWhite)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.size(76.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = 6.dp.toPx()
                val strokeW = 2.dp.toPx()

                drawArc(
                    color = SliderTrack,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2, size.height - inset * 2)
                )

                if (hasWave) {
                    drawWave()
                } else {
                    val cx = size.width / 2
                    val cy = size.height / 2
                    val r = (size.width - inset * 2) / 2
                    val angle = 135f * PI.toFloat() / 180f
                    val dx = cx + r * cos(angle)
                    val dy = cy + r * sin(angle)
                    drawCircle(TextDark, 5.dp.toPx(), Offset(dx, dy))
                }
            }
            Text(
                text = "$progress%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark
            )
        }

        CustomToggle(isOn)

        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
    }
}

fun DrawScope.drawWave() {
    val path = Path().apply {
        val startX = size.width * 0.20f
        val startY = size.height * 0.76f
        moveTo(startX, startY)
        val stepY = size.height * 0.125f
        val amp = size.width * 0.09f
        for (i in 0..3) {
            val y = startY - i * stepY
            val dir = if (i % 2 == 0) 1f else -1f
            quadraticBezierTo(
                startX + dir * amp * 2.2f, y - stepY / 2,
                startX, y - stepY
            )
        }
    }
    drawPath(
        path = path,
        color = PrimaryPurple,
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
    )
}

@Composable
fun CustomToggle(isOn: Boolean) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isOn) PrimaryPurple else ToggleOffBg)
            .border(
                width = 1.dp,
                color = if (isOn) Color.Transparent else ToggleOffBorder,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        if (isOn) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 8.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(DarkPurpleDot)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = if (isOn) 23.dp else 3.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(if (isOn) PureWhite else ToggleOffThumb)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EqualizerScreenPreview() {
    EqualizerScreen()
}
```

### 关键还原细节
1. **自定义 Canvas 矢量图形**：通过叠加 8 个 `drawCircle` 花瓣与中心紫点，精确复刻了均衡器的白色齿轮/花朵滑块；利用 `quadraticBezierTo` 交替控制点绘制出 Bass Boost 左侧的 4 段正弦波浪，并配合 `drawArc(135f, 270f)` 让 0% 状态的暗点与圆弧起点在数学上严格对齐。
2. **滑块进度与偏移的像素级吻合**：采用 `Alignment.BottomCenter` 结合动态公式 `offset(y = -((progress * 170f) - 13f).dp)`，确保紫色激活区顶端与 26dp 花朵中心在 170dp 轨道上完全重合，避免了为 5 个不同频段硬编码绝对坐标。
3. **微组件状态与色彩层次闭环**：严格区分了亮粉紫（数值气泡 `LightPurple`）与灰紫（滑轨 `SliderTrack`）；完整还原了开关 ON 态「左侧暗点 + 右侧白钮」、OFF 态「描边 + 灰钮」的细节，并为卡片注入了带紫色调 `ambientColor` 的柔和阴影及 `statusBarsPadding` 安全区适配。