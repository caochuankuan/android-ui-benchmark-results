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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/* ----------------------------------------------------------------------------
 * Palette extracted from the design
 * ------------------------------------------------------------------------- */
private val PageWhite = Color(0xFFFFFFFF)
private val TopBarLavender = Color(0xFFEFE9F7)
private val PurpleDeep = Color(0xFF6B2E7E)
private val PurpleMid = Color(0xFF8E52A6)
private val PurpleDark = Color(0xFF62257A)
private val PurpleChipBg = Color(0xFFE7D8F1)
private val CardLavender = Color(0xFFF3EFF9)
private val CardLavenderDeep = Color(0xFFEDE6F6)
private val CardSurface = Color(0xFFFBF8FD)
private val TrackGrey = Color(0xFFE4DEEE)
private val ToggleOff = Color(0xFFE6E0EE)
private val TextPrimary = Color(0xFF2A2130)
private val TextSecondary = Color(0xFF3B3244)
private val IconGrey = Color(0xFF5A4B63)

/* ----------------------------------------------------------------------------
 * Mock data
 * ------------------------------------------------------------------------- */
private data class Band(val value: String, val freq: String, val level: Float)

private data class Effect(
    val name: String,
    val percent: Int,
    val enabled: Boolean,
    val decorated: Boolean
)

private val mockBands = listOf(
    Band(value = "-1", freq = "31Hz", level = 0.50f),
    Band(value = "+2", freq = "62Hz", level = 0.64f),
    Band(value = "+4", freq = "125Hz", level = 0.70f),
    Band(value = "+5", freq = "250Hz", level = 0.72f),
    Band(value = "+5", freq = "500Hz", level = 0.72f)
)

private val mockPresets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "VOCAL", "BASS")

private val mockEffects = listOf(
    Effect(name = "Bass Boost", percent = 29, enabled = true, decorated = true),
    Effect(name = "Virtualizer", percent = 0, enabled = false, decorated = false),
    Effect(name = "Loudness", percent = 0, enabled = false, decorated = false),
    Effect(name = "Surround", percent = 0, enabled = false, decorated = false)
)

/* ----------------------------------------------------------------------------
 * Screen
 * ------------------------------------------------------------------------- */
@Composable
fun EqualizerScreen() {
    var selectedPreset by remember { mutableStateOf("POP") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageWhite)
            .navigationBarsPadding()
    ) {
        EqualizerTopBar()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            PresetRow(
                presets = mockPresets,
                selected = selectedPreset,
                onSelect = { selectedPreset = it }
            )

            Spacer(modifier = Modifier.height(18.dp))

            EqualizerCard(preset = selectedPreset)

            Spacer(modifier = Modifier.height(18.dp))

            EffectsRow()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/* ----------------------------------------------------------------------------
 * Top bar
 * ------------------------------------------------------------------------- */
@Composable
private fun EqualizerTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarLavender)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    clip = false,
                    ambientColor = Color(0x1A000000),
                    spotColor = Color(0x22000000)
                )
                .clip(CircleShape)
                .background(PageWhite)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = "Equalizer",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF231C2B)
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE7DFF1)),
            contentAlignment = Alignment.Center
        ) {
            EqualizerGlyphIcon()
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PurpleDeep),
            contentAlignment = Alignment.Center
        ) {
            MicGlyphIcon()
        }
    }
}

/* ----------------------------------------------------------------------------
 * Preset chips
 * ------------------------------------------------------------------------- */
@Composable
private fun PresetRow(
    presets: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(presets) { preset ->
            val isSelected = preset == selected
            Box(
                modifier = Modifier
                    .height(42.dp)
                    .clip(RoundedCornerShape(21.dp))
                    .background(if (isSelected) PurpleDeep else PageWhite)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) Color.Transparent else Color(0xFFF1EDF6),
                        shape = RoundedCornerShape(21.dp)
                    )
                    .clickable { onSelect(preset) }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = if (isSelected) Color.White else TextPrimary
                )
            }
        }
    }
}

/* ----------------------------------------------------------------------------
 * Main equalizer card
 * ------------------------------------------------------------------------- */
@Composable
private fun EqualizerCard(preset: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.verticalGradient(listOf(CardLavender, CardLavenderDeep))
            )
            .padding(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(15.dp))
                .background(CardSurface)
                .padding(horizontal = 24.dp, vertical = 7.dp)
        ) {
            Text(
                text = preset,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = PurpleDeep
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            mockBands.forEach { band ->
                BandSlider(band = band, modifier = Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(16.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(PurpleDeep)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD9D0E4))
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun BandSlider(band: Band, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(PurpleChipBg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = band.value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PurpleDeep
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .width(22.dp)
                .height(175.dp)
        ) {
            val w = size.width
            val h = size.height
            val radius = CornerRadius(w / 2f, w / 2f)

            drawRoundRect(
                color = TrackGrey,
                size = Size(w, h),
                cornerRadius = radius
            )

            val fillHeight = h * band.level
            val top = h - fillHeight

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(PurpleMid, PurpleDark),
                    startY = top,
                    endY = h
                ),
                topLeft = Offset(0f, top),
                size = Size(w, fillHeight),
                cornerRadius = radius
            )

            drawFlowerThumb(
                center = Offset(w / 2f, top),
                radius = w * 0.62f
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = band.freq,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

/* ----------------------------------------------------------------------------
 * Flower / gear thumb of the vertical slider
 * ------------------------------------------------------------------------- */
private fun DrawScope.drawFlowerThumb(center: Offset, radius: Float) {
    val petals = 8
    val petalRadius = radius * 0.40f
    val distance = radius * 0.60f

    for (i in 0 until petals) {
        val angle = Math.toRadians(i * 360.0 / petals)
        val px = center.x + (cos(angle) * distance).toFloat()
        val py = center.y + (sin(angle) * distance).toFloat()
        drawCircle(color = Color.White, radius = petalRadius, center = Offset(px, py))
    }

    drawCircle(color = Color.White, radius = radius * 0.62f, center = center)
    drawCircle(color = Color(0xFF6E3382), radius = radius * 0.20f, center = center)
}

/* ----------------------------------------------------------------------------
 * Bottom effects cards
 * ------------------------------------------------------------------------- */
@Composable
private fun EffectsRow() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(mockEffects) { effect ->
            EffectCard(effect = effect)
        }
    }
}

@Composable
private fun EffectCard(effect: Effect) {
    var checked by remember { mutableStateOf(effect.enabled) }

    Box(
        modifier = Modifier
            .width(152.dp)
            .height(200.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(CardSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp)
            ) {
                if (effect.decorated) {
                    Canvas(
                        modifier = Modifier
                            .width(16.dp)
                            .fillMaxHeight()
                            .align(Alignment.CenterStart)
                    ) {
                        drawSquiggleDecoration()
                    }
                }

                ProgressRing(
                    percent = effect.percent,
                    size = 88.dp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            MiniToggle(
                checked = checked,
                onCheckedChange = { checked = it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = effect.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun ProgressRing(
    percent: Int,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 3.dp.toPx()
            val inset = strokeWidth / 2f + 1.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val arcTopLeft = Offset(inset, inset)

            drawArc(
                color = Color(0xFFE7E1EF),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            if (percent > 0) {
                drawArc(
                    color = PurpleDeep,
                    startAngle = -90f,
                    sweepAngle = 360f * percent / 100f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            } else {
                val r = arcSize.width / 2f
                val cx = inset + r
                val cy = inset + r
                drawCircle(
                    color = Color(0xFF7B6E86),
                    radius = 4.dp.toPx(),
                    center = Offset(cx - r, cy + r * 0.35f)
                )
            }
        }

        Text(
            text = "$percent%",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}

@Composable
private fun MiniToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (checked) PurpleDeep else ToggleOff)
            .clickable { onCheckedChange(!checked) }
            .padding(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .shadow(elevation = 2.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

/* ----------------------------------------------------------------------------
 * Decorative squiggle inside the "Bass Boost" card
 * ------------------------------------------------------------------------- */
private fun DrawScope.drawSquiggleDecoration() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val amplitude = w * 0.45f
    val startY = 2.dp.toPx()
    val segments = 4
    val segmentHeight = (h - startY - 10.dp.toPx()) / segments

    val path = Path()
    path.moveTo(cx, startY)

    var currentY = startY
    var side = 1f

    repeat(segments) {
        val controlX = cx + amplitude * side
        path.cubicTo(
            controlX, currentY + segmentHeight * 0.35f,
            controlX, currentY + segmentHeight * 0.65f,
            cx, currentY + segmentHeight
        )
        currentY += segmentHeight
        side = -side
    }

    drawPath(
        path = path,
        color = PurpleDeep,
        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
    )

    drawCircle(
        color = PurpleDeep,
        radius = 3.dp.toPx(),
        center = Offset(cx, currentY)
    )
}

/* ----------------------------------------------------------------------------
 * Small vector glyphs (Material-like, drawn with Canvas)
 * ------------------------------------------------------------------------- */
@Composable
private fun EqualizerGlyphIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val barWidth = size.width * 0.12f
        val gap = size.width * 0.10f
        val heights = listOf(0.42f, 0.78f, 1.0f, 0.62f)
        val totalWidth = heights.size * barWidth + (heights.size - 1) * gap
        var x = (size.width - totalWidth) / 2f

        heights.forEach { factor ->
            val barHeight = size.height * factor
            drawRoundRect(
                color = IconGrey,
                topLeft = Offset(x, (size.height - barHeight) / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
            x += barWidth + gap
        }
    }
}

@Composable
private fun MicGlyphIcon() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height

        val capsuleWidth = w * 0.34f
        val capsuleHeight = h * 0.52f

        drawRoundRect(
            color = Color.White,
            topLeft = Offset((w - capsuleWidth) / 2f, h * 0.06f),
            size = Size(capsuleWidth, capsuleHeight),
            cornerRadius = CornerRadius(capsuleWidth / 2f, capsuleWidth / 2f)
        )

        drawArc(
            color = Color.White,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.68f, h * 0.48f),
            style = Stroke(width = w * 0.10f, cap = StrokeCap.Round)
        )

        drawLine(
            color = Color.White,
            start = Offset(w / 2f, h * 0.72f),
            end = Offset(w / 2f, h * 0.90f),
            strokeWidth = w * 0.10f,
            cap = StrokeCap.Round
        )
    }
}

/* ----------------------------------------------------------------------------
 * Preview
 * ------------------------------------------------------------------------- */
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EqualizerScreenPreview() {
    MaterialTheme(colorScheme = lightColorScheme()) {
        EqualizerScreen()
    }
}
```

**3 点关键还原细节**

1. **竖向滑条用 Canvas 手绘而非 Slider**：轨道是 22dp 宽的整圆角 `drawRoundRect`（`CornerRadius(w/2, w/2)`），紫色部分按比例从底部向上覆盖并叠加 `verticalGradient(#8E52A6 → #62257A)` 渐变色；顶部的“齿轮/花瓣”滑块由 8 个小圆 + 中心大圆组成，中心再点一个深紫圆点，还原设计图里那种花形拇指。

2. **色彩与层级分区**：顶栏专用淡紫 `#EFE9F7` 并使用 `statusBarsPadding()`；主均衡器卡片用 `#F3EFF9 → #EDE6F6` 竖向渐变 + 30dp 圆角；底部三个效果卡用更亮的 `#FBF8FD`，形成从“背景 → 卡片 → 卡内控件”的三层明度递进，和原图的低对比紫灰体系一致。

3. **装饰元素全部矢量绘制**：Bass Boost 卡左侧的 S 形波浪用三次贝塞尔 `Path.cubicTo` 分段绘制并收尾一个圆点；百分比环用 `drawArc`（-90° 起、圆头画笔）实现，0% 时改为在环左侧画一个小灰点表示归零位置；顶部两个图标（波形柱、麦克风）也用 Canvas 画，避免依赖 `material-icons-extended`。