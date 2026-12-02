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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

private val PageTop = Color(0xFFA8DECE)
private val PageBottom = Color(0xFF82D2BA)
private val DeepGreen = Color(0xFF096854)
private val DarkGreen = Color(0xFF075848)
private val MutedGreen = Color(0xFF3C8878)
private val PaleBlue = Color(0xFFA8D4EB)
private val ArtworkSky = Color(0xFF426E61)
private val ArtworkWater = Color(0xFF35685F)
private val ArtworkDark = Color(0xFF092C28)
private val DressPink = Color(0xFFD95679)
private val DressHighlight = Color(0xFFF17896)

private data class TrackUiState(
    val title: String,
    val artist: String,
    val elapsed: String,
    val duration: String,
    val progress: Float
)

private val mockTrack = TrackUiState(
    title = "Husn",
    artist = "Anuv Jain",
    elapsed = "00:04",
    duration = "03:37",
    progress = 0.025f
)

@Composable
fun NowPlayingPage(
    modifier: Modifier = Modifier,
    track: TrackUiState = mockTrack
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PageTop, PageBottom)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .padding(top = 8.dp, bottom = 8.dp)
        ) {
            TopBar()

            Spacer(modifier = Modifier.height(16.dp))

            AlbumArtwork(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow(
                        elevation = 2.dp,
                        shape = RoundedCornerShape(13.dp),
                        ambientColor = ArtworkDark.copy(alpha = 0.25f),
                        spotColor = ArtworkDark.copy(alpha = 0.25f)
                    )
                    .clip(RoundedCornerShape(13.dp))
            )

            Spacer(modifier = Modifier.height(20.dp))

            TrackInformation(track = track)

            Spacer(modifier = Modifier.height(13.dp))

            PlaybackProgress(track = track)

            Spacer(modifier = Modifier.weight(1f))

            MainPlaybackControls()

            Spacer(modifier = Modifier.height(17.dp))

            SecondaryControls()
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(42.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.48f)
        ) {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = "Collapse player",
                    modifier = Modifier.size(22.dp),
                    tint = DeepGreen
                )
            }
        }

        Text(
            text = "Now Playing",
            modifier = Modifier.padding(start = 16.dp),
            color = DeepGreen,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp
        )

        Spacer(modifier = Modifier.weight(1f))

        HeaderButton(
            onClick = {},
            icon = {
                Icon(
                    imageVector = Icons.Filled.QueueMusic,
                    contentDescription = "Open queue",
                    modifier = Modifier.size(21.dp),
                    tint = DeepGreen
                )
            }
        )

        Spacer(modifier = Modifier.size(7.dp))

        HeaderButton(
            onClick = {},
            icon = {
                QueueLinesIcon(
                    modifier = Modifier.size(20.dp),
                    color = DeepGreen
                )
            }
        )
    }
}

@Composable
private fun HeaderButton(
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.size(38.dp),
        shape = RoundedCornerShape(7.dp),
        color = Color.White.copy(alpha = 0.42f)
    ) {
        IconButton(onClick = onClick) {
            icon()
        }
    }
}

@Composable
private fun QueueLinesIcon(
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.10f
        val startX = size.width * 0.16f
        val endX = size.width * 0.63f

        drawLine(
            color = color,
            start = Offset(startX, size.height * 0.30f),
            end = Offset(endX, size.height * 0.30f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(startX, size.height * 0.50f),
            end = Offset(endX, size.height * 0.50f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(startX, size.height * 0.70f),
            end = Offset(size.width * 0.52f, size.height * 0.70f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        val arrow = Path().apply {
            moveTo(size.width * 0.72f, size.height * 0.38f)
            lineTo(size.width * 0.72f, size.height * 0.72f)
            lineTo(size.width * 0.88f, size.height * 0.57f)
        }
        drawPath(
            path = arrow,
            color = color,
            style = Stroke(
                width = stroke,
                cap = StrokeCap.Round
            )
        )
    }
}

@Composable
private fun AlbumArtwork(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.background(ArtworkSky)
    ) {
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color(0xFF527D6C),
                    0.56f to Color(0xFF426F63),
                    0.57f to ArtworkWater,
                    1f to Color(0xFF315D56)
                )
            )
        )

        drawArtworkReflections()
        drawDistantHouse()
        drawLeftTree()
        drawRightTree()
        drawWoman()
        drawArtworkTypography()
    }
}

private fun DrawScope.drawArtworkReflections() {
    val waterTop = size.height * 0.57f

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF376A61),
                Color(0xFF315A54)
            ),
            startY = waterTop,
            endY = size.height
        ),
        topLeft = Offset(0f, waterTop),
        size = Size(size.width, size.height - waterTop)
    )

    listOf(
        0.60f to 0.25f,
        0.66f to 0.42f,
        0.73f to 0.32f,
        0.81f to 0.46f,
        0.90f to 0.28f
    ).forEach { (y, lineWidth) ->
        drawLine(
            color = Color(0xFF71958A).copy(alpha = 0.30f),
            start = Offset(size.width * (0.50f - lineWidth), size.height * y),
            end = Offset(size.width * (0.50f + lineWidth), size.height * y),
            strokeWidth = size.height * 0.006f,
            cap = StrokeCap.Round
        )
    }

    drawOval(
        color = ArtworkDark.copy(alpha = 0.32f),
        topLeft = Offset(size.width * 0.40f, size.height * 0.91f),
        size = Size(size.width * 0.23f, size.height * 0.025f)
    )

    val reflection = Path().apply {
        moveTo(size.width * 0.49f, size.height * 0.60f)
        cubicTo(
            size.width * 0.45f,
            size.height * 0.72f,
            size.width * 0.47f,
            size.height * 0.84f,
            size.width * 0.43f,
            size.height
        )
        lineTo(size.width * 0.59f, size.height)
        cubicTo(
            size.width * 0.55f,
            size.height * 0.84f,
            size.width * 0.57f,
            size.height * 0.72f,
            size.width * 0.53f,
            size.height * 0.60f
        )
        close()
    }
    drawPath(
        path = reflection,
        brush = Brush.verticalGradient(
            colors = listOf(
                DressPink.copy(alpha = 0.32f),
                DressPink.copy(alpha = 0.02f)
            ),
            startY = size.height * 0.60f,
            endY = size.height
        )
    )
}

private fun DrawScope.drawDistantHouse() {
    val house = Path().apply {
        moveTo(0f, size.height * 0.53f)
        lineTo(size.width * 0.20f, size.height * 0.53f)
        lineTo(size.width * 0.20f, size.height * 0.69f)
        lineTo(0f, size.height * 0.69f)
        close()
    }
    drawPath(house, Color(0xFF31574F))

    val roof = Path().apply {
        moveTo(0f, size.height * 0.52f)
        lineTo(size.width * 0.15f, size.height * 0.48f)
        lineTo(size.width * 0.25f, size.height * 0.54f)
        lineTo(size.width * 0.20f, size.height * 0.56f)
        lineTo(0f, size.height * 0.56f)
        close()
    }
    drawPath(roof, ArtworkDark)

    drawRect(
        color = Color(0xFF183D37),
        topLeft = Offset(size.width * 0.06f, size.height * 0.58f),
        size = Size(size.width * 0.055f, size.height * 0.11f)
    )
}

private fun DrawScope.drawLeftTree() {
    val trunk = Path().apply {
        moveTo(size.width * 0.05f, size.height * 0.24f)
        cubicTo(
            size.width * 0.09f,
            size.height * 0.36f,
            size.width * 0.06f,
            size.height * 0.48f,
            size.width * 0.10f,
            size.height * 0.58f
        )
        lineTo(size.width * 0.17f, size.height * 0.58f)
        cubicTo(
            size.width * 0.13f,
            size.height * 0.45f,
            size.width * 0.18f,
            size.height * 0.35f,
            size.width * 0.13f,
            size.height * 0.23f
        )
        close()
    }
    drawPath(trunk, Color(0xFF173E37))

    val blobs = listOf(
        Triple(0.01f, 0.18f, 0.10f),
        Triple(0.08f, 0.13f, 0.14f),
        Triple(0.17f, 0.20f, 0.12f),
        Triple(0.02f, 0.30f, 0.16f),
        Triple(0.16f, 0.31f, 0.13f),
        Triple(0.05f, 0.40f, 0.16f)
    )

    blobs.forEachIndexed { index, (x, y, radius) ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (index % 2 == 0) {
                    listOf(Color(0xFF78A58F), Color(0xFF153D35))
                } else {
                    listOf(Color(0xFF618D7A), Color(0xFF0B302B))
                }
            ),
            radius = size.width * radius,
            center = Offset(size.width * x, size.height * y)
        )
    }
}

private fun DrawScope.drawRightTree() {
    val trunk = Path().apply {
        moveTo(size.width * 0.81f, size.height * 0.08f)
        cubicTo(
            size.width * 0.83f,
            size.height * 0.24f,
            size.width * 0.88f,
            size.height * 0.34f,
            size.width * 0.87f,
            size.height * 0.58f
        )
        lineTo(size.width * 0.98f, size.height * 0.58f)
        cubicTo(
            size.width * 0.94f,
            size.height * 0.38f,
            size.width * 1.03f,
            size.height * 0.19f,
            size.width * 0.97f,
            size.height * 0.02f
        )
        close()
    }
    drawPath(trunk, Color(0xFF12352F))

    val branch = Path().apply {
        moveTo(size.width * 0.88f, size.height * 0.23f)
        cubicTo(
            size.width * 0.72f,
            size.height * 0.18f,
            size.width * 0.69f,
            size.height * 0.10f,
            size.width * 0.59f,
            size.height * 0.11f
        )
        lineTo(size.width * 0.57f, size.height * 0.17f)
        cubicTo(
            size.width * 0.70f,
            size.height * 0.16f,
            size.width * 0.75f,
            size.height * 0.27f,
            size.width * 0.88f,
            size.height * 0.30f
        )
        close()
    }
    drawPath(branch, Color(0xFF153B34))

    val blobs = listOf(
        Triple(0.62f, 0.09f, 0.10f),
        Triple(0.72f, 0.03f, 0.15f),
        Triple(0.84f, 0.01f, 0.17f),
        Triple(0.98f, 0.08f, 0.18f),
        Triple(0.91f, 0.19f, 0.16f),
        Triple(0.76f, 0.16f, 0.13f)
    )

    blobs.forEachIndexed { index, (x, y, radius) ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (index % 2 == 0) {
                    listOf(Color(0xFF6D9985), Color(0xFF12372F))
                } else {
                    listOf(Color(0xFF557E6D), Color(0xFF092A26))
                }
            ),
            radius = size.width * radius,
            center = Offset(size.width * x, size.height * y)
        )
    }

    drawOval(
        color = Color(0xFF061F1D),
        topLeft = Offset(size.width * 0.87f, size.height * 0.48f),
        size = Size(size.width * 0.07f, size.height * 0.16f)
    )
}

private fun DrawScope.drawWoman() {
    val skin = Color(0xFFB36C73)

    drawOval(
        color = Color(0xFF162E2B),
        topLeft = Offset(size.width * 0.47f, size.height * 0.28f),
        size = Size(size.width * 0.075f, size.height * 0.09f)
    )
    drawCircle(
        color = skin,
        radius = size.width * 0.025f,
        center = Offset(size.width * 0.51f, size.height * 0.36f)
    )

    val torso = Path().apply {
        moveTo(size.width * 0.47f, size.height * 0.37f)
        cubicTo(
            size.width * 0.43f,
            size.height * 0.41f,
            size.width * 0.43f,
            size.height * 0.51f,
            size.width * 0.45f,
            size.height * 0.57f
        )
        lineTo(size.width * 0.56f, size.height * 0.57f)
        cubicTo(
            size.width * 0.55f,
            size.height * 0.49f,
            size.width * 0.56f,
            size.height * 0.41f,
            size.width * 0.52f,
            size.height * 0.37f
        )
        close()
    }
    drawPath(
        path = torso,
        brush = Brush.horizontalGradient(
            listOf(Color(0xFFB93E62), DressHighlight, Color(0xFFAD3157))
        )
    )

    val skirt = Path().apply {
        moveTo(size.width * 0.45f, size.height * 0.55f)
        lineTo(size.width * 0.38f, size.height * 0.70f)
        cubicTo(
            size.width * 0.44f,
            size.height * 0.73f,
            size.width * 0.54f,
            size.height * 0.74f,
            size.width * 0.61f,
            size.height * 0.70f
        )
        lineTo(size.width * 0.55f, size.height * 0.55f)
        close()
    }
    drawPath(
        path = skirt,
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF9F2D51), DressPink, Color(0xFFE76483))
        )
    )

    drawLine(
        color = skin,
        start = Offset(size.width * 0.47f, size.height * 0.72f),
        end = Offset(size.width * 0.45f, size.height * 0.88f),
        strokeWidth = size.width * 0.025f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = skin,
        start = Offset(size.width * 0.53f, size.height * 0.72f),
        end = Offset(size.width * 0.54f, size.height * 0.87f),
        strokeWidth = size.width * 0.024f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = DressPink,
        start = Offset(size.width * 0.45f, size.height * 0.88f),
        end = Offset(size.width * 0.51f, size.height * 0.88f),
        strokeWidth = size.width * 0.012f,
        cap = StrokeCap.Round
    )

    drawLine(
        color = skin,
        start = Offset(size.width * 0.54f, size.height * 0.42f),
        end = Offset(size.width * 0.58f, size.height * 0.56f),
        strokeWidth = size.width * 0.018f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawArtworkTypography() {
    val titlePaint = androidx.compose.ui.graphics.nativeCanvas
    drawContext.canvas.nativeCanvas.apply {
        val title = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.argb(205, 225, 235, 226)
            textSize = size.width * 0.058f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.SERIF,
                android.graphics.Typeface.NORMAL
            )
            letterSpacing = 0.48f
        }
        drawText(
            "H U S N",
            size.width * 0.50f,
            size.height * 0.18f,
            title
        )

        val artist = android.graphics.Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.argb(195, 220, 232, 224)
            textSize = size.width * 0.025f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(
                android.graphics.Typeface.SANS_SERIF,
                android.graphics.Typeface.NORMAL
            )
            letterSpacing = 0.45f
        }
        drawText(
            "A N U V  J A I N",
            size.width * 0.50f,
            size.height * 0.94f,
            artist
        )
    }
    titlePaint.save()
    titlePaint.restore()
}

@Composable
private fun TrackInformation(track: TrackUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                color = DeepGreen,
                fontSize = 20.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
            Text(
                text = track.artist,
                color = MutedGreen,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp
            )
        }

        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.54f)
        ) {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Filled.QueueMusic,
                    contentDescription = "Track options",
                    modifier = Modifier.size(22.dp),
                    tint = DeepGreen
                )
            }
        }

        Spacer(modifier = Modifier.size(2.dp))

        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.54f)
        ) {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More options",
                    modifier = Modifier.size(21.dp),
                    tint = DeepGreen
                )
            }
        }
    }
}

@Composable
private fun PlaybackProgress(track: TrackUiState) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
        ) {
            val centerY = size.height / 2f
            val radius = 6.dp.toPx()
            val startX = radius
            val endX = size.width - 2.dp.toPx()
            val progressX = startX + (endX - startX) * track.progress

            drawLine(
                color = DeepGreen.copy(alpha = 0.28f),
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = DeepGreen,
                start = Offset(startX, centerY),
                end = Offset(progressX, centerY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = DeepGreen,
                radius = radius,
                center = Offset(progressX, centerY)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = track.elapsed,
                color = DarkGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DeepGreen.copy(alpha = 0.08f)
            ) {
                Text(
                    text = "HI-RES LOSSLESS",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    color = DeepGreen.copy(alpha = 0.72f),
                    fontSize = 8.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = track.duration,
                color = DarkGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp
            )
        }
    }
}

@Composable
private fun MainPlaybackControls() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlaybackButton(
            size = 72.dp,
            background = DeepGreen,
            contentDescription = "Previous track"
        ) {
            Icon(
                imageVector = Icons.Filled.SkipPrevious,
                contentDescription = null,
                modifier = Modifier.size(29.dp),
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.size(8.dp))

        PlaybackButton(
            size = 72.dp,
            background = PaleBlue,
            contentDescription = "Pause"
        ) {
            Icon(
                imageVector = Icons.Filled.Pause,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = Color(0xFF0D2732)
            )
        }

        Spacer(modifier = Modifier.size(8.dp))

        PlaybackButton(
            size = 72.dp,
            background = DeepGreen,
            contentDescription = "Next track"
        ) {
            Icon(
                imageVector = Icons.Filled.SkipNext,
                contentDescription = null,
                modifier = Modifier.size(29.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun PlaybackButton(
    size: androidx.compose.ui.unit.Dp,
    background: Color,
    contentDescription: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                shadowElevation = 2.dp.toPx()
                shape = CircleShape
                clip = false
            },
        shape = CircleShape,
        color = background
    ) {
        IconButton(
            onClick = {},
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                content()
            }
        }
    }
}

@Composable
private fun SecondaryControls() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(25.dp),
        color = Color.White.copy(alpha = 0.67f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.52f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SecondaryButton(
                modifier = Modifier.weight(1f),
                contentDescription = "Shuffle",
                showDivider = true
            ) {
                Icon(
                    imageVector = Icons.Filled.Shuffle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFF142B2A)
                )
            }

            SecondaryButton(
                modifier = Modifier.weight(1f),
                contentDescription = "Repeat",
                showDivider = true
            ) {
                Icon(
                    imageVector = Icons.Filled.Repeat,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFF142B2A)
                )
            }

            SecondaryButton(
                modifier = Modifier.weight(1f),
                contentDescription = "Favorite",
                showDivider = false
            ) {
                Icon(
                    imageVector = Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.size(21.dp),
                    tint = Color(0xFF142B2A)
                )
            }
        }
    }
}

@Composable
private fun SecondaryButton(
    modifier: Modifier,
    contentDescription: String,
    showDivider: Boolean,
    content: @Composable () -> Unit
) {
    Row(
        modifier = modifier.height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {},
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        }

        if (showDivider) {
            Box(
                modifier = Modifier
                    .height(28.dp)
                    .size(width = 1.dp, height = 28.dp)
                    .background(Color.White.copy(alpha = 0.72f))
            )
        }
    }
}

@Preview(
    name = "Now Playing",
    showBackground = true,
    showSystemUi = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun NowPlayingPagePreview() {
    MaterialTheme {
        NowPlayingPage()
    }
}
```

关键还原细节：

1. 页面使用 `#A8DECE` 到 `#82D2BA` 的纵向渐变，并通过 `statusBarsPadding()`、`navigationBarsPadding()` 处理系统安全区。
2. 专辑封面使用 `Canvas` 绘制水面、倒影、树木、人物、远景建筑及封面文字，保持原图的墨绿色与粉色视觉关系。
3. 播放进度、圆形播放控制、半透明功能按钮和底部胶囊控制条均按原图比例设置尺寸、间距、透明度与圆角。