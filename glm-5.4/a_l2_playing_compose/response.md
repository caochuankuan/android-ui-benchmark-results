```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------- Design tokens (extracted from mockup) ----------------

private val BgTop = Color(0xFFB9E2CC)
private val BgBottom = Color(0xFF8FC6A9)
private val DeepGreen = Color(0xFF14594A)
private val DarkerGreen = Color(0xFF0F4A3E)
private val PaleMint = Color(0xFFDFF2E7)
private val PaleMintSoft = Color(0xFFE7F5EC)
private val TrackGreen = Color(0xFF1E6353)
private val TextSecondaryGreen = Color(0xFF3E7A69)
private val AlbumBase = Color(0xFF35564F)
private val AlbumDeep = Color(0xFF1E3B37)
private val AlbumCloud = Color(0xFF7FA79C)
private val AlbumPink = Color(0xFFE39CB0)
private val AlbumPinkLight = Color(0xFFF2B9C9)

// ---------------- Mock data ----------------

private data class NowPlayingUi(
    val title: String = "Husn",
    val artist: String = "Anuv Jain",
    val albumWord: String = "HUSN",
    val albumArtist: String = "ANUV JAIN",
    val currentTime: String = "00:04",
    val totalTime: String = "03:37",
    val quality: String = "HI-RES LOSSLESS",
    val progress: Float = 0.018f
)

@Composable
fun NowPlayingScreen(ui: NowPlayingUi = NowPlayingUi()) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BgTop, BgBottom)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // ---------- Top bar ----------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleIconButton(
                    size = 44.dp,
                    container = DarkerGreen,
                    contentColor = Color.White
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Collapse",
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Now Playing",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepGreen
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircleIconButton(
                        size = 44.dp,
                        container = PaleMint,
                        contentColor = DeepGreen
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Audio settings",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    CircleIconButton(
                        size = 44.dp,
                        container = PaleMint,
                        contentColor = DeepGreen
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = "Queue",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ---------- Album artwork ----------
            AlbumArtwork(
                word = ui.albumWord,
                artist = ui.albumArtist,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = Color(0xFF0B3A30),
                        spotColor = Color(0xFF0B3A30)
                    )
                    .clip(RoundedCornerShape(28.dp))
            )

            Spacer(modifier = Modifier.height(22.dp))

            // ---------- Title row ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ui.title,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ui.artist,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextSecondaryGreen
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircleIconButton(
                        size = 46.dp,
                        container = PaleMint,
                        contentColor = DeepGreen
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = "Lyrics",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    CircleIconButton(
                        size = 46.dp,
                        container = PaleMint,
                        contentColor = DeepGreen
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ---------- Progress bar + badge + times ----------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                contentAlignment = Alignment.Center
            ) {
                ProgressLine(progress = ui.progress)
                QualityBadge(text = ui.quality)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = ui.currentTime,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepGreen
                )
                Text(
                    text = ui.totalTime,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepGreen
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ---------- Transport controls ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                CircleIconButton(
                    modifier = Modifier.weight(1f),
                    size = 96.dp,
                    container = DeepGreen,
                    contentColor = Color.White,
                    elevation = 6.dp
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        modifier = Modifier.size(40.dp)
                    )
                }
                PlayPauseButton(modifier = Modifier.weight(1.3f))
                CircleIconButton(
                    modifier = Modifier.weight(1f),
                    size = 96.dp,
                    container = DeepGreen,
                    contentColor = Color.White,
                    elevation = 6.dp
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // ---------- Bottom action pill ----------
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(32.dp),
                        ambientColor = Color(0xFF0B3A30),
                        spotColor = Color(0xFF0B3A30)
                    )
                    .clip(RoundedCornerShape(32.dp))
                    .background(PaleMintSoft)
                    .padding(vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = DeepGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = DeepGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = DeepGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// ---------------- Reusable components ----------------

@Composable
private fun CircleIconButton(
    size: androidx.compose.ui.unit.Dp,
    container: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    elevation: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .then(if (elevation > 0.dp) Modifier.shadow(elevation, CircleShape) else Modifier)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides contentColor
        ) { content() }
    }
}

@Composable
private fun PlayPauseButton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(104.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(36.dp),
                ambientColor = Color(0xFF0B3A30),
                spotColor = Color(0xFF0B3A30)
            )
            .clip(RoundedCornerShape(36.dp))
            .background(PaleMint),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Pause,
            contentDescription = "Pause",
            tint = DeepGreen,
            modifier = Modifier.size(44.dp)
        )
    }
}

@Composable
private fun ProgressLine(progress: Float) {
    Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
        val stroke = 4.dp.toPx()
        // Unplayed track
        drawLine(
            color = DeepGreen,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Played portion
        drawLine(
            color = DarkerGreen,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width * progress, size.height / 2f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        // Playhead dot
        drawCircle(
            color = DarkerGreen,
            radius = 5.dp.toPx(),
            center = Offset(size.width * progress, size.height / 2f)
        )
        drawCircle(
            color = Color.White,
            radius = 1.6.dp.toPx(),
            center = Offset(size.width * progress, size.height / 2f)
        )
    }
}

@Composable
private fun QualityBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(PaleMintSoft)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
            color = DeepGreen
        )
    }
}

@Composable
private fun AlbumArtwork(
    word: String,
    artist: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.background(AlbumBase)) {
        // ---- Painted artwork placeholder ----
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base vertical wash
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(AlbumBase, AlbumDeep),
                    startY = 0f,
                    endY = h
                )
            )

            // Soft cloud masses (top-left & top-right)
            drawCircle(AlbumCloud.copy(alpha = 0.35f), radius = w * 0.30f, center = Offset(w * 0.18f, h * 0.20f))
            drawCircle(AlbumCloud.copy(alpha = 0.30f), radius = w * 0.26f, center = Offset(w * 0.42f, h * 0.13f))
            drawCircle(AlbumCloud.copy(alpha = 0.40f), radius = w * 0.34f, center = Offset(w * 0.85f, h * 0.18f))
            drawCircle(AlbumCloud.copy(alpha = 0.25f), radius = w * 0.22f, center = Offset(w * 0.68f, h * 0.28f))

            // Small pale house silhouette (left)
            val houseX = w * 0.13f
            val houseY = h * 0.52f
            drawRect(
                color = Color(0xFFB9CFC6).copy(alpha = 0.85f),
                topLeft = Offset(houseX, houseY),
                size = androidx.compose.ui.geometry.Size(w * 0.14f, h * 0.10f)
            )
            val roof = androidx.compose.ui.graphics.Path().apply {
                moveTo(houseX - w * 0.015f, houseY)
                lineTo(houseX + w * 0.07f, houseY - h * 0.055f)
                lineTo(houseX + w * 0.155f, houseY)
                close()
            }
            drawPath(roof, color = Color(0xFF9DBAB0).copy(alpha = 0.9f))

            // Water reflection band (bottom third)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF5E857C).copy(alpha = 0.0f),
                        Color(0xFF6E958B).copy(alpha = 0.45f)
                    ),
                    startY = h * 0.62f,
                    endY = h
                ),
                topLeft = Offset(0f, h * 0.62f),
                size = androidx.compose.ui.geometry.Size(w, h * 0.38f)
            )
            // Ripple highlights
            repeat(6) { i ->
                val y = h * 0.70f + i * h * 0.045f
                drawLine(
                    color = Color(0xFFBFD8CE).copy(alpha = 0.22f),
                    start = Offset(w * (0.10f + (i % 3) * 0.05f), y),
                    end = Offset(w * (0.85f - (i % 2) * 0.08f), y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Pink figure (center) — embracing pair abstraction
            val cx = w * 0.5f
            // Tall teal companion silhouette behind
            drawOval(
                color = Color(0xFF8FB8AC).copy(alpha = 0.85f),
                topLeft = Offset(cx + w * 0.02f, h * 0.30f),
                size = androidx.compose.ui.geometry.Size(w * 0.14f, h * 0.42f)
            )
            drawCircle(
                color = Color(0xFF8FB8AC),
                radius = w * 0.045f,
                center = Offset(cx + w * 0.085f, h * 0.28f)
            )
            // Pink head
            drawCircle(
                color = AlbumPinkLight,
                radius = w * 0.05f,
                center = Offset(cx - w * 0.03f, h * 0.33f)
            )
            // Pink dress (flared triangle-ish path)
            val dress = androidx.compose.ui.graphics.Path().apply {
                moveTo(cx - w * 0.055f, h * 0.38f)
                cubicTo(
                    cx - w * 0.10f, h * 0.50f,
                    cx - w * 0.13f, h * 0.56f,
                    cx - w * 0.14f, h * 0.60f
                )
                lineTo(cx + w * 0.10f, h * 0.60f)
                cubicTo(
                    cx + w * 0.08f, h * 0.52f,
                    cx + w * 0.045f, h * 0.44f,
                    cx + w * 0.03f, h * 0.38f
                )
                close()
            }
            drawPath(dress, AlbumPink)
            // Pink legs
            drawLine(
                color = AlbumPinkLight,
                start = Offset(cx - w * 0.045f, h * 0.60f),
                end = Offset(cx - w * 0.05f, h * 0.72f),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = AlbumPinkLight,
                start = Offset(cx + w * 0.015f, h * 0.60f),
                end = Offset(cx + w * 0.02f, h * 0.72f),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Reflection of figure
            drawOval(
                color = AlbumPink.copy(alpha = 0.18f),
                topLeft = Offset(cx - w * 0.10f, h * 0.76f),
                size = androidx.compose.ui.geometry.Size(w * 0.18f, h * 0.10f)
            )

            // Vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, Color(0xFF0C2420).copy(alpha = 0.35f)),
                    center = Offset(w * 0.5f, h * 0.45f),
                    radius = w * 0.85f
                )
            )
        }

        // ---- Overlay typography ----
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = word,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 12.sp,
                color = Color(0xFFEAF4EF)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = artist,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 6.sp,
                color = Color(0xFFCFE3DA)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ---------------- Activity & Preview ----------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Surface(color = BgTop) {
                NowPlayingScreen()
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NowPlayingScreenPreview() {
    NowPlayingScreen()
}
```

**3 点关键还原细节：**

1. **配色体系**：整页采用薄荷绿纵向渐变背景（`#B9E2CC → #8FC6A9`），深绿主色 `#14594A` 用于文字/描边，按钮分两档——深绿实心圆（折叠、上一首/下一首）与浅薄荷圆（右上工具、歌词、菜单），底栏为浅薄荷 `#E7F5EC` 胶囊条，均带柔和投影。

2. **专辑封面**：用 Canvas 手绘还原原图意象——青灰底色渐变、顶部云团、左侧小屋剪影、中央粉色人物 + 青色同伴的抽象拥抱剪影、底部水面波纹与人物倒影，再叠加字距拉开的 "HUSN / ANUV JAIN" 文字与径向暗角，整体 28dp 圆角 + 深色投影。

3. **进度条与音质徽章**：进度条用 Canvas 绘制，带白色高光圆点的播放头（对应 00:04/03:37），"HI-RES LOSSLESS" 胶囊徽章悬浮居中于进度条之上；中央暂停键为更大的 104dp 圆角方形浅色按钮（36dp 圆角），两侧深绿圆形切歌按钮，底部胶囊内均匀分布随机播放/循环/收藏图标，并通过 `statusBarsPadding`/`navigationBarsPadding` + `verticalScroll` 处理安全区与小屏滚动。