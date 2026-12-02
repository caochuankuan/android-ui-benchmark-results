```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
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

private val PageBackground = Color(0xFFFCF9FC)
private val PanelBackground = Color(0xFFF9F2F9)
private val HeaderStart = Color(0xFFF7EDF7)
private val HeaderEnd = Color(0xFFEEDDED)
private val PrimaryPurple = Color(0xFF85428F)
private val DeepPurple = Color(0xFF783683)
private val PalePurple = Color(0xFFF1E3F3)
private val BubblePink = Color(0xFFF5D9F4)
private val TrackColor = Color(0xFFE9E0E9)
private val ArcColor = Color(0xFFE9E3E9)
private val TextColor = Color(0xFF1E1920)
private val MutedText = Color(0xFF49424A)
private val KnobDark = Color(0xFF504A52)
private val ToggleBorder = Color(0xFF8A828B)

@Immutable
private data class EqualizerBand(
    val gain: String,
    val frequency: String,
    val progress: Float
)

@Immutable
private data class EffectSetting(
    val name: String,
    val percentage: Int,
    val enabled: Boolean,
    val decorativeWave: Boolean = false
)

private val mockBands = listOf(
    EqualizerBand("-1", "31Hz", 0.57f),
    EqualizerBand("+2", "62Hz", 0.65f),
    EqualizerBand("+4", "125Hz", 0.74f),
    EqualizerBand("+5", "250Hz", 0.72f),
    EqualizerBand("+5", "500Hz", 0.73f)
)

private val mockEffects = listOf(
    EffectSetting("Bass Boost", 29, true, decorativeWave = true),
    EffectSetting("Virtualizer", 0, false),
    EffectSetting("Loudness", 0, false)
)

@Composable
fun EqualizerReplicaPage(modifier: Modifier = Modifier) {
    var selectedPreset by remember { mutableStateOf("POP") }
    val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ")

    Surface(
        modifier = modifier.fillMaxSize(),
        color = PageBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            TopBar()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                PresetTabs(
                    presets = presets,
                    selectedPreset = selectedPreset,
                    onPresetSelected = { selectedPreset = it }
                )

                EqualizerPanel(
                    selectedPreset = selectedPreset,
                    bands = mockBands
                )

                Spacer(modifier = Modifier.height(10.dp))

                EffectsRow(effects = mockEffects)

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun TopBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(HeaderStart, HeaderEnd)
                )
            )
            .statusBarsPadding()
            .height(50.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .shadow(
                        elevation = 2.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.10f),
                        spotColor = Color.Black.copy(alpha = 0.10f)
                    )
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.72f))
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(21.dp),
                    tint = TextColor
                )
            }

            Text(
                text = "Equalizer",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 13.dp),
                color = TextColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.58f)),
                contentAlignment = Alignment.Center
            ) {
                EqualizerGlyph(
                    modifier = Modifier.size(19.dp),
                    color = TextColor
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .shadow(
                        elevation = 3.dp,
                        shape = CircleShape,
                        ambientColor = DeepPurple.copy(alpha = 0.20f),
                        spotColor = DeepPurple.copy(alpha = 0.20f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF96529E), DeepPurple)
                        )
                    )
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                PowerGlyph(
                    modifier = Modifier.size(19.dp),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun PresetTabs(
    presets: List<String>,
    selectedPreset: String,
    onPresetSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 5.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        presets.forEach { preset ->
            val selected = preset == selectedPreset

            Box(
                modifier = Modifier
                    .height(38.dp)
                    .widthIn(min = if (preset == "HIP HOP") 78.dp else 61.dp)
                    .shadow(
                        elevation = if (selected) 2.dp else 1.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color.Black.copy(alpha = 0.06f),
                        spotColor = Color.Black.copy(alpha = 0.06f)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(
                                listOf(Color(0xFF8B4795), Color(0xFF914B9A))
                            )
                        } else {
                            Brush.horizontalGradient(
                                listOf(Color.White, Color(0xFFFFFDFF))
                            )
                        }
                    )
                    .clickable { onPresetSelected(preset) }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset,
                    color = if (selected) Color.White else TextColor,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    letterSpacing = 0.sp
                )
            }
        }
    }
}

@Composable
private fun EqualizerPanel(
    selectedPreset: String,
    bands: List<EqualizerBand>
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 15.dp)
            .fillMaxWidth()
            .height(304.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(PanelBackground)
            .padding(top = 15.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(31.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(PalePurple)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = selectedPreset,
                color = TextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            bands.forEach { band ->
                EqualizerBandControl(band = band)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(PrimaryPurple)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8DFE8))
            )
        }
    }
}

@Composable
private fun EqualizerBandControl(band: EqualizerBand) {
    Column(
        modifier = Modifier.width(44.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(BubblePink),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = band.gain,
                color = DeepPurple,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
        }

        Spacer(modifier = Modifier.height(7.dp))

        VerticalLevelBar(
            progress = band.progress,
            modifier = Modifier
                .width(31.dp)
                .height(154.dp)
        )

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = band.frequency,
            color = MutedText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            letterSpacing = 0.sp
        )
    }
}

@Composable
private fun VerticalLevelBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val clampedProgress = progress.coerceIn(0f, 1f)
        val cornerRadius = size.width / 2f
        val purpleTop = size.height * (1f - clampedProgress)

        drawRoundRect(
            color = TrackColor,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                cornerRadius,
                cornerRadius
            )
        )

        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF8D4897), DeepPurple),
                startY = purpleTop,
                endY = size.height
            ),
            topLeft = Offset(0f, purpleTop),
            size = Size(size.width, size.height - purpleTop),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                cornerRadius,
                cornerRadius
            )
        )

        val badgeRadius = size.width * 0.34f
        val badgeCenter = Offset(
            x = size.width / 2f,
            y = (purpleTop + badgeRadius * 0.78f)
                .coerceIn(badgeRadius + 2f, size.height - badgeRadius - 2f)
        )

        drawCircle(
            color = Color(0xFFFAF8FA),
            radius = badgeRadius,
            center = badgeCenter
        )

        drawRosette(
            center = badgeCenter,
            outerRadius = badgeRadius * 0.84f,
            innerRadius = badgeRadius * 0.69f,
            points = 10,
            color = Color.White
        )
    }
}

private fun DrawScope.drawRosette(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    points: Int,
    color: Color
) {
    val path = Path()
    val vertexCount = points * 2

    repeat(vertexCount) { index ->
        val angle = -PI / 2.0 + index * PI / points
        val radius = if (index % 2 == 0) outerRadius else innerRadius
        val point = Offset(
            x = center.x + cos(angle).toFloat() * radius,
            y = center.y + sin(angle).toFloat() * radius
        )

        if (index == 0) {
            path.moveTo(point.x, point.y)
        } else {
            path.lineTo(point.x, point.y)
        }
    }

    path.close()
    drawPath(path = path, color = color)
}

@Composable
private fun EffectsRow(effects: List<EffectSetting>) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(effects) { effect ->
            EffectCard(effect = effect)
        }
    }
}

@Composable
private fun EffectCard(effect: EffectSetting) {
    Column(
        modifier = Modifier
            .width(114.dp)
            .height(164.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFCF8FC))
            .padding(top = 8.dp, bottom = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(91.dp),
            contentAlignment = Alignment.Center
        ) {
            EffectGauge(
                percentage = effect.percentage,
                decorativeWave = effect.decorativeWave,
                modifier = Modifier.size(91.dp)
            )

            Text(
                text = "${effect.percentage}%",
                modifier = Modifier.padding(top = 4.dp),
                color = TextColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp
            )
        }

        Spacer(modifier = Modifier.height(5.dp))

        ToggleSwitch(
            checked = effect.enabled,
            modifier = Modifier
                .width(32.dp)
                .height(20.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = effect.name,
            color = TextColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            letterSpacing = 0.sp
        )
    }
}

@Composable
private fun EffectGauge(
    percentage: Int,
    decorativeWave: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.5.dp.toPx()
        val inset = strokeWidth / 2f + 2.dp.toPx()
        val gaugeRect = Rect(
            left = inset,
            top = inset,
            right = size.width - inset,
            bottom = size.height - inset
        )

        drawArc(
            color = ArcColor,
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = gaugeRect.topLeft,
            size = gaugeRect.size,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round
            )
        )

        if (decorativeWave) {
            drawWavyAccent(
                color = PrimaryPurple,
                strokeWidth = 3.dp.toPx()
            )
        } else {
            val angleDegrees = 135f + 270f * (percentage.coerceIn(0, 100) / 100f)
            val angleRadians = Math.toRadians(angleDegrees.toDouble())
            val radius = min(gaugeRect.width, gaugeRect.height) / 2f
            val center = gaugeRect.center
            val knobCenter = Offset(
                x = center.x + cos(angleRadians).toFloat() * radius,
                y = center.y + sin(angleRadians).toFloat() * radius
            )

            drawCircle(
                color = KnobDark,
                radius = 6.5.dp.toPx(),
                center = knobCenter
            )
        }
    }
}

private fun DrawScope.drawWavyAccent(
    color: Color,
    strokeWidth: Float
) {
    val path = Path()
    val x = size.width * 0.16f
    val top = size.height * 0.15f
    val step = size.height * 0.085f

    path.moveTo(x + 7.dp.toPx(), top)
    path.cubicTo(
        x - 1.dp.toPx(), top,
        x - 1.dp.toPx(), top + step,
        x + 3.dp.toPx(), top + step
    )
    path.cubicTo(
        x + 8.dp.toPx(), top + step,
        x + 8.dp.toPx(), top + step * 2f,
        x + 2.dp.toPx(), top + step * 2f
    )
    path.cubicTo(
        x - 4.dp.toPx(), top + step * 2f,
        x - 4.dp.toPx(), top + step * 3f,
        x + 2.dp.toPx(), top + step * 3f
    )
    path.cubicTo(
        x + 8.dp.toPx(), top + step * 3f,
        x + 8.dp.toPx(), top + step * 4f,
        x + 2.dp.toPx(), top + step * 4f
    )
    path.cubicTo(
        x - 4.dp.toPx(), top + step * 4f,
        x - 4.dp.toPx(), top + step * 5f,
        x + 3.dp.toPx(), top + step * 5f
    )
    path.cubicTo(
        x + 8.dp.toPx(), top + step * 5f,
        x + 7.dp.toPx(), top + step * 6f,
        x + 8.dp.toPx(), top + step * 6f
    )

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round
        )
    )
}

@Composable
private fun ToggleSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (checked) PrimaryPurple else Color(0xFFEDE8ED)
    val thumbColor = if (checked) Color.White else Color(0xFF888087)

    Box(
        modifier = modifier
            .then(
                if (checked) {
                    Modifier.background(backgroundColor, RoundedCornerShape(50))
                } else {
                    Modifier
                        .background(backgroundColor, RoundedCornerShape(50))
                        .border(1.dp, ToggleBorder, RoundedCornerShape(50))
                }
            )
            .clickable(
                onClick = { }
            )
            .padding(3.dp)
            .role(Role.Switch),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .shadow(
                    elevation = 1.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.15f),
                    spotColor = Color.Black.copy(alpha = 0.15f)
                )
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

private fun Modifier.role(role: Role): Modifier = semantics {
    this.role = role
}

@Composable
private fun EqualizerGlyph(
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val barWidth = 1.6.dp.toPx()
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val gap = size.width * 0.17f
        val heights = listOf(0.35f, 0.70f, 1f, 0.70f, 0.35f)

        heights.forEachIndexed { index, heightFactor ->
            val x = centerX + (index - 2) * gap
            val barHeight = size.height * 0.72f * heightFactor

            drawLine(
                color = color,
                start = Offset(x, centerY - barHeight / 2f),
                end = Offset(x, centerY + barHeight / 2f),
                strokeWidth = barWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PowerGlyph(
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        val inset = 2.5.dp.toPx()

        drawArc(
            color = color,
            startAngle = -43f,
            sweepAngle = 266f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(
                width = size.width - inset * 2f,
                height = size.height - inset * 2f
            ),
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round
            )
        )

        drawLine(
            color = color,
            start = Offset(size.width / 2f, 1.5.dp.toPx()),
            end = Offset(size.width / 2f, size.height * 0.49f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Preview(
    name = "Equalizer Replica",
    showBackground = true,
    showSystemUi = true,
    widthDp = 341,
    heightDp = 581
)
@Composable
private fun EqualizerReplicaPreview() {
    MaterialTheme {
        EqualizerReplicaPage()
    }
}
```

1. 顶栏使用浅粉横向渐变、圆形返回/均衡器/电源按钮，并通过 `statusBarsPadding()` 与 `navigationBarsPadding()` 处理系统安全区。
2. 预设标签、均衡器面板及效果卡片按原图尺寸构建；横向内容支持滚动，页面整体支持纵向滚动，窄屏下保留原图右侧裁切式布局。
3. 五段竖向滑杆、齿形旋钮、圆弧仪表、波形装饰、电源及均衡器图标均由 `Canvas` 精确绘制，主色采用 `#85428F`、轨道色 `#E9E0E9`、面板色 `#F9F2F9`。