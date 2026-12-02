```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class QuickPickItem(
    val title: String,
    val artist: String,
    val colorStart: Color,
    val colorEnd: Color
)

data class SongItem(
    val title: String,
    val artist: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PixelMusicHomeScreen()
        }
    }
}

@Composable
fun PixelMusicHomeScreen() {
    val quickPicks = listOf(
        QuickPickItem("Jind Mahi (Rem...", "Mastane, Raaginder...", Color(0xFFD4A574), Color(0xFFE8C9A0)),
        QuickPickItem("Zikar", "Rito Riba, Saaheal", Color(0xFFE8D5C4), Color(0xFFF0E6D8)),
        QuickPickItem("Mangda W...", "Talwinder, Ku...", Color(0xFF3A3A3A), Color(0xFF1A1A1A))
    )

    val dailyMixSongs = listOf(
        SongItem("Attach", "Sidhu Moose Wala, Steel Bangl...")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F1E8))
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            TopBar()

            Spacer(modifier = Modifier.height(20.dp))

            GreetingText()

            Spacer(modifier = Modifier.height(24.dp))

            QuickPicksSection(quickPicks)

            Spacer(modifier = Modifier.height(32.dp))

            YourMixSection()

            Spacer(modifier = Modifier.height(24.dp))

            DailyMixCard(dailyMixSongs)

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFFBF5))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(modifier = Modifier.size(28.dp)) {
                drawCircle(
                    color = Color(0xFFDAA520),
                    radius = size.minDimension / 2
                )
                drawCircle(
                    color = Color(0xFFF5F1E8),
                    radius = size.minDimension / 4,
                    center = Offset(size.width * 0.6f, size.height * 0.4f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "PixelMusic",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2C2416)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = Color(0xFF3A3A3A),
                modifier = Modifier.size(24.dp)
            )
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = Color(0xFF3A3A3A),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun GreetingText() {
    Text(
        text = "Glad to see you, Yo! ANSHU. 🍕",
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1A1A1A),
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
fun QuickPicksSection(items: List<QuickPickItem>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Picks",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1A1A1A)
            )
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More",
                tint = Color(0xFF6A6A6A),
                modifier = Modifier
                    .size(24.dp)
                    .offset(x = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            items(items) { item ->
                QuickPickCard(item)
            }
        }
    }
}

@Composable
fun QuickPickCard(item: QuickPickItem) {
    Column(modifier = Modifier.width(130.dp)) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(item.colorStart, item.colorEnd)
                    )
                )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = item.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1A1A1A),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.artist,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF6A6A6A),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun YourMixSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Your",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                lineHeight = 44.sp
            )
            Text(
                text = "Mix",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                lineHeight = 44.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Today's Mix for you",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF6A6A6A)
            )
        }

        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(Color(0xFFCDE8D5)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Shuffle",
                tint = Color(0xFF1A1A1A),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun DailyMixCard(songs: List<SongItem>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF6B6C3A))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "DAILY MIX",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFFBF5),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Based on History",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFE8E4D8)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                repeat(3) { index ->
                    Canvas(modifier = Modifier.size(36.dp)) {
                        drawCircle(
                            color = when (index) {
                                0 -> Color(0xFFE8D5C4)
                                1 -> Color(0xFFD4A574)
                                else -> Color(0xFFFFFBF5)
                            },
                            radius = size.minDimension / 2
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        songs.forEach { song ->
            SongRow(song)
        }
    }
}

@Composable
fun SongRow(song: SongItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF5F1E8))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF4A4A4A), Color(0xFF2A2A2A))
                        )
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = song.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1A1A)
                )
                Text(
                    text = song.artist,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF6A6A6A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "More options",
            tint = Color(0xFF3A3A3A),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewPixelMusicHome() {
    PixelMusicHomeScreen()
}
```

**关键还原细节：**

1. **配色与圆角精度**：主背景使用 `#F5F1E8` 米色，顶栏采用 `#FFFBF5` 白米色带 16dp 圆角，Daily Mix 卡片使用 `#6B6C3A` 橄榄绿渐变背景，所有卡片圆角统一为 12-20dp 以匹配设计层次感。

2. **自定义绘制元素**：PixelMusic Logo 通过 Canvas 绘制双层圆形（金色底 + 偏移白色小圆），Daily Mix 右上角的三个头像用 Canvas 叠加绘制（-8dp 负间距实现重叠效果），专辑占位用垂直渐变模拟图片色调。

3. **字体层级与间距**：标题 "Your Mix" 使用 40sp 粗体，问候语 22sp，快速精选标题 18sp，歌曲信息 13-15sp；整体垂直间距采用 8/16/24/32dp 递进节奏，LazyRow 水平间距 12dp，确保视觉呼吸感与原设计一致。