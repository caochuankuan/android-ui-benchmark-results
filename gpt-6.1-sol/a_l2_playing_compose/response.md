```kotlin
package com.example.uireplica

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MintBackground = Color(0xFF83C8B5)
private val DeepGreen = Color(0xFF086B59)
private val DarkText = Color(0xFF0C5145)
private val PaleMint = Color(0xFFD8EEE7)
private val PlayBlue = Color(0xFFA8CBE2)

private data class Track(
    val title: String,
    val artist: String,
    val elapsed: String,
    val duration: String
)

private val mockTrack = Track(
    title = "Husn",
    artist = "Anuv Jain",
    elapsed = "00:04",
    duration = "03:37"
)

@Composable
fun NowPlayingScreen(track: Track = mockTrack) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MintBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF8CCDBB), Color(0xFF7CC4B0))
                    )
                )
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar()
            Spacer(Modifier.height(16.dp))

            AlbumArtwork(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )

            Spacer(Modifier.height(30.dp))
            TrackDetails(track)
            Spacer(Modifier.height(16.dp))
            PlaybackProgress(track)
            Spacer(Modifier.height(18.dp))
            PlaybackControls()
            Spacer(Modifier.height(22.dp))
            BottomControls()
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = Color(0xFFC9E7DE)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(16.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.18f, size.height * 0.36f)
                        lineTo(size.width * 0.5f, size.height * 0.66f)
                        lineTo(size.width * 0.82f, size.height * 0.36f)
                    }
                    drawPath(path, DarkText, style = Stroke(width = 2.dp.toPx()))
                }
            }
        }
        Text(
            text = "Now Playing",
            modifier = Modifier
                .weight(1f)
                .padding(start = 20.dp),
            color = DarkText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        CircleIconButton(
            icon = Icons.Filled.VolumeUp,
            contentDescription = "Audio output",
            size = 40.dp
        )
        Spacer(Modifier.width(8.dp))
        CircleIconButton(
            icon = Icons.Filled.Tune,
            contentDescription = "Audio settings",
            size = 40.dp
        )
    }
}

@Composable
private fun CircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    size: androidx.compose.ui.unit.Dp
) {
    Surface(
        modifier = Modifier.size(size),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFCBE8DF)
    ) {
        IconButton(onClick = {}) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = DarkText,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun AlbumArtwork(modifier: Modifier = Modifier) {
    val cloudColor = Color(0xFF123B34)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF254E46), Color(0xFF73978A), Color(0xFF244B43))
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF274F46), Color(0xFF86A89A), Color(0xFF22473E))
                )
            )

            // Distant reflective horizon and shallow water.
            drawRect(
                color = Color(0xFF183D36).copy(alpha = 0.72f),
                topLeft = Offset(0f, h * 0.67f),
                size = Size(w, h * 0.33f)
            )
            drawLine(
                Color(0xFFB0C7B9).copy(alpha = 0.58f),
                Offset(0f, h * 0.67f),
                Offset(w, h * 0.67f),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                Color(0xFFB2C8BB).copy(alpha = 0.28f),
                Offset(w * 0.12f, h * 0.77f),
                Offset(w * 0.42f, h * 0.79f),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                Color(0xFFB2C8BB).copy(alpha = 0.25f),
                Offset(w * 0.65f, h * 0.81f),
                Offset(w * 0.95f, h * 0.79f),
                strokeWidth = 1.dp.toPx()
            )

            // Sculptural clouds framing the scene.
            listOf(
                Triple(w * 0.08f, h * 0.20f, w * 0.22f),
                Triple(w * 0.93f, h * 0.14f, w * 0.35f),
                Triple(w * 0.04f, h * 0.34f, w * 0.14f)
            ).forEach { (cx, cy, radius) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF7EAA99), cloudColor, Color(0xFF102F2A)),
                        center = Offset(cx - radius * 0.22f, cy - radius * 0.2f),
                        radius = radius * 1.15f
                    ),
                    radius = radius,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color(0xFF172F2B),
                    radius = radius * 0.43f,
                    center = Offset(cx + radius * 0.12f, cy + radius * 0.10f)
                )
                drawCircle(
                    color = Color(0xFF8DB5A4).copy(alpha = 0.62f),
                    radius = radius * 0.22f,
                    center = Offset(cx - radius * 0.34f, cy - radius * 0.28f)
                )
            }

            // Fine dark tree trunks at the right edge.
            drawLine(
                Color(0xFF1A3A34),
                Offset(w * 0.84f, h * 0.29f),
                Offset(w * 0.87f, h * 0.67f),
                strokeWidth = w * 0.035f
            )
            drawLine(
                Color(0xFF172F2B),
                Offset(w * 0.97f, h * 0.31f),
                Offset(w * 0.94f, h * 0.68f),
                strokeWidth = w * 0.025f
            )

            // Central figure: pink dress, legs, and dark profile.
            val figureX = w * 0.49f
            drawCircle(
                Color(0xFF172F2B),
                radius = w * 0.033f,
                center = Offset(figureX, h * 0.31f)
            )
            drawRoundRect(
                color = Color(0xFF263A39),
                topLeft = Offset(figureX - w * 0.018f, h * 0.33f),
                size = Size(w * 0.040f, h * 0.12f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.02f)
            )
            val dress = Path().apply {
                moveTo(figureX - w * 0.02f, h * 0.38f)
                lineTo(figureX - w * 0.075f, h * 0.51f)
                lineTo(figureX - w * 0.03f, h * 0.53f)
                lineTo(figureX + w * 0.065f, h * 0.52f)
                lineTo(figureX + w * 0.018f, h * 0.38f)
                close()
            }
            drawPath(
                dress,
                Brush.verticalGradient(listOf(Color(0xFFFF8AA0), Color(0xFFD84B6C)))
            )
            drawLine(
                Color(0xFFE16A81),
                Offset(figureX - w * 0.025f, h * 0.51f),
                Offset(figureX - w * 0.048f, h * 0.66f),
                strokeWidth = w * 0.023f
            )
            drawLine(
                Color(0xFF263A39),
                Offset(figureX + w * 0.012f, h * 0.51f),
                Offset(figureX + w * 0.034f, h * 0.65f),
                strokeWidth = w * 0.024f
            )
            drawLine(
                Color(0xFFE36D84),
                Offset(figureX - w * 0.05f, h * 0.66f),
                Offset(figureX - w * 0.015f, h * 0.67f),
                strokeWidth = w * 0.018f
            )
            drawLine(
                Color(0xFF1B3530),
                Offset(figureX + w * 0.028f, h * 0.34f),
                Offset(figureX + w * 0.072f, h * 0.52f),
                strokeWidth = w * 0.014f
            )
        }

        Text(
            text = "H  U  S  N",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp),
            color = Color(0xFFE4E9DC),
            fontSize = 12.sp,
            fontWeight = FontWeight.Light
        )
        Text(
            text = "A N U V   J A I N",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
            color = Color(0xFFD8E3D8),
            fontSize = 8.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun TrackDetails(track: Track) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = DarkText,
                fontSize = 19.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = track.artist,
                color = Color(0xFF276D5E),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
        }
        CircleIconButton(
            icon = Icons.Filled.QueueMusic,
            contentDescription = "Queue",
            size = 40.dp
        )
        Spacer(Modifier.width(8.dp))
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = Color(0xFFCBE8DF)
        ) {
            IconButton(onClick = {}) {
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = "More options",
                    tint = DarkText
                )
            }
        }
    }
}

@Composable
private fun PlaybackProgress(track: Track) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = 0.03f,
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
            colors = SliderDefaults.colors(
                thumbColor = DeepGreen,
                activeTrackColor = DeepGreen,
                inactiveTrackColor = Color(0xFF397F70)
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(track.elapsed, color = DarkText, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(
                "HI-RES LOSSLESS",
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF6FB29F).copy(alpha = 0.42f))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                color = Color(0xFF286F60),
                fontSize = 8.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(track.duration, color = DarkText, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun PlaybackControls() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TransportButton(
            icon = Icons.Filled.SkipPrevious,
            description = "Previous track",
            modifier = Modifier.weight(1f),
            color = DeepGreen,
            iconColor = Color.White
        )
        TransportButton(
            icon = Icons.Filled.Pause,
            description = "Pause",
            modifier = Modifier.weight(1f),
            color = PlayBlue,
            iconColor = Color(0xFF102D2B),
            iconSize = 30.dp
        )
        TransportButton(
            icon = Icons.Filled.SkipNext,
            description = "Next track",
            modifier = Modifier.weight(1f),
            color = DeepGreen,
            iconColor = Color.White
        )
    }
}

@Composable
private fun TransportButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier,
    color: Color,
    iconColor: Color,
    iconSize: androidx.compose.ui.unit.Dp = 23.dp
) {
    Surface(
        modifier = modifier
            .height(78.dp)
            .shadow(2.dp, RoundedCornerShape(32.dp)),
        shape = RoundedCornerShape(32.dp),
        color = color
    ) {
        IconButton(onClick = {}) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = iconColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun BottomControls() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xFFD8EBE4))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val controls = remember {
            listOf(
                Icons.Filled.Shuffle to "Shuffle",
                Icons.Filled.Repeat to "Repeat",
                Icons.Filled.FavoriteBorder to "Add to favorites"
            )
        }
        controls.forEachIndexed { index, (icon, description) ->
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .padding(end = if (index < controls.lastIndex) 4.dp else 0.dp),
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFC6DED5)
            ) {
                IconButton(onClick = {}) {
                    Icon(
                        icon,
                        contentDescription = description,
                        tint = Color(0xFF173C34),
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NowPlayingPreview() {
    MaterialTheme {
        NowPlayingScreen()
    }
}
```

关键还原细节：
1. 使用薄荷绿纵向渐变背景、圆角专辑封面和深绿/浅蓝三段式播放控制，匹配原图的主色关系与布局。
2. 专辑封面以 Canvas 绘制云团、地面反射和中央人物剪影，避免依赖外部图片资源。
3. 顶栏、歌曲信息、进度条、播放控制和底部功能栏均按原图的纵向层级与圆角比例组织。