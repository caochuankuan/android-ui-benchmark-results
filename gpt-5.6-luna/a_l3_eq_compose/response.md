```kotlin
package com.example.uireplica

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val PageBackground = Color(0xFFFAF7FA)
private val TopBarColor = Color(0xFFF0E8F0)
private val CardColor = Color(0xFFF8F1F8)
private val Purple = Color(0xFF7B4185)
private val LightPurple = Color(0xFFF0D2F1)
private val TrackColor = Color(0xFFE4DDE4)
private val TextColor = Color(0xFF242026)
private val MutedText = Color(0xFF4A454B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                EqualizerPage()
            }
        }
    }
}

@Composable
fun EqualizerPage() {
    val presetNames = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ")
    val sliderValues = listOf("-1", "+2", "+4", "+5", "+5")
    val frequencies = listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        TopBar()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            PresetSelector(
                names = presetNames,
                modifier = Modifier.padding(top = 12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            EqualizerPanel(
                values = sliderValues,
                labels = frequencies
            )

            Spacer(modifier = Modifier.height(12.dp))

            AdjustmentCards()
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(TopBarColor),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {},
            modifier = Modifier
                .padding(start = 7.dp)
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFFF9F5F9))
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = TextColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = "Equalizer",
            color = TextColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 10.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFFF9F5F9)),
            contentAlignment = Alignment.Center
        ) {
            WaveIcon()
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .padding(end = 8.dp)
                .size(32.dp)
                .clip(CircleShape)
                .background(Purple),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PowerSettingsNew,
                contentDescription = "Power",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun WaveIcon() {
    Canvas(modifier = Modifier.size(19.dp)) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val color = Color(0xFF433746)

        drawLine(
            color = color,
            start = Offset(centerX, 3.dp.toPx()),
            end = Offset(centerX, size.height - 3.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(centerX - 5.dp.toPx(), 7.dp.toPx()),
            end = Offset(centerX - 5.dp.toPx(), size.height - 7.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(centerX + 5.dp.toPx(), 7.dp.toPx()),
            end = Offset(centerX + 5.dp.toPx(), size.height - 7.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(centerX - 8.dp.toPx(), 9.dp.toPx()),
            end = Offset(centerX - 8.dp.toPx(), size.height - 9.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(centerX + 8.dp.toPx(), 9.dp.toPx()),
            end = Offset(centerX + 8.dp.toPx(), size.height - 9.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun PresetSelector(
    names: List<String>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        names.forEach { name ->
            val selected = name == "POP"
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (selected) Purple else Color.White)
                    .padding(horizontal = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name,
                    color = if (selected) Color.White else TextColor,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun EqualizerPanel(
    values: List<String>,
    labels: List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(CardColor)
            .padding(top = 14.dp, bottom = 13.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFEFE1F0))
                .padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Text(
                text = "POP",
                color = TextColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            values.forEach { value ->
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(LightPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = value,
                        color = Purple,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .padding(horizontal = 19.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            val heights = listOf(76, 90, 101, 111, 111)
            heights.forEachIndexed { index, height ->
                SliderColumn(
                    activeHeight = height.dp,
                    frequency = labels[index]
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Purple)
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD9CBD9))
            )
        }
    }
}

@Composable
private fun SliderColumn(
    activeHeight: androidx.compose.ui.unit.Dp,
    frequency: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(31.dp)
                .height(154.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .width(31.dp)
                    .height(154.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(TrackColor)
            )

            Box(
                modifier = Modifier
                    .width(31.dp)
                    .height(activeHeight)
                    .clip(RoundedCornerShape(17.dp))
                    .background(Purple),
                contentAlignment = Alignment.TopCenter
            ) {
                StarBadge(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = frequency,
            color = MutedText,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun StarBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.minDimension * 0.46f
        val innerRadius = outerRadius * 0.62f
        val path = Path()

        for (i in 0 until 16) {
            val angle = Math.toRadians((i * 22.5f - 90f).toDouble())
            val radius = if (i % 2 == 0) outerRadius else innerRadius
            val point = Offset(
                center.x + cos(angle).toFloat() * radius,
                center.y + sin(angle).toFloat() * radius
            )
            if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
        }
        path.close()

        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(
                width = 2.dp.toPx(),
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
private fun AdjustmentCards() {
    val cards = remember {
        listOf(
            AdjustmentData("Bass Boost", "29%", true, Purple),
            AdjustmentData("Virtualizer", "0%", false, Color(0xFF4E494F)),
            AdjustmentData("Loudness", "0%", false, Color(0xFF4E494F))
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        cards.forEach { card ->
            AdjustmentCard(card)
        }
    }
}

private data class AdjustmentData(
    val title: String,
    val value: String,
    val enabled: Boolean,
    val indicatorColor: Color
)

@Composable
private fun AdjustmentCard(data: AdjustmentData) {
    Column(
        modifier = Modifier
            .width(113.dp)
            .height(176.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(CardColor)
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(99.dp),
            contentAlignment = Alignment.Center
        ) {
            Gauge(progress = if (data.enabled) 0.29f else 0f)

            Text(
                text = data.value,
                color = TextColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Toggle(
            enabled = data.enabled,
            indicatorColor = data.indicatorColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = data.title,
            color = TextColor,
            fontSize = 14.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun Gauge(progress: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 2.5.dp.toPx()
        val diameter = size.minDimension - 7.dp.toPx()
        val topLeft = Offset(
            (size.width - diameter) / 2f,
            (size.height - diameter) / 2f
        )
        val arcRect = Rect(topLeft, Size(diameter, diameter))

        drawArc(
            color = Color(0xFFE6E0E6),
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = arcRect.topLeft,
            size = arcRect.size,
            style = Stroke(strokeWidth)
        )

        if (progress > 0f) {
            drawArc(
                color = Purple,
                startAngle = 135f,
                sweepAngle = 270f * progress,
                useCenter = false,
                topLeft = arcRect.topLeft,
                size = arcRect.size,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
        }

        val angle = Math.toRadians((135f + 270f * progress).toDouble())
        val radius = diameter / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val point = Offset(
            center.x + cos(angle).toFloat() * radius,
            center.y + sin(angle).toFloat() * radius
        )

        drawCircle(
            color = if (progress > 0f) Purple else Color(0xFF4D484F),
            radius = 6.dp.toPx(),
            center = point
        )
    }
}

@Composable
private fun Toggle(
    enabled: Boolean,
    indicatorColor: Color
) {
    Box(
        modifier = Modifier
            .width(32.dp)
            .height(19.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (enabled) Purple else Color(0xFFE8E2E8))
            .border(
                width = 1.dp,
                color = if (enabled) Purple else Color(0xFF8D868E),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(13.dp)
                .align(if (enabled) Alignment.CenterEnd else Alignment.CenterStart)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    widthDp = 341,
    heightDp = 581
)
@Composable
private fun EqualizerPagePreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PageBackground
        ) {
            EqualizerPage()
        }
    }
}
```

关键还原细节：

1. 顶部采用浅灰紫色工具栏，包含返回按钮、标题、波形装饰和紫色电源按钮，并处理了状态栏与底部导航栏安全区。
2. 均衡器区域使用圆角浅紫卡片，滑杆轨道、紫色进度、星形滑块徽章及频率标签均为自定义 Compose 绘制。
3. 底部调节项使用横向滚动卡片，利用 Canvas 绘制半圆仪表盘、进度弧线和指示圆点，保持与设计图中的圆角、颜色和间距一致。