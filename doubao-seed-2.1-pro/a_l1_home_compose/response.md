```kotlin
package com.example.pixelmusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            PixelMusicHome()
        }
    }
}

// 精确色值
val BgCream = Color(0xFFFCFAF2)
val BrandYellow = Color(0xFFF9E8A6)
val BrandYellowDark = Color(0xFF8A6D1B)
val TextPrimary = Color(0xFF171717)
val TextSecondary = Color(0xFF737373)
val ArrowGray = Color(0xFFE7E5DF)
val MintGreen = Color(0xFFB7E6CB)
val DailyMixStart = Color(0xFF7A7018)
val DailyMixEnd = Color(0xFF4E6B3B)
val SongItemBg = Color(0xFFF2F1EB)

data class QuickPick(
    val title: String,
    val artist: String,
    val coverGradient: List<Color>,
    val coverStyle: CoverStyle = CoverStyle.SCENE
)

enum class CoverStyle { SCENE, POSTER, DARK_PORTRAIT, ATTACH }

data class MixSong(
    val title: String,
    val artist: String,
    val coverGradient: List<Color>,
    val coverStyle: CoverStyle
)

@Composable
fun PixelMusicHome() {
    val quickPicks = listOf(
        QuickPick(
            "Jind Mahi (Rem...",
            "Mastane, Raaginder,...",
            listOf(Color(0xFFE8C46B), Color(0xFFB8862F), Color(0xFF7A5A1F)),
            CoverStyle.SCENE
        ),
        QuickPick(
            "Zikar",
            "Rito Riba, Saaheal",
            listOf(Color(0xFFF3E88C), Color(0xFFE85D8A), Color(0xFFB8235A)),
            CoverStyle.POSTER
        ),
        QuickPick(
            "Mangda W",
            "Talwiinder, Kic",
            listOf(Color(0xFF2A2A2A), Color(0xFF0F0F0F)),
            CoverStyle.DARK_PORTRAIT
        ),
        QuickPick(
            "Tere Naal",
            "Various Artists",
            listOf(Color(0xFFD4A574), Color(0xFF8B5A2B)),
            CoverStyle.SCENE
        )
    )

    val mixSongs = listOf(
        MixSong(
            "Attach",
            "Sidhu Moose Wala, Steel Bangl...",
            listOf(Color(0xFFE8E8E8), Color(0xFF1A1A1A)),
            CoverStyle.ATTACH
        ),
        MixSong(
            "Dil De Kareeb",
            "Jubin Nautiyal",
            listOf(Color(0xFFE85D8A), Color(0xFF7A1F3F)),
            CoverStyle.POSTER
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item { TopBar() }
            item { Spacer(modifier = Modifier.height(20.dp)) }
            item { GreetingSection() }
            item { Spacer(modifier = Modifier.height(28.dp)) }
            item { QuickPicksHeader() }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(quickPicks) { pick ->
                        QuickPickCard(pick)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(36.dp)) }
            item { YourMixSection() }
            item { Spacer(modifier = Modifier.height(28.dp)) }
            item { DailyMixCard() }
            item { Spacer(modifier = Modifier.height(8.dp)) }
            items(mixSongs) { song ->
                SongListItem(song)
            }
        }
    }
}

@Composable
fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(BrandYellow)
                .padding(start = 18.dp, end = 32.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelMusicLogo()
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "PixelMusic",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(BrandYellow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = "Cloud",
                    tint = TextPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(BrandYellow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = TextPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
fun PixelMusicLogo() {
    // Stylized pixel/music note logo drawn with Canvas-like appearance
    Box(
        modifier = Modifier
            .size(36.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // abstract music-pixel swirl
            drawCircle(
                color = Color(0xFF8A6D1B),
                radius = w * 0.42f,
                center = center
            )
            drawCircle(
                color = BrandYellow,
                radius = w * 0.32f,
                center = center
            )
            // pixel dots
            val dotColor = Color(0xFF8A6D1B)
            drawCircle(dotColor, radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.35f))
            drawCircle(dotColor, radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.7f, h * 0.35f))
            drawCircle(dotColor, radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.65f))
            drawCircle(dotColor, radius = w * 0.07f, center = androidx.compose.ui.geometry.Offset(w * 0.7f, h * 0.65f))
        }
    }
}

@Composable
fun GreetingSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = buildAnnotatedString {
                append("Glad to see you, Yo! ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("ANSHU")
                }
                append(". ")
            },
            fontSize = 34.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            lineHeight = 40.sp
        )
        Text(
            text = "🍕",
            fontSize = 38.sp
        )
    }
}

@Composable
fun QuickPicksHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Quick Picks",
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Box(
            modifier = Modifier
                .size(width = 118.dp, height = 62.dp)
                .clip(RoundedCornerShape(percent = 50))
                .background(ArrowGray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "More",
                tint = TextPrimary,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun QuickPickCard(pick: QuickPick) {
    Column(
        modifier = Modifier.width(240.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(28.dp))
        ) {
            AlbumCover(pick.coverGradient, pick.coverStyle, fillSize = true)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = pick.title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = pick.artist,
            fontSize = 20.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AlbumCover(
    colors: List<Color>,
    style: CoverStyle,
    fillSize: Boolean = false,
    modifier: Modifier = Modifier
) {
    val baseModifier = if (fillSize) modifier.fillMaxSize() else modifier
    Box(
        modifier = baseModifier
            .background(
                brush = Brush.verticalGradient(colors = colors)
            )
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (style) {
                CoverStyle.SCENE -> {
                    // field horizon
                    drawRect(
                        color = Color(0xFFF0D98A).copy(alpha = 0.5f),
                        topLeft = androidx.compose.ui.geometry.Offset(0f, h * 0.35f),
                        size = androidx.compose.ui.geometry.Size(w, h * 0.65f)
                    )
                    // distant tree line
                    for (i in 0..8) {
                        drawCircle(
                            color = Color(0xFF5A4A2F).copy(alpha = 0.4f),
                            radius = w * 0.04f,
                            center = androidx.compose.ui.geometry.Offset(i * w / 7f, h * 0.38f)
                        )
                    }
                    // seated figure silhouette
                    drawCircle(
                        color = Color(0xFFC89B6B),
                        radius = w * 0.11f,
                        center = androidx.compose.ui.geometry.Offset(w * 0.32f, h * 0.48f)
                    )
                    drawOval(
                        color = Color(0xFFC9915A),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.52f),
                        size = androidx.compose.ui.geometry.Size(w * 0.32f, h * 0.35f)
                    )
                    // crop strokes
                    for (i in 0..12) {
                        drawLine(
                            color = Color(0xFFE8C44E).copy(alpha = 0.55f),
                            start = androidx.compose.ui.geometry.Offset(i * w / 12f, h),
                            end = androidx.compose.ui.geometry.Offset(i * w / 12f + w * 0.05f, h * 0.55f),
                            strokeWidth = 3f
                        )
                    }
                }
                CoverStyle.POSTER -> {
                    // decorative background stars
                    val starColor = Color(0xFFE0336B)
                    drawCircle(starColor, radius = w * 0.025f, center = androidx.compose.ui.geometry.Offset(w * 0.1f, h * 0.12f))
                    drawCircle(starColor, radius = w * 0.022f, center = androidx.compose.ui.geometry.Offset(w * 0.88f, h * 0.14f))
                    drawCircle(starColor, radius = w * 0.018f, center = androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.28f))
                    // border
                    drawRect(
                        color = Color(0xFFC0265B),
                        size = androidx.compose.ui.geometry.Size(w, h),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.04f)
                    )
                    // vintage tv/radio shape
                    drawRoundRect(
                        color = Color(0xFF2A1F14),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.08f, h * 0.32f),
                        size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.22f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f)
                    )
                    drawRoundRect(
                        color = Color(0xFFD9D4BE),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.11f, h * 0.35f),
                        size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.15f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.02f)
                    )
                    // seated person silhouette (dark suit)
                    drawCircle(
                        color = Color(0xFF1F1A12),
                        radius = w * 0.11f,
                        center = androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.32f)
                    )
                    drawOval(
                        color = Color(0xFF1F1A12),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.48f, h * 0.42f),
                        size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.42f)
                    )
                    // white shirt
                    drawOval(
                        color = Color(0xFFF5F0E0),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.6f, h * 0.4f),
                        size = androidx.compose.ui.geometry.Size(w * 0.14f, h * 0.3f)
                    )
                }
                CoverStyle.DARK_PORTRAIT -> {
                    // dark moody portrait
                    drawRect(
                        color = Color.Black.copy(alpha = 0.35f),
                        size = androidx.compose.ui.geometry.Size(w, h)
                    )
                    // skull-ish face highlight
                    drawOval(
                        color = Color(0xFFB8B0A0).copy(alpha = 0.85f),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.08f),
                        size = androidx.compose.ui.geometry.Size(w * 0.48f, h * 0.5f)
                    )
                    // eye patch
                    drawRoundRect(
                        color = Color.Black,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.24f),
                        size = androidx.compose.ui.geometry.Size(w * 0.2f, h * 0.1f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f)
                    )
                    // leather jacket
                    drawOval(
                        color = Color(0xFF3A2A1F),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.1f, h * 0.55f),
                        size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.5f)
                    )
                    // metallic highlights
                    drawLine(
                        color = Color(0xFF8A6A4A),
                        start = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.7f),
                        end = androidx.compose.ui.geometry.Offset(w * 0.4f, h * 0.95f),
                        strokeWidth = 4f
                    )
                }
                CoverStyle.ATTACH -> {
                    // white/light bg
                    drawRect(Color(0xFFF2F2EE))
                    // red ATTACH text bar
                    drawRoundRect(
                        color = Color(0xFFE03020),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.05f, h * 0.05f),
                        size = androidx.compose.ui.geometry.Size(w * 0.9f, h * 0.22f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
                    )
                    // three silhouettes
                    val silColor = Color(0xFF141414)
                    // head
                    drawCircle(silColor, radius = w * 0.08f, center = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.42f))
                    drawCircle(silColor, radius = w * 0.08f, center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.4f))
                    drawCircle(silColor, radius = w * 0.08f, center = androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.42f))
                    // bodies
                    drawOval(silColor, topLeft = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.52f), size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.42f))
                    drawOval(silColor, topLeft = androidx.compose.ui.geometry.Offset(w * 0.39f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.44f))
                    drawOval(silColor, topLeft = androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.52f), size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.42f))
                    // white shirt middle
                    drawOval(
                        Color(0xFFE8E8E0),
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.54f),
                        size = androidx.compose.ui.geometry.Size(w * 0.12f, h * 0.38f)
                    )
                }
            }
        }
    }
}

@Composable
fun YourMixSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Your",
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 72.sp
            )
            Text(
                text = "Mix",
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 72.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Today's Mix for you",
                fontSize = 24.sp,
                color = TextSecondary
            )
        }

        Box(
            modifier = Modifier
                .size(160.dp)
                .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(MintGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Shuffle Mix",
                tint = TextPrimary,
                modifier = Modifier.size(64.dp)
            )
        }
    }
}

@Composable
fun DailyMixCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(DailyMixStart, DailyMixEnd)
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 28.dp, end = 16.dp, top = 22.dp, bottom = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "DAILY MIX",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Based on History",
                    fontSize = 24.sp,
                    color = Color(0xFFE8E4D0)
                )
            }
            StackedAlbumCovers()
        }
    }
}

@Composable
fun StackedAlbumCovers() {
    Box(
        modifier = Modifier
            .width(150.dp)
            .height(90.dp)
    ) {
        // rightmost - attach style
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(86.dp)
                .offset(x = 0.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(3.dp, Color.White, RoundedCornerShape(14.dp))
        ) {
            AlbumCover(
                colors = listOf(Color(0xFFF2F2EE), Color(0xFFDDDDD8)),
                style = CoverStyle.ATTACH
            )
        }
        // middle - gray/white
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(78.dp)
                .offset(x = (-10).dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFD9D9D2))
                .border(3.dp, Color.White, CircleShape)
        )
        // left - red/white sticker
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(70.dp)
                .offset(x = 0.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF2EFE6))
                .border(2.dp, Color.White, RoundedCornerShape(12.dp))
        ) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color(0xFFE03020),
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.1f, h * 0.08f),
                    size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.25f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                )
                drawCircle(Color.Black, radius = w * 0.1f, center = androidx.compose.ui.geometry.Offset(w * 0.32f, h * 0.55f))
                drawCircle(Color.Black, radius = w * 0.1f, center = androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.55f))
            }
        }
    }
}

@Composable
fun SongListItem(song: MixSong) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp, topStart = 8.dp, topEnd = 8.dp))
            .background(SongItemBg)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(78.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            AlbumCover(song.coverGradient, song.coverStyle, fillSize = true)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = song.title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = song.artist,
                fontSize = 22.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(0xFFE2E1DA)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                tint = TextPrimary,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 412, heightDp = 915)
@Composable
fun PixelMusicHomePreview() {
    PixelMusicHome()
}
```

### 关键还原细节

1. **色彩与品牌元素精确还原**：使用 `#FCFAF2` 奶油色作为全局背景，品牌胶囊/圆形按钮采用 `#F9E8A6` 浅黄色，Daily Mix 卡片使用从橄榄黄 `#7A7018` 到深绿 `#4E6B3B` 的水平渐变，薄荷绿 Shuffle 按钮使用 `#B7E6CB`，并通过 Canvas 自绘 PixelMusic 抽象徽标。

2. **布局层级与间距对齐**：严格遵循原图的垂直节奏（TopBar → Greeting → Quick Picks → Your Mix → Daily Mix → 歌曲列表），Quick Picks 采用横向 `LazyRow` + 240dp 固定宽卡片，Your Mix 区域使用超大 72sp 两行标题搭配 160dp 带阴影圆形按钮，整体通过 `statusBarsPadding/navigationBarsPadding` 安全适配系统栏。

3. **专辑封面自绘占位**：针对四种封面风格（田园场景、复古海报、暗色人像、ATTACH 三联剪影）分别使用 Canvas 绘制渐变背景 + 几何图形组合（人物剪影、复古电视机、皮革夹克高光、红色标题条等），在无网络图片情况下高度还原原图色调与构图；Daily Mix 右侧三枚封面采用 `Box` 对齐+ offset 模拟堆叠贴纸效果。