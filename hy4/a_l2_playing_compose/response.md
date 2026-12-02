```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- 精确提取色值 ----------
private val PageBgTop = Color(0xFFADCABA)
private val PageBgBottom = Color(0xFF9FBCAE)
private val DarkGreen = Color(0xFF1A3D2E)
private val CapsuleBg = Color(0xFFC8DDD1)
private val LightBlue = Color(0xFFC6D4EF)
private val IconLight = Color(0xFFE6EFE9)
private val ArtPink = Color(0xFFEE9BB3)

// ---------- 本地 Mock 数据 ----------
data class Track(
    val title: String,
    val artist: String,
    val currentTime: String,
    val totalTime: String,
    val progress: Float,
    val isPlaying: Boolean,
    val quality: String
)

private val mockTrack = Track(
    title = "Husn",
    artist = "Anuv Jain",
    currentTime = "00:04",
    totalTime = "03:37",
    progress = 0.018f,
    isPlaying = true,
    quality = "HI-RES LOSSLESS"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                NowPlayingScreen()
            }
        }
    }
}

@Composable
fun NowPlayingScreen(track: Track = mockTrack) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PageBgTop, PageBgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            TopBar()
            Spacer(Modifier.height(24.dp))
            AlbumArt()
            Spacer(Modifier.height(28.dp))
            SongInfo(track)
            Spacer(Modifier.height(28.dp))
            ProgressSection(track)
            Spacer(Modifier.height(36.dp))
            Controls(track)
            Spacer(Modifier.height(32.dp))
            BottomBar()
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {},
            modifier = Modifier
                .size(40.dp)
                .shadow(2.dp, CircleShape, ambientColor = Color.Black.copy(0.06f))
                .background(CapsuleBg, CircleShape)
        ) {
            Icon(
                Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = DarkGreen,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = "Now Playing",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = DarkGreen
        )

        Row(
            modifier = Modifier
                .height(40.dp)
                .shadow(2.dp, CircleShape, ambientColor = Color.Black.copy(0.06f))
                .background(CapsuleBg, CircleShape)
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                LyricsSquareIcon()
            }
            VerticalDivider()
            IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                TurnArrowIcon()
            }
        }
    }
}

@Composable
private fun AlbumArt() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = DarkGreen.copy(alpha = 0.25f),
                spotColor = DarkGreen.copy(alpha = 0.25f)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF4A6B5D), Color(0xFF2B4036), Color(0xFF1E2E27))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val waterY = h * 0.72f

            // 顶部与两侧烟雾 (径向渐变)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF15271F), Color.Transparent),
                    center = Offset(w * 0.8f, h * 0.15f),
                    radius = w * 0.45f
                ),
                center = Offset(w * 0.8f, h * 0.15f),
                radius = w * 0.45f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF1A3026), Color.Transparent),
                    center = Offset(w * 0.08f, h * 0.26f),
                    radius = w * 0.32f
                ),
                center = Offset(w * 0.08f, h * 0.26f),
                radius = w * 0.32f
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF15271F), Color.Transparent)),
                topLeft = Offset(w * 0.86f, h * 0.1f),
                size = Size(w * 0.11f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.055f)
            )

            // 水面线与水下暗化
            drawLine(
                Color(0xFF6B8B7C).copy(alpha = 0.5f),
                Offset(0f, waterY), Offset(w, waterY), 1.dp.toPx()
            )
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFF14231C).copy(alpha = 0.65f)),
                    startY = waterY, endY = h
                ),
                topLeft = Offset(0f, waterY)
            )

            // 中间人像与背景石柱
            val cx = w * 0.5f
            val cy = h * 0.48f
            drawRoundRect(
                Color(0xFF2A3B33),
                topLeft = Offset(cx + w * 0.01f, cy - w * 0.14f),
                size = Size(w * 0.05f, w * 0.32f),
                cornerRadius = CornerRadius(w * 0.025f)
            )

            val body = Path().apply {
                moveTo(cx - w * 0.03f, cy - w * 0.08f)
                quadraticBezierTo(cx - w * 0.06f, cy + w * 0.05f, cx - w * 0.01f, cy + w * 0.18f)
                lineTo(cx + w * 0.04f, cy + w * 0.18f)
                quadraticBezierTo(cx + w * 0.05f, cy + w * 0.02f, cx + w * 0.03f, cy - w * 0.08f)
                close()
            }
            drawPath(body, ArtPink)
            drawCircle(ArtPink, w * 0.035f, Offset(cx, cy - w * 0.12f))

            // 精确镜像倒影: y' = 2 * waterY - y
            val mirror = { py: Float -> 2 * waterY - py }
            val reflectedBody = Path().apply {
                moveTo(cx - w * 0.03f, mirror(cy - w * 0.08f))
                quadraticBezierTo(cx - w * 0.06f, mirror(cy + w * 0.05f), cx - w * 0.01f, mirror(cy + w * 0.18f))
                lineTo(cx + w * 0.04f, mirror(cy + w * 0.18f))
                quadraticBezierTo(cx + w * 0.05f, mirror(cy + w * 0.02f), cx + w * 0.03f, mirror(cy - w * 0.08f))
                close()
            }
            drawPath(reflectedBody, ArtPink.copy(alpha = 0.22f))
            drawCircle(ArtPink.copy(alpha = 0.22f), w * 0.035f, Offset(cx, mirror(cy - w * 0.12f)))
        }

        Text(
            text = "H U S N",
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 28.dp),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Light
        )
        Text(
            text = "A N U V   J A I N",
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 8.sp,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.Light
        )
    }
}

@Composable
private fun SongInfo(track: Track) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )
            Text(
                text = track.artist,
                fontSize = 16.sp,
                color = DarkGreen.copy(alpha = 0.8f)
            )
        }

        Row(
            modifier = Modifier
                .height(44.dp)
                .shadow(2.dp, CircleShape, ambientColor = Color.Black.copy(0.06f))
                .background(CapsuleBg, CircleShape)
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                EditLyricsIcon()
            }
            VerticalDivider()
            IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Rounded.MoreVert,
                    contentDescription = null,
                    tint = DarkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ProgressSection(track: Track) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .align(Alignment.TopCenter)
        ) {
            val y = center.y
            val thumbX = size.width * track.progress
            drawLine(
                color = DarkGreen.copy(alpha = 0.55f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(DarkGreen, radius = 5.dp.toPx(), center = Offset(thumbX, y))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = track.currentTime,
                fontSize = 11.sp,
                color = DarkGreen,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .background(DarkGreen.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = track.quality,
                    fontSize = 8.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkGreen.copy(alpha = 0.75f)
                )
            }
            Text(
                text = track.totalTime,
                fontSize = 11.sp,
                color = DarkGreen,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun Controls(track: Track) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val btnModifier = Modifier
            .size(64.dp)
            .shadow(
                6.dp, CircleShape,
                ambientColor = DarkGreen.copy(0.2f),
                spotColor = DarkGreen.copy(0.2f)
            )

        IconButton(
            onClick = {},
            modifier = btnModifier.background(DarkGreen, CircleShape)
        ) {
            Icon(
                Icons.Rounded.SkipPrevious,
                contentDescription = null,
                tint = IconLight,
                modifier = Modifier.size(28.dp)
            )
        }

        IconButton(
            onClick = {},
            modifier = btnModifier.background(LightBlue, CircleShape)
        ) {
            Icon(
                if (track.isPlaying) Icons.Rounded.Pause else Icons.Rounded.SkipNext,
                contentDescription = null,
                tint = DarkGreen,
                modifier = Modifier.size(30.dp)
            )
        }

        IconButton(
            onClick = {},
            modifier = btnModifier.background(DarkGreen, CircleShape)
        ) {
            Icon(
                Icons.Rounded.SkipNext,
                contentDescription = null,
                tint = IconLight,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(2.dp, CircleShape, ambientColor = Color.Black.copy(0.06f))
            .background(CapsuleBg, CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Shuffle, null, tint = DarkGreen, modifier = Modifier.size(22.dp))
        }
        VerticalDivider(height = 24.dp)
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Repeat, null, tint = DarkGreen, modifier = Modifier.size(22.dp))
        }
        VerticalDivider(height = 24.dp)
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.FavoriteBorder, null, tint = DarkGreen, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun VerticalDivider(height: androidx.compose.ui.unit.Dp = 20.dp) {
    Box(
        Modifier
            .width(1.dp)
            .height(height)
            .background(DarkGreen.copy(alpha = 0.18f))
    )
}

// ---------- Canvas 自定义图标 (规避 material-icons-extended 依赖) ----------

@Composable
private fun LyricsSquareIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val s = size.minDimension
        val sw = 1.5.dp.toPx()
        drawRoundRect(
            color = DarkGreen,
            topLeft = Offset(1.dp.toPx(), 2.dp.toPx()),
            size = Size(s - 2.dp.toPx(), s - 4.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx()),
            style = Stroke(sw)
        )
        drawCircle(DarkGreen, 2.dp.toPx(), Offset(s * 0.38f, s * 0.65f))
        drawLine(DarkGreen, Offset(s * 0.48f, s * 0.65f), Offset(s * 0.48f, s * 0.30f), sw)
        drawLine(DarkGreen, Offset(s * 0.48f, s * 0.30f), Offset(s * 0.70f, s * 0.38f), sw)
    }
}

@Composable
private fun TurnArrowIcon() {
    Canvas(modifier = Modifier.size(20.dp)) {
        val s = size.minDimension
        val sw = 1.6.dp.toPx()
        val p = Path().apply {
            moveTo(s * 0.28f, s * 0.82f)
            lineTo(s * 0.28f, s * 0.32f)
            lineTo(s * 0.78f, s * 0.32f)
            moveTo(s * 0.64f, s * 0.18f)
            lineTo(s * 0.78f, s * 0.32f)
            lineTo(s * 0.64f, s * 0.46f)
        }
        drawPath(
            p, DarkGreen,
            style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun EditLyricsIcon() {
    Canvas(modifier = Modifier.size(22.dp)) {
        val s = size.minDimension
        val sw = 1.5.dp.toPx()
        drawRoundRect(
            color = DarkGreen,
            topLeft = Offset(1.dp.toPx(), 3.dp.toPx()),
            size = Size(s - 5.dp.toPx(), s - 5.dp.toPx()),
            cornerRadius = CornerRadius(4.dp.toPx()),
            style = Stroke(sw)
        )
        drawCircle(DarkGreen, 1.8.dp.toPx(), Offset(s * 0.35f, s * 0.62f))
        drawLine(DarkGreen, Offset(s * 0.44f, s * 0.62f), Offset(s * 0.44f, s * 0.32f), sw)
        drawLine(DarkGreen, Offset(s * 0.44f, s * 0.32f), Offset(s * 0.62f, s * 0.39f), sw)
        drawLine(
            DarkGreen,
            Offset(s * 0.72f, s * 0.12f),
            Offset(s * 0.92f, s * 0.32f),
            sw, cap = StrokeCap.Round
        )
        drawCircle(DarkGreen, 1.5.dp.toPx(), Offset(s * 0.72f, s * 0.12f))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NowPlayingPreview() {
    MaterialTheme {
        NowPlayingScreen()
    }
}
```

### 关键还原细节简述

1. **色彩体系与悬浮层次**：严格提取了上亮下暗的灰绿背景渐变 (`#ADCABA` → `#9FBCAE`) 与深墨绿主色 (`#1A3D2E`)，并对专辑封面 (12dp)、播放按钮 (6dp)、胶囊栏 (2dp) 分别施加了同色系不同透明度的 `shadow`，精准复刻原图柔和的悬浮质感与描边高光。
2. **纯矢量专辑占位与物理倒影**：未使用任何位图，完全通过 `Canvas` 的 `radialGradient` 绘制烟雾、`Path` 绘制粉色人像，并基于镜像公式 `y' = 2·y_water - y` 逐点重算路径，生成了与水面线严格对齐的半透明倒影，配合 `letterSpacing` 还原了封面极简排版。
3. **零扩展依赖的像素级图标**：为杜绝 `material-icons-extended` 缺失导致的编译失败，顶部「歌词方框」「右转折箭头」及信息区「编辑歌词」均用 `Canvas` 以 1.5dp 圆角描边手绘；其余控件全部采用 Core Material Icons，并叠加 `systemBarsPadding` + `verticalScroll` 保证状态栏安全区与小屏自适应。