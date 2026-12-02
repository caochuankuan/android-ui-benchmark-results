```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 从设计图中提取的精确色值
val DarkGreen = Color(0xFF0F4A3D)
val LightBlue = Color(0xFFB9CBFA)
val BgGradientTop = Color(0xFF9DDAC9)
val BgGradientBottom = Color(0xFF5B9788)
val InnerButtonBg = Color(0xFFFFFFFF).copy(alpha = 0.4f)
val DividerColor = Color(0xFF0F4A3D).copy(alpha = 0.15f)
val TrackInactive = Color(0xFF0F4A3D).copy(alpha = 0.2f)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MusicPlayerScreen()
            }
        }
    }
}

@Composable
fun MusicPlayerScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(BgGradientTop, BgGradientBottom),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 1000f)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 顶部导航栏
            TopBar()

            Spacer(modifier = Modifier.height(24.dp))

            // 专辑封面区域
            AlbumCover()

            Spacer(modifier = Modifier.height(24.dp))

            // 歌曲信息及操作按钮
            SongInfoRow()

            Spacer(modifier = Modifier.height(32.dp))

            // 进度条
            ProgressBar()

            Spacer(modifier = Modifier.height(8.dp))

            // 时间与音质标签
            TimeAndBadgeRow()

            Spacer(modifier = Modifier.height(32.dp))

            // 播放控制按钮
            PlaybackControls()

            Spacer(modifier = Modifier.height(32.dp))

            // 底部控制栏
            BottomActionBar()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 返回/收起按钮
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(InnerButtonBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Close",
                tint = DarkGreen,
                modifier = Modifier.size(24.dp)
            )
        }

        // 标题
        Text(
            text = "Now Playing",
            color = DarkGreen,
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        )

        // 右侧图标组
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(InnerButtonBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.QueueMusic,
                    contentDescription = "Playlist",
                    tint = DarkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(InnerButtonBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Equalizer,
                    contentDescription = "Equalizer",
                    tint = DarkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun AlbumCover() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2A5449), Color(0xFF4C7A6C))
                )
            )
    ) {
        // 使用 Canvas 绘制抽象占位图，模拟原图色调中的树木和人物
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 左右两侧深色树木
            drawCircle(Color(0xFF1B3E34), radius = size.width * 0.22f, center = Offset(size.width * 0.1f, size.height * 0.35f))
            drawCircle(Color(0xFF1B3E34), radius = size.width * 0.18f, center = Offset(size.width * 0.25f, size.height * 0.45f))
            drawCircle(Color(0xFF1B3E34), radius = size.width * 0.3f, center = Offset(size.width * 0.9f, size.height * 0.3f))
            drawCircle(Color(0xFF1B3E34), radius = size.width * 0.22f, center = Offset(size.width * 0.8f, size.height * 0.45f))

            // 地面/水面阴影
            drawRect(
                color = Color(0xFF1A382F),
                topLeft = Offset(0f, size.height * 0.85f),
                size = Size(size.width, size.height * 0.15f)
            )

            // 中心穿粉色裙子的人物
            val px = size.width * 0.45f
            val py = size.height * 0.5f
            drawCircle(Color(0xFFE78097), radius = size.width * 0.05f, center = Offset(px, py))
            
            val path = Path().apply {
                moveTo(px, py + size.width * 0.05f)
                lineTo(px - size.width * 0.04f, py + size.height * 0.3f)
                lineTo(px + size.width * 0.04f, py + size.height * 0.3f)
                close()
            }
            drawPath(path, Color(0xFFE78097))
        }

        // 封面文字排版
        Text(
            text = "H U S N",
            color = Color.White.copy(alpha = 0.8f),
            style = TextStyle(
                fontSize = 14.sp,
                letterSpacing = 8.sp,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp)
        )
        Text(
            text = "ANUV JAIN",
            color = Color.White.copy(alpha = 0.8f),
            style = TextStyle(
                fontSize = 10.sp,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
    }
}

@Composable
fun SongInfoRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Husn",
                color = DarkGreen,
                style = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Anuv Jain",
                color = DarkGreen.copy(alpha = 0.75f),
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal
                )
            )
        }

        // 歌词/更多按钮
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .width(48.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(InnerButtonBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lyrics,
                    contentDescription = "Lyrics",
                    tint = DarkGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(InnerButtonBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More",
                    tint = DarkGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ProgressBar() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val trackHeight = 2.dp.toPx()
        val centerY = size.height / 2
        val progress = 0.05f // 模拟图中的进度
        val knobRadius = 6.dp.toPx()

        // 灰色未播放轨道
        drawLine(
            color = TrackInactive,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = trackHeight,
            cap = StrokeCap.Round
        )

        // 深绿色已播放轨道
        drawLine(
            color = DarkGreen,
            start = Offset(0f, centerY),
            end = Offset(size.width * progress, centerY),
            strokeWidth = trackHeight,
            cap = StrokeCap.Round
        )

        // 进度指示圆点
        drawCircle(
            color = DarkGreen,
            radius = knobRadius,
            center = Offset(size.width * progress, centerY)
        )
    }
}

@Composable
fun TimeAndBadgeRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "00:04",
            color = DarkGreen,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        )

        // HI-RES LOSSLESS 标签
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(InnerButtonBg)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = "HI-RES LOSSLESS",
                color = DarkGreen,
                style = TextStyle(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = "03:37",
            color = DarkGreen,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun PlaybackControls() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 上一首
        Box(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DarkGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        // 暂停/播放
        Box(
            modifier = Modifier
                .weight(1.1f)
                .height(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(LightBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Pause,
                contentDescription = "Pause",
                tint = DarkGreen,
                modifier = Modifier.size(32.dp)
            )
        }

        // 下一首
        Box(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DarkGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun BottomActionBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(InnerButtonBg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 随机播放
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = "Shuffle",
                tint = DarkGreen,
                modifier = Modifier.size(24.dp)
            )
        }

        // 分割线
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(24.dp)
                .background(DividerColor)
        )

        // 循环播放
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Repeat,
                contentDescription = "Repeat",
                tint = DarkGreen,
                modifier = Modifier.size(24.dp)
            )
        }

        // 分割线
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(24.dp)
                .background(DividerColor)
        )

        // 喜欢
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.FavoriteBorder,
                contentDescription = "Like",
                tint = DarkGreen,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewMusicPlayerScreen() {
    MaterialTheme {
        MusicPlayerScreen()
    }
}
```

### 关键还原细节说明：
1. **色彩及渐变还原**：提取原图中深绿色（文字/图标/按键）、淡蓝色（暂停键）及半透明白色（背景卡片）作为核心色值。背景采用左上至右下（`#9DDAC9` -> `#5B9788`）的青色线性渐变，充分还原了图中的通透感。
2. **复杂图形绘制**：专辑封面因无法直接获取原画，使用 `Canvas` 绘制了深色渐变底、深绿剪影的抽象树林，并在中心绘制了穿着粉色裙子的女性矢量占位图，同时保留了顶部 "H U S N" 与底部 "ANUV JAIN" 的精确排版。
3. **间距与组件圆角**：对控件进行了像素级拆解，顶部按钮 44dp 圆形、封面 24dp 大圆角、播放区 20dp 圆角及底部操作栏 32dp 胶囊形状，并施加了统一的 24dp 边距，实现了原图中高质感的圆角匹配。同时采用了 `systemBarsPadding()` 和 `verticalScroll` 保证安全区与内容的完整适配。