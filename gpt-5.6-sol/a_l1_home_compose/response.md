```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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

private val ScreenCream = Color(0xFFFBF8EF)
private val Ink = Color(0xFF211F1A)
private val MutedInk = Color(0xFF69665E)
private val PaleYellow = Color(0xFFF7E9B5)
private val SoftGreen = Color(0xFFB6E4C5)

private data class MixPick(
    val title: String,
    val subtitle: String,
    val artwork: List<Color>,
    val style: Int
)

private val mockPicks = listOf(
    MixPick(
        "Jind Mahi (Rem...",
        "Mastane, Raaginder,...",
        listOf(Color(0xFFD8A66D), Color(0xFF697543), Color(0xFFB87837)),
        0
    ),
    MixPick(
        "Zikar",
        "Rito Riba, Saaheal",
        listOf(Color(0xFFDD2449), Color(0xFFF3C45A), Color(0xFF26231D)),
        1
    ),
    MixPick(
        "Mangda W...",
        "Talwiinder, K...",
        listOf(Color(0xFF202B32), Color(0xFF706451), Color(0xFF15191B)),
        2
    )
)

@Composable
fun PixelMusicScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(5.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PaleYellow)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelMark()
                Spacer(Modifier.width(8.dp))
                Text("PixelMusic", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
            }

            Spacer(Modifier.weight(1f))
            RoundIconButton { Icon(Icons.Filled.Cloud, null, tint = Ink, modifier = Modifier.size(19.dp)) }
            Spacer(Modifier.width(8.dp))
            RoundIconButton { Icon(Icons.Filled.Settings, null, tint = Ink, modifier = Modifier.size(19.dp)) }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "Glad to see you, Yo! ANSHU. 🍕",
            color = Ink,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )

        Spacer(Modifier.height(17.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quick Picks", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(width = 49.dp, height = 32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFECE9E0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.ArrowForward, null, tint = Color(0xFF6C695F), modifier = Modifier.size(17.dp))
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            mockPicks.forEach { pick -> PickItem(pick) }
        }

        Spacer(Modifier.height(28.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(94.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Your\nMix",
                    color = Color(0xFF171612),
                    fontSize = 31.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(Modifier.height(5.dp))
                Text("Today's Mix for you", color = MutedInk, fontSize = 13.sp)
            }

            Box(
                modifier = Modifier
                    .padding(end = 21.dp)
                    .size(76.dp)
                    .shadow(8.dp, CircleShape, ambientColor = Color(0x334B8D65))
                    .clip(CircleShape)
                    .background(SoftGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Shuffle, null, tint = Color(0xFF183A2A), modifier = Modifier.size(28.dp))
            }
        }

        Spacer(Modifier.height(28.dp))
        DailyMixCard()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun RoundIconButton(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(35.dp)
            .clip(CircleShape)
            .background(PaleYellow),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun PickItem(pick: MixPick) {
    Column(modifier = Modifier.width(116.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(19.dp))
        ) {
            Artwork(pick)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            pick.title,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            pick.subtitle,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = MutedInk,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
private fun Artwork(pick: MixPick) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(pick.artwork))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            when (pick.style) {
                0 -> {
                    drawCircle(Color(0xFFE9C68E), radius = size.width * 0.33f, center = Offset(size.width * 0.76f, size.height * 0.24f))
                    drawRect(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0x8862452E))),
                        topLeft = Offset(0f, size.height * 0.55f),
                        size = Size(size.width, size.height * 0.45f)
                    )
                    repeat(9) { i ->
                        val x = size.width * (0.06f + i * 0.12f)
                        drawLine(Color(0xFF8A7041), Offset(x, size.height * 0.73f), Offset(x + size.width * 0.03f, size.height), strokeWidth = 2f)
                    }
                    drawOval(Color(0xFF8F5A3B), topLeft = Offset(size.width * 0.24f, size.height * 0.45f), size = Size(size.width * 0.27f, size.height * 0.43f))
                    drawCircle(Color(0xFFB88765), size.width * 0.07f, Offset(size.width * 0.37f, size.height * 0.44f))
                    drawOval(Color(0xFFB88765), topLeft = Offset(size.width * 0.29f, size.height * 0.51f), size = Size(size.width * 0.2f, size.height * 0.34f))
                }
                1 -> {
                    drawRoundRect(Color(0xFFE8D39A), topLeft = Offset(size.width * 0.04f, size.height * 0.08f), size = Size(size.width * 0.92f, size.height * 0.84f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f), style = Stroke(width = 4f))
                    drawRect(Color(0xFF28231D), topLeft = Offset(size.width * 0.07f, size.height * 0.62f), size = Size(size.width * 0.3f, size.height * 0.23f))
                    drawCircle(Color(0xFFD9B591), size.width * 0.105f, Offset(size.width * 0.68f, size.height * 0.36f))
                    val figure = Path().apply {
                        moveTo(size.width * 0.57f, size.height * 0.49f)
                        lineTo(size.width * 0.77f, size.height * 0.46f)
                        lineTo(size.width * 0.9f, size.height * 0.86f)
                        lineTo(size.width * 0.45f, size.height * 0.84f)
                        close()
                    }
                    drawPath(figure, Color(0xFF17221C))
                    drawLine(Color(0xFFB2243F), Offset(size.width * 0.16f, size.height * 0.2f), Offset(size.width * 0.82f, size.height * 0.2f), 3f)
                }
                else -> {
                    drawCircle(Color(0xFFB39B7C), size.width * 0.3f, Offset(size.width * 0.59f, size.height * 0.42f))
                    drawOval(Color(0xFF16191A), topLeft = Offset(size.width * 0.29f, size.height * 0.2f), size = Size(size.width * 0.6f, size.height * 0.7f))
                    drawOval(Color(0xFFB99F7F), topLeft = Offset(size.width * 0.48f, size.height * 0.32f), size = Size(size.width * 0.31f, size.height * 0.43f))
                    drawCircle(Color(0xFF16191A), size.width * 0.035f, Offset(size.width * 0.59f, size.height * 0.48f))
                    drawCircle(Color(0xFF16191A), size.width * 0.035f, Offset(size.width * 0.7f, size.height * 0.48f))
                    drawLine(Color(0xFF665343), Offset(size.width * 0.62f, size.height * 0.62f), Offset(size.width * 0.7f, size.height * 0.62f), 2f)
                }
            }
        }
        if (pick.style == 0) {
            Text("今世", modifier = Modifier.align(Alignment.TopEnd).padding(7.dp), fontSize = 7.sp, color = Color(0xFF693F28))
        }
    }
}

@Composable
private fun DailyMixCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp, bottomStart = 20.dp, bottomEnd = 20.dp))
            .background(Color(0xFFF0EEE6))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .background(Brush.horizontalGradient(listOf(Color(0xFF766810), Color(0xFF335D48))))
                .padding(horizontal = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("DAILY MIX", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("Based on History", fontSize = 12.sp, color = Color(0xFFE6E2CE))
            }
            Spacer(Modifier.weight(1f))
            MixAvatars()
        }

        Row(
            modifier = Modifier
                .padding(horizontal = 7.dp, vertical = 8.dp)
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF8F6EF))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFD85E45), Color(0xFF21211E)))),
                contentAlignment = Alignment.Center
            ) {
                Text("ATTACH", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Color.White)
                Icon(Icons.Filled.MusicNote, null, tint = Color.White, modifier = Modifier.align(Alignment.BottomCenter).size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Attach", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("Sidhu Moose Wala, Steel Bangl...", fontSize = 12.sp, color = MutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(
                modifier = Modifier
                    .size(29.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0EEE7)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MoreVert, null, tint = Color(0xFF4C4941), modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
private fun MixAvatars() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .padding(start = if (index == 0) 0.dp else (-8).dp)
                    .size(29.dp)
                    .clip(CircleShape)
                    .background(listOf(Color(0xFFE7D8C5), Color(0xFFE9E6D9), Color(0xFFD8D9C8))[index]),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(Color(0xFF33312A), radius = size.width * 0.18f, center = Offset(size.width * 0.5f, size.height * 0.38f))
                    drawOval(Color(0xFF33312A), topLeft = Offset(size.width * 0.22f, size.height * 0.55f), size = Size(size.width * 0.56f, size.height * 0.4f))
                }
            }
        }
    }
}

@Composable
private fun PixelMark() {
    Canvas(Modifier.size(18.dp)) {
        drawCircle(Color(0xFF6D641E), radius = size.minDimension * 0.47f)
        drawCircle(PaleYellow, radius = size.minDimension * 0.29f)
        drawLine(Color(0xFF6D641E), Offset(size.width * 0.35f, size.height * 0.3f), Offset(size.width * 0.67f, size.height * 0.7f), 2f, cap = StrokeCap.Round)
        drawLine(Color(0xFF6D641E), Offset(size.width * 0.66f, size.height * 0.25f), Offset(size.width * 0.33f, size.height * 0.75f), 2f, cap = StrokeCap.Round)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PixelMusicScreenPreview() {
    MaterialTheme {
        Surface(color = ScreenCream) {
            PixelMusicScreen()
        }
    }
}
```

1. 页面采用暖白底色、紧凑边距和横向可滚动的 Quick Picks，结构对应截图中的顶部栏、推荐区、Your Mix 和 Daily Mix。
2. 专辑封面、头像拼贴及 PixelMusic 标记用 Canvas 绘制，避免依赖外部图片资源。
3. 主内容使用纵向滚动容器，并通过系统栏预览展示页面安全区。