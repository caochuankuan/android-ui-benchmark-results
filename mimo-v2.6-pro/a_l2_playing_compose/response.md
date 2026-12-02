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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- 从设计图提取的色值 ----------
private val BgTop = Color(0xFFC2ECD9)
private val BgBottom = Color(0xFFA2D9C2)
private val DeepGreen = Color(0xFF0B3B2B)
private val MidGreen = Color(0xFF1E6B4F)
private val ButtonGreen = Color(0xFF0D5C3D)
private val PaleGreen = Color(0xFFE9F7F0)
private val TrackGreen = Color(0xFF7CBCA3)
private val Lavender = Color(0xFFBBC8F0)
private val BadgeText = Color(0xFF4C8E74)
private val BadgeBg = Color(0xFFDCF3E8)
private val DividerColor = Color(0x33206B4F)
private val GlassWhite = Color(0x66FFFFFF)

@Composable
fun NowPlayingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, Color(0xFFB2E3CE), BgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            TopBar()
            Spacer(Modifier.height(18.dp))
            AlbumArt()
            Spacer(Modifier.height(22.dp))
            TrackHeader()
            Spacer(Modifier.height(24.dp))
            ProgressSection()
            Spacer(Modifier.height(26.dp))
            Controls()
            Spacer(Modifier.height(26.dp))
            BottomActionBar()
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TopBar() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(GlassWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "Collapse",
                tint = DeepGreen,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = "Now Playing",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = DeepGreen,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x55FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            LyricsIcon(DeepGreen)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x55FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            QueueIcon(DeepGreen)
        }
    }
}

@Composable
private fun AlbumArt() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.03f)
            .clip(RoundedCornerShape(26.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. 背景渐变
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color(0xFF43887A),
                    0.42f to Color(0xFF2F7161),
                    0.72f to Color(0xFF235548),
                    1f to Color(0xFF1B453C)
                )
            )

            // 2. 远处雾气光带
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0x33599E8A), Color(0x00000000))
                ),
                topLeft = Offset(0f, h * 0.30f),
                size = Size(w, h * 0.34f)
            )

            // 3. 顶部树冠（暗色团块）
            drawOval(
                color = Color(0xFF15332C),
                topLeft = Offset(-w * 0.20f, -h * 0.22f),
                size = Size(w * 0.85f, h * 0.55f)
            )
            drawOval(
                color = Color(0xFF173A31),
                topLeft = Offset(w * 0.52f, -h * 0.26f),
                size = Size(w * 0.78f, h * 0.52f)
            )
            drawOval(
                color = Color(0xFF1B433A),
                topLeft = Offset(w * 0.18f, -h * 0.06f),
                size = Size(w * 0.60f, h * 0.30f)
            )

            // 4. 树干
            drawRoundRect(
                color = Color(0xFF1E4038),
                topLeft = Offset(w * 0.855f, h * 0.12f),
                size = Size(w * 0.055f, h * 0.40f),
                cornerRadius = CornerRadius(w * 0.03f)
            )
            drawRoundRect(
                color = Color(0xFF1E4038),
                topLeft = Offset(w * 0.075f, h * 0.16f),
                size = Size(w * 0.045f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.025f)
            )

            // 5. 左侧白色小屋剪影
            drawRoundRect(
                color = Color(0x88D8E8E0),
                topLeft = Offset(w * 0.10f, h * 0.50f),
                size = Size(w * 0.13f, h * 0.10f),
                cornerRadius = CornerRadius(w * 0.01f)
            )
            val roof = Path().apply {
                moveTo(w * 0.085f, h * 0.50f)
                lineTo(w * 0.165f, h * 0.44f)
                lineTo(w * 0.245f, h * 0.50f)
                close()
            }
            drawPath(roof, Color(0x88D8E8E0))

            // 6. 地面水线
            val groundY = h * 0.70f
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0x33A9D9C6), Color(0x00000000))
                ),
                topLeft = Offset(0f, groundY - h * 0.06f),
                size = Size(w, h * 0.30f)
            )
            drawLine(
                color = Color(0x339FD6C2),
                start = Offset(0f, groundY),
                end = Offset(w, groundY),
                strokeWidth = h * 0.004f
            )

            // 7. 中央粉色人物
            val cx = w * 0.50f
            val footY = groundY
            val headY = footY - h * 0.235f
            val headR = w * 0.027f
            val skinPink = Color(0xFFF395AC)
            val dressPink = Color(0xFFF07A96)

            // 腿部
            drawLine(
                color = skinPink,
                start = Offset(cx - headR * 0.55f, footY - h * 0.055f),
                end = Offset(cx - headR * 0.85f, footY),
                strokeWidth = w * 0.013f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = skinPink,
                start = Offset(cx + headR * 0.55f, footY - h * 0.055f),
                end = Offset(cx + headR * 0.85f, footY),
                strokeWidth = w * 0.013f,
                cap = StrokeCap.Round
            )
            // 裙子
            val dress = Path().apply {
                moveTo(cx - w * 0.032f, headY + h * 0.052f)
                lineTo(cx - w * 0.058f, footY - h * 0.058f)
                lineTo(cx + w * 0.058f, footY - h * 0.058f)
                lineTo(cx + w * 0.032f, headY + h * 0.052f)
                close()
            }
            drawPath(dress, dressPink)
            // 手臂
            drawLine(
                color = skinPink,
                start = Offset(cx - w * 0.020f, headY + h * 0.060f),
                end = Offset(cx - w * 0.048f, headY + h * 0.120f),
                strokeWidth = w * 0.011f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = skinPink,
                start = Offset(cx + w * 0.020f, headY + h * 0.060f),
                end = Offset(cx + w * 0.052f, headY + h * 0.100f),
                strokeWidth = w * 0.011f,
                cap = StrokeCap.Round
            )
            // 头
            drawCircle(color = Color(0xFFF8A9B8), radius = headR, center = Offset(cx, headY))

            // 8. 水中倒影
            drawOval(
                color = Color(0x33F07A96),
                topLeft = Offset(cx - w * 0.055f, footY + h * 0.010f),
                size = Size(w * 0.11f, h * 0.16f)
            )
            drawCircle(
                color = Color(0x33F8A9B8),
                radius = headR,
                center = Offset(cx, footY + h * 0.075f)
            )
        }

        // 专辑文字
        Text(
            text = "HUSN",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 44.dp),
            color = Color(0xE6F2F7F4),
            fontSize = 13.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 7.sp
        )
        Text(
            text = "ANUV JAIN",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 34.dp),
            color = Color(0xCCEAF2EE),
            fontSize = 8.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 4.sp
        )
    }
}

@Composable
private fun TrackHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Husn",
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DeepGreen,
                letterSpacing = (-0.4).sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Anuv Jain",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MidGreen
            )
        }
        Row(
            modifier = Modifier
                .width(96.dp)
                .height(46.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x77FFFFFF)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                PlaylistAddIcon(DeepGreen)
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(24.dp)
                    .background(DividerColor)
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More",
                    tint = DeepGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ProgressSection() {
    val progress = 0.018f
    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            val cy = size.height / 2f
            val trackStroke = 3.dp.toPx()
            val thumbX = size.width * progress

            drawLine(
                color = TrackGreen.copy(alpha = 0.55f),
                start = Offset(0f, cy),
                end = Offset(size.width, cy),
                strokeWidth = trackStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = DeepGreen,
                start = Offset(0f, cy),
                end = Offset(thumbX, cy),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = DeepGreen,
                radius = 5.5.dp.toPx(),
                center = Offset(thumbX, cy)
            )
            drawCircle(
                color = DeepGreen.copy(alpha = 0.85f),
                radius = 2.5.dp.toPx(),
                center = Offset(size.width - 2.dp.toPx(), cy)
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "00:04",
                modifier = Modifier.align(Alignment.CenterStart),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = DeepGreen.copy(alpha = 0.85f)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
                    .background(BadgeBg)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "HI-RES LOSSLESS",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = BadgeText
                )
            }
            Text(
                text = "03:37",
                modifier = Modifier.align(Alignment.CenterEnd),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = DeepGreen.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun Controls() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(ButtonGreen),
            contentAlignment = Alignment.Center
        ) {
            SkipPreviousIcon(Color(0xFFEAF6F0))
        }
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(76.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(Lavender),
            contentAlignment = Alignment.Center
        ) {
            PauseIcon(Color(0xFF14303A))
        }
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(ButtonGreen),
            contentAlignment = Alignment.Center
        ) {
            SkipNextIcon(Color(0xFFEAF6F0))
        }
    }
}

@Composable
private fun BottomActionBar() {
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(elevation = 6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(PaleGreen)
            .border(1.dp, Color(0x66FFFFFF), shape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            ShuffleIcon(MidGreen)
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(30.dp)
                .background(DividerColor)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            RepeatIcon(MidGreen)
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(30.dp)
                .background(DividerColor)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = "Favorite",
                tint = DeepGreen,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ---------- 自绘图标 ----------

@Composable
private fun SkipPreviousIcon(tint: Color) {
    Canvas(modifier = Modifier.size(26.dp)) {
        val u = size.minDimension
        drawRoundRect(
            color = tint,
            topLeft = Offset(u * 0.16f, u * 0.22f),
            size = Size(u * 0.10f, u * 0.56f),
            cornerRadius = CornerRadius(u * 0.05f)
        )
        val triangle = Path().apply {
            moveTo(u * 0.82f, u * 0.20f)
            lineTo(u * 0.82f, u * 0.80f)
            lineTo(u * 0.34f, u * 0.50f)
            close()
        }
        drawPath(triangle, tint)
    }
}

@Composable
private fun SkipNextIcon(tint: Color) {
    Canvas(modifier = Modifier.size(26.dp)) {
        val u = size.minDimension
        drawRoundRect(
            color = tint,
            topLeft = Offset(u * 0.74f, u * 0.22f),
            size = Size(u * 0.10f, u * 0.56f),
            cornerRadius = CornerRadius(u * 0.05f)
        )
        val triangle = Path().apply {
            moveTo(u * 0.18f, u * 0.20f)
            lineTo(u * 0.18f, u * 0.80f)
            lineTo(u * 0.66f, u * 0.50f)
            close()
        }
        drawPath(triangle, tint)
    }
}

@Composable
private fun PauseIcon(tint: Color) {
    Canvas(modifier = Modifier.size(26.dp)) {
        val u = size.minDimension
        drawRoundRect(
            color = tint,
            topLeft = Offset(u * 0.25f, u * 0.23f),
            size = Size(u * 0.15f, u * 0.54f),
            cornerRadius = CornerRadius(u * 0.075f)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(u * 0.60f, u * 0.23f),
            size = Size(u * 0.15f, u * 0.54f),
            cornerRadius = CornerRadius(u * 0.075f)
        )
    }
}

@Composable
private fun ShuffleIcon(tint: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val u = size.minDimension
        val stroke = Stroke(width = u * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val upper = Path().apply {
            moveTo(u * 0.12f, u * 0.30f)
            lineTo(u * 0.34f, u * 0.30f)
            lineTo(u * 0.64f, u * 0.72f)
            lineTo(u * 0.78f, u * 0.72f)
        }
        drawPath(upper, tint, style = stroke)
        val lower = Path().apply {
            moveTo(u * 0.12f, u * 0.72f)
            lineTo(u * 0.34f, u * 0.72f)
            lineTo(u * 0.64f, u * 0.30f)
            lineTo(u * 0.78f, u * 0.30f)
        }
        drawPath(lower, tint, style = stroke)

        val headTop = Path().apply {
            moveTo(u * 0.72f, u * 0.19f)
            lineTo(u * 0.90f, u * 0.30f)
            lineTo(u * 0.72f, u * 0.41f)
            close()
        }
        drawPath(headTop, tint)
        val headBottom = Path().apply {
            moveTo(u * 0.72f, u * 0.61f)
            lineTo(u * 0.90f, u * 0.72f)
            lineTo(u * 0.72f, u * 0.83f)
            close()
        }
        drawPath(headBottom, tint)
    }
}

@Composable
private fun RepeatIcon(tint: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val u = size.minDimension
        val stroke = Stroke(width = u * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        val top = Path().apply {
            moveTo(u * 0.18f, u * 0.34f)
            lineTo(u * 0.72f, u * 0.34f)
            lineTo(u * 0.72f, u * 0.46f)
        }
        drawPath(top, tint, style = stroke)
        val bottom = Path().apply {
            moveTo(u * 0.82f, u * 0.66f)
            lineTo(u * 0.28f, u * 0.66f)
            lineTo(u * 0.28f, u * 0.54f)
        }
        drawPath(bottom, tint, style = stroke)

        val headTop = Path().apply {
            moveTo(u * 0.62f, u * 0.23f)
            lineTo(u * 0.84f, u * 0.34f)
            lineTo(u * 0.62f, u * 0.45f)
            close()
        }
        drawPath(headTop, tint)
        val headBottom = Path().apply {
            moveTo(u * 0.38f, u * 0.55f)
            lineTo(u * 0.16f, u * 0.66f)
            lineTo(u * 0.38f, u * 0.77f)
            close()
        }
        drawPath(headBottom, tint)
    }
}

@Composable
private fun LyricsIcon(tint: Color) {
    Canvas(modifier = Modifier.size(21.dp)) {
        val u = size.minDimension
        drawRoundRect(
            color = tint,
            topLeft = Offset(u * 0.12f, u * 0.20f),
            size = Size(u * 0.76f, u * 0.60f),
            cornerRadius = CornerRadius(u * 0.18f),
            style = Stroke(width = u * 0.085f)
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.28f, u * 0.40f),
            end = Offset(u * 0.56f, u * 0.40f),
            strokeWidth = u * 0.085f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.28f, u * 0.60f),
            end = Offset(u * 0.68f, u * 0.60f),
            strokeWidth = u * 0.085f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun QueueIcon(tint: Color) {
    Canvas(modifier = Modifier.size(21.dp)) {
        val u = size.minDimension
        drawLine(
            color = tint,
            start = Offset(u * 0.10f, u * 0.26f),
            end = Offset(u * 0.48f, u * 0.26f),
            strokeWidth = u * 0.095f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.10f, u * 0.50f),
            end = Offset(u * 0.48f, u * 0.50f),
            strokeWidth = u * 0.095f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.10f, u * 0.74f),
            end = Offset(u * 0.34f, u * 0.74f),
            strokeWidth = u * 0.095f,
            cap = StrokeCap.Round
        )
        drawCircle(color = tint, radius = u * 0.11f, center = Offset(u * 0.70f, u * 0.74f))
        drawLine(
            color = tint,
            start = Offset(u * 0.81f, u * 0.74f),
            end = Offset(u * 0.81f, u * 0.24f),
            strokeWidth = u * 0.085f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.81f, u * 0.24f),
            end = Offset(u * 0.60f, u * 0.31f),
            strokeWidth = u * 0.085f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PlaylistAddIcon(tint: Color) {
    Canvas(modifier = Modifier.size(20.dp)) {
        val u = size.minDimension
        drawLine(
            color = tint,
            start = Offset(u * 0.08f, u * 0.28f),
            end = Offset(u * 0.56f, u * 0.28f),
            strokeWidth = u * 0.095f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.08f, u * 0.50f),
            end = Offset(u * 0.56f, u * 0.50f),
            strokeWidth = u * 0.095f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.08f, u * 0.72f),
            end = Offset(u * 0.38f, u * 0.72f),
            strokeWidth = u * 0.095f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.74f, u * 0.60f),
            end = Offset(u * 0.74f, u * 0.92f),
            strokeWidth = u * 0.085f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(u * 0.58f, u * 0.76f),
            end = Offset(u * 0.90f, u * 0.76f),
            strokeWidth = u * 0.085f,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun NowPlayingPreview() {
    NowPlayingScreen()
}
```

3 个关键还原细节：

1. 背景与层级：整体用 `#C2ECD9 → #A2D9C2` 垂直渐变铺底，顶部胶囊按钮用 40% 白色玻璃层，底部操作条用 `#E9F7F0` + 26dp 圆角 + 6dp 阴影 + 1dp 白色描边，还原设计图中"卡片浮在薄荷绿底上"的层次感。

2. 专辑封面：完全用 Canvas 绘制——青色纵向渐变背景、顶部暗色树冠椭圆团块、地面水线（0.70h）与倒影椭圆，中央用 Path 画粉色裙摆人物（头部圆 + 梯形裙 + 四肢圆头线条），再叠加 `HUSN`（字距 7sp）与 `ANUV JAIN`（字距 4sp）文字，避免使用外部图片。

3. 进度条与图标：进度条用 3dp 圆头线绘制轨道 `#7CBCA3`（55% 透明度）、深绿填充段、5.5dp 当前点与末端 2.5dp 小点，严格对应 00:04 / 03:37 的极小进度值；播放控制、随机、循环、歌词、队列等非常用图标全部用 Canvas Path 自绘，保证在无 material-icons-extended 依赖时也能完整编译。