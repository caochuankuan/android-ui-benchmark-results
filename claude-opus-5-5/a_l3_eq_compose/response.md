```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* ---------------------------------------------------------------- colors */

private val PageBg = Color(0xFFFCFAFC)
private val TopBarBg = Color(0xFFF4EEF7)
private val CardBg = Color(0xFFF5F1F8)
private val Purple = Color(0xFF7B3E8E)
private val PurpleDeep = Color(0xFF6B3480)
private val TrackGray = Color(0xFFE4DDE9)
private val DarkText = Color(0xFF1B1B1F)
private val PillBg = Color(0xFFF7DDF5)
private val PillText = Color(0xFFC170D2)
private val RingGray = Color(0xFFE6DEEA)
private val DotInactive = Color(0xFFE5DCE9)
private val ToggleOff = Color(0xFFDCD5E2)
private val IconCircleBg = Color(0xFFEDE2F2)

/* ------------------------------------------------------------------ data */

private data class Band(val label: String, val value: String, val fraction: Float)

private val Bands = listOf(
    Band("31Hz", "-1", 0.40f),
    Band("62Hz", "+2", 0.48f),
    Band("125Hz", "+4", 0.53f),
    Band("250Hz", "+5", 0.57f),
    Band("500Hz", "+5", 0.58f)
)

private val Presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSICAL", "CUSTOM")

private data class EffectPreset(
    val title: String,
    val percent: Int,
    val enabled: Boolean,
    val wave: Boolean
)

private val Effects = listOf(
    EffectPreset("Bass Boost", 29, true, true),
    EffectPreset("Virtualizer", 0, false, false),
    EffectPreset("Loudness", 0, false, false),
    EffectPreset("Surround", 12, true, false)
)

/* ---------------------------------------------------------------- screen */

@Composable
fun EqualizerScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PageBg)
    ) {
        TopBar()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(10.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(Presets) { preset ->
                    PresetChip(text = preset, selected = preset == "POP")
                }
            }

            Spacer(Modifier.height(12.dp))

            EqualizerCard()

            Spacer(Modifier.height(14.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(Effects) { effect ->
                    EffectCard(
                        title = effect.title,
                        percent = effect.percent,
                        enabled = effect.enabled,
                        wave = effect.wave
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

/* ---------------------------------------------------------------- top bar */

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .statusBarsPadding()
            .height(56.dp)
            .padding(start = 12.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = Color(0x1A6B3480),
                    spotColor = Color(0x1A6B3480)
                )
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = DarkText,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Text(
            text = "Equalizer",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText
        )

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(IconCircleBg),
            contentAlignment = Alignment.Center
        ) {
            WaveformIcon(
                modifier = Modifier.size(20.dp),
                color = Purple
            )
        }

        Spacer(Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Purple),
            contentAlignment = Alignment.Center
        ) {
            PowerIcon(modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun WaveformIcon(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val bars = 5
        val slot = size.width / (bars * 2f - 1f)
        val heights = floatArrayOf(0.45f, 0.80f, 1.00f, 0.65f, 0.35f)
        for (i in 0 until bars) {
            val barHeight = size.height * heights[i]
            drawRoundRect(
                color = color,
                topLeft = Offset(i * slot * 2f, (size.height - barHeight) / 2f),
                size = Size(slot, barHeight),
                cornerRadius = CornerRadius(slot / 2f, slot / 2f)
            )
        }
    }
}

@Composable
private fun PowerIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val diameter = minOf(size.width, size.height) * 0.78f
        val topLeft = Offset(
            (size.width - diameter) / 2f,
            (size.height - diameter) / 2f + size.height * 0.06f
        )
        drawArc(
            color = Color.White,
            startAngle = -60f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(diameter, diameter),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawLine(
            color = Color.White,
            start = Offset(size.width / 2f, size.height * 0.05f),
            end = Offset(size.width / 2f, size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

/* ------------------------------------------------------------------ chips */

@Composable
private fun PresetChip(text: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .height(42.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(50),
                clip = false,
                ambientColor = Color(0x146B3480),
                spotColor = Color(0x146B3480)
            )
            .background(
                color = if (selected) Purple else Color.White,
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = if (selected) 26.dp else 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else DarkText
        )
    }
}

/* ------------------------------------------------------------------- card */

@Composable
private fun EqualizerCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(CardBg)
            .padding(top = 18.dp, bottom = 20.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFEFE4F3))
                .padding(horizontal = 20.dp, vertical = 7.dp)
        ) {
            Text(
                text = "POP",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Purple
            )
        }

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top
        ) {
            Bands.forEach { band ->
                BandSlider(
                    modifier = Modifier.weight(1f),
                    valueLabel = band.value,
                    fraction = band.fraction,
                    bandLabel = band.label
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Purple)
            )
            Spacer(Modifier.width(7.dp))
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(DotInactive)
            )
        }
    }
}

@Composable
private fun BandSlider(
    modifier: Modifier = Modifier,
    valueLabel: String,
    fraction: Float,
    bandLabel: String
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(PillBg)
                .padding(horizontal = 13.dp, vertical = 5.dp)
        ) {
            Text(
                text = valueLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PillText
            )
        }

        Spacer(Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .width(30.dp)
                .height(188.dp)
        ) {
            val w = size.width
            val h = size.height
            val corner = CornerRadius(w / 2f, w / 2f)

            drawRoundRect(
                color = TrackGray,
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = corner
            )

            val fillHeight = (h * fraction).coerceAtLeast(w)
            drawRoundRect(
                color = Purple,
                topLeft = Offset(0f, h - fillHeight),
                size = Size(w, fillHeight),
                cornerRadius = corner
            )

            drawScallopedKnob(
                center = Offset(w / 2f, h - fillHeight),
                radius = w * 0.47f
            )
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = bandLabel,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = DarkText
        )
    }
}

private fun DrawScope.drawScallopedKnob(center: Offset, radius: Float) {
    drawCircle(
        color = Color(0x33000000),
        radius = radius * 0.92f,
        center = Offset(center.x, center.y + radius * 0.22f)
    )
    drawCircle(
        color = Color.White,
        radius = radius * 0.84f,
        center = center
    )
    val petals = 11
    val ringRadius = radius * 0.66f
    val petalRadius = radius - ringRadius
    for (i in 0 until petals) {
        val angle = (2f * PI.toFloat() * i / petals)
        drawCircle(
            color = Color.White,
            radius = petalRadius,
            center = Offset(
                center.x + ringRadius * cos(angle),
                center.y + ringRadius * sin(angle)
            )
        )
    }
}

/* ------------------------------------------------------------ effect card */

@Composable
private fun EffectCard(
    title: String,
    percent: Int,
    enabled: Boolean,
    wave: Boolean
) {
    Column(
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CardBg)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(78.dp)
            ) {
                GaugeRing(
                    percent = percent,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = "$percent%",
                    modifier = Modifier.align(Alignment.Center),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )
            }

            if (wave) {
                Squiggle(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = 1.dp)
                        .width(16.dp)
                        .height(64.dp),
                    color = Color(0xFFB05FC0)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        MiniToggle(checked = enabled)

        Spacer(Modifier.height(12.dp))

        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = DarkText
        )
    }
}

@Composable
private fun GaugeRing(percent: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 2.5.dp.toPx()
        val inset = stroke / 2f + 1.dp.toPx()
        val side = minOf(size.width, size.height) - inset * 2f
        val topLeft = Offset(
            (size.width - side) / 2f,
            (size.height - side) / 2f
        )
        val arcSize = Size(side, side)

        drawArc(
            color = RingGray,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke)
        )

        val fraction = percent.coerceIn(0, 100) / 100f

        if (fraction > 0f) {
            drawArc(
                color = PurpleDeep,
                startAngle = 135f,
                sweepAngle = 270f * fraction,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        val angleRad = Math.toRadians((135f + 270f * fraction).toDouble())
        val r = side / 2f
        val dotCenter = Offset(
            topLeft.x + r + r * cos(angleRad).toFloat(),
            topLeft.y + r + r * sin(angleRad).toFloat()
        )

        drawCircle(
            color = if (fraction > 0f) PurpleDeep else Color(0xFF55495C),
            radius = 4.dp.toPx(),
            center = dotCenter
        )
    }
}

@Composable
private fun Squiggle(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val path = Path()
        val steps = 80
        val centerX = size.width / 2f
        val amplitude = size.width / 2f - 1.dp.toPx()
        val waves = 3f

        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val y = t * size.height
            val x = centerX + amplitude * sin((t * waves * 2f * PI.toFloat()))
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = color,
            radius = 3.dp.toPx(),
            center = Offset(centerX - amplitude * 0.15f, 0f)
        )
    }
}

@Composable
private fun MiniToggle(checked: Boolean) {
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(24.dp)
            .clip(RoundedCornerShape(50))
            .background(if (checked) Purple else ToggleOff)
    ) {
        Box(
            modifier = Modifier
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(horizontal = 3.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 392, heightDp = 860)
@Composable
private fun EqualizerScreenPreview() {
    EqualizerScreen()
}
```

**3 点关键还原细节**

1. **推子（竖条滑块）与白色花瓣旋钮**：轨道用 `drawRoundRect` 全圆角绘制 30×188dp 的灰色槽，填充段按 `fraction` 从底部向上裁剪同一圆角；白色旋钮不是普通圆点，而是 `drawScallopedKnob` 里 1 个主圆 + 11 个环形排列的小圆合成的"齿轮花"形状，并叠了一层 20% 黑色偏移圆做柔和投影，位置严格锁定在填充顶端（`h - fillHeight`），画布不裁剪所以能溢出轨道宽度。

2. **顶部安全区与背景分层**：`Modifier.background(TopBarBg).statusBarsPadding().height(56.dp)` 的顺序让淡紫头部色块一直铺到状态栏底部，而内容区在独立 `verticalScroll` 中滚动、底部用 `windowInsetsBottomHeight(WindowInsets.navigationBars)` 让出导航栏；预设条与效果卡都用 `LazyRow`，所以"JAZZ"和第三张 Loudness 卡会像设计图一样在屏幕右缘被自然截断。

3. **色彩与仪表盘**：主紫 `#7B3E8E`、卡片底色 `#F5F1F8`、数值胶囊 `#F7DDF5`/`#C170D2`、轨道灰 `#E4DDE9` 全部按图取样；右侧环形仪表是 2.5dp 全圆灰环 + 从 135° 起扫 270°×百分比 的进度弧（圆头端帽），端点在 0% 时停在左下角显示深灰圆点，Bass Boost 额外的紫色波浪线用正弦采样 `Path` 逐点 `lineTo` 绘制，保证细线和顶部小圆点与原图一致。