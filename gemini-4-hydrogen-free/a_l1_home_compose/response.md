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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private object PixelMusicColors {
    val ScreenBackground = Color(0xFFFCF9F1)
    val TopBarPill = Color(0xFFF7EBBF)
    val BrandBadgeOlive = Color(0xFF7B6919)
    val InkPrimary = Color(0xFF191814)
    val InkSecondary = Color(0xFF66635A)
    val NeutralButton = Color(0xFFEBE8E0)
    val MixMintGreen = Color(0xFFB5E3BA)
    val DailyMixContainer = Color(0xFFF0EDE7)
    val DailyMixBannerStart = Color(0xFF81721C)
    val DailyMixBannerMid = Color(0xFF56631E)
    val DailyMixBannerEnd = Color(0xFF2D5020)
    val TrackMoreButton = Color(0xFFE5E2DB)
}

enum class QuickPickCoverStyle {
    GOLDEN_FIELD,
    RETRO_YELLOW_ZIKAR,
    DARK_SKULL,
    SUNSET_ACOUSTIC
}

data class QuickPickItem(
    val id: String,
    val title: String,
    val artists: String,
    val coverStyle: QuickPickCoverStyle
)

data class DailyMixTrack(
    val id: String,
    val title: String,
    val artists: String,
    val badgeText: String,
    val accentColor: Color
)

private val mockQuickPicks = listOf(
    QuickPickItem(
        id = "qp_1",
        title = "Jind Mahi (Rem...",
        artists = "Mastane, Raaginder,...",
        coverStyle = QuickPickCoverStyle.GOLDEN_FIELD
    ),
    QuickPickItem(
        id = "qp_2",
        title = "Zikar",
        artists = "Rito Riba, Saaheal",
        coverStyle = QuickPickCoverStyle.RETRO_YELLOW_ZIKAR
    ),
    QuickPickItem(
        id = "qp_3",
        title = "Mangda Wa...",
        artists = "Talwiinder, Kid...",
        coverStyle = QuickPickCoverStyle.DARK_SKULL
    ),
    QuickPickItem(
        id = "qp_4",
        title = "Kinna Chir",
        artists = "The PropheC",
        coverStyle = QuickPickCoverStyle.SUNSET_ACOUSTIC
    )
)

private val mockDailyMixTracks = listOf(
    DailyMixTrack(
        id = "dm_1",
        title = "Attach",
        artists = "Sidhu Moose Wala, Steel Bangl...",
        badgeText = "ATTACH",
        accentColor = Color(0xFFD32F2F)
    ),
    DailyMixTrack(
        id = "dm_2",
        title = "Street Dreams",
        artists = "DIVINE, Karan Aujla",
        badgeText = "DREAMS",
        accentColor = Color(0xFF2E2E2E)
    ),
    DailyMixTrack(
        id = "dm_3",
        title = "Softly",
        artists = "Karan Aujla, Ikky",
        badgeText = "SOFTLY",
        accentColor = Color(0xFF5D4037)
    ),
    DailyMixTrack(
        id = "dm_4",
        title = "295",
        artists = "Sidhu Moose Wala",
        badgeText = "295",
        accentColor = Color(0xFF37474F)
    )
)

@Composable
fun PixelMusicHomeScreen(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = PixelMusicColors.ScreenBackground
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                TopHeaderBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Glad to see you, Yo! ANSHU. \uD83C\uDF55",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = PixelMusicColors.InkPrimary,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                QuickPicksHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(mockQuickPicks, key = { it.id }) { item ->
                        QuickPickCard(item = item)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(26.dp))
                YourMixSection(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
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
private fun TopHeaderBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(PixelMusicColors.TopBarPill)
                .clickable { }
                .padding(start = 8.dp, end = 18.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ScallopedMusicBadge(size = 30.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "PixelMusic",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = PixelMusicColors.InkPrimary,
                letterSpacing = (-0.3).sp
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(PixelMusicColors.TopBarPill)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Cloud,
                    contentDescription = "Cloud Sync",
                    tint = PixelMusicColors.InkPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(PixelMusicColors.TopBarPill)
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = PixelMusicColors.InkPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

@Composable
private fun ScallopedMusicBadge(size: Dp) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseRadius = this.size.minDimension * 0.42f
            val lobeAmplitude = this.size.minDimension * 0.08f
            val lobes = 8
            val steps = 120
            val path = Path()

            for (i in 0..steps) {
                val angle = (2.0 * PI * i) / steps
                val radius = baseRadius + lobeAmplitude * cos(lobes * angle).toFloat()
                val x = center.x + radius * cos(angle).toFloat()
                val y = center.y + radius * sin(angle).toFloat()
                if (i == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            path.close()
            drawPath(path = path, color = PixelMusicColors.BrandBadgeOlive)
        }

        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = PixelMusicColors.TopBarPill,
            modifier = Modifier.size(size * 0.56f)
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
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = PixelMusicColors.InkPrimary,
            letterSpacing = (-0.2).sp
        )

        Box(
            modifier = Modifier
                .width(50.dp)
                .height(30.dp)
                .clip(CircleShape)
                .background(PixelMusicColors.NeutralButton)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "See all Quick Picks",
                tint = PixelMusicColors.InkPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun QuickPickCard(item: QuickPickItem) {
    Column(
        modifier = Modifier
            .width(134.dp)
            .clickable { }
    ) {
        QuickPickArtwork(
            style = item.coverStyle,
            modifier = Modifier.size(134.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = PixelMusicColors.InkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.artists,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = PixelMusicColors.InkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickPickArtwork(
    style: QuickPickCoverStyle,
    modifier: Modifier = Modifier
) {
    when (style) {
        QuickPickCoverStyle.GOLDEN_FIELD -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFE7C7B2),
                                Color(0xFFDFB054),
                                Color(0xFFC08620),
                                Color(0xFF6B4C1E)
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFE7CFC2), Color(0xFFE5BE7C)),
                            startY = 0f,
                            endY = size.height * 0.42f
                        ),
                        size = Size(size.width, size.height * 0.42f)
                    )
                    // Horizon hills
                    drawCircle(
                        color = Color(0xFF9F7E4B),
                        radius = size.width * 0.45f,
                        center = Offset(size.width * 0.25f, size.height * 0.48f)
                    )
                    // Mustard yellow field wave
                    val fieldPath = Path().apply {
                        moveTo(0f, size.height * 0.44f)
                        quadraticBezierTo(
                            size.width * 0.5f,
                            size.height * 0.36f,
                            size.width,
                            size.height * 0.46f
                        )
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(
                        path = fieldPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFE1B12C), Color(0xFF8C6318)),
                            startY = size.height * 0.4f,
                            endY = size.height
                        )
                    )
                    // Silhouette draped shawl figure
                    val figurePath = Path().apply {
                        moveTo(size.width * 0.22f, size.height * 0.85f)
                        quadraticBezierTo(
                            size.width * 0.28f,
                            size.height * 0.44f,
                            size.width * 0.45f,
                            size.height * 0.46f
                        )
                        quadraticBezierTo(
                            size.width * 0.58f,
                            size.height * 0.56f,
                            size.width * 0.54f,
                            size.height * 0.86f
                        )
                        close()
                    }
                    drawPath(path = figurePath, color = Color(0xFFB57B52))
                    drawCircle(
                        color = Color(0xFF8A593C),
                        radius = size.width * 0.1f,
                        center = Offset(size.width * 0.65f, size.height * 0.80f)
                    )
                }
            }
        }

        QuickPickCoverStyle.RETRO_YELLOW_ZIKAR -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFB33159))
                    .padding(5.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF3EE92))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Retro TV & dark figure silhouette
                    drawRoundRect(
                        color = Color(0xFF29211E),
                        topLeft = Offset(size.width * 0.16f, size.height * 0.48f),
                        size = Size(size.width * 0.24f, size.height * 0.30f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRect(
                        color = Color(0xFFDCE0D9),
                        topLeft = Offset(size.width * 0.19f, size.height * 0.52f),
                        size = Size(size.width * 0.15f, size.height * 0.12f)
                    )
                    // Sitting figure silhouette
                    drawCircle(
                        color = Color(0xFF1D1D1D),
                        radius = size.width * 0.085f,
                        center = Offset(size.width * 0.61f, size.height * 0.37f)
                    )
                    val suitPath = Path().apply {
                        moveTo(size.width * 0.48f, size.height * 0.48f)
                        lineTo(size.width * 0.78f, size.height * 0.46f)
                        lineTo(size.width * 0.86f, size.height * 0.88f)
                        lineTo(size.width * 0.36f, size.height * 0.88f)
                        close()
                    }
                    drawPath(path = suitPath, color = Color(0xFF142419))
                    // Decorative pink stars
                    drawCircle(
                        color = Color(0xFFDB3E6D),
                        radius = 4f,
                        center = Offset(size.width * 0.14f, size.height * 0.26f)
                    )
                    drawCircle(
                        color = Color(0xFFDB3E6D),
                        radius = 4f,
                        center = Offset(size.width * 0.85f, size.height * 0.24f)
                    )
                }
                Text(
                    text = "DIL",
                    color = Color(0xFFDA2C5E),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                        .rotate(-6f)
                )
            }
        }

        QuickPickCoverStyle.DARK_SKULL -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF283E40), Color(0xFF0E1315))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Jacket shoulders
                    drawArc(
                        color = Color(0xFF2A1D17),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(size.width * 0.08f, size.height * 0.68f),
                        size = Size(size.width * 0.84f, size.height * 0.65f)
                    )
                    // Face / skull silhouette
                    drawOval(
                        color = Color(0xFFCFCAC2),
                        topLeft = Offset(size.width * 0.30f, size.height * 0.18f),
                        size = Size(size.width * 0.40f, size.height * 0.50f)
                    )
                    drawCircle(
                        color = Color(0xFF141616),
                        radius = size.width * 0.055f,
                        center = Offset(size.width * 0.44f, size.height * 0.41f)
                    )
                    drawCircle(
                        color = Color(0xFF141616),
                        radius = size.width * 0.055f,
                        center = Offset(size.width * 0.58f, size.height * 0.41f)
                    )
                    // Hair
                    drawArc(
                        color = Color(0xFF111214),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(size.width * 0.28f, size.height * 0.14f),
                        size = Size(size.width * 0.44f, size.height * 0.24f)
                    )
                }
            }
        }

        QuickPickCoverStyle.SUNSET_ACOUSTIC -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF3E2723), Color(0xFFD84315), Color(0xFFFFB74D))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFFFFE082).copy(alpha = 0.7f),
                        radius = size.width * 0.24f,
                        center = Offset(size.width * 0.5f, size.height * 0.42f)
                    )
                }
            }
        }
    }
}

@Composable
private fun YourMixSection(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Your\nMix",
                fontSize = 36.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Medium,
                color = PixelMusicColors.InkPrimary,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Today's Mix for you",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = PixelMusicColors.InkSecondary
            )
        }

        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(PixelMusicColors.MixMintGreen)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = "Shuffle Your Mix",
                tint = PixelMusicColors.InkPrimary,
                modifier = Modifier