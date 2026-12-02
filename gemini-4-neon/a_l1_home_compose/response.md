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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Extracted Color Palette
private val BgCream = Color(0xFFFAF9F1)
private val BrandYellowPill = Color(0xFFF6EBBF)
private val BrandOliveLogo = Color(0xFF5D4F10)
private val TextPrimary = Color(0xFF1A1A16)
private val TextSecondary = Color(0xFF6B6960)
private val NeutralPillBg = Color(0xFFEAE8DF)
private val ShuffleMintBg = Color(0xFFB7E3BD)
private val ShuffleIconTint = Color(0xFF102415)
private val DailyMixStart = Color(0xFF756814)
private val DailyMixMid = Color(0xFF59682C)
private val DailyMixEnd = Color(0xFF3C6A46)
private val DailyMixCardBg = Color(0xFFF1EFE7)
private val TrackItemBg = Color(0xFFF9F8F3)

enum class QuickPickArtStyle {
    MUSTARD_FIELD,
    VINTAGE_POSTER,
    NOIR_PORTRAIT,
    SUNSET_DUSK
}

enum class TrackArtStyle {
    ATTACH_MONO,
    MIDNIGHT_GOLD,
    EMERALD_WAVE,
    CRIMSON_VINYL
}

data class QuickPickItem(
    val id: String,
    val title: String,
    val artists: String,
    val artStyle: QuickPickArtStyle
)

data class DailyMixTrack(
    val id: String,
    val title: String,
    val artists: String,
    val artStyle: TrackArtStyle
)

private val mockQuickPicks = listOf(
    QuickPickItem(
        id = "qp_1",
        title = "Jind Mahi (Rem...",
        artists = "Mastane, Raaginder,...",
        artStyle = QuickPickArtStyle.MUSTARD_FIELD
    ),
    QuickPickItem(
        id = "qp_2",
        title = "Zikar",
        artists = "Rito Riba, Saaheal",
        artStyle = QuickPickArtStyle.VINTAGE_POSTER
    ),
    QuickPickItem(
        id = "qp_3",
        title = "Mangda Waqt",
        artists = "Talwiinder, Kiddaan",
        artStyle = QuickPickArtStyle.NOIR_PORTRAIT
    ),
    QuickPickItem(
        id = "qp_4",
        title = "Softly",
        artists = "Karan Aujla, Ikky",
        artStyle = QuickPickArtStyle.SUNSET_DUSK
    )
)

private val mockDailyMixTracks = listOf(
    DailyMixTrack(
        id = "dm_1",
        title = "Attach",
        artists = "Sidhu Moose Wala, Steel Banglez",
        artStyle = TrackArtStyle.ATTACH_MONO
    ),
    DailyMixTrack(
        id = "dm_2",
        title = "295",
        artists = "Sidhu Moose Wala, The Kidd",
        artStyle = TrackArtStyle.MIDNIGHT_GOLD
    ),
    DailyMixTrack(
        id = "dm_3",
        title = "Khayaal",
        artists = "Talwiinder, NDS",
        artStyle = TrackArtStyle.EMERALD_WAVE
    ),
    DailyMixTrack(
        id = "dm_4",
        title = "Admiring You",
        artists = "Karan Aujla, Preston Pablo",
        artStyle = TrackArtStyle.CRIMSON_VINYL
    )
)

@Composable
fun PixelMusicHomeScreen(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = BgCream
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
        ) {
            item(key = "top_bar") {
                PixelMusicTopBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            item(key = "greeting") {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Glad to see you, Yo! ANSHU. \uD83C\uDF55",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item(key = "quick_picks_header") {
                Spacer(modifier = Modifier.height(18.dp))
                QuickPicksHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            item(key = "quick_picks_carousel") {
                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(mockQuickPicks, key = { it.id }) { item ->
                        QuickPickCard(item = item)
                    }
                }
            }

            item(key = "your_mix_hero") {
                Spacer(modifier = Modifier.height(32.dp))
                YourMixHeroSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                )
            }

            item(key = "daily_mix_card") {
                Spacer(modifier = Modifier.height(28.dp))
                DailyMixCard(
                    tracks = mockDailyMixTracks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun PixelMusicTopBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand Pill
        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(CircleShape)
                .background(BrandYellowPill)
                .clickable { }
                .padding(start = 14.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelMusicLogoMark(modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "PixelMusic",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp
            )
        }

        // Action Circle Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BrandYellowPill)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Cloud,
                    contentDescription = "Cloud Sync",
                    tint = TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BrandYellowPill)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun PixelMusicLogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Organic 3-lobe vinyl/music emblem silhouette
        drawCircle(
            color = BrandOliveLogo,
            radius = w * 0.28f,
            center = Offset(w * 0.36f, h * 0.30f)
        )
        drawCircle(
            color = BrandOliveLogo,
            radius = w * 0.30f,
            center = Offset(w * 0.64f, h * 0.56f)
        )
        drawCircle(
            color = BrandOliveLogo,
            radius = w * 0.27f,
            center = Offset(w * 0.34f, h * 0.66f)
        )

        // Inner stylized treble / audio wave cutout
        val notePath = Path().apply {
            moveTo(w * 0.42f, h * 0.30f)
            lineTo(w * 0.64f, h * 0.44f)
            lineTo(w * 0.44f, h * 0.68f)
        }
        drawPath(
            path = notePath,
            color = BrandYellowPill,
            style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = BrandYellowPill,
            radius = w * 0.09f,
            center = Offset(w * 0.38f, h * 0.68f)
        )
    }
}

@Composable
private fun QuickPicksHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Quick Picks",
            color = TextPrimary,
            fontSize = 21.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp
        )

        Box(
            modifier = Modifier
                .width(58.dp)
                .height(36.dp)
                .clip(CircleShape)
                .background(NeutralPillBg)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "See all Quick Picks",
                tint = Color(0xFF494840),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun QuickPickCard(
    item: QuickPickItem,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(136.dp)
            .clickable { }
    ) {
        QuickPickArtwork(
            style = item.artStyle,
            modifier = Modifier
                .size(136.dp)
                .clip(RoundedCornerShape(24.dp))
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.title,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = item.artists,
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickPickArtwork(
    style: QuickPickArtStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (style) {
            QuickPickArtStyle.MUSTARD_FIELD -> {
                // Warm sky to golden mustard field gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFEBD2B8),
                            Color(0xFFDAA434),
                            Color(0xFFC2821E),
                            Color(0xFF7B4A1C)
                        )
                    )
                )
                // Distant horizon foliage
                drawRect(
                    color = Color(0xFF8C6233).copy(alpha = 0.55f),
                    topLeft = Offset(0f, h * 0.20f),
                    size = Size(w, h * 0.10f)
                )
                // Golden flower highlights
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF3C63B), Color.Transparent),
                        center = Offset(w * 0.55f, h * 0.48f),
                        radius = w * 0.45f
                    ),
                    topLeft = Offset(w * 0.1f, h * 0.25f),
                    size = Size(w * 0.85f, h * 0.45f)
                )
                // Seated figure silhouette in warm terracotta/ochre
                val figurePath = Path().apply {
                    moveTo(w * 0.12f, h * 0.96f)
                    quadraticTo(w * 0.18f, h * 0.42f, w * 0.36f, h * 0.40f)
                    quadraticTo(w * 0.48f, h * 0.42f, w * 0.52f, h * 0.68f)
                    lineTo(w * 0.62f, h * 0.96f)
                    close()
                }
                drawPath(figurePath, color = Color(0xFFA2653E))
                // Shawl highlight
                drawCircle(
                    color = Color(0xFFC98C60),
                    radius = w * 0.10f,
                    center = Offset(w * 0.35f, h * 0.48f)
                )
                // Basket accent
                drawOval(
                    color = Color(0xFF804B25),
                    topLeft = Offset(w * 0.50f, h * 0.76f),
                    size = Size(w * 0.26f, h * 0.15f)
                )
            }

            QuickPickArtStyle.VINTAGE_POSTER -> {
                // Retro cream-yellow poster with crimson frame
                drawRect(color = Color(0xFFF4EEB4))
                drawRoundRect(
                    color = Color(0xFFB32557),
                    topLeft = Offset(w * 0.03f, h * 0.03f),
                    size = Size(w * 0.94f, h * 0.94f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                    style = Stroke(width = w * 0.055f)
                )
                // Vintage crimson calligraphy motif at top
                drawRoundRect(
                    color = Color(0xFFD61F42),
                    topLeft = Offset(w * 0.22f, h * 0.11f),
                    size = Size(w * 0.54f, h * 0.14f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                // Retro TV unit on left
                drawRoundRect(
                    color = Color(0xFF3E261B),
                    topLeft = Offset(w * 0.10f, h * 0.42f),
                    size = Size(w * 0.30f, h * 0.38f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawRect(
                    color = Color(0xFF8C8E82),
                    topLeft = Offset(w * 0.14f, h * 0.46f),
                    size = Size(w * 0.22f, h * 0.14f)
                )
                // Reclining figure in dark forest green suit
                val suitPath = Path().apply {
                    moveTo(w * 0.12f, h * 0.92f)
                    lineTo(w * 0.58f, h * 0.48f)
                    lineTo(w * 0.92f, h * 0.54f)
                    lineTo(w * 0.88f, h * 0.96f)
                    lineTo(w * 0.42f, h * 0.96f)
                    close()
                }
                drawPath(suitPath, color = Color(0xFF15291A))
                // Portrait head
                drawCircle(
                    color = Color(0xFFC5967B),
                    radius = w * 0.11f,
                    center = Offset(w * 0.77f, h * 0.37f)
                )
                drawArc(
                    color = Color(0xFF151515),
                    startAngle = 180f,
                    sweepAngle = 200f,
                    useCenter = true,
                    topLeft = Offset(w * 0.65f, h * 0.25f),
                    size = Size(w * 0.24f, h * 0.20f)
                )
            }

            QuickPickArtStyle.NOIR_PORTRAIT -> {
                // Dark moody portrait with pale skull-face highlight
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF101114), Color(0xFF1E1A17), Color(0xFF2B2118))
                    )
                )
                // Jacket shoulders
                val jacketPath = Path().apply {
                    moveTo(0f, h)
                    quadraticTo(w * 0.15f, h * 0.65f, w * 0.55f, h * 0.68f)
                    lineTo(w, h * 0.74f)
                    lineTo(w, h)
                    close()
                }
                drawPath(jacketPath, color = Color(0xFF34271D))
                // Pale face oval
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFE3E0D8), Color(0xFF9E9A90))
                    ),
                    topLeft = Offset(w * 0.36f, h * 0.18f),
                    size = Size(w * 0.44f, h * 0.46f)
                )
                // Dark eye sockets
                drawOval(
                    color = Color(0xFF111111),
                    topLeft = Offset(w * 0.43f, h * 0.34f),
                    size = Size(w * 0.13f, h * 0.09f)
                )
                drawOval(
                    color = Color(0xFF111111),
                    topLeft = Offset(w * 0.62f, h * 0.34f),
                    size = Size(w * 0.13f, h * 0.09f)
                )
                // Subtle shadow hair top
                drawArc(
                    color = Color(0xFF0E0F11),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.32f, h * 0.08f),
                    size = Size(w * 0.52f, h * 0.28f)
                )
            }

            QuickPickArtStyle.SUNSET_DUSK -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF3D2645), Color(0xFF832161), Color(0xFFDA4167))
                    )
                )
                drawCircle(
                    color = Color(0xFFF4D35E),
                    radius = w * 0.22f,
                    center = Offset(w * 0.50f, h * 0.44f)
                )
                drawRect(
                    color = Color(0xFF1C1024),
                    topLeft = Offset(0f, h * 0.66f),
                    size = Size(w, h * 0.34f)
                )
            }
        }
    }
}

@Composable
private fun YourMixHeroSection(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Your\nMix",
                color = TextPrimary,
                fontSize = 36.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.5.sp,
                modifier = Modifier.graphicsLayer(
                    scaleX = 1.18f,
                    transformOrigin = TransformOrigin(0f, 0.5f)
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Today's Mix for you",
                color = TextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
        }

        // Large Mint Shuffle FAB
        Box(
            modifier = Modifier
                .size(86.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x33000000),
                    spotColor = Color(0x2E1A3B20)
                )
                .clip(CircleShape)
                .background(ShuffleMintBg)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = "Shuffle Your Mix",
                tint = ShuffleIconTint,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun DailyMixCard(
    tracks: List<DailyMixTrack>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(DailyMixCardBg)
    ) {
        // Olive-to-Forest Gradient Header Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(DailyMixStart, DailyMixMid, DailyMixEnd)
                    )
                )
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DAILY MIX",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.graphicsLayer(
                        scaleX = 1.14f,
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    )
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Based on History",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            DailyMixCollageThumbnails()
        }

        // Track List Inside Daily Mix Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tracks.forEach { track ->
                DailyMixTrackRow(track = track)
            }
        }
    }
}

@Composable
private fun DailyMixCollageThumbnails(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(106.dp)
            .height(50.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        // Left scalloped/organic mini sticker thumbnail
        Canvas(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 2.dp, y = 2.dp)
                .size(36.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = size.minDimension * 0.50f
            val innerR = size.minDimension * 0.40f
            val lobes = 8
            val path = Path()
            for (i in 0 until lobes * 2) {
                val angle = (i * PI / lobes).toFloat()
                val r = if (i % 2 == 0) outerR else innerR
                val x = cx + r * cos(angle)
                val y = cy + r * sin(angle)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = Color(0xFFF6F6F4))
            drawRect(
                color = Color(0xFFD92B2B),
                topLeft = Offset(size.width * 0.22f, size.height * 0.22f),
                size = Size(size.width * 0.56f, size.height * 0.16f)
            )
            drawCircle(
                color = Color(0xFF1D1D1D),
                radius = size.width * 0.14f,
                center = Offset(size.width * 0.42f, size.height * 0.64f)
            )
            drawCircle(
                color = Color(0xFF2E2E2E),
                radius = size.width * 0.12f,
                center = Offset(size.width * 0.62f, size.height * 0.66f)
            )
        }

        // Middle circular monochrome thumbnail
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (-6).dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFFE7EAEB))
                .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFECEFF1), Color(0xFFBDC3C7), Color(0xFF263238))
                    )
                )
                drawRect(
                    color = Color(0xFF1B1E20),
                    topLeft = Offset(0f, size.height * 0.72f),
                    size = Size(size.width, size.height * 0.28f)
                )
            }
        }

        // Right rounded-square "Street Dreams" style thumbnail
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, Color.White, RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(color = Color(0xFFFAF9F7))
                // Crimson header stripe
                drawRect(
                    color = Color(0xFFC62828),
                    topLeft = Offset(w * 0.12f, h * 0.14f),
                    size = Size(w * 0.76f, h * 0.14f)
                )
                // Two dark standing figures
                drawRoundRect(
                    color = Color(0xFF1A1A1A),
                    topLeft = Offset(w * 0.22f, h * 0.36f),
                    size = Size(w * 0.22f, h * 0.56f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = Color(0xFF252525),
                    topLeft = Offset(w * 0.54f, h * 0.38f),
                    size = Size(w * 0.22f, h * 0.54f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

@Composable
private fun DailyMixTrackRow(
    track: DailyMixTrack,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TrackItemBg)
            .clickable { }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TrackCoverThumbnail(
            style = track.artStyle,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = track.artists,
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(NeutralPillBg)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun TrackCoverThumbnail(
    style: TrackArtStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (style) {
            TrackArtStyle.ATTACH_MONO -> {
                drawRect(color = Color(0xFFF6F6F6))
                // Bold red top title block
                drawRect(
                    color = Color(0xFFD92323),
                    topLeft = Offset(w * 0.08f, h * 0.10f),
                    size = Size(w * 0.84f, h * 0.20f)
                )
                // Three stylized monochrome figures
                drawCircle(
                    color = Color(0xFF1F1F1F),
                    radius = w * 0.11f,
                    center = Offset(w * 0.24f, h * 0.56f)
                )
                drawRect(
                    color = Color(0xFF1B1B1B),
                    topLeft = Offset(w * 0.10f, h * 0.66f),
                    size = Size(w * 0.26f, h * 0.34f)
                )
                drawCircle(
                    color = Color(0xFF141414),
                    radius = w * 0.12f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                drawRect(
                    color = Color(0xFF2B2B2B),
                    topLeft = Offset(w * 0.38f, h * 0.62f),
                    size = Size(w * 0.24f, h * 0.38f)
                )
                drawCircle(
                    color = Color(0xFF222222),
                    radius = w * 0.11f,
                    center = Offset(w * 0.76f, h * 0.56f)
                )
                drawRect(
                    color = Color(0xFF161616),
                    topLeft = Offset(w * 0.64f, h * 0.66f),
                    size = Size(w * 0.26f, h * 0.34f)
                )
            }

            TrackArtStyle.MIDNIGHT_GOLD -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF1C1C22), Color(0xFF3E3524))
                    )
                )
                drawCircle(
                    color = Color(0xFFE0B85C),
                    radius = w * 0.26f,
                    center = Offset(w * 0.50f, h * 0.50f),
                    style = Stroke(width = w * 0.08f)
                )
            }

            TrackArtStyle.EMERALD_WAVE -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E3C2F), Color(0xFF478966))
                    )
                )
                drawCircle(
                    color = Color(0xFFB7E3BD).copy(alpha = 0.8f),
                    radius = w * 0.22f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
            }

            TrackArtStyle.CRIMSON_VINYL -> {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF4A192C), Color(0xFF9E2A3B))
                    )
                )
                drawCircle(
                    color = Color(0xFF1A1416),
                    radius = w * 0.32f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                drawCircle(
                    color = Color(0xFFF4D58D),
                    radius = w * 0.10f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PixelMusicHomeScreenPreview() {
    MaterialTheme(
        colorScheme = lightColorScheme(
            background = BgCream,
            surface = BgCream
        )
    ) {
        PixelMusicHomeScreen()
    }
}
```

### 关键还原细节

1. **Material You 暖调色板与层次关系**：精准提取了米白底色（`#FAF9F1`）、顶部品牌胶囊与圆形功能键的暖黄容器（`#F6EBBF`）、薄荷绿大号随机播放按钮（`#B7E3BD`）以及 `DAILY MIX` 头部从橄榄金（`#756814`）过渡到森林绿（`#3C6A46`）的横向渐变，并与浅米灰卡片容器（`#F1EFE7`）及曲目行（`#F9F8F3`）形成柔和的层级区分。
2. **宽体展示字体与自定义图形绘制**：对 `Your Mix` 与 `DAILY MIX` 应用 `graphicsLayer(scaleX = ...)` 配合字符间距还原设计图中的宽体几何展示字效；使用 `Canvas` 定制绘制了 `PixelMusic` 品牌三叶音符徽标、三张与原图色调一致的 `Quick Picks` 专辑封面占位，以及 `DAILY MIX` 右侧由花瓣形、圆形和圆角方形叠层组成的拼贴缩略图。
3. **安全区与原生滚动体验**：外层采用 `LazyColumn` 并结合 `statusBarsPadding()` 与 `navigationBarsPadding()` 合理适配系统栏安全区，`Quick Picks` 区域采用 `LazyRow` 实现顺滑横向滚动并保留右侧卡片探头预览效果。