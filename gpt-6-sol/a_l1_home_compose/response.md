```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.MoreVert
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PageCream = Color(0xFFFCFAF1)
private val Ink = Color(0xFF191813)
private val Muted = Color(0xFF706D63)
private val SoftGreen = Color(0xFFB8E9C9)
private val PaleYellow = Color(0xFFF9EAB4)

private data class Album(
    val title: String,
    val subtitle: String,
    val colors: List<Color>,
    val artwork: String
)

private val quickPicks = listOf(
    Album(
        "Jind Mahi (Rem...)", "Mastane, Raaginder,...",
        listOf(Color(0xFF6D5735), Color(0xFFD8A65F), Color(0xFF536B3B)),
        "✦"
    ),
    Album(
        "Zikar", "Rito Riba, Saahel",
        listOf(Color(0xFFE85B68), Color(0xFFF4C562), Color(0xFF192B21)),
        "दिल"
    ),
    Album(
        "Mangda W...", "Talwiinder, K...",
        listOf(Color(0xFF15191B), Color(0xFF514B42), Color(0xFF08090B)),
        "◉"
    )
)

@Composable
fun PixelMusicScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageCream)
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp)
    ) {
        Header()
        Spacer(Modifier.height(13.dp))
        Greeting()
        Spacer(Modifier.height(17.dp))
        QuickPicksSection()
        Spacer(Modifier.height(30.dp))
        YourMixSection()
        Spacer(Modifier.height(32.dp))
        DailyMixSection()
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 19.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(PaleYellow)
                .padding(start = 11.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Spa,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color(0xFF65520E)
            )
            Spacer(Modifier.width(8.dp))
            Text("PixelMusic", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.weight(1f))
        HeaderIcon(Icons.Filled.Cloud, "Cloud")
        Spacer(Modifier.width(8.dp))
        HeaderIcon(Icons.Filled.Settings, "Settings")
    }
}

@Composable
private fun HeaderIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String
) {
    Box(
        modifier = Modifier
            .size(35.dp)
            .clip(CircleShape)
            .background(PaleYellow),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(18.dp), tint = Ink)
    }
}

@Composable
private fun Greeting() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 19.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Glad to see you, Yo! ANSHU. 🍕",
            color = Ink,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickPicksSection() {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 19.dp, end = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quick Picks", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(width = 49.dp, height = 32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFECE9DF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ArrowForward,
                    contentDescription = "More picks",
                    modifier = Modifier.size(17.dp),
                    tint = Color(0xFF69665D)
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(start = 15.dp, end = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            quickPicks.forEach { album ->
                AlbumTile(album)
            }
        }
    }
}

@Composable
private fun AlbumTile(album: Album) {
    Column(modifier = Modifier.width(116.dp)) {
        AlbumArtwork(album, Modifier.fillMaxWidth().aspectRatio(1f))
        Spacer(Modifier.height(6.dp))
        Text(
            album.title,
            color = Ink,
            fontSize = 13.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(1.dp))
        Text(
            album.subtitle,
            color = Muted,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AlbumArtwork(album: Album, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(17.dp))
            .background(Brush.linearGradient(album.colors))
            .border(1.dp, Color(0x1A171610), RoundedCornerShape(17.dp))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = Color(0x55F6D899),
                radius = w * 0.25f,
                center = Offset(w * 0.78f, h * 0.18f)
            )
            drawRect(
                color = Color(0x33120F0B),
                topLeft = Offset(0f, h * 0.68f),
                size = androidx.compose.ui.geometry.Size(w, h * 0.32f)
            )
            drawLine(
                color = Color(0x66F5E8C8),
                start = Offset(w * 0.1f, h * 0.71f),
                end = Offset(w * 0.91f, h * 0.71f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        Text(
            text = album.artwork,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(6.dp),
            color = Color(0xFFF8EBD0),
            fontSize = if (album.artwork == "दिल") 27.sp else 36.sp,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        if (album.title == "Zikar") {
            Text(
                "ZIKAR",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp),
                color = Color(0xFF7E1732),
                fontSize = 17.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun YourMixSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 26.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "Your\nMix",
                color = Ink,
                fontSize = 31.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(6.dp))
            Text("Today's Mix for you", color = Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(76.dp)
                .shadow(8.dp, CircleShape, ambientColor = Color(0x5577B98D))
                .clip(CircleShape)
                .background(SoftGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Shuffle,
                contentDescription = "Shuffle mix",
                modifier = Modifier.size(27.dp),
                tint = Color(0xFF163D2C)
            )
        }
    }
}

@Composable
private fun DailyMixSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFF0EEE5))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF786713), Color(0xFF355F46))
                    )
                )
                .padding(horizontal = 17.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column {
                Text("DAILY MIX", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text("Based on History", color = Color(0xFFE5E0C9), fontSize = 12.sp)
            }
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MiniRecord(Color(0xFFF3EEE3), "ATTACH")
                MiniRecord(Color(0xFFCED6CE), "MIX")
                MiniRecord(Color(0xFFF8E8E6), "PLAY")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF8F6EE))
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFE4D7C5), Color(0xFF252723))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("ATTACH", color = Color(0xFFB33A2E), fontSize = 8.sp, fontWeight = FontWeight.Black)
                Text("♪", color = Color.White, fontSize = 22.sp, modifier = Modifier.align(Alignment.BottomCenter))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Attach", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Sidhu Moose Wala, Steel Bangl...",
                    color = Muted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0EEE5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.MoreVert,
                    contentDescription = "More options",
                    modifier = Modifier.size(19.dp),
                    tint = Ink
                )
            }
        }
    }
}

@Composable
private fun MiniRecord(color: Color, label: String) {
    Box(
        modifier = Modifier
            .size(width = 23.dp, height = 34.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(color)
            .border(1.dp, Color(0x55706A5B), RoundedCornerShape(5.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color(0xFF413C32), fontSize = 5.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PixelMusicPreview() {
    MaterialTheme {
        Surface(color = PageCream) {
            PixelMusicScreen()
        }
    }
}
```

关键还原细节：
1. 采用暖白背景、浅黄品牌区域和绿色播放按钮，匹配截图的主色关系。
2. Quick Picks 使用横向滚动专辑列表，专辑占位图以渐变与 Canvas 装饰绘制。
3. Daily Mix 使用横向双色标题栏与歌曲条目，并让主页面纵向滚动以适配较小屏幕。