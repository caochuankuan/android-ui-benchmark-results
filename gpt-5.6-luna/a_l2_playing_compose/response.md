```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HusnPlayerPage()
        }
    }
}

private val MintBackground = Color(0xFF9BD9C7)
private val DeepGreen = Color(0xFF075F50)
private val SoftGreen = Color(0xFFB7E7D8)
private val ArtworkDark = Color(0xFF193D38)

@Composable
fun HusnPlayerPage() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MintBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                TopBar()
                Spacer(modifier = Modifier.height(12.dp))

                Artwork()
                Spacer(modifier = Modifier.height(22.dp))

                TrackInfo()
                Spacer(modifier = Modifier.height(12.dp))

                ProgressSection()
                Spacer(modifier = Modifier.height(20.dp))

                PlaybackControls()
                Spacer(modifier = Modifier.height(17.dp))

                SecondaryControls()
                Spacer(modifier = Modifier.height(8.dp))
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
        RoundIconButton(
            icon = Icons.Filled.KeyboardArrowDown,
            contentDescription = "Collapse",
            background = Color(0xFFD1EFE5),
            iconTint = DeepGreen,
            size = 34.dp
        )

        Text(
            text = "Now Playing",
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp),
            color = DeepGreen,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        RoundIconButton(
            icon = Icons.Filled.QueueMusic,
            contentDescription = "Queue",
            background = Color(0xFFD1EFE5),
            iconTint = DeepGreen,
            size = 35.dp
        )

        Spacer(modifier = Modifier.width(5.dp))

        RoundIconButton(
            icon = Icons.Filled.Tune,
            contentDescription = "Settings",
            background = Color(0xFFD1EFE5),
            iconTint = DeepGreen,
            size = 35.dp
        )
    }
}

@Composable
private fun Artwork() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(14.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / 247f
            val scaleY = size.height / 247f

            drawArtwork(scaleX, scaleY)
        }
    }
}

private fun DrawScope.drawArtwork(scaleX: Float, scaleY: Float) {
    val sx = scaleX
    val sy = scaleY

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF436E62),
                Color(0xFF6E9D8C),
                Color(0xFF234943)
            )
        ),
        size = size
    )

    drawRect(
        color = Color(0xFF789F91).copy(alpha = 0.45f),
        topLeft = Offset(0f, 151f * sy),
        size = Size(size.width, 46f * sy)
    )

    drawRect(
        color = Color(0xFF1C4943).copy(alpha = 0.76f),
        topLeft = Offset(0f, 198f * sy),
        size = Size(size.width, 49f * sy)
    )

    drawOval(
        color = Color(0xFFB0D0BC).copy(alpha = 0.65f),
        topLeft = Offset(-18f * sx, 39f * sy),
        size = Size(63f * sx, 70f * sy)
    )
    drawOval(
        color = Color(0xFF1D5149),
        topLeft = Offset(-11f * sx, 54f * sy),
        size = Size(37f * sx, 37f * sy)
    )
    drawOval(
        color = Color(0xFF102F2D),
        topLeft = Offset(13f * sx, 65f * sy),
        size = Size(30f * sx, 14f * sy)
    )

    drawOval(
        color = Color(0xFF315E53),
        topLeft = Offset(159f * sx, 3f * sy),
        size = Size(99f * sx, 86f * sy)
    )
    drawOval(
        color = Color(0xFF102F2D),
        topLeft = Offset(184f * sx, 10f * sy),
        size = Size(44f * sx, 37f * sy)
    )
    drawOval(
        color = Color(0xFF8DB4A1).copy(alpha = 0.7f),
        topLeft = Offset(142f * sx, -8f * sy),
        size = Size(36f * sx, 32f * sy)
    )
    drawOval(
        color = Color(0xFF244D45),
        topLeft = Offset(218f * sx, 46f * sy),
        size = Size(41f * sx, 113f * sy)
    )

    val trunk = Path().apply {
        moveTo(218f * sx, 30f * sy)
        cubicTo(210f * sx, 80f * sy, 223f * sx, 119f * sy, 208f * sx, 174f * sy)
        lineTo(228f * sx, 174f * sy)
        cubicTo(235f * sx, 117f * sy, 231f * sx, 75f * sy, 240f * sx, 25f * sy)
        close()
    }
    drawPath(trunk, color = Color(0xFF315B51))

    drawOval(
        color = Color(0xFF0E302D),
        topLeft = Offset(219f * sx, 116f * sy),
        size = Size(13f * sx, 29f * sy)
    )

    drawRect(
        color = Color(0xFF102F2D).copy(alpha = 0.65f),
        topLeft = Offset(0f, 185f * sy),
        size = Size(size.width, 4f * sy)
    )

    drawLine(
        color = Color(0xFF9EC5B2).copy(alpha = 0.3f),
        start = Offset(0f, 206f * sy),
        end = Offset(size.width, 206f * sy),
        strokeWidth = 2f * sy
    )

    drawOval(
        color = Color(0xFF0D2928).copy(alpha = 0.7f),
        topLeft = Offset(93f * sx, 218f * sy),
        size = Size(72f * sx, 6f * sy)
    )

    drawPerson(sx, sy)

    drawTextLike("H  U  S  N", Offset(89f * sx, 42f * sy), 11f * sx)
    drawTextLike("ANUV JAIN", Offset(95f * sx, 230f * sy), 7f * sx)
}

private fun DrawScope.drawPerson(sx: Float, sy: Float) {
    drawOval(
        color = Color(0xFF1A3030),
        topLeft = Offset(119f * sx, 68f * sy),
        size = Size(11f * sx, 13f * sy)
    )

    val hair = Path().apply {
        moveTo(117f * sx, 75f * sy)
        lineTo(125f * sx, 70f * sy)
        lineTo(131f * sx, 78f * sy)
        lineTo(125f * sx, 92f * sy)
        lineTo(117f * sx, 87f * sy)
        close()
    }
    drawPath(hair, color = Color(0xFF172D2C))

    drawOval(
        color = Color(0xFFD78388),
        topLeft = Offset(119f * sx, 81f * sy),
        size = Size(14f * sx, 27f * sy)
    )

    val dress = Path().apply {
        moveTo(119f * sx, 99f * sy)
        lineTo(131f * sx, 98f * sy)
        lineTo(139f * sx, 146f * sy)
        lineTo(112f * sx, 146f * sy)
        close()
    }
    drawPath(
        path = dress,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFE78A9B), Color(0xFFB94C70))
        )
    )

    drawLine(
        color = Color(0xFFD78388),
        start = Offset(122f * sx, 143f * sy),
        end = Offset(119f * sx, 190f * sy),
        strokeWidth = 5f * sx,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFD78388),
        start = Offset(132f * sx, 143f * sy),
        end = Offset(135f * sx, 189f * sy),
        strokeWidth = 5f * sx,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF172D2C),
        start = Offset(119f * sx, 190f * sy),
        end = Offset(113f * sx, 191f * sy),
        strokeWidth = 2f * sx,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF172D2C),
        start = Offset(135f * sx, 189f * sy),
        end = Offset(143f * sx, 191f * sy),
        strokeWidth = 2f * sx,
        cap = StrokeCap.Round
    )

    drawLine(
        color = Color(0xFFD78388),
        start = Offset(120f * sx, 105f * sy),
        end = Offset(112f * sx, 121f * sy),
        strokeWidth = 4f * sx,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFD78388),
        start = Offset(132f * sx, 105f * sy),
        end = Offset(143f * sx, 116f * sy),
        strokeWidth = 4f * sx,
        cap = StrokeCap.Round
    )

    drawLine(
        color = Color(0xFF263D3A),
        start = Offset(141f * sx, 85f * sy),
        end = Offset(137f * sx, 125f * sy),
        strokeWidth = 3f * sx,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawTextLike(text: String, position: Offset, textSize: Float) {
    val step = textSize * 0.9f
    text.forEachIndexed { index, character ->
        if (character != ' ') {
            drawCircle(
                color = Color(0xFFD4E3D7).copy(alpha = 0.78f),
                radius = textSize * 0.28f,
                center = Offset(position.x + index * step, position.y)
            )
        }
    }
}

@Composable
private fun TrackInfo() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Husn",
                color = DeepGreen,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Anuv Jain",
                color = Color(0xFF367B6B),
                fontSize = 14.sp
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFFD5EFE6))
                .padding(horizontal = 3.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {},
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.QueueMusic,
                    contentDescription = "Add to playlist",
                    tint = DeepGreen,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = {},
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More",
                    tint = DeepGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ProgressSection() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.Center)
                    .background(Color(0xFF55A996))
            )
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .align(Alignment.CenterStart)
                    .clip(CircleShape)
                    .background(DeepGreen)
            )
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .align(Alignment.CenterEnd)
                    .clip(CircleShape)
                    .background(DeepGreen)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "00:04",
                color = DeepGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = "HI-RES LOSSLESS",
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF77C5B0))
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                color = Color(0xFF327C6B),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "03:37",
                color = DeepGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PlaybackControls() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleControl(
            icon = Icons.Filled.SkipPrevious,
            description = "Previous",
            background = Color(0xFF08725D),
            tint = Color.White,
            size = 74.dp
        )

        CircleControl(
            icon = Icons.Filled.Pause,
            description = "Pause",
            background = Color(0xFFA9D4E9),
            tint = Color(0xFF092F38),
            size = 74.dp
        )

        CircleControl(
            icon = Icons.Filled.SkipNext,
            description = "Next",
            background = Color(0xFF08725D),
            tint = Color.White,
            size = 74.dp
        )
    }
}

@Composable
private fun SecondaryControls() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .shadow(2.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFFD5EFE8))
            .border(2.dp, Color(0xFFE6F5F0), RoundedCornerShape(28.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        IconButton(onClick = {}, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = Icons.Filled.Shuffle,
                contentDescription = "Shuffle",
                tint = DeepGreen,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(onClick = {}, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = Icons.Filled.Repeat,
                contentDescription = "Repeat",
                tint = DeepGreen,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(onClick = {}, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = Icons.Filled.FavoriteBorder,
                contentDescription = "Favorite",
                tint = DeepGreen,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    background: Color,
    iconTint: Color,
    size: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CircleControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    background: Color,
    tint: Color,
    size: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    backgroundColor = 0xFF9BD9C7
)
@Composable
private fun HusnPlayerPagePreview() {
    HusnPlayerPage()
}
```

关键还原细节：

1. 使用薄荷绿色渐变背景、深绿色文字与按钮，并通过 `statusBarsPadding()`、`navigationBarsPadding()` 保证系统安全区适配。  
2. 专辑封面使用 `Canvas` 绘制森林、树木、水面倒影及人物轮廓，外层采用 `14.dp` 圆角裁剪。  
3. 播放区按设计图还原了进度条、无损音质标签、三组圆形播放按钮以及底部胶囊形功能栏。