```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------- 色板 ---------------- */

private val BgCream = Color(0xFFF7F4E8)
private val InkBlack = Color(0xFF17170F)
private val MutedText = Color(0xFF8B8779)
private val PillFill = Color(0xFFEFECDD)
private val PillStroke = Color(0xFFDBD7C4)
private val DarkCircle = Color(0xFF2B2B21)
private val SoftCircle = Color(0xFFE9E6D6)
private val MintGreen = Color(0xFFB7E2C3)
private val OliveDark = Color(0xFF4A5126)
private val OliveLight = Color(0xFF7E8642)
private val RedBadge = Color(0xFFE2453A)

/* ---------------- Mock 数据 ---------------- */

private data class QuickPick(
    val title: String,
    val subtitle: String,
    val colors: List<Color>,
    val accent: Color
)

private data class TrackItem(
    val badge: String,
    val title: String,
    val subtitle: String,
    val colors: List<Color>
)

private val mockQuickPicks = listOf(
    QuickPick(
        title = "Jind Mahi (Rem...",
        subtitle = "Mastane, Raaginder,...",
        colors = listOf(Color(0xFFE9C368), Color(0xFFB8823A)),
        accent = Color(0xFF7A5A2A)
    ),
    QuickPick(
        title = "Zikar",
        subtitle = "Rito Riba, Saaheal",
        colors = listOf(Color(0xFFD9493F), Color(0xFF7C1F26)),
        accent = Color(0xFFF3C9A0)
    ),
    QuickPick(
        title = "Mangda W...",
        subtitle = "Talwinder, Kid...",
        colors = listOf(Color(0xFF2F4A3A), Color(0xFF12221A)),
        accent = Color(0xFFCFE0C4)
    )
)

private val mockTracks = listOf(
    TrackItem(
        badge = "ATTACH",
        title = "Attach",
        subtitle = "Sidhu Moose Wala, Steel Bangl...",
        colors = listOf(Color(0xFF3A3A30), Color(0xFF1A1A14))
    )
)

/* ---------------- 页面 ---------------- */

@Composable
fun PixelMusicScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item { Spacer(Modifier.height(12.dp)) }
            item { TopBar() }
            item { Spacer(Modifier.height(20.dp)) }
            item { GreetingRow() }
            item { Spacer(Modifier.height(24.dp)) }
            item { QuickPicksHeader() }
            item { Spacer(Modifier.height(14.dp)) }
            item { QuickPicksRow() }
            item { Spacer(Modifier.height(32.dp)) }
            item { YourMixSection() }
            item { Spacer(Modifier.height(26.dp)) }
            item { DailyMixCard() }
            item { Spacer(Modifier.height(18.dp)) }
            items(mockTracks) { track -> TrackRow(track) }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

/* ---------------- 顶部栏 ---------------- */

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(PillFill)
                .border(1.dp, PillStroke, RoundedCornerShape(50))
                .padding(start = 4.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF2C2C20)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(14.dp)) {
                    val path = Path().apply {
                        moveTo(0f, size.height * 0.68f)
                        cubicTo(
                            size.width * 0.25f, size.height * 0.05f,
                            size.width * 0.62f, size.height * 0.92f,
                            size.width, size.height * 0.32f
                        )
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFFD9E8A6),
                        style = Stroke(width = size.width * 0.18f, cap = StrokeCap.Round)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "PixelMusic",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = InkBlack
            )
        }

        Spacer(Modifier.weight(1f))

        DarkCircleButton {
            CloudGlyph(
                tint = Color(0xFFEDEBDC),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        DarkCircleButton {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                tint = Color(0xFFEDEBDC),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun DarkCircleButton(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(DarkCircle),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun CloudGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(tint, radius = w * 0.20f, center = Offset(w * 0.30f, h * 0.54f))
        drawCircle(tint, radius = w * 0.26f, center = Offset(w * 0.52f, h * 0.44f))
        drawCircle(tint, radius = w * 0.19f, center = Offset(w * 0.75f, h * 0.55f))
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.50f),
            size = Size(w * 0.74f, h * 0.30f),
            cornerRadius = CornerRadius(h * 0.15f, h * 0.15f)
        )
    }
}

/* ---------------- 问候语 ---------------- */

@Composable
private fun GreetingRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Glad to see you, Yo! ANSHU.",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = InkBlack,
            letterSpacing = (-0.3).sp
        )
        Spacer(Modifier.width(6.dp))
        Text(text = "🍕", fontSize = 15.sp)
    }
}

/* ---------------- Quick Picks ---------------- */

@Composable
private fun QuickPicksHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Quick Picks",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = InkBlack,
            letterSpacing = (-0.3).sp
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(SoftCircle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowForward,
                contentDescription = "See all",
                tint = InkBlack,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun QuickPicksRow() {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(mockQuickPicks) { pick ->
            QuickPickCard(pick)
        }
    }
}

@Composable
private fun QuickPickCard(pick: QuickPick) {
    Column(modifier = Modifier.width(132.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(pick.colors))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            pick.accent.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.35f, size.height * 0.35f),
                        radius = size.width * 0.75f
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.35f, size.height * 0.35f)
                )
                drawCircle(
                    color = pick.accent.copy(alpha = 0.45f),
                    radius = size.width * 0.28f,
                    center = Offset(size.width * 0.72f, size.height * 0.66f)
                )
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.14f),
                    topLeft = Offset(0f, size.height * 0.72f),
                    size = Size(size.width, size.height * 0.28f),
                    cornerRadius = CornerRadius(0f, 0f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = pick.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = InkBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = pick.subtitle,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/* ---------------- Your Mix ---------------- */

@Composable
private fun YourMixSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Your",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 40.sp,
                letterSpacing = (-1.4).sp,
                color = InkBlack
            )
            Text(
                text = "Mix",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 42.sp,
                letterSpacing = (-1.4).sp,
                color = InkBlack
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Today's Mix for you",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = MutedText
            )
        }
        Box(
            modifier = Modifier
                .size(88.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x332E4A34),
                    spotColor = Color(0x332E4A34)
                )
                .clip(CircleShape)
                .background(MintGreen),
            contentAlignment = Alignment.Center
        ) {
            ShuffleGlyph()
        }
    }
}

@Composable
private fun ShuffleGlyph() {
    Canvas(modifier = Modifier.size(28.dp)) {
        val w = size.width
        val h = size.height
        val sw = w * 0.085f
        val color = InkBlack

        val startA = Offset(w * 0.10f, h * 0.28f)
        val endA = Offset(w * 0.86f, h * 0.72f)
        val startB = Offset(w * 0.10f, h * 0.72f)
        val endB = Offset(w * 0.86f, h * 0.28f)

        drawLine(color, startA, endA, sw, StrokeCap.Round)
        drawLine(color, startB, endB, sw, StrokeCap.Round)

        drawArrowHead(endA, endA - startA, w * 0.24f, color, sw)
        drawArrowHead(endB, endB - startB, w * 0.24f, color, sw)
    }
}

private fun DrawScope.drawArrowHead(
    tip: Offset,
    direction: Offset,
    headSize: Float,
    color: Color,
    strokeWidth: Float
) {
    val len = direction.getDistance()
    if (len == 0f) return
    val dir = direction / len
    val perp = Offset(-dir.y, dir.x)
    val base = tip - dir * headSize
    drawLine(color, tip, base + perp * headSize * 0.55f, strokeWidth, StrokeCap.Round)
    drawLine(color, tip, base - perp * headSize * 0.55f, strokeWidth, StrokeCap.Round)
}

/* ---------------- Daily Mix ---------------- */

@Composable
private fun DailyMixCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(104.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(OliveDark, OliveLight)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp)
        ) {
            Text(
                text = "DAILY MIX",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Based on History",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.88f)
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
                .size(width = 78.dp, height = 54.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFE4EBD2))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.16f, h * 0.38f),
                    size = Size(w * 0.34f, h * 0.20f),
                    cornerRadius = CornerRadius(h * 0.08f, h * 0.08f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.08f, h * 0.55f),
                    size = Size(w * 0.56f, h * 0.24f),
                    cornerRadius = CornerRadius(h * 0.10f, h * 0.10f)
                )
                drawCircle(
                    color = Color(0xFF4E5830),
                    radius = h * 0.08f,
                    center = Offset(w * 0.22f, h * 0.82f)
                )
                drawCircle(
                    color = Color(0xFF4E5830),
                    radius = h * 0.08f,
                    center = Offset(w * 0.50f, h * 0.82f)
                )
                drawRoundRect(
                    color = Color(0xFF3F4822),
                    topLeft = Offset(w * 0.72f, h * 0.34f),
                    size = Size(w * 0.18f, h * 0.52f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawCircle(
                    color = Color(0xFFE4EBD2),
                    radius = h * 0.10f,
                    center = Offset(w * 0.81f, h * 0.28f)
                )
            }
        }
    }
}

/* ---------------- 曲目行 ---------------- */

@Composable
private fun TrackRow(track: TrackItem) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(RedBadge)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = track.badge,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                color = Color.White
            )
        }
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(track.colors))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f),
                        radius = size.width * 0.30f,
                        center = Offset(size.width * 0.50f, size.height * 0.42f)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = track.subtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = MutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SoftCircle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More",
                    tint = InkBlack,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/* ---------------- Preview ---------------- */

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PixelMusicPreview() {
    MaterialTheme {
        PixelMusicScreen()
    }
}
```

关键还原细节：
1. 顶部品牌胶囊采用 50% 圆角 + 1dp 浅描边，右侧两个深色圆形按钮中的云朵图标用 Canvas 由三个圆 + 一个圆角矩形拼合绘制，规避对 icons-extended 的依赖，保证单文件可编译。
2. Quick Picks 使用 LazyRow + 132dp 定宽卡片 + 18dp 圆角，图片位用「原图主色线性渐变 + 径向高光 + 底部暗角」三层叠加模拟原图色调层次，右侧第三张卡片自然溢出裁切，还原设计图边缘效果。
3. Your Mix 区域用 42sp/40sp 行高、-1.4sp 字距的紧排粗体，薄荷绿 88dp 圆形按钮叠加同色系柔和阴影；其中 shuffle 图标用两条交叉线加自定义方向向量箭头绘制，保证形状与设计一致。