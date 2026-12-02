我会依据截图建立单文件 Compose 页面，重点还原暖白背景、顶部问候与横向专辑卡、下方 Mix 区域和 Daily Mix 列表；专辑封面用自绘渐变/简化矢量元素模拟，避免依赖外部资源。```kotlin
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
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

private val PageBackground = Color(0xFFFBF9F0)
private val Ink = Color(0xFF1E1C18)
private val MutedInk = Color(0xFF77736B)
private val SoftPill = Color(0xFFECE9DF)
private val MixGreen = Color(0xFFB5E6C7)
private val CoverPalette = listOf(
    listOf(Color(0xFF9D5B32), Color(0xFFE2B66E), Color(0xFF607A3E)),
    listOf(Color(0xFFEBC760), Color(0xFFCF3150), Color(0xFF252B24)),
    listOf(Color(0xFF101517), Color(0xFF59433A), Color(0xFF111820))
)

private data class Pick(
    val title: String,
    val subtitle: String,
    val palette: List<Color>,
    val art: Int
)

private val quickPicks = listOf(
    Pick("Jind Mahi (Rem...", "Mastane, Raaginder,...", CoverPalette[0], 0),
    Pick("Zikar", "Rito Riba, Saahel", CoverPalette[1], 1),
    Pick("Mangda Wa...", "Talwinder, K...", CoverPalette[2], 2)
)

@Composable
fun PixelMusicScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .verticalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 24.dp)
    ) {
        Header()

        Text(
            text = "Glad to see you, Yo! ANSHU. 🍕",
            modifier = Modifier.padding(start = 19.dp, top = 10.dp, end = 16.dp),
            color = Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 19.dp, end = 12.dp, top = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Picks",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                modifier = Modifier.size(width = 50.dp, height = 34.dp),
                shape = CircleShape,
                color = SoftPill
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "More picks",
                        tint = Color(0xFF5D584E),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            quickPicks.forEach { pick ->
                PickCard(pick)
            }
        }

        MixSection()

        DailyMixCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 31.dp)
        )
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 14.dp, top = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFF4E7AE),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(21.dp)) {
                    val brown = Color(0xFF71611D)
                    drawCircle(
                        color = brown,
                        radius = size.minDimension * 0.43f,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(size.width * 0.27f, size.height * 0.32f)
                            lineTo(size.width * 0.69f, size.height * 0.50f)
                            lineTo(size.width * 0.31f, size.height * 0.68f)
                            close()
                        },
                        color = brown
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .height(35.dp)
                .padding(start = 0.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFF8EFC7)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PixelMusic",
                    color = Color(0xFF201E18),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            modifier = Modifier.size(35.dp),
            shape = CircleShape,
            color = Color(0xFFF7EDC8)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val c = Color(0xFF322D20)
                    drawCircle(c, radius = size.width * 0.35f, center = Offset(size.width * 0.48f, size.height * 0.58f))
                    drawRoundRect(
                        color = c,
                        topLeft = Offset(size.width * 0.17f, size.height * 0.52f),
                        size = Size(size.width * 0.66f, size.height * 0.28f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
                    )
                    drawCircle(Color(0xFFF7EDC8), radius = size.width * 0.09f, center = Offset(size.width * 0.34f, size.height * 0.43f))
                }
            }
        }

        Spacer(modifier = Modifier.width(7.dp))

        Surface(
            modifier = Modifier.size(35.dp),
            shape = CircleShape,
            color = Color(0xFFF7EDC8)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color(0xFF29271F),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun PickCard(pick: Pick) {
    Column(modifier = Modifier.width(117.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
        ) {
            CoverArt(palette = pick.palette, art = pick.art)
        }
        Text(
            text = pick.title,
            modifier = Modifier.padding(start = 3.dp, top = 6.dp),
            color = Ink,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = pick.subtitle,
            modifier = Modifier.padding(start = 3.dp, top = 1.dp),
            color = MutedInk,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CoverArt(palette: List<Color>, art: Int) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = palette,
                startY = 0f,
                endY = size.height
            )
        )

        when (art) {
            0 -> {
                drawCircle(
                    color = Color(0xFFFFD890),
                    radius = size.width * 0.15f,
                    center = Offset(size.width * 0.75f, size.height * 0.22f)
                )
                for (i in 0..5) {
                    val x = size.width * (0.08f + i * 0.18f)
                    drawLine(
                        color = Color(0xFF6D8A45),
                        start = Offset(x, size.height * 0.58f),
                        end = Offset(x - size.width * 0.04f, size.height * 0.98f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                drawOval(
                    color = Color(0xFF704C39),
                    topLeft = Offset(size.width * 0.20f, size.height * 0.48f),
                    size = Size(size.width * 0.34f, size.height * 0.38f)
                )
                drawCircle(
                    color = Color(0xFF9C7558),
                    radius = size.width * 0.09f,
                    center = Offset(size.width * 0.35f, size.height * 0.48f)
                )
                drawArc(
                    color = Color(0xFFB8976D),
                    startAngle = 175f,
                    sweepAngle = 190f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.12f, size.height * 0.43f),
                    size = Size(size.width * 0.48f, size.height * 0.45f),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            1 -> {
                drawRoundRect(
                    color = Color(0xFFB5223B),
                    topLeft = Offset(size.width * 0.12f, size.height * 0.10f),
                    size = Size(size.width * 0.78f, size.height * 0.30f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFF161A18),
                    radius = size.width * 0.11f,
                    center = Offset(size.width * 0.57f, size.height * 0.49f)
                )
                drawOval(
                    color = Color(0xFF171A18),
                    topLeft = Offset(size.width * 0.34f, size.height * 0.55f),
                    size = Size(size.width * 0.54f, size.height * 0.32f)
                )
                drawRect(
                    color = Color(0xFF242320),
                    topLeft = Offset(size.width * 0.10f, size.height * 0.56f),
                    size = Size(size.width * 0.23f, size.height * 0.27f)
                )
                drawCircle(
                    color = Color(0xFFE8D18B),
                    radius = size.width * 0.025f,
                    center = Offset(size.width * 0.19f, size.height * 0.65f)
                )
                drawCircle(
                    color = Color(0xFFE8D18B),
                    radius = size.width * 0.025f,
                    center = Offset(size.width * 0.26f, size.height * 0.65f)
                )
            }

            else -> {
                drawCircle(
                    color = Color(0xFF171515),
                    radius = size.width * 0.35f,
                    center = Offset(size.width * 0.60f, size.height * 0.50f)
                )
                drawOval(
                    color = Color(0xFFB8A58E),
                    topLeft = Offset(size.width * 0.43f, size.height * 0.29f),
                    size = Size(size.width * 0.42f, size.height * 0.51f)
                )
                drawOval(
                    color = Color(0xFF151719),
                    topLeft = Offset(size.width * 0.35f, size.height * 0.21f),
                    size = Size(size.width * 0.55f, size.height * 0.23f)
                )
                drawLine(
                    color = Color(0xFF41352E),
                    start = Offset(size.width * 0.50f, size.height * 0.50f),
                    end = Offset(size.width * 0.74f, size.height * 0.49f),
                    strokeWidth = 3.dp.toPx()
                )
                drawLine(
                    color = Color(0xFF41352E),
                    start = Offset(size.width * 0.60f, size.height * 0.70f),
                    end = Offset(size.width * 0.78f, size.height * 0.70f),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
    }
}

@Composable
private fun MixSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 26.dp, end = 21.dp, top = 30.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Your\nMix",
                color = Color(0xFF161512),
                fontSize = 31.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Today's Mix for you",
                modifier = Modifier.padding(start = 5.dp, top = 5.dp),
                color = MutedInk,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            modifier = Modifier.size(76.dp),
            shape = CircleShape,
            color = MixGreen,
            shadowElevation = 3.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle mix",
                    tint = Color(0xFF10271D),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyMixCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 23.dp, topEnd = 23.dp))
            .background(Color(0xFFF1EFE7))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF71630B), Color(0xFF315F49))
                    )
                )
                .padding(start = 17.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DAILY MIX",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Based on History",
                    color = Color(0xFFE8E2C9),
                    fontSize = 12.sp
                )
            }
            MixArtwork()
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 9.dp, top = 8.dp, bottom = 8.dp)
                .height(55.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF8F6EF))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrackThumbnail()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp)
            ) {
                Text(
                    text = "Attach",
                    color = Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Sidhu Moose Wala, Steel Bangl...",
                    color = MutedInk,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier.size(29.dp),
                shape = CircleShape,
                color = Color(0xFFF0EEE7)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Track options",
                        tint = Color(0xFF48453D),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MixArtwork() {
    Row(
        modifier = Modifier.width(83.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .padding(start = if (index == 0) 0.dp else (-8).dp)
                    .size(width = 31.dp, height = 33.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                listOf(Color(0xFFF5E8D1), Color(0xFF4C3530)),
                                listOf(Color(0xFFE9D6C4), Color(0xFF313738)),
                                listOf(Color(0xFFF6EBD5), Color(0xFF202828))
                            )[index]
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFF302923),
                        radius = size.width * 0.16f,
                        center = Offset(size.width * 0.5f, size.height * 0.32f)
                    )
                    drawOval(
                        color = Color(0xFF262B28),
                        topLeft = Offset(size.width * 0.25f, size.height * 0.48f),
                        size = Size(size.width * 0.5f, size.height * 0.45f)
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackThumbnail() {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE7D9C8), Color(0xFF372D27))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(Color(0xFFBB3429), topLeft = Offset(0f, 0f), size = Size(size.width, size.height * 0.20f))
            drawCircle(
                color = Color(0xFF171817),
                radius = size.width * 0.15f,
                center = Offset(size.width * 0.50f, size.height * 0.49f)
            )
            drawOval(
                color = Color(0xFF171817),
                topLeft = Offset(size.width * 0.27f, size.height * 0.58f),
                size = Size(size.width * 0.46f, size.height * 0.35f)
            )
            drawLine(
                color = Color(0xFFEEDFC6),
                start = Offset(size.width * 0.1f, size.height * 0.30f),
                end = Offset(size.width * 0.9f, size.height * 0.30f),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PixelMusicPreview() {
    PixelMusicScreen()
}
```

关键还原细节：
1. 使用暖白底色、淡黄色胶囊和圆形操作按钮，对应截图顶部品牌栏与系统整体色调。
2. Quick Picks 采用横向滚动专辑卡，封面用 Canvas 绘制近似色块和人物剪影，保持卡片比例与圆角。
3. 还原 “Your Mix” 的大字排版、薄荷绿随机播放按钮，以及绿橄榄渐变的 Daily Mix 标题栏与曲目行。