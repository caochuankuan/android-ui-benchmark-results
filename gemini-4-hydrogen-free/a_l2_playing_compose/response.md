```kotlin
package com.example.uireplica

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private object NowPlayingPalette {
    val BackgroundTop = Color(0xFF91CCB3)
    val BackgroundBottom = Color(0xFF89C4AC)
    val SoftMintPill = Color(0xFFD6EAE0)
    val SoftMintPillPressed = Color(0xFFC3DED1)
    val DeepForestInk = Color(0xFF104936)
    val SecondaryForestInk = Color(0xFF215B47)
    val TransportGreen = Color(0xFF155A44)
    val CenterControlBlue = Color(0xFFBACFEA)
    val CenterControlIcon = Color(0xFF0C2027)
    val SeekActive = Color(0xFF0C5B43)
    val SeekInactive = Color(0xFF6DA790)
    val BadgeSurface = Color(0xFF74AA94)
    val BadgeText = Color(0xFF164A38)
    val DockOuterSurface = Color(0xFFEDF2EF)
    val DockSegmentSurface = Color(0xFFDCE5E1)
    val DockSegmentActive = Color(0xFFC4DDD2)
    val DockIconTint = Color(0xFF101E19)
    val ArtworkSkyTop = Color(0xFF5D7A71)
    val ArtworkSkyMid = Color(0xFF435D55)
    val ArtworkWater = Color(0xFF22332D)
    val ArtworkWaterGlow = Color(0xFF476058)
    val ArtworkSilhouette = Color(0xFF395048)
    val ArtworkVoidPatch = Color(0xFF070C0A)
    val ArtworkPinkDress = Color(0xFFE5829D)
    val ArtworkPinkShadow = Color(0xFFB35370)
}

data class NowPlayingTrack(
    val title: String,
    val artist: String,
    val coverTitle: String,
    val coverSubtitle: String,
    val durationSeconds: Int,
    val initialPositionSeconds: Int,
    val audioBadge: String
)

private val MockTrack = NowPlayingTrack(
    title = "Husn",
    artist = "Anuv Jain",
    coverTitle = "H  U  S  N",
    coverSubtitle = "A N U V   J A I N",
    durationSeconds = 217,
    initialPositionSeconds = 4,
    audioBadge = "HI-RES LOSSLESS"
)

@Composable
fun NowPlayingScreen(
    track: NowPlayingTrack = MockTrack,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(true) }
    var currentSeconds by remember { mutableIntStateOf(track.initialPositionSeconds) }
    var isShuffleEnabled by remember { mutableStateOf(false) }
    var isRepeatEnabled by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(false) }
    var isLyricsActive by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val progressFraction = (currentSeconds.toFloat() / track.durationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NowPlayingPalette.BackgroundTop,
                        NowPlayingPalette.BackgroundBottom
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopNavigationBar(
                onCollapseClick = {},
                onDeviceClick = {},
                onQueueClick = {}
            )

            Spacer(modifier = Modifier.height(22.dp))

            AlbumArtworkCard(
                coverTitle = track.coverTitle,
                coverSubtitle = track.coverSubtitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

            Spacer(modifier = Modifier.height(26.dp))

            TrackHeaderRow(
                title = track.title,
                artist = track.artist,
                isLyricsActive = isLyricsActive,
                onLyricsClick = { isLyricsActive = !isLyricsActive },
                onMoreClick = {}
            )

            Spacer(modifier = Modifier.height(18.dp))

            PlaybackSeekBar(
                progress = progressFraction,
                onSeek = { fraction ->
                    currentSeconds = (fraction * track.durationSeconds)
                        .roundToInt()
                        .coerceIn(0, track.durationSeconds)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            TimeAndQualityRow(
                currentTime = formatSeconds(currentSeconds),
                totalTime = formatSeconds(track.durationSeconds),
                badgeText = track.audioBadge
            )

            Spacer(modifier = Modifier.height(22.dp))

            PrimaryTransportControls(
                isPlaying = isPlaying,
                onPreviousClick = { currentSeconds = 0 },
                onPlayPauseClick = { isPlaying = !isPlaying },
                onNextClick = { currentSeconds = 0 }
            )

            Spacer(modifier = Modifier.height(26.dp))

            BottomUtilityDock(
                isShuffleEnabled = isShuffleEnabled,
                isRepeatEnabled = isRepeatEnabled,
                isFavorite = isFavorite,
                onShuffleClick = { isShuffleEnabled = !isShuffleEnabled },
                onRepeatClick = { isRepeatEnabled = !isRepeatEnabled },
                onFavoriteClick = { isFavorite = !isFavorite }
            )

            Spacer(modifier = Modifier.height(12.dp))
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
                .size(40.dp)
                .clip(CircleShape)
                .background(NowPlayingPalette.SoftMintPill)
                .clickable(onClick = onCollapseClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Collapse Player",
                tint = NowPlayingPalette.DeepForestInk,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = "Now Playing",
            color = NowPlayingPalette.DeepForestInk,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.2).sp,
            modifier = Modifier.weight(1f)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(40.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            bottomStart = 20.dp,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp
                        )
                    )
                    .background(NowPlayingPalette.SoftMintPill)
                    .clickable(onClick = onDeviceClick),
                contentAlignment = Alignment.Center
            ) {
                DeviceSpeakerIcon(
                    tint = NowPlayingPalette.DeepForestInk,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(40.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 6.dp,
                            bottomStart = 6.dp,
                            topEnd = 20.dp,
                            bottomEnd = 20.dp
                        )
                    )
                    .background(NowPlayingPalette.SoftMintPill)
                    .clickable(onClick = onQueueClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.QueueMusic,
                    contentDescription = "Up Next Queue",
                    tint = NowPlayingPalette.DeepForestInk,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun AlbumArtworkCard(
    coverTitle: String,
    coverSubtitle: String,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = Color(0x440D3326),
                spotColor = Color(0x550D3326)
            )
            .clip(cardShape)
            .background(NowPlayingPalette.ArtworkSkyMid)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val horizonY = h * 0.67f

            // Sky backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NowPlayingPalette.ArtworkSkyTop,
                        NowPlayingPalette.ArtworkSkyMid,
                        Color(0xFF3A524B)
                    ),
                    startY = 0f,
                    endY = horizonY
                ),
                size = Size(w, horizonY)
            )

            // Glossy water reflection floor
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NowPlayingPalette.ArtworkWater,
                        NowPlayingPalette.ArtworkWaterGlow,
                        Color(0xFF283B35)
                    ),
                    startY = horizonY,
                    endY = h
                ),
                topLeft = Offset(0f, horizonY),
                size = Size(w, h - horizonY)
            )

            // Subtle misty horizon band
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x2856736A),
                        Color(0x5584A198),
                        Color(0x2856736A)
                    )
                ),
                topLeft = Offset(0f, horizonY - h * 0.025f),
                size = Size(w, h * 0.05f)
            )

            // Left background surreal house
            val houseWallPath = Path().apply {
                moveTo(0f, h * 0.48f)
                lineTo(w * 0.16f, h * 0.44f)
                lineTo(w * 0.27f, h * 0.51f)
                lineTo(w * 0.27f, horizonY)
                lineTo(0f, horizonY)
                close()
            }
            drawPath(
                path = houseWallPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF83A096), Color(0xFF4A635B)),
                    startY = h * 0.44f,
                    endY = horizonY
                )
            )
            drawRect(
                color = Color(0xFF2C3E38),
                topLeft = Offset(w * 0.10f, h * 0.56f),
                size = Size(w * 0.045f, h * 0.06f)
            )
            // Dark cutout on house roof
            drawOval(
                color = NowPlayingPalette.ArtworkVoidPatch,
                topLeft = Offset(w * 0.11f, h * 0.46f),
                size = Size(w * 0.085f, h * 0.06f)
            )

            // Left puff tree
            drawLine(
                color = NowPlayingPalette.ArtworkSilhouette,
                start = Offset(w * 0.09f, h * 0.46f),
                end = Offset(w * 0.11f, h * 0.34f),
                strokeWidth = w * 0.024f,
                cap = StrokeCap.Round
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF7D9A90), Color(0xFF2B3E38)),
                    center = Offset(w * 0.11f, h * 0.28f),
                    radius = w * 0.12f
                ),
                radius = w * 0.095f,
                center = Offset(w * 0.11f, h * 0.29f)
            )
            drawCircle(
                color = Color(0xFF425952),
                radius = w * 0.065f,
                center = Offset(w * 0.04f, h * 0.33f)
            )
            drawOval(
                color = NowPlayingPalette.ArtworkVoidPatch,
                topLeft = Offset(w * 0.09f, h * 0.26f),
                size = Size(w * 0.07f, h * 0.05f)
            )

            // Right stylized glossy tree & foliage
            drawLine(
                color = Color(0xFF4E6B61),
                start = Offset(w * 0.77f, horizonY),
                end = Offset(w * 0.78f, h * 0.25f),
                strokeWidth = w * 0.045f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF334942),
                start = Offset(w * 0.90f, horizonY),
                end = Offset(w * 0.89f, h * 0.32f),
                strokeWidth = w * 0.032f,
                cap = StrokeCap.Round
            )
            val rightCanopyCenters = listOf(
                Offset(w * 0.62f, h * 0.12f) to w * 0.10f,
                Offset(w * 0.76f, h * 0.09f) to w * 0.14f,
                Offset(w * 0.90f, h * 0.16f) to w * 0.15f,
                Offset(w * 0.74f, h * 0.22f) to w * 0.12f,
                Offset(w * 0.92f, h * 0.30f) to w * 0.11f
            )
            rightCanopyCenters.forEach { (center, radius) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF7B9A90), Color(0xFF283B35)),
                        center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                        radius = radius * 1.4f
                    ),
                    radius = radius,
                    center = center
                )
            }
            // Dark void cutouts on right tree
            drawOval(
                color = NowPlayingPalette.ArtworkVoidPatch,
                topLeft = Offset(w * 0.69f, h * 0.14f),
                size = Size(w * 0.13f, h * 0.10f)
            )
            drawOval(
                color = NowPlayingPalette.ArtworkVoidPatch,
                topLeft = Offset(w * 0.755f, h * 0.45f),
                size = Size(w * 0.035f, h * 0.08f)
            )

            // Reflection under central figures
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x66111B18),
                        Color(0x33D87893),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(w * 0.40f, horizonY),
                size = Size(w * 0.19f, h * 0.26f)
            )

            // Standing dark sage male figure (right of center pair)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF637E75), Color(0xFF273933)),
                    center = Offset(w * 0.495f, h * 0.28f),
                    radius = w * 0.04f
                ),
                radius = w * 0.028f,
                center = Offset(w * 0.50f, h * 0.285f)
            )
            val maleTorso = Path().apply {
                moveTo(w * 0.47f, h * 0.32f)
                lineTo(w * 0.535f, h * 0.32f)
                lineTo(w * 0.545f, h * 0.49f)
                lineTo(w * 0.535f, h * 0.68f)
                lineTo(w * 0.485f, h * 0.68f)
                lineTo(w * 0.47f, h * 0.49f)
                close()
            }
            drawPath(
                path = maleTorso,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF2A3D37), Color(0xFF658278))
                )
            )
            drawOval(
                color = NowPlayingPalette.ArtworkVoidPatch,
                topLeft = Offset(w * 0.50f, h * 0.34f),
                size = Size(w * 0.025f, h * 0.045f)
            )

            // Standing pink dress figure (foreground embracing)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF3A7BC), NowPlayingPalette.ArtworkPinkShadow),
                    center = Offset(w * 0.46f, h * 0.325f),
                    radius = w * 0.035f
                ),
                radius = w * 0.025f,
                center = Offset(w * 0.465f, h * 0.33f)
            )
            // Dress torso + flared skirt
            val pinkDressPath = Path().apply {
                moveTo(w * 0.44f, h * 0.365f)
                lineTo(w * 0.49f, h * 0.365f)
                lineTo(w * 0.485f, h * 0.445f)
                lineTo(w * 0.51f, h * 0.525f)
                lineTo(w * 0.405f, h * 0.525f)
                lineTo(w * 0.435f, h * 0.445f)
                close()
            }
            drawPath(
                path = pinkDressPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        NowPlayingPalette.ArtworkPinkDress,
                        NowPlayingPalette.ArtworkPinkShadow
                    )
                )
            )
            // Embracing arm
            drawLine(
                color = NowPlayingPalette.ArtworkPinkDress,
                start = Offset(w * 0.46f, h * 0.385f),
                end = Offset(w * 0.525f, h * 0.365f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )
            // Legs
            drawLine(
                color = NowPlayingPalette.ArtworkPinkDress,
                start = Offset(w * 0.45f, h * 0.52f),
                end = Offset(w * 0.45f, h * 0.685f),
                strokeWidth = w * 0.021f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = NowPlayingPalette.ArtworkPinkShadow,
                start = Offset(w * 0.476f, h * 0.52f),
                end = Offset(w * 0.488f, h * 0.685f),
                strokeWidth = w * 0.020f,
                cap = StrokeCap.Round
            )
        }

        Text(
            text = coverTitle,
            color = Color(0xFFF3F6F4),
            fontSize = 18.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 34.dp)
        )

        Text(
            text = coverSubtitle,
            color = Color(0xFFE7ECE9),
            fontSize = 10.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Normal,
            letterSpacing = 1.6.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
        )
    }
}

@Composable
private fun TrackHeaderRow(
    title: String,
    artist: String,
    isLyricsActive: Boolean,
    onLyricsClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val lyricsBg by animateColorAsState(
        targetValue = if (isLyricsActive) {
            NowPlayingPalette.SoftMintPillPressed
        } else {
            NowPlayingPalette.SoftMintPill
        },
        label = "lyricsBg"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = NowPlayingPalette.DeepForestInk,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = artist,
                color = NowPlayingPalette.SecondaryForestInk,
                fontSize = 17.sp,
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
                    .width(48.dp)
                    .height(40.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 20.dp,
                            bottomStart = 20.dp,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp
                        )
                    )
                    .background(lyricsBg)
                    .clickable(onClick = onLyricsClick),
                contentAlignment = Alignment.Center
            ) {
                LyricsBubbleIcon(
                    tint = NowPlayingPalette.DeepForestInk,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(40.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 6.dp,
                            bottomStart = 6.dp,
                            topEnd = 20.dp,
                            bottomEnd = 20.dp
                        )
                    )
                    .background(NowPlayingPalette.SoftMintPill)
                    .clickable(onClick = onMoreClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More Options",
                    tint = NowPlayingPalette.DeepForestInk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PlaybackSeekBar(
    progress: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(26.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeek(fraction)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeek(fraction)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
        ) {
            val trackHeight = 3.5.dp.toPx()
            val thumbRadius = 7.dp.toPx()
            val centerY = size.height / 2f
            val usableWidth = (size.width - thumbRadius * 2f).coerceAtLeast(1f)
            val thumbX = thumbRadius + usableWidth * progress.coerceIn(0f, 1f)

            // Inactive track
            drawLine(
                color = NowPlayingPalette.SeekInactive,
                start = Offset(thumbRadius, centerY),
                end = Offset(size.width - thumbRadius, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            // Active track
            drawLine(
                color = NowPlayingPalette.SeekActive,
                start = Offset(thumbRadius, centerY),
                end = Offset(thumbX, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            // Thumb
            drawCircle(
                color = NowPlayingPalette.SeekActive,
                radius = thumbRadius,
                center = Offset(thumbX, centerY)
            )
        }
    }
}

@Composable
private fun TimeAndQualityRow(
    currentTime: String,
    totalTime: String,
    badgeText: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = currentTime,
            style = TextStyle(
                color = NowPlayingPalette.DeepForestInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum"
            )
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(NowPlayingPalette.BadgeSurface)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeText,
                color = NowPlayingPalette.BadgeText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp
            )
        }

        Text(
            text = totalTime,
            style = TextStyle(
                color = NowPlayingPalette.DeepForestInk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

@Composable
private fun PrimaryTransportControls(
    isPlaying: Boolean,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(96.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(NowPlayingPalette.TransportGreen)
                .clickable(onClick = onPreviousClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous Track",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }

        Box(
            modifier = Modifier
                .width(88.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(NowPlayingPalette.CenterControlBlue)
                .clickable(onClick = onPlayPauseClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = NowPlayingPalette.CenterControlIcon,
                modifier = Modifier.size(32.dp)
            )
        }

        Box(
            modifier = Modifier
                .width(96.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(NowPlayingPalette.TransportGreen)
                .clickable(onClick = onNextClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next Track",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun BottomUtilityDock(
    isShuffleEnabled: Boolean,
    isRepeatEnabled: Boolean,
    isFavorite: Boolean,
    onShuffleClick: () -> Unit,
    onRepeatClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val shuffleBg by animateColorAsState(
        targetValue = if (isShuffleEnabled) {
            NowPlayingPalette.DockSegmentActive
        } else {
            NowPlayingPalette.DockSegmentSurface
        },
        label = "shuffleBg"
    )
    val repeatBg by animateColorAsState(
        targetValue = if (isRepeatEnabled) {
            NowPlayingPalette.DockSegmentActive
        } else {
            NowPlayingPalette.DockSegmentSurface
        },
        label = "repeatBg"
    )
    val favoriteBg by animateColorAsState(
        targetValue = if (isFavorite) {
            NowPlayingPalette.DockSegmentActive
        } else {
            NowPlayingPalette.DockSegmentSurface
        },
        label = "favoriteBg"
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = NowPlayingPalette.DockOuterSurface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(78.dp)
                    .height(46.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 23.dp,
                            bottomStart = 23.dp,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp
                        )
                    )
                    .background(shuffleBg)
                    .clickable(onClick = onShuffleClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = NowPlayingPalette.DockIconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(78.dp)
                    .height(46.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(repeatBg)
                    .clickable(onClick = onRepeatClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Repeat,
                    contentDescription = "Repeat",
                    tint = NowPlayingPalette.DockIconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(78.dp)
                    .height(46.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 6.dp,
                            bottomStart = 6.dp,
                            topEnd = 23.dp,
                            bottomEnd = 23.dp
                        )
                    )
                    .background(favoriteBg)
                    .clickable(onClick = onFavoriteClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) NowPlayingPalette.DeepForestInk else NowPlayingPalette.DockIconTint,
                    modifier = Modifier.size(20.dp)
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
        val strokeWidth = 1.7.dp.toPx()
        // Phone / media device outline on the left
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.14f, size.height * 0.14f),
            size = Size(size.width * 0.46f, size.height * 0.72f),
            cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        // Tiny speaker dot inside phone
        drawCircle(
            color = tint,
            radius = 1.2.dp.toPx(),
            center = Offset(size.width * 0.37f, size.height * 0.66f)
        )
        // Speaker cone / audio arc on the right
        val wavePath = Path().apply {
            moveTo(size.width * 0.62f, size.height * 0.43f)
            lineTo(size.width * 0.75f, size.height * 0.34f)
            lineTo(size.width * 0.75f, size.height * 0.66f)
            lineTo(size.width * 0.62f, size.height * 0.57f)
            close()
        }
        drawPath(
            path = wavePath,
            color = tint,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round)
        )
        drawArc(
            color = tint,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(size.width * 0.66f, size.height * 0.32f),
            size = Size(size.width * 0.24f, size.height * 0.36f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun LyricsBubbleIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.7.dp.toPx()
        // Speech bubble body
        val bubblePath = Path().apply {
            moveTo(size.width * 0.20f, size.height * 0.18f)
            lineTo(size.width * 0.68f, size.height * 0.18f)
            lineTo(size.width * 0.68f, size.height * 0.68f)
            lineTo(size.width * 0.36f, size.height * 0.68f)
            lineTo(size.width * 0.20f, size.height * 0.84f)
            close()
        }
        drawPath(
            path = bubblePath,
            color = tint,
            style = Stroke(width = strokeWidth, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )
        // Lyric lines inside bubble
        drawLine(
            color = tint,
            start = Offset(size.width * 0.32f, size.height * 0.36f),
            end = Offset(size.width * 0.56f, size.height * 0.36f),
            strokeWidth = strokeWidth * 0.9f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.32f, size.height * 0.50f),
            end = Offset(size.width * 0.50f, size.height * 0.50f),
            strokeWidth = strokeWidth * 0.9f,
            cap = StrokeCap.Round
        )
        // Small eighth note on top-right
        drawCircle(
            color = tint,
            radius = 1.9.dp.toPx(),
            center = Offset(size.width * 0.78f, size.height * 0.46f)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.84f, size.height * 0.45f),
            end = Offset(size.width * 0.84f, size.height * 0.18f),
            strokeWidth = strokeWidth * 0.9f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.84f, size.height * 0.18f),
            end = Offset(size.width * 0.94f, size.height * 0.23f),
            strokeWidth = strokeWidth * 0.9f,
            cap = StrokeCap.Round
        )
    }
}

private fun formatSeconds(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    val mm = minutes.toString().padStart(2, '0')
    val ss = seconds.toString().padStart(2, '0')
    return "$mm:$ss"
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NowPlayingScreenPreview() {
    MaterialTheme {
        NowPlayingScreen()
    }
}
```

### 关键还原细节
1. **Material 3 Expressive 色彩与异形按钮组**：精准提取了鼠尾草薄荷绿渐变背景（`#91CCB3` → `#89C4AC`）、深森林绿主文字（`#104936`）以及核心控制区的“两胶囊夹一圆角矩形”组合（两侧 `#155A44` 全圆角胶囊切歌键 + 中央 `#BACFEA` 柔和粉蓝 `22.dp` 方圆形暂停键）。
2. **分段式非对称圆角胶囊（Segmented Pill Groups）**：顶部右侧的设备/队列双键、歌曲信息右侧的歌词/更多双键，以及底部包裹在 `#EDF2EF` 浅色外胶囊中的“随机/循环/收藏”三段式Dock，均采用外侧大圆角（`20.dp`/`23.dp`）+ 内侧小圆角（`6.dp`）的非对称圆角与 `3.dp`~`4.dp` 间距精确还原。
3. **Canvas 自绘封面氛围、可拖拽进度条与专属图标**：专辑封面接近原图青灰水面反光与粉色剪影色调并使用衬线字距排版；进度条、`HI-RES LOSSLESS` 等宽数字时间栏以及“设备扬声”“歌词气泡音符”图标均通过 `Canvas` 自定义绘制，同时兼顾状态栏/导航栏安全区与小屏滚动支持。