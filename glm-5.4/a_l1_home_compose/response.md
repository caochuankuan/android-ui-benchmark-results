```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- 色板（从设计图提取） ----------
private val BgCream = Color(0xFFFBF6EC)
private val CardWhite = Color(0xFFFFFEFA)
private val TextPrimary = Color(0xFF141412)
private val TextSecondary = Color(0xFF8E8C84)
private val IconYellow = Color(0xFFF3E29B)
private val LogoGreen = Color(0xFF4A5A2A)
private val MintCircle = Color(0xFFAEE8C8)
private val GrayPill = Color(0xFFECE7DC)
private val RedAttach = Color(0xFFE0312F)

// ---------- Mock 数据 ----------
private data class QuickPick(
    val title: String,
    val subtitle: String,
    val colors: List<Color>
)

private val quickPicks = listOf(
    QuickPick(
        "Jind Mahi (Rem", "Mastane, Raaginder,...",
        listOf(Color(0xFFD9C68C), Color(0xFFC0A96A), Color(0xFF8FA056))
    ),
    QuickPick(
        "Zikar", "Rito Riba, Saahéal",
        listOf(Color(0xFF33402F), Color(0xFF22301F), Color(0xFF41523A))
    ),
    QuickPick(
        "Manga W", "Talwinder, Kidd",
        listOf(Color(0xFF3A3A3A), Color(0xFF1E1E1E), Color(0xFF4A4A48))
    ),
    QuickPick(
        "Brown Munde", "AP Dhillon, Intense,...",
        listOf(Color(0xFF7A5C3E), Color(0xFF4A3826), Color(0xFF9A7A52))
    )
)

private data class TrackItem(
    val title: String,
    val subtitle: String
)

private val trackItems = listOf(
    TrackItem("Attach", "Sidhu Moose Wala, Steel Bangl..."),
    TrackItem("295", "Sidhu Moose Wala, The Kidd")
)

@Composable
fun PixelMusicScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // ===== 顶部栏 =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFFFFDF4))
                    .border(1.5.dp, IconYellow, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(IconYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = "Logo",
                            tint = LogoGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PixelMusic",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Rounded.WbCloudy,
                contentDescription = "Cloud",
                tint = TextPrimary,
                modifier = Modifier
                    .clickable { }
                    .padding(6.dp)
                    .size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                tint = TextPrimary,
                modifier = Modifier
                    .clickable { }
                    .padding(6.dp)
                    .size(24.dp)
            )
        }

        // ===== 问候语 =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Glad to see you, Yo! ANSHU.",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "🍕", fontSize = 22.sp)
        }

        // ===== Quick Picks 标题行 =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Picks",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GrayPill)
                    .clickable { }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowForward,
                    contentDescription = "More picks",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // ===== Quick Picks 横向列表 =====
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(quickPicks) { pick ->
                QuickPickCard(pick)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ===== 下半部分白色大圆角卡片 =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(CardWhite)
                .padding(horizontal = 20.dp)
                .padding(top = 28.dp, bottom = 32.dp)
        ) {
            // Your Mix 区块
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your\nMix",
                        fontSize = 46.sp,
                        lineHeight = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Today's Mix for you",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                // 薄荷绿随机播放圆钮
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(MintCircle)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle mix",
                        tint = TextPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // DAILY MIX 渐变横幅
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF36431F), Color(0xFF5C6E38), Color(0xFF84955A))
                        )
                    )
                    .clickable { }
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Text(
                        text = "DAILY MIX",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Based on History",
                        fontSize = 14.sp,
                        color = Color(0xFFE3E8D6)
                    )
                }
                // 右侧贴纸装饰（Canvas 手绘）
                DailyMixStickers(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(width = 96.dp, height = 76.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 曲目列表
            trackItems.forEachIndexed { index, track ->
                TrackRow(track)
                if (index != trackItems.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

// ---------- Quick Picks 卡片 ----------
@Composable
private fun QuickPickCard(pick: QuickPick) {
    Column(modifier = Modifier.width(148.dp)) {
        Box(
            modifier = Modifier
                .size(148.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(pick.colors)
                ),
            contentAlignment = Alignment.Center
        ) {
            // 封面装饰元素
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // 叠加柔光圆
                drawCircle(
                    color = Color.White.copy(alpha = 0.14f),
                    radius = w * 0.30f,
                    center = Offset(w * 0.30f, h * 0.32f)
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.22f),
                    radius = w * 0.26f,
                    center = Offset(w * 0.74f, h * 0.76f)
                )
                // 唱片环装饰
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = w * 0.14f,
                    center = Offset(w * 0.68f, h * 0.36f),
                    style = Stroke(width = 3f)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = pick.title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = pick.subtitle,
            fontSize = 12.sp,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ---------- DAILY MIX 右侧贴纸（Canvas 绘制：磁带 + 双人剪影） ----------
@Composable
private fun DailyMixStickers(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 左侧小磁带贴纸
        val tapeW = w * 0.42f
        val tapeH = h * 0.44f
        val tapeLeft = 0f
        val tapeTop = h * 0.10f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(tapeLeft, tapeTop),
            size = Size(tapeW, tapeH),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFF2E3A22),
            topLeft = Offset(tapeLeft + tapeW * 0.12f, tapeTop + tapeH * 0.20f),
            size = Size(tapeW * 0.76f, tapeH * 0.60f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawCircle(
            color = Color.White,
            radius = tapeH * 0.11f,
            center = Offset(tapeLeft + tapeW * 0.30f, tapeTop + tapeH * 0.50f)
        )
        drawCircle(
            color = Color.White,
            radius = tapeH * 0.11f,
            center = Offset(tapeLeft + tapeW * 0.70f, tapeTop + tapeH * 0.50f)
        )

        // 右侧双贴纸底
        val figLeft = w * 0.48f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(figLeft, h * 0.06f),
            size = Size(w * 0.52f, h * 0.90f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // 双人剪影（头 + 身体）
        val bodyBrush = Brush.verticalGradient(
            listOf(Color(0xFF1C1C1C), Color(0xFF3A3A3A))
        )
        val figCx = figLeft + w * 0.16f
        drawCircle(color = Color(0xFF1C1C1C), radius = h * 0.10f, center = Offset(figCx, h * 0.30f))
        val body1 = Path().apply {
            moveTo(figCx - w * 0.10f, h * 0.92f)
            lineTo(figCx - w * 0.07f, h * 0.48f)
            quadraticBezierTo(figCx, h * 0.40f, figCx + w * 0.07f, h * 0.48f)
            lineTo(figCx + w * 0.10f, h * 0.92f)
            close()
        }
        drawPath(body1, bodyBrush)

        val figCx2 = figLeft + w * 0.38f
        drawCircle(color = Color(0xFF1C1C1C), radius = h * 0.10f, center = Offset(figCx2, h * 0.30f))
        val body2 = Path().apply {
            moveTo(figCx2 - w * 0.10f, h * 0.92f)
            lineTo(figCx2 - w * 0.07f, h * 0.48f)
            quadraticBezierTo(figCx2, h * 0.40f, figCx2 + w * 0.07f, h * 0.48f)
            lineTo(figCx2 + w * 0.10f, h * 0.92f)
            close()
        }
        drawPath(body2, bodyBrush)

        // 顶部弧线装饰
        drawArc(
            color = Color(0xFF8A2B2B),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(figLeft + w * 0.06f, h * 0.02f),
            size = Size(w * 0.40f, h * 0.30f),
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )
    }
}

// ---------- 曲目行 ----------
@Composable
private fun TrackRow(track: TrackItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ATTACH 风格封面占位
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF4F1EA)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ATTACH",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RedAttach,
                    letterSpacing = 0.5.sp
                )
                Box(
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .size(width = 34.dp, height = 22.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF3B3B3B), Color(0xFF161616))
                            )
                        )
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = track.subtitle,
                fontSize = 13.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = { }) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Surface(color = BgCream) {
                PixelMusicScreen()
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PixelMusicPreview() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BgCream
    ) {
        PixelMusicScreen()
    }
}
```

**关键还原细节：**

1. **分区容器结构**：上半部分（顶栏、问候语、Quick Picks）直接铺在米色背景 `#FBF6EC` 上，下半部分用一张顶部 28dp 圆角的白色大卡片承载 "Your Mix"、DAILY MIX 横幅和曲目列表，还原了原图中两种底色之间的圆角分割关系。

2. **精确的尺寸与配色**：Quick Picks 封面为 148dp 正方形 + 20dp 圆角（LazyRow 横向滚动）；薄荷绿随机播放按钮 88dp 圆形 `#AEE8C8`；DAILY MIX 横幅使用 `#36431F → #84955A` 的横向橄榄绿渐变；"Your Mix" 采用 46sp/48sp 行高的加粗紧凑排版。

3. **Canvas 自定义图形**：DAILY MIX 右侧的磁带贴纸 + 双人剪影（含红色弧线装饰）全部用 Canvas 的 Path/drawRoundRect/drawArc 手绘实现；专辑封面用渐变 + 柔光圆 + 唱片环装饰模拟原图色调，"ATTACH" 曲目缩略图用红色文字 + 深色渐变小图还原。