```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// Exact color palette extracted from the design
private object NowPlayingColors {
    val BackgroundTop = Color(0xFF84C5A9)
    val BackgroundBottom = Color(0xFF83C3A7)
    val SurfaceChip = Color(0xFFC2E3D4)
    val PrimaryText = Color(0xFF0A4A37)
    val SecondaryText = Color(0xFF286553)
    val IconDark = Color(0xFF0D4D3A)
    val TrackActive = Color(0xFF0E6049)
    val TrackInactive = Color(0xFF69AE93)
    val BadgeBackground = Color(0xFF72B59A)
    val BadgeText = Color(0xFF155442)
    val ControlSecondaryBg = Color(0xFF12634C)
    val ControlSecondaryIcon = Color(0xFFEAF6F1)
    val PlayPauseBg = Color(0xFFB3CDE6)
    val PlayPauseIcon = Color(0xFF082238)
    val BottomDockOuter = Color(0xFFE0F0E9)
    val BottomDockItem = Color(0xFFC8DED5)
    val BottomDockItemActive = Color(0xFFB2D2C5)
    val BottomDockIcon = Color(0xFF10241D)
}

data class TrackMockData(
    val title: String,
    val artist: String,
    val artworkTitle: String,
    val artworkArtist: String,
    val qualityBadge: String,
    val totalDurationSeconds: Int,
    val initialProgressSeconds: Int
)

private val SampleTrack = TrackMockData(
    title = "Husn",
    artist = "Anuv Jain",
    artworkTitle = "H U S N",
    artworkArtist = "ANUV JAIN",
    qualityBadge = "HI-RES LOSSLESS",
    totalDurationSeconds = 217, // 03:37
    initialProgressSeconds = 4  // 00:04
)

@Composable
fun NowPlayingScreen(
    track: TrackMockData = SampleTrack
) {
    var isPlaying by remember { mutableStateOf(true) }
    var isShuffleEnabled by remember { mutableStateOf(false) }
    var isRepeatEnabled by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(false) }
    var progress by remember {
        mutableFloatStateOf(track.initialProgressSeconds.toFloat() / track.totalDurationSeconds.toFloat())
    }

    val currentSeconds = (progress * track.totalDurationSeconds).roundToInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NowPlayingColors.BackgroundTop,
                        NowPlayingColors.BackgroundBottom
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopNavigationBar(
                onDismissClick = {},
                onDeviceClick = {},
                onQueueClick = {}
            )

            Spacer(modifier = Modifier.height(22.dp))

            HusnAlbumArtwork(
                artworkTitle = track.artworkTitle,
                artworkArtist = track.artworkArtist,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

            Spacer(modifier = Modifier.height(26.dp))

            TrackHeaderRow(
                title = track.title,
                artist = track.artist,
                onLyricsClick = {},
                onMoreClick = {}
            )

            Spacer(modifier = Modifier.height(22.dp))

            ExpressiveSeekBar(
                progress = progress,
                onProgressChange = { progress = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            TimeAndQualityRow(
                currentTime = formatDuration(currentSeconds),
                totalTime = formatDuration(track.totalDurationSeconds),
                qualityLabel = track.qualityBadge
            )

            Spacer(modifier = Modifier.height(24.dp))

            PrimaryPlaybackControls(
                isPlaying = isPlaying,
                onPreviousClick = { progress = 0f },
                onPlayPauseClick = { isPlaying = !isPlaying },
                onNextClick = { progress = 0f }
            )

            Spacer(modifier = Modifier.height(22.dp))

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
    onDismissClick: () -> Unit,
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
                .background(NowPlayingColors.SurfaceChip)
                .clickable(onClick = onDismissClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Collapse",
                tint = NowPlayingColors.IconDark,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = "Now Playing",
            color = NowPlayingColors.PrimaryText,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 44.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 22.dp,
                            bottomStart = 22.dp,
                            topEnd = 8.dp,
                            bottomEnd = 8.dp
                        )
                    )
                    .background(NowPlayingColors.SurfaceChip)
                    .clickable(onClick = onDeviceClick),
                contentAlignment = Alignment.Center
            ) {
                DeviceOutputIcon(
                    tint = NowPlayingColors.IconDark,
                    modifier = Modifier.size(22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 44.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 8.dp,
                            bottomStart = 8.dp,
                            topEnd = 22.dp,
                            bottomEnd = 22.dp
                        )
                    )
                    .background(NowPlayingColors.SurfaceChip)
                    .clickable(onClick = onQueueClick),
                contentAlignment = Alignment.Center
            ) {
                QueueMusicIcon(
                    tint = NowPlayingColors.IconDark,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun HusnAlbumArtwork(
    artworkTitle: String,
    artworkArtist: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF476A60))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Sky & atmospheric background gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF4C7267),
                        0.55f to Color(0xFF567A70),
                        0.72f to Color(0xFF345249),
                        1.0f to Color(0xFF28423A)
                    )
                )
            )

            // Subtle misty horizon glow
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x557EA396), Color.Transparent),
                    center = Offset(w * 0.45f, h * 0.56f),
                    radius = w * 0.55f
                )
            )

            // Left surreal tree
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF8CB6A6), Color(0xFF2D4B42), Color(0xFF193029)),
                    center = Offset(w * 0.04f, h * 0.25f),
                    radius = w * 0.19f
                ),
                radius = w * 0.15f,
                center = Offset(w * 0.07f, h * 0.30f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF9AC4B4), Color(0xFF37594F)),
                    center = Offset(w * 0.02f, h * 0.20f),
                    radius = w * 0.11f
                ),
                radius = w * 0.09f,
                center = Offset(w * 0.04f, h * 0.23f)
            )
            // Dark void patch on left tree
            drawOval(
                color = Color(0xFF070C0A),
                topLeft = Offset(w * 0.06f, h * 0.22f),
                size = Size(w * 0.11f, h * 0.07f)
            )

            // Small stylized house on the left
            val roofPath = Path().apply {
                moveTo(0f, h * 0.44f)
                lineTo(w * 0.18f, h * 0.44f)
                lineTo(w * 0.28f, h * 0.55f)
                lineTo(0f, h * 0.55f)
                close()
            }
            drawPath(
                path = roofPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF86ABA0), Color(0xFF56786E)),
                    startY = h * 0.44f,
                    endY = h * 0.56f
                )
            )
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF3E5E54), Color(0xFF54766B), Color(0xFF2C453D)),
                    startX = 0f,
                    endX = w * 0.25f
                ),
                topLeft = Offset(0f, h * 0.54f),
                size = Size(w * 0.25f, h * 0.14f)
            )
            // Dark cutout on house roof
            val houseVoid = Path().apply {
                moveTo(w * 0.14f, h * 0.44f)
                lineTo(w * 0.22f, h * 0.49f)
                lineTo(w * 0.20f, h * 0.58f)
                lineTo(w * 0.11f, h * 0.52f)
                close()
            }
            drawPath(houseVoid, color = Color(0xFF060B09))

            // Right large surreal tree trunk
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF2A443C), Color(0xFF6A9285), Color(0xFF1D332C)),
                    startX = w * 0.87f,
                    endX = w * 0.96f
                ),
                topLeft = Offset(w * 0.87f, h * 0.28f),
                size = Size(w * 0.08f, h * 0.44f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // Void on tree trunk
            drawOval(
                color = Color(0xFF050A08),
                topLeft = Offset(w * 0.89f, h * 0.50f),
                size = Size(w * 0.055f, h * 0.15f)
            )

            // Right canopy glossy spheres
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF9AC3B3), Color(0xFF315247), Color(0xFF142721)),
                    center = Offset(w * 0.62f, h * 0.08f),
                    radius = w * 0.22f
                ),
                radius = w * 0.17f,
                center = Offset(w * 0.69f, h * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF8BB3A4), Color(0xFF254138), Color(0xFF0E1D18)),
                    center = Offset(w * 0.86f, h * 0.10f),
                    radius = w * 0.28f
                ),
                radius = w * 0.23f,
                center = Offset(w * 0.89f, h * 0.16f)
            )
            // Large dark void inside right canopy
            drawOval(
                color = Color(0xFF040806),
                topLeft = Offset(w * 0.72f, h * 0.07f),
                size = Size(w * 0.18f, h * 0.15f)
            )

            // Reflective wet ground plane
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2E4940),
                        Color(0xFF476A5F),
                        Color(0xFF263F37),
                        Color(0xFF1F362F)
                    ),
                    startY = h * 0.68f,
                    endY = h
                ),
                topLeft = Offset(0f, h * 0.68f),
                size = Size(w, h * 0.32f)
            )

            // Ground subtle dark puddles / horizon streaks
            drawOval(
                color = Color(0xAA0C1814),
                topLeft = Offset(-w * 0.05f, h * 0.76f),
                size = Size(w * 0.36f, h * 0.03f)
            )
            drawOval(
                color = Color(0x880C1814),
                topLeft = Offset(w * 0.67f, h * 0.81f),
                size = Size(w * 0.38f, h * 0.025f)
            )

            // Soft reflection of pink figure on glossy floor
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x66E46B91), Color.Transparent),
                    startY = h * 0.80f,
                    endY = h * 0.96f
                ),
                topLeft = Offset(w * 0.43f, h * 0.80f),
                size = Size(w * 0.12f, h * 0.16f)
            )

            // Glossy sage-green male figure (right of couple)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF2F4B42), Color(0xFF6B8E81), Color(0xFF3B5A50)),
                    startX = w * 0.48f,
                    endX = w * 0.56f
                ),
                topLeft = Offset(w * 0.485f, h * 0.33f),
                size = Size(w * 0.072f, h * 0.47f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            // Male head
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF6D9184), Color(0xFF2A443B)),
                    center = Offset(w * 0.50f, h * 0.29f),
                    radius = w * 0.06f
                ),
                topLeft = Offset(w * 0.47f, h * 0.27f),
                size = Size(w * 0.062f, h * 0.078f)
            )
            // Dark void cutouts on male figure
            drawOval(
                color = Color(0xFF0A110F),
                topLeft = Offset(w * 0.505f, h * 0.32f),
                size = Size(w * 0.032f, h * 0.075f)
            )
            drawOval(
                color = Color(0xFF0A110F),
                topLeft = Offset(w * 0.495f, h * 0.58f),
                size = Size(w * 0.042f, h * 0.12f)
            )

            // Pink female figure hugging him (left of couple)
            // Legs
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFBD3C65), Color(0xFFF78FB0), Color(0xFFD6547C)),
                    startX = w * 0.44f,
                    endX = w * 0.50f
                ),
                topLeft = Offset(w * 0.448f, h * 0.62f),
                size = Size(w * 0.046f, h * 0.19f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // Skirt flare
            val skirtPath = Path().apply {
                moveTo(w * 0.445f, h * 0.50f)
                lineTo(w * 0.492f, h * 0.50f)
                lineTo(w * 0.520f, h * 0.635f)
                lineTo(w * 0.402f, h * 0.625f)
                close()
            }
            drawPath(
                path = skirtPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFC23F69), Color(0xFFF682A5), Color(0xFFE05D84)),
                    startX = w * 0.40f,
                    endX = w * 0.52f
                )
            )
            // Torso
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFC8456E), Color(0xFFF992B2)),
                    startX = w * 0.435f,
                    endX = w * 0.505f
                ),
                topLeft = Offset(w * 0.438f, h * 0.40f),
                size = Size(w * 0.062f, h * 0.12f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            // Embracing arm
            drawLine(
                color = Color(0xFFF481A4),
                start = Offset(w * 0.465f, h * 0.43f),
                end = Offset(w * 0.545f, h * 0.46f),
                strokeWidth = w * 0.028f,
                cap = StrokeCap.Round
            )
            // Female head
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFB2C9), Color(0xFFD6517B)),
                    center = Offset(w * 0.475f, h * 0.355f),
                    radius = w * 0.048f
                ),
                topLeft = Offset(w * 0.445f, h * 0.335f),
                size = Size(w * 0.062f, h * 0.068f)
            )
        }

        // Top artwork title: "H U S N"
        Text(
            text = artworkTitle,
            color = Color(0xFFEAF4EF),
            fontSize = 18.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Normal,
            letterSpacing = 7.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp)
        )

        // Bottom artwork artist: "ANUV JAIN"
        Text(
            text = artworkArtist,
            color = Color(0xFFDCEBE4),
            fontSize = 11.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Normal,
            letterSpacing = 3.5.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        )
    }
}

@Composable
private fun TrackHeaderRow(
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
                color = NowPlayingColors.PrimaryText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = artist,
                color = NowPlayingColors.SecondaryText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 46.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 23.dp,
                            bottomStart = 23.dp,
                            topEnd = 8.dp,
                            bottomEnd = 8.dp
                        )
                    )
                    .background(NowPlayingColors.SurfaceChip)
                    .clickable(onClick = onLyricsClick),
                contentAlignment = Alignment.Center
            ) {
                LyricsBubbleIcon(
                    tint = NowPlayingColors.IconDark,
                    modifier = Modifier.size(22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 46.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 8.dp,
                            bottomStart = 8.dp,
                            topEnd = 23.dp,
                            bottomEnd = 23.dp
                        )
                    )
                    .background(NowPlayingColors.SurfaceChip)
                    .clickable(onClick = onMoreClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More options",
                    tint = NowPlayingColors.IconDark,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpressiveSeekBar(
    progress: Float,
    onProgressChange: (Float) -> Unit
) {
    var trackWidthPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val newProgress = (offset.x / trackWidthPx).coerceIn(0f, 1f)
                    onProgressChange(newProgress)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val newProgress = (change.position.x / trackWidthPx).coerceIn(0f, 1f)
                    onProgressChange(newProgress)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerY = size.height / 2f
            val thumbRadius = 8.dp.toPx()
            val trackHeight = 4.dp.toPx()
            val usableWidth = (size.width - thumbRadius * 2).coerceAtLeast(1f)
            val thumbX = thumbRadius + usableWidth * progress.coerceIn(0f, 1f)

            // Inactive track
            drawLine(
                color = NowPlayingColors.TrackInactive,
                start = Offset(thumbRadius, centerY),
                end = Offset(size.width - thumbRadius / 2f, centerY),
                strokeWidth = trackHeight,
                cap = StrokeCap.Round
            )

            // Active track
            if (thumbX > thumbRadius) {
                drawLine(
                    color = NowPlayingColors.TrackActive,
                    start = Offset(thumbRadius, centerY),
                    end = Offset(thumbX, centerY),
                    strokeWidth = trackHeight,
                    cap = StrokeCap.Round
                )
            }

            // End stop indicator dot (M3 Expressive style)
            drawCircle(
                color = NowPlayingColors.TrackActive,
                radius = 1.8.dp.toPx(),
                center = Offset(size.width - 2.dp.toPx(), centerY)
            )

            // Circular thumb
            drawCircle(
                color = NowPlayingColors.TrackActive,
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
    qualityLabel: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = currentTime,
            color = NowPlayingColors.PrimaryText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(NowPlayingColors.BadgeBackground)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = qualityLabel,
                color = NowPlayingColors.BadgeText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp
            )
        }

        Text(
            text = totalTime,
            color = NowPlayingColors.PrimaryText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Previous Track Pill Button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(78.dp)
                .clip(RoundedCornerShape(39.dp))
                .background(NowPlayingColors.ControlSecondaryBg)
                .clickable(onClick = onPreviousClick),
            contentAlignment = Alignment.Center
        ) {
            SkipPreviousIcon(
                tint = NowPlayingColors.ControlSecondaryIcon,
                modifier = Modifier.size(26.dp)
            )
        }

        // Center Play/Pause Rounded Squircle Button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(78.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(NowPlayingColors.PlayPauseBg)
                .clickable(onClick = onPlayPauseClick),
            contentAlignment = Alignment.Center
        ) {
            if (isPlaying) {
                PauseBarsIcon(
                    tint = NowPlayingColors.PlayPauseIcon,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                PlayTriangleIcon(
                    tint = NowPlayingColors.PlayPauseIcon,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Next Track Pill Button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(78.dp)
                .clip(RoundedCornerShape(39.dp))
                .background(NowPlayingColors.ControlSecondaryBg)
                .clickable(onClick = onNextClick),
            contentAlignment = Alignment.Center
        ) {
            SkipNextIcon(
                tint = NowPlayingColors.ControlSecondaryIcon,
                modifier = Modifier.size(26.dp)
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(50))
            .background(NowPlayingColors.BottomDockOuter)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Shuffle Button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 25.dp,
                        bottomStart = 25.dp,
                        topEnd = 8.dp,
                        bottomEnd = 8.dp
                    )
                )
                .background(
                    if (isShuffleEnabled) NowPlayingColors.BottomDockItemActive
                    else NowPlayingColors.BottomDockItem
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onShuffleClick
                ),
            contentAlignment = Alignment.Center
        ) {
            ShuffleIcon(
                tint = NowPlayingColors.BottomDockIcon,
                modifier = Modifier.size(20.dp)
            )
        }

        // Repeat Button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isRepeatEnabled) NowPlayingColors.BottomDockItemActive
                    else NowPlayingColors.BottomDockItem
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onRepeatClick
                ),
            contentAlignment = Alignment.Center
        ) {
            RepeatIcon(
                tint = NowPlayingColors.BottomDockIcon,
                modifier = Modifier.size(20.dp)
            )
        }

        // Favorite Button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 8.dp,
                        bottomStart = 8.dp,
                        topEnd = 25.dp,
                        bottomEnd = 25.dp
                    )
                )
                .background(
                    if (isFavorite) NowPlayingColors.BottomDockItemActive
                    else NowPlayingColors.BottomDockItem
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFavoriteClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorite",
                tint = NowPlayingColors.BottomDockIcon,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

// Custom Canvas vector icons for exact visual match without external icon dependencies

@Composable
private fun DeviceOutputIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height

        // Phone outline
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.14f, h * 0.12f),
            size = Size(w * 0.48f, h * 0.76f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            style = stroke
        )
        // Small speaker triangle on bottom right
        val speaker = Path().apply {
            moveTo(w * 0.54f, h * 0.62f)
            lineTo(w * 0.72f, h * 0.48f)
            lineTo(w * 0.72f, h * 0.84f)
            lineTo(w * 0.54f, h * 0.70f)
            close()
        }
        drawPath(speaker, color = tint, style = stroke)
        // Sound wave arc
        drawArc(
            color = tint,
            startAngle = -50f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(w * 0.68f, h * 0.48f),
            size = Size(w * 0.24f, h * 0.36f),
            style = stroke
        )
    }
}

@Composable
private fun QueueMusicIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = 2.dp.toPx()
        val w = size.width
        val h = size.height

        // Three horizontal playlist lines
        drawLine(tint, Offset(w * 0.12f, h * 0.26f), Offset(w * 0.66f, h * 0.26f), strokeWidth, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.12f, h * 0.48f), Offset(w * 0.56f, h * 0.48f), strokeWidth, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.12f, h * 0.70f), Offset(w * 0.46f, h * 0.70f), strokeWidth, StrokeCap.Round)

        // Music note on the right
        drawLine(tint, Offset(w * 0.76f, h * 0.32f), Offset(w * 0.76f, h * 0.74f), strokeWidth, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.76f, h * 0.32f), Offset(w * 0.90f, h * 0.28f), strokeWidth, StrokeCap.Round)
        drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.68f, h * 0.75f))
    }
}

@Composable
private fun LyricsBubbleIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height

        // Speech bubble box with bottom-left tail
        val bubble = Path().apply {
            moveTo(w * 0.14f, h * 0.24f)
            lineTo(w * 0.66f, h * 0.24f)
            lineTo(w * 0.66f, h * 0.72f)
            lineTo(w * 0.30f, h * 0.72f)
            lineTo(w * 0.14f, h * 0.86f)
            close()
        }
        drawPath(bubble, color = tint, style = stroke)

        // Two lyric text lines inside bubble
        val lineStroke = 1.6.dp.toPx()
        drawLine(tint, Offset(w * 0.26f, h * 0.42f), Offset(w * 0.54f, h * 0.42f), lineStroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.26f, h * 0.56f), Offset(w * 0.46f, h * 0.56f), lineStroke, StrokeCap.Round)

        // Small music note at top right
        drawLine(tint, Offset(w * 0.82f, h * 0.16f), Offset(w * 0.82f, h * 0.44f), lineStroke, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.82f, h * 0.16f), Offset(w * 0.94f, h * 0.14f), lineStroke, StrokeCap.Round)
        drawCircle(tint, radius = w * 0.075f, center = Offset(w * 0.76f, h * 0.45f))
    }
}

@Composable
private fun SkipPreviousIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Left vertical bar
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.20f),
            size = Size(w * 0.11f, h * 0.60f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        // Left-pointing triangle
        val triangle = Path().apply {
            moveTo(w * 0.36f, h * 0.50f)
            lineTo(w * 0.80f, h * 0.20f)
            lineTo(w * 0.80f, h * 0.80f)
            close()
        }
        drawPath(triangle, color = tint)
    }
}

@Composable
private fun SkipNextIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Right-pointing triangle
        val triangle = Path().apply {
            moveTo(w * 0.64f, h * 0.50f)
            lineTo(w * 0.20f, h * 0.20f)
            lineTo(w * 0.20f, h * 0.80f)
            close()
        }
        drawPath(triangle, color = tint)

        // Right vertical bar
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.71f, h * 0.20f),
            size = Size(w * 0.11f, h * 0.60f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }
}

@Composable
private fun PauseBarsIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barWidth = w * 0.20f
        val barHeight = h * 0.62f
        val top = h * 0.19f
        val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.22f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = corner
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.58f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = corner
        )
    }
}

@Composable
private fun PlayTriangleIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.28f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.50f)
            lineTo(w * 0.28f, h * 0.82f)
            close()
        }
        drawPath(path, color = tint)
    }
}

@Composable
private fun ShuffleIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sw = 1.9.dp.toPx()
        val w = size.width
        val h = size.height

        // Diagonal line 1 (bottom-left to top-right)
        drawLine(tint, Offset(w * 0.16f, h * 0.76f), Offset(w * 0.82f, h * 0.22f), sw, StrokeCap.Round)
        // Diagonal line 2 (top-left to bottom-right, split around center)
        drawLine(tint, Offset(w * 0.16f, h * 0.24f), Offset(w * 0.42f, h * 0.44f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.58f, h * 0.56f), Offset(w * 0.82f, h * 0.76f), sw, StrokeCap.Round)

        // Arrowhead top-right
        drawLine(tint, Offset(w * 0.66f, h * 0.22f), Offset(w * 0.84f, h * 0.22f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.84f, h * 0.22f), Offset(w * 0.84f, h * 0.40f), sw, StrokeCap.Round)

        // Arrowhead bottom-right
        drawLine(tint, Offset(w * 0.66f, h * 0.78f), Offset(w * 0.84f, h * 0.78f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.84f, h * 0.78f), Offset(w * 0.84f, h * 0.60f), sw, StrokeCap.Round)
    }
}

@Composable
private fun RepeatIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sw = 1.9.dp.toPx()
        val w = size.width
        val h = size.height

        // Top loop path
        drawLine(tint, Offset(w * 0.20f, h * 0.46f), Offset(w * 0.20f, h * 0.28f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.20f, h * 0.28f), Offset(w * 0.80f, h * 0.28f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.68f, h * 0.16f), Offset(w * 0.82f, h * 0.28f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.68f, h * 0.40f), Offset(w * 0.82f, h * 0.28f), sw, StrokeCap.Round)

        // Bottom loop path
        drawLine(tint, Offset(w * 0.80f, h * 0.54f), Offset(w * 0.80f, h * 0.72f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.80f, h * 0.72f), Offset(w * 0.20f, h * 0.72f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.32f, h * 0.60f), Offset(w * 0.18f, h * 0.72f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.32f, h * 0.84f), Offset(w * 0.18f, h * 0.72f), sw, StrokeCap.Round)
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NowPlayingScreenPreview() {
    MaterialTheme {
        Surface(color = NowPlayingColors.BackgroundTop) {
            NowPlayingScreen()
        }
    }
}
```

### 关键还原细节
1. **Material 3 Expressive 分段胶囊与非对称圆角**：精确还原了顶部右侧（设备输出/播放队列）、歌曲信息右侧（歌词/更多）以及底部功能坞（随机/循环/收藏）的“外侧全圆角 + 内侧小圆角（`8.dp`）”组合形态，以及主控制区“左右深绿胶囊（`39.dp`）+ 中央冰蓝方圆（`26.dp`）”的视觉对比。
2. **自定义 Canvas 进度条与封面绘制**：进度条还原了深绿圆形滑块、未播轨道与右侧末端微圆点指示器，并支持点击与拖动交互；专辑封面通过 Canvas 多层径向/线性渐变绘制了原图的灰绿超现实树景、粉色与青绿色相拥人物、地面倒影及衬线体 `H U S N` / `ANUV JAIN` 排版。
3. **色值体系与零依赖矢量图标**：严格提取薄荷绿主背景（`#84C5A9`）、浅青按钮底色（`#C2E3D4`）、深森绿主文字与控制键（`#0A4A37` / `#12634C`）及冰蓝暂停键（`#B3CDE6`）；针对设备输出、队列、歌词气泡、切歌、随机与循环图标使用 Canvas 精确绘制，确保视觉一致且无需额外扩展图标库即可直接编译预览。