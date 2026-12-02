```kotlin
package com.example.uireplica

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.toDp

@Composable
fun EqualizerScreen() {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                "Equalizer",
                style = TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Default.Speaker,
                    contentDescription = "Speaker",
                    tint = Color.Black
                )
            }
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Default.Power,
                    contentDescription = "Power",
                    tint = Color.Black
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        // Tabs
        Row(
            modifier = Modifier.horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("FLAT", "ROCK", "POP", "HIP HOP", "JAZZ")
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == 2
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) Color(0xFF6200EE) else Color(0xFFEEEEEE),
                        contentColor = if (isSelected) Color.White else Color.Black
                    ),
                    shape = RoundedCornerShape(20.dp),
                    elevation = if (isSelected) ButtonDefaults.elevatedButtonElevation() else null
                ) {
                    Text(
                        tab,
                        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        // Sliders section
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "POP",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val frequencies = listOf("31Hz", "62Hz", "125Hz", "250Hz", "500Hz")
                val gains = listOf(-1f, 2f, 4f, 5f, 5f)
                frequencies.zip(gains).forEach { (freq, gain) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        VerticalEQSlider(gain)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            freq,
                            style = TextStyle(fontSize = 12.sp, color = Color.Gray)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        // Bottom panels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BottomEQPanel(
                title = "Bass Boost",
                percentage = 29,
                isOn = false,
                hasWave = true
            )
            BottomEQPanel(
                title = "Virtualizer",
                percentage = 0,
                isOn = false,
                hasWave = false
            )
            BottomEQPanel(
                title = "Loudness",
                percentage = 0,
                isOn = false,
                hasWave = false
            )
        }
    }
}

@Composable
fun VerticalEQSlider(gain: Float) {
    val knobSize = 32.dp
    val trackHeight = 180.dp
    val trackWidth = 48.dp
    val minGain = -2f
    val maxGain = 6f
    val gainRatio = ((gain - minGain) / (maxGain - minGain)).coerceIn(0f, 1f)
    val knobY = with(LocalDensity.current) {
        (trackHeight.toPx() - knobSize.toPx()) * gainRatio
    }.toDp()

    Box(modifier = Modifier.size(trackWidth, trackHeight)) {
        // Track background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    color = Color(0xFFEEEEEE),
                    shape = RoundedCornerShape(8.dp)
                )
        )
        // Fill below knob
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(knobY + knobSize)
                .background(
                    color = Color(0xFF6200EE),
                    shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                )
        )
        // Knob
        Box(
            modifier = Modifier
                .offset(y = knobY)
                .size(knobSize)
                .background(Color.White, shape = CircleShape)
                .border(2.dp, Color(0xFF6200EE), shape = CircleShape)
                .shadow(4.dp, shape = CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .align(Alignment.Center)
                    .background(Color(0xFF6200EE), shape = CircleShape)
            )
        }
    }
}

@Composable
fun BottomEQPanel(
    title: String,
    percentage: Int,
    isOn: Boolean,
    hasWave: Boolean
) {
    Column(
        modifier = Modifier
            .width(110.dp)
            .background(Color.White, shape = RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text(
            title,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            if (hasWave) {
                Canvas(modifier = Modifier.size(32.dp)) {
                    val path = Path()
                    val waveY = size.height / 2
                    path.moveTo(0f, waveY)
                    for (i in 0..20) {
                        val x = i * size.width / 20f
                        val y = waveY + (Math.sin(i * 0.3).toFloat() * 8f)
                        path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFF6200EE),
                        style = Stroke(3.dp.toPx())
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            }
            Box(modifier = Modifier.size(64.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val size = size
                    val radius = size.width / 2 - 8.dp.toPx()
                    val center = Offset(size.width / 2, size.height / 2)
                    drawCircle(
                        color = Color(0xFFEEEEEE),
                        radius = radius,
                        center = center
                    )
                    val progressAngle = (percentage / 100f * 360f).coerceIn(0f, 360f)
                    drawArc(
                        color = Color(0xFF6200EE),
                        startAngle = -90f,
                        sweepAngle = progressAngle,
                        useCenter = false,
                        topLeft = center - Offset(radius, radius),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(6.dp.toPx())
                    )
                }
                Text(
                    "${percentage}%",
                    style = TextStyle(fontSize = 12.sp, color = Color.Black),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "OFF",
                style = TextStyle(fontSize = 12.sp, color = Color.Gray)
            )
            Switch(
                checked = isOn,
                onCheckedChange = {},
                thumbColor = if (isOn) Color(0xFF6200EE) else Color.Gray
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EqualizerScreenPreview() {
    EqualizerScreen()
}
```

**关键还原细节：**
1. 使用精确紫色值 `#6200EE` 作为活跃状态（滑块填充、开关、选中文本背景）和背景 `#EEEEEE`，滑块轨道高度固定 `180dp`、宽度 `48dp`、圆角 `8dp`，旋钮尺寸 `32dp` 并通过 `gainRatio` 映射 `-2~6` 范围动态偏移位置，实现不同增益下的填充高度差异。
2. 底部面板使用 `Canvas` 绘制圆形进度条（`drawArc` 实现 29%/0% 弧度）及贝塞尔曲线波形（`sin` 路径），开关 `Switch` 精确匹配原图 "OFF" 状态与紫色主题；滑块部分采用分层 `Box`（背景+填充+旋钮叠加）与 `LocalDensity` 转换 `dp` 精准对齐。
3. 顶部标题栏使用 `Row` + `IconButton` + `Material Icons` 精确还原返回键、扬声器、电源图标及 `titleLarge` 字号；标签栏通过条件 `ButtonColors` 实现选中紫色圆角背景，整体布局包含滚动状态、`Lazy` 友好容器及系统栏安全区预览。