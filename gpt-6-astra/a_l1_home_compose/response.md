```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

// 色值为基于所提供截图的视觉采样近似值；原始照片以同色调矢量插画代替。
private object ReplicaColors {
    val Background = Color(0xFFFAF8EF)
    val Ink = Color(0xFF211F19)
    val Secondary = Color(0xFF6C6961)
    val Yellow = Color(0xFFFFEFBA)
    val QuietButton = Color(0xFFEAE7DE)
    val Mint = Color(0xFFBCE4C1)
    val DarkGreen = Color(0xFF123F25)
    val MixOlive = Color(0xFF71620D)
    val MixGreen = Color(0xFF3C6349)
    val Track = Color(0xFFF7F4EB)
}

private data class Album(
    val title: String,
    val artist: String,
    val artwork: Int
)

private data class Track(
    val title: String,
    val artist: String,
    val artwork: Int
)

private val quickPicks = listOf(
    Album("Jind Mahi (Remix)", "Mastane, Raaginder, …", 0),
    Album("Zikar", "Rito Riba, Saaheal", 1),
    Album("Mangda Watan", "Talwiinder, Kid", 2)
)

private val dailyTracks = listOf(
    Track("Attach", "Sidhu Moose Wala, Steel Banglez", 3),
    Track("Zikar", "Rito Riba, Saaheal", 1),
    Track("Jind Mahi", "Mastane, Raaginder", 0),
    Track("Mangda Watan", "Talwiinder, Kid", 2)
)

@Composable
fun PixelMusicScreen() {
    var shuffleOffset by remember { mutableIntStateOf(0) }
    val tracks = remember(shuffleOffset) {
        List(dailyTracks.size) { index ->
            dailyTracks[(index + shuffleOffset) % dailyTracks.size]
        }
    }
    val safePadding = WindowInsets.safeDrawing.asPaddingValues()

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = ReplicaColors.DarkGreen,
            background = ReplicaColors.Background,
            surface = ReplicaColors.Background,
            onBackground = ReplicaColors.Ink,
            onSurface = ReplicaColors.Ink
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ReplicaColors.Background
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = safePadding.calculateLeftPadding(
                            androidx.compose.ui.unit.LayoutDirection.Ltr
                        ),
                        end = safePadding.calculateRightPadding(
                            androidx.compose.ui.unit.LayoutDirection.Ltr
                        )
                    ),
                contentPadding = PaddingValues(
                    top = safePadding.calculateTopPadding() + 5.dp,
                    bottom = safePadding.calculateBottomPadding() + 16.dp
                )
            ) {
                item {
                    Header()
                }
                item {
                    Text(
                        text = "Glad to see you, Yo! ANSHU. 🍕",
                        modifier = Modifier.padding(
                            start = 19.dp,
                            end = 12.dp,
                            top = 13.dp
                        ),
                        color = ReplicaColors.Ink,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        letterSpacing = (-0.65).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                item {
                    QuickPicks()
                }
                item {
                    YourMix(
                        onShuffle = {
                            shuffleOffset = (shuffleOffset + 1) % dailyTracks.size
                        }
                    )
                }
                item {
                    DailyMixHeader()
                }
                itemsIndexed(tracks) { index, track ->
                    TrackRow(
                        track = track,
                        index = index,
                        isLast = index == tracks.lastIndex
                    )
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .height(37.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(ReplicaColors.Yellow)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BrandMark(Modifier.size(22.dp))
            Text(
                text = "PixelMusic",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.35).sp,
                color = ReplicaColors.Ink
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(35.dp)
                .background(ReplicaColors.Yellow, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(19.dp)) {
                val ink = ReplicaColors.Ink
                drawCircle(ink, size.width * 0.22f, Offset(size.width * 0.35f, size.height * 0.57f))
                drawCircle(ink, size.width * 0.27f, Offset(size.width * 0.54f, size.height * 0.45f))
                drawCircle(ink, size.width * 0.20f, Offset(size.width * 0.73f, size.height * 0.59f))
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(size.width * 0.22f, size.height * 0.53f),
                    size = Size(size.width * 0.61f, size.height * 0.24f),
                    cornerRadius = CornerRadius(size.width * 0.1f)
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(35.dp)
                .background(ReplicaColors.Yellow, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "设置",
                tint = ReplicaColors.Ink,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            val outline = Path().apply {
                moveTo(10f, 2f)
                cubicTo(5f, 1f, 2f, 5f, 4f, 9f)
                cubicTo(0f, 12f, 3f, 18f, 7f, 18f)
                cubicTo(8f, 23f, 14f, 22f, 16f, 18f)
                cubicTo(22f, 18f, 24f, 11f, 19f, 8f)
                cubicTo(19f, 4f, 14f, 4f, 10f, 2f)
                close()
            }
            drawPath(outline, Color(0xFF796215))
            val line = Path().apply {
                moveTo(10f, 5f)
                cubicTo(3f, 9f, 15f, 10f, 8f, 16f)
                moveTo(15f, 7f)
                cubicTo(8f, 11f, 20f, 12f, 13f, 18f)
            }
            drawPath(
                line,
                ReplicaColors.Yellow,
                style = Stroke(width = 1.5f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun QuickPicks() {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 19.dp, end = 14.dp, top = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Picks",
                fontSize = 19.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp,
                color = ReplicaColors.Ink
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(width = 49.dp, height = 31.dp)
                    .background(
                        ReplicaColors.QuietButton,
                        RoundedCornerShape(18.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "更多推荐",
                    tint = Color(0xFF686454),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Row(
            modifier = Modifier
                .padding(top = 10.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            quickPicks.forEach { album ->
                Column(Modifier.width(116.dp)) {
                    AlbumArtwork(
                        kind = album.artwork,
                        modifier = Modifier
                            .size(116.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .border(
                                width = 0.7.dp,
                                color = Color(0xFFE2D8BD),
                                shape = RoundedCornerShape(19.dp)
                            )
                    )
                    Text(
                        text = album.title,
                        modifier = Modifier.padding(start = 2.dp, top = 5.dp),
                        color = ReplicaColors.Ink,
                        fontSize = 13.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = album.artist,
                        modifier = Modifier.padding(start = 2.dp, top = 1.dp),
                        color = Color(0xFF555249),
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun YourMix(onShuffle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 26.dp, end = 24.dp, top = 31.dp, bottom = 35.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Your\nMix",
                style = TextStyle(
                    color = ReplicaColors.Ink,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = 34.sp,
                    lineHeight = 29.sp,
                    letterSpacing = (-1.5).sp
                )
            )
            Text(
                text = "Today's Mix for you",
                modifier = Modifier.padding(start = 5.dp, top = 8.dp),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = ReplicaColors.Secondary
            )
        }
        Box(
            modifier = Modifier
                .padding(bottom = 6.dp)
                .size(76.dp)
                .shadow(
                    elevation = 5.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF718B68),
                    spotColor = Color(0xFF718B68)
                )
                .background(ReplicaColors.Mint, CircleShape)
                .clip(CircleShape)
                .clickable(onClickLabel = "随机播放每日歌单", onClick = onShuffle),
            contentAlignment = Alignment.Center
        ) {
            ShuffleMark(Modifier.size(26.dp))
        }
    }
}

@Composable
private fun ShuffleMark(modifier: Modifier) {
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            val stroke = Stroke(width = 2f, cap = StrokeCap.Round)
            val paths = Path().apply {
                moveTo(4f, 19f)
                lineTo(19f, 4f)
                moveTo(14f, 4f)
                lineTo(19f, 4f)
                lineTo(19f, 9f)
                moveTo(4f, 4f)
                lineTo(8f, 8f)
                moveTo(14f, 14f)
                lineTo(19f, 19f)
                moveTo(14f, 19f)
                lineTo(19f, 19f)
                lineTo(19f, 14f)
            }
            drawPath(paths, ReplicaColors.DarkGreen, style = stroke)
        }
    }
}

@Composable
private fun DailyMixHeader() {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(topStart = 27.dp, topEnd = 27.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(ReplicaColors.MixOlive, ReplicaColors.MixGreen)
                )
            )
            .padding(start = 17.dp, end = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "DAILY MIX",
                color = Color(0xFFFFFCEC),
                fontSize = 20.sp,
                lineHeight = 23.sp,
                letterSpacing = 0.1.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Based on History",
                color = Color(0xFFE9E4CA),
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
        Box(Modifier.size(width = 81.dp, height = 43.dp)) {
            AlbumArtwork(
                kind = 3,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(29.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .border(2.dp, Color.White, RoundedCornerShape(9.dp))
            )
            AlbumArtwork(
                kind = 0,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(2.dp, Color.White, CircleShape)
            )
            AlbumArtwork(
                kind = 3,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .border(2.dp, Color.White, RoundedCornerShape(11.dp))
            )
        }
    }
}

@Composable
private fun TrackRow(track: Track, index: Int, isLast: Boolean) {
    val outerShape = if (isLast) {
        RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
    } else {
        RoundedCornerShape(0.dp)
    }

    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(outerShape)
            .background(Color(0xFFF1EEE4))
            .padding(
                start = 6.dp,
                end = 6.dp,
                top = if (index == 0) 8.dp else 3.dp,
                bottom = if (isLast) 7.dp else 0.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
                .background(ReplicaColors.Track, RoundedCornerShape(9.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(
                kind = track.artwork,
                modifier = Modifier
                    .size(39.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp, end = 8.dp)
            ) {
                Text(
                    text = track.title,
                    color = ReplicaColors.Ink,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    color = ReplicaColors.Secondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(Color(0xFFEDEAE1), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "${track.title} 的更多选项",
                    tint = Color(0xFF514D43),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AlbumArtwork(kind: Int, modifier: Modifier = Modifier) {
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            scale(size.width / 116f, size.height / 116f, pivot = Offset.Zero) {
                when (kind) {
                    0 -> drawHarvestCover()
                    1 -> drawZikarCover()
                    2 -> drawDarkPortrait()
                    else -> drawAttachCover()
                }
            }
        }
        when (kind) {
            1 -> Text(
                text = "ਯਾਦਾਂ",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 5.dp),
                color = Color(0xFFB81335),
                fontSize = 29.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
            3 -> Text(
                text = "ATTACH",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp),
                color = Color(0xFFB93725),
                fontSize = 8.sp,
                lineHeight = 9.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
    }
}

private fun DrawScope.drawHarvestCover() {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF3D7B9),
                Color(0xFFE9C078),
                Color(0xFFAA7223)
            ),
            startY = 0f,
            endY = 116f
        ),
        size = Size(116f, 116f)
    )
    drawRect(Color(0xFF9D8455), Offset(0f, 31f), Size(116f, 6f))
    drawRect(Color(0xFFD6B782), Offset(7f, 26f), Size(23f, 12f))
    drawLine(Color(0xFF6D593D), Offset(14f, 7f), Offset(17f, 38f), 3f)

    val random = Random(12)
    repeat(58) {
        drawCircle(
            color = listOf(
                Color(0xFF715C35),
                Color(0xFF927444),
                Color(0xFFAD8B51)
            )[it % 3],
            radius = random.nextFloat() * 6f + 1f,
            center = Offset(random.nextFloat() * 35f, random.nextFloat() * 25f)
        )
    }
    repeat(290) {
        val x = random.nextFloat() * 116f
        val y = 41f + random.nextFloat() * 75f
        drawLine(
            Color(0xFF8C7E35),
            Offset(x, y),
            Offset(x - 1f, y - 6f),
            0.7f
        )
        drawCircle(
            if (it % 3 == 0) Color(0xFFF2C12E) else Color(0xFFDDA01B),
            1.2f,
            Offset(x - 1f, y - 6f)
        )
    }
    val shawl = Path().apply {
        moveTo(39f, 48f)
        cubicTo(28f, 48f, 27f, 61f, 23f, 70f)
        lineTo(8f, 102f)
        cubicTo(28f, 117f, 49f, 110f, 64f, 98f)
        lineTo(48f, 80f)
        cubicTo(48f, 65f, 52f, 54f, 39f, 48f)
        close()
    }
    drawPath(shawl, Color(0xFFC2926B))
    repeat(13) {
        val x = 16f + it * 2.7f
        drawLine(
            Color(0xFF9A684E),
            Offset(36f + it * 0.6f, 57f),
            Offset(x, 104f),
            0.65f
        )
    }
    drawOval(Color(0xFFB98053), Offset(41f, 55f), Size(11f, 14f))
    drawLine(
        Color(0xFFC19572),
        Offset(47f, 79f),
        Offset(69f, 87f),
        7f,
        StrokeCap.Round
    )
    drawOval(Color(0xFF785D2C), Offset(62f, 84f), Size(31f, 14f))
    drawOval(Color(0xFF85904A), Offset(63f, 82f), Size(29f, 8f))
}

private fun DrawScope.drawZikarCover() {
    drawRect(Color(0xFFB7193B), size = Size(116f, 116f))
    drawRoundRect(
        color = Color(0xFFF4E79A),
        topLeft = Offset(5f, 3f),
        size = Size(106f, 110f),
        cornerRadius = CornerRadius(14f)
    )
    val random = Random(31)
    repeat(75) {
        drawCircle(
            Color(0xFFB9A753).copy(alpha = 0.45f),
            random.nextFloat() * 1.4f + 0.3f,
            Offset(
                7f + random.nextFloat() * 101f,
                random.nextFloat() * 116f
            )
        )
    }
    drawRect(Color(0xFF3A3529), Offset(12f, 66f), Size(35f, 33f))
    drawRect(Color(0xFF746349), Offset(17f, 57f), Size(25f, 8f))
    drawCircle(Color(0xFF242B25), 11f, Offset(31f, 82f))
    drawLine(Color(0xFF292C25), Offset(27f, 49f), Offset(25f, 66f), 3f)
    drawOval(Color(0xFF262720), Offset(77f, 31f), Size(23f, 26f))
    drawOval(Color(0xFFB78B68), Offset(79f, 39f), Size(16f, 20f))
    val coat = Path().apply {
        moveTo(73f, 54f)
        lineTo(93f, 52f)
        lineTo(108f, 91f)
        lineTo(75f, 102f)
        lineTo(46f, 93f)
        lineTo(59f, 70f)
        close()
    }
    drawPath(coat, Color(0xFF182B24))
    val shirt = Path().apply {
        moveTo(79f, 55f)
        lineTo(89f, 57f)
        lineTo(81f, 87f)
        lineTo(69f, 77f)
        close()
    }
    drawPath(shirt, Color(0xFFB7AA87))
    drawLine(Color(0xFF17251E), Offset(78f, 96f), Offset(49f, 110f), 17f)
    drawLine(Color(0xFF1C2A21), Offset(58f, 90f), Offset(24f, 99f), 15f)
    drawLine(Color(0xFFB99470), Offset(94f, 75f), Offset(98f, 91f), 5f)
}

private fun DrawScope.drawDarkPortrait() {
    drawRect(
        brush = Brush.linearGradient(
            listOf(Color(0xFF080E0D), Color(0xFF2D332B), Color(0xFF101312)),
            start = Offset.Zero,
            end = Offset(116f, 116f)
        ),
        size = Size(116f, 116f)
    )
    drawOval(Color(0xFF141918), Offset(27f, 12f), Size(70f, 83f))
    drawOval(Color(0xFFB0A385), Offset(42f, 24f), Size(45f, 64f))
    drawOval(Color(0xFF1B201C), Offset(34f, 13f), Size(61f, 22f))
    drawLine(Color(0xFF252A24), Offset(44f, 44f), Offset(59f, 43f), 5f)
    drawLine(Color(0xFF252A24), Offset(68f, 43f), Offset(83f, 42f), 5f)
    drawLine(Color(0xFFDDD4AF), Offset(48f, 46f), Offset(57f, 46f), 2f)
    drawLine(Color(0xFFDDD4AF), Offset(69f, 45f), Offset(79f, 45f), 2f)
    val smile = Path().apply {
        moveTo(47f, 61f)
        quadraticTo(65f, 75f, 84f, 58f)
    }
    drawPath(smile, Color(0xFF33382F), style = Stroke(6f, cap = StrokeCap.Round))
    drawPath(smile, Color(0xFFE3D7B6), style = Stroke(2f, cap = StrokeCap.Round))
    val jacket = Path().apply {
        moveTo(37f, 76f)
        lineTo(64f, 91f)
        lineTo(90f, 73f)
        lineTo(116f, 99f)
        lineTo(116f, 116f)
        lineTo(12f, 116f)
        close()
    }
    drawPath(jacket, Color(0xFF272D28))
    drawLine(Color(0xFF82785A), Offset(37f, 83f), Offset(54f, 116f), 2f)
    drawLine(Color(0xFF82785A), Offset(90f, 82f), Offset(74f, 116f), 2f)
}

private fun DrawScope.drawAttachCover() {
    drawRect(Color(0xFFF3F1E7), size = Size(116f, 116f))
    val random = Random(9)
    repeat(55) {
        drawLine(
            Color(0xFFD4D5CC),
            Offset(random.nextFloat() * 116f, 25f),
            Offset(random.nextFloat() * 116f, 116f),
            0.5f
        )
    }
    repeat(3) { index ->
        val x = 22f + index * 32f
        drawCircle(Color(0xFF242A28), 8f, Offset(x, 48f + index * 3f))
        rotate(
            degrees = if (index == 1) -5f else 4f,
            pivot = Offset(x, 76f)
        ) {
            drawRoundRect(
                color = if (index == 1) Color(0xFF444945) else Color(0xFF191E1E),
                topLeft = Offset(x - 10f, 58f),
                size = Size(20f, 32f),
                cornerRadius = CornerRadius(4f)
            )
            drawLine(Color(0xFF222725), Offset(x - 5f, 86f), Offset(x - 7f, 114f), 7f)
            drawLine(Color(0xFF222725), Offset(x + 5f, 86f), Offset(x + 8f, 114f), 7f)
        }
    }
}

@Preview(
    name = "PixelMusic · Design Replica",
    showBackground = true,
    showSystemUi = true,
    widthDp = 341,
    heightDp = 640,
    backgroundColor = 0xFFFAF8EF
)
@Composable
private fun PixelMusicScreenPreview() {
    PixelMusicScreen()
}
```

1. **布局与间距**：以截图约 341dp 的页面宽度为参考，设置 16dp 主边距、116dp 推荐封面、10dp 卡片间距，以及 76dp 随机播放按钮；横向推荐允许露出下一张卡片，页面主体支持纵向滚动。
2. **颜色与形状**：还原暖白底色、淡黄色品牌胶囊、薄荷绿圆形按钮和橄榄黄至深绿的歌单渐变，分别设置封面 19dp、歌单顶部 27dp 圆角。色值依据截图视觉估算，不能视为原始设计文件的精确取色。
3. **绘制与适配**：品牌标记、随机播放符号及专辑占位插画使用 Canvas；标准图标使用 Material Icons。通过 `WindowInsets.safeDrawing` 避让系统安全区，包含本地数据、可点击换序的随机按钮及完整 Preview。原图照片与定制字体以矢量插画和系统字体近似呈现。