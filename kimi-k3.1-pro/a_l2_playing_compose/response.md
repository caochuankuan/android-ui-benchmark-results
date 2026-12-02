```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class NowPlayingUiState(
    val title: String,
    val artist: String,
    val albumTitle: String,
    val elapsed: String,
    val duration: String,
    val elapsedSeconds: Float,
    val durationSeconds: Float
)

private val MockNowPlaying = NowPlayingUiState(
    title = "Husn",
    artist = "Anuv Jain",
    albumTitle = "HUSN",
    elapsed = "00:04",
    duration = "03:37",
    elapsedSeconds = 4f,
    durationSeconds = 217f
)

private val ScreenTop = Color(0xFF88B5A3)
private val ScreenMiddle = Color(0xFF80AF9D)
private val ScreenBottom = Color(0xFF8AB8A5)
private val PrimaryText = Color(0xFF102F27)
private val SecondaryText = Color(0xFF3B6657)
private val DeepGreen = Color(0xFF0C6A58)
private val ProgressGreen = Color(0xFF176B58)
private val TrackGreen = Color(0xFF5B9280)
private val SoftMint = Color(0xFFC3DDD0)
private val ActionMint = Color(0xFFBFDACD)
private val PlayButtonBlue = Color(0xFFA9CDD1)
private val BottomBarColor = Color(0xFFD9E7DE)
private val IconGreen = Color(0xFF315F50)

@Composable
fun NowPlayingScreen() {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ScreenTop, ScreenMiddle, ScreenBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x18114637),
                        Color.Transparent,
                        Color.Transparent,
                        Color(0x12114637)
                    )
                )
            )
        }

        val contentWidth = if (maxWidth > 420.dp) 420.dp else maxWidth

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(contentWidth)
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 8.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                NowPlayingTopBar()

                Spacer(modifier = Modifier.height(22.dp))

                AlbumArtwork(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .aspectRatio(1f)
                )

                Spacer(modifier = Modifier.height(30.dp))

                SongInformationRow()

                Spacer(modifier = Modifier.height(20.dp))

                PlaybackProgress()

                Spacer(modifier = Modifier.height(6.dp))

                PlaybackMetadata()

                Spacer(modifier = Modifier.height(30.dp))

                TransportControls()

                Spacer(modifier = Modifier.height(20.dp))

                BottomActionBar(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun NowPlayingTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(SoftMint)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Collapse now playing",
                tint = IconGreen,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(modifier = Modifier.width(20.dp))

        Text(
            text = "Now Playing",
            color = PrimaryText,
            fontFamily = FontFamily.SansSerif,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SoftMint)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            LyricsGlyph(
                tint = IconGreen,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SoftMint)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            QueueMusicGlyph(
                tint = IconGreen,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun AlbumArtwork(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF39574A),
                        Color(0xFF5B7566),
                        Color(0xFF38574B)
                    ),
                    startY = 0f,
                    endY = h
                )
            )

            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x384E6B5B),
                        Color(0x001C382E)
                    ),
                    center = Offset(w * 0.43f, h * 0.43f),
                    radius = w * 0.72f
                )
            )

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF3D5A4D),
                        Color(0xFF526D5E),
                        Color(0xFF334F43)
                    ),
                    startY = h * 0.58f,
                    endY = h
                ),
                topLeft = Offset(0f, h * 0.58f),
                size = Size(w, h * 0.42f)
            )

            drawLine(
                color = Color(0x431B392F),
                start = Offset(0f, h * 0.60f),
                end = Offset(w, h * 0.60f),
                strokeWidth = h * 0.006f
            )

            for (index in 0 until 9) {
                val lineY = h * (0.65f + index * 0.037f)
                val lineStart = w * (0.02f + (index % 3) * 0.06f)
                val lineEnd = w * (0.91f - (index % 2) * 0.12f)
                drawLine(
                    color = Color(0x281B3A30),
                    start = Offset(lineStart, lineY),
                    end = Offset(lineEnd, lineY + h * 0.003f),
                    strokeWidth = h * 0.0025f,
                    cap = StrokeCap.Round
                )
            }

            drawRect(
                color = Color(0xFF78897B),
                topLeft = Offset(0f, h * 0.43f),
                size = Size(w * 0.19f, h * 0.24f)
            )

            drawRect(
                color = Color(0xFF5C7062),
                topLeft = Offset(w * 0.19f, h * 0.45f),
                size = Size(w * 0.075f, h * 0.21f)
            )

            val houseRoof = Path().apply {
                moveTo(-w * 0.035f, h * 0.45f)
                lineTo(w * 0.095f, h * 0.35f)
                lineTo(w * 0.285f, h * 0.45f)
                lineTo(w * 0.245f, h * 0.48f)
                lineTo(w * 0.095f, h * 0.405f)
                lineTo(0f, h * 0.475f)
                close()
            }
            drawPath(houseRoof, Color(0xFF2B4137))

            val tornRoof = Path().apply {
                moveTo(w * 0.14f, h * 0.36f)
                lineTo(w * 0.17f, h * 0.38f)
                lineTo(w * 0.205f, h * 0.365f)
                lineTo(w * 0.225f, h * 0.405f)
                lineTo(w * 0.26f, h * 0.44f)
                lineTo(w * 0.21f, h * 0.46f)
                lineTo(w * 0.17f, h * 0.42f)
                close()
            }
            drawPath(tornRoof, Color(0xFF102A23))

            drawRect(
                color = Color(0xFF405449),
                topLeft = Offset(w * 0.07f, h * 0.51f),
                size = Size(w * 0.055f, h * 0.16f)
            )

            drawRect(
                color = Color(0xFF99A596),
                topLeft = Offset(w * 0.012f, h * 0.48f),
                size = Size(w * 0.032f, h * 0.047f)
            )

            val leftTrunk = Path().apply {
                moveTo(w * 0.015f, h * 0.60f)
                cubicTo(
                    w * 0.035f, h * 0.47f,
                    w * 0.045f, h * 0.35f,
                    w * 0.065f, h * 0.23f
                )
                lineTo(w * 0.09f, h * 0.23f)
                cubicTo(
                    w * 0.065f, h * 0.39f,
                    w * 0.07f, h * 0.49f,
                    w * 0.055f, h * 0.61f
                )
                close()
            }
            drawPath(leftTrunk, Color(0xFF233D33))

            drawLine(
                color = Color(0xFF243E34),
                start = Offset(w * 0.06f, h * 0.36f),
                end = Offset(w * 0.16f, h * 0.25f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )

            drawCircle(
                color = Color(0xFF18372D),
                radius = w * 0.10f,
                center = Offset(w * 0.015f, h * 0.20f)
            )
            drawCircle(
                color = Color(0xFF254238),
                radius = w * 0.095f,
                center = Offset(w * 0.085f, h * 0.18f)
            )
            drawCircle(
                color = Color(0xFF1B382F),
                radius = w * 0.075f,
                center = Offset(w * 0.15f, h * 0.20f)
            )
            drawCircle(
                color = Color(0xFF314C40),
                radius = w * 0.056f,
                center = Offset(w * 0.12f, h * 0.145f)
            )
            drawCircle(
                color = Color(0xFF112E26),
                radius = w * 0.052f,
                center = Offset(w * 0.115f, h * 0.205f)
            )
            drawCircle(
                color = Color(0xFF29463A),
                radius = w * 0.067f,
                center = Offset(w * 0.015f, h * 0.28f)
            )

            val rightTrunk = Path().apply {
                moveTo(w * 0.865f, h * 0.19f)
                cubicTo(
                    w * 0.86f, h * 0.32f,
                    w * 0.88f, h * 0.43f,
                    w * 0.835f, h * 0.59f
                )
                lineTo(w * 0.875f, h * 0.60f)
                cubicTo(
                    w * 0.91f, h * 0.49f,
                    w * 0.895f, h * 0.34f,
                    w * 0.915f, h * 0.20f
                )
                close()
            }
            drawPath(rightTrunk, Color(0xFF2B4539))

            drawLine(
                color = Color(0xFF2B4539),
                start = Offset(w * 0.89f, h * 0.31f),
                end = Offset(w * 0.965f, h * 0.17f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = Color(0xFF768879),
                start = Offset(w * 0.885f, h * 0.27f),
                end = Offset(w * 0.86f, h * 0.56f),
                strokeWidth = w * 0.009f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = Color(0xFF2A4438),
                start = Offset(w * 0.86f, h * 0.58f),
                end = Offset(w * 0.81f, h * 0.64f),
                strokeWidth = w * 0.016f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = Color(0xFF2A4438),
                start = Offset(w * 0.87f, h * 0.58f),
                end = Offset(w * 0.94f, h * 0.63f),
                strokeWidth = w * 0.013f,
                cap = StrokeCap.Round
            )

            drawCircle(
                color = Color(0xFF102D25),
                radius = w * 0.135f,
                center = Offset(w * 0.69f, h * 0.015f)
            )
            drawCircle(
                color = Color(0xFF17372C),
                radius = w * 0.13f,
                center = Offset(w * 0.81f, h * 0.025f)
            )
            drawCircle(
                color = Color(0xFF1B392F),
                radius = w * 0.12f,
                center = Offset(w * 0.93f, h * 0.045f)
            )
            drawCircle(
                color = Color(0xFF244337),
                radius = w * 0.075f,
                center = Offset(w * 0.59f, h * 0.055f)
            )
            drawCircle(
                color = Color(0xFF143329),
                radius = w * 0.087f,
                center = Offset(w * 0.68f, h * 0.11f)
            )
            drawCircle(
                color = Color(0xFF1C392F),
                radius = w * 0.084f,
                center = Offset(w * 0.80f, h * 0.12f)
            )
            drawCircle(
                color = Color(0xFF294A3C),
                radius = w * 0.057f,
                center = Offset(w * 0.985f, h * 0.15f)
            )

            drawOval(
                color = Color(0x30152F27),
                topLeft = Offset(w * 0.405f, h * 0.81f),
                size = Size(w * 0.19f, h * 0.026f)
            )

            val reflection = Path().apply {
                moveTo(w * 0.46f, h * 0.82f)
                lineTo(w * 0.50f, h * 0.82f)
                cubicTo(
                    w * 0.51f, h * 0.88f,
                    w * 0.53f, h * 0.94f,
                    w * 0.515f, h * 0.985f
                )
                lineTo(w * 0.44f, h * 0.985f)
                cubicTo(
                    w * 0.445f, h * 0.92f,
                    w * 0.455f, h * 0.87f,
                    w * 0.46f, h * 0.82f
                )
                close()
            }
            drawPath(reflection, Color(0x35C8797F))

            drawLine(
                color = Color(0x57C98488),
                start = Offset(w * 0.475f, h * 0.63f),
                end = Offset(w * 0.473f, h * 0.805f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = Color(0xFFBC7078),
                start = Offset(w * 0.474f, h * 0.80f),
                end = Offset(w * 0.505f, h * 0.827f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = Color(0xFF9F5F66),
                start = Offset(w * 0.502f, h * 0.63f),
                end = Offset(w * 0.49f, h * 0.76f),
                strokeWidth = w * 0.013f,
                cap = StrokeCap.Round
            )

            drawOval(
                color = Color(0xFF9A8D78),
                topLeft = Offset(w * 0.474f, h * 0.267f),
                size = Size(w * 0.043f, h * 0.063f)
            )

            val hair = Path().apply {
                moveTo(w * 0.472f, h * 0.273f)
                cubicTo(
                    w * 0.48f, h * 0.245f,
                    w * 0.515f, h * 0.25f,
                    w * 0.522f, h * 0.285f
                )
                lineTo(w * 0.511f, h * 0.40f)
                lineTo(w * 0.49f, h * 0.475f)
                lineTo(w * 0.47f, h * 0.39f)
                close()
            }
            drawPath(hair, Color(0xFF1A3029))

            drawLine(
                color = Color(0xFF67756A),
                start = Offset(w * 0.503f, h * 0.29f),
                end = Offset(w * 0.501f, h * 0.40f),
                strokeWidth = w * 0.006f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = Color(0xFFD1858B),
                start = Offset(w * 0.51f, h * 0.405f),
                end = Offset(w * 0.535f, h * 0.515f),
                strokeWidth = w * 0.015f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = Color(0xFFC77880),
                start = Offset(w * 0.458f, h * 0.41f),
                end = Offset(w * 0.446f, h * 0.51f),
                strokeWidth = w * 0.013f,
                cap = StrokeCap.Round
            )

            val dress = Path().apply {
                moveTo(w * 0.464f, h * 0.38f)
                cubicTo(
                    w * 0.475f, h * 0.365f,
                    w * 0.503f, h * 0.37f,
                    w * 0.515f, h * 0.395f
                )
                lineTo(w * 0.51f, h * 0.515f)
                cubicTo(
                    w * 0.52f, h * 0.565f,
                    w * 0.545f, h * 0.615f,
                    w * 0.535f, h * 0.642f
                )
                cubicTo(
                    w * 0.495f, h * 0.657f,
                    w * 0.445f, h * 0.65f,
                    w * 0.415f, h * 0.635f
                )
                cubicTo(
                    w * 0.435f, h * 0.59f,
                    w * 0.454f, h * 0.55f,
                    w * 0.46f, h * 0.505f
                )
                close()
            }
            drawPath(dress, Color(0xFFD17F87))

            val dressHighlight = Path().apply {
                moveTo(w * 0.475f, h * 0.39f)
                lineTo(w * 0.493f, h * 0.39f)
                lineTo(w * 0.485f, h * 0.535f)
                lineTo(w * 0.45f, h * 0.625f)
                lineTo(w * 0.43f, h * 0.632f)
                cubicTo(
                    w * 0.455f, h * 0.55f,
                    w * 0.468f, h * 0.47f,
                    w * 0.475f, h * 0.39f
                )
                close()
            }
            drawPath(dressHighlight, Color(0x64F0A1A5))

            drawLine(
                color = Color(0xFF76897B),
                start = Offset(w * 0.77f, h * 0.69f),
                end = Offset(w * 0.98f, h * 0.70f),
                strokeWidth = h * 0.003f,
                cap = StrokeCap.Round
            )

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x100B211A),
                        Color.Transparent,
                        Color(0x160A211A)
                    ),
                    startY = 0f,
                    endY = h
                )
            )
        }

        Text(
            text = MockNowPlaying.albumTitle,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 34.dp),
            color = Color(0xFFA8B7A9),
            fontFamily = FontFamily.SansSerif,
            fontSize = 15.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 8.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "ANUV JAIN",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            color = Color(0xFF98AA9B),
            fontFamily = FontFamily.SansSerif,
            fontSize = 8.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 3.sp,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SongInformationRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = MockNowPlaying.title,
                color = PrimaryText,
                fontFamily = FontFamily.SansSerif,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 31.sp,
                maxLines = 1
            )

            Text(
                text = MockNowPlaying.artist,
                color = SecondaryText,
                fontFamily = FontFamily.SansSerif,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 20.sp,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            modifier = Modifier
                .padding(top = 4.dp)
                .width(92.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ActionMint),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(Color(0xFFC6DFD3))
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                LyricsGlyph(
                    tint = IconGreen,
                    modifier = Modifier.size(19.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF9FC4B3))
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More options",
                    tint = IconGreen,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun PlaybackProgress() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp)
            .height(20.dp)
    ) {
        val centerY = size.height / 2f
        val thumbRadius = 5.dp.toPx()
        val fraction = (
            MockNowPlaying.elapsedSeconds / MockNowPlaying.durationSeconds
            ).coerceIn(0f, 1f)
        val progressX = (size.width * fraction)
            .coerceIn(thumbRadius, size.width - thumbRadius)

        drawLine(
            color = TrackGreen,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = ProgressGreen,
            start = Offset(0f, centerY),
            end = Offset(progressX, centerY),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawCircle(
            color = ProgressGreen,
            radius = thumbRadius,
            center = Offset(progressX, centerY)
        )

        drawCircle(
            color = TrackGreen,
            radius = 1.1.dp.toPx(),
            center = Offset(size.width, centerY)
        )
    }
}

@Composable
private fun PlaybackMetadata() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(23.dp)
            .padding(horizontal = 22.dp)
    ) {
        Text(
            text = MockNowPlaying.elapsed,
            modifier = Modifier.align(Alignment.CenterStart),
            color = Color(0xFF28584A),
            fontFamily = FontFamily.SansSerif,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 12.sp
        )

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .height(22.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color(0xFF6F9F8C))
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "HI-RES LOSSLESS",
                color = Color(0xFF244F42),
                fontFamily = FontFamily.SansSerif,
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.25.sp,
                lineHeight = 11.sp,
                maxLines = 1
            )
        }

        Text(
            text = MockNowPlaying.duration,
            modifier = Modifier.align(Alignment.CenterEnd),
            color = Color(0xFF28584A),
            fontFamily = FontFamily.SansSerif,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 12.sp
        )
    }
}

@Composable
private fun TransportControls() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .padding(horizontal = 34.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TransportButton(
            modifier = Modifier.weight(1f),
            backgroundColor = DeepGreen,
            description = "Previous"
        ) {
            SkipGlyph(
                tint = Color(0xFFF1F6EF),
                previous = true,
                modifier = Modifier.size(24.dp)
            )
        }

        TransportButton(
            modifier = Modifier.weight(1f),
            backgroundColor = PlayButtonBlue,
            description = "Pause"
        ) {
            PauseGlyph(
                tint = Color(0xFF123D34),
                modifier = Modifier.size(27.dp)
            )
        }

        TransportButton(
            modifier = Modifier.weight(1f),
            backgroundColor = DeepGreen,
            description = "Next"
        ) {
            SkipGlyph(
                tint = Color(0xFFF1F6EF),
                previous = false,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun TransportButton(
    modifier: Modifier,
    backgroundColor: Color,
    description: String,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(37.dp))
            .background(backgroundColor)
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
        Canvas(modifier = Modifier.size(0.dp)) {
            description.length
        }
    }
}

@Composable
private fun BottomActionBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .width(264.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(BottomBarColor),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            ShuffleGlyph(
                tint = Color(0xFF285346),
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(32.dp)
                .background(Color(0xFFB4CCBF))
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            RepeatGlyph(
                tint = Color(0xFF285346),
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(32.dp)
                .background(Color(0xFFB4CCBF))
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.FavoriteBorder,
                contentDescription = "Favorite",
                tint = Color(0xFF285346),
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun LyricsGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.35.dp.toPx()

        val page = Path().apply {
            moveTo(w * 0.27f, h * 0.13f)
            lineTo(w * 0.65f, h * 0.13f)
            lineTo(w * 0.81f, h * 0.29f)
            lineTo(w * 0.81f, h * 0.85f)
            lineTo(w * 0.27f, h * 0.85f)
            close()
        }

        drawPath(
            path = page,
            color = tint,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        drawLine(
            color = tint,
            start = Offset(w * 0.65f, h * 0.13f),
            end = Offset(w * 0.65f, h * 0.29f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        drawLine(
            color = tint,
            start = Offset(w * 0.65f, h * 0.29f),
            end = Offset(w * 0.81f, h * 0.29f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        val play = Path().apply {
            moveTo(w * 0.42f, h * 0.39f)
            lineTo(w * 0.42f, h * 0.65f)
            lineTo(w * 0.64f, h * 0.52f)
            close()
        }
        drawPath(play, tint)

        drawLine(
            color = tint,
            start = Offset(w * 0.11f, h * 0.31f),
            end = Offset(w * 0.19f, h * 0.31f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        drawLine(
            color = tint,
            start = Offset(w * 0.11f, h * 0.31f),
            end = Offset(w * 0.11f, h * 0.69f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun QueueMusicGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 1.45.dp.toPx()

        drawLine(
            color = tint,
            start = Offset(w * 0.10f, h * 0.24f),
            end = Offset(w * 0.51f, h * 0.24f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        drawLine(
            color = tint,
            start = Offset(w * 0.10f, h * 0.46f),
            end = Offset(w * 0.43f, h * 0.46f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        drawLine(
            color = tint,
            start = Offset(w * 0.10f, h * 0.68f),
            end = Offset(w * 0.35f, h * 0.68f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        val note = Path().apply {
            moveTo(w * 0.58f, h * 0.67f)
            lineTo(w * 0.58f, h * 0.18f)
            lineTo(w * 0.84f, h * 0.13f)
            lineTo(w * 0.84f, h * 0.57f)
            moveTo(w * 0.58f, h * 0.34f)
            lineTo(w * 0.84f, h * 0.29f)
        }

        drawPath(
            path = note,
            color = tint,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        drawCircle(
            color = tint,
            radius = w * 0.095f,
            center = Offset(w * 0.50f, h * 0.70f)
        )

        drawCircle(
            color = tint,
            radius = w * 0.095f,
            center = Offset(w * 0.76f, h * 0.60f)
        )
    }
}

@Composable
private fun SkipGlyph(
    tint: Color,
    previous: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (previous) {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.15f, h * 0.24f),
                size = Size(w * 0.11f, h * 0.52f),
                cornerRadius = CornerRadius(w * 0.035f)
            )

            val triangle = Path().apply {
                moveTo(w * 0.79f, h * 0.20f)
                lineTo(w * 0.79f, h * 0.80f)
                lineTo(w * 0.30f, h * 0.50f)
                close()
            }
            drawPath(triangle, tint)
        } else {
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.74f, h * 0.24f),
                size = Size(w * 0.11f, h * 0.52f),
                cornerRadius = CornerRadius(w * 0.035f)
            )

            val triangle = Path().apply {
                moveTo(w * 0.21f, h * 0.20f)
                lineTo(w * 0.21f, h * 0.80f)
                lineTo(w * 0.70f, h * 0.50f)
                close()
            }
            drawPath(triangle, tint)
        }
    }
}

@Composable
private fun PauseGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.27f, h * 0.20f),
            size = Size(w * 0.15f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.035f)
        )

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.58f, h * 0.20f),
            size = Size(w * 0.15f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.035f)
        )
    }
}

@Composable
private fun ShuffleGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.55.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        val upperToLower = Path().apply {
            moveTo(w * 0.10f, h * 0.28f)
            lineTo(w * 0.25f, h * 0.28f)
            cubicTo(
                w * 0.43f, h * 0.28f,
                w * 0.49f, h * 0.72f,
                w * 0.66f, h * 0.72f
            )
            lineTo(w * 0.79f, h * 0.72f)
        }

        val lowerToUpper = Path().apply {
            moveTo(w * 0.10f, h * 0.72f)
            lineTo(w * 0.25f, h * 0.72f)
            cubicTo(
                w * 0.43f, h * 0.72f,
                w * 0.49f, h * 0.28f,
                w * 0.66f, h * 0.28f
            )
            lineTo(w * 0.79f, h * 0.28f)
        }

        drawPath(upperToLower, tint, style = stroke)
        drawPath(lowerToUpper, tint, style = stroke)

        val upperArrow = Path().apply {
            moveTo(w * 0.66f, h * 0.14f)
            lineTo(w * 0.83f, h * 0.28f)
            lineTo(w * 0.66f, h * 0.42f)
        }

        val lowerArrow = Path().apply {
            moveTo(w * 0.66f, h * 0.58f)
            lineTo(w * 0.83f, h * 0.72f)
            lineTo(w * 0.66f, h * 0.86f)
        }

        drawPath(upperArrow, tint, style = stroke)
        drawPath(lowerArrow, tint, style = stroke)
    }
}

@Composable
private fun RepeatGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.55.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        val topPath = Path().apply {
            moveTo(w * 0.78f, h * 0.30f)
            lineTo(w * 0.30f, h * 0.30f)
            cubicTo(
                w * 0.20f, h * 0.30f,
                w * 0.16f, h * 0.36f,
                w * 0.16f, h * 0.45f
            )
            lineTo(w * 0.16f, h * 0.50f)
        }

        val bottomPath = Path().apply {
            moveTo(w * 0.22f, h * 0.70f)
            lineTo(w * 0.70f, h * 0.70f)
            cubicTo(
                w * 0.80f, h * 0.70f,
                w * 0.84f, h * 0.64f,
                w * 0.84f, h * 0.55f
            )
            lineTo(w * 0.84f, h * 0.50f)
        }

        drawPath(topPath, tint, style = stroke)
        drawPath(bottomPath, tint, style = stroke)

        val topArrow = Path().apply {
            moveTo(w * 0.42f, h * 0.17f)
            lineTo(w * 0.28f, h * 0.30f)
            lineTo(w * 0.42f, h * 0.43f)
        }

        val bottomArrow = Path().apply {
            moveTo(w * 0.58f, h * 0.57f)
            lineTo(w * 0.72f, h * 0.70f)
            lineTo(w * 0.58f, h * 0.83f)
        }

        drawPath(topArrow, tint, style = stroke)
        drawPath(bottomArrow, tint, style = stroke)
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 360,
    heightDp = 732
)
@Composable
fun NowPlayingPreview() {
    NowPlayingScreen()
}
```

关键还原细节：

1. 以 360×732dp 为视觉基准，还原了 24dp 封面边距、20dp 封面圆角、74dp 播放控制区及底部 264×60dp 胶囊工具栏。
2. 使用 `#88B5A3`、`#80AF9D`、`#8AB8A5` 构建薄荷绿背景，并匹配深绿控制键、浅蓝暂停键和低对比度进度轨道。
3. 专辑封面、树木、水面、人物倒影、特殊图标和进度条均由 Canvas 矢量绘制；同时加入安全区适配、宽度约束和纵向滚动。