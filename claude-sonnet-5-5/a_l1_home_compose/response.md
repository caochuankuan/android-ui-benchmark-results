```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* ---------------------------------- 色板 ---------------------------------- */

private val Cream = Color(0xFFF6F2E7)
private val CreamDeep = Color(0xFFEDE8DA)
private val Ink = Color(0xFF12150C)
private val InkSoft = Color(0xFF1B1F12)
private val Lime = Color(0xFFC9F24B)
private val Muted = Color(0xFF8C8B80)
private val Mint = Color(0xFFA9E3C0)

/* --------------------------------- Mock 数据 -------------------------------- */

private data class QuickPick(
    val title: String,
    val artist: String,
    val artwork: Int
)

private data class Track(
    val title: String,
    val artist: String,
    val artwork: Int
)

private val quickPicks = listOf(
    QuickPick("जिन्द मही (Remix)", "Mastane, Raaginder, Ikky", 0),
    QuickPick("Zikar", "Rito Riba, Saaheal", 1),
    QuickPick("Mangda W", "Talwiinder, Kidd", 2),
    QuickPick("Attach", "Sidhu Moose Wala, Steel Banglez", 3)
)

private val tracks = listOf(
    Track("Attach", "Sidhu Moose Wala, Steel Banglez", 3),
    Track("Zikar", "Rito Riba, Saaheal", 1),
    Track("Jind Mahi", "Mastane, Raaginder, Ikky", 0),
    Track("Mangda", "Talwiinder, Kidd", 2)
)

/* -------------------------------- 主页面入口 -------------------------------- */

@Composable
fun PixelMusicScreen() {
    Scaffold(containerColor = Cream) { inner ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream),
            contentPadding = PaddingValues(
                top = inner.calculateTopPadding() + 8.dp,
                bottom = inner.calculateBottomPadding() + 28.dp
            )
        ) {
            item { TopBar(modifier = Modifier.padding(horizontal = 16.dp)) }

            item {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Glad to see you, Yo! ANSHU. \uD83C\uDF55",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    fontSize = 21.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    letterSpacing = (-0.4).sp
                )
            }

            item { QuickPicksHeader() }

            item { QuickPicksRow() }

            item { YourMixBlock() }

            item { DailyMixSection() }

            items(tracks) { track ->
                TrackRow(track = track, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}

/* --------------------------------- 顶部栏 --------------------------------- */

@Composable
private fun TopBar(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(InkSoft),
            contentAlignment = Alignment.Center
        ) {
            MaskLogo(Modifier.size(19.dp))
        }

        Spacer(Modifier.width(9.dp))

        Text(
            text = "PixelMusic",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            letterSpacing = (-0.3).sp
        )

        Spacer(Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(38.dp)
                .shadow(6.dp, CircleShape, spotColor = Color(0x22000000))
                .clip(CircleShape)
                .background(Color(0xFFEFEBDE)),
            contentAlignment = Alignment.Center
        ) {
            CloudGlyph(Modifier.size(19.dp), Ink)
        }

        Spacer(Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(InkSoft),
            contentAlignment = Alignment.Center
        ) {
            SunGlyph(modifier = Modifier.size(19.dp), color = Color(0xFFE9F7B4))
        }
    }
}

/* ------------------------------ Quick Picks 区 ----------------------------- */

@Composable
private fun QuickPicksHeader() {
    Spacer(Modifier.height(24.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Quick Picks",
            modifier = Modifier.weight(1f),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            letterSpacing = (-0.3).sp
        )

        Box(
            modifier = Modifier
                .width(46.dp)
                .height(30.dp)
                .shadow(6.dp, RoundedCornerShape(50), spotColor = Color(0x33000000))
                .clip(RoundedCornerShape(50))
                .background(CreamDeep),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = Ink,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun QuickPicksRow() {
    Spacer(Modifier.height(14.dp))
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(quickPicks) { pick ->
            Column(modifier = Modifier.width(106.dp)) {
                Box(
                    modifier = Modifier
                        .size(106.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Artwork(style = pick.artwork)
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = pick.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = pick.artist,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = Muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/* -------------------------------- Your Mix -------------------------------- */

@Composable
private fun YourMixBlock() {
    Spacer(Modifier.height(26.dp))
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
                lineHeight = 40.sp,
                fontWeight = FontWeight.Black,
                color = Ink,
                letterSpacing = (-1.5).sp
            )
            Text(
                text = "Mix",
                fontSize = 42.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Black,
                color = Ink,
                letterSpacing = (-1.5).sp
            )
        }

        Box(
            modifier = Modifier
                .size(92.dp)
                .shadow(14.dp, CircleShape, spotColor = Color(0x22A9E3C0))
                .clip(CircleShape)
                .background(Mint),
            contentAlignment = Alignment.Center
        ) {
            ShuffleGlyph(modifier = Modifier.size(30.dp), color = Ink)
        }
    }
}

/* ------------------------------- Daily Mix 卡 ------------------------------- */

@Composable
private fun DailyMixSection() {
    Spacer(Modifier.height(10.dp))
    Text(
        text = "Today's Mix for you",
        modifier = Modifier.padding(horizontal = 16.dp),
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = Muted
    )

    Spacer(Modifier.height(20.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(88.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    0.0f to Color(0xFF7E7D35),
                    0.45f to Color(0xFF565723),
                    1.0f to Color(0xFF26280F)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0x14FFFFFF),
                radius = size.height * 0.95f,
                center = Offset(size.width * 0.62f, size.height * 1.15f)
            )
            drawCircle(
                color = Color(0x10FFFFFF),
                radius = size.height * 0.6f,
                center = Offset(size.width * 0.18f, -size.height * 0.1f)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 18.dp, end = 104.dp)
        ) {
            Text(
                text = "DAILY MIX",
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFF4F2DC),
                letterSpacing = 1.6.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Based on History",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFCFCEA6)
            )
        }

        DailyMixCollage(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .size(width = 86.dp, height = 62.dp)
        )
    }
}

@Composable
private fun DailyMixCollage(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(width = 46.dp, height = 52.dp)
                .graphicsLayer { rotationZ = 8f }
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFF3F1E3), Color(0xFFCFCDB4))
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(width = 44.dp, height = 50.dp)
                .graphicsLayer { rotationZ = -10f }
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFB3202E), Color(0xFF6D0F18))
                    )
                )
        ) {
            Text(
                text = "v7",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 3.dp),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFDF6E9)
            )
        }
    }
}

/* --------------------------------- 歌曲行 --------------------------------- */

@Composable
private fun TrackRow(track: Track, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp