```kotlin
// 需要依赖：implementation("androidx.compose.material:material-icons-extended:1.6.8")
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------------------------- 色板 ---------------------------------- */

private val InkGreen = Color(0xFF0B3B2C)          // 主标题 / 主图标
private val SubGreen = Color(0xFF2F6B55)          // 副标题 / 时间
private val ButtonGreen = Color(0xFF0E4A38)       // 播放控制深绿胶囊
private val Lavender = Color(0xFFC7D3F1)          // 中央暂停键浅蓝紫
private val GlassMint = Color(0xFFE8F6EC)         // 顶部圆形/方形按钮底色
private val BarCream = Color(0xFFEFF4E6)          // 底部三宫格底色
private val IconOnDark = Color(0xFFE7F4EA)        // 深绿按钮上的图标色
private val ArtTextColor = Color(0xFFEAF3E9)      // 封面上的浅色文字

private val BackgroundBrush = Brush.verticalGradient(
    colorStops = arrayOf(
        0.00f to Color(0xFFB2E1CB),
        0.45f to Color(0xFFC9EAD8),
        1.00f to Color(0xFFE2F4EA)
    )
)

/* --------------------------------- 主页面 --------------------------------- */

@Composable
fun NowPlayingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp, bottom = 18.dp)
        ) {
            TopBar()

            Spacer(Modifier.height(18.dp))
            AlbumArtwork()

            Spacer(Modifier.height(22.dp))
            TrackTitleRow()

            Spacer(Modifier.height(24.dp))
            ProgressBarSection(progress = 0.02f)

            Spacer(Modifier.height(10.dp))
            TimeRow()

            Spacer(Modifier.height(26.dp))
            PlaybackControls()

            Spacer(Modifier.height(18.dp))
            BottomQuickActions()
        }
    }
}

/* --------------------------------- 顶部栏 --------------------------------- */

@Composable
private fun TopBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        SoftIconButton(
            icon = Icons.Filled.KeyboardArrowDown,
            modifier = Modifier.align(Alignment.CenterStart),
            size = 44.dp,
            shape = CircleShape,
            iconSize = 24.dp
        )

        Text(
            text = "Now Playing",
            modifier = Modifier.align(Alignment.Center),
            color = InkGreen,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.2.sp
        )

        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoftIconButton(
                icon = Icons.Filled.QueueMusic,
                size = 46.dp,
                shape = RoundedCornerShape(16.dp),
                iconSize = 22.dp
            )
            SoftIconButton(
                icon = Icons.Filled.PlaylistAdd,
                size = 46.dp,
                shape = RoundedCornerShape(16.dp),
                iconSize = 22.dp
            )
        }
    }
}

@Composable
private fun SoftIconButton(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    shape: Shape = RoundedCornerShape(15.dp),
    tint: Color = InkGreen,
    iconSize: Dp = 22.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(GlassMint.copy(alpha = 0.92f))
            .border(1.dp, Color.White.copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/* --------------------------------- 专辑封面 -------------------------------- */

@Composable
private fun AlbumArtwork() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.02f)
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(24.dp), clip = false)
            .clip(RoundedCornerShape(24.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 底色：墨绿 → 橄榄绿 → 浅绿雾面
            drawRect(
                brush = Brush.verticalGradient(
                    0.00f to Color(0xFF4C765F),
                    0.45f to Color(0xFF63896F),
                    0.75f to Color(0xFF7C9983),
                    1.00f to Color(0xFF9DB49A)
                )
            )

            // 地面反光层
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color(0x33394F41),
                    1f to Color(0x55AEC5AC)
                ),
                topLeft = Offset(0f, h * 0.70f),
                size = Size(w, h * 0.30f)
            )

            // 左右两侧的树冠（深绿团块）
            drawCircle(Color(0xFF2C4B3B).copy(alpha = 0.92f), w * 0.17f, Offset(w * 0.03f, h * 0.21f))
            drawCircle(Color(0xFF2C4B3B).copy(alpha = 0.92f), w * 0.12f, Offset(w * 0.15f, h * 0.10f))
            drawCircle(Color(0xFF31523F).copy(alpha = 0.80f), w * 0.10f, Offset(w * 0.02f, h * 0.07f))

            drawCircle(Color(0xFF2A4A39).copy(alpha = 0.95f), w * 0.20f, Offset(w * 0.88f, h * 0.16f))
            drawCircle(Color(0xFF2A4A39).copy(alpha = 0.90f), w * 0.14f, Offset(w * 0.72f, h * 0.07f))
            drawCircle(Color(0xFF33543F).copy(alpha = 0.55f), w * 0.22f, Offset(w * 0.52f, h * 0.03f))

            // 树干
            drawRoundRect(
                color = Color(0xFF24402F),
                topLeft = Offset(w * 0.855f, h * 0.28f),
                size = Size(w * 0.028f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.014f, w * 0.014f)
            )
            drawRoundRect(
                color = Color(0xFF24402F),
                topLeft = Offset(w * 0.035f, h * 0.30f),
                size = Size(w * 0.022f, h * 0.44f),
                cornerRadius = CornerRadius(w * 0.011f, w * 0.011f)
            )

            // 右侧深色人形
            val companionX = w * 0.565f
            drawRoundRect(
                color = Color(0xFF1E3A2C),
                topLeft = Offset(companionX - w * 0.035f, h * 0.43f),
                size = Size(w * 0.070f, h * 0.33f),
                cornerRadius = CornerRadius(w * 0.030f, w * 0.030f)
            )
            drawCircle(Color(0xFF1E3A2C), w * 0.036f, Offset(companionX, h * 0.405f))

            // 左侧粉色人形
            val figureX = w * 0.455f
            drawCircle(Color(0xFFF08AAE), w * 0.034f, Offset(figureX, h * 0.425f))

            val dress = Path().apply {
                moveTo(figureX - w * 0.058f, h * 0.665f)
                lineTo(figureX + w * 0.058f, h * 0.665f)
                lineTo(figureX + w * 0.024f, h * 0.468f)
                lineTo(figureX - w * 0.024f, h * 0.468f)
                close()
            }
            drawPath(dress, Color(0xFFF491B2))

            // 手臂
            drawLine(
                color = Color(0xFFEE7FA4),
                start = Offset(figureX + w * 0.020f, h * 0.492f),
                end = Offset(companionX - w * 0.026f, h * 0.500f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )

            // 水面倒影
            drawOval(
                color = Color(0x55F491B2),
                topLeft = Offset(figureX - w * 0.062f, h * 0.742f),
                size = Size(w * 0.124f, h * 0.055f)
            )
            drawOval(
                color = Color(0x441E3A2C),
                topLeft = Offset(companionX - w * 0.040f, h * 0.742f),
                size = Size(w * 0.080f, h * 0.048f)
            )
        }

        Text(
            text = "H U S N",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 22.dp),
            color = ArtTextColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 6.sp
        )

        Text(
            text = "ANUV JAIN",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
            color = ArtTextColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 5.sp
        )
    }
}

/* -------------------------------- 标题信息行 ------------------------------- */

@Composable
private fun TrackTitleRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Husn",
                color = InkGreen,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Anuv Jain",
                color = SubGreen,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SoftIconButton(
                icon = Icons.Filled.PlaylistPlay,
                size = 44.dp,
                shape = RoundedCornerShape(15.dp),
                iconSize = 22.dp
            )
            SoftIconButton(
                icon = Icons.Filled.MoreVert,
                size = 44.dp,
                shape = RoundedCornerShape(15.dp),
                iconSize = 22.dp
            )
        }
    }
}

/* --------------------------------- 进度条 --------------------------------- */

@Composable
private fun ProgressBarSection(progress: Float) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp)
    ) {
        val centerY = size.height / 2f
        val startX = 3.dp.toPx()
        val endX = size.width - 3.dp.toPx()
        val stroke = 2.dp.toPx()

        // 未播放轨道
        drawLine(
            color = InkGreen.copy(alpha = 0.28f),
            start = Offset(startX, centerY),
            end = Offset(endX, centerY),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        // 已播放部分
        val knobX = startX + (endX - startX) * progress.coerceIn(0f, 1f)
        drawLine(
            color = InkGreen,
            start = Offset(startX, centerY),
            end = Offset(knobX, centerY),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        // 拖拽圆点
        drawCircle(
            color = InkGreen,
            radius = 4.5.dp.toPx(),
            center = Offset(knobX, centerY)
        )

        // 轨道末端小点
        drawCircle(
            color = InkGreen,
            radius = 2.dp.toPx(),
            center = Offset(endX, centerY)
        )
    }
}

/* --------------------------------- 时间行 --------------------------------- */

@Composable
private fun TimeRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "00:04",
            modifier = Modifier.weight(1f),
            color = SubGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
            textAlign = TextAlign.Start
        )

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .border(1.dp, InkGreen.copy(alpha = 0.45f), CircleShape)
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Text(
                text = "HI-RES LOSSLESS",
                color = InkGreen,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
        }

        Text(
            text = "03:37",
            modifier = Modifier.weight(1f),
            color = SubGreen,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.4.sp,
            textAlign = TextAlign.End
        )
    }
}

/* -------------------------------- 播放控制区 ------------------------------- */

@Composable
private fun PlaybackControls() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ControlButton(
            icon = Icons.Filled.SkipPrevious,
            background = ButtonGreen,
            tint = IconOnDark,
            iconSize = 26.dp
        )
        ControlButton(
            icon = Icons.Filled.Pause,
            background = Lavender,
            tint = InkGreen,
            iconSize = 28.dp
        )
        ControlButton(
            icon = Icons.Filled.SkipNext,
            background = ButtonGreen,
            tint = IconOnDark,
            iconSize = 26.dp
        )
    }
}

@Composable
private fun RowScopePlaybackPlaceholder() = Unit

@Composable
private fun ControlButton(
    icon: ImageVector,
    background: Color,
    tint: Color,
    iconSize: Dp
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(78.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(background)
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/* ------------------------------- 底部快捷操作 ------------------------------ */

@Composable
private fun BottomQuickActions() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(BarCream),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val actions = listOf(
            Icons.Filled.Shuffle,
            Icons.Filled.Repeat,
            Icons.Filled.FavoriteBorder
        )
        actions.forEachIndexed { index, icon ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = InkGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (index < actions.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .padding(vertical = 12.dp)
                        .background(InkGreen.copy(alpha = 0.16f))
                )
            }
        }
    }
}

/* --------------------------------- Preview -------------------------------- */

@Preview(showBackground = true, showSystemUi = true, widthDp = 393, heightDp = 852)
@Composable
private fun NowPlayingScreenPreview() {
    NowPlayingScreen()
}
```

**3 点关键还原细节**

1. **背景与玻璃按钮的层次**：整屏用 `B2E1CB → C9EAD8 → E2F4EA` 三段垂直渐变还原薄荷绿由上至下的明度衰减；顶部圆形返回键与右侧方形按钮统一使用 `E8F6EC` 半透明底 + `1dp` 白色 45% 描边，模拟设计图中的磨砂玻璃质感，圆角分别取 `CircleShape` 与 `16dp`。

2. **封面用 Canvas 矢量重绘**：按原图色调分层绘制墨绿天空渐变、地面反光带、左右深绿树冠团块与树干，中央用 `Path` 画粉色裙摆三角形 + 圆形头部与深色人形，并在 `h*0.742` 处补一层半透明椭圆倒影，最后叠加 `H U S N`（13sp / letterSpacing 6sp）与 `ANUV JAIN`（9sp / letterSpacing 5sp）两行浅色字，保证缩略比例下依然接近原图。

3. **控件尺寸与节奏对齐**：播放键为 `weight(1f) + 78dp` 高的 `28dp` 圆角矩形，深绿 `0E4A38` 与浅蓝紫 `C7D3F1` 形成原图的主次对比；进度条完全由 Canvas 绘制（2dp 圆头轨道 + 28% 透明未播放段 + 4.5dp 拖拽圆点 + 末端 2dp 小点），与 `00:04 / HI-RES LOSSLESS / 03:37` 一行在垂直方向上精确对齐；底部三宫格用 `1dp` 竖分隔线并做 `12dp` 上下内缩，还原原图的细线分割效果。