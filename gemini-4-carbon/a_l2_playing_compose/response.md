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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// Extracted Exact Color Palette
// ---------------------------------------------------------------------------
private object PlayerColors {
    val ScreenBgTop = Color(0xFF87C4AC)
    val ScreenBgBottom = Color(0xFF83C0A8)
    val TopPillSurface = Color(0xFFC4E4D7)
    val ActionPillSurface = Color(0xFFC8E7DA)
    val PrimaryDarkGreen = Color(0xFF084B36)
    val SecondaryMutedGreen = Color(0xFF286953)
    val SliderActive = Color(0xFF0B583E)
    val SliderTrackInactive = Color(0xFF6BA992)
    val BadgeBg = Color(0xFF72B099)
    val BadgeText = Color(0xFF0D4E39)
    val TransportSideBg = Color(0xFF12674C)
    val TransportSideIcon = Color(0xFFF3F8F6)
    val TransportCenterBg = Color(0xFFB2CFE7)
    val TransportCenterIcon = Color(0xFF0A1E2D)
    val BottomDockOuter = Color(0xFFE1ECE8)
    val BottomDockSegment = Color(0xFFCEDCD7)
    val BottomDockSegmentActive = Color(0xFFBDD1CA)
    val BottomDockIcon = Color(0xFF141E1B)
}

// ---------------------------------------------------------------------------
// Local Mock Data
// ---------------------------------------------------------------------------
data class NowPlayingUiState(
    val headerTitle: String = "Now Playing",
    val trackTitle: String = "Husn",
    val artistName: String = "Anuv Jain",
    val albumCoverTitle: String = "H U S N",
    val albumCoverSubtitle: String = "A N U V   J A I N",
    val audioQualityLabel: String = "HI-RES LOSSLESS",
    val totalDurationSeconds: Int = 217, // 03:37
    val initialElapsedSeconds: Int = 4   // 00:04
)

// ---------------------------------------------------------------------------
// Main Composable Screen
// ---------------------------------------------------------------------------
@Composable
fun NowPlayingScreen(
    state: NowPlayingUiState = remember { NowPlayingUiState() }
) {
    var progress by remember {
        mutableFloatStateOf(state.initialElapsedSeconds.toFloat() / state.totalDurationSeconds.toFloat())
    }
    var isPlaying by remember { mutableStateOf(true) }
    var isShuffleEnabled by remember { mutableStateOf(false) }
    var isRepeatEnabled by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(false) }

    val currentSeconds = (progress * state.totalDurationSeconds).roundToInt()
        .coerceIn(0, state.totalDurationSeconds)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(PlayerColors.ScreenBgTop, PlayerColors.ScreenBgBottom)
                )
            )
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top App Bar
            TopNowPlayingBar(title = state.headerTitle)

            Spacer(modifier = Modifier.height(22.dp))

            // 2. Square Album Artwork
            HusnAlbumArtCard(
                coverTitle = state.albumCoverTitle,
                coverSubtitle = state.albumCoverSubtitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 3. Track Title, Artist & Split Lyrics/Menu Pill
            TrackMetadataRow(
                title = state.trackTitle,
                artist = state.artistName
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Expressive Progress Slider + Timestamps & Hi-Res Lossless Pill
            ExpressiveProgressSection(
                progress = progress,
                onProgressChange = { progress = it },
                elapsedFormatted = formatDuration(currentSeconds),
                totalFormatted = formatDuration(state.totalDurationSeconds),
                qualityBadge = state.audioQualityLabel
            )

            Spacer(modifier = Modifier.height(26.dp))

            // 5. Primary Playback Transport Controls
            PlaybackTransportRow(
                isPlaying = isPlaying,
                onPreviousClick = { progress = 0f },
                onPlayPauseClick = { isPlaying = !isPlaying },
                onNextClick = { progress = 0f }
            )

            Spacer(modifier = Modifier.height(26.dp))

            // 6. Bottom Segmented Utility Dock (Shuffle / Repeat / Favorite)
            BottomUtilitySegmentedDock(
                isShuffle = isShuffleEnabled,
                isRepeat = isRepeatEnabled,
                isFavorite = isFavorite,
                onShuffleToggle = { isShuffleEnabled = !isShuffleEnabled },
                onRepeatToggle = { isRepeatEnabled = !isRepeatEnabled },
                onFavoriteToggle = { isFavorite = !isFavorite }
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ---------------------------------------------------------------------------
// 1. Top App Bar
// ---------------------------------------------------------------------------
@Composable
private fun TopNowPlayingBar(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Collapse Chevron Circle Button
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(PlayerColors.TopPillSurface)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val path = Path().apply {
                    moveTo(size.width * 0.24f, size.height * 0.38f)
                    lineTo(size.width * 0.50f, size.height * 0.64f)
                    lineTo(size.width * 0.76f, size.height * 0.38f)
                }
                drawPath(
                    path = path,
                    color = PlayerColors.PrimaryDarkGreen,
                    style = Stroke(
                        width = 2.1.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = PlayerColors.PrimaryDarkGreen,
            letterSpacing = (-0.2).sp,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Right Split-Pill Buttons (Device Output + Queue)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(44.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 22.dp,
                            bottomStart = 22.dp,
                            topEnd = 6.dp,
                            bottomEnd = 6.dp
                        )
                    )
                    .background(PlayerColors.TopPillSurface)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                DeviceSpeakerIcon(
                    color = PlayerColors.PrimaryDarkGreen,
                    modifier = Modifier.size(21.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(52.dp)
                    .height(44.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 6.dp,
                            bottomStart = 6.dp,
                            topEnd = 22.dp,
                            bottomEnd = 22.dp
                        )
                    )
                    .background(PlayerColors.TopPillSurface)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                QueueMusicNoteIcon(
                    color = PlayerColors.PrimaryDarkGreen,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Surreal 3D Glossy Album Art Placeholder ("Husn - Anuv Jain")
// ---------------------------------------------------------------------------
@Composable
private fun HusnAlbumArtCard(
    coverTitle: String,
    coverSubtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0x3305291D),
                spotColor = Color(0x4405291D)
            )
            .clip(RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Matte sage-grey atmospheric backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color(0xFF537568),
                    0.58f to Color(0xFF5C7E71),
                    0.65f to Color(0xFF3E5A4F),
                    1.0f to Color(0xFF283E35)
                )
            )

            // Soft radial mist behind central sculpture
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x5589B3A3), Color.Transparent),
                    center = Offset(w * 0.48f, h * 0.45f),
                    radius = w * 0.44f
                ),
                center = Offset(w * 0.48f, h * 0.45f),
                radius = w * 0.44f
            )

            // Distant rolling hills on horizon
            val horizonY = h * 0.65f
            val hillPath = Path().apply {
                moveTo(0f, horizonY)
                quadraticTo(w * 0.25f, h * 0.62f, w * 0.52f, horizonY)
                quadraticTo(w * 0.78f, h * 0.59f, w, h * 0.63f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = hillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF344F44), Color(0xFF243B32)),
                    startY = h * 0.59f,
                    endY = h
                )
            )

            // Left background tree trunk & bubbly foliage
            val leftTrunk = Path().apply {
                moveTo(w * 0.05f, h * 0.45f)
                lineTo(w * 0.09f, h * 0.34f)
                lineTo(w * 0.13f, h * 0.35f)
                lineTo(w * 0.09f, h * 0.45f)
                close()
            }
            drawPath(leftTrunk, Color(0xFF436155))
            drawGlossySphere(Offset(w * 0.05f, h * 0.30f), w * 0.07f)
            drawGlossySphere(Offset(w * 0.13f, h * 0.31f), w * 0.065f)
            drawGlossySphere(Offset(w * 0.08f, h * 0.22f), w * 0.075f)
            drawGlossySphere(Offset(w * 0.02f, h * 0.21f), w * 0.055f)
            // Ink void spot on left tree
            drawOval(
                color = Color(0xFF090D0B),
                topLeft = Offset(w * 0.06f, h * 0.21f),
                size = Size(w * 0.09f, h * 0.07f)
            )

            // Small sage-green house on the left
            val houseWallLeft = Color(0xFF415F53)
            val houseWallSide = Color(0xFF5D7F71)
            // Front wall
            drawRect(
                color = houseWallLeft,
                topLeft = Offset(0f, h * 0.50f),
                size = Size(w * 0.16f, h * 0.15f)
            )
            // Side wall
            drawRect(
                color = houseWallSide,
                topLeft = Offset(w * 0.16f, h * 0.50f),
                size = Size(w * 0.09f, h * 0.15f)
            )
            // Slanted glossy roof
            val roofFront = Path().apply {
                moveTo(0f, h * 0.42f)
                lineTo(w * 0.21f, h * 0.42f)
                lineTo(w * 0.16f, h * 0.50f)
                lineTo(0f, h * 0.50f)
                close()
            }
            drawPath(
                path = roofFront,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF91B5A7), Color(0xFF56776A)),
                    startY = h * 0.42f,
                    endY = h * 0.50f
                )
            )
            val roofGable = Path().apply {
                moveTo(w * 0.21f, h * 0.42f)
                lineTo(w * 0.27f, h * 0.50f)
                lineTo(w * 0.16f, h * 0.50f)
                close()
            }
            drawPath(roofGable, Color(0xFF2E473D))
            // Ink patch on house roof
            val houseInk = Path().apply {
                moveTo(w * 0.14f, h * 0.42f)
                quadraticTo(w * 0.21f, h * 0.46f, w * 0.20f, h * 0.54f)
                quadraticTo(w * 0.14f, h * 0.57f, w * 0.11f, h * 0.48f)
                close()
            }
            drawPath(houseInk, Color(0xFF0A0E0C))
            // Tiny dark window
            drawRect(
                color = Color(0xFF14221C),
                topLeft = Offset(w * 0.20f, h * 0.54f),
                size = Size(w * 0.024f, h * 0.032f)
            )

            // Large surreal glossy tree on the right
            val rightTrunk = Path().apply {
                moveTo(w * 0.87f, h * 0.66f)
                quadraticTo(w * 0.86f, h * 0.44f, w * 0.82f, h * 0.24f)
                lineTo(w * 0.90f, h * 0.24f)
                quadraticTo(w * 0.94f, h * 0.46f, w * 0.94f, h * 0.66f)
                close()
            }
            drawPath(
                path = rightTrunk,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF39554A), Color(0xFF7CA092), Color(0xFF294037)),
                    startX = w * 0.82f,
                    endX = w * 0.94f
                )
            )
            // Ink spot on tree trunk
            drawOval(
                color = Color(0xFF090D0B),
                topLeft = Offset(w * 0.89f, h * 0.46f),
                size = Size(w * 0.042f, h * 0.15f)
            )

            // Canopy clusters top-right
            drawGlossySphere(Offset(w * 0.61f, h * 0.09f), w * 0.085f)
            drawGlossySphere(Offset(w * 0.72f, h * 0.14f), w * 0.11f)
            drawGlossySphere(Offset(w * 0.84f, h * 0.09f), w * 0.12f)
            drawGlossySphere(Offset(w * 0.94f, h * 0.18f), w * 0.10f)
            drawGlossySphere(Offset(w * 0.96f, h * 0.36f), w * 0.075f)
            // Ink void on upper canopy
            drawOval(
                color = Color(0xFF080C0A),
                topLeft = Offset(w * 0.72f, h * 0.06f),
                size = Size(w * 0.16f, h * 0.13f)
            )

            // Glossy reflective water/ice floor plane
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color(0xFF47665A),
                    0.35f to Color(0xFF5A7B6E),
                    0.75f to Color(0xFF365045),
                    1.0f to Color(0xFF21352D),
                    startY = horizonY,
                    endY = h
                ),
                topLeft = Offset(0f, horizonY),
                size = Size(w, h - horizonY)
            )

            // Dark puddle ripples on glossy floor
            drawOval(
                color = Color(0xFF0C1511),
                topLeft = Offset(-w * 0.04f, h * 0.68f),
                size = Size(w * 0.31f, h * 0.022f)
            )
            drawOval(
                color = Color(0xFF0C1511),
                topLeft = Offset(w * 0.65f, h * 0.71f),
                size = Size(w * 0.38f, h * 0.018f)
            )

            // Soft reflection under embracing couple
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x55E27092), Color.Transparent),
                    startY = h * 0.70f,
                    endY = h * 0.88f
                ),
                topLeft = Offset(w * 0.43f, h * 0.70f),
                size = Size(w * 0.06f, h * 0.18f)
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x665D8273), Color.Transparent),
                    startY = h * 0.70f,
                    endY = h * 0.88f
                ),
                topLeft = Offset(w * 0.49f, h * 0.70f),
                size = Size(w * 0.06f, h * 0.18f)
            )

            // Central Figure 1: Tall Sage-Green Glossy Male Figure (Right)
            // Head
            drawCircle(
                color = Color(0xFF4D6D60),
                radius = w * 0.028f,
                center = Offset(w * 0.495f, h * 0.275f)
            )
            // Torso & Legs
            val maleBody = Path().apply {
                moveTo(w * 0.48f, h * 0.30f)
                lineTo(w * 0.54f, h * 0.31f)
                lineTo(w * 0.55f, h * 0.48f)
                lineTo(w * 0.545f, h * 0.69f)
                lineTo(w * 0.50f, h * 0.69f)
                lineTo(w * 0.485f, h * 0.48f)
                close()
            }
            drawPath(
                path = maleBody,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF395449), Color(0xFF7FA395), Color(0xFF2E473D)),
                    startX = w * 0.48f,
                    endX = w * 0.55f
                )
            )
            // Dark hollow spots on green figure
            drawOval(
                color = Color(0xFF0A0F0D),
                topLeft = Offset(w * 0.505f, h * 0.29f),
                size = Size(w * 0.025f, h * 0.055f)
            )
            drawOval(
                color = Color(0xFF0A0F0D),
                topLeft = Offset(w * 0.50f, h * 0.54f),
                size = Size(w * 0.025f, h * 0.065f)
            )

            // Central Figure 2: Glossy Rose-Pink Female Figure Embracing (Left)
            // Head & hair
            drawCircle(
                color = Color(0xFFE77B9B),
                radius = w * 0.026f,
                center = Offset(w * 0.472f, h * 0.305f)
            )
            // Upper torso + flared dress
            val dressPath = Path().apply {
                moveTo(w * 0.45f, h * 0.335f)
                lineTo(w * 0.495f, h * 0.34f)
                lineTo(w * 0.49f, h * 0.44f)
                lineTo(w * 0.515f, h * 0.535f)
                quadraticTo(w * 0.45f, h * 0.55f, w * 0.395f, h * 0.52f)
                lineTo(w * 0.435f, h * 0.43f)
                close()
            }
            drawPath(
                path = dressPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFB54D6C), Color(0xFFF696B3), Color(0xFFD66A8A)),
                    startX = w * 0.395f,
                    endX = w * 0.515f
                )
            )
            // Embracing pink arm reaching around green figure
            val armPath = Path().apply {
                moveTo(w * 0.475f, h * 0.345f)
                quadraticTo(w * 0.525f, h * 0.385f, w * 0.55f, h * 0.355f)
            }
            drawPath(
                path = armPath,
                color = Color(0xFFF08AA9),
                style = Stroke(width = w * 0.02f, cap = StrokeCap.Round)
            )
            // Pink legs & feet standing on reflective floor
            val legsPath = Path().apply {
                moveTo(w * 0.448f, h * 0.53f)
                lineTo(w * 0.482f, h * 0.53f)
                lineTo(w * 0.475f, h * 0.695f)
                lineTo(w * 0.51f, h * 0.703f)
                lineTo(w * 0.445f, h * 0.703f)
                close()
            }
            drawPath(
                path = legsPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFBA5170), Color(0xFFF392B0)),
                    startX = w * 0.44f,
                    endX = w * 0.50f
                )
            )
        }

        // Cover Typography Overlays ("H U S N" & "A N U V   J A I N")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = coverTitle,
                fontFamily = FontFamily.Serif,
                fontSize = 19.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 5.sp,
                color = Color(0xFFE5EFEA),
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = coverSubtitle,
                fontFamily = FontFamily.Serif,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 2.2.sp,
                color = Color(0xFFD2E0DA)
            )
        }
    }
}

private fun DrawScope.drawGlossySphere(center: Offset, radius: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFB7D7CA),
                Color(0xFF5D8173),
                Color(0xFF2B443A)
            ),
            center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )
}

// ---------------------------------------------------------------------------
// 3. Track Title, Artist & Split Action Pill
// ---------------------------------------------------------------------------
@Composable
private fun TrackMetadataRow(
    title: String,
    artist: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = PlayerColors.PrimaryDarkGreen,
                letterSpacing = (-0.3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = artist,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = PlayerColors.SecondaryMutedGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Split Pill: Lyrics Bubble + Overflow Menu
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(48.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 24.dp,
                            bottomStart = 24.dp,
                            topEnd = 5.dp,
                            bottomEnd = 5.dp
                        )
                    )
                    .background(PlayerColors.ActionPillSurface)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                LyricsBubbleNoteIcon(
                    color = PlayerColors.PrimaryDarkGreen,
                    modifier = Modifier.size(21.dp)
                )
            }

            Box(
                modifier = Modifier
                    .width(50.dp)
                    .height(48.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 5.dp,
                            bottomStart = 5.dp,
                            topEnd = 24.dp,
                            bottomEnd = 24.dp
                        )
                    )
                    .background(PlayerColors.ActionPillSurface)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                VerticalThreeDotsIcon(
                    color = PlayerColors.PrimaryDarkGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Progress Bar + Timestamps & Hi-Res Lossless Badge
// ---------------------------------------------------------------------------
@Composable
private fun ExpressiveProgressSection(
    progress: Float,
    onProgressChange: (Float) -> Unit,
    elapsedFormatted: String,
    totalFormatted: String,
    qualityBadge: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Custom Material 3 Expressive Track with Thumb & End Stop Dot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                        onProgressChange(fraction)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                        onProgressChange(fraction)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val thumbRadius = 8.dp.toPx()
                val trackHeight = 4.dp.toPx()
                val centerY = size.height / 2f
                val usableWidth = (size.width - thumbRadius * 2f).coerceAtLeast(1f)
                val thumbCenterX = thumbRadius + usableWidth * progress.coerceIn(0f, 1f)

                // Inactive Track
                drawRoundRect(
                    color = PlayerColors.SliderTrackInactive,
                    topLeft = Offset(thumbCenterX, centerY - trackHeight / 2f),
                    size = Size(size.width - thumbCenterX, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
                )

                // Active Track
                if (thumbCenterX > thumbRadius) {
                    drawRoundRect(
                        color = PlayerColors.SliderActive,
                        topLeft = Offset(0f, centerY - trackHeight / 2f),
                        size = Size(thumbCenterX, trackHeight),
                        cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
                    )
                }

                // End-stop indicator dot on the right tip
                drawCircle(
                    color = PlayerColors.SliderActive,
                    radius = 1.6.dp.toPx(),
                    center = Offset(size.width - 2.dp.toPx(), centerY)
                )

                // Circular Thumb
                drawCircle(
                    color = PlayerColors.SliderActive,
                    radius = thumbRadius,
                    center = Offset(thumbCenterX, centerY)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Elapsed Time | HI-RES LOSSLESS | Total Duration
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = elapsedFormatted,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = PlayerColors.PrimaryDarkGreen,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(PlayerColors.BadgeBg)
                    .padding(horizontal = 13.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = qualityBadge,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                    color = PlayerColors.BadgeText
                )
            }

            Text(
                text = totalFormatted,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = PlayerColors.PrimaryDarkGreen,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Primary Playback Transport Controls
// ---------------------------------------------------------------------------
@Composable
private fun PlaybackTransportRow(
    isPlaying: Boolean,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Previous Track Pill Button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(78.dp)
                .clip(RoundedCornerShape(39.dp))
                .background(PlayerColors.TransportSideBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onPreviousClick
                ),
            contentAlignment = Alignment.Center
        ) {
            SkipPreviousIcon(
                color = PlayerColors.TransportSideIcon,
                modifier = Modifier.size(24.dp)
            )
        }

        // Play / Pause Pastel-Blue Squircle Button
        Box(
            modifier = Modifier
                .weight(1f)
                .height(78.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(PlayerColors.TransportCenterBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onPlayPauseClick
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isPlaying) {
                PauseBarsIcon(
                    color = PlayerColors.TransportCenterIcon,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                PlayTriangleIcon(
                    color = PlayerColors.TransportCenterIcon,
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
                .background(PlayerColors.TransportSideBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onNextClick
                ),
            contentAlignment = Alignment.Center
        ) {
            SkipNextIcon(
                color = PlayerColors.TransportSideIcon,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Bottom Segmented Utility Dock
// ---------------------------------------------------------------------------
@Composable
private fun BottomUtilitySegmentedDock(
    isShuffle: Boolean,
    isRepeat: Boolean,
    isFavorite: Boolean,
    onShuffleToggle: () -> Unit,
    onRepeatToggle: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(0.86f)
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(PlayerColors.BottomDockOuter)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Segment: Shuffle
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(
                    RoundedCornerShape(
                        topStart = 26.dp,
                        bottomStart = 26.dp,
                        topEnd = 8.dp,
                        bottomEnd = 8.dp
                    )
                )
                .background(
                    if (isShuffle) PlayerColors.BottomDockSegmentActive
                    else PlayerColors.BottomDockSegment
                )
                .clickable { onShuffleToggle() },
            contentAlignment = Alignment.Center
        ) {
            ShuffleArrowsIcon(
                color = PlayerColors.BottomDockIcon,
                modifier = Modifier.size(20.dp)
            )
        }

        // Middle Segment: Repeat
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isRepeat) PlayerColors.BottomDockSegmentActive
                    else PlayerColors.BottomDockSegment
                )
                .clickable { onRepeatToggle() },
            contentAlignment = Alignment.Center
        ) {
            RepeatLoopIcon(
                color = PlayerColors.BottomDockIcon,
                modifier = Modifier.size(20.dp)
            )
        }

        // Right Segment: Favorite Heart
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(
                    RoundedCornerShape(
                        topStart = 8.dp,
                        bottomStart = 8.dp,
                        topEnd = 26.dp,
                        bottomEnd = 26.dp
                    )
                )
                .background(
                    if (isFavorite) PlayerColors.BottomDockSegmentActive
                    else PlayerColors.BottomDockSegment
                )
                .clickable { onFavoriteToggle() },
            contentAlignment = Alignment.Center
        ) {
            HeartIcon(
                color = PlayerColors.BottomDockIcon,
                filled = isFavorite,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Custom Crisp Vector/Canvas Icons (Zero External Asset Dependencies)
// ---------------------------------------------------------------------------
@Composable
private fun DeviceSpeakerIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()

        // Smartphone frame on left
        val phonePath = Path().apply {
            moveTo(w * 0.54f, h * 0.22f)
            lineTo(w * 0.54f, h * 0.14f)
            lineTo(w * 0.16f, h * 0.14f)
            lineTo(w * 0.16f, h * 0.86f)
            lineTo(w * 0.54f, h * 0.86f)
            lineTo(w * 0.54f, h * 0.78f)
        }
        drawPath(
            path = phonePath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Small speaker cone on right-center
        val conePath = Path().apply {
            moveTo(w * 0.42f, h * 0.43f)
            lineTo(w * 0.52f, h * 0.43f)
            lineTo(w * 0.66f, h * 0.31f)
            lineTo(w * 0.66f, h * 0.69f)
            lineTo(w * 0.52f, h * 0.57f)
            lineTo(w * 0.42f, h * 0.57f)
            close()
        }
        drawPath(
            path = conePath,
            color = color,
            style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round)
        )

        // Sound wave arc
        drawArc(
            color = color,
            startAngle = -48f,
            sweepAngle = 96f,
            useCenter = false,
            topLeft = Offset(w * 0.60f, h * 0.33f),
            size = Size(w * 0.28f, h * 0.34f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun QueueMusicNoteIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.8.dp.toPx()

        // Three horizontal list lines
        drawLine(color, Offset(w * 0.12f, h * 0.28f), Offset(w * 0.62f, h * 0.28f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.12f, h * 0.48f), Offset(w * 0.62f, h * 0.48f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.12f, h * 0.68f), Offset(w * 0.42f, h * 0.68f), stroke, StrokeCap.Round)

        // Music note stem & flag + head
        drawLine(color, Offset(w * 0.74f, h * 0.26f), Offset(w * 0.74f, h * 0.72f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.74f, h * 0.26f), Offset(w * 0.90f, h * 0.26f), stroke, StrokeCap.Round)
        drawCircle(color = color, radius = w * 0.11f, center = Offset(w * 0.65f, h * 0.73f))
    }
}

@Composable
private fun LyricsBubbleNoteIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.7.dp.toPx()

        // Chat bubble with bottom-left tail
        val bubble = Path().apply {
            moveTo(w * 0.64f, h * 0.18f)
            lineTo(w * 0.16f, h * 0.18f)
            lineTo(w * 0.16f, h * 0.84f)
            lineTo(w * 0.31f, h * 0.70f)
            lineTo(w * 0.72f, h * 0.70f)
            lineTo(w * 0.72f, h * 0.50f)
        }
        drawPath(
            path = bubble,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Text lines inside bubble
        drawLine(color, Offset(w * 0.28f, h * 0.35f), Offset(w * 0.54f, h * 0.35f), 1.5.dp.toPx(), StrokeCap.Round)
        drawLine(color, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.48f, h * 0.50f), 1.5.dp.toPx(), StrokeCap.Round)

        // Small music note top-right
        drawLine(color, Offset(w * 0.80f, h * 0.12f), Offset(w * 0.80f, h * 0.42f), 1.6.dp.toPx(), StrokeCap.Round)
        drawLine(color, Offset(w * 0.80f, h * 0.12f), Offset(w * 0.93f, h * 0.12f), 1.6.dp.toPx(), StrokeCap.Round)
        drawCircle(color = color, radius = w * 0.085f, center = Offset(w * 0.73f, h * 0.43f))
    }
}

@Composable
private fun VerticalThreeDotsIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = 1.8.dp.toPx()
        val cx = size.width / 2f
        drawCircle(color, r, Offset(cx, size.height * 0.24f))
        drawCircle(color, r, Offset(cx, size.height * 0.50f))
        drawCircle(color, r, Offset(cx, size.height * 0.76f))
    }
}

@Composable
private fun SkipPreviousIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Left vertical bar
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.18f, h * 0.20f),
            size = Size(w * 0.11f, h * 0.60f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        // Left-pointing triangle
        val triangle = Path().apply {
            moveTo(w * 0.82f, h * 0.21f)
            lineTo(w * 0.38f, h * 0.50f)
            lineTo(w * 0.82f, h * 0.79f)
            close()
        }
        drawPath(triangle, color)
    }
}

@Composable
private fun SkipNextIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Right-pointing triangle
        val triangle = Path().apply {
            moveTo(w * 0.18f, h * 0.21f)
            lineTo(w * 0.62f, h * 0.50f)
            lineTo(w * 0.18f, h * 0.79f)
            close()
        }
        drawPath(triangle, color)
        // Right vertical bar
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.71f, h * 0.20f),
            size = Size(w * 0.11f, h * 0.60f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }
}

@Composable
private fun PauseBarsIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barWidth = w * 0.23f
        val barHeight = h * 0.76f
        val top = (h - barHeight) / 2f
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.18f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = radius
        )
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.59f, top),
            size = Size(barWidth, barHeight),
            cornerRadius = radius
        )
    }
}

@Composable
private fun PlayTriangleIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.24f, size.height * 0.16f)
            lineTo(size.width * 0.82f, size.height * 0.50f)
            lineTo(size.width * 0.24f, size.height * 0.84f)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
private fun ShuffleArrowsIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.75.dp.toPx()

        // Diagonal bottom-left to top-right
        drawLine(color, Offset(w * 0.16f, h * 0.82f), Offset(w * 0.82f, h * 0.18f), stroke, StrokeCap.Round)
        // Top-right arrowhead
        val topHead = Path().apply {
            moveTo(w * 0.60f, h * 0.18f)
            lineTo(w * 0.83f, h * 0.18f)
            lineTo(w * 0.83f, h * 0.41f)
        }
        drawPath(topHead, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Split diagonal top-left to bottom-right (broken at center crossing)
        drawLine(color, Offset(w * 0.16f, h * 0.18f), Offset(w * 0.39f, h * 0.40f), stroke, StrokeCap.Round)
        drawLine(color, Offset(w * 0.60f, h * 0.60f), Offset(w * 0.82f, h * 0.82f), stroke, StrokeCap.Round)
        // Bottom-right arrowhead
        val bottomHead = Path().apply {
            moveTo(w * 0.60f, h * 0.82f)
            lineTo(w * 0.83f, h * 0.82f)
            lineTo(w * 0.83f, h * 0.59f)
        }
        drawPath(bottomHead, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun RepeatLoopIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.75.dp.toPx()

        // Top loop path going right
        val topLoop = Path().apply {
            moveTo(w * 0.18f, h * 0.45f)
            lineTo(w * 0.18f, h * 0.28f)
            lineTo(w * 0.80f, h * 0.28f)
        }
        drawPath(topLoop, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val topArrow = Path().apply {
            moveTo(w * 0.67f, h * 0.15f)
            lineTo(w * 0.82f, h * 0.28f)
            lineTo(w * 0.67f, h * 0.41f)
        }
        drawPath(topArrow, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Bottom loop path going left
        val bottomLoop = Path().apply {
            moveTo(w * 0.82f, h * 0.55f)
            lineTo(w * 0.82f, h * 0.72f)
            lineTo(w * 0.20f, h * 0.72f)
        }
        drawPath(bottomLoop, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val bottomArrow = Path().apply {
            moveTo(w * 0.33f, h * 0.59f)
            lineTo(w * 0.18f, h * 0.72f)
            lineTo(w * 0.33f, h * 0.85f)
        }
        drawPath(bottomArrow, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun HeartIcon(
    color: Color,
    filled: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val heartPath = Path().apply {
            moveTo(w * 0.50f, h * 0.84f)
            cubicTo(
                w * 0.14f, h * 0.60f,
                w * 0.08f, h * 0.28f,
                w * 0.30f, h * 0.20f
            )
            cubicTo(
                w * 0.42f, h * 0.16f,
                w * 0.50f, h * 0.28f,
                w * 0.50f, h * 0.32f
            )
            cubicTo(
                w * 0.50f, h * 0.28f,
                w * 0.58f, h * 0.16f,
                w * 0.70f, h * 0.20f
            )
            cubicTo(
                w * 0.92f, h * 0.28f,
                w * 0.86f, h * 0.60f,
                w * 0.50f, h * 0.84f
            )
            close()
        }
        if (filled) {
            drawPath(heartPath, color)
        } else {
            drawPath(
                path = heartPath,
                color = color,
                style = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Utility Formatting
// ---------------------------------------------------------------------------
private fun formatDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

// ---------------------------------------------------------------------------
// Android Studio Preview
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NowPlayingScreenPreview() {
    Surface(modifier = Modifier.fillMaxSize()) {
        NowPlayingScreen()
    }
}
```

### 关键还原细节简述：
1. **Material 3 Expressive 异形分段与胶囊几何体系**：精准还原了右上角输出设备/播放队列胶囊组、歌曲右侧歌词气泡/更多菜单胶囊组（外侧 `22~24.dp` 大圆角 + 内侧 `5~6.dp` 微圆角的非对称切割）、中央浅雾霾蓝圆角矩形暂停键（`#B2CFE7`、`26.dp` 圆角）搭配两侧深松绿跑道形切歌键（`#12674C`），以及底部双层嵌套的三段式功能底座（外层 `#E1ECE8` 包裹内层 `#CEDCD7` 三段独立内切圆角块）。
2. **自定义高精度进度条与音质徽章**：使用 `Canvas` 定制还原了左侧实心深绿圆滑块（`00:04 / 03:37` 起始位置）、右侧轨道末端的特征性停止圆点（Stop Indicator Dot），并在时间戳正中央精确对齐了 `#72B099` 半透明胶囊底色的 `HI-RES LOSSLESS` 音质标签，同时支持点击与横向拖拽交互。
3. **《Husn》超现实质感专辑封面与全套矢量图标绘制**：使用 `Canvas` 多层径向/线性渐变还原了原图青灰迷雾森林、墨迹空洞树冠、左侧小屋、镜面地面倒影、中央相拥的粉色与深绿光泽人物雕塑以及衬线体宽字距标题；所有特殊图标（手机外放、音符队列、歌词气泡、暂停双竖条等）均通过矢量路径精确手绘，无需任何外部资源即可直接编译预览。