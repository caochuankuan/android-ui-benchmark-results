```kotlin
package com.example.uireplica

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ScreenCream = Color(0xFFFBF8EE)
private val PrimaryText = Color(0xFF11120E)
private val SecondaryText = Color(0xFF777469)
private val LogoYellow = Color(0xFFF8E6A7)
private val IconCream = Color(0xFFF6EDCF)
private val MintGreen = Color(0xFFBFE5C8)
private val CardWhite = Color(0xFFFFFEFA)

private data class QuickPick(
    val title: String,
    val artists: String
)

private val quickPicks = listOf(
    QuickPick("Jind Mahi (Rem...", "Mastane, Raaginder..."),
    QuickPick("Zikar", "Rito Riba, Saaheal"),
    QuickPick("Mangda W...", "Talwiinder, Kid...")
)

@Composable
fun PixelMusicScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenCream)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            TopBar()
        }
        item {
            Text(
                text = "Glad to see you, Yo! ANSHU. 🍕",
                color = PrimaryText,
                fontSize = 19.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.padding(start = 19.dp, top = 7.dp, end = 12.dp)
            )
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, top = 17.dp, end = 17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Picks",
                    color = PrimaryText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 30.dp)
                        .background(Color(0xFFF0EEE4), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = "查看更多精选",
                        tint = Color(0xFF73746B),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                contentPadding = PaddingValues(horizontal = 17.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(quickPicks) { index, pick ->
                    QuickPickCard(index = index, pick = pick)
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 25.dp, top = 28.dp, end = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your\nMix",
                        color = PrimaryText,
                        fontSize = 36.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Today's Mix for you",
                        color = SecondaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
                Box(
                    modifier = Modifier
                        .shadow(
                            elevation = 7.dp,
                            shape = CircleShape,
                            ambientColor = Color(0x224A7356),
                            spotColor = Color(0x334A7356)
                        )
                        .size(74.dp)
                        .background(MintGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "随机播放 Your Mix",
                        tint = Color(0xFF14251A),
                        modifier = Modifier.size(29.dp)
                    )
                }
            }
        }
        item {
            DailyMixCard(
                modifier = Modifier.padding(start = 17.dp, top = 25.dp, end = 17.dp)
            )
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 17.dp, top = 8.dp, end = 17.dp)
            .height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .height(36.dp)
                .background(LogoYellow, RoundedCornerShape(18.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(25.dp)) {
                val stem = Path().apply {
                    moveTo(size.width * 0.58f, size.height * 0.12f)
                    lineTo(size.width * 0.76f, size.height * 0.17f)
                    lineTo(size.width * 0.64f, size.height * 0.69f)
                    lineTo(size.width * 0.47f, size.height * 0.66f)
                    close()
                }
                rotateMusicMark(stem)
                drawOval(
                    color = Color(0xFF575821),
                    topLeft = Offset(size.width * 0.12f, size.height * 0.57f),
                    size = Size(size.width * 0.43f, size.height * 0.31f)
                )
                drawOval(
                    color = LogoYellow,
                    topLeft = Offset(size.width * 0.23f, size.height * 0.64f),
                    size = Size(size.width * 0.18f, size.height * 0.12f)
                )
            }
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = "PixelMusic",
                color = PrimaryText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(IconCream, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Cloud,
                contentDescription = "云端音乐",
                tint = Color(0xFF202218),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(17.dp))
        Icon(
            imageVector = Icons.Filled.Settings,
            contentDescription = "设置",
            tint = PrimaryText,
            modifier = Modifier.size(24.dp)
        )
    }
}

private fun DrawScope.rotateMusicMark(stem: Path) {
    drawPath(path = stem, color = Color(0xFF575821))
    drawLine(
        color = LogoYellow,
        start = Offset(size.width * 0.60f, size.height * 0.25f),
        end = Offset(size.width * 0.53f, size.height * 0.54f),
        strokeWidth = size.width * 0.07f
    )
}

@Composable
private fun QuickPickCard(index: Int, pick: QuickPick) {
    Column(modifier = Modifier.width(115.dp)) {
        Box(
            modifier = Modifier
                .size(115.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            when (index) {
                0 -> JindMahiArtwork()
                1 -> ZikarArtwork()
                else -> MangdaArtwork()
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = pick.title,
            color = PrimaryText,
            fontSize = 14.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = pick.artists,
            color = SecondaryText,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun JindMahiArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFE6D3A6), Color(0xFFD9AF62), Color(0xFF8C792D))
            )
        )
        drawCircle(
            color = Color(0x66FFF2BF),
            radius = size.width * 0.37f,
            center = Offset(size.width * 0.16f, size.height * 0.06f)
        )
        for (index in 0 until 18) {
            val x = size.width * (index / 18f)
            val height = size.height * (0.08f + (index % 4) * 0.012f)
            drawLine(
                color = Color(0xFF665B36),
                start = Offset(x, size.height * 0.40f),
                end = Offset(x + size.width * 0.025f, size.height * 0.40f - height),
                strokeWidth = size.width * 0.012f
            )
            drawCircle(
                color = Color(0xFF7F6842),
                radius = size.width * 0.025f,
                center = Offset(x + size.width * 0.025f, size.height * 0.39f - height)
            )
        }
        drawRect(
            color = Color(0xFFD1AB28),
            topLeft = Offset(0f, size.height * 0.48f),
            size = Size(size.width, size.height * 0.52f)
        )
        for (index in 0 until 70) {
            val x = ((index * 37) % 101) / 101f * size.width
            val y = size.height * (0.50f + ((index * 19) % 47) / 100f)
            drawLine(
                color = if (index % 3 == 0) Color(0xFFF3D64A) else Color(0xFF8E7820),
                start = Offset(x, y),
                end = Offset(x + 1.5f, y - size.height * 0.055f),
                strokeWidth = 1.4f
            )
        }
        val shawl = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.39f)
            cubicTo(
                size.width * 0.12f, size.height * 0.50f,
                size.width * 0.11f, size.height * 0.75f,
                size.width * 0.08f, size.height * 0.87f
            )
            lineTo(size.width * 0.62f, size.height * 0.91f)
            cubicTo(
                size.width * 0.55f, size.height * 0.73f,
                size.width * 0.45f, size.height * 0.56f,
                size.width * 0.40f, size.height * 0.44f
            )
            close()
        }
        drawPath(shawl, Color(0xFFB47750))
        drawCircle(
            color = Color(0xFFAA7554),
            radius = size.width * 0.075f,
            center = Offset(size.width * 0.36f, size.height * 0.39f)
        )
        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.33f, size.height * 0.58f)
                lineTo(size.width * 0.60f, size.height * 0.71f)
                lineTo(size.width * 0.75f, size.height * 0.70f)
                lineTo(size.width * 0.77f, size.height * 0.75f)
                lineTo(size.width * 0.55f, size.height * 0.78f)
                close()
            },
            color = Color(0xFF9E6344)
        )
        for (index in 0 until 9) {
            drawLine(
                color = Color(0x66F3C49A),
                start = Offset(size.width * (0.16f + index * 0.035f), size.height * 0.55f),
                end = Offset(size.width * (0.12f + index * 0.05f), size.height * 0.86f),
                strokeWidth = 1.3f
            )
        }
    }
}

@Composable
private fun ZikarArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRoundRect(
            color = Color(0xFFD64B49),
            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFFF2E5A5),
            topLeft = Offset(5.dp.toPx(), 2.dp.toPx()),
            size = Size(size.width - 10.dp.toPx(), size.height - 4.dp.toPx()),
            cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx())
        )
        for (index in 0 until 7) {
            val angle = index * 0.9f
            drawCircle(
                color = Color(0xFFCE3C42),
                radius = 2.2.dp.toPx(),
                center = Offset(
                    size.width * (0.10f + index * 0.13f),
                    size.height * (0.10f + 0.025f * kotlin.math.sin(angle))
                )
            )
        }
        drawRect(
            color = Color(0xFF171B14),
            topLeft = Offset(0f, size.height * 0.76f),
            size = Size(size.width, size.height * 0.24f)
        )
        drawRoundRect(
            color = Color(0xFF23271F),
            topLeft = Offset(size.width * 0.09f, size.height * 0.46f),
            size = Size(size.width * 0.28f, size.height * 0.29f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
        drawRect(
            color = Color(0xFF70766B),
            topLeft = Offset(size.width * 0.12f, size.height * 0.49f),
            size = Size(size.width * 0.22f, size.height * 0.14f)
        )
        drawCircle(
            color = Color(0xFFE0B995),
            radius = size.width * 0.065f,
            center = Offset(size.width * 0.73f, size.height * 0.31f)
        )
        drawArc(
            color = Color(0xFF151711),
            startAngle = 175f,
            sweepAngle = 190f,
            useCenter = true,
            topLeft = Offset(size.width * 0.64f, size.height * 0.22f),
            size = Size(size.width * 0.18f, size.height * 0.15f)
        )
        val jacket = Path().apply {
            moveTo(size.width * 0.64f, size.height * 0.37f)
            lineTo(size.width * 0.84f, size.height * 0.38f)
            lineTo(size.width * 0.94f, size.height * 0.80f)
            lineTo(size.width * 0.45f, size.height * 0.82f)
            close()
        }
        drawPath(jacket, Color(0xFF111812))
        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.69f, size.height * 0.38f)
                lineTo(size.width * 0.77f, size.height * 0.38f)
                lineTo(size.width * 0.78f, size.height * 0.68f)
                lineTo(size.width * 0.70f, size.height * 0.60f)
                close()
            },
            color = Color(0xFFF2EEE0)
        )
        drawLine(
            color = Color(0xFFE1B58E),
            start = Offset(size.width * 0.72f, size.height * 0.43f),
            end = Offset(size.width * 0.62f, size.height * 0.31f),
            strokeWidth = size.width * 0.055f
        )
    }
    Box(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 10.dp)
    ) {
        Text(
            text = "ZIKAR",
            color = Color(0xFFC82E3D),
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Serif
        )
    }
}

@Composable
private fun MangdaArtwork() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF080A08), Color(0xFF171A16), Color(0xFF050605))
            )
        )
        drawCircle(
            color = Color(0xFFC6B78E),
            radius = size.width * 0.24f,
            center = Offset(size.width * 0.57f, size.height * 0.35f)
        )
        drawCircle(
            color = Color(0xFF25251F),
            radius = size.width * 0.085f,
            center = Offset(size.width * 0.45f, size.height * 0.31f)
        )
        drawCircle(
            color = Color(0xFF25251F),
            radius = size.width * 0.075f,
            center = Offset(size.width * 0.70f, size.height * 0.30f)
        )
        drawRoundRect(
            color = Color(0xFF191B17),
            topLeft = Offset(size.width * 0.48f, size.height * 0.48f),
            size = Size(size.width * 0.20f, size.height * 0.045f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.10f, size.height)
                lineTo(size.width * 0.29f, size.height * 0.55f)
                lineTo(size.width * 0.72f, size.height * 0.57f)
                lineTo(size.width, size.height * 0.81f)
                lineTo(size.width, size.height)
                close()
            },
            color = Color(0xFF101410)
        )
        for (index in 0 until 8) {
            drawLine(
                color = Color(0xFF64665B),
                start = Offset(size.width * 0.12f, size.height * (0.65f + index * 0.04f)),
                end = Offset(size.width * 0.38f, size.height * (0.60f + index * 0.04f)),
                strokeWidth = 2f
            )
        }
    }
}

@Composable
private fun DailyMixCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(23.dp))
            .clip(RoundedCornerShape(23.dp))
            .background(CardWhite)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(61.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF59651D), Color(0xFF747831))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = "DAILY MIX",
                    color = Color(0xFFFFFFF7),
                    fontSize = 19.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Based on History",
                    color = Color(0xFFE4E3CA),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
            DailyMixSticker(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .size(width = 85.dp, height = 44.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(77.dp)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AttachArtwork(modifier = Modifier.size(45.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Attach",
                    color = PrimaryText,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Sidhu Moose Wala, Steel Bangl...",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "歌曲更多操作",
                tint = Color(0xFF303127),
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun DailyMixSticker(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = Color(0xFFFFFDF4),
            topLeft = Offset(size.width * 0.39f, size.height * 0.09f),
            size = Size(size.width * 0.49f, size.height * 0.78f),
            cornerRadius = CornerRadius(size.height * 0.28f, size.height * 0.28f)
        )
        drawCircle(
            color = Color(0xFFF7F5E9),
            radius = size.height * 0.34f,
            center = Offset(size.width * 0.48f, size.height * 0.43f)
        )
        drawCircle(
            color = Color(0xFF30352B),
            radius = size.height * 0.25f,
            center = Offset(size.width * 0.48f, size.height * 0.43f)
        )
        drawCircle(
            color = Color(0xFFECE8D9),
            radius = size.height * 0.09f,
            center = Offset(size.width * 0.48f, size.height * 0.43f)
        )
        drawRoundRect(
            color = Color(0xFFF9F7ED),
            topLeft = Offset(size.width * 0.04f, size.height * 0.18f),
            size = Size(size.width * 0.31f, size.height * 0.64f),
            cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFC84B37),
            radius = size.height * 0.13f,
            center = Offset(size.width * 0.15f, size.height * 0.37f)
        )
        drawCircle(
            color = Color(0xFF25291F),
            radius = size.height * 0.13f,
            center = Offset(size.width * 0.28f, size.height * 0.38f)
        )
        drawRoundRect(
            color = Color(0xFF292D24),
            topLeft = Offset(size.width * 0.12f, size.height * 0.49f),
            size = Size(size.width * 0.09f, size.height * 0.30f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = Color(0xFFEEE6D3),
            topLeft = Offset(size.width * 0.24f, size.height * 0.49f),
            size = Size(size.width * 0.08f, size.height * 0.29f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawCircle(
            color = Color(0xFFB99775),
            radius = size.height * 0.10f,
            center = Offset(size.width * 0.78f, size.height * 0.27f)
        )
        drawCircle(
            color = Color(0xFFC4A17E),
            radius = size.height * 0.10f,
            center = Offset(size.width * 0.88f, size.height * 0.28f)
        )
        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.72f, size.height * 0.39f)
                lineTo(size.width * 0.84f, size.height * 0.38f)
                lineTo(size.width * 0.82f, size.height * 0.82f)
                lineTo(size.width * 0.70f, size.height * 0.82f)
                close()
            },
            color = Color(0xFF25291F)
        )
        drawPath(
            path = Path().apply {
                moveTo(size.width * 0.84f, size.height * 0.39f)
                lineTo(size.width * 0.95f, size.height * 0.41f)
                lineTo(size.width * 0.96f, size.height * 0.82f)
                lineTo(size.width * 0.84f, size.height * 0.82f)
                close()
            },
            color = Color(0xFF393A31)
        )
    }
}

@Composable
private fun AttachArtwork(modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(Color(0xFFFFFCF4))) {
        Text(
            text = "ATTACH",
            color = Color(0xFFB93E34),
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Serif,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .align(Alignment.BottomCenter)
        ) {
            drawCircle(
                color = Color(0xFF272820),
                radius = size.height * 0.12f,
                center = Offset(size.width * 0.23f, size.height * 0.19f)
            )
            drawCircle(
                color = Color(0xFF3A3930),
                radius = size.height * 0.12f,
                center = Offset(size.width * 0.48f, size.height * 0.16f)
            )
            drawCircle(
                color = Color(0xFF23241E),
                radius = size.height * 0.12f,
                center = Offset(size.width * 0.73f, size.height * 0.20f)
            )
            val figures = listOf(0.23f, 0.48f, 0.73f)
            figures.forEachIndexed { index, x ->
                drawPath(
                    path = Path().apply {
                        moveTo(size.width * (x - 0.09f), size.height * 0.34f)
                        lineTo(size.width * (x + 0.09f), size.height * 0.34f)
                        lineTo(size.width * (x + 0.12f), size.height * 0.93f)
                        lineTo(size.width * (x - 0.12f), size.height * 0.93f)
                        close()
                    },
                    color = if (index == 1) Color(0xFF44443B) else Color(0xFF20211C)
                )
                drawLine(
                    color = Color(0xFFF9F6EB),
                    start = Offset(size.width * x, size.height * 0.40f),
                    end = Offset(size.width * x, size.height * 0.85f),
                    strokeWidth = 2f
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PixelMusicPreview() {
    PixelMusicScreen()
}
```

关键还原细节：
1. 使用暖米白底色、淡黄色品牌胶囊和薄荷绿圆形播放按钮，还原页面的柔和配色与圆润视觉。
2. 精选区采用横向 `LazyRow`，保持 115dp 方形封面、16dp 圆角及第三张卡片的部分露出效果。
3. 专辑封面、黑胶贴纸和歌曲缩略图均由 `Canvas` 绘制，无需外部图片资源；底部混音卡使用绿色渐变、23dp 圆角及白色歌曲信息区。