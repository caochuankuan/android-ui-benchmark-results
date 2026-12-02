```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------------------------------------------------------- Palette */

private val BgTop = Color(0xFFB6E0CE)
private val BgMid = Color(0xFFA8D7C6)
private val BgBottom = Color(0xFF9ACCB9)

private val DeepGreen = Color(0xFF0B5A45)
private val DeepGreenButton = Color(0xFF0A5540)
private val CoolBlue = Color(0xFFC7DAEF)

private val GlassCircle = Color(0x66FFFFFF)
private val GlassPill = Color(0x8CFFFFFF)
private val GlassBar = Color(0x8CFFFFFF)

private val ArtLabel = Color(0xFFE9F7F0)

/* ------------------------------------------------------------ Mock model */

private data class TrackInfo(
    val title: String,
    val artist: String,
    val elapsed: String,
    val duration: String,
    val quality: String,
    val progress: Float
)

private val mockTrack = TrackInfo(
    title = "Husn",
    artist = "Anuv Jain",
    elapsed = "00:04",
    duration = "03:37",
    quality = "HI-RES LOSSLESS",
    progress = 0.018f
)

/* ----------------------------------------------------------- Main screen */

@Composable
fun NowPlayingScreen(modifier: Modifier = Modifier) {
    var progress by remember { mutableStateOf(mockTrack.progress) }
    var isPlaying by remember { mutableStateOf(true) }
    var liked by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BgTop, BgMid, BgBottom)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(rememberScrollState())
        ) {
            /* ---------------- Top bar ---------------- */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp)
                    .height(44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleAction(
                    size = 40.dp,
                    background = GlassCircle,
                    icon = Icons.Filled.KeyboardArrowDown,
                    tint = DeepGreen,
                    iconSize = 22.dp
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    text = "Now Playing",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepGreen,
                    letterSpacing = 0.1.sp
                )
                Spacer(Modifier.weight(1f))
                CircleAction(
                    size = 40.dp,
                    background = GlassCircle,
                    icon = Icons.Filled.QueueMusic,
                    tint = DeepGreen,
                    iconSize = 19.dp
                )
                Spacer(Modifier.width(10.dp))
                CircleAction(
                    size = 40.dp,
                    background = GlassCircle,
                    icon = Icons.Filled.GraphicEq,
                    tint = DeepGreen,
                    iconSize = 19.dp
                )
            }

            Spacer(Modifier.height(12.dp))

            /* ---------------- Artwork ---------------- */
            AlbumArtwork(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .aspectRatio(1.02f)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(22.dp),
                        clip = false,
                        ambientColor = DeepGreen.copy(alpha = 0.35f),
                        spotColor = DeepGreen.copy(alpha = 0.45f)
                    )
            )

            Spacer(Modifier.height(18.dp))

            /* ---------------- Title row ---------------- */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mockTrack.title,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepGreen,
                        letterSpacing = (-0.6).sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = mockTrack.artist,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeepGreen.copy(alpha = 0.62f),
                        letterSpacing = 0.2.sp
                    )
                }
                CircleAction(
                    size = 44.dp,
                    background = CoolBlue,
                    icon = Icons.Outlined.Lyrics,
                    tint = DeepGreen,
                    iconSize = 21.dp
                )
                Spacer(Modifier.width(10.dp))
                CircleAction(
                    size = 44.dp,
                    background = GlassCircle,
                    icon = Icons.Filled.MoreVert,
                    tint = DeepGreen,
                    iconSize = 20.dp
                )
            }

            Spacer(Modifier.height(14.dp))

            /* ---------------- Seek bar ---------------- */
            SeekBar(
                progress = progress,
                onProgressChange = { progress = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(22.dp)
            )

            Spacer(Modifier.height(6.dp))

            /* ---------------- Time + quality pill ---------------- */
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(26.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = mockTrack.elapsed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepGreen.copy(alpha = 0.85f)
                    )
                    Text(
                        text = mockTrack.duration,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepGreen.copy(alpha = 0.85f)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(50))
                        .background(GlassPill)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = mockTrack.quality,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepGreen,
                        letterSpacing = 1.3.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            /* ---------------- Transport controls ---------------- */
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleAction(
                    size = 66.dp,
                    background = DeepGreenButton,
                    icon = Icons.Filled.SkipPrevious,
                    tint = Color.White,
                    iconSize = 28.dp
                )
                CircleAction(
                    size = 92.dp,
                    background = CoolBlue,
                    icon = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    tint = Deep