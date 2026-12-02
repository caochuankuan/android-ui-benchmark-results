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
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private object PixelMusicColors {
    val Background = Color(0xFFFAF9F1)
    val TopBarYellow = Color(0xFFF7EBB7)
    val LogoBadgeOlive = Color(0xFF6B5912)
    val TextPrimary = Color(0xFF1C1B17)
    val TextSecondary = Color(0xFF6B6960)
    val PillNeutral = Color(0xFFEBE9DF)
    val MixMintGreen = Color(0xFFB4E3BD)
    val DailyMixContainer = Color(0xFFEFECE2)
    val DailyMixItemBg = Color(0xFFF8F7F1)
    val DailyMixGradientStart = Color(0xFF8C711A)
    val DailyMixGradientMid = Color(0xFF687227)
    val DailyMixGradientEnd = Color(0xFF3F5E30)
}

enum class QuickPickCoverStyle {
    GOLDEN_FIELD,
    RETRO_POSTER,
    DARK_PORTRAIT
}

enum class TrackCoverStyle {
    ATTACH_TRIO,
    WARM_VINYL,
    NIGHT_DRIVE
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
    val coverStyle: TrackCoverStyle
)

private val mockQuickPicks = listOf(
    QuickPickItem(
        id = "qp_1",
        title = "Jind Mahi (Remix)",
        artists = "Mastane, Raaginder, Gurlez",
        coverStyle = QuickPickCoverStyle.GOLDEN_FIELD
    ),
    QuickPickItem(
        id = "qp_2",
        title = "Zikar",
        artists = "Rito Riba, Saaheal",
        coverStyle = QuickPickCoverStyle.RETRO_POSTER
    ),
    QuickPickItem(
        id = "qp_3",
        title = "Mangda Wa",
        artists = "Talwiinder, Kid",
        coverStyle = QuickPickCoverStyle.DARK_PORTRAIT
    )
)

private val mockDailyMixTracks = listOf(
    DailyMixTrack(
        id = "dm_1",
        title = "Attach",
        artists = "Sidhu Moose Wala, Steel Banglez",
        coverStyle = TrackCoverStyle.ATTACH_TRIO
    ),
    DailyMixTrack(
        id = "dm_2",
        title = "Softly",
        artists = "Karan Aujla, Ikky",
        coverStyle = TrackCoverStyle.WARM_VINYL
    ),
    DailyMixTrack(
        id = "dm_3",
        title = "Wishes",
        artists = "Hasan Raheem, Umair, Talwiinder",
        coverStyle = TrackCoverStyle.NIGHT_DRIVE
    )
)

@Composable
fun PixelMusicHomeScreen(
    modifier: Modifier = Modifier,
    userName: String = "ANSHU",
    quickPicks: List<QuickPickItem> = mockQuickPicks,
    dailyMixTracks: List<DailyMixTrack> = mockDailyMixTracks
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = PixelMusicColors.Background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                TopHeaderBar(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            item {
                GreetingSection(
                    userName = userName,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            item {
                QuickPicksHeader(
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 12.dp
                    )
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(quickPicks, key = { it.id }) { item ->
                        QuickPickCard(item = item)
                    }
                }
            }

            item {
                YourMixBanner(
                    modifier = Modifier.padding(
                        start = 24.dp,
                        end = 24.dp,
                        top = 28.dp,
                        bottom = 22.dp
                    )
                )
            }

            item {
                DailyMixCard(
                    tracks = dailyMixTracks,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun TopHeaderBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = PixelMusicColors.TopBarYellow,
            shape = CircleShape,
            modifier = Modifier
                .height(44.dp)
                .clip(CircleShape)
                .clickable { }
        ) {
            Row(
                modifier = Modifier.padding(start = 10.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelMusicLogoBadge(modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PixelMusic",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PixelMusicColors.TextPrimary,
                    letterSpacing = (-0.2).sp
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = PixelMusicColors.TopBarYellow,
                shape = CircleShape,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable { }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Cloud,
                        contentDescription = "Cloud",
                        tint = PixelMusicColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                color = PixelMusicColors.TopBarYellow,
                shape = CircleShape,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable { }
            ) {
                Box(contentAlignment = Alignment.Center) {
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
}

@Composable
private fun PixelMusicLogoBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = size.minDimension * 0.44f
        val lobeAmplitude = size.minDimension * 0.08f
        val path = Path()
        val steps = 72
        for (i in 0..steps) {
            val angle = (i.toFloat() / steps) * 2f * PI.toFloat()
            val radius = baseRadius + lobeAmplitude * cos(6f * angle)
            val x = center.x + radius * cos(angle)
            val y = center.y + radius * sin(angle)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = PixelMusicColors.LogoBadgeOlive)

        val noteHeadCenter = Offset(size.width * 0.44f, size.height * 0.62f)
        drawCircle(
            color = Color.White,
            radius = size.minDimension * 0.12f,
            center = noteHeadCenter
        )
        val stemPath = Path().apply {
            moveTo(size.width * 0.53f, size.height * 0.61f)
            lineTo(size.width * 0.53f, size.height * 0.28f)
            quadraticTo(
                size.width * 0.69f,
                size.height * 0.31f,
                size.width * 0.67f,
                size.height * 0.44f
            )
        }
        drawPath(
            path = stemPath,
            color = Color.White,
            style = Stroke(
                width = size.minDimension * 0.08f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun GreetingSection(
    userName: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Glad to see you, Yo! $userName. \uD83C\uDF55",
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold,
        color = PixelMusicColors.TextPrimary,
        letterSpacing = (-0.3).sp,
        modifier = modifier
    )
}

@Composable
private fun QuickPicksHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Quick Picks",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = PixelMusicColors.TextPrimary,
            letterSpacing = (-0.2).sp
        )

        Surface(
            color = PixelMusicColors.PillNeutral,
            shape = CircleShape,
            modifier = Modifier
                .width(56.dp)
                .height(34.dp)
                .clip(CircleShape)
                .clickable { }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "See all Quick Picks",
                    tint = Color(0xFF494842),
                    modifier = Modifier.size(19.dp)
                )
            }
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
            .width(144.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { }
    ) {
        QuickPickArtwork(
            style = item.coverStyle,
            modifier = Modifier
                .size(144.dp)
                .clip(RoundedCornerShape(18.dp))
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = item.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = PixelMusicColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = item.artists,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = PixelMusicColors.TextSecondary,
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
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (style) {
            QuickPickCoverStyle.GOLDEN_FIELD -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF3D4BA),
                            Color(0xFFDEAB78),
                            Color(0xFFC58C31),
                            Color(0xFF936217)
                        )
                    )
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x00D89E28),
                            Color(0xFFD6A024),
                            Color(0xFF9E6A1A)
                        )
                    ),
                    topLeft = Offset(0f, h * 0.34f),
                    size = Size(w, h * 0.66f)
                )
                drawCircle(
                    color = Color(0x667B5A28),
                    radius = w * 0.14f,
                    center = Offset(w * 0.14f, h * 0.33f)
                )
                drawCircle(
                    color = Color(0x557B5A28),
                    radius = w * 0.11f,
                    center = Offset(w * 0.32f, h * 0.35f)
                )
                val personPath = Path().apply {
                    moveTo(w * 0.14f, h * 0.92f)
                    quadraticTo(w * 0.10f, h * 0.68f, w * 0.25f, h * 0.48f)
                    quadraticTo(w * 0.37f, h * 0.42f, w * 0.46f, h * 0.56f)
                    lineTo(w * 0.58f, h * 0.85f)
                    lineTo(w * 0.30f, h * 0.95f)
                    close()
                }
                drawPath(
                    path = personPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFCCA07D), Color(0xFF9E6E4F))
                    )
                )
                drawOval(
                    color = Color(0xFF7D5324),
                    topLeft = Offset(w * 0.56f, h * 0.72f),
                    size = Size(w * 0.25f, h * 0.16f)
                )
            }

            QuickPickCoverStyle.RETRO_POSTER -> {
                drawRect(color = Color(0xFF9E1F4E))
                drawRoundRect(
                    color = Color(0xFFF6F2B4),
                    topLeft = Offset(w * 0.05f, h * 0.05f),
                    size = Size(w * 0.90f, h * 0.90f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                drawArc(
                    color = Color(0xFFE63961),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.14f, h * 0.12f),
                    size = Size(w * 0.72f, h * 0.24f),
                    style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
                )
                drawRoundRect(
                    color = Color(0xFF3E2D24),
                    topLeft = Offset(w * 0.15f, h * 0.48f),
                    size = Size(w * 0.24f, h * 0.30f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRect(
                    color = Color(0xFFDAD7CE),
                    topLeft = Offset(w * 0.18f, h * 0.51f),
                    size = Size(w * 0.14f, h * 0.11f)
                )
                val suitPath = Path().apply {
                    moveTo(w * 0.34f, h * 0.92f)
                    lineTo(w * 0.52f, h * 0.65f)
                    lineTo(w * 0.64f, h * 0.44f)
                    lineTo(w * 0.78f, h * 0.47f)
                    lineTo(w * 0.88f, h * 0.86f)
                    lineTo(w * 0.62f, h * 0.93f)
                    close()
                }
                drawPath(path = suitPath, color = Color(0xFF19221C))
                drawCircle(
                    color = Color(0xFFD7AD96),
                    radius = w * 0.09f,
                    center = Offset(w * 0.69f, h * 0.37f)
                )
                drawCircle(
                    color = Color(0xFF171717),
                    radius = w * 0.095f,
                    center = Offset(w * 