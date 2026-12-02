```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val Page = Color(0xFFFBF8FC)
private val PageBottom = Color(0xFFFAF6FB)
private val Header = Color(0xFFEDE4EE)
private val Surface = Color(0xFFF4EEF6)
private val White = Color(0xFFFFFCFF)
private val Ink = Color(0xFF19141A)
private val SecondaryInk = Color(0xFF3E3740)
private val Plum = Color(0xFF75417E)
private val Lavender = Color(0xFFE8D9EC)
private val Pink = Color(0xFFF5D7F8)
private val Track = Color(0xFFE6DDE8)
private val Outline = Color(0xFF817681)

private val Colors = lightColorScheme(
    primary = Plum,
    onPrimary = White,
    background = Page,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink
)

private val Frequencies = listOf(
    "31Hz", "62Hz", "125Hz", "250Hz", "500Hz",
    "1kHz", "2kHz", "4kHz", "8kHz", "16kHz"
)

private data class Preset(val name: String, val gains: List<Int>)

private val Presets = listOf(
    Preset("FLAT", listOf(0, 0, 0, 0, 0, 0, 0, 0, 0, 0)),
    Preset("ROCK", listOf(5, 4, 2, -1, -2, 0, 2, 4, 5, 5)),
    Preset("POP", listOf(-1, 2, 4, 5, 5, 3, 1, 0, -1, -2)),
    Preset("HIP HOP", listOf(6, 5, 3, 1, -1, -1, 2, 1, 3, 4)),
    Preset("JAZZ", listOf(3, 2, 1, 2, -1, -1, 0, 1, 2, 3))
)

private data class Effect(
    val title: String,
    val level: Int,
    val initiallyOn: Boolean
)

private val Effects = listOf(
    Effect("Bass Boost", 29, true),
    Effect("Virtualizer", 35, false),
    Effect("Loudness", 40, false)
)

@Composable
fun EqualizerScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    var powered by rememberSaveable { mutableStateOf(true) }
    var selectedPreset by rememberSaveable { mutableStateOf(2) }
    var presetRevision by rememberSaveable { mutableStateOf(0) }
    val pageCount = Frequencies.size / 5
    val pager = rememberPagerState(pageCount = { pageCount })
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = Colors) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Page, PageBottom)))
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            EqualizerHeader(
                powered = powered,
                onBack = onBack,
                onPower = { powered = !powered },
                onBands = {
                    scope.launch {
                        pager.animateScrollToPage((pager.currentPage + 1) % pageCount)
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                PresetStrip(selectedPreset) { index ->
                    selectedPreset = index
                    presetRevision += 1
                    scope.launch { pager.scrollToPage(0) }
                }

                Spacer(Modifier.height(2.dp))

                Column(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth()
                        .height(304.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Surface)
                        .padding(top = 15.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .height(31.dp)
                            .clip(CircleShape)
                            .background(Lavender)
                            .padding(horizontal = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EqualizerText(Presets[selectedPreset].name, 14, FontWeight.Bold)
                    }

                    Spacer(Modifier.height(11.dp))

                    HorizontalPager(
                        state = pager,
                        modifier = Modifier.fillMaxWidth().height(210.dp),
                        beyondViewportPageCount = 1,
                        verticalAlignment = Alignment.Top
                    ) { page ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                        ) {
                            repeat(5) { column ->
                                val band = page * 5 + column
                                FrequencyBand(
                                    frequency = Frequencies[band],
                                    initialGain = Presets[selectedPreset].gains[band],
                                    presetRevision = presetRevision,
                                    powered = powered,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(13.dp))

                    Row(
                        modifier = Modifier.height(9.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pageCount) { page ->
                            val current = page == pager.currentPage
                            Box(
                                Modifier
                                    .size(if (current) 8.dp else 7.dp)
                                    .background(if (current) Plum else Track, CircleShape)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    items(Effects, key = { it.title }) { effect ->
                        EffectCard(effect = effect, powered = powered)
                    }
                }

                Spacer(Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun EqualizerHeader(
    powered: Boolean,
    onBack: () -> Unit,
    onPower: () -> Unit,
    onBands: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .background(Header)
            .padding(start = 11.dp, end = 11.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderButton("返回", White.copy(alpha = 0.57f), onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
                tint = Ink
            )
        }

        Spacer(Modifier.width(11.dp))
        Box(Modifier.weight(1f)) {
            EqualizerText("Equalizer", 18, FontWeight.Bold)
        }

        HeaderButton("切换频段页", White.copy(alpha = 0.57f), onBands) {
            Canvas(Modifier.size(18.dp)) {
                val lineLengths = listOf(4f, 8f, 14f, 8f, 4f)
                lineLengths.forEachIndexed { index, length ->
                    val x = center.x + ((index - 2) * 3f).dp.toPx()
                    val halfLength = length.dp.toPx() / 2f
                    drawLine(
                        color = Ink,
                        start = Offset(x, center.y - halfLength),
                        end = Offset(x, center.y + halfLength),
                        strokeWidth = 1.45.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        Spacer(Modifier.width(15.dp))

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (powered) Plum else Lavender)
                .toggleable(value = powered, role = Role.Switch, onValueChange = { onPower() })
                .semantics { contentDescription = "均衡器电源" },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(18.dp)) {
                val ink = if (powered) White else Plum
                val stroke = 1.45.dp.toPx()
                val inset = 2.5.dp.toPx()
                drawArc(
                    color = ink,
                    startAngle = -49f,
                    sweepAngle = 278f,
                    useCenter = false,
                    topLeft = Offset(inset, inset + 0.5.dp.toPx()),
                    size = Size(size.width - 2 * inset, size.height - 2 * inset),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawLine(
                    color = ink,
                    start = Offset(center.x, 2.dp.toPx()),
                    end = center,
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun HeaderButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun PresetStrip(
    selectedPreset: Int,
    onSelect: (Int) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().height(52.dp).selectableGroup(),
        contentPadding = PaddingValues(horizontal = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(Presets.size, key = { Presets[it].name }) { index ->
            val selected = index == selectedPreset
            val width = when (index) {
                0 -> 54.dp
                1 -> 62.dp
                2 -> 62.dp
                3 -> 78.dp
                else -> 62.dp
            }

            Box(
                modifier = Modifier
                    .size(width = width, height = 37.dp)
                    .clip(CircleShape)
                    .background(if (selected) Plum else White)
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = { onSelect(index) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                EqualizerText(
                    text = Presets[index].name,
                    size = 14,
                    weight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) White else Ink
                )
            }
        }
    }
}

@Composable
private fun FrequencyBand(
    frequency: String,
    initialGain: Int,
    presetRevision: Int,
    powered: Boolean,
    modifier: Modifier = Modifier
) {
    var gain by rememberSaveable(presetRevision) {
        mutableFloatStateOf(initialGain.toFloat())
    }
    val pixelsPerDb = with(LocalDensity.current) { 4.2.dp.toPx() }
    val drag = rememberDraggableState { delta ->
        gain = (gain - delta / pixelsPerDb).coerceIn(-15f, 14f)
    }
    val roundedGain = gain.roundToInt()
    val gainLabel = if (roundedGain > 0) "+$roundedGain" else "$roundedGain"

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(28.dp).background(Pink, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            EqualizerText(gainLabel, 10, FontWeight.Medium)
        }

        Spacer(Modifier.height(7.dp))

        Canvas(
            modifier = Modifier
                .size(width = 44.dp, height = 154.dp)
                .draggable(
                    state = drag,
                    orientation = Orientation.Vertical,
                    enabled = powered
                )
                .semantics {
                    contentDescription = frequency
                    stateDescription = "$gainLabel dB"
                    progressBarRangeInfo = ProgressBarRangeInfo(gain, -15f..14f, 28)
                    if (powered) {
                        setProgress { target ->
                            gain = target.coerceIn(-15f, 14f)
                            true
                        }
                    }
                }
        ) {
            val railWidth = 31.dp.toPx()
            val left = (size.width - railWidth) / 2f
            val ends = CornerRadius(railWidth / 2f, railWidth / 2f)
            val fillHeight = (93f + gain * 4.2f).dp.toPx()
                .coerceIn(railWidth, size.height)
            val fillTop = size.height - fillHeight
            val fillColor = if (powered) Plum else Outline

            drawRoundRect(
                color = Track,
                topLeft = Offset(left, 0f),
                size = Size(railWidth, size.height),
                cornerRadius = ends
            )
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(left, fillTop),
                size = Size(railWidth, fillHeight),
                cornerRadius = ends
            )

            val thumb = Offset(center.x, fillTop + railWidth / 2f)
            drawCircle(White, radius = 5.1.dp.toPx(), center = thumb)
            repeat(8) { petal ->
                val angle = (2.0 * PI * petal / 8.0).toFloat()
                val petalDistance = 4.7.dp.toPx()
                drawCircle(
                    color = White,
                    radius = 2.75.dp.toPx(),
                    center = thumb + Offset(
                        petalDistance * cos(angle),
                        petalDistance * sin(angle)
                    )
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Box(Modifier.height(15.dp), contentAlignment = Alignment.Center) {
            EqualizerText(frequency, 10, FontWeight.Medium, SecondaryInk)
        }
    }
}

@Composable
private fun EffectCard(effect: Effect, powered: Boolean) {
    var enabled by rememberSaveable { mutableStateOf(effect.initiallyOn) }
    val active = enabled && powered
    val percent = if (active) effect.level else 0

    Column(
        modifier = Modifier
            .size(width = 116.dp, height = 164.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(Surface)
            .padding(top = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(100.dp, 95.dp), contentAlignment = Alignment.Center) {
            EffectGauge(percent = percent, modifier = Modifier.fillMaxSize())
            EqualizerText("$percent%", 16, FontWeight.Medium)
        }

        Spacer(Modifier.height(4.dp))

        EffectSwitch(
            label = effect.title,
            checked = active,
            enabled = powered,
            onCheckedChange = { enabled = it }
        )

        Spacer(Modifier.height(12.dp))
        EqualizerText(effect.title, 14, FontWeight.Medium)
    }
}

@Composable
private fun EffectGauge(percent: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val radius = 43.dp.toPx()
        val arcCenter = Offset(size.width / 2f, 48.dp.toPx())
        val diameter = radius * 2f
        val startAngle = 135f
        val sweep = 270f
        val valueSweep = sweep * percent / 100f

        drawArc(
            color = Track,
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = arcCenter - Offset(radius, radius),
            size = Size(diameter, diameter),
            style = Stroke(width = 2.7.dp.toPx(), cap = StrokeCap.Round)
        )

        fun pointAt(angle: Float, distance: Float): Offset {
            val radians = angle * (PI.toFloat() / 180f)
            return arcCenter + Offset(distance * cos(radians), distance * sin(radians))
        }

        if (percent > 0) {
            val wave = Path()
            val samples = 80
            for (sample in 0..samples) {
                val fraction = sample.toFloat() / samples
                val angle = startAngle + valueSweep * fraction
                val waveOffset = 2.6.dp.toPx() *
                    sin(fraction * PI.toFloat() * 8f) *
                    sin(fraction * PI.toFloat())
                val point = pointAt(angle, radius + waveOffset)
                if (sample == 0) {
                    wave.moveTo(point.x, point.y)
                } else {
                    wave.lineTo(point.x, point.y)
                }
            }
            drawPath(
                path = wave,
                color = Plum,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        drawCircle(
            color = if (percent > 0) Plum else SecondaryInk,
            radius = 6.2.dp.toPx(),
            center = pointAt(startAngle + valueSweep, radius)
        )
    }
}

@Composable
private fun EffectSwitch(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 32.dp, height = 20.dp)
            .clip(CircleShape)
            .background(if (checked) Plum else Track)
            .border(1.dp, if (checked) Plum else Outline, CircleShape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            )
            .semantics { contentDescription = label }
            .padding(horizontal = 5.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            Modifier
                .size(if (checked) 13.dp else 9.dp)
                .background(if (checked) White else Outline, CircleShape)
        )
    }
}

@Composable
private fun EqualizerText(
    text: String,
    size: Int,
    weight: FontWeight = FontWeight.Normal,
    color: Color = Ink
) {
    Text(
        text = text,
        color = color,
        fontSize = size.sp,
        lineHeight = (size + 3).sp,
        fontWeight = weight,
        fontFamily = FontFamily.SansSerif,
        maxLines = 1,
        softWrap = false
    )
}

@Preview(
    name = "Equalizer · POP",
    showBackground = true,
    showSystemUi = true,
    widthDp = 334,
    heightDp = 630
)
@Composable
fun EqualizerPreview() {
    EqualizerScreen()
}
```

1. 以约 **334 dp** 的内容宽度还原比例。均衡器面板高 **304 dp**、圆角 **22 dp**，效果卡片宽 **116 dp**、间隔 **9 dp**，右侧卡片露出一部分并可横向滑动。
2. 主紫、面板和增益徽标分别采用 `#75417E`、`#F4EEF6`、`#F5D7F8`。这些色值根据截图估算，滑杆的花形滑块和 Bass Boost 的波浪圆弧均用 Canvas 绘制。
3. 预览默认显示 **POP**、五段增益和 **29% Bass Boost**。页面使用 `safeDrawing` 处理系统栏，预设、频段分页和开关均可操作，状态由本地 Mock 数据驱动。代码未在 Android Studio 中实机编译验证。