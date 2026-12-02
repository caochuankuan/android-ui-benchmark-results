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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

data class NowPlayingTrack(
    val title: String,
    val artist: String,
    val albumTitle: String,
    val albumSubtitle: String,
    val totalSeconds: Int,
    val currentSeconds: Int,
    val audioQualityLabel: String,
    val isPlaying: Boolean,
    val isShuffleEnabled: Boolean,
    val isRepeatEnabled: Boolean,
    val isFavorite: Boolean
)

private val MockNowPlayingTrack = NowPlayingTrack(
    title = "Husn",
    artist = "Anuv Jain",
    albumTitle = "H U S N",
    albumSubtitle = "ANUV JAIN",
    totalSeconds = 217, // 03:37
    currentSeconds = 4, // 00:04
    audioQualityLabel = "HI-RES LOSSLESS",
    isPlaying = true,
    isShuffleEnabled = false,
    isRepeatEnabled = false,
    isFavorite = false
)

private object PlayerColors {
    val Background = Color(0xFF8CCAB1)
    val DeepGreen = Color(0xFF105740)
    val MediumGreenText = Color(0xFF1A5E48)
    val SoftMintSurface = Color(0xFFCBE8DA)
    val ActiveControlGreen = Color(0xFF115A42)
    val PauseButtonBlue = Color(0xFFB9D3ED)
    val DarkNavyIcon = Color(0xFF0D1D2C)
    val InactiveTrackGreen = Color(0xFF64A68B)
    val BadgeBackground = Color(0xFF77B69C)
    val BottomBarOuter = Color(0xFFEAF4EF)
    val BottomBarSegment = Color(0xFFD7E5DF)
    val BottomBarActiveSegment = Color(0xFFBFE0D1)
}

@Composable
fun NowPlayingScreen(
    track: NowPlayingTrack = MockNowPlayingTrack,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(track.isPlaying) }
    var isShuffle by remember { mutableStateOf(track.isShuffleEnabled) }
    var isRepeat by remember { mutableStateOf(track.isRepeatEnabled) }
    var isFavorite by remember { mutableStateOf(track.isFavorite) }
    var progress by remember {
        mutableFloatStateOf(
            if (track.totalSeconds > 0) track.currentSeconds.toFloat() / track.totalSeconds.toFloat() else 0f
        )
    }

    val currentSeconds = (progress * track.totalSeconds).roundToInt().coerceIn(0, track.totalSeconds)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PlayerColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopNavigationBar(
                onCollapseClick = {},
                onDeviceClick = {},
                onQueueClick = {}
            )

            Spacer(modifier = Modifier.height(22.dp))

            AlbumArtworkCard(
                albumTitle = track.albumTitle,
                albumSubtitle = track.albumSubtitle,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            TrackHeaderSection(
                title = track.title,
                artist = track.artist,
                onLyricsClick = {},
                onMoreClick = {}
            )

            Spacer(modifier = Modifier.height(18.dp))

            AudioProgressSlider(
                progress = progress,
                onProgressChange = { progress = it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            TimeAndQualityRow(
                currentTime = formatDuration(currentSeconds),
                totalTime = formatDuration(track.totalSeconds),
                qualityLabel = track.audioQualityLabel
            )

            Spacer(modifier = Modifier.height(22.dp))

            PrimaryPlaybackControls(
                isPlaying = isPlaying,
                onPreviousClick = { progress = 0f },
                onPlayPauseClick = { isPlaying = !isPlaying },
                onNextClick = { progress = 0f }
            )

            Spacer(modifier = Modifier.height(24.dp))

            BottomUtilityBar(
                isShuffle = isShuffle,
                isRepeat = isRepeat,
                isFavorite = isFavorite,
                onShuffleClick = { isShuffle = !isShuffle },
                onRepeatClick = { isRepeat = !isRepeat },
                onFavoriteClick = { isFavorite = !isFavorite }
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun TopNavigationBar(
    onCollapseClick: () -> Unit,
    onDeviceClick: () -> Unit,
    onQueueClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(PlayerColors.SoftMintSurface)
                .clickable(onClick = onCollapseClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Collapse player",
                tint = PlayerColors.DeepGreen,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = "Now Playing",
            color = PlayerColors.DeepGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 44.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 22.dp,
                            bottomStart = 22.dp,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp
                        )
                    )
                    .background(PlayerColors.SoftMintSurface)
                    .clickable(onClick = onDeviceClick),
                contentAlignment = Alignment.Center
            ) {
                DeviceSpeakerIcon(
                    tint = PlayerColors.DeepGreen,
                    modifier = Modifier.size(22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 44.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 6.dp,
                            bottomStart = 6.dp,
                            topEnd = 22.dp,
                            bottomEnd = 22.dp
                        )
                    )
                    .background(PlayerColors.SoftMintSurface)
                    .clickable(onClick = onQueueClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                    contentDescription = "Playback queue",
                    tint = PlayerColors.DeepGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun AlbumArtworkCard(
    albumTitle: String,
    albumSubtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0x330B3B2B),
                spotColor = Color(0x330B3B2B)
            )
            .clip(RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Sky & misty sage backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4F6F63),
                        Color(0xFF5D7E71),
                        Color(0xFF3E5A4F),
                        Color(0xFF1F322B)
                    )
                )
            )

            // Subtle horizon mist
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0x4485A597),
                        Color(0x991C2D26)
                    ),
                    startY = h * 0.45f,
                    endY = h * 0.72f
                ),
                topLeft = Offset(0f, h * 0.45f),
                size = Size(w, h * 0.27f)
            )

            // Reflective water surface
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF283E35),
                        Color(0xFF425C51),
                        Color(0xFF1A2923)
                    ),
                    startY = h * 0.68f,
                    endY = h
                ),
                topLeft = Offset(0f, h * 0.68f),
                size = Size(w, h * 0.32f)
            )

            // Left stylized house
            val houseColor = Color(0xFF5E7E72)
            val houseShade = Color(0xFF364F45)
            drawRect(
                color = houseColor,
                topLeft = Offset(w * 0.02f, h * 0.54f),
                size = Size(w * 0.17f, h * 0.14f)
            )
            drawRect(
                color = houseShade,
                topLeft = Offset(w * 0.19f, h * 0.54f),
                size = Size(w * 0.09f, h * 0.14f)
            )
            val roofPath = Path().apply {
                moveTo(0f, h * 0.54f)
                lineTo(w * 0.13f, h * 0.44f)
                lineTo(w * 0.29f, h * 0.54f)
                close()
            }
            drawPath(roofPath, color = Color(0xFF7B9D90))

            // Left tree trunk & canopy
            drawRect(
                color = Color(0xFF283C34),
                topLeft = Offset(w * 0.09f, h * 0.36f),
                size = Size(w * 0.04f, h * 0.14f)
            )
            drawCircle(Color(0xFF385348), radius = w * 0.09f, center = Offset(w * 0.08f, h * 0.27f))
            drawCircle(Color(0xFF4E6E62), radius = w * 0.07f, center = Offset(w * 0.15f, h * 0.31f))
            drawCircle(Color(0xFF0E1412), radius = w * 0.045f, center = Offset(w * 0.12f, h * 0.26f))

            // Right large stylized tree
            drawRect(
                color = Color(0xFF49685C),
                topLeft = Offset(w * 0.80f, h * 0.28f),
                size = Size(w * 0.065f, h * 0.40f)
            )
            drawCircle(Color(0xFF3C594E), radius = w * 0.16f, center = Offset(w * 0.72f, h * 0.15f))
            drawCircle(Color(0xFF56776B), radius = w * 0.15f, center = Offset(w * 0.86f, h * 0.20f))
            drawCircle(Color(0xFF283F36), radius = w * 0.12f, center = Offset(w * 0.94f, h * 0.30f))
            drawCircle(Color(0xFF0C110F), radius = w * 0.065f, center = Offset(w * 0.77f, h * 0.16f))

            // Center embracing figures (sage figure & pink dress figure)
            // Sage figure (right)
            drawRoundRect(
                color = Color(0xFF537366),
                topLeft = Offset(w * 0.475f, h * 0.32f),
                size = Size(w * 0.075f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
            )
            drawCircle(
                color = Color(0xFF425E53),
                radius = w * 0.035f,
                center = Offset(w * 0.505f, h * 0.295f)
            )

            // Pink figure (left)
            drawCircle(
                color = Color(0xFFE78BA2),
                radius = w * 0.026f,
                center = Offset(w * 0.472f, h * 0.335f)
            )
            drawRoundRect(
                color = Color(0xFFDF7994),
                topLeft = Offset(w * 0.448f, h * 0.365f),
                size = Size(w * 0.052f, h * 0.14f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
            )
            val skirtPath = Path().apply {
                moveTo(w * 0.448f, h * 0.47f)
                lineTo(w * 0.505f, h * 0.47f)
                lineTo(w * 0.525f, h * 0.59f)
                lineTo(w * 0.405f, h * 0.58f)
                close()
            }
            drawPath(skirtPath, color = Color(0xFFE6839D))
            // Legs
            drawRoundRect(
                color = Color(0xFFD76C88),
                topLeft = Offset(w * 0.455f, h * 0.57f),
                size = Size(w * 0.022f, h * 0.19f),
                cornerRadius = CornerRadius(w * 0.01f, w * 0.01f)
            )
            drawRoundRect(
                color = Color(0xFFEC92AA),
                topLeft = Offset(w * 0.478f, h * 0.57f),
                size = Size(w * 0.022f, h * 0.19f),
                cornerRadius = CornerRadius(w * 0.01f, w * 0.01f)
            )

            // Soft reflection under figures
            drawOval(
                color = Color(0x44E6839D),
                topLeft = Offset(w * 0.44f, h * 0.76f),
                size = Size(w * 0.07f, h * 0.09f)
            )
        }

        Text(
            text = albumTitle,
            color = Color(0xFFF1F6F3),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 5.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 42.dp)
        )

        Text(
            text = albumSubtitle,
            color = Color(0xFFE5EFEA),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 3.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
        )
    }
}

@Composable
private fun TrackHeaderSection(
    title: String,
    artist: String,
    onLyricsClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = PlayerColors.DeepGreen,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = artist,
                color = PlayerColors.MediumGreenText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 44.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 22.dp,
                            bottomStart = 22.dp,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp
                        )
                    )
                    .background(PlayerColors.SoftMintSurface)
                    .clickable(onClick = onLyricsClick),
                contentAlignment = Alignment.Center
            ) {
                LyricsNoteIcon(
                    tint = PlayerColors.DeepGreen,
                    modifier = Modifier.size(22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 44.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 6.dp,
                            bottomStart = 6.dp,
                            topEnd = 22.dp,
                            bottomEnd = 22.dp
                        )
                    )
                    .background(PlayerColors.SoftMintSurface)
                    .clickable(onClick = onMoreClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More options",
                    tint = PlayerColors.DeepGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun AudioProgressSlider(
    progress: Float,
    onProgressChange: (Float) -> Unit
) {
    val clampedProgress = progress.coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val newProgress = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onProgressChange(newProgress)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val newProgress = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onProgressChange(newProgress)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
        ) {
            val trackHeight = 4.dp.toPx()
            val centerY = size.height / 2f
            val thumbRadius = 7.dp.toPx()
            val usableWidth = (size.width - thumbRadius * 2f).coerceAtLeast(1f)
            val thumbCenterX = thumbRadius + usableWidth * clampedProgress

            // Inactive track
            drawLine(
                color = PlayerColors.InactiveTrackGreen,
                start = Offset(thumbRadius, centerY),
                end = Offset(size.width - thumbRadius, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            // Active track
            drawLine(
                color = PlayerColors.DeepGreen,
                start = Offset(thumbRadius, centerY),
                end = Offset(thumbCenterX, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            // End dot accent
            drawCircle(
                color = PlayerColors.DeepGreen,
                radius = 1.5.dp.toPx(),
                center = Offset(size.width - 2.dp.toPx(), centerY)
            )

            // Thumb
            drawCircle(
                color = PlayerColors.DeepGreen,
                radius = thumbRadius,
                center = Offset(thumbCenterX, centerY)
            )
        }
    }
}

@Composable
private fun TimeAndQualityRow(
    currentTime: String,
    totalTime: String,
    qualityLabel: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = currentTime,
            color = PlayerColors.DeepGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(PlayerColors.BadgeBackground)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = qualityLabel,
                color = PlayerColors.DeepGreen,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
            )
        }

        Text(
            text = totalTime,
            color = PlayerColors.DeepGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun PrimaryPlaybackControls(
    isPlaying: Boolean,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 92.dp, height = 74.dp)
                .clip(CircleShape)
                .background(PlayerColors.ActiveControlGreen)
                .clickable(onClick = onPreviousClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous track",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(width = 92.dp, height = 74.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(PlayerColors.PauseButtonBlue)
                .clickable(onClick = onPlayPauseClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = PlayerColors.DarkNavyIcon,
                modifier = Modifier.size(32.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(width = 92.dp, height = 74.dp)
                .clip(CircleShape)
                .background(PlayerColors.ActiveControlGreen)
                .clickable(onClick = onNextClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next track",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun BottomUtilityBar(
    isShuffle: Boolean,
    isRepeat: Boolean,
    isFavorite: Boolean,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(276.dp)
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(PlayerColors.BottomBarOuter)
            .padding(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(
                        RoundedCornerShape(
                            topStart = 25.dp,
                            bottomStart = 25.dp,
                            topEnd = 8.dp,
                            bottomEnd = 8.dp
                        )
                    )
                    .background(
                        if (isShuffle) PlayerColors.BottomBarActiveSegment else PlayerColors.BottomBarSegment
                    )
                    .clickable(onClick = onShuffleClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (isShuffle) PlayerColors.DeepGreen else PlayerColors.DarkNavyIcon,
                    modifier = Modifier.size(21.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isRepeat) PlayerColors.BottomBarActiveSegment else PlayerColors.BottomBarSegment
                    )
                    .clickable(onClick = onRepeatClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Repeat,
                    contentDescription = "Repeat",
                    tint = if (isRepeat) PlayerColors.DeepGreen else PlayerColors.DarkNavyIcon,
                    modifier = Modifier.size(21.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(
                        RoundedCornerShape(
                            topStart = 8.dp,
                            bottomStart = 8.dp,
                            topEnd = 25.dp,
                            bottomEnd = 25.dp
                        )
                    )
                    .background(
                        if (isFavorite) PlayerColors.BottomBarActiveSegment else PlayerColors.BottomBarSegment
                    )
                    .clickable(onClick = onFavoriteClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) PlayerColors.DeepGreen else PlayerColors.DarkNavyIcon,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun DeviceSpeakerIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height

        // Phone outline
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.44f, h * 0.72f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = stroke
        )
        // Phone home dot
        drawCircle(
            color = tint,
            radius = 1.1.dp.toPx(),
            center = Offset(w * 0.36f, h * 0.72f)
        )
        // Speaker cone
        val speakerPath = Path().apply {
            moveTo(w * 0.65f, h * 0.44f)
            lineTo(w * 0.78f, h * 0.34f)
            lineTo(w * 0.78f, h * 0.66f)
            lineTo(w * 0.65f, h * 0.56f)
            close()
        }
        drawPath(speakerPath, color = tint, style = stroke)
        // Sound wave arc
        drawArc(
            color = tint,
            startAngle = -50f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(w * 0.76f, h * 0.34f),
            size = Size(w * 0.16f, h * 0.32f),
            style = stroke
        )
    }
}

@Composable
private fun LyricsNoteIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height

        // Speech bubble / lyrics card
        val bubblePath = Path().apply {
            moveTo(w * 0.16f, h * 0.22f)
            lineTo(w * 0.64f, h * 0.22f)
            lineTo(w * 0.64f, h * 0.66f)
            lineTo(w * 0.34f, h * 0.66f)
            lineTo(w * 0.16f, h * 0.80f)
            close()
        }
        drawPath(bubblePath, color = tint, style = stroke)

        // Lyrics lines
        drawLine(
            color = tint,
            start = Offset(w * 0.28f, h * 0.38f),
            end = Offset(w * 0.52f, h * 0.38f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.28f, h * 0.51f),
            end = Offset(w * 0.46f, h * 0.51f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Small eighth note on top-right
        drawLine(
            color = tint,
            start = Offset(w * 0.80f, h * 0.18f),
            end = Offset(w * 0.80f, h * 0.48f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.80f, h * 0.18f),
            end = Offset(w * 0.90f, h * 0.23f),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = tint,
            radius = 2.1.dp.toPx(),
            center = Offset(w * 0.76f, h * 0.49f)
        )
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NowPlayingScreenPreview() {
    MaterialTheme {
        Surface {
            NowPlayingScreen()
        }
    }
}
```

### 3 点关键还原细节
1. **Material 3 分段式胶囊按钮组**：严格还原了顶部右侧（设备切换 + 播放队列）、歌曲信息右侧（歌词 + 更多）以及底部（随机 + 循环 + 收藏）的非对称圆角分段设计——外侧使用大圆角（`22.dp` / `25.dp`），内侧相邻边缘使用小圆角（`6.dp` / `8.dp`）并保留 `3.dp`~`4.dp` 间距，底部外框辅以 `#EAF4EF` 浅色包边。
2. **精确色彩体系与主控形态**：采用薄荷鼠尾草绿（`#8CCAB1`）作为全局背景，搭配深森林绿（`#105740` / `#115A42`）作为文字、进度条及上一首/下一首胶囊按钮主色，中央暂停按钮则使用浅冰蓝（`#B9D3ED`）圆角矩形（`24.dp`）突出视觉重心。
3. **定制化 Canvas 绘制**：专辑封面通过 `Canvas` 分层渐变与矢量剪影还原原图的灰绿超现实意境及粉色人物对比，同时用 `Canvas` 精确绘制了自定义可拖拽进度条（含末端圆点）、设备投屏图标及歌词音符图标。