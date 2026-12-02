```kotlin
package com.example.uireplica

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DeepGreen = Color(0xFF075A49)
private val ControlGreen = Color(0xFF096B57)
private val PaleMint = Color(0xFFD4ECE4)
private val Ink = Color(0xFF173B38)

private data class MockTrack(
    val title: String,
    val artist: String,
    val duration: String,
    val elapsed: String
)

private val previewTrack = MockTrack(
    title = "Husn",
    artist = "Anuv Jain",
    duration = "03:37",
    elapsed = "00:04"
)

@Composable
fun HusnNowPlayingScreen(modifier: Modifier = Modifier) {
    val track = previewTrack
    var playing by remember { mutableStateOf(true) }
    var liked by remember { mutableStateOf(false) }
    var shuffled by remember { mutableStateOf(false) }
    var repeating by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0.018f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF86C7B6),
                        Color(0xFFB2DACC),
                        Color(0xFF79BCAA)
                    )
                )
            )
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundIconButton(
                    onClick = {},
                    modifier = Modifier.size(32.dp),
                    background = Color(0xBFE1F1E9)
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = "返回",
                        tint = DeepGreen,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Text(
                    text = "Now Playing",
                    color = DeepGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 16.dp)
                )

                Spacer(Modifier.weight(1f))

                RoundIconButton(
                    onClick = {},
                    modifier = Modifier.size(width = 35.dp, height = 32.dp),
                    background = Color(0xAEE3F0E9),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Icon(
                        Icons.Outlined.LibraryMusic,
                        contentDescription = "音乐库",
                        tint = DeepGreen,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                RoundIconButton(
                    onClick = {},
                    modifier = Modifier.size(width = 35.dp, height = 32.dp),
                    background = Color(0xAEE3F0E9),
                    shape = RoundedCornerShape(7.dp)
                ) {
                    Icon(
                        Icons.Default.PlaylistPlay,
                        contentDescription = "播放队列",
                        tint = DeepGreen,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(246f / 248f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF315D50))
            ) {
                AlbumArtwork(Modifier.fillMaxSize())

                Text(
                    text = "H U S N",
                    color = Color(0xDCE4E9DE),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 29.dp)
                )
                Text(
                    text = "A N U V  J A I N",
                    color = Color(0xB9D8E0D5),
                    fontSize = 6.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = track.title,
                color = Ink,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 1.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = track.artist,
                    color = Color(0xFF47766D),
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                RoundIconButton(
                    onClick = {},
                    modifier = Modifier.size(width = 35.dp, height = 35.dp),
                    background = Color(0xBCE7F2EB),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Outlined.LibraryMusic,
                        contentDescription = "添加到音乐库",
                        tint = DeepGreen,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(2.dp))
                RoundIconButton(
                    onClick = {},
                    modifier = Modifier.size(width = 35.dp, height = 35.dp),
                    background = Color(0xBCE7F2EB),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "更多选项",
                        tint = DeepGreen,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(13.dp)
                    .clickable { progress = if (progress < 0.5f) 0.5f else 0.018f },
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF70AE9E))
                )
                Canvas(Modifier.fillMaxSize()) {
                    val x = size.width * progress
                    drawLine(
                        color = Color(0xFF155E4F),
                        start = Offset(0f, center.y),
                        end = Offset(x, center.y),
                        strokeWidth = 3.dp.toPx()
                    )
                    drawCircle(
                        color = DeepGreen,
                        radius = 6.dp.toPx(),
                        center = Offset(x.coerceAtLeast(6.dp.toPx()), center.y)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(track.elapsed, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                Text(
                    "HI-RES LOSSLESS",
                    color = Color(0xFF286E5D),
                    fontSize = 8.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x4672AF9D))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Text(track.duration, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlaybackButton(
                    onClick = {},
                    modifier = Modifier.size(width = 73.dp, height = 58.dp),
                    background = ControlGreen
                ) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        contentDescription = "上一首",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                PlaybackButton(
                    onClick = { playing = !playing },
                    modifier = Modifier.size(width = 74.dp, height = 58.dp),
                    background = Color(0xFFACD0E3),
                    shape = RoundedCornerShape(19.dp)
                ) {
                    Icon(
                        if (playing) Icons.Default.Pause else Icons.Default.SkipNext,
                        contentDescription = if (playing) "暂停" else "播放",
                        tint = Color(0xFF102C36),
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(Modifier.width(4.dp))
                PlaybackButton(
                    onClick = {},
                    modifier = Modifier.size(width = 73.dp, height = 58.dp),
                    background = ControlGreen
                ) {
                    Icon(
                        Icons.Default.SkipNext,
                        contentDescription = "下一首",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f, fill = false))
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(209.dp)
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xCFE6F3EB))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Triple(Icons.Default.Shuffle, "随机播放", shuffled),
                    Triple(Icons.Default.Repeat, "循环播放", repeating),
                    Triple(Icons.Outlined.FavoriteBorder, "收藏", liked)
                ).forEachIndexed { index, item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                if (item.third) Color(0xFFB8DACC)
                                else Color(0xFFC9DDD7)
                            )
                            .clickable {
                                when (index) {
                                    0 -> shuffled = !shuffled
                                    1 -> repeating = !repeating
                                    else -> liked = !liked
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.first,
                            contentDescription = item.second,
                            tint = Color(0xFF16352F),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundIconButton(
    onClick: () -> Unit,
    modifier: Modifier,
    background: Color,
    shape: androidx.compose.ui.graphics.Shape = CircleShape,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun PlaybackButton(
    onClick: () -> Unit,
    modifier: Modifier,
    background: Color,
    shape: androidx.compose.ui.graphics.Shape = CircleShape,
    content: @Composable () -> Unit
) {
    RoundIconButton(onClick, modifier, background, shape, content)
}

@Composable
private fun AlbumArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        scale(size.width / 246f, size.height / 248f, pivot = Offset.Zero) {
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF173D36),
                        Color(0xFF497568),
                        Color(0xFF315D52),
                        Color(0xFF173E38)
                    ),
                    startY = 0f,
                    endY = 248f
                ),
                size = Size(246f, 248f)
            )

            // Water and the distant horizon.
            drawRect(Color(0xFF28564C), Offset(0f, 166f), Size(246f, 82f))
            drawLine(Color(0xFF83A798).copy(alpha = 0.3f), Offset(0f, 178f), Offset(246f, 177f), 1f)
            for (i in 0..15) {
                val y = 185f + i * 4f
                drawLine(
                    Color(0xFF8AAB9C).copy(alpha = 0.05f + (i % 3) * 0.035f),
                    Offset((i * 43 % 75).toFloat(), y),
                    Offset(246f - (i * 29 % 60), y),
                    1f
                )
            }

            // Left-side tree and small waterside building.
            drawPath(
                Path().apply {
                    moveTo(0f, 127f); lineTo(42f, 127f); lineTo(55f, 119f)
                    lineTo(70f, 129f); lineTo(52f, 134f); lineTo(50f, 174f)
                    lineTo(0f, 174f); close()
                },
                Color(0xFF102E2B)
            )
            drawRect(Color(0xFF668D7C), Offset(4f, 134f), Size(36f, 35f))
            drawLine(Color(0xFF142E2A), Offset(0f, 130f), Offset(52f, 130f), 5f)
            drawLine(Color(0xFF102F2B), Offset(20f, 113f), Offset(20f, 61f), 5f)
            drawLine(Color(0xFF102F2B), Offset(20f, 78f), Offset(38f, 57f), 4f)
            for ((x, y, r) in listOf(
                Triple(6f, 61f, 13f), Triple(23f, 71f, 19f),
                Triple(35f, 53f, 13f), Triple(12f, 94f, 15f)
            )) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color(0xFF729C83), Color(0xFF244E3F), Color(0xFF102D29)),
                        center = Offset(x - 4f, y - 5f),
                        radius = r * 1.5f
                    ),
                    r,
                    Offset(x, y)
                )
            }

            // Right-side tree frames the figure.
            drawPath(
                Path().apply {
                    moveTo(216f, 183f); cubicTo(204f, 144f, 216f, 105f, 202f, 80f)
                    cubicTo(196f, 69f, 180f, 62f, 170f, 58f)
                    lineTo(176f, 47f); cubicTo(204f, 55f, 229f, 80f, 233f, 120f)
                    lineTo(245f, 184f); close()
                },
                Color(0xFF102C29)
            )
            for ((x, y, r) in listOf(
                Triple(158f, 30f, 22f), Triple(180f, 21f, 19f),
                Triple(202f, 32f, 24f), Triple(225f, 47f, 25f),
                Triple(238f, 75f, 19f), Triple(177f, 50f, 22f),
                Triple(211f, 66f, 20f)
            )) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color(0xFF6D9A80), Color(0xFF315D4A), Color(0xFF102E2A)),
                        center = Offset(x - 6f, y - 7f),
                        radius = r * 1.55f
                    ),
                    r,
                    Offset(x, y)
                )
            }

            // The dark figure behind the pink figure.
            drawPath(
                Path().apply {
                    moveTo(122f, 83f); lineTo(131f, 74f); lineTo(137f, 84f)
                    lineTo(138f, 119f); lineTo(145f, 151f); lineTo(139f, 202f)
                    lineTo(131f, 202f); lineTo(129f, 147f); lineTo(124f, 109f)
                    close()
                },
                Color(0xFF243F36)
            )
            drawCircle(Color(0xFF213D35), 7f, Offset(129f, 76f))
            drawLine(Color(0xFF779486), Offset(137f, 98f), Offset(143f, 154f), 2f)

            // Pink dress, head, arms and legs.
            drawCircle(Color(0xFF8B414F), 7f, Offset(117f, 95f))
            drawCircle(Color(0xFFC77382), 5f, Offset(119f, 98f))
            drawPath(
                Path().apply {
                    moveTo(113f, 103f); quadraticTo(124f, 100f, 127f, 112f)
                    lineTo(123f, 132f); lineTo(133f, 154f)
                    quadraticTo(118f, 162f, 99f, 153f)
                    lineTo(108f, 128f); close()
                },
                Color(0xFFD05E76)
            )
            drawPath(
                Path().apply {
                    moveTo(111f, 112f); quadraticTo(105f, 130f, 113f, 141f)
                    lineTo(120f, 137f); lineTo(116f, 120f); close()
                },
                Color(0xFFF08A9A)
            )
            drawLine(Color(0xFFB94E66), Offset(117f, 155f), Offset(114f, 198f), 6f)
            drawLine(Color(0xFFE17C8C), Offset(125f, 155f), Offset(124f, 197f), 6f)
            drawLine(Color(0xFFC15D6E), Offset(112f, 199f), Offset(126f, 202f), 3f)
            drawLine(Color(0xFFE58A99), Offset(123f, 199f), Offset(131f, 203f), 3f)

            // Soft reflections below the figures.
            drawPath(
                Path().apply {
                    moveTo(113f, 205f); lineTo(127f, 205f)
                    lineTo(139f, 246f); lineTo(103f, 246f); close()
                },
                Brush.verticalGradient(
                    listOf(Color(0x5577A090), Color.Transparent),
                    startY = 205f,
                    endY = 246f
                )
            )
            drawLine(Color(0x557FA493), Offset(10f, 219f), Offset(235f, 219f), 1f)
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0x24091F1C), Color.Transparent, Color(0x39091F1C)),
                    startY = 0f,
                    endY = 248f
                ),
                size = Size(246f, 248f)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HusnNowPlayingPreview() {
    MaterialTheme {
        HusnNowPlayingScreen()
    }
}
```

关键还原细节：
1. 使用薄荷绿背景、深绿播放控制和浅蓝色暂停按钮，匹配设计图的主要色彩层次。
2. 封面按接近正方形的比例布局，并用 Canvas 绘制树林、水面与人物剪影。
3. 播放进度、时长标签和底部三段式控制条均保留了原图的紧凑间距。