```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

/* ---------------- 精确提取色值 ---------------- */
private val BgColor = Color(0xFFF7F5F0)          // 暖米色页面背景
private val PillColor = Color(0xFFFCEEC5)        // 顶部奶油黄胶囊
private val TextDark = Color(0xFF1A1A1A)         // 主文本
private val TextGray = Color(0xFF6B6B6B)         // 副文本
private val ArrowBtnBg = Color(0xFFE7E5E0)       // 浅灰圆形按钮
private val MixBtnBg = Color(0xFFC9E8D2)         // 薄荷绿
private val MixBtnIcon = Color(0xFF1B3A26)       // 深绿图标
private val DailyMixBottom = Color(0xFFFFFDF8)   // 卡片底部提亮色

/* ---------------- 本地 Mock 数据 ---------------- */
data class QuickPick(
    val title: String,
    val subtitle: String,
    val gradient: List<Color>,
    val type: Int
)

private val mockQuickPicks = listOf(
    QuickPick(
        "Jind Mahi (Rem...", "Mastane, Raagin...",
        listOf(Color(0xFFE8C37A), Color(0xFFB36B32), Color(0xFF6B3418)), 0
    ),
    QuickPick(
        "Zikar", "Rito Riba, Saaheal",
        listOf(Color(0xFFFFF05A), Color(0xFFFF7BA8), Color(0xFFFFD93D)), 1
    ),
    QuickPick(
        "Mangda W...", "Talwiinder, Ki...",
        listOf(Color(0xFF4A4A4A), Color(0xFF1A1A1A), Color(0xFF2E2E2E)), 2
    ),
    QuickPick(
        "Nights", "Frank Ocean, ...",
        listOf(Color(0xFF2C3E50), Color(0xFF0A0A0A)), 2
    )
)

/* ---------------- 入口 & 主题 ---------------- */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PixelMusicTheme {
                PixelMusicScreen()
            }
        }
    }
}

@Composable
fun PixelMusicTheme(content: @Composable () -> Unit) {
    Surface(color = BgColor, modifier = Modifier.fillMaxSize()) {
        content()
    }
}

/* ---------------- 主页面 ---------------- */
@Composable
fun PixelMusicScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        TopBar()
        Spacer(Modifier.height(24.dp))
        Greeting()
        Spacer(Modifier.height(28.dp))
        QuickPicksSection()
        Spacer(Modifier.height(36.dp))
        YourMixSection()
        Spacer(Modifier.height(32.dp))
        DailyMixCard()
        Spacer(Modifier.height(24.dp))
    }
}

/* ---------------- 组件：顶部栏 ---------------- */
@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .background(PillColor, CircleShape)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(Color(0xFFD9BC72), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFF4A3810),
                    modifier = Modifier.size(11.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "PixelMusic",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TopIconButton(Icons.Filled.Cloud)
            TopIconButton(Icons.Filled.Settings)
        }
    }
}

@Composable
private fun TopIconButton(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(PillColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = TextDark, modifier = Modifier.size(18.dp))
    }
}

/* ---------------- 组件：问候语 ---------------- */
@Composable
private fun Greeting() {
    Text(
        text = "Glad to see you, Yo! ANSHU. 🍕",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = TextDark,
        letterSpacing = (-0.4).sp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

/* ---------------- 组件：Quick Picks ---------------- */
@Composable
private fun QuickPicksSection() {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Quick Picks", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(ArrowBtnBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ArrowForward,
                    null,
                    tint = TextDark,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mockQuickPicks) { pick ->
                QuickPickItem(pick)
            }
        }
    }
}

@Composable
private fun QuickPickItem(pick: QuickPick) {
    Column(modifier = Modifier.width(112.dp)) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(pick.gradient))
        ) {
            when (pick.type) {
                0 -> {
                    Text(
                        text = "Diljit",
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(Color.Black.copy(0.25f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                1 -> {
                    Text(
                        text = "DILJIT",
                        color = Color(0xFFFF2D78),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = (-1).sp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = 14.dp)
                            .rotate(-10f)
                    )
                }
            }
            AlbumArtCanvas(pick.type)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            pick.title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            pick.subtitle,
            fontSize = 11.sp,
            color = TextGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AlbumArtCanvas(type: Int) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (type) {
            0 -> {
                drawLine(
                    Color(0xFFC98A4B).copy(0.6f),
                    Offset(0f, h * 0.42f), Offset(w, h * 0.42f),
                    strokeWidth = 1.dp.toPx()
                )
                repeat(12) { i ->
                    val x = (i + 1) * (w / 13f)
                    drawLine(
                        Color(0xFF8C4A22).copy(0.5f),
                        Offset(x, h * 0.45f),
                        Offset(x + (if (i % 2 == 0) 4f else -4f), h * 0.65f),
                        strokeWidth = 1.5.dp.toPx()
                    )
                }
                drawCircle(Color(0xFF3D1F0F), w * 0.09f, Offset(w * 0.45f, h * 0.68f))
                drawRoundRect(
                    Color(0xFF3D1F0F),
                    Offset(w * 0.32f, h * 0.74f),
                    Size(w * 0.36f, h * 0.26f),
                    CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )
            }
            1 -> {
                drawCircle(Color(0xFF111111), w * 0.11f, Offset(w * 0.62f, h * 0.55f))
                drawRoundRect(
                    Color(0xFF111111),
                    Offset(w * 0.42f, h * 0.64f),
                    Size(w * 0.45f, h * 0.36f),
                    CornerRadius(16.dp.toPx(), 16.dp.toPx())
                )
                drawRoundRect(
                    Color(0xFF222222),
                    Offset(w * 0.08f, h * 0.68f),
                    Size(w * 0.28f, h * 0.22f),
                    CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawCircle(Color(0xFF555555), w * 0.06f, Offset(w * 0.22f, h * 0.79f))
            }
            else -> {
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF9E9E9E).copy(0.5f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.45f),
                        radius = w * 0.45f
                    ),
                    topLeft = Offset(w * 0.1f, h * 0.1f),
                    size = Size(w * 0.8f, h * 0.8f)
                )
                drawOval(Color(0xFF0A0A0A), Offset(w * 0.32f, h * 0.4f), Size(w * 0.14f, h * 0.08f))
                drawOval(Color(0xFF0A0A0A), Offset(w * 0.54f, h * 0.4f), Size(w * 0.14f, h * 0.08f))
                drawArc(
                    Color(0xFFDDDDDD).copy(0.5f),
                    20f, 140f, false,
                    Offset(w * 0.35f, h * 0.55f),
                    Size(w * 0.3f, h * 0.2f),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}

/* ---------------- 组件：Your Mix ---------------- */
@Composable
private fun YourMixSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Your\nMix",
                fontSize = 46.sp,
                fontWeight = FontWeight.Black,
                color = TextDark,
                lineHeight = 42.sp,
                letterSpacing = (-2).sp
            )
            Spacer(Modifier.height(8.dp))
            Text("Today's Mix for you", fontSize = 13.sp, color = TextGray)
        }
        Box(
            modifier = Modifier
                .size(84.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = MixBtnIcon.copy(0.15f),
                    spotColor = MixBtnIcon.copy(0.15f)
                )
                .background(MixBtnBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Shuffle,
                null,
                tint = MixBtnIcon,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/* ---------------- 组件：Daily Mix 卡片 ---------------- */
@Composable
private fun DailyMixCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color(0xFF3A3A3A).copy(0.08f),
                spotColor = Color(0xFF3A3A3A).copy(0.08f)
            )
            .background(DailyMixBottom, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF5C681D), Color(0xFF414A11))
                    )
                )
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "DAILY MIX",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    color = Color(0xFFF7F7ED),
                    letterSpacing = (-0.6).sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Based on History",
                    fontSize = 12.sp,
                    color = Color(0xFFF7F7ED).copy(alpha = 0.75f)
                )
            }

            Box(
                modifier = Modifier
                    .width(88.dp)
                    .height(44.dp)
                    .background(Color.White, RoundedCornerShape(22.dp))
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-10).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniAlbum(listOf(Color(0xFFD32F2F), Color(0xFF212121)), 0)
                    MiniAlbum(listOf(Color(0xFF1976D2), Color(0xFFE3F2FD)), 1)
                    MiniAlbum(listOf(Color(0xFF388E3C), Color(0xFF1B5E20)), 2)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFFC62828)),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    "ATTACH",
                    color = Color.White,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        Color(0xFF111111),
                        size.width * 0.14f,
                        Offset(size.width * 0.5f, size.height * 0.58f)
                    )
                    drawRoundRect(
                        Color(0xFF111111),
                        Offset(size.width * 0.28f, size.height * 0.7f),
                        Size(size.width * 0.44f, size.height * 0.3f),
                        CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Attach", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Text(
                    "Sidhu Moose Wala, Steel Bangl...",
                    fontSize = 12.sp,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(ArrowBtnBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MoreVert, null, tint = TextDark, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun MiniAlbum(colors: List<Color>, index: Int) {
    val rotation = when (index) { 0 -> -8f; 1 -> 0f; else -> 8f }
    Box(
        modifier = Modifier
            .size(30.dp)
            .zIndex((3 - index).toFloat())
            .rotate(rotation)
            .clip(RoundedCornerShape(6.dp))
            .border(1.5.dp, Color.White, RoundedCornerShape(6.dp))
            .background(Brush.linearGradient(colors))
    ) {
        if (index == 0) {
            Text(
                "A",
                fontSize = 10.sp,
                color = Color.White,
                fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (index == 1) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    Color.White.copy(0.8f),
                    6.dp.toPx(),
                    Offset(size.width / 2, size.height / 2)
                )
            }
        }
    }
}

/* ---------------- 预览 ---------------- */
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PixelMusicScreenPreview() {
    PixelMusicTheme {
        PixelMusicScreen()
    }
}
```

### 关键还原细节简述

1. **精确色彩与无边框层级**：严格提取了暖米色底 (`#F7F5F0`)、奶油黄胶囊 (`#FCEEC5`)、薄荷绿 (`#C9E8D2`) 与橄榄绿横向渐变；Daily Mix 卡片通过微提亮的底色 (`#FFFDF8`) 搭配 `6.dp` 极淡环境阴影，还原了原图「无描边但自然浮起」的层级感。
2. **零资源依赖的 Canvas 矢量占位**：未引用任何外部图片，利用 `Brush` 渐变叠加 `drawOval` / `drawRoundRect` / `drawArc` 分别绘制了秋野剪影、Zikar 人物与音响、暗色人脸，以及带 `1.5.dp` 白边、`zIndex` 层叠并轻微旋转的 MiniAlbum 徽章组。
3. **紧凑排版与安全区截断**：`46.sp` + `FontWeight.Black` + `(-2).sp` 字间距精准复刻 "Your Mix" 的重型双行标题；结合 `statusBarsPadding()` / `navigationBarsPadding()` 与 `112.dp` 定宽 `LazyRow`，在标准屏宽下自然呈现「第 3 张专辑被右侧裁切」的原图视觉，同时 `verticalScroll` 保证长内容完整可滚。