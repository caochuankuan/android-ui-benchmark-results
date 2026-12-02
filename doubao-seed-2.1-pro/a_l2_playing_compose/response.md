```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// 精确色值
val BgMint = Color(0xFF8FCBBB)
val DeepGreen = Color(0xFF0E5B4D)
val SongArtistGreen = Color(0xFF2E7A6B)
val PauseBtnBlue = Color(0xFFB8D0E8)
val BottomBarBg = Color(0xFFF0F5F3)
val BadgeBg = Color(0xFF6FA89A)
val White = Color(0xFFFFFFFF)
val CoverBgTop = Color(0xFF5E9687)
val CoverBgBottom = Color(0xFF2F5F54)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            NowPlayingScreen()
        }
    }
}

@Composable
fun NowPlayingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMint)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // 顶部栏
            TopBar()

            Spacer(modifier = Modifier.height(28.dp))

            // 专辑封面
            AlbumCover()

            Spacer(modifier = Modifier.height(36.dp))

            // 歌曲信息
            SongInfoRow()

            Spacer(modifier = Modifier.height(24.dp))

            // 进度条
            ProgressSection()

            Spacer(modifier = Modifier.height(32.dp))

            // 播放控制按钮
            PlaybackControls()

            Spacer(modifier = Modifier.height(28.dp))

            // 底部控制栏
            BottomControlBar()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // 左侧下拉按钮
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(White.copy(alpha = 0.75f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Collapse",
                tint = DeepGreen,
                modifier = Modifier.size(34.dp)
            )
        }

        Text(
            text = "Now Playing",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = DeepGreen
        )

        // 右侧两个按钮
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(82.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(White.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                // 投屏图标
                CastIcon()
            }

            Box(
                modifier = Modifier
                    .width(82.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(White.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                // 播放列表图标
                PlaylistIcon()
            }
        }
    }
}

@Composable
private fun CastIcon() {
    Canvas(modifier = Modifier.size(36.dp)) {
        val stroke = 3.dp.toPx()
        // 手机外框
        drawRoundRect(
            color = DeepGreen,
            size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 24.dp.toPx()),
            topLeft = Offset(2.dp.toPx(), 6.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
            style = Stroke(width = stroke)
        )
        // 信号波纹
        drawArc(
            color = DeepGreen,
            startAngle = -90f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(14.dp.toPx(), 2.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(20.dp.toPx(), 20.dp.toPx()),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawArc(
            color = DeepGreen,
            startAngle = -90f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(14.dp.toPx(), 8.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // 小圆点
        drawCircle(
            color = DeepGreen,
            radius = 2.2.dp.toPx(),
            center = Offset(22.dp.toPx(), 26.dp.toPx())
        )
    }
}

@Composable
private fun PlaylistIcon() {
    Canvas(modifier = Modifier.size(36.dp)) {
        val stroke = 3.dp.toPx()
        // 三条横线
        for (i in 0..2) {
            val y = (6 + i * 9).dp.toPx()
            drawLine(
                color = DeepGreen,
                start = Offset(4.dp.toPx(), y),
                end = Offset(22.dp.toPx(), y),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
        // 音符
        drawCircle(
            color = DeepGreen,
            radius = 3.dp.toPx(),
            center = Offset(24.dp.toPx(), 24.dp.toPx())
        )
        drawLine(
            color = DeepGreen,
            start = Offset(27.dp.toPx(), 24.dp.toPx()),
            end = Offset(27.dp.toPx(), 10.dp.toPx()),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = DeepGreen,
            start = Offset(27.dp.toPx(), 10.dp.toPx()),
            end = Offset(33.dp.toPx(), 8.dp.toPx()),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun AlbumCover() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.88f)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.verticalGradient(
                    listOf(CoverBgTop, CoverBgBottom)
                )
            )
    ) {
        // 用 Canvas 绘制封面场景
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCoverScene()
        }

        // 顶部 HUSN 文字
        Text(
            text = "H U S N",
            fontSize = 30.sp,
            fontWeight = FontWeight.Light,
            color = Color(0xFFD8E8E3),
            letterSpacing = 12.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
        )

        // 底部 ANUV JAIN 文字
        Text(
            text = "A N U V   J A I N",
            fontSize = 18.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFFC8DDD7),
            letterSpacing = 6.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 28.dp)
        )
    }
}

private fun DrawScope.drawCoverScene() {
    val w = size.width
    val h = size.height

    // 水面/地面
    drawRect(
        brush = Brush.verticalGradient(
            0.55f to Color(0xFF3E7064),
            1f to Color(0xFF1F463D)
        ),
        start = Offset(0f, h * 0.62f),
        size = androidx.compose.ui.geometry.Size(w, h * 0.38f)
    )

    // 远景山丘
    val hillPath = Path().apply {
        moveTo(0f, h * 0.62f)
        cubicTo(
            w * 0.25f, h * 0.58f,
            w * 0.55f, h * 0.64f,
            w, h * 0.60f
        )
        lineTo(w, h * 0.66f)
        lineTo(0f, h * 0.68f)
        close()
    }
    drawPath(hillPath, Color(0xFF4A7D70))

    // 左侧房子
    val housePath = Path().apply {
        moveTo(w * 0.02f, h * 0.52f)
        lineTo(w * 0.18f, h * 0.42f)
        lineTo(w * 0.34f, h * 0.52f)
        lineTo(w * 0.32f, h * 0.68f)
        lineTo(w * 0.04f, h * 0.68f)
        close()
    }
    drawPath(housePath, Color(0xFF6B9C8E))

    // 房子黑洞（不规则破损）
    val houseHole = Path().apply {
        moveTo(w * 0.15f, h * 0.47f)
        cubicTo(w * 0.18f, h * 0.44f, w * 0.22f, h * 0.46f, w * 0.23f, h * 0.50f)
        cubicTo(w * 0.26f, h * 0.53f, w * 0.22f, h * 0.57f, w * 0.19f, h * 0.58f)
        cubicTo(w * 0.15f, h * 0.56f, w * 0.13f, h * 0.51f, w * 0.15f, h * 0.47f)
        close()
    }
    drawPath(houseHole, Color.Black)

    // 房子小窗
    drawRect(
        color = Color(0xFF3D6B5F),
        topLeft = Offset(w * 0.22f, h * 0.57f),
        size = androidx.compose.ui.geometry.Size(w * 0.04f, h * 0.05f)
    )

    // 左侧树
    drawTree(
        centerX = w * 0.08f,
        centerY = h * 0.22f,
        radius = w * 0.13f,
        trunkWidth = w * 0.025f
    )

    // 右侧大树
    drawTree(
        centerX = w * 0.88f,
        centerY = h * 0.13f,
        radius = w * 0.22f,
        trunkWidth = w * 0.035f
    )

    // 右侧第二棵树
    drawTree(
        centerX = w * 0.98f,
        centerY = h * 0.32f,
        radius = w * 0.10f,
        trunkWidth = w * 0.02f
    )

    // 男性雕像（深绿色）
    drawMaleStatue(centerX = w * 0.52f, baseY = h * 0.68f)

    // 女性雕像（粉红色）
    drawFemaleStatue(centerX = w * 0.46f, baseY = h * 0.68f)

    // 水面倒影
    drawReflection(
        centerX = w * 0.49f,
        startY = h * 0.68f,
        width = w * 0.12f
    )

    // 水面反光横线
    drawLine(
        color = Color(0xFF2A554B).copy(alpha = 0.6f),
        start = Offset(0f, h * 0.75f),
        end = Offset(w, h * 0.73f),
        strokeWidth = 2.dp.toPx()
    )
    drawLine(
        color = Color(0xFF2A554B).copy(alpha = 0.4f),
        start = Offset(w * 0.6f, h * 0.82f),
        end = Offset(w, h * 0.80f),
        strokeWidth = 1.5.dp.toPx()
    )
}

private fun DrawScope.drawTree(centerX: Float, centerY: Float, radius: Float, trunkWidth: Float) {
    // 树干
    drawRect(
        color = Color(0xFF4A6B60),
        topLeft = Offset(centerX - trunkWidth / 2, centerY + radius * 0.5f),
        size = androidx.compose.ui.geometry.Size(trunkWidth, radius * 1.2f)
    )

    // 树冠（多个圆形组合）
    val canopyColor = Color(0xFF3D6B5F)
    val highlightColor = Color(0xFF5A8A7C)

    drawCircle(canopyColor, radius, Offset(centerX, centerY))
    drawCircle(canopyColor, radius * 0.75f, Offset(centerX - radius * 0.55f, centerY + radius * 0.25f))
    drawCircle(canopyColor, radius * 0.7f, Offset(centerX + radius * 0.55f, centerY + radius * 0.2f))
    drawCircle(canopyColor, radius * 0.65f, Offset(centerX - radius * 0.2f, centerY - radius * 0.55f))
    drawCircle(canopyColor, radius * 0.6f, Offset(centerX + radius * 0.3f, centerY - radius * 0.5f))

    // 高光
    drawCircle(highlightColor, radius * 0.5f, Offset(centerX - radius * 0.3f, centerY - radius * 0.3f))
    drawCircle(highlightColor, radius * 0.35f, Offset(centerX + radius * 0.35f, centerY - radius * 0.15f))

    // 黑洞
    val holePath = Path().apply {
        moveTo(centerX - radius * 0.35f, centerY - radius * 0.15f)
        cubicTo(
            centerX - radius * 0.15f, centerY - radius * 0.4f,
            centerX + radius * 0.25f, centerY - radius * 0.3f,
            centerX + radius * 0.3f, centerY - radius * 0.05f
        )
        cubicTo(
            centerX + radius * 0.2f, centerY + radius * 0.2f,
            centerX - radius * 0.15f, centerY + radius * 0.25f,
            centerX - radius * 0.35f, centerY - radius * 0.15f
        )
        close()
    }
    drawPath(holePath, Color.Black)

    // 树干黑洞
    drawRoundRect(
        color = Color.Black,
        topLeft = Offset(centerX + trunkWidth * 0.3f, centerY + radius * 1.3f),
        size = androidx.compose.ui.geometry.Size(trunkWidth * 1.2f, radius * 0.5f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(trunkWidth)
    )
}

private fun DrawScope.drawMaleStatue(centerX: Float, baseY: Float) {
    val statueColor = Color(0xFF5A7D72)
    val darkColor = Color(0xFF2A4A42)

    // 身体（修长柱状）
    val bodyPath = Path().apply {
        moveTo(centerX - 22f, baseY - 280f)
        cubicTo(centerX - 28f, baseY - 200f, centerX - 26f, baseY - 100f, centerX - 18f, baseY)
        lineTo(centerX + 18f, baseY)
        cubicTo(centerX + 26f, baseY - 100f, centerX + 28f, baseY - 200f, centerX + 22f, baseY - 280f)
        close()
    }
    drawPath(bodyPath, statueColor)

    // 头部
    drawCircle(
        color = statueColor,
        radius = 26f,
        center = Offset(centerX, baseY - 305f)
    )

    // 黑色破损区域
    val damagePath = Path().apply {
        moveTo(centerX - 8f, baseY - 290f)
        cubicTo(centerX + 15f, baseY - 270f, centerX + 5f, baseY - 240f, centerX + 20f, baseY - 220f)
        cubicTo(centerX + 8f, baseY - 200f, centerX + 22f, baseY - 180f, centerX + 12f, baseY - 150f)
        cubicTo(centerX - 5f, baseY - 170f, centerX - 15f, baseY - 220f, centerX - 8f, baseY - 290f)
        close()
    }
    drawPath(damagePath, Color.Black)

    // 身体下部黑洞
    val lowerHole = Path().apply {
        moveTo(centerX - 12f, baseY - 130f)
        cubicTo(centerX + 10f, baseY - 120f, centerX + 18f, baseY - 80f, centerX + 10f, baseY - 50f)
        lineTo(centerX - 14f, baseY - 55f)
        cubicTo(centerX - 20f, baseY - 90f, centerX - 18f, baseY - 120f, centerX - 12f, baseY - 130f)
        close()
    }
    drawPath(lowerHole, Color.Black)

    // 脚部
    drawOval(
        color = statueColor,
        topLeft = Offset(centerX - 22f, baseY - 12f),
        size = androidx.compose.ui.geometry.Size(20f, 14f)
    )
    drawOval(
        color = statueColor,
        topLeft = Offset(centerX + 4f, baseY - 12f),
        size = androidx.compose.ui.geometry.Size(20f, 14f)
    )
}

private fun DrawScope.drawFemaleStatue(centerX: Float, baseY: Float) {
    val pinkColor = Color(0xFFF48FB1)
    val pinkDark = Color(0xFFE07A9C)

    // 腿
    drawRoundRect(
        color = pinkColor,
        topLeft = Offset(centerX - 14f, baseY - 170f),
        size = androidx.compose.ui.geometry.Size(12f, 170f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
    )
    drawRoundRect(
        color = pinkColor,
        topLeft = Offset(centerX + 2f, baseY - 170f),
        size = androidx.compose.ui.geometry.Size(12f, 170f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
    )

    // 脚
    drawOval(
        color = pinkColor,
        topLeft = Offset(centerX - 18f, baseY - 8f),
        size = androidx.compose.ui.geometry.Size(20f, 10f)
    )
    drawOval(
        color = pinkColor,
        topLeft = Offset(centerX + 2f, baseY - 8f),
        size = androidx.compose.ui.geometry.Size(20f, 10f)
    )

    // 裙子（喇叭形）
    val skirtPath = Path().apply {
        moveTo(centerX - 18f, baseY - 260f)
        lineTo(centerX + 18f, baseY - 260f)
        lineTo(centerX + 42f, baseY - 165f)
        lineTo(centerX - 42f, baseY - 165f)
        close()
    }
    drawPath(skirtPath, pinkColor)

    // 裙子褶皱阴影
    val foldPath = Path().apply {
        moveTo(centerX - 10f, baseY - 260f)
        lineTo(centerX - 30f, baseY - 165f)
        lineTo(centerX - 10f, baseY - 165f)
        close()
    }
    drawPath(foldPath, pinkDark.copy(alpha = 0.5f))

    // 上半身
    drawRoundRect(
        color = pinkColor,
        topLeft = Offset(centerX - 18f, baseY - 310f),
        size = androidx.compose.ui.geometry.Size(36f, 55f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f)
    )

    // 头部
    drawCircle(
        color = pinkColor,
        radius = 22f,
        center = Offset(centerX - 2f, baseY - 335f)
    )

    // 头发/发髻
    drawCircle(
        color = pinkDark,
        radius = 10f,
        center = Offset(centerX + 12f, baseY - 348f)
    )

    // 手臂（环绕男性）
    drawRoundRect(
        color = pinkColor,
        topLeft = Offset(centerX + 10f, baseY - 295f),
        size = androidx.compose.ui.geometry.Size(10f, 80f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f)
    )

    // 手
    drawCircle(
        color = pinkColor,
        radius = 8f,
        center = Offset(centerX + 38f, baseY - 220f)
    )
}

private fun DrawScope.drawReflection(centerX: Float, startY: Float, width: Float) {
    // 粉色倒影
    val pinkReflect = Brush.verticalGradient(
        0f to Color(0xFFF48FB1).copy(alpha = 0.35f),
        1f to Color(0xFFF48FB1).copy(alpha = 0f)
    )
    drawRect(
        brush = pinkReflect,
        topLeft = Offset(centerX - width * 0.4f, startY),
        size = androidx.compose.ui.geometry.Size(width * 0.5f, 100f)
    )

    // 绿色倒影
    val greenReflect = Brush.verticalGradient(
        0f to Color(0xFF5A7D72).copy(alpha = 0.3f),
        1f to Color(0xFF5A7D72).copy(alpha = 0f)
    )
    drawRect(
        brush = greenReflect,
        topLeft = Offset(centerX + width * 0.05f, startY),
        size = androidx.compose.ui.geometry.Size(width * 0.4f, 100f)
    )
}

@Composable
private fun SongInfoRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Husn",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = DeepGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Anuv Jain",
                fontSize = 28.sp,
                fontWeight = FontWeight.Normal,
                color = SongArtistGreen
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // 歌词按钮
            Box(
                modifier = Modifier
                    .width(82.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(White.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                LyricsIcon()
            }
            // 更多按钮
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(72.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(White.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More",
                    tint = DeepGreen,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun LyricsIcon() {
    Canvas(modifier = Modifier.size(36.dp)) {
        val stroke = 3.dp.toPx()
        // 文档
        drawRoundRect(
            color = DeepGreen,
            size = androidx.compose.ui.geometry.Size(20.dp.toPx(), 26.dp.toPx()),
            topLeft = Offset(2.dp.toPx(), 5.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
            style = Stroke(width = stroke)
        )
        // 文档内线条
        drawLine(
            color = DeepGreen,
            start = Offset(6.dp.toPx(), 12.dp.toPx()),
            end = Offset(14.dp.toPx(), 12.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = DeepGreen,
            start = Offset(6.dp.toPx(), 18.dp.toPx()),
            end = Offset(14.dp.toPx(), 18.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = DeepGreen,
            start = Offset(6.dp.toPx(), 24.dp.toPx()),
            end = Offset(11.dp.toPx(), 24.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        // 音符
        drawCircle(
            color = DeepGreen,
            radius = 3.dp.toPx(),
            center = Offset(22.dp.toPx(), 26.dp.toPx())
        )
        drawLine(
            color = DeepGreen,
            start = Offset(25.dp.toPx(), 26.dp.toPx()),
            end = Offset(25.dp.toPx(), 12.dp.toPx()),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = DeepGreen,
            start = Offset(25.dp.toPx(), 12.dp.toPx()),
            end = Offset(32.dp.toPx(), 10.dp.toPx()),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ProgressSection() {
    Column {
        // 进度条
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            // 背景轨道
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(DeepGreen.copy(alpha = 0.2f))
            )
            // 已播放进度（很短）
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.02f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(DeepGreen)
            )
            // 滑块圆点
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(DeepGreen)
            )
            // 末端小点
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(DeepGreen.copy(alpha = 0.5f))
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 时间与徽章
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "00:04",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepGreen
            )

            // HI-RES LOSSLESS 徽章
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(BadgeBg.copy(alpha = 0.45f))
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "HI-RES LOSSLESS",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepGreen.copy(alpha = 0.85f),
                    letterSpacing = 1.sp
                )
            }

            Text(
                text = "03:37",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepGreen
            )
        }
    }
}

@Composable
private fun PlaybackControls() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 上一曲
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(DeepGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "Previous",
                tint = White,
                modifier = Modifier.size(56.dp)
            )
        }

        // 暂停按钮
        Box(
            modifier = Modifier
                .width(130.dp)
                .height(120.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(PauseBtnBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Pause,
                contentDescription = "Pause",
                tint = Color(0xFF0D1B2A),
                modifier = Modifier.size(56.dp)
            )
        }

        // 下一曲
        Box(
            modifier = Modifier
                .size(120.dp)
