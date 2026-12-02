```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------- 精确色值 ---------------- */
private val BgCream        = Color(0xFFFDF8E9)
private val PillYellow     = Color(0xFFF6E9C1)
private val ChipGray       = Color(0xFFEAE5D6)
private val InkBlack       = Color(0xFF1B1B1B)
private val SubGray        = Color(0xFF6F6B60)
private val MintGreen      = Color(0xFFB9E4C0)
private val MintInk        = Color(0xFF143D26)
private val MixGreenStart  = Color(0xFF3D6B2A)
private val MixGreenEnd    = Color(0xFF7C9A45)
private val PinkBorder     = Color(0xFFE91E63)
private val CardCream      = Color(0xFFFCF7EA)
private val CardStroke     = Color(0xFFEFE7D2)
private val LogoGreen      = Color(0xFF5B8C3E)

/* ---------------- Mock 数据 ---------------- */
private enum class ArtKind { JIND_MAHI, ZIKAR, MANGDA, ATTACH, EXCUSES }

private data class QuickPick(
    val title: String,
    val subtitle: String,
    val art: ArtKind,
    val highlighted: Boolean = false
)

private data class TrackItem(
    val title: String,
    val subtitle: String,
    val art: ArtKind
)

private val quickPicks = listOf(
    QuickPick("Jind Mahi (Remix)", "Mastane, Raaginder, Deep", ArtKind.JIND_MAHI),
    QuickPick("Zikar", "Rito Riba, Saaheal", ArtKind.ZIKAR, highlighted = true),
    QuickPick("Mangda Wi Pyar", "Talwiinder, Kidd", ArtKind.MANGDA),
    QuickPick("Excuses", "AP Dhillon, Gurinder", ArtKind.EXCUSES)
)

private val trackList = listOf(
    TrackItem("Attach", "Sidhu Moose Wala, Steel Banglez", ArtKind.ATTACH),
    TrackItem("295", "Sidhu Moose Wala, The Kidd", ArtKind.MANGDA),
    TrackItem("Zikar", "Rito Riba, Saaheal", ArtKind.ZIKAR)
)

/* ---------------- 主页面 ---------------- */
@Composable
fun PixelMusicScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            TopBar()
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Glad to see you, Yo! ANSHU. 🍕",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = InkBlack,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(26.dp))
            QuickPicksHeader()
            Spacer(Modifier.height(14.dp))
            QuickPicksRow()
            Spacer(Modifier.height(34.dp))
            YourMixSection()
            Spacer(Modifier.height(26.dp))
            DailyMixCard()
            Spacer(Modifier.height(14.dp))
            trackList.forEach { track ->
                TrackRow(track)
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

/* ---------------- 顶栏 ---------------- */
@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(PillYellow)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = "logo",
                tint = LogoGreen,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "PixelMusic",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = InkBlack
            )
        }
        Spacer(Modifier.weight(1f))
        CircleIconButton(Icons.Rounded.Cloud, "cloud")
        Spacer(Modifier.width(10.dp))
        CircleIconButton(Icons.Rounded.Settings, "settings")
    }
}

@Composable
private fun CircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(PillYellow),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = InkBlack,
            modifier = Modifier.size(19.dp)
        )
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
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = InkBlack
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ChipGray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowForward,
                contentDescription = "more",
                tint = InkBlack,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun QuickPicksRow() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(quickPicks) { pick ->
            Column(modifier = Modifier.width(122.dp)) {
                Box(
                    modifier = Modifier
                        .size(122.dp)
                        .then(
                            if (pick.highlighted) Modifier
                                .border(3.dp, PinkBorder, RoundedCornerShape(16.dp))
                                .padding(4.dp)
                            else Modifier
                        )
                ) {
                    AlbumArt(
                        kind = pick.art,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(if (pick.highlighted) 11.dp else 14.dp))
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = pick.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = pick.subtitle,
                    fontSize = 12.sp,
                    color = SubGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/* ---------------- Your Mix ---------------- */
@Composable
private fun YourMixSection() {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Your",
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
                Text(
                    text = "Mix",
                    fontSize = 34.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            }
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(MintGreen),
                contentAlignment = Alignment.Center
            ) {
                DiagonalArrowsIcon(modifier = Modifier.size(30.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Today's Mix for you",
            fontSize = 13.sp,
            color = SubGray
        )
    }
}

/** 自定义 ⤢ 双向对角箭头（Canvas 绘制） */
@Composable
private fun DiagonalArrowsIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.6.dp.toPx()
        val a = Offset(w * 0.28f, h * 0.72f)
        val b = Offset(w * 0.72f, h * 0.28f)
        drawLine(MintInk, a, b, strokeWidth = stroke)
        val head = w * 0.18f
        // 右上箭头
        val p1 = Path().apply {
            moveTo(b.x - head, b.y)
            lineTo(b.x, b.y)
            lineTo(b.x, b.y + head)
        }
        drawPath(p1, MintInk, style = Stroke(width = stroke))
        // 左下箭头
        val p2 = Path().apply {
            moveTo(a.x + head, a.y)
            lineTo(a.x, a.y)
            lineTo(a.x, a.y - head)
        }
        drawPath(p2, MintInk, style = Stroke(width = stroke))
    }
}

/* ---------------- Daily Mix 卡片 ---------------- */
@Composable
private fun DailyMixCard() {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(listOf(MixGreenStart, MixGreenEnd))
            )
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp)
        ) {
            Text(
                text = "DAILY MIX",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = Color.White
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Based on History",
                fontSize = 12.sp,
                color = Color(0xFFE9F1DA)
            )
        }
        // 右侧重叠小封面
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp)
                .width(86.dp)
                .height(48.dp)
        ) {
            MiniCover(
                brush = Brush.linearGradient(listOf(Color(0xFFF3F0E8), Color(0xFFD8D2C4))),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .rotate(-8f)
            )
            MiniCover(
                brush = Brush.linearGradient(listOf(Color(0xFFEDEDED), Color(0xFFB9BDC2))),
                modifier = Modifier
                    .align(Alignment.Center)
                    .rotate(3f)
            )
            MiniCover(
                brush = Brush.linearGradient(listOf(Color(0xFFF6EFE2), Color(0xFFC9B9A0))),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .rotate(9f)
            )
        }
    }
}

@Composable
private fun MiniCover(brush: Brush, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.5.dp, Color.White, RoundedCornerShape(8.dp))
            .background(brush)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFFB3261E),
                radius = size.minDimension * 0.14f,
                center = Offset(size.width * 0.3f, size.height * 0.32f)
            )
            drawRect(
                color = Color(0xFF2B2B2B),
                topLeft = Offset(size.width * 0.42f, size.height * 0.5f),
                size = androidx.compose.ui.geometry.Size(
                    size.width * 0.2f, size.height * 0.34f
                )
            )
        }
    }
}

/* ---------------- 歌曲列表行 ---------------- */
@Composable
private fun TrackRow(track: TrackItem) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardCream)
            .border(1.dp, CardStroke, RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArt(
            kind = track.art,
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(9.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = InkBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = track.subtitle,
                fontSize = 12.sp,
                color = SubGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(ChipGray),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "menu",
                tint = InkBlack,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

/* ---------------- 封面占位（Canvas / 渐变） ---------------- */
@Composable
private fun AlbumArt(kind: ArtKind, modifier: Modifier = Modifier) {
    when (kind) {
        ArtKind.JIND_MAHI -> Canvas(modifier.background(Color(0xFFD9A94F))) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color(0xFFEAD2A0),
                    0.42f to Color(0xFFD9A94F),
                    1f to Color(0xFF7A4E22)
                )
            )
            drawCircle(
                color = Color(0xFFF6E7BC),
                radius = size.minDimension * 0.12f,
                center = Offset(size.width * 0.78f, size.height * 0.16f)
            )
            // 人物剪影
            val body = Path().apply {
                moveTo(size.width * 0.30f, size.height * 0.95f)
                lineTo(size.width * 0.42f, size.height * 0.48f)
                lineTo(size.width * 0.58f, size.height * 0.48f)
                lineTo(size.width * 0.68f, size.height * 0.95f)
                close()
            }
            drawPath(body, Color(0xFF6B4423))
            drawCircle(
                color = Color(0xFF5A3A1E),
                radius = size.minDimension * 0.09f,
                center = Offset(size.width * 0.5f, size.height * 0.42f)
            )
        }
        ArtKind.ZIKAR -> Canvas(modifier.background(Color(0xFFE86A8A))) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFF7D9DE), Color(0xFFE86A8A), Color(0xFFC23B5E))
                )
            )
            // 海报红色笔触
            drawRect(
                color = Color(0xFFD0173F),
                topLeft = Offset(size.width * 0.18f, size.height * 0.12f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.64f, size.height * 0.14f)
            )
            // 坐姿人物
            drawRect(
                color = Color(0xFF241C20),
                topLeft = Offset(size.width * 0.40f, size.height * 0.42f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.26f, size.height * 0.40f)
            )
            drawCircle(
                color = Color(0xFF241C20),
                radius = size.minDimension * 0.09f,
                center = Offset(size.width * 0.53f, size.height * 0.36f)
            )
            drawRect(
                color = Color(0xFF3A2F35),
                topLeft = Offset(size.width * 0.16f, size.height * 0.62f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.22f, size.height * 0.20f)
            )
        }
        ArtKind.MANGDA -> Canvas(modifier.background(Color(0xFF2B2622))) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF4A4038), Color(0xFF241E19), Color(0xFF120E0B))
                )
            )
            // 骷髅面部
            drawCircle(
                color = Color(0xFFC9B8A6),
                radius = size.minDimension * 0.26f,
                center = Offset(size.width * 0.55f, size.height * 0.42f)
            )
            drawCircle(
                color = Color(0xFF171310),
                radius = size.minDimension * 0.07f,
                center = Offset(size.width * 0.46f, size.height * 0.38f)
            )
            drawCircle(
                color = Color(0xFF171310),
                radius = size.minDimension * 0.07f,
                center = Offset(size.width * 0.64f, size.height * 0.38f)
            )
            drawRect(
                color = Color(0xFF171310),
                topLeft = Offset(size.width * 0.47f, size.height * 0.52f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.16f, size.height * 0.05f)
            )
        }
        ArtKind.ATTACH -> Box(modifier.background(Color(0xFFF7F4EC))) {
            Text(
                text = "ATTACH",
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFD32F2F),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp)
            )
            Canvas(Modifier.fillMaxSize()) {
                drawRect(
                    color = Color(0xFF20242B),
                    topLeft = Offset(size.width * 0.24f, size.height * 0.48f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.18f, size.height * 0.42f)
                )
                drawRect(
                    color = Color(0xFF3A4048),
                    topLeft = Offset(size.width * 0.56f, size.height * 0.48f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.18f, size.height * 0.42f)
                )
            }
        }
        ArtKind.EXCUSES -> Canvas(modifier.background(Color(0xFF5A4A6A))) {
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF8A6FA0), Color(0xFF4A3A5A), Color(0xFF241C30))
                )
            )
            drawCircle(
                color = Color(0xFFE8D8F0),
                radius = size.minDimension * 0.16f,
                center = Offset(size.width * 0.5f, size.height * 0.4f)
            )
        }
    }
}

/* ---------------- 预览 ---------------- */
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PixelMusicPreview() {
    PixelMusicScreen()
}
