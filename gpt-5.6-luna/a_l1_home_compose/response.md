```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.WindowCompat

private val PageCream = Color(0xFFFBF9F1)
private val SoftYellow = Color(0xFFFFF2C8)
private val TextBlack = Color(0xFF191918)
private val MutedText = Color(0xFF716F68)
private val Mint = Color(0xFFB5EBCB)
private val DarkOlive = Color(0xFF46642C)

data class QuickPick(
    val title: String,
    val subtitle: String,
    val style: Int
)

data class Track(
    val title: String,
    val subtitle: String,
    val style: Int
)

private val quickPicks = listOf(
    QuickPick("Jind Mahi (Remix)", "Mastane, Raaginder,...", 0),
    QuickPick("Zikar", "Rito Riba, Saaheal", 1),
    QuickPick("Mangwa Wala", "Talwiinder, K...", 2)
)

private val tracks = listOf(
    Track("Attach", "Sidhu Moose Wala, Steel Bangl...", 3),
    Track("295", "Sidhu Moose Wala", 4),
    Track("Levels", "Sidhu Moose Wala", 5)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContent {
            MaterialTheme {
                PixelMusicPage()
            }
        }
    }
}

@Composable
fun PixelMusicPage() {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(PageCream)
            .navigationBarsPadding(),
        color = PageCream
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 26.dp
            ),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                TopBar()
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Glad to see you, Yo! ANSHU!",
                    color = TextBlack,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.35).sp
                )
                Spacer(modifier = Modifier.height(22.dp))
                QuickPicksHeader()
                Spacer(modifier = Modifier.height(10.dp))
                QuickPicksRow()
                Spacer(modifier = Modifier.height(30.dp))
                MixHeader()
                Spacer(modifier = Modifier.height(28.dp))
                DailyMixCard()
            }
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .width(140.dp)
                .height(35.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(SoftYellow)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val olive = Color(0xFF697119)
                drawOval(
                    color = olive,
                    topLeft = Offset(5f, 1f),
                    size = Size(10f, 17f)
                )
                drawCircle(olive, radius = 4f, center = Offset(7f, 9f))
                drawArc(
                    color = SoftYellow,
                    startAngle = 25f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(5f, 4f),
                    size = Size(11f, 11f),
                    style = Stroke(width = 2.5f)
                )
            }
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "PixelMusic",
                color = TextBlack,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(35.dp)
                .clip(CircleShape)
                .background(SoftYellow),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Cloud,
                contentDescription = "Cloud",
                modifier = Modifier.size(19.dp),
                tint = TextBlack
            )
        }

        Spacer(modifier = Modifier.width(9.dp))

        Box(
            modifier = Modifier
                .size(35.dp)
                .clip(CircleShape)
                .background(SoftYellow),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                modifier = Modifier.size(18.dp),
                tint = TextBlack
            )
        }
    }
}

@Composable
private fun QuickPicksHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Quick Picks",
            color = TextBlack,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 32.dp)
                .clip(CircleShape)
                .background(Color(0xFFE9E8E1)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "More",
                modifier = Modifier.size(18.dp),
                tint = Color(0xFF5D5C56)
            )
        }
    }
}

@Composable
private fun QuickPicksRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        quickPicks.forEach { pick ->
            Column(modifier = Modifier.width(113.dp)) {
                Box(
                    modifier = Modifier
                        .width(113.dp)
                        .height(114.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Artwork(style = pick.style)
                }
                Spacer(modifier = Modifier.height(7.dp))
                Text(
                    text = pick.title,
                    color = TextBlack,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = pick.subtitle,
                    color = MutedText,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MixHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(128.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Your",
                color = TextBlack,
                fontSize = 36.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.4).sp
            )
            Text(
                text = "Mix",
                color = TextBlack,
                fontSize = 36.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.4).sp
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "Today's Mix for you",
                color = MutedText,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(76.dp)
                .shadow(5.dp, CircleShape, ambientColor = Color(0x338B9C8C))
                .clip(CircleShape)
                .background(Mint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Shuffle mix",
                modifier = Modifier.size(31.dp),
                tint = TextBlack
            )
        }
    }
}

@Composable
private fun DailyMixCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFF3F0E8))
            .border(1.dp, Color(0xFFEDE9DF), RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF657521), DarkOlive)
                    )
                )
                .padding(horizontal = 17.dp, vertical = 10.dp)
        ) {
            Text(
                text = "DAILY MIX",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp
            )
            Text(
                text = "Based on History",
                color = Color(0xFFE9E8D1),
                fontSize = 12.sp
            )
        }

        tracks.forEach { track ->
            TrackRow(track)
        }
    }
}

@Composable
private fun TrackRow(track: Track) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(67.dp)
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(47.dp)
                .clip(RoundedCornerShape(8.dp))
        ) {
            Artwork(style = track.style)
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = TextBlack,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = track.subtitle,
                color = MutedText,
                fontSize = 12.sp,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Color(0xFFE8E6DE)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Track menu",
                modifier = Modifier.size(18.dp),
                tint = TextBlack
            )
        }
    }
}

@Composable
private fun Artwork(style: Int) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        when (style) {
            0 -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFFB98448), Color(0xFFE4B35F), Color(0xFF6C803B))
                    )
                )
                drawCircle(
                    color = Color(0xFFFFD778),
                    radius = size.minDimension * 0.18f,
                    center = Offset(size.width * 0.78f, size.height * 0.2f)
                )
                repeat(18) { index ->
                    val x = size.width * ((index % 9) + 1) / 10f
                    val y = size.height * (0.63f + (index % 3) * 0.07f)
                    drawLine(
                        color = Color(0xFFE4B94C),
                        start = Offset(x, y),
                        end = Offset(x + 5f, y - 14f),
                        strokeWidth = 2f
                    )
                }
                drawOval(
                    color = Color(0xFF9E6C54),
                    topLeft = Offset(size.width * .28f, size.height * .56f),
                    size = Size(size.width * .25f, size.height * .36f)
                )
                drawCircle(
                    color = Color(0xFF674C3B),
                    radius = size.width * .09f,
                    center = Offset(size.width * .42f, size.height * .54f)
                )
            }

            1 -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFD45B), Color(0xFFB13247), Color(0xFF202E2B))
                    )
                )
                drawRoundRect(
                    color = Color(0xFF171A18),
                    topLeft = Offset(size.width * .16f, size.height * .48f),
                    size = Size(size.width * .3f, size.height * .29f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f)
                )
                drawRect(
                    color = Color(0xFF8E806C),
                    topLeft = Offset(size.width * .2f, size.height * .54f),
                    size = Size(size.width * .22f, size.height * .04f)
                )
                drawOval(
                    color = Color(0xFF101719),
                    topLeft = Offset(size.width * .49f, size.height * .27f),
                    size = Size(size.width * .31f, size.height * .5f)
                )
                drawCircle(
                    color = Color(0xFFC28E6A),
                    radius = size.width * .1f,
                    center = Offset(size.width * .64f, size.height * .32f)
                )
                drawLine(
                    color = Color(0xFFE7C35D),
                    start = Offset(size.width * .58f, size.height * .43f),
                    end = Offset(size.width * .82f, size.height * .7f),
                    strokeWidth = 8f
                )
            }

            2 -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFF222528), Color(0xFF080A0C))
                    )
                )
                drawCircle(
                    color = Color(0xFFB4A07E),
                    radius = size.width * .23f,
                    center = Offset(size.width * .62f, size.height * .42f)
                )
                drawOval(
                    color = Color(0xFF050607),
                    topLeft = Offset(size.width * .42f, size.height * .17f),
                    size = Size(size.width * .43f, size.height * .63f)
                )
                drawCircle(
                    color = Color(0xFFD8C7A5),
                    radius = size.width * .035f,
                    center = Offset(size.width * .57f, size.height * .4f)
                )
                drawCircle(
                    color = Color(0xFFD8C7A5),
                    radius = size.width * .035f,
                    center = Offset(size.width * .72f, size.height * .4f)
                )
                drawLine(
                    color = Color(0xFF38312C),
                    start = Offset(size.width * .53f, size.height * .52f),
                    end = Offset(size.width * .73f, size.height * .52f),
                    strokeWidth = 3f
                )
            }

            else -> {
                drawRect(
                    Brush.verticalGradient(
                        listOf(Color(0xFFE7E0D0), Color(0xFFB7B29C))
                    )
                )
                drawCircle(
                    color = Color(0xFF232523),
                    radius = size.width * .26f,
                    center = Offset(size.width * .54f, size.height * .4f)
                )
                drawCircle(
                    color = Color(0xFFE2D8BD),
                    radius = size.width * .17f,
                    center = Offset(size.width * .54f, size.height * .43f)
                )
                drawRect(
                    color = Color(0xFF252824),
                    topLeft = Offset(size.width * .31f, size.height * .55f),
                    size = Size(size.width * .47f, size.height * .37f)
                )
                drawLine(
                    color = Color(0xFFC52D22),
                    start = Offset(size.width * .08f, size.height * .18f),
                    end = Offset(size.width * .43f, size.height * .18f),
                    strokeWidth = 4f
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 341,
    heightDp = 700
)
@Composable
private fun PixelMusicPagePreview() {
    MaterialTheme {
        PixelMusicPage()
    }
}
```

关键还原细节：

1. 使用暖米白背景、浅黄色顶部胶囊按钮、橄榄绿渐变 Daily Mix 标题栏，还原原图的整体色调。
2. Quick Picks 使用横向滚动卡片，Your Mix 与绿色圆形 Shuffle 按钮保持左右对齐和原图比例。
3. 专辑封面、人物、徽章等图片区域使用 Canvas 绘制渐变与几何占位，并通过圆角裁剪、阴影和描边模拟原设计质感。