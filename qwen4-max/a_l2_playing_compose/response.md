```kotlin
package com.example.uireplica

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------- 精确色值 ---------------- */
private val BgTop = Color(0xFFC8E6D9)
private val BgMid = Color(0xFFA9D8C3)
private val BgBottom = Color(0xFF8CCFB2)
private val InkDark = Color(0xFF14564B)
private val InkMid = Color(0xFF3E7263)
private val InkTime = Color(0xFF2F6355)
private val ChipBg = Color(0xFFE7F5EE)
private val BadgeBg = Color(0xFFCFE9DC)
private val TrackColor = Color(0xFFA5D2BF)
private val DividerColor = Color(0xFFBCDECD)
private val PauseBg = Color(0xFFBCC9EA)
private val ControlGreen = Color(0xFF175E52)

/* ---------------- Mock 数据 ---------------- */
private data class Track(
    val title: String,
    val artist: String,
    val elapsed: String,
    val total: String,
    val progress: Float
)

private val mockTrack = Track("Husn", "Anuv Jain", "00:04", "03:37", 4f / 217f)

/* ---------------- 主页面 ---------------- */
@Composable
fun NowPlayingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgMid, BgBottom)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            TopBar()
            Spacer(Modifier.height(16.dp))
            AlbumArt(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.97f)
                    .clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(22.dp))
            TrackInfoRow(mockTrack)
            Spacer(Modifier.height(20.dp))
            ProgressSlider(mockTrack.progress)
            Spacer(Modifier.height(8.dp))
            TimeRow(mockTrack)
            Spacer(Modifier.height(28.dp))
            ControlRow()
            Spacer(Modifier.height(30.dp))
            BottomPill()
            Spacer(Modifier.height(12.dp))
        }
    }
}

/* ---------------- 顶栏 ---------------- */
@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ChipBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = "收起",
                tint = InkDark,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = "Now Playing",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkDark
        )
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ChipBg),
                contentAlignment = Alignment.Center
            ) {
                CastDeviceIcon(Modifier.size(20.dp), InkDark)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ChipBg),
                contentAlignment = Alignment.Center
            ) {
                QueueIcon(Modifier.size(20.dp), InkDark)
            }
        }
    }
}

/* ---------------- 专辑封面（Canvas 矢量还原） ---------------- */
@Composable
private fun AlbumArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val horizon = h * 0.55f
            val darkTree = Color(0xFF20403A)
            val treeLight = Color(0xFFA9BFB1)

            // 天空
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF9FB4A8), Color(0xFF7E988B), Color(0xFF5A7568))
                )
            )
            // 地面
            drawRect(
                topLeft = Offset(0f, horizon),
                size = Size(w, h - horizon),
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF6B8578), Color(0xFF42594D))
                )
            )
            // 地面反光条纹
            val streak = Color(0xFF93A99C)
            drawLine(streak.copy(alpha = 0.30f), Offset(w * 0.05f, h * 0.62f), Offset(w * 0.45f, h * 0.62f), 2f)
            drawLine(streak.copy(alpha = 0.22f), Offset(w * 0.55f, h * 0.68f), Offset(w * 0.95f, h * 0.68f), 2f)
            drawLine(streak.copy(alpha = 0.18f), Offset(w * 0.10f, h * 0.78f), Offset(w * 0.60f, h * 0.78f), 3f)
            drawLine(streak.copy(alpha = 0.15f), Offset(w * 0.40f, h * 0.88f), Offset(w * 0.90f, h * 0.88f), 3f)

            // 左侧树
            drawRect(darkTree, Offset(w * 0.115f, h * 0.26f), Size(w * 0.03f, horizon - h * 0.26f))
            listOf(
                Triple(0.10f, 0.20f, 0.075f), Triple(0.17f, 0.15f, 0.06f),
                Triple(0.06f, 0.27f, 0.05f), Triple(0.16f, 0.27f, 0.055f)
            ).forEach { (cx, cy, r) ->
                drawCircle(darkTree, w * r, Offset(w * cx, h * cy))
            }
            drawCircle(treeLight, w * 0.028f, Offset(w * 0.085f, h * 0.185f))
            drawCircle(treeLight, w * 0.02f, Offset(w * 0.155f, h * 0.135f))
            drawCircle(Color(0xFF16302A), w * 0.03f, Offset(w * 0.13f, h * 0.22f))

            // 右侧大树
            drawRect(darkTree, Offset(w * 0.79f, h * 0.18f), Size(w * 0.05f, horizon - h * 0.18f))
            listOf(
                Triple(0.80f, 0.13f, 0.11f), Triple(0.93f, 0.20f, 0.09f),
                Triple(0.70f, 0.17f, 0.07f), Triple(0.88f, 0.06f, 0.08f)
            ).forEach { (cx, cy, r) ->
                drawCircle(darkTree, w * r, Offset(w * cx, h * cy))
            }
            drawCircle(treeLight, w * 0.035f, Offset(w * 0.76f, h * 0.10f))
            drawCircle(treeLight, w * 0.025f, Offset(w * 0.90f, h * 0.16f))
            drawCircle(Color(0xFF16302A), w * 0.045f, Offset(w * 0.85f, h * 0.12f))
            drawCircle(Color(0xFF16302A), w * 0.03f, Offset(w * 0.815f, h * 0.36f))

            // 左侧小屋
            drawRect(Color(0xFFC2CFC4), Offset(w * 0.05f, h * 0.34f), Size(w * 0.22f, h * 0.12f))
            val roof = Path().apply {
                moveTo(w * 0.04f, h * 0.34f)
                lineTo(w * 0.16f, h * 0.28f)
                lineTo(w * 0.28f, h * 0.34f)
                close()
            }
            drawPath(roof, Color(0xFF3A544A))
            drawCircle(Color(0xFF16302A), w * 0.035f, Offset(w * 0.20f, h * 0.31f))
            drawRect(Color(0xFF3A544A), Offset(w * 0.13f, h * 0.39f), Size(w * 0.04f, h * 0.07f))

            // 后方灰色人影
            val gray = Color(0xFF7E8F85)
            drawCircle(gray, w * 0.026f, Offset(w * 0.505f, h * 0.265f))
            drawRoundRect(gray, Offset(w * 0.48f, h * 0.29f), Size(w * 0.05f, h * 0.18f), CornerRadius(w * 0.02f))
            drawRect(gray, Offset(w * 0.487f, h * 0.47f), Size(w * 0.013f, h * 0.08f))
            drawRect(gray, Offset(w * 0.51f, h * 0.47f), Size(w * 0.013f, h * 0.08f))

            // 前方粉色人影
            val pink = Color(0xFFF2A2B8)
            drawCircle(pink, w * 0.028f, Offset(w * 0.455f, h * 0.285f))
            val dress = Path().apply {
                moveTo(w * 0.432f, h * 0.315f)
                lineTo(w * 0.478f, h * 0.315f)
                lineTo(w * 0.51f, h * 0.43f)
                lineTo(w * 0.40f