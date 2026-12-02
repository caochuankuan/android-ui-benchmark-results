```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private object PlayerColors {
    val TopLeft = Color(0xFF8FD1BE)
    val TopRight = Color(0xFF7FB9A6)
    val BottomLeft = Color(0xFF87C7B4)
    val BottomRight = Color(0xFF7FBDA9)
    val Ink = Color(0xFF115C4E)
    val Secondary = Color(0xFF387A69)
    val DeepGreen = Color(0xFF0F6B59)
    val Track = Color(0xFF68A995)
    val Pale = Color(0xFFC9E5DC)
    val PaleBorder = Color(0xFFD8EEE4)
    val Blue = Color(0xFFA8CDDD)
    val Navy = Color(0xFF103A4C)
}

private data class MockTrack(
    val title: String,
    val artist: String,
    val durationSeconds: Int,
    val elapsedSeconds: Int
)

private val mockTrack = MockTrack(
    title = "Husn",
    artist = "Anuv Jain",
    durationSeconds = 217,
    elapsedSeconds = 4
)

private enum class PlayerGlyph {
    Devices,
    Queue,
    Lyrics,
    Previous,
    Next,
    Pause,
    Play,
    Shuffle,
    Repeat,
    Heart
}

@Composable
fun HusnPlayerScreen() {
    var playing by remember { mutableStateOf(true) }
    var favorite by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var progress by remember {
        mutableFloatStateOf(
            mockTrack.elapsedSeconds.toFloat() / mockTrack.durationSeconds
        )
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PlayerColors.DeepGreen,
            background = PlayerColors.TopLeft,
            onBackground = PlayerColors.Ink
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            PlayerColors.TopLeft,
                            PlayerColors.TopRight,
                            PlayerColors.BottomLeft,
                            PlayerColors.BottomRight
                        ),
                        start = Offset.Zero,
                        end = Offset(750f, 1600f)
                    )
                )
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                // 原图以 286 × 581 为布局参照，按可用宽度同比例缩放。
                val unit = maxWidth.value / 286f
                val s: (Float) -> Dp = { (it * unit).dp }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = s(18f),
                            end = s(18f),
                            top = s(12f),
                            bottom = s(7f)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(s(32f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {},
                            modifier = Modifier
                                .size(s(31f))
                                .background(
                                    PlayerColors.Pale.copy(alpha = 0.88f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "收起播放器",
                                tint = PlayerColors.Ink,
                                modifier = Modifier.size(s(19f))
                            )
                        }

                        Spacer(Modifier.width(s(15f)))

                        Text(
                            text = "Now Playing",
                            color = PlayerColors.Ink,
                            fontSize = (13f * unit).sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.weight(1f))

                        GlyphButton(
                            glyph = PlayerGlyph.Devices,
                            description = "播放设备",
                            width = s(36f),
                            height = s(31f),
                            radius = s(11f),
                            iconSize = s(20f),
                            background = PlayerColors.Pale.copy(alpha = 0.82f),
                            tint = PlayerColors.Ink
                        )

                        Spacer(Modifier.width(s(5f)))

                        GlyphButton(
                            glyph = PlayerGlyph.Queue,
                            description = "播放队列",
                            width = s(36f),
                            height = s(31f),
                            radius = s(11f),
                            iconSize = s(19f),
                            background = PlayerColors.Pale.copy(alpha = 0.82f),
                            tint = PlayerColors.Ink
                        )
                    }

                    Spacer(Modifier.height(s(20f)))

                    AlbumArtwork(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(s(12f))),
                        unit = unit
                    )

                    Spacer(Modifier.height(s(22f)))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(s(45f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(s(1f))
                        ) {
                            Text(
                                text = mockTrack.title,
                                color = PlayerColors.Ink,
                                fontSize = (19f * unit).sp,
                                lineHeight = (23f * unit).sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = mockTrack.artist,
                                color = PlayerColors.Secondary,
                                fontSize = (14f * unit).sp,
                                lineHeight = (18f * unit).sp
                            )
                        }

                        GlyphButton(
                            glyph = PlayerGlyph.Lyrics,
                            description = "查看歌词",
                            width = s(36f),
                            height = s(35f),
                            radius = s(17f),
                            iconSize = s(21f),
                            background = PlayerColors.Pale.copy(alpha = 0.94f),
                            tint = PlayerColors.Ink
                        )

                        Spacer(Modifier.width(s(2f)))

                        IconButton(
                            onClick = {},
                            modifier = Modifier
                                .size(s(35f))
                                .background(
                                    PlayerColors.Pale.copy(alpha = 0.94f),
                                    RoundedCornerShape(
                                        topStart = s(7f),
                                        topEnd = s(17f),
                                        bottomEnd = s(17f),
                                        bottomStart = s(7f)
                                    )
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "更多选项",
                                modifier = Modifier.size(s(19f)),
                                tint = PlayerColors.Ink
                            )
                        }
                    }

                    Spacer(Modifier.height(s(13f)))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(s(16f))
                            .semantics {
                                contentDescription = "播放进度，点击调整"
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { position ->
                                    progress = (
                                        position.x / size.width.toFloat()
                                    ).coerceIn(0f, 1f)
                                }
                            }
                    ) {
                        val y = size.height / 2f
                        val radius = 6f * unit.dp.toPx()
                        val x = radius +
                            (size.width - radius * 2f) * progress

                        drawLine(
                            color = PlayerColors.Track,
                            start = Offset(radius, y),
                            end = Offset(size.width - 1.dp.toPx(), y),
                            strokeWidth = s(3f).toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = PlayerColors.DeepGreen,
                            start = Offset(radius, y),
                            end = Offset(x, y),
                            strokeWidth = s(3f).toPx(),
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = PlayerColors.DeepGreen,
                            radius = radius,
                            center = Offset(x, y)
                        )
                        drawCircle(
                            color = PlayerColors.Secondary,
                            radius = s(1f).toPx(),
                            center = Offset(size.width - s(1f).toPx(), y)
                        )
                    }

                    Spacer(Modifier.height(s(7f)))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(s(19f)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatTime(
                                (progress * mockTrack.durationSeconds).roundToInt()
                            ),
                            color = PlayerColors.Ink,
                            fontSize = (10f * unit).sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (0.25f * unit).sp
                        )

                        Text(
                            text = "HI-RES LOSSLESS",
                            color = PlayerColors.Secondary,
                            fontSize = (8.5f * unit).sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = (0.2f * unit).sp,
                            modifier = Modifier
                                .background(
                                    PlayerColors.Track.copy(alpha = 0.28f),
                                    RoundedCornerShape(s(9f))
                                )
                                .padding(
                                    horizontal = s(8f),
                                    vertical = s(2f)
                                )
                        )

                        Text(
                            text = formatTime(mockTrack.durationSeconds),
                            color = PlayerColors.Ink,
                            fontSize = (10f * unit).sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(s(22f)))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = s(9f)),
                        horizontalArrangement = Arrangement.spacedBy(s(5f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlyphButton(
                            glyph = PlayerGlyph.Previous,
                            description = "上一首",
                            width = s(73f),
                            height = s(58f),
                            radius = s(29f),
                            iconSize = s(22f),
                            background = PlayerColors.DeepGreen,
                            tint = Color(0xFFE0F3E9),
                            modifier = Modifier.weight(1f),
                            onClick = { progress = 0f }
                        )

                        GlyphButton(
                            glyph = if (playing) {
                                PlayerGlyph.Pause
                            } else {
                                PlayerGlyph.Play
                            },
                            description = if (playing) "暂停" else "播放",
                            width = s(74f),
                            height = s(58f),
                            radius = s(19f),
                            iconSize = s(25f),
                            background = PlayerColors.Blue,
                            tint = PlayerColors.Navy,
                            modifier = Modifier.weight(1f),
                            onClick = { playing = !playing }
                        )

                        GlyphButton(
                            glyph = PlayerGlyph.Next,
                            description = "下一首",
                            width = s(73f),
                            height = s(58f),
                            radius = s(29f),
                            iconSize = s(22f),
                            background = PlayerColors.DeepGreen,
                            tint = Color(0xFFE0F3E9),
                            modifier = Modifier.weight(1f),
                            onClick = { progress = 0f }
                        )
                    }

                    Spacer(Modifier.height(s(16f)))

                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(s(210f))
                            .height(s(49f))
                            .clip(RoundedCornerShape(s(26f)))
                            .background(PlayerColors.Pale.copy(alpha = 0.9f))
                            .border(
                                width = s(3f),
                                color = PlayerColors.PaleBorder.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(s(26f))
                            )
                            .padding(PaddingValues(s(5f))),
                        horizontalArrangement = Arrangement.spacedBy(s(4f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            Triple(PlayerGlyph.Shuffle, "随机播放", shuffle),
                            Triple(PlayerGlyph.Repeat, "循环播放", repeat),
                            Triple(PlayerGlyph.Heart, "收藏", favorite)
                        ).forEach { (glyph, description, selected) ->
                            GlyphButton(
                                glyph = glyph,
                                description = description,
                                width = s(62f),
                                height = s(39f),
                                radius = s(7f),
                                iconSize = s(20f),
                                background = if (selected) {
                                    Color(0xFFB4D4C8)
                                } else {
                                    Color(0xFFC1D9D0)
                                },
                                tint = if (selected) {
                                    PlayerColors.DeepGreen
                                } else {
                                    Color(0xFF163E34)
                                },
                                modifier = Modifier.weight(1f),
                                filled = glyph == PlayerGlyph.Heart && favorite,
                                onClick = {
                                    when (glyph) {
                                        PlayerGlyph.Shuffle -> shuffle = !shuffle
                                        PlayerGlyph.Repeat -> repeat = !repeat
                                        PlayerGlyph.Heart -> favorite = !favorite
                                        else -> Unit
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlyphButton(
    glyph: PlayerGlyph,
    description: String,
    width: Dp,
    height: Dp,
    radius: Dp,
    iconSize: Dp,
    background: Color,
    tint: Color,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    onClick: () -> Unit = {}
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(background)
            .semantics {
                contentDescription = description
                role = Role.Button
            }
    ) {
        Canvas(Modifier.size(iconSize)) {
            scale(
                scaleX = size.width / 24f,
                scaleY = size.height / 24f,
                pivot = Offset.Zero
            ) {
                drawGlyph(glyph, tint, filled)
            }
        }
    }
}

private fun DrawScope.drawGlyph(
    glyph: PlayerGlyph,
    tint: Color,
    filled: Boolean
) {
    fun line(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        width: Float = 1.65f
    ) {
        drawLine(
            color = tint,
            start = Offset(x1, y1),
            end = Offset(x2, y2),
            strokeWidth = width,
            cap = StrokeCap.Round
        )
    }

    fun outline(path: Path) {
        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = 1.65f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }

    when (glyph) {
        PlayerGlyph.Play -> {
            drawPath(
                Path().apply {
                    moveTo(8f, 5f)
                    lineTo(19f, 12f)
                    lineTo(8f, 19f)
                    close()
                },
                tint
            )
        }

        PlayerGlyph.Pause -> {
            line(8f, 6.5f, 8f, 17.5f, 4f)
            line(16f, 6.5f, 16f, 17.5f, 4f)
        }

        PlayerGlyph.Previous,
        PlayerGlyph.Next -> {
            val next = glyph == PlayerGlyph.Next
            drawPath(
                Path().apply {
                    if (next) {
                        moveTo(7f, 6.5f)
                        lineTo(15f, 12f)
                        lineTo(7f, 17.5f)
                    } else {
                        moveTo(17f, 6.5f)
                        lineTo(9f, 12f)
                        lineTo(17f, 17.5f)
                    }
                    close()
                },
                tint
            )
            val x = if (next) 18f else 6f
            line(x, 7f, x, 17f, 2.7f)
        }

        PlayerGlyph.Queue -> {
            line(4f, 6f, 14f, 6f)
            line(4f, 10f, 14f, 10f)
            line(4f, 14f, 10f, 14f)
            line(18f, 5f, 18f, 16f)
            line(18f, 5f, 21f, 4f)
            drawOval(tint, Offset(13.5f, 14.5f), Size(5f, 3.5f))
        }

        PlayerGlyph.Devices -> {
            outline(
                Path().apply {
                    moveTo(11f, 20f)
                    lineTo(5f, 20f)
                    lineTo(5f, 4f)
                    lineTo(14f, 4f)
                    lineTo(14f, 8f)
                }
            )
            line(8f, 6.5f, 10.5f, 6.5f, 1f)
            outline(
                Path().apply {
                    moveTo(12f, 10f)
                    lineTo(9f, 12f)
                    lineTo(9f, 16f)
                    lineTo(12f, 16f)
                    lineTo(15f, 19f)
                    lineTo(15f, 9f)
                    close()
                }
            )
            drawArc(
                color = tint,
                startAngle = -55f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(12f, 9f),
                size = Size(8f, 10f),
                style = Stroke(1.4f, cap = StrokeCap.Round)
            )
        }

        PlayerGlyph.Lyrics -> {
            outline(
                Path().apply {
                    moveTo(15f, 5f)
                    lineTo(4f, 5f)
                    lineTo(4f, 18f)
                    lineTo(8f, 15f)
                    lineTo(15f, 15f)
                    close()
                }
            )
            line(7f, 8f, 12f, 8f)
            line(7f, 11f, 10f, 11f)
            line(19f, 3f, 19f, 11f)
            line(19f, 3f, 22f, 2f)
            drawOval(tint, Offset(15.5f, 10f), Size(4f, 3f))
        }

        PlayerGlyph.Shuffle -> {
            outline(
                Path().apply {
                    moveTo(5f, 6f)
                    cubicTo(10f, 6f, 13f, 18f, 19f, 18f)
                    moveTo(16f, 15f)
                    lineTo(19f, 18f)
                    lineTo(19f, 14f)
                    moveTo(5f, 18f)
                    lineTo(8f, 15f)
                    moveTo(11f, 10f)
                    cubicTo(14f, 6f, 16f, 6f, 19f, 6f)
                    moveTo(15f, 5f)
                    lineTo(19f, 6f)
                    lineTo(18f, 10f)
                }
            )
        }

        PlayerGlyph.Repeat -> {
            outline(
                Path().apply {
                    moveTo(6f, 10f)
                    lineTo(6f, 7f)
                    lineTo(18f, 7f)
                    moveTo(15f, 4f)
                    lineTo(18f, 7f)
                    lineTo(15f, 10f)
                    moveTo(18f, 14f)
                    lineTo(18f, 17f)
                    lineTo(6f, 17f)
                    moveTo(9f, 14f)
                    lineTo(6f, 17f)
                    lineTo(9f, 20f)
                }
            )
        }

        PlayerGlyph.Heart -> {
            val heart = Path().apply {
                moveTo(12f, 19f)
                cubicTo(9f, 17f, 4f, 13f, 4f, 9f)
                cubicTo(4f, 4f, 10f, 3f, 12f, 7f)
                cubicTo(14f, 3f, 20f, 4f, 20f, 9f)
                cubicTo(20f, 13f, 15f, 17f, 12f, 19f)
                close()
            }
            if (filled) drawPath(heart, tint) else outline(heart)
        }
    }
}

@Composable
private fun AlbumArtwork(
    modifier: Modifier,
    unit: Float
) {
    Box(
        modifier = modifier.background(Color(0xFF355E50))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            scale(
                scaleX = size.width / 250f,
                scaleY = size.height / 250f,
                pivot = Offset.Zero
            ) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF426B5B),
                            Color(0xFF537E6D),
                            Color(0xFF264D40)
                        ),
                        startY = 0f,
                        endY = 250f
                    ),
                    size = Size(250f, 250f)
                )

                drawPath(
                    path = Path().apply {
                        moveTo(0f, 174f)
                        cubicTo(40f, 165f, 57f, 174f, 91f, 172f)
                        cubicTo(137f, 171f, 162f, 147f, 198f, 158f)
                        lineTo(250f, 169f)
                        lineTo(250f, 250f)
                        lineTo(0f, 250f)
                        close()
                    },
                    color = Color(0xFF31574A)
                )

                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFF587B66),
                            Color(0xFF204D40),
                            Color(0xFF547D69)
                        ),
                        startY = 178f,
                        endY = 250f
                    ),
                    topLeft = Offset(0f, 178f),
                    size = Size(250f, 72f)
                )

                // 水面使用固定坐标，保证预览与运行时结果一致。
                repeat(29) { index ->
                    val y = 180f + index * 2.3f
                    val x = ((index * 47) % 190).toFloat() - 12f
                    drawLine(
                        color = if (index % 2 == 0) {
                            Color(0xFF143D32).copy(alpha = 0.52f)
                        } else {
                            Color(0xFF87A28C).copy(alpha = 0.22f)
                        },
                        start = Offset(x, y),
                        end = Offset(x + 35f + index % 6 * 15f, y),
                        strokeWidth = if (index % 4 == 0) 2f else 0.7f
                    )
                }

                drawPath(
                    Path().apply {
                        moveTo(215f, 48f)
                        cubicTo(227f, 88f, 207f, 112f, 222f, 149f)
                        lineTo(228f, 189f)
                        lineTo(243f, 189f)
                        cubicTo(235f, 146f, 248f, 110f, 245f, 66f)
                        close()
                    },
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF1A372C),
                            Color(0xFF6D937A),
                            Color(0xFF214535)
                        ),
                        startX = 213f,
                        endX = 248f
                    )
                )

                drawOval(
                    Color(0xFF08281F),
                    Offset(223f, 124f),
                    Size(10f, 35f)
                )

                val rightCanopy = listOf(
                    Triple(151f, 24f, 22f),
                    Triple(172f, 12f, 25f),
                    Triple(196f, 19f, 34f),
                    Triple(221f, 20f, 32f),
                    Triple(244f, 27f, 27f),
                    Triple(226f, 48f, 30f),
                    Triple(248f, 68f, 22f)
                )
                rightCanopy.forEach { (x, y, radius) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF85A88A),
                                Color(0xFF305743),
                                Color(0xFF0B2C23)
                            ),
                            center = Offset(x - radius * 0.35f, y - radius * 0.6f),
                            radius = radius * 1.6f
                        ),
                        radius = radius,
                        center = Offset(x, y)
                    )
                }

                drawOval(
                    Color(0xFF021B15),
                    Offset(189f, 14f),
                    Size(33f, 34f)
                )

                drawPath(
                    Path().apply {
                        moveTo(4f, 81f)
                        lineTo(13f, 81f)
                        lineTo(14f, 167f)
                        lineTo(7f, 177f)
                        close()
                    },
                    Color(0xFF466C53)
                )

                listOf(
                    Triple(6f, 55f, 12f),
                    Triple(17f, 66f, 15f),
                    Triple(28f, 80f, 19f),
                    Triple(8f, 85f, 21f),
                    Triple(24f, 96f, 13f)
                ).forEach { (x, y, radius) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                Color(0xFF94BB96),
                                Color(0xFF416D50),
                                Color(0xFF143E2D)
                            ),
                            center = Offset(x - 5f, y - 7f),
                            radius = radius * 1.5f
                        ),
                        radius = radius,
                        center = Offset(x, y)
                    )
                }

                drawOval(
                    Color(0xFF062C20),
                    Offset(18f, 53f),
                    Size(13f, 17f)
                )

                drawRect(
                    Color(0xFF507967),
                    Offset(0f, 133f),
                    Size(53f, 38f)
                )
                drawRect(
                    Color(0xFF173F32),
                    Offset(3f, 139f),
                    Size(26f, 31f)
                )
                drawPath(
                    Path().apply {
                        moveTo(0f, 131f)
                        lineTo(30f, 109f)
                        lineTo(61f, 133f)
                        close()
                    },
                    Color(0xFF719480)
                )
                drawPath(
                    Path().apply {
                        moveTo(29f, 123f)
                        quadraticTo(27f, 116f, 36f, 108f)
                        quadraticTo(38f, 121f, 48f, 116f)
                        lineTo(68f, 137f)
                        quadraticTo(61f, 149f, 50f, 132f)
                        close()
                    },
                    Color(0xFF092C23)
                )

                // 男性人物的深绿色轮廓。
                drawOval(
                    Color(0xFF1D362B),
                    Offset(121f, 68f),
                    Size(12f, 17f)
                )
                drawPath(
                    Path().apply {
                        moveTo(122f, 82f)
                        lineTo(134f, 83f)
                        lineTo(140f, 123f)
                        lineTo(133f, 158f)
                        lineTo(137f, 195f)
                        lineTo(129f, 198f)
                        lineTo(123f, 156f)
                        lineTo(119f, 193f)
                        lineTo(112f, 195f)
                        lineTo(115f, 144f)
                        lineTo(115f, 103f)
                        close()
                    },
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF263F31),
                            Color(0xFF6E8970),
                            Color(0xFF233F32)
                        ),
                        startX = 112f,
                        endX = 140f
                    )
                )
                drawLine(
                    Color(0xFFA1AD86),
                    Offset(135f, 96f),
                    Offset(131f, 129f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )

                // 粉色裙装人物及水面倒影。
                drawPath(
                    Path().apply {
                        moveTo(108f, 197f)
                        lineTo(124f, 197f)
                        lineTo(119f, 239f)
                        lineTo(111f, 235f)
                        close()
                    },
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFB87883).copy(alpha = 0.34f),
                            Color(0xFFB87883).copy(alpha = 0f)
                        ),
                        startY = 197f,
                        endY = 241f
                    )
                )

                drawOval(
                    Color(0xFF402C30),
                    Offset(109f, 83f),
                    Size(14f, 19f)
                )
                drawOval(
                    Color(0xFFD98B98),
                    Offset(111f, 88f),
                    Size(10f, 13f)
                )
                drawPath(
                    Path().apply {
                        moveTo(109f, 97f)
                        quadraticTo(118f, 95f, 123f, 104f)
                        lineTo(121f, 124f)
                        lineTo(130f, 156f)
                        quadraticTo(116f, 162f, 100f, 151f)
                        lineTo(110f, 124f)
                        lineTo(106f, 108f)
                        close()
                    },
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF9D3F63),
                            Color(0xFFE89BAD),
                            Color(0xFFC26383)
                        ),
                        startX = 100f,
                        endX = 130f
                    )
                )
                drawPath(
                    Path().apply {
                        moveTo(111f, 104f)
                        quadraticTo(107f, 114f, 119f, 120f)
                        lineTo(125f, 107f)
                    },
                    Color(0xFFDA8FA1),
                    style = Stroke(
                        width = 5f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    Path().apply {
                        moveTo(110f, 157f)
                        lineTo(110f, 178f)
                        lineTo(114f, 199f)
                        lineTo(122f, 201f)
                        moveTo(120f, 159f)
                        lineTo(119f, 179f)
                        lineTo(116f, 195f)
                        lineTo(125f, 198f)
                    },
                    Color(0xFFD68397),
                    style = Stroke(
                        width = 4.5f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                drawOval(
                    Color(0xFF122F27).copy(alpha = 0.6f),
                    Offset(106f, 200f),
                    Size(32f, 3f)
                )

                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0xFF173F33).copy(alpha = 0.4f)
                        ),
                        startY = 210f,
                        endY = 250f
                    ),
                    topLeft = Offset(0f, 210f),
                    size = Size(250f, 40f)
                )
            }
        }

        Text(
            text = "H U S N",
            color = Color(0xFFDEE5D5),
            fontSize = (13f * unit).sp,
            fontWeight = FontWeight.Light,
            letterSpacing = (3.4f * unit).sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = (28f * unit).dp)
        )

        Text(
            text = "A N U V  J A I N",
            color = Color(0xFFC1D0B9),
            fontSize = (6.5f * unit).sp,
            letterSpacing = (1.1f * unit).sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = (13f * unit).dp)
        )
    }
}

private fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val remainder = seconds % 60
    return minutes.toString().padStart(2, '0') +
        ":" +
        remainder.toString().padStart(2, '0')
}

@Preview(
    name = "Husn Player",
    showBackground = true,
    showSystemUi = true,
    widthDp = 286,
    heightDp = 581
)
@Composable
private fun HusnPlayerPreview() {
    HusnPlayerScreen()
}
```

1. **布局与安全区**：以原图 `286 × 581` 为比例基准，横向留白 `18dp`、封面圆角 `12dp`、播放按钮高 `58dp`；使用 `safeDrawing` 避让系统栏，内容超出时可纵向滚动。系统栏会占用预览高度。
2. **配色与控件**：按截图视觉取样近似匹配薄荷绿背景、深绿按钮 `#0F6B59`、浅蓝暂停键 `#A8CDDD`，底部胶囊采用半透明填充与浅色描边。未经原始图片像素读取，不能保证色值完全一致。
3. **封面与图标**：封面通过 Canvas 绘制绿色树林、水面、人物及粉色裙装占位，保留原图视觉重心；折叠与更多按钮使用 Material Icons，其余图形使用 Canvas。播放、收藏、循环、随机及点击调整进度均包含本地状态交互。