```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val CanvasBackground = Color(0xFFFFFDF8)
private val PrimaryText = Color(0xFF10100F)
private val SecondaryText = Color(0xFF7C7B77)
private val PaleYellow = Color(0xFFFFF4BF)
private val OliveGreen = Color(0xFF405B24)
private val MintGreen = Color(0xFFBEF0CE)
private val BorderColor = Color(0xFFE9E7DF)

private data class QuickPick(
    val title: String,
    val subtitle: String,
    val palette: List<Color>,
    val portraitSide: Boolean = false,
    val selected: Boolean = false
)

private val quickPicks = listOf(
    QuickPick(
        title = "Jind Mahi (Rem...",
        subtitle = "Mastane, Raaginder...",
        palette = listOf(
            Color(0xFF8E552D),
            Color(0xFFD4A347),
            Color(0xFFE5C378),
            Color(0xFF6F492B)
        ),
        portraitSide = true
    ),
    QuickPick(
        title = "Zikar",
        subtitle = "Rito Ribba, Saah...",
        palette = listOf(
            Color(0xFFFFE7AE),
            Color(0xFFF1B8A4),
            Color(0xFF262626),
            Color(0xFFB93654)
        ),
        selected = true
    ),
    QuickPick(
        title = "Mangda W...",
        subtitle = "Talwinder, Kid...",
        palette = listOf(
            Color(0xFF101010),
            Color(0xFF56413B),
            Color(0xFFD4B08A),
            Color(0xFF222222)
        ),
        portraitSide = true
    )
)

@Composable
fun PixelMusicScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = CanvasBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .padding(top = 10.dp, bottom = 12.dp)
        ) {
            TopBar()
            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item {
                    Greeting()
                    Spacer(modifier = Modifier.height(18.dp))
                    QuickPicksSection()
                    Spacer(modifier = Modifier.height(23.dp))
                    YourMixSection()
                    Spacer(modifier = Modifier.height(24.dp))
                    DailyMixCard()
                }
            }
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(PaleYellow)
                .padding(start = 11.dp, end = 13.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PixelLogo()
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "PixelMusic",
                color = PrimaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.25).sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(PaleYellow)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Cloud,
                contentDescription = "云同步",
                modifier = Modifier.size(19.dp),
                tint = PrimaryText
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(PaleYellow)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "设置",
                modifier = Modifier.size(19.dp),
                tint = PrimaryText
            )
        }
    }
}

@Composable
private fun PixelLogo() {
    Canvas(modifier = Modifier.size(18.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.05f)
            lineTo(size.width * 0.52f, size.height * 0.02f)
            lineTo(size.width * 0.45f, size.height * 0.33f)
            lineTo(size.width * 0.74f, size.height * 0.12f)
            lineTo(size.width * 0.66f, size.height * 0.42f)
            lineTo(size.width * 0.92f, size.height * 0.26f)
            lineTo(size.width * 0.82f, size.height * 0.83f)
            lineTo(size.width * 0.51f, size.height * 0.98f)
            lineTo(size.width * 0.43f, size.height * 0.62f)
            lineTo(size.width * 0.12f, size.height * 0.88f)
            close()
        }
        drawPath(
            path = path,
            color = Color(0xFF725A1A)
        )
        drawCircle(
            color = Color(0xFFFFF4BF),
            radius = size.minDimension * 0.13f,
            center = Offset(size.width * 0.38f, size.height * 0.48f)
        )
        drawCircle(
            color = Color(0xFFFFF4BF),
            radius = size.minDimension * 0.10f,
            center = Offset(size.width * 0.70f, size.height * 0.49f)
        )
    }
}

@Composable
private fun Greeting() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Glad to see you, Yo! ANSHU.",
            modifier = Modifier.weight(1f),
            color = PrimaryText,
            fontSize = 19.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.35).sp
        )
        Text(
            text = "🍕",
            fontSize = 21.sp
        )
    }
}

@Composable
private fun QuickPicksSection() {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Picks",
                modifier = Modifier.weight(1f),
                color = PrimaryText,
                fontSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp
            )
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 37.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE8E8E6))
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowForward,
                    contentDescription = "查看全部",
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFF66645F)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(end = 18.dp)
        ) {
            items(quickPicks) { pick ->
                Column(modifier = Modifier.width(120.dp)) {
                    AlbumArtwork(
                        pick = pick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = pick.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = PrimaryText,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.1).sp
                    )
                    Text(
                        text = pick.subtitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = SecondaryText,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumArtwork(
    pick: QuickPick,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp, bottomStart = 15.dp, bottomEnd = 15.dp))
            .background(
                Brush.verticalGradient(pick.palette)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (pick.portraitSide) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFFEBC78B).copy(alpha = 0.58f),
                            Color(0xFF7D4828).copy(alpha = 0.18f)
                        )
                    )
                )
                drawCircle(
                    color = Color(0xFFF2C98D),
                    radius = size.width * 0.19f,
                    center = Offset(size.width * 0.30f, size.height * 0.36f)
                )
                drawPath(
                    path = Path().apply {
                        moveTo(size.width * 0.08f, size.height)
                        cubicTo(
                            size.width * 0.14f,
                            size.height * 0.72f,
                            size.width * 0.35f,
                            size.height * 0.67f,
                            size.width * 0.49f,
                            size.height
                        )
                    },
                    color = Color(0xFF76503A)
                )
                drawPath(
                    path = Path().apply {
                        moveTo(size.width * 0.36f, size.height)
                        cubicTo(
                            size.width * 0.43f,
                            size.height * 0.72f,
                            size.width * 0.70f,
                            size.height * 0.67f,
                            size.width * 0.86f,
                            size.height
                        )
                    },
                    color = Color(0xFF9A613E)
                )
            } else {
                drawRect(
                    color = Color(0xFFFFF0C7),
                    topLeft = Offset.Zero,
                    size = size
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFF6DE),
                            Color(0xFFF1C4A2),
                            Color(0xFFEA6A74)
                        )
                    ),
                    topLeft = Offset(size.width * 0.14f, size.height * 0.10f),
                    size = Size(size.width * 0.70f, size.height * 0.83f)
                )
                drawPath(
                    path = Path().apply {
                        moveTo(size.width * 0.25f, size.height * 0.22f)
                        lineTo(size.width * 0.38f, size.height * 0.49f)
                        lineTo(size.width * 0.51f, size.height * 0.18f)
                        lineTo(size.width * 0.65f, size.height * 0.45f)
                        lineTo(size.width * 0.76f, size.height * 0.24f)
                    },
                    color = Color(0xFF8F173C),
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(
                    color = Color(0xFF282326),
                    radius = size.width * 0.16f,
                    center = Offset(size.width * 0.72f, size.height * 0.42f)
                )
                drawPath(
                    path = Path().apply {
                        moveTo(size.width * 0.42f, size.height)
                        cubicTo(
                            size.width * 0.48f,
                            size.height * 0.70f,
                            size.width * 0.72f,
                            size.height * 0.62f,
                            size.width * 0.92f,
                            size.height * 0.84f
                        )
                        lineTo(size.width * 0.92f, size.height)
                        close()
                    },
                    color = Color(0xFF242222)
                )
            }
        }

        if (pick.selected) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(
                        width = 4.dp,
                        color = Color(0xFFE6194A),
                        shape = RoundedCornerShape(15.dp)
                    )
            )
        }

        if (pick.title.startsWith("Jind")) {
            Text(
                text = "the end",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp),
                color = Color(0xFFB73C2D),
                fontSize = 6.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun YourMixSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Your",
                color = PrimaryText,
                fontSize = 31.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.4).sp
            )
            Text(
                text = "Mix",
                color = PrimaryText,
                fontSize = 31.sp,
                lineHeight = 31.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.4).sp
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = "Today's Mix for you",
                color = SecondaryText,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Box(
            modifier = Modifier
                .size(82.dp)
                .shadow(
                    elevation = 8.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x22000000),
                    spotColor = Color(0x33000000)
                )
                .clip(CircleShape)
                .background(MintGreen)
                .clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Shuffle,
                contentDescription = "随机播放",
                modifier = Modifier.size(31.dp),
                tint = Color(0xFF173D1D)
            )
        }
    }
}

@Composable
private fun DailyMixCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(Color.White)
            .border(
                width = 1.dp,
                color = BorderColor,
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF3D561F),
                            Color(0xFF536E31),
                            Color(0xFF3D541F)
                        )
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
                    color = Color.White,
                    fontSize = 18.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.1.sp
                )
                Text(
                    text = "Based on History",
                    color = Color(0xFFE6E9DE),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            DailyMixIllustration(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 11.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 15.dp, top = 14.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AttachArtwork(
                modifier = Modifier
                    .size(width = 45.dp, height = 48.dp)
            )
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Attach",
                    color = PrimaryText,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Sidhu Moose Wala, Steel Bangl...",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = SecondaryText,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(29.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0F0ED))
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "更多选项",
                    modifier = Modifier.size(17.dp),
                    tint = PrimaryText
                )
            }
        }
    }
}

@Composable
private fun DailyMixIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 132.dp, height = 55.dp)) {
        val white = Color(0xFFF5F4ED)
        val red = Color(0xFFE44842)

        drawCircle(
            color = white,
            radius = size.height * 0.42f,
            center = Offset(size.width * 0.48f, size.height * 0.48f)
        )
        drawCircle(
            color = Color(0xFF596842),
            radius = size.height * 0.33f,
            center = Offset(size.width * 0.48f, size.height * 0.48f),
            style = Stroke(width = 2.dp.toPx())
        )

        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.21f, size.height * 0.32f)
                lineTo(size.width * 0.31f, size.height * 0.15f)
                lineTo(size.width * 0.40f, size.height * 0.36f)
                lineTo(size.width * 0.31f, size.height * 0.58f)
                close()
            },
            color = white
        )
        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.25f, size.height * 0.29f)
                lineTo(size.width * 0.31f, size.height * 0.22f)
                lineTo(size.width * 0.36f, size.height * 0.35f)
                lineTo(size.width * 0.31f, size.height * 0.47f)
                close()
            },
            color = red
        )

        drawCircle(
            color = white,
            radius = size.height * 0.08f,
            center = Offset(size.width * 0.31f, size.height * 0.70f)
        )

        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.67f, size.height * 0.25f)
                lineTo(size.width * 0.76f, size.height * 0.12f)
                lineTo(size.width * 0.86f, size.height * 0.30f)
                lineTo(size.width * 0.77f, size.height * 0.52f)
                close()
            },
            color = white
        )
        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.71f, size.height * 0.25f)
                lineTo(size.width * 0.77f, size.height * 0.20f)
                lineTo(size.width * 0.82f, size.height * 0.31f)
                lineTo(size.width * 0.77f, size.height * 0.43f)
                close()
            },
            color = red
        )
        drawCircle(
            color = white,
            radius = size.height * 0.08f,
            center = Offset(size.width * 0.77f, size.height * 0.69f)
        )
    }
}

@Composable
private fun AttachArtwork(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFFFF9EE))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                color = Color(0xFFE8D8C7),
                topLeft = Offset(size.width * 0.08f, size.height * 0.34f),
                size = Size(size.width * 0.84f, size.height * 0.62f)
            )

            val headline = Path().apply {
                moveTo(size.width * 0.14f, size.height * 0.25f)
                lineTo(size.width * 0.22f, size.height * 0.09f)
                lineTo(size.width * 0.29f, size.height * 0.25f)
                lineTo(size.width * 0.37f, size.height * 0.08f)
                lineTo(size.width * 0.44f, size.height * 0.25f)
                lineTo(size.width * 0.52f, size.height * 0.10f)
                lineTo(size.width * 0.60f, size.height * 0.25f)
                lineTo(size.width * 0.67f, size.height * 0.08f)
                lineTo(size.width * 0.75f, size.height * 0.25f)
                lineTo(size.width * 0.83f, size.height * 0.10f)
                lineTo(size.width * 0.88f, size.height * 0.25f)
            }
            drawPath(
                path = headline,
                color = Color(0xFFE15A34),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Square)
            )

            drawCircle(
                color = Color(0xFF262626),
                radius = size.width * 0.13f,
                center = Offset(size.width * 0.38f, size.height * 0.58f)
            )
            drawCircle(
                color = Color(0xFF262626),
                radius = size.width * 0.13f,
                center = Offset(size.width * 0.64f, size.height * 0.58f)
            )
            drawRect(
                color = Color(0xFF262626),
                topLeft = Offset(size.width * 0.18f, size.height * 0.70f),
                size = Size(size.width * 0.64f, size.height * 0.22f)
            )
        }
    }
}

@Preview(
    name = "Pixel Music",
    showBackground = true,
    showSystemUi = true,
    widthDp = 360,
    heightDp = 580
)
@Composable
private fun PixelMusicPreview() {
    PixelMusicScreen()
}
```