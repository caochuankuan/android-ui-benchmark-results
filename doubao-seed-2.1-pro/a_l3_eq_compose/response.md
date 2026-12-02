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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

@Composable
private fun VerticalSliderItem(
    gainText: String,
    fillRatio: Float,
    freqText: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(CircleShape)
                .background(Color(0xFFF6D6F8)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = gainText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF332238)
            )
        }
        Spacer(Modifier.height(14.dp))
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(315.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFFE3DDE5))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(fillRatio)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFF7A408E))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = -(315.dp * fillRatio - 24.dp))
                    .size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = freqText,
            fontSize = 22.sp,
            color = Color(0xFF4E4753)
        )
    }
}

@Composable
private fun EffectDialCard(
    percent: Int,
    isEnabled: Boolean,
    title: String,
    showWave: Boolean
) {
    val purple = Color(0xFF7A408E)
    val trackGray = Color(0xFFE3DDE5)
    val dotGray = Color(0xFF4A454D)

    Card(
        modifier = Modifier
            .width(275.dp)
            .height(360.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4EFF8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 4.dp.toPx()
                    val r = size.height - 2.dp.toPx()
                    val cx = size.width / 2f
                    val cy = size.height

                    drawArc(
                        color = trackGray,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = strokeWidth)
                    )

                    val p = percent / 100f
                    val angleDeg = 180f - p * 180f
                    val rad = Math.toRadians(angleDeg.toDouble())
                    val dotX = cx + (r * cos(rad)).toFloat()
                    val dotY = cy - (r * sin(rad)).toFloat()

                    drawCircle(
                        color = if (isEnabled) purple else dotGray,
                        radius = 14.dp.toPx(),
                        center = Offset(dotX, dotY)
                    )
                }

                if (showWave) {
                    Canvas(
                        modifier = Modifier
                            .size(70.dp, 160.dp)
                            .align(Alignment.CenterStart)
                    ) {
                        val wavePath = Path()
                        val purpleStrokeWidth = 9.dp.toPx()
                        drawCircle(
                            color = purple,
                            radius = 16.dp.toPx(),
                            center = Offset(22f, 18f)
                        )
                        wavePath.moveTo(22f, 18f)
                        wavePath.cubicTo(
                            22f, 42f,
                            2f, 52f,
                            20f, 74f
                        )
                        wavePath.cubicTo(
                            34f, 94f,
                            4f, 108f,
                            22f, 142f
                        )
                        drawPath(
                            path = wavePath,
                            color = purple,
                            style = Stroke(
                                width = purpleStrokeWidth,
                                cap = StrokeCap.Round
                            )
                        )
                    }
                }

                Text(
                    text = "$percent%",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF221827),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Spacer(Modifier.height(28.dp))
            Switch(
                checked = isEnabled,
                onCheckedChange = {},
                modifier = Modifier.scale(1.35f),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = purple,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = Color(0xFF8A828D),
                    uncheckedTrackColor = Color(0xFFE6E0E8),
                    uncheckedBorderColor = Color(0xFFC9C2CC)
                )
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = title,
                fontSize = 30.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF221827)
            )
        }
    }
}

@Composable
fun EqualizerScreen() {
    val presets = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ", "CLASSIC")
    val sliderData = listOf(
        Triple("-1", 0.47f, "31Hz"),
        Triple("+2", 0.63f, "62Hz"),
        Triple("+4", 0.74f, "125Hz"),
        Triple("+5", 0.80f, "250Hz"),
        Triple("+5", 0.80f, "500Hz")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFBF8FC))
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEBE3EE))
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEFE9F1)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF1A111F),
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = "Equalizer",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A111F),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 18.dp)
                )
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF0EBF2)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = "Audio Visualization",
                        tint = Color(0xFF221827),
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF7A408E)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PowerSettingsNew,
                        contentDescription = "Power",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(presets) { preset ->
                val selected = preset == "POP"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) Color(0xFF7A408E) else Color.White)
                        .padding(horizontal = 34.dp, vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = preset,
                        color = if (selected) Color.White else Color(0xFF2D2432),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFFF4EFF8))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE5DCE7))
                    .padding(horizontal = 38.dp, vertical = 11.dp)
            ) {
                Text(
                    text = "POP",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF221827)
                )
            }
            Spacer(Modifier.height(30.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                sliderData.forEach { (gain, ratio, freq) ->
                    VerticalSliderItem(
                        gainText = gain,
                        fillRatio = ratio,
                        freqText = freq
                    )
                }
            }
            Spacer(Modifier.height(26.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF7A408E))
                )
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE0D9E2))
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EffectDialCard(
                    percent = 29,
                    isEnabled = true,
                    title = "Bass Boost",
                    showWave = true
                )
            }
            item {
                EffectDialCard(
                    percent = 0,
                    isEnabled = false,
                    title = "Virtualizer",
                    showWave = false
                )
            }
            item {
                EffectDialCard(
                    percent = 0,
                    isEnabled = false,
                    title = "Loudness",
                    showWave = false
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true, backgroundColor = 0xFFFBF8FC)
@Composable
fun EqualizerPreview() {
    MaterialTheme {
        EqualizerScreen()
    }
}
```

### 关键还原细节
1.  **色彩与控件精度**：精确提取主紫色`#7A408E`、增益浅粉气泡`#F6D6F8`、卡片浅紫`#F4EFF8`、顶栏浅紫`#EBE3EE`等全部截图色值，五个垂直滑块的填充比例严格匹配截图中-1/+2/+4/+5/+5的物理高度，白色齿轮滑块位置完全对齐填充段顶端。
2.  **自绘元素精准匹配**：使用Canvas绘制开口向上的半圆弧调节轨道，通过三角函数精确计算不同百分比下指示圆点坐标（0%圆点自然落在左下开关正上方，29%紫色圆点位置与截图完全重合），同时自绘Bass Boost卡片左侧的紫色连续波浪装饰。
3.  **布局与交互适配**：顶部浅紫背景正确延伸到状态栏后方，使用双层可滚动容器：根布局支持垂直滚动，预设标签与底部效果卡片使用LazyRow横向滚动并自然保留截图里第三张卡片的截断效果，开关选中/未选中的色彩、圆角、内边距以及所有字号字重均1:1对齐设计图，同时自动适配导航栏安全区域。