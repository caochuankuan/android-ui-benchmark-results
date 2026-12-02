```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ==================== Extracted Design Palette ====================
private object PixelMusicColors {
    val ScreenBg = Color(0xFFFCFBF5)
    val TopChipYellow = Color(0xFFF7EEBA)
    val LogoOliveDark = Color(0xFF685A12)
    val LogoOliveLight = Color(0xFFBBA63B)
    val TextPrimary = Color(0xFF191916)
    val TextSecondary = Color(0xFF6B6B64)
    val ArrowPillBg = Color(0xFFEBEAE0)
    val MintFabBg = Color(0xFFB5E2C0)
    val MintFabIcon = Color(0xFF132619)
    val DailyBannerStart = Color(0xFF5D5B18)
    val DailyBannerMid = Color(0xFF4C6429)
    val DailyBannerEnd = Color(0xFF39684C)
    val DailyCardSheetBg = Color(0xFFF0EFE7)
    val SongItemCardBg = Color(0xFFF7F6F0)
    val MoreButtonBg = Color(0xFFEAE9E0)
    val DailySubtitle = Color(0xFFDCE3CE)
}

// ==================== Mock Models & Data ====================
enum class ArtworkStyle {
    GOLDEN_FIELD,
    RETRO_POSTER,
    DARK_PORTRAIT,
    ATTACH_COVER,
    STREET_DREAMS,
    MONO_STAGE
}

data class QuickPickAlbum(
    val id: String,
    val title: String,
    val artists: String,
    val artworkStyle: ArtworkStyle,
    val compactPreview: Boolean = false
)

data class DailyMixTrack(
    val id: String,
    val title: String,
    val artists: String,
    val artworkStyle: ArtworkStyle
)

private val mockQuickPicks = listOf(
    QuickPickAlbum(
        id = "1",
        title = "Jind Mahi (Rem...",
        artists = "Mastane, Raaginder,...",
        artworkStyle = ArtworkStyle.GOLDEN_FIELD,
        compactPreview = false
    ),
    QuickPickAlbum(
        id = "2",
        title = "Zikar",
        artists = "Rito Riba, Saaheal",
        artworkStyle = ArtworkStyle.RETRO_POSTER,
        compactPreview = false
    ),
    QuickPickAlbum(
        id = "3",
        title = "Mangda Wa...",
        artists = "Talwiinder, Kid...",
        artworkStyle = ArtworkStyle.DARK_PORTRAIT,
        compactPreview = true
    ),
    QuickPickAlbum(
        id = "4",
        title = "Street Dreams",
        artists = "DIVINE, Karan Aujla",
        artworkStyle = ArtworkStyle.STREET_DREAMS,
        compactPreview = false
    )
)

private val mockDailyTracks = listOf(
    DailyMixTrack(
        id = "t1",
        title = "Attach",
        artists = "Sidhu Moose Wala, Steel Bangl...",
        artworkStyle = ArtworkStyle.ATTACH_COVER
    ),
    DailyMixTrack(
        id = "t2",
        title = "Street Dreams",
        artists = "DIVINE, Karan Aujla",
        artworkStyle = ArtworkStyle.STREET_DREAMS
    ),
    DailyMixTrack(
        id = "t3",
        title = "Wishes",
        artists = "Hasan Raheem, Umair, Talwiinder",
        artworkStyle = ArtworkStyle.MONO_STAGE
    )
)

// ==================== Main Screen ====================
@Composable
fun PixelMusicHomeScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PixelMusicColors.ScreenBg
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                TopHeaderBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
                GreetingSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(22.dp))
                QuickPicksHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                QuickPicksCarousel(albums = mockQuickPicks)
            }

            item {
                Spacer(modifier = Modifier.height(34.dp))
                YourMixHeroSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 26.dp, end = 24.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(34.dp))
                DailyMixCardSection(
                    tracks = mockDailyTracks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
        }
    }
}

// ==================== 1. Top App Bar ====================
@Composable
private fun TopHeaderBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left Brand Pill
        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(CircleShape)
                .background(PixelMusicColors.TopChipYellow)
                .clickable { }
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelMusicWaveLogo(modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "PixelMusic",
                style = TextStyle(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PixelMusicColors.TextPrimary,
                    letterSpacing = (-0.2).sp
                )
            )
        }

        // Right Action Buttons
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(PixelMusicColors.TopChipYellow)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Cloud,
                    contentDescription = "Cloud Sync",
                    tint = PixelMusicColors.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(PixelMusicColors.TopChipYellow)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = PixelMusicColors.TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun PixelMusicWaveLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Stylized tilted sound-wave / vinyl ribbon emblem
        val outerRibbon = Path().apply {
            moveTo(w * 0.24f, h * 0.20f)
            cubicTo(w * 0.45f, h * 0.04f, w * 0.85f, h * 0.35f, w * 0.86f, h * 0.56f)
            cubicTo(w * 0.88f, h * 0.78f, w * 0.44f, h * 0.94f, w * 0.22f, h * 0.84f)
            cubicTo(w * 0.06f, h * 0.76f, w * 0.16f, h * 0.52f, w * 0.28f, h * 0.46f)
            cubicTo(w * 0.15f, h * 0.36f, w * 0.12f, h * 0.26f, w * 0.24f, h * 0.20f)
            close()
        }
        drawPath(
            path = outerRibbon,
            brush = Brush.linearGradient(
                colors = listOf(PixelMusicColors.LogoOliveDark, PixelMusicColors.LogoOliveLight),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Inner cutouts creating layered acoustic rings
        drawArc(
            color = PixelMusicColors.TopChipYellow,
            startAngle = -35f,
            sweepAngle = 215f,
            useCenter = false,
            topLeft = Offset(w * 0.26f, h * 0.28f),
            size = Size(w * 0.44f, h * 0.44f),
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = PixelMusicColors.TopChipYellow,
            radius = w * 0.08f,
            center = Offset(w * 0.36f, h * 0.65f)
        )
    }
}

// ==================== 2. Greeting ====================
@Composable
private fun GreetingSection(modifier: Modifier = Modifier) {
    Text(
        text = "Glad to see you, Yo! ANSHU. \uD83C\uDF55",
        modifier = modifier,
        style = TextStyle(
            fontSize = 22.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PixelMusicColors.TextPrimary,
            letterSpacing = (-0.4).sp
        )
    )
}

// ==================== 3. Quick Picks Section ====================
@Composable
private fun QuickPicksHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Quick Picks",
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PixelMusicColors.TextPrimary,
                letterSpacing = (-0.2).sp
            )
        )

        // Pill Forward Button
        Box(
            modifier = Modifier
                .width(58.dp)
                .height(38.dp)
                .clip(CircleShape)
                .background(PixelMusicColors.ArrowPillBg)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(15.dp)) {
                val stroke = 1.6.dp.toPx()
                val cy = size.height / 2f
                drawLine(
                    color = PixelMusicColors.TextPrimary,
                    start = Offset(size.width * 0.14f, cy),
                    end = Offset(size.width * 0.86f, cy),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                val arrowPath = Path().apply {
                    moveTo(size.width * 0.54f, cy - size.height * 0.30f)
                    lineTo(size.width * 0.88f, cy)
                    lineTo(size.width * 0.54f, cy + size.height * 0.30f)
                }
                drawPath(
                    path = arrowPath,
                    color = PixelMusicColors.TextPrimary,
                    style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
private fun QuickPicksCarousel(albums: List<QuickPickAlbum>) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(albums) { _, album ->
            QuickPickItem(album = album)
        }
    }
}

@Composable
private fun QuickPickItem(album: QuickPickAlbum) {
    val containerWidth = if (album.compactPreview) 132.dp else 144.dp
    Column(
        modifier = Modifier
            .width(containerWidth)
            .clickable { }
    ) {
        // Cover container keeps text baselines aligned across full & peeking cards
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp),
            contentAlignment = Alignment.Center
        ) {
            val artSize = if (album.compactPreview) 130.dp else 144.dp
            AlbumCoverPlaceholder(
                style = album.artworkStyle,
                cornerRadius = 24.dp,
                modifier = Modifier.size(artSize)
            )
        }

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = album.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = PixelMusicColors.TextPrimary,
                letterSpacing = (-0.1).sp
            )
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = album.artists,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Normal,
                color = PixelMusicColors.TextSecondary
            )
        )
    }
}

// ==================== 4. Your Mix Hero Section ====================
@Composable
private fun YourMixHeroSection(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // Wide extended geometric display typography
            Text(
                text = "Your\nMix",
                modifier = Modifier.graphicsLayer(
                    scaleX = 1.24f,
                    transformOrigin = TransformOrigin(0f, 0.5f)
                ),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 37.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PixelMusicColors.TextPrimary,
                    letterSpacing = 0.6.sp
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Today's Mix for you",
                modifier = Modifier.padding(start = 4.dp),
                style = TextStyle(
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = PixelMusicColors.TextSecondary
                )
            )
        }

        // Mint Green Shuffle FAB
        Box(
            modifier = Modifier
                .size(92.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x33000000),
                    spotColor = Color(0x33000000)
                )
                .clip(CircleShape)
                .background(PixelMusicColors.MintFabBg)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            ShuffleCrossIcon(
                color = PixelMusicColors.MintFabIcon,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun ShuffleCrossIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.4.dp.toPx()

        // Continuous diagonal arrow: bottom-left -> top-right
        drawLine(
            color = color,
            start = Offset(w * 0.12f, h * 0.88f),
            end = Offset(w * 0.86f, h * 0.14f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        val topRightHead = Path().apply {
            moveTo(w * 0.56f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.44f)
        }
        drawPath(
            path = topRightHead,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Broken crossing diagonal arrow: top-left -> bottom-right
        drawLine(
            color = color,
            start = Offset(w * 0.12f, h * 0.12f),
            end = Offset(w * 0.36f, h * 0.36f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(w * 0.64f, h * 0.64f),
            end = Offset(w * 0.86f, h * 0.86f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        val bottomRightHead = Path().apply {
            moveTo(w * 0.56f, h * 0.88f)
            lineTo(w * 0.88f, h * 0.88f)
            lineTo(w * 0.88f, h * 0.56f)
        }
        drawPath(
            path = bottomRightHead,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

// ==================== 5. Daily Mix Section ====================
@Composable
private fun DailyMixCardSection(
    tracks: List<DailyMixTrack>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(PixelMusicColors.DailyCardSheetBg)
    ) {
        // Gradient Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            PixelMusicColors.DailyBannerStart,
                            PixelMusicColors.DailyBannerMid,
                            PixelMusicColors.DailyBannerEnd
                        )
                    )
                )
                .padding(start = 22.dp, end = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "DAILY MIX",
                        modifier = Modifier.graphicsLayer(
                            scaleX = 1.22f,
                            transformOrigin = TransformOrigin(0f, 0.5f)
                        ),
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 0.8.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Based on History",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = PixelMusicColors.DailySubtitle
                        )
                    )
                }

                // Overlapping Collage Stickers on the right
                DailyMixStickerCluster()
            }
        }

        // Track Cards List inside Sheet
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            tracks.forEach { track ->
                DailyMixTrackRow(track = track)
            }
        }
    }
}

@Composable
private fun DailyMixStickerCluster() {
    val cutoutStickerShape = GenericShape { size, _ ->
        moveTo(size.width * 0.18f, size.height * 0.08f)
        lineTo(size.width * 0.88f, size.height * 0.04f)
        lineTo(size.width * 0.96f, size.height * 0.86f)
        lineTo(size.width * 0.24f, size.height * 0.96f)
        lineTo(size.width * 0.04f, size.height * 0.54f)
        close()
    }

    Box(
        modifier = Modifier
            .width(108.dp)
            .height(54.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        // 1. Left tilted cutout sticker ("ATTACH")
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 2.dp, y = 2.dp)
                .size(40.dp)
                .rotate(-10f)
                .clip(cutoutStickerShape)
                .background(Color.White)
                .padding(2.dp)
                .clip(cutoutStickerShape)
        ) {
            AlbumCoverPlaceholder(
                style = ArtworkStyle.ATTACH_COVER,
                cornerRadius = 4.dp,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Center circular monochrome disc sticker
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (-3).dp, y = (-2).dp)
                .size(44.dp)
                .clip(CircleShape)
                .border(1.8.dp, Color(0xFF1E2420), CircleShape)
                .padding(1.5.dp)
                .clip(CircleShape)
        ) {
            AlbumCoverPlaceholder(
                style = ArtworkStyle.MONO_STAGE,
                cornerRadius = 22.dp,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 3. Right rounded-square sticker ("STREET DREAMS")
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.8.dp, Color.White, RoundedCornerShape(12.dp))
        ) {
            AlbumCoverPlaceholder(
                style = ArtworkStyle.STREET_DREAMS,
                cornerRadius = 12.dp,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun DailyMixTrackRow(track: DailyMixTrack) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(PixelMusicColors.SongItemCardBg)
            .clickable { }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumCoverPlaceholder(
            style = track.artworkStyle,
            cornerRadius = 10.dp,
            modifier = Modifier.size(52.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = track.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = PixelMusicColors.TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = track.artists,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = PixelMusicColors.TextSecondary
                )
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(PixelMusicColors.MoreButtonBg)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "Track Options",
                tint = PixelMusicColors.TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ==================== Custom Canvas Artwork Placeholders ====================
@Composable
private fun AlbumCoverPlaceholder(
    style: ArtworkStyle,
    cornerRadius: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(cornerRadius))
    ) {
        when (style) {
            ArtworkStyle.GOLDEN_FIELD -> GoldenFieldArtwork()
            ArtworkStyle.RETRO_POSTER -> RetroPosterArtwork()
            ArtworkStyle.DARK_PORTRAIT -> DarkPortraitArtwork()
            ArtworkStyle.ATTACH_COVER -> AttachAlbumArtwork()
            ArtworkStyle.STREET_DREAMS -> StreetDreamsArtwork()
            ArtworkStyle.MONO_STAGE -> MonoStageArtwork()
        }
    }
}

@Composable
private fun GoldenFieldArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Warm sunset sky + golden mustard field gradient
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFFE7C7AE),
                0.28f to Color(0xFFF3DEC8),
                0.35f to Color(0xFFE6AC34),
                0.72f to Color(0xFFC87D1E),
                1.0f to Color(0xFF8C4C19)
            )
        )

        // Distant farm huts & horizon trees
        drawRect(
            color = Color(0xFFB38D69),
            topLeft = Offset(w * 0.06f, h * 0.22f),
            size = Size(w * 0.28f, h * 0.08f)
        )
        drawCircle(
            color = Color(0xFF9C7E54),
            radius = w * 0.07f,
            center = Offset(w * 0.82f, h * 0.26f)
        )

        // Bright mustard blossoms texture
        drawOval(
            color = Color(0xFFF2C938),
            topLeft = Offset(-w * 0.1f, h * 0.34f),
            size = Size(w * 1.15f, h * 0.30f)
        )

        // Seated woman in warm terracotta shawl + woven basket
        val shawlPath = Path().apply {
            moveTo(w * 0.32f, h * 0.44f)
            cubicTo(w * 0.42f, h * 0.44f, w * 0.48f, h * 0.62f, w * 0.52f, h * 0.85f)
            lineTo(w * 0.12f, h * 0.90f)
            cubicTo(w * 0.16f, h * 0.66f, w * 0.22f, h * 0.44f, w * 0.32f, h * 0.44f)
            close()
        }
        drawPath(
            path = shawlPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFD1936A), Color(0xFF8C4E32)),
                start = Offset(w * 0.2f, h * 0.45f),
                end = Offset(w * 0.48f, h * 0.9f)
            )
        )

        // Basket in field
        drawArc(
            color = Color(0xFF7B3F1D),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.48f, h * 0.70f),
            size = Size(w * 0.34f, h * 0.20f)
        )

        // Top-right delicate script mark
        drawLine(
            color = Color(0xFF6B4C35),
            start = Offset(w * 0.68f, h * 0.09f),
            end = Offset(w * 0.88f, h * 0.09f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun RetroPosterArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Vintage magenta-crimson border + pale yellow poster paper
        drawRect(color = Color(0xFFBA2B4E))
        drawRoundRect(
            color = Color(0xFFFAF3BC),
            topLeft = Offset(w * 0.055f, h * 0.055f),
            size = Size(w * 0.89f, h * 0.89f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )

        // Bold crimson retro title strokes ("DIL FEK" visual rhythm)
        val strokeW = w * 0.055f
        drawRoundRect(
            color = Color(0xFFCC1E3B),
            topLeft = Offset(w * 0.23f, h * 0.15f),
            size = Size(w * 0.16f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = strokeW)
        )
        drawLine(
            color = Color(0xFFCC1E3B),
            start = Offset(w * 0.46f, h * 0.13f),
            end = Offset(w * 0.46f, h * 0.35f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawArc(
            color = Color(0xFFCC1E3B),
            startAngle = -30f,
            sweepAngle = 240f,
            useCenter = false,
            topLeft = Offset(w * 0.54f, h * 0.16f),
            size = Size(w * 0.20f, h * 0.18f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        // Vintage CRT TV + wooden cabinet on left
        drawRect(
            color = Color(0xFF3E261A),
            topLeft = Offset(w * 0.14f, h * 0.58f),
            size = Size(w * 0.30f, h * 0.22f)
        )
        drawRect(
            color = Color(0xFF2B2B2B),
            topLeft = Offset(w * 0.17f, h * 0.44f),
            size = Size(w * 0.23f, h * 0.15f)
        )
        drawRect(
            color = Color(0xFFD8D8D2),
            topLeft = Offset(w * 0.19f, h * 0.46f),
            size = Size(w * 0.16f, h * 0.11f)
        )

        // Artist seated in deep bottle-green suit
        val suitPath = Path().apply {
            moveTo(w * 0.65f, h * 0.44f)
            lineTo(w * 0.90f, h * 0.52f)
            lineTo(w * 0.86f, h * 0.86f)
            lineTo(w * 0.26f, h * 0.84f)
            lineTo(w * 0.50f, h * 0.56f)
            close()
        }
        drawPath(path = suitPath, color = Color(0xFF172819))

        // White collared shirt & face
        drawRect(
            color = Color(0xFFF3E5DC),
            topLeft = Offset(w * 0.65f, h * 0.48f),
            size = Size(w * 0.11f, h * 0.20f)
        )
        drawCircle(
            color = Color(0xFFD89A76),
            radius = w * 0.085f,
            center = Offset(w * 0.72f, h * 0.38f)
        )
        drawArc(
            color = Color(0xFF181515),
            startAngle = 190f,
            sweepAngle = 170f,
            useCenter = true,
            topLeft = Offset(w * 0.63f, h * 0.27f),
            size = Size(w * 0.19f, h * 0.15f)
        )
    }
}

@Composable
private fun DarkPortraitArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Moody dark teal-charcoal backdrop
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF2B3538), Color(0xFF0E1214)),
                center = Offset(w * 0.55f, h * 0.42f),
                radius = w * 0.75f
            )
        )

        // Leather jacket shoulders
        val jacket = Path().apply {
            moveTo(w * 0.08f, h)
            lineTo(w * 0.24f, h * 0.66f)
            lineTo(w * 0.88f, h * 0.68f)
            lineTo(w * 0.98f, h)
            close()
        }
        drawPath(
            path = jacket,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF3A2A1E), Color(0xFF14110F))
            )
        )

        // Half-skull painted portrait with motion blur streak
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF9C7A5B), Color(0xFFE5DFD5), Color(0xFF8C7E70))
            ),
            topLeft = Offset(w * 0.33f, h * 0.20f),
            size = Size(w * 0.44f, h * 0.48f)
        )
        // Dark hair top
        drawRoundRect(
            color = Color(0xFF111315),
            topLeft = Offset(w * 0.31f, h * 0.12f),
            size = Size(w * 0.48f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        // Skull hollow eye socket
        drawCircle(
            color = Color(0xFF121212),
            radius = w * 0.065f,
            center = Offset(w * 0.45f, h * 0.39f)
        )
        // Horizontal motion blur streaks on right
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xAAEDEAE2), Color(0x226E5E4E))
            ),
            topLeft = Offset(w * 0.55f, h * 0.35f),
            size = Size(w * 0.42f, h * 0.18f)
        )
    }
}

@Composable
private fun AttachAlbumArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(color = Color(0xFFF6F6F4))

        // Bold condensed red "ATTACH" header bars
        val barWidth = w * 0.085f
        for (i in 0..5) {
            drawRoundRect(
                color = Color(0xFFD92B24),
                topLeft = Offset(w * 0.11f + i * (w * 0.135f), h * 0.12f),
                size = Size(barWidth, h * 0.24f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }

        // Three high-contrast monochrome artist silhouettes
        val centers = listOf(0.24f, 0.50f, 0.76f)
        centers.forEachIndexed { index, cx ->
            drawCircle(
                color = Color(0xFF2A2A2A),
                radius = w * 0.09f,
                center = Offset(w * cx, h * 0.54f)
            )
            drawRoundRect(
                color = if (index == 1) Color(0xFFD8D8D8) else Color(0xFF141414),
                topLeft = Offset(w * (cx - 0.14f), h * 0.64f),
                size = Size(w * 0.28f, h * 0.36f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
        }
    }
}

@Composable
private fun StreetDreamsArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(color = Color(0xFFF7F7F5))

        // Red "STREET DREAMS" condensed title block
        drawRect(
            color = Color(0xFFC92A2A),
            topLeft = Offset(w * 0.14f, h * 0.10f),
            size = Size(w * 0.72f, h * 0.18f)
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.14f, h * 0.19f),
            end = Offset(w * 0.86f, h * 0.19f),
            strokeWidth = 1.5.dp.toPx()
        )

        // Two standing full-body dark silhouettes
        listOf(0.36f, 0.64f).forEach { cx ->
            drawCircle(
                color = Color(0xFF1A1A1A),
                radius = w * 0.06f,
                center = Offset(w * cx, h * 0.40f)
            )
            drawRoundRect(
                color = Color(0xFF141414),
                topLeft = Offset(w * (cx - 0.09f), h * 0.47f),
                size = Size(w * 0.18f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
        }
    }
}

@Composable
private fun MonoStageArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF2C3135), Color(0xFFE7EAEB), Color(0xFF8E9599))
            )
        )
        drawRect(
            color = Color(0xFF1C2022),
            topLeft = Offset(0f, h * 0.62f),
            size = Size(w, h * 0.12f)
        )
    }
}

// ==================== Preview ====================
@Preview(
    name = "PixelMusic Home Replica",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
fun PixelMusicHomeScreenPreview() {
    MaterialTheme {
        PixelMusicHomeScreen()
    }
}
```

### 关键还原细节简述

1. **Material You 暖调色板与层次精确还原**：严格提取并复刻了页面暖米白底色（`#FCFBF5`）、顶部品牌胶囊与功能圆钮的浅鹅黄（`#F7EEBA`）、`Your Mix` 薄荷绿圆形悬浮按钮（`#B5E2C0` 搭配柔和投影），以及底部 `DAILY MIX` 横幅从橄榄褐（`#5D5B18`）到森林绿（`#39684C`）的三段水平渐变与双层灰白卡片嵌套结构（`#F0EFE7` 外层底板 + `#F7F6F0` 曲目卡片）。
2. **宽体几何字形与不对称视差列表对齐**：通过 `Modifier.graphicsLayer(scaleX = ...)` 配合左对齐变换原点（`TransformOrigin(0f, 0.5f)`）还原了 `Your Mix` 与 `DAILY MIX` 极具辨识度的横向拉伸宽体标题字效；同时在 `Quick Picks` 横向 `LazyRow` 中还原了第 3 张边缘预览卡片略微内缩但底部标题与副标题基线严格对齐的排版细节。
3. **纯矢量自定义绘制（Canvas & GenericShape）**：使用 `Canvas` 绘制了左上角 `PixelMusic` 声波丝带 Logo、带断口交叉细节的薄荷绿随机播放箭头图标，以及金色花田、印度复古电视海报、暗调半骷髅肖像等全部专辑封面色调构图；并通过自定义多边形裁剪（`GenericShape`）与旋转偏移还原了 `DAILY MIX` 右侧三枚叠放白边贴纸徽章。