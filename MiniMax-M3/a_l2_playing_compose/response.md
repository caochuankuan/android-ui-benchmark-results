```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

private val FrameBackground = Color(0xFF08110E)
private val AppBackground = Color(0xFFA8CDBD)
private val LightControl = Color(0xFFD1E2DA)
private val PrimaryGreen = Color(0xFF106B59)
private val PrimaryText = Color(0xFF286A5C)
private val SecondaryText = Color(0xFF3D796B)
private val PauseBlue = Color(0xFFAEC1DF)
private val ProgressGreen = Color(0xFF65A18F)
private val QualityBackground = Color(0xFF91B8A8)
private val UtilityBackground = Color(0xFFCCD8D2)
private val UtilityDivider = Color(0xFFB8CAC1)
private val UtilityIcon = Color(0xFF294A42)

private data class PlayerTrack(
    val title: String,
    val artist: String,
    val albumLabel: String,
    val elapsed: String,
    val duration: String,
    val qualityLabel: String
)

private val mockTrack = PlayerTrack(
    title = "Husn",
    artist = "Anuv Jain",
    albumLabel = "H U S N",
    elapsed = "00:04",
    duration = "03:37",
    qualityLabel = "HI-RES LOSSLESS"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        setContent {
            MusicPlayerScreen()
        }
    }
}

@Composable
fun MusicPlayerScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FrameBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val designWidth = 300.dp
                val designHeight = 577.dp
                val designScale = minOf(
                    maxWidth / designWidth,
                    maxHeight / designHeight
                )

                Box(
                    modifier = Modifier
                        .size(designWidth, designHeight)
                        .graphicsLayer {
                            scaleX = designScale
                            scaleY = designScale
                            transformOrigin = TransformOrigin.Center
                        }
                        .clip(RoundedCornerShape(26.dp))
                        .background(AppBackground)
                ) {
                    PlayerLayout()
                }
            }
        }
    }
}

@Composable
private fun PlayerLayout() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HeaderBar(
            modifier = Modifier
                .fillMaxWidth()
                .height(63.dp)
        )

        AlbumArtwork(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 19.dp, end = 22.dp)
                .height(247.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        SongInformation(
            modifier = Modifier
                .fillMaxWidth()
                .height(43.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        ProgressTrack(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        TimeAndQuality(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
        )

        Spacer(modifier = Modifier.height(22.dp))

        PlaybackControls(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        UtilityControls(
            modifier = Modifier
                .width(220.dp)
                .height(45.dp)
                .offset(x = (-2.5).dp)
        )

        Spacer(modifier = Modifier.height(9.dp))
    }
}

@Composable
private fun HeaderBar(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .offset(x = 14.dp, y = 8.dp)
                .size(32.dp)
                .clip(CircleShape)
                .background(LightControl),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "收起播放器",
                modifier = Modifier.size(20.dp),
                tint = PrimaryText
            )
        }

        TextLabel(
            text = "Now Playing",
            modifier = Modifier
                .offset(x = 63.dp, y = 20.dp),
            color = PrimaryText,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-20).dp, y = 12.dp)
                .width(80.dp)
                .height(31.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp, 31.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(LightControl),
                contentAlignment = Alignment.Center
            ) {
                HeaderDeviceIcon()
            }

            Box(
                modifier = Modifier
                    .offset(x = (-1).dp)
                    .size(40.dp, 31.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(LightControl),
                contentAlignment = Alignment.Center
            ) {
                HeaderQueueIcon()
            }
        }
    }
}

@Composable
private fun TextLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight = FontWeight.Normal
) {
    androidx.compose.material3.Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight
    )
}

@Composable
private fun HeaderDeviceIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val scaleX = size.width / 40f
        val scaleY = size.height / 31f

        scale(scaleX, scaleY, Offset.Zero) {
            drawRoundRect(
                color = PrimaryText,
                topLeft = Offset(12.5f, 7f),
                size = Size(12f, 16f),
                cornerRadius = CornerRadius(2.2f, 2.2f),
                style = Stroke(width = 1.45f)
            )

            drawLine(
                color = PrimaryText,
                start = Offset(16.5f, 8.5f),
                end = Offset(16.5f, 21.5f),
                strokeWidth = 1f,
                cap = StrokeCap.Round
            )

            drawCircle(
                color = PrimaryText,
                radius = 1.25f,
                center = Offset(18.7f, 17f)
            )

            val wave = Path().apply {
                moveTo(27f, 10f)
                cubicTo(30f, 12.2f, 30f, 18.2f, 27f, 20.5f)
            }

            drawPath(
                path = wave,
                color = PrimaryText,
                style = Stroke(
                    width = 1.35f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            val outerWave = Path().apply {
                moveTo(29.5f, 7.5f)
                cubicTo(34f, 11f, 34f, 19.5f, 29.5f, 23f)
            }

            drawPath(
                path = outerWave,
                color = PrimaryText,
                style = Stroke(
                    width = 1.25f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
private fun HeaderQueueIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val scaleX = size.width / 40f
        val scaleY = size.height / 31f

        scale(scaleX, scaleY, Offset.Zero) {
            drawLine(
                color = PrimaryText,
                start = Offset(10.5f, 9f),
                end = Offset(22.5f, 9f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = PrimaryText,
                start = Offset(10.5f, 14.5f),
                end = Offset(21.5f, 14.5f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = PrimaryText,
                start = Offset(10.5f, 20f),
                end = Offset(18.5f, 20f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )

            drawLine(
                color = PrimaryText,
                start = Offset(28f, 9f),
                end = Offset(28f, 19.5f),
                strokeWidth = 1.55f,
                cap = StrokeCap.Round
            )

            drawCircle(
                color = PrimaryText,
                radius = 2.2f,
                center = Offset(25.6f, 20f)
            )
        }
    }
}

@Composable
private fun AlbumArtwork(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(Color(0xFF506D60))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawAlbumScene()
        }

        TextLabel(
            text = mockTrack.albumLabel,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 28.dp),
            color = Color(0xFFE5E8DF),
            fontSize = 13.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.Medium
        )

        TextLabel(
            text = mockTrack.artist.uppercase(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 15.dp),
            color = Color(0xFFD8DFD5),
            fontSize = 7.5.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun DrawScope.drawAlbumScene() {
    val scaleX = size.width / 259f
    val scaleY = size.height / 247f

    scale(scaleX, scaleY, Offset.Zero) {
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color(0xFF4F6C5F),
                    0.53f to Color(0xFF668371),
                    1f to Color(0xFF3D584C)
                ),
                startY = 0f,
                endY = 247f
            ),
            size = Size(259f, 247f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x367C9A8B),
                    Color(0x007C9A8B)
                ),
                center = Offset(113f, 112f),
                radius = 98f
            ),
            radius = 98f,
            center = Offset(113f, 112f)
        )

        val distantTrees = Path().apply {
            moveTo(47f, 178f)
            lineTo(51f, 138f)
            lineTo(57f, 119f)
            lineTo(63f, 145f)
            lineTo(68f, 118f)
            lineTo(75f, 101f)
            lineTo(80f, 137f)
            lineTo(88f, 124f)
            lineTo(93f, 155f)
            lineTo(101f, 132f)
            lineTo(107f, 112f)
            lineTo(112f, 148f)
            lineTo(122f, 130f)
            lineTo(129f, 157