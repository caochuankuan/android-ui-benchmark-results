```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PageCream = Color(0xFFFBF8EE)
private val Ink = Color(0xFF201F1A)
private val MutedInk = Color(0xFF77736A)
private val Olive = Color(0xFF6F6813)
private val PaleYellow = Color(0xFFF9EAB5)
private val Mint = Color(0xFFB9E5C9)

private data class MockAlbum(
    val title: String,
    val subtitle: String,
    val style: AlbumStyle
)

private enum class AlbumStyle { FIELD, POSTER, DARK }

private val mockAlbums = listOf(
    MockAlbum("Jind Mahi (Rem...", "Mastane, Raaginder,...", AlbumStyle.FIELD),
    MockAlbum("Zikar", "Rito Riba, Saaheal", AlbumStyle.POSTER),
    MockAlbum("Mangwa W...", "Talwinder, K...", AlbumStyle.DARK),
    MockAlbum("Safar", "Indie Mix", AlbumStyle.FIELD)
)

@Composable
fun PixelMusicScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageCream)
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
    ) {
        Header()

        Text(
            text = "Glad to see you, Yo! ANSHU. 🍕",
            color = Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 19.dp, end = 16.dp, top = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 19.dp, end = 14.dp, top = 16.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Picks",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Surface(
                modifier = Modifier.size(width = 50.dp, height = 32.dp),
                shape = CircleShape,
                color = Color(0xFFECE9DF)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "More quick picks",
                        tint = Color(0xFF706D62),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            mockAlbums.forEach { album ->
                AlbumCard(album)
            }
        }

        MixSection()

        DailyMixCard(
            modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 34.dp)
        )

        Column(
            modifier = Modifier
                .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 24.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF4F1E8))
        ) {
            DailyTrackRow()
            DailyTrackRow(title = "295", artist = "Sidhu Moose Wala, The Kidd")
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 19.dp, end = 16.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = PaleYellow,
            modifier = Modifier.size(25.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("◖", color = Olive, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier
                .padding(start = 5.dp)
                .clip(CircleShape)
                .background(PaleYellow)
                .padding(start = 8.dp, end = 13.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PixelMusic",
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.weight(1f))

        RoundHeaderButton(Icons.Default.Cloud, "Cloud")
        Spacer(Modifier.size(8.dp))
        RoundHeaderButton(Icons.Default.Settings, "Settings")
    }
}

@Composable
private fun RoundHeaderButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String
) {
    Surface(
        modifier = Modifier.size(34.dp),
        shape = CircleShape,
        color = PaleYellow
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = Ink,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun AlbumCard(album: MockAlbum) {
    Column(modifier = Modifier.size(width = 116.dp, height = 163.dp)) {
        AlbumArtwork(
            style = album.style,
            modifier = Modifier
                .size(116.dp)
                .clip(RoundedCornerShape(18.dp))
        )
        Text(
            text = album.title,
            color = Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 4.dp, top = 6.dp)
        )
        Text(
            text = album.subtitle,
            color = MutedInk,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 4.dp, top = 1.dp)
        )
    }
}

@Composable
private fun AlbumArtwork(style: AlbumStyle, modifier: Modifier = Modifier) {
    val colors = when (style) {
        AlbumStyle.FIELD -> listOf(Color(0xFFBC8A50), Color(0xFF7B8B3B), Color(0xFFDAAA53))
        AlbumStyle.POSTER -> listOf(Color(0xFFFFD86E), Color(0xFFBD1741), Color(0xFF18221C))
        AlbumStyle.DARK -> listOf(Color(0xFF121516), Color(0xFF333638), Color(0xFF080B0D))
    }

    Box(
        modifier = modifier.background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            when (style) {
                AlbumStyle.FIELD -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0x22FFF4C0), Color(0x00332211))
                        )
                    )
                    for (i in 0..7) {
                        val x = size.width * (i / 7f)
                        drawLine(
                            color = Color(0x6670502A),
                            start = Offset(x, size.height * 0.58f),
                            end = Offset(x - 13f, size.height),
                            strokeWidth = 2f
                        )
                    }
                    drawCircle(
                        color = Color(0xFFB8906A),
                        radius = size.width * 0.15f,
                        center = Offset(size.width * 0.45f, size.height * 0.61f)
                    )
                    drawOval(
                        color = Color(0xFF74523B),
                        topLeft = Offset(size.width * 0.25f, size.height * 0.61f),
                        size = Size(size.width * 0.43f, size.height * 0.31f)
                    )
                    drawCircle(
                        color = Color(0xFFFFE3A0),
                        radius = 2.dp.toPx(),
                        center = Offset(size.width * 0.81f, size.height * 0.12f)
                    )
                }

                AlbumStyle.POSTER -> {
                    drawRoundRect(
                        color = Color(0x33FFF0A2),
                        topLeft = Offset(7f, 7f),
                        size = Size(size.width - 14f, size.height - 14f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f),
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = Color(0xFF111A15),
                        radius = size.width * 0.17f,
                        center = Offset(size.width * 0.64f, size.height * 0.59f)
                    )
                    drawOval(
                        color = Color(0xFF132018),
                        topLeft = Offset(size.width * 0.39f, size.height * 0.63f),
                        size = Size(size.width * 0.53f, size.height * 0.29f)
                    )
                    drawRect(
                        color = Color(0xFF37332B),
                        topLeft = Offset(size.width * 0.11f, size.height * 0.55f),
                        size = Size(size.width * 0.23f, size.height * 0.22f)
                    )
                }

                AlbumStyle.DARK -> {
                    drawCircle(
                        color = Color(0xFFBCB7A7),
                        radius = size.width * 0.29f,
                        center = Offset(size.width * 0.57f, size.height * 0.43f)
                    )
                    drawCircle(
                        color = Color(0xFF17191A),
                        radius = size.width * 0.23f,
                        center = Offset(size.width * 0.57f, size.height * 0.43f)
                    )
                    drawCircle(
                        color = Color(0xFFDED7C4),
                        radius = size.width * 0.065f,
                        center = Offset(size.width * 0.48f, size.height * 0.41f)
                    )
                    drawCircle(
                        color = Color(0xFFDED7C4),
                        radius = size.width * 0.065f,
                        center = Offset(size.width * 0.66f, size.height * 0.41f)
                    )
                    drawRect(
                        color = Color(0xFF090C0D),
                        topLeft = Offset(size.width * 0.25f, size.height * 0.62f),
                        size = Size(size.width * 0.64f, size.height * 0.37f)
                    )
                }
            }
        }

        if (style == AlbumStyle.POSTER) {
            Text(
                text = "ZIKAR",
                color = Color(0xFF9A1435),
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            )
        }
        if (style == AlbumStyle.FIELD) {
            Text(
                text = "live well",
                color = Color(0xFF4D351F),
                fontSize = 6.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
            )
        }
    }
}

@Composable
private fun MixSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 26.dp, end = 24.dp, top = 22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Your\nMix",
                color = Ink,
                fontSize = 31.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Today's Mix for you",
                color = MutedInk,
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 5.dp, top = 6.dp)
            )
        }

        Surface(
            modifier = Modifier
                .padding(end = 0.dp)
                .size(76.dp)
                .shadow(8.dp, CircleShape),
            shape = CircleShape,
            color = Mint
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle mix",
                    tint = Color(0xFF123D2B),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyMixCard(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(63.dp)
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF766A0A), Color(0xFF355C42))
                )
            )
            .padding(start = 17.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "DAILY MIX",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Based on History",
                color = Color(0xFFE7E1C9),
                fontSize = 12.sp
            )
        }
        MiniArtworkStack()
    }
}

@Composable
private fun MiniArtworkStack() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        listOf(Color(0xFFF3EFE2), Color(0xFFD5D4C8), Color(0xFFF7F4E8)).forEachIndexed { index, color ->
            Box(
                modifier = Modifier
                    .padding(start = if (index == 0) 0.dp else (-9).dp)
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = listOf("♪", "✦", "♫")[index],
                    color = listOf(Color(0xFF8D231D), Color(0xFF3B493B), Color(0xFF171717))[index],
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DailyTrackRow(
    title: String = "Attach",
    artist: String = "Sidhu Moose Wala, Steel Bangl..."
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(63.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(43.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFF1E8D8), Color(0xFFCEC6B5))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "ATTACH",
                color = Color(0xFFB72E20),
                fontSize = 8.sp,
                fontWeight = FontWeight.Black
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 10.dp)
        ) {
            Text(
                text = title,
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = artist,
                color = MutedInk,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            modifier = Modifier.size(29.dp),
            color = Color(0xFFEDEAE1),
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Track options",
                    tint = Color(0xFF3C3B36),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PixelMusicScreenPreview() {
    MaterialTheme {
        PixelMusicScreen()
    }
}
```

1. 页面使用暖米白底色与系统状态栏安全区，整体采用纵向滚动，快捷专辑区域可横向滑动。
2. 按截图组织顶部品牌区、问候标题、Quick Picks、Your Mix 和 Daily Mix，保留主要间距、圆角与字号层级。
3. 专辑封面及 Daily Mix 小封面由渐变、Canvas 图形和文字构成，不依赖外部图片资源。