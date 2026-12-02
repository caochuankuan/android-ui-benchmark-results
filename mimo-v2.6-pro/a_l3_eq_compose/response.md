```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---------- Palette ----------
private val Purple = Color(0xFF8B4BA6)
private val PurpleText = Color(0xFF7C3FA5)
private val TopBarBg = Color(0xFFEDE6F6)
private val CardBg = Color(0xFFF4ECFA)
private val SoftCardBg = Color(0xFFF7F1FB)
private val TrackBg = Color(0xFFE6E1E9)
private val BadgeBg = Color(0xFFEBD3F8)
private val PillBg = Color(0xFFE9D9F7)
private val ChipBorder = Color(0xFFE9E4EE)
private val Ink = Color(0xFF1B1B1F)
private val SubInk = Color(0xFF3C3C3C)
private val BackCircle = Color(0xFF2E2B31)
private val SoundBox = Color(0xFFDCC8EF)
private val SoundIconColor = Color(0xFF3D2B4D)
private val InactiveDot = Color(0xFFDCD5E1)
private val ToggleOffTrack = Color(0xFFEDE8EF)
private val ToggleOffKnob = Color(0xFF4F4F4F)
private val DialTrack = Color(0xFFE7DFEE)

// ---------- Mock data ----------
private data class Band(val gain: String, val label: String, val level: Float)

private data class Feature(val title: String, val percent: String, val enabled: Boolean, val wave: Boolean)

private val Presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "DANCE", "VOCAL")
private val SelectedPreset = 2

private val Bands = listOf(
    Band("-1", "31Hz", 0.44f),
    Band("+2", "62Hz", 0.66f),
    Band("+4", "125Hz", 0.79f),
    Band("+5", "250Hz", 0.88f),
    Band("+5", "500Hz", 0.86f)
)

private val Features = listOf(
    Feature("Bass Boost", "29%", true, true),
    Feature("Virtualizer", "0%", false, false),
    Feature("Loudness", "0%", false, false),
    Feature("Reverb", "0%", false, false)
)

// ---------- Screen ----------
@Composable
fun EqualizerScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopBar()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            PresetRow(selectedIndex = SelectedPreset)
            EqualizerCard()
            Spacer(Modifier.height(16.dp))
            FeatureCards()
            Spacer(Modifier.height(16.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

// ---------- Top bar ----------
@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(BackCircle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = "Equalizer",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(SoundBox),
            contentAlignment = Alignment.Center
        ) {
            SoundBarsIcon(
                modifier = Modifier.size(18.dp),
                color = SoundIconColor
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Purple),
            contentAlignment = Alignment.Center
        ) {
            PowerIcon(
                modifier = Modifier.size(18.dp),
                color = Color.White
            )
        }
    }
}

@Composable
private fun SoundBarsIcon(modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val count = 4
        val gap = size.width * 0.16f
        val barWidth = (size.width - gap * (count - 1)) / count
        val heights = listOf(0.45f, 0.85f, 1f, 0.60f)
        heights.forEachIndexed { index, h ->
            val barHeight = size.height * h
            drawRoundRect(
                color = color,
                topLeft = Offset(index * (barWidth + gap), (size.height - barHeight) / 2f),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f)
            )
        }
    }
}

@Composable
private fun PowerIcon(modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val stroke = size.minDimension * 0.16f
        val radius = size.minDimension / 2f - stroke / 2f
        drawArc(
            color = color,
            startAngle = -60f,
            sweepAngle = 300f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawLine(
            color = color,
            start = Offset(center.x, center.y - radius + stroke / 2f),
            end = Offset(center.x, center.y - radius * 0.05f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

// ---------- Preset chips ----------
@Composable
private fun PresetRow(selectedIndex: Int) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(Presets) { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) Purple else Color.White)
                    .then(
                        if (selected) Modifier
                        else Modifier.border(1.dp, ChipBorder, RoundedCornerShape(50))
                    )
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp,
                    color = if (selected) Color.White else Ink
                )
            }
        }
    }
}

// ---------- Equalizer card ----------
@Composable
private fun EqualizerCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(CardBg)
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(PillBg)
                    .padding(horizontal = 22.dp, vertical = 6.dp)
            ) {
                Text(
                    text = Presets[SelectedPreset],
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = PurpleText
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Bands.forEach { band -> BandColumn(band) }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Purple)
                )
                Box(
                    Modifier
                        .align(Alignment.CenterVertically)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(InactiveDot)
                )
            }
        }
    }
}

@Composable
private fun BandColumn(band: Band) {
    Column(
        modifier = Modifier.width(44.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(22.dp)
                .clip(RoundedCornerShape(50))
                .background(BadgeBg)
                .padding(horizontal = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = band.gain,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Purple
            )
        }
        Spacer(Modifier.height(10.dp))
        val trackHeight = 168.dp
        val knobSize = 24.dp
        val fillHeight = trackHeight * band.level
        Box(
            modifier = Modifier
                .width(30.dp)
                .height(trackHeight)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(50))
                    .background(TrackBg)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(fillHeight)
                    .clip(RoundedCornerShape(50))
                    .background(Purple)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = knobSize / 2f - fillHeight)
                    .size(knobSize)
            ) {
                GearKnob()
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = band.label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = SubInk
        )
    }
}

@Composable
private fun GearKnob() {
    Canvas(Modifier.fillMaxSize()) {
        val radius = size.minDimension / 2f
        val orbit = radius * 0.60f
        val petal = radius * 0.36f
        for (