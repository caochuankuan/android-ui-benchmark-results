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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val ScreenBackground = Color(0xFFF6EFF7)
private val PanelBackground = Color(0xFFEDE4F0)
private val HeaderBackground = Color(0xFFFBF6FD)
private val ChipBackground = Color(0xFFF9F4FB)
private val Purple = Color(0xFF773B7C)
private val PurpleDark = Color(0xFF703676)
private val Track = Color(0xFFDED4E1)
private val Dot = Color(0xFF6A606B)
private val TextDark = Color(0xFF101010)

private data class EqualizerBand(
    val frequency: String,
    val value: Int,
    val progress: Float
)

private data class EffectControl(
    val title: String,
    val percentage: Int,
    val progress: Float,
    val enabled: Boolean
)

private val mockBands = listOf(
    EqualizerBand("31Hz", -1, 0.48f),
    EqualizerBand("62Hz", 2, 0.62f),
    EqualizerBand("125Hz", 4, 0.75f),
    EqualizerBand("250Hz", 5, 0.83f),
    EqualizerBand("500Hz", 5, 0.87f)
)

private val mockEffects = listOf(
    EffectControl("Bass Boost", 29, 0.29f, true),
    EffectControl("Virtualizer", 0, 0.04f, false),
    EffectControl("Loudness", 0, 0.04f, false)
)

@Composable
fun EqualizerScreen() {
    var selectedPreset by remember { mutableIntStateOf(2) }
    var selectedBand by remember { mutableIntStateOf(0) }
    var effectValues by remember {
        mutableIntStateOf(
            mockEffects.fold(0) { sum, effect ->
                sum + effect.percentage * 1000 + if (effect.enabled) 1 else 0
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ScreenBackground
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            EqualizerHeader()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ")
                presets.forEachIndexed { index, preset ->
                    PresetChip(
                        text = preset,
                        selected = selectedPreset == index,
                        onClick = { selectedPreset = index }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EqualizerPanel(
                    bands = mockBands,
                    selectedBand = selectedBand,
                    onBandSelected = { selectedBand = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mockEffects.forEachIndexed { index, effect ->
                        EffectCard(
                            modifier = Modifier.weight(1f),
                            effect = effect,
                            value = decodeEffectValue(effectValues, index),
                            onValueChanged = { newValue ->
                                effectValues = updateEffectValue(
                                    values = effectValues,
                                    index = index,
                                    percentage = newValue,
                                    enabled = effect.enabled
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EqualizerHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(HeaderBackground)
            .padding(start = 15.dp, end = 9.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {},
            modifier = Modifier.size(39.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowLeft,
                contentDescription = "返回",
                tint = Color(0xFF242124),
                modifier = Modifier.size(29.dp)
            )
        }

        Text(
            text = "Equalizer",
            style = TextStyle(
                color = TextDark,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            ),
            modifier = Modifier
                .weight(1f)
                .padding(start = 3.dp)
        )

        IconButton(
            onClick = {},
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Equalizer,
                contentDescription = "均衡器状态",
                tint = Color(0xFF494249),
                modifier = Modifier.size(24.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(39.dp)
                .clip(CircleShape)
                .background(Purple),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PowerSettingsNew,
                contentDescription = "电源",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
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
            .height(39.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Purple else ChipBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 17.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = TextStyle(
                color = if (selected) Color.White else Color(0xFF171117),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif
            )
        )
    }
}

@Composable
private fun EqualizerPanel(
    bands: List<EqualizerBand>,
    selectedBand: Int,
    onBandSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(305.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(PanelBackground)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 13.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFE3D6E8))
                .padding(horizontal = 23.dp, vertical = 8.dp)
        ) {
            Text(
                text = "POP",
                style = TextStyle(
                    color = TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 54.dp, start = 18.dp, end = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            bands.forEachIndexed { index, band ->
                BandControl(
                    band = band,
                    selected = selectedBand == index,
                    onClick = { onBandSelected(index) }
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Purple)
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFC5B8CA))
            )
        }
    }
}

@Composable
private fun BandControl(
    band: EqualizerBand,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(46.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(31.dp)
                .clip(CircleShape)
                .background(
                    if (selected) Color(0xFFE7C9EC)
                    else Color(0xFFEEDAF3)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = formatSignedValue(band.value),
                style = TextStyle(
                    color = Purple,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .width(34.dp)
                .height(152.dp)
        ) {
            val trackWidth = 34.dp.toPx()
            val trackLeft = (size.width - trackWidth) / 2f
            val trackTop = 0f
            val trackBottom = size.height
            val cornerRadius = 16.dp.toPx()

            drawRoundRect(
                color = Track,
                topLeft = Offset(trackLeft, trackTop),
                size = Size(trackWidth, trackBottom - trackTop),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius)
            )

            val activeHeight = size.height * band.progress
            drawRoundRect(
                color = PurpleDark,
                topLeft = Offset(trackLeft, size.height - activeHeight),
                size = Size(trackWidth, activeHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius)
            )

            val knobRadius = 8.2.dp.toPx()
            val knobCenter = Offset(size.width / 2f, size.height - activeHeight)
            drawCircle(
                color = Color(0xFFE1CCE5),
                radius = knobRadius + 1.4.dp.toPx(),
                center = knobCenter
            )
            drawCircle(
                color = PurpleDark,
                radius = knobRadius,
                center = knobCenter
            )

            val teeth = 8
            for (index in 0 until teeth) {
                val angle = (Math.PI * 2 * index / teeth).toFloat()
                val centerX = knobCenter.x + cos(angle) * 3.8.dp.toPx()
                val centerY = knobCenter.y + sin(angle) * 3.8.dp.toPx()
                drawCircle(
                    color = Color(0xFFE7D5EB),
                    radius = 1.25.dp.toPx(),
                    center = Offset(centerX, centerY)
                )
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = band.frequency,
            style = TextStyle(
                color = Color(0xFF211A22),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif
            )
        )
    }
}

@Composable
private fun EffectCard(
    modifier: Modifier,
    effect: EffectControl,
    value: Int,
    onValueChanged: (Int) -> Unit
) {
    Box(
        modifier = modifier
            .height(167.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Color(0xFFF0E8F3))
    ) {
        Canvas(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .size(88.dp)
        ) {
            val stroke = 4.dp.toPx()
            val arcRect = androidx.compose.ui.geometry.Rect(
                left = stroke / 2f,
                top = stroke / 2f,
                right = size.width - stroke / 2f,
                bottom = size.height - stroke / 2f
            )

            drawArc(
                color = Color(0xFFDED4E2),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(arcRect.left, arcRect.top),
                size = Size(arcRect.width, arcRect.height),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            val normalized = (value.coerceIn(0, 100) / 100f)
            drawArc(
                color = Color(0xFF8B8390),
                startAngle = -90f,
                sweepAngle = 360f * normalized,
                useCenter = false,
                topLeft = Offset(arcRect.left, arcRect.top),
                size = Size(arcRect.width, arcRect.height),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            val knobAngle = Math.toRadians((-90 + 360 * normalized).toDouble())
            val knobRadius = 44.dp.toPx()
            val knobCenter = Offset(
                x = size.width / 2f + cos(knobAngle).toFloat() * knobRadius,
                y = size.height / 2f + sin(knobAngle).toFloat() * knobRadius
            )
            drawCircle(
                color = Dot,
                radius = 7.dp.toPx(),
                center = knobCenter
            )
        }

        if (effect.title == "Bass Boost") {
            BassBoostWave(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 27.dp, top = 44.dp)
                    .size(width = 25.dp, height = 65.dp)
            )
        }

        Text(
            text = "$value%",
            style = TextStyle(
                color = Color(0xFF151115),
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp)
        )

        EffectToggle(
            enabled = effect.enabled,
            onClick = {
                onValueChanged(if (effect.enabled) 0 else 29)
            },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 50.dp)
        )

        Text(
            text = effect.title,
            style = TextStyle(
                color = Color(0xFF211A22),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif
            ),
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 11.dp)
        )
    }
}

@Composable
private fun BassBoostWave(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val path = Path()
        val points = listOf(
            0.00f to 0.06f,
            0.18f to 0.00f,
            0.25f to 0.14f,
            0.33f to 0.04f,
            0.40f to 0.20f,
            0.48f to 0.08f,
            0.56f to 0.25f,
            0.65f to 0.10f,
            0.72f to 0.30f,
            0.80f to 0.17f,
            0.88f to 0.43f,
            0.95f to 0.55f,
            1.00f to 0.72f
        )

        points.forEachIndexed { index, point ->
            val x = size.width * point.first
            val y = size.height * point.second
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = Purple,
            style = Stroke(width = 3.7.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun EffectToggle(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(45.dp)
            .height(25.dp)
            .clip(CircleShape)
            .background(if (enabled) Purple else Color(0xFFD7CFDB))
            .clickable(onClick = onClick)
            .padding(3.dp),
        contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(19.dp)
                .clip(CircleShape)
                .background(Color(0xFFE9E1EC))
                .shadow(
                    elevation = 1.dp,
                    shape = CircleShape,
                    clip = false
                )
        )
    }
}

private fun formatSignedValue(value: Int): String {
    return if (value > 0) "+$value" else value.toString()
}

private fun decodeEffectValue(values: Int, index: Int): Int {
    val shift = index * 12
    return (values shr shift) and 0x7FF
}

private fun updateEffectValue(
    values: Int,
    index: Int,
    percentage: Int,
    enabled: Boolean
): Int {
    val shift = index * 12
    val encoded = (percentage.coerceIn(0, 100) shl 1) or (if (enabled) 1 else 0)
    return values and (0x7FF shl shift).inv() or (encoded shl shift)
}

@Preview(
    name = "Equalizer",
    showBackground = true,
    showSystemUi = true,
    widthDp = 360,
    heightDp = 600
)
@Composable
private fun EqualizerPreview() {
    MaterialTheme {
        EqualizerScreen()
    }
}
```